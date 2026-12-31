package com.hqp.evently.ui.bookings

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlin.math.floor

/** Draws [content] as a QR code. The caller provides the white quiet zone scanners need. */
@Composable
fun QrCode(content: String, description: String, modifier: Modifier = Modifier) {
    val matrix = remember(content) {
        // A 0x0 request makes ZXing return exactly one cell per module; the canvas does the scaling.
        QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 0, 0, mapOf(EncodeHintType.MARGIN to 0))
    }
    Canvas(modifier.semantics { contentDescription = description }) {
        // Whole-pixel modules avoid hairline gaps between neighbouring squares.
        val module = floor(size.minDimension / matrix.width)
        val origin = (size.minDimension - module * matrix.width) / 2
        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                if (matrix.get(x, y)) {
                    drawRect(Color.Black, Offset(origin + x * module, origin + y * module), Size(module, module))
                }
            }
        }
    }
}
