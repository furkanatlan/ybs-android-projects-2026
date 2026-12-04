package com.example.roomexample

import androidx.room.*

@Dao
interface KisiDao {

    // CREATE - Kayıt ekleme
    @Insert
    suspend fun kisiEkle(kisi: Kisi)

    // READ - Tüm kayıtları getirme
    @Query("SELECT * FROM Table_Kisi")
    suspend fun kisileriGetir(): List<Kisi>

    // UPDATE - Kayıt güncelleme
    @Update
    suspend fun kisiGuncelle(kisi: Kisi)

    // DELETE - Kayıt silme
    @Delete
    suspend fun kisiSil(kisi: Kisi)

    // READ - ID'ye göre kayıt getirme
    @Query("SELECT * FROM Table_Kisi WHERE id = :kisiId")
    suspend fun kisiGetir(kisiId: Int): Kisi?
}