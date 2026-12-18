package com.example.roombooking.presentation;

@dagger.hilt.android.AndroidEntryPoint()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000l\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0011\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0007\u0018\u00002\u00020\u0001:\u00010B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0019\u001a\u00020\b2\u0006\u0010\u001a\u001a\u00020\u001bH\u0002J\u0010\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u001fH\u0002J\b\u0010 \u001a\u00020!H\u0002J\b\u0010\"\u001a\u00020\u001dH\u0002J\u0012\u0010#\u001a\u00020\u001d2\b\u0010$\u001a\u0004\u0018\u00010%H\u0014J\b\u0010&\u001a\u00020\u001dH\u0014J\u0012\u0010\'\u001a\u00020\u001d2\b\u0010\u001e\u001a\u0004\u0018\u00010\u001fH\u0014J\u0018\u0010(\u001a\u00020\u001d2\u0006\u0010)\u001a\u00020*2\u0006\u0010+\u001a\u00020,H\u0002J\b\u0010-\u001a\u00020\u001dH\u0002J\u0010\u0010.\u001a\u00020\u001d2\u0006\u0010)\u001a\u00020*H\u0002J\b\u0010/\u001a\u00020\u001dH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082.\u00a2\u0006\u0002\n\u0000R\u001a\u0010\u0005\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\b0\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u001e\u0010\u000b\u001a\u00020\f8\u0006@\u0006X\u0087.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\r\u0010\u000e\"\u0004\b\u000f\u0010\u0010R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082.\u00a2\u0006\u0002\n\u0000R\u001e\u0010\u0013\u001a\u00020\u00148\u0006@\u0006X\u0087.\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u0015\u0010\u0016\"\u0004\b\u0017\u0010\u0018\u00a8\u00061"}, d2 = {"Lcom/example/roombooking/presentation/MainActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "binding", "Lcom/example/roombooking/databinding/ActivityMainBinding;", "calendarPermissionLauncher", "Landroidx/activity/result/ActivityResultLauncher;", "", "", "conflictDialog", "Landroidx/appcompat/app/AlertDialog;", "eventRepository", "Lcom/example/roombooking/data/repository/EventRepository;", "getEventRepository", "()Lcom/example/roombooking/data/repository/EventRepository;", "setEventRepository", "(Lcom/example/roombooking/data/repository/EventRepository;)V", "navController", "Landroidx/navigation/NavController;", "syncPrefs", "Lcom/example/roombooking/data/repository/SyncPreferences;", "getSyncPrefs", "()Lcom/example/roombooking/data/repository/SyncPreferences;", "setSyncPrefs", "(Lcom/example/roombooking/data/repository/SyncPreferences;)V", "describe", "c", "Lcom/example/roombooking/data/repository/EventContent;", "handleYandexAuthIntent", "", "intent", "Landroid/content/Intent;", "hasCalendarPermission", "", "observePendingConflicts", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onDestroy", "onNewIntent", "resolveConflict", "conflict", "Lcom/example/roombooking/data/repository/SyncConflictData;", "resolution", "Lcom/example/roombooking/data/repository/ConflictResolution;", "showCalendarPermissionIntroIfNeeded", "showConflictDialog", "syncOnLaunch", "MainActivityEntryPoint", "app_debug"})
public final class MainActivity extends androidx.appcompat.app.AppCompatActivity {
    private com.example.roombooking.databinding.ActivityMainBinding binding;
    private androidx.navigation.NavController navController;
    @javax.inject.Inject()
    public com.example.roombooking.data.repository.EventRepository eventRepository;
    @javax.inject.Inject()
    public com.example.roombooking.data.repository.SyncPreferences syncPrefs;
    @org.jetbrains.annotations.Nullable()
    private androidx.appcompat.app.AlertDialog conflictDialog;
    @org.jetbrains.annotations.NotNull()
    private final androidx.activity.result.ActivityResultLauncher<java.lang.String[]> calendarPermissionLauncher = null;
    
    public MainActivity() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.example.roombooking.data.repository.EventRepository getEventRepository() {
        return null;
    }
    
    public final void setEventRepository(@org.jetbrains.annotations.NotNull()
    com.example.roombooking.data.repository.EventRepository p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.example.roombooking.data.repository.SyncPreferences getSyncPrefs() {
        return null;
    }
    
    public final void setSyncPrefs(@org.jetbrains.annotations.NotNull()
    com.example.roombooking.data.repository.SyncPreferences p0) {
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    private final boolean hasCalendarPermission() {
        return false;
    }
    
    /**
     * При первом запуске объясняем, зачем нужен доступ к календарю, и просим его.
     */
    private final void showCalendarPermissionIntroIfNeeded() {
    }
    
    /**
     * Синхронизация с системным календарём при запуске (если она включена).
     */
    private final void syncOnLaunch() {
    }
    
    /**
     * Конфликты синхронизации показываем поверх любого экрана.
     */
    private final void observePendingConflicts() {
    }
    
    private final void showConflictDialog(com.example.roombooking.data.repository.SyncConflictData conflict) {
    }
    
    private final void resolveConflict(com.example.roombooking.data.repository.SyncConflictData conflict, com.example.roombooking.data.repository.ConflictResolution resolution) {
    }
    
    private final java.lang.String describe(com.example.roombooking.data.repository.EventContent c) {
        return null;
    }
    
    @java.lang.Override()
    protected void onDestroy() {
    }
    
    @java.lang.Override()
    protected void onNewIntent(@org.jetbrains.annotations.Nullable()
    android.content.Intent intent) {
    }
    
    private final void handleYandexAuthIntent(android.content.Intent intent) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\bg\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&\u00a8\u0006\u0004"}, d2 = {"Lcom/example/roombooking/presentation/MainActivity$MainActivityEntryPoint;", "", "yandexRepository", "Lcom/example/roombooking/data/repository/YandexCalendarRepository;", "app_debug"})
    @dagger.hilt.EntryPoint()
    @dagger.hilt.InstallIn(value = {dagger.hilt.components.SingletonComponent.class})
    public static abstract interface MainActivityEntryPoint {
        
        @org.jetbrains.annotations.NotNull()
        public abstract com.example.roombooking.data.repository.YandexCalendarRepository yandexRepository();
    }
}