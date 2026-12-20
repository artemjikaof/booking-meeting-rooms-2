package com.example.roombooking.presentation.events

import com.example.roombooking.domain.model.Event
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/** Условия фильтрации списка мероприятий. Даты — ISO "yyyy-MM-dd". */
data class EventFilter(
    val query: String = "",
    val roomId: Long? = null,
    val roomName: String? = null,
    val dateFrom: String? = null,
    val dateTo: String? = null
) {
    val isActive: Boolean
        get() = query.isNotBlank() || roomId != null || dateFrom != null || dateTo != null

    fun matches(e: Event): Boolean {
        if (query.isNotBlank() && !e.title.contains(query.trim(), ignoreCase = true)) return false
        if (roomId != null && e.roomId != roomId) return false
        // Мероприятие подходит, если его даты пересекаются с выбранным периодом
        if (dateFrom != null && e.dateEnd < dateFrom) return false
        if (dateTo != null && e.dateStart > dateTo) return false
        return true
    }
}

/** Общее для экранов «Мероприятия» и «Фильтр» текущее состояние фильтра. */
@Singleton
class EventFilterHolder @Inject constructor() {
    private val _filter = MutableStateFlow(EventFilter())
    val filter: StateFlow<EventFilter> = _filter.asStateFlow()

    fun set(value: EventFilter) { _filter.value = value }
    fun update(block: (EventFilter) -> EventFilter) { _filter.update(block) }
    fun reset() { _filter.value = EventFilter() }
}
