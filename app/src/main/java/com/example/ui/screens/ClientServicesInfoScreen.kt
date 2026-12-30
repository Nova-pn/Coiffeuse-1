package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Commune
import com.example.model.MainUiState
import com.example.model.ServiceType
import com.example.ui.components.CommunePill
import com.example.ui.components.DurationStepperRow
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.InkText
import com.example.ui.theme.MutedText
import com.example.ui.theme.SubtleBorder

@Composable
fun ClientServicesInfoScreen(
    state: MainUiState,
    onAdjustDuration: (ServiceType, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Prestations & durées d'exemple",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = InkText,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Text(
                    text = "Ajustez librement les durées pour tester le calcul des créneaux. Aucun tarif n'est affiché dans cette maquette.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedText),
                )
            }
        }

        items(ServiceType.entries, key = { it.name }) { service ->
            val duration = state.serviceDurations[service] ?: service.defaultDurationMinutes
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = service.imageRes),
                            contentDescription = service.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(12.dp)),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = service.label,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = InkText,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = service.shortDescription,
                                style = MaterialTheme.typography.bodySmall.copy(color = MutedText),
                            )
                        }
                    }
                    DurationStepperRow(
                        label = "Durée ${service.label.lowercase()}",
                        durationMinutes = duration,
                        onDecrease = { onAdjustDuration(service, -15) },
                        onIncrease = { onAdjustDuration(service, 15) },
                    )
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
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Communes desservies",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = InkText,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CommunePill(commune = Commune.SAINT_HERBLAIN)
                        CommunePill(commune = Commune.NANTES)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CommunePill(commune = Commune.COUERON)
                        CommunePill(commune = Commune.INDRE)
                    }
                }
            }
        }
    }
}
