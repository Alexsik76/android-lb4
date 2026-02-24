package labs.android.lb4

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MediaFragment : Fragment(R.layout.fragment_media) {

    private var player: ExoPlayer? = null
    private var playerView: PlayerView? = null

    private var playbackPosition = 0L
    private var playWhenReady = true
    private var currentMediaUri: String? = null

    private val pickFileLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            currentMediaUri = it.toString()
            playMedia(it.toString())
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        savedInstanceState?.let {
            playbackPosition = it.getLong("playbackPosition", 0L)
            playWhenReady = it.getBoolean("playWhenReady", true)
            currentMediaUri = it.getString("currentMediaUri")
        }

        playerView = view.findViewById(R.id.player_view)
        val btnAudio = view.findViewById<Button>(R.id.btn_audio)
        val btnVideo = view.findViewById<Button>(R.id.btn_video)
        val btnPickFile = view.findViewById<Button>(R.id.btn_pick_file)

        initializePlayer()

        btnAudio.setOnClickListener {
            val url = "https://storage.googleapis.com/exoplayer-test-media-0/play.mp3"
            currentMediaUri = url
            playMedia(url)
        }

        btnVideo.setOnClickListener {
            val url = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4"
            currentMediaUri = url
            playMedia(url)
        }

        btnPickFile.setOnClickListener {
            pickFileLauncher.launch("*/*")
        }
    }

    private fun initializePlayer() {
        player = ExoPlayer.Builder(requireContext()).build().apply {
            addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    Toast.makeText(requireContext(), "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
        playerView?.player = player

        currentMediaUri?.let {
            val mediaItem = MediaItem.fromUri(it.toUri())
            player?.setMediaItem(mediaItem)
            player?.seekTo(playbackPosition)
            player?.playWhenReady = playWhenReady
            player?.prepare()
        }
    }

    private fun playMedia(uriString: String) {
        playbackPosition = 0L
        val mediaItem = MediaItem.fromUri(uriString.toUri())
        player?.setMediaItem(mediaItem)
        player?.playWhenReady = true
        player?.prepare()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong("playbackPosition", player?.currentPosition ?: 0L)
        outState.putBoolean("playWhenReady", player?.playWhenReady ?: true)
        outState.putString("currentMediaUri", currentMediaUri)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        player?.release()
        player = null
        playerView = null
    }
}