package com.example.ui.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class UiSound {
  CLICK,
  TAB,
  CONFIRM,
  BACK,
  TOGGLE,
}

/**
 * Low-latency synthesized UI sound engine inspired by modern game menus
 * (crisp glass-mechanical click, soft harmonic confirm, subtle tab tick).
 * Uses in-memory PCM waveforms via AudioTrack so no external audio files are needed.
 */
class UiSoundManager {

  @Volatile
  var enabled: Boolean = true

  private val sampleRate = 44100
  private val executor: ExecutorService = Executors.newSingleThreadExecutor()
  private val audioAttributes = AudioAttributes.Builder()
    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
    .build()

  private val buffers: Map<UiSound, ShortArray> by lazy {
    mapOf(
      UiSound.CLICK to buildClickSound(),
      UiSound.TAB to buildTabSound(),
      UiSound.CONFIRM to buildConfirmSound(),
      UiSound.BACK to buildBackSound(),
      UiSound.TOGGLE to buildToggleSound(),
    )
  }

  fun play(sound: UiSound) {
    if (!enabled) return
    executor.execute {
      playPcm(buffers[sound] ?: return@execute)
    }
  }

  fun release() {
    executor.shutdownNow()
  }

  private fun playPcm(samples: ShortArray) {
    try {
      val byteSize = samples.size * 2
      val format = AudioFormat.Builder()
        .setSampleRate(sampleRate)
        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
        .build()
      val track = AudioTrack.Builder()
        .setAudioAttributes(audioAttributes)
        .setAudioFormat(format)
        .setBufferSizeInBytes(byteSize)
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()

      track.write(samples, 0, samples.size)
      track.setVolume(0.55f)
      track.play()

      val durationMs = ((samples.size.toDouble() / sampleRate) * 1000.0).toLong() + 25L
      Thread.sleep(durationMs)
      track.stop()
      track.release()
    } catch (_: Throwable) {
      // Ignore gracefully if device/emulator lacks audio output
    }
  }

  /** Crisp 28ms glass-mechanical menu click (rapid pitch drop + subtle airy overtone). */
  private fun buildClickSound(): ShortArray {
    val count = (sampleRate * 0.032).toInt()
    val pcm = ShortArray(count)
    var phase = 0.0
    var phase2 = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / sampleRate
      val norm = i.toDouble() / count
      val freq = 1950.0 * exp(-norm * 3.8) + 420.0
      val freq2 = 3400.0 * exp(-norm * 5.0) + 900.0
      phase += 2.0 * PI * freq / sampleRate
      phase2 += 2.0 * PI * freq2 / sampleRate
      val env = exp(-norm * 9.5) * (if (i < 45) i / 45.0 else 1.0)
      val wave = (sin(phase) * 0.72 + sin(phase2) * 0.28) * env * 0.78
      pcm[i] = (wave * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return pcm
  }

  /** Ultra-light 24ms HUD tab switch tick. */
  private fun buildTabSound(): ShortArray {
    val count = (sampleRate * 0.026).toInt()
    val pcm = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val norm = i.toDouble() / count
      val freq = 1350.0 * exp(-norm * 2.9) + 520.0
      phase += 2.0 * PI * freq / sampleRate
      val env = exp(-norm * 10.0) * (if (i < 35) i / 35.0 else 1.0)
      val wave = sin(phase) * env * 0.6
      pcm[i] = (wave * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return pcm
  }

  /** Clean 110ms modern RPG confirm chime (subtle fifth interval). */
  private fun buildConfirmSound(): ShortArray {
    val count = (sampleRate * 0.115).toInt()
    val pcm = ShortArray(count)
    var phase1 = 0.0
    var phase2 = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / sampleRate
      val norm = i.toDouble() / count
      val f1 = 698.46 // F5
      val f2 = 1046.50 // C6
      phase1 += 2.0 * PI * f1 / sampleRate
      phase2 += 2.0 * PI * f2 / sampleRate
      val env1 = exp(-norm * 5.2) * (if (i < 90) i / 90.0 else 1.0)
      val env2 = if (t > 0.024) {
        val n2 = (t - 0.024) / 0.091
        exp(-n2 * 5.8) * (if (t < 0.028) (t - 0.024) / 0.004 else 1.0)
      } else {
        0.0
      }
      val wave = (sin(phase1) * env1 * 0.45 + sin(phase2) * env2 * 0.48)
      pcm[i] = (wave * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return pcm
  }

  /** Soft descending 42ms menu back/close tap. */
  private fun buildBackSound(): ShortArray {
    val count = (sampleRate * 0.045).toInt()
    val pcm = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val norm = i.toDouble() / count
      val freq = 760.0 * exp(-norm * 2.2) + 210.0
      phase += 2.0 * PI * freq / sampleRate
      val env = exp(-norm * 7.8) * (if (i < 40) i / 40.0 else 1.0)
      val wave = sin(phase) * env * 0.65
      pcm[i] = (wave * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return pcm
  }

  /** Tight 22ms switch snap. */
  private fun buildToggleSound(): ShortArray {
    val count = (sampleRate * 0.024).toInt()
    val pcm = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val norm = i.toDouble() / count
      val freq = 920.0 + norm * 780.0
      phase += 2.0 * PI * freq / sampleRate
      val env = exp(-norm * 8.5) * (if (i < 30) i / 30.0 else 1.0)
      val wave = sin(phase) * env * 0.52
      pcm[i] = (wave * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return pcm
  }
}

val LocalUiSoundManager = staticCompositionLocalOf<UiSoundManager> {
  UiSoundManager().also { it.enabled = false }
}
