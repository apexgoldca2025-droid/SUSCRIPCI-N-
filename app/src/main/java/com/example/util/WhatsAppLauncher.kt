package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.model.BillingCycle
import com.example.model.SubscriptionPlan

object WhatsAppLauncher {
    // Venezuelan WhatsApp number 04126012186 in international E.164 format without '+'
    private const val DEVELOPER_WHATSAPP_NUMBER = "584126012186"

    fun buildPlanMessage(plan: SubscriptionPlan, cycle: BillingCycle): String {
        val price = plan.priceFor(cycle)
        val badgeText = plan.badge?.let { " ($it)" } ?: ""
        return buildString {
            appendLine("Hola, quiero contratar un servicio de desarrollo en DevStudio.")
            appendLine()
            appendLine("• Plan seleccionado: ${plan.title}$badgeText")
            appendLine("• Modalidad de pago: ${cycle.label} ($price ${cycle.suffix})")
            appendLine("• Incluye: ${plan.tagline}")
            appendLine()
            append("¿Cómo coordinamos la pasarela de pago segura y el inicio de mi proyecto?")
        }
    }

    fun buildCustomProjectMessage(description: String, cycle: BillingCycle): String {
        return buildString {
            appendLine("Hola, tengo un proyecto en mente y quiero colaborar contigo a través de DevStudio.")
            appendLine()
            appendLine("• Modalidad de interés: ${cycle.label}")
            appendLine("• Descripción del proyecto:")
            appendLine(description.trim())
            appendLine()
            append("Quedo atento a tu propuesta y opciones de pago seguro para comenzar de inmediato.")
        }
    }

    fun openWhatsApp(
        context: Context,
        message: String,
        phoneNumber: String = DEVELOPER_WHATSAPP_NUMBER
    ): Boolean {
        val cleanPhone = phoneNumber.filter { it.isDigit() }
            .let { digits ->
                if (digits.startsWith("0") && digits.length == 11) {
                    "58" + digits.drop(1)
                } else {
                    digits.ifBlank { DEVELOPER_WHATSAPP_NUMBER }
                }
            }
        val encodedText = Uri.encode(message)
        val uri = Uri.parse("https://wa.me/$cleanPhone?text=$encodedText")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
