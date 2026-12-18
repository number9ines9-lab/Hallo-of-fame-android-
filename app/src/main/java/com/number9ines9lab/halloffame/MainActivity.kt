package com.number9ines9lab.halloffame

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

class MainActivity : Activity() {
    private var player: ExoPlayer? = null
    private lateinit var statusText: TextView
    private lateinit var playButton: Button

    companion object { private const val REQUEST_AUDIO = 410 }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 40, 32, 40)
            setBackgroundColor(Color.rgb(12, 12, 18))
        }
        val title = TextView(this).apply {
            text = "HALL OF FAME"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Your music. Your sound."
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }
        statusText = TextView(this).apply {
            text = "Choose a song to begin"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 48, 0, 24)
        }
        val chooseButton = Button(this).apply {
            text = "CHOOSE MUSIC"
            setOnClickListener { openAudioPicker() }
        }
        playButton = Button(this).apply {
            text = "PLAY"
            isEnabled = false
            setOnClickListener { togglePlayback() }
        }
        listOf(title, subtitle, statusText, chooseButton, playButton).forEach {
            root.addView(it, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 12 })
        }
        setContentView(root)
    }

    private fun openAudioPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "audio/*"
        }
        startActivityForResult(intent, REQUEST_AUDIO)
    }

    @Deprecated("Legacy callback keeps the starter dependency-light")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_AUDIO && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            try {
                contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) { }
            player?.setMediaItem(MediaItem.fromUri(uri))
            player?.prepare()
            statusText.text = "Song loaded and ready"
            playButton.isEnabled = true
            playButton.text = "PLAY"
        }
    }

    private fun togglePlayback() {
        val audioPlayer = player ?: return
        if (audioPlayer.isPlaying) {
            audioPlayer.pause()
            playButton.text = "PLAY"
        } else {
            audioPlayer.play()
            playButton.text = "PAUSE"
            statusText.text = "Playing your music"
        }
    }

    override fun onStop() {
        super.onStop()
        player?.pause()
        if (::playButton.isInitialized) playButton.text = "PLAY"
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}
