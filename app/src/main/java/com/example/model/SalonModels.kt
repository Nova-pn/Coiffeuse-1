package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CoueronBg
import com.example.ui.theme.CoueronDot
import com.example.ui.theme.CoueronText
import com.example.ui.theme.IndreBg
import com.example.ui.theme.IndreDot
import com.example.ui.theme.IndreText
import com.example.ui.theme.NantesBg
import com.example.ui.theme.NantesDot
import com.example.ui.theme.NantesText
import com.example.ui.theme.SaintHerblainBg
import com.example.ui.theme.SaintHerblainDot
import com.example.ui.theme.SaintHerblainText

enum class Commune(
    val label: String,
    val dotColor: Color,
    val softBg: Color,
    val onSoftText: Color,
) {
    SAINT_HERBLAIN(
        label = "Saint-Herblain",
        dotColor = SaintHerblainDot,
        softBg = SaintHerblainBg,
        onSoftText = SaintHerblainText,
    ),
    NANTES(
        label = "Nantes",
        dotColor = NantesDot,
        softBg = NantesBg,
        onSoftText = NantesText,
    ),
    COUERON(
        label = "Couëron",
        dotColor = CoueronDot,
        softBg = CoueronBg,
        onSoftText = CoueronText,
    ),
    INDRE(
        label = "Indre",
        dotColor = IndreDot,
        softBg = IndreBg,
        onSoftText = IndreText,
    ),
}

enum class ServiceType(
    val label: String,
    val shortDescription: String,
    val defaultDurationMinutes: Int,
    @DrawableRes val imageRes: Int,
) {
    MECHES(
        label = "Mèches",
        shortDescription = "Éclaircissement structuré et lumineux",
        defaultDurationMinutes = 90,
        imageRes = R.drawable.service_meches_1798635790428,
    ),
    OMBRE_HAIR(
        label = "Ombré Hair",
        shortDescription = "Fondu naturel racines vers pointes",
        defaultDurationMinutes = 120,
        imageRes = R.drawable.service_ombre_1798635790873,
    ),
    BALAYAGE(
        label = "Balayage",
        shortDescription = "Reflets soleil tout en douceur",
        defaultDurationMinutes = 105,
        imageRes = R.drawable.service_balayage_1798635790864,
    ),
}

enum class AppRole(val label: String) {
    CLIENT("Cliente"),
    STYLIST("Coiffeuse"),
}

enum class ClientTab {
    BOOKING,
    SERVICES,
}

enum class StylistTab {
    AGENDA,
    CLIENTS,
}

enum class ClientFileTab(val label: String) {
    HISTORIQUE("Historique"),
    DETAILS("Détails"),
    NOTES("Notes"),
}

data class WeekDayItem(
    val id: String,
    val shortDayName: String,
    val fullLabel: String,
    val chipLabel: String,
    val chipSubLabel: String,
)

data class Appointment(
    val id: String,
    val dayId: String,
    val startMinutes: Int, // minutes from midnight (e.g. 9*60 = 540 -> "09h00")
    val durationMinutes: Int,
    val clientId: String,
    val clientDisplayName: String,
    val commune: Commune,
    val service: ServiceType,
    val isNewlyBooked: Boolean = false,
    val note: String = "",
) {
    val endMinutes: Int get() = startMinutes + durationMinutes
    val startFormatted: String get() = formatMinutes(startMinutes)
    val endFormatted: String get() = formatMinutes(endMinutes)
}

data class HistoryEntry(
    val id: String,
    val dateLabel: String,
    val service: ServiceType,
    val durationMinutes: Int,
    val colorSummary: String,
    val commune: Commune,
    val isUpcoming: Boolean = false,
)

data class ClientProfile(
    val id: String,
    val fullName: String,
    val shortName: String,
    val phone: String,
    val commune: Commune,
    val neighborhood: String,
    val loyaltyLabel: String,
    val colorFormula: String,
    val processingTime: String,
    val hairNotes: String,
    val recommendedTouchUpDate: String,
    val history: List<HistoryEntry>,
    val photoGalleryCaption: String,
)

data class BookingConfirmation(
    val appointment: Appointment,
    val wasSameSectorDay: Boolean,
    val dayLabel: String,
)

data class MainUiState(
    val role: AppRole = AppRole.CLIENT,
    val clientTab: ClientTab = ClientTab.BOOKING,
    val stylistTab: StylistTab = StylistTab.AGENDA,
    val activeClientFileId: String? = null,
    val activeClientFileTab: ClientFileTab = ClientFileTab.HISTORIQUE,
    val serviceDurations: Map<ServiceType, Int> = ServiceType.entries.associateWith { it.defaultDurationMinutes },
    val weekDays: List<WeekDayItem> = emptyList(),
    val weekRangeLabel: String = "Lun. 29 déc. → Dim. 4 jan.",
    val clients: List<ClientProfile> = emptyList(),
    val appointments: List<Appointment> = emptyList(),
    val selectedService: ServiceType = ServiceType.MECHES,
    val selectedCommune: Commune = Commune.SAINT_HERBLAIN,
    val selectedDayId: String = "mar_30",
    val selectedSlotMinutes: Int = 9 * 60,
    val bookingClientName: String = "",
    val bookingNote: String = "",
    val bookingConfirmation: BookingConfirmation? = null,
    val selectedAgendaCommuneFilter: Commune? = null,
    val lastBookedBannerAppointmentId: String? = null,
    val weekOffsetIndex: Int = 0,
)

fun formatMinutes(totalMinutes: Int): String {
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return "%02dh%02d".format(h, m)
}

fun formatDuration(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h == 0 -> "${m} min"
        m == 0 -> "${h}h"
        else -> "%dh%02d".format(h, m)
    }
}
