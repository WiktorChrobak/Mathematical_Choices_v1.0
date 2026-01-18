package com.example.final1

import android.content.Context
import android.media.MediaPlayer

object SoundPlayer {
    var backgroundMusicPlayer: MediaPlayer? = null
    fun playMenuMusic(context: Context) {
        if (backgroundMusicPlayer != null && backgroundMusicPlayer!!.isPlaying) {
            return
        }
        backgroundMusicPlayer = MediaPlayer.create(context, R.raw.gameplaymusic)
        backgroundMusicPlayer?.isLooping = true
        backgroundMusicPlayer?.setVolume(0.5f, 0.5f)
        backgroundMusicPlayer?.start()
    }

    fun stopMenuMusic() {
        if (backgroundMusicPlayer != null) {
            backgroundMusicPlayer?.stop()
            backgroundMusicPlayer?.release()
            backgroundMusicPlayer = null
        }
    }
    fun CountDownSound(context: Context) {
        val mediaPlayer = MediaPlayer.create(context, R.raw.countdwn)
        mediaPlayer.setOnCompletionListener {
            it.release()
        }
        mediaPlayer.start()

    }

    fun ButtonClickSound(context: Context) {
        val mediaPlayer = MediaPlayer.create(context, R.raw.buttonclick3)
        mediaPlayer.setOnCompletionListener {
            it.release()
        }
        mediaPlayer.start()

    }

    fun CheckBoxSound(context: Context) {
        val mediaPlayer = MediaPlayer.create(context, R.raw.checkbox)
        mediaPlayer.setOnCompletionListener {
            it.release()
        }
        mediaPlayer.start()

    }
    fun CorrectSound(context: Context) {
        val mediaPlayer = MediaPlayer.create(context, R.raw.correct)
        mediaPlayer.setOnCompletionListener {
            it.release()
        }
        mediaPlayer.start()
    }
    fun WrongSound(context: Context) {
        val mediaPlayer = MediaPlayer.create(context, R.raw.wrong)
        mediaPlayer.setOnCompletionListener {
            it.release()
        }
        mediaPlayer.start()
    }

}