package com.example.lista4_dyspozytorniazgloszen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val viewModel: DyspozytorniaViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            DyspozytorniaScreen(
                uiState = uiState,
                onDodajStandardowe = {
                    viewModel.dodajZgloszenie("Standardowe")
                },
                onDodajPilne = {
                    viewModel.dodajZgloszenie("Pilne")
                },
                onOdbierz = {
                    viewModel.odbierzNastepne()
                },
                onZmienFiltr = { filtr ->
                    viewModel.zmienFiltr(filtr)
                },
                onZamknijKanal = {
                    viewModel.zamknijKanal()
                }
            )
        }
    }
}

@Composable
fun DyspozytorniaScreen(
    uiState: DyspozytorniaUiState,
    onDodajStandardowe: () -> Unit,
    onDodajPilne: () -> Unit,
    onOdbierz: () -> Unit,
    onZmienFiltr: (String) -> Unit,
    onZamknijKanal: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Dyspozytornia zgłoszeń",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onDodajStandardowe) {
            Text("Dodaj standardowe")
        }

        Button(onClick = onDodajPilne) {
            Text("Dodaj pilne")
        }

        Text("Wynik dodawania: ${uiState.wynikDodawania}")

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onOdbierz,
            enabled = !uiState.czyOczekuje
        ) {
            Text("Odbierz następne")
        }

        Button(onClick = onZamknijKanal) {
            Text("Zamknij kanał")
        }

        Text("Status: ${uiState.statusDyspozytora}")

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Historia zgłoszeń",
            style = MaterialTheme.typography.titleMedium
        )

        Row {
            Button(
                onClick = { onZmienFiltr("Wszystkie")},
                enabled = uiState.filtr != "Wszystkie"
            ) {
                Text("Wszystkie")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = { onZmienFiltr("Tylko pilne")},
                enabled = uiState.filtr != "Tylko pilne"
            ) {
                Text("Tylko pilne")
            }
        }

        if (uiState.historia.isEmpty()) {
            Text("Brak zgłoszeń do wyświetlenia")
        } else {
            uiState.historia.forEach { zgloszenie ->
                Text(
                    text = "${zgloszenie.id}. ${zgloszenie.tresc} - ${zgloszenie.kategoria}",
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}