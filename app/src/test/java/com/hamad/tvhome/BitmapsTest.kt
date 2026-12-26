package com.hamad.tvhome

import kotlin.random.Random
import org.junit.Assert.assertArrayEquals
import org.junit.Test

class BitmapsTest {
    @Test fun `blur preserves each ARGB channel and clamps both edges`() {
        val random = Random(462)
        val sizes = listOf(1 to 1, 1 to 9, 7 to 1, 2 to 3, 12 to 8, 96 to 54)
        for ((w, h) in sizes) {
            for (radius in listOf(0, 1, 5, 12)) {
                val actual = IntArray(w * h) { random.nextInt() }
                repeat(3) {
                    for (horizontal in listOf(true, false)) {
                        val expected = reference(actual, w, h, radius, horizontal)
                        Bitmaps.boxPass(actual, w, h, radius, horizontal)
                        assertArrayEquals("$w x $h radius=$radius horizontal=$horizontal", expected, actual)
                    }
                }
            }
        }
    }

    // Average each channel independently, reading only the original input.
    private fun reference(src: IntArray, w: Int, h: Int, r: Int, horizontal: Boolean) =
        IntArray(src.size) { i ->
            val x = i % w
            val y = i / w
            var pixel = 0
            for (shift in 0..24 step 8) {
                var sum = 0
                for (k in -r..r) {
                    val sx = if (horizontal) (x + k).coerceIn(0, w - 1) else x
                    val sy = if (horizontal) y else (y + k).coerceIn(0, h - 1)
                    sum += (src[sy * w + sx] ushr shift) and 255
                }
                pixel = pixel or ((sum / (2 * r + 1)) shl shift)
            }
            pixel
        }
}
