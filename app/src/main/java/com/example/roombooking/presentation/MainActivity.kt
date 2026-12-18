package com.example.roombooking.presentation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.roombooking.R
import com.example.roombooking.data.repository.ConflictResolution
import com.example.roombooking.data.repository.EventContent
import com.example.roombooking.data.repository.EventRepository
import com.example.roombooking.data.repository.SyncConflictData
import com.example.roombooking.data.repository.SyncPreferences
import com.example.roombooking.data.repository.YandexCalendarRepository
import com.example.roombooking.databinding.ActivityMainBinding
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    @Inject lateinit var eventRepository: EventRepository
    @Inject lateinit var syncPrefs: SyncPreferences

    private var conflictDialog: AlertDialog? = null

    // Решение пользователя сохраняет система; саму синхронизацию включают в настройках
    private val calendarPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        binding.bottomNavigation.setupWithNavController(navController)

        handleYandexAuthIntent(intent)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val hideNav = destination.id in listOf(
                R.id.addEditEventFragment,
                R.id.addEditRoomFragment,
                R.id.eventDetailFragment,
                R.id.roomDetailFragment,
                R.id.filterFragment
            )
            binding.bottomNavigation.visibility = if (hideNav) View.GONE else View.VISIBLE
        }

        if (savedInstanceState == null) {
            showCalendarPermissionIntroIfNeeded()
            syncOnLaunch()
        }
        observePendingConflicts()
    }

    private fun hasCalendarPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED

    /** При первом запуске объясняем, зачем нужен доступ к календарю, и просим его. */
    private fun showCalendarPermissionIntroIfNeeded() {
        if (syncPrefs.permissionRequested) return
        syncPrefs.permissionRequested = true
        if (hasCalendarPermission()) return
        MaterialAlertDialogBuilder(this)
            .setTitle("Доступ к календарю")
            .setMessage(
                "Приложение может добавлять ваши бронирования в календарь телефона и подтягивать " +
                        "оттуда события с меткой #Бронирование или #Помещение. Для этого нужен доступ к " +
                        "календарю. Синхронизацию можно включить или отключить в настройках."
            )
            .setPositiveButton("Разрешить") { _, _ ->
                calendarPermissionLauncher.launch(
                    arrayOf(Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR)
                )
            }
            .setNegativeButton("Не сейчас", null)
            .show()
    }

    /** Синхронизация с системным календарём при запуске (если она включена). */
    private fun syncOnLaunch() {
        if (!syncPrefs.syncEnabled || syncPrefs.selectedCalendarId == null || !hasCalendarPermission()) return
        lifecycleScope.launch {
            try {
                eventRepository.syncWithDeviceCalendar(includeYandex = false)
            } catch (e: Exception) {
                Log.w("MainActivity", "Sync on launch failed", e)
            }
        }
    }

    /** Конфликты синхронизации показываем поверх любого экрана. */
    private fun observePendingConflicts() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                eventRepository.pendingConflicts.collect { list ->
                    val first = list.firstOrNull()
                    if (first == null) {
                        conflictDialog?.dismiss()
                        conflictDialog = null
                    } else if (conflictDialog == null) {
                        showConflictDialog(first)
                    }
                }
            }
        }
    }

    private fun showConflictDialog(conflict: SyncConflictData) {
        val app = EventContent.of(conflict.appVersion)
        val cal = EventContent.of(conflict.calendarVersion, ZoneId.systemDefault())
        val canMerge = eventRepository.canMerge(conflict)
        val message = buildString {
            append("Событие изменено и в приложении, и в системном календаре.\n\n")
            append("В приложении:\n").append(describe(app))
            append("\n\nВ календаре:\n").append(describe(cal))
            if (!canMerge) append("\n\nОбъединить нельзя: одно и то же поле изменено в обоих местах.")
        }
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Конфликт синхронизации")
            .setMessage(message)
            .setPositiveButton("Из приложения") { _, _ -> resolveConflict(conflict, ConflictResolution.USE_APP) }
            .setNegativeButton("Из календаря") { _, _ -> resolveConflict(conflict, ConflictResolution.USE_CALENDAR) }
            .setNeutralButton("Объединить") { _, _ -> resolveConflict(conflict, ConflictResolution.MERGE) }
            .setOnDismissListener { conflictDialog = null }
            .create()
        conflictDialog = dialog
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).isEnabled = canMerge
    }

    private fun resolveConflict(conflict: SyncConflictData, resolution: ConflictResolution) {
        lifecycleScope.launch {
            val done = try {
                eventRepository.resolveSyncConflict(conflict, resolution)
            } catch (e: Exception) {
                Log.e("MainActivity", "Resolving conflict failed", e)
                false
            }
            if (!done) {
                Toast.makeText(this@MainActivity, "Не удалось применить выбор", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun describe(c: EventContent): String {
        val fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        val start = LocalDateTime.parse(c.start).format(fmt)
        val end = LocalDateTime.parse(c.end).format(fmt)
        val place = c.location.ifBlank { "помещение не указано" }
        val desc = if (c.description.isBlank()) "" else "\n" + c.description.take(80)
        return "${c.title}\n$start – $end\n$place$desc"
    }

    override fun onDestroy() {
        conflictDialog?.dismiss()
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent?.let { handleYandexAuthIntent(it) }
    }

    private fun handleYandexAuthIntent(intent: Intent) {
        val data = intent.data ?: return
        if (data.scheme != "roombooking" || data.host != "yandex-auth") return

        val code = data.getQueryParameter("code")
        val error = data.getQueryParameter("error")

        when {
            error != null -> {
                Toast.makeText(this, "Ошибка авторизации Яндекс: $error", Toast.LENGTH_LONG).show()
            }
            code != null -> {
                lifecycleScope.launch {
                    val repository = EntryPointAccessors.fromApplication(
                        applicationContext,
                        MainActivityEntryPoint::class.java
                    ).yandexRepository()

                    val result = repository.handleAuthCode(code)

                    if (result.isSuccess) {
                        Toast.makeText(
                            this@MainActivity,
                            "Яндекс Календарь подключён ✓",
                            Toast.LENGTH_SHORT
                        ).show()
                        // ИСПРАВЛЕНО: navigateUp() + navigate() чтобы SettingsFragment
                        // пересоздался и onResume() вызвал refreshYandexStatus()
                        navController.navigate(R.id.settingsFragment)
                    } else {
                        Toast.makeText(
                            this@MainActivity,
                            "Ошибка подключения: ${result.exceptionOrNull()?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface MainActivityEntryPoint {
        fun yandexRepository(): YandexCalendarRepository
    }
}