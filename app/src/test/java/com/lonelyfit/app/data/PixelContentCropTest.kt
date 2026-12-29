package com.lonelyfit.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PixelContentCropTest {
    @Test
    fun cropsLargeDarkMarginsAroundExerciseSubject() {
        val width = 120
        val height = 120
        val pixels = IntArray(width * height) { 0xFF080A10.toInt() }
        for (y in 28 until 96) {
            for (x in 35 until 88) {
                pixels[y * width + x] = 0xFFE0E3E8.toInt()
            }
        }

        val bounds = PixelContentCrop.findBounds(pixels, width, height, paddingFraction = 0.05f)
        assertTrue(bounds.left > 0)
        assertTrue(bounds.top > 0)
        assertTrue(bounds.right < width)
        assertTrue(bounds.bottom < height)
        assertTrue(bounds.width < width)
        assertTrue(bounds.height < height)
        assertTrue(bounds.left <= 35)
        assertTrue(bounds.top <= 28)
        assertTrue(bounds.right >= 88)
        assertTrue(bounds.bottom >= 96)
    }

    @Test
    fun keepsTheWholeCanvasWhenThereIsNoClearSubject() {
        val width = 80
        val height = 60
        val pixels = IntArray(width * height) { 0xFF090B12.toInt() }
        val bounds = PixelContentCrop.findBounds(pixels, width, height)
        assertEquals(PixelContentBounds(0, 0, width, height), bounds)
    }

    @Test
    fun handlesInvalidPixelBufferConservatively() {
        assertEquals(PixelContentBounds(0, 0, 40, 40), PixelContentCrop.findBounds(IntArray(5), 40, 40))
    }
}
