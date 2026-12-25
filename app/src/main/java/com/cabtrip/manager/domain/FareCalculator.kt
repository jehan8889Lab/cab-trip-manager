package com.cabtrip.manager.domain

import com.cabtrip.manager.data.local.entity.Trip
import kotlin.math.max
import kotlin.math.round

data class FareBreakdown(
    val actualKm: Double,
    val billingKm: Double,
    val baseFare: Double,
    val extraKm: Double,
    val extraKmCharge: Double,
    val extraHourCharge: Double,
    val driverBatta: Double,
    val nightHaltCharge: Double,
    val waitingCharge: Double,
    val discount: Double,
    val taxableSubtotal: Double,
    val gstAmount: Double,
    val tollParkingBilled: Double,
    val permitBilled: Double,
    val totalBill: Double,
    val totalPaid: Double,
    val balanceDue: Double,
    val paymentStatus: String,
    val totalExpenses: Double,
    val revenueExGst: Double,
    val netProfit: Double
)

object FareCalculator {

    fun calculate(
        trip: Trip,
        paidAmount: Double,
        totalExpenses: Double
    ): FareBreakdown {
        val actualKm = max(0.0, trip.endKm - trip.startKm)
        val days = max(1, trip.totalDays)
        val isOutstation = trip.tripType.equals("Outstation", ignoreCase = true)

        val minKm = if (isOutstation) max(0.0, trip.rateMinKmPerDay) * days else 0.0
        val billingKm = if (isOutstation) max(actualKm, minKm) else actualKm

        val baseFare: Double
        val extraKm: Double
        val extraKmCharge: Double

        if (isOutstation) {
            baseFare = billingKm * max(0.0, trip.rateExtraKm)
            extraKm = 0.0
            extraKmCharge = 0.0
        } else {
            baseFare = max(0.0, trip.rateBaseFare)
            extraKm = max(0.0, actualKm - max(0.0, trip.rateIncludedKm))
            extraKmCharge = extraKm * max(0.0, trip.rateExtraKm)
        }

        val extraHourCharge = max(0.0, trip.extraHours) * max(0.0, trip.rateExtraHour)
        val driverBatta = if (isOutstation) max(0.0, trip.rateBattaPerDay) * days else 0.0
        val nightHalt = max(0.0, trip.nightHaltCharge)
        val waiting = max(0.0, trip.waitingCharge)
        val discount = max(0.0, trip.discount)

        val taxableSubtotal = max(
            0.0,
            baseFare + extraKmCharge + extraHourCharge + driverBatta + nightHalt + waiting - discount
        )
        val gstAmount = round(taxableSubtotal * (max(0.0, trip.gstPct) / 100.0))
        val tollParking = max(0.0, trip.tollParkingBilled)
        val permit = max(0.0, trip.permitBilled)
        val totalBill = round(taxableSubtotal + gstAmount + tollParking + permit)

        val safePaid = max(0.0, paidAmount)
        val balanceDue = max(0.0, totalBill - safePaid)
        val paymentStatus = when {
            safePaid <= 0.0 -> "PENDING"
            balanceDue <= 0.0 -> "PAID"
            else -> "PARTIAL"
        }

        val revenueExGst = totalBill - gstAmount
        val netProfit = revenueExGst - max(0.0, totalExpenses)

        return FareBreakdown(
            actualKm = actualKm,
            billingKm = billingKm,
            baseFare = baseFare,
            extraKm = extraKm,
            extraKmCharge = extraKmCharge,
            extraHourCharge = extraHourCharge,
            driverBatta = driverBatta,
            nightHaltCharge = nightHalt,
            waitingCharge = waiting,
            discount = discount,
            taxableSubtotal = taxableSubtotal,
            gstAmount = gstAmount,
            tollParkingBilled = tollParking,
            permitBilled = permit,
            totalBill = totalBill,
            totalPaid = safePaid,
            balanceDue = balanceDue,
            paymentStatus = paymentStatus,
            totalExpenses = max(0.0, totalExpenses),
            revenueExGst = revenueExGst,
            netProfit = netProfit
        )
    }
}
