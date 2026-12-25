package com.cabtrip.manager.util

import com.cabtrip.manager.data.local.entity.Driver
import com.cabtrip.manager.data.local.entity.Vehicle
import java.text.NumberFormat
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale

data class ExpiryAlert(
    val title: String,
    val date: String,
    val daysLeft: Long
)

object Formatters {
    private val inrFormat: NumberFormat by lazy {
        NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
            maximumFractionDigits = 0
        }
    }

    fun formatInr(amount: Double): String = inrFormat.format(amount)

    fun daysUntil(isoDate: String): Long? {
        if (isoDate.isBlank()) return null
        return try {
            val target = LocalDate.parse(isoDate.trim())
            ChronoUnit.DAYS.between(LocalDate.now(), target)
        } catch (_: Exception) {
            null
        }
    }

    fun collectExpiryAlerts(
        vehicles: List<Vehicle>,
        drivers: List<Driver>,
        withinDays: Long = 30
    ): List<ExpiryAlert> {
        val alerts = mutableListOf<ExpiryAlert>()
        vehicles.filter { it.isActive }.forEach { v ->
            listOf(
                "Insurance" to v.insuranceExpiry,
                "FC" to v.fcExpiry,
                "Permit" to v.permitExpiry,
                "PUC" to v.pucExpiry
            ).forEach { (label, date) ->
                val d = daysUntil(date)
                if (d != null && d <= withinDays) {
                    alerts += ExpiryAlert("${v.vehicleNo} • $label", date, d)
                }
            }
        }
        drivers.filter { it.isActive }.forEach { dr ->
            val d = daysUntil(dr.licenseExpiry)
            if (d != null && d <= withinDays) {
                alerts += ExpiryAlert("${dr.name} • License", dr.licenseExpiry, d)
            }
        }
        return alerts.sortedBy { it.daysLeft }
    }
}
