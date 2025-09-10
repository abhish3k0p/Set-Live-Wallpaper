package com.example.setwallpaperactivity

import android.content.SharedPreferences
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

class VideoWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = VideoEngine()

    inner class VideoEngine : Engine(), SharedPreferences.OnSharedPreferenceChangeListener {

        private var exoPlayer: ExoPlayer? = null
        private var lastVideoResId: Int = -1
        private var isVisibleToUser = false
        private val prefs by lazy {
            applicationContext.getSharedPreferences("wallpaper_prefs", MODE_PRIVATE)
        }

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            // listen for wallpaper changes
            prefs.registerOnSharedPreferenceChangeListener(this)
        }

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            startPlayer(holder)
        }

        override fun onVisibilityChanged(visible: Boolean) {
            isVisibleToUser = visible
            if (visible) {
                if (exoPlayer == null) {
                    startPlayer(surfaceHolder)
                } else {
                    exoPlayer?.play()
                }
            } else {
                exoPlayer?.pause()
            }
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            releasePlayer()
        }

        override fun onDestroy() {
            super.onDestroy()
            prefs.unregisterOnSharedPreferenceChangeListener(this)
            releasePlayer()
        }

        private fun startPlayer(holder: SurfaceHolder) {
            val videoResId = prefs.getInt("VIDEO_RES_ID", R.raw.wallpaper)

            if (exoPlayer == null) {
                exoPlayer = ExoPlayer.Builder(applicationContext).build().apply {
                    setVideoSurfaceHolder(holder)
                    repeatMode = ExoPlayer.REPEAT_MODE_ONE
                }
            } else {
                exoPlayer?.setVideoSurfaceHolder(holder)
            }

            if (videoResId != lastVideoResId) {
                val videoUri =
                    "android.resource://${applicationContext.packageName}/$videoResId".toUri()
                exoPlayer?.apply {
                    setMediaItem(MediaItem.fromUri(videoUri))
                    prepare()
                    playWhenReady = true
                }
                lastVideoResId = videoResId
            }
        }

        private fun releasePlayer() {
            exoPlayer?.release()
            exoPlayer = null
            lastVideoResId = -1
        }

        // 🔄 Called automatically when prefs change
        override fun onSharedPreferenceChanged(
            sharedPreferences: SharedPreferences?,
            key: String?
        ) {
            if (key == "VIDEO_RES_ID") {
                // reload video with new selection
                startPlayer(surfaceHolder)
            }
        }
    }
}
