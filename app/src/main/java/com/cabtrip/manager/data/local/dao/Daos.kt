package com.cabtrip.manager.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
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
import kotlinx.coroutines.flow.Flow

@Dao
interface BusinessProfileDao {
    @Query("SELECT * FROM business_profile WHERE id = 1")
    fun observeProfile(): Flow<BusinessProfile?>

    @Query("SELECT * FROM business_profile WHERE id = 1")
    suspend fun getProfile(): BusinessProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: BusinessProfile)
}

@Dao
interface VehicleDao {
    @Query("SELECT * FROM vehicles ORDER BY isActive DESC, vehicleNo ASC")
    fun observeAll(): Flow<List<Vehicle>>

    @Query("SELECT * FROM vehicles")
    suspend fun getAll(): List<Vehicle>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(vehicle: Vehicle): Long

    @Delete
    suspend fun delete(vehicle: Vehicle)
}

@Dao
interface DriverDao {
    @Query("SELECT * FROM drivers ORDER BY isActive DESC, name ASC")
    fun observeAll(): Flow<List<Driver>>

    @Query("SELECT * FROM drivers")
    suspend fun getAll(): List<Driver>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(driver: Driver): Long

    @Delete
    suspend fun delete(driver: Driver)
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun observeAll(): Flow<List<Customer>>

    @Query("SELECT * FROM customers")
    suspend fun getAll(): List<Customer>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(customer: Customer): Long

    @Delete
    suspend fun delete(customer: Customer)
}

@Dao
interface RateCardDao {
    @Query("SELECT * FROM rate_cards ORDER BY cabCategory ASC, tripType ASC")
    fun observeAll(): Flow<List<RateCard>>

    @Query("SELECT * FROM rate_cards")
    suspend fun getAll(): List<RateCard>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rateCard: RateCard): Long

    @Delete
    suspend fun delete(rateCard: RateCard)
}

@Dao
interface TripDao {
    @Transaction
    @Query("SELECT * FROM trips ORDER BY scheduledStart DESC, id DESC")
    fun observeAllWithDetails(): Flow<List<TripWithDetails>>

    @Transaction
    @Query("SELECT * FROM trips WHERE id = :tripId")
    fun observeTripWithDetails(tripId: Long): Flow<TripWithDetails?>

    @Transaction
    @Query("SELECT * FROM trips WHERE id = :tripId")
    suspend fun getTripWithDetails(tripId: Long): TripWithDetails?

    @Transaction
    @Query("SELECT * FROM trips ORDER BY id ASC")
    suspend fun getAllWithDetails(): List<TripWithDetails>

    @Query("SELECT COUNT(*) FROM trips")
    suspend fun countTrips(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: Trip): Long

    @Update
    suspend fun updateTrip(trip: Trip)

    @Delete
    suspend fun deleteTrip(trip: Trip)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: TripExpense): Long

    @Delete
    suspend fun deleteExpense(expense: TripExpense)

    @Query("SELECT * FROM trip_expenses WHERE tripId = :tripId")
    suspend fun getExpensesForTrip(tripId: Long): List<TripExpense>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: Payment): Long

    @Delete
    suspend fun deletePayment(payment: Payment)

    @Query("SELECT * FROM payments WHERE tripId = :tripId")
    suspend fun getPaymentsForTrip(tripId: Long): List<Payment>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttachment(attachment: TripAttachment): Long

    @Delete
    suspend fun deleteAttachment(attachment: TripAttachment)

    @Query("DELETE FROM trips")
    suspend fun clearAllTrips()

    @Query("DELETE FROM vehicles")
    suspend fun clearAllVehicles()

    @Query("DELETE FROM drivers")
    suspend fun clearAllDrivers()

    @Query("DELETE FROM customers")
    suspend fun clearAllCustomers()

    @Query("DELETE FROM rate_cards")
    suspend fun clearAllRateCards()
}
