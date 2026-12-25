package com.cabtrip.manager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cabtrip.manager.data.local.entity.BusinessProfile
import com.cabtrip.manager.data.local.entity.Customer
import com.cabtrip.manager.data.local.entity.Driver
import com.cabtrip.manager.data.local.entity.RateCard
import com.cabtrip.manager.data.local.entity.Trip
import com.cabtrip.manager.data.local.entity.Vehicle
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewTripDialog(
    profile: BusinessProfile,
    customers: List<Customer>,
    vehicles: List<Vehicle>,
    drivers: List<Driver>,
    rateCards: List<RateCard>,
    onDismiss: () -> Unit,
    onCreate: (Trip, Double, String) -> Unit
) {
    var selectedCustomer by remember { mutableStateOf(customers.firstOrNull()) }
    var selectedVehicle by remember { mutableStateOf(vehicles.firstOrNull()) }
    var selectedDriver by remember { mutableStateOf(drivers.firstOrNull()) }
    var selectedRate by remember { mutableStateOf(rateCards.firstOrNull()) }

    var pickup by remember { mutableStateOf("") }
    var drop by remember { mutableStateOf("") }
    var stops by remember { mutableStateOf("") }
    var scheduledStart by remember {
        mutableStateOf(LocalDateTime.now().plusHours(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
    }
    var advanceText by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }

    // Editable charges pre-filled from the selected rate template
    var baseFareText by remember { mutableStateOf((selectedRate?.baseFare ?: 0.0).toInt().toString()) }
    var extraKmRateText by remember { mutableStateOf((selectedRate?.extraKmRate ?: 14.0).toString()) }
    var includedKmText by remember { mutableStateOf((selectedRate?.includedKm ?: 0.0).toInt().toString()) }
    var includedHrsText by remember { mutableStateOf((selectedRate?.includedHours ?: 0.0).toInt().toString()) }
    var extraHrRateText by remember { mutableStateOf((selectedRate?.extraHourRate ?: 150.0).toInt().toString()) }
    var minKmText by remember { mutableStateOf((selectedRate?.minKmPerDay ?: 300.0).toInt().toString()) }
    var battaText by remember { mutableStateOf((selectedRate?.driverBattaPerDay ?: 400.0).toInt().toString()) }
    var gstText by remember { mutableStateOf(profile.defaultGstPct.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Booking / Trip") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SimplePicker(
                    label = "Customer",
                    options = customers,
                    selected = selectedCustomer,
                    optionLabel = { "${it.name} (${it.phone})" },
                    onSelect = { selectedCustomer = it }
                )
                SimplePicker(
                    label = "Rate Template",
                    options = rateCards,
                    selected = selectedRate,
                    optionLabel = { "${it.cabCategory} • ${it.tripType}" },
                    onSelect = { r ->
                        selectedRate = r
                        baseFareText = r.baseFare.toInt().toString()
                        extraKmRateText = r.extraKmRate.toString()
                        includedKmText = r.includedKm.toInt().toString()
                        includedHrsText = r.includedHours.toInt().toString()
                        extraHrRateText = r.extraHourRate.toInt().toString()
                        minKmText = r.minKmPerDay.toInt().toString()
                        battaText = r.driverBattaPerDay.toInt().toString()
                    }
                )
                SimplePicker(
                    label = "Vehicle",
                    options = vehicles,
                    selected = selectedVehicle,
                    optionLabel = { "${it.vehicleNo} (${it.category})" },
                    onSelect = { selectedVehicle = it }
                )
                SimplePicker(
                    label = "Driver",
                    options = drivers,
                    selected = selectedDriver,
                    optionLabel = { it.name },
                    onSelect = { selectedDriver = it }
                )
                OutlinedTextField(
                    value = pickup,
                    onValueChange = { pickup = it },
                    label = { Text("Pickup Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = drop,
                    onValueChange = { drop = it },
                    label = { Text("Drop Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stops,
                    onValueChange = { stops = it },
                    label = { Text("Via Stops (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = baseFareText,
                        onValueChange = { baseFareText = it },
                        label = { Text("Base Fare ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = extraKmRateText,
                        onValueChange = { extraKmRateText = it },
                        label = { Text("Rate/KM ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = includedKmText,
                        onValueChange = { includedKmText = it },
                        label = { Text("Incl. KM") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = includedHrsText,
                        onValueChange = { includedHrsText = it },
                        label = { Text("Incl. Hrs") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = extraHrRateText,
                        onValueChange = { extraHrRateText = it },
                        label = { Text("Ex Hr Rate ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = battaText,
                        onValueChange = { battaText = it },
                        label = { Text("Batta/Day ₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minKmText,
                        onValueChange = { minKmText = it },
                        label = { Text("Min KM/Day") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = gstText,
                        onValueChange = { gstText = it },
                        label = { Text("GST %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = scheduledStart,
                        onValueChange = { scheduledStart = it },
                        label = { Text("Pickup Time") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                    OutlinedTextField(
                        value = advanceText,
                        onValueChange = { advanceText = it },
                        label = { Text("Advance (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cust = selectedCustomer ?: return@Button
                    val rate = selectedRate
                    val trip = Trip(
                        tripCode = "",
                        invoiceNo = "",
                        tripType = rate?.tripType ?: "Local 8hr/80km",
                        status = "CONFIRMED",
                        customerId = cust.id,
                        vehicleId = selectedVehicle?.id,
                        driverId = selectedDriver?.id,
                        pickupAddress = pickup.ifBlank { "City Center" },
                        dropAddress = drop.ifBlank { "Airport" },
                        viaStops = stops.trim(),
                        scheduledStart = scheduledStart.trim(),
                        rateBaseFare = (baseFareText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                        rateIncludedKm = (includedKmText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                        rateIncludedHours = (includedHrsText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                        rateExtraKm = (extraKmRateText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                        rateExtraHour = (extraHrRateText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                        rateMinKmPerDay = (minKmText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                        rateBattaPerDay = (battaText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                        gstPct = (gstText.toDoubleOrNull() ?: profile.defaultGstPct).coerceAtLeast(0.0),
                        notes = notes.trim()
                    )
                    val adv = (advanceText.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                    onCreate(trip, adv, "UPI")
                },
                enabled = selectedCustomer != null
            ) {
                Text("Create Trip")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SimplePicker(
    label: String,
    options: List<T>,
    selected: T?,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selected?.let(optionLabel) ?: "None",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { item ->
                DropdownMenuItem(
                    text = { Text(optionLabel(item)) },
                    onClick = {
                        onSelect(item)
                        expanded = false
                    }
                )
            }
        }
    }
}
