package com.example.lista3_monitorpobierania

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class DownloadViewModel(
    private val repository: DownloadRepository
) : ViewModel() {

    private val _files = MutableStateFlow(
        repository.files.map {FileState(it)}
    )

    val files: StateFlow<List<FileState>> = _files.asStateFlow()

    private var downloadJob: Job? = null

    private val _events = MutableSharedFlow<DownloadEvent>(
        replay = 0,
        extraBufferCapacity = 0
    )

    val events: SharedFlow<DownloadEvent> = _events.asSharedFlow()

    val activeSubscribers: StateFlow<Int> = _events.subscriptionCount

    private var nextEventId = 1

    private suspend fun sendEvent(message: String) {
        _events.emit(DownloadEvent(nextEventId++, message))
    }

    fun startDownload(fileId: Int) {
        if (downloadJob?.isActive == true) return

        downloadJob = viewModelScope.launch {
            val fileName = repository.files.find {it.id == fileId}?.name ?: return@launch

            sendEvent("Rozpoczęto pobieranie: $fileName")

            _files.value = _files.value.map {
                if (it.file.id == fileId) {
                    it.copy(progress = 0, status = "Pobieranie")
                } else {
                    it
                }
            }

            repository.download(fileId).collect {progress ->
                _files.value = _files.value.map {
                    if (it.file.id == fileId) {
                        it.copy(
                            progress = progress,
                            status = if (progress == 100) "Zakończono" else "Pobieranie"
                        )
                    } else {
                        it
                    }
                }
            }

            sendEvent("Zakończono pobieranie: $fileName")
        }
    }

    fun cancelDownload(fileId: Int) {
        if (downloadJob?.isActive != true) return

        val file = _files.value.find {it.file.id == fileId}

        if (file?.status != "Pobieranie") return

        downloadJob?.cancel()

        _files.value = _files.value.map {
            if (it. file.id == fileId) {
                it.copy(status = "Anulowano")
            } else {
                it
            }
        }

        viewModelScope.launch {
            sendEvent("Anulowano pobieranie: ${file.file.name}")
        }
    }

    fun testNotification() {
        viewModelScope.launch {
            sendEvent("Powiadomienie testowe")
        }
    }
}