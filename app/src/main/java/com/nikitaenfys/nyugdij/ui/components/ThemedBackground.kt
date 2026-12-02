package com.nikitaenfys.nyugdij.ui.components

import android.graphics.Color as AndroidColor
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun ThemedBackground(
    @DrawableRes backgroundRes: Int,
    modifier: Modifier = Modifier,
    scrimAlpha: Float = 0.18f,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { context ->
                ImageView(context).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    setBackgroundColor(AndroidColor.TRANSPARENT)
                    setImageResource(backgroundRes)
                }
            },
            update = { imageView ->
                if (imageView.tag != backgroundRes) {
                    imageView.setImageResource(backgroundRes)
                    imageView.tag = backgroundRes
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = scrimAlpha)),
        )

        content()
    }
}
