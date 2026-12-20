package com.alya.browser.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.alya.browser.R

internal enum class ChessSound {
    MOVE,
    CAPTURE,
    CHECK,
    CHECKMATE,
    CASTLE,
    VICTORY,
    DEFEAT,
    DRAW,
}

internal class ChessSoundPlayer(context: Context) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private val loaded = mutableSetOf<Int>()
    private val pending = ArrayDeque<Int>()
    private val soundIds: Map<ChessSound, Int>

    init {
        pool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status != 0) return@setOnLoadCompleteListener
            synchronized(this) {
                loaded += sampleId
                var played = false
                while (pending.isNotEmpty()) {
                    if (pending.first() == sampleId) {
                        if (!played) {
                            playSample(sampleId)
                            played = true
                        }
                        pending.removeFirst()
                    } else if (pending.first() in loaded) {
                        playSample(pending.removeFirst())
                    } else {
                        break
                    }
                }
            }
        }
        val appContext = context.applicationContext
        soundIds = mapOf(
            ChessSound.MOVE to pool.load(appContext, R.raw.chess_move, 1),
            ChessSound.CAPTURE to pool.load(appContext, R.raw.chess_capture, 1),
            ChessSound.CHECK to pool.load(appContext, R.raw.chess_check, 1),
            ChessSound.CHECKMATE to pool.load(appContext, R.raw.chess_checkmate, 1),
            ChessSound.CASTLE to pool.load(appContext, R.raw.chess_castle, 1),
            ChessSound.VICTORY to pool.load(appContext, R.raw.chess_victory, 1),
            ChessSound.DEFEAT to pool.load(appContext, R.raw.chess_defeat, 1),
            ChessSound.DRAW to pool.load(appContext, R.raw.chess_draw, 1),
        )
    }

    fun play(sound: ChessSound) {
        val id = soundIds[sound] ?: return
        synchronized(this) {
            if (id in loaded) {
                playSample(id)
            } else {
                if (pending.size >= 8) pending.removeFirst()
                pending.addLast(id)
            }
        }
    }

    private fun playSample(id: Int) {
        pool.play(id, 1f, 1f, 1, 0, 1f)
    }

    fun release() {
        pool.release()
    }
}

@Composable
internal fun rememberChessSoundPlayer(): ChessSoundPlayer {
    val context = LocalContext.current
    val player = remember(context) { ChessSoundPlayer(context) }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    return player
}
