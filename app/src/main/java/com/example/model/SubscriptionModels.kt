package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class BillingCycle(
    val apiValue: String,
    val label: String,
    val suffix: String,
    val discountLabel: String? = null
) {
    MENSUAL("MENSUAL", "Mensual", "/ mes"),
    TRIMESTRAL("TRIMESTRAL", "Trimestral", "/ trimestre"),
    ANUAL("ANUAL", "Anual", "/ año", "-20%");

    companion object {
        fun fromRaw(raw: String?): BillingCycle =
            entries.firstOrNull { it.apiValue == raw } ?: TRIMESTRAL
    }
}

enum class PlanTier(
    val apiValue: String,
    val displayName: String
) {
    BASICO("BASICO", "Básico"),
    ESTANDAR("ESTANDAR", "Estándar"),
    AVANZADO("AVANZADO", "Avanzado");

    companion object {
        fun fromRaw(raw: String?): PlanTier =
            entries.firstOrNull { it.apiValue == raw } ?: BASICO
    }
}

enum class ProjectStatus(
    val apiValue: String,
    val label: String
) {
    PENDIENTE("PENDIENTE", "Pendiente"),
    EN_PROGRESO("EN_PROGRESO", "En progreso"),
    COMPLETADO("COMPLETADO", "Completado");

    companion object {
        fun fromRaw(raw: String?): ProjectStatus =
            entries.firstOrNull { it.apiValue == raw } ?: PENDIENTE
    }
}

enum class MembershipStatus(
    val apiValue: String,
    val label: String
) {
    ACTIVA("ACTIVA", "Activa"),
    PENDIENTE("PENDIENTE", "Pendiente"),
    PAUSADA("PAUSADA", "Pausada");

    companion object {
        fun fromRaw(raw: String?): MembershipStatus =
            entries.firstOrNull { it.apiValue == raw } ?: ACTIVA
    }
}

enum class GatewayProviderType(
    val apiValue: String,
    val label: String
) {
    CARD("CARD", "Tarjeta / Pasarela Global"),
    WALLET("WALLET", "Billetera Digital"),
    MOBILE_PAY("MOBILE_PAY", "Pago Móvil / Transferencia");

    companion object {
        fun fromRaw(raw: String?): GatewayProviderType =
            entries.firstOrNull { it.apiValue == raw } ?: CARD
    }
}

data class SubscriptionPlan(
    val tier: PlanTier,
    val title: String,
    val tagline: String,
    val badge: String?,
    val monthlyUsd: Double,
    val quarterlyUsd: Double,
    val annualUsd: Double,
    val highlights: List<String>,
    val ctaLabel: String,
    val isHighlighted: Boolean = false
) {
    fun usdAmountFor(cycle: BillingCycle): Double = when (cycle) {
        BillingCycle.MENSUAL -> monthlyUsd
        BillingCycle.TRIMESTRAL -> quarterlyUsd
        BillingCycle.ANUAL -> annualUsd
    }

    fun priceFor(cycle: BillingCycle): String =
        String.format(java.util.Locale.US, "$%.2f", usdAmountFor(cycle))
}

object PlanCatalog {
    val plans: List<SubscriptionPlan> = listOf(
        SubscriptionPlan(
            tier = PlanTier.BASICO,
            title = "Plan Básico",
            tagline = "Sistema básico, todo configurado y listo para montar tu proyecto.",
            badge = null,
            monthlyUsd = 7.99,
            quarterlyUsd = 19.99,
            annualUsd = 69.99,
            highlights = listOf(
                "Sistema base configurado y listo para publicar",
                "Diseño web o programa responsivo y rápido",
                "Certificado SSL y pasarela de pago inicial"
            ),
            ctaLabel = "Elegir Plan Básico",
            isHighlighted = false
        ),
        SubscriptionPlan(
            tier = PlanTier.ESTANDAR,
            title = "Plan Estándar",
            tagline = "Edita tú mismo mediante un panel administrador algunas secciones de tu web o programa.",
            badge = "Más pedido",
            monthlyUsd = 19.99,
            quarterlyUsd = 49.99,
            annualUsd = 169.99,
            highlights = listOf(
                "Panel administrador para editar contenido clave",
                "Gestión de membresías y pasarelas seguras",
                "Actualizaciones continuas y soporte prioritario"
            ),
            ctaLabel = "Elegir Plan Estándar",
            isHighlighted = true
        ),
        SubscriptionPlan(
            tier = PlanTier.AVANZADO,
            title = "Plan Avanzado",
            tagline = "Pide o modifica completamente todo y agrega lo que desees, todo editable a tu gusto.",
            badge = "A medida",
            monthlyUsd = 39.99,
            quarterlyUsd = 99.99,
            annualUsd = 329.99,
            highlights = listOf(
                "Control total: todo editable y personalizable",
                "Módulos dinámicos, automatizaciones y APIs",
                "Panel avanzado de clientes, proyectos y pagos"
            ),
            ctaLabel = "Elegir Plan Avanzado",
            isHighlighted = false
        )
    )
}

@Keep
@IgnoreExtraProperties
data class ProjectRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val clientName: String = "",
    val planTier: String = PlanTier.BASICO.apiValue,
    val billingCycle: String = BillingCycle.TRIMESTRAL.apiValue,
    val status: String = ProjectStatus.PENDIENTE.apiValue,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClientRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val contactPhone: String = "",
    val planTier: String = PlanTier.BASICO.apiValue,
    val billingCycle: String = BillingCycle.TRIMESTRAL.apiValue,
    val membershipStatus: String = MembershipStatus.ACTIVA.apiValue,
    val gatewayName: String = "Stripe",
    val amountUsd: Double = 19.99,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GatewayConfig(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val providerType: String = GatewayProviderType.CARD.apiValue,
    val enabled: Boolean = true,
    val accountLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
