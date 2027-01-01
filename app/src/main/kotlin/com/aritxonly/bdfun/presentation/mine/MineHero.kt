package com.aritxonly.bdfun.ui

import android.graphics.Bitmap
import android.widget.Toast
import com.aritxonly.bdfun.design.rememberCardSurfaceShape
import com.aritxonly.teakui.teakContainerShape
import com.aritxonly.teakui.theme.TeakUiStyle

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aritxonly.bdfun.SpaceBanner
import com.aritxonly.bdfun.core.model.user.UserProfile
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun MineHero(profile: UserProfile?, navigation: MineNavigation, wide: Boolean = false) {
    val context = LocalContext.current
    val revision = MineBackground.revision
    val customUri = remember(revision) { MineBackground.uri(context) }
    val banner = remember(profile?.mid) { MineBannerStateHolder() }
    // 初值直接取上次解码好的图：从视频页返回「我的」时组合重建，同步就有图，不会先露默认头图再换。
    var customBitmap by remember(customUri) { mutableStateOf(MineBackground.cached(customUri)) }
    LaunchedEffect(banner, customUri, profile?.mid, profile?.banner, profile?.bannerFallbacks) {
        if (customUri.isBlank()) {
            customBitmap = null
            banner.load(context, profile, profile?.mid)
            return@LaunchedEffect
        }
        val custom = MineBackground.load(context, customUri)
        customBitmap = custom
        // 自定义图片被删掉或读不出来时退回账号头图，别让头图留白。
        if (custom == null) banner.load(context, profile, profile?.mid)
    }
    // 头图高度回到作者原版（宽屏 208dp / 窄屏 250dp），不再为塞首屏而大幅削减。
    val height = if (wide) 208.dp else 250.dp
    val classic = TeakUiStyle.isClassic
    val shape: androidx.compose.ui.graphics.Shape =
        rememberCardSurfaceShape()
    // 换背景图入口就挂在头图上：点一下挑图，长按（已自定义时）恢复账号头图。
    val pickBanner = rememberMineBackgroundPicker()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val bannerAspect = maxWidth / height
        Box(Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth().then(
                if (wide && !classic) Modifier.clip(teakContainerShape(roundBottom = false)) else Modifier,
            )) {
                // 头图只按图片自身比例裁切，不再套用收藏集装扮的裁切坐标：那套坐标是给竖长图用的，
                // 套到通栏头图上只会显示图片的一个角。
                val bannerLoading = customBitmap == null && customUri.isBlank() &&
                    banner.bitmap == null && !profile?.banner.isNullOrBlank()
                if (bannerLoading) {
                    // 头图还没回来：纯色底 + Miuix 默认加载动画，不再用扫光骨架。
                    Box(
                        Modifier.fillMaxWidth().aspectRatio(bannerAspect)
                            .background(MiuixTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        MiuixLoadingRow(verticalPadding = 0.dp)
                    }
                } else {
                    SpaceBanner(customBitmap ?: banner.bitmap, aspect = bannerAspect)
                }
                // 头图底部渐变回到作者原版：只压暗 18%，不再整段渐到页面背景色。
                Box(Modifier.fillMaxWidth().height(height).background(Brush.verticalGradient(
                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.18f)))))
                // 头图上半部分做点击区：点一下换背景图，长按恢复默认；不覆盖下方资料卡，避免误触。
                if (profile != null || customUri.isNotBlank()) {
                    Box(Modifier.fillMaxWidth().height(height * 0.6f).combinedClickable(
                        onClickLabel = "更换背景图",
                        onClick = pickBanner,
                        onLongClick = if (customUri.isNotBlank()) ({
                            MineBackground.clear(context)
                            Toast.makeText(context, "已恢复默认背景图", Toast.LENGTH_SHORT).show()
                        }) else null,
                    ))
                }
            }
            // 资料卡叠加位置与左右留白沿用作者原版：上探 30dp，窄屏左右各 14dp。
            Box(Modifier.fillMaxWidth().padding(top = height - 30.dp)
                .padding(horizontal = if (wide || classic) 0.dp else 14.dp)) {
                if (profile != null) MineProfileCard(profile, shape, navigation)
                else MineGuest(shape, navigation.onLogin)
            }
        }
    }
}
