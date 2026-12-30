package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Appointment
import com.example.model.Commune
import com.example.model.MainUiState
import com.example.model.StylistTab
import com.example.model.WeekDayItem
import com.example.model.formatDuration
import com.example.ui.components.CommuneDot
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.HoneyBg
import com.example.ui.theme.HoneyBorder
import com.example.ui.theme.HoneyText
import com.example.ui.theme.InkText
import com.example.ui.theme.MutedText
import com.example.ui.theme.PlumAccent
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.SoftFieldBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.SubtleText

@Composable
fun StylistAgendaScreen(
    state: MainUiState,
    onSwitchTab: (StylistTab) -> Unit,
    onShiftWeek: (Int) -> Unit,
    onToggleCommuneFilter: (Commune?) -> Unit,
    onAppointmentClick: (String) -> Unit,
    onSwitchToClientView: () -> Unit,
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeFilter = state.selectedAgendaCommuneFilter
    val filteredAppointments = if (activeFilter == null) {
        state.appointments
    } else {
        state.appointments.filter { it.commune == activeFilter }
    }
    val bannerAppointment = state.lastBookedBannerAppointmentId?.let { id ->
        state.appointments.firstOrNull { it.id == id }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Segmented toggle: Semaine | Mes clientes
        item {
            StylistTopSegmentedBar(
                activeTab = StylistTab.AGENDA,
                onSwitchTab = onSwitchTab,
            )
        }

        // Week range selector (<  Lun. 29 déc. → Dim. 4 jan.  >)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SoftFieldBg,
                    modifier = Modifier.size(48.dp),
                ) {
                    IconButton(
                        onClick = { onShiftWeek(-1) },
                        modifier = Modifier.testTag("week_prev_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Semaine précédente",
                            tint = InkText,
                        )
                    }
                }
                Text(
                    text = state.weekRangeLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = InkText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    ),
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SoftFieldBg,
                    modifier = Modifier.size(48.dp),
                ) {
                    IconButton(
                        onClick = { onShiftWeek(1) },
                        modifier = Modifier.testTag("week_next_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Semaine suivante",
                            tint = InkText,
                        )
                    }
                }
            }
        }

        // Commune color legend & filter pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Commune.entries.forEach { commune ->
                    val isSelected = activeFilter == commune
                    Surface(
                        onClick = { onToggleCommuneFilter(commune) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) commune.dotColor else commune.softBg,
                        border = if (isSelected) null else BorderStroke(1.dp, commune.dotColor.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("agenda_filter_${commune.name}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) CardSurface else commune.dotColor),
                            )
                            Text(
                                text = commune.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isSelected) CardSurface else commune.onSoftText,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                        }
                    }
                }
            }
        }

        // Confirmation banner if a new appointment was just booked from Screen 1
        item {
            AnimatedVisibility(visible = bannerAppointment != null) {
                bannerAppointment?.let { apt ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = HoneyBg,
                        border = BorderStroke(1.dp, HoneyBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_booking_banner"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NewReleases,
                                contentDescription = null,
                                tint = HoneyText,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Nouveau RDV ajouté : ${apt.clientDisplayName} · ${apt.commune.label} (${apt.startFormatted})",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = HoneyText,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = onDismissBanner) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Fermer l'alerte",
                                    tint = HoneyText,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Demo notice for shifted weeks
        if (state.weekOffsetIndex != 0) {
            item {
                Text(
                    text = "Semaine de démonstration : les rendez-vous affichés restent ceux de la semaine type.",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = SubtleText,
                        fontStyle = FontStyle.Italic,
                    ),
                )
            }
        }

        // Day cards grouped by Day AND by Commune
        items(state.weekDays, key = { it.id }) { day ->
            val dayAppointments = filteredAppointments
                .filter { it.dayId == day.id }
                .sortedBy { it.startMinutes }

            if (activeFilter != null && dayAppointments.isEmpty()) {
                // Skip empty days while filtering by a specific commune
            } else {
                DayAgendaCard(
                    day = day,
                    appointments = dayAppointments,
                    onAppointmentClick = onAppointmentClick,
                )
            }
        }

        // Switch back to client view CTA
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onSwitchToClientView,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PlumAccent,
                    contentColor = CardSurface,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("switch_to_client_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Passer en vue Cliente",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun StylistTopSegmentedBar(
    activeTab: StylistTab,
    onSwitchTab: (StylistTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PlumContainer.copy(alpha = 0.7f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        val isAgenda = activeTab == StylistTab.AGENDA
        Surface(
            onClick = { onSwitchTab(StylistTab.AGENDA) },
            shape = RoundedCornerShape(10.dp),
            color = if (isAgenda) PlumAccent else Color.Transparent,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("segment_agenda"),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = if (isAgenda) CardSurface else InkText,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Semaine",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = if (isAgenda) CardSurface else InkText,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }

        val isClients = activeTab == StylistTab.CLIENTS
        Surface(
            onClick = { onSwitchTab(StylistTab.CLIENTS) },
            shape = RoundedCornerShape(10.dp),
            color = if (isClients) PlumAccent else Color.Transparent,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("segment_clients"),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.List,
                    contentDescription = null,
                    tint = if (isClients) CardSurface else InkText,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Mes clientes",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = if (isClients) CardSurface else InkText,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }
    }
}

@Composable
private fun DayAgendaCard(
    day: WeekDayItem,
    appointments: List<Appointment>,
    onAppointmentClick: (String) -> Unit,
) {
    // Group appointments inside each day by Commune (preserving appearance order)
    val groupedByCommune = appointments.groupBy { it.commune }
    val countLabel = when (appointments.size) {
        0 -> "Libre"
        1 -> "1 rendez-vous"
        else -> "${appointments.size} rendez-vous"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = day.fullLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = InkText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                    ),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (appointments.isEmpty()) SubtleText else InkText,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    if (groupedByCommune.size == 1) {
                        CommuneDot(commune = groupedByCommune.keys.first(), size = 12.dp)
                    }
                }
            }

            if (appointments.isEmpty()) {
                Text(
                    text = "Aucun rendez-vous prévu ce jour-là",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = SubtleText,
                        fontStyle = FontStyle.Italic,
                    ),
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            } else {
                groupedByCommune.forEach { (commune, communeAppointments) ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Commune sub-header clearly identifying sector grouping
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            CommuneDot(commune = commune, size = 8.dp)
                            Text(
                                text = if (groupedByCommune.size > 1) {
                                    "(${commune.label} · ${communeAppointments.size})"
                                } else {
                                    "(${commune.label})"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = commune.onSoftText,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Medium,
                                ),
                            )
                        }

                        communeAppointments.forEach { apt ->
                            AppointmentColoredRow(
                                appointment = apt,
                                onClick = { onAppointmentClick(apt.clientId) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppointmentColoredRow(
    appointment: Appointment,
    onClick: () -> Unit,
) {
    val commune = appointment.commune
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = commune.softBg,
        border = if (appointment.isNewlyBooked) {
            BorderStroke(1.5.dp, PlumAccent)
        } else {
            null
        },
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("agenda_appointment_${appointment.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = appointment.startFormatted,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = commune.onSoftText,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.width(58.dp),
                )
                Text(
                    text = "${appointment.clientDisplayName} — ${appointment.service.label}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = InkText,
                        fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            if (appointment.isNewlyBooked) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PlumAccent,
                ) {
                    Text(
                        text = "Nouveau",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CardSurface,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            } else {
                Text(
                    text = formatDuration(appointment.durationMinutes),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MutedText,
                        fontWeight = FontWeight.Medium,
                    ),
                )
            }
        }
    }
}
