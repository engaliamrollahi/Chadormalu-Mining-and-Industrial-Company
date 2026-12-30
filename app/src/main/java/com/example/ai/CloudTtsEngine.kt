package com.example.ai

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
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
import kotlin.coroutines.resume

private const val TAG = "CloudTtsEngine"
private const val TTS_MODEL = "gemini-3.1-flash-tts-preview"
private const val DEFAULT_PCM_SAMPLE_RATE = 24_000

data class AudioChunkPayload(
  val bytes: ByteArray,
  val mimeType: String,
)

/**
 * Built-in Cloud AI TTS engine powered by Firebase AI Logic (`gemini-3.1-flash-tts-preview`).
 * Supports chunked parallel pre-fetching so long multi-line texts read 100% seamlessly
 * without needing any local Persian TTS pack on the user's device.
 */
object CloudTtsEngine {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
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
            // Hard wrap ultra-long clause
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
    runCatching {
      activeLocalTts?.stop()
      activeLocalTts?.shutdown()
    }
    activeLocalTts = null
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

        try {
          if (prefs.ttsEngineMode == TtsEngineMode.OFFLINE) {
            _statusMessage.value = "آفلاین • آماده‌سازی موتور گوینده گوشی ($bcp47)..."
            for (i in chunks.indices) {
              if (!isActive || stopRequested.get()) break
              val localClip = VoicePackDlcManager.findLocalPhraseAudio(appCtx, bcp47, chunks[i])
              val playedFromDlc =
                if (localClip != null) {
                  _statusMessage.value = "بسته صوتی DLC ($bcp47) • پخش بخش ${i + 1} از ${chunks.size}"
                  val bytes = runCatching { localClip.readBytes() }.getOrNull()
                  if (bytes != null && bytes.isNotEmpty()) {
                    playViaMediaPlayer(appCtx, bytes, localClip.extension.ifBlank { "wav" }, prefs.ttsSpeed)
                    true
                  } else false
                } else false
              if (playedFromDlc) {
                if (prefs.ttsPausePerLine && i + 1 < chunks.size && !stopRequested.get()) {
                  delay(200L)
                }
                continue
              }
              val ok =
                speakOfflineChunk(
                  context = appCtx,
                  text = chunks[i],
                  bcp47 = bcp47,
                  speed = prefs.ttsSpeed,
                  gender = prefs.ttsVoiceGender,
                  statusPrefix = "آفلاین • بخش ${i + 1} از ${chunks.size}",
                )
              if (!ok && i == 0 && !stopRequested.get()) {
                _statusMessage.value =
                  if (bcp47.startsWith("fa", ignoreCase = true)) {
                    "بسته صدای فارسی آفلاین روی این گوشی نصب نیست — از «مدیریت بسته‌های صوتی DLC» یا صدای سیستم گوشی نصب کنید."
                  } else {
                    "موتور TTS آفلاین در این دستگاه در دسترس نیست."
                  }
                delay(2800L)
                break
              }
              if (prefs.ttsPausePerLine && i + 1 < chunks.size && !stopRequested.get()) {
                delay(200L)
              }
            }
            return@launch
          }

          _statusMessage.value = "آنلاین • آماده‌سازی صدای $voiceName ($bcp47)..."
          // Prefetch pipeline: synthesize chunk i+1 concurrently while playing chunk i
          var nextDeferred: Deferred<AudioChunkPayload?>? =
            async { synthesizeChunk(chunks[0], bcp47, voiceName, prefs.aiPersona) }

          for (i in chunks.indices) {
            if (!isActive || stopRequested.get()) break

            val currentPayload = nextDeferred?.await()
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
              if (prefs.ttsPausePerLine && i + 1 < chunks.size) {
                delay(180L)
              }
            } else {
              // Seamless automatic offline fallback when internet/VPN is unavailable
              _statusMessage.value = "آفلاین خودکار • بخش ${i + 1} از ${chunks.size}"
              speakOfflineChunk(
                context = appCtx,
                text = chunks[i],
                bcp47 = bcp47,
                speed = prefs.ttsSpeed,
                gender = prefs.ttsVoiceGender,
                statusPrefix = "آفلاین خودکار • بخش ${i + 1} از ${chunks.size}",
              )
            }
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.w(TAG, "TTS playback error", e)
        } finally {
          if (!stopRequested.get()) {
            _isSpeaking.value = false
            // Keep warning visible briefly only if offline pack missing
            if (!_statusMessage.value.contains("نصب نیست") && !_statusMessage.value.contains("در دسترس نیست")) {
              _statusMessage.value = ""
            }
          }
        }
      }
  }

  @OptIn(PublicPreviewAPI::class)
  private suspend fun synthesizeChunk(
    chunkText: String,
    languageCode: String,
    voiceName: String,
    persona: AiPersona,
  ): AudioChunkPayload? =
    withTimeoutOrNull(18_000L) {
      runCatching {
        val model =
          Firebase.ai.generativeModel(
            modelName = TTS_MODEL,
            generationConfig =
              generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig =
                  SpeechConfig(
                    voice = Voice(voiceName),
                    languageCode = languageCode,
                  )
              },
          )
        val prompt =
          "لطفاً دقیقاً متن زیر را بدون افزودن کلمه اضافی با لحن ${persona.titleFa} بخوان:\n$chunkText"
        val response = model.generateContent(prompt)
        val audioPart =
          response.candidates
            .firstOrNull()
            ?.content
            ?.parts
            ?.filterIsInstance<InlineDataPart>()
            ?.firstOrNull { it.mimeType.startsWith("audio/") }

        if (audioPart != null && audioPart.inlineData.isNotEmpty()) {
          AudioChunkPayload(audioPart.inlineData, audioPart.mimeType)
        } else {
          null
        }
      }.onFailure {
        Log.w(TAG, "Cloud TTS synthesis failed for chunk", it)
      }.getOrNull()
    }

  private suspend fun playAudioBytes(
    context: Context,
    payload: AudioChunkPayload,
    speed: Float,
  ) =
    withContext(Dispatchers.IO) {
      val mime = payload.mimeType.lowercase()
      if (mime.contains("pcm") || mime.contains("l16") || mime == "audio/raw") {
        val sampleRate = extractSampleRateFromMime(mime) ?: DEFAULT_PCM_SAMPLE_RATE
        playPcm16Mono(payload.bytes, sampleRate, speed)
      } else {
        val ext =
          when {
            mime.contains("wav") -> "wav"
            mime.contains("ogg") -> "ogg"
            mime.contains("mp3") || mime.contains("mpeg") -> "mp3"
            else -> "wav"
          }
        playViaMediaPlayer(context, payload.bytes, ext, speed)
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
      ).coerceAtLeast(4096)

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
        track.stop()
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

  private suspend fun speakOfflineChunk(
    context: Context,
    text: String,
    bcp47: String,
    speed: Float,
    gender: TtsVoiceGender,
    statusPrefix: String,
  ): Boolean {
    val result =
      withTimeoutOrNull(22_000L) {
        suspendCancellableCoroutine<Boolean> { cont ->
          var ttsRef: TextToSpeech? = null
          ttsRef =
            TextToSpeech(context) { status ->
              val engine = ttsRef
              if (status != TextToSpeech.SUCCESS || engine == null || stopRequested.get()) {
                runCatching { engine?.shutdown() }
                if (activeLocalTts === engine) activeLocalTts = null
                if (cont.isActive) cont.resume(false)
                return@TextToSpeech
              }

              activeLocalTts = engine
              val requestedLocale = Locale.forLanguageTag(bcp47)
              val availability = engine.isLanguageAvailable(requestedLocale)
              val resolvedLocale =
                when {
                  availability >= TextToSpeech.LANG_AVAILABLE -> requestedLocale
                  bcp47.startsWith("fa", ignoreCase = true) &&
                    engine.isLanguageAvailable(Locale("fa")) >= TextToSpeech.LANG_AVAILABLE -> Locale("fa")
                  else -> null
                }

              // Prefer strictly offline voice matching language and gender hint
              val candidateVoices =
                runCatching { engine.voices.orEmpty() }.getOrDefault(emptySet()).filter { voice ->
                  !voice.isNetworkConnectionRequired &&
                    (
                      resolvedLocale != null &&
                        voice.locale.language.equals(resolvedLocale.language, ignoreCase = true)
                    )
                }

              val chosenVoice =
                if (candidateVoices.isNotEmpty()) {
                  val genderHint =
                    if (gender == TtsVoiceGender.FEMALE) listOf("female", "fem", "woman", "f")
                    else listOf("male", "man", "m")
                  candidateVoices.firstOrNull { v ->
                    val nameLower = v.name.lowercase(Locale.US)
                    genderHint.any { hint -> nameLower.contains(hint) }
                  } ?: candidateVoices.first()
                } else {
                  null
                }

              if (resolvedLocale == null && chosenVoice == null) {
                // Attempt Persian anyway only if no network voice is forced; report clearly if unsupported
                val faFallback = engine.setLanguage(requestedLocale)
                if (faFallback == TextToSpeech.LANG_MISSING_DATA || faFallback == TextToSpeech.LANG_NOT_SUPPORTED) {
                  runCatching { engine.shutdown() }
                  if (activeLocalTts === engine) activeLocalTts = null
                  if (cont.isActive) cont.resume(false)
                  return@TextToSpeech
                }
              } else {
                runCatching {
                  if (chosenVoice != null) engine.voice = chosenVoice
                  else if (resolvedLocale != null) engine.language = resolvedLocale
                }
              }

              engine.setSpeechRate(speed.coerceIn(0.6f, 1.75f))
              engine.setPitch(if (gender == TtsVoiceGender.FEMALE) 1.08f else 0.90f)
              _statusMessage.value = statusPrefix

              engine.setOnUtteranceProgressListener(
                object : android.speech.tts.UtteranceProgressListener() {
                  override fun onStart(utteranceId: String?) {}
                  override fun onDone(utteranceId: String?) {
                    runCatching { engine.shutdown() }
                    if (activeLocalTts === engine) activeLocalTts = null
                    if (cont.isActive) cont.resume(true)
                  }
                  @Deprecated("Deprecated in Java")
                  override fun onError(utteranceId: String?) {
                    runCatching { engine.shutdown() }
                    if (activeLocalTts === engine) activeLocalTts = null
                    if (cont.isActive) cont.resume(false)
                  }
                },
              )

              val speakStatus =
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chad_offline_${System.nanoTime()}")
              if (speakStatus == TextToSpeech.ERROR) {
                runCatching { engine.shutdown() }
                if (activeLocalTts === engine) activeLocalTts = null
                if (cont.isActive) cont.resume(false)
              }
            }

          cont.invokeOnCancellation {
            runCatching { ttsRef?.stop() }
            runCatching { ttsRef?.shutdown() }
            if (activeLocalTts === ttsRef) activeLocalTts = null
          }
        }
      }
    return result == true
  }
}
