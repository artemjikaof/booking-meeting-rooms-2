package com.example.roombooking.data.repository

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/** Участник события: e-mail и (необязательно) отображаемое имя. */
data class IcsAttendee(val email: String, val name: String? = null)

/** Событие, прочитанное из iCalendar. Время — в миллисекундах UTC. */
data class IcsEvent(
    val uid: String,
    val summary: String,
    val description: String,
    val location: String,
    val startMs: Long,
    val endMs: Long,
    val organizer: IcsAttendee?,
    val attendees: List<IcsAttendee>
)

/** Список участников из приложения: настоящие приглашённые (с e-mail) и просто имена. */
data class ParsedParticipants(val attendees: List<IcsAttendee>, val names: List<String>)

/** Данные для создания нового события в Яндексе. */
data class IcsDraft(
    val summary: String,
    val description: String,
    val location: String,
    val start: Instant,
    val end: Instant,
    val attendees: List<IcsAttendee>,
    val ownerEmail: String?
)

/** Данные для правки уже существующего события в Яндексе. */
data class IcsUpdate(
    val summary: String,
    val description: String,
    val location: String,
    val start: Instant,
    val end: Instant,
    val newAttendees: List<IcsAttendee>,
    val ownerEmail: String?,
    val zone: ZoneId = ZoneId.systemDefault(),
    val now: Instant = Instant.now()
)

/** Разбор и сборка iCalendar. Чистый Kotlin, без Android — поэтому легко проверяется тестами. */
object Ics {
    private const val CRLF = "\r\n"
    private val UTC_FMT: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC)
    private val LOCAL_FMTS = listOf(
        DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss"),
        DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmm")
    )
    private val EMAIL = Regex("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}")
    private val NAMES_MARK = Regex("(^|\\n)Участники: ")

    // ─── Строки и свойства ────────────────────────────────────────────────

    /** Длинные строки в ICS переносятся (продолжение начинается с пробела) — склеиваем. */
    fun unfold(s: String): String = s.replace(Regex("\r?\n[ \t]"), "")

    fun lines(s: String): List<String> =
        unfold(s).split(Regex("\r?\n")).filter { it.isNotEmpty() }

    class Prop(val name: String, val params: Map<String, String>, val value: String, val raw: String)

    fun parseProp(line: String): Prop? {
        var inQuotes = false
        var idx = -1
        for (i in line.indices) {
            val c = line[i]
            if (c == '"') inQuotes = !inQuotes
            else if (c == ':' && !inQuotes) { idx = i; break }
        }
        if (idx <= 0) return null
        val parts = splitOutsideQuotes(line.substring(0, idx), ';')
        val params = mutableMapOf<String, String>()
        parts.drop(1).forEach { p ->
            val eq = p.indexOf('=')
            if (eq > 0) params[p.substring(0, eq).uppercase()] = p.substring(eq + 1).trim().trim('"')
        }
        return Prop(parts[0].trim().uppercase(), params, line.substring(idx + 1), line)
    }

    private fun splitOutsideQuotes(s: String, sep: Char): List<String> {
        val out = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        for (c in s) {
            if (c == '"') { inQuotes = !inQuotes; cur.append(c) }
            else if (c == sep && !inQuotes) { out.add(cur.toString()); cur.clear() }
            else cur.append(c)
        }
        out.add(cur.toString())
        return out
    }

    fun escapeText(s: String): String = s
        .replace("\\", "\\\\").replace(";", "\\;").replace(",", "\\,")
        .replace("\r\n", "\n").replace("\n", "\\n")

    fun unescapeText(s: String): String =
        Regex("\\\\(.)").replace(s) { m ->
            when (m.groupValues[1]) {
                "n", "N" -> "\n"
                else -> m.groupValues[1]
            }
        }

    /** Складывает строку по правилам RFC 5545: не больше 75 байт в строке, продолжение с пробела. */
    fun fold(line: String): String {
        if (line.toByteArray(Charsets.UTF_8).size <= 75) return line
        val sb = StringBuilder()
        var count = 0
        var i = 0
        while (i < line.length) {
            val cp = line.codePointAt(i)
            val ch = String(Character.toChars(cp))
            val n = ch.toByteArray(Charsets.UTF_8).size
            if (count + n > 75) { sb.append(CRLF).append(' '); count = 1 }
            sb.append(ch)
            count += n
            i += Character.charCount(cp)
        }
        return sb.toString()
    }

    // ─── Даты ─────────────────────────────────────────────────────────────

    private fun zoneOf(tzid: String, fallback: ZoneId): ZoneId {
        val t = tzid.trim().trim('"')
        try { return ZoneId.of(t) } catch (e: Exception) { /* пробуем дальше */ }
        val parts = t.split('/')
        if (parts.size >= 2) {
            try { return ZoneId.of(parts.takeLast(2).joinToString("/")) } catch (e: Exception) { /* дальше */ }
        }
        return fallback
    }

    /** Возвращает (время в мс UTC, это событие на весь день?) или null, если дату не прочитать. */
    fun parseDate(p: Prop, zone: ZoneId): Pair<Long, Boolean>? {
        val v = p.value.trim()
        return try {
            val isDate = p.params["VALUE"].equals("DATE", true) || (v.length == 8 && v.all { it.isDigit() })
            if (isDate) {
                val d = LocalDate.parse(v, DateTimeFormatter.BASIC_ISO_DATE)
                Pair(d.atStartOfDay(zone).toInstant().toEpochMilli(), true)
            } else {
                val utc = v.endsWith("Z", ignoreCase = true)
                val raw = v.removeSuffix("Z").removeSuffix("z")
                val ldt = LOCAL_FMTS.firstNotNullOfOrNull { f ->
                    try { LocalDateTime.parse(raw, f) } catch (e: Exception) { null }
                } ?: return null
                val z = when {
                    utc -> ZoneOffset.UTC
                    p.params["TZID"] != null -> zoneOf(p.params["TZID"]!!, zone)
                    else -> zone    // «плавающее» время — местное время читающего
                }
                Pair(ldt.atZone(z).toInstant().toEpochMilli(), false)
            }
        } catch (e: Exception) {
            null
        }
    }

    // ─── Чтение событий ───────────────────────────────────────────────────

    /**
     * Строки каждого верхнеуровневого VEVENT. VTIMEZONE и вложенные компоненты (VALARM)
     * пропускаем: в VTIMEZONE есть свои DTSTART вроде 16010101T000000 — именно они раньше
     * попадали в события как дата 01.01.1601.
     */
    fun vevents(ics: String): List<List<String>> {
        val out = mutableListOf<List<String>>()
        var cur: MutableList<String>? = null
        var depth = 0
        for (line in lines(ics)) {
            val up = line.uppercase()
            val c = cur
            if (c == null) {
                if (up == "BEGIN:VEVENT") { cur = mutableListOf(); depth = 0 }
                continue
            }
            when {
                up == "END:VEVENT" && depth == 0 -> { out.add(c); cur = null }
                up.startsWith("BEGIN:") -> depth++
                up.startsWith("END:") -> depth--
                depth == 0 -> c.add(line)
            }
        }
        return out
    }

    private fun readTimes(props: List<Prop>, zone: ZoneId): Pair<Long, Long>? {
        val s = props.firstOrNull { it.name == "DTSTART" }?.let { parseDate(it, zone) } ?: return null
        val startMs = s.first
        val year = Instant.ofEpochMilli(startMs).atZone(ZoneOffset.UTC).year
        if (year < 1990 || year > 2100) return null
        var endMs: Long? = props.firstOrNull { it.name == "DTEND" }?.let { parseDate(it, zone) }?.first
        if (endMs == null) {
            val dur = props.firstOrNull { it.name == "DURATION" }?.value?.trim()
            endMs = dur?.let { try { startMs + Duration.parse(it).toMillis() } catch (e: Exception) { null } }
        }
        if (endMs == null) endMs = startMs + if (s.second) 86_400_000L else 3_600_000L
        if (s.second && endMs > startMs) endMs -= 60_000L      // у события на весь день конец «не включительно»
        if (endMs <= startMs) endMs = startMs + 3_600_000L
        return startMs to endMs
    }

    private fun attendeeOf(p: Prop): IcsAttendee? {
        val v = p.value.trim()
        if (!v.startsWith("mailto:", ignoreCase = true)) return null
        val email = v.substring(7).trim().lowercase()
        if (email.isEmpty()) return null
        return IcsAttendee(email, p.params["CN"]?.trim()?.takeIf { it.isNotBlank() })
    }

    private fun eventOf(block: List<String>, zone: ZoneId): IcsEvent? {
        val props = block.mapNotNull { parseProp(it) }
        if (props.any { it.name == "RECURRENCE-ID" }) return null            // отдельный экземпляр серии
        if (props.firstOrNull { it.name == "STATUS" }?.value?.trim().equals("CANCELLED", true)) return null
        val uid = props.firstOrNull { it.name == "UID" }?.value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val (startMs, endMs) = readTimes(props, zone) ?: return null
        fun text(name: String) = unescapeText(props.firstOrNull { it.name == name }?.value ?: "")
        return IcsEvent(
            uid = uid,
            summary = text("SUMMARY"),
            description = text("DESCRIPTION"),
            location = text("LOCATION"),
            startMs = startMs,
            endMs = endMs,
            organizer = props.firstOrNull { it.name == "ORGANIZER" }?.let { attendeeOf(it) },
            attendees = props.filter { it.name == "ATTENDEE" }.mapNotNull { attendeeOf(it) }
        )
    }

    fun parseEvents(ics: String, zone: ZoneId = ZoneId.systemDefault()): List<IcsEvent> =
        vevents(ics).mapNotNull { eventOf(it, zone) }

    // ─── Участники ────────────────────────────────────────────────────────

    /** «Иванов, ivan@x.ru, Пётр <petr@x.ru>» → приглашённые (с e-mail) и просто имена. */
    fun parseParticipants(text: String): ParsedParticipants {
        val attendees = mutableListOf<IcsAttendee>()
        val names = mutableListOf<String>()
        text.split(Regex("[,;\n]")).map { it.trim() }.filter { it.isNotEmpty() }.forEach { token ->
            val m = EMAIL.find(token)
            if (m != null) {
                val email = m.value.lowercase()
                val name = token.replace(m.value, "").replace(Regex("[<>()\"]"), "").trim().ifBlank { null }
                if (attendees.none { it.email == email }) attendees += IcsAttendee(email, name)
            } else if (names.none { it.equals(token, ignoreCase = true) }) {
                names += token
            }
        }
        return ParsedParticipants(attendees, names)
    }

    fun formatParticipant(a: IcsAttendee): String {
        val n = a.name?.replace(Regex("[,;<>\"\n]"), " ")?.trim().orEmpty()
        return if (n.isBlank()) a.email else "$n <${a.email}>"
    }

    /** Текст участников для поля в приложении (владелец календаря в список не включаем). */
    fun participantsText(p: ParsedParticipants, ownerEmail: String?): String =
        (p.attendees.filter { it.email != ownerEmail?.lowercase() }.map { formatParticipant(it) } + p.names)
            .joinToString(", ")

    /** Канонический вид списка участников — для сравнения версий (порядок и регистр не важны). */
    fun participantsKey(p: ParsedParticipants, ownerEmail: String?): String =
        (p.attendees.map { it.email }.filter { it != ownerEmail?.lowercase() } + p.names.map { it.lowercase() })
            .distinct().sorted().joinToString(",")

    fun participantsKeyOfText(text: String, ownerEmail: String?): String =
        participantsKey(parseParticipants(text), ownerEmail)

    /** Участники из Яндекса: настоящие приглашённые + строка «Участники: …» в описании. */
    fun remoteParticipants(attendees: List<IcsAttendee>, descriptionLine: String?): ParsedParticipants {
        val fromLine = descriptionLine?.let { parseParticipants(it) } ?: ParsedParticipants(emptyList(), emptyList())
        val all = (attendees + fromLine.attendees).distinctBy { it.email }
        return ParsedParticipants(all, fromLine.names)
    }

    /** Делит описание на текст и строку «Участники: …» (имена без e-mail хранятся в ней). */
    fun splitDescription(desc: String): Pair<String, String?> {
        val m = NAMES_MARK.findAll(desc).lastOrNull() ?: return desc to null
        val before = desc.substring(0, m.range.first).trimEnd('\n')
        val line = desc.substring(m.range.last + 1).trim()
        return before to line.ifBlank { null }
    }

    fun composeDescription(desc: String, names: List<String>): String {
        if (names.isEmpty()) return desc
        return (if (desc.isBlank()) "" else desc.trimEnd('\n') + "\n\n") + "Участники: " + names.joinToString(", ")
    }

    fun ownerEmailFor(login: String?): String? {
        val l = login?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return (if (l.contains("@")) l else "$l@yandex.ru").lowercase()
    }

    // ─── Сборка ───────────────────────────────────────────────────────────

    private fun cn(name: String?): String {
        val n = name?.replace("\"", "")?.replace(Regex("[\r\n]"), " ")?.trim().orEmpty()
        return if (n.isEmpty()) "" else ";CN=\"$n\""
    }

    private fun organizerLine(email: String) = "ORGANIZER:mailto:$email"

    private fun attendeeLine(a: IcsAttendee, chair: Boolean = false) =
        if (chair) "ATTENDEE;ROLE=CHAIR;PARTSTAT=ACCEPTED:mailto:${a.email}"
        else "ATTENDEE${cn(a.name)};ROLE=REQ-PARTICIPANT;PARTSTAT=NEEDS-ACTION;RSVP=TRUE:mailto:${a.email}"

    private fun join(lines: List<String>) = lines.joinToString("") { fold(it) + CRLF }

    /** Новое событие. Если есть приглашённые — добавляем организатора и участников. */
    fun buildNew(uid: String, d: IcsDraft, now: Instant = Instant.now()): String {
        val l = mutableListOf(
            "BEGIN:VCALENDAR", "VERSION:2.0", "PRODID:-//RoomBooking//EN", "CALSCALE:GREGORIAN",
            "BEGIN:VEVENT",
            "UID:$uid",
            "DTSTAMP:${UTC_FMT.format(now)}",
            "DTSTART:${UTC_FMT.format(d.start)}",
            "DTEND:${UTC_FMT.format(d.end)}",
            "SUMMARY:${escapeText(d.summary)}",
            "DESCRIPTION:${escapeText(d.description)}",
            "LOCATION:${escapeText(d.location)}",
            "SEQUENCE:0",
            "TRANSP:OPAQUE"
        )
        val owner = d.ownerEmail?.lowercase()
        if (d.attendees.isNotEmpty()) {
            if (owner != null) {
                l += organizerLine(owner)
                l += attendeeLine(IcsAttendee(owner), chair = true)
            }
            d.attendees.filter { it.email != owner }.forEach { l += attendeeLine(it) }
        }
        l += "END:VEVENT"
        l += "END:VCALENDAR"
        return join(l)
    }

    /** UID первого основного события в файле. */
    fun uidOf(ics: String): String? =
        vevents(ics).firstNotNullOfOrNull { block ->
            val props = block.mapNotNull { parseProp(it) }
            if (props.any { it.name == "RECURRENCE-ID" }) null
            else props.firstOrNull { it.name == "UID" }?.value?.trim()?.takeIf { it.isNotEmpty() }
        }

    /**
     * Правка существующего события «на месте»: меняем только поля, за которые отвечает приложение
     * (название, описание, место, время), а UID, организатор, уже добавленные участники,
     * напоминания, повторения и прочее остаются как есть. Новых участников добавляем.
     * Возвращает null, если в файле нет основного события.
     */
    fun updateExisting(existing: String, u: IcsUpdate): String? {
        val all = lines(existing)

        // Границы основного VEVENT (экземпляры серии с RECURRENCE-ID пропускаем)
        var begin = -1
        var end = -1
        var i = 0
        while (i < all.size) {
            if (all[i].equals("BEGIN:VEVENT", ignoreCase = true)) {
                var depth = 0
                var j = i + 1
                var isOverride = false
                while (j < all.size) {
                    val up = all[j].uppercase()
                    if (up == "END:VEVENT" && depth == 0) break
                    if (up.startsWith("BEGIN:")) depth++
                    else if (up.startsWith("END:")) depth--
                    else if (depth == 0 && up.startsWith("RECURRENCE-ID")) isOverride = true
                    j++
                }
                if (j >= all.size) return null
                if (!isOverride && begin < 0) { begin = i; end = j }
                i = j + 1
            } else i++
        }
        if (begin < 0) return null

        val kept = mutableListOf<String>()
        val timeLines = mutableListOf<String>()
        val topProps = mutableListOf<Prop>()
        val existingEmails = mutableSetOf<String>()
        var hasOrganizer = false
        var sequence = 0
        var depth = 0
        for (line in all.subList(begin + 1, end)) {
            val up = line.uppercase()
            if (up.startsWith("BEGIN:")) { depth++; kept += line; continue }
            if (up.startsWith("END:")) { depth--; kept += line; continue }
            if (depth > 0) { kept += line; continue }
            val p = parseProp(line)
            if (p == null) { kept += line; continue }
            topProps += p
            when (p.name) {
                "SUMMARY", "DESCRIPTION", "LOCATION", "DTSTAMP", "LAST-MODIFIED" -> Unit   // заменим ниже
                "SEQUENCE" -> sequence = p.value.trim().toIntOrNull() ?: 0                  // увеличим
                "DTSTART", "DTEND", "DURATION" -> timeLines += line
                "ORGANIZER" -> { hasOrganizer = true; kept += line }
                "ATTENDEE" -> { attendeeOf(p)?.let { existingEmails += it.email }; kept += line }
                else -> kept += line
            }
        }

        val old = readTimes(topProps, u.zone)
        val sameTimes = old != null &&
                Instant.ofEpochMilli(old.first).truncatedTo(ChronoUnit.MINUTES) == u.start.truncatedTo(ChronoUnit.MINUTES) &&
                Instant.ofEpochMilli(old.second).truncatedTo(ChronoUnit.MINUTES) == u.end.truncatedTo(ChronoUnit.MINUTES)

        val added = mutableListOf<String>()
        if (sameTimes) kept += timeLines
        else {
            added += "DTSTART:${UTC_FMT.format(u.start)}"
            added += "DTEND:${UTC_FMT.format(u.end)}"
        }
        added += "SUMMARY:${escapeText(u.summary)}"
        added += "DESCRIPTION:${escapeText(u.description)}"
        added += "LOCATION:${escapeText(u.location)}"
        added += "DTSTAMP:${UTC_FMT.format(u.now)}"
        added += "LAST-MODIFIED:${UTC_FMT.format(u.now)}"
        added += "SEQUENCE:${sequence + 1}"

        val owner = u.ownerEmail?.lowercase()
        val toAdd = u.newAttendees.filter { it.email !in existingEmails && it.email != owner }
        val willHaveAttendees = existingEmails.isNotEmpty() || toAdd.isNotEmpty()
        if (willHaveAttendees && !hasOrganizer && owner != null) added += organizerLine(owner)
        if (existingEmails.isEmpty() && toAdd.isNotEmpty() && owner != null) {
            added += attendeeLine(IcsAttendee(owner), chair = true)
        }
        toAdd.forEach { added += attendeeLine(it) }

        return join(all.subList(0, begin + 1) + kept + added + all.subList(end, all.size))
    }
}
