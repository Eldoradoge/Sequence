package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.FeltBase
import com.example.ui.theme.FeltElevated
import com.example.ui.theme.GoldBright
import com.example.ui.theme.StrikeAmber
import com.example.ui.theme.StrikeFlame
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WildCyan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesBottomSheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = FeltBase,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "How to Play Sequence",
                    style = MaterialTheme.typography.headlineLarge,
                    color = GoldBright,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_rules_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close rules",
                        tint = TextPrimary,
                    )
                }
            }

            RuleRow(
                icon = Icons.Rounded.EmojiEvents,
                accent = AntiqueGold,
                title = "Goal: 5 in a Row",
                body = "Form 1 or 2 connected rows of 5 chips horizontally, vertically, or diagonally. A second sequence may share at most 1 chip with a locked sequence.",
            )
            RuleRow(
                icon = Icons.Rounded.Star,
                accent = GoldBright,
                title = "Wild Corner Spaces",
                body = "The 4 golden star corners are FREE wild spaces and count as a chip for both teams simultaneously.",
            )
            RuleRow(
                icon = Icons.Rounded.AutoAwesome,
                accent = WildCyan,
                title = "Two-Eyed Jacks (J♣, J♦) — Wild!",
                body = "Play a two-eyed Jack to place your team's chip on ANY unoccupied space on the board.",
            )
            RuleRow(
                icon = Icons.Rounded.RemoveRedEye,
                accent = StrikeFlame,
                title = "One-Eyed Jacks (J♠, J♥) — Remove!",
                body = "Play a one-eyed Jack to shatter and remove any enemy chip that is not already locked inside a completed sequence.",
            )
            RuleRow(
                icon = Icons.Rounded.Block,
                accent = StrikeAmber,
                title = "Dead Cards",
                body = "If both matching board spaces are occupied, the card is marked DEAD. Tap it and choose Exchange Dead Card to discard and draw a new card before playing.",
            )
            RuleRow(
                icon = Icons.Rounded.Groups,
                accent = Color(0xFF7EC8FF),
                title = "Team Hand Sizes",
                body = "1v1 / 1vCPU: 7 cards • 2v2: 6 cards • 3v3: 5 cards • 4v4: 4 cards. Teammates alternate turns with optional pass-screen privacy.",
            )

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun RuleRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    body: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = FeltElevated.copy(alpha = 0.72f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = accent,
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
        }
    }
}
