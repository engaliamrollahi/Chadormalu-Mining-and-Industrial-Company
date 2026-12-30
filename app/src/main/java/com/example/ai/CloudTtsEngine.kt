package com.example.ai

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.AiPersona
import com.example.data.TtsEngineMode
import com.example.data.TtsLanguageMode
import com.example.data.TtsVoiceGender
import com.example.data.UserPreferencesState
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.generationConfig
import java.io.File
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private const val TAG = "CloudTtsEngine"
private const val TTS_MODEL = "gemini-3.1-flash-tts-preview"
private const val DEFAULT_PCM_SAMPLE_RATE = 24_000

data class AudioChunkPayload(
  val bytes: ByteArray,
  val mimeType: String,
)

/**
 * Dual Online + Offline TTS engine:
 * - Online: Firebase AI Logic (`gemini-3.1-flash-tts-preview`) with chunked prefetching,
 *   magic-byte format detection (WAV/OGG/MP3/FLAC vs raw PCM16), and automatic retry without
 *   `languageCode` when preview endpoints reject explicit locale hints.
 * - Offline: Reuses a single Android `TextToSpeech` instance initialized on the **Main thread**
 *   (fixes silent failure/timeout from binding TTS off-Looper), checks registered real DLC speech
 *   clips first, prefers offline device voices, and falls back to any matching installed voice.
 */
object CloudTtsEngine {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val mainHandler by lazy { Handler(Looper.getMainLooper()) }
  private var activeJob: Job? = null
  private var activeAudioTrack: AudioTrack? = null
  private var activeMediaPlayer: MediaPlayer? = null
  @Volatile private var activeLocalTts: TextToSpeech? = null
  private val stopRequested = AtomicBoolean(false)

  private val _isSpeaking = MutableStateFlow(false)
  val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

  private val _statusMessage = MutableStateFlow("")
  val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

  fun resolveVoiceName(persona: AiPersona, gender: TtsVoiceGender): String =
    when (gender) {
      TtsVoiceGender.FEMALE ->
        when (persona) {
          AiPersona.FORMAL -> "Vindemiatrix"
          AiPersona.CREATIVE -> "Aoede"
          AiPersona.EDUCATIONAL -> "Sulafat"
          AiPersona.FUNNY -> "Despina"
          AiPersona.LITTLE_GIRL -> "Aoede"
          AiPersona.LATI -> "Sulafat"
          AiPersona.GEN_Z -> "Despina"
        }
      TtsVoiceGender.MALE ->
        when (persona) {
          AiPersona.FORMAL -> "Charon"
          AiPersona.CREATIVE -> "Orus"
          AiPersona.EDUCATIONAL -> "Charon"
          AiPersona.FUNNY -> "Puck"
          AiPersona.LITTLE_GIRL -> "Puck"
          AiPersona.LATI -> "Fenrir"
          AiPersona.GEN_Z -> "Puck"
        }
    }

  fun detectLanguageCode(text: String, mode: TtsLanguageMode): String {
    if (mode != TtsLanguageMode.AUTO) return mode.bcp47
    val hasPersian = text.any { it in '\u0600'..'\u06FF' || it in '\uFB50'..'\uFDFF' || it in '\uFE70'..'\uFEFF' }
    return if (hasPersian) "fa-IR" else "en-US"
  }

  /**
   * Detects audio container format from file magic bytes before trusting MIME headers.
   * Returns `"wav"`, `"ogg"`, `"mp3"`, `"flac"`, or `"pcm"`.
   */
  fun detectAudioFormat(mimeType: String, bytes: ByteArray): String {
    if (bytes.size >= 12 &&
      bytes[0] == 'R'.code.toByte() &&
      bytes[1] == 'I'.code.toByte() &&
      bytes[2] == 'F'.code.toByte() &&
      bytes[3] == 'F'.code.toByte() &&
      bytes[8] == 'W'.code.toByte() &&
      bytes[9] == 'A'.code.toByte() &&
      bytes[10] == 'V'.code.toByte() &&
      bytes[11] == 'E'.code.toByte()
    ) {
      return "wav"
    }
    if (bytes.size >= 4 &&
      bytes[0] == 'O'.code.toByte() &&
      bytes[1] == 'g'.code.toByte() &&
      bytes[2] == 'g'.code.toByte() &&
      bytes[3] == 'S'.code.toByte()
    ) {
      return "ogg"
    }
    if (bytes.size >= 4 &&
      bytes[0] == 'f'.code.toByte() &&
      bytes[1] == 'L'.code.toByte() &&
      bytes[2] == 'a'.code.toByte() &&
      bytes[3] == 'C'.code.toByte()
    ) {
      return "flac"
    }
    if (bytes.size >= 3 &&
      ((bytes[0] == 'I'.code.toByte() && bytes[1] == 'D'.code.toByte() && bytes[2] == '3'.code.toByte()) ||
        ((bytes[0].toInt() and 0xFF) == 0xFF && (bytes[1].toInt() and 0xE0) == 0xE0))
    ) {
      return "mp3"
    }
    val mime = mimeType.lowercase(Locale.US)
    return when {
      mime.contains("wav") -> "wav"
      mime.contains("ogg") || mime.contains("opus") -> "ogg"
      mime.contains("mp3") || mime.contains("mpeg") -> "mp3"
      mime.contains("flac") -> "flac"
      else -> "pcm"
    }
  }

  /**
   * Splits arbitrarily long multi-line text into balanced chunks (~220 chars) so
   * chunk `i+1` is synthesized in parallel while chunk `i` is playing.
   */
  fun splitIntoChunks(rawText: String, pausePerLine: Boolean): List<String> {
    val normalized = rawText.replace("\r\n", "\n").trim()
    if (normalized.isEmpty()) return emptyList()

    val lines =
      if (pausePerLine) {
        normalized.lines().map { it.trim() }.filter { it.isNotEmpty() }
      } else {
        listOf(normalized.replace("\n", " "))
      }

    val result = mutableListOf<String>()
    for (line in lines) {
      if (line.length <= 240) {
        result.add(line)
      } else {
        val sentences = line.split(Regex("(?<=[.!?؟؛\\n])\\s+"))
        val bucket = StringBuilder()
        for (sentence in sentences) {
          val clean = sentence.trim()
          if (clean.isEmpty()) continue
          if (bucket.length + clean.length + 1 > 240 && bucket.isNotEmpty()) {
            result.add(bucket.toString().trim())
            bucket.clear()
          }
          if (clean.length > 260) {
            var start = 0
            while (start < clean.length) {
              val end = (start + 220).coerceAtMost(clean.length)
              result.add(clean.substring(start, end))
              start = end
            }
          } else {
            if (bucket.isNotEmpty()) bucket.append(' ')
            bucket.append(clean)
          }
        }
        if (bucket.isNotEmpty()) {
          result.add(bucket.toString().trim())
        }
      }
    }
    return result
  }

  private fun shutdownLocalTtsSafely(engine: TextToSpeech?) {
    if (engine == null) return
    val block = Runnable {
      runCatching { engine.stop() }
      runCatching { engine.shutdown() }
      if (activeLocalTts === engine) activeLocalTts = null
    }
    if (Looper.myLooper() == Looper.getMainLooper()) {
      block.run()
    } else {
      mainHandler.post(block)
    }
  }

  fun stop() {
    stopRequested.set(true)
    activeJob?.cancel()
    activeJob = null
    runCatching {
      activeAudioTrack?.pause()
      activeAudioTrack?.flush()
      activeAudioTrack?.release()
    }
    activeAudioTrack = null
    runCatching {
      activeMediaPlayer?.stop()
      activeMediaPlayer?.release()
    }
    activeMediaPlayer = null
    shutdownLocalTtsSafely(activeLocalTts)
    _isSpeaking.value = false
    _statusMessage.value = ""
  }

  fun speak(
    context: Context,
    text: String,
    prefs: UserPreferencesState,
  ) {
    val clean = text.trim()
    if (clean.isEmpty()) return

    stop()
    stopRequested.set(false)

    val appCtx = context.applicationContext
    val chunks = splitIntoChunks(clean, prefs.ttsPausePerLine)
    if (chunks.isEmpty()) return

    activeJob =
      scope.launch {
        _isSpeaking.value = true
        val bcp47 = detectLanguageCode(clean, prefs.ttsLanguageMode)
        val voiceName = resolveVoiceName(prefs.aiPersona, prefs.ttsVoiceGender)
        var keepWarningVisible = false

        try {
          if (prefs.ttsEngineMode == TtsEngineMode.OFFLINE) {
            keepWarningVisible =
              !speakOfflineSession(
                context = appCtx,
                chunks = chunks,
                bcp47 = bcp47,
                speed = prefs.ttsSpeed,
                gender = prefs.ttsVoiceGender,
                pausePerLine = prefs.ttsPausePerLine,
                statusPrefix = "آفلاین",
              )
            return@launch
          }

          // ONLINE mode with chunk prefetch + automatic offline fallback
          _statusMessage.value = "آنلاین • آماده‌سازی صدای $voiceName ($bcp47)..."
          var lastCloudError = ""
          var nextDeferred: Deferred<Pair<AudioChunkPayload?, String>>? =
            async { synthesizeChunk(chunks[0], bcp47, voiceName, prefs.aiPersona) }

          var offlineEngine: TextToSpeech? = null
          try {
            for (i in chunks.indices) {
              if (!isActive || stopRequested.get()) break

              val (currentPayload, err) = nextDeferred?.await() ?: (null to "")
              if (err.isNotBlank()) lastCloudError = err

              nextDeferred =
                if (i + 1 < chunks.size) {
                  async { synthesizeChunk(chunks[i + 1], bcp47, voiceName, prefs.aiPersona) }
                } else {
                  null
                }

              if (!isActive || stopRequested.get()) break

              if (currentPayload != null && currentPayload.bytes.isNotEmpty()) {
                _statusMessage.value = "آنلاین • پخش بخش ${i + 1} از ${chunks.size} ($voiceName)"
                playAudioBytes(appCtx, currentPayload, prefs.ttsSpeed)
                if (prefs.ttsPausePerLine && i + 1 < chunks.size && !stopRequested.get()) {
                  delay(180L)
                }
              } else {
                // Fallback to real Android TTS on Main thread
                val hint = if (lastCloudError.isNotBlank()) " ($lastCloudError)" else ""
                _statusMessage.value = "آفلاین خودکار • بخش ${i + 1} از ${chunks.size}$hint"
                if (offlineEngine == null) {
                  offlineEngine = initLocalTtsOnMain(appCtx)
                }
                val ok =
                  if (offlineEngine != null) {
                    speakChunkWithEngine(
                      engine = offlineEngine,
                      text = chunks[i],
                      bcp47 = bcp47,
                      speed = prefs.ttsSpeed,
                      gender = prefs.ttsVoiceGender,
                      allowNetworkVoice = true,
                    )
                  } else {
                    false
                  }
                if (!ok && i == 0 && !stopRequested.get()) {
                  keepWarningVisible = true
                  _statusMessage.value =
                    if (bcp47.startsWith("fa", ignoreCase = true)) {
                      "خطای گوینده آنلاین${hint} و نبود صدای فارسی روی گوشی — اینترنت را بررسی کنید یا صدای فارسی را در تنظیمات TTS گوشی نصب نمایید."
                    } else {
                      "خطای گوینده آنلاین${hint} و عدم دسترسی به TTS آفلاین گوشی."
                    }
                  delay(3200L)
                  break
                }
                if (prefs.ttsPausePerLine && i + 1 < chunks.size && !stopRequested.get()) {
                  delay(180L)
                }
              }
            }
          } finally {
            shutdownLocalTtsSafely(offlineEngine)
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.e(TAG, "TTS playback error", e)
          keepWarningVisible = true
          _statusMessage.value = "خطا در پخش صوت: ${e.localizedMessage ?: "نامشخص"}"
        } finally {
          if (!stopRequested.get()) {
            _isSpeaking.value = false
            if (!keepWarningVisible) {
              _statusMessage.value = ""
            }
          }
        }
      }
  }

  private suspend fun speakOfflineSession(
    context: Context,
    chunks: List<String>,
    bcp47: String,
    speed: Float,
    gender: TtsVoiceGender,
    pausePerLine: Boolean,
    statusPrefix: String,
  ): Boolean {
    _statusMessage.value = "$statusPrefix • آماده‌سازی موتور گوینده گوشی ($bcp47)..."
    var tts: TextToSpeech? = null
    var anySpoke = false
    try {
      for (i in chunks.indices) {
        if (stopRequested.get()) break

        // Only play genuine registered phrase speech clips (never cue_ready.wav)
        val localClip = VoicePackDlcManager.findLocalPhraseAudio(context, bcp47, chunks[i])
        if (localClip != null) {
          _statusMessage.value = "بسته صوتی DLC ($bcp47) • پخش بخش ${i + 1} از ${chunks.size}"
          val bytes = runCatching { localClip.readBytes() }.getOrNull()
          if (bytes != null && bytes.isNotEmpty()) {
            playViaMediaPlayer(context, bytes, localClip.extension.ifBlank { "wav" }, speed)
            anySpoke = true
            if (pausePerLine && i + 1 < chunks.size && !stopRequested.get()) delay(200L)
            continue
          }
        }

        if (tts == null) {
          tts = initLocalTtsOnMain(context)
        }
        val engine = tts
        if (engine == null) {
          _statusMessage.value = "موتور TTS سیستم روی این گوشی آماده نشد — سرویس Google Speech Services را بررسی کنید."
          delay(2500L)
          return false
        }

        _statusMessage.value = "$statusPrefix • پخش بخش ${i + 1} از ${chunks.size} ($bcp47)"
        val ok =
          speakChunkWithEngine(
            engine = engine,
            text = chunks[i],
            bcp47 = bcp47,
            speed = speed,
            gender = gender,
            allowNetworkVoice = false,
          )
        if (ok) {
          anySpoke = true
        } else if (i == 0 && !stopRequested.get()) {
          _statusMessage.value =
            if (bcp47.startsWith("fa", ignoreCase = true)) {
              "صدای فارسی روی موتور TTS این گوشی نصب نیست — از تنظیمات گوشی (Speech/TTS) زبان فارسی را دانلود کنید یا حالت «آنلاین (جمنای ابری)» را فعال نمایید."
            } else {
              "صدای آفلاین ($bcp47) روی این گوشی نصب نیست — از تنظیمات TTS گوشی دانلود کنید."
            }
          delay(3200L)
          return false
        }

        if (pausePerLine && i + 1 < chunks.size && !stopRequested.get()) {
          delay(200L)
        }
      }
      return anySpoke
    } finally {
      shutdownLocalTtsSafely(tts)
    }
  }

  private suspend fun initLocalTtsOnMain(context: Context): TextToSpeech? =
    withTimeoutOrNull(12_000L) {
      withContext(Dispatchers.Main) {
        suspendCancellableCoroutine<TextToSpeech?> { cont ->
          var ref: TextToSpeech? = null
          val resumed = AtomicBoolean(false)
          try {
            ref =
              TextToSpeech(context) { status ->
                val engine = ref
                if (resumed.compareAndSet(false, true)) {
                  if (status == TextToSpeech.SUCCESS && engine != null && !stopRequested.get()) {
                    activeLocalTts = engine
                    if (cont.isActive) cont.resume(engine)
                  } else {
                    Log.w(TAG, "Local TextToSpeech init failed: status=$status")
                    runCatching { engine?.shutdown() }
                    if (cont.isActive) cont.resume(null)
                  }
                }
              }
          } catch (e: Exception) {
            Log.e(TAG, "Local TextToSpeech constructor threw", e)
            if (resumed.compareAndSet(false, true) && cont.isActive) {
              cont.resume(null)
            }
          }

          cont.invokeOnCancellation {
            shutdownLocalTtsSafely(ref)
          }
        }
      }
    }

  private suspend fun speakChunkWithEngine(
    engine: TextToSpeech,
    text: String,
    bcp47: String,
    speed: Float,
    gender: TtsVoiceGender,
    allowNetworkVoice: Boolean,
  ): Boolean =
    withTimeoutOrNull(30_000L) {
      withContext(Dispatchers.Main) {
        if (stopRequested.get()) return@withContext false

        val configured = configureLocaleAndVoice(engine, bcp47, gender, allowNetworkVoice)
        if (!configured) return@withContext false

        runCatching {
          engine.setSpeechRate(speed.coerceIn(0.6f, 1.75f))
          engine.setPitch(if (gender == TtsVoiceGender.FEMALE) 1.06f else 0.92f)
        }

        suspendCancellableCoroutine<Boolean> { cont ->
          val utteranceId = "chad_tts_${System.nanoTime()}"
          val done = AtomicBoolean(false)
          engine.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
              override fun onStart(id: String?) {}
              override fun onDone(id: String?) {
                if (id == utteranceId && done.compareAndSet(false, true) && cont.isActive) {
                  cont.resume(true)
                }
              }
              @Deprecated("Deprecated in Java")
              override fun onError(id: String?) {
                if (id == utteranceId && done.compareAndSet(false, true) && cont.isActive) {
                  cont.resume(false)
                }
              }
              override fun onError(id: String?, errorCode: Int) {
                Log.w(TAG, "Offline TTS utterance error code=$errorCode")
                if (id == utteranceId && done.compareAndSet(false, true) && cont.isActive) {
                  cont.resume(false)
                }
              }
            },
          )

          val speakStatus = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
          if (speakStatus == TextToSpeech.ERROR) {
            Log.w(TAG, "TextToSpeech.speak returned ERROR")
            if (done.compareAndSet(false, true) && cont.isActive) {
              cont.resume(false)
            }
          }

          cont.invokeOnCancellation {
            runCatching { engine.stop() }
          }
        }
      }
    } == true

  private fun configureLocaleAndVoice(
    engine: TextToSpeech,
    bcp47: String,
    gender: TtsVoiceGender,
    allowNetworkVoice: Boolean,
  ): Boolean {
    val requestedLocale = Locale.forLanguageTag(bcp47)
    val altLocales =
      buildList {
        add(requestedLocale)
        if (bcp47.startsWith("fa", ignoreCase = true)) {
          add(Locale("fa", "IR"))
          add(Locale("fa"))
        } else {
          add(Locale(requestedLocale.language))
        }
      }.distinct()

    val targetLangCode = requestedLocale.language.lowercase(Locale.US)
    val voices = runCatching { engine.voices.orEmpty() }.getOrDefault(emptySet())
    val matchingOffline =
      voices.filter { v ->
        !v.isNetworkConnectionRequired && v.locale.language.lowercase(Locale.US) == targetLangCode
      }
    val matchingAny =
      if (allowNetworkVoice) {
        voices.filter { v -> v.locale.language.lowercase(Locale.US) == targetLangCode }
      } else {
        emptyList()
      }

    val pool = matchingOffline.ifEmpty { matchingAny }
    val genderHint =
      if (gender == TtsVoiceGender.FEMALE) listOf("female", "fem", "woman", "f-")
      else listOf("male", "man", "m-")

    val chosenVoice =
      if (pool.isNotEmpty()) {
        pool.firstOrNull { v ->
          val lower = v.name.lowercase(Locale.US)
          genderHint.any { hint -> lower.contains(hint) }
        } ?: pool.first()
      } else {
        null
      }

    if (chosenVoice != null) {
      val setRes = runCatching { engine.setVoice(chosenVoice) }.getOrDefault(TextToSpeech.ERROR)
      if (setRes != TextToSpeech.ERROR) return true
    }

    for (loc in altLocales) {
      val avail = runCatching { engine.isLanguageAvailable(loc) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
      if (avail >= TextToSpeech.LANG_AVAILABLE) {
        val setRes = runCatching { engine.setLanguage(loc) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
        if (setRes >= TextToSpeech.LANG_AVAILABLE) return true
      }
    }

    return false
  }

  @OptIn(PublicPreviewAPI::class)
  private suspend fun synthesizeChunk(
    chunkText: String,
    languageCode: String,
    voiceName: String,
    persona: AiPersona,
  ): Pair<AudioChunkPayload?, String> =
    withTimeoutOrNull(22_000L) {
      // Attempt 1: with explicit languageCode
      val firstAttempt = invokeGeminiTts(chunkText, voiceName, languageCode, persona)
      if (firstAttempt.first != null) return@withTimeoutOrNull firstAttempt

      // Attempt 2: retry without languageCode in case preview endpoint rejects explicit locale
      Log.w(TAG, "Cloud TTS attempt 1 failed (${firstAttempt.second}), retrying without languageCode")
      invokeGeminiTts(chunkText, voiceName, null, persona)
    } ?: (null to "زمان انتظار تمام شد")

  @OptIn(PublicPreviewAPI::class)
  private suspend fun invokeGeminiTts(
    chunkText: String,
    voiceName: String,
    languageCode: String?,
    persona: AiPersona,
  ): Pair<AudioChunkPayload?, String> =
    try {
      val speechCfg =
        if (languageCode.isNullOrBlank()) {
          SpeechConfig(voice = Voice(voiceName))
        } else {
          SpeechConfig(voice = Voice(voiceName), languageCode = languageCode)
        }
      val model =
        Firebase.ai.generativeModel(
          modelName = TTS_MODEL,
          generationConfig =
            generationConfig {
              responseModalities = listOf(ResponseModality.AUDIO)
              speechConfig = speechCfg
            },
        )
      val langHint =
        if (languageCode?.startsWith("fa", ignoreCase = true) == true) "به زبان فارسی معیار"
        else "exactly as written"
      val prompt =
        "متن زیر را دقیقاً بدون افزودن یا حذف کلمه ($langHint) با لحن ${persona.titleFa} بخوان:\n$chunkText"
      val response = model.generateContent(prompt)
      val audioPart =
        response.candidates
          .firstOrNull()
          ?.content
          ?.parts
          ?.filterIsInstance<InlineDataPart>()
          ?.firstOrNull { it.mimeType.startsWith("audio/") }

      if (audioPart != null && audioPart.inlineData.isNotEmpty()) {
        AudioChunkPayload(audioPart.inlineData, audioPart.mimeType) to ""
      } else {
        null to "پاسخ صوتی خالی از سرور"
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "Cloud TTS synthesis failed (lang=$languageCode, voice=$voiceName)", e)
      val rawMsg = e.localizedMessage.orEmpty()
      val friendly =
        when {
          rawMsg.contains("App Check", ignoreCase = true) || rawMsg.contains("403") -> "خطای مجوز App Check"
          rawMsg.contains("429") || rawMsg.contains("quota", ignoreCase = true) -> "محدودیت سهمیه سرور"
          rawMsg.contains("400") -> "خطای پارامتر صدا"
          rawMsg.contains("Unable to resolve host", ignoreCase = true) || rawMsg.contains("timeout", ignoreCase = true) -> "عدم دسترسی به اینترنت"
          else -> "عدم پاسخ سرور صوتی"
        }
      null to friendly
    }

  private suspend fun playAudioBytes(
    context: Context,
    payload: AudioChunkPayload,
    speed: Float,
  ) =
    withContext(Dispatchers.IO) {
      val fmt = detectAudioFormat(payload.mimeType, payload.bytes)
      if (fmt == "pcm") {
        val sampleRate = extractSampleRateFromMime(payload.mimeType) ?: DEFAULT_PCM_SAMPLE_RATE
        playPcm16Mono(payload.bytes, sampleRate, speed)
      } else {
        playViaMediaPlayer(context, payload.bytes, fmt, speed)
      }
    }

  private fun extractSampleRateFromMime(mime: String): Int? {
    val match = Regex("rate=(\\d+)").find(mime) ?: return null
    return match.groupValues.getOrNull(1)?.toIntOrNull()
  }

  private fun playPcm16Mono(pcmBytes: ByteArray, sampleRate: Int, speed: Float) {
    if (pcmBytes.isEmpty() || stopRequested.get()) return
    val clampedSpeed = speed.coerceIn(0.6f, 1.75f)
    val effectiveRate = (sampleRate * clampedSpeed).toInt().coerceIn(8_000, 48_000)
    val minBuffer =
      AudioTrack.getMinBufferSize(
        effectiveRate,
        AudioFormat.CHANNEL_OUT_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
      ).coerceAtLeast(8192)

    val track =
      AudioTrack.Builder()
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build(),
        )
        .setAudioFormat(
          AudioFormat.Builder()
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(effectiveRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build(),
        )
        .setBufferSizeInBytes(minBuffer)
        .setTransferMode(AudioTrack.MODE_STREAM)
        .build()

    activeAudioTrack = track
    try {
      track.play()
      var offset = 0
      val chunkSize = 4096
      while (offset < pcmBytes.size && !stopRequested.get()) {
        val len = (pcmBytes.size - offset).coerceAtMost(chunkSize)
        val written = track.write(pcmBytes, offset, len)
        if (written <= 0) break
        offset += written
      }
      if (!stopRequested.get()) {
        // Wait for remaining buffered PCM frames to drain before releasing AudioTrack
        val totalFrames = (pcmBytes.size / 2).toLong()
        val maxWaitMs = ((totalFrames * 1000L) / effectiveRate).coerceIn(150L, 4_000L) + 180L
        val deadline = System.currentTimeMillis() + maxWaitMs
        while (!stopRequested.get() && System.currentTimeMillis() < deadline) {
          val head = runCatching { track.playbackHeadPosition.toLong() }.getOrDefault(totalFrames)
          if (head >= totalFrames - 64L) break
          Thread.sleep(25L)
        }
        runCatching { track.stop() }
      }
    } finally {
      runCatching { track.release() }
      if (activeAudioTrack === track) activeAudioTrack = null
    }
  }

  private suspend fun playViaMediaPlayer(
    context: Context,
    audioBytes: ByteArray,
    extension: String,
    speed: Float,
  ) {
    val tempFile = File.createTempFile("cloud_tts_", ".$extension", context.cacheDir)
    tempFile.writeBytes(audioBytes)
    try {
      suspendCancellableCoroutine { cont ->
        val mp = MediaPlayer()
        activeMediaPlayer = mp
        mp.setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build(),
        )
        mp.setDataSource(tempFile.absolutePath)
        mp.setOnPreparedListener { player ->
          runCatching {
            val params = player.playbackParams
            params.speed = speed.coerceIn(0.6f, 1.75f)
            player.playbackParams = params
          }
          player.start()
        }
        mp.setOnCompletionListener {
          if (cont.isActive) cont.resume(Unit)
        }
        mp.setOnErrorListener { _, _, _ ->
          if (cont.isActive) cont.resume(Unit)
          true
        }
        cont.invokeOnCancellation {
          runCatching { mp.stop() }
          runCatching { mp.release() }
        }
        mp.prepareAsync()
      }
    } finally {
      runCatching { activeMediaPlayer?.release() }
      activeMediaPlayer = null
      runCatching { tempFile.delete() }
    }
  }
}
