package com.cabtrip.manager.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cabtrip.manager.data.local.entity.Customer
import com.cabtrip.manager.data.local.entity.Driver
import com.cabtrip.manager.data.local.entity.RateCard
import com.cabtrip.manager.data.local.entity.Vehicle
import com.cabtrip.manager.ui.theme.AmberWarning
import com.cabtrip.manager.ui.theme.GreenSuccess
import com.cabtrip.manager.ui.theme.RedError
import com.cabtrip.manager.util.Formatters

@Composable
fun MastersScreen(
    vehicles: List<Vehicle>,
    drivers: List<Driver>,
    customers: List<Customer>,
    rateCards: List<RateCard>,
    onSaveVehicle: (Vehicle) -> Unit,
    onDeleteVehicle: (Vehicle) -> Unit,
    onSaveDriver: (Driver) -> Unit,
    onDeleteDriver: (Driver) -> Unit,
    onSaveCustomer: (Customer) -> Unit,
    onDeleteCustomer: (Customer) -> Unit,
    onSaveRateCard: (RateCard) -> Unit,
    onDeleteRateCard: (RateCard) -> Unit
) {
    val tabs = listOf("Vehicles", "Drivers", "Customers", "Rates")
    var tabIndex by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingRateCard by remember { mutableStateOf<RateCard?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tabIndex) {
            tabs.forEachIndexed { idx, title ->
                Tab(selected = tabIndex == idx, onClick = { tabIndex = idx }, text = { Text(title) })
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(tabs[tabIndex], style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            TextButton(onClick = { editingRateCard = null; showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("Add ${tabs[tabIndex].dropLast(1)}")
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (tabIndex) {
                0 -> items(vehicles, key = { it.id }) { v ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                        Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(v.vehicleNo, fontWeight = FontWeight.Bold)
                                    StatusPill(if (v.isAttached) "Attached" else "Own", if (v.isAttached) AmberWarning else GreenSuccess)
                                }
                                Text("${v.model} • ${v.category} • ${v.fuelType}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Ins: ${v.insuranceExpiry.ifBlank { "-" }}  |  FC: ${v.fcExpiry.ifBlank { "-" }}  |  PUC: ${v.pucExpiry.ifBlank { "-" }}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeleteVehicle(v) }) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = RedError)
                            }
                        }
                    }
                }
                1 -> items(drivers, key = { it.id }) { d ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                        Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(d.name, fontWeight = FontWeight.Bold)
                                Text("${d.phone} • DL: ${d.licenseNo.ifBlank { "-" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Expiry: ${d.licenseExpiry.ifBlank { "-" }} • ${d.payType}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeleteDriver(d) }) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = RedError)
                            }
                        }
                    }
                }
                2 -> items(customers, key = { it.id }) { c ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                        Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(c.name, fontWeight = FontWeight.Bold)
                                    if (c.isCorporate) StatusPill("Corporate", MaterialTheme.colorScheme.primary)
                                }
                                Text("${c.phone} ${if (c.companyName.isNotBlank()) "• ${c.companyName}" else ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (c.gstin.isNotBlank()) Text("GSTIN: ${c.gstin}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeleteCustomer(c) }) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = RedError)
                            }
                        }
                    }
                }
                else -> items(rateCards, key = { it.id }) { r ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                        Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${r.cabCategory} • ${r.tripType}", fontWeight = FontWeight.Bold)
                                Text(
                                    if (r.tripType.equals("Outstation", ignoreCase = true)) {
                                        "₹${r.extraKmRate.toInt()}/km • Min ${r.minKmPerDay.toInt()} km/day • Batta ${Formatters.formatInr(r.driverBattaPerDay)}/day"
                                    } else {
                                        "Base ${Formatters.formatInr(r.baseFare)} (${r.includedKm.toInt()}km/${r.includedHours.toInt()}hr) • Ex ₹${r.extraKmRate.toInt()}/km"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteRateCard(r) }) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = RedError)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showAddDialog) {
        when (tabIndex) {
            0 -> AddVehicleDialog(onDismiss = { showAddDialog = false }) { onSaveVehicle(it); showAddDialog = false }
            1 -> AddDriverDialog(onDismiss = { showAddDialog = false }) { onSaveDriver(it); showAddDialog = false }
            2 -> AddCustomerDialog(onDismiss = { showAddDialog = false }) { onSaveCustomer(it); showAddDialog = false }
            else -> AddRateDialog(onDismiss = { showAddDialog = false }) { onSaveRateCard(it); showAddDialog = false }
        }
    }
}

@Composable
private fun AddVehicleDialog(onDismiss: () -> Unit, onSave: (Vehicle) -> Unit) {
    var no by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("Sedan") }
    var insExp by remember { mutableStateOf("") }
    var isAttached by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Vehicle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(no, { no = it.uppercase() }, label = { Text("Vehicle No (e.g. TN 09 AB 1234)") }, singleLine = true)
                OutlinedTextField(model, { model = it }, label = { Text("Model (e.g. Dzire / Innova)") }, singleLine = true)
                OutlinedTextField(cat, { cat = it }, label = { Text("Category (Sedan/SUV/Hatchback)") }, singleLine = true)
                OutlinedTextField(insExp, { insExp = it }, label = { Text("Insurance Expiry (yyyy-MM-dd)") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isAttached, onCheckedChange = { isAttached = it })
                    Text("Attached / Outsourced Cab")
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (no.isNotBlank()) onSave(Vehicle(vehicleNo = no.trim(), model = model.trim(), category = cat.trim(), insuranceExpiry = insExp.trim(), isAttached = isAttached)) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddDriverDialog(onDismiss: () -> Unit, onSave: (Driver) -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var dl by remember { mutableStateOf("") }
    var exp by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Driver") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Driver Name") }, singleLine = true)
                OutlinedTextField(phone, { phone = it }, label = { Text("Phone Number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true)
                OutlinedTextField(dl, { dl = it.uppercase() }, label = { Text("License No") }, singleLine = true)
                OutlinedTextField(exp, { exp = it }, label = { Text("License Expiry (yyyy-MM-dd)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onSave(Driver(name = name.trim(), phone = phone.trim(), licenseNo = dl.trim(), licenseExpiry = exp.trim())) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddCustomerDialog(onDismiss: () -> Unit, onSave: (Customer) -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var gstin by remember { mutableStateOf("") }
    var corp by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Customer") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Customer Name") }, singleLine = true)
                OutlinedTextField(phone, { phone = it }, label = { Text("Phone") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true)
                OutlinedTextField(company, { company = it }, label = { Text("Company (optional)") }, singleLine = true)
                OutlinedTextField(gstin, { gstin = it.uppercase() }, label = { Text("GSTIN (optional)") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = corp, onCheckedChange = { corp = it })
                    Text("Corporate Customer")
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onSave(Customer(name = name.trim(), phone = phone.trim(), companyName = company.trim(), gstin = gstin.trim(), isCorporate = corp)) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddRateDialog(
    initial: RateCard? = null,
    onDismiss: () -> Unit,
    onSave: (RateCard) -> Unit
) {
    var cat by remember { mutableStateOf(initial?.cabCategory ?: "Sedan") }
    var type by remember { mutableStateOf(initial?.tripType ?: "Local 8hr/80km") }
    var base by remember { mutableStateOf((initial?.baseFare ?: 1800.0).toInt().toString()) }
    var incKm by remember { mutableStateOf((initial?.includedKm ?: 80.0).toInt().toString()) }
    var incHrs by remember { mutableStateOf((initial?.includedHours ?: 8.0).toInt().toString()) }
    var exKm by remember { mutableStateOf((initial?.extraKmRate ?: 14.0).toString()) }
    var exHr by remember { mutableStateOf((initial?.extraHourRate ?: 150.0).toInt().toString()) }
    var minKm by remember { mutableStateOf((initial?.minKmPerDay ?: 300.0).toInt().toString()) }
    var batta by remember { mutableStateOf((initial?.driverBattaPerDay ?: 400.0).toInt().toString()) }
    var night by remember { mutableStateOf((initial?.nightHaltRate ?: 400.0).toInt().toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial != null) "Edit Rate Template" else "Add Rate Template") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(cat, { cat = it }, label = { Text("Cab Category") }, singleLine = true)
                OutlinedTextField(type, { type = it }, label = { Text("Trip Type (Outstation / Local 8hr/80km)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(base, { base = it }, label = { Text("Base Fare ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(exKm, { exKm = it }, label = { Text("Rate/KM ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(incKm, { incKm = it }, label = { Text("Incl. KM") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(incHrs, { incHrs = it }, label = { Text("Incl. Hrs") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(exHr, { exHr = it }, label = { Text("Ex Hr ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(minKm, { minKm = it }, label = { Text("Min KM/Day") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(batta, { batta = it }, label = { Text("Batta/Day ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(night, { night = it }, label = { Text("Night Halt ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    (initial ?: RateCard(cabCategory = cat.trim(), tripType = type.trim())).copy(
                        cabCategory = cat.trim().ifBlank { "Sedan" },
                        tripType = type.trim().ifBlank { "Local 8hr/80km" },
                        baseFare = (base.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                        includedKm = (incKm.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                        includedHours = (incHrs.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                        extraKmRate = (exKm.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                        extraHourRate = (exHr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                        minKmPerDay = (minKm.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                        driverBattaPerDay = (batta.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0),
                        nightHaltRate = (night.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                    )
                )
            }) { Text(if (initial != null) "Update" else "Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
