package com.cabtrip.manager.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.cabtrip.manager.data.local.entity.BusinessProfile
import com.cabtrip.manager.data.local.entity.TripWithDetails
import com.cabtrip.manager.domain.FareCalculator
import java.io.File
import java.io.FileOutputStream

object InvoicePdfGenerator {

    fun generateInvoicePdf(
        context: Context,
        profile: BusinessProfile,
        twd: TripWithDetails
    ): File {
        val trip = twd.trip
        val paid = twd.payments.sumOf { it.amount }
        val expenses = twd.expenses.sumOf { it.amount }
        val fare = FareCalculator.calculate(trip, paid, expenses)

        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 at 72 dpi
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.parseColor("#0F766E")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val boldPaint = Paint().apply {
            color = Color.parseColor("#111827")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.parseColor("#374151")
            textSize = 10.5f
            isAntiAlias = true
        }
        val mutedPaint = Paint().apply {
            color = Color.parseColor("#6B7280")
            textSize = 9.5f
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#D1D5DB")
            strokeWidth = 1f
        }
        val rightBold = Paint(boldPaint).apply { textAlign = Paint.Align.RIGHT }
        val rightBody = Paint(bodyPaint).apply { textAlign = Paint.Align.RIGHT }

        var y = 48f
        val left = 40f
        val right = 555f

        // Header
        canvas.drawText(profile.businessName.ifBlank { "CabTrip Travels" }, left, y, titlePaint)
        canvas.drawText("TAX INVOICE / DUTY SLIP", right, y, rightBold)
        y += 18f
        if (profile.address.isNotBlank()) {
            canvas.drawText(profile.address, left, y, bodyPaint)
        }
        canvas.drawText("Invoice: ${trip.invoiceNo}", right, y, rightBody)
        y += 15f
        canvas.drawText("Phone: ${profile.phone}  |  GSTIN: ${profile.gstin.ifBlank { "N/A" }}", left, y, mutedPaint)
        canvas.drawText("Trip ID: ${trip.tripCode}", right, y, rightBody)
        y += 16f
        canvas.drawLine(left, y, right, y, linePaint)
        y += 22f

        // Bill To & Trip Details
        canvas.drawText("BILL TO", left, y, mutedPaint)
        canvas.drawText("TRIP SUMMARY", 320f, y, mutedPaint)
        y += 15f
        val customer = twd.customer
        canvas.drawText(customer?.name ?: "Walk-in Customer", left, y, boldPaint)
        canvas.drawText("${trip.tripType}  •  ${trip.status}", 320f, y, boldPaint)
        y += 14f
        canvas.drawText("Phone: ${customer?.phone.orEmpty()}", left, y, bodyPaint)
        canvas.drawText("Vehicle: ${twd.vehicle?.vehicleNo ?: "Unassigned"} (${twd.vehicle?.category.orEmpty()})", 320f, y, bodyPaint)
        y += 14f
        if (!customer?.companyName.isNullOrBlank()) {
            canvas.drawText("Company: ${customer?.companyName}", left, y, bodyPaint)
        }
        canvas.drawText("Driver: ${twd.driver?.name ?: "Unassigned"}", 320f, y, bodyPaint)
        y += 14f
        if (!customer?.gstin.isNullOrBlank()) {
            canvas.drawText("GSTIN: ${customer?.gstin}", left, y, bodyPaint)
        }
        canvas.drawText("Start/End KM: ${trip.startKm.toInt()} - ${trip.endKm.toInt()} (${fare.billingKm.toInt()} bill km)", 320f, y, bodyPaint)
        y += 18f
        canvas.drawText("Route: ${trip.pickupAddress} → ${trip.dropAddress}", left, y, bodyPaint)
        y += 14f
        canvas.drawText("Pickup Time: ${trip.scheduledStart}", left, y, mutedPaint)
        y += 18f

        // Fare Table Header
        val headerBg = Paint().apply { color = Color.parseColor("#F3F4F6") }
        canvas.drawRect(left, y, right, y + 24f, headerBg)
        canvas.drawText("DESCRIPTION", left + 8f, y + 16f, boldPaint)
        canvas.drawText("AMOUNT (INR)", right - 8f, y + 16f, rightBold)
        y += 38f

        fun drawRow(label: String, amount: Double, bold: Boolean = false) {
            val lp = if (bold) boldPaint else bodyPaint
            val rp = if (bold) rightBold else rightBody
            canvas.drawText(label, left + 8f, y, lp)
            canvas.drawText(Formatters.formatInr(amount), right - 8f, y, rp)
            y += 19f
        }

        val isOutstation = trip.tripType.equals("Outstation", ignoreCase = true)
        drawRow(
            if (isOutstation) "Base Fare (${fare.billingKm.toInt()} km × ₹${trip.rateExtraKm.toInt()})"
            else "Package Base Fare (${trip.rateIncludedKm.toInt()} km / ${trip.rateIncludedHours.toInt()} hr)",
            fare.baseFare
        )
        if (fare.extraKmCharge > 0) drawRow("Extra KM (${fare.extraKm.toInt()} km × ₹${trip.rateExtraKm.toInt()})", fare.extraKmCharge)
        if (fare.extraHourCharge > 0) drawRow("Extra Hours (${trip.extraHours} hr × ₹${trip.rateExtraHour.toInt()})", fare.extraHourCharge)
        if (fare.driverBatta > 0) drawRow("Driver Batta (${trip.totalDays} day(s))", fare.driverBatta)
        if (fare.nightHaltCharge > 0) drawRow("Night Halt Charges", fare.nightHaltCharge)
        if (fare.waitingCharge > 0) drawRow("Waiting Charges", fare.waitingCharge)
        if (fare.discount > 0) drawRow("Discount", -fare.discount)
        canvas.drawLine(left, y - 8f, right, y - 8f, linePaint)
        y += 6f
        drawRow("Taxable Subtotal", fare.taxableSubtotal)
        drawRow("GST (${trip.gstPct}%)", fare.gstAmount)
        if (fare.tollParkingBilled > 0) drawRow("Toll & Parking (Pass-through)", fare.tollParkingBilled)
        if (fare.permitBilled > 0) drawRow("State Permit / Border Tax", fare.permitBilled)

        canvas.drawLine(left, y - 6f, right, y - 6f, linePaint)
        y += 8f
        drawRow("GRAND TOTAL", fare.totalBill, bold = true)
        drawRow("Amount Paid", fare.totalPaid)
        drawRow("BALANCE DUE", fare.balanceDue, bold = true)

        // UPI QR Footer
        if (profile.upiId.isNotBlank()) {
            val qrAmount = if (fare.balanceDue > 0) fare.balanceDue else fare.totalBill
            val upiUri = UpiQrGenerator.buildUpiUri(
                upiId = profile.upiId,
                payeeName = profile.businessName,
                amount = qrAmount,
                note = trip.invoiceNo
            )
            val qrBitmap = UpiQrGenerator.generateQrBitmap(upiUri, 240)
            y += 28f
            canvas.drawLine(left, y, right, y, linePaint)
            y += 18f
            if (qrBitmap != null) {
                canvas.drawBitmap(qrBitmap, null, Rect(left.toInt(), y.toInt(), (left + 110f).toInt(), (y + 110f).toInt()), null)
            }
            canvas.drawText("Scan to Pay via UPI", left + 128f, y + 26f, boldPaint)
            canvas.drawText("UPI ID: ${profile.upiId}", left + 128f, y + 44f, bodyPaint)
            canvas.drawText("Payable: ${Formatters.formatInr(qrAmount)}", left + 128f, y + 62f, bodyPaint)
            canvas.drawText("Thank you for travelling with ${profile.businessName}!", left + 128f, y + 90f, mutedPaint)
        }

        doc.finishPage(page)

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "${trip.invoiceNo}_${trip.tripCode}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }
}
