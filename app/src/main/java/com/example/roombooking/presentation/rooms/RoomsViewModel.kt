package com.example.roombooking.presentation.rooms

import android.net.Uri
import androidx.lifecycle.*
import com.example.roombooking.data.repository.PhotoStorage
import com.example.roombooking.data.repository.RoomRepository
import com.example.roombooking.domain.model.Room
import com.example.roombooking.presentation.events.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoomsViewModel @Inject constructor(
    private val roomRepository: RoomRepository,
    private val photoStorage: PhotoStorage
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val rooms: StateFlow<List<Room>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) roomRepository.getAllRooms()
            else roomRepository.searchRooms(query)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // Текущее редактируемое помещение
    private val _editingRoom = MutableStateFlow<Room?>(null)
    val editingRoom: StateFlow<Room?> = _editingRoom.asStateFlow()

    // Фотографии в форме помещения (пути к файлам в памяти приложения)
    private val _photos = MutableStateFlow<List<String>>(emptyList())
    val photos: StateFlow<List<String>> = _photos.asStateFlow()
    private var originalPhotos: List<String> = emptyList()

    fun setSearchQuery(query: String) { _searchQuery.value = query }

    fun addPhotos(uris: List<Uri>) {
        viewModelScope.launch {
            for (uri in uris) {
                if (_photos.value.size >= MAX_PHOTOS) {
                    _uiState.value = UiState.Error("Можно добавить не больше $MAX_PHOTOS фото")
                    break
                }
                val path = photoStorage.savePhoto(uri)
                if (path != null) _photos.value = _photos.value + path
            }
        }
    }

    // Файл удаляется только при сохранении: если пользователь передумает, фото останутся
    fun removePhoto(path: String) { _photos.value = _photos.value - path }

    fun loadRoom(roomId: Long) {
        if (roomId <= 0L) { _editingRoom.value = null; return }
        // Уже загружено (например, после поворота экрана) — несохранённые фото не сбрасываем
        if (_editingRoom.value?.id == roomId) return
        viewModelScope.launch {
            val room = roomRepository.getRoomById(roomId)
            _editingRoom.value = room
            originalPhotos = room?.photoUris.orEmpty()
            _photos.value = originalPhotos
        }
    }

    fun saveRoom(name: String, capacity: Int, description: String) {
        if (name.isBlank()) { _uiState.value = UiState.Error("Введите название"); return }
        if (capacity <= 0) { _uiState.value = UiState.Error("Введите вместимость"); return }
        viewModelScope.launch {
            val editing = _editingRoom.value
            val photos = _photos.value
            if (editing == null) {
                // Создание
                roomRepository.insertRoom(
                    Room(name = name, capacity = capacity, description = description, photoUris = photos)
                )
            } else {
                // Обновление
                roomRepository.updateRoom(
                    editing.copy(name = name, capacity = capacity, description = description, photoUris = photos)
                )
                // Фото, убранные при редактировании, больше не нужны
                photoStorage.delete(originalPhotos - photos.toSet())
            }
            _editingRoom.value = null
            _photos.value = emptyList()
            originalPhotos = emptyList()
            cleanupPhotoFiles()
            _uiState.value = UiState.Success
        }
    }

    fun deleteRoom(room: Room) {
        viewModelScope.launch {
            try {
                if (roomRepository.hasLinkedEvents(room.id)) {
                    _uiState.value = UiState.Error("К помещению привязаны мероприятия. Сначала удалите их.")
                    return@launch
                }
                roomRepository.deleteRoom(room)
                photoStorage.delete(room.photoUris)
                _uiState.value = UiState.Success
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Ошибка удаления")
            }
        }
    }

    fun resetState() { _uiState.value = UiState.Idle }

    // Файлы, оставшиеся от отменённого добавления фото, подчищаем
    private suspend fun cleanupPhotoFiles() {
        try {
            val used = roomRepository.getAllRooms().first().flatMap { it.photoUris }.toSet()
            photoStorage.cleanupOrphans(used)
        } catch (e: Exception) {
            // уборка не критична
        }
    }

    companion object {
        const val MAX_PHOTOS = 10
    }
}
