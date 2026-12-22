package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CareerData
import com.example.data.CurriculumData
import com.example.data.DictionaryAndReadingData
import com.example.data.QuizQuestion
import com.example.data.StudyLevel
import com.example.firebase.BookmarkRecord
import com.example.firebase.SrsCardRecord
import com.example.ui.components.GlassGoldCard
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LevelSelectorChip
import com.example.ui.components.SubScreenTopBar
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import com.example.ui.components.AudioWaveformVisualizer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IndigoInfo
import com.example.ui.theme.JadeContainer
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MutedGray
import com.example.ui.theme.OffWhite
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentCard
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.SoftGold

@Composable
fun FlashcardSrsScreen(
    srsRecords: List<SrsCardRecord>,
    onReview: (String, String, String?, String, StudyLevel, String, SrsCardRecord?, Int) -> Unit,
    onSpeakJapanese: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val cardPool = remember {
        DictionaryAndReadingData.dictionary.map { entry ->
            Triple("srs_${entry.id}", entry.word, entry)
        }
    }
    val recordMap = remember(srsRecords) { srsRecords.associateBy { it.cardKey } }
    val sortedPool = remember(recordMap) {
        cardPool.sortedBy { (key, _, _) -> recordMap[key]?.nextReviewAtMillis ?: 0L }
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var revealed by remember { mutableStateOf(false) }

    val safeIndex = currentIndex % sortedPool.size
    val (cardKey, term, entry) = sortedPool[safeIndex]
    val existingRecord = recordMap[cardKey]

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Smart Review (SRS)",
            subtitle = "Spaced repetition memprioritaskan kata belum hafal",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GoldPillBadge(text = "${safeIndex + 1} / ${sortedPool.size}  •  ${entry.level.title}")
                Text(
                    text = "Rep: ${existingRecord?.repetitions ?: 0} • Lapse: ${existingRecord?.lapses ?: 0}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedGray
                )
            }

            // Cream Parchment Flashcard (matches Midnight Gold reference design)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = ParchmentCard,
                border = BorderStroke(2.dp, ParchmentBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { revealed = !revealed }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    GoldPillBadge(
                        text = entry.partOfSpeech,
                        backgroundColor = ChampagneGold.copy(alpha = 0.25f),
                        contentColor = ParchmentInk,
                        borderColor = ParchmentBorder
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = term,
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Bold,
                        color = ParchmentInk,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    IconButton(onClick = { onSpeakJapanese(entry.word) }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Audio kata", tint = ParchmentMuted)
                    }
                    if (revealed) {
                        Spacer(Modifier.height(6.dp))
                        Text("${entry.reading} (${entry.romaji})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = ParchmentMuted)
                        Spacer(Modifier.height(6.dp))
                        Text(entry.meaningId, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = ParchmentInk, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                        Text(entry.exampleJp, style = MaterialTheme.typography.bodyMedium, color = ParchmentInk.copy(alpha = 0.88f), textAlign = TextAlign.Center)
                        Text(entry.exampleId, style = MaterialTheme.typography.bodySmall, color = ParchmentMuted, textAlign = TextAlign.Center)
                    } else {
                        Spacer(Modifier.height(10.dp))
                        Text("Ketuk kartu untuk melihat bacaan & arti", style = MaterialTheme.typography.bodySmall, color = ParchmentMuted)
                    }
                }
            }

            if (revealed) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Quick Salah / Benar buttons (matches reference image)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = {
                                onReview(cardKey, entry.word, entry.reading, entry.meaningId, entry.level, "VOCAB", existingRecord, 1)
                                revealed = false; currentIndex++
                            },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonContainer, contentColor = CrimsonError),
                            border = BorderStroke(1.2.dp, CrimsonError.copy(alpha = 0.7f))
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Salah", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        }
                        Button(
                            onClick = {
                                onReview(cardKey, entry.word, entry.reading, entry.meaningId, entry.level, "VOCAB", existingRecord, 4)
                                revealed = false; currentIndex++
                            },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = JadeContainer, contentColor = JadeSuccess),
                            border = BorderStroke(1.2.dp, JadeSuccess.copy(alpha = 0.7f))
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Benar", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                    // Detailed SM-2 intervals
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SrsRateButton("Ulang", CrimsonError, Modifier.weight(1f)) {
                            onReview(cardKey, entry.word, entry.reading, entry.meaningId, entry.level, "VOCAB", existingRecord, 1)
                            revealed = false; currentIndex++
                        }
                        SrsRateButton("Sulit", AmberWarning, Modifier.weight(1f)) {
                            onReview(cardKey, entry.word, entry.reading, entry.meaningId, entry.level, "VOCAB", existingRecord, 3)
                            revealed = false; currentIndex++
                        }
                        SrsRateButton("Baik", JadeSuccess, Modifier.weight(1f)) {
                            onReview(cardKey, entry.word, entry.reading, entry.meaningId, entry.level, "VOCAB", existingRecord, 4)
                            revealed = false; currentIndex++
                        }
                        SrsRateButton("Mudah", IndigoInfo, Modifier.weight(1f)) {
                            onReview(cardKey, entry.word, entry.reading, entry.meaningId, entry.level, "VOCAB", existingRecord, 5)
                            revealed = false; currentIndex++
                        }
                    }
                }
            } else {
                GoldPrimaryButton(
                    text = "Tampilkan Jawaban",
                    onClick = { revealed = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SrsRateButton(
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = accent.copy(alpha = 0.2f), contentColor = accent),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
    }
}

@Composable
fun SmartDictionaryScreen(
    bookmarks: List<BookmarkRecord>,
    searchHistory: List<String> = emptyList(),
    onRecordSearch: (String) -> Unit = {},
    onToggleBookmark: (String, String, String, String?, String, StudyLevel, Boolean) -> Unit,
    onSpeakJapanese: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var query by remember { mutableStateOf("") }
    var levelFilter by remember { mutableStateOf<StudyLevel?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }
    val bookmarkTerms = remember(bookmarks) { bookmarks.map { it.term }.toSet() }

    val filtered = remember(query, levelFilter, favoritesOnly, bookmarkTerms) {
        val q = query.trim().lowercase()
        DictionaryAndReadingData.dictionary.filter { entry ->
            val matchLevel = levelFilter == null || entry.level == levelFilter
            val matchFav = !favoritesOnly || entry.word in bookmarkTerms
            val matchQuery = q.isEmpty() ||
                entry.word.lowercase().contains(q) ||
                entry.reading.lowercase().contains(q) ||
                entry.romaji.lowercase().contains(q) ||
                entry.meaningId.lowercase().contains(q)
            matchLevel && matchFav && matchQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Kamus Jepang–Indonesia",
            subtitle = "Pencarian Kanji/kana/romaji, riwayat, & favorit",
            onBack = onBack
        )

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    if (it.trim().length >= 2) onRecordSearch(it.trim())
                },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChampagneGold) },
                placeholder = { Text("Cari Kanji, Hiragana, romaji, atau arti…", color = MutedGray) },
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ChampagneGold,
                    unfocusedBorderColor = HairlineBorder,
                    focusedTextColor = OffWhite,
                    unfocusedTextColor = OffWhite
                )
            )
            if (searchHistory.isNotEmpty() && query.isBlank()) {
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Icon(Icons.Default.History, contentDescription = "Riwayat", tint = MutedGray, modifier = Modifier.size(16.dp))
                    }
                    items(searchHistory.take(6)) { term ->
                        GoldPillBadge(
                            text = term,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { query = term }
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    LevelSelectorChip("Favorit", favoritesOnly, { favoritesOnly = !favoritesOnly }, minHeight = 32.dp)
                }
                item {
                    LevelSelectorChip("Semua", levelFilter == null, { levelFilter = null }, minHeight = 32.dp)
                }
                items(StudyLevel.entries) { lvl ->
                    LevelSelectorChip(lvl.code, levelFilter == lvl, { levelFilter = lvl }, minHeight = 32.dp)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { entry ->
                val saved = entry.word in bookmarkTerms
                GlassGoldCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(entry.word, style = MaterialTheme.typography.titleLarge, color = SoftGold)
                                GoldPillBadge(text = entry.level.code)
                            }
                            Text("${entry.reading}  •  ${entry.romaji}", style = MaterialTheme.typography.bodySmall, color = MutedGray)
                        }
                        IconButton(onClick = { onSpeakJapanese(entry.word) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Putar audio", tint = ChampagneGold)
                        }
                        IconButton(onClick = {
                            onToggleBookmark("dict_${entry.id}", "WORD", entry.word, entry.reading, entry.meaningId, entry.level, saved)
                        }) {
                            Icon(
                                if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark kata",
                                tint = if (saved) ChampagneGold else MutedGray
                            )
                        }
                    }
                    Text("${entry.meaningId} (${entry.partOfSpeech})", style = MaterialTheme.typography.titleSmall, color = OffWhite)
                    if (!entry.onyomi.isNullOrBlank() || !entry.kunyomi.isNullOrBlank()) {
                        Text(
                            text = "On: ${entry.onyomi ?: "-"}  |  Kun: ${entry.kunyomi ?: "-"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(entry.exampleJp, style = MaterialTheme.typography.bodyMedium, color = OffWhite.copy(alpha = 0.9f))
                    Text(entry.exampleId, style = MaterialTheme.typography.bodySmall, color = MutedGray)
                }
            }
        }
    }
}

@Composable
fun ReadingModeScreen(
    onSpeakJapanese: (String) -> Unit,
    onStartQuiz: (QuizQuestion) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedIdx by remember { mutableIntStateOf(0) }
    var showFurigana by remember { mutableStateOf(true) }
    var showTranslation by remember { mutableStateOf(false) }

    val article = DictionaryAndReadingData.articles[selectedIdx]

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Reading Mode",
            subtitle = "Artikel bertingkat N5–N1 dengan Furigana & analisis",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DictionaryAndReadingData.articles.indices.toList()) { idx ->
                        val a = DictionaryAndReadingData.articles[idx]
                        LevelSelectorChip(
                            label = "${a.level.code}: ${a.titleId.take(14)}",
                            selected = idx == selectedIdx,
                            onClick = { selectedIdx = idx; showTranslation = false },
                            minHeight = 36.dp
                        )
                    }
                }
            }

            item {
                GlassGoldCard(highlightBorder = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            GoldPillBadge(text = article.level.title)
                            Spacer(Modifier.height(6.dp))
                            Text(article.titleJp, style = MaterialTheme.typography.titleLarge, color = SoftGold)
                            Text(article.titleId, style = MaterialTheme.typography.bodySmall, color = MutedGray)
                        }
                        IconButton(onClick = { onSpeakJapanese(article.linesJp.joinToString("。")) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Baca artikel", tint = ChampagneGold)
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LevelSelectorChip(
                            label = if (showFurigana) "Furigana: ON" else "Furigana: OFF",
                            selected = showFurigana,
                            onClick = { showFurigana = !showFurigana },
                            minHeight = 34.dp
                        )
                        LevelSelectorChip(
                            label = if (showTranslation) "Sembunyikan Arti" else "Lihat Terjemahan",
                            selected = showTranslation,
                            onClick = { showTranslation = !showTranslation },
                            minHeight = 34.dp
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    val lines = if (showFurigana) article.linesFurigana else article.linesJp
                    lines.forEach { line ->
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
                            color = OffWhite,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    AnimatedVisibility(visible = showTranslation) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MidnightNavy,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Text(
                                text = article.translationId,
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftGold.copy(alpha = 0.92f),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            item {
                GlassGoldCard {
                    Text("Kosakata Kunci", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SoftGold)
                    Spacer(Modifier.height(8.dp))
                    article.vocabNotes.forEach { v ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${v.word} (${v.reading})", style = MaterialTheme.typography.bodyMedium, color = OffWhite)
                                Text(v.meaningId, style = MaterialTheme.typography.bodySmall, color = MutedGray)
                            }
                            if (v.keyPoint) GoldPillBadge(text = "Penting")
                        }
                    }
                }
            }

            item {
                GlassGoldCard {
                    Text("Penjelasan Tata Bahasa", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SoftGold)
                    Spacer(Modifier.height(8.dp))
                    article.grammarNotes.forEach { (pattern, desc) ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(pattern, style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = MutedGray)
                        }
                    }
                }
            }

            item {
                GoldPrimaryButton(
                    text = "Uji Pemahaman Bacaan",
                    onClick = { onStartQuiz(article.question) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun ShadowingAudioScreen(
    speechRate: Float,
    audioStatus: String?,
    onRateChange: (Float) -> Unit,
    onSpeakJapanese: (String) -> Unit,
    onReplay: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTrackIdx by remember { mutableIntStateOf(0) }
    val track = CurriculumData.shadowingTracks[selectedTrackIdx]

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Listening & Shadowing",
            subtitle = "Audio TTS bahasa Jepang dengan kontrol kecepatan",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!audioStatus.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberWarning.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f))
                    ) {
                        Text(audioStatus, style = MaterialTheme.typography.bodySmall, color = AmberWarning, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            item {
                var waveformPlaying by remember { mutableStateOf(false) }
                GlassGoldCard(highlightBorder = true) {
                    AudioWaveformVisualizer(isActive = waveformPlaying)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Kecepatan Audio", style = MaterialTheme.typography.titleSmall, color = OffWhite)
                        GoldPillBadge(text = "%.2fx".format(speechRate))
                    }
                    Slider(
                        value = speechRate,
                        onValueChange = onRateChange,
                        valueRange = 0.5f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = ChampagneGold, activeTrackColor = ChampagneGold)
                    )
                    GoldOutlineButton(
                        text = "Putar Ulang Baris Terakhir",
                        onClick = {
                            waveformPlaying = true
                            onReplay()
                        },
                        icon = Icons.Default.Replay,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CurriculumData.shadowingTracks.indices.toList()) { idx ->
                        val t = CurriculumData.shadowingTracks[idx]
                        LevelSelectorChip(
                            label = "${t.level.code} • ${t.title.take(14)}",
                            selected = idx == selectedTrackIdx,
                            onClick = { selectedTrackIdx = idx },
                            minHeight = 36.dp
                        )
                    }
                }
            }

            item {
                GlassGoldCard {
                    Text(track.title, style = MaterialTheme.typography.titleMedium, color = SoftGold)
                    Text("Peran: ${track.speakerRole} • Ulangi tepat setelah audio selesai.", style = MaterialTheme.typography.bodySmall, color = MutedGray)
                }
            }

            items(track.lines) { line ->
                GlassGoldCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(line.speaker, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                            Text(line.japanese, style = MaterialTheme.typography.bodyLarge, color = OffWhite)
                            Text(line.reading, style = MaterialTheme.typography.labelSmall, color = MutedGray)
                            Text(line.meaningId, style = MaterialTheme.typography.bodySmall, color = SoftGold.copy(alpha = 0.85f))
                        }
                        IconButton(onClick = { onSpeakJapanese(line.japanese) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Putar baris", tint = ChampagneGold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JapanCareerScreen(
    onSpeakJapanese: (String) -> Unit,
    onStartQuiz: (QuizQuestion) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var expandedId by remember { mutableStateOf<String?>(CareerData.modules.firstOrNull()?.id) }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Japanese Life & Career",
            subtitle = "10 sektor kehidupan dan pekerjaan di Jepang",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(CareerData.modules, key = { it.id }) { mod ->
                val expanded = expandedId == mod.id
                GlassGoldCard(
                    highlightBorder = expanded,
                    onClick = { expandedId = if (expanded) null else mod.id }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        com.example.ui.components.LocalAssetSlotBox(
                            slotFileName = com.example.ui.components.MediaSlots.careerSlot(mod.id),
                            contentDescription = mod.sectorId,
                            shape = RoundedCornerShape(14.dp),
                            showGoldBorder = true,
                            modifier = Modifier.size(56.dp),
                            fallback = {
                                Text(
                                    text = mod.sectorJp.take(2),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ChampagneGold
                                )
                            }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            GoldPillBadge(text = mod.sectorJp)
                            Spacer(Modifier.height(6.dp))
                            Text(mod.sectorId, style = MaterialTheme.typography.titleMedium, color = OffWhite)
                            Text(mod.summaryId, style = MaterialTheme.typography.bodySmall, color = MutedGray)
                        }
                    }
                    AnimatedVisibility(visible = expanded) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Kosakata Wajib:", style = MaterialTheme.typography.labelLarge, color = SoftGold)
                            mod.vocab.forEach { (jp, rd, id) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("$jp ($rd) — $id", style = MaterialTheme.typography.bodySmall, color = OffWhite, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { onSpeakJapanese(jp) }) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Audio $jp", tint = ChampagneGold, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Text("Simulasi Dialog:", style = MaterialTheme.typography.labelLarge, color = SoftGold)
                            mod.dialogue.forEach { line ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MidnightNavy,
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(line.speaker, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                            Text(line.japanese, style = MaterialTheme.typography.bodySmall, color = OffWhite)
                                            Text(line.meaningId, style = MaterialTheme.typography.labelSmall, color = MutedGray)
                                        }
                                        IconButton(onClick = { onSpeakJapanese(line.japanese) }) {
                                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Audio dialog", tint = ChampagneGold, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                            Text("Tip Lapangan: ${mod.simulationTipId}", style = MaterialTheme.typography.bodySmall, color = JadeSuccess)
                            GoldPrimaryButton(
                                text = "Latihan Soal Sektor Ini",
                                onClick = { onStartQuiz(mod.practiceQuestion) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
