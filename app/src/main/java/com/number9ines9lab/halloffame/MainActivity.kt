package com.number9ines9lab.halloffame

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.res.ColorStateList
import android.database.Cursor
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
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
        content.addView(label("GOOD EVENING", 11f, blue, true))
        content.addView(heading("Welcome back."))
        content.addView(label("Your music deserves a better stage.", 14f, muted))

        val hero = panelCard().apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(10, 48, 92), Color.rgb(12, 18, 38), Color.rgb(30, 12, 55))
            ).apply { cornerRadius = 28f }
            setPadding(20, 22, 20, 20)
        }
        hero.addView(label("HALL OF FAME  /  MUSIC", 11f, Color.rgb(105, 190, 255), true))
        hero.addView(label("YOUR SOUND.\\nYOUR UNIVERSE.", 28f, white, true))
        hero.addView(label("A home for every track, every mood and every moment.", 14f, Color.rgb(205, 216, 235)))
        addButton(hero, "＋  ADD YOUR MUSIC") { openAudioPicker() }
        content.addView(hero)

        content.addView(heading("YOUR PLAYER"))
        val now = panelCard().apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(20, 28, 48), Color.rgb(10, 16, 30))
            ).apply { cornerRadius = 22f }
            setPadding(16, 16, 16, 16)
        }
        now.addView(label("NOW PLAYING", 10f, blue, true))
        now.addView(label(currentTitle, 17f, white, true))
        now.addView(label(if (mediaController?.isPlaying == true) "PLAYING NOW" else "READY WHEN YOU ARE", 12f, muted))
        addButton(now, "OPEN PLAYER") { showNowPlaying() }
        content.addView(now)

        content.addView(heading("EXPLORE"))
        val shortcuts = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        addNavButton(shortcuts, "LIBRARY") { showLibrary() }
        addNavButton(shortcuts, "STUDIO") { showStudio() }
        content.addView(shortcuts)
        content.addView(label("Built for listening, not just scrolling.", 12f, muted))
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
        content.addView(label("THE LISTENING ROOM", 11f, blue, true))
        content.addView(heading("Now Playing"))

        val artworkPanel = panelCard().apply {
            gravity = Gravity.CENTER
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(0, 105, 190), Color.rgb(24, 28, 72), Color.rgb(8, 10, 20))
            ).apply { cornerRadius = 30f }
            setPadding(20, 54, 20, 54)
        }
        artworkPanel.addView(label("H", 88f, white, true))
        artworkPanel.addView(label("HALL OF FAME", 13f, Color.rgb(190, 220, 255), true))
        content.addView(artworkPanel)
        content.addView(label(currentTitle, 21f, white, true))
        content.addView(label("LOCAL AUDIO  •  YOUR COLLECTION", 10f, muted, true))

        val controls = panelCard().apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(17, 25, 43), Color.rgb(10, 15, 28))
            ).apply { cornerRadius = 22f }
            setPadding(16, 14, 16, 14)
        }
        controls.addView(label(if (mediaController?.isPlaying == true) "NOW PLAYING" else "READY TO PLAY", 11f, blue, true))
        addButton(controls, if (mediaController?.isPlaying == true) "PAUSE" else "PLAY") {
            togglePlayback()
            showNowPlaying()
        }
        addButton(controls, "CHOOSE ANOTHER TRACK") { openAudioPicker() }
        content.addView(controls)
        content.addView(label("Playback remains powered by AndroidX Media3.", 12f, muted))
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
