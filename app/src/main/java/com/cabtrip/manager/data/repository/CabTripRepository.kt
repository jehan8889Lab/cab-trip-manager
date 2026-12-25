package com.cabtrip.manager.data.repository

import com.cabtrip.manager.data.local.AppDatabase
import com.cabtrip.manager.data.local.entity.BusinessProfile
import com.cabtrip.manager.data.local.entity.Customer
import com.cabtrip.manager.data.local.entity.Driver
import com.cabtrip.manager.data.local.entity.Payment
import com.cabtrip.manager.data.local.entity.RateCard
import com.cabtrip.manager.data.local.entity.Trip
import com.cabtrip.manager.data.local.entity.TripAttachment
import com.cabtrip.manager.data.local.entity.TripExpense
import com.cabtrip.manager.data.local.entity.TripWithDetails
import com.cabtrip.manager.data.local.entity.Vehicle
import com.cabtrip.manager.domain.FareCalculator
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class CabTripRepository(private val db: AppDatabase) {

    val businessProfile: Flow<BusinessProfile?> = db.businessProfileDao().observeProfile()
    val vehicles: Flow<List<Vehicle>> = db.vehicleDao().observeAll()
    val drivers: Flow<List<Driver>> = db.driverDao().observeAll()
    val customers: Flow<List<Customer>> = db.customerDao().observeAll()
    val rateCards: Flow<List<RateCard>> = db.rateCardDao().observeAll()
    val tripsWithDetails: Flow<List<TripWithDetails>> = db.tripDao().observeAllWithDetails()

    fun observeTrip(tripId: Long): Flow<TripWithDetails?> = db.tripDao().observeTripWithDetails(tripId)

    suspend fun getProfile(): BusinessProfile = db.businessProfileDao().getProfile() ?: BusinessProfile()
    suspend fun saveProfile(profile: BusinessProfile) = db.businessProfileDao().upsert(profile)

    suspend fun saveVehicle(vehicle: Vehicle): Long = db.vehicleDao().upsert(vehicle)
    suspend fun deleteVehicle(vehicle: Vehicle) = db.vehicleDao().delete(vehicle)

    suspend fun saveDriver(driver: Driver): Long = db.driverDao().upsert(driver)
    suspend fun deleteDriver(driver: Driver) = db.driverDao().delete(driver)

    suspend fun saveCustomer(customer: Customer): Long = db.customerDao().upsert(customer)
    suspend fun deleteCustomer(customer: Customer) = db.customerDao().delete(customer)

    suspend fun saveRateCard(rateCard: RateCard): Long = db.rateCardDao().upsert(rateCard)
    suspend fun deleteRateCard(rateCard: RateCard) = db.rateCardDao().delete(rateCard)

    suspend fun getAllVehicles(): List<Vehicle> = db.vehicleDao().getAll()
    suspend fun getAllDrivers(): List<Driver> = db.driverDao().getAll()
    suspend fun getAllCustomers(): List<Customer> = db.customerDao().getAll()
    suspend fun getAllRateCards(): List<RateCard> = db.rateCardDao().getAll()
    suspend fun getAllTripsWithDetails(): List<TripWithDetails> = db.tripDao().getAllWithDetails()

    suspend fun createTrip(trip: Trip, advanceAmount: Double = 0.0, advanceMode: String = "UPI"): Long {
        val profile = getProfile()
        val seq = db.tripDao().countTrips() + 1
        val year = LocalDate.now().year
        val code = if (trip.tripCode.isBlank()) "${profile.tripPrefix}-$year-${seq.toString().padStart(4, '0')}" else trip.tripCode
        val inv = if (trip.invoiceNo.isBlank()) "${profile.invoicePrefix}-${seq.toString().padStart(4, '0')}" else trip.invoiceNo

        val breakdown = FareCalculator.calculate(trip, paidAmount = advanceAmount, totalExpenses = 0.0)
        val tripId = db.tripDao().insertTrip(
            trip.copy(
                tripCode = code,
                invoiceNo = inv,
                totalBill = breakdown.totalBill,
                totalPaid = breakdown.totalPaid,
                balanceDue = breakdown.balanceDue,
                paymentStatus = breakdown.paymentStatus,
                updatedAt = System.currentTimeMillis()
            )
        )
        if (advanceAmount > 0.0) {
            db.tripDao().insertPayment(
                Payment(tripId = tripId, amount = advanceAmount, mode = advanceMode, referenceNo = "ADVANCE")
            )
        }
        return tripId
    }

    suspend fun updateTripAndRecalculate(trip: Trip) {
        val paid = db.tripDao().getPaymentsForTrip(trip.id).sumOf { it.amount }
        val expenses = db.tripDao().getExpensesForTrip(trip.id).sumOf { it.amount }
        val breakdown = FareCalculator.calculate(trip, paidAmount = paid, totalExpenses = expenses)
        db.tripDao().updateTrip(
            trip.copy(
                totalBill = breakdown.totalBill,
                totalPaid = breakdown.totalPaid,
                balanceDue = breakdown.balanceDue,
                paymentStatus = breakdown.paymentStatus,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteTrip(trip: Trip) = db.tripDao().deleteTrip(trip)

    suspend fun addExpense(expense: TripExpense) {
        db.tripDao().insertExpense(expense)
        db.tripDao().getTripWithDetails(expense.tripId)?.let { updateTripAndRecalculate(it.trip) }
    }

    suspend fun deleteExpense(expense: TripExpense) {
        db.tripDao().deleteExpense(expense)
        db.tripDao().getTripWithDetails(expense.tripId)?.let { updateTripAndRecalculate(it.trip) }
    }

    suspend fun addPayment(payment: Payment) {
        db.tripDao().insertPayment(payment)
        db.tripDao().getTripWithDetails(payment.tripId)?.let { updateTripAndRecalculate(it.trip) }
    }

    suspend fun deletePayment(payment: Payment) {
        db.tripDao().deletePayment(payment)
        db.tripDao().getTripWithDetails(payment.tripId)?.let { updateTripAndRecalculate(it.trip) }
    }

    suspend fun addAttachment(attachment: TripAttachment) = db.tripDao().insertAttachment(attachment)
    suspend fun deleteAttachment(attachment: TripAttachment) = db.tripDao().deleteAttachment(attachment)

    suspend fun restoreFullSnapshot(
        profile: BusinessProfile,
        vehicles: List<Vehicle>,
        drivers: List<Driver>,
        customers: List<Customer>,
        rateCards: List<RateCard>,
        tripsWithDetails: List<TripWithDetails>
    ) {
        db.tripDao().clearAllTrips()
        db.tripDao().clearAllVehicles()
        db.tripDao().clearAllDrivers()
        db.tripDao().clearAllCustomers()
        db.tripDao().clearAllRateCards()

        db.businessProfileDao().upsert(profile)
        vehicles.forEach { db.vehicleDao().upsert(it) }
        drivers.forEach { db.driverDao().upsert(it) }
        customers.forEach { db.customerDao().upsert(it) }
        rateCards.forEach { db.rateCardDao().upsert(it) }
        tripsWithDetails.forEach { twd ->
            db.tripDao().insertTrip(twd.trip)
            twd.expenses.forEach { db.tripDao().insertExpense(it) }
            twd.payments.forEach { db.tripDao().insertPayment(it) }
            twd.attachments.forEach { db.tripDao().insertAttachment(it) }
        }
    }
}
