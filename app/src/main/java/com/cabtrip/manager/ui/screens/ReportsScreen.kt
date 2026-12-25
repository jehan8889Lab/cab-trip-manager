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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cabtrip.manager.data.local.entity.TripWithDetails
import com.cabtrip.manager.data.local.entity.Vehicle
import com.cabtrip.manager.domain.FareCalculator
import com.cabtrip.manager.ui.theme.GreenSuccess
import com.cabtrip.manager.ui.theme.RedError
import com.cabtrip.manager.util.CsvExporter
import com.cabtrip.manager.util.Formatters
import com.cabtrip.manager.util.ShareHelper

@Composable
fun ReportsScreen(
    trips: List<TripWithDetails>,
    vehicles: List<Vehicle>
) {
    val context = LocalContext.current
    val active = trips.filter { it.trip.status != "CANCELLED" }

    val stats = active.map { twd ->
        FareCalculator.calculate(
            twd.trip,
            paidAmount = twd.payments.sumOf { it.amount },
            totalExpenses = twd.expenses.sumOf { it.amount }
        )
    }
    val totalRevenue = stats.sumOf { it.revenueExGst }
    val totalExpenses = stats.sumOf { it.totalExpenses }
    val totalGst = stats.sumOf { it.gstAmount }
    val totalProfit = stats.sumOf { it.netProfit }

    val byVehicle = vehicles.map { v ->
        val vt = active.filter { it.vehicle?.id == v.id }
        val calc = vt.map { FareCalculator.calculate(it.trip, it.payments.sumOf { p -> p.amount }, it.expenses.sumOf { e -> e.amount }) }
        Triple(v, vt.size, Triple(calc.sumOf { it.revenueExGst }, calc.sumOf { it.totalExpenses }, calc.sumOf { it.netProfit }))
    }
    val maxRev = (byVehicle.maxOfOrNull { it.third.first } ?: 1.0).coerceAtLeast(1.0)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Net Profit (Ex-GST)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Formatters.formatInr(totalProfit), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = if (totalProfit >= 0) GreenSuccess else RedError)
                    }
                }
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("GST Collected", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Formatters.formatInr(totalGst), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Row(modifier = Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Revenue (Ex-GST)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Formatters.formatInr(totalRevenue), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text("Total Expenses", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Formatters.formatInr(totalExpenses), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Text("Vehicle-Wise Profitability", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
        items(byVehicle) { (vehicle, tripCount, money) ->
            val (rev, exp, prof) = money
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${vehicle.vehicleNo} ($tripCount trips)", fontWeight = FontWeight.Bold)
                        Text(
                            "Profit ${Formatters.formatInr(prof)}",
                            fontWeight = FontWeight.Bold,
                            color = if (prof >= 0) GreenSuccess else RedError
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (rev / maxRev).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Rev: ${Formatters.formatInr(rev)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Exp: ${Formatters.formatInr(exp)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item {
            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val file = CsvExporter.exportTripsCsv(context, trips)
                    ShareHelper.shareFile(context, file, "text/csv", "Export Trips CSV")
                }
            ) {
                Text("Export Trips CSV (Excel / GST)")
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}
