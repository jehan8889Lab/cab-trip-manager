package com.cabtrip.manager.util

import android.content.Context
import com.cabtrip.manager.data.local.entity.TripWithDetails
import com.cabtrip.manager.domain.FareCalculator
import java.io.File
import java.time.LocalDate

object CsvExporter {

    fun exportTripsCsv(context: Context, trips: List<TripWithDetails>): File {
        val sb = StringBuilder()
        sb.appendLine(
            "TripCode,InvoiceNo,ScheduledStart,TripType,Status,Customer,CustomerPhone,CustomerGSTIN," +
                "Vehicle,Driver,Pickup,Drop,StartKM,EndKM,ActualKM,BillingKM,TaxableFare,GSTPct,GSTAmount," +
                "TollParking,Permit,TotalBill,TotalPaid,BalanceDue,PaymentStatus,TotalExpenses,NetProfit"
        )
        trips.forEach { twd ->
            val t = twd.trip
            val paid = twd.payments.sumOf { it.amount }
            val expenses = twd.expenses.sumOf { it.amount }
            val f = FareCalculator.calculate(t, paid, expenses)
            val cols = listOf(
                t.tripCode,
                t.invoiceNo,
                t.scheduledStart,
                t.tripType,
                t.status,
                twd.customer?.name.orEmpty(),
                twd.customer?.phone.orEmpty(),
                twd.customer?.gstin.orEmpty(),
                twd.vehicle?.vehicleNo.orEmpty(),
                twd.driver?.name.orEmpty(),
                t.pickupAddress,
                t.dropAddress,
                t.startKm,
                t.endKm,
                f.actualKm,
                f.billingKm,
                f.taxableSubtotal,
                t.gstPct,
                f.gstAmount,
                f.tollParkingBilled,
                f.permitBilled,
                f.totalBill,
                f.totalPaid,
                f.balanceDue,
                f.paymentStatus,
                f.totalExpenses,
                f.netProfit
            )
            sb.appendLine(cols.joinToString(",") { escapeCsv(it.toString()) })
        }

        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "cabtrip_report_${LocalDate.now()}.csv")
        file.writeText(sb.toString())
        return file
    }

    private fun escapeCsv(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
