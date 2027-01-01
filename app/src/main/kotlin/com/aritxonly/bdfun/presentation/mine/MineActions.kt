package com.aritxonly.bdfun.ui

import com.aritxonly.teakui.icons.AdaptiveTeakUIIcons.Companion.current as teakIcons
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aritxonly.bdfun.feature.mine.application.*
import com.aritxonly.teakui.icons.AppGlyph
import com.aritxonly.teakui.icons.ResourceGlyph
import top.yukonga.miuix.kmp.theme.MiuixTheme

internal val MineBlue = Color(0xFF3C9BD9)

/** 常用功能图标取主题品牌色（默认 AC 粉），与页面强调色保持一致。 */
private val MineAccent: Color
    @Composable get() = com.aritxonly.bdfun.AppAccent

@Composable
internal fun MineQuickActions(cardShape: androidx.compose.ui.graphics.Shape, navigation: MineNavigation) {
    val colors = MiuixTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(colors.surfaceContainer)
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuickAction("离线缓存", Modifier.weight(1f), onClick = navigation.onOpenCache) {
            androidx.compose.material3.Icon(teakIcons.Download, null, Modifier.size(20.dp), tint = MineAccent)
        }
        QuickAction("历史记录", Modifier.weight(1f), onClick = navigation.onOpenHistory) {
            androidx.compose.material3.Icon(teakIcons.Recent, null, Modifier.size(20.dp), tint = MineAccent)
        }
        QuickAction("我的收藏", Modifier.weight(1f), onClick = navigation.onOpenLibrary) {
            ResourceGlyph(res = TeakIcon.Star, tint = MineAccent, size = 20.dp)
        }
        QuickAction("稍后再看", Modifier.weight(1f), onClick = navigation.onOpenWatchLater) {
            androidx.compose.material3.Icon(teakIcons.SearchDevice, null, Modifier.size(20.dp), tint = MineAccent)
        }
    }
}

@Composable
internal fun StatCell(label: String, value: Long, modifier: Modifier = Modifier) {
    val colors = MiuixTheme.colorScheme
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = formatCount(value),
            color = colors.onBackground,
            fontSize = 16.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(text = label, color = colors.onBackgroundVariant, fontSize = 10.sp, lineHeight = 13.sp)
    }
}

/** 紧凑统计：数字和标签挤在一行，我的页里关注/订阅者/获赞只占一行高度。 */
@Composable
internal fun StatInline(label: String, value: Long, modifier: Modifier = Modifier) {
    val colors = MiuixTheme.colorScheme
    Row(modifier = modifier, verticalAlignment = Alignment.Bottom) {
        Text(
            text = formatCount(value),
            color = colors.onBackground,
            fontSize = 13.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.width(3.dp))
        Text(text = label, color = colors.onBackgroundVariant, fontSize = 10.sp, lineHeight = 13.sp)
    }
}

@Composable
private fun QuickAction(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    icon: @Composable () -> Unit,
) {
    val colors = MiuixTheme.colorScheme
    val haptics = rememberTeakHaptics()
    Column(
        modifier = modifier.clickable(interactionSource = null, indication = null) { haptics.tap(); onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.size(26.dp), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.height(3.dp))
        Text(text = label, color = colors.onBackground, fontSize = 10.5.sp)
    }
}

@Composable
internal fun MineRow(
    text: String,
    color: Color? = null,
    trailingText: String = "",
    onClick: () -> Unit,
) {
    val colors = MiuixTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            color = color ?: colors.onBackground,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (trailingText.isNotEmpty()) {
                Text(text = trailingText, color = colors.outline, fontSize = 12.sp)
                Spacer(Modifier.width(4.dp))
            }
            AppGlyph(teakIcons.ArrowRight, colors.outline, size = 12.dp)
        }
    }
}
