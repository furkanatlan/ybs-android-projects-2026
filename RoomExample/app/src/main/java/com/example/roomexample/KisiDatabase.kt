package com.example.roomexample

import androidx.room.Database
import androidx.room.RoomDatabase

// Veri tabanındaki tabloları ve şema sürümünü belirler.
@Database(
    entities = [Kisi::class],
    version = 1,
    exportSchema = false
)
abstract class KisiDatabase : RoomDatabase() {

    // DAO nesnesine erişim sağlar.
    abstract fun kisiDao(): KisiDao
}