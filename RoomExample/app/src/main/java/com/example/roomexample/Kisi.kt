package com.example.roomexample

import androidx.room.Entity
import androidx.room.PrimaryKey

// Veri tabanında Table_Kisi isimli tabloyu oluşturur.
@Entity(tableName = "Table_Kisi")
data class Kisi(

    // Otomatik artan birincil anahtar
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val isim: String,
    val soyisim: String,
    val yas: Int,
    val telefon: String
)