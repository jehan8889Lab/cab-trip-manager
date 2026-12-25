package com.cabtrip.manager.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.cabtrip.manager.data.local.entity.BusinessProfile
import com.cabtrip.manager.data.local.entity.Payment
import com.cabtrip.manager.data.local.entity.Trip
import com.cabtrip.manager.data.local.entity.TripAttachment
import com.cabtrip.manager.data.local.entity.TripExpense
import com.cabtrip.manager.data.local.entity.TripWithDetails
import com.cabtrip.manager.domain.FareCalculator
import com.cabtrip.manager.ui.theme.AmberWarning
import com.cabtrip.manager.ui.theme.GreenSuccess
import com.cabtrip.manager.ui.theme.RedError
import com.cabtrip.manager.util.Formatters
import com.cabtrip.manager.util.InvoicePdfGenerator
import com.cabtrip.manager.util.ShareHelper
import com.cabtrip.manager.util.UpiQrGenerator
import java.io.File

@Composable
fun TripDetailScreen(
    profile: BusinessProfile,
    twd: TripWithDetails,
    onUpdateTrip: (Trip) -> Unit,
    onDeleteTrip: (Trip) -> Unit,
    onAddExpense: (TripExpense) -> Unit,
    onDeleteExpense: (TripExpense) -> Unit,
    onAddPayment: (Payment) -> Unit,
    onDeletePayment: (Payment) -> Unit,
    onAddAttachment: (TripAttachment) -> Unit
) {
    val context = LocalContext.current
    val trip = twd.trip
    val paid = twd.payments.sumOf { it.amount }
    val expenses = twd.expenses.sumOf { it.amount }
    val fare = FareCalculator.calculate(trip, paid, expenses)

    var showPaymentDialog by remember { mutableStateOf(false) }
    var editingPayment by remember { mutableStateOf<Payment?>(null) }
    var showExpenseDialog by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<TripExpense?>(null) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    // Camera capture for odometer / duty slip proof
    var pendingPhotoFile by remember { mutableStateOf<File?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val file = pendingPhotoFile
        if (ok && file != null) {
            onAddAttachment(
                TripAttachment(
                    tripId = trip.id,
                    type = if (trip.endKm > trip.startKm) "END_ODO" else "START_ODO",
                    fileUri = file.absolutePath
                )
            )
            Toast.makeText(context, "Photo saved to duty slip", Toast.LENGTH_SHORT).show()
        }
    }

    // Editable duty-slip & rate override state synced to trip
    var startKm by remember(trip.id, trip.startKm) { mutableStateOf(if (trip.startKm == 0.0) "" else trip.startKm.toInt().toString()) }
    var endKm by remember(trip.id, trip.endKm) { mutableStateOf(if (trip.endKm == 0.0) "" else trip.endKm.toInt().toString()) }
    var days by remember(trip.id, trip.totalDays) { mutableStateOf(trip.totalDays.toString()) }
    var extraHrs by remember(trip.id, trip.extraHours) { mutableStateOf(trip.extraHours.toString()) }

    var baseFare by remember(trip.id, trip.rateBaseFare) { mutableStateOf(trip.rateBaseFare.toInt().toString()) }
    var incKm by remember(trip.id, trip.rateIncludedKm) { mutableStateOf(trip.rateIncludedKm.toInt().toString()) }
    var incHrs by remember(trip.id, trip.rateIncludedHours) { mutableStateOf(trip.rateIncludedHours.toInt().toString()) }
    var extraKmRate by remember(trip.id, trip.rateExtraKm) { mutableStateOf(trip.rateExtraKm.toString()) }
    var extraHrRate by remember(trip.id, trip.rateExtraHour) { mutableStateOf(trip.rateExtraHour.toInt().toString()) }
    var minKmDay by remember(trip.id, trip.rateMinKmPerDay) { mutableStateOf(trip.rateMinKmPerDay.toInt().toString()) }
    var battaDay by remember(trip.id, trip.rateBattaPerDay) { mutableStateOf(trip.rateBattaPerDay.toInt().toString()) }

    var waiting by remember(trip.id, trip.waitingCharge) { mutableStateOf(trip.waitingCharge.toInt().toString()) }
    var toll by remember(trip.id, trip.tollParkingBilled) { mutableStateOf(trip.tollParkingBilled.toInt().toString()) }
    var permit by remember(trip.id, trip.permitBilled) { mutableStateOf(trip.permitBilled.toInt().toString()) }
    var nightHalt by remember(trip.id, trip.nightHaltCharge) { mutableStateOf(trip.nightHaltCharge.toInt().toString()) }
    var discount by remember(trip.id, trip.discount) { mutableStateOf(trip.discount.toInt().toString()) }
    var gstPct by remember(trip.id, trip.gstPct) { mutableStateOf(trip.gstPct.toString()) }

    val isOutstation = trip.tripType.equals("Outstation", ignoreCase = true)
    val previewTrip = trip.copy(
        startKm = startKm.toDoubleOrNull() ?: 0.0,
        endKm = endKm.toDoubleOrNull() ?: 0.0,
        totalDays = (days.toIntOrNull() ?: 1).coerceAtLeast(1),
        extraHours = (extraHrs.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
        rateBaseFare = (baseFare.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
        rateIncludedKm = (incKm.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
        rateIncludedHours = (incHrs.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
        rateExtraKm = (extraKmRate.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
        rateExtraHour = (extraHrRate.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
        rateMinKmPerDay = (minKmDay.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
        rateBattaPerDay = (battaDay.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
        waitingCharge = (waiting.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
        tollParkingBilled = (toll.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
        permitBilled = (permit.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
        nightHaltCharge = (nightHalt.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
        discount = (discount.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
        gstPct = (gstPct.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    )
    val previewFare = FareCalculator.calculate(previewTrip, paid, expenses)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header & Quick Actions
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(twd.customer?.name ?: "Walk-in", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(twd.customer?.phone.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${trip.pickupAddress} → ${trip.dropAddress}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "${twd.vehicle?.vehicleNo ?: "Unassigned"} • ${twd.driver?.name ?: "Unassigned"} • ${trip.scheduledStart}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete trip", tint = RedError)
                        }
                    }

                    // Status selector chips
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("CONFIRMED", "ONGOING", "COMPLETED", "CANCELLED").forEach { st ->
                            FilterChip(
                                selected = trip.status == st,
                                onClick = { onUpdateTrip(trip.copy(status = st)) },
                                label = { Text(st.take(5), style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    // Action buttons
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            onClick = { ShareHelper.dialPhone(context, twd.customer?.phone.orEmpty()) }
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("Call")
                        }
                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                ShareHelper.shareWhatsAppText(
                                    context,
                                    twd.customer?.phone.orEmpty(),
                                    ShareHelper.buildTripWhatsAppText(profile, twd)
                                )
                            }
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("WhatsApp")
                        }
                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            onClick = { ShareHelper.openMapsRoute(context, trip.pickupAddress, trip.dropAddress) }
                        ) {
                            Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("Maps")
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val file = InvoicePdfGenerator.generateInvoicePdf(context, profile, twd)
                                ShareHelper.shareFile(context, file, "application/pdf", "Share Invoice PDF")
                            }
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("PDF Invoice")
                        }
                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            onClick = { showQrDialog = true }
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("UPI QR")
                        }
                    }
                }
            }
        }

        // Duty Slip, Odometer & Editable Charges
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Duty Slip & Odometer", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        TextButton(onClick = {
                            val dir = File(context.filesDir, "photos").apply { mkdirs() }
                            val file = File(dir, "odo_${trip.id}_${System.currentTimeMillis()}.jpg")
                            pendingPhotoFile = file
                            val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                            cameraLauncher.launch(uri)
                        }) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("Photo (${twd.attachments.size})")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("Start KM", startKm, { startKm = it }, Modifier.weight(1f))
                        NumField("End KM", endKm, { endKm = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("Total Days", days, { days = it }, Modifier.weight(1f))
                        NumField("Extra Hrs", extraHrs, { extraHrs = it }, Modifier.weight(1f))
                    }

                    HorizontalDivider()
                    Text("Editable Rates & Charges", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    if (!isOutstation) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NumField("Base Package ₹", baseFare, { baseFare = it }, Modifier.weight(1f))
                            NumField("Incl. KM", incKm, { incKm = it }, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NumField("Incl. Hrs", incHrs, { incHrs = it }, Modifier.weight(1f))
                            NumField("Extra KM Rate ₹", extraKmRate, { extraKmRate = it }, Modifier.weight(1f))
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NumField("Rate / KM ₹", extraKmRate, { extraKmRate = it }, Modifier.weight(1f))
                            NumField("Min KM / Day", minKmDay, { minKmDay = it }, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NumField("Batta / Day ₹", battaDay, { battaDay = it }, Modifier.weight(1f))
                            NumField("Extra Hr Rate ₹", extraHrRate, { extraHrRate = it }, Modifier.weight(1f))
                        }
                    }
                    if (!isOutstation) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NumField("Extra Hr Rate ₹", extraHrRate, { extraHrRate = it }, Modifier.weight(1f))
                            NumField("Waiting ₹", waiting, { waiting = it }, Modifier.weight(1f))
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NumField("Waiting ₹", waiting, { waiting = it }, Modifier.weight(1f))
                            NumField("Night Halt ₹", nightHalt, { nightHalt = it }, Modifier.weight(1f))
                        }
                    }
                    if (!isOutstation) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NumField("Night Halt ₹", nightHalt, { nightHalt = it }, Modifier.weight(1f))
                            NumField("Toll/Park ₹", toll, { toll = it }, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NumField("Permit ₹", permit, { permit = it }, Modifier.weight(1f))
                            NumField("Discount ₹", discount, { discount = it }, Modifier.weight(1f))
                        }
                        NumField("GST %", gstPct, { gstPct = it }, Modifier.fillMaxWidth())
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NumField("Toll/Park ₹", toll, { toll = it }, Modifier.weight(1f))
                            NumField("Permit ₹", permit, { permit = it }, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NumField("Discount ₹", discount, { discount = it }, Modifier.weight(1f))
                            NumField("GST %", gstPct, { gstPct = it }, Modifier.weight(1f))
                        }
                    }

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (previewTrip.endKm < previewTrip.startKm) {
                                Toast.makeText(context, "End KM cannot be less than Start KM", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            onUpdateTrip(previewTrip)
                            Toast.makeText(context, "Charges recalculated & saved", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text("Save & Recalculate Fare")
                    }

                    HorizontalDivider()
                    FareLine("Actual KM / Billing KM", "${previewFare.actualKm.toInt()} km / ${previewFare.billingKm.toInt()} km")
                    FareLine("Base Fare", Formatters.formatInr(previewFare.baseFare))
                    if (previewFare.extraKmCharge > 0) FareLine("Extra KM (${previewFare.extraKm.toInt()} km)", Formatters.formatInr(previewFare.extraKmCharge))
                    if (previewFare.extraHourCharge > 0) FareLine("Extra Hours", Formatters.formatInr(previewFare.extraHourCharge))
                    if (previewFare.driverBatta > 0) FareLine("Driver Batta", Formatters.formatInr(previewFare.driverBatta))
                    if (previewFare.waitingCharge > 0) FareLine("Waiting Charge", Formatters.formatInr(previewFare.waitingCharge))
                    if (previewFare.nightHaltCharge > 0) FareLine("Night Halt", Formatters.formatInr(previewFare.nightHaltCharge))
                    if (previewFare.discount > 0) FareLine("Discount", "-${Formatters.formatInr(previewFare.discount)}")
                    FareLine("GST (${previewTrip.gstPct}%)", Formatters.formatInr(previewFare.gstAmount))
                    if (previewFare.tollParkingBilled + previewFare.permitBilled > 0) {
                        FareLine("Toll, Parking & Permit", Formatters.formatInr(previewFare.tollParkingBilled + previewFare.permitBilled))
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Bill", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(Formatters.formatInr(previewFare.totalBill), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Payments
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Payments (${fare.paymentStatus})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { editingPayment = null; showPaymentDialog = true }) { Text("+ Add") }
                    }
                    if (twd.payments.isEmpty()) {
                        Text("No payments recorded yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        twd.payments.forEach { p ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${Formatters.formatInr(p.amount)} • ${p.mode} ${p.referenceNo}",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { editingPayment = p; showPaymentDialog = true },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit payment", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = { onDeletePayment(p) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete payment", tint = RedError, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Paid: ${Formatters.formatInr(fare.totalPaid)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Balance: ${Formatters.formatInr(fare.balanceDue)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (fare.balanceDue > 0) AmberWarning else GreenSuccess
                        )
                    }
                }
            }
        }

        // Expenses & Profit
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Trip Expenses", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { editingExpense = null; showExpenseDialog = true }) { Text("+ Add") }
                    }
                    if (twd.expenses.isEmpty()) {
                        Text("No expenses recorded yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        twd.expenses.forEach { e ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${e.category} • ${e.note.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                Text(Formatters.formatInr(e.amount), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                IconButton(
                                    onClick = { editingExpense = e; showExpenseDialog = true },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit expense", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = { onDeleteExpense(e) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete expense", tint = RedError, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Expenses: ${Formatters.formatInr(fare.totalExpenses)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Net Profit: ${Formatters.formatInr(fare.netProfit)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (fare.netProfit >= 0) GreenSuccess else RedError
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showPaymentDialog) {
        val current = editingPayment
        AddPaymentDialog(
            initialPayment = current,
            defaultAmount = if (current != null) current.amount.toInt().toString() else if (fare.balanceDue > 0) fare.balanceDue.toInt().toString() else "",
            onDismiss = { showPaymentDialog = false; editingPayment = null },
            onSave = { amt, mode, ref ->
                onAddPayment(
                    (current ?: Payment(tripId = trip.id, amount = amt, mode = mode)).copy(
                        amount = amt,
                        mode = mode,
                        referenceNo = ref
                    )
                )
                showPaymentDialog = false
                editingPayment = null
            }
        )
    }

    if (showExpenseDialog) {
        val current = editingExpense
        AddExpenseDialog(
            initialExpense = current,
            onDismiss = { showExpenseDialog = false; editingExpense = null },
            onSave = { cat, amt, note ->
                onAddExpense(
                    (current ?: TripExpense(tripId = trip.id, category = cat, amount = amt)).copy(
                        category = cat,
                        amount = amt,
                        note = note
                    )
                )
                showExpenseDialog = false
                editingExpense = null
            }
        )
    }

    if (showQrDialog) {
        val amount = if (fare.balanceDue > 0) fare.balanceDue else fare.totalBill
        val upiUri = UpiQrGenerator.buildUpiUri(profile.upiId, profile.businessName, amount, trip.invoiceNo)
        val bitmap = remember(upiUri) { UpiQrGenerator.generateQrBitmap(upiUri, 512) }
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = { Text("Scan to Pay via UPI") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    if (profile.upiId.isBlank()) {
                        Text("Set your UPI ID in Settings to generate a live QR code.")
                    } else if (bitmap != null) {
                        Image(bitmap = bitmap.asImageBitmap(), contentDescription = "UPI QR", modifier = Modifier.size(220.dp))
                        Spacer(Modifier.height(8.dp))
                        Text(profile.upiId, style = MaterialTheme.typography.bodySmall)
                        Text(Formatters.formatInr(amount), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showQrDialog = false }) { Text("Close") } }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete ${trip.tripCode}?") },
            text = { Text("This will delete the trip, its expenses, and payment logs.") },
            confirmButton = {
                Button(onClick = {
                    showDeleteConfirm = false
                    onDeleteTrip(trip)
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun NumField(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier
    )
}

@Composable
private fun FareLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun AddPaymentDialog(
    initialPayment: Payment? = null,
    defaultAmount: String,
    onDismiss: () -> Unit,
    onSave: (Double, String, String) -> Unit
) {
    var amount by remember { mutableStateOf(defaultAmount) }
    var mode by remember { mutableStateOf(initialPayment?.mode ?: "UPI") }
    var ref by remember { mutableStateOf(initialPayment?.referenceNo ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialPayment != null) "Edit Payment" else "Record Payment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("UPI", "CASH", "CARD", "BANK").forEach { m ->
                        FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m) })
                    }
                }
                OutlinedTextField(value = ref, onValueChange = { ref = it }, label = { Text("UTR / Reference") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amount.toDoubleOrNull() ?: return@Button
                if (amt > 0) onSave(amt, mode, ref.trim())
            }) { Text(if (initialPayment != null) "Update" else "Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddExpenseDialog(
    initialExpense: TripExpense? = null,
    onDismiss: () -> Unit,
    onSave: (String, Double, String) -> Unit
) {
    val cats = listOf("FUEL", "TOLL", "PARKING", "PERMIT", "BATTA", "COMMISSION", "VENDOR_PAYOUT", "REPAIR", "OTHER")
    var category by remember { mutableStateOf(initialExpense?.category ?: "FUEL") }
    var amount by remember { mutableStateOf(initialExpense?.amount?.toInt()?.toString() ?: "") }
    var note by remember { mutableStateOf(initialExpense?.note ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialExpense != null) "Edit Trip Expense" else "Add Trip Expense") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SimplePicker(
                    label = "Category",
                    options = cats,
                    selected = category,
                    optionLabel = { it },
                    onSelect = { category = it }
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note / Liters") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amount.toDoubleOrNull() ?: return@Button
                if (amt > 0) onSave(category, amt, note.trim())
            }) { Text(if (initialExpense != null) "Update" else "Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
