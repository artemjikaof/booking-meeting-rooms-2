package com.example.roombooking.data.repository

import android.util.Base64
import com.example.roombooking.data.local.TokenManager
import com.example.roombooking.data.remote.YandexAuthApi
import com.example.roombooking.data.remote.YandexCalendarApi
import com.example.roombooking.util.YandexConfig
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/** Данные события для записи в Яндекс Календарь. */
data class YandexEventData(
    val summary: String,
    val description: String,
    val location: String,
    val participants: String,
    val start: Instant,
    val end: Instant
)

/** Адрес и UID события в Яндексе — по ним оно находится при правке, удалении и импорте. */
data class YandexRef(val ref: String, val uid: String)

@Singleton
class YandexCalendarRepository @Inject constructor(
    private val authApi: YandexAuthApi,
    private val calendarApi: YandexCalendarApi,
    private val tokenManager: TokenManager,
    private val syncPrefs: SyncPreferences,
    private val httpClient: OkHttpClient
) {
    private val icsDateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'")

    // ─── Авторизация ───────────────────────────────────────────────────────

    suspend fun handleAuthCode(code: String): Result<Unit> {
        return try {
            val response = authApi.getTokens(
                grantType = "authorization_code",
                code = code,
                clientId = YandexConfig.CLIENT_ID,
                clientSecret = YandexConfig.CLIENT_SECRET,
                redirectUri = YandexConfig.REDIRECT_URI
            )
            tokenManager.saveTokens(response.accessToken, response.refreshToken, response.expiresIn)
            ensureLogin(response.accessToken)
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("YandexRepo", "Auth failed", e)
            Result.failure(e)
        }
    }

    fun isAuthorized(): Boolean {
        val login = syncPrefs.yandexLogin ?: tokenManager.getUserLogin()
        val password = syncPrefs.yandexAppPassword
        return login != null && password != null
    }

    fun isOAuthDone(): Boolean {
        val login = syncPrefs.yandexLogin ?: tokenManager.getUserLogin()
        return login != null
    }

    fun clearAuth() {
        tokenManager.clearTokens()
        syncPrefs.yandexAppPassword = null
        syncPrefs.yandexLogin = null
    }

    private suspend fun ensureLogin(token: String): Pair<String, String> {
        val login = tokenManager.getUserLogin()
        val userId = tokenManager.getUserId()
        if (login != null && userId != null) {
            syncPrefs.yandexLogin = login
            return login to userId
        }
        val info = authApi.getUserInfo("OAuth $token")
        val baseLogin = info.email ?: info.login
        val fullLogin = if (baseLogin.contains("@")) baseLogin else "$baseLogin@yandex.ru"
        tokenManager.saveUserLogin(fullLogin, info.id)
        syncPrefs.yandexLogin = fullLogin
        android.util.Log.d("YandexRepo", "User login: $fullLogin, id: ${info.id}")
        return fullLogin to info.id
    }

    fun saveAppPassword(password: String) {
        syncPrefs.yandexAppPassword = password
        android.util.Log.d("YandexRepo", "App password saved")
    }

    // ─── Basic Auth ───────────────────────────────────────────────────────

    private fun basicAuthHeader(login: String, password: String): String {
        val credentials = Base64.encodeToString(
            "$login:$password".toByteArray(Charsets.UTF_8),
            Base64.NO_WRAP
        )
        return "Basic $credentials"
    }

    /** E-mail владельца календаря: он же организатор событий. */
    fun ownerEmail(): String? = Ics.ownerEmailFor(syncPrefs.yandexLogin ?: tokenManager.getUserLogin())

    private fun resourceUrl(login: String, ref: String) =
        "https://caldav.yandex.ru/calendars/$login/events-default/$ref.ics"

    // ─── Чтение событий из Яндекс Календаря ───────────────────────────────

    suspend fun getYandexEvents(): Result<List<CalendarEventData>> {
        val login = syncPrefs.yandexLogin ?: tokenManager.getUserLogin()
        ?: return Result.failure(Exception("Не авторизован"))
        val appPassword = syncPrefs.yandexAppPassword
            ?: return Result.failure(Exception("Пароль приложения не задан"))

        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val url = "https://caldav.yandex.ru/calendars/$login/events-default/"
                android.util.Log.d("YandexRepo", "CalDAV REPORT: $url")

                val reportXml = """<?xml version="1.0" encoding="UTF-8"?>
<C:calendar-query xmlns:D="DAV:" xmlns:C="urn:ietf:params:xml:ns:caldav">
  <D:prop>
    <D:getetag/>
    <C:calendar-data/>
  </D:prop>
  <C:filter>
    <C:comp-filter name="VCALENDAR">
      <C:comp-filter name="VEVENT"/>
    </C:comp-filter>
  </C:filter>
</C:calendar-query>"""

                val request = Request.Builder()
                    .url(url)
                    .method("REPORT", reportXml.toRequestBody("application/xml; charset=utf-8".toMediaTypeOrNull()))
                    .header("Authorization", basicAuthHeader(login, appPassword))
                    .header("Depth", "1")
                    .build()

                val response = httpClient.newCall(request).execute()
                val responseCode = response.code
                val body = response.use { it.body?.string() ?: "" }

                android.util.Log.d("YandexRepo", "CalDAV REPORT $responseCode, body: ${body.length} chars")

                when {
                    responseCode in 200..299 -> {
                        val events = parseCalDavResponse(body)
                        android.util.Log.i("YandexRepo", "Fetched ${events.size} events from Yandex")
                        Result.success(events)
                    }
                    responseCode == 401 -> {
                        android.util.Log.e("YandexRepo", "CalDAV 401 — неверный пароль приложения")
                        Result.failure(Exception("Неверный пароль приложения (401)"))
                    }
                    else -> {
                        android.util.Log.e("YandexRepo", "CalDAV REPORT $responseCode: $body")
                        Result.failure(Exception("CalDAV ошибка $responseCode"))
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("YandexRepo", "getYandexEvents failed", e)
                Result.failure(e)
            }
        }
    }

    // ─── Запись события в Яндекс Календарь ────────────────────────────────

    private fun buildNewIcs(uid: String, data: YandexEventData): String {
        val p = Ics.parseParticipants(data.participants)
        return Ics.buildNew(
            uid,
            IcsDraft(
                summary = data.summary,
                // Имена без e-mail пригласить нельзя — они остаются строкой «Участники: …» в описании
                description = Ics.composeDescription(data.description, p.names),
                location = data.location,
                start = data.start,
                end = data.end,
                attendees = p.attendees,
                ownerEmail = ownerEmail()
            )
        )
    }

    private fun put(login: String, password: String, ref: String, ics: String): Result<Unit> {
        val request = Request.Builder()
            .url(resourceUrl(login, ref))
            .put(ics.toRequestBody("text/calendar; charset=utf-8".toMediaTypeOrNull()))
            .header("Authorization", basicAuthHeader(login, password))
            .build()
        return httpClient.newCall(request).execute().use { r ->
            if (r.code in 200..299) Result.success(Unit)
            else Result.failure(Exception("CalDAV PUT failed: ${r.code}"))
        }
    }

    private sealed class GetResult {
        class Found(val body: String) : GetResult()
        object NotFound : GetResult()
        class Failed(val reason: String) : GetResult()
    }

    private fun httpGet(login: String, password: String, ref: String): GetResult {
        val request = Request.Builder()
            .url(resourceUrl(login, ref))
            .get()
            .header("Authorization", basicAuthHeader(login, password))
            .build()
        return httpClient.newCall(request).execute().use { r ->
            when {
                r.code in 200..299 -> GetResult.Found(r.body?.string().orEmpty())
                r.code == 404 -> GetResult.NotFound
                else -> GetResult.Failed("HTTP ${r.code}")
            }
        }
    }

    /** Создаёт новое событие. Имя файла — случайное, чтобы не затереть чужое событие. */
    suspend fun createEvent(
        data: YandexEventData,
        ref: String = java.util.UUID.randomUUID().toString()
    ): Result<YandexRef> {
        val login = syncPrefs.yandexLogin ?: tokenManager.getUserLogin()
        ?: return Result.failure(Exception("Не авторизован"))
        val appPassword = syncPrefs.yandexAppPassword
            ?: return Result.failure(Exception("Пароль приложения не задан"))
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val uid = "event-$ref@roombooking"
                put(login, appPassword, ref, buildNewIcs(uid, data)).map { YandexRef(ref, uid) }
            } catch (e: Exception) {
                android.util.Log.e("YandexRepo", "createEvent failed", e)
                Result.failure(e)
            }
        }
    }

    /**
     * Правит существующее событие: читаем файл из Яндекса и меняем в нём только поля приложения.
     * UID, организатор, уже добавленные участники, напоминания и повторения остаются как были,
     * новые участники (с e-mail) добавляются. Если прочитать файл не удалось — ничего не пишем,
     * чтобы не создать копию и не затереть чужие правки.
     */
    suspend fun updateEvent(ref: String, uidHint: String?, data: YandexEventData): Result<YandexRef> {
        val login = syncPrefs.yandexLogin ?: tokenManager.getUserLogin()
        ?: return Result.failure(Exception("Не авторизован"))
        val appPassword = syncPrefs.yandexAppPassword
            ?: return Result.failure(Exception("Пароль приложения не задан"))
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                when (val got = httpGet(login, appPassword, ref)) {
                    is GetResult.Failed ->
                        Result.failure(Exception("Не удалось прочитать событие в Яндексе: ${got.reason}"))
                    GetResult.NotFound -> {
                        // Событие удалили в Яндексе — создаём заново под тем же именем и UID
                        val uid = uidHint ?: "event-$ref@roombooking"
                        put(login, appPassword, ref, buildNewIcs(uid, data)).map { YandexRef(ref, uid) }
                    }
                    is GetResult.Found -> {
                        val p = Ics.parseParticipants(data.participants)
                        val ics = Ics.updateExisting(
                            got.body,
                            IcsUpdate(
                                summary = data.summary,
                                description = Ics.composeDescription(data.description, p.names),
                                location = data.location,
                                start = data.start,
                                end = data.end,
                                newAttendees = p.attendees,
                                ownerEmail = ownerEmail(),
                                zone = ZoneId.systemDefault()
                            )
                        ) ?: return@withContext Result.failure(Exception("В файле события нет VEVENT"))
                        val uid = Ics.uidOf(got.body) ?: uidHint ?: "event-$ref@roombooking"
                        put(login, appPassword, ref, ics).map { YandexRef(ref, uid) }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("YandexRepo", "updateEvent failed", e)
                Result.failure(e)
            }
        }
    }

    suspend fun deleteYandexEvent(yandexEventId: String): Result<Unit> {
        val login = syncPrefs.yandexLogin ?: tokenManager.getUserLogin()
        ?: return Result.failure(Exception("Не авторизован"))
        val appPassword = syncPrefs.yandexAppPassword
            ?: return Result.failure(Exception("Пароль приложения не задан"))

        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url(resourceUrl(login, yandexEventId))
                    .delete()
                    .header("Authorization", basicAuthHeader(login, appPassword))
                    .build()

                val response = httpClient.newCall(request).execute()
                val responseCode = response.code
                response.body?.close()

                if (responseCode in 200..299 || responseCode == 404) Result.success(Unit)
                else Result.failure(Exception("Delete failed: $responseCode"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // ─── Парсинг CalDAV REPORT ответа ─────────────────────────────────────

    private fun xmlUnescape(s: String): String = s
        .replace("&#13;", "").replace("&lt;", "<").replace("&gt;", ">")
        .replace("&quot;", "\"").replace("&apos;", "'").replace("&amp;", "&")

    private fun parseCalDavResponse(xml: String): List<CalendarEventData> {
        val events = mutableListOf<CalendarEventData>()
        val zone = ZoneId.systemDefault()
        val responseRegex = Regex("<(?:\\w+:)?response[ >].*?</(?:\\w+:)?response>", RegexOption.DOT_MATCHES_ALL)
        val hrefRegex = Regex("<(?:\\w+:)?href>\\s*(.*?)\\s*</(?:\\w+:)?href>", RegexOption.DOT_MATCHES_ALL)
        val vcalRegex = Regex("BEGIN:VCALENDAR.*?END:VCALENDAR", RegexOption.DOT_MATCHES_ALL)

        // Каждое событие приходит в своём <response> вместе с адресом файла (href) —
        // по нему событие можно изменить или удалить, не создавая дубль
        val responses = responseRegex.findAll(xml).map { it.value }.toList()
        val blocks = if (responses.isEmpty()) listOf(xml) else responses

        blocks.forEach { block ->
            val ref = if (responses.isEmpty()) null else
                hrefRegex.find(block)?.groupValues?.get(1)
                    ?.trimEnd('/')?.substringAfterLast('/')?.removeSuffix(".ics")
                    ?.takeIf { it.isNotBlank() }
            val escaped = !block.contains("<![CDATA[")
            vcalRegex.findAll(block).forEach { match ->
                try {
                    // Разбираем только VEVENT: служебные блоки (VTIMEZONE и др.) не считаются событиями —
                    // раньше из-за них появлялись события с датой 01.01.1601
                    val ics = if (escaped) xmlUnescape(match.value) else match.value
                    Ics.parseEvents(ics, zone).forEach { e ->
                        events.add(CalendarEventData(
                            id = e.uid.hashCode().toLong(), title = e.summary,
                            description = e.description, location = e.location,
                            dtStart = e.startMs, dtEnd = e.endMs,
                            ref = ref, uid = e.uid, attendees = e.attendees
                        ))
                    }
                } catch (e: Exception) {
                    android.util.Log.w("YandexRepo", "Failed to parse VEVENT", e)
                }
            }
        }
        return events
    }
}
