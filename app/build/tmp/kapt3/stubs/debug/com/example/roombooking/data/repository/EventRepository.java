package com.example.roombooking.data.repository;

@javax.inject.Singleton()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u008a\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\t\n\u0002\b\r\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\t\b\u0007\u0018\u00002\u00020\u0001B/\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\u000b\u00a2\u0006\u0002\u0010\fJ\u001e\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u001aH\u0082@\u00a2\u0006\u0002\u0010\u001bJ\u000e\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u0010J\u0016\u0010\u001f\u001a\u00020\u00162\u0006\u0010 \u001a\u00020!H\u0086@\u00a2\u0006\u0002\u0010\"J\u0010\u0010#\u001a\u00020\u00162\u0006\u0010\u001e\u001a\u00020\u0010H\u0002J\u0012\u0010$\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020!0\u000f0%J$\u0010&\u001a\b\u0012\u0004\u0012\u00020\'0\u000f2\u0006\u0010(\u001a\u00020\'2\u0006\u0010)\u001a\u00020\'H\u0086@\u00a2\u0006\u0002\u0010*J\u0018\u0010+\u001a\u0004\u0018\u00010!2\u0006\u0010,\u001a\u00020-H\u0086@\u00a2\u0006\u0002\u0010.J\u001a\u0010/\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020!0\u000f0%2\u0006\u00100\u001a\u00020\'J\u001a\u00101\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020!0\u000f0%2\u0006\u00102\u001a\u00020-J8\u00103\u001a\u00020\u001d2\u0006\u00102\u001a\u00020-2\u0006\u00100\u001a\u00020\'2\u0006\u00104\u001a\u00020\'2\u0006\u00105\u001a\u00020\'2\b\b\u0002\u00106\u001a\u00020-H\u0086@\u00a2\u0006\u0002\u00107J\u0016\u00108\u001a\u00020-2\u0006\u0010 \u001a\u00020!H\u0086@\u00a2\u0006\u0002\u0010\"J\u0016\u00109\u001a\u00020\u00162\u0006\u0010 \u001a\u00020!H\u0082@\u00a2\u0006\u0002\u0010\"J\"\u0010:\u001a\u000e\u0012\u0004\u0012\u00020-\u0012\u0004\u0012\u00020\'0;2\u0006\u0010<\u001a\u00020\'H\u0082@\u00a2\u0006\u0002\u0010=J\u001e\u0010>\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u00102\u0006\u0010?\u001a\u00020@H\u0086@\u00a2\u0006\u0002\u0010AJ\u001a\u0010B\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020!0\u000f0%2\u0006\u0010C\u001a\u00020\'J\u001c\u0010D\u001a\b\u0012\u0004\u0012\u00020\u00100\u000f2\u0006\u0010E\u001a\u00020\u001dH\u0082@\u00a2\u0006\u0002\u0010FJ\u001e\u0010G\u001a\b\u0012\u0004\u0012\u00020\u00100\u000f2\b\b\u0002\u0010E\u001a\u00020\u001dH\u0086@\u00a2\u0006\u0002\u0010FJ\u0016\u0010H\u001a\u00020\u00162\u0006\u0010 \u001a\u00020!H\u0086@\u00a2\u0006\u0002\u0010\"R\u001a\u0010\r\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u000f0\u000eX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u0010\u0011\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00100\u000f0\u0012\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006I"}, d2 = {"Lcom/example/roombooking/data/repository/EventRepository;", "", "eventDao", "Lcom/example/roombooking/data/local/EventDao;", "roomDao", "Lcom/example/roombooking/data/local/RoomDao;", "calendarSyncManager", "Lcom/example/roombooking/data/repository/CalendarSyncManager;", "prefs", "Lcom/example/roombooking/data/repository/SyncPreferences;", "yandexRepository", "Lcom/example/roombooking/data/repository/YandexCalendarRepository;", "(Lcom/example/roombooking/data/local/EventDao;Lcom/example/roombooking/data/local/RoomDao;Lcom/example/roombooking/data/repository/CalendarSyncManager;Lcom/example/roombooking/data/repository/SyncPreferences;Lcom/example/roombooking/data/repository/YandexCalendarRepository;)V", "_pendingConflicts", "Lkotlinx/coroutines/flow/MutableStateFlow;", "", "Lcom/example/roombooking/data/repository/SyncConflictData;", "pendingConflicts", "Lkotlinx/coroutines/flow/StateFlow;", "getPendingConflicts", "()Lkotlinx/coroutines/flow/StateFlow;", "applyCalendarContent", "", "entity", "Lcom/example/roombooking/data/local/EventEntity;", "c", "Lcom/example/roombooking/data/repository/EventContent;", "(Lcom/example/roombooking/data/local/EventEntity;Lcom/example/roombooking/data/repository/EventContent;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "canMerge", "", "conflict", "deleteEvent", "event", "Lcom/example/roombooking/domain/model/Event;", "(Lcom/example/roombooking/domain/model/Event;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "dropConflict", "getAllEvents", "Lkotlinx/coroutines/flow/Flow;", "getDatesWithEvents", "", "from", "to", "(Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getEventById", "id", "", "(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getEventsByDate", "date", "getEventsByRoom", "roomId", "hasConflict", "timeStart", "timeEnd", "excludeId", "(JLjava/lang/String;Ljava/lang/String;Ljava/lang/String;JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "insertEvent", "pushToCalendarIfUnchanged", "resolveRoomByName", "Lkotlin/Pair;", "locationName", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "resolveSyncConflict", "resolution", "Lcom/example/roombooking/data/repository/ConflictResolution;", "(Lcom/example/roombooking/data/repository/SyncConflictData;Lcom/example/roombooking/data/repository/ConflictResolution;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "searchEvents", "query", "syncInternal", "includeYandex", "(ZLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "syncWithDeviceCalendar", "updateEvent", "app_debug"})
public final class EventRepository {
    @org.jetbrains.annotations.NotNull()
    private final com.example.roombooking.data.local.EventDao eventDao = null;
    @org.jetbrains.annotations.NotNull()
    private final com.example.roombooking.data.local.RoomDao roomDao = null;
    @org.jetbrains.annotations.NotNull()
    private final com.example.roombooking.data.repository.CalendarSyncManager calendarSyncManager = null;
    @org.jetbrains.annotations.NotNull()
    private final com.example.roombooking.data.repository.SyncPreferences prefs = null;
    @org.jetbrains.annotations.NotNull()
    private final com.example.roombooking.data.repository.YandexCalendarRepository yandexRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.util.List<com.example.roombooking.data.repository.SyncConflictData>> _pendingConflicts = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.roombooking.data.repository.SyncConflictData>> pendingConflicts = null;
    
    @javax.inject.Inject()
    public EventRepository(@org.jetbrains.annotations.NotNull()
    com.example.roombooking.data.local.EventDao eventDao, @org.jetbrains.annotations.NotNull()
    com.example.roombooking.data.local.RoomDao roomDao, @org.jetbrains.annotations.NotNull()
    com.example.roombooking.data.repository.CalendarSyncManager calendarSyncManager, @org.jetbrains.annotations.NotNull()
    com.example.roombooking.data.repository.SyncPreferences prefs, @org.jetbrains.annotations.NotNull()
    com.example.roombooking.data.repository.YandexCalendarRepository yandexRepository) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.roombooking.data.repository.SyncConflictData>> getPendingConflicts() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.example.roombooking.domain.model.Event>> getAllEvents() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.example.roombooking.domain.model.Event>> getEventsByDate(@org.jetbrains.annotations.NotNull()
    java.lang.String date) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.example.roombooking.domain.model.Event>> getEventsByRoom(long roomId) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.example.roombooking.domain.model.Event>> searchEvents(@org.jetbrains.annotations.NotNull()
    java.lang.String query) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getEventById(long id, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.example.roombooking.domain.model.Event> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getDatesWithEvents(@org.jetbrains.annotations.NotNull()
    java.lang.String from, @org.jetbrains.annotations.NotNull()
    java.lang.String to, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<java.lang.String>> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object hasConflict(long roomId, @org.jetbrains.annotations.NotNull()
    java.lang.String date, @org.jetbrains.annotations.NotNull()
    java.lang.String timeStart, @org.jetbrains.annotations.NotNull()
    java.lang.String timeEnd, long excludeId, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Boolean> $completion) {
        return null;
    }
    
    private final java.lang.Object resolveRoomByName(java.lang.String locationName, kotlin.coroutines.Continuation<? super kotlin.Pair<java.lang.Long, java.lang.String>> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object insertEvent(@org.jetbrains.annotations.NotNull()
    com.example.roombooking.domain.model.Event event, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Long> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object updateEvent(@org.jetbrains.annotations.NotNull()
    com.example.roombooking.domain.model.Event event, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object deleteEvent(@org.jetbrains.annotations.NotNull()
    com.example.roombooking.domain.model.Event event, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * includeYandex = false — только системный календарь (так синхронизируем при запуске приложения).
     * Обращения к Calendar Provider блокирующие, поэтому всё выполняется на IO-потоке.
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object syncWithDeviceCalendar(boolean includeYandex, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.util.List<com.example.roombooking.data.repository.SyncConflictData>> $completion) {
        return null;
    }
    
    private final java.lang.Object syncInternal(boolean includeYandex, kotlin.coroutines.Continuation<? super java.util.List<com.example.roombooking.data.repository.SyncConflictData>> $completion) {
        return null;
    }
    
    /**
     * Можно ли объединить версии: ни одно поле не менялось с обеих сторон по-разному.
     */
    public final boolean canMerge(@org.jetbrains.annotations.NotNull()
    com.example.roombooking.data.repository.SyncConflictData conflict) {
        return false;
    }
    
    /**
     * Применяет выбор пользователя. false — объединить не получилось.
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object resolveSyncConflict(@org.jetbrains.annotations.NotNull()
    com.example.roombooking.data.repository.SyncConflictData conflict, @org.jetbrains.annotations.NotNull()
    com.example.roombooking.data.repository.ConflictResolution resolution, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Boolean> $completion) {
        return null;
    }
    
    private final void dropConflict(com.example.roombooking.data.repository.SyncConflictData conflict) {
    }
    
    /**
     * Записывает версию из календаря в приложение.
     */
    private final java.lang.Object applyCalendarContent(com.example.roombooking.data.local.EventEntity entity, com.example.roombooking.data.repository.EventContent c, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * Отправляет правку в системный календарь, только если там событие не менялось параллельно.
     * Иначе не затираем чужие изменения: конфликт покажем при ближайшей синхронизации.
     */
    private final java.lang.Object pushToCalendarIfUnchanged(com.example.roombooking.domain.model.Event event, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
}