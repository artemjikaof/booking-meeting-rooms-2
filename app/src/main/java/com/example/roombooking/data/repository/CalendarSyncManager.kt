package com.example.roombooking.data.repository

import android.Manifest
import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.example.roombooking.domain.model.Event
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalendarSyncManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val cr: ContentResolver get() = context.contentResolver

    private fun toMillis(dateStr: String, timeStr: String): Long {
        val date = LocalDate.parse(dateStr)
        val time = LocalTime.parse(timeStr)
        return date.atTime(time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun insertEventToCalendar(event: Event, calendarId: Long): Long? {
        val values = ContentValues().apply {
            put(CalendarContract.Events.CALENDAR_ID, calendarId)
            put(CalendarContract.Events.TITLE, event.title)
            put(CalendarContract.Events.DTSTART, toMillis(event.dateStart, event.timeStart))
            put(CalendarContract.Events.DTEND, toMillis(event.dateEnd, event.timeEnd))
            put(CalendarContract.Events.EVENT_LOCATION, event.roomName)
            put(CalendarContract.Events.DESCRIPTION, event.description)
            put(CalendarContract.Events.EVENT_TIMEZONE, ZoneId.systemDefault().id)
            // По ТЗ: статус доступности «Занято»
            put(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_BUSY)
        }
        val uri = cr.insert(CalendarContract.Events.CONTENT_URI, values)
        return uri?.lastPathSegment?.toLongOrNull()
    }

    fun updateEventInCalendar(calendarEventId: Long, event: Event) {
        val values = ContentValues().apply {
            put(CalendarContract.Events.TITLE, event.title)
            put(CalendarContract.Events.DTSTART, toMillis(event.dateStart, event.timeStart))
            put(CalendarContract.Events.DTEND, toMillis(event.dateEnd, event.timeEnd))
            put(CalendarContract.Events.EVENT_LOCATION, event.roomName)
            put(CalendarContract.Events.DESCRIPTION, event.description)
            put(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_BUSY)
        }
        val uri = CalendarContract.Events.CONTENT_URI.buildUpon()
            .appendPath(calendarEventId.toString()).build()
        cr.update(uri, values, null, null)
    }

    fun deleteEventFromCalendar(calendarEventId: Long) {
        val uri = CalendarContract.Events.CONTENT_URI.buildUpon()
            .appendPath(calendarEventId.toString()).build()
        cr.delete(uri, null, null)
    }

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED

    /** Одно событие по id в системном календаре (null — нет такого или оно удалено). */
    fun readEventById(eventId: Long): CalendarEventData? {
        val projection = arrayOf(
            CalendarContract.Events._ID,
            CalendarContract.Events.TITLE,
            CalendarContract.Events.DESCRIPTION,
            CalendarContract.Events.EVENT_LOCATION,
            CalendarContract.Events.DTSTART,
            CalendarContract.Events.DTEND
        )
        val uri = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId)
        cr.query(uri, projection, "deleted = 0", null, null)?.use {
            if (it.moveToFirst()) {
                return CalendarEventData(
                    it.getLong(0), it.getString(1) ?: "", it.getString(2) ?: "",
                    it.getString(3) ?: "", it.getLong(4), it.getLong(5)
                )
            }
        }
        return null
    }

    /**
     * События календаря. Метки (#Бронирование…) нужны, чтобы не тянуть в приложение всё подряд,
     * поэтому события, уже связанные с приложением (alwaysIncludeIds), берём независимо от меток.
     */
    fun readCalendarEvents(
        calendarId: Long,
        filterTags: List<String>,
        alwaysIncludeIds: Set<Long> = emptySet()
    ): List<CalendarEventData> {
        val result = mutableListOf<CalendarEventData>()
        val projection = arrayOf(
            CalendarContract.Events._ID,
            CalendarContract.Events.TITLE,
            CalendarContract.Events.DESCRIPTION,
            CalendarContract.Events.EVENT_LOCATION,
            CalendarContract.Events.DTSTART,
            CalendarContract.Events.DTEND
        )
        val cursor = cr.query(
            CalendarContract.Events.CONTENT_URI, projection,
            "${CalendarContract.Events.CALENDAR_ID} = ? AND deleted = 0",
            arrayOf(calendarId.toString()), null
        ) ?: return result

        cursor.use {
            while (it.moveToNext()) {
                val id = it.getLong(0)
                val title = it.getString(1) ?: ""
                val description = it.getString(2) ?: ""
                val location = it.getString(3) ?: ""
                val dtStart = it.getLong(4)
                val dtEnd = it.getLong(5)
                val matchesTag = filterTags.isEmpty() || id in alwaysIncludeIds ||
                        filterTags.any { tag -> title.contains(tag) || description.contains(tag) }
                if (matchesTag) result.add(CalendarEventData(id, title, description, location, dtStart, dtEnd))
            }
        }
        return result
    }

    fun getAvailableCalendars(): List<DeviceCalendar> {
        val result = mutableListOf<DeviceCalendar>()
        val projection = arrayOf(
            CalendarContract.Calendars._ID,
            CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
            CalendarContract.Calendars.ACCOUNT_NAME
        )
        val cursor = cr.query(CalendarContract.Calendars.CONTENT_URI, projection, null, null, null)
            ?: return result
        cursor.use {
            while (it.moveToNext()) {
                result.add(DeviceCalendar(it.getLong(0), it.getString(1) ?: "", it.getString(2) ?: ""))
            }
        }
        return result
    }
}

data class CalendarEventData(
    val id: Long, val title: String, val description: String,
    val location: String, val dtStart: Long, val dtEnd: Long,
    // Только для Яндекс Календаря: имя файла события (…/events-default/<ref>.ics).
    // По нему событие можно изменить или удалить, не создавая дубль.
    val ref: String? = null,
    // Только для Яндекса: UID события (не меняется при правках) и приглашённые участники
    val uid: String? = null,
    val attendees: List<IcsAttendee> = emptyList()
)

data class DeviceCalendar(val id: Long, val displayName: String, val accountName: String)
