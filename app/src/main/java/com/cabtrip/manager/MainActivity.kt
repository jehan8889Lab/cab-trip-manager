package com.cabtrip.manager

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cabtrip.manager.ui.MainViewModel
import com.cabtrip.manager.ui.screens.DashboardScreen
import com.cabtrip.manager.ui.screens.MastersScreen
import com.cabtrip.manager.ui.screens.NewTripDialog
import com.cabtrip.manager.ui.screens.ReportsScreen
import com.cabtrip.manager.ui.screens.SettingsScreen
import com.cabtrip.manager.ui.screens.TripDetailScreen
import com.cabtrip.manager.ui.screens.TripsScreen
import com.cabtrip.manager.ui.theme.CabTripTheme

private sealed class NavTab(val route: String, val label: String, val icon: ImageVector) {
    data object Dashboard : NavTab("dashboard", "Home", Icons.Default.Home)
    data object Trips : NavTab("trips", "Trips", Icons.Default.DirectionsCar)
    data object Masters : NavTab("masters", "Masters", Icons.Default.ListAlt)
    data object Reports : NavTab("reports", "Reports", Icons.Default.Assessment)
    data object Settings : NavTab("settings", "Settings", Icons.Default.Settings)
}

class MainActivity : FragmentActivity() {

    private val viewModel: MainViewModel by viewModels {
        MainViewModel.Factory((application as CabTripApp).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CabTripTheme {
                val profile by viewModel.businessProfile.collectAsState()
                var unlocked by remember { mutableStateOf(false) }

                LaunchedEffect(profile.biometricLockEnabled) {
                    if (!profile.biometricLockEnabled) {
                        unlocked = true
                    } else if (!unlocked) {
                        promptBiometricUnlock(
                            onSuccess = { unlocked = true },
                            onUnavailable = { unlocked = true }
                        )
                    }
                }

                if (unlocked || !profile.biometricLockEnabled) {
                    CabTripMainScaffold(viewModel)
                }
            }
        }
    }

    private fun promptBiometricUnlock(onSuccess: () -> Unit, onUnavailable: () -> Unit) {
        val manager = BiometricManager.from(this)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
        if (manager.canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
            onUnavailable()
            return
        }
        val prompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    onSuccess()
                }
            }
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock CabTrip Manager")
            .setSubtitle("Verify to access your cab trip records")
            .setAllowedAuthenticators(authenticators)
            .build()
        prompt.authenticate(info)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CabTripMainScaffold(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: NavTab.Dashboard.route
    val isTripDetail = currentRoute.startsWith("trip/")

    val profile by viewModel.businessProfile.collectAsState()
    val vehicles by viewModel.vehicles.collectAsState()
    val drivers by viewModel.drivers.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val rateCards by viewModel.rateCards.collectAsState()
    val trips by viewModel.trips.collectAsState()
    val alerts by viewModel.expiryAlerts.collectAsState()

    var showNewTrip by remember { mutableStateOf(false) }

    val tabs = listOf(NavTab.Dashboard, NavTab.Trips, NavTab.Masters, NavTab.Reports, NavTab.Settings)
    val titleText = when {
        isTripDetail -> "Trip Duty Slip"
        currentRoute == NavTab.Trips.route -> "Trips & Duty Slips"
        currentRoute == NavTab.Masters.route -> "Masters"
        currentRoute == NavTab.Reports.route -> "Reports & Profit"
        currentRoute == NavTab.Settings.route -> "Settings & Backup"
        else -> profile.businessName.ifBlank { "CabTrip Manager" }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titleText) },
                navigationIcon = {
                    if (isTripDetail) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (!isTripDetail && (currentRoute == NavTab.Dashboard.route || currentRoute == NavTab.Trips.route)) {
                FloatingActionButton(onClick = { showNewTrip = true }) {
                    Icon(Icons.Default.Add, contentDescription = "New Trip")
                }
            }
        },
        bottomBar = {
            if (!isTripDetail) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(NavTab.Dashboard.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavTab.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavTab.Dashboard.route) {
                DashboardScreen(
                    trips = trips,
                    alerts = alerts,
                    onOpenTrip = { id -> navController.navigate("trip/$id") },
                    onSeeAllTrips = { navController.navigate(NavTab.Trips.route) }
                )
            }
            composable(NavTab.Trips.route) {
                TripsScreen(
                    trips = trips,
                    onOpenTrip = { id -> navController.navigate("trip/$id") }
                )
            }
            composable(NavTab.Masters.route) {
                MastersScreen(
                    vehicles = vehicles,
                    drivers = drivers,
                    customers = customers,
                    rateCards = rateCards,
                    onSaveVehicle = viewModel::saveVehicle,
                    onDeleteVehicle = viewModel::deleteVehicle,
                    onSaveDriver = viewModel::saveDriver,
                    onDeleteDriver = viewModel::deleteDriver,
                    onSaveCustomer = viewModel::saveCustomer,
                    onDeleteCustomer = viewModel::deleteCustomer,
                    onSaveRateCard = viewModel::saveRateCard,
                    onDeleteRateCard = viewModel::deleteRateCard
                )
            }
            composable(NavTab.Reports.route) {
                ReportsScreen(trips = trips, vehicles = vehicles)
            }
            composable(NavTab.Settings.route) {
                SettingsScreen(
                    profile = profile,
                    repository = viewModel.repository,
                    onSaveProfile = viewModel::saveProfile
                )
            }
            composable(
                route = "trip/{tripId}",
                arguments = listOf(navArgument("tripId") { type = NavType.LongType })
            ) { entry ->
                val tripId = entry.arguments?.getLong("tripId") ?: return@composable
                val twd by viewModel.observeTrip(tripId).collectAsState(initial = null)
                twd?.let { details ->
                    TripDetailScreen(
                        profile = profile,
                        twd = details,
                        onUpdateTrip = viewModel::updateTrip,
                        onDeleteTrip = { t -> viewModel.deleteTrip(t) { navController.popBackStack() } },
                        onAddExpense = viewModel::addExpense,
                        onDeleteExpense = viewModel::deleteExpense,
                        onAddPayment = viewModel::addPayment,
                        onDeletePayment = viewModel::deletePayment,
                        onAddAttachment = viewModel::addAttachment
                    )
                }
            }
        }
    }

    if (showNewTrip) {
        NewTripDialog(
            profile = profile,
            customers = customers,
            vehicles = vehicles,
            drivers = drivers,
            rateCards = rateCards,
            onDismiss = { showNewTrip = false },
            onCreate = { trip, adv, mode ->
                showNewTrip = false
                viewModel.createTrip(trip, adv, mode) { id ->
                    navController.navigate("trip/$id")
                }
            }
        )
    }
}
