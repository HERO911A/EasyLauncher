package com.hero.easylauncher

import android.graphics.Outline
import android.view.View
import android.view.ViewOutlineProvider

/**
 * iOS app icons are rounded squares ("squircles"), not the plain circles/squares
 * Android uses by default. This clips any view (usually an ImageView holding an
 * app icon) into that shape at runtime, regardless of the icon's original shape.
 */
object IconShaper {

    // iOS icons use roughly a 22% corner radius relative to the icon's width
    private const val CORNER_PERCENT = 0.22f

    fun applySquircle(view: View) {
        view.clipToOutline = true
        view.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(v: View, outline: Outline) {
                val radius = v.width * CORNER_PERCENT
                outline.setRoundRect(0, 0, v.width, v.height, radius)
            }
        }
    }
}
