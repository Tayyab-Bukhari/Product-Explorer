package com.example.productexplorer.ui.splash

import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.productexplorer.R
import androidx.core.net.toUri

@Composable
fun SplashScreen(onVideoFinished: () -> Unit) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            VideoView(context).apply {
                val videoUri =
                    "android.resource://${context.packageName}/${R.raw.splash_video}".toUri()
                setVideoURI(videoUri)
                setOnCompletionListener {
                    onVideoFinished()
                }
                start()
            }
        }
    )
}
