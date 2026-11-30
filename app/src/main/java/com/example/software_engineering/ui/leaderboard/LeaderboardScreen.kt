package com.example.software_engineering.ui.leaderboard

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.software_engineering.model.LeaderboardEntry
import com.example.software_engineering.ui.theme.RankBronze
import com.example.software_engineering.ui.theme.RankBronzeLight
import com.example.software_engineering.ui.theme.RankGold
import com.example.software_engineering.ui.theme.RankGoldLight
import com.example.software_engineering.ui.theme.RankSilver
import com.example.software_engineering.ui.theme.RankSilverLight
import com.example.software_engineering.viewmodel.LeaderboardViewModel

private fun rankGradient(rank: Int): Brush = when (rank) {
    1 -> Brush.verticalGradient(listOf(RankGoldLight,   RankGold))
    2 -> Brush.verticalGradient(listOf(RankSilverLight, RankSilver))
    3 -> Brush.verticalGradient(listOf(RankBronzeLight, RankBronze))
    else -> Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFFCBD5E1)))
}

private fun rankBorderColor(rank: Int): Color = when (rank) {
    1 -> RankGold
    2 -> RankSilver
    3 -> RankBronze
    else -> Color(0xFFCBD5E1)
}

private fun rankTextColor(rank: Int): Color = when (rank) {
    1 -> RankGold
    2 -> RankSilver
    3 -> RankBronze
    else -> Color(0xFF64748B)
}

@Composable
fun LeaderboardScreen(vm: LeaderboardViewModel = viewModel()) {
    val entries by vm.entries.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            if (entries.size >= 3) {
                HeroSection(first = entries[0], second = entries[1], third = entries[2])
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(top = 48.dp, bottom = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Leaderboard",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Top focus achievers this week",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                        if (entries.isEmpty()) {
                            Spacer(Modifier.height(24.dp))
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(32.dp))
                        } else {
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "Start focusing to appear here!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }

        item {
            Text(
                text = "Rankings",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(12.dp))
        }

        items(entries) { entry ->
            RankItem(entry = entry)
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun HeroSection(
    first: LeaderboardEntry,
    second: LeaderboardEntry,
    third: LeaderboardEntry
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(top = 48.dp, bottom = 0.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Leaderboard",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Top focus achievers",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.75f)
            )
            Spacer(Modifier.height(28.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                PodiumSlot(entry = second, podiumHeight = 60.dp, avatarSize = 60.dp, rank = 2)
                PodiumSlot(entry = first,  podiumHeight = 84.dp, avatarSize = 72.dp, rank = 1)
                PodiumSlot(entry = third,  podiumHeight = 44.dp, avatarSize = 56.dp, rank = 3)
            }
        }
    }
}

@Composable
private fun PodiumSlot(entry: LeaderboardEntry, podiumHeight: Dp, avatarSize: Dp, rank: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (rank == 1) {
            androidx.compose.material3.Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = RankGold,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.height(4.dp))
        } else {
            Spacer(Modifier.height(32.dp))
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(avatarSize)
                .clip(CircleShape)
                .border(3.dp, rankBorderColor(rank), CircleShape)
                .background(Color(entry.avatarColor))
        ) {
            Text(entry.initials, fontSize = (avatarSize.value / 3).sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(Modifier.height(6.dp))
        Text(entry.name.split(" ").first(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = Color.White)
        Text("${entry.focusMinutes} min", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
        Spacer(Modifier.height(8.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(80.dp)
                .height(podiumHeight)
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                .background(
                    when (rank) {
                        1 -> RankGold.copy(alpha = 0.9f)
                        2 -> RankSilver.copy(alpha = 0.9f)
                        else -> RankBronze.copy(alpha = 0.9f)
                    }
                )
        ) {
            Text("#$rank", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
private fun RankItem(entry: LeaderboardEntry) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(72.dp)
            .then(
                if (entry.isCurrentUser)
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(7.dp))
                else
                    Modifier.border(2.dp, Color(0xFFE2E8F0), RoundedCornerShape(7.dp))
            )
            .clip(RoundedCornerShape(7.dp))
            .background(
                if (entry.isCurrentUser)
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                else
                    MaterialTheme.colorScheme.surface
            )
            .padding(horizontal = 14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(rankGradient(entry.rank))
                .border(1.5.dp, rankBorderColor(entry.rank), CircleShape)
        ) {
            Text(
                "${entry.rank}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (entry.rank <= 3) Color.White else Color(0xFF475569)
            )
        }
        Spacer(Modifier.width(12.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(Color(entry.avatarColor))
        ) {
            Text(entry.initials, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (entry.isCurrentUser) FontWeight.Bold else FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (entry.isCurrentUser) "You" else "${entry.focusMinutes} min focused",
                style = MaterialTheme.typography.labelSmall,
                color = if (entry.isCurrentUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("${entry.focusMinutes}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = rankTextColor(entry.rank))
            Text("min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
