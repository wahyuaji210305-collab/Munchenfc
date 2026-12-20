package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.CurriculumData
import com.example.data.RoleplayScenario
import com.example.data.StudyLevel
import com.example.ui.components.GlassGoldCard
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.LevelSelectorChip
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldWash
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MutedGray
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SoftGold
import com.example.viewmodel.AiRunState
import com.example.viewmodel.ChatMessage

@Composable
fun AiSenseiScreen(
    selectedLevel: StudyLevel,
    senseiMessages: List<ChatMessage>,
    senseiState: AiRunState,
    activeScenario: RoleplayScenario?,
    roleplayMessages: List<ChatMessage>,
    roleplayState: AiRunState,
    onLevelChange: (StudyLevel) -> Unit,
    onSendSenseiPrompt: (String) -> Unit,
    onClearSenseiChat: () -> Unit,
    onStartScenario: (RoleplayScenario) -> Unit,
    onSendRoleplayTurn: (String) -> Unit,
    onSpeakJapanese: (String) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Branded Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_ai_sensei_emblem),
                contentDescription = "Emblem AI Sensei",
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(1.dp, GoldBorder, CircleShape)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("AI Sensei", style = MaterialTheme.typography.headlineLarge, color = SoftGold)
                Text(
                    "Tutor & Partner Percakapan • ${selectedLevel.title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray
                )
            }
            if (tabIndex == 0) {
                IconButton(onClick = onClearSenseiChat) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Bersihkan chat", tint = MutedGray)
                }
            }
        }

        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = DeepBlack,
            contentColor = ChampagneGold,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[tabIndex]),
                    color = ChampagneGold
                )
            }
        ) {
            Tab(
                selected = tabIndex == 0,
                onClick = { tabIndex = 0 },
                text = { Text("Tanya Sensei", color = if (tabIndex == 0) SoftGold else MutedGray) }
            )
            Tab(
                selected = tabIndex == 1,
                onClick = { tabIndex = 1 },
                text = { Text("Voice Roleplay", color = if (tabIndex == 1) SoftGold else MutedGray) }
            )
        }

        if (tabIndex == 0) {
            SenseiChatTab(
                selectedLevel = selectedLevel,
                messages = senseiMessages,
                runState = senseiState,
                onLevelChange = onLevelChange,
                onSendPrompt = onSendSenseiPrompt,
                onSpeakJapanese = onSpeakJapanese
            )
        } else {
            RoleplayVoiceTab(
                activeScenario = activeScenario,
                messages = roleplayMessages,
                runState = roleplayState,
                onStartScenario = onStartScenario,
                onSendTurn = onSendRoleplayTurn,
                onSpeakJapanese = onSpeakJapanese
            )
        }
    }
}

@Composable
private fun SenseiChatTab(
    selectedLevel: StudyLevel,
    messages: List<ChatMessage>,
    runState: AiRunState,
    onLevelChange: (StudyLevel) -> Unit,
    onSendPrompt: (String) -> Unit,
    onSpeakJapanese: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    val quickPrompts = remember(selectedLevel) {
        listOf(
            "Jelaskan tata bahasa penting ${selectedLevel.code}",
            "Terjemahkan ke Jepang sopan: Saya sedang belajar untuk bekerja di Jepang",
            "Jelaskan Kanji 確認 (arti, onyomi, kunyomi, contoh)",
            "Koreksi kalimat: 昨日で東京に行きます",
            "Buatkan 2 soal latihan ${selectedLevel.code} beserta pembahasan"
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(StudyLevel.entries) { lvl ->
                LevelSelectorChip(
                    label = lvl.code,
                    selected = selectedLevel == lvl,
                    onClick = { onLevelChange(lvl) },
                    minHeight = 32.dp
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = NavyElevated,
                    border = BorderStroke(1.dp, GoldBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSendPrompt(prompt) }
                ) {
                    Text(
                        text = prompt.take(32) + if (prompt.length > 32) "…" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubble(msg = msg, onSpeakJapanese = onSpeakJapanese)
            }
            if (runState is AiRunState.Error) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CrimsonError.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, CrimsonError.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = runState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonError,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        ChatInputBar(
            value = input,
            onValueChange = { input = it },
            placeholder = "Tanya tata bahasa, Kanji, atau terjemahan...",
            isLoading = runState is AiRunState.Loading,
            onSend = {
                val text = input
                input = ""
                onSendPrompt(text)
            },
            trailingMic = null
        )
    }
}

@Composable
private fun RoleplayVoiceTab(
    activeScenario: RoleplayScenario?,
    messages: List<ChatMessage>,
    runState: AiRunState,
    onStartScenario: (RoleplayScenario) -> Unit,
    onSendTurn: (String) -> Unit,
    onSpeakJapanese: (String) -> Unit
) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    var listening by remember { mutableStateOf(false) }
    var micNotice by remember { mutableStateOf<String?>(null) }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { listening = true; micNotice = "Mendengarkan bahasa Jepang…" }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { listening = false }
            override fun onError(error: Int) {
                listening = false
                micNotice = "Suara belum tertangkap. Coba ulangi atau ketik langsung."
            }
            override fun onResults(results: Bundle?) {
                listening = false
                micNotice = null
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val transcript = matches?.firstOrNull().orEmpty()
                if (transcript.isNotBlank()) input = transcript
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    val startRecognition = {
        val sr = speechRecognizer
        if (sr == null) {
            micNotice = "Layanan Speech-to-Text tidak tersedia di perangkat ini."
        } else {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ja-JP")
            }
            sr.startListening(intent)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startRecognition()
        else micNotice = "Izin mikrofon diperlukan untuk latihan bicara."
    }

    if (activeScenario == null) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Pilih Skenario Percakapan",
                    style = MaterialTheme.typography.titleLarge,
                    color = OffWhite
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Gunakan mikrofon (ja-JP) atau teks untuk berlatih berbicara bersama AI dengan koreksi tata bahasa dan kesopanan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray
                )
            }
            items(CurriculumData.roleplayScenarios, key = { it.id }) { sc ->
                GlassGoldCard(highlightBorder = true, onClick = { onStartScenario(sc) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GoldPillBadge(text = sc.levelHint.title)
                        Text(sc.roleLabel, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(sc.title, style = MaterialTheme.typography.titleMedium, color = OffWhite)
                    Spacer(Modifier.height(4.dp))
                    Text(sc.descriptionId, style = MaterialTheme.typography.bodySmall, color = MutedGray)
                }
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MidnightNavy)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(activeScenario.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SoftGold)
                Text("Lawan bicara: ${activeScenario.roleLabel}", style = MaterialTheme.typography.labelSmall, color = MutedGray)
            }
            Text(
                text = "Ganti",
                style = MaterialTheme.typography.labelLarge,
                color = ChampagneGold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        val nextIdx = (CurriculumData.roleplayScenarios.indexOfFirst { it.id == activeScenario.id } + 1) %
                            CurriculumData.roleplayScenarios.size
                        onStartScenario(CurriculumData.roleplayScenarios[nextIdx])
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        if (!micNotice.isNullOrBlank()) {
            Text(
                text = micNotice!!,
                style = MaterialTheme.typography.labelSmall,
                color = if (listening) ChampagneGold else CrimsonError,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubble(msg = msg, onSpeakJapanese = onSpeakJapanese)
            }
            if (runState is AiRunState.Error) {
                item {
                    Text(runState.message, style = MaterialTheme.typography.bodySmall, color = CrimsonError)
                }
            }
        }

        ChatInputBar(
            value = input,
            onValueChange = { input = it },
            placeholder = "Ketik atau tekan mikrofon untuk bicara…",
            isLoading = runState is AiRunState.Loading,
            onSend = {
                val text = input
                input = ""
                onSendTurn(text)
            },
            trailingMic = {
                IconButton(
                    onClick = {
                        if (listening) {
                            speechRecognizer?.stopListening()
                            listening = false
                        } else {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) startRecognition()
                            else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier.testTag("roleplay_mic_button")
                ) {
                    Icon(
                        if (listening) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = "Rekam suara",
                        tint = if (listening) CrimsonError else ChampagneGold
                    )
                }
            }
        )
    }
}

@Composable
private fun ChatBubble(
    msg: ChatMessage,
    onSpeakJapanese: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (msg.fromUser) 18.dp else 4.dp,
                bottomEnd = if (msg.fromUser) 4.dp else 18.dp
            ),
            color = if (msg.fromUser) GoldWash else NavyCard,
            border = BorderStroke(1.dp, if (msg.fromUser) GoldBorder else HairlineBorder),
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (msg.streaming && msg.text.isEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ChampagneGold)
                        Spacer(Modifier.width(8.dp))
                        Text("Sensei sedang berpikir…", style = MaterialTheme.typography.bodySmall, color = MutedGray)
                    }
                } else {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OffWhite
                    )
                    if (!msg.fromUser && !msg.streaming) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(
                                onClick = {
                                    // Extract first line(s) for Japanese TTS playback
                                    val firstJp = msg.text.lineSequence().firstOrNull { it.isNotBlank() } ?: msg.text
                                    onSpeakJapanese(firstJp)
                                }
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Dengarkan",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isLoading: Boolean,
    onSend: () -> Unit,
    trailingMic: (@Composable () -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MidnightNavy)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (trailingMic != null) trailingMic()
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
                .testTag("ai_chat_input"),
            placeholder = { Text(placeholder, color = MutedGray, maxLines = 1) },
            maxLines = 3,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ChampagneGold,
                unfocusedBorderColor = HairlineBorder,
                focusedTextColor = OffWhite,
                unfocusedTextColor = OffWhite,
                cursorColor = ChampagneGold
            )
        )
        Spacer(Modifier.width(6.dp))
        IconButton(
            onClick = onSend,
            enabled = value.isNotBlank() && !isLoading,
            modifier = Modifier
                .clip(CircleShape)
                .background(if (value.isNotBlank() && !isLoading) ChampagneGold else NavyElevated)
                .testTag("ai_send_button")
        ) {
            Icon(
                Icons.AutoMirrored.Filled.Send,
                contentDescription = "Kirim pesan",
                tint = if (value.isNotBlank() && !isLoading) DeepBlack else MutedGray
            )
        }
    }
}
