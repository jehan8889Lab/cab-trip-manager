package com.cabtrip.manager.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * Single-owner business profile used to populate PDF invoices, duty slips, and UPI QR codes.
 */
@Entity(tableName = "business_profile")
data class BusinessProfile(
    @PrimaryKey val id: Int = 1,
    val businessName: String = "My Cab Travels",
    val ownerName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val gstin: String = "",
    val upiId: String = "",
    val defaultGstPct: Double = 5.0,
    val invoicePrefix: String = "INV",
    val tripPrefix: String = "TRP",
    val biometricLockEnabled: Boolean = false
)

@Entity(
    tableName = "vehicles",
    indices = [Index(value = ["vehicleNo"], unique = true)]
)
data class Vehicle(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleNo: String,
    val model: String,
    val category: String, // Hatchback, Sedan, SUV, Innova, Tempo
    val fuelType: String = "Diesel",
    val isAttached: Boolean = false,
    val vendorName: String = "",
    val vendorPhone: String = "",
    val insuranceExpiry: String = "", // yyyy-MM-dd
    val fcExpiry: String = "",
    val permitExpiry: String = "",
    val pucExpiry: String = "",
    val fastagId: String = "",
    val isActive: Boolean = true
)

@Entity(tableName = "drivers")
data class Driver(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val licenseNo: String = "",
    val licenseExpiry: String = "", // yyyy-MM-dd
    val badgeNo: String = "",
    val defaultVehicleId: Long? = null,
    val payType: String = "SALARY", // SALARY or COMMISSION
    val commissionPct: Double = 0.0,
    val isActive: Boolean = true
)

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val email: String = "",
    val companyName: String = "",
    val gstin: String = "",
    val billingAddress: String = "",
    val isCorporate: Boolean = false
)

@Entity(tableName = "rate_cards")
data class RateCard(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cabCategory: String, // Sedan, SUV, Hatchback
    val tripType: String, // Local 8hr/80km, Airport Drop, Outstation, One-Way
    val baseFare: Double = 0.0,
    val includedKm: Double = 0.0,
    val includedHours: Double = 0.0,
    val extraKmRate: Double = 0.0,
    val extraHourRate: Double = 0.0,
    val minKmPerDay: Double = 0.0,
    val driverBattaPerDay: Double = 0.0,
    val nightHaltRate: Double = 0.0
)

/**
 * Core trip / duty slip record. Fare rates are snapshotted at booking time so later edits to
 * RateCard never mutate historical bills.
 */
@Entity(
    tableName = "trips",
    indices = [
        Index(value = ["tripCode"], unique = true),
        Index(value = ["customerId"]),
        Index(value = ["vehicleId"]),
        Index(value = ["driverId"])
    ]
)
data class Trip(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripCode: String,
    val invoiceNo: String,
    val tripType: String, // Local 8hr/80km, Airport Drop, Outstation, One-Way
    val status: String = "CONFIRMED", // CONFIRMED, ONGOING, COMPLETED, CANCELLED
    val bookingSource: String = "Direct", // Direct, Agent, Corporate, App
    val customerId: Long,
    val vehicleId: Long? = null,
    val driverId: Long? = null,
    val pickupAddress: String,
    val dropAddress: String,
    val viaStops: String = "",
    val scheduledStart: String, // yyyy-MM-dd HH:mm
    val actualStart: String = "",
    val actualEnd: String = "",
    val totalDays: Int = 1,
    val extraHours: Double = 0.0,
    val startKm: Double = 0.0,
    val endKm: Double = 0.0,
    // Rate snapshot
    val rateBaseFare: Double = 0.0,
    val rateIncludedKm: Double = 0.0,
    val rateIncludedHours: Double = 0.0,
    val rateExtraKm: Double = 0.0,
    val rateExtraHour: Double = 0.0,
    val rateMinKmPerDay: Double = 0.0,
    val rateBattaPerDay: Double = 0.0,
    // Extra billed charges
    val nightHaltCharge: Double = 0.0,
    val waitingCharge: Double = 0.0,
    val tollParkingBilled: Double = 0.0,
    val permitBilled: Double = 0.0,
    val discount: Double = 0.0,
    val gstPct: Double = 5.0,
    // Cached totals for fast list/report queries
    val totalBill: Double = 0.0,
    val totalPaid: Double = 0.0,
    val balanceDue: Double = 0.0,
    val paymentStatus: String = "PENDING", // PENDING, PARTIAL, PAID
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "trip_expenses",
    foreignKeys = [
        ForeignKey(
            entity = Trip::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["tripId"])]
)
data class TripExpense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: Long,
    val category: String, // FUEL, TOLL, PARKING, PERMIT, BATTA, COMMISSION, VENDOR_PAYOUT, REPAIR, OTHER
    val amount: Double,
    val liters: Double? = null,
    val note: String = "",
    val receiptPhotoUri: String? = null,
    val expenseDate: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = Trip::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["tripId"])]
)
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: Long,
    val amount: Double,
    val mode: String, // CASH, UPI, CARD, BANK
    val referenceNo: String = "",
    val paidAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "trip_attachments",
    foreignKeys = [
        ForeignKey(
            entity = Trip::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["tripId"])]
)
data class TripAttachment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: Long,
    val type: String, // START_ODO, END_ODO, DUTY_SLIP, RECEIPT
    val fileUri: String,
    val capturedAt: Long = System.currentTimeMillis()
)

data class TripWithDetails(
    @Embedded val trip: Trip,
    @Relation(parentColumn = "customerId", entityColumn = "id")
    val customer: Customer?,
    @Relation(parentColumn = "vehicleId", entityColumn = "id")
    val vehicle: Vehicle?,
    @Relation(parentColumn = "driverId", entityColumn = "id")
    val driver: Driver?,
    @Relation(parentColumn = "id", entityColumn = "tripId")
    val expenses: List<TripExpense>,
    @Relation(parentColumn = "id", entityColumn = "tripId")
    val payments: List<Payment>,
    @Relation(parentColumn = "id", entityColumn = "tripId")
    val attachments: List<TripAttachment>
)
