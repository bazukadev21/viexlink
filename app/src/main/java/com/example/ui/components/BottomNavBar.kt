package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HolidayCrimson
import com.example.ui.theme.HolidayGold
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.VexObsidian
import com.example.ui.theme.VexOutline
import com.example.ui.theme.VexSurfaceLow
import com.example.ui.theme.VexTextMuted
import com.example.ui.theme.VexTextPrimary

enum class VexTab {
    HOME,
    EXPLORE,
    SAVED,
    PROFILE,
}

/**
 * Clean 5-equal-column bottom navigation bar:
 * [Inicio] [Explorar] [+] [Guardados] [Perfil]
 * Zero overlapping labels, hairline top divider, fine outlined icons.
 */
@Composable
fun VexBottomNavBar(
    selectedTab: VexTab,
    onSelectTab: (VexTab) -> Unit,
    onPublishClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isChristmasSeason = rememberIsChristmasSeason()
    Surface(
        color = VexSurfaceLow,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 0.8.dp, color = VexOutline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(68.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NavTabItem(
                    label = "Inicio",
                    selected = selectedTab == VexTab.HOME,
                    selectedIcon = Icons.Rounded.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    testTag = "nav_home",
                    onClick = { onSelectTab(VexTab.HOME) },
                    modifier = Modifier.weight(1f),
                )
                NavTabItem(
                    label = "Explorar",
                    selected = selectedTab == VexTab.EXPLORE,
                    selectedIcon = Icons.Rounded.Explore,
                    unselectedIcon = Icons.Outlined.Explore,
                    testTag = "nav_explore",
                    onClick = { onSelectTab(VexTab.EXPLORE) },
                    modifier = Modifier.weight(1f),
                )
                // Column 3: Centered floating circular '+' button — isolated in its own equal column
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (isChristmasSeason) {
                                    Brush.linearGradient(
                                        colors = listOf(HolidayCrimson, HolidayGold)
                                    )
                                } else {
                                    Brush.linearGradient(
                                        colors = listOf(VexTextPrimary, NeonCyan.copy(alpha = 0.88f))
                                    )
                                }
                            )
                            .border(
                                if (isChristmasSeason) 1.2.dp else 0.8.dp,
                                if (isChristmasSeason) HolidayGold.copy(alpha = 0.8f) else VexTextPrimary.copy(alpha = 0.25f),
                                CircleShape,
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                onClick = onPublishClick,
                            )
                            .testTag("nav_publish_fab"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Publicar APK",
                            tint = VexObsidian,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    if (isChristmasSeason) {
                        FestiveButtonSnowCap(
                            visible = true,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .size(width = 40.dp, height = 12.dp),
                        )
                    }
                }
                NavTabItem(
                    label = "Guardados",
                    selected = selectedTab == VexTab.SAVED,
                    selectedIcon = Icons.Rounded.Bookmark,
                    unselectedIcon = Icons.Outlined.BookmarkBorder,
                    testTag = "nav_saved",
                    onClick = { onSelectTab(VexTab.SAVED) },
                    modifier = Modifier.weight(1f),
                )
                NavTabItem(
                    label = "Perfil",
                    selected = selectedTab == VexTab.PROFILE,
                    selectedIcon = Icons.Rounded.Person,
                    unselectedIcon = Icons.Outlined.PersonOutline,
                    testTag = "nav_profile",
                    onClick = { onSelectTab(VexTab.PROFILE) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun NavTabItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor = if (selected) VexTextPrimary else VexTextMuted
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true),
                onClick = onClick,
            )
            .testTag(testTag),
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
