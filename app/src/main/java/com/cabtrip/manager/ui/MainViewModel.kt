package com.cabtrip.manager.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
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
import com.cabtrip.manager.util.ExpiryAlert
import com.cabtrip.manager.util.Formatters
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(val repository: CabTripRepository) : ViewModel() {

    val businessProfile: StateFlow<BusinessProfile> = repository.businessProfile
        .map { it ?: BusinessProfile() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BusinessProfile())

    val vehicles: StateFlow<List<Vehicle>> = repository.vehicles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val drivers: StateFlow<List<Driver>> = repository.drivers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers: StateFlow<List<Customer>> = repository.customers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rateCards: StateFlow<List<RateCard>> = repository.rateCards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trips: StateFlow<List<TripWithDetails>> = repository.tripsWithDetails
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expiryAlerts: StateFlow<List<ExpiryAlert>> = combine(vehicles, drivers) { v, d ->
        Formatters.collectExpiryAlerts(v, d, withinDays = 30)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun observeTrip(tripId: Long) = repository.observeTrip(tripId)

    fun saveProfile(profile: BusinessProfile) = viewModelScope.launch {
        repository.saveProfile(profile)
    }

    fun saveVehicle(vehicle: Vehicle) = viewModelScope.launch {
        repository.saveVehicle(vehicle)
    }

    fun deleteVehicle(vehicle: Vehicle) = viewModelScope.launch {
        repository.deleteVehicle(vehicle)
    }

    fun saveDriver(driver: Driver) = viewModelScope.launch {
        repository.saveDriver(driver)
    }

    fun deleteDriver(driver: Driver) = viewModelScope.launch {
        repository.deleteDriver(driver)
    }

    fun saveCustomer(customer: Customer) = viewModelScope.launch {
        repository.saveCustomer(customer)
    }

    fun deleteCustomer(customer: Customer) = viewModelScope.launch {
        repository.deleteCustomer(customer)
    }

    fun saveRateCard(rateCard: RateCard) = viewModelScope.launch {
        repository.saveRateCard(rateCard)
    }

    fun deleteRateCard(rateCard: RateCard) = viewModelScope.launch {
        repository.deleteRateCard(rateCard)
    }

    fun createTrip(
        trip: Trip,
        advanceAmount: Double,
        advanceMode: String,
        onCreated: (Long) -> Unit
    ) = viewModelScope.launch {
        val id = repository.createTrip(trip, advanceAmount, advanceMode)
        onCreated(id)
    }

    fun updateTrip(trip: Trip) = viewModelScope.launch {
        repository.updateTripAndRecalculate(trip)
    }

    fun deleteTrip(trip: Trip, onDeleted: () -> Unit = {}) = viewModelScope.launch {
        repository.deleteTrip(trip)
        onDeleted()
    }

    fun addExpense(expense: TripExpense) = viewModelScope.launch {
        repository.addExpense(expense)
    }

    fun deleteExpense(expense: TripExpense) = viewModelScope.launch {
        repository.deleteExpense(expense)
    }

    fun addPayment(payment: Payment) = viewModelScope.launch {
        repository.addPayment(payment)
    }

    fun deletePayment(payment: Payment) = viewModelScope.launch {
        repository.deletePayment(payment)
    }

    fun addAttachment(attachment: TripAttachment) = viewModelScope.launch {
        repository.addAttachment(attachment)
    }

    class Factory(private val repository: CabTripRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository) as T
        }
    }
}
