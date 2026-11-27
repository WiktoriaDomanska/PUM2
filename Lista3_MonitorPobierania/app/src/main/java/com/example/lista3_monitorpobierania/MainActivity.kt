package com.example.lista3_monitorpobierania

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.SharedFlow
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val downloadViewModel: DownloadViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        DownloadViewModel(DownloadRepository())
                    }
                }
            )
            val files by downloadViewModel.files.collectAsStateWithLifecycle()

            val activeSubscribers by downloadViewModel.activeSubscribers.collectAsStateWithLifecycle()
            DownloadScreen(
                files = files,
                onDownload = {fileId ->
                    downloadViewModel.startDownload(fileId)
                },
                onCancel = {fileId ->
                    downloadViewModel.cancelDownload(fileId)
                },
                onTestNotification = {
                    downloadViewModel.testNotification()
                },
                activeSubscribers = activeSubscribers,
                events = downloadViewModel.events
            )
        }
    }
}

@Composable
fun DownloadScreen(
    files: List<FileState>,
    onDownload: (Int) -> Unit,
    onCancel: (Int) -> Unit,
    onTestNotification: () -> Unit,
    activeSubscribers: Int,
    events: SharedFlow<DownloadEvent>
) {
    val isDownloading = files.any {it.status == "Pobieranie"}

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())

    ) {
        Text(
            text = "Monitor pobierania",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        files.forEach {fileState ->
            Text(
                text = "${fileState.file.name} - ${fileState.file.sizeMB} MB"
            )

            Text(
                text = "${fileState.progress}% - ${fileState.status}"
            )

            LinearProgressIndicator(
                progress = {fileState.progress / 100f},
                modifier = Modifier.fillMaxWidth()
            )

            Row {
                Button(
                    onClick = { onDownload(fileState.file.id) },
                    enabled = !isDownloading
                ) {
                    Text(
                        if (fileState.status == "Oczekuje")
                            "Pobierz"
                        else
                            "Pobierz ponownie"
                    )
                }

                if (fileState.status == "Pobieranie") {
                    Button(
                        onClick = {onCancel(fileState.file.id)}
                    ) {
                        Text("Anuluj")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        Button(
            onClick = {onTestNotification()}
        ) {
            Text("Test powiadomienia")
        }

        Spacer(modifier = Modifier.padding(16.dp))

        Text(
            text = "Aktywni odbiorcy: $activeSubscribers"
        )

        ReceiverPanel(
            name = "Odbiorca A",
            events = events
        )

        ReceiverPanel(
            name = "Odbiorca B",
            events = events
        )
    }
}

@Composable
fun ReceiverPanel(
    name: String,
    events: SharedFlow<DownloadEvent>
) {
    var joined by rememberSaveable {mutableStateOf(false) }
    var count by remember {mutableIntStateOf(0)}
    var lastEvent by remember {mutableStateOf<DownloadEvent?>(null)}

    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(joined, events, lifecycleOwner) {
        if (joined) {
            lifecycleOwner.lifecycle.repeatOnLifecycle(
                Lifecycle.State.STARTED
            ) {
                events.collect {event ->
                    count++
                    lastEvent = event
                }
            }
        }
    }

    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium
        )

        Button(
            onClick = {joined = !joined}
        ) {
            Text(if (joined) "Opuść" else "Dołącz")
        }

        Text("Odebrane zdarzenia: $count")

        Text("Ostatnie ID: ${lastEvent?.id ?: "-"}")

        Text("Ostatni komunikat: ${lastEvent?.message ?: "-"}")
    }
}