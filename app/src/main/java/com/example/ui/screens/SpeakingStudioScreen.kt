package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.StudyLevel
import com.example.ui.components.AudioWaveformVisualizer
import com.example.ui.components.GlassGoldCard
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.LevelSelectorChip
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldWash
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JadeContainer
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MutedGray
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SoftGold

data class SpeakingDrillPhrase(
    val level: StudyLevel,
    val japanese: String,
    val reading: String,
    val romaji: String,
    val meaningId: String,
    val contextLabel: String
)

private val speakingDrills = listOf(
    SpeakingDrillPhrase(StudyLevel.N5, "おはようございます", "おはようございます", "Ohayou gozaimasu", "Selamat pagi (sopan)", "Salam Harian"),
    SpeakingDrillPhrase(StudyLevel.N5, "ありがとうございます", "ありがとうございます", "Arigatou gozaimasu", "Terima kasih banyak", "Salam Harian"),
    SpeakingDrillPhrase(StudyLevel.N5, "すみません、もういちどおねがいします", "すみません、もういちどおねがいします", "Sumimasen, mou ichido onegaishimasu", "Permisi, tolong ulangi sekali lagi", "Bertanya"),
    SpeakingDrillPhrase(StudyLevel.N4, "てつだってくれますか", "てつだってくれますか", "Tetsudatte kuremasu ka", "Maukah kamu membantu saya?", "Percakapan"),
    SpeakingDrillPhrase(StudyLevel.JFT, "お疲れ様です", "おつかれさまです", "Otsukaresama desu", "Terima kasih atas kerja kerasnya", "Kerja Jepang"),
    SpeakingDrillPhrase(StudyLevel.JFT, "かしこまりました", "かしこまりました", "Kashikomarimashita", "Baik, saya mengerti (sangat sopan)", "Layanan & Hotel"),
    SpeakingDrillPhrase(StudyLevel.N3, "ごかくにんをおねがいいたします", "ごかくにんをおねがいいたします", "Gokakunin o onegai itashimasu", "Mohon bantuannya untuk konfirmasi", "Bisnis / Atasan"),
    SpeakingDrillPhrase(StudyLevel.N2, "しりょうをきょうゆうさせていただきます", "しりょうをきょうゆうさせていただきます", "Shiryou o kyouyuu sasete itadakimasu", "Izinkan saya membagikan dokumennya", "Rapat Formal")
)

@Composable
fun SpeakingStudioScreen(
    onSpeakJapanese: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var selectedIdx by remember { mutableIntStateOf(0) }
    var isRecording by remember { mutableStateOf(false) }
    var recognizedText by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var similarityScore by remember { mutableStateOf<Int?>(null) }

    val phrase = speakingDrills[selectedIdx]
    val speechAvailable = remember(context) { SpeechRecognizer.isRecognitionAvailable(context) }

    val recognizer = remember(context) {
        if (speechAvailable) SpeechRecognizer.createSpeechRecognizer(context) else null
    }

    DisposableEffect(recognizer) {
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isRecording = true
                statusMessage = "Mendengarkan bahasa Jepang (ja-JP)…"
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                isRecording = false
            }
            override fun onError(error: Int) {
                isRecording = false
                statusMessage = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "Suara belum terdengar jelas. Coba ucapkan lebih dekat ke mikrofon."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Waktu mendengarkan habis. Ketuk mikrofon untuk mengulang."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Izin mikrofon belum diberikan."
                    else -> "Pengenalan suara mengalami kendala (kode $error)."
                }
            }
            override fun onResults(results: Bundle?) {
                isRecording = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                val best = matches.firstOrNull().orEmpty()
                recognizedText = best
                if (best.isNotBlank()) {
                    val score = computePhraseSimilarity(phrase.japanese, phrase.reading, best)
                    similarityScore = score
                    statusMessage = when {
                        score >= 80 -> "Pelafalan sangat baik! Terbaca sangat dekat dengan target."
                        score >= 50 -> "Cukup dekat! Dengarkan audio contoh lalu ulangi bagian yang kurang jelas."
                        else -> "Coba dengarkan audio contoh perlahan dan ulangi lagi."
                    }
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose { recognizer?.destroy() }
    }

    val startListening = {
        recognizedText = null
        similarityScore = null
        if (recognizer == null) {
            statusMessage = "Perangkat ini belum menyediakan layanan SpeechRecognizer ja-JP."
        } else {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ja-JP")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ja-JP")
                putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, "ja-JP")
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            recognizer.startListening(intent)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startListening()
        else statusMessage = "Izin mikrofon diperlukan untuk latihan pengucapan Speaking."
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Speaking Studio",
            subtitle = "Latihan pengucapan dengan SpeechRecognizer ja-JP",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(speakingDrills) { idx, item ->
                        LevelSelectorChip(
                            label = "${item.level.code} • ${item.contextLabel}",
                            selected = idx == selectedIdx,
                            onClick = {
                                selectedIdx = idx
                                recognizedText = null
                                similarityScore = null
                                statusMessage = null
                            },
                            minHeight = 36.dp
                        )
                    }
                }
            }

            item {
                GlassGoldCard(highlightBorder = true) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        GoldPillBadge(text = "${phrase.level.title} • ${phrase.contextLabel}")
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Ucapkan kalimat berikut dengan benar!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = phrase.japanese,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftGold,
                            textAlign = TextAlign.Center,
                            lineHeight = 40.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${phrase.reading}  •  ${phrase.romaji}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneGold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = phrase.meaningId,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OffWhite,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        IconButton(onClick = { onSpeakJapanese(phrase.japanese) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Dengarkan contoh",
                                tint = ChampagneGold,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            // Glowing golden mic + animated waveform
            item {
                GlassGoldCard {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AudioWaveformVisualizer(isActive = isRecording)
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(if (isRecording) GoldWash else MidnightNavy)
                                .border(
                                    width = if (isRecording) 3.dp else 2.dp,
                                    color = if (isRecording) SoftGold else ChampagneGold,
                                    shape = CircleShape
                                )
                                .clickable {
                                    if (isRecording) {
                                        recognizer?.stopListening()
                                        isRecording = false
                                    } else {
                                        val hasPerm = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (hasPerm) startListening()
                                        else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                                .testTag("speaking_mic_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(66.dp)
                                    .clip(CircleShape)
                                    .background(ChampagneGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                                    contentDescription = if (isRecording) "Hentikan rekaman" else "Mulai bicara",
                                    tint = DeepBlack,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Text(
                            text = if (isRecording) "Merekam…" else "Ketuk mikrofon untuk mulai latihan",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isRecording) SoftGold else OffWhite
                        )
                        if (!speechAvailable) {
                            Text(
                                text = "Catatan: Perangkat/emulator ini tidak memiliki SpeechRecognizer bawaan; tombol audio tetap dapat digunakan untuk shadowing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberWarning,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            if (!recognizedText.isNullOrBlank() || !statusMessage.isNullOrBlank()) {
                item {
                    val score = similarityScore
                    val accent = when {
                        score == null -> SoftGold
                        score >= 80 -> JadeSuccess
                        score >= 50 -> AmberWarning
                        else -> CrimsonError
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = when {
                            score != null && score >= 80 -> JadeContainer
                            score != null && score < 50 -> CrimsonContainer
                            else -> MidnightNavy
                        },
                        border = BorderStroke(1.dp, if (score != null) accent.copy(alpha = 0.5f) else HairlineBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (score != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Evaluasi Kemiripan", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = OffWhite)
                                    GoldPillBadge(text = "$score%", backgroundColor = accent.copy(alpha = 0.2f), contentColor = accent, borderColor = accent.copy(alpha = 0.5f))
                                }
                            }
                            if (!recognizedText.isNullOrBlank()) {
                                Text("Terdeteksi: $recognizedText", style = MaterialTheme.typography.bodyMedium, color = SoftGold)
                            }
                            if (!statusMessage.isNullOrBlank()) {
                                Text(statusMessage!!, style = MaterialTheme.typography.bodySmall, color = OffWhite.copy(alpha = 0.85f))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun normalizeJp(input: String): String =
    input.replace(Regex("[\\s、。,.!?！？「」『』]"), "").lowercase()

private fun computePhraseSimilarity(targetJp: String, targetReading: String, spoken: String): Int {
    val s = normalizeJp(spoken)
    if (s.isEmpty()) return 0
    val best = maxOf(
        levenshteinSimilarity(normalizeJp(targetJp), s),
        levenshteinSimilarity(normalizeJp(targetReading), s)
    )
    return (best * 100).toInt().coerceIn(0, 100)
}

private fun levenshteinSimilarity(a: String, b: String): Double {
    if (a == b) return 1.0
    if (a.isEmpty() || b.isEmpty()) return 0.0
    val dp = IntArray(b.length + 1) { it }
    for (i in 1..a.length) {
        var prev = i - 1
        dp[0] = i
        for (j in 1..b.length) {
            val temp = dp[j]
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + cost)
            prev = temp
        }
    }
    return 1.0 - dp[b.length].toDouble() / maxOf(a.length, b.length).toDouble()
}
