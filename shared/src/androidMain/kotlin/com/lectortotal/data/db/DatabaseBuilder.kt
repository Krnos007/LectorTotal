package com.lectortotal.data.db

import android.content.Context
import androidx.room3.Room

actual fun buildDatabase(context: Context): AppDatabase {
    return Room.databaseBuilder<AppDatabase>(
        context = context,
        name = "lectortotal.db"
    ).build()
}
