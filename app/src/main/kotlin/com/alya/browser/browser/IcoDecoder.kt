package com.alya.browser.browser

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlin.math.abs

internal fun decodeBitmapBounded(
    bytes: ByteArray,
    offset: Int = 0,
    length: Int = bytes.size,
    maxPx: Int = 128,
): Bitmap? {
    if (offset < 0 || length <= 0 || offset + length > bytes.size) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, offset, length, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / sample > maxPx || bounds.outHeight / sample > maxPx) {
        sample *= 2
    }
    val options = BitmapFactory.Options().apply {
        inSampleSize = sample
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    return BitmapFactory.decodeByteArray(bytes, offset, length, options)
}

internal object IcoDecoder {
    private const val MAX_DIMENSION = 512

    fun decode(bytes: ByteArray): Bitmap? {
        if (bytes.size < 22) return null
        if (bytes.u8(0) != 0 || bytes.u8(1) != 0 || bytes.u16(2) != 1) return null
        val count = bytes.u16(4)
        if (count == 0) return null

        var bestOffset = -1
        var bestSize = 0
        var bestScore = Long.MIN_VALUE
        for (index in 0 until count.coerceAtMost(256)) {
            val entry = 6 + index * 16
            if (entry + 16 > bytes.size) break
            val width = bytes.u8(entry).let { if (it == 0) 256 else it }
            val height = bytes.u8(entry + 1).let { if (it == 0) 256 else it }
            val bitCount = bytes.u16(entry + 6)
            val size = bytes.u32(entry + 8)
            val offset = bytes.u32(entry + 12)
            if (size <= 0 || offset < 0) continue
            if (offset + size > bytes.size) continue
            val score = width.toLong() * height * 64 + bitCount +
                if (width >= 32 && height >= 32) 1_000_000 else 0
            if (score > bestScore) {
                bestScore = score
                bestOffset = offset.toInt()
                bestSize = size.toInt()
            }
        }
        if (bestOffset < 0 || bestSize <= 0) return null

        if (bytes.hasPngSignature(bestOffset)) {
            decodeBitmapBounded(bytes, bestOffset, bestSize, maxPx = 256)?.let { return it }
        }
        return decodeDib(bytes, bestOffset, bestSize)
    }

    private fun decodeDib(data: ByteArray, start: Int, size: Int): Bitmap? {
        if (size < 40) return null
        val headerSize = data.u32(start).toInt()
        if (headerSize < 40 || headerSize > size) return null
        val width = data.s32(start + 4)
        val rawHeight = data.s32(start + 8)
        if (width <= 0 || rawHeight == 0) return null
        val height = if (abs(rawHeight) == width * 2) width else abs(rawHeight)
        if (width > MAX_DIMENSION || height > MAX_DIMENSION) return null
        val bitCount = data.u16(start + 14)
        val compression = data.u32(start + 16).toInt()
        val masks: IntArray?
        val maskBytes: Int
        if (compression == 0) {
            masks = null
            maskBytes = 0
        } else if (compression == 3 && headerSize == 40 && (bitCount == 16 || bitCount == 32)) {
            masks = intArrayOf(
                data.u32(start + headerSize).toInt(),
                data.u32(start + headerSize + 4).toInt(),
                data.u32(start + headerSize + 8).toInt(),
            )
            maskBytes = 12
        } else {
            return null
        }
        val paletteCount = if (bitCount <= 8) 1 shl bitCount else 0
        val pixelOffset = start + headerSize + maskBytes + paletteCount * 4
        val rowStride = ((width * bitCount + 31) / 32) * 4
        val xorSize = rowStride * height
        if (pixelOffset < start || pixelOffset.toLong() + xorSize > start.toLong() + size) return null
        val andStride = ((width + 31) / 32) * 4
        val andOffset = pixelOffset + xorSize
        val hasAndMask = andOffset.toLong() + andStride.toLong() * height <= start.toLong() + size

        val palette = start + headerSize + maskBytes
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val row = pixelOffset + (height - 1 - y) * rowStride
            for (x in 0 until width) {
                val color = when (bitCount) {
                    32 -> {
                        val p = row + x * 4
                        val value = data.u8(p) or
                            (data.u8(p + 1) shl 8) or
                            (data.u8(p + 2) shl 16) or
                            (data.u8(p + 3) shl 24)
                        if (masks == null) {
                            value
                        } else {
                            argb(
                                alpha = 0xFF,
                                red = channel(value, masks[0]),
                                green = channel(value, masks[1]),
                                blue = channel(value, masks[2]),
                            )
                        }
                    }

                    24 -> {
                        val p = row + x * 3
                        argb(0xFF, data.u8(p + 2), data.u8(p + 1), data.u8(p))
                    }

                    16 -> {
                        val p = row + x * 2
                        val value = data.u16(p)
                        if (masks == null) {
                            argb(
                                0xFF,
                                (value shr 10 and 0x1F) * 255 / 31,
                                (value shr 5 and 0x1F) * 255 / 31,
                                (value and 0x1F) * 255 / 31,
                            )
                        } else {
                            argb(
                                0xFF,
                                channel(value, masks[0]),
                                channel(value, masks[1]),
                                channel(value, masks[2]),
                            )
                        }
                    }

                    8 -> paletteColor(data, palette, data.u8(row + x))
                    4 -> {
                        val value = data.u8(row + x / 2)
                        val index = if (x % 2 == 0) value ushr 4 else value and 0x0F
                        paletteColor(data, palette, index)
                    }

                    1 -> {
                        val value = data.u8(row + x / 8)
                        val index = value shr (7 - x % 8) and 1
                        paletteColor(data, palette, index)
                    }

                    else -> return null
                }
                pixels[y * width + x] = color
            }
        }
        if (hasAndMask) {
            applyAndMask(data, andOffset, andStride, width, height, pixels)
        }
        return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
    }

    private fun applyAndMask(
        data: ByteArray,
        andOffset: Int,
        andStride: Int,
        width: Int,
        height: Int,
        pixels: IntArray,
    ) {
        for (y in 0 until height) {
            val row = andOffset + (height - 1 - y) * andStride
            for (x in 0 until width) {
                val bit = (data.u8(row + x / 8) shr (7 - x % 8)) and 1
                if (bit == 1) {
                    pixels[y * width + x] = pixels[y * width + x] and 0x00FFFFFF
                }
            }
        }
    }

    private fun paletteColor(data: ByteArray, offset: Int, index: Int): Int {
        val p = offset + index * 4
        if (p + 3 >= data.size) return 0
        return argb(0xFF, data.u8(p + 2), data.u8(p + 1), data.u8(p))
    }

    private fun channel(value: Int, mask: Int): Int {
        if (mask == 0) return 0
        val shift = Integer.numberOfTrailingZeros(mask)
        val bits = Integer.bitCount(mask)
        val raw = (value and mask) ushr shift
        return if (bits >= 8) raw and 0xFF else raw * 255 / ((1 shl bits) - 1)
    }

    private fun argb(alpha: Int, red: Int, green: Int, blue: Int): Int =
        ((alpha and 0xFF) shl 24) or ((red and 0xFF) shl 16) or ((green and 0xFF) shl 8) or (blue and 0xFF)
}

private fun ByteArray.u8(index: Int): Int = this[index].toInt() and 0xFF

private fun ByteArray.u16(index: Int): Int = u8(index) or (u8(index + 1) shl 8)

private fun ByteArray.s32(index: Int): Int =
    u8(index) or (u8(index + 1) shl 8) or (u8(index + 2) shl 16) or (u8(index + 3) shl 24)

private fun ByteArray.u32(index: Int): Long = s32(index).toLong() and 0xFFFFFFFFL

private fun ByteArray.hasPngSignature(offset: Int): Boolean {
    if (offset + 8 > size) return false
    return u8(offset) == 0x89 && u8(offset + 1) == 0x50 && u8(offset + 2) == 0x4E &&
        u8(offset + 3) == 0x47 && u8(offset + 4) == 0x0D && u8(offset + 5) == 0x0A &&
        u8(offset + 6) == 0x1A && u8(offset + 7) == 0x0A
}
