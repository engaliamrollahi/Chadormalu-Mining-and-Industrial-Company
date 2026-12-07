package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TAG = "SoundMusicEngine"
private const val SAMPLE_RATE = 22_050

enum class MusicGenre(val titleFa: String, val titleEn: String) {
  CALM("آرامش‌بخش", "Calm Ambient"),
  UPBEAT("شاد و پرانرژی", "Upbeat Energy"),
  CINEMATIC("راک و سینمایی", "Rock / Cinematic"),
  ACOUSTIC("پیانو و آکوستیک", "Piano / Acoustic"),
  PERSIAN_JAZZ("سنتی ایرانی و جَز", "Persian & Jazz"),
}

data class MusicTrackMeta(
  val index: Int,
  val titleFa: String,
  val titleEn: String,
  val genre: MusicGenre,
  val baseHz: Double,
  val tempoBpm: Int,
)

data class SfxPackMeta(
  val index: Int,
  val titleFa: String,
  val titleEn: String,
  val baseFreqHz: Double,
)

enum class SfxEventType(val labelFa: String) {
  CLICK("کلیک"),
  TICK("تیک"),
  START("شروع"),
  WIN("برد / موفقیت"),
  LOSS("اخطار / باخت"),
}

val BUILT_IN_MUSIC_TRACKS: List<MusicTrackMeta> =
  listOf(
    // Calm (0..3)
    MusicTrackMeta(0, "کویر ساغند (آرام)", "Saghand Desert", MusicGenre.CALM, 220.0, 68),
    MusicTrackMeta(1, "طلوع اردکان", "Ardakan Dawn", MusicGenre.CALM, 246.94, 72),
    MusicTrackMeta(2, "نور خورشیدی", "Solar Breeze", MusicGenre.CALM, 261.63, 64),
    MusicTrackMeta(3, "آرامش شب معدن", "Night Mine Calm", MusicGenre.CALM, 196.0, 60),
    // Upbeat (4..7)
    MusicTrackMeta(4, "انرژی پلاس", "Energy Plus", MusicGenre.UPBEAT, 293.66, 118),
    MusicTrackMeta(5, "ریتم توربین", "Turbine Groove", MusicGenre.UPBEAT, 329.63, 124),
    MusicTrackMeta(6, "نوارنقاله تند", "Conveyor Dash", MusicGenre.UPBEAT, 349.23, 128),
    MusicTrackMeta(7, "نبض سیکل ترکیبی", "CCPP Pulse", MusicGenre.UPBEAT, 261.63, 116),
    // Rock / Cinematic (8..11)
    MusicTrackMeta(8, "قوس الکتریکی", "Arc Furnace Epic", MusicGenre.CINEMATIC, 146.83, 110),
    MusicTrackMeta(9, "حماسه فولاد", "Steel Saga", MusicGenre.CINEMATIC, 164.81, 102),
    MusicTrackMeta(10, "ولتاژ بالا", "High Voltage", MusicGenre.CINEMATIC, 130.81, 120),
    MusicTrackMeta(11, "شکوه سرو", "Sarv Majesty", MusicGenre.CINEMATIC, 174.61, 96),
    // Piano / Acoustic (12..15)
    MusicTrackMeta(12, "پیانوی صبحگاهی", "Morning Keys", MusicGenre.ACOUSTIC, 261.63, 84),
    MusicTrackMeta(13, "باران روی پنل", "Acoustic Drops", MusicGenre.ACOUSTIC, 293.66, 88),
    MusicTrackMeta(14, "ملودی کاشی فیروزه‌ای", "Turquoise Tile", MusicGenre.ACOUSTIC, 329.63, 80),
    MusicTrackMeta(15, "تار و چوب گردو", "Walnut Strings", MusicGenre.ACOUSTIC, 246.94, 90),
    // Persian Traditional & Jazz (16..19)
    MusicTrackMeta(16, "چهارگاه یزد", "Yazd Chahargah", MusicGenre.PERSIAN_JAZZ, 261.63, 92),
    MusicTrackMeta(17, "شور کویر", "Desert Shur", MusicGenre.PERSIAN_JAZZ, 293.66, 88),
    MusicTrackMeta(18, "اصفهان جز", "Isfahan Jazz", MusicGenre.PERSIAN_JAZZ, 220.0, 98),
    MusicTrackMeta(19, "همایون مدرن", "Modern Homayoun", MusicGenre.PERSIAN_JAZZ, 246.94, 94),
  )

val BUILT_IN_SFX_PACKS: List<SfxPackMeta> =
  listOf(
    SfxPackMeta(0, "کاشی فیروزه‌ای", "Turquoise Glass", 880.0),
    SfxPackMeta(1, "چوب سلطنتی", "Royal Wood", 420.0),
    SfxPackMeta(2, "سایبر نئون", "Cyber Synth", 1120.0),
    SfxPackMeta(3, "صنعتی متالیک", "Industrial Steel", 560.0),
    SfxPackMeta(4, "آکوستیک نرم", "Soft Acoustic", 660.0),
    SfxPackMeta(5, "توربین نیروگاهی", "Turbine Ping", 740.0),
    SfxPackMeta(6, "آرکید کلاسیک", "Retro Arcade", 980.0),
    SfxPackMeta(7, "قطره کریستالی", "Crystal Drop", 1240.0),
  )

/**
 * Self-contained procedural PCM music & SFX synthesizer so all 20 tracks and 8 SFX packs
 * play offline with zero copyright issues or external audio asset bloat.
 */
object SoundMusicEngine {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

  private var musicJob: Job? = null
  private var sfxJob: Job? = null
  private var currentMusicIndex: Int = -1

  @Volatile
  private var musicVolume: Float = 0.45f

  @Volatile
  private var sfxVolume: Float = 0.70f

  fun updateVolumes(musicVol: Float, sfxVol: Float) {
    musicVolume = musicVol.coerceIn(0f, 1f)
    sfxVolume = sfxVol.coerceIn(0f, 1f)
  }

  fun syncMusicPlayback(enabled: Boolean, trackIndex: Int, volume: Float) {
    musicVolume = volume.coerceIn(0f, 1f)
    val safeIndex = trackIndex.coerceIn(0, BUILT_IN_MUSIC_TRACKS.lastIndex)
    if (!enabled) {
      stopMusic()
      return
    }
    if (musicJob?.isActive == true && currentMusicIndex == safeIndex) {
      return
    }
    startMusic(safeIndex)
  }

  fun startMusic(trackIndex: Int) {
    stopMusic()
    val meta = BUILT_IN_MUSIC_TRACKS[trackIndex.coerceIn(0, BUILT_IN_MUSIC_TRACKS.lastIndex)]
    currentMusicIndex = meta.index

    musicJob =
      scope.launch {
        val minBuf =
          AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
          ).coerceAtLeast(4096)

        val track =
          runCatching {
            AudioTrack.Builder()
              .setAudioAttributes(
                AudioAttributes.Builder()
                  .setUsage(AudioAttributes.USAGE_MEDIA)
                  .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                  .build(),
              )
              .setAudioFormat(
                AudioFormat.Builder()
                  .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                  .setSampleRate(SAMPLE_RATE)
                  .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                  .build(),
              )
              .setBufferSizeInBytes(minBuf)
              .setTransferMode(AudioTrack.MODE_STREAM)
              .build()
          }.getOrNull() ?: return@launch

        val scaleRatios = scaleForGenre(meta.genre)
        val beatSamples = ((60.0 / meta.tempoBpm) * SAMPLE_RATE).toInt().coerceAtLeast(4000)
        val buffer = ShortArray(beatSamples)

        try {
          track.play()
          var step = 0
          while (isActive) {
            val vol = musicVolume
            val rootNote = meta.baseHz * scaleRatios[step % scaleRatios.size]
            val harmNote = meta.baseHz * scaleRatios[(step + 2) % scaleRatios.size] * 0.5
            for (i in 0 until beatSamples) {
              val t = i.toDouble() / SAMPLE_RATE
              val env = exp(-3.5 * (i.toDouble() / beatSamples))
              val lead = sin(2.0 * PI * rootNote * t) * 0.55
              val pad = sin(2.0 * PI * harmNote * t) * 0.25
              val sampleVal =
                when (meta.genre) {
                  MusicGenre.CINEMATIC -> (lead + 0.35 * sin(2.0 * PI * (rootNote * 0.5) * t)) * env
                  MusicGenre.UPBEAT -> (lead + 0.20 * sin(2.0 * PI * (rootNote * 2.0) * t)) * env
                  MusicGenre.PERSIAN_JAZZ -> (lead * 0.7 + pad * 0.5) * env
                  else -> (lead + pad) * env
                }
              buffer[i] = (sampleVal * vol * 16_000.0).toInt().coerceIn(-32767, 32767).toShort()
            }
            if (!isActive) break
            track.write(buffer, 0, buffer.size)
            step++
          }
        } catch (e: Exception) {
          Log.w(TAG, "Music playback interrupted", e)
        } finally {
          runCatching {
            track.stop()
            track.release()
          }
        }
      }
  }

  fun stopMusic() {
    musicJob?.cancel()
    musicJob = null
    currentMusicIndex = -1
  }

  fun playSfx(event: SfxEventType, packIndex: Int, enabled: Boolean = true, volume: Float = sfxVolume) {
    if (!enabled) return
    val safeVol = volume.coerceIn(0f, 1f)
    if (safeVol <= 0.01f) return
    val pack = BUILT_IN_SFX_PACKS[packIndex.coerceIn(0, BUILT_IN_SFX_PACKS.lastIndex)]

    sfxJob?.cancel()
    sfxJob =
      scope.launch {
        val durationSec =
          when (event) {
            SfxEventType.CLICK -> 0.07
            SfxEventType.TICK -> 0.05
            SfxEventType.START -> 0.24
            SfxEventType.WIN -> 0.36
            SfxEventType.LOSS -> 0.28
          }
        val count = (SAMPLE_RATE * durationSec).toInt().coerceAtLeast(512)
        val pcm = ShortArray(count)
        val f0 = pack.baseFreqHz

        for (i in 0 until count) {
          val progress = i.toDouble() / count
          val t = i.toDouble() / SAMPLE_RATE
          val env = exp(-6.0 * progress)
          val freq =
            when (event) {
              SfxEventType.CLICK -> f0
              SfxEventType.TICK -> f0 * 1.25
              SfxEventType.START -> f0 * (0.85 + 0.45 * progress)
              SfxEventType.WIN ->
                when {
                  progress < 0.33 -> f0
                  progress < 0.66 -> f0 * 1.25
                  else -> f0 * 1.5
                }
              SfxEventType.LOSS -> f0 * (0.90 - 0.35 * progress)
            }
          val wave = sin(2.0 * PI * freq * t) + 0.3 * sin(2.0 * PI * freq * 2.0 * t)
          pcm[i] = (wave * env * safeVol * 20_000.0).toInt().coerceIn(-32767, 32767).toShort()
        }

        val bufSize = (pcm.size * 2).coerceAtLeast(2048)
        runCatching {
          val track =
            AudioTrack.Builder()
              .setAudioAttributes(
                AudioAttributes.Builder()
                  .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                  .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                  .build(),
              )
              .setAudioFormat(
                AudioFormat.Builder()
                  .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                  .setSampleRate(SAMPLE_RATE)
                  .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                  .build(),
              )
              .setBufferSizeInBytes(bufSize)
              .setTransferMode(AudioTrack.MODE_STATIC)
              .build()
          track.write(pcm, 0, pcm.size)
          track.play()
          kotlinx.coroutines.delay((durationSec * 1000).toLong() + 40L)
          track.stop()
          track.release()
        }
      }
  }

  private fun scaleForGenre(genre: MusicGenre): List<Double> =
    when (genre) {
      MusicGenre.CALM -> listOf(1.0, 1.125, 1.25, 1.5, 1.667, 1.5)
      MusicGenre.UPBEAT -> listOf(1.0, 1.25, 1.5, 1.75, 2.0, 1.5)
      MusicGenre.CINEMATIC -> listOf(1.0, 1.189, 1.335, 1.498, 1.335, 1.0)
      MusicGenre.ACOUSTIC -> listOf(1.0, 1.25, 1.5, 1.875, 1.5, 1.25)
      MusicGenre.PERSIAN_JAZZ -> listOf(1.0, 1.08, 1.333, 1.5, 1.62, 1.5, 1.333, 1.0)
    }
}
