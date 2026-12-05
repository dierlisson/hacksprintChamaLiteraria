package com.g6hacksprint.chamaliteraria.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Um registro de leitura: quantas páginas foram lidas em um dia. */
@Entity(
    tableName = "reading_logs",
    foreignKeys = [
        ForeignKey(
            entity = Book::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("bookId")]
)
data class ReadingLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: Long,
    /** Dia da leitura, em epochDay. */
    val epochDay: Long,
    val pages: Int,
    /** Página em que o leitor ficou depois deste registro. */
    val pageAfter: Int
)