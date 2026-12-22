package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.firebase.LeaderboardEntry
import com.example.ui.components.GlassGoldCard
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldWash
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.MedalBronze
import com.example.ui.theme.MedalSilver
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MutedGray
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SoftGold

@Composable
fun LeaderboardScreen(
    entries: List<LeaderboardEntry>,
    currentUserId: String,
    isGuest: Boolean = false,
    localName: String = "Pembelajar",
    localXp: Long = 0L,
    localStreak: Long = 0L,
    localAccuracy: Int = 0,
    onSignInClick: (() -> Unit)? = null
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("leaderboard_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Peringkat Pembelajar",
                    style = MaterialTheme.typography.headlineLarge,
                    color = SoftGold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isGuest) {
                        "Mode Lokal aktif — semua progres Anda tersimpan aman di perangkat."
                    } else {
                        "Data peringkat diambil langsung dari hasil latihan nyata pengguna di database."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray
                )
            }
        }

        if (isGuest) {
            item {
                GlassGoldCard(highlightBorder = true) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        com.example.ui.components.LocalAssetSlotBox(
                            slotFileName = com.example.ui.components.MediaSlots.TEMEN,
                            contentDescription = "Foto Bareng Citra / Teman",
                            shape = RoundedCornerShape(16.dp),
                            showGoldBorder = true,
                            modifier = Modifier.fillMaxWidth().height(128.dp),
                            fallback = {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Pencapaian: $localName",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = OffWhite
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GoldPillBadge(text = "$localXp XP")
                            GoldPillBadge(text = "Streak ${localStreak}h")
                            GoldPillBadge(text = "Akurasi $localAccuracy%")
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Peringkat pribadi Anda tersimpan penuh di perangkat ini tanpa perlu akun atau login.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else if (entries.isEmpty()) {
            item {
                GlassGoldCard(highlightBorder = true) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Belum Ada Peringkat Tercatat",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = OffWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Selesaikan 1 sesi latihan atau simulasi ujian agar skor XP Anda tampil pertama di papan peringkat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // Top 3 Podium Card
            if (entries.size >= 1) {
                item {
                    GlassGoldCard(highlightBorder = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            entries.getOrNull(1)?.let { PodiumSlot(2, it, MedalSilver, Modifier.weight(1f)) }
                                ?: Spacer(Modifier.weight(1f))
                            PodiumSlot(1, entries[0], ChampagneGold, Modifier.weight(1.15f))
                            entries.getOrNull(2)?.let { PodiumSlot(3, it, MedalBronze, Modifier.weight(1f)) }
                                ?: Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            item { SectionHeader(title = "Daftar Peringkat Lengkap") }

            itemsIndexed(entries, key = { idx, e -> e.id.ifBlank { "${e.userId}_$idx" } }) { idx, entry ->
                val isMe = entry.userId == currentUserId
                val rankColor = when (idx) {
                    0 -> ChampagneGold
                    1 -> MedalSilver
                    2 -> MedalBronze
                    else -> MutedGray
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isMe) GoldWash else MidnightNavy,
                    border = BorderStroke(if (isMe) 1.5.dp else 1.dp, if (isMe) ChampagneGold else HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(rankColor.copy(alpha = 0.2f))
                                .border(1.dp, rankColor.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = rankColor
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isMe) "${entry.displayName} (Anda)" else entry.displayName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isMe) SoftGold else OffWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Level ${entry.activeLevel}", style = MaterialTheme.typography.labelSmall, color = MutedGray)
                                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(12.dp))
                                Text("${entry.streakDays}h", style = MaterialTheme.typography.labelSmall, color = MutedGray)
                                Text("• Akurasi ${entry.accuracyPercent}%", style = MaterialTheme.typography.labelSmall, color = JadeSuccess)
                            }
                        }
                        GoldPillBadge(text = "${entry.totalXp} XP")
                    }
                }
            }
        }
    }
}

@Composable
private fun PodiumSlot(
    rank: Int,
    entry: LeaderboardEntry,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val avatarSize = if (rank == 1) 56.dp else 44.dp
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MidnightNavy.copy(alpha = 0.7f))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = if (rank == 1) Icons.Default.EmojiEvents else Icons.Default.Star,
            contentDescription = "Peringkat $rank",
            tint = accent,
            modifier = Modifier.size(if (rank == 1) 24.dp else 18.dp)
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.22f))
                .border(2.dp, accent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = if (rank == 1) SoftGold else accent
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = entry.displayName.split(" ").firstOrNull() ?: entry.displayName,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = OffWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${entry.totalXp} XP",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = accent,
            maxLines = 1
        )
    }
}
