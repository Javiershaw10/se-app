package com.example.software_engineering.ui.profile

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.software_engineering.ui.theme.UpwiseTeal
import com.example.software_engineering.viewmodel.ProfileUiState
import com.example.software_engineering.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    onLogout: () -> Unit = {},
    vm: ProfileViewModel = viewModel()
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(Unit) { vm.loadProfile() }

    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { ProfileHeader(state) }
        item { Spacer(Modifier.height(20.dp)) }
        item { WeeklyCard(state) }
        item { Spacer(Modifier.height(24.dp)) }
        item {
            SettingsSection(
                onLogout = {
                    vm.signOut()
                    onLogout()
                }
            )
        }
    }
}

@Composable
private fun ProfileHeader(state: ProfileUiState) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(top = 48.dp, bottom = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(94.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(4.dp, Color.White, RoundedCornerShape(14.dp))
                    .background(Color(state.avatarColor))
            ) {
                Text(
                    text = state.initials.ifEmpty { "?" },
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = state.name.ifEmpty { "User" },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = state.email,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.75f)
            )
            if (state.bio.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = state.bio,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.65f)
                )
            }

            Spacer(Modifier.height(24.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            ) {
                StatItem(value = "${state.tasksDone}", label = "Tasks Done")
                StatDivider()
                StatItem(value = state.focusHours, label = "Focus Time")
                StatDivider()
                StatItem(value = "${state.friendCount}", label = "Friends")
            }
        }
    }
}

@Composable
private fun StatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
    }
}

@Composable
private fun StatDivider() {
    Box(modifier = Modifier.height(36.dp).width(1.dp).background(Color.White.copy(alpha = 0.3f)))
}

@Composable
private fun WeeklyCard(state: ProfileUiState) {
    val hours = state.weeklyFocusMinutes / 60
    val mins = state.weeklyFocusMinutes % 60
    val label = when {
        hours > 0 && mins > 0 -> "${hours}h ${mins}m focused this week"
        hours > 0 -> "${hours}h focused this week"
        else -> "${mins}m focused this week"
    }
    Box(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.15f))
            ) {
                Icon(
                    imageVector = Icons.Outlined.EmojiEvents,
                    contentDescription = null,
                    tint = UpwiseTeal,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = "Keep it up!",
                    style = MaterialTheme.typography.labelSmall,
                    color = UpwiseTeal
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
    ) {
        ProfileMenuItem(label = "Edit Profile", icon = Icons.Outlined.Edit)
        MenuDivider()
        ProfileMenuItem(label = "Notifications", icon = Icons.Outlined.Notifications)
        MenuDivider()
        ProfileMenuItem(label = "Privacy", icon = Icons.Outlined.Shield)
        MenuDivider()
        ProfileMenuItem(label = "Help & Support", icon = Icons.AutoMirrored.Outlined.HelpOutline)
        MenuDivider()
        ProfileMenuItem(
            label = "Log Out",
            icon = Icons.AutoMirrored.Outlined.Logout,
            labelColor = MaterialTheme.colorScheme.error,
            onClick = onLogout
        )
    }
}

@Composable
private fun ProfileMenuItem(
    label: String,
    icon: ImageVector,
    labelColor: Color = MaterialTheme.colorScheme.onBackground,
    onClick: () -> Unit = {}
) {
    Surface(onClick = onClick, color = Color.Transparent) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = labelColor.copy(alpha = if (labelColor == MaterialTheme.colorScheme.onBackground) 0.75f else 1f),
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = labelColor,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    )
}
