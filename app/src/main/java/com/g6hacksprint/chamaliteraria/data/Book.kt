package com.g6hacksprint.chamaliteraria.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Livro cadastrado na biblioteca do leitor. */
@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String,
    val totalPages: Int,
    val currentPage: Int = 0,
    /** Meta diária de páginas deste livro. */
    val dailyGoal: Int = 10,
    /** Momento da última alteração (milissegundos). Define qual livro é o "Lendo agora". */
    val updatedAt: Long = 0,
    /** Dia (epochDay) em que o livro foi concluído, ou null se ainda está em leitura. */
    val finishedEpochDay: Long? = null,
    /** Endereço da capa no Google Books, ou null para mostrar a inicial do título. */
    val coverUrl: String? = null
) {
    val isFinished: Boolean get() = finishedEpochDay != null
    val remainingPages: Int get() = (totalPages - currentPage).coerceAtLeast(0)
    val percent: Int get() = if (totalPages <= 0) 0 else (currentPage * 100 / totalPages).coerceIn(0, 100)
}