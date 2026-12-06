package com.example.data

import android.content.Context
import com.example.R
import com.example.model.BillingCycle
import com.example.model.ClientRecord
import com.example.model.GatewayConfig
import com.example.model.GatewayProviderType
import com.example.model.MembershipStatus
import com.example.model.PlanTier
import com.example.model.ProjectRecord
import com.example.model.ProjectStatus
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class DeveloperRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google para acceder al panel.")
    }

    private fun <T> handleStreamError(error: Throwable, uid: String, path: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
    }

    fun observeProjects(userId: String): Flow<List<ProjectRecord>> = flow {
        require(userId.isNotBlank()) { "userId no puede estar vacío." }
        val path = "users/$userId/projects"
        emitAll(
            db.collection("users").document(userId).collection("projects")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ProjectRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error -> handleStreamError<List<ProjectRecord>>(error, userId, path) }
        )
    }

    fun observeClients(userId: String): Flow<List<ClientRecord>> = flow {
        require(userId.isNotBlank()) { "userId no puede estar vacío." }
        val path = "users/$userId/clients"
        emitAll(
            db.collection("users").document(userId).collection("clients")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ClientRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error -> handleStreamError<List<ClientRecord>>(error, userId, path) }
        )
    }

    fun observeGateways(userId: String): Flow<List<GatewayConfig>> = flow {
        require(userId.isNotBlank()) { "userId no puede estar vacío." }
        val path = "users/$userId/gateways"
        emitAll(
            db.collection("users").document(userId).collection("gateways")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GatewayConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error -> handleStreamError<List<GatewayConfig>>(error, userId, path) }
        )
    }

    suspend fun addProject(
        title: String,
        clientName: String,
        planTier: PlanTier,
        billingCycle: BillingCycle,
        status: ProjectStatus,
        notes: String?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanClient = clientName.trim()
            val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }
            require(cleanTitle.length in 1..100) { "El título debe tener entre 1 y 100 caracteres." }
            require(cleanClient.length in 1..80) { "El nombre del cliente debe tener entre 1 y 80 caracteres." }
            if (cleanNotes != null) {
                require(cleanNotes.length <= 500) { "Las notas no pueden superar 500 caracteres." }
            }

            val docRef = db.collection("users").document(uid).collection("projects").document()
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "title" to cleanTitle,
                "clientName" to cleanClient,
                "planTier" to planTier.apiValue,
                "billingCycle" to billingCycle.apiValue,
                "status" to status.apiValue,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanNotes != null) {
                payload["notes"] = cleanNotes
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProjectStatus(projectId: String, status: ProjectStatus): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects/$projectId"
        return try {
            val uid = requireUserId()
            require(projectId.isNotBlank()) { "El ID del proyecto no es válido." }
            val docRef = db.collection("users").document(uid).collection("projects").document(projectId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to status.apiValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProject(projectId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/projects/$projectId"
        return try {
            val uid = requireUserId()
            require(projectId.isNotBlank()) { "El ID del proyecto no es válido." }
            val docRef = db.collection("users").document(uid).collection("projects").document(projectId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addClient(
        name: String,
        contactPhone: String,
        planTier: PlanTier,
        billingCycle: BillingCycle,
        membershipStatus: MembershipStatus,
        gatewayName: String,
        amountUsd: Double
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/clients"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            val cleanPhone = contactPhone.trim()
            val cleanGateway = gatewayName.trim()
            require(cleanName.length in 1..80) { "El nombre debe tener entre 1 y 80 caracteres." }
            require(cleanPhone.length in 1..30) { "El teléfono debe tener entre 1 y 30 caracteres." }
            require(cleanGateway.length in 1..40) { "La pasarela debe tener entre 1 y 40 caracteres." }
            require(amountUsd in 0.0..100000.0) { "El monto debe estar entre 0 y 100,000 USD." }

            val docRef = db.collection("users").document(uid).collection("clients").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "name" to cleanName,
                "contactPhone" to cleanPhone,
                "planTier" to planTier.apiValue,
                "billingCycle" to billingCycle.apiValue,
                "membershipStatus" to membershipStatus.apiValue,
                "gatewayName" to cleanGateway,
                "amountUsd" to amountUsd,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateClientMembership(
        clientId: String,
        membershipStatus: MembershipStatus
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/clients/$clientId"
        return try {
            val uid = requireUserId()
            require(clientId.isNotBlank()) { "El ID del cliente no es válido." }
            val docRef = db.collection("users").document(uid).collection("clients").document(clientId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "membershipStatus" to membershipStatus.apiValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteClient(clientId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/clients/$clientId"
        return try {
            val uid = requireUserId()
            require(clientId.isNotBlank()) { "El ID del cliente no es válido." }
            val docRef = db.collection("users").document(uid).collection("clients").document(clientId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveGateway(
        gatewayId: String?,
        name: String,
        providerType: GatewayProviderType,
        enabled: Boolean,
        accountLabel: String
    ): Result<Unit> {
        val uidOrPlaceholder = auth.currentUser?.uid ?: "unauthenticated"
        var docPath = "users/$uidOrPlaceholder/gateways"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            val cleanAccount = accountLabel.trim()
            require(cleanName.length in 1..40) { "El nombre de la pasarela debe tener entre 1 y 40 caracteres." }
            require(cleanAccount.length <= 120) { "La referencia no puede superar 120 caracteres." }

            val colRef = db.collection("users").document(uid).collection("gateways")
            if (gatewayId.isNullOrBlank()) {
                val docRef = colRef.document()
                docPath = docRef.path
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to cleanName,
                        "providerType" to providerType.apiValue,
                        "enabled" to enabled,
                        "accountLabel" to cleanAccount,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val docRef = colRef.document(gatewayId)
                docPath = docRef.path
                docRef.update(
                    mapOf(
                        "name" to cleanName,
                        "providerType" to providerType.apiValue,
                        "enabled" to enabled,
                        "accountLabel" to cleanAccount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (gatewayId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun toggleGateway(gatewayId: String, enabled: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/gateways/$gatewayId"
        return try {
            val uid = requireUserId()
            require(gatewayId.isNotBlank()) { "ID de pasarela inválido." }
            val docRef = db.collection("users").document(uid).collection("gateways").document(gatewayId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "enabled" to enabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultGatewaysIfEmpty(): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/gateways"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("gateways")
            val existing = colRef.limit(1).get().await()
            if (!existing.isEmpty) return Result.success(Unit)

            val defaults = listOf(
                Triple("gw_stripe", "Stripe", GatewayProviderType.CARD to "Pagos con tarjeta internacional"),
                Triple("gw_paypal", "PayPal", GatewayProviderType.WALLET to "Checkout internacional verificado"),
                Triple("gw_mercadopago", "MercadoPago", GatewayProviderType.CARD to "Cobros locales y cuotas"),
                Triple("gw_pagomovil", "Pago Móvil", GatewayProviderType.MOBILE_PAY to "0412-6012186 · Acreditación inmediata")
            )
            val batch = db.batch()
            for ((docId, name, meta) in defaults) {
                val docRef = colRef.document(docId)
                docPath = docRef.path
                batch.set(
                    docRef,
                    mapOf(
                        "userId" to uid,
                        "name" to name,
                        "providerType" to meta.first.apiValue,
                        "enabled" to true,
                        "accountLabel" to meta.second,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
