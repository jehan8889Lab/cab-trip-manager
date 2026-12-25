package com.cabtrip.manager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cabtrip.manager.data.local.entity.TripWithDetails

@Composable
fun TripsScreen(
    trips: List<TripWithDetails>,
    onOpenTrip: (Long) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") }
    val filters = listOf("ALL", "CONFIRMED", "ONGOING", "COMPLETED", "UNPAID", "CANCELLED")

    val filtered = remember(trips, query, selectedFilter) {
        val q = query.trim().lowercase()
        trips.filter { twd ->
            val matchFilter = when (selectedFilter) {
                "ALL" -> true
                "UNPAID" -> twd.trip.balanceDue > 0.0
                else -> twd.trip.status == selectedFilter
            }
            val matchQuery = if (q.isEmpty()) true else {
                listOfNotNull(
                    twd.trip.tripCode,
                    twd.trip.invoiceNo,
                    twd.trip.pickupAddress,
                    twd.trip.dropAddress,
                    twd.customer?.name,
                    twd.customer?.phone,
                    twd.vehicle?.vehicleNo,
                    twd.driver?.name
                ).any { it.lowercase().contains(q) }
            }
            matchFilter && matchQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            placeholder = { Text("Search customer, vehicle, route, trip ID...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { f ->
                FilterChip(
                    selected = selectedFilter == f,
                    onClick = { selectedFilter = f },
                    label = { Text(f) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Text(
                        "No matching trips found.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 32.dp)
                    )
                }
            } else {
                items(filtered, key = { it.trip.id }) { twd ->
                    TripSummaryCard(twd = twd, onClick = { onOpenTrip(twd.trip.id) })
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}
