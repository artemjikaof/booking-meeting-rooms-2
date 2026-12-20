package com.example.roombooking.data.repository

import com.example.roombooking.data.local.EventEntity
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Поля события, которыми приложение обменивается с системным календарём.
 * Даты хранятся строкой "yyyy-MM-ddTHH:mm", поэтому сравнение идёт с точностью до минуты.
 */
data class EventContent(
    val title: String,
    val start: String,
    val end: String,
    val location: String,
    val description: String
) {
    fun serialize(): String = listOf(title, start, end, location, description).joinToString(SEP)

    companion object {
        private const val SEP = "\u001F"
        private val FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")

        fun parse(raw: String?): EventContent? {
            val p = raw?.split(SEP) ?: return null
            return if (p.size == 5) EventContent(p[0], p[1], p[2], p[3], p[4]) else null
        }

        fun of(e: EventEntity) = EventContent(
            title = e.title.trim(),
            start = "${e.dateStart}T${e.timeStart}",
            end = "${e.dateEnd}T${e.timeEnd}",
            location = e.roomName.trim(),
            description = e.description.trim()
        )

        fun of(c: CalendarEventData, zone: ZoneId): EventContent {
            // У повторяющихся событий DTEND может быть пустым (0) — считаем длительность в час
            val endMs = if (c.dtEnd > c.dtStart) c.dtEnd else c.dtStart + 3_600_000L
            return EventContent(
                title = c.title.trim(),
                start = Instant.ofEpochMilli(c.dtStart).atZone(zone).format(FMT),
                end = Instant.ofEpochMilli(endMs).atZone(zone).format(FMT),
                location = c.location.trim(),
                description = c.description.trim()
            )
        }
    }
}

/** Что делать с событием, которое есть и в приложении, и в системном календаре. */
enum class SyncDecision { IN_SYNC, TAKE_CALENDAR, PUSH_APP, CONFLICT }

/**
 * Трёхстороннее сравнение. base — версия на момент последней синхронизации:
 * по ней видно, с какой стороны событие менялось.
 */
fun decideSync(app: EventContent, cal: EventContent, base: EventContent?): SyncDecision = when {
    app == cal -> SyncDecision.IN_SYNC
    base != null && app == base -> SyncDecision.TAKE_CALENDAR   // менялось только в календаре
    base != null && cal == base -> SyncDecision.PUSH_APP        // менялось только в приложении
    else -> SyncDecision.CONFLICT                               // менялось с обеих сторон / база неизвестна
}

/**
 * Объединение по полям. Возвращает null, если какое-то поле изменено в обоих местах
 * по-разному (или неизвестно, кто его менял) — тогда объединить нельзя.
 */
fun mergeContent(app: EventContent, cal: EventContent, base: EventContent?): EventContent? {
    fun pick(a: String, c: String, b: String?): String? = when {
        a == c -> a
        b == null -> null
        a == b -> c
        c == b -> a
        else -> null
    }
    return EventContent(
        title = pick(app.title, cal.title, base?.title) ?: return null,
        start = pick(app.start, cal.start, base?.start) ?: return null,
        end = pick(app.end, cal.end, base?.end) ?: return null,
        location = pick(app.location, cal.location, base?.location) ?: return null,
        description = pick(app.description, cal.description, base?.description) ?: return null
    )
}
