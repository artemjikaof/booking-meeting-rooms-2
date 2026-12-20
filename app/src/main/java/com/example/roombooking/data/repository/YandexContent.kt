package com.example.roombooking.data.repository

import com.example.roombooking.data.local.EventEntity
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Поля события, которыми приложение обменивается с Яндекс Календарём.
 * Нужны, чтобы понять, где событие менялось (в приложении, в Яндексе или в обоих местах).
 * participantsKey — канонический вид списка участников (см. Ics.participantsKey).
 */
data class YandexContent(
    val title: String,
    val start: String,      // "yyyy-MM-ddTHH:mm", местное время
    val end: String,
    val location: String,
    val description: String,
    val participantsKey: String
) {
    fun serialize(): String =
        listOf(title, start, end, location, description, participantsKey).joinToString(SEP)

    companion object {
        private const val SEP = "\u001F"
        private val FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")

        fun parse(raw: String?): YandexContent? {
            val p = raw?.split(SEP) ?: return null
            return if (p.size == 6) YandexContent(p[0], p[1], p[2], p[3], p[4], p[5]) else null
        }

        fun of(e: EventEntity, ownerEmail: String?) = YandexContent(
            title = e.title.trim(),
            start = "${e.dateStart}T${e.timeStart}",
            end = "${e.dateEnd}T${e.timeEnd}",
            location = e.roomName.trim(),
            description = e.description.trim(),
            participantsKey = Ics.participantsKeyOfText(e.participants, ownerEmail)
        )

        fun of(c: CalendarEventData, zone: ZoneId, ownerEmail: String?): YandexContent {
            val (desc, line) = Ics.splitDescription(c.description)
            val participants = Ics.remoteParticipants(c.attendees, line)
            return YandexContent(
                title = c.title.trim(),
                start = Instant.ofEpochMilli(c.dtStart).atZone(zone).format(FMT),
                end = Instant.ofEpochMilli(c.dtEnd).atZone(zone).format(FMT),
                location = c.location.trim(),
                description = desc.trim(),
                participantsKey = Ics.participantsKey(participants, ownerEmail)
            )
        }
    }
}

/**
 * Слияние по полям. Что менялось только с одной стороны — берём оттуда.
 * Если поле менялось с обеих сторон по-разному (или неизвестно, что было раньше) — побеждает Яндекс.
 */
fun mergeYandex(app: YandexContent, remote: YandexContent, base: YandexContent?): YandexContent {
    fun pick(a: String, r: String, b: String?): String = when {
        a == r -> a
        b == null -> r
        a == b -> r
        r == b -> a
        else -> r
    }
    return YandexContent(
        title = pick(app.title, remote.title, base?.title),
        start = pick(app.start, remote.start, base?.start),
        end = pick(app.end, remote.end, base?.end),
        location = pick(app.location, remote.location, base?.location),
        description = pick(app.description, remote.description, base?.description),
        participantsKey = pick(app.participantsKey, remote.participantsKey, base?.participantsKey)
    )
}
