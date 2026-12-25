package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AiDifficulty
import com.example.model.GameConfig
import com.example.model.GameMode
import com.example.model.Team
import com.example.model.TeamSize
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonMain
import com.example.ui.theme.FeltBase
import com.example.ui.theme.FeltDeep
import com.example.ui.theme.FeltElevated
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.SapphireDeep
import com.example.ui.theme.SapphireGlow
import com.example.ui.theme.SapphireMain
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WalnutDark

@Composable
fun LobbyScreen(
    config: GameConfig,
    isMuted: Boolean,
    onModeChange: (GameMode) -> Unit,
    onTeamSizeChange: (TeamSize) -> Unit,
    onSequencesToWinChange: (Int) -> Unit,
    onAiDifficultyChange: (AiDifficulty) -> Unit,
    onHumanTeamChange: (Team) -> Unit,
    onPassPrivacyChange: (Boolean) -> Unit,
    onToggleMute: () -> Unit,
    onOpenRules: () -> Unit,
    onDealGame: () -> Unit,
) {
    val feltPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_felt_background) else null
    val heroPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_banner) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FeltDeep),
    ) {
        // Subtle luxury emerald baize felt texture backdrop
        AsyncImage(
            model = R.drawable.img_felt_background,
            contentDescription = stringResource(R.string.cd_felt_background),
            placeholder = feltPreview,
            error = feltPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Atmospheric warm top spotlight gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AntiqueGold.copy(alpha = 0.08f),
                            Color.Transparent,
                            FeltDeep.copy(alpha = 0.85f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Top Bar with Utility Icons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = WalnutDark.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.4f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "100% OFFLINE",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright,
                                letterSpacing = 1.sp,
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onOpenRules,
                            modifier = Modifier.testTag("lobby_rules_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                contentDescription = stringResource(R.string.cd_rules),
                                tint = GoldBright,
                            )
                        }
                        IconButton(
                            onClick = onToggleMute,
                            modifier = Modifier.testTag("lobby_mute_button"),
                        ) {
                            Icon(
                                imageVector = if (isMuted) {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                },
                                contentDescription = if (isMuted) {
                                    stringResource(R.string.cd_sound_off)
                                } else {
                                    stringResource(R.string.cd_sound_on)
                                },
                                tint = if (isMuted) TextSecondary else GoldBright,
                            )
                        }
                    }
                }

                // Hero Card with Monte Carlo Tabletop Artwork
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 14.dp,
                    border = BorderStroke(
                        1.8.dp,
                        Brush.linearGradient(listOf(GoldBright, AntiqueGold, GoldDeep)),
                    ),
                    color = WalnutDark,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f),
                    ) {
                        AsyncImage(
                            model = R.drawable.img_hero_banner,
                            contentDescription = stringResource(R.string.cd_hero_banner),
                            placeholder = heroPreview,
                            error = heroPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            FeltDeep.copy(alpha = 0.55f),
                                            FeltDeep.copy(alpha = 0.96f),
                                        ),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "SEQUENCE ROYALE",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    color = GoldBright,
                                    letterSpacing = 2.sp,
                                ),
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = stringResource(R.string.tagline),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                // Setup Console Panel
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = FeltBase.copy(alpha = 0.92f),
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.2.dp, AntiqueGold.copy(alpha = 0.35f)),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // 1. Game Mode
                        SectionBlock(title = stringResource(R.string.mode_section_title)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                ModeChoiceCard(
                                    label = stringResource(R.string.mode_1v_cpu),
                                    subLabel = "Smart AI",
                                    icon = Icons.Rounded.Memory,
                                    selected = config.mode == GameMode.VS_COMPUTER,
                                    testTag = "mode_vs_computer",
                                    onClick = { onModeChange(GameMode.VS_COMPUTER) },
                                    modifier = Modifier.weight(1f),
                                )
                                ModeChoiceCard(
                                    label = stringResource(R.string.mode_team_pvp),
                                    subLabel = "1v1 to 4v4",
                                    icon = Icons.Rounded.Groups,
                                    selected = config.mode == GameMode.TEAM_PVP,
                                    testTag = "mode_team_pvp",
                                    onClick = { onModeChange(GameMode.TEAM_PVP) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        // 2. Sequences to Win (Prominently requested!)
                        SectionBlock(title = stringResource(R.string.win_goal_title)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                GoalChoicePill(
                                    count = 1,
                                    title = stringResource(R.string.one_sequence),
                                    subtitle = "Quick Match",
                                    selected = config.sequencesToWin == 1,
                                    testTag = "win_goal_1",
                                    onClick = { onSequencesToWinChange(1) },
                                    modifier = Modifier.weight(1f),
                                )
                                GoalChoicePill(
                                    count = 2,
                                    title = stringResource(R.string.two_sequences),
                                    subtitle = "Classic Rules",
                                    selected = config.sequencesToWin == 2,
                                    testTag = "win_goal_2",
                                    onClick = { onSequencesToWinChange(2) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        // 3. Mode-Specific Configuration
                        AnimatedContent(
                            targetState = config.mode,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "mode_options",
                        ) { mode ->
                            if (mode == GameMode.VS_COMPUTER) {
                                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                    SectionBlock(title = stringResource(R.string.ai_difficulty_title)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            AiDifficulty.entries.forEach { diff ->
                                                SelectableChipButton(
                                                    label = diff.label,
                                                    selected = config.aiDifficulty == diff,
                                                    testTag = "difficulty_${diff.name.lowercase()}",
                                                    onClick = { onAiDifficultyChange(diff) },
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                    }

                                    SectionBlock(title = stringResource(R.string.choose_your_team)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            TeamChoiceButton(
                                                team = Team.SAPPHIRE,
                                                selected = config.humanTeam == Team.SAPPHIRE,
                                                onClick = { onHumanTeamChange(Team.SAPPHIRE) },
                                                modifier = Modifier.weight(1f),
                                            )
                                            TeamChoiceButton(
                                                team = Team.CRIMSON,
                                                selected = config.humanTeam == Team.CRIMSON,
                                                onClick = { onHumanTeamChange(Team.CRIMSON) },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                    SectionBlock(title = stringResource(R.string.team_size_title)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            TeamSize.entries.forEach { size ->
                                                SelectableChipButton(
                                                    label = size.label,
                                                    subLabel = "${size.handSize} cards",
                                                    selected = config.teamSize == size,
                                                    testTag = "team_size_${size.label}",
                                                    onClick = { onTeamSizeChange(size) },
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = FeltElevated.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.22f)),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Shield,
                                                    contentDescription = null,
                                                    tint = AntiqueGold,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                                Column {
                                                    Text(
                                                        text = stringResource(R.string.pass_privacy_label),
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = TextPrimary,
                                                    )
                                                    Text(
                                                        text = stringResource(R.string.pass_privacy_desc),
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = TextSecondary,
                                                    )
                                                }
                                            }
                                            Switch(
                                                checked = config.passScreenPrivacy,
                                                onCheckedChange = onPassPrivacyChange,
                                                modifier = Modifier.testTag("pass_privacy_switch"),
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = WalnutDark,
                                                    checkedTrackColor = AntiqueGold,
                                                ),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Primary Gold CTA Button
                Button(
                    onClick = onDealGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 58.dp)
                        .testTag("deal_game_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AntiqueGold,
                        contentColor = WalnutDark,
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 8.dp,
                        pressedElevation = 2.dp,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.deal_game).uppercase(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.4.sp,
                        ),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun SectionBlock(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = AntiqueGold,
            letterSpacing = 1.1.sp,
        )
        content()
    }
}

@Composable
private fun ModeChoiceCard(
    label: String,
    subLabel: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .heightIn(min = 68.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) AntiqueGold.copy(alpha = 0.18f) else FeltElevated.copy(alpha = 0.65f),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) AntiqueGold else Color.White.copy(alpha = 0.12f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (selected) AntiqueGold else WalnutDark.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) WalnutDark else TextSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) GoldBright else TextPrimary,
                    maxLines = 1,
                )
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun GoalChoicePill(
    count: Int,
    title: String,
    subtitle: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .heightIn(min = 62.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) AntiqueGold.copy(alpha = 0.22f) else FeltElevated.copy(alpha = 0.65f),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) GoldBright else Color.White.copy(alpha = 0.12f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(count) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = if (selected) GoldBright else TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (selected) GoldBright else TextPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun SelectableChipButton(
    label: String,
    subLabel: String? = null,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) AntiqueGold else FeltElevated.copy(alpha = 0.72f),
        border = BorderStroke(
            1.dp,
            if (selected) GoldBright else Color.White.copy(alpha = 0.14f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) WalnutDark else TextPrimary,
                maxLines = 1,
            )
            if (subLabel != null) {
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) WalnutDark.copy(alpha = 0.8f) else TextSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun TeamChoiceButton(
    team: Team,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mainColor = if (team == Team.SAPPHIRE) SapphireMain else CrimsonMain
    val deepColor = if (team == Team.SAPPHIRE) SapphireDeep else CrimsonDeep
    val glowColor = if (team == Team.SAPPHIRE) SapphireGlow else CrimsonGlow

    Surface(
        modifier = modifier
            .heightIn(min = 50.dp)
            .testTag("human_team_${team.name.lowercase()}")
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) mainColor.copy(alpha = 0.25f) else FeltElevated.copy(alpha = 0.65f),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) glowColor else Color.White.copy(alpha = 0.14f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(glowColor, mainColor, deepColor))),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = team.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) Color.White else TextSecondary,
            )
        }
    }
}
