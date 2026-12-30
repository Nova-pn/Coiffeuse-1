package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SeedData
import com.example.model.BookingConfirmation
import com.example.model.Commune
import com.example.model.MainUiState
import com.example.model.ServiceType
import com.example.model.WeekDayItem
import com.example.model.formatDuration
import com.example.model.formatMinutes
import com.example.ui.components.CommuneDot
import com.example.ui.components.CommunePill
import com.example.ui.components.DurationStepperRow
import com.example.ui.components.StepNumberBadge
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.HoneyBg
import com.example.ui.theme.HoneyBorder
import com.example.ui.theme.HoneyText
import com.example.ui.theme.InkText
import com.example.ui.theme.MutedText
import com.example.ui.theme.PlumAccent
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumSoftSurface
import com.example.ui.theme.SoftFieldBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.SubtleText

@Composable
fun ClientBookingScreen(
    state: MainUiState,
    orderedDays: List<WeekDayItem>,
    availableSlots: List<Int>,
    isSameSector: (String) -> Boolean,
    onSelectService: (ServiceType) -> Unit,
    onAdjustDuration: (ServiceType, Int) -> Unit,
    onSelectCommune: (Commune) -> Unit,
    onSelectDay: (String) -> Unit,
    onSelectSlot: (Int) -> Unit,
    onUpdateClientName: (String) -> Unit,
    onUpdateNote: (String) -> Unit,
    onConfirmBooking: () -> Unit,
    onNewBooking: () -> Unit,
    onViewInStylistAgenda: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = state.bookingConfirmation,
        label = "booking_or_confirmation",
        modifier = modifier.fillMaxSize(),
    ) { confirmation ->
        if (confirmation != null) {
            BookingConfirmationContent(
                confirmation = confirmation,
                onViewInStylistAgenda = onViewInStylistAgenda,
                onNewBooking = onNewBooking,
            )
        } else {
            BookingFormContent(
                state = state,
                orderedDays = orderedDays,
                availableSlots = availableSlots,
                isSameSector = isSameSector,
                onSelectService = onSelectService,
                onAdjustDuration = onAdjustDuration,
                onSelectCommune = onSelectCommune,
                onSelectDay = onSelectDay,
                onSelectSlot = onSelectSlot,
                onUpdateClientName = onUpdateClientName,
                onUpdateNote = onUpdateNote,
                onConfirmBooking = onConfirmBooking,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookingFormContent(
    state: MainUiState,
    orderedDays: List<WeekDayItem>,
    availableSlots: List<Int>,
    isSameSector: (String) -> Boolean,
    onSelectService: (ServiceType) -> Unit,
    onAdjustDuration: (ServiceType, Int) -> Unit,
    onSelectCommune: (Commune) -> Unit,
    onSelectDay: (String) -> Unit,
    onSelectSlot: (Int) -> Unit,
    onUpdateClientName: (String) -> Unit,
    onUpdateNote: (String) -> Unit,
    onConfirmBooking: () -> Unit,
) {
    var showDurationEditor by remember { mutableStateOf(false) }
    val selectedDayIsSameSector = isSameSector(state.selectedDayId)
    val selectedDuration = state.serviceDurations[state.selectedService] ?: state.selectedService.defaultDurationMinutes
    val canConfirm = state.selectedSlotMinutes in availableSlots

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // STEP 1: Choisissez votre prestation
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StepNumberBadge("1")
                        Text(
                            text = "Choisissez votre prestation",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = InkText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                            ),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ServiceType.entries.forEach { service ->
                        val isSelected = state.selectedService == service
                        val duration = state.serviceDurations[service] ?: service.defaultDurationMinutes
                        ServiceCard(
                            service = service,
                            durationMinutes = duration,
                            selected = isSelected,
                            onClick = { onSelectService(service) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Editable durations toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Durées indicatives, sans tarif affiché",
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedText),
                    )
                    TextButton(
                        onClick = { showDurationEditor = !showDurationEditor },
                        modifier = Modifier.testTag("toggle_duration_editor"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showDurationEditor) "Masquer" else "Modifier",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }

                AnimatedVisibility(visible = showDurationEditor) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ServiceType.entries.forEach { service ->
                            DurationStepperRow(
                                label = service.label,
                                durationMinutes = state.serviceDurations[service] ?: service.defaultDurationMinutes,
                                onDecrease = { onAdjustDuration(service, -15) },
                                onIncrease = { onAdjustDuration(service, 15) },
                            )
                        }
                    }
                }
            }
        }

        // STEP 2: Choisissez votre commune
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StepNumberBadge("2")
                    Text(
                        text = "Choisissez votre commune",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = InkText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        ),
                    )
                }

                val communes = Commune.entries
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CommuneSelectButton(
                            commune = communes[0],
                            selected = state.selectedCommune == communes[0],
                            onClick = { onSelectCommune(communes[0]) },
                            modifier = Modifier.weight(1f),
                        )
                        CommuneSelectButton(
                            commune = communes[1],
                            selected = state.selectedCommune == communes[1],
                            onClick = { onSelectCommune(communes[1]) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CommuneSelectButton(
                            commune = communes[2],
                            selected = state.selectedCommune == communes[2],
                            onClick = { onSelectCommune(communes[2]) },
                            modifier = Modifier.weight(1f),
                        )
                        CommuneSelectButton(
                            commune = communes[3],
                            selected = state.selectedCommune == communes[3],
                            onClick = { onSelectCommune(communes[3]) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // STEP 3: Sélectionnez un créneau
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StepNumberBadge("3")
                    Text(
                        text = "Sélectionnez un créneau",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = InkText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        ),
                    )
                }

                // Highlight callout when stylist is already in this commune
                AnimatedVisibility(visible = selectedDayIsSameSector) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("same_sector_banner"),
                        shape = RoundedCornerShape(14.dp),
                        color = HoneyBg,
                        border = BorderStroke(1.dp, HoneyBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = HoneyText,
                                modifier = Modifier.size(24.dp),
                            )
                            Column {
                                Text(
                                    text = "Déjà dans votre secteur ce jour-là",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = HoneyText,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                                Text(
                                    text = "à ${state.selectedCommune.label} — trajet optimisé",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = HoneyText.copy(alpha = 0.85f),
                                    ),
                                )
                            }
                        }
                    }
                }

                // Days row — ordered with matching-sector days FIRST
                Text(
                    text = "Jours proposés en priorité pour ${state.selectedCommune.label} :",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MutedText,
                        fontWeight = FontWeight.Medium,
                    ),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    orderedDays.forEach { day ->
                        val isSelected = state.selectedDayId == day.id
                        val daySameSector = isSameSector(day.id)
                        DaySlotCard(
                            day = day,
                            selected = isSelected,
                            sameSector = daySameSector,
                            onClick = { onSelectDay(day.id) },
                        )
                    }
                }

                // Time slots grid
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SeedData.candidateSlotMinutes.forEach { slotStart ->
                        val isAvailable = slotStart in availableSlots
                        val isSelected = state.selectedSlotMinutes == slotStart && isAvailable
                        TimeSlotChip(
                            label = formatMinutes(slotStart),
                            selected = isSelected,
                            enabled = isAvailable,
                            onClick = { onSelectSlot(slotStart) },
                        )
                    }
                }

                if (availableSlots.isEmpty()) {
                    Text(
                        text = "Aucun créneau libre sur ce jour pour une durée de ${formatDuration(selectedDuration)}. Choisissez un autre jour.",
                        style = MaterialTheme.typography.bodySmall.copy(color = PlumAccent),
                    )
                } else {
                    Text(
                        text = "Fin estimée : ${formatMinutes(state.selectedSlotMinutes + selectedDuration)} (${formatDuration(selectedDuration)})",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MutedText,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            }
        }

        // Optional demo client name & note
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Vos coordonnées (démo, optionnel)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = InkText,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    OutlinedTextField(
                        value = state.bookingClientName,
                        onValueChange = onUpdateClientName,
                        label = { Text("Prénom et nom") },
                        placeholder = { Text("Ex. Camille Moreau") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PlumAccent,
                            unfocusedBorderColor = SubtleBorder,
                            focusedContainerColor = CardSurface,
                            unfocusedContainerColor = SoftFieldBg.copy(alpha = 0.5f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_name_input"),
                    )
                    OutlinedTextField(
                        value = state.bookingNote,
                        onValueChange = onUpdateNote,
                        label = { Text("Précision pour la coiffeuse (facultatif)") },
                        placeholder = { Text("Ex. cheveux fins, envie de reflets naturels") },
                        maxLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PlumAccent,
                            unfocusedBorderColor = SubtleBorder,
                            focusedContainerColor = CardSurface,
                            unfocusedContainerColor = SoftFieldBg.copy(alpha = 0.5f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_note_input"),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Exemples rapides :",
                            style = MaterialTheme.typography.labelSmall.copy(color = SubtleText),
                        )
                        listOf("Emma Laurent", "Camille Moreau").forEach { suggestion ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = PlumSoftSurface,
                                border = BorderStroke(1.dp, SubtleBorder),
                                modifier = Modifier
                                    .clickable { onUpdateClientName(suggestion) }
                                    .testTag("quick_name_$suggestion"),
                            ) {
                                Text(
                                    text = suggestion,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = PlumAccent,
                                        fontWeight = FontWeight.Medium,
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Confirm CTA
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onConfirmBooking,
                    enabled = canConfirm,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PlumAccent,
                        contentColor = CardSurface,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("confirm_booking_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Confirmer ma réservation",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        ),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = "Démonstration : aucun paiement ni message réel envoyé.",
                    style = MaterialTheme.typography.labelSmall.copy(color = SubtleText),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun ServiceCard(
    service: ServiceType,
    durationMinutes: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = if (selected) {
            BorderStroke(2.dp, PlumAccent)
        } else {
            BorderStroke(1.dp, SubtleBorder)
        },
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier.testTag("service_card_${service.name}"),
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp)),
            ) {
                Image(
                    painter = painterResource(id = service.imageRes),
                    contentDescription = service.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(PlumAccent)
                            .border(1.5.dp, CardSurface, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Sélectionné",
                            tint = CardSurface,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = service.label,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = InkText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "(≈ ${formatDuration(durationMinutes)})",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MutedText,
                    fontSize = 12.sp,
                ),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun CommuneSelectButton(
    commune: Commune,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) PlumAccent else CardSurface,
        border = if (selected) null else BorderStroke(1.dp, SubtleBorder),
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .height(52.dp)
            .testTag("commune_button_${commune.name}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (!selected) {
                CommuneDot(commune = commune, size = 9.dp)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = commune.label,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = if (selected) CardSurface else InkText,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 15.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (selected) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(CardSurface),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Commune sélectionnée",
                        tint = PlumAccent,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DaySlotCard(
    day: WeekDayItem,
    selected: Boolean,
    sameSector: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = when {
            selected -> PlumAccent
            sameSector -> HoneyBg.copy(alpha = 0.65f)
            else -> CardSurface
        },
        border = when {
            selected -> null
            sameSector -> BorderStroke(1.dp, HoneyBorder)
            else -> BorderStroke(1.dp, SubtleBorder)
        },
        modifier = Modifier
            .width(84.dp)
            .height(64.dp)
            .testTag("day_card_${day.id}"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = day.chipLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = when {
                            selected -> CardSurface
                            sameSector -> HoneyText
                            else -> InkText
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = if (sameSector) "Secteur ★" else day.chipSubLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = when {
                            selected -> CardSurface.copy(alpha = 0.9f)
                            sameSector -> HoneyText.copy(alpha = 0.9f)
                            else -> MutedText
                        },
                        fontSize = 11.sp,
                    ),
                    maxLines = 1,
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(CardSurface.copy(alpha = 0.95f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = PlumAccent,
                        modifier = Modifier.size(11.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeSlotChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = { if (enabled) onClick() },
        shape = RoundedCornerShape(12.dp),
        color = when {
            selected -> PlumAccent
            !enabled -> SoftFieldBg
            else -> CardSurface
        },
        border = when {
            selected -> null
            !enabled -> BorderStroke(1.dp, SubtleBorder.copy(alpha = 0.6f))
            else -> BorderStroke(1.dp, SubtleBorder)
        },
        modifier = Modifier
            .height(48.dp)
            .width(84.dp)
            .alpha(if (enabled) 1f else 0.55f)
            .testTag("slot_chip_$label"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = if (enabled) label else "Occupé",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = when {
                        selected -> CardSurface
                        !enabled -> SubtleText
                        else -> InkText
                    },
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = if (enabled) 14.sp else 12.sp,
                ),
            )
        }
    }
}

@Composable
private fun BookingConfirmationContent(
    confirmation: BookingConfirmation,
    onViewInStylistAgenda: () -> Unit,
    onNewBooking: () -> Unit,
) {
    val apt = confirmation.appointment
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(PlumContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Réservation confirmée",
                        tint = PlumAccent,
                        modifier = Modifier.size(44.dp),
                    )
                }
                Text(
                    text = "Rendez-vous confirmé",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = InkText,
                        fontWeight = FontWeight.Bold,
                    ),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Votre demande de démonstration a été ajoutée immédiatement à l'agenda de la coiffeuse.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedText),
                    textAlign = TextAlign.Center,
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SubtleBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (confirmation.wasSameSectorDay) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = HoneyBg,
                            border = BorderStroke(1.dp, HoneyBorder),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = HoneyText,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Déjà dans votre secteur ce jour-là",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = HoneyText,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                            }
                        }
                    }

                    SummaryRow("Cliente", apt.clientDisplayName)
                    HorizontalDivider(color = SubtleBorder.copy(alpha = 0.6f))
                    SummaryRow("Prestation", "${apt.service.label} (≈ ${formatDuration(apt.durationMinutes)})")
                    HorizontalDivider(color = SubtleBorder.copy(alpha = 0.6f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Commune",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedText),
                        )
                        CommunePill(commune = apt.commune)
                    }
                    HorizontalDivider(color = SubtleBorder.copy(alpha = 0.6f))
                    SummaryRow("Créneau", "${confirmation.dayLabel} · ${apt.startFormatted} – ${apt.endFormatted}")
                    if (apt.note.isNotBlank()) {
                        HorizontalDivider(color = SubtleBorder.copy(alpha = 0.6f))
                        SummaryRow("Précision", apt.note)
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PlumSoftSurface,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = PlumAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Mode démo : aucun SMS envoyé, aucun paiement demandé, données conservées en mémoire uniquement.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedText),
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onViewInStylistAgenda,
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PlumAccent,
                        contentColor = CardSurface,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("view_in_agenda_button"),
                ) {
                    Text(
                        text = "Voir dans l'agenda coiffeuse",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }

                OutlinedButton(
                    onClick = onNewBooking,
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(1.5.dp, PlumAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("new_booking_button"),
                ) {
                    Text(
                        text = "Nouvelle réservation",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = PlumAccent,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = MutedText),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                color = InkText,
                fontWeight = FontWeight.SemiBold,
            ),
            textAlign = TextAlign.End,
        )
    }
}
