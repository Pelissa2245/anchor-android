package com.anchor.app.ui.theme

import androidx.compose.ui.graphics.colorspace.ColorSpaces
import org.junit.Assert.assertEquals
import org.junit.Test

class ArgbColorTest {
    @Test fun storedArgbUsesSrgbInsteadOfBeingReadAsPackedColorSpaceIndex() {
        val color = argbColor(0xFFADC9EE)
        assertEquals(ColorSpaces.Srgb, color.colorSpace)
        assertEquals(1f, color.alpha, 0f)
    }
}
