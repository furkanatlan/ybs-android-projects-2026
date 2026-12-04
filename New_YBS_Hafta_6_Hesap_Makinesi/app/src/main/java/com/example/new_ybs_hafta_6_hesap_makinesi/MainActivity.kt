package com.example.new_ybs_hafta_6_hesap_makinesi

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.TextView
import android.widget.Button
import org.w3c.dom.Text
import android.view.KeyEvent

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ilk olarak ekranı bağlıyoruz
        // Android'de bileşenleri (widget) bağlamak için 2 yol vardır.
        // Biri klasik yol olan ve bizim şu an kullandığımız finviewbyId yani
        // id ismine göre bağla

        // İkincisi de yine id'ye göre bağlar ama viewbindign isimli modern
        // bağlama yöntemidir.
        // Bu yöntemi kullanmak için android manifest içerisinde sistem düzeyinde
        // ayarlama yapmak lazım

        // Aşağıdaki R harfi, uygulamanın tüm kaynağını temsil eden
        // Resources anahtar kelimesinin ilk harfidir.

        val ekran = findViewById<TextView>(R.id.txt_ekran)

        // Sıra geldi 0'dan 9'a kadar olan rakamları (butonları) bağlamaya
        val btn0 = findViewById<Button>(R.id.btn_0)
        val btn1 = findViewById<Button>(R.id.btn_1)
        val btn2 = findViewById<Button>(R.id.btn_2)
        val btn3 = findViewById<Button>(R.id.btn_3)
        val btn4 = findViewById<Button>(R.id.btn_4)
        val btn5 = findViewById<Button>(R.id.btn_5)
        val btn6 = findViewById<Button>(R.id.btn_6)
        val btn7 = findViewById<Button>(R.id.btn_7)
        val btn8 = findViewById<Button>(R.id.btn_8)
        val btn9 = findViewById<Button>(R.id.btn_9)

        // işlem butonlarının bağlanmasına

        val btnToplama = findViewById<Button>(R.id.btn_toplama)
        val btnCikarma = findViewById<Button>(R.id.btn_cikarma)
        val btnCarpma = findViewById<Button>(R.id.btn_carpma)
        val btnBolme = findViewById<Button>(R.id.btn_bolme)

        // Diğer 4 buton
        val btnNokta = findViewById<Button>(R.id.btn_dot)
        val btnSil = findViewById<Button>(R.id.btn_sil)
        val btnClear = findViewById<Button>(R.id.btn_clear)
        val btnEsittir = findViewById<Button>(R.id.btn_esittir)

        // İki sayıyla işlem yapmak için gerekli olan değişkenleri tanımlıyoruz

        var sayi1 = 0.0
        var sayi2 = 0.0
        var sonuc = 0.0

        var islem = ""
        var yeniHesap = false

        ekran.text = ""
        // 0-9 arası tüm rakam butonlarını bir listeye alıyoruz
        // Çünkü, bir butona tıklandığında arka planda çalışan fonksiyon
        // setOnClickListener isimli fonksiyondur. Bu fonksiyon, C#'taki
        // button_onClick() fonksiyonuyla aynı işlevi görür.
        // Dolayısıyla, bütün rakam butonlarına ayrı ayrı metot yazmak yerine
        // for döngüsü içerisinde bu butonların setOnClickListener metoduna o şekilde
        // erişeceğiz

        val rakamButonlari = listOf(btn0, btn1, btn2, btn3, btn4, btn5, btn6, btn7, btn8, btn9)

        for (buton in rakamButonlari) {
            buton.setOnClickListener {
                if (yeniHesap) {
                    ekran.text = ""
                    yeniHesap = false
                }
                ekran.append(buton.text)
            }
        }

        // 4. NOKTA BUTONU

        btnNokta.setOnClickListener {

            if (yeniHesap) {
                ekran.text = ""
                yeniHesap = false
            }

            val metin = ekran.text.toString()
            val sonSayi = metin.substringAfterLast(
                '+'
            ).substringAfterLast(
                '-'
            ).substringAfterLast(
                '*'
            ).substringAfterLast('/')

            if (!sonSayi.contains(".")) {
                if (sonSayi.isEmpty()) {
                    ekran.append("0.")
                } else {
                    ekran.append(".")
                }
            }
        }

        // 5. MATEMATİKSEL İŞLEM BUTONLARI

        btnToplama.setOnClickListener {
            if (islem == "" && ekran.text.isNotEmpty()) {
                sayi1 = ekran.text.toString().toDouble()
                islem = "+"
                ekran.append("+")
                yeniHesap = false
            }
        }

        btnCikarma.setOnClickListener {
            if (islem == "" && ekran.text.isNotEmpty()) {
                sayi1 = ekran.text.toString().toDouble()
                islem = "-"
                ekran.append("-")
                yeniHesap = false
            }
        }

        btnCarpma.setOnClickListener {
            if (islem == "" && ekran.text.isNotEmpty()) {
                sayi1 = ekran.text.toString().toDouble()
                islem = "*"
                ekran.append("*")
                yeniHesap = false
            }
        }

        btnBolme.setOnClickListener {
            if (islem == "" && ekran.text.isNotEmpty()) {
                sayi1 = ekran.text.toString().toDouble()
                islem = "/"
                ekran.append("/")
                yeniHesap = false
            }
        }

        // 6. EŞİTTİR BUTONU

        btnEsittir.setOnClickListener {

            if (islem != "") {

                val metin = ekran.text.toString()

                val parcalar = metin.split(islem)

                if (parcalar.size == 2 &&
                    parcalar[1].isNotEmpty()
                ) {

                    sayi2 = parcalar[1].toDouble()

                    if (islem == "+") {
                        sonuc = sayi1 + sayi2
                        ekran.text = sonuc.toString()
                    } else if (islem == "-") {
                        sonuc = sayi1 - sayi2
                        ekran.text = sonuc.toString()
                    } else if (islem == "*") {
                        sonuc = sayi1 * sayi2
                        ekran.text = sonuc.toString()
                    } else if (islem == "/") {
                        if (sayi2 == 0.0) {
                            ekran.text = "Hata"
                        } else {
                            sonuc = sayi1 / sayi2
                            ekran.text = sonuc.toString()
                        }
                    }

                    islem = ""
                    yeniHesap = true
                }
            }
        }

        // 7. TÜMÜNÜ SİLME

        btnClear.setOnClickListener {
            ekran.text = ""
            sayi1 = 0.0
            sayi2 = 0.0
            sonuc = 0.0
            islem = ""
            yeniHesap = false
        }

        // 8. SON KARAKTERİ SİLME

        btnSil.setOnClickListener {

            val metin = ekran.text.toString()

            if (metin.isNotEmpty()) {
                ekran.text = metin.substring(
                    0, metin.length - 1
                )
            }

            // Operatör silinmişse işlem durumunu sıfırla
            val kalan = ekran.text.toString()

            if (!kalan.contains("+") &&
                !kalan.contains("-") &&
                !kalan.contains("*") &&
                !kalan.contains("/")
            ) {
                islem = ""
            }

            yeniHesap = false


        }


    }


    override fun dispatchKeyEvent(event: KeyEvent): Boolean {

        // Tuşa basıldığı an çalışır
        if (event.action == KeyEvent.ACTION_DOWN) {

            // Enter, Backspace ve Esc tuşları
            when (event.keyCode) {

                KeyEvent.KEYCODE_ENTER,
                KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                    findViewById<Button>(R.id.btn_esittir).performClick()
                    return true
                }

                KeyEvent.KEYCODE_DEL -> {
                    findViewById<Button>(R.id.btn_sil).performClick()
                    return true
                }

                KeyEvent.KEYCODE_ESCAPE -> {
                    findViewById<Button>(R.id.btn_clear).performClick()
                    return true
                }
            }

            // Klavyeden girilen karakteri al
            val karakter = event.unicodeChar.toChar()

            // Rakam ve matematiksel işlem tuşları
            val butonId = when (karakter) {

                '0' -> R.id.btn_0
                '1' -> R.id.btn_1
                '2' -> R.id.btn_2
                '3' -> R.id.btn_3
                '4' -> R.id.btn_4
                '5' -> R.id.btn_5
                '6' -> R.id.btn_6
                '7' -> R.id.btn_7
                '8' -> R.id.btn_8
                '9' -> R.id.btn_9

                '+' -> R.id.btn_toplama
                '-' -> R.id.btn_cikarma
                '*' -> R.id.btn_carpma
                '/' -> R.id.btn_bolme

                '.' -> R.id.btn_dot
                '=' -> R.id.btn_esittir

                else -> 0
            }

            if (butonId != 0) {
                findViewById<Button>(butonId).performClick()
                return true
            }
        }

        return super.dispatchKeyEvent(event)
    }



}