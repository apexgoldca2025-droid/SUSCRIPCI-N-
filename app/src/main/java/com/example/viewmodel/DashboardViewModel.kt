package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DeveloperRepository
import com.example.model.BillingCycle
import com.example.model.ClientRecord
import com.example.model.GatewayConfig
import com.example.model.GatewayProviderType
import com.example.model.MembershipStatus
import com.example.model.PlanTier
import com.example.model.ProjectRecord
import com.example.model.ProjectStatus
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class DashboardViewModel(
    private val repository: DeveloperRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    val projectsState: StateFlow<UiState<List<ProjectRecord>>> =
        repository.observeProjects(currentUserId)
            .map { items ->
                items.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .toUiState("proyectos")

    val clientsState: StateFlow<UiState<List<ClientRecord>>> =
        repository.observeClients(currentUserId)
            .map { items ->
                items.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .toUiState("clientes")

    val gatewaysState: StateFlow<UiState<List<GatewayConfig>>> =
        repository.observeGateways(currentUserId)
            .map { items ->
                items.sortedBy { it.name.lowercase() }
            }
            .toUiState("pasarelas")

    init {
        viewModelScope.launch {
            repository.seedDefaultGatewaysIfEmpty()
        }
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "No se pudieron cargar los $label."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun addProject(
        title: String,
        clientName: String,
        planTier: PlanTier,
        billingCycle: BillingCycle,
        status: ProjectStatus,
        notes: String?
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.addProject(title, clientName, planTier, billingCycle, status, notes)
            _isMutating.value = false
            _actionMessage.value = result.fold(
                onSuccess = { "Proyecto registrado correctamente." },
                onFailure = { it.localizedMessage ?: "No se pudo guardar el proyecto." }
            )
        }
    }

    fun cycleProjectStatus(project: ProjectRecord) {
        val next = when (ProjectStatus.fromRaw(project.status)) {
            ProjectStatus.PENDIENTE -> ProjectStatus.EN_PROGRESO
            ProjectStatus.EN_PROGRESO -> ProjectStatus.COMPLETADO
            ProjectStatus.COMPLETADO -> ProjectStatus.PENDIENTE
        }
        viewModelScope.launch {
            val result = repository.updateProjectStatus(project.id, next)
            result.onFailure {
                _actionMessage.value = it.localizedMessage ?: "No se pudo actualizar el estado."
            }
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            val result = repository.deleteProject(projectId)
            _actionMessage.value = result.fold(
                onSuccess = { "Proyecto eliminado." },
                onFailure = { it.localizedMessage ?: "No se pudo eliminar el proyecto." }
            )
        }
    }

    fun addClient(
        name: String,
        contactPhone: String,
        planTier: PlanTier,
        billingCycle: BillingCycle,
        membershipStatus: MembershipStatus,
        gatewayName: String,
        amountUsd: Double
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.addClient(
                name = name,
                contactPhone = contactPhone,
                planTier = planTier,
                billingCycle = billingCycle,
                membershipStatus = membershipStatus,
                gatewayName = gatewayName,
                amountUsd = amountUsd
            )
            _isMutating.value = false
            _actionMessage.value = result.fold(
                onSuccess = { "Cliente y membresía registrados." },
                onFailure = { it.localizedMessage ?: "No se pudo registrar el cliente." }
            )
        }
    }

    fun cycleClientMembershipStatus(client: ClientRecord) {
        val next = when (MembershipStatus.fromRaw(client.membershipStatus)) {
            MembershipStatus.ACTIVA -> MembershipStatus.PENDIENTE
            MembershipStatus.PENDIENTE -> MembershipStatus.PAUSADA
            MembershipStatus.PAUSADA -> MembershipStatus.ACTIVA
        }
        viewModelScope.launch {
            val result = repository.updateClientMembership(client.id, next)
            result.onFailure {
                _actionMessage.value = it.localizedMessage ?: "No se pudo actualizar la membresía."
            }
        }
    }

    fun deleteClient(clientId: String) {
        viewModelScope.launch {
            val result = repository.deleteClient(clientId)
            _actionMessage.value = result.fold(
                onSuccess = { "Cliente eliminado." },
                onFailure = { it.localizedMessage ?: "No se pudo eliminar el cliente." }
            )
        }
    }

    fun toggleGateway(gateway: GatewayConfig) {
        viewModelScope.launch {
            val result = repository.toggleGateway(gateway.id, !gateway.enabled)
            result.onFailure {
                _actionMessage.value = it.localizedMessage ?: "No se pudo actualizar la pasarela."
            }
        }
    }

    fun saveGateway(
        gatewayId: String?,
        name: String,
        providerType: GatewayProviderType,
        enabled: Boolean,
        accountLabel: String
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.saveGateway(gatewayId, name, providerType, enabled, accountLabel)
            _isMutating.value = false
            _actionMessage.value = result.fold(
                onSuccess = { "Pasarela guardada correctamente." },
                onFailure = { it.localizedMessage ?: "No se pudo guardar la pasarela." }
            )
        }
    }

    private companion object {
        const val TAG = "DashboardVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
