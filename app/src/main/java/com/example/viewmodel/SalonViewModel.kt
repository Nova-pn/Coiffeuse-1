package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.SeedData
import com.example.model.AppRole
import com.example.model.Appointment
import com.example.model.BookingConfirmation
import com.example.model.ClientFileTab
import com.example.model.ClientProfile
import com.example.model.ClientTab
import com.example.model.Commune
import com.example.model.HistoryEntry
import com.example.model.MainUiState
import com.example.model.ServiceType
import com.example.model.StylistTab
import com.example.model.WeekDayItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class SalonViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        MainUiState(
            weekDays = SeedData.weekDays,
            clients = SeedData.clients,
            appointments = SeedData.initialAppointments,
            selectedService = ServiceType.MECHES,
            selectedCommune = Commune.SAINT_HERBLAIN,
            selectedDayId = "mar_30",
            selectedSlotMinutes = 10 * 60 + 30,
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        syncRecommendedDayAndSlot(Commune.SAINT_HERBLAIN, ServiceType.MECHES)
    }

    fun switchRole(role: AppRole) {
        _uiState.update { current ->
            current.copy(
                role = role,
                activeClientFileId = if (role == AppRole.CLIENT) null else current.activeClientFileId,
            )
        }
    }

    fun toggleRole() {
        val next = if (_uiState.value.role == AppRole.CLIENT) AppRole.STYLIST else AppRole.CLIENT
        switchRole(next)
    }

    fun selectClientTab(tab: ClientTab) {
        _uiState.update { it.copy(clientTab = tab) }
    }

    fun selectStylistTab(tab: StylistTab) {
        _uiState.update {
            it.copy(
                stylistTab = tab,
                activeClientFileId = null,
            )
        }
    }

    fun openClientFile(clientId: String, initialTab: ClientFileTab = ClientFileTab.HISTORIQUE) {
        _uiState.update {
            it.copy(
                role = AppRole.STYLIST,
                activeClientFileId = clientId,
                activeClientFileTab = initialTab,
            )
        }
    }

    fun closeClientFile() {
        _uiState.update { it.copy(activeClientFileId = null) }
    }

    fun selectClientFileTab(tab: ClientFileTab) {
        _uiState.update { it.copy(activeClientFileTab = tab) }
    }

    fun selectService(service: ServiceType) {
        _uiState.update { it.copy(selectedService = service) }
        val state = _uiState.value
        val validSlots = getAvailableSlots(state.selectedDayId, service, state)
        if (validSlots.isNotEmpty() && state.selectedSlotMinutes !in validSlots) {
            _uiState.update { it.copy(selectedSlotMinutes = validSlots.first()) }
        }
    }

    fun adjustServiceDuration(service: ServiceType, deltaMinutes: Int) {
        _uiState.update { state ->
            val current = state.serviceDurations[service] ?: service.defaultDurationMinutes
            val updated = (current + deltaMinutes).coerceIn(45, 240)
            state.copy(
                serviceDurations = state.serviceDurations.toMutableMap().apply {
                    put(service, updated)
                }
            )
        }
    }

    fun selectCommune(commune: Commune) {
        syncRecommendedDayAndSlot(commune, _uiState.value.selectedService)
    }

    private fun syncRecommendedDayAndSlot(commune: Commune, service: ServiceType) {
        val state = _uiState.value
        val orderedDays = getOrderedDaysForCommune(commune, state)
        val chosenDay = orderedDays.firstOrNull { day ->
            getAvailableSlots(day.id, service, state).isNotEmpty()
        } ?: orderedDays.first()
        val chosenSlot = getAvailableSlots(chosenDay.id, service, state).firstOrNull()
            ?: SeedData.candidateSlotMinutes.first()
        _uiState.update {
            it.copy(
                selectedCommune = commune,
                selectedDayId = chosenDay.id,
                selectedSlotMinutes = chosenSlot,
            )
        }
    }

    fun selectDay(dayId: String) {
        val state = _uiState.value
        val available = getAvailableSlots(dayId, state.selectedService, state)
        _uiState.update {
            it.copy(
                selectedDayId = dayId,
                selectedSlotMinutes = if (available.isNotEmpty() && it.selectedSlotMinutes !in available) {
                    available.first()
                } else {
                    it.selectedSlotMinutes
                },
            )
        }
    }

    fun selectSlot(startMinutes: Int) {
        _uiState.update { it.copy(selectedSlotMinutes = startMinutes) }
    }

    fun updateBookingClientName(name: String) {
        _uiState.update { it.copy(bookingClientName = name) }
    }

    fun updateBookingNote(note: String) {
        _uiState.update { it.copy(bookingNote = note) }
    }

    fun isSameSectorDay(dayId: String, commune: Commune, state: MainUiState = _uiState.value): Boolean {
        return state.appointments.any { it.dayId == dayId && it.commune == commune }
    }

    fun getOrderedDaysForCommune(commune: Commune, state: MainUiState = _uiState.value): List<WeekDayItem> {
        val sameSector = state.weekDays.filter { isSameSectorDay(it.id, commune, state) }
        val otherDays = state.weekDays.filterNot { isSameSectorDay(it.id, commune, state) }
        return sameSector + otherDays
    }

    fun getAvailableSlots(dayId: String, service: ServiceType, state: MainUiState = _uiState.value): List<Int> {
        val duration = state.serviceDurations[service] ?: service.defaultDurationMinutes
        val dayAppointments = state.appointments.filter { it.dayId == dayId }
        return SeedData.candidateSlotMinutes.filter { candidateStart ->
            val candidateEnd = candidateStart + duration
            dayAppointments.none { existing ->
                candidateStart < existing.endMinutes && candidateEnd > existing.startMinutes
            }
        }
    }

    fun confirmBooking() {
        val state = _uiState.value
        val duration = state.serviceDurations[state.selectedService] ?: state.selectedService.defaultDurationMinutes
        val dayItem = state.weekDays.firstOrNull { it.id == state.selectedDayId } ?: state.weekDays.first()
        val wasSameSector = isSameSectorDay(dayItem.id, state.selectedCommune, state)

        val rawName = state.bookingClientName.trim()
        val displayFullName = rawName.ifBlank { "Camille Moreau" }

        // Reuse existing client if matching full name or first name (case-insensitive), else create a demo record
        val existingClient = state.clients.firstOrNull {
            it.fullName.equals(displayFullName, ignoreCase = true) ||
                it.shortName.equals(displayFullName, ignoreCase = true)
        }

        val targetClientId: String
        val shortDisplayName: String
        val updatedClients: List<ClientProfile>

        val newHistoryEntry = HistoryEntry(
            id = "h_${UUID.randomUUID()}",
            dateLabel = "${dayItem.fullLabel} (à venir)",
            service = state.selectedService,
            durationMinutes = duration,
            colorSummary = state.bookingNote.trim().ifBlank { "à définir au diagnostic" },
            commune = state.selectedCommune,
            isUpcoming = true,
        )

        if (existingClient != null) {
            targetClientId = existingClient.id
            shortDisplayName = existingClient.shortName
            updatedClients = state.clients.map { client ->
                if (client.id == existingClient.id) {
                    client.copy(history = listOf(newHistoryEntry) + client.history)
                } else {
                    client
                }
            }
        } else {
            targetClientId = "cli_${UUID.randomUUID()}"
            val parts = displayFullName.split(" ").filter { it.isNotBlank() }
            shortDisplayName = if (parts.size >= 2) {
                "${parts[0]} ${parts[1].first().uppercase()}."
            } else {
                displayFullName
            }
            val newClient = ClientProfile(
                id = targetClientId,
                fullName = displayFullName,
                shortName = shortDisplayName,
                phone = "06 00 00 00 00",
                commune = state.selectedCommune,
                neighborhood = "Secteur ${state.selectedCommune.label}",
                loyaltyLabel = "Nouvelle cliente",
                colorFormula = "À définir lors du diagnostic",
                processingTime = "À ajuster selon le cheveu",
                hairNotes = state.bookingNote.trim().ifBlank { "Fiche créée depuis la réservation démo." },
                recommendedTouchUpDate = "À définir après le 1er RDV",
                photoGalleryCaption = "Emplacement photo initial",
                history = listOf(newHistoryEntry),
            )
            updatedClients = listOf(newClient) + state.clients
        }

        val newAppointment = Appointment(
            id = "apt_${UUID.randomUUID()}",
            dayId = dayItem.id,
            startMinutes = state.selectedSlotMinutes,
            durationMinutes = duration,
            clientId = targetClientId,
            clientDisplayName = shortDisplayName,
            commune = state.selectedCommune,
            service = state.selectedService,
            isNewlyBooked = true,
            note = state.bookingNote.trim(),
        )

        val updatedAppointments = (state.appointments + newAppointment)
            .sortedWith(compareBy({ dayOrderIndex(it.dayId, state.weekDays) }, { it.startMinutes }))

        _uiState.update {
            it.copy(
                clients = updatedClients,
                appointments = updatedAppointments,
                bookingConfirmation = BookingConfirmation(
                    appointment = newAppointment,
                    wasSameSectorDay = wasSameSector,
                    dayLabel = dayItem.fullLabel,
                ),
                lastBookedBannerAppointmentId = newAppointment.id,
            )
        }
    }

    fun startNewBooking() {
        _uiState.update {
            it.copy(
                bookingConfirmation = null,
                bookingNote = "",
            )
        }
        syncRecommendedDayAndSlot(_uiState.value.selectedCommune, _uiState.value.selectedService)
    }

    fun viewConfirmationInStylistAgenda() {
        _uiState.update {
            it.copy(
                role = AppRole.STYLIST,
                stylistTab = StylistTab.AGENDA,
                activeClientFileId = null,
                selectedAgendaCommuneFilter = null,
            )
        }
    }

    fun dismissBookedBanner() {
        _uiState.update { it.copy(lastBookedBannerAppointmentId = null) }
    }

    fun toggleAgendaCommuneFilter(commune: Commune?) {
        _uiState.update { state ->
            state.copy(
                selectedAgendaCommuneFilter = if (state.selectedAgendaCommuneFilter == commune) null else commune
            )
        }
    }

    fun updateClientTechnicalInfo(
        clientId: String,
        formula: String,
        processingTime: String,
        notes: String,
        touchUpDate: String,
    ) {
        _uiState.update { state ->
            state.copy(
                clients = state.clients.map { client ->
                    if (client.id == clientId) {
                        client.copy(
                            colorFormula = formula.trim().ifBlank { client.colorFormula },
                            processingTime = processingTime.trim().ifBlank { client.processingTime },
                            hairNotes = notes.trim(),
                            recommendedTouchUpDate = touchUpDate.trim().ifBlank { client.recommendedTouchUpDate },
                        )
                    } else {
                        client
                    }
                }
            )
        }
    }

    fun shiftDemoWeek(delta: Int) {
        _uiState.update { state ->
            val nextIndex = (state.weekOffsetIndex + delta).coerceIn(-1, 1)
            val label = when (nextIndex) {
                -1 -> "Lun. 22 déc. → Dim. 28 déc."
                1 -> "Lun. 5 jan. → Dim. 11 jan."
                else -> "Lun. 29 déc. → Dim. 4 jan."
            }
            state.copy(weekOffsetIndex = nextIndex, weekRangeLabel = label)
        }
    }

    private fun dayOrderIndex(dayId: String, days: List<WeekDayItem>): Int {
        return days.indexOfFirst { it.id == dayId }.takeIf { it >= 0 } ?: 99
    }
}
