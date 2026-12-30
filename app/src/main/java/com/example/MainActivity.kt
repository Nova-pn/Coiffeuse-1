package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppRole
import com.example.model.ClientTab
import com.example.model.StylistTab
import com.example.ui.components.CurvedPlumHeader
import com.example.ui.components.DemoTopStrip
import com.example.ui.screens.ClientBookingScreen
import com.example.ui.screens.ClientFileScreen
import com.example.ui.screens.ClientServicesInfoScreen
import com.example.ui.screens.ClientsDirectoryScreen
import com.example.ui.screens.StylistAgendaScreen
import com.example.ui.theme.AtelierLoireTheme
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MutedText
import com.example.ui.theme.PlumAccent
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.SubtleBorder
import com.example.viewmodel.SalonViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE,
            ),
        )
        setContent {
            AtelierLoireTheme {
                MaCoiffeuseApp()
            }
        }
    }
}

@Composable
fun MaCoiffeuseApp(
    viewModel: SalonViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val isClientFileOpen = state.role == AppRole.STYLIST && state.activeClientFileId != null
    val activeClient = state.activeClientFileId?.let { id ->
        state.clients.firstOrNull { it.id == id }
    }

    val headerTitle = when {
        isClientFileOpen -> "Fiche Cliente"
        state.role == AppRole.CLIENT -> "Ma Coiffeuse à Domicile"
        else -> "Ma Coiffeuse à Domicile"
    }
    val headerSubtitle = when {
        isClientFileOpen -> null
        state.role == AppRole.CLIENT -> "Beauté & Bien-être près de chez vous"
        state.stylistTab == StylistTab.AGENDA -> "Agenda de la semaine"
        else -> "Mes clientes (${state.clients.size})"
    }
    val headerIcon = when {
        isClientFileOpen -> Icons.Rounded.People
        state.role == AppRole.CLIENT -> Icons.Rounded.Home
        else -> Icons.Rounded.CalendarMonth
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        containerColor = CreamBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CreamBackground),
            ) {
                DemoTopStrip(
                    currentRole = state.role,
                    onSelectRole = { role -> viewModel.switchRole(role) },
                )
                CurvedPlumHeader(
                    title = headerTitle,
                    subtitle = headerSubtitle,
                    trailingIcon = headerIcon,
                    trailingContentDescription = null,
                    onTrailingClick = null,
                )
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = SubtleBorder.copy(alpha = 0.8f), thickness = 1.dp)
                NavigationBar(
                    containerColor = CardSurface,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars,
                ) {
                    if (state.role == AppRole.CLIENT) {
                        NavigationBarItem(
                            selected = state.clientTab == ClientTab.BOOKING,
                            onClick = { viewModel.selectClientTab(ClientTab.BOOKING) },
                            icon = {
                                Icon(
                                    imageVector = if (state.clientTab == ClientTab.BOOKING) {
                                        Icons.Rounded.CalendarMonth
                                    } else {
                                        Icons.Outlined.CalendarMonth
                                    },
                                    contentDescription = "Réserver",
                                )
                            },
                            label = {
                                Text(
                                    text = "Réserver",
                                    fontWeight = if (state.clientTab == ClientTab.BOOKING) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PlumAccent,
                                selectedTextColor = PlumAccent,
                                indicatorColor = PlumContainer,
                                unselectedIconColor = MutedText,
                                unselectedTextColor = MutedText,
                            ),
                            modifier = Modifier.testTag("nav_client_booking"),
                        )
                        NavigationBarItem(
                            selected = state.clientTab == ClientTab.SERVICES,
                            onClick = { viewModel.selectClientTab(ClientTab.SERVICES) },
                            icon = {
                                Icon(
                                    imageVector = if (state.clientTab == ClientTab.SERVICES) {
                                        Icons.Rounded.Tune
                                    } else {
                                        Icons.Outlined.Tune
                                    },
                                    contentDescription = "Prestations et durées",
                                )
                            },
                            label = {
                                Text(
                                    text = "Durées",
                                    fontWeight = if (state.clientTab == ClientTab.SERVICES) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PlumAccent,
                                selectedTextColor = PlumAccent,
                                indicatorColor = PlumContainer,
                                unselectedIconColor = MutedText,
                                unselectedTextColor = MutedText,
                            ),
                            modifier = Modifier.testTag("nav_client_services"),
                        )
                    } else {
                        val isAgendaActive = state.stylistTab == StylistTab.AGENDA && !isClientFileOpen
                        val isClientsActive = state.stylistTab == StylistTab.CLIENTS || isClientFileOpen
                        NavigationBarItem(
                            selected = isAgendaActive,
                            onClick = { viewModel.selectStylistTab(StylistTab.AGENDA) },
                            icon = {
                                Icon(
                                    imageVector = if (isAgendaActive) {
                                        Icons.Rounded.CalendarMonth
                                    } else {
                                        Icons.Outlined.CalendarMonth
                                    },
                                    contentDescription = "Agenda",
                                )
                            },
                            label = {
                                Text(
                                    text = "Agenda",
                                    fontWeight = if (isAgendaActive) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PlumAccent,
                                selectedTextColor = PlumAccent,
                                indicatorColor = PlumContainer,
                                unselectedIconColor = MutedText,
                                unselectedTextColor = MutedText,
                            ),
                            modifier = Modifier.testTag("nav_stylist_agenda"),
                        )
                        NavigationBarItem(
                            selected = isClientsActive,
                            onClick = { viewModel.selectStylistTab(StylistTab.CLIENTS) },
                            icon = {
                                Icon(
                                    imageVector = if (isClientsActive) {
                                        Icons.Rounded.People
                                    } else {
                                        Icons.Outlined.PeopleOutline
                                    },
                                    contentDescription = "Clientes",
                                )
                            },
                            label = {
                                Text(
                                    text = "Clientes",
                                    fontWeight = if (isClientsActive) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PlumAccent,
                                selectedTextColor = PlumAccent,
                                indicatorColor = PlumContainer,
                                unselectedIconColor = MutedText,
                                unselectedTextColor = MutedText,
                            ),
                            modifier = Modifier.testTag("nav_stylist_clients"),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CreamBackground),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
            ) {
                val screenKey = when {
                    isClientFileOpen && activeClient != null -> "client_file_${activeClient.id}"
                    state.role == AppRole.CLIENT && state.clientTab == ClientTab.BOOKING -> "client_booking"
                    state.role == AppRole.CLIENT && state.clientTab == ClientTab.SERVICES -> "client_services"
                    state.stylistTab == StylistTab.AGENDA -> "stylist_agenda"
                    else -> "stylist_clients"
                }

                Crossfade(targetState = screenKey, label = "screen_crossfade") { key ->
                    when {
                        key.startsWith("client_file_") && activeClient != null -> {
                            ClientFileScreen(
                                client = activeClient,
                                activeTab = state.activeClientFileTab,
                                onSelectTab = { viewModel.selectClientFileTab(it) },
                                onSaveTechnicalInfo = { formula, time, notes, touchUp ->
                                    viewModel.updateClientTechnicalInfo(
                                        clientId = activeClient.id,
                                        formula = formula,
                                        processingTime = time,
                                        notes = notes,
                                        touchUpDate = touchUp,
                                    )
                                },
                                onBack = { viewModel.closeClientFile() },
                            )
                        }

                        key == "client_booking" -> {
                            val orderedDays = viewModel.getOrderedDaysForCommune(state.selectedCommune, state)
                            val availableSlots = viewModel.getAvailableSlots(
                                dayId = state.selectedDayId,
                                service = state.selectedService,
                                state = state,
                            )
                            ClientBookingScreen(
                                state = state,
                                orderedDays = orderedDays,
                                availableSlots = availableSlots,
                                isSameSector = { dayId -> viewModel.isSameSectorDay(dayId, state.selectedCommune, state) },
                                onSelectService = { viewModel.selectService(it) },
                                onAdjustDuration = { svc, delta -> viewModel.adjustServiceDuration(svc, delta) },
                                onSelectCommune = { viewModel.selectCommune(it) },
                                onSelectDay = { viewModel.selectDay(it) },
                                onSelectSlot = { viewModel.selectSlot(it) },
                                onUpdateClientName = { viewModel.updateBookingClientName(it) },
                                onUpdateNote = { viewModel.updateBookingNote(it) },
                                onConfirmBooking = { viewModel.confirmBooking() },
                                onNewBooking = { viewModel.startNewBooking() },
                                onViewInStylistAgenda = { viewModel.viewConfirmationInStylistAgenda() },
                            )
                        }

                        key == "client_services" -> {
                            ClientServicesInfoScreen(
                                state = state,
                                onAdjustDuration = { svc, delta -> viewModel.adjustServiceDuration(svc, delta) },
                            )
                        }

                        key == "stylist_agenda" -> {
                            StylistAgendaScreen(
                                state = state,
                                onSwitchTab = { viewModel.selectStylistTab(it) },
                                onShiftWeek = { viewModel.shiftDemoWeek(it) },
                                onToggleCommuneFilter = { viewModel.toggleAgendaCommuneFilter(it) },
                                onAppointmentClick = { clientId -> viewModel.openClientFile(clientId) },
                                onSwitchToClientView = { viewModel.switchRole(AppRole.CLIENT) },
                                onDismissBanner = { viewModel.dismissBookedBanner() },
                            )
                        }

                        else -> {
                            ClientsDirectoryScreen(
                                state = state,
                                onSwitchTab = { viewModel.selectStylistTab(it) },
                                onClientClick = { clientId -> viewModel.openClientFile(clientId) },
                                onSwitchToClientView = { viewModel.switchRole(AppRole.CLIENT) },
                            )
                        }
                    }
                }
            }
        }
    }
}
