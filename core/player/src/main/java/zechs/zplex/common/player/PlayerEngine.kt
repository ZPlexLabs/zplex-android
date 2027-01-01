package zechs.zplex.common.player

import android.content.Context
import android.view.View

enum class PlayerTrackType {
    AUDIO,
    SUBTITLE
}

data class PlayerTrack(
    val id: Int,
    val type: PlayerTrackType,
    val title: String?,
    val language: String?,
    val selected: Boolean
)

data class PlayerChapter(
    val index: Int,
    val title: String?,
    val timeSeconds: Double
)

interface PlayerEngineFactory {
    fun create(context: Context): PlayerEngine
}

interface PlayerEngine {
    val playerView: View
    val timePositionSeconds: Int?
    val videoAspectRatio: Double?

    fun initialize()
    fun addObserver(observer: PlayerEngineObserver)
    fun removeObserver(observer: PlayerEngineObserver)
    fun play(url: String, grant: String?, resumePositionSeconds: Long): Boolean
    fun cyclePause()
    fun seekTo(positionSeconds: Int)
    fun setSpeed(speed: Double)
    fun selectTrack(type: PlayerTrackType, id: Int)
    fun tracks(): List<PlayerTrack>
    fun chapters(): List<PlayerChapter>
    fun cycleScale()
    fun destroy()
}

interface PlayerEngineObserver {
    fun onTracksChanged()
    fun onTimePositionChanged(seconds: Long)
    fun onDurationChanged(seconds: Long)
    fun onPauseChanged(paused: Boolean)
    fun onBufferedSecondsChanged(seconds: Long)
    fun onFileLoaded()
    fun onPlaybackRestart()
    fun onPlaybackEnded()
}
