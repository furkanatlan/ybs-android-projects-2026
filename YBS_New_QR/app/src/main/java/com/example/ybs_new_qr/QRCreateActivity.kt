package com.example.ybs_new_qr

import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.journeyapps.barcodescanner.BarcodeEncoder

class QRCreateActivity : AppCompatActivity() {

    var generatedBitmap: Bitmap? = null
    var generatedText = ""

    val saveFile = registerForActivityResult(
        ActivityResultContracts.CreateDocument("image/png")
    ) { uri ->

        val bitmap = generatedBitmap

        if (uri != null && bitmap != null) {

            try {

                val saved = contentResolver.openOutputStream(uri)?.use {

                    bitmap.compress(
                        Bitmap.CompressFormat.PNG,
                        100,
                        it
                    )

                } ?: false

                if (saved) {

                    Toast.makeText(
                        this,
                        "QR kod başarıyla kaydedildi",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        this,
                        "Dosya kaydedilemedi",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this,
                    "Kaydetme sırasında hata oluştu",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_qr_create)

        val main = findViewById<ConstraintLayout>(R.id.createMain)
        val edtQRText = findViewById<EditText>(R.id.edtQRText)
        val btnGenerate = findViewById<Button>(R.id.btnGenerate)
        val imgQR = findViewById<ImageView>(R.id.imgQR)
        val btnSaveQR = findViewById<Button>(R.id.btnSaveQR)
        val btnBack = findViewById<Button>(R.id.btnBack)

        ViewCompat.setOnApplyWindowInsetsListener(main) { v, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            v.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }

        generatedText =
            savedInstanceState?.getString("generatedText") ?: ""

        if (generatedText.isNotEmpty()) {

            generatedBitmap = createQRCode(generatedText)

            imgQR.setImageBitmap(generatedBitmap)
        }

        btnGenerate.setOnClickListener {

            val text = edtQRText.text.toString()

            if (text.isBlank()) {

                Toast.makeText(
                    this,
                    "Lütfen bir metin giriniz",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                try {

                    generatedBitmap = createQRCode(text)

                    generatedText = text

                    imgQR.setImageBitmap(generatedBitmap)

                } catch (e: Exception) {

                    generatedBitmap = null

                    generatedText = ""

                    imgQR.setImageDrawable(null)

                    Toast.makeText(
                        this,
                        "QR kod oluşturulamadı",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        btnSaveQR.setOnClickListener {

            if (generatedBitmap == null) {

                Toast.makeText(
                    this,
                    "Önce QR kod oluşturunuz",
                    Toast.LENGTH_SHORT
                ).show()

            } else {

                saveFile.launch("YBS_QR.png")
            }
        }

        btnBack.setOnClickListener {

            finish()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {

        outState.putString("generatedText", generatedText)

        super.onSaveInstanceState(outState)
    }

    fun createQRCode(text: String): Bitmap {

        val writer = QRCodeWriter()

        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )

        val bitMatrix = writer.encode(
            text,
            BarcodeFormat.QR_CODE,
            500,
            500,
            hints
        )

        val encoder = BarcodeEncoder()

        val bitmap = encoder.createBitmap(bitMatrix)

        return bitmap
    }
}