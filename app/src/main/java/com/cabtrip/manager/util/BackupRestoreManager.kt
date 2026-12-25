package com.cabtrip.manager.util

import android.content.Context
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
import com.cabtrip.manager.data.repository.CabTripRepository
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate

/**
 * Offline JSON backup & restore of all Room tables (zero cloud server required).
 * Users can save/share the backup file directly to Google Drive or WhatsApp.
 */
object BackupRestoreManager {

    suspend fun exportBackupFile(context: Context, repo: CabTripRepository): File {
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val p = repo.getProfile()
        root.put("businessProfile", JSONObject().apply {
            put("businessName", p.businessName)
            put("ownerName", p.ownerName)
            put("phone", p.phone)
            put("email", p.email)
            put("address", p.address)
            put("gstin", p.gstin)
            put("upiId", p.upiId)
            put("defaultGstPct", p.defaultGstPct)
            put("invoicePrefix", p.invoicePrefix)
            put("tripPrefix", p.tripPrefix)
            put("biometricLockEnabled", p.biometricLockEnabled)
        })

        root.put("vehicles", JSONArray().apply {
            repo.getAllVehicles().forEach { v ->
                put(JSONObject().apply {
                    put("id", v.id); put("vehicleNo", v.vehicleNo); put("model", v.model)
                    put("category", v.category); put("fuelType", v.fuelType); put("isAttached", v.isAttached)
                    put("vendorName", v.vendorName); put("vendorPhone", v.vendorPhone)
                    put("insuranceExpiry", v.insuranceExpiry); put("fcExpiry", v.fcExpiry)
                    put("permitExpiry", v.permitExpiry); put("pucExpiry", v.pucExpiry)
                    put("fastagId", v.fastagId); put("isActive", v.isActive)
                })
            }
        })

        root.put("drivers", JSONArray().apply {
            repo.getAllDrivers().forEach { d ->
                put(JSONObject().apply {
                    put("id", d.id); put("name", d.name); put("phone", d.phone)
                    put("licenseNo", d.licenseNo); put("licenseExpiry", d.licenseExpiry)
                    put("badgeNo", d.badgeNo); put("defaultVehicleId", d.defaultVehicleId ?: JSONObject.NULL)
                    put("payType", d.payType); put("commissionPct", d.commissionPct); put("isActive", d.isActive)
                })
            }
        })

        root.put("customers", JSONArray().apply {
            repo.getAllCustomers().forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id); put("name", c.name); put("phone", c.phone); put("email", c.email)
                    put("companyName", c.companyName); put("gstin", c.gstin)
                    put("billingAddress", c.billingAddress); put("isCorporate", c.isCorporate)
                })
            }
        })

        root.put("rateCards", JSONArray().apply {
            repo.getAllRateCards().forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id); put("cabCategory", r.cabCategory); put("tripType", r.tripType)
                    put("baseFare", r.baseFare); put("includedKm", r.includedKm); put("includedHours", r.includedHours)
                    put("extraKmRate", r.extraKmRate); put("extraHourRate", r.extraHourRate)
                    put("minKmPerDay", r.minKmPerDay); put("driverBattaPerDay", r.driverBattaPerDay)
                    put("nightHaltRate", r.nightHaltRate)
                })
            }
        })

        root.put("trips", JSONArray().apply {
            repo.getAllTripsWithDetails().forEach { twd ->
                val t = twd.trip
                put(JSONObject().apply {
                    put("id", t.id); put("tripCode", t.tripCode); put("invoiceNo", t.invoiceNo)
                    put("tripType", t.tripType); put("status", t.status); put("bookingSource", t.bookingSource)
                    put("customerId", t.customerId); put("vehicleId", t.vehicleId ?: JSONObject.NULL)
                    put("driverId", t.driverId ?: JSONObject.NULL)
                    put("pickupAddress", t.pickupAddress); put("dropAddress", t.dropAddress); put("viaStops", t.viaStops)
                    put("scheduledStart", t.scheduledStart); put("actualStart", t.actualStart); put("actualEnd", t.actualEnd)
                    put("totalDays", t.totalDays); put("extraHours", t.extraHours)
                    put("startKm", t.startKm); put("endKm", t.endKm)
                    put("rateBaseFare", t.rateBaseFare); put("rateIncludedKm", t.rateIncludedKm)
                    put("rateIncludedHours", t.rateIncludedHours); put("rateExtraKm", t.rateExtraKm)
                    put("rateExtraHour", t.rateExtraHour); put("rateMinKmPerDay", t.rateMinKmPerDay)
                    put("rateBattaPerDay", t.rateBattaPerDay)
                    put("nightHaltCharge", t.nightHaltCharge); put("waitingCharge", t.waitingCharge)
                    put("tollParkingBilled", t.tollParkingBilled); put("permitBilled", t.permitBilled)
                    put("discount", t.discount); put("gstPct", t.gstPct)
                    put("totalBill", t.totalBill); put("totalPaid", t.totalPaid); put("balanceDue", t.balanceDue)
                    put("paymentStatus", t.paymentStatus); put("notes", t.notes)
                    put("createdAt", t.createdAt); put("updatedAt", t.updatedAt)
                    put("expenses", JSONArray().apply {
                        twd.expenses.forEach { e ->
                            put(JSONObject().apply {
                                put("id", e.id); put("tripId", e.tripId); put("category", e.category)
                                put("amount", e.amount); put("liters", e.liters ?: JSONObject.NULL)
                                put("note", e.note); put("receiptPhotoUri", e.receiptPhotoUri ?: JSONObject.NULL)
                                put("expenseDate", e.expenseDate)
                            })
                        }
                    })
                    put("payments", JSONArray().apply {
                        twd.payments.forEach { pay ->
                            put(JSONObject().apply {
                                put("id", pay.id); put("tripId", pay.tripId); put("amount", pay.amount)
                                put("mode", pay.mode); put("referenceNo", pay.referenceNo); put("paidAt", pay.paidAt)
                            })
                        }
                    })
                    put("attachments", JSONArray().apply {
                        twd.attachments.forEach { a ->
                            put(JSONObject().apply {
                                put("id", a.id); put("tripId", a.tripId); put("type", a.type)
                                put("fileUri", a.fileUri); put("capturedAt", a.capturedAt)
                            })
                        }
                    })
                })
            }
        })

        val dir = File(context.filesDir, "backups").apply { mkdirs() }
        val file = File(dir, "cabtrip_backup_${LocalDate.now()}.json")
        file.writeText(root.toString(2))
        return file
    }

    suspend fun restoreFromJson(jsonText: String, repo: CabTripRepository) {
        val root = JSONObject(jsonText)
        val bp = root.getJSONObject("businessProfile")
        val profile = BusinessProfile(
            id = 1,
            businessName = bp.optString("businessName", "My Cab Travels"),
            ownerName = bp.optString("ownerName", ""),
            phone = bp.optString("phone", ""),
            email = bp.optString("email", ""),
            address = bp.optString("address", ""),
            gstin = bp.optString("gstin", ""),
            upiId = bp.optString("upiId", ""),
            defaultGstPct = bp.optDouble("defaultGstPct", 5.0),
            invoicePrefix = bp.optString("invoicePrefix", "INV"),
            tripPrefix = bp.optString("tripPrefix", "TRP"),
            biometricLockEnabled = bp.optBoolean("biometricLockEnabled", false)
        )

        val vehicles = mutableListOf<Vehicle>()
        val vArr = root.optJSONArray("vehicles") ?: JSONArray()
        for (i in 0 until vArr.length()) {
            val o = vArr.getJSONObject(i)
            vehicles += Vehicle(
                id = o.optLong("id"), vehicleNo = o.getString("vehicleNo"), model = o.optString("model"),
                category = o.optString("category", "Sedan"), fuelType = o.optString("fuelType", "Diesel"),
                isAttached = o.optBoolean("isAttached"), vendorName = o.optString("vendorName"),
                vendorPhone = o.optString("vendorPhone"), insuranceExpiry = o.optString("insuranceExpiry"),
                fcExpiry = o.optString("fcExpiry"), permitExpiry = o.optString("permitExpiry"),
                pucExpiry = o.optString("pucExpiry"), fastagId = o.optString("fastagId"),
                isActive = o.optBoolean("isActive", true)
            )
        }

        val drivers = mutableListOf<Driver>()
        val dArr = root.optJSONArray("drivers") ?: JSONArray()
        for (i in 0 until dArr.length()) {
            val o = dArr.getJSONObject(i)
            drivers += Driver(
                id = o.optLong("id"), name = o.getString("name"), phone = o.optString("phone"),
                licenseNo = o.optString("licenseNo"), licenseExpiry = o.optString("licenseExpiry"),
                badgeNo = o.optString("badgeNo"),
                defaultVehicleId = if (o.isNull("defaultVehicleId")) null else o.optLong("defaultVehicleId"),
                payType = o.optString("payType", "SALARY"), commissionPct = o.optDouble("commissionPct", 0.0),
                isActive = o.optBoolean("isActive", true)
            )
        }

        val customers = mutableListOf<Customer>()
        val cArr = root.optJSONArray("customers") ?: JSONArray()
        for (i in 0 until cArr.length()) {
            val o = cArr.getJSONObject(i)
            customers += Customer(
                id = o.optLong("id"), name = o.getString("name"), phone = o.optString("phone"),
                email = o.optString("email"), companyName = o.optString("companyName"),
                gstin = o.optString("gstin"), billingAddress = o.optString("billingAddress"),
                isCorporate = o.optBoolean("isCorporate")
            )
        }

        val rateCards = mutableListOf<RateCard>()
        val rArr = root.optJSONArray("rateCards") ?: JSONArray()
        for (i in 0 until rArr.length()) {
            val o = rArr.getJSONObject(i)
            rateCards += RateCard(
                id = o.optLong("id"), cabCategory = o.optString("cabCategory"), tripType = o.optString("tripType"),
                baseFare = o.optDouble("baseFare", 0.0), includedKm = o.optDouble("includedKm", 0.0),
                includedHours = o.optDouble("includedHours", 0.0), extraKmRate = o.optDouble("extraKmRate", 0.0),
                extraHourRate = o.optDouble("extraHourRate", 0.0), minKmPerDay = o.optDouble("minKmPerDay", 0.0),
                driverBattaPerDay = o.optDouble("driverBattaPerDay", 0.0), nightHaltRate = o.optDouble("nightHaltRate", 0.0)
            )
        }

        val trips = mutableListOf<TripWithDetails>()
        val tArr = root.optJSONArray("trips") ?: JSONArray()
        for (i in 0 until tArr.length()) {
            val o = tArr.getJSONObject(i)
            val trip = Trip(
                id = o.optLong("id"), tripCode = o.getString("tripCode"), invoiceNo = o.optString("invoiceNo"),
                tripType = o.optString("tripType"), status = o.optString("status", "CONFIRMED"),
                bookingSource = o.optString("bookingSource", "Direct"), customerId = o.optLong("customerId"),
                vehicleId = if (o.isNull("vehicleId")) null else o.optLong("vehicleId"),
                driverId = if (o.isNull("driverId")) null else o.optLong("driverId"),
                pickupAddress = o.optString("pickupAddress"), dropAddress = o.optString("dropAddress"),
                viaStops = o.optString("viaStops"), scheduledStart = o.optString("scheduledStart"),
                actualStart = o.optString("actualStart"), actualEnd = o.optString("actualEnd"),
                totalDays = o.optInt("totalDays", 1), extraHours = o.optDouble("extraHours", 0.0),
                startKm = o.optDouble("startKm", 0.0), endKm = o.optDouble("endKm", 0.0),
                rateBaseFare = o.optDouble("rateBaseFare", 0.0), rateIncludedKm = o.optDouble("rateIncludedKm", 0.0),
                rateIncludedHours = o.optDouble("rateIncludedHours", 0.0), rateExtraKm = o.optDouble("rateExtraKm", 0.0),
                rateExtraHour = o.optDouble("rateExtraHour", 0.0), rateMinKmPerDay = o.optDouble("rateMinKmPerDay", 0.0),
                rateBattaPerDay = o.optDouble("rateBattaPerDay", 0.0),
                nightHaltCharge = o.optDouble("nightHaltCharge", 0.0), waitingCharge = o.optDouble("waitingCharge", 0.0),
                tollParkingBilled = o.optDouble("tollParkingBilled", 0.0), permitBilled = o.optDouble("permitBilled", 0.0),
                discount = o.optDouble("discount", 0.0), gstPct = o.optDouble("gstPct", 5.0),
                totalBill = o.optDouble("totalBill", 0.0), totalPaid = o.optDouble("totalPaid", 0.0),
                balanceDue = o.optDouble("balanceDue", 0.0), paymentStatus = o.optString("paymentStatus", "PENDING"),
                notes = o.optString("notes"), createdAt = o.optLong("createdAt"), updatedAt = o.optLong("updatedAt")
            )
            val exps = mutableListOf<TripExpense>()
            val eArr = o.optJSONArray("expenses") ?: JSONArray()
            for (j in 0 until eArr.length()) {
                val e = eArr.getJSONObject(j)
                exps += TripExpense(
                    id = e.optLong("id"), tripId = e.optLong("tripId"), category = e.optString("category"),
                    amount = e.optDouble("amount", 0.0),
                    liters = if (e.isNull("liters")) null else e.optDouble("liters"),
                    note = e.optString("note"),
                    receiptPhotoUri = if (e.isNull("receiptPhotoUri")) null else e.optString("receiptPhotoUri"),
                    expenseDate = e.optLong("expenseDate")
                )
            }
            val pays = mutableListOf<Payment>()
            val pArr = o.optJSONArray("payments") ?: JSONArray()
            for (j in 0 until pArr.length()) {
                val pay = pArr.getJSONObject(j)
                pays += Payment(
                    id = pay.optLong("id"), tripId = pay.optLong("tripId"), amount = pay.optDouble("amount", 0.0),
                    mode = pay.optString("mode"), referenceNo = pay.optString("referenceNo"),
                    paidAt = pay.optLong("paidAt")
                )
            }
            val atts = mutableListOf<TripAttachment>()
            val aArr = o.optJSONArray("attachments") ?: JSONArray()
            for (j in 0 until aArr.length()) {
                val a = aArr.getJSONObject(j)
                atts += TripAttachment(
                    id = a.optLong("id"), tripId = a.optLong("tripId"), type = a.optString("type"),
                    fileUri = a.optString("fileUri"), capturedAt = a.optLong("capturedAt")
                )
            }
            trips += TripWithDetails(trip, null, null, null, exps, pays, atts)
        }

        repo.restoreFullSnapshot(profile, vehicles, drivers, customers, rateCards, trips)
    }
}
