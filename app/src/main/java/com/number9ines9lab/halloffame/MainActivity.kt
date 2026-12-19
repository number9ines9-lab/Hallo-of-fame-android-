package com.number9ines9lab.halloffame

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.res.ColorStateList
import android.database.Cursor
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.number9ines9lab.halloffame.player.MusicPlaybackService
import java.util.concurrent.Executors

class MainActivity : Activity() {

    private var mediaController: MediaController? = null
    private var controllerFuture:
        com.google.common.util.concurrent.ListenableFuture<MediaController>? = null

    private lateinit var content: LinearLayout
    private lateinit var miniTitle: TextView
    private lateinit var miniPlayButton: Button
    private lateinit var statusText: TextView

    private var pendingUri: Uri? = null
    private var currentTitle = "Nothing playing"
    private var currentScreen = "HOME"

    private val blue = Color.rgb(0, 145, 255)
    private val background = Color.rgb(7, 9, 17)
    private val panel = Color.rgb(17, 23, 38)
    private val white = Color.WHITE
    private val muted = Color.rgb(160, 170, 190)

    companion object {
        private const val REQUEST_AUDIO = 410
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            updateMiniPlayer()
        }

        override fun onMediaItemTransition(
            mediaItem: MediaItem?,
            reason: Int
        ) {
            updateMiniPlayer()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildInterface()
        connectPlaybackService()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(5,8,18))
            setPadding(18, 22, 18, 12)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(4, 4, 4, 18)
        }

        header.addView(label("HALL OF FAME", 27f, white, true))
        header.addView(label("YOUR MUSIC. YOUR SOUND.", 11f, blue, true))

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 8, 0, 16)
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        }

        val mini = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 10, 8, 10)
            setBackgroundColor(panel)
        }

        val miniInfo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        miniTitle = label(currentTitle, 14f, white, true)
        statusText = label("Ready when you are", 11f, muted)

        miniInfo.addView(miniTitle)
        miniInfo.addView(statusText)

        miniPlayButton = Button(this).apply {
            text = "PLAY"
            setTextColor(white)
            backgroundTintList = ColorStateList.valueOf(blue)
            setOnClickListener { togglePlayback() }
        }

        mini.addView(
            miniInfo,
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        mini.addView(miniPlayButton)

        val navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
        }

        addNavButton(navigation, "HOME") { showHome() }
        addNavButton(navigation, "LIBRARY") { showLibrary() }
        addNavButton(navigation, "STUDIO") { showStudio() }
        addNavButton(navigation, "SETTINGS") { showSettings() }

        root.addView(header)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            )
        )
        root.addView(mini)
        root.addView(navigation)

        setContentView(root)
        showHome()
    }

    private fun label(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 5, 0, 5)
        }
    }

    private fun heading(value: String): TextView {
        return label(value, 22f, white, true).apply {
            setPadding(0, 12, 0, 14)
        }
    }

    private fun addButton(
        parent: LinearLayout,
        text: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            this.text = text
            setTextColor(white)
            backgroundTintList = ColorStateList.valueOf(blue)
            setOnClickListener { action() }
        }
        parent.addView(
            button,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 10
            }
        )
    }

    private fun addNavButton(
        parent: LinearLayout,
        text: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            this.text = text
            textSize = 9f
            setTextColor(white)
            backgroundTintList = ColorStateList.valueOf(panel)
            setOnClickListener { action() }
        }
        parent.addView(
            button,
            LinearLayout.LayoutParams(0, 52, 1f).apply {
                marginStart = 2
                marginEnd = 2
            }
        )
    }

    private fun showHome() {
        currentScreen = "HOME"
        content.removeAllViews()

        content.addView(heading("Welcome back"))
        content.addView(
            label("Your personal music experience starts here.",
                14f, muted)
        )

        val feature = panelCard()
        feature.addView(label("YOUR MUSIC", 12f, blue, true))
        feature.addView(label("Every song. One place.", 20f, white, true))
        feature.addView(
            label("Listen to your collection with your own sound.",
                13f, muted)
        )
        addButton(feature, "CHOOSE MUSIC") { openAudioPicker() }
        addButton(feature, "OPEN MUSIC LIBRARY") { showLibrary() }
        content.addView(feature)

        content.addView(heading("Explore"))
        addButton(content, "NOW PLAYING") { showNowPlaying() }
        addButton(content, "SOUND STUDIO") { showStudio() }
        addButton(content, "SETTINGS") { showSettings() }
    }

    private fun showLibrary() {
        currentScreen = "LIBRARY"
        content.removeAllViews()

        content.addView(heading("Music Library"))
        content.addView(
            label("Choose audio stored on your phone to start building your listening collection.",
                14f, muted)
        )
        addButton(content, "ADD MUSIC FROM PHONE") {
            openAudioPicker()
        }

        content.addView(heading("Selected track"))
        content.addView(label(currentTitle, 16f, white, true))
        addButton(content, "NOW PLAYING") { showNowPlaying() }
    }

    private fun showNowPlaying() {
        currentScreen = "NOW_PLAYING"
        content.removeAllViews()

        content.addView(heading("Now Playing"))

        val artworkPanel = panelCard().apply {
            gravity = Gravity.CENTER
            setPadding(20, 50, 20, 50)
        }

        artworkPanel.addView(
            label("HALL OF FAME", 24f, blue, true)
        )
        artworkPanel.addView(
            label("MUSIC PLAYER", 12f, muted)
        )
        content.addView(artworkPanel)

        content.addView(label(currentTitle, 19f, white, true))
        content.addView(label("Your selected music", 13f, muted))

        addButton(content, "PLAY / PAUSE") { togglePlayback() }
        addButton(content, "CHOOSE ANOTHER SONG") {
            openAudioPicker()
        }
    }

    private fun showStudio() {
        currentScreen = "STUDIO"
        content.removeAllViews()

        content.addView(heading("Sound Studio"))
        content.addView(
            label("Your sound, your rules.", 16f, blue, true)
        )
        content.addView(
            label(
                "The seven real-time sound processors are being developed separately.",
                14f, muted
            )
        )

        val effects = panelCard()
        listOf(
            "Bass Enhancement",
            "Wide Stereo",
            "Concert Hall",
            "Echo",
            "Treble Enhancement",
            "Vocal Clarity",
            "Instrument Separation"
        ).forEach {
            effects.addView(label(it, 15f, white))
        }
        content.addView(effects)
        content.addView(
            label("Effect controls will appear here when their audio processing engines are implemented.",
                12f, muted)
        )
    }

    private fun showSettings() {
        currentScreen = "SETTINGS"
        content.removeAllViews()

        content.addView(heading("Settings"))
        content.addView(
            label("Hall of Fame preferences", 15f, blue, true)
        )
        content.addView(
            label("App theme: Black and blue neon", 14f, white)
        )
        content.addView(
            label("Playback engine: AndroidX Media3", 14f, white)
        )
        content.addView(
            label("Music playback is designed to continue when the screen is off.",
                13f, muted)
        )
    }

    private fun panelCard(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
            setBackgroundColor(panel)
        }
    }

    private fun connectPlaybackService() {
        val token = SessionToken(
            this,
            ComponentName(this, MusicPlaybackService::class.java)
        )

        controllerFuture =
            MediaController.Builder(this, token).buildAsync()

        controllerFuture?.addListener({
            try {
                mediaController = controllerFuture?.get()
                mediaController?.addListener(playerListener)

                pendingUri?.let { uri ->
                    loadTrack(uri)
                    pendingUri = null
                }

                updateMiniPlayer()
            } catch (exception: Exception) {
                statusText.text = "Playback connection failed"
            }
        }, Executors.newSingleThreadExecutor())
    }

    private fun openAudioPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "audio/*"
        }
        startActivityForResult(intent, REQUEST_AUDIO)
    }

    @Deprecated("Legacy document picker callback")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_AUDIO &&
            resultCode == RESULT_OK
        ) {
            val uri = data?.data ?: return

            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }

            currentTitle = getTrackName(uri)
            pendingUri = uri

            if (mediaController != null) {
                loadTrack(uri)
                pendingUri = null
            }

            updateMiniPlayer()
            showNowPlaying()
        }
    }

    private fun getTrackName(uri: Uri): String {
        var name = uri.lastPathSegment ?: "Selected song"
        var cursor: Cursor? = null

        try {
            cursor = contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )

            if (cursor?.moveToFirst() == true) {
                val index = cursor.getColumnIndex(
                    OpenableColumns.DISPLAY_NAME
                )
                if (index >= 0) {
                    name = cursor.getString(index) ?: name
                }
            }
        } catch (_: Exception) {
        } finally {
            cursor?.close()
        }

        return name
    }

    private fun loadTrack(uri: Uri) {
        val controller = mediaController ?: return
        controller.setMediaItem(MediaItem.fromUri(uri))
        controller.prepare()
        controller.play()
        statusText.text = "Playing"
        updateMiniPlayer()
    }

    private fun togglePlayback() {
        val controller = mediaController ?: run {
            statusText.text = "Connecting playback..."
            return
        }

        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (controller.mediaItemCount == 0) {
                openAudioPicker()
            } else {
                controller.play()
            }
        }

        updateMiniPlayer()
    }

    private fun updateMiniPlayer() {
        runOnUiThread {
            miniTitle.text = currentTitle

            val playing = mediaController?.isPlaying == true
            miniPlayButton.text = if (playing) "PAUSE" else "PLAY"

            statusText.text = if (playing) {
                "Playing now"
            } else {
                "Ready to play"
            }
        }
    }

    override fun onDestroy() {
        mediaController?.removeListener(playerListener)
        controllerFuture?.let {
            MediaController.releaseFuture(it)
        }
        mediaController = null
        controllerFuture = null
        super.onDestroy()
    }
}
