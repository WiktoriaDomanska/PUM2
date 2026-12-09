package com.example.lista4_dyspozytorniazgloszen

data class DyspozytorniaUiState(
    val wynikDodawania: String = "",
    val statusDyspozytora: String = "Gotowy",
    val filtr: String = "Wszystkie",
    val historia: List<Zgloszenie> = emptyList(),
    val czyOczekuje: Boolean = false
)