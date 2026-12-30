package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.StickyNote2
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClientFileTab
import com.example.model.ClientProfile
import com.example.model.HistoryEntry
import com.example.model.formatDuration
import com.example.ui.components.GreyAvatarPlaceholder
import com.example.ui.components.GreyPhotoSlotPlaceholder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.HoneyBg
import com.example.ui.theme.HoneyBorder
import com.example.ui.theme.HoneyIcon
import com.example.ui.theme.HoneyText
import com.example.ui.theme.InkText
import com.example.ui.theme.MutedText
import com.example.ui.theme.PeachBg
import com.example.ui.theme.PeachBorder
import com.example.ui.theme.PeachIcon
import com.example.ui.theme.PeachText
import com.example.ui.theme.PlumAccent
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.SoftFieldBg
import com.example.ui.theme.SubtleBorder

@Composable
fun ClientFileScreen(
    client: ClientProfile,
    activeTab: ClientFileTab,
    onSelectTab: (ClientFileTab) -> Unit,
    onSaveTechnicalInfo: (formula: String, processingTime: String, notes: String, touchUpDate: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showEditDialog by remember(client.id) { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Profile header with explicit grey avatar placeholder
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GreyAvatarPlaceholder(size = 92.dp, cornerRadius = 18.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = client.fullName,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = InkText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = null,
                            tint = InkText.copy(alpha = 0.78f),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = client.phone,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = InkText,
                                fontWeight = FontWeight.Medium,
                            ),
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = client.commune.dotColor,
                            modifier = Modifier.size(17.dp),
                        )
                        Text(
                            text = client.commune.label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = InkText,
                                fontWeight = FontWeight.Medium,
                            ),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PlumContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFE09F24),
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = client.loyaltyLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = PlumAccent,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                        }
                    }
                }
            }
        }

        // Segmented tabs: Historique | Détails | Notes
        item {
            ClientFileTabRow(
                activeTab = activeTab,
                onSelectTab = onSelectTab,
            )
        }

        when (activeTab) {
            ClientFileTab.HISTORIQUE -> {
                item {
                    HistorySectionCard(history = client.history)
                }
                item {
                    FormulaAndTimeRow(
                        colorFormula = client.colorFormula,
                        processingTime = client.processingTime,
                        onEditClick = { showEditDialog = true },
                    )
                }
                item {
                    NotesHighlightCard(
                        notes = client.hairNotes,
                        onEditClick = { showEditDialog = true },
                    )
                }
                item {
                    TouchUpCalloutCard(dateLabel = client.recommendedTouchUpDate)
                }
            }

            ClientFileTab.DETAILS -> {
                item {
                    FormulaAndTimeRow(
                        colorFormula = client.colorFormula,
                        processingTime = client.processingTime,
                        onEditClick = { showEditDialog = true },
                    )
                }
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Photos Avant / Après",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = InkText,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                                Text(
                                    text = client.photoGalleryCaption,
                                    style = MaterialTheme.typography.labelSmall.copy(color = MutedText),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                GreyPhotoSlotPlaceholder(
                                    label = "Avant",
                                    caption = "Emplacement photo",
                                    modifier = Modifier.weight(1f),
                                )
                                GreyPhotoSlotPlaceholder(
                                    label = "Après",
                                    caption = "Emplacement photo",
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Secteur & adresse (fictifs)",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = InkText,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Text(
                                text = "${client.neighborhood}, ${client.commune.label}",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MutedText),
                            )
                        }
                    }
                }
                item {
                    TouchUpCalloutCard(dateLabel = client.recommendedTouchUpDate)
                }
            }

            ClientFileTab.NOTES -> {
                item {
                    NotesHighlightCard(
                        notes = client.hairNotes,
                        onEditClick = { showEditDialog = true },
                    )
                }
                item {
                    TouchUpCalloutCard(dateLabel = client.recommendedTouchUpDate)
                }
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
                                text = "Modifier les informations techniques",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = InkText,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Button(
                                onClick = { showEditDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PlumContainer,
                                    contentColor = PlumAccent,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("edit_client_info_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Éditer formule, pose et notes",
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Back button matching mockup
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PlumAccent,
                    contentColor = CardSurface,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("back_to_agenda_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Retour à l'agenda",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showEditDialog) {
        EditClientInfoDialog(
            client = client,
            onDismiss = { showEditDialog = false },
            onSave = { formula, time, notes, touchUp ->
                onSaveTechnicalInfo(formula, time, notes, touchUp)
                showEditDialog = false
            },
        )
    }
}

@Composable
private fun ClientFileTabRow(
    activeTab: ClientFileTab,
    onSelectTab: (ClientFileTab) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PlumContainer.copy(alpha = 0.65f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        ClientFileTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val icon: ImageVector = when (tab) {
                ClientFileTab.HISTORIQUE -> Icons.Rounded.History
                ClientFileTab.DETAILS -> Icons.Outlined.Description
                ClientFileTab.NOTES -> Icons.AutoMirrored.Rounded.StickyNote2
            }
            Surface(
                onClick = { onSelectTab(tab) },
                shape = RoundedCornerShape(10.dp),
                color = if (selected) PlumAccent else Color.Transparent,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("client_file_tab_${tab.name}"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 4.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) CardSurface else InkText,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (selected) CardSurface else InkText,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun HistorySectionCard(history: List<HistoryEntry>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Historique des rendez-vous",
            style = MaterialTheme.typography.titleMedium.copy(
                color = InkText,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            ),
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SoftFieldBg.copy(alpha = 0.75f),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                history.forEachIndexed { index, entry ->
                    TimelineHistoryRow(
                        entry = entry,
                        isLast = index == history.lastIndex,
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineHistoryRow(
    entry: HistoryEntry,
    isLast: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        // Vertical plum timeline rail
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(20.dp),
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(if (entry.isUpcoming) entry.commune.dotColor else PlumAccent),
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(PlumAccent.copy(alpha = 0.45f)),
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 2.dp else 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = entry.dateLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = InkText,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Text(
                    text = entry.service.label,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = PlumAccent,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Temps de pose : ${formatDuration(entry.durationMinutes)} · Couleur : ${entry.colorSummary}",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MutedText,
                    fontStyle = FontStyle.Italic,
                ),
            )
        }
    }
}

@Composable
private fun FormulaAndTimeRow(
    colorFormula: String,
    processingTime: String,
    onEditClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            onClick = onEditClick,
            shape = RoundedCornerShape(14.dp),
            color = SoftFieldBg.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
                .weight(1.25f)
                .testTag("formula_card"),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = PlumAccent,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(20.dp),
                )
                Column {
                    Text(
                        text = "Formule couleur",
                        style = MaterialTheme.typography.labelMedium.copy(color = MutedText),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = colorFormula,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = InkText,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
        }

        Surface(
            onClick = onEditClick,
            shape = RoundedCornerShape(14.dp),
            color = SoftFieldBg.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier
                .weight(1f)
                .testTag("processing_time_card"),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = InkText.copy(alpha = 0.78f),
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(20.dp),
                )
                Column {
                    Text(
                        text = "Temps de pose",
                        style = MaterialTheme.typography.labelMedium.copy(color = MutedText),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = processingTime,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = InkText,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun NotesHighlightCard(
    notes: String,
    onEditClick: () -> Unit,
) {
    Surface(
        onClick = onEditClick,
        shape = RoundedCornerShape(14.dp),
        color = HoneyBg,
        border = BorderStroke(1.dp, HoneyBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("client_notes_card"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.StickyNote2,
                contentDescription = null,
                tint = HoneyIcon,
                modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Notes",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = HoneyText,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = notes.ifBlank { "Aucune note enregistrée. Touchez pour ajouter." },
                    style = MaterialTheme.typography.bodyMedium.copy(color = HoneyText),
                )
            }
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = "Modifier les notes",
                tint = HoneyText.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun TouchUpCalloutCard(dateLabel: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PeachBg,
        border = BorderStroke(1.dp, PeachBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("touchup_date_card"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = PeachIcon,
                modifier = Modifier.size(24.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Prochaine retouche conseillée",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = PeachText.copy(alpha = 0.88f),
                        fontWeight = FontWeight.Medium,
                    ),
                )
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = PeachText,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = null,
                tint = PeachIcon,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun EditClientInfoDialog(
    client: ClientProfile,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit,
) {
    var formula by remember { mutableStateOf(client.colorFormula) }
    var processingTime by remember { mutableStateOf(client.processingTime) }
    var notes by remember { mutableStateOf(client.hairNotes) }
    var touchUpDate by remember { mutableStateOf(client.recommendedTouchUpDate) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = {
            Text(
                text = "Modifier — ${client.fullName}",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = formula,
                    onValueChange = { formula = it },
                    label = { Text("Formule couleur") },
                    singleLine = false,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = processingTime,
                    onValueChange = { processingTime = it },
                    label = { Text("Temps de pose") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = touchUpDate,
                    onValueChange = { touchUpDate = it },
                    label = { Text("Date conseillée retouche") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(formula, processingTime, notes, touchUpDate) },
                colors = ButtonDefaults.buttonColors(containerColor = PlumAccent),
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler", color = MutedText)
            }
        },
    )
}
