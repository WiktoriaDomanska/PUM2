package com.example.lista3_monitorpobierania

data class DownloadFile(
    val id: Int,
    val name: String,
    val sizeMB: Int
)

data class FileState(
    val file: DownloadFile,
    val progress: Int = 0,
    val status: String = "Oczekuje"
)