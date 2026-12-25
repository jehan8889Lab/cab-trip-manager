package com.cabtrip.manager.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.cabtrip.manager.data.local.dao.BusinessProfileDao
import com.cabtrip.manager.data.local.dao.CustomerDao
import com.cabtrip.manager.data.local.dao.DriverDao
import com.cabtrip.manager.data.local.dao.RateCardDao
import com.cabtrip.manager.data.local.dao.TripDao
import com.cabtrip.manager.data.local.dao.VehicleDao
import com.cabtrip.manager.data.local.entity.BusinessProfile
import com.cabtrip.manager.data.local.entity.Customer
import com.cabtrip.manager.data.local.entity.Driver
import com.cabtrip.manager.data.local.entity.Payment
import com.cabtrip.manager.data.local.entity.RateCard
import com.cabtrip.manager.data.local.entity.Trip
import com.cabtrip.manager.data.local.entity.TripAttachment
import com.cabtrip.manager.data.local.entity.TripExpense
import com.cabtrip.manager.data.local.entity.Vehicle
import com.cabtrip.manager.domain.FareCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        BusinessProfile::class,
        Vehicle::class,
        Driver::class,
        Customer::class,
        RateCard::class,
        Trip::class,
        TripExpense::class,
        Payment::class,
        TripAttachment::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun businessProfileDao(): BusinessProfileDao
    abstract fun vehicleDao(): VehicleDao
    abstract fun driverDao(): DriverDao
    abstract fun customerDao(): CustomerDao
    abstract fun rateCardDao(): RateCardDao
    abstract fun tripDao(): TripDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "cab_trip_manager.db"
            ).addCallback(object : Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    scope.launch {
                        INSTANCE?.let { seedInitialData(it) }
                    }
                }
            }).build()
        }

        private suspend fun seedInitialData(db: AppDatabase) {
            db.businessProfileDao().upsert(
                BusinessProfile(
                    id = 1,
                    businessName = "Sri Balaji Travels",
                    ownerName = "Owner",
                    phone = "+91 98401 22334",
                    address = "14, Anna Salai, Chennai - 600002",
                    gstin = "33ABCDE1234F1Z5",
                    upiId = "sribalajitravels@upi",
                    defaultGstPct = 5.0
                )
            )

            val v1 = db.vehicleDao().upsert(
                Vehicle(
                    vehicleNo = "TN 09 CK 4521",
                    model = "Toyota Innova Crysta",
                    category = "SUV",
                    fuelType = "Diesel",
                    insuranceExpiry = "2027-01-12",
                    fcExpiry = "2027-08-20",
                    permitExpiry = "2027-06-15",
                    pucExpiry = "2027-03-04",
                    fastagId = "FT-992104"
                )
            )
            val v2 = db.vehicleDao().upsert(
                Vehicle(
                    vehicleNo = "TN 01 BZ 8834",
                    model = "Maruti Dzire",
                    category = "Sedan",
                    fuelType = "CNG/Petrol",
                    insuranceExpiry = "2027-05-18",
                    fcExpiry = "2027-11-10",
                    permitExpiry = "2027-04-30",
                    pucExpiry = "2027-01-03",
                    fastagId = "FT-445120"
                )
            )

            val d1 = db.driverDao().upsert(
                Driver(
                    name = "Murugan S",
                    phone = "9840011223",
                    licenseNo = "TN092018004512",
                    licenseExpiry = "2027-01-08",
                    defaultVehicleId = v1,
                    payType = "COMMISSION",
                    commissionPct = 12.0
                )
            )
            val d2 = db.driverDao().upsert(
                Driver(
                    name = "Suresh K",
                    phone = "9790144556",
                    licenseNo = "TN012016009811",
                    licenseExpiry = "2028-09-14",
                    defaultVehicleId = v2,
                    payType = "SALARY"
                )
            )

            val c1 = db.customerDao().upsert(
                Customer(
                    name = "Rajesh Nair",
                    phone = "9841055667",
                    companyName = "Zoho Corp",
                    gstin = "33AABCU9603R1ZM",
                    isCorporate = true
                )
            )
            val c2 = db.customerDao().upsert(
                Customer(
                    name = "Meena Sundaram",
                    phone = "9444077889"
                )
            )

            // Default Cab Rental rate templates
            db.rateCardDao().upsert(
                RateCard(
                    cabCategory = "Sedan",
                    tripType = "Local 8hr/80km",
                    baseFare = 1800.0,
                    includedKm = 80.0,
                    includedHours = 8.0,
                    extraKmRate = 14.0,
                    extraHourRate = 150.0,
                    nightHaltRate = 300.0
                )
            )
            db.rateCardDao().upsert(
                RateCard(
                    cabCategory = "Sedan",
                    tripType = "Airport Drop",
                    baseFare = 950.0,
                    includedKm = 35.0,
                    includedHours = 3.0,
                    extraKmRate = 15.0,
                    extraHourRate = 150.0
                )
            )
            db.rateCardDao().upsert(
                RateCard(
                    cabCategory = "Sedan",
                    tripType = "Outstation",
                    extraKmRate = 14.0,
                    minKmPerDay = 300.0,
                    driverBattaPerDay = 400.0,
                    nightHaltRate = 400.0
                )
            )
            db.rateCardDao().upsert(
                RateCard(
                    cabCategory = "SUV",
                    tripType = "Local 8hr/80km",
                    baseFare = 2800.0,
                    includedKm = 80.0,
                    includedHours = 8.0,
                    extraKmRate = 20.0,
                    extraHourRate = 220.0,
                    nightHaltRate = 400.0
                )
            )
            db.rateCardDao().upsert(
                RateCard(
                    cabCategory = "SUV",
                    tripType = "Outstation",
                    extraKmRate = 20.0,
                    minKmPerDay = 300.0,
                    driverBattaPerDay = 500.0,
                    nightHaltRate = 500.0
                )
            )

            val rawTrip = Trip(
                tripCode = "TRP-2026-0001",
                invoiceNo = "INV-0001",
                tripType = "Outstation",
                status = "ONGOING",
                customerId = c1,
                vehicleId = v1,
                driverId = d1,
                pickupAddress = "T. Nagar, Chennai",
                dropAddress = "Pondicherry (Round Trip)",
                viaStops = "Mahabalipuram",
                scheduledStart = "2026-12-25 07:00",
                totalDays = 2,
                startKm = 48210.0,
                endKm = 48590.0,
                rateExtraKm = 20.0,
                rateMinKmPerDay = 300.0,
                rateBattaPerDay = 500.0,
                nightHaltCharge = 500.0,
                tollParkingBilled = 340.0,
                permitBilled = 500.0,
                gstPct = 5.0,
                notes = "Corporate trip — send GST invoice."
            )
            val b1 = FareCalculator.calculate(rawTrip, paidAmount = 5000.0, totalExpenses = 5240.0)
            val t1 = db.tripDao().insertTrip(
                rawTrip.copy(
                    totalBill = b1.totalBill,
                    totalPaid = b1.totalPaid,
                    balanceDue = b1.balanceDue,
                    paymentStatus = b1.paymentStatus
                )
            )
            db.tripDao().insertExpense(TripExpense(tripId = t1, category = "FUEL", amount = 3400.0, liters = 36.0, note = "Diesel 36L"))
            db.tripDao().insertExpense(TripExpense(tripId = t1, category = "TOLL", amount = 340.0, note = "ECR FASTag"))
            db.tripDao().insertExpense(TripExpense(tripId = t1, category = "PERMIT", amount = 500.0, note = "PY Entry"))
            db.tripDao().insertExpense(TripExpense(tripId = t1, category = "BATTA", amount = 1000.0, note = "2 days driver"))
            db.tripDao().insertPayment(Payment(tripId = t1, amount = 5000.0, mode = "UPI", referenceNo = "ADV-UPI"))

            val rawTrip2 = Trip(
                tripCode = "TRP-2026-0002",
                invoiceNo = "INV-0002",
                tripType = "Airport Drop",
                status = "CONFIRMED",
                customerId = c2,
                vehicleId = v2,
                driverId = d2,
                pickupAddress = "Velachery Main Rd",
                dropAddress = "Chennai Airport (MAA)",
                scheduledStart = "2026-12-25 15:30",
                totalDays = 1,
                rateBaseFare = 950.0,
                rateIncludedKm = 35.0,
                rateIncludedHours = 3.0,
                rateExtraKm = 15.0,
                rateExtraHour = 150.0,
                gstPct = 5.0
            )
            val b2 = FareCalculator.calculate(rawTrip2, paidAmount = 300.0, totalExpenses = 0.0)
            val t2 = db.tripDao().insertTrip(
                rawTrip2.copy(
                    totalBill = b2.totalBill,
                    totalPaid = b2.totalPaid,
                    balanceDue = b2.balanceDue,
                    paymentStatus = b2.paymentStatus
                )
            )
            db.tripDao().insertPayment(Payment(tripId = t2, amount = 300.0, mode = "UPI", referenceNo = "ADV-02"))
        }
    }
}
