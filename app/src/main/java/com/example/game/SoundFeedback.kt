package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SoundFeedback {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private val sampleRate = 22_050

  fun playPlaceX() = playSequence(listOf(520.0 to 55))

  fun playPlaceO() = playSequence(listOf(390.0 to 60))

  fun playUndo() = playSequence(listOf(440.0 to 38, 330.0 to 48))

  fun playWin() = playSequence(listOf(523.25 to 75, 659.25 to 75, 783.99 to 150))

  fun playDraw() = playSequence(listOf(370.0 to 80, 330.0 to 120))

  private fun playSequence(notes: List<Pair<Double, Int>>) {
    scope.launch {
      try {
        val totalSamples = notes.sumOf { (_, ms) -> (sampleRate * ms) / 1000 }
        if (totalSamples <= 0) return@launch
        val pcm = ShortArray(totalSamples)
        var cursor = 0
        for ((freq, durationMs) in notes) {
          val count = (sampleRate * durationMs) / 1000
          val fadeSamples = (count / 5).coerceAtLeast(1)
          for (i in 0 until count) {
            val env = when {
              i < fadeSamples -> i.toDouble() / fadeSamples
              i > count - fadeSamples -> (count - i).toDouble() / fadeSamples
              else -> 1.0
            }
            val sample = sin(2.0 * PI * freq * i / sampleRate) * env * 0.28
            pcm[cursor++] = (sample * Short.MAX_VALUE).toInt().toShort()
          }
        }
        val track = AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_GAME)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setSampleRate(sampleRate)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setBufferSizeInBytes(pcm.size * 2)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()
        track.write(pcm, 0, pcm.size)
        track.play()
        val totalDurationMs = notes.sumOf { it.second }.toLong()
        Thread.sleep(totalDurationMs + 40L)
        track.stop()
        track.release()
      } catch (_: Throwable) {
        // Ignore audio hardware failures cleanly on restricted environments.
      }
    }
  }
}
