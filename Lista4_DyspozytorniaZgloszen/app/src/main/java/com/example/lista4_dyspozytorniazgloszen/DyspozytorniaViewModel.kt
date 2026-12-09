package com.example.lista4_dyspozytorniazgloszen

import androidx.compose.runtime.MutableState
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.selects.onTimeout
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class DyspozytorniaViewModel : ViewModel() {
    private val kolejka = Channel<Zgloszenie>(capacity = 2)

    private val _historia = MutableStateFlow<List<Zgloszenie>>(emptyList())
    private val _filtr = MutableStateFlow("Wszystkie")
    private val _wynikDodawania = MutableStateFlow("")
    private val _statusDyspozytora = MutableStateFlow("Gotowy")
    private val _czyOczekuje = MutableStateFlow(false)

    private var nextId = 1
    private var odbiorJob: Job? = null

    val wynikDodawania = _wynikDodawania.asStateFlow()
    val statusDyspozytora = _statusDyspozytora.asStateFlow()

    val uiState = combine(
        _historia,
        _filtr,
        _wynikDodawania,
        _statusDyspozytora,
        _czyOczekuje
    ) { historia, filtr, wynik, status, czyOczekuje ->
        val widocznaHistoria = if (filtr == "Tylko pilne") {
            historia.filter { it.kategoria == "Pilne"}
        } else {
            historia
        }

        DyspozytorniaUiState(
            wynikDodawania = wynik,
            statusDyspozytora = status,
            filtr = filtr,
            historia = widocznaHistoria,
            czyOczekuje = czyOczekuje
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DyspozytorniaUiState()
    )

    fun dodajZgloszenie(kategoria: String) {
        val zgloszenie = Zgloszenie(
            id = nextId,
            tresc = "Zgloszenie nr $nextId",
            kategoria = kategoria
        )

        val wynik = kolejka.trySend(zgloszenie)

        if (wynik.isSuccess) {
            _wynikDodawania.value = "Dodano zgłoszenie nr $nextId"
            nextId++
        } else if (wynik.isClosed) {
            _wynikDodawania.value = "Kanał zamknięty"
        } else {
            _wynikDodawania.value = "Kolejka pełna"
        }
    }

    fun odbierzNastepne() {
        if (odbiorJob?.isActive == true) return

        odbiorJob = viewModelScope.launch {
            _czyOczekuje.value = true
            _statusDyspozytora.value = "Oczekiwanie na zgłoszenie"

            try {
                select<Unit> {
                    kolejka.onReceiveCatching { wynik ->
                        val zgloszenie = wynik.getOrNull()

                        if (zgloszenie != null) {
                            _historia.value = _historia.value + zgloszenie
                            _statusDyspozytora.value = "Odebrano zgłoszenie nr ${zgloszenie.id}"
                        } else {
                            _statusDyspozytora.value = "Kanał zamknięty i pusty"
                        }
                    }

                    onTimeout(5000) {
                        _statusDyspozytora.value = "Upłynął czas oczekiwania (5 s)"
                    }
                }
            } finally {
                _czyOczekuje.value = false
            }
        }
    }

    fun zmienFiltr(nowyFiltr: String) {
        _filtr.value = nowyFiltr
    }

    fun zamknijKanal() {
        kolejka.close()
        _statusDyspozytora.value = "Kanał zamknięty"
    }
}