package com.lonelyfit.app.data

/** Exclusive pixel bounds around the visible subject in a mostly dark exercise frame. */
data class PixelContentBounds(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int
) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
}

/**
 * Finds the subject/equipment in exercise illustrations whose source canvas has
 * large empty dark margins. The algorithm uses the median perimeter luminance as
 * the backdrop reference, ignores isolated pixels, and adds breathing room.
 * It is intentionally conservative: ambiguous images keep their full canvas.
 */
object PixelContentCrop {
    fun findBounds(
        pixels: IntArray,
        width: Int,
        height: Int,
        paddingFraction: Float = 0.075f
    ): PixelContentBounds {
        val full = PixelContentBounds(0, 0, width, height)
        if (width <= 0 || height <= 0 || pixels.size < width * height) return full
        if (width < 24 || height < 24) return full

        fun luminance(color: Int): Float {
            val red = (color ushr 16) and 0xFF
            val green = (color ushr 8) and 0xFF
            val blue = color and 0xFF
            return red * 0.2126f + green * 0.7152f + blue * 0.0722f
        }

        val edgeSamples = ArrayList<Float>(2 * (width + height) / 12 + 8)
        val edgeStep = maxOf(1, minOf(width, height) / 90)
        for (x in 0 until width step edgeStep) {
            edgeSamples += luminance(pixels[x])
            edgeSamples += luminance(pixels[(height - 1) * width + x])
        }
        for (y in 0 until height step edgeStep) {
            edgeSamples += luminance(pixels[y * width])
            edgeSamples += luminance(pixels[y * width + width - 1])
        }
        if (edgeSamples.isEmpty()) return full
        edgeSamples.sort()
        val backgroundLuma = edgeSamples[edgeSamples.size / 2]
        val foregroundThreshold = maxOf(27f, backgroundLuma + 22f)

        val rowCounts = IntArray(height)
        val columnCounts = IntArray(width)
        for (y in 0 until height) {
            val rowOffset = y * width
            for (x in 0 until width) {
                val pixel = pixels[rowOffset + x]
                val alpha = (pixel ushr 24) and 0xFF
                if (alpha > 20 && luminance(pixel) > foregroundThreshold) {
                    rowCounts[y]++
                    columnCounts[x]++
                }
            }
        }

        val minPixelsPerRow = maxOf(2, width / 320)
        val minPixelsPerColumn = maxOf(2, height / 320)
        var top = rowCounts.indexOfFirst { it >= minPixelsPerRow }
        var bottom = rowCounts.indexOfLast { it >= minPixelsPerRow } + 1
        var left = columnCounts.indexOfFirst { it >= minPixelsPerColumn }
        var right = columnCounts.indexOfLast { it >= minPixelsPerColumn } + 1
        if (top < 0 || bottom <= top || left < 0 || right <= left) return full

        val contentWidth = right - left
        val contentHeight = bottom - top
        // Very small detections are likely compression noise or a glowing icon.
        if (contentWidth < width * 0.18f || contentHeight < height * 0.18f) return full
        if (contentWidth * contentHeight < width * height * 0.035f) return full

        val padX = maxOf(8, (contentWidth * paddingFraction).toInt())
        val padY = maxOf(8, (contentHeight * paddingFraction).toInt())
        left = (left - padX).coerceAtLeast(0)
        right = (right + padX).coerceAtMost(width)
        top = (top - padY).coerceAtLeast(0)
        bottom = (bottom + padY).coerceAtMost(height)

        // Avoid tiny crops that would not materially improve the card layout.
        if ((right - left) >= width * 0.96f && (bottom - top) >= height * 0.96f) return full
        return PixelContentBounds(left, top, right, bottom)
    }
}
