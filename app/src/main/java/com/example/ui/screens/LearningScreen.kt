package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumData
import com.example.data.LessonChapter
import com.example.data.QuestionBank
import com.example.data.SkillCategory
import com.example.data.StudyLevel
import com.example.firebase.BookmarkRecord
import com.example.ui.components.GlassGoldCard
import com.example.ui.components.GoldOutlineButton
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LevelSelectorChip
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MutedGray
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SoftGold

@Composable
fun LearningScreen(
    activeLevel: StudyLevel,
    bookmarks: List<BookmarkRecord>,
    onLevelChange: (StudyLevel) -> Unit,
    onSpeakJapanese: (String) -> Unit,
    onToggleBookmark: (String, String, String, String?, String, StudyLevel, Boolean) -> Unit,
    onStartChapterQuiz: (LessonChapter) -> Unit,
    onOpenQuick: (QuickDestination) -> Unit,
    onChapterViewed: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<SkillCategory?>(null) }
    var expandedChapterId by remember { mutableStateOf<String?>(null) }

    val filteredChapters = remember(activeLevel, selectedCategory) {
        CurriculumData.chapters.filter { ch ->
            ch.level == activeLevel && (selectedCategory == null || ch.category == selectedCategory)
        }
    }
    val bookmarkTerms = remember(bookmarks) { bookmarks.map { it.term }.toSet() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("learning_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Kurikulum Terstruktur",
                    style = MaterialTheme.typography.headlineLarge,
                    color = SoftGold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "JLPT N5–N1 serta jalur terpisah JFT-Basic berbasis IRODORI.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedGray
                )
            }
        }

        // Level tabs
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(StudyLevel.entries) { lvl ->
                    LevelSelectorChip(
                        label = if (lvl == StudyLevel.JFT) "JFT-Basic" else lvl.code,
                        selected = lvl == activeLevel,
                        onClick = {
                            onLevelChange(lvl)
                            expandedChapterId = null
                        }
                    )
                }
            }
        }

        // Active Level Summary Card
        item {
            GlassGoldCard(highlightBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        GoldPillBadge(text = if (activeLevel == StudyLevel.JFT) "JALUR IRODORI • A2" else activeLevel.subtitleId.uppercase())
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = activeLevel.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = OffWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = activeLevel.descriptionId,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${QuestionBank.countByLevel(activeLevel)}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ChampagneGold
                        )
                        Text(
                            text = "soal aktif",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedGray
                        )
                    }
                }
            }
        }

        // Japan Life & Career Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, GoldBorder, RoundedCornerShape(20.dp))
                    .clickable { onOpenQuick(QuickDestination.CAREER) }
                    .testTag("open_career_banner")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_japan_career_banner),
                    contentDescription = "Karier dan Kehidupan di Jepang",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0f to DeepBlack.copy(alpha = 0.90f),
                                0.7f to DeepBlack.copy(alpha = 0.55f),
                                1f to DeepBlack.copy(alpha = 0.30f)
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        GoldPillBadge(text = "10 SEKTOR KERJA & KEHIDUPAN")
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Japanese Life & Career",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = OffWhite
                        )
                        Text(
                            text = "Pabrik, Restoran, Hotel, Kaigo, RS & Hou-Ren-So",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftGold.copy(alpha = 0.85f)
                        )
                    }
                    Icon(Icons.Default.Work, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(28.dp))
                }
            }
        }

        // Studio shortcuts
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioShortcut("Reading", Icons.AutoMirrored.Filled.MenuBook, { onOpenQuick(QuickDestination.READING) }, Modifier.weight(1f))
                StudioShortcut("Kanji", Icons.Default.Draw, { onOpenQuick(QuickDestination.KANJI_WRITING) }, Modifier.weight(1f))
                StudioShortcut("Shadowing", Icons.Default.GraphicEq, { onOpenQuick(QuickDestination.SHADOWING) }, Modifier.weight(1f))
            }
        }

        // Category Filter
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = "Bab & Materi ${activeLevel.code}")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        LevelSelectorChip(
                            label = "Semua",
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            minHeight = 36.dp
                        )
                    }
                    items(SkillCategory.entries) { cat ->
                        LevelSelectorChip(
                            label = "${cat.labelJp} ${cat.labelId}",
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            minHeight = 36.dp
                        )
                    }
                }
            }
        }

        if (filteredChapters.isEmpty()) {
            item {
                GlassGoldCard {
                    Text(
                        text = "Belum ada bab khusus kategori ${selectedCategory?.labelId ?: ""} pada ${activeLevel.title}. Gunakan filter Semua atau minta AI Sensei menyusun materi tambahan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedGray
                    )
                }
            }
        } else {
            items(filteredChapters, key = { it.id }) { chapter ->
                val expanded = expandedChapterId == chapter.id
                GlassGoldCard(
                    highlightBorder = expanded,
                    onClick = {
                        expandedChapterId = if (expanded) null else chapter.id
                        if (!expanded) onChapterViewed("${chapter.level.code} • ${chapter.title}")
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GoldPillBadge(text = "BAB ${chapter.chapterNumber}")
                                Text(
                                    text = "${chapter.category.labelJp} • ${chapter.category.labelId}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedGray
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = chapter.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = OffWhite
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = chapter.summaryId,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGray
                            )
                        }
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (expanded) "Tutup bab" else "Buka bab",
                            tint = SoftGold
                        )
                    }

                    AnimatedVisibility(visible = expanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MidnightNavy,
                                border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Text(
                                    text = "Catatan Sensei: ${chapter.notesId}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftGold.copy(alpha = 0.92f),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            if (!chapter.audioScriptJp.isNullOrBlank()) {
                                GoldOutlineButton(
                                    text = "Putar Dialog Audio (Choukai)",
                                    onClick = { onSpeakJapanese(chapter.audioScriptJp) },
                                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            chapter.entries.forEach { entry ->
                                val bookmarked = entry.termJp in bookmarkTerms
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MidnightNavy,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = entry.termJp,
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = SoftGold
                                                )
                                                Text(
                                                    text = "${entry.reading} (${entry.romaji})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MutedGray
                                                )
                                            }
                                            IconButton(onClick = { onSpeakJapanese(entry.exampleJp) }) {
                                                Icon(
                                                    Icons.AutoMirrored.Filled.VolumeUp,
                                                    contentDescription = "Putar audio contoh",
                                                    tint = ChampagneGold
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    onToggleBookmark(
                                                        "mat_${chapter.id}_${entry.termJp.hashCode()}",
                                                        if (chapter.category == SkillCategory.BUNPOU) "GRAMMAR" else "WORD",
                                                        entry.termJp,
                                                        entry.reading,
                                                        entry.meaningId,
                                                        chapter.level,
                                                        bookmarked
                                                    )
                                                }
                                            ) {
                                                Icon(
                                                    if (bookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                    contentDescription = "Simpan Bookmark",
                                                    tint = if (bookmarked) ChampagneGold else MutedGray
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Arti: ${entry.meaningId}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                            color = OffWhite
                                        )
                                        if (!entry.formula.isNullOrBlank()) {
                                            Text(
                                                text = "Pola: ${entry.formula}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ChampagneGold,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = entry.exampleJp,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = OffWhite
                                        )
                                        Text(
                                            text = entry.exampleId,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedGray
                                        )
                                    }
                                }
                            }

                            GoldPrimaryButton(
                                text = "Latihan Soal ${chapter.level.code} • ${chapter.category.labelId}",
                                onClick = { onStartChapterQuiz(chapter) },
                                icon = Icons.Default.Quiz,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioShortcut(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassGoldCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = label, tint = ChampagneGold, modifier = Modifier.size(22.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = OffWhite,
                maxLines = 1
            )
        }
    }
}
