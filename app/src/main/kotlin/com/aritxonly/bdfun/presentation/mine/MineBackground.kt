package com.aritxonly.bdfun.ui

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.size.Scale

/**
 * 「我的」页头图的自定义背景图。
 *
 * 只记录用户自己挑的本地图片，不动账号头像与空间头图；空串表示继续用账号头图。
 * 图片按 1440 上限等比解码，够铺满通栏，又不会因为原图过大把首屏拖慢。
 */
internal object MineBackground {
    private const val PREFS = "mine_background"
    private const val KEY = "image_uri"

    private var prefs: SharedPreferences? = null
    private var cached = ""
    private var loader: ImageLoader? = null

    // 解码结果按 URI 常驻内存。从视频页等页面返回「我的」时组合会重建，能同步拿到上一张图，
    // 不必先露一帧账号头图再换成自定义背景（那就是退出播放时看到的闪屏）。
    private val frames = mutableMapOf<String, Bitmap>()

    /** 每次设置/清除后自增，读取方据此重组。 */
    var revision by mutableStateOf(0)
        private set

    private fun store(context: Context): SharedPreferences {
        prefs?.let { return it }
        val created = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = created
        cached = created.getString(KEY, "").orEmpty()
        return created
    }

    /** 当前生效的自定义图片 URI，空串表示使用账号头图。 */
    fun uri(context: Context): String {
        store(context)
        return cached
    }

    fun set(context: Context, imageUri: String) {
        store(context).edit().putString(KEY, imageUri).apply()
        cached = imageUri
        revision++
    }

    fun clear(context: Context) = set(context, "")

    /** 已经解码好的图片，没有就返回 null；给组合的初值用，避免返回页面时先闪一帧旧头图。 */
    fun cached(imageUri: String): Bitmap? = if (imageUri.isBlank()) null else frames[imageUri]

    suspend fun load(context: Context, imageUri: String): Bitmap? {
        if (imageUri.isBlank()) return null
        frames[imageUri]?.let { return it }
        val loaded = runCatching {
            val app = context.applicationContext
            val imageLoader = loader ?: ImageLoader(app).also { loader = it }
            val request = ImageRequest.Builder(app)
                .data(imageUri)
                .allowHardware(false)
                // 通栏头图最宽也就屏宽，1440 已足够，再大只会白占内存。
                .size(1440, 1440)
                .scale(Scale.FIT)
                .build()
            val result = imageLoader.execute(request)
            (result as? SuccessResult)?.drawable?.toBitmap()
        }.getOrNull() ?: return null
        // 换图后旧图及时释放，只留当前这一张。
        frames.clear()
        frames[imageUri] = loaded
        return loaded
    }
}

/**
 * 点头图换背景图：挑完立刻持久化读权限，之后进应用也能直接读这张图。
 * 换图入口只挂在「我的」页头图上，设置里不再单独放开关。
 */
@Composable
internal fun rememberMineBackgroundPicker(): () -> Unit {
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            MineBackground.set(context, uri.toString())
        }
    }
    return {
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
}
