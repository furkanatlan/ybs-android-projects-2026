package com.example.ybs_new_qr

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory

class QRReadActivity : AppCompatActivity() {

    lateinit var barcodeScanner: DecoratedBarcodeView
    lateinit var btnScan: Button
    lateinit var btnLoadQR: Button
    lateinit var btnBack: Button
    lateinit var txtQRResult: TextView
    lateinit var imgSelectedQR: ImageView

    var scanning = false
    var firstOpen = true

    val cameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->

        if (granted) {

            startScanning()

        } else {

            txtQRResult.text = "Kamera izni verilmedi."
        }
    }

    val selectFile = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->

        if (uri != null) {

            readImageFile(uri)

        } else {

            txtQRResult.text =
                "Dosya seçilmedi. Kamerayı açmak için QR Tara butonuna basınız."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_qr_read)

        val main = findViewById<ConstraintLayout>(R.id.readMain)

        barcodeScanner = findViewById(R.id.barcodeScanner)
        btnScan = findViewById(R.id.btnScan)
        btnLoadQR = findViewById(R.id.btnLoadQR)
        btnBack = findViewById(R.id.btnBack)
        txtQRResult = findViewById(R.id.txtQRResult)
        imgSelectedQR = findViewById(R.id.imgSelectedQR)

        firstOpen = savedInstanceState == null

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

        barcodeScanner.setStatusText(
            "QR kodu kameraya gösteriniz."
        )

        barcodeScanner.barcodeView.decoderFactory =
            DefaultDecoderFactory(
                listOf(BarcodeFormat.QR_CODE)
            )

        btnScan.setOnClickListener {

            requestCamera()
        }

        btnLoadQR.setOnClickListener {

            scanning = false

            barcodeScanner.pause()

            selectFile.launch(arrayOf("image/*"))
        }

        btnBack.setOnClickListener {

            finish()
        }
    }

    fun requestCamera() {

        val hasCamera = packageManager.hasSystemFeature(
            PackageManager.FEATURE_CAMERA_ANY
        )

        if (!hasCamera) {

            txtQRResult.text = "Bu cihazda kamera bulunamadı."
            return
        }

        val permission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        )

        if (permission == PackageManager.PERMISSION_GRANTED) {

            startScanning()

        } else {

            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    fun startScanning() {

        scanning = true

        imgSelectedQR.visibility = View.GONE

        barcodeScanner.visibility = View.VISIBLE

        txtQRResult.text = "QR kod bekleniyor..."

        barcodeScanner.decodeSingle(

            object : BarcodeCallback {

                override fun barcodeResult(result: BarcodeResult) {

                    txtQRResult.text = result.text

                    scanning = false

                    barcodeScanner.pause()
                }
            }
        )

        barcodeScanner.resume()
    }

    fun readImageFile(uri: Uri) {

        scanning = false

        barcodeScanner.pause()

        barcodeScanner.visibility = View.GONE

        imgSelectedQR.visibility = View.VISIBLE

        imgSelectedQR.setImageDrawable(null)

        try {

            val bitmap = loadBitmap(uri)

            imgSelectedQR.setImageBitmap(bitmap)

            val result = readQRCodeFromBitmap(bitmap)

            txtQRResult.text = result

        } catch (e: ReaderException) {

            txtQRResult.text =
                "Seçilen görüntüde okunabilir QR kod bulunamadı."

        } catch (e: Exception) {

            txtQRResult.text =
                "Görüntü dosyası açılamadı."
        }
    }

    fun loadBitmap(uri: Uri): Bitmap {

        val options = BitmapFactory.Options()

        options.inJustDecodeBounds = true

        contentResolver.openInputStream(uri)?.use {

            BitmapFactory.decodeStream(it, null, options)
        }

        var sampleSize = 1

        while (
            options.outWidth / sampleSize > 2048 ||
            options.outHeight / sampleSize > 2048
        ) {

            sampleSize = sampleSize * 2
        }

        options.inJustDecodeBounds = false

        options.inSampleSize = sampleSize

        options.inPreferredConfig = Bitmap.Config.ARGB_8888

        val bitmap = contentResolver.openInputStream(uri)?.use {

            BitmapFactory.decodeStream(it, null, options)
        }

        return bitmap ?: throw Exception("Görüntü açılamadı")
    }

    fun readQRCodeFromBitmap(bitmap: Bitmap): String {

        val width = bitmap.width

        val height = bitmap.height

        val pixels = IntArray(width * height)

        bitmap.getPixels(
            pixels,
            0,
            width,
            0,
            0,
            width,
            height
        )

        val source = RGBLuminanceSource(
            width,
            height,
            pixels
        )

        val binaryBitmap = BinaryBitmap(
            HybridBinarizer(source)
        )

        val reader = QRCodeReader()

        val result = reader.decode(binaryBitmap)

        return result.text
    }

    override fun onResume() {
        super.onResume()

        if (firstOpen) {

            firstOpen = false

            requestCamera()

        } else if (scanning) {

            val permission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            )

            if (permission == PackageManager.PERMISSION_GRANTED) {

                barcodeScanner.resume()
            }
        }
    }

    override fun onPause() {

        barcodeScanner.pause()

        super.onPause()
    }
}