package com.cabtrip.manager.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cabtrip.manager.data.local.entity.TripWithDetails
import com.cabtrip.manager.domain.FareCalculator
import com.cabtrip.manager.ui.theme.AmberWarning
import com.cabtrip.manager.ui.theme.GreenSuccess
import com.cabtrip.manager.ui.theme.RedError
import com.cabtrip.manager.util.ExpiryAlert
import com.cabtrip.manager.util.Formatters
import java.time.LocalDate

@Composable
fun DashboardScreen(
    trips: List<TripWithDetails>,
    alerts: List<ExpiryAlert>,
    onOpenTrip: (Long) -> Unit,
    onSeeAllTrips: () -> Unit
) {
    val todayPrefix = LocalDate.now().toString()
    val todayPickups = trips.count { it.trip.scheduledStart.startsWith(todayPrefix) && it.trip.status != "CANCELLED" }
    val ongoingCount = trips.count { it.trip.status == "ONGOING" }
    val activeTrips = trips.filter { it.trip.status == "ONGOING" || it.trip.status == "CONFIRMED" }

    val nonCancelled = trips.filter { it.trip.status != "CANCELLED" }
    val totalBilled = nonCancelled.sumOf { it.trip.totalBill }
    val pendingDue = nonCancelled.sumOf { it.trip.balanceDue }
    val netProfit = nonCancelled.sumOf { twd ->
        val paid = twd.payments.sumOf { it.amount }
        val exp = twd.expenses.sumOf { it.amount }
        FareCalculator.calculate(twd.trip, paid, exp).netProfit
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    modifier = Modifier.weight(1f),
                    label = "Today's Pickups",
                    value = todayPickups.toString(),
                    sub = "$ongoingCount ongoing now"
                )
                KpiCard(
                    modifier = Modifier.weight(1f),
                    label = "Pending Balance",
                    value = Formatters.formatInr(pendingDue),
                    sub = "To collect",
                    valueColor = AmberWarning
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard(
                    modifier = Modifier.weight(1f),
                    label = "Total Billed",
                    value = Formatters.formatInr(totalBilled),
                    sub = "${nonCancelled.size} active/done"
                )
                KpiCard(
                    modifier = Modifier.weight(1f),
                    label = "Net Trip Profit",
                    value = Formatters.formatInr(netProfit),
                    sub = "Ex-GST minus expenses",
                    valueColor = if (netProfit >= 0) GreenSuccess else RedError
                )
            }
        }

        if (alerts.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Document Renewal Alerts", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            StatusPill("${alerts.size} soon", AmberWarning)
                        }
                        alerts.take(5).forEach { alert ->
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(alert.title, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = if (alert.daysLeft <= 0) "Expired" else "${alert.daysLeft}d left",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (alert.daysLeft <= 10) RedError else AmberWarning
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Active & Upcoming Trips", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                TextButton(onClick = onSeeAllTrips) { Text("See all") }
            }
        }

        if (activeTrips.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        "No active trips. Tap + Trip to create your next booking.",
                        modifier = Modifier.padding(20.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(activeTrips, key = { it.trip.id }) { twd ->
                TripSummaryCard(twd = twd, onClick = { onOpenTrip(twd.trip.id) })
            }
        }
        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
private fun KpiCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    sub: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = valueColor, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun StatusPill(label: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}

@Composable
fun TripSummaryCard(twd: TripWithDetails, onClick: () -> Unit) {
    val t = twd.trip
    val statusColor = when (t.status) {
        "COMPLETED" -> GreenSuccess
        "ONGOING" -> AmberWarning
        "CONFIRMED" -> MaterialTheme.colorScheme.primary
        else -> RedError
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(t.tripCode, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        StatusPill(t.status, statusColor)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        twd.customer?.name ?: "Walk-in",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(Formatters.formatInr(t.totalBill), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        if (t.balanceDue > 0) "Due ${Formatters.formatInr(t.balanceDue)}" else "Paid",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (t.balanceDue > 0) AmberWarning else GreenSuccess
                    )
                }
            }
            Text(
                "${t.pickupAddress} → ${t.dropAddress}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            HorizontalDivider()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "${twd.vehicle?.vehicleNo ?: "Unassigned"} • ${twd.driver?.name ?: "Unassigned"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    t.scheduledStart,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
