package com.example.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class BarcodeOutputType(val label: String) {
  QR_CODE("رمزینه QR"),
  CODE_128("بارکد خطی (Code 128)"),
}

object BarcodeBitmapGenerator {
  suspend fun generate(
    content: String,
    type: BarcodeOutputType,
    sizePx: Int = 600,
  ): Bitmap? =
    withContext(Dispatchers.Default) {
      val trimmed = content.trim()
      if (trimmed.isEmpty()) return@withContext null
      runCatching {
        val format =
          when (type) {
            BarcodeOutputType.QR_CODE -> BarcodeFormat.QR_CODE
            BarcodeOutputType.CODE_128 -> BarcodeFormat.CODE_128
          }
        val width = if (type == BarcodeOutputType.QR_CODE) sizePx else (sizePx * 1.4f).toInt()
        val height = if (type == BarcodeOutputType.QR_CODE) sizePx else (sizePx * 0.45f).toInt()
        val hints =
          mapOf(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.MARGIN to 2,
          )
        val bitMatrix = MultiFormatWriter().encode(trimmed, format, width, height, hints)
        val bitmap = Bitmap.createBitmap(bitMatrix.width, bitMatrix.height, Bitmap.Config.ARGB_8888)
        for (x in 0 until bitMatrix.width) {
          for (y in 0 until bitMatrix.height) {
            bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
          }
        }
        bitmap
      }.getOrNull()
    }
}
