package com.duochat.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

object QrCodeHelper {

    /**
     * Menghasilkan Bitmap QR Code asli menggunakan ZXing berdasarkan teks/kode pairing.
     */
    fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap {
        return try {
            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx)
            val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.RGB_565)
            for (x in 0 until sizePx) {
                for (y in 0 until sizePx) {
                    bmp.setPixel(x, y, if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }
            bmp
        } catch (e: Exception) {
            // Fallback bitmap jika terjadi kendala
            val fallback = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.RGB_565)
            fallback.eraseColor(Color.WHITE)
            fallback
        }
    }

    /**
     * Membuka pemindai QR Code Google Play Services secara instan tanpa izin kamera manual.
     */
    fun scanQrCode(
        context: Context,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        try {
            val options = GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .enableAutoZoom()
                .build()

            val scanner = GmsBarcodeScanning.getClient(context, options)
            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    val rawValue = barcode.rawValue?.trim() ?: ""
                    if (rawValue.isNotBlank()) {
                        // Bersihkan teks QR jika mengandung prefiks
                        val cleanCode = if (rawValue.contains("DUO-")) {
                            "DUO-" + rawValue.substringAfter("DUO-").take(4).uppercase()
                        } else {
                            rawValue.take(8).uppercase()
                        }
                        onSuccess(cleanCode)
                    } else {
                        onFailure("Kode QR tidak terbaca.")
                    }
                }
                .addOnCanceledListener {
                    // Pengguna membatalkan pemindaian
                }
                .addOnFailureListener { e ->
                    onFailure("Gagal memindai: ${e.message ?: "Coba masukkan kode manual"}")
                }
        } catch (e: Exception) {
            onFailure("Pemindai barcode tidak tersedia: ${e.message}")
        }
    }
}
