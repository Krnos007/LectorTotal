package com.lectortotal.data.db

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase

actual fun buildDatabase(context: Context): AppDatabase {
    return Room.databaseBuilder<AppDatabase>(
        context = context,
        name = "lectortotal.db"
    ).build()
}

// La declaración `expect fun buildDatabase(context: Context): AppDatabase`
// debe estar en commonMain (por ejemplo, en un archivo DatabaseBuilder.kt común)
// y esta es su implementación `actual` para Android.
