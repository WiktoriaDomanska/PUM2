package com.example.lista3_monitorpobierania

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class DownloadRepository {
    val files = listOf(
        DownloadFile(1, "Dokument.pdf", 5),
        DownloadFile(2, "Obrazek.jpg", 3),
        DownloadFile(3, "Filmik.mp4", 120),
        DownloadFile(4, "Muzyka.mp3", 8)
    )

    fun download(fileId: Int): Flow<Int> = flow {
        emit(0)

        for (progress in listOf(25, 50, 75, 100)) {
            delay(1000)
            emit(progress)
        }
    }
}