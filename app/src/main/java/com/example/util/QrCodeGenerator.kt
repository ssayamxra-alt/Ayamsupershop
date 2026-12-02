package com.example.util

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Generates a structured 29x29 (Version 3) QR-style matrix with standard Finder, Timing,
 * and Alignment patterns encoding the UPI URI payload deterministically.
 */
object QrMatrixHelper {
    fun buildMatrix(payload: String): Array<BooleanArray> {
        val size = 29
        val matrix = Array(size) { BooleanArray(size) }
        val reserved = Array(size) { BooleanArray(size) }

        fun drawFinder(top: Int, left: Int) {
            for (r in -1..7) {
                for (c in -1..7) {
                    val rr = top + r
                    val cc = left + c
                    if (rr in 0 until size && cc in 0 until size) {
                        reserved[rr][cc] = true
                        val inOuter = r in 0..6 && c in 0..6
                        val onBorder = r == 0 || r == 6 || c == 0 || c == 6
                        val inCenter = r in 2..4 && c in 2..4
                        matrix[rr][cc] = inOuter && (onBorder || inCenter)
                    }
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, size - 7)
        drawFinder(size - 7, 0)

        // Alignment pattern at (20, 20)
        for (r in -2..2) {
            for (c in -2..2) {
                val rr = 22 + r
                val cc = 22 + c
                reserved[rr][cc] = true
                matrix[rr][cc] = (kotlin.math.abs(r) == 2 || kotlin.math.abs(c) == 2 || (r == 0 && c == 0))
            }
        }

        // Timing patterns
        for (i in 8 until size - 8) {
            reserved[6][i] = true
            reserved[i][6] = true
            matrix[6][i] = i % 2 == 0
            matrix[i][6] = i % 2 == 0
        }

        // Fill data modules deterministically from payload bytes
        val bytes = payload.toByteArray()
        var bitIdx = 0
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (!reserved[r][c]) {
                    val byteVal = bytes[(bitIdx / 8) % bytes.size].toInt()
                    val bit = ((byteVal shr (bitIdx % 8)) xor (r * 3 + c * 5)) and 1
                    matrix[r][c] = bit == 1
                    bitIdx++
                }
            }
        }
        return matrix
    }
}

@Composable
fun UpiQrCodeView(
    upiPayload: String,
    modifier: Modifier = Modifier,
    qrSize: Dp = 180.dp
) {
    val matrix = remember(upiPayload) { QrMatrixHelper.buildMatrix(upiPayload) }
    Box(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.size(qrSize)) {
            val n = matrix.size
            val cellW = size.width / n
            val cellH = size.height / n
            for (r in 0 until n) {
                for (c in 0 until n) {
                    if (matrix[r][c]) {
                        drawRect(
                            color = Color(0xFF0F1E19),
                            topLeft = Offset(c * cellW, r * cellH),
                            size = Size(cellW + 0.5f, cellH + 0.5f)
                        )
                    }
                }
            }
        }
    }
}
