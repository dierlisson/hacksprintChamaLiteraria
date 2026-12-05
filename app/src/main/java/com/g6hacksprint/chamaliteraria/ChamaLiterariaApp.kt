package com.g6hacksprint.chamaliteraria

import android.app.Application
import com.g6hacksprint.chamaliteraria.data.AppDatabase
import com.g6hacksprint.chamaliteraria.data.LibraryRepository

class ChamaLiterariaApp : Application() {
    val repository: LibraryRepository by lazy { LibraryRepository(AppDatabase.create(this)) }
}