package zechs.zplex.player.mpv

import android.content.Context
import android.util.Log
import android.view.View
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import zechs.mpv.MPVLib
import zechs.mpv.MPVView
import zechs.zplex.common.player.PlayerChapter
import zechs.zplex.common.player.PlayerEngine
import zechs.zplex.common.player.PlayerEngineFactory
import zechs.zplex.common.player.PlayerEngineObserver
import zechs.zplex.common.player.PlayerTrack
import zechs.zplex.common.player.PlayerTrackType
import java.util.concurrent.CopyOnWriteArraySet
import javax.inject.Inject
import javax.inject.Singleton

class MpvPlayerEngine(private val view: MPVView) :
    PlayerEngine,
    MPVLib.EventObserver,
    MPVLib.LogObserver {

    private val observers = CopyOnWriteArraySet<PlayerEngineObserver>()
    private var initialized = false
    private var streamUrl: String? = null
    private var grant: String? = null

    override val playerView: View
        get() = view

    override val timePositionSeconds: Int?
        get() = view.timePos

    override val videoAspectRatio: Double?
        get() = MPVLib.getPropertyDouble("video-params/aspect")?.let { aspect ->
            if (aspect < 0.001) {
                0.0
            } else {
                val rotation = MPVLib.getPropertyInt("video-params/rotate") ?: 0
                if (rotation % 180 == 90) 1.0 / aspect else aspect
            }
        }

    override fun initialize() {
        view.initialize()
        view.addObserver(this)
        MPVLib.addLogObserver(this)
        initialized = true
    }

    override fun addObserver(observer: PlayerEngineObserver) {
        check(initialized) { "Initialize the player engine before observing it" }
        observers.add(observer)
    }

    override fun removeObserver(observer: PlayerEngineObserver) {
        observers.remove(observer)
    }

    override fun play(url: String, grant: String?, resumePositionSeconds: Long): Boolean {
        check(initialized) { "Initialize the player engine before playback" }
        require(url.isNotBlank()) { "A video path or URL is required" }
        require(resumePositionSeconds >= 0L) { "Playback position must be non-negative" }

        streamUrl = url
        this.grant = grant

        // The property setter is void, so use the status-returning option API.
        val headers = grant?.let { "authorization: Bearer $it" } ?: ""
        if (MPVLib.setOptionString("http-header-fields", headers) < 0) return false
        if (MPVLib.setOptionString("start", resumePositionSeconds.toString()) < 0) return false

        view.play(url)
        return true
    }

    override fun cyclePause() {
        view.cyclePause()
    }

    override fun seekTo(positionSeconds: Int) {
        view.timePos = positionSeconds
    }

    override fun setSpeed(speed: Double) {
        MPVLib.setPropertyDouble("speed", speed)
    }

    override fun selectTrack(type: PlayerTrackType, id: Int) {
        when (type) {
            PlayerTrackType.AUDIO -> view.aid = id
            PlayerTrackType.SUBTITLE -> view.sid = id
        }
    }

    override fun tracks(): List<PlayerTrack> {
        val count = MPVLib.getPropertyInt("track-list/count") ?: return emptyList()
        val tracks = ArrayList<PlayerTrack>(count)
        for (index in 0 until count) {
            val type = when (MPVLib.getPropertyString("track-list/$index/type")) {
                "audio" -> PlayerTrackType.AUDIO
                "sub" -> PlayerTrackType.SUBTITLE
                else -> continue
            }
            val id = MPVLib.getPropertyInt("track-list/$index/id") ?: continue
            tracks += PlayerTrack(
                id = id,
                type = type,
                title = MPVLib.getPropertyString("track-list/$index/title"),
                language = MPVLib.getPropertyString("track-list/$index/lang"),
                selected = when (type) {
                    PlayerTrackType.AUDIO -> view.aid == id
                    PlayerTrackType.SUBTITLE -> view.sid == id
                }
            )
        }
        return tracks
    }

    override fun chapters(): List<PlayerChapter> = view.loadChapters().map { chapter ->
        PlayerChapter(chapter.index, chapter.title, chapter.time)
    }

    override fun cycleScale() {
        view.cycleScale()
    }

    override fun destroy() {
        if (!initialized) return
        view.removeObserver(this)
        MPVLib.removeLogObserver(this)
        view.destroy()
        initialized = false
        streamUrl = null
        grant = null
        observers.clear()
    }

    override fun eventProperty(property: String) {
        if (property == "track-list") observers.forEach(PlayerEngineObserver::onTracksChanged)
    }

    override fun eventProperty(property: String, value: Long) {
        when (property) {
            "time-pos" -> observers.forEach { it.onTimePositionChanged(value) }
            "duration" -> observers.forEach { it.onDurationChanged(value) }
            "demuxer-cache-time" -> observers.forEach { it.onBufferedSecondsChanged(value) }
        }
    }

    override fun eventProperty(property: String, value: Boolean) {
        if (property == "pause") observers.forEach { it.onPauseChanged(value) }
    }

    override fun eventProperty(property: String, value: String) = Unit

    override fun event(eventId: Int) {
        when (eventId) {
            MPVLib.mpvEventId.MPV_EVENT_FILE_LOADED ->
                observers.forEach(PlayerEngineObserver::onFileLoaded)
            MPVLib.mpvEventId.MPV_EVENT_PLAYBACK_RESTART ->
                observers.forEach(PlayerEngineObserver::onPlaybackRestart)
            MPVLib.mpvEventId.MPV_EVENT_END_FILE ->
                observers.forEach(PlayerEngineObserver::onPlaybackEnded)
        }
    }

    override fun logMessage(prefix: String, level: Int, text: String) {
        val safeMessage = redact("$prefix: $text")
        val priority = when {
            level <= MPVLib.mpvLogLevel.MPV_LOG_LEVEL_ERROR -> Log.ERROR
            level <= MPVLib.mpvLogLevel.MPV_LOG_LEVEL_WARN -> Log.WARN
            level <= MPVLib.mpvLogLevel.MPV_LOG_LEVEL_INFO -> Log.INFO
            level <= MPVLib.mpvLogLevel.MPV_LOG_LEVEL_DEBUG -> Log.DEBUG
            else -> Log.VERBOSE
        }
        Log.println(priority, LOG_TAG, safeMessage)
    }

    private fun redact(message: String): String {
        var redacted = message
        streamUrl?.takeIf(String::isNotBlank)?.let {
            redacted = redacted.replace(it, REDACTED_VALUE)
        }
        grant?.takeIf(String::isNotBlank)?.let {
            redacted = redacted.replace(it, REDACTED_VALUE)
        }
        redacted = AUTHORIZATION_PATTERN.replace(redacted) {
            "${it.groupValues[1]}$REDACTED_VALUE"
        }
        return URL_PATTERN.replace(redacted, REDACTED_VALUE)
    }

    companion object {
        private const val LOG_TAG = "MpvPlayerEngine"
        private const val REDACTED_VALUE = "[REDACTED]"
        private val AUTHORIZATION_PATTERN =
            Regex("""(?i)(authorization\s*[:=]\s*bearer\s+)[^\s,;"']+""")
        private val URL_PATTERN = Regex("""https?://\S+""", RegexOption.IGNORE_CASE)
    }
}

@Singleton
class MpvPlayerEngineFactory @Inject constructor() : PlayerEngineFactory {
    override fun create(context: Context): PlayerEngine = MpvPlayerEngine(MPVView(context))
}

@Module
@InstallIn(SingletonComponent::class)
abstract class MpvPlayerEngineModule {
    @Binds
    @Singleton
    abstract fun bindPlayerEngineFactory(impl: MpvPlayerEngineFactory): PlayerEngineFactory
}
