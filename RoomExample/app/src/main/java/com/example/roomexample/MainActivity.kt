package com.example.roomexample

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val editId = findViewById<EditText>(R.id.editId)
        val editIsim = findViewById<EditText>(R.id.editIsim)
        val editSoyisim = findViewById<EditText>(R.id.editSoyisim)
        val editYas = findViewById<EditText>(R.id.editYas)
        val editTelefon = findViewById<EditText>(R.id.editTelefon)

        val btnKaydet = findViewById<Button>(R.id.btnKaydet)
        val btnGetir = findViewById<Button>(R.id.btnGetir)
        val btnGuncelle = findViewById<Button>(R.id.btnGuncelle)
        val btnSil = findViewById<Button>(R.id.btnSil)
        val btnListele = findViewById<Button>(R.id.btnListele)
        val textSonuc = findViewById<TextView>(R.id.textSonuc)

        // Veri tabanını oluşturur veya mevcut olanı açar.
        val db = Room.databaseBuilder(
            applicationContext,
            KisiDatabase::class.java,
            "KisilerDB"
        ).build()

        val dao = db.kisiDao()

        // Mesaj göstermek için yardımcı fonksiyon
        fun mesaj(metin: String) {
            Toast.makeText(this, metin, Toast.LENGTH_SHORT).show()
        }

        // EditText alanlarından Kisi nesnesi oluşturur.
        fun kisiOlustur(id: Int): Kisi? {
            val isim = editIsim.text.toString().trim()
            val soyisim = editSoyisim.text.toString().trim()
            val yas = editYas.text.toString().toIntOrNull()
            val telefon = editTelefon.text.toString().trim()

            if (isim.isEmpty() || soyisim.isEmpty() ||
                yas == null || yas < 0 || telefon.isEmpty()) {
                mesaj("Bilgileri doğru giriniz.")
                return null
            }

            return Kisi(id, isim, soyisim, yas, telefon)
        }

        // CREATE - Kayıt ekleme
        btnKaydet.setOnClickListener {

            val kisi = kisiOlustur(0)
                ?: return@setOnClickListener

            lifecycleScope.launch {
                dao.kisiEkle(kisi)
                mesaj("Kayıt eklendi.")
            }
        }

        // READ - ID'ye göre kişi getirme
        btnGetir.setOnClickListener {

            val id = editId.text.toString().toIntOrNull()
                ?: return@setOnClickListener mesaj("ID giriniz.")

            lifecycleScope.launch {
                val kisi = dao.kisiGetir(id)

                if (kisi != null) {
                    editIsim.setText(kisi.isim)
                    editSoyisim.setText(kisi.soyisim)
                    editYas.setText(kisi.yas.toString())
                    editTelefon.setText(kisi.telefon)
                } else {
                    mesaj("Kişi bulunamadı.")
                }
            }
        }

        // UPDATE - Kayıt güncelleme
        btnGuncelle.setOnClickListener {

            val id = editId.text.toString().toIntOrNull()
                ?: return@setOnClickListener mesaj("ID giriniz.")

            val kisi = kisiOlustur(id)
                ?: return@setOnClickListener

            lifecycleScope.launch {

                if (dao.kisiGetir(id) != null) {
                    dao.kisiGuncelle(kisi)
                    mesaj("Kayıt güncellendi.")
                } else {
                    mesaj("Kişi bulunamadı.")
                }
            }
        }

        // DELETE - Kayıt silme
        btnSil.setOnClickListener {

            val id = editId.text.toString().toIntOrNull()
                ?: return@setOnClickListener mesaj("ID giriniz.")

            lifecycleScope.launch {
                val kisi = dao.kisiGetir(id)

                if (kisi != null) {
                    dao.kisiSil(kisi)
                    mesaj("Kayıt silindi.")
                } else {
                    mesaj("Kişi bulunamadı.")
                }
            }
        }

        // READ - Tüm kayıtları listeleme
        btnListele.setOnClickListener {

            lifecycleScope.launch {

                val kisiler = dao.kisileriGetir()

                textSonuc.text = kisiler.joinToString("\n\n") {
                    "ID: ${it.id}\n" +
                            "Ad Soyad: ${it.isim} ${it.soyisim}\n" +
                            "Yaş: ${it.yas}\n" +
                            "Telefon: ${it.telefon}"
                }
            }
        }
    }
}