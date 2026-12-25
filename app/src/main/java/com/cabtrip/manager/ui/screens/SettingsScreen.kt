package com.cabtrip.manager.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cabtrip.manager.data.local.entity.BusinessProfile
import com.cabtrip.manager.data.repository.CabTripRepository
import com.cabtrip.manager.util.BackupRestoreManager
import com.cabtrip.manager.util.CsvExporter
import com.cabtrip.manager.util.ShareHelper
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    profile: BusinessProfile,
    repository: CabTripRepository,
    onSaveProfile: (BusinessProfile) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember(profile.businessName) { mutableStateOf(profile.businessName) }
    var phone by remember(profile.phone) { mutableStateOf(profile.phone) }
    var address by remember(profile.address) { mutableStateOf(profile.address) }
    var gstin by remember(profile.gstin) { mutableStateOf(profile.gstin) }
    var gstPct by remember(profile.defaultGstPct) { mutableStateOf(profile.defaultGstPct.toString()) }
    var upiId by remember(profile.upiId) { mutableStateOf(profile.upiId) }
    var lockEnabled by remember(profile.biometricLockEnabled) { mutableStateOf(profile.biometricLockEnabled) }

    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: throw IllegalStateException("Empty file")
                    BackupRestoreManager.restoreFromJson(json, repository)
                    Toast.makeText(context, "Backup restored successfully", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, "Restore failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Business Profile (Invoices & UPI QR)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(name, { name = it }, label = { Text("Travels Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(phone, { phone = it }, label = { Text("Phone") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(address, { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(gstin, { gstin = it.uppercase() }, label = { Text("GSTIN") }, singleLine = true, modifier = Modifier.weight(1.5f))
                        OutlinedTextField(gstPct, { gstPct = it }, label = { Text("GST %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(upiId, { upiId = it }, label = { Text("UPI ID (e.g. name@upi)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onSaveProfile(
                                profile.copy(
                                    businessName = name.trim(),
                                    phone = phone.trim(),
                                    address = address.trim(),
                                    gstin = gstin.trim(),
                                    defaultGstPct = gstPct.toDoubleOrNull() ?: 5.0,
                                    upiId = upiId.trim(),
                                    biometricLockEnabled = lockEnabled
                                )
                            )
                            Toast.makeText(context, "Business profile saved", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text("Save Profile")
                    }
                }
            }
        }

        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Backup, Export & Security", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Biometric / PIN App Lock", style = MaterialTheme.typography.bodyMedium)
                            Text("Require device unlock when opening app", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = lockEnabled,
                            onCheckedChange = {
                                lockEnabled = it
                                onSaveProfile(profile.copy(biometricLockEnabled = it))
                            }
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                scope.launch {
                                    val file = BackupRestoreManager.exportBackupFile(context, repository)
                                    ShareHelper.shareFile(context, file, "application/json", "Save Backup to Drive / Share")
                                }
                            }
                        ) { Text("Backup JSON") }

                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            onClick = { restoreLauncher.launch(arrayOf("application/json", "*/*")) }
                        ) { Text("Restore JSON") }
                    }

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            scope.launch {
                                val file = CsvExporter.exportTripsCsv(context, repository.getAllTripsWithDetails())
                                ShareHelper.shareFile(context, file, "text/csv", "Export Trips CSV")
                            }
                        }
                    ) { Text("Export All Trips CSV") }
                }
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}
