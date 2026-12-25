package com.cabtrip.manager.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.cabtrip.manager.data.local.entity.BusinessProfile
import com.cabtrip.manager.data.local.entity.TripWithDetails
import java.io.File
import java.net.URLEncoder

object ShareHelper {

    fun dialPhone(context: Context, phone: String) {
        if (phone.isBlank()) return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${phone.trim()}"))
        context.startActivity(intent)
    }

    fun openMapsRoute(context: Context, pickup: String, drop: String) {
        val url = "https://www.google.com/maps/dir/?api=1&origin=${URLEncoder.encode(pickup, "UTF-8")}&destination=${URLEncoder.encode(drop, "UTF-8")}"
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    fun buildTripWhatsAppText(profile: BusinessProfile, twd: TripWithDetails): String {
        val t = twd.trip
        return buildString {
            appendLine("*${profile.businessName}* — Trip ${t.tripCode}")
            appendLine("Customer: ${twd.customer?.name.orEmpty()}")
            appendLine("Route: ${t.pickupAddress} → ${t.dropAddress}")
            if (t.viaStops.isNotBlank()) appendLine("Via: ${t.viaStops}")
            appendLine("Pickup: ${t.scheduledStart}")
            appendLine("Cab: ${twd.vehicle?.vehicleNo ?: "TBA"} (${twd.vehicle?.category.orEmpty()})")
            appendLine("Driver: ${twd.driver?.name ?: "TBA"} ${twd.driver?.phone.orEmpty()}")
            appendLine("Bill: ${Formatters.formatInr(t.totalBill)} | Balance: ${Formatters.formatInr(t.balanceDue)}")
            if (profile.upiId.isNotBlank()) appendLine("UPI: ${profile.upiId}")
        }.trim()
    }

    fun shareWhatsAppText(context: Context, phone: String, message: String) {
        val digits = phone.filter { it.isDigit() }
        val targetPhone = when {
            digits.length == 10 -> "91$digits"
            digits.length > 10 -> digits
            else -> ""
        }
        val uri = if (targetPhone.isNotBlank()) {
            Uri.parse("https://wa.me/$targetPhone?text=${URLEncoder.encode(message, "UTF-8")}")
        } else {
            Uri.parse("https://wa.me/?text=${URLEncoder.encode(message, "UTF-8")}")
        }
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: Exception) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(Intent.createChooser(fallback, "Share Trip Details"))
        }
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, chooserTitle))
        } catch (e: Exception) {
            Toast.makeText(context, "Unable to share file: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
