package com.cabtrip.manager

import com.cabtrip.manager.data.local.entity.Trip
import com.cabtrip.manager.domain.FareCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class FareCalculatorTest {

    @Test
    fun outstationAppliesMinimumDailyKmAndBatta() {
        val trip = Trip(
            tripCode = "TRP-1",
            invoiceNo = "INV-1",
            tripType = "Outstation",
            customerId = 1,
            pickupAddress = "Chennai",
            dropAddress = "Pondicherry",
            scheduledStart = "2026-12-25 07:00",
            totalDays = 2,
            startKm = 10000.0,
            endKm = 10380.0, // actual 380 km < min 600 km (300 * 2)
            rateExtraKm = 20.0,
            rateMinKmPerDay = 300.0,
            rateBattaPerDay = 500.0,
            nightHaltCharge = 500.0,
            tollParkingBilled = 340.0,
            permitBilled = 500.0,
            gstPct = 5.0
        )

        val b = FareCalculator.calculate(trip, paidAmount = 5000.0, totalExpenses = 5240.0)

        assertEquals(380.0, b.actualKm, 0.01)
        assertEquals(600.0, b.billingKm, 0.01)
        assertEquals(12000.0, b.baseFare, 0.01)
        assertEquals(1000.0, b.driverBatta, 0.01)
        assertEquals(13500.0, b.taxableSubtotal, 0.01)
        assertEquals(675.0, b.gstAmount, 0.01)
        assertEquals(15015.0, b.totalBill, 0.01)
        assertEquals(10015.0, b.balanceDue, 0.01)
        assertEquals("PARTIAL", b.paymentStatus)
        assertEquals(9100.0, b.netProfit, 0.01) // (15015 - 675) - 5240
    }

    @Test
    fun localPackageChargesExtraKmAndExtraHoursWithDiscount() {
        val trip = Trip(
            tripCode = "TRP-2",
            invoiceNo = "INV-2",
            tripType = "Local 8hr/80km",
            customerId = 1,
            pickupAddress = "OMR",
            dropAddress = "Guindy",
            scheduledStart = "2026-12-25 09:00",
            totalDays = 1,
            extraHours = 2.0,
            startKm = 1000.0,
            endKm = 1112.0, // 112 km -> 32 extra km
            rateBaseFare = 1800.0,
            rateIncludedKm = 80.0,
            rateIncludedHours = 8.0,
            rateExtraKm = 14.0,
            rateExtraHour = 150.0,
            tollParkingBilled = 120.0,
            discount = 100.0,
            gstPct = 5.0
        )

        val b = FareCalculator.calculate(trip, paidAmount = 2696.0, totalExpenses = 870.0)

        assertEquals(112.0, b.actualKm, 0.01)
        assertEquals(32.0, b.extraKm, 0.01)
        assertEquals(448.0, b.extraKmCharge, 0.01)
        assertEquals(300.0, b.extraHourCharge, 0.01)
        assertEquals(2448.0, b.taxableSubtotal, 0.01)
        assertEquals(122.0, b.gstAmount, 0.01)
        assertEquals(2690.0, b.totalBill, 0.01)
        assertEquals(0.0, b.balanceDue, 0.01)
        assertEquals("PAID", b.paymentStatus)
    }

    @Test
    fun unpaidTripShowsPendingAndHandlesNegativeOdometerSafely() {
        val trip = Trip(
            tripCode = "TRP-3",
            invoiceNo = "INV-3",
            tripType = "Airport Drop",
            customerId = 1,
            pickupAddress = "A",
            dropAddress = "B",
            scheduledStart = "2026-12-25 10:00",
            startKm = 500.0,
            endKm = 400.0,
            rateBaseFare = 950.0,
            gstPct = 0.0
        )

        val b = FareCalculator.calculate(trip, paidAmount = 0.0, totalExpenses = 0.0)
        assertEquals(0.0, b.actualKm, 0.01)
        assertEquals("PENDING", b.paymentStatus)
        assertEquals(950.0, b.balanceDue, 0.01)
    }
}
