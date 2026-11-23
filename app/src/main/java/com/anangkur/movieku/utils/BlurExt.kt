package com.anangkur.movieku.utils

import android.graphics.drawable.Drawable
import eightbitlab.com.blurview.BlurTarget
import eightbitlab.com.blurview.BlurView

// BlurView 4 wraps the blurred content in a BlurTarget and picks the blur algorithm itself
// (RenderEffect on API 31+, OpenGL on 29-30, RenderScript below), so only the target, radius,
// auto-update flag and the optional frame-clear drawable remain to be configured.
fun BlurView.blur(
    target: BlurTarget,
    radius: Float = 16f,
    isAutoUpdate: Boolean = true,
    drawableToBlur: Drawable? = null,
) {
    setupWith(target)
        .apply { drawableToBlur?.let { setFrameClearDrawable(it) } }
        .setBlurRadius(radius)
        .setBlurAutoUpdate(isAutoUpdate)
}
