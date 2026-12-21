package com.example.roombooking.data.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** Хранит фотографии помещений в личной папке приложения. */
@Singleton
class PhotoStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dir: File
        get() = File(context.filesDir, "room_photos").also { it.mkdirs() }

    /**
     * Копирует выбранное фото в память приложения. Адрес, который выдаёт галерея, временный
     * и после перезапуска перестаёт открываться, а файл в папке приложения остаётся.
     * Возвращает путь к файлу или null, если скопировать не удалось.
     */
    suspend fun savePhoto(uri: Uri): String? = withContext(Dispatchers.IO) {
        val target = File(dir, "${UUID.randomUUID()}.jpg")
        try {
            val input = context.contentResolver.openInputStream(uri) ?: return@withContext null
            input.use { src -> target.outputStream().use { dst -> src.copyTo(dst) } }
            target.absolutePath
        } catch (e: Exception) {
            Log.w("PhotoStorage", "Не удалось скопировать фото: ${e.message}")
            target.delete()
            null
        }
    }

    /** Удаляет файлы фото. Трогает только папку приложения с фотографиями. */
    suspend fun delete(paths: Collection<String>) = withContext(Dispatchers.IO) {
        val root = dir.canonicalPath
        paths.forEach { p ->
            try {
                val f = File(p)
                if (f.parentFile?.canonicalPath == root && f.exists()) f.delete()
            } catch (e: Exception) {
                Log.w("PhotoStorage", "Не удалось удалить фото: ${e.message}")
            }
        }
    }

    /**
     * Убирает файлы, на которые не ссылается ни одно помещение (например, фото из отменённого
     * добавления). Свежие файлы (младше часа) не трогаем: их могут добавлять прямо сейчас.
     */
    suspend fun cleanupOrphans(used: Set<String>) = withContext(Dispatchers.IO) {
        val limit = System.currentTimeMillis() - ORPHAN_GRACE_MS
        dir.listFiles()?.forEach { f ->
            if (f.absolutePath !in used && f.lastModified() < limit) f.delete()
        }
    }

    private companion object {
        const val ORPHAN_GRACE_MS = 60 * 60 * 1000L
    }
}
