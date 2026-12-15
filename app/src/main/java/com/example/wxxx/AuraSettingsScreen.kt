package com.example.wxxx

/**
 * =========================================================================================
 * ⚙️ Aura 23.0 设置中心与二级全屏交互系统 (AuraSettingsScreen.kt)
 * =========================================================================================
 * 【工程定位】：
 * 本文件承载 Aura 应用的二级配置中心、沉浸式子页面路由系统以及物理果冻粒子游乐场。
 *
 * 【核心系统一览】：
 * 1. Soft Minimalist 纯色基底与 112.dp 液态拉丝头像名片（已登录态触发前摄吸入动效与悬浮资料胶囊）
 * 2. 二级全屏子页面路由状态机（个人主页、勋章系统、云账号认证与详情、应用主题、安全应用锁、身份验证器、照片数量、存储空间、小组件保活、推广二维码、检查更新、实验室等）
 * 3. 沉浸式导航底栏联动隐藏机制（onSubScreenChange 驱动外部底栏滑出隐藏）与 PredictiveBack 预测性侧滑
 * 4. 高清二维码展示与 MediaStore 原子保存到相册操作
 * 5. GitHub API 检查更新与协程流式 OTA 下载 / FileProvider 安全安装
 * =========================================================================================
 */

import android.app.Activity
import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.PersistableBundle
import android.os.SystemClock
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.toMutableStateList
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.imageLoader
import com.example.wxxx.ui.theme.GoogleSansFontFamily
import com.example.wxxx.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * 🛠️ AuraSettingsScreen - 官方主设置页 (ChatGPT Soft Minimalist 分组大卡片架构)
 *
 * 架构特点：
 * 1. 纯净柔光基底：采用 Soft Minimalist 纯色背景（浅色 #FAFAFA / 深色 #0D0D0F）与可选果冻粒子游乐场。
 * 2. 顶部个人名片：112.dp 液态拉丝头像名片，已登录态支持前摄吸入动效与上滑悬浮资料胶囊。
 * 3. ChatGPT 风格分组卡片：统一 24.dp 圆角大卡片、0.8.dp 细描边、0.75.dp 通栏分割线与右向箭头。
 * 4. 二级全屏导航框架：内置平滑水平滑入/滑出与预测性侧滑架构，覆盖个人主页、勋章、云账号及系统偏好控制台。
 */

data class AuraSettingsItemConfig(
    val id: String,
    val title: String,
    val iconRes: Int? = null,
    val iconVector: ImageVector? = null,
    val badgeText: String? = null // 💡 状态驱动小灯牌文本（如 "新版本"），为 null 时完全不渲染
)

data class AuraSettingsSectionConfig(
    val title: String,
    val items: List<AuraSettingsItemConfig>
)

internal val PROFILE_AVATAR_PATH_KEY = stringPreferencesKey("profile_avatar_path")
private val LAST_CUSTOM_AVATAR_PATH_KEY = stringPreferencesKey("profile_last_custom_avatar_path")
private val PROFILE_NICKNAME_KEY = stringPreferencesKey("profile_nickname")
private val UNLOCKED_MEDAL_IDS_KEY = stringPreferencesKey("unlocked_medal_ids")
private val UNLOCKED_MEDAL_DATES_KEY = stringPreferencesKey("unlocked_medal_dates")
private const val LOCAL_MEDAL_EQUIP_PREFS_NAME = "aura_local_medal_equip"
private const val LOCAL_EQUIPPED_MEDAL_IDS_KEY = "equipped_medal_ids"

private fun sanitizeEquippedMedalIds(
    ids: Iterable<String>,
    unlockedIds: Set<String>
): List<String> = ids.asSequence()
    .map { it.trim() }
    .filter { it.isNotEmpty() && it in unlockedIds }
    .distinct()
    .take(5)
    .toList()

private fun parseEquippedMedalIds(
    raw: String,
    unlockedIds: Set<String>
): List<String> = if (raw.isBlank()) {
    emptyList()
} else {
    sanitizeEquippedMedalIds(raw.split(","), unlockedIds)
}
private const val DEFAULT_GUEST_NICKNAME = "你好"
private const val LEGACY_DEFAULT_NICKNAME = "Aura 用户"

private fun resolveDefaultNickname(cloudSession: AuraCloudSessionState): String {
    return if (cloudSession.isLoggedIn && cloudSession.email.isNotBlank()) {
        cloudSession.email.substringBefore('@').ifBlank { cloudSession.email }
    } else {
        DEFAULT_GUEST_NICKNAME
    }
}
private const val PROFILE_SUBSCREEN_ID = "profile"
private const val MEDALS_SUBSCREEN_ID = "medals"
private const val MEDALS_REDEEM_SUBSCREEN_ID = "medals_redeem"
private const val MEDALS_CELEBRATE_SUBSCREEN_ID = "medals_celebrate"
private const val ACCOUNT_AUTH_SUBSCREEN_ID = "account_auth"
private const val ACCOUNT_DETAIL_SUBSCREEN_ID = "account_detail"
private const val WIDGET_KEEP_ALIVE_SUBSCREEN_ID = "widget_keep_alive"

private fun formatCurrentUnlockDate(nowMillis: Long = System.currentTimeMillis()): String {
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val year = cal.get(Calendar.YEAR)
    val month = cal.get(Calendar.MONTH) + 1
    val day = cal.get(Calendar.DAY_OF_MONTH)
    return "$year.$month.$day"
}

private fun parseUnlockedMedalDates(raw: String): Map<String, String> {
    if (raw.isBlank()) return emptyMap()
    val result = LinkedHashMap<String, String>()
    for (entry in raw.split(",")) {
        val trimmed = entry.trim()
        val sepIdx = trimmed.indexOf(':')
        if (sepIdx > 0 && sepIdx < trimmed.lastIndex) {
            val id = trimmed.substring(0, sepIdx).trim()
            val date = trimmed.substring(sepIdx + 1).trim()
            if (id.isNotEmpty() && date.isNotEmpty()) {
                result[id] = date
            }
        }
    }
    return result
}

private fun serializeUnlockedMedalDates(dates: Map<String, String>): String =
    dates.entries.joinToString(",") { "${it.key}:${it.value}" }

@Composable
internal fun rememberProfileAvatarPainter(avatarPath: String?): Painter {
    val decodedPainter = remember(avatarPath) {
        if (!avatarPath.isNullOrBlank()) {
            runCatching {
                val file = File(avatarPath)
                if (file.exists() && file.isFile) {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(file.absolutePath, bounds)
                    val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
                    var sampleSize = 1
                    while (maxSide > 0 && (maxSide / sampleSize) > 1024) {
                        sampleSize *= 2
                    }
                    val decodeOpts = BitmapFactory.Options().apply {
                        inSampleSize = sampleSize
                        inPreferredConfig = Bitmap.Config.ARGB_8888
                    }
                    BitmapFactory.decodeFile(file.absolutePath, decodeOpts)?.let { bitmap ->
                        BitmapPainter(bitmap.asImageBitmap())
                    }
                } else {
                    null
                }
            }.getOrNull()
        } else {
            null
        }
    }
    return decodedPainter ?: rememberVectorPainter(image = Icons.Rounded.Person)
}

private suspend fun deletePrivateAvatarFileSafely(context: Context, path: String?) {
    if (path.isNullOrBlank()) return
    withContext(Dispatchers.IO) {
        runCatching {
            val file = File(path)
            if (file.exists() && file.isFile) {
                val filesDirCanonical = context.filesDir.canonicalFile
                val canonical = file.canonicalFile
                if (canonical.path.startsWith(filesDirCanonical.path + File.separator)) {
                    canonical.delete()
                }
            }
        }
    }
}

private suspend fun saveCustomAvatarFromUri(
    context: Context,
    uri: Uri,
    oldAvatarPath: String?
): String? = withContext(Dispatchers.IO) {
    val savedTempPath = MemorialRepository.getInstance(context).saveImageToPrivateStorage(uri)
        ?: return@withContext null
    val sourceFile = File(savedTempPath)
    if (!sourceFile.exists() || !sourceFile.isFile) return@withContext null

    val profileDir = File(context.filesDir, "aura_profile").apply {
        if (!exists()) mkdirs()
    }
    val ext = sourceFile.extension.ifBlank { "jpg" }
    val targetFile = File(profileDir, "avatar_${System.currentTimeMillis()}.$ext")
    val moved = runCatching {
        if (sourceFile.renameTo(targetFile)) {
            true
        } else {
            sourceFile.copyTo(targetFile, overwrite = true)
            sourceFile.delete()
            true
        }
    }.getOrDefault(false)

    if (!moved || !targetFile.exists()) return@withContext null

    if (!oldAvatarPath.isNullOrBlank()) {
        runCatching {
            val oldFile = File(oldAvatarPath).canonicalFile
            val targetCanonical = targetFile.canonicalFile
            val filesDirCanonical = context.filesDir.canonicalFile
            if (oldFile != targetCanonical &&
                oldFile.exists() &&
                oldFile.isFile &&
                oldFile.path.startsWith(filesDirCanonical.path + File.separator)
            ) {
                oldFile.delete()
            }
        }
    }
    targetFile.absolutePath
}

// =========================================================================================
// ⚙️ [设置中心主控界面与二级路由调度系统：AuraSettingsScreen]
// 【灵魂三问】：
// 1. 这是什么？
//    - 这是 Aura 23.0 的设置中枢与多级全屏子页面状态机调度容器。
// 2. 它能干什么？
//    - 展示云端账号入口及核心设置项，支持照片展示数量、应用主题、天气效果、应用锁、身份验证器、缓存清理、小组件保活、二维码分享、检查更新与实验室；
//    - 监听 activeSubScreenId 路由状态，在进入子页面时通过 onSubScreenChange(true) 通知外部隐藏底栏，
//      返回主设置时通过 onSubScreenChange(false) 恢复底栏显示；
//    - 通过 PredictiveBackHandler 接管系统侧滑与返回键，优先执行 SharedAxisX 预测性出栈。
// 3. 怎么调整参数？
//    - 若需增加新的设置分组/条目：在 sections 配置列表中添加 AuraSettingsSectionConfig。
//    - 若需调整默认画框数量：修改 currentCount 等参数默认值。
// =========================================================================================
internal const val AURA_AXIS_ENTER_SPLIT = 0.38f
internal const val AURA_AXIS_EXIT_SPLIT = 0.58f
internal const val AURA_AXIS_SHIFT_FRACTION = 0.14f
internal const val AURA_AXIS_MAX_FEATHER_DP = 48f
internal const val AURA_AXIS_SUBJECT_PARALLAX_FRACTION = 0.04f
internal val AuraAxisCommitSpringSpec = spring<Float>(dampingRatio = 1f, stiffness = 430f)
internal val AuraAxisCancelSpringSpec = spring<Float>(dampingRatio = 0.92f, stiffness = 420f)

internal fun auraAxisFadeSplit(isExitTransition: Boolean): Float =
    if (isExitTransition) AURA_AXIS_EXIT_SPLIT else AURA_AXIS_ENTER_SPLIT

internal fun auraAxisUnderlayFraction(progress: Float, isExitTransition: Boolean): Float {
    val p = progress.coerceIn(0f, 1f)
    val split = auraAxisFadeSplit(isExitTransition)
    return (p / split).coerceIn(0f, 1f)
}

internal fun auraAxisOverlayFraction(progress: Float, isExitTransition: Boolean): Float {
    val p = progress.coerceIn(0f, 1f)
    val split = auraAxisFadeSplit(isExitTransition)
    return ((p - split) / (1f - split)).coerceIn(0f, 1f)
}

internal fun auraAxisUnderlayAlpha(u: Float): Float =
    1f - u.coerceIn(0f, 1f)

internal fun auraAxisUnderlayTranslationX(widthPx: Float, u: Float): Float =
    -widthPx * AURA_AXIS_SHIFT_FRACTION * u.coerceIn(0f, 1f)

internal fun auraAxisOverlayTranslationX(widthPx: Float, v: Float): Float =
    widthPx * AURA_AXIS_SHIFT_FRACTION * (1f - v.coerceIn(0f, 1f))

internal fun auraAxisEdgeFeatherWidthPx(v: Float, maxFeatherPx: Float): Float {
    if (v >= 0.999f) return 0f
    return maxFeatherPx.coerceAtLeast(0f) * (1f - v.coerceIn(0f, 1f))
}

internal fun auraAxisSubjectParallaxPx(v: Float, widthPx: Float): Float =
    widthPx * AURA_AXIS_SUBJECT_PARALLAX_FRACTION * (1f - v.coerceIn(0f, 1f))

internal fun Modifier.auraPredictiveEdgeFeather(
    enabled: Boolean,
    featherWidthProvider: () -> Float,
    edgeColor: Color = Color(0xFFFAFAFA)
): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    if (!enabled || w <= 0f || h <= 0f) {
        return@drawWithCache onDrawWithContent {
            drawContent()
        }
    }
    val maxFeatherPx = AURA_AXIS_MAX_FEATHER_DP.dp.toPx().coerceAtLeast(1f)
    // 移除全屏 CompositingStrategy.Offscreen 与 DstIn，改用缓存水平渐变边缘遮罩实现 120Hz 零 FBO 无接缝过渡
    val featherBrush = Brush.horizontalGradient(
        0.00f to edgeColor.copy(alpha = 0.94f),
        0.20f to edgeColor.copy(alpha = 0.78f),
        0.40f to edgeColor.copy(alpha = 0.50f),
        0.62f to edgeColor.copy(alpha = 0.22f),
        0.82f to edgeColor.copy(alpha = 0.06f),
        1.00f to Color.Transparent,
        startX = 0f,
        endX = maxFeatherPx
    )
    onDrawWithContent {
        drawContent()
        val currentFeatherPx = featherWidthProvider().coerceIn(0f, maxFeatherPx)
        if (currentFeatherPx <= 0.5f) return@onDrawWithContent
        val scaleX = (currentFeatherPx / maxFeatherPx).coerceIn(0f, 1f)
        withTransform({
            scale(scaleX = scaleX, scaleY = 1f, pivot = Offset.Zero)
        }) {
            drawRect(
                brush = featherBrush,
                topLeft = Offset.Zero,
                size = Size(maxFeatherPx, h)
            )
        }
    }
}

@Composable
fun AuraSettingsScreen(
    currentCount: Int = 7,
    onCountChange: (Int) -> Unit = {},
    themeMode: AppThemeMode = AppThemeMode.MODE_LIGHT,
    onThemeChange: (AppThemeMode) -> Unit = {},
    isBiometricLockEnabled: Boolean = false,
    lockTimeoutMinutes: Int = 0,
    onToggleBiometricLock: (Boolean) -> Unit = {},
    onTimeoutChange: (Int) -> Unit = {},
    onSubScreenChange: (Boolean) -> Unit = {},
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState(),
    isPageVisible: Boolean = true,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDarkTheme = LocalIsDarkTheme.current
    val view = LocalView.current
    val profileScope = rememberCoroutineScope()

    val profilePrefs by context.dataStore.data.collectAsState(initial = null)
    val cloudSession by AuraCloudAccountManager.sessionFlow(context).collectAsState()
    val isAmbientEffectEnabled by remember(context) { ambientEffectFlow(context) }.collectAsState(
        initial = ExperimentalPrefsCache.isAmbientEffectEnabled
    )
    val avatarPath = profilePrefs?.get(PROFILE_AVATAR_PATH_KEY)?.takeIf { it.isNotBlank() }
    val rawLastCustomAvatarPath = profilePrefs?.get(LAST_CUSTOM_AVATAR_PATH_KEY)?.takeIf { it.isNotBlank() }
    val lastCustomAvatarPath = remember(rawLastCustomAvatarPath, avatarPath) {
        val candidate = rawLastCustomAvatarPath ?: avatarPath
        candidate?.takeIf { File(it).let { file -> file.exists() && file.isFile } }
    }
    val defaultAvatarStyleIndex = (profilePrefs?.get(PROFILE_DEFAULT_AVATAR_STYLE_KEY) ?: 2).coerceIn(0, 2)
    val customNickname = profilePrefs?.get(PROFILE_NICKNAME_KEY)?.trim()?.takeIf {
        it.isNotEmpty() && it != LEGACY_DEFAULT_NICKNAME && it != DEFAULT_GUEST_NICKNAME
    }
    val nickname = customNickname ?: resolveDefaultNickname(cloudSession)
    val unlockedMedalIdsRaw = profilePrefs?.get(UNLOCKED_MEDAL_IDS_KEY) ?: ""
    val unlockedMedalIds = remember(unlockedMedalIdsRaw) {
        if (unlockedMedalIdsRaw.isBlank()) {
            emptySet()
        } else {
            unlockedMedalIdsRaw.split(",")
                .asSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()
        }
    }
    val unlockedMedalDatesRaw = profilePrefs?.get(UNLOCKED_MEDAL_DATES_KEY) ?: ""
    val unlockedMedalDates = remember(profilePrefs) {
        parseUnlockedMedalDates(unlockedMedalDatesRaw)
    }
    val localEquipPrefs = remember(context) {
        context.getSharedPreferences(LOCAL_MEDAL_EQUIP_PREFS_NAME, Context.MODE_PRIVATE)
    }
    var localEquippedMedalIdsState by remember {
        mutableStateOf(localEquipPrefs.getString(LOCAL_EQUIPPED_MEDAL_IDS_KEY, "") ?: "")
    }
    DisposableEffect(localEquipPrefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
            if (key == LOCAL_EQUIPPED_MEDAL_IDS_KEY || key == null) {
                localEquippedMedalIdsState = prefs.getString(LOCAL_EQUIPPED_MEDAL_IDS_KEY, "") ?: ""
            }
        }
        localEquipPrefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            localEquipPrefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }
    val equippedMedalIds = remember(localEquippedMedalIdsState, unlockedMedalIds) {
        parseEquippedMedalIds(localEquippedMedalIdsState, unlockedMedalIds)
    }
    val onToggleEquipMedal: (String) -> Unit = { medalId ->
        if (cloudSession.isLoggedIn && medalId in unlockedMedalIds) {
            val current = parseEquippedMedalIds(
                localEquipPrefs.getString(LOCAL_EQUIPPED_MEDAL_IDS_KEY, "") ?: "",
                unlockedMedalIds
            ).toMutableList()
            val changed = if (medalId in current) {
                current.remove(medalId)
                true
            } else if (current.size < 5) {
                current.add(medalId)
                true
            } else {
                false
            }
            if (changed) {
                val updatedRaw = current.joinToString(",")
                localEquipPrefs.edit().putString(LOCAL_EQUIPPED_MEDAL_IDS_KEY, updatedRaw).apply()
                localEquippedMedalIdsState = updatedRaw
                profileScope.launch {
                    pushLocalProfileToCloudSilently(context)
                }
            }
        }
    }
    LaunchedEffect(profilePrefs, unlockedMedalIds) {
        if (profilePrefs != null) {
            val missingIds = unlockedMedalIds.filter { it !in unlockedMedalDates }
            if (missingIds.isNotEmpty()) {
                val today = formatCurrentUnlockDate()
                try {
                    context.dataStore.edit { prefs ->
                        val existing = parseUnlockedMedalDates(prefs[UNLOCKED_MEDAL_DATES_KEY] ?: "").toMutableMap()
                        var changed = false
                        for (id in missingIds) {
                            if (id !in existing) {
                                existing[id] = today
                                changed = true
                            }
                        }
                        if (changed) {
                            prefs[UNLOCKED_MEDAL_DATES_KEY] = serializeUnlockedMedalDates(existing)
                        }
                    }
                    android.app.backup.BackupManager(context).dataChanged()
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                }
            }
        }
    }
    var celebratingMedalId by rememberSaveable { mutableStateOf("developer") }
    var pendingFocusMedalId by rememberSaveable { mutableStateOf<String?>(null) }
    val avatarPainter = rememberProfileAvatarPainter(avatarPath)
    val hasCustomAvatar = remember(avatarPath) {
        !avatarPath.isNullOrBlank() && File(avatarPath).let { it.exists() && it.isFile }
    }
    val latestAvatarPath by rememberUpdatedState(avatarPath)
    val latestLastCustomAvatarPath by rememberUpdatedState(lastCustomAvatarPath)

    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        MainActivity.skipNextBackgroundLock = false
        if (uri != null) {
            val previousPath = latestLastCustomAvatarPath ?: latestAvatarPath
            profileScope.launch {
                val newPath = saveCustomAvatarFromUri(context, uri, previousPath)
                if (newPath != null) {
                    context.dataStore.edit { prefs ->
                        prefs[PROFILE_AVATAR_PATH_KEY] = newPath
                        prefs[LAST_CUSTOM_AVATAR_PATH_KEY] = newPath
                    }
                    if (AuraCloudAccountManager.currentSession(context).isLoggedIn) {
                        try {
                            val uploadRes = AuraCloudAccountManager.uploadAvatarAndGetUrl(context, File(newPath))
                            if (uploadRes.isSuccess) {
                                pushLocalProfileToCloudSilently(context)
                            }
                        } catch (e: Exception) {
                            if (e is CancellationException) throw e
                        }
                    }
                } else {
                    Toast.makeText(context, "无法读取所选图片", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val launchAvatarPicker: () -> Unit = {
        MainActivity.skipNextBackgroundLock = true
        try {
            avatarPickerLauncher.launch("image/*")
        } catch (_: Exception) {
            MainActivity.skipNextBackgroundLock = false
            Toast.makeText(context, "无法打开系统相册", Toast.LENGTH_SHORT).show()
        }
    }

    // 🌟 路由栈（SnapshotStateList<String> + listSaver 状态持久化）集中管理子页面层级与单连续视差状态机
    val subScreenBackStack = rememberSaveable(
        saver = listSaver(
            save = { it.toList() },
            restore = { it.toMutableStateList() }
        )
    ) { mutableStateListOf<String>() }
    val transitionProgress = remember { Animatable(if (subScreenBackStack.isNotEmpty()) 1f else 0f) }
    var isExitTransition by remember { mutableStateOf(false) }
    var isPopping by remember { mutableStateOf(false) }
    var isCanceling by remember { mutableStateOf(false) }
    var isSwiping by remember { mutableStateOf(false) }
    var gestureGeneration by remember { mutableIntStateOf(0) }
    var lastItemClickTime by remember { mutableLongStateOf(0L) }
    val activeSubScreenId = subScreenBackStack.lastOrNull()
    val isProfileOpen = activeSubScreenId == PROFILE_SUBSCREEN_ID
    val isProfileHeroActive by remember {
        derivedStateOf {
            subScreenBackStack.size == 1 &&
                subScreenBackStack.lastOrNull() == PROFILE_SUBSCREEN_ID &&
                transitionProgress.value > 0f
        }
    }

    // 🌟 子页面统一出栈收口：手势代际令牌 + 防连点/回弹锁，且当退场推进至 0.35f 附近时同步唤醒底栏
    val commitPopSubScreen: (String?) -> Unit = { expectedScreenId ->
        val stackMatch = expectedScreenId == null || subScreenBackStack.lastOrNull() == expectedScreenId
        if (!isPopping && !isCanceling && subScreenBackStack.isNotEmpty() && stackMatch) {
            val popGen = ++gestureGeneration
            isPopping = true
            isExitTransition = true
            val returningToHome = subScreenBackStack.size <= 1
            profileScope.launch(start = CoroutineStart.UNDISPATCHED) {
                val bottomBarSyncJob = if (returningToHome) {
                    launch(start = CoroutineStart.UNDISPATCHED) {
                        snapshotFlow { transitionProgress.value }
                            .first { it <= 0.35f }
                        if (gestureGeneration == popGen && subScreenBackStack.size <= 1) {
                            onSubScreenChange(false)
                        }
                    }
                } else null
                try {
                    transitionProgress.animateTo(
                        targetValue = 0f,
                        animationSpec = AuraAxisCommitSpringSpec
                    )
                    if (subScreenBackStack.isNotEmpty()) {
                        subScreenBackStack.removeAt(subScreenBackStack.lastIndex)
                    }
                    val hasRemaining = subScreenBackStack.isNotEmpty()
                    onSubScreenChange(hasRemaining)
                    transitionProgress.snapTo(if (hasRemaining) 1f else 0f)
                } finally {
                    bottomBarSyncJob?.cancel()
                    if (gestureGeneration == popGen) {
                        isExitTransition = false
                        isSwiping = false
                    }
                    isPopping = false
                }
            }
        }
    }

    // 🌟 子页面 Push：带 400ms 防抖、立即同步通知底栏，并执行 GPT 同款 SharedAxisX 无过冲推入
    val pushSubScreen: (String) -> Unit = { screenId ->
        val now = SystemClock.elapsedRealtime()
        if (!isPopping && !isCanceling && now - lastItemClickTime >= 400L) {
            lastItemClickTime = now
            if (subScreenBackStack.lastOrNull() != screenId) {
                gestureGeneration++
                profileScope.launch(start = CoroutineStart.UNDISPATCHED) {
                    isExitTransition = false
                    isSwiping = false
                    transitionProgress.snapTo(0f)
                    subScreenBackStack.add(screenId)
                    onSubScreenChange(true)
                    transitionProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = AuraAxisCommitSpringSpec
                    )
                }
            }
        }
    }

    // 🌟 子页面 Pop：左上角返回按钮与编程返回统一收口
    val popSubScreen: () -> Unit = {
        if (!isSwiping) {
            commitPopSubScreen(null)
        }
    }

    // 🌟 栈顶替换：用于从三级兑换页无缝跃迁至四级庆祝页或认证态切换，保持进度 1f 无多余滑出
    val replaceTopSubScreen: (String) -> Unit = { screenId ->
        if (!isPopping && !isCanceling) {
            gestureGeneration++
            if (subScreenBackStack.isNotEmpty()) {
                subScreenBackStack[subScreenBackStack.lastIndex] = screenId
            } else {
                subScreenBackStack.add(screenId)
            }
            onSubScreenChange(true)
            profileScope.launch(start = CoroutineStart.UNDISPATCHED) {
                isExitTransition = false
                isSwiping = false
                transitionProgress.snapTo(1f)
            }
        }
    }

    // 🌟 全局响应式状态驱动：直接监听 UpdateManager 全局版本更新流
    val hasNewVersion by UpdateManager.hasNewVersion.collectAsState()

    // 🌟 进入设置页时，若尚未进行过云端版本检测，静默在后台触发一次现有 checkUpdate 以同步灯牌状态
    LaunchedEffect(Unit) {
        if (UpdateManager.latestReleaseInfo.value == null) {
            try {
                val currentAppVersion = try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        context.packageManager.getPackageInfo(
                            context.packageName,
                            android.content.pm.PackageManager.PackageInfoFlags.of(0)
                        ).versionName ?: UpdateManager.AURA_CURRENT_VERSION
                    } else {
                        @Suppress("DEPRECATION")
                        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: UpdateManager.AURA_CURRENT_VERSION
                    }
                } catch (e: Exception) {
                    UpdateManager.AURA_CURRENT_VERSION
                }
                UpdateManager.checkUpdate(currentVersion = currentAppVersion)
            } catch (_: Exception) {}
        }
    }

    // 🌟 异步生命周期保底：确保在任何异常销毁分支同步恢复底栏与状态栏图标亮度
    LaunchedEffect(activeSubScreenId) {
        onSubScreenChange(activeSubScreenId != null)
    }
    val useDarkStatusBarOverlay by remember {
        derivedStateOf {
            activeSubScreenId == MEDALS_SUBSCREEN_ID &&
                (!isExitTransition || auraAxisOverlayFraction(transitionProgress.value, true) >= 0.55f)
        }
    }
    LaunchedEffect(useDarkStatusBarOverlay, isDarkTheme) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = if (useDarkStatusBarOverlay) {
            false
        } else {
            !isDarkTheme
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            onSubScreenChange(false)
        }
    }

    // 预测性返回手势与系统返回键集中调度：手势代际令牌 + 退出/回弹互斥，杜绝连滑越级出栈与回弹闪跳
    PredictiveBackHandler(enabled = subScreenBackStack.isNotEmpty()) { progress ->
        val blockedByTransition = isPopping || isCanceling
        val activeGen = if (!blockedByTransition) ++gestureGeneration else gestureGeneration
        val gestureTargetId = subScreenBackStack.lastOrNull()
        val startProgress = transitionProgress.value.coerceIn(0f, 1f)
        if (!blockedByTransition) {
            isSwiping = true
            isExitTransition = true
            transitionProgress.snapTo(startProgress)
        }
        try {
            progress.collect { backEvent ->
                if (!blockedByTransition && !isPopping && !isCanceling && gestureGeneration == activeGen && subScreenBackStack.isNotEmpty()) {
                    transitionProgress.snapTo((startProgress * (1f - backEvent.progress)).coerceIn(0f, 1f))
                }
            }
            if (!blockedByTransition && !isPopping && !isCanceling && gestureGeneration == activeGen) {
                isSwiping = false
                commitPopSubScreen(gestureTargetId)
            }
        } catch (e: CancellationException) {
            if (!blockedByTransition && !isPopping && !isCanceling && gestureGeneration == activeGen && subScreenBackStack.isNotEmpty()) {
                isCanceling = true
                profileScope.launch {
                    try {
                        if (!isPopping && gestureGeneration == activeGen && subScreenBackStack.isNotEmpty()) {
                            transitionProgress.animateTo(
                                targetValue = 1f,
                                animationSpec = AuraAxisCancelSpringSpec
                            )
                        }
                    } finally {
                        if (isActive && !isPopping && gestureGeneration == activeGen) {
                            isExitTransition = false
                            isSwiping = false
                        }
                        if (gestureGeneration == activeGen) {
                            isCanceling = false
                        }
                    }
                }
            } else if (!blockedByTransition && !isPopping && gestureGeneration == activeGen) {
                isExitTransition = false
                isSwiping = false
            }
            throw e
        }
    }
    BackHandler(enabled = subScreenBackStack.isEmpty()) {
        onBack()
    }

    // 核心分组数据配置
    val sections = remember(isBiometricLockEnabled, lockTimeoutMinutes, hasNewVersion, themeMode, isDarkTheme) {
        listOf(
            // Section 1 - 常规与安全存储（合并为同一分组大卡片）
            AuraSettingsSectionConfig(
                title = "",
                items = listOf(
                    AuraSettingsItemConfig(
                        id = MEDALS_SUBSCREEN_ID,
                        title = "勋章",
                        iconRes = R.drawable.ic_award
                    ),
                    AuraSettingsItemConfig(
                        id = "app_theme",
                        title = "应用主题",
                        iconRes = R.drawable.ic_nav_lamp_desk
                    ),
                    AuraSettingsItemConfig(
                        id = "swipe_count",
                        title = "照片展示数量",
                        iconRes = R.drawable.ic_arrow_up_1_0
                    ),
                    AuraSettingsItemConfig(
                        id = "time_tree",
                        title = "天气效果",
                        iconRes = R.drawable.ic_settings_weather_cloud
                    ),
                    AuraSettingsItemConfig(
                        id = "app_lock",
                        title = "应用锁定",
                        iconRes = R.drawable.ic_lock_open
                    ),
                    AuraSettingsItemConfig(
                        id = "authenticator",
                        title = "身份验证器",
                        iconRes = R.drawable.ic_id_card_lanyard
                    ),
                    AuraSettingsItemConfig(
                        id = "cache_clean",
                        title = "存储空间",
                        iconRes = R.drawable.ic_broom_sparkle
                    ),
                    AuraSettingsItemConfig(
                        id = WIDGET_KEEP_ALIVE_SUBSCREEN_ID,
                        title = "小组件",
                        iconRes = R.drawable.ic_settings_widget_puzzle
                    )
                )
            ),

            // Section 2 - 其他
            AuraSettingsSectionConfig(
                title = "",
                items = listOf(
                    AuraSettingsItemConfig(
                        id = "github",
                        title = "GitHub",
                        iconRes = R.drawable.ic_particle_github
                    ),
                    AuraSettingsItemConfig(
                        id = "qr_share",
                        title = "分享二维码",
                        iconRes = R.drawable.ic_scan_qr_code
                    ),
                    AuraSettingsItemConfig(
                        id = "check_update",
                        title = "检查更新",
                        iconRes = R.drawable.ic_refresh_ccw,
                        badgeText = if (hasNewVersion) "新版本" else null // 💡 状态驱动：有新版本时点亮专属小灯牌
                    ),
                    AuraSettingsItemConfig(
                        id = "lab_reserve",
                        title = "实验室",
                        iconRes = R.drawable.ic_flask_conical
                    )
                )
            )
        )
    }

    val pageBackdropColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
    val featherDensity = LocalDensity.current
    val maxFeatherPx = with(featherDensity) { AURA_AXIS_MAX_FEATHER_DP.dp.toPx() }
    var containerWidthPx by remember { mutableFloatStateOf(0f) }
    val renderSubScreen: @Composable (String, Boolean) -> Unit = { targetId, isUnderlay ->
        AuraSubScreenHost(
            subScreenId = targetId,
            currentCount = currentCount,
            onCountChange = onCountChange,
            themeMode = themeMode,
            onThemeChange = onThemeChange,
            isBiometricLockEnabled = isBiometricLockEnabled,
            lockTimeoutMinutes = lockTimeoutMinutes,
            onToggleBiometricLock = onToggleBiometricLock,
            onTimeoutChange = onTimeoutChange,
            avatarPath = avatarPath,
            lastCustomAvatarPath = lastCustomAvatarPath,
            defaultAvatarStyleIndex = defaultAvatarStyleIndex,
            nickname = nickname,
            hasCustomNickname = customNickname != null,
            onSelectSavedCustomAvatar = { savedPath ->
                val targetFile = File(savedPath)
                if (latestAvatarPath != savedPath && targetFile.exists() && targetFile.isFile) {
                    profileScope.launch {
                        context.dataStore.edit { prefs ->
                            prefs[PROFILE_AVATAR_PATH_KEY] = savedPath
                            prefs[LAST_CUSTOM_AVATAR_PATH_KEY] = savedPath
                        }
                        android.app.backup.BackupManager(context).dataChanged()
                        if (AuraCloudAccountManager.currentSession(context).isLoggedIn) {
                            try {
                                val uploadRes = AuraCloudAccountManager.uploadAvatarAndGetUrl(context, targetFile)
                                if (uploadRes.isSuccess) {
                                    pushLocalProfileToCloudSilently(context)
                                }
                            } catch (e: Exception) {
                                if (e is CancellationException) throw e
                            }
                        }
                    }
                }
            },
            onSelectDefaultAvatarStyle = { styleIdx ->
                val safeStyle = styleIdx.coerceIn(0, 2)
                profileScope.launch {
                    context.dataStore.edit { prefs ->
                        prefs[PROFILE_DEFAULT_AVATAR_STYLE_KEY] = safeStyle
                        prefs.remove(PROFILE_AVATAR_PATH_KEY)
                    }
                    android.app.backup.BackupManager(context).dataChanged()
                    if (AuraCloudAccountManager.currentSession(context).isLoggedIn) {
                        var tempFile: File? = null
                        try {
                            val bitmap = withContext(Dispatchers.Default) {
                                renderMemojiAvatarToBitmap(safeStyle, 512)
                            }
                            val cacheFile = File(
                                context.cacheDir,
                                "memoji_preset_${safeStyle}_${System.currentTimeMillis()}.png"
                            )
                            withContext(Dispatchers.IO) {
                                java.io.FileOutputStream(cacheFile).use { out ->
                                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                                    out.flush()
                                }
                                bitmap.recycle()
                            }
                            tempFile = cacheFile
                            val uploadRes = AuraCloudAccountManager.uploadAvatarAndGetUrl(context, cacheFile)
                            if (uploadRes.isSuccess) {
                                pushLocalProfileToCloudSilently(context)
                            }
                        } catch (e: Exception) {
                            if (e is CancellationException) throw e
                        } finally {
                            runCatching { tempFile?.delete() }
                        }
                    }
                }
            },
            onSaveNickname = { newNickname ->
                val cleaned = newNickname?.trim()?.take(20)?.takeIf {
                    it.isNotEmpty() && it != LEGACY_DEFAULT_NICKNAME && it != DEFAULT_GUEST_NICKNAME
                }
                profileScope.launch {
                    context.dataStore.edit { prefs ->
                        if (cleaned != null) {
                            prefs[PROFILE_NICKNAME_KEY] = cleaned
                        } else {
                            prefs.remove(PROFILE_NICKNAME_KEY)
                        }
                    }
                    android.app.backup.BackupManager(context).dataChanged()
                    pushLocalProfileToCloudSilently(context)
                }
            },
            unlockedMedalIds = unlockedMedalIds,
            unlockedMedalDates = unlockedMedalDates,
            equippedMedalIds = equippedMedalIds,
            onToggleEquipMedal = onToggleEquipMedal,
            onClearLocalEquippedMedals = {
                localEquipPrefs.edit().remove(LOCAL_EQUIPPED_MEDAL_IDS_KEY).apply()
                localEquippedMedalIdsState = ""
            },
            celebratingMedalId = celebratingMedalId,
            pendingFocusMedalId = pendingFocusMedalId,
            onConsumePendingFocusMedal = {
                if (!isUnderlay) {
                    pendingFocusMedalId = null
                }
            },
            onRedeemSuccess = { unlockedId ->
                celebratingMedalId = unlockedId
                pendingFocusMedalId = unlockedId
                replaceTopSubScreen(MEDALS_CELEBRATE_SUBSCREEN_ID)
                profileScope.launch {
                    pushLocalProfileToCloudSilently(context)
                }
            },
            cloudSession = cloudSession,
            subjectParallaxProvider = if (isUnderlay) {
                { 0f }
            } else {
                {
                    val v = auraAxisOverlayFraction(transitionProgress.value, isExitTransition)
                    auraAxisSubjectParallaxPx(v, containerWidthPx)
                }
            },
            onNavigateSubScreen = { screenId -> pushSubScreen(screenId) },
            onBack = popSubScreen,
            onPopExpectedSubScreen = { expectedId -> commitPopSubScreen(expectedId) }
        )
    }

    // 🌟 外层沉浸式背景：Soft Minimalist 柔光纯色基底（浅色 #FAFAFA / 深色 #0D0D0F）
    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { } } // 阻止事件穿透
            .background(pageBackdropColor)
    ) {
        val overlayId = activeSubScreenId
        val isProfileOverlay = overlayId == PROFILE_SUBSCREEN_ID
        val underlaySubScreenId = if (subScreenBackStack.size >= 2) {
            subScreenBackStack[subScreenBackStack.size - 2]
        } else {
            null
        }
        // GPT 同款 Material SharedAxisX 分段阈值：进入前 38% 干脆淡出、后 62% 轻盈滑入；退场/预测性侧滑前 42% 顺滑融隐、后 58% 前页滑归
        // 🌟 双层叠放 SharedAxisX 轻盈穿透容器：1:1 复刻 ChatGPT 推拉与预测性侧滑，无硬切竖线/灰幕
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { containerWidthPx = it.width.toFloat() }
                .clipToBounds()
        ) {
            // 底层常驻：设置主页（保留滚动位置；2 级及以上子页时收起防穿帮）
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val stackSize = subScreenBackStack.size
                        if (stackSize >= 2) {
                            alpha = 0f
                            translationX = 0f
                        } else if (stackSize == 0) {
                            alpha = 1f
                            translationX = 0f
                        } else {
                            val u = auraAxisUnderlayFraction(transitionProgress.value, isExitTransition)
                            alpha = auraAxisUnderlayAlpha(u)
                            translationX = if (isProfileOverlay) 0f else auraAxisUnderlayTranslationX(size.width, u)
                        }
                    }
            ) {
                val density = LocalDensity.current
                val maxTopFadePx = with(density) { 56.dp.toPx() }
                val bottomFadePx = with(density) { 96.dp.toPx() }
                val pageBgColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
                val topFadeBrush = remember(maxTopFadePx, pageBgColor) {
                    if (maxTopFadePx > 0.5f) {
                        Brush.verticalGradient(
                            0.0f to pageBgColor,
                            0.2f to pageBgColor.copy(alpha = 0.92f),
                            0.4f to pageBgColor.copy(alpha = 0.68f),
                            0.6f to pageBgColor.copy(alpha = 0.32f),
                            0.8f to pageBgColor.copy(alpha = 0.08f),
                            1.0f to Color.Transparent,
                            startY = 0f,
                            endY = maxTopFadePx
                        )
                    } else {
                        null
                    }
                }
                val bottomFadeBrush = remember(bottomFadePx, pageBgColor) {
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.2f to pageBgColor.copy(alpha = 0.10f),
                        0.4f to pageBgColor.copy(alpha = 0.38f),
                        0.6f to pageBgColor.copy(alpha = 0.72f),
                        0.8f to pageBgColor.copy(alpha = 0.94f),
                        1.0f to pageBgColor,
                        startY = 0f,
                        endY = bottomFadePx
                    )
                }

                // 原始 FloatArray(3) [centerX, centerY, radius] 传递头像碰撞圆，杜绝 120Hz 滚动帧内分配 Pair/Offset
                val avatarCollisionState = remember { FloatArray(3) }

                // 一级主设置列表 Soft Minimalist 架构（纯净柔光纯色底 -> 渐隐列表 -> 粒子游乐场 -> 顶层液态拉丝头像）
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                ) {
                    // 第 1 层（最底层）：Soft Minimalist 纯净柔光底色（浅色 #FAFAFA / 深色 #0D0D0F）
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(pageBgColor)
                    )

                    // 第 3 层（中上层）：一级主设置列表 LazyColumn（轻量边缘渐隐遮罩，零 Offscreen FBO）
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .drawWithContent {
                                drawContent()
                                val h = size.height
                                if (h > 0f) {
                                    val scrollPx = if (listState.firstVisibleItemIndex > 0) {
                                        60f
                                    } else {
                                        listState.firstVisibleItemScrollOffset.toFloat()
                                    }
                                    val topFadeRatio = (scrollPx / 60f).coerceIn(0f, 1f)
                                    val currentTopFadePx = (maxTopFadePx * topFadeRatio).coerceAtMost(h * 0.5f)
                                    if (topFadeBrush != null && currentTopFadePx > 0.5f && maxTopFadePx > 0f) {
                                        val scaleY = (currentTopFadePx / maxTopFadePx).coerceIn(0f, 1f)
                                        withTransform({
                                            scale(scaleX = 1f, scaleY = scaleY, pivot = Offset.Zero)
                                        }) {
                                            drawRect(
                                                brush = topFadeBrush,
                                                topLeft = Offset.Zero,
                                                size = Size(size.width, maxTopFadePx)
                                            )
                                        }
                                    }
                                    val safeBottom = bottomFadePx.coerceAtMost(h * 0.5f)
                                    withTransform({ translate(top = h - safeBottom) }) {
                                        drawRect(
                                            brush = bottomFadeBrush,
                                            topLeft = Offset.Zero,
                                            size = Size(size.width, safeBottom)
                                        )
                                    }
                                }
                            },
                        contentPadding = PaddingValues(start = 0.dp, end = 0.dp, top = 0.dp, bottom = 120.dp)
                    ) {
                        // 1. 顶部 WhatsApp 风格头像名片占位与居中用户名
                        item(key = "top_profile_header", contentType = "profile_header") {
                            WhatsAppProfileHeader(
                                nickname = nickname,
                                isLoggedIn = cloudSession.isLoggedIn,
                                isSheenActive = isPageVisible && subScreenBackStack.isEmpty(),
                                listState = listState,
                                equippedMedalIds = equippedMedalIds,
                                onMedalsClick = { pushSubScreen(MEDALS_SUBSCREEN_ID) }
                            )
                        }

                        // 1.5 独立「账号」磨砂卡片（紧邻首卡位置，保持 1:1 随滑胶囊对齐）
                        item(key = "account_entry_card", contentType = "account_entry_card") {
                            AuraAccountEntryCard(
                                cloudSession = cloudSession,
                                onClick = {
                                    pushSubScreen(
                                        if (cloudSession.isLoggedIn) {
                                            ACCOUNT_DETAIL_SUBSCREEN_ID
                                        } else {
                                            ACCOUNT_AUTH_SUBSCREEN_ID
                                        }
                                    )
                                },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // 2. 各分组大卡片 (1:1 ChatGPT Soft Minimalist 风格)
                        sections.forEachIndexed { index, section ->
                            item(key = "section_$index", contentType = "settings_section") {
                                AuraSettingsSectionCard(
                                    section = section,
                                    onItemClick = { item ->
                                        pushSubScreen(item.id)
                                    },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                    }

                    // 第 3.2 层：Aura 物理果冻粒子游乐场（置于列表之上、头像之下，无触控拦截，仅开关开启且设置主页可见时挂载运行）
                    if (isAmbientEffectEnabled) {
                        AuraJellyPlayground(
                            isPageVisible = isPageVisible && subScreenBackStack.isEmpty(),
                            avatarCollisionState = avatarCollisionState,
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(0.5f)
                        )
                    }

                    // 第 3.5 层：首张设置卡片左上角轻量胶囊（1:1 随卡片同步顶起 + 接力浮现 + 状态栏安全退场；仅登录态显示）
                    if (cloudSession.isLoggedIn) {
                        val statusBarTopPx = WindowInsets.statusBars.getTop(density).toFloat()
                    val capsuleHeightPx = with(density) { 36.dp.toPx() }
                    val cardGapPx = with(density) { 10.dp.toPx() }
                    val capsuleStartPx = with(density) { 56.dp.toPx() }
                    val capsuleEndPx = with(density) { 92.dp.toPx() }
                    val clearanceFadePx = with(density) { 20.dp.toPx() }
                    val capsuleInteractionSource = remember { MutableInteractionSource() }
                    val isCapsuleInteractive by remember(
                        listState,
                        statusBarTopPx,
                        capsuleHeightPx,
                        cardGapPx,
                        capsuleStartPx,
                        capsuleEndPx,
                        clearanceFadePx
                    ) {
                        derivedStateOf {
                            if (isProfileHeroActive) {
                                false
                            } else {
                                val visibleItems = listState.layoutInfo.visibleItemsInfo
                                val firstItem = if (visibleItems.isNotEmpty() && visibleItems[0].index == 0) {
                                    visibleItems[0]
                                } else {
                                    null
                                }
                                if (firstItem == null) {
                                    false
                                } else {
                                    val offsetPx = (-firstItem.offset).toFloat().coerceAtLeast(0f)
                                    val cardTopPx = (firstItem.offset + firstItem.size).toFloat()
                                    val capsuleTopPx = cardTopPx - cardGapPx - capsuleHeightPx
                                    offsetPx > (capsuleStartPx + capsuleEndPx) * 0.5f &&
                                        capsuleTopPx > statusBarTopPx + clearanceFadePx * 0.5f
                                }
                            }
                        }
                    }
                    val capsuleTitleColor = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)

                    Surface(
                        shape = CircleShape,
                        color = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA),
                        border = BorderStroke(
                            width = 0.8.dp,
                            color = if (isDarkTheme) Color(0xFF28282E) else Color(0xFFE2E2E7)
                        ),
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .zIndex(0.8f)
                            .padding(start = 16.dp)
                            .height(36.dp)
                            .wrapContentWidth()
                            .graphicsLayer {
                                val visibleItems = listState.layoutInfo.visibleItemsInfo
                                val firstItem = if (visibleItems.isNotEmpty() && visibleItems[0].index == 0) {
                                    visibleItems[0]
                                } else {
                                    null
                                }
                                if (firstItem != null) {
                                    val cardTopPx = (firstItem.offset + firstItem.size).toFloat()
                                    val capsuleTopPx = cardTopPx - cardGapPx - capsuleHeightPx
                                    val offsetPx = (-firstItem.offset).toFloat().coerceAtLeast(0f)
                                    val rawIn = ((offsetPx - capsuleStartPx) / (capsuleEndPx - capsuleStartPx)).coerceIn(0f, 1f)
                                    val easedIn = rawIn * rawIn * (3f - 2f * rawIn)
                                    val topClearanceAlpha = ((capsuleTopPx - statusBarTopPx) / clearanceFadePx).coerceIn(0f, 1f)
                                    val s = 0.94f + 0.06f * easedIn
                                    translationY = capsuleTopPx
                                    val profileHeroFade = if (isProfileHeroActive) {
                                        transitionProgress.value.coerceIn(0f, 1f)
                                    } else {
                                        0f
                                    }
                                    alpha = easedIn * topClearanceAlpha * (1f - profileHeroFade)
                                    scaleX = s
                                    scaleY = s
                                } else {
                                    translationY = -capsuleHeightPx
                                    alpha = 0f
                                    scaleX = 0.94f
                                    scaleY = 0.94f
                                }
                            }
                            .then(
                                if (isCapsuleInteractive) {
                                    Modifier.clickable(
                                        interactionSource = capsuleInteractionSource,
                                        indication = null,
                                        onClick = {
                                            pushSubScreen(PROFILE_SUBSCREEN_ID)
                                        }
                                    )
                                } else {
                                    Modifier
                                }
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 5.dp, end = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                            ) {
                                if (hasCustomAvatar) {
                                    Image(
                                        painter = avatarPainter,
                                        contentDescription = "Profile Avatar",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    AuraDefaultMemojiAvatar(
                                        styleIndex = defaultAvatarStyleIndex,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Text(
                                text = nickname,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = capsuleTitleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 140.dp)
                            )
                        }
                    }
                    }

                    // 第 4 层（最顶层）：纯视觉液态拉丝头像覆盖层（位于背景幕布与顶部渐隐层之上，严禁拦截手势）
                    SettingsLiquidAvatarOverlay(
                        listState = listState,
                        avatarPainter = avatarPainter,
                        hasCustomAvatar = hasCustomAvatar,
                        defaultAvatarStyleIndex = defaultAvatarStyleIndex,
                        isLoggedIn = cloudSession.isLoggedIn,
                        hideStaticAvatarProvider = { isProfileHeroActive },
                        onAvatarCollisionChanged = { cx, cy, r ->
                            avatarCollisionState[0] = cx
                            avatarCollisionState[1] = cy
                            avatarCollisionState[2] = r
                        },
                        onAvatarClick = { pushSubScreen(PROFILE_SUBSCREEN_ID) },
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(1f)
                    )
                }
            }

            // 若处于 2 级及以上子页，在设置主页上方挂载前一级子页作为当前转场底层
            if (underlaySubScreenId != null) {
                key(underlaySubScreenId) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val u = auraAxisUnderlayFraction(transitionProgress.value, isExitTransition)
                                alpha = auraAxisUnderlayAlpha(u)
                                translationX = if (isProfileOverlay) 0f else auraAxisUnderlayTranslationX(size.width, u)
                            }
                            .background(pageBackdropColor)
                            .navigationBarsPadding()
                            .pointerInput(Unit) { detectTapGestures { } }
                    ) {
                        renderSubScreen(underlaySubScreenId, true)
                    }
                }
            }

            // 当前栈顶二级/三级/四级覆盖页（纯色透融 + 14% 短距轻盈滑移，无硬切边界）
            if (overlayId != null) {
                key(overlayId) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val v = auraAxisOverlayFraction(transitionProgress.value, isExitTransition)
                                alpha = v
                                translationX = if (isProfileOverlay) 0f else auraAxisOverlayTranslationX(size.width, v)
                            }
                            .auraPredictiveEdgeFeather(
                                enabled = overlayId == MEDALS_SUBSCREEN_ID || overlayId == MEDALS_CELEBRATE_SUBSCREEN_ID,
                                featherWidthProvider = {
                                    val v = auraAxisOverlayFraction(transitionProgress.value, isExitTransition)
                                    auraAxisEdgeFeatherWidthPx(v, maxFeatherPx)
                                },
                                edgeColor = pageBackdropColor
                            )
                            .background(pageBackdropColor)
                            .navigationBarsPadding() // 🌟 动态避让系统导航条与三键导航，杜绝遮挡操作按钮
                            .pointerInput(isPopping) {
                                if (isPopping) {
                                    awaitPointerEventScope {
                                        while (true) {
                                            val event = awaitPointerEvent(PointerEventPass.Initial)
                                            for (i in event.changes.indices) {
                                                event.changes[i].consume()
                                            }
                                        }
                                    }
                                } else {
                                    detectTapGestures { }
                                }
                            }
                    ) {
                        renderSubScreen(overlayId, false)
                    }
                }
            }
        }

        if (isProfileHeroActive) {
            ProfileSharedHeroAvatarOverlay(
                avatarPainter = avatarPainter,
                hasCustomAvatar = hasCustomAvatar,
                defaultAvatarStyleIndex = defaultAvatarStyleIndex,
                pageBgColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA),
                heroProgressProvider = { transitionProgress.value },
                cameraBadgeScaleProvider = {
                    ((transitionProgress.value - 0.45f) / 0.55f).coerceIn(0f, 1f)
                },
                isInteractive = isProfileOpen && !isPopping,
                onAvatarClick = {
                    if (transitionProgress.value >= 0.99f) {
                        launchAvatarPicker()
                    }
                },
                onCameraBadgeClick = launchAvatarPicker,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(2f)
            )
        }
    }
}


/**
 * 🌟 ChatGPT 风格 Soft Minimalist 分组大卡片组件：24.dp 圆角、#FAFAFA/#0D0D0F 纯净底色、0.8.dp 细描边、0.75.dp 通栏分割线
 */
@Composable
private fun AuraSettingsSectionCard(
    section: AuraSettingsSectionConfig,
    onItemClick: (AuraSettingsItemConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = LocalIsDarkTheme.current
    Column(modifier = modifier.fillMaxWidth()) {
        // 分组标题小字（非空时才渲染，避免空标题残留行高与留白）
        if (section.title.isNotBlank()) {
            Text(
                text = section.title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF8E8E95),
                modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
            )
        }

        // 统一 Aura 标准 24.dp Soft Minimalist 分组大卡片容器
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = AuraCardShape,
            color = auraCardBackgroundColor(isDarkTheme),
            border = BorderStroke(
                width = 0.8.dp,
                color = auraCardBorderColor(isDarkTheme)
            ),
            shadowElevation = 0.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                section.items.forEachIndexed { index, item ->
                    AuraSettingsItemRow(
                        item = item,
                        onClick = { onItemClick(item) }
                    )

                    // 通栏 0.75.dp 极细线分割：最后一个 Item 下方无分割线
                    if (index < section.items.size - 1) {
                        AuraCardDivider(isDark = isDarkTheme)
                    }
                }
            }
        }
    }
}

/**
 * 🌟 卡片内部统一 Item (Soft Minimalist 极简线性风格：24.dp 图标 + 16.sp 标题 + 行尾 19.dp 细箭头)
 */
@Composable
private fun AuraSettingsItemRow(
    item: AuraSettingsItemConfig,
    onClick: () -> Unit
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val primaryColor = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
    val arrowColor = if (isDarkTheme) Color(0xFF5A5A64) else Color(0xFFB8B8C0)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp) // 统一标准高度
            .background(Color.Transparent) // 纯净透底
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 左侧功能图标 (Soft Minimalist 24.dp 柔和主色线条图标)
        Box(
            modifier = Modifier
                .size(26.dp)
                .background(Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            if (item.id == "github" && item.iconRes != null) {
                Image(
                    painter = painterResource(id = item.iconRes),
                    contentDescription = item.title,
                    colorFilter = ColorFilter.tint(primaryColor),
                    modifier = Modifier.size(24.dp)
                )
            } else {
                if (item.iconRes != null) {
                    Icon(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = item.title,
                        tint = primaryColor,
                        modifier = Modifier.size(24.dp)
                    )
                } else if (item.iconVector != null) {
                    Icon(
                        imageVector = item.iconVector,
                        contentDescription = item.title,
                        tint = primaryColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        // 中间单行主标题 (Soft Minimalist 16.sp FontWeight(450))
        Text(
            text = item.title,
            fontSize = 16.sp,
            fontWeight = FontWeight(450),
            color = primaryColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // 🌟 状态小灯牌：有新版本时优雅呈现
        if (item.badgeText != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(Color(0xFF1D9BF0))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.badgeText,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = arrowColor,
            modifier = Modifier.size(19.dp)
        )
    }
}

/**
 * 🌟 独立「账号」Soft Minimalist 大卡片（26.dp 圆角、100% 不透明纯白/深灰底、0.8.dp 细描边与双行信息布局）
 */
@Composable
private fun AuraAccountEntryCard(
    cloudSession: AuraCloudSessionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val isLoggedIn = cloudSession.isLoggedIn
    val titleColor = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
    val secondaryColor = Color(0xFF8E8E95)
    val arrowColor = if (isDarkTheme) Color(0xFF5A5A64) else Color(0xFFB8B8C0)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = auraCardBackgroundColor(isDarkTheme),
        border = BorderStroke(
            width = 0.8.dp,
            color = auraCardBorderColor(isDarkTheme)
        ),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .background(Color.Transparent)
                .clickable(onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .background(Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_nav_circle_user),
                    contentDescription = "账号",
                    tint = titleColor,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "账号",
                    fontSize = 16.sp,
                    fontWeight = FontWeight(450),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (isLoggedIn) "资料同步、密码与账号安全" else "快来体验吧~",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Normal,
                    color = secondaryColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (isLoggedIn) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981))
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else {
                Text(
                    text = "登录 / 注册",
                    fontSize = 14.sp,
                    fontWeight = FontWeight(450),
                    color = secondaryColor,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(4.dp))
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = arrowColor,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

// =========================================================================================
// 👤 [设置页顶部个人名片：纯净柔光底色 + 居中圆形头像 + 居中用户名]
// =========================================================================================

/**
 * 个人头像名片占位头部（保持列表几何高度与卡片位置零偏移）：
 * - 保留透明头像占位（实际头像由第 4 层液态覆盖层绘制）、居中昵称与条件佩戴勋章行（底部 30.dp / 16.dp 间距）
 * - 仅在已登录态启用昵称与勋章条随滑动渐隐的 [vaporizeModifier]，并在主设置页被子页遮挡或不可见时挂起勋章扫光动画
 */
@Composable
private fun WhatsAppProfileHeader(
    nickname: String = DEFAULT_GUEST_NICKNAME,
    isLoggedIn: Boolean = false,
    isSheenActive: Boolean = true,
    equippedMedalIds: List<String> = emptyList(),
    onMedalsClick: () -> Unit = {},
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val density = LocalDensity.current
    val view = LocalView.current

    val nameTextColor = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)

    val statusBarTopDp = with(density) { WindowInsets.statusBars.getTop(density).toDp() }
    val avatarSize = 112.dp
    val avatarTopDp = statusBarTopDp + 84.dp
    val vaporizeRangePx = with(density) { 68.dp.toPx() }
    val upwardShiftPx = with(density) { 12.dp.toPx() }
    val vaporizeModifier = if (isLoggedIn) {
        Modifier.graphicsLayer {
            val rawT = (listState.topScrollOffsetPx(vaporizeRangePx) / vaporizeRangePx.coerceAtLeast(1f)).coerceIn(0f, 1f)
            val easedT = rawT * rawT * (3f - 2f * rawT)
            val scale = 1f - 0.08f * easedT
            alpha = 1f - easedT
            translationY = -upwardShiftPx * easedT
            scaleX = scale
            scaleY = scale
        }
    } else {
        Modifier
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 纯透明头像占位：保持列表几何高度与卡片位置零偏移，头像实体由外层第 4 层绘制
        Spacer(modifier = Modifier.height(avatarTopDp + avatarSize))

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = nickname,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.2).sp,
            color = nameTextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = vaporizeModifier
        )

        if (equippedMedalIds.isEmpty()) {
            Spacer(modifier = Modifier.height(30.dp))
        } else {
            val sheenProgress = if (isSheenActive) {
                val sheenTransition = rememberInfiniteTransition(label = "profileEquippedMedalsSheen")
                val animatedSheen by sheenTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = keyframes {
                            durationMillis = 3200
                            0f at 0
                            1f at 950
                            1f at 3200
                        },
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "profileEquippedMedalsSheenProgress"
                )
                animatedSheen
            } else {
                0f
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = vaporizeModifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onMedalsClick()
                    },
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (medalId in equippedMedalIds) {
                    androidx.compose.runtime.key(medalId) {
                        AuraDynamicMedalBadge(
                            medalId = medalId,
                            size = 28.dp,
                            sheenProgressProvider = { sheenProgress },
                            shape = CircleShape,
                            outerBorderWidth = 1.4.dp,
                            outerBorderColor = Color.White,
                            outerShadowElevation = 2.dp,
                            isUnlocked = true
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * 读取列表顶部在 [0f, maxPx] 范围内的垂直滚动像素偏移（仅用于独立的 GPU graphicsLayer 闭包）。
 */
private fun androidx.compose.foundation.lazy.LazyListState.topScrollOffsetPx(maxPx: Float): Float =
    if (firstVisibleItemIndex == 0) {
        firstVisibleItemScrollOffset.toFloat().coerceIn(0f, maxPx)
    } else {
        maxPx
    }

/**
 * 在已确保首项可见的前提下，计算头像折叠归一化进度 [0f, 1f]。
 */
private fun androidx.compose.foundation.lazy.LazyListState.firstItemCollapseProgress(collapseRangePx: Float): Float =
    (firstVisibleItemScrollOffset.toFloat() / collapseRangePx).coerceIn(0f, 1f)

/**
 * Tab 4 设置页顶部液态拉丝头像覆盖层（120Hz 零帧内分配，触摸完全穿透）：
 * - 严格对齐 Tab 3 的前摄坐标、两阶段 Metaball 拉丝曲线、黑化与淡出曲线
 * - 保持 Tab 4 原 112.dp 头像尺寸与 `statusBarTopDp + 140.dp` 初始圆心，并同步淡出 2.5.dp 外描边环
 * - 仅在首项半程滚动区间内松手时触发弹簧磁吸，不影响长列表其余区域的自由滚动
 */
@Composable
private fun SettingsLiquidAvatarOverlay(
    listState: androidx.compose.foundation.lazy.LazyListState,
    avatarPainter: Painter,
    hasCustomAvatar: Boolean = false,
    defaultAvatarStyleIndex: Int = 2,
    isLoggedIn: Boolean = false,
    hideStaticAvatarProvider: () -> Boolean = { false },
    onAvatarCollisionChanged: (Float, Float, Float) -> Unit = { _, _, _ -> },
    onAvatarClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val density = LocalDensity.current
    val view = LocalView.current

    val pageBgColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
    val statusBarTopPx = with(density) { WindowInsets.statusBars.getTop(density).toFloat() }
    val collapseRangePx = with(density) { 140.dp.toPx() }
    val cameraYPx = with(density) { 20.dp.toPx() }
    val cameraRadiusPx = with(density) { 11.dp.toPx() }
    val startRadiusPx = with(density) { 56.dp.toPx() }
    val avatarSizePx = startRadiusPx * 2f
    val startYPx = statusBarTopPx + collapseRangePx
    val startTopPx = startYPx - startRadiusPx
    val offscreenTopMarginPx = with(density) { 32.dp.toPx() }

    val snapSpring = remember {
        spring<Float>(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    }

    // 首项半程滚动区间松手磁吸回弹（仅已登录态生效，未登录态保持纯正 1:1 平移）
    LaunchedEffect(listState.isScrollInProgress, collapseRangePx, isLoggedIn) {
        if (!isLoggedIn) return@LaunchedEffect
        if (!listState.isScrollInProgress && listState.firstVisibleItemIndex == 0) {
            val currentOffset = listState.firstVisibleItemScrollOffset
            val maxRangeInt = collapseRangePx.roundToInt()
            if (currentOffset in 1 until maxRangeInt) {
                val progress = (currentOffset / collapseRangePx).coerceIn(0f, 1f)
                val targetOffset = if (progress < 0.44f) 0f else maxRangeInt.toFloat()
                val delta = targetOffset - currentOffset.toFloat()
                if (abs(delta) > 0.5f) {
                    listState.animateScrollBy(delta, animationSpec = snapSpring)
                }
            }
        }
    }

    val isOverlayVisible by remember(listState, collapseRangePx, isLoggedIn, startTopPx, avatarSizePx, offscreenTopMarginPx) {
        derivedStateOf {
            if (isLoggedIn) {
                listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset < collapseRangePx.roundToInt()
            } else {
                listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset < (startTopPx + avatarSizePx + offscreenTopMarginPx).roundToInt()
            }
        }
    }

    LaunchedEffect(isOverlayVisible) {
        if (!isOverlayVisible) {
            onAvatarCollisionChanged(0f, 0f, 0f)
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            onAvatarCollisionChanged(0f, 0f, 0f)
        }
    }

    if (!isOverlayVisible) return

    val overlayWidthRef = remember { FloatArray(1) }

    Box(modifier = modifier.onSizeChanged { overlayWidthRef[0] = it.width.toFloat() }) {
        // 1. 两阶段液态 Metaball 拉丝画板（所有 Path 预分配并 reset 复用，绘制帧内零分配）
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val cameraPath = Path()
                    val avatarBulgePath = Path()
                    val connectedPath = Path()
                    val snapThreshold = 0.64f

                    onDrawBehind {
                        if (!isLoggedIn) return@onDrawBehind
                        val progress = listState.firstItemCollapseProgress(collapseRangePx)
                        if (progress !in 0.05f..0.98f) return@onDrawBehind

                        val yProgress = progress.pow(1.75f)
                        val currentAvatarY = startYPx + (cameraYPx - startYPx) * yProgress
                        val currentRadius = startRadiusPx + (cameraRadiusPx - startRadiusPx) * progress
                        val overallAlpha = when {
                            progress <= 0.96f -> 1f
                            progress >= 1.0f -> 0f
                            else -> 1f - (progress - 0.96f) / (1.0f - 0.96f)
                        }
                        if (overallAlpha <= 0.001f) return@onDrawBehind

                        val centerX = size.width / 2f
                        val r1 = cameraRadiusPx
                        val y1 = cameraYPx
                        val r2 = currentRadius
                        val y2 = currentAvatarY
                        val deltaY = (y2 - y1).coerceAtLeast(1f)
                        val airGap = (deltaY - r1 - r2).coerceAtLeast(0f)
                        val contactY = y1 + r1 + airGap * 0.50f
                        val w0 = r1 * 0.34f

                        if (progress < snapThreshold) {
                            val stage1Progress = ((progress - 0.05f) / (snapThreshold - 0.05f)).coerceIn(0f, 1f)
                            val stage1Alpha = ((progress - 0.05f) / (0.14f - 0.05f)).coerceIn(0f, 1f) * overallAlpha
                            if (stage1Alpha <= 0.001f) return@onDrawBehind

                            val curvedT = stage1Progress.pow(1.30f)
                            val tipSpreadT = ((stage1Progress - 0.60f) / 0.40f).coerceIn(0f, 1f)
                            val smoothTipSpread = tipSpreadT * tipSpreadT * (3f - 2f * tipSpreadT)
                            val tipHalfWidth = w0 * smoothTipSpread
                            val contactOverlap = 1f * smoothTipSpread

                            val cameraDropLength = airGap * 0.50f * (0.12f + 0.88f * curvedT) + contactOverlap * 0.5f
                            val cameraTipY = y1 + r1 + cameraDropLength
                            val tipSharpness = r1 * 0.25f * (1f - 0.55f * stage1Progress)

                            cameraPath.reset()
                            cameraPath.moveTo(centerX - r1, y1)
                            cameraPath.asAndroidPath().arcTo(
                                centerX - r1,
                                y1 - r1,
                                centerX + r1,
                                y1 + r1,
                                180f,
                                180f,
                                false
                            )
                            cameraPath.cubicTo(
                                x1 = centerX + r1 * (0.95f - 0.22f * stage1Progress),
                                y1 = y1 + r1 * 0.65f + (cameraTipY - y1 - r1) * 0.25f,
                                x2 = centerX + tipHalfWidth + tipSharpness,
                                y2 = cameraTipY - tipSharpness * 0.25f,
                                x3 = centerX + tipHalfWidth,
                                y3 = cameraTipY
                            )
                            if (tipHalfWidth > 0.5f) {
                                cameraPath.lineTo(centerX - tipHalfWidth, cameraTipY)
                            } else {
                                cameraPath.lineTo(centerX, cameraTipY)
                            }
                            cameraPath.cubicTo(
                                x1 = centerX - tipHalfWidth - tipSharpness,
                                y1 = cameraTipY - tipSharpness * 0.25f,
                                x2 = centerX - r1 * (0.95f - 0.22f * stage1Progress),
                                y2 = y1 + r1 * 0.65f + (cameraTipY - y1 - r1) * 0.25f,
                                x3 = centerX - r1,
                                y3 = y1
                            )
                            cameraPath.close()
                            drawPath(path = cameraPath, color = Color.Black.copy(alpha = stage1Alpha))

                            val avatarBulgeHeight = airGap * 0.50f * (0.12f + 0.88f * curvedT) + contactOverlap * 0.5f
                            val avatarApexY = y2 - r2 - avatarBulgeHeight
                            val stage1AttachSpread = ((stage1Progress - 0.40f) / 0.60f).coerceIn(0f, 1f)
                            val smoothAttach = stage1AttachSpread * stage1AttachSpread * (3f - 2f * stage1AttachSpread)
                            val bulgeBaseRadius = r1 * (1.05f + 0.40f * smoothAttach)
                            val baseOffsetY = r2 - sqrt((r2 * r2 - bulgeBaseRadius * bulgeBaseRadius).coerceAtLeast(0f))
                            val baseAttachY = y2 - r2 + baseOffsetY
                            val earSharpness = bulgeBaseRadius * 0.28f * (1f - 0.50f * stage1Progress)

                            avatarBulgePath.reset()
                            avatarBulgePath.moveTo(centerX + bulgeBaseRadius, baseAttachY)
                            avatarBulgePath.cubicTo(
                                x1 = centerX + bulgeBaseRadius * (0.90f - 0.15f * stage1Progress),
                                y1 = y2 - r2 - (y2 - r2 - avatarApexY) * 0.35f,
                                x2 = centerX + tipHalfWidth + earSharpness,
                                y2 = avatarApexY + earSharpness * 0.25f,
                                x3 = centerX + tipHalfWidth,
                                y3 = avatarApexY
                            )
                            if (tipHalfWidth > 0.5f) {
                                avatarBulgePath.lineTo(centerX - tipHalfWidth, avatarApexY)
                            } else {
                                avatarBulgePath.lineTo(centerX, avatarApexY)
                            }
                            avatarBulgePath.cubicTo(
                                x1 = centerX - tipHalfWidth - earSharpness,
                                y1 = avatarApexY + earSharpness * 0.25f,
                                x2 = centerX - bulgeBaseRadius * (0.90f - 0.15f * stage1Progress),
                                y2 = y2 - r2 - (y2 - r2 - avatarApexY) * 0.35f,
                                x3 = centerX - bulgeBaseRadius,
                                y3 = baseAttachY
                            )
                            avatarBulgePath.lineTo(centerX, y2)
                            avatarBulgePath.close()
                            drawPath(path = avatarBulgePath, color = Color.Black.copy(alpha = stage1Alpha))
                        } else {
                            val stage2Progress = ((progress - snapThreshold) / (0.98f - snapThreshold)).coerceIn(0f, 1f)
                            val smoothNeck = stage2Progress * stage2Progress * (3f - 2f * stage2Progress)
                            val bridgeAlpha = (if (progress > 0.95f) ((0.98f - progress) / (0.98f - 0.95f)).coerceIn(0f, 1f) else 1f) * overallAlpha
                            if (bridgeAlpha <= 0.001f) return@onDrawBehind

                            val baseNeck = w0 + (r1 - w0) * smoothNeck
                            val initialAttachRadius = r1 * 1.45f
                            val currentAttachRadius = initialAttachRadius + (r2 - initialAttachRadius) * smoothNeck
                            val attachOffsetY = r2 - sqrt((r2 * r2 - currentAttachRadius * currentAttachRadius).coerceAtLeast(0f))
                            val attachY = y2 - r2 + attachOffsetY

                            val stage2TipSharpness = r1 * 0.25f * 0.45f * (1f - 0.50f * smoothNeck)
                            val stage2EarSharpness = initialAttachRadius * 0.14f * (1f - 0.50f * smoothNeck)

                            connectedPath.reset()
                            connectedPath.moveTo(centerX - r1, y1)
                            connectedPath.asAndroidPath().arcTo(
                                centerX - r1,
                                y1 - r1,
                                centerX + r1,
                                y1 + r1,
                                180f,
                                180f,
                                false
                            )
                            connectedPath.cubicTo(
                                x1 = centerX + r1 * (0.95f - 0.22f),
                                y1 = y1 + r1 * 0.65f + (contactY - y1 - r1) * 0.25f,
                                x2 = centerX + baseNeck + stage2TipSharpness,
                                y2 = contactY - stage2TipSharpness * 0.25f,
                                x3 = centerX + baseNeck,
                                y3 = contactY
                            )
                            connectedPath.cubicTo(
                                x1 = centerX + baseNeck + stage2EarSharpness,
                                y1 = contactY + stage2EarSharpness * 0.25f,
                                x2 = centerX + currentAttachRadius * (0.90f - 0.15f),
                                y2 = y2 - r2 - (y2 - r2 - contactY) * 0.35f,
                                x3 = centerX + currentAttachRadius,
                                y3 = attachY
                            )

                            val attachAngleRad = asin(((attachY - y2) / r2).coerceIn(-1f, 1f))
                            val attachAngleDeg = attachAngleRad * (180f / PI.toFloat())
                            val sweepAngle = 180f - 2f * attachAngleDeg
                            connectedPath.asAndroidPath().arcTo(
                                centerX - r2,
                                y2 - r2,
                                centerX + r2,
                                y2 + r2,
                                attachAngleDeg,
                                sweepAngle,
                                false
                            )

                            connectedPath.cubicTo(
                                x1 = centerX - currentAttachRadius * (0.90f - 0.15f),
                                y1 = y2 - r2 - (y2 - r2 - contactY) * 0.35f,
                                x2 = centerX - baseNeck - stage2EarSharpness,
                                y2 = contactY + stage2EarSharpness * 0.25f,
                                x3 = centerX - baseNeck,
                                y3 = contactY
                            )
                            connectedPath.cubicTo(
                                x1 = centerX - baseNeck - stage2TipSharpness,
                                y1 = contactY - stage2TipSharpness * 0.25f,
                                x2 = centerX - r1 * (0.95f - 0.22f),
                                y2 = y1 + r1 * 0.65f + (contactY - y1 - r1) * 0.25f,
                                x3 = centerX - r1,
                                y3 = y1
                            )
                            connectedPath.close()
                            drawPath(path = connectedPath, color = Color.Black.copy(alpha = bridgeAlpha))
                        }
                    }
                }
        )

        // 2. 顶层圆形头像（已登录态随进度黑化/缩小/吸入；未登录态随列表 1:1 普通垂直平移）
        val isAvatarClickable by remember(listState, isLoggedIn, startTopPx, avatarSizePx) {
            derivedStateOf {
                if (isLoggedIn) {
                    listState.firstVisibleItemIndex == 0 &&
                        listState.firstVisibleItemScrollOffset < 40
                } else {
                    listState.firstVisibleItemIndex == 0 &&
                        listState.firstVisibleItemScrollOffset < (startTopPx + avatarSizePx).roundToInt()
                }
            }
        }
        val avatarInteractionSource = remember { MutableInteractionSource() }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(112.dp)
                .graphicsLayer {
                    val computedTranslationY: Float
                    val computedScale: Float
                    val computedAlpha: Float
                    if (isLoggedIn) {
                        val progress = listState.firstItemCollapseProgress(collapseRangePx)
                        val yProgress = progress.pow(1.75f)
                        val currentY = startYPx + (cameraYPx - startYPx) * yProgress
                        val currentRadius = startRadiusPx + (cameraRadiusPx - startRadiusPx) * progress
                        val overallAlpha = when {
                            progress <= 0.96f -> 1f
                            progress >= 1.0f -> 0f
                            else -> 1f - (progress - 0.96f) / (1.0f - 0.96f)
                        }
                        val scale = (currentRadius / startRadiusPx).coerceAtLeast(0f)
                        computedTranslationY = currentY - startRadiusPx
                        computedScale = scale
                        computedAlpha = if (hideStaticAvatarProvider()) 0f else overallAlpha
                    } else {
                        if (listState.firstVisibleItemIndex == 0) {
                            computedTranslationY = startTopPx - listState.firstVisibleItemScrollOffset.toFloat()
                            computedScale = 1f
                            computedAlpha = if (hideStaticAvatarProvider()) 0f else 1f
                        } else {
                            computedTranslationY = -avatarSizePx - offscreenTopMarginPx
                            computedScale = 1f
                            computedAlpha = 0f
                        }
                    }
                    translationY = computedTranslationY
                    scaleX = computedScale
                    scaleY = computedScale
                    alpha = computedAlpha

                    val overlayWidth = overlayWidthRef[0]
                    if (overlayWidth > 0f && computedAlpha > 0.01f && computedScale > 0.01f) {
                        onAvatarCollisionChanged(
                            overlayWidth * 0.5f,
                            startRadiusPx + computedTranslationY,
                            startRadiusPx * computedScale
                        )
                    } else {
                        onAvatarCollisionChanged(0f, 0f, 0f)
                    }
                }
                .clip(CircleShape)
                .then(
                    if (isAvatarClickable) {
                        Modifier.clickable(
                            interactionSource = avatarInteractionSource,
                            indication = null,
                            onClick = {
                                onAvatarClick()
                            }
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            if (hasCustomAvatar) {
                Image(
                    painter = avatarPainter,
                    contentDescription = "Profile Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                AuraDefaultMemojiAvatar(
                    styleIndex = defaultAvatarStyleIndex,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val ringStroke = Stroke(width = 2.5.dp.toPx())
                        onDrawBehind {
                            val progress = if (isLoggedIn) {
                                listState.firstItemCollapseProgress(collapseRangePx)
                            } else {
                                0f
                            }
                            val blackoutRaw = ((progress - 0.24f) / (0.92f - 0.24f)).coerceIn(0f, 1f)
                            val blackoutAlpha = if (isLoggedIn) {
                                blackoutRaw * blackoutRaw * (3f - 2f * blackoutRaw)
                            } else {
                                0f
                            }
                            if (blackoutAlpha > 0.001f) {
                                drawRect(Color.Black.copy(alpha = blackoutAlpha))
                            }

                            val strokeAlpha = if (isLoggedIn) {
                                1f - (progress / 0.24f).coerceIn(0f, 1f)
                            } else {
                                1f
                            }
                            if (hasCustomAvatar && strokeAlpha > 0.001f) {
                                val ringRadius = (size.minDimension * 0.5f - ringStroke.width * 0.5f).coerceAtLeast(0f)
                                drawCircle(
                                    color = pageBgColor.copy(alpha = strokeAlpha),
                                    radius = ringRadius,
                                    style = ringStroke
                                )
                            }
                        }
                    }
            )
        }
    }
}

/**
 * 🌟 多级全屏页面路由宿主容器 (AuraSubScreenHost)
 * 按 subScreenId 调度各二级/三级/四级全屏 Composable；isUnderlay 用于区分共享转场底层与当前交互顶层。
 */
@Composable
private fun AuraSubScreenHost(
    subScreenId: String,
    currentCount: Int,
    onCountChange: (Int) -> Unit,
    themeMode: AppThemeMode = AppThemeMode.MODE_LIGHT,
    onThemeChange: (AppThemeMode) -> Unit = {},
    isBiometricLockEnabled: Boolean,
    lockTimeoutMinutes: Int,
    onToggleBiometricLock: (Boolean) -> Unit,
    onTimeoutChange: (Int) -> Unit,
    avatarPath: String? = null,
    lastCustomAvatarPath: String? = null,
    defaultAvatarStyleIndex: Int = 2,
    nickname: String = DEFAULT_GUEST_NICKNAME,
    hasCustomNickname: Boolean = false,
    onSelectSavedCustomAvatar: (String) -> Unit = {},
    onSelectDefaultAvatarStyle: (Int) -> Unit = {},
    onSaveNickname: (String?) -> Unit = {},
    unlockedMedalIds: Set<String> = emptySet(),
    unlockedMedalDates: Map<String, String> = emptyMap(),
    equippedMedalIds: List<String> = emptyList(),
    onToggleEquipMedal: (String) -> Unit = {},
    onClearLocalEquippedMedals: () -> Unit = {},
    celebratingMedalId: String = "developer",
    pendingFocusMedalId: String? = null,
    onConsumePendingFocusMedal: () -> Unit = {},
    onRedeemSuccess: (String) -> Unit = {},
    cloudSession: AuraCloudSessionState = AuraCloudSessionState(),
    subjectParallaxProvider: () -> Float = { 0f },
    onNavigateSubScreen: (String) -> Unit = {},
    onBack: () -> Unit,
    onPopExpectedSubScreen: (String) -> Unit = { onBack() },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    when (subScreenId) {
        MEDALS_SUBSCREEN_ID -> {
            AuraMedalsSubScreen(
                isLoggedIn = cloudSession.isLoggedIn,
                unlockedMedalIds = if (cloudSession.isLoggedIn) unlockedMedalIds else emptySet(),
                unlockedMedalDates = unlockedMedalDates,
                equippedMedalIds = equippedMedalIds,
                onToggleEquipMedal = onToggleEquipMedal,
                initialFocusMedalId = pendingFocusMedalId,
                onConsumeInitialFocusMedal = onConsumePendingFocusMedal,
                onOpenRedeem = { onNavigateSubScreen(MEDALS_REDEEM_SUBSCREEN_ID) },
                onNavigateToAuth = { onNavigateSubScreen(ACCOUNT_AUTH_SUBSCREEN_ID) },
                subjectParallaxProvider = subjectParallaxProvider,
                modifier = modifier
            )
        }
        MEDALS_REDEEM_SUBSCREEN_ID -> {
            if (!cloudSession.isLoggedIn) {
                AuraAccountAuthSubScreen(
                    onAuthAndSyncSuccess = onBack,
                    modifier = modifier
                )
            } else {
                AuraMedalRedeemSubScreen(
                    isLoggedIn = cloudSession.isLoggedIn,
                    unlockedMedalIds = unlockedMedalIds,
                    onRedeemSuccess = onRedeemSuccess,
                    modifier = modifier
                )
            }
        }
        MEDALS_CELEBRATE_SUBSCREEN_ID -> {
            AuraMedalCelebrateSubScreen(
                medalId = celebratingMedalId,
                onDone = { onPopExpectedSubScreen(MEDALS_CELEBRATE_SUBSCREEN_ID) },
                modifier = modifier
            )
        }
        PROFILE_SUBSCREEN_ID -> {
            AuraProfileSubScreen(
                avatarPath = avatarPath,
                lastCustomAvatarPath = lastCustomAvatarPath,
                defaultAvatarStyleIndex = defaultAvatarStyleIndex,
                nickname = nickname,
                hasCustomNickname = hasCustomNickname,
                onSelectSavedCustomAvatar = onSelectSavedCustomAvatar,
                onSelectDefaultAvatarStyle = onSelectDefaultAvatarStyle,
                onSaveNickname = onSaveNickname,
                modifier = modifier
            )
        }
        ACCOUNT_AUTH_SUBSCREEN_ID -> {
            AuraAccountAuthSubScreen(
                onAuthAndSyncSuccess = onBack,
                modifier = modifier
            )
        }
        ACCOUNT_DETAIL_SUBSCREEN_ID -> {
            AuraAccountDetailSubScreen(
                cloudSession = cloudSession,
                onSyncNow = { performCloudSyncAndMerge(context) },
                onSignOut = {
                    onClearLocalEquippedMedals()
                    AuraCloudAccountManager.signOut(context)
                    onBack()
                },
                modifier = modifier
            )
        }
        "time_tree" -> {
            // 完整嵌入的时间树三态设置页面
            TimeTreeWeatherSettingsScreen(
                modifier = modifier
            )
        }
        "app_theme" -> {
            // 🎨 完整接入的应用主题切换面板
            AuraThemeScreen(
                currentThemeMode = themeMode,
                onThemeSelected = onThemeChange,
                modifier = modifier
            )
        }
        "swipe_count" -> {
            // 设置页进入照片展示数量设置页面路由
            AuraSwipeCountSubScreen(
                currentCount = currentCount,
                onCountChange = onCountChange,
                modifier = modifier
            )
        }
        "app_lock" -> {
            // 🔒 完整接入的应用锁定安全控制面板
            AuraAppLockSubScreen(
                isBiometricEnabled = isBiometricLockEnabled,
                currentTimeout = lockTimeoutMinutes,
                onToggleBiometric = onToggleBiometricLock,
                onTimeoutChange = onTimeoutChange,
                modifier = modifier
            )
        }
        "authenticator" -> {
            // 身份验证器二级页面 (纯原生 TOTP 密钥生成、6组8位恢复码及防重放锁定)
            AuraAuthenticatorSubScreen(
                modifier = modifier
            )
        }
        "cache_clean" -> {
            // 🧹 完整接入的清理图片缓存真实功能面板
            AuraCacheCleanSubScreen(
                modifier = modifier
            )
        }
        WIDGET_KEEP_ALIVE_SUBSCREEN_ID -> {
            // 🛡️ 桌面小组件后台保活权限配置二级页面
            AuraWidgetKeepAliveSubScreen(
                modifier = modifier
            )
        }
        "github" -> {
            // GitHub 二级页面：承载 3D 全息黑卡与仓库跳转一键直达
            AuraGitHubSubScreen(
                modifier = modifier
            )
        }
        "qr_share" -> {
            // 📱 完整接入的分享二维码专属全屏面板
            AuraQRCodeSubScreen(
                modifier = modifier
            )
        }
        "check_update" -> {
            // 🚀 完整接入的检查更新专属全屏面板
            AuraUpdateSubScreen(
                modifier = modifier
            )
        }
        "lab_reserve" -> {
            // 🧪 完整接入的实验性功能全屏面板 (二级面板)
            AuraExperimentalSubScreen(
                onNavigateToPerformance = { onNavigateSubScreen("performance") },
                modifier = modifier
            )
        }
        "performance" -> {
            // ⚡ 完整接入的设备性能实时看板 (三级面板)
            PerformanceScreen(
                modifier = modifier
            )
        }
        else -> Unit
    }
}

/**
 * 🛡️ [设置二级页面：桌面小组件后台保活配置 - AuraWidgetKeepAliveSubScreen]
 * 1. 自动监听 ON_RESUME 刷新「忽略电池优化」与「精确闹钟」授权状态；
 * 2. 24.dp 同款圆角分组卡片承载 3 项保活权限行 + 底部克制提示，支持原生侧滑返回。
 */
@Composable
private fun AuraWidgetKeepAliveSubScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDarkTheme = LocalIsDarkTheme.current
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isBatteryOptIgnored by remember {
        mutableStateOf(WidgetKeepAliveHelper.isIgnoringBatteryOptimizations(context))
    }
    var isExactAlarmGranted by remember {
        mutableStateOf(WidgetKeepAliveHelper.isExactAlarmGranted(context))
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isBatteryOptIgnored = WidgetKeepAliveHelper.isIgnoringBatteryOptimizations(context)
                isExactAlarmGranted = WidgetKeepAliveHelper.isExactAlarmGranted(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val subtitleColor = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
    val dividerColor = auraCardDividerColor(isDarkTheme)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // 1. 顶部居中标题 (对齐同级二级页沉浸式下推安全区规格)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .defaultMinSize(minHeight = 40.dp)
                .padding(top = 10.dp, bottom = 8.dp)
        ) {
            Text(
                text = "小组件",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        AuraSectionCard(isDark = isDarkTheme) {
            WidgetKeepAlivePermissionRow(
                title = "忽略电池优化",
                isGranted = isBatteryOptIgnored,
                isDarkTheme = isDarkTheme,
                onClick = {
                    WidgetKeepAliveHelper.requestIgnoreBatteryOptimizations(context)
                }
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 18.dp),
                thickness = 0.75.dp,
                color = dividerColor
            )

            WidgetKeepAlivePermissionRow(
                title = "闹钟与提醒权限",
                isGranted = isExactAlarmGranted,
                isDarkTheme = isDarkTheme,
                onClick = {
                    WidgetKeepAliveHelper.openExactAlarmSettings(context)
                }
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 18.dp),
                thickness = 0.75.dp,
                color = dividerColor
            )

            WidgetKeepAlivePermissionRow(
                title = "后台自启动与省电策略",
                isGranted = null,
                isDarkTheme = isDarkTheme,
                onClick = {
                    WidgetKeepAliveHelper.openAutoStartSettings(context)
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "遵循原生 Android 设计规范，三方定制系统请以实际页面为准。",
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = subtitleColor,
            modifier = Modifier.padding(horizontal = 6.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun WidgetKeepAlivePermissionRow(
    title: String,
    isGranted: Boolean?,
    isDarkTheme: Boolean,
    onClick: () -> Unit
) {
    val titleColor = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight(450),
            color = titleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(12.dp))

        if (isGranted == true) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "已开启",
                modifier = Modifier.size(20.dp),
                tint = if (isDarkTheme) Color(0xFF34D399) else Color(0xFF10B981)
            )
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
                tint = if (isDarkTheme) Color(0xFF5A5A64) else Color(0xFF8E8E93)
            )
        }
    }
}

/**
 * 共享主角头像过渡容器（152.dp 固定布局尺寸 + transitionProgress 1:1 帧同步 GPU graphicsLayer 飞移缩放 + 44.dp 相机角标）
 */
@Composable
private fun ProfileSharedHeroAvatarOverlay(
    avatarPainter: Painter,
    hasCustomAvatar: Boolean = false,
    defaultAvatarStyleIndex: Int = 2,
    pageBgColor: Color,
    heroProgressProvider: () -> Float,
    cameraBadgeScaleProvider: () -> Float,
    isInteractive: Boolean,
    onAvatarClick: () -> Unit,
    onCameraBadgeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val view = LocalView.current
    val statusBarTopPx = with(density) { WindowInsets.statusBars.getTop(density).toFloat() }
    val targetHalfSizePx = with(density) { 76.dp.toPx() }
    val startCenterYPx = statusBarTopPx + with(density) { (84.dp + 56.dp).toPx() }
    val endCenterYPx = statusBarTopPx + with(density) { (56.dp + 28.dp + 76.dp).toPx() }
    val avatarInteractionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(152.dp)
            .graphicsLayer {
                val p = heroProgressProvider().coerceIn(0f, 1f)
                val startScale = 112f / 152f
                val currentScale = startScale + (1f - startScale) * p
                val currentCenterY = startCenterYPx + (endCenterYPx - startCenterYPx) * p
                translationY = currentCenterY - targetHalfSizePx
                scaleX = currentScale
                scaleY = currentScale
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .then(
                    if (isInteractive) {
                        Modifier.clickable(
                            interactionSource = avatarInteractionSource,
                            indication = null,
                            onClick = {
                                onAvatarClick()
                            }
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            if (hasCustomAvatar) {
                Image(
                    painter = avatarPainter,
                    contentDescription = "Profile Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                AuraDefaultMemojiAvatar(
                    styleIndex = defaultAvatarStyleIndex,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val ringStroke = Stroke(width = 2.5.dp.toPx())
                        val ringRadius = (size.minDimension * 0.5f - ringStroke.width * 0.5f).coerceAtLeast(0f)
                        onDrawBehind {
                            val ringAlpha = (1f - heroProgressProvider()).coerceIn(0f, 1f)
                            if (ringAlpha > 0.001f) {
                                drawCircle(
                                    color = pageBgColor.copy(alpha = ringAlpha),
                                    radius = ringRadius,
                                    style = ringStroke
                                )
                            }
                        }
                    }
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(44.dp)
                .graphicsLayer {
                    val badgeScale = cameraBadgeScaleProvider().coerceAtLeast(0f)
                    scaleX = badgeScale
                    scaleY = badgeScale
                    alpha = badgeScale.coerceIn(0f, 1f)
                }
                .clip(CircleShape)
                .background(Color(0xFF10B981))
                .border(2.5.dp, pageBgColor, CircleShape)
                .then(
                    if (isInteractive) {
                        Modifier.clickable {
                            onCameraBadgeClick()
                        }
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CameraAlt,
                contentDescription = "更换头像",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * WhatsApp 风格全屏二级页面：个人主页（仅包含自定义更换头像与自定义更换昵称）
 */
@Composable
private fun AuraProfileSubScreen(
    avatarPath: String?,
    lastCustomAvatarPath: String? = null,
    defaultAvatarStyleIndex: Int = 2,
    nickname: String,
    hasCustomNickname: Boolean = false,
    onSelectSavedCustomAvatar: (String) -> Unit = {},
    onSelectDefaultAvatarStyle: (Int) -> Unit = {},
    onSaveNickname: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val view = LocalView.current
    var showNicknameDialog by remember { mutableStateOf(false) }
    var draftNickname by remember { mutableStateOf(if (hasCustomNickname) nickname else "") }
    val hasCustomAvatar = remember(avatarPath) {
        !avatarPath.isNullOrBlank() && File(avatarPath).let { it.exists() && it.isFile }
    }
    val hasSavedCustomAvatar = remember(lastCustomAvatarPath) {
        !lastCustomAvatarPath.isNullOrBlank() && File(lastCustomAvatarPath).let { it.exists() && it.isFile }
    }
    val customAvatarPainter = rememberProfileAvatarPainter(lastCustomAvatarPath)

    val pageBgColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
    val titleColor = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
    val subtitleColor = Color(0xFF8E8E95)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(pageBgColor)
            .statusBarsPadding()
    ) {
        // 顶部栏：居中标题（与 152.dp 共享头像垂直坐标精确对齐）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "个人主页",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 上方留白占位：与 ProfileSharedHeroAvatarOverlay (152.dp) 完全对齐
        Spacer(modifier = Modifier.height(28.dp))
        Spacer(modifier = Modifier.height(152.dp))
        Spacer(modifier = Modifier.height(32.dp))

        // 功能列表卡片（仅保留头像与昵称两项）
        AuraSectionCard(
            isDark = isDarkTheme,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            // 1. 默认 Memoji 预设头像切换（图标 + 3 枚 48.dp 预设头像单行结构）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_nav_user_round_pen),
                        contentDescription = "头像",
                        tint = titleColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                AnimatedVisibility(
                    visible = hasSavedCustomAvatar,
                    enter = expandHorizontally(
                        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                        expandFrom = Alignment.Start
                    ) + fadeIn(
                        animationSpec = tween(durationMillis = 380, delayMillis = 60, easing = FastOutSlowInEasing)
                    ) + scaleIn(
                        initialScale = 0.78f,
                        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .border(
                                    width = if (hasCustomAvatar) 2.dp else 0.8.dp,
                                    color = if (hasCustomAvatar) Color(0xFF10B981) else auraCardBorderColor(isDarkTheme),
                                    shape = CircleShape
                                )
                                .padding(if (hasCustomAvatar) 3.dp else 0.dp)
                                .clip(CircleShape)
                                .clickable {
                                    if (!lastCustomAvatarPath.isNullOrBlank()) {
                                        AuraHaptics.tap(view)
                                        onSelectSavedCustomAvatar(lastCustomAvatarPath)
                                    }
                                }
                        ) {
                            Image(
                                painter = customAvatarPainter,
                                contentDescription = "自定义头像",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (presetIndex in 0..2) {
                        val isSelected = !hasCustomAvatar && defaultAvatarStyleIndex == presetIndex
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(2.dp, Color(0xFF10B981), CircleShape)
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(if (isSelected) 3.dp else 0.dp)
                                .clip(CircleShape)
                                .clickable {
                                    AuraHaptics.tap(view)
                                    onSelectDefaultAvatarStyle(presetIndex)
                                }
                        ) {
                            AuraDefaultMemojiAvatar(
                                styleIndex = presetIndex,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            AuraCardDivider(isDark = isDarkTheme)

            // 2. 自定义更换昵称（图标 + 单行昵称）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        draftNickname = if (hasCustomNickname) nickname else ""
                        showNicknameDialog = true
                    }
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_nav_pen_line),
                        contentDescription = "昵称",
                        tint = titleColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Text(
                    text = nickname,
                    fontSize = 16.sp,
                    fontWeight = FontWeight(450),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showNicknameDialog) {
        val trimmedDraft = draftNickname.trim()
        val focusRequester = remember { FocusRequester() }
        val keyboardController = LocalSoftwareKeyboardController.current
        LaunchedEffect(Unit) {
            delay(80L)
            runCatching { focusRequester.requestFocus() }
            keyboardController?.show()
        }
        Dialog(onDismissRequest = { showNicknameDialog = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = auraCardBackgroundColor(isDarkTheme),
                border = BorderStroke(
                    0.8.dp,
                    auraCardBorderColor(isDarkTheme)
                ),
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp)
                ) {
                    Text(
                        text = "修改昵称",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = draftNickname,
                        onValueChange = { input ->
                            if (input.length <= 20) {
                                draftNickname = input
                            }
                        },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = nickname,
                                color = subtitleColor
                            )
                        },
                        supportingText = {
                            Text(
                                text = "${draftNickname.length}/20",
                                fontSize = 11.5.sp,
                                color = subtitleColor
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF10B981),
                            unfocusedBorderColor = auraCardBorderColor(isDarkTheme),
                            focusedTextColor = titleColor,
                            unfocusedTextColor = titleColor,
                            cursorColor = Color(0xFF10B981)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { showNicknameDialog = false }
                        ) {
                            Text(
                                text = "取消",
                                color = subtitleColor,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                AuraHaptics.tap(view)
                                onSaveNickname(trimmedDraft.ifEmpty { null })
                                showNicknameDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF10B981),
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = "保存",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class AuraDynamicMedalSpec(
    val id: String,
    val title: String,
    val description: String,
    val inscription: String,
    val redeemCode: String = "",
    val unlockYear: Int? = null,
    val unlockMonth: Int? = null,
    val unlockDay: Int? = null,
    val expireYear: Int? = null,
    val expireMonth: Int? = null,
    val expireDay: Int? = null
)

private fun Calendar.resetToLocalMidnight(): Calendar = apply {
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}

private fun AuraDynamicMedalSpec.remainingUnlockDays(nowMillis: Long = System.currentTimeMillis()): Int {
    val year = unlockYear ?: return 0
    val month = unlockMonth ?: return 0
    val day = unlockDay ?: return 0
    val todayZeroMillis = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        resetToLocalMidnight()
    }.timeInMillis
    val targetZeroMillis = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month - 1)
        set(Calendar.DAY_OF_MONTH, day)
        resetToLocalMidnight()
    }.timeInMillis
    return round((targetZeroMillis - todayZeroMillis) / 86_400_000.0).toInt().coerceAtLeast(0)
}

private fun AuraDynamicMedalSpec.isUnlockExpired(nowMillis: Long = System.currentTimeMillis()): Boolean {
    val year = expireYear ?: return false
    val month = expireMonth ?: return false
    val day = expireDay ?: return false
    val todayZeroMillis = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        resetToLocalMidnight()
    }.timeInMillis
    val expireZeroMillis = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month - 1)
        set(Calendar.DAY_OF_MONTH, day)
        resetToLocalMidnight()
    }.timeInMillis
    return todayZeroMillis > expireZeroMillis
}

private val AURA_DYNAMIC_MEDALS = listOf(
    AuraDynamicMedalSpec(
        id = "developer",
        title = "开发者",
        description = "开发者专属身份 独一无二 ",
        inscription = "无需多言...",
        expireYear = 2026,
        expireMonth = 12,
        expireDay = 31
    ),
    AuraDynamicMedalSpec(
        id = "open_source_pioneer",
        title = "开源项目",
        description = "真正的共产主义聚集地",
        inscription = "代码还在路上..."
    ),
    AuraDynamicMedalSpec(
        id = "thanksgiving_2026",
        title = "感恩节2026",
        description = "岁岁常欢愉 感恩和相遇",
        inscription = "2026.11.26 发行",
        redeemCode = "1126",
        unlockYear = 2026,
        unlockMonth = 11,
        unlockDay = 26,
        expireYear = 2026,
        expireMonth = 12,
        expireDay = 2
    ),
    AuraDynamicMedalSpec(
        id = "christmas_eve_2026",
        title = "平安夜2026",
        description = "星光落满窗棂 愿你岁岁平安",
        inscription = "2026.12.24 发行",
        redeemCode = "1224",
        unlockYear = 2026,
        unlockMonth = 12,
        unlockDay = 24,
        expireYear = 2026,
        expireMonth = 12,
        expireDay = 30
    ),
    AuraDynamicMedalSpec(
        id = "christmas_2026",
        title = "圣诞节2026",
        description = "愿所有美好都装进圣诞袜",
        inscription = "2026.12.25 发行",
        redeemCode = "1225",
        unlockYear = 2026,
        unlockMonth = 12,
        unlockDay = 25,
        expireYear = 2026,
        expireMonth = 12,
        expireDay = 31
    ),
    AuraDynamicMedalSpec(
        id = "new_years_eve_2026",
        title = "跨年夜2026",
        description = "岁末终章 静候零点",
        inscription = "2026.12.31 发行",
        redeemCode = "1231",
        unlockYear = 2026,
        unlockMonth = 12,
        unlockDay = 31,
        expireYear = 2026,
        expireMonth = 12,
        expireDay = 31
    ),
    AuraDynamicMedalSpec(
        id = "new_years_day_2027",
        title = "元旦2027",
        description = "新年伊始 万象更新",
        inscription = "2027.1.1 发行",
        redeemCode = "2711",
        unlockYear = 2027,
        unlockMonth = 1,
        unlockDay = 1,
        expireYear = 2027,
        expireMonth = 1,
        expireDay = 1
    ),
    AuraDynamicMedalSpec(
        id = "year_2026",
        title = "2026",
        description = "鎏金岁月 铭刻此刻",
        inscription = "今年的新玩意儿真多呀...",
        redeemCode = "2026",
        unlockYear = 2026,
        unlockMonth = 1,
        unlockDay = 1,
        expireYear = 2026,
        expireMonth = 12,
        expireDay = 31
    ),
    AuraDynamicMedalSpec(
        id = "year_2027",
        title = "2027",
        description = "新纪元启幕 未来已至",
        inscription = "在 2027 的时间轴上，写下新的光芒",
        redeemCode = "2027",
        unlockYear = 2027,
        unlockMonth = 1,
        unlockDay = 1,
        expireYear = 2027,
        expireMonth = 12,
        expireDay = 31
    )
)

private val AURA_MYSTERY_BOX_SPEC = AuraDynamicMedalSpec(
    id = "mystery_box",
    title = "勋章盲盒",
    description = "内藏多枚限定彩蛋 会有你想要的",
    inscription = ""
)

private val AURA_BLIND_BOX_REWARD_MEDALS = listOf(
    AuraDynamicMedalSpec(
        id = "blind_box_1",
        title = "Gemini",
        description = "多模态架构大脑",
        inscription = "有什么能帮助你的吗？",
        redeemCode = "0002"
    ),
    AuraDynamicMedalSpec(
        id = "blind_box_2",
        title = "Antigravity",
        description = "外科手术级精准落地",
        inscription = "糟糕！额度不够了...",
        redeemCode = "0003"
    ),
    AuraDynamicMedalSpec(
        id = "blind_box_3",
        title = "Android Studio",
        description = "原生 Kotlin & Compose 引擎",
        inscription = "代码怎么又报错了？！",
        redeemCode = "0004"
    )
)

/**
 * 根据勋章 ID 解析全屏展厅与庆祝页的主题背景基色（"外沉内亮" 高对比衬托勋章本体）
 */
private fun resolveMedalBackdropColor(medalId: String): Color = when (medalId) {
    "developer" -> Color(0xFF281C6E)
    "open_source_pioneer" -> Color(0xFF0A2E5C)
    "thanksgiving_2026" -> Color(0xFF471C0C)
    "christmas_eve_2026" -> Color(0xFF0B1F3A)
    "christmas_2026" -> Color(0xFF0E3322)
    "new_years_eve_2026" -> Color(0xFF1A1646)
    "new_years_day_2027" -> Color(0xFF4A182B)
    "year_2026" -> Color(0xFF1A120E)
    "year_2027" -> Color(0xFF0B1120)
    "blind_box_1" -> Color(0xFF1E296B)
    "blind_box_2" -> Color(0xFF113255)
    "blind_box_3" -> Color(0xFF0E3B33)
    "mystery_box" -> Color(0xFF1B1538)
    else -> Color(0xFF1B1538)
}

private fun resolveMedalSliderAccentColor(medalId: String): Color = when (medalId) {
    "developer" -> Color(0xFF3B82F6)
    "open_source_pioneer" -> Color(0xFF10B981)
    "thanksgiving_2026" -> Color(0xFFF97316)
    "christmas_eve_2026" -> Color(0xFFFBBF24)
    "christmas_2026" -> Color(0xFFF43F5E)
    "new_years_eve_2026" -> Color(0xFFA855F7)
    "new_years_day_2027" -> Color(0xFFFB7185)
    "year_2026" -> Color(0xFFF59E0B)
    "year_2027" -> Color(0xFF38BDF8)
    "blind_box_1" -> Color(0xFF60A5FA)
    "blind_box_2" -> Color(0xFF818CF8)
    "blind_box_3" -> Color(0xFF34D399)
    "mystery_box" -> Color(0xFFC084FC)
    else -> Color(0xFF38BDF8)
}

private val CELEBRATION_CONFETTI_COLORS = listOf(
    Color(0xFF10B981),
    Color(0xFF38BDF8),
    Color(0xFFF59E0B),
    Color(0xFFA855F7),
    Color(0xFFEC4899),
    Color(0xFF34D399)
)

/**
 * 全屏二级页面：勋章（GitHub 1:1 横向分页成就展厅 + 120Hz 背景插值 + 口令兑换联动）
 */
@Composable
private fun AuraMedalsSubScreen(
    isLoggedIn: Boolean = false,
    unlockedMedalIds: Set<String>,
    unlockedMedalDates: Map<String, String> = emptyMap(),
    equippedMedalIds: List<String> = emptyList(),
    onToggleEquipMedal: (String) -> Unit = {},
    initialFocusMedalId: String? = null,
    onConsumeInitialFocusMedal: () -> Unit = {},
    onOpenRedeem: () -> Unit,
    onNavigateToAuth: () -> Unit = {},
    subjectParallaxProvider: () -> Float = { 0f },
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val effectiveUnlockedMedalIds = remember(isLoggedIn, unlockedMedalIds) {
        if (isLoggedIn) unlockedMedalIds else emptySet()
    }
    // 展厅三段式稳定排序：已解锁勋章按解锁时间升序排最前（同日按原始定义序），未解锁常规/特殊勋章居中，勋章盲盒永远置于末位
    val visibleMedals = remember(effectiveUnlockedMedalIds, unlockedMedalDates, isLoggedIn) {
        val unlockedBlindBoxMedals = if (isLoggedIn) {
            AURA_BLIND_BOX_REWARD_MEDALS.filter { it.id in effectiveUnlockedMedalIds }
        } else {
            emptyList()
        }
        val candidatePool = AURA_DYNAMIC_MEDALS + unlockedBlindBoxMedals
        val unlockedMedals = candidatePool
            .withIndex()
            .filter { it.value.id in effectiveUnlockedMedalIds }
            .sortedWith(
                compareBy<IndexedValue<AuraDynamicMedalSpec>>(
                    { indexed ->
                        val spec = indexed.value
                        parseUnlockDateNumeric(unlockedMedalDates[spec.id])
                            ?: if (spec.unlockYear != null && spec.unlockMonth != null && spec.unlockDay != null) {
                                spec.unlockYear * 10000 + spec.unlockMonth * 100 + spec.unlockDay
                            } else {
                                Int.MAX_VALUE
                            }
                    },
                    { it.index }
                )
            )
            .map { it.value }
        val lockedMedals = AURA_DYNAMIC_MEDALS.filter { it.id !in effectiveUnlockedMedalIds }
        unlockedMedals + lockedMedals + AURA_MYSTERY_BOX_SPEC
    }
    val blindBoxTotalCount = AURA_BLIND_BOX_REWARD_MEDALS.size
    val blindBoxUnlockedCount = remember(effectiveUnlockedMedalIds) {
        AURA_BLIND_BOX_REWARD_MEDALS.count { it.id in effectiveUnlockedMedalIds }
    }
    val initialPage = remember(visibleMedals, initialFocusMedalId) {
        if (initialFocusMedalId != null) {
            visibleMedals.indexOfFirst { it.id == initialFocusMedalId }.takeIf { it >= 0 } ?: 0
        } else {
            0
        }
    }
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { visibleMedals.size })
    val sliderCoroutineScope = rememberCoroutineScope()
    LaunchedEffect(initialFocusMedalId, visibleMedals) {
        if (initialFocusMedalId != null) {
            val targetIdx = visibleMedals.indexOfFirst { it.id == initialFocusMedalId }
            if (targetIdx >= 0 && pagerState.currentPage != targetIdx) {
                pagerState.scrollToPage(targetIdx)
            }
            onConsumeInitialFocusMedal()
        }
    }
    val currentPage by remember(pagerState, visibleMedals.size) {
        derivedStateOf { pagerState.currentPage.coerceIn(0, visibleMedals.lastIndex.coerceAtLeast(0)) }
    }
    var currentDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var isLifecycleResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isLifecycleResumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            if (event == Lifecycle.Event.ON_RESUME) {
                currentDateMillis = System.currentTimeMillis()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val sheenProgress by if (isLifecycleResumed) {
        val infiniteTransition = rememberInfiniteTransition(label = "auraMedalsSheen")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 2800
                    0f at 0 using FastOutSlowInEasing
                    1f at 950
                    1f at 2800
                },
                repeatMode = RepeatMode.Restart
            ),
            label = "medalSheenProgress"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                if (size.width <= 0f || size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val glowCenter = Offset(size.width * 0.5f, size.height * 0.30f)
                val glowRadius = (size.width * 0.82f).coerceAtLeast(1f)
                val bb1StageGlowBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF4F7CFF).copy(alpha = 0.24f), Color.Transparent),
                    center = glowCenter,
                    radius = glowRadius
                )
                val bb2StageGlowBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.24f), Color.Transparent),
                    center = glowCenter,
                    radius = glowRadius
                )
                val bb3StageGlowBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF34D399).copy(alpha = 0.24f), Color.Transparent),
                    center = glowCenter,
                    radius = glowRadius
                )
                fun resolveStageGlowBrush(medalId: String): Brush? = when (medalId) {
                    "blind_box_1" -> bb1StageGlowBrush
                    "blind_box_2" -> bb2StageGlowBrush
                    "blind_box_3" -> bb3StageGlowBrush
                    else -> null
                }

                onDrawBehind {
                    if (size.width <= 0f || size.height <= 0f || visibleMedals.isEmpty()) return@onDrawBehind
                    val maxIdx = visibleMedals.lastIndex.coerceAtLeast(0)
                    val position = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                        .coerceIn(0f, maxIdx.toFloat())
                    val leftIdx = position.toInt().coerceIn(0, maxIdx)
                    val rightIdx = (leftIdx + 1).coerceIn(0, maxIdx)
                    val frac = (position - leftIdx).coerceIn(0f, 1f)
                    val smoothT = frac * frac * (3f - 2f * frac)
                    val leftId = visibleMedals.getOrNull(leftIdx)?.id ?: return@onDrawBehind
                    val rightId = visibleMedals.getOrNull(rightIdx)?.id ?: leftId
                    val leftColor = resolveMedalBackdropColor(leftId)
                    val rightColor = resolveMedalBackdropColor(rightId)
                    drawRect(color = lerp(leftColor, rightColor, smoothT))

                    val leftAlpha = (1f - smoothT).coerceIn(0f, 1f)
                    if (leftAlpha > 0.001f) {
                        resolveStageGlowBrush(leftId)?.let { glowBrush ->
                            drawRect(brush = glowBrush, alpha = leftAlpha)
                        }
                    }
                    if (rightIdx != leftIdx && smoothT > 0.001f) {
                        resolveStageGlowBrush(rightId)?.let { glowBrush ->
                            drawRect(brush = glowBrush, alpha = smoothT)
                        }
                    }
                }
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 沉浸式全屏展示：保留原顶栏等高隐形安全区占位以维持居中视觉重心
            Spacer(
                modifier = Modifier
                    .statusBarsPadding()
                    .height(58.dp)
            )

            // 中央 HorizontalPager 展厅主体（1:1 复刻 GitHub 3D 硬币整圈翻转与惯性回弹）
            HorizontalPager(
                state = pagerState,
                key = { visibleMedals.getOrNull(it)?.id ?: "medal_fallback_$it" },
                beyondViewportPageCount = 1,
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapPositionalThreshold = 0.35f
                ),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val medal = visibleMedals.getOrNull(pageIndex) ?: return@HorizontalPager
                val isMysteryBox = medal.id == "mystery_box"
                val isUnlocked = medal.id in effectiveUnlockedMedalIds
                val isExpiredLimited = !isUnlocked && !isMysteryBox && medal.isUnlockExpired(currentDateMillis)
                val hasExpireNotice = !isUnlocked && !isMysteryBox &&
                    medal.expireYear != null && medal.expireMonth != null && medal.expireDay != null
                val showTitleAndDesc = isMysteryBox || isUnlocked
                val showSecondTimelineNode = (isUnlocked && !isMysteryBox) || hasExpireNotice

                val initialFlipDeg = remember(pageIndex, medal.id) {
                    val rawOffset = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction)
                        .coerceIn(-1f, 1f)
                    val eased = 1f - (1f - abs(rawOffset)).pow(1.35f)
                    -sign(rawOffset) * eased * 64f
                }
                var currentFlipDeg by remember { mutableFloatStateOf(initialFlipDeg) }
                var tapSpinTarget by remember { mutableFloatStateOf(0f) }
                val tapSpin = remember { Animatable(0f) }
                val lockedShakeRot = remember { Animatable(0f) }
                val boxLidAnim = remember { Animatable(0f) }
                val boxHopY = remember { Animatable(0f) }
                val boxHopPx = with(LocalDensity.current) { 14.dp.toPx() }
                val coroutineScope = rememberCoroutineScope()

                // 120Hz 物理弹簧（2x 子步积分）驱动单次 ±64° 3D 翻页惯性（空闲时零唤醒零功耗）
                LaunchedEffect(pageIndex, medal.id) {
                    var currentPos = currentFlipDeg
                    var currentVel = 0f
                    var lastNanos = 0L
                    val stiffness = 280f
                    val dampingRatio = 0.84f
                    val damping = 2f * dampingRatio * sqrt(stiffness)
                    snapshotFlow {
                        val rawOffset = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction)
                            .coerceIn(-1f, 1f)
                        val eased = 1f - (1f - abs(rawOffset)).pow(1.35f)
                        -sign(rawOffset) * eased * 64f
                    }.collectLatest { targetDeg ->
                        if (abs(targetDeg - currentPos) > 0.05f || abs(currentVel) > 0.4f) {
                            while (abs(targetDeg - currentPos) > 0.05f || abs(currentVel) > 0.4f) {
                                withFrameNanos { frameNanos ->
                                    val dt = if (lastNanos == 0L) {
                                        0.008f
                                    } else {
                                        ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.025f)
                                    }
                                    lastNanos = frameNanos
                                    val subDt = dt * 0.5f
                                    repeat(2) {
                                        val accel = stiffness * (targetDeg - currentPos) - damping * currentVel
                                        currentVel += accel * subDt
                                        currentPos += currentVel * subDt
                                    }
                                    currentFlipDeg = currentPos
                                }
                            }
                            currentPos = targetDeg
                            currentVel = 0f
                            currentFlipDeg = targetDeg
                        }
                        lastNanos = 0L
                    }
                }

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.weight(0.43f))

                    AuraDynamicMedalBadge(
                        medalId = medal.id,
                        size = 220.dp,
                        sheenProgressProvider = { sheenProgress },
                        shape = CircleShape,
                        outerBorderWidth = 9.dp,
                        outerBorderColor = Color.White,
                        outerShadowElevation = 16.dp,
                        isUnlocked = isUnlocked,
                        boxLidOpenProgress = if (isMysteryBox) boxLidAnim.value else 0f,
                        modifier = Modifier
                            .graphicsLayer {
                                val totalRotY = currentFlipDeg + tapSpin.value
                                val edgeFactor = abs(sin(totalRotY * (PI.toFloat() / 180f)))
                                cameraDistance = 13.5f * density
                                rotationY = totalRotY
                                rotationZ = lockedShakeRot.value
                                translationX = subjectParallaxProvider()
                                translationY = if (isMysteryBox) boxHopY.value else 0f
                                val scale = 1f - 0.075f * edgeFactor
                                scaleX = scale
                                scaleY = scale
                                alpha = 1f
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                AuraHaptics.tap(view)
                                if (isMysteryBox) {
                                    // 盲盒点击 3 轴联动 Q 弹动效：旋转抖动 + 垂直轻跳 + 盒盖微掀回弹
                                    coroutineScope.launch {
                                        launch {
                                            lockedShakeRot.snapTo(0f)
                                            val shakeSteps = floatArrayOf(-9f, 9f, -6f, 6f, -3f, 0f)
                                            for (angle in shakeSteps) {
                                                lockedShakeRot.animateTo(
                                                    targetValue = angle,
                                                    animationSpec = tween(
                                                        durationMillis = 46,
                                                        easing = FastOutSlowInEasing
                                                    )
                                                )
                                            }
                                        }
                                        launch {
                                            boxHopY.animateTo(
                                                targetValue = -boxHopPx,
                                                animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing)
                                            )
                                            boxHopY.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(
                                                    dampingRatio = 0.55f,
                                                    stiffness = 420f
                                                )
                                            )
                                        }
                                        launch {
                                            boxLidAnim.animateTo(
                                                targetValue = 0.55f,
                                                animationSpec = tween(durationMillis = 130, easing = FastOutSlowInEasing)
                                            )
                                            boxLidAnim.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(
                                                    dampingRatio = 0.62f,
                                                    stiffness = 360f
                                                )
                                            )
                                        }
                                    }
                                } else if (isUnlocked) {
                                    tapSpinTarget += 360f
                                    coroutineScope.launch {
                                        tapSpin.animateTo(
                                            targetValue = tapSpinTarget,
                                            animationSpec = spring(
                                                dampingRatio = 0.72f,
                                                stiffness = 160f
                                            )
                                        )
                                    }
                                } else {
                                    coroutineScope.launch {
                                        lockedShakeRot.snapTo(0f)
                                        val shakeSteps = floatArrayOf(-7f, 7f, -4.5f, 4.5f, 0f)
                                        for (angle in shakeSteps) {
                                            lockedShakeRot.animateTo(
                                                targetValue = angle,
                                                animationSpec = tween(
                                                    durationMillis = 52,
                                                    easing = FastOutSlowInEasing
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                    )

                    Spacer(modifier = Modifier.height(56.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = medal.title,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.graphicsLayer {
                                alpha = if (showTitleAndDesc) 1f else 0f
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = medal.description,
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.80f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(horizontal = 32.dp)
                                .graphicsLayer {
                                    alpha = if (showTitleAndDesc) 1f else 0f
                                }
                        )

                        Spacer(modifier = Modifier.height(46.dp))

                        // GitHub 标志性左对齐时间轴
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 32.dp, end = 38.dp)
                        ) {
                            // 第一节点：奖杯圆托 + 解锁状态文案
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.width(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.20f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_award),
                                            contentDescription = null,
                                            colorFilter = ColorFilter.tint(Color.White),
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(1.5.dp)
                                            .height(26.dp)
                                            .graphicsLayer {
                                                alpha = if (showSecondTimelineNode) 1f else 0f
                                            }
                                            .background(Color.White.copy(alpha = 0.32f))
                                    )
                                }

                                Spacer(modifier = Modifier.width(22.dp))

                                Text(
                                    text = when {
                                        isMysteryBox -> "已生成 $blindBoxTotalCount 枚，已开启 $blindBoxUnlockedCount 枚"
                                        isUnlocked -> "解锁时间（${unlockedMedalDates[medal.id] ?: formatCurrentUnlockDate()}）"
                                        isExpiredLimited -> "${medal.expireYear} 限定 · 已绝版"
                                        else -> "未解锁"
                                    },
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (showTitleAndDesc) Color.White else Color.White.copy(alpha = 0.92f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(top = 4.dp)
                                )
                            }

                            // 第二节点：纯白圆点 + 纯白加粗（FontWeight.Bold）铭文
                            val timelineSecondText = when {
                                isUnlocked -> medal.inscription
                                isExpiredLimited -> {
                                    val mm = medal.expireMonth?.toString()?.padStart(2, '0') ?: ""
                                    val dd = medal.expireDay?.toString()?.padStart(2, '0') ?: ""
                                    "截止于 ${medal.expireYear}.$mm.$dd"
                                }
                                hasExpireNotice -> {
                                    val mm = medal.expireMonth?.toString()?.padStart(2, '0') ?: ""
                                    val dd = medal.expireDay?.toString()?.padStart(2, '0') ?: ""
                                    "${medal.expireYear}.$mm.$dd 前可兑换"
                                }
                                else -> ""
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        alpha = if (showSecondTimelineNode) 1f else 0f
                                    },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.width(28.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                }

                                Spacer(modifier = Modifier.width(22.dp))

                                Text(
                                    text = timelineSecondText,
                                    color = Color.White,
                                    fontSize = 14.5.sp,
                                    lineHeight = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(0.57f))
                }
            }

            // 底部分页圆点与磨砂玻璃主按钮
            val activeMedal = visibleMedals.getOrNull(currentPage)
                ?: visibleMedals.firstOrNull()
                ?: return@Column
            val isActiveMysteryBox = activeMedal.id == "mystery_box"
            val isCurrentUnlocked = activeMedal.id in effectiveUnlockedMedalIds
            val remainingDays = if (isCurrentUnlocked || isActiveMysteryBox) {
                0
            } else {
                activeMedal.remainingUnlockDays(currentDateMillis)
            }
            val isCountdownLocked = remainingDays > 0
            val isCurrentExpired = !isCurrentUnlocked && !isActiveMysteryBox &&
                activeMedal.isUnlockExpired(currentDateMillis)
            val isButtonDisabled = isLoggedIn && (isCountdownLocked || isCurrentExpired)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val density = LocalDensity.current
                var isDraggingSlider by remember { mutableStateOf(false) }
                var dragFraction by remember { mutableFloatStateOf(0f) }
                var lastHapticPage by remember { mutableIntStateOf(currentPage) }
                var lastHapticTimeMs by remember { mutableLongStateOf(0L) }
                var activeSliderJob by remember { mutableStateOf<Job?>(null) }
                val latestVisibleMedals by rememberUpdatedState(visibleMedals)
                val latestCurrentPage by rememberUpdatedState(currentPage)
                val knobScale by animateFloatAsState(
                    targetValue = if (isDraggingSlider) 1.1f else 1.0f,
                    animationSpec = tween(durationMillis = 120),
                    label = "medalSliderKnobScale"
                )
                val ringStroke = remember(density) {
                    Stroke(width = with(density) { 2.5.dp.toPx() })
                }
                val baseRingRadiusPx = remember(density) { with(density) { 12.dp.toPx() } }
                val maxRingRadiusPx = remember(density) { with(density) { (12.dp * 1.1f).toPx() } }
                val shadowOffsetYPx = remember(density) { with(density) { 2.dp.toPx() } }
                val trackStrokePx = remember(density) { with(density) { 6.dp.toPx() } }
                val trackBgColor = Color.White.copy(alpha = 0.16f)

                Box(
                    modifier = Modifier
                        .padding(top = 6.dp, bottom = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(256.dp)
                            .height(48.dp)
                            .pointerInput(visibleMedals.size) {
                                val usableTrackWidthPx = (size.width - 2f * maxRingRadiusPx).coerceAtLeast(1f)
                                detectHorizontalDragGestures(
                                    onDragStart = {
                                        activeSliderJob?.cancel()
                                        isDraggingSlider = true
                                        val maxIdx = latestVisibleMedals.lastIndex.coerceAtLeast(1)
                                        dragFraction = ((pagerState.currentPage + pagerState.currentPageOffsetFraction) / maxIdx.toFloat())
                                            .coerceIn(0f, 1f)
                                        lastHapticPage = pagerState.currentPage
                                    },
                                    onHorizontalDrag = { change, dragAmount ->
                                        change.consume()
                                        val rawDelta = dragAmount / usableTrackWidthPx
                                        val dtMs = (change.uptimeMillis - change.previousUptimeMillis)
                                            .coerceAtLeast(1L)
                                            .toFloat()
                                        val speedPxPerMs = abs(dragAmount) / dtMs
                                        val damping = when {
                                            speedPxPerMs > 2.2f -> 0.45f
                                            speedPxPerMs > 1.1f -> 0.72f
                                            else -> 1.0f
                                        }
                                        val newFraction = (dragFraction + rawDelta * damping).coerceIn(0f, 1f)
                                        val actualDeltaFraction = newFraction - dragFraction
                                        dragFraction = newFraction

                                        val lastIdx = latestVisibleMedals.lastIndex.coerceAtLeast(0)
                                        val maxIdx = lastIdx.coerceAtLeast(1)
                                        val pageSizePx = pagerState.layoutInfo.pageSize.toFloat()
                                        if (actualDeltaFraction != 0f && pageSizePx > 0f && lastIdx > 0) {
                                            activeSliderJob?.cancel()
                                            activeSliderJob = sliderCoroutineScope.launch {
                                                pagerState.scrollBy(actualDeltaFraction * maxIdx * pageSizePx)
                                            }
                                        }

                                        val nearestPage = (newFraction * lastIdx).roundToInt().coerceIn(0, lastIdx)
                                        if (nearestPage != lastHapticPage) {
                                            lastHapticPage = nearestPage
                                            val nowMs = SystemClock.uptimeMillis()
                                            if (nowMs - lastHapticTimeMs >= 35L) {
                                                lastHapticTimeMs = nowMs
                                                AuraHaptics.tick(view)
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        val lastIdx = latestVisibleMedals.lastIndex.coerceAtLeast(0)
                                        val targetPage = (dragFraction * lastIdx).roundToInt().coerceIn(0, lastIdx)
                                        isDraggingSlider = false
                                        activeSliderJob?.cancel()
                                        activeSliderJob = sliderCoroutineScope.launch {
                                            pagerState.animateScrollToPage(targetPage)
                                        }
                                    },
                                    onDragCancel = {
                                        val lastIdx = latestVisibleMedals.lastIndex.coerceAtLeast(0)
                                        val targetPage = (dragFraction * lastIdx).roundToInt().coerceIn(0, lastIdx)
                                        isDraggingSlider = false
                                        activeSliderJob?.cancel()
                                        activeSliderJob = sliderCoroutineScope.launch {
                                            pagerState.animateScrollToPage(targetPage)
                                        }
                                    }
                                )
                            }
                            .pointerInput(visibleMedals.size) {
                                val trackStart = maxRingRadiusPx
                                val trackEnd = (size.width - maxRingRadiusPx).coerceAtLeast(trackStart + 1f)
                                val span = (trackEnd - trackStart).coerceAtLeast(1f)
                                detectTapGestures(
                                    onTap = { tapOffset ->
                                        val fraction = ((tapOffset.x - trackStart) / span).coerceIn(0f, 1f)
                                        val lastIdx = latestVisibleMedals.lastIndex.coerceAtLeast(0)
                                        val targetPage = (fraction * lastIdx).roundToInt().coerceIn(0, lastIdx)
                                        if (targetPage != latestCurrentPage) {
                                            val nowMs = SystemClock.uptimeMillis()
                                            if (nowMs - lastHapticTimeMs >= 35L) {
                                                lastHapticTimeMs = nowMs
                                                AuraHaptics.tick(view)
                                            }
                                        }
                                        activeSliderJob?.cancel()
                                        activeSliderJob = sliderCoroutineScope.launch {
                                            pagerState.animateScrollToPage(targetPage)
                                        }
                                    }
                                )
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val totalCount = latestVisibleMedals.size
                            if (totalCount <= 0 || size.width <= 0f || size.height <= 0f) return@Canvas
                            val cy = size.height * 0.5f
                            val trackStart = maxRingRadiusPx
                            val trackEnd = (size.width - maxRingRadiusPx).coerceAtLeast(trackStart + 1f)
                            val trackSpan = trackEnd - trackStart
                            val maxIdx = (totalCount - 1).coerceAtLeast(1)
                            val displayFraction = if (isDraggingSlider) {
                                dragFraction
                            } else {
                                ((pagerState.currentPage + pagerState.currentPageOffsetFraction) / maxIdx.toFloat())
                                    .coerceIn(0f, 1f)
                            }
                            val thumbX = trackStart + trackSpan * displayFraction
                            val ringRadiusPx = baseRingRadiusPx * knobScale

                            val pagerPos = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                                .coerceIn(0f, (totalCount - 1).coerceAtLeast(0).toFloat())
                            val leftIdx = pagerPos.toInt().coerceIn(0, (totalCount - 1).coerceAtLeast(0))
                            val rightIdx = (leftIdx + 1).coerceIn(0, (totalCount - 1).coerceAtLeast(0))
                            val frac = (pagerPos - leftIdx).coerceIn(0f, 1f)
                            val smoothT = frac * frac * (3f - 2f * frac)
                            val leftId = latestVisibleMedals.getOrNull(leftIdx)?.id
                            val rightId = latestVisibleMedals.getOrNull(rightIdx)?.id ?: leftId
                            val resolvedSliderAccentColor = if (leftId != null && rightId != null) {
                                lerp(resolveMedalSliderAccentColor(leftId), resolveMedalSliderAccentColor(rightId), smoothT)
                            } else {
                                Color(0xFF38BDF8)
                            }

                            drawLine(
                                color = trackBgColor,
                                start = Offset(trackStart, cy),
                                end = Offset(trackEnd, cy),
                                strokeWidth = trackStrokePx,
                                cap = StrokeCap.Round
                            )
                            if (thumbX > trackStart) {
                                drawLine(
                                    color = resolvedSliderAccentColor,
                                    start = Offset(trackStart, cy),
                                    end = Offset(thumbX, cy),
                                    strokeWidth = trackStrokePx,
                                    cap = StrokeCap.Round
                                )
                            }
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.28f),
                                radius = ringRadiusPx,
                                center = Offset(thumbX, cy + shadowOffsetYPx)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = ringRadiusPx,
                                center = Offset(thumbX, cy)
                            )
                            drawCircle(
                                color = resolvedSliderAccentColor,
                                radius = ringRadiusPx,
                                center = Offset(thumbX, cy),
                                style = ringStroke
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!isLoggedIn || isActiveMysteryBox || !isCurrentUnlocked) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isButtonDisabled) Color.White.copy(alpha = 0.08f)
                                else Color.White.copy(alpha = 0.16f)
                            )
                            .then(
                                if (!isButtonDisabled) {
                                    Modifier.clickable {
                                        if (!isLoggedIn) {
                                            onNavigateToAuth()
                                        } else {
                                            onOpenRedeem()
                                        }
                                    }
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when {
                                !isLoggedIn -> "登录以解锁勋章"
                                isCurrentExpired -> "不可解锁"
                                isCountdownLocked -> "倒计时 $remainingDays 天"
                                else -> "输入口令解锁"
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isButtonDisabled) Color.White.copy(alpha = 0.52f) else Color.White
                        )
                    }
                } else {
                    val isEquipped = activeMedal.id in equippedMedalIds
                    val isFullEquipped = !isEquipped && equippedMedalIds.size >= 5
                    val equipBgColor = when {
                        isEquipped -> Color.White.copy(alpha = 0.08f)
                        isFullEquipped -> Color.White.copy(alpha = 0.08f)
                        else -> Color.White.copy(alpha = 0.16f)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(equipBgColor)
                            .then(
                                if (isEquipped) {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = Color.White.copy(alpha = 0.24f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .then(
                                if (!isFullEquipped) {
                                    Modifier.clickable {
                                        AuraHaptics.tap(view)
                                        onToggleEquipMedal(activeMedal.id)
                                    }
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when {
                                isEquipped -> "卸下"
                                isFullEquipped -> "已达佩戴上限"
                                else -> "佩戴"
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isFullEquipped) Color.White.copy(alpha = 0.52f) else Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * 全屏三级页面：居中 4 位口令兑换页（自动聚焦弹起键盘、错误抖动、防重复兑换与 DataStore 异常保护持久化）
 */
@Composable
private fun AuraMedalRedeemSubScreen(
    isLoggedIn: Boolean = false,
    unlockedMedalIds: Set<String>,
    onRedeemSuccess: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDarkTheme = LocalIsDarkTheme.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        delay(120L)
        runCatching { focusRequester.requestFocus() }
        keyboardController?.show()
    }

    val pageBgColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
    val titleColor = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
    val subtitleColor = Color(0xFF8E8E95)
    val boxBgColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
    val boxIdleBorderColor = if (isDarkTheme) Color(0xFF28282E) else Color(0xFFE2E2E7)

    var code by remember { mutableStateOf("") }
    var isFocused by remember { mutableStateOf(false) }
    var isRedeemSubmitting by remember { mutableStateOf(false) }
    BackHandler(enabled = isRedeemSubmitting) {
        // 提交校验或准备跳转庆祝页期间拦截系统侧滑返回，防止触发外层 popSubScreen 竞态
    }
    var isError by remember { mutableStateOf(false) }
    var feedbackText by remember { mutableStateOf<String?>(null) }
    var feedbackColor by remember { mutableStateOf(Color(0xFFEF4444)) }
    val shakeOffset = remember { Animatable(0f) }

    val cursorTransition = rememberInfiniteTransition(label = "redeemCursor")
    val cursorAlpha by cursorTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "redeemCursorAlpha"
    )

    val verifyRedeemCode: (String) -> Unit = { input ->
        if (isLoggedIn && !isRedeemSubmitting) {
            isRedeemSubmitting = true
            scope.launch {
                var redeemSucceeded = false
                try {
                    // 静态勋章口令与盲盒奖励映射：解锁时仍会校验证书日期门控（remainingUnlockDays / isUnlockExpired）
                    val targetMedalId = when (input) {
                        "0000" -> "developer"
                        "0001" -> "open_source_pioneer"
                        "1126" -> "thanksgiving_2026"
                        "1224" -> "christmas_eve_2026"
                        "1225" -> "christmas_2026"
                        "1231" -> "new_years_eve_2026"
                        "2711" -> "new_years_day_2027"
                        "2026" -> "year_2026"
                        "2027" -> "year_2027"
                        else -> AURA_BLIND_BOX_REWARD_MEDALS.firstOrNull { it.redeemCode == input }?.id
                    }
                    val targetMedal = targetMedalId?.let { id ->
                        AURA_DYNAMIC_MEDALS.firstOrNull { it.id == id }
                    }
                    val isBlockedByDate = targetMedal != null &&
                        (targetMedal.remainingUnlockDays() > 0 || targetMedal.isUnlockExpired())
                    if (targetMedalId != null && !isBlockedByDate) {
                        if (targetMedalId !in unlockedMedalIds) {
                            AuraHaptics.tap(view)
                            keyboardController?.hide()
                            val updatedIds = (unlockedMedalIds + targetMedalId).joinToString(",")
                            val saved = try {
                                context.dataStore.edit { prefs ->
                                    prefs[UNLOCKED_MEDAL_IDS_KEY] = updatedIds
                                    val existingDates = parseUnlockedMedalDates(
                                        prefs[UNLOCKED_MEDAL_DATES_KEY] ?: ""
                                    ).toMutableMap()
                                    if (targetMedalId !in existingDates) {
                                        existingDates[targetMedalId] = formatCurrentUnlockDate()
                                    }
                                    prefs[UNLOCKED_MEDAL_DATES_KEY] = serializeUnlockedMedalDates(existingDates)
                                }
                                android.app.backup.BackupManager(context).dataChanged()
                                true
                            } catch (e: Exception) {
                                if (e is kotlin.coroutines.cancellation.CancellationException) throw e
                                false
                            }
                            if (saved) {
                                redeemSucceeded = true
                                onRedeemSuccess(targetMedalId)
                            } else {
                                isError = true
                                feedbackColor = Color(0xFFEF4444)
                                feedbackText = "保存失败，请重试"
                                delay(900L)
                                code = ""
                                isError = false
                                feedbackText = null
                            }
                        } else {
                            AuraHaptics.heavy(view)
                            isError = false
                            feedbackColor = Color(0xFFF59E0B)
                            feedbackText = "该勋章已解锁，无需重复兑换"
                            delay(650L)
                            code = ""
                            feedbackText = null
                        }
                    } else {
                        AuraHaptics.heavy(view)
                        isError = true
                        feedbackColor = Color(0xFFEF4444)
                        feedbackText = if (isBlockedByDate) {
                            "口令已失效，请关注后续活动"
                        } else {
                            "口令错误，请重新输入"
                        }
                        shakeOffset.snapTo(0f)
                        val shakeSteps = floatArrayOf(-18f, 18f, -14f, 14f, -8f, 8f, -4f, 0f)
                        for (target in shakeSteps) {
                            shakeOffset.animateTo(
                                targetValue = target,
                                animationSpec = tween(durationMillis = 42, easing = FastOutSlowInEasing)
                            )
                        }
                        delay(420L)
                        code = ""
                        isError = false
                        feedbackText = null
                    }
                } finally {
                    if (!redeemSucceeded) {
                        isRedeemSubmitting = false
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(pageBgColor)
            .padding(horizontal = 16.dp)
    ) {
        // 顶栏
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .defaultMinSize(minHeight = 40.dp)
                .padding(top = 10.dp, bottom = 16.dp)
        ) {
            Text(
                text = "口令兑换",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 居中口令输入区
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "请输入口令",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = titleColor,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "输入 4 位数字解锁专属勋章",
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = subtitleColor,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            BasicTextField(
                value = code,
                onValueChange = { newVal ->
                    if (isRedeemSubmitting) return@BasicTextField
                    val clean = newVal.filter { it.isDigit() }.take(4)
                    val shouldVerify = clean.length == 4 && clean != code
                    code = clean
                    if (clean.isNotEmpty() && isError) {
                        isError = false
                        feedbackText = null
                    }
                    if (shouldVerify) {
                        verifyRedeemCode(clean)
                    }
                },
                modifier = Modifier
                    .focusRequester(focusRequester)
                    .onFocusChanged { focusState ->
                        isFocused = focusState.isFocused
                    },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done
                ),
                decorationBox = {
                    Row(
                        modifier = Modifier
                            .graphicsLayer { translationX = shakeOffset.value }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    runCatching { focusRequester.requestFocus() }
                                    keyboardController?.show()
                                }
                            ),
                        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0 until 4) {
                            val digit = code.getOrNull(i)?.toString() ?: ""
                            val isActiveBox = isFocused && (code.length == i || (i == 3 && code.length == 4))
                            val borderColor = when {
                                isError -> Color(0xFFEF4444)
                                isActiveBox -> Color(0xFF10B981)
                                else -> boxIdleBorderColor
                            }
                            val borderWidth = if (isError || isActiveBox) 2.dp else 0.8.dp

                            Box(
                                modifier = Modifier
                                    .size(width = 56.dp, height = 66.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(boxBgColor)
                                    .border(
                                        width = borderWidth,
                                        color = borderColor,
                                        shape = RoundedCornerShape(16.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (digit.isNotEmpty()) {
                                    Text(
                                        text = digit,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = titleColor
                                    )
                                } else if (isFocused && code.length == i && !isRedeemSubmitting) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(24.dp)
                                            .graphicsLayer { alpha = cursorAlpha }
                                            .clip(CircleShape)
                                            .background(Color(0xFF10B981))
                                    )
                                }
                            }
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier.height(22.dp),
                contentAlignment = Alignment.Center
            ) {
                val msg = feedbackText
                if (msg != null) {
                    Text(
                        text = msg,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = feedbackColor,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private val AURA_RESTORABLE_MEDAL_IDS: Set<String> by lazy {
    (AURA_DYNAMIC_MEDALS + AURA_BLIND_BOX_REWARD_MEDALS)
        .asSequence()
        .map { it.id }
        .filter { it != "mystery_box" }
        .toSet()
}

private fun parseUnlockDateNumeric(dateStr: String?): Int? {
    val trimmed = dateStr?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val parts = trimmed.split(".")
    if (parts.size != 3) return null
    val y = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    val d = parts[2].toIntOrNull() ?: return null
    if (y !in 2000..2100 || m !in 1..12 || d !in 1..31) return null
    return y * 10000 + m * 100 + d
}

private fun pickEarlierUnlockDate(existing: String?, imported: String?): String {
    val existingNum = parseUnlockDateNumeric(existing)
    val importedNum = parseUnlockDateNumeric(imported)
    return when {
        existingNum != null && importedNum != null -> {
            if (importedNum < existingNum) imported!!.trim() else existing!!.trim()
        }
        existingNum != null -> existing!!.trim()
        importedNum != null -> imported!!.trim()
        !existing.isNullOrBlank() -> existing.trim()
        !imported.isNullOrBlank() -> imported.trim()
        else -> formatCurrentUnlockDate()
    }
}

/**
 * 全屏四级页面：彩带庆祝页（置顶 120Hz 零分配 64 枚丝带粒子 + 盲盒开箱/196.dp 弹性徽章跃出）
 */
@Composable
private fun AuraMedalCelebrateSubScreen(
    medalId: String,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val view = LocalView.current
    val density = LocalDensity.current
    val isBlindBoxReward = remember(medalId) {
        AURA_BLIND_BOX_REWARD_MEDALS.any { it.id == medalId }
    }
    val medal = remember(medalId) {
        (AURA_DYNAMIC_MEDALS + AURA_BLIND_BOX_REWARD_MEDALS).firstOrNull { it.id == medalId }
            ?: AURA_DYNAMIC_MEDALS.first()
    }

    val pageBgColor = if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val titleColor = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val subtitleColor = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
    val emerald = Color(0xFF10B981)

    var isRevealed by remember { mutableStateOf(!isBlindBoxReward) }
    val revealContentAlpha by animateFloatAsState(
        targetValue = if (isRevealed) 1f else 0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "celebrateRevealAlpha"
    )
    var remainingSeconds by remember { mutableIntStateOf(5) }
    var hasCompleted by remember { mutableStateOf(false) }
    val finishCelebration: () -> Unit = {
        if (!hasCompleted) {
            hasCompleted = true
            onDone()
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            hasCompleted = true
        }
    }

    LaunchedEffect(Unit) {
        while (!isRevealed && !hasCompleted) {
            delay(50L)
        }
        while (remainingSeconds > 0 && !hasCompleted) {
            delay(1000L)
            if (hasCompleted) break
            remainingSeconds -= 1
        }
        if (!hasCompleted) {
            finishCelebration()
        }
    }

    val unboxBoxShake = remember { Animatable(0f) }
    val unboxLidOpen = remember { Animatable(0f) }
    val unboxBoxAlpha = remember { Animatable(if (isBlindBoxReward) 1f else 0f) }
    val unboxBoxScale = remember { Animatable(1f) }
    val badgeScale = remember { Animatable(if (isBlindBoxReward) 0.20f else 0.35f) }
    val badgeOffsetY = remember { Animatable(if (isBlindBoxReward) 34f else 0f) }

    LaunchedEffect(Unit) {
        if (isBlindBoxReward) {
            AuraHaptics.tick(view)
            val shakeSteps = floatArrayOf(-8f, 8f, -10f, 10f, -6f, 6f, 0f)
            for ((idx, angle) in shakeSteps.withIndex()) {
                launch {
                    unboxLidOpen.animateTo(
                        targetValue = ((idx + 1).toFloat() / shakeSteps.size) * 0.28f,
                        animationSpec = tween(durationMillis = 52, easing = FastOutSlowInEasing)
                    )
                }
                unboxBoxShake.animateTo(
                    targetValue = angle,
                    animationSpec = tween(durationMillis = 52, easing = FastOutSlowInEasing)
                )
            }
            unboxLidOpen.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.58f, stiffness = 340f)
            )
            isRevealed = true
            AuraHaptics.tap(view)
            launch {
                unboxBoxScale.animateTo(
                    targetValue = 1.18f,
                    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                )
            }
            launch {
                unboxBoxAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                )
            }
            launch {
                badgeOffsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            badgeScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        } else {
            badgeScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val celebrateLifecycleOwner = LocalLifecycleOwner.current
    var isCelebrateResumed by remember {
        mutableStateOf(celebrateLifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(celebrateLifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            isCelebrateResumed = celebrateLifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        celebrateLifecycleOwner.lifecycle.addObserver(observer)
        onDispose { celebrateLifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val sheenProgress by if (isCelebrateResumed) {
        val infiniteTransition = rememberInfiniteTransition(label = "celebrateMedalSheen")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 2800
                    0f at 0 using FastOutSlowInEasing
                    1f at 950
                    1f at 2800
                },
                repeatMode = RepeatMode.Restart
            ),
            label = "celebrateSheenProgress"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    // 120Hz 零分配 64 枚彩带丝带粒子原始数组池
    val particleCount = 64
    val pxNorm = remember { FloatArray(particleCount) }
    val pyNorm = remember { FloatArray(particleCount) }
    val pvxNorm = remember { FloatArray(particleCount) }
    val pvyNorm = remember { FloatArray(particleCount) }
    val pRotDeg = remember { FloatArray(particleCount) }
    val pRotSpeed = remember { FloatArray(particleCount) }
    val pPhase = remember { FloatArray(particleCount) }
    val pSwayAmp = remember { FloatArray(particleCount) }
    val pAlpha = remember { FloatArray(particleCount) }
    val pColorIdx = remember { IntArray(particleCount) }
    val pRectSizes = remember(density) {
        val rng = Random(20261201)
        Array(particleCount) { i ->
            val wDp = 5.dp + (i % 4).dp * 1.4f
            val hDp = 11.dp + ((i * 3) % 5).dp * 2.1f
            with(density) { Size(wDp.toPx(), hDp.toPx()) }
        }.also {
            for (i in 0 until particleCount) {
                val angle = rng.nextFloat() * 2f * PI.toFloat()
                val speed = 0.25f + rng.nextFloat() * 0.55f
                pxNorm[i] = 0.5f + (rng.nextFloat() - 0.5f) * 0.16f
                pyNorm[i] = 0.14f + (rng.nextFloat() - 0.5f) * 0.08f
                pvxNorm[i] = cos(angle) * speed * 0.72f
                pvyNorm[i] = -0.22f - rng.nextFloat() * 0.42f + sin(angle) * 0.18f
                pRotDeg[i] = rng.nextFloat() * 360f
                pRotSpeed[i] = (if (i % 2 == 0) 1f else -1f) * (90f + rng.nextFloat() * 190f)
                pPhase[i] = rng.nextFloat() * 6.28f
                pSwayAmp[i] = 0.03f + rng.nextFloat() * 0.06f
                pAlpha[i] = 0.78f + rng.nextFloat() * 0.22f
                pColorIdx[i] = i % CELEBRATION_CONFETTI_COLORS.size
            }
        }
    }

    var confettiFrameTick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(isRevealed, isCelebrateResumed) {
        if (!isRevealed || !isCelebrateResumed) return@LaunchedEffect
        var lastNanos = 0L
        var elapsedSec = 0f
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.033f)
                    elapsedSec += dt
                    val gravity = 0.48f
                    val drag = 1.65f
                    for (i in 0 until particleCount) {
                        pvyNorm[i] = (pvyNorm[i] + gravity * dt).coerceAtMost(0.36f)
                        pvxNorm[i] = pvxNorm[i] * (1f - drag * dt).coerceAtLeast(0f)
                        val sway = sin(elapsedSec * 3.4f + pPhase[i]) * pSwayAmp[i]
                        pxNorm[i] += (pvxNorm[i] + sway) * dt
                        pyNorm[i] += pvyNorm[i] * dt
                        pRotDeg[i] = (pRotDeg[i] + pRotSpeed[i] * dt) % 360f

                        if (pyNorm[i] > 1.08f) {
                            pyNorm[i] = -0.06f - (i % 5) * 0.03f
                            pxNorm[i] = 0.06f + ((i * 37) % 88) / 100f
                            pvxNorm[i] = ((i % 7) - 3) * 0.018f
                            pvyNorm[i] = 0.16f + (i % 4) * 0.045f
                        }
                    }
                    confettiFrameTick = frameNanos
                }
                lastNanos = frameNanos
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(pageBgColor)
            .drawWithContent {
                drawContent()

                // 顶层 120Hz 零分配彩带丝带粒子层（覆盖在徽章与 18.dp 硬件阴影之上且不拦截触摸）
                @Suppress("UNUSED_VARIABLE")
                val tick = confettiFrameTick
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f || revealContentAlpha <= 0.01f) return@drawWithContent

                for (i in 0 until particleCount) {
                    val x = pxNorm[i] * w
                    val y = pyNorm[i] * h
                    val fadeOut = if (pyNorm[i] > 0.85f) {
                        ((1.08f - pyNorm[i]) / 0.23f).coerceIn(0f, 1f)
                    } else {
                        1f
                    }
                    val finalAlpha = pAlpha[i] * fadeOut * revealContentAlpha
                    if (finalAlpha > 0.01f) {
                        withTransform({
                            translate(left = x, top = y)
                            rotate(degrees = pRotDeg[i], pivot = Offset.Zero)
                        }) {
                            drawRect(
                                color = CELEBRATION_CONFETTI_COLORS[pColorIdx[i]],
                                topLeft = Offset.Zero,
                                size = pRectSizes[i],
                                alpha = finalAlpha
                            )
                        }
                    }
                }
            }
    ) {
        // 前景庆祝内容层
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.weight(0.16f))

                Text(
                    text = if (isRevealed) "恭喜获得" else "正在开启盲盒...",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Box(contentAlignment = Alignment.Center) {
                    Spacer(
                        modifier = Modifier
                            .size(236.dp)
                            .drawWithCache {
                                if (size.width <= 0f || size.height <= 0f) {
                                    return@drawWithCache onDrawBehind {}
                                }
                                val auraBrush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF38BDF8).copy(alpha = if (isDarkTheme) 0.24f else 0.18f),
                                        Color(0xFF10B981).copy(alpha = if (isDarkTheme) 0.14f else 0.10f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                                    radius = (size.minDimension * 0.5f).coerceAtLeast(1f)
                                )
                                onDrawBehind {
                                    drawRect(brush = auraBrush)
                                }
                            }
                    )

                    val showUnboxOverlay by remember(isBlindBoxReward) {
                        derivedStateOf { isBlindBoxReward && unboxBoxAlpha.value > 0.01f }
                    }
                    if (showUnboxOverlay) {
                        AuraDynamicMedalBadge(
                            medalId = "mystery_box",
                            size = 196.dp,
                            sheenProgressProvider = { sheenProgress },
                            shape = CircleShape,
                            outerBorderWidth = 8.dp,
                            outerBorderColor = Color.White,
                            outerShadowElevation = 18.dp,
                            isUnlocked = true,
                            boxLidOpenProgress = unboxLidOpen.value,
                            modifier = Modifier.graphicsLayer {
                                rotationZ = unboxBoxShake.value
                                scaleX = unboxBoxScale.value
                                scaleY = unboxBoxScale.value
                                alpha = unboxBoxAlpha.value
                            }
                        )
                    }

                    AuraDynamicMedalBadge(
                        medalId = medal.id,
                        size = 196.dp,
                        sheenProgressProvider = { sheenProgress },
                        shape = CircleShape,
                        outerBorderWidth = 8.dp,
                        outerBorderColor = Color.White,
                        outerShadowElevation = 18.dp,
                        modifier = Modifier.graphicsLayer {
                            scaleX = badgeScale.value
                            scaleY = badgeScale.value
                            translationY = badgeOffsetY.value.dp.toPx()
                            alpha = if (isRevealed) 1f else 0f
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = medal.title,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = titleColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer { alpha = revealContentAlpha }
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = medal.description,
                    fontSize = 15.sp,
                    color = subtitleColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer { alpha = revealContentAlpha }
                )

                Spacer(modifier = Modifier.weight(0.84f))
            }

            val buttonLabel = if (isBlindBoxReward) "太棒了" else "收下勋章"
            Button(
                onClick = {
                    finishCelebration()
                },
                enabled = isRevealed,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = emerald,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .height(52.dp)
                    .graphicsLayer { alpha = revealContentAlpha }
            ) {
                Text(
                    text = if (remainingSeconds > 0) "$buttonLabel (${remainingSeconds}s)" else buttonLabel,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(
                        fontFamily = GoogleSansFontFamily,
                        fontFeatureSettings = "tnum"
                    )
                )
            }
        }
    }
}

// 照片展示数量二级设置页面：包含顶部全宽叠层居中顶栏、动态预览卡片与底部导航栏避让
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AuraSwipeCountSubScreen(
    currentCount: Int,
    onCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val view = LocalView.current
    val density = LocalDensity.current

    val latestCount by rememberUpdatedState(currentCount)
    val latestOnCountChange by rememberUpdatedState(onCountChange)

    // 双向联动：当前有效选择数量（1..MAX_FRAME_COUNT）
    val activeCount = currentCount.coerceIn(1, MAX_FRAME_COUNT)

    // 拨杆几何计算参数（轨道高 132.dp，容器高 156.dp，滑块直径 24.dp）
    val topCenterYPx = with(density) { 24.dp.toPx() }
    val bottomCenterYPx = with(density) { 132.dp.toPx() }
    val travelDistancePx = bottomCenterYPx - topCenterYPx
    val grabThresholdPx = with(density) { 32.dp.toPx() }

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    // 目标进度：底部 1 对应 0f，顶部 10 对应 1f
    val targetFraction = (currentCount - 1).coerceIn(0, 9) / 9f
    val animatedFraction by animateFloatAsState(
        targetValue = if (isDragging) dragFraction else targetFraction,
        animationSpec = if (isDragging) snap() else spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "leverFraction"
    )
    val displayFraction = if (isDragging) dragFraction else animatedFraction

    val knobScale by animateFloatAsState(
        targetValue = if (isDragging) 1.12f else 1.0f,
        animationSpec = tween(120),
        label = "knobScale"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // 1. 顶部居中标题 (沉浸式下推安全区)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .defaultMinSize(minHeight = 40.dp)
                .padding(top = 10.dp, bottom = 8.dp)
        ) {
            Text(
                text = "照片展示数量",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 2. 合并卡片容器：上方「当前展示 + 垂直拨杆」与下方「图框分布矩阵」统一纳入单张 AuraSectionCard
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .auraSectionCard(isDarkTheme)
        ) {
            // 2.1 核心 Hero 区：左展示 + 右垂直滑动拨杆双栏布局
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp, horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                // 左侧「X 张」展示区 (居中偏左)
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.Bottom
                    ) {
                        AnimatedContent(
                            targetState = currentCount,
                            transitionSpec = {
                                if (targetState > initialState) {
                                    (slideInVertically(animationSpec = tween(150)) { height -> height / 2 } + fadeIn(animationSpec = tween(150)))
                                        .togetherWith(slideOutVertically(animationSpec = tween(150)) { height -> -height / 2 } + fadeOut(animationSpec = tween(150)))
                                } else {
                                    (slideInVertically(animationSpec = tween(150)) { height -> -height / 2 } + fadeIn(animationSpec = tween(150)))
                                        .togetherWith(slideOutVertically(animationSpec = tween(150)) { height -> height / 2 } + fadeOut(animationSpec = tween(150)))
                                }
                            },
                            label = "SwipeCountNumberAnim"
                        ) { count ->
                            Text(
                                text = "$count",
                                fontSize = 46.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                                lineHeight = 46.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Text(
                            text = "张",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF8E8E95),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(44.dp))

                // 右侧垂直滑动拨杆模块 (居中偏右，100.dp × 156.dp 宽热区，Initial 阶段优先独占垂直滑动)
                Box(
                    modifier = Modifier
                        .size(width = 100.dp, height = 156.dp)
                        .pointerInput(density) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                down.consume()
                                isDragging = true

                                val currentFraction = (latestCount - 1).coerceIn(0, 9) / 9f
                                val currentThumbY = bottomCenterYPx - currentFraction * travelDistancePx
                                val distanceToThumb = kotlin.math.abs(down.position.y - currentThumbY)
                                val isGrabbed = distanceToThumb <= grabThresholdPx
                                val grabOffsetY = if (isGrabbed) down.position.y - currentThumbY else 0f

                                var lastReportedStep = latestCount
                                var lastTickTimeMs = 0L
                                if (!isGrabbed) {
                                    // 距离较远时直接点按定位到手指高度
                                    val targetThumbY = down.position.y.coerceIn(topCenterYPx, bottomCenterYPx)
                                    val tapFraction = ((bottomCenterYPx - targetThumbY) / travelDistancePx).coerceIn(0f, 1f)
                                    dragFraction = tapFraction
                                    val tapStep = (tapFraction * 9f).roundToInt().coerceIn(0, 9) + 1
                                    if (tapStep != latestCount) {
                                        lastReportedStep = tapStep
                                        lastTickTimeMs = SystemClock.uptimeMillis()
                                        AuraHaptics.tick(view)
                                        latestOnCountChange(tapStep)
                                    }
                                } else {
                                    dragFraction = currentFraction
                                }

                                try {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        if (event.changes.none { it.pressed }) break

                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed) break

                                        event.changes.forEach { it.consume() }

                                        val targetThumbY = (change.position.y - grabOffsetY).coerceIn(topCenterYPx, bottomCenterYPx)
                                        val liveFraction = ((bottomCenterYPx - targetThumbY) / travelDistancePx).coerceIn(0f, 1f)
                                        dragFraction = liveFraction

                                        val newCount = (liveFraction * 9f).roundToInt().coerceIn(0, 9) + 1
                                        if (newCount != lastReportedStep) {
                                            lastReportedStep = newCount
                                            if (newCount != latestCount) {
                                                val nowMs = SystemClock.uptimeMillis()
                                                if (nowMs - lastTickTimeMs >= 45L) {
                                                    lastTickTimeMs = nowMs
                                                    AuraHaptics.tick(view)
                                                }
                                                latestOnCountChange(newCount)
                                            }
                                        }
                                    }
                                } finally {
                                    isDragging = false
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // 1. 视觉底轨 (高 132.dp，宽 6.dp，CircleShape)
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(132.dp)
                            .clip(CircleShape)
                            .background(if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0)),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        // 2. 激活高亮轨 (品牌翠绿，从底部延伸至滑块中心)
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height((12.dp + 108.dp * displayFraction).coerceIn(12.dp, 132.dp))
                                .clip(CircleShape)
                                .background(Color(0xFF10B981))
                        )
                    }

                    // 3. 纯白正圆滑块 (直径 24.dp + 2.5.dp 翠绿描边 + 微阴影 + 拖拽微放大 1.12f，无任何外圈 stateLayer 遮罩)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = 120.dp - 108.dp * displayFraction)
                            .size(24.dp)
                            .graphicsLayer {
                                scaleX = knobScale
                                scaleY = knobScale
                                shadowElevation = 4f
                                shape = CircleShape
                                clip = false
                            }
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(BorderStroke(2.5.dp, Color(0xFF10B981)), CircleShape)
                    )
                }
                }
            }

            AuraCardDivider(isDark = isDarkTheme)

            // 2.2 实况矩阵预览区 (实时展现主页图库分布)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "图框分布矩阵",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF8E8E95)
                    )
                    Text(
                        text = "已启用 $activeCount / $MAX_FRAME_COUNT",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF10B981)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 🌟 图框分布矩阵：从 1 到 MAX_FRAME_COUNT 槽位根据 activeCount 动态点亮（已激活高亮品牌翠绿，未激活低透明度浅灰）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(MAX_FRAME_COUNT) { idx ->
                        val isActivated = idx < activeCount
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isActivated) Color(0xFF10B981) else (if (isDarkTheme) Color(0xFF334155).copy(alpha = 0.6f) else Color(0xFFE2E8F0).copy(alpha = 0.6f))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isActivated) Color.White else Color(0xFF8E8E95)
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

// =========================================================================================
// 🔒 [二级全屏面板：应用锁定与生物识别安全中心 - AuraAppLockSubScreen]
// 【核心职责】：
// - 控制应用私密锁总开关（切启用前调用系统 BiometricPrompt 验证身份后写入 DataStore）；
// - 与 MainActivity ON_STOP / ON_RESUME 超时锁门控实时联动，支持「立即」、「5 分钟后」、「15 分钟后」自动锁定；
// - 与 AuraTotpManager 保持互补解耦（启用两步验证时提供应急解锁兜底路径）。
// 3. 怎么调整参数？
//    - 超时预设：修改 APP_LOCK_TIMEOUT_OPTIONS 列表中的分钟阶梯（0 代表切回即锁）。
// =========================================================================================

/**
 * 隐私应用锁自动锁定时长选项数据模型与顶层静态预设列表
 */
private data class AuraLockTimeoutOption(
    val minutes: Int,
    val title: String
)

private val APP_LOCK_TIMEOUT_OPTIONS = listOf(
    AuraLockTimeoutOption(0, "立即"),
    AuraLockTimeoutOption(5, "5 分钟后"),
    AuraLockTimeoutOption(15, "15 分钟后")
)

@Composable
private fun AuraAppLockSubScreen(
    isBiometricEnabled: Boolean,
    currentTimeout: Int,
    onToggleBiometric: (Boolean) -> Unit,
    onTimeoutChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val view = LocalView.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // 1. 顶部居中标题栏 (沉浸式下推安全区)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .defaultMinSize(minHeight = 40.dp)
                .padding(top = 10.dp, bottom = 8.dp)
        ) {
            Text(
                text = "应用锁定",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 2. 主开关大卡片 (AuraSectionCard 22.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .auraSectionCard(isDarkTheme)
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "生物识别",
                        fontSize = 16.sp,
                        fontWeight = FontWeight(450),
                        color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (isBiometricEnabled) "启动应用/返回前台时验证身份" else "使用设备指纹/面容/密码",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xFF8E8E95)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                AuraToggleSwitch(
                    checked = isBiometricEnabled,
                    onCheckedChange = { targetState ->
                        AuraHaptics.tap(view)
                        onToggleBiometric(targetState)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. 自动锁定时间卡片 (由 isBiometricEnabled 动态控制交互与透明度)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (isBiometricEnabled) 1f else 0.42f)
        ) {
            Text(
                text = "自动锁定时间",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF8E8E95),
                modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
            )

            AuraSectionCard(isDark = isDarkTheme) {
                APP_LOCK_TIMEOUT_OPTIONS.forEachIndexed { index, option ->
                    val isSelected = (currentTimeout == option.minutes)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clickable(enabled = isBiometricEnabled) {
                                AuraHaptics.tap(view)
                                onTimeoutChange(option.minutes)
                            }
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight(450),
                            color = if (isDarkTheme) (if (isSelected) Color(0xFFF4F4F6) else Color(0xFF8E8E95)) else (if (isSelected) Color(0xFF171717) else Color(0xFF44444A)),
                            modifier = Modifier.weight(1f)
                        )

                        // 极简单选指示器（右侧 22.dp 固定占位；选中态居中显示 10.dp 品牌翠绿小圆点，未选中态完全留白）
                        val radioDotScale by animateFloatAsState(
                            targetValue = if (isSelected) 1f else 0f,
                            animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                            label = "lock_radio_dot_scale"
                        )

                        Box(
                            modifier = Modifier.size(22.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (radioDotScale > 0f) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .graphicsLayer {
                                            scaleX = radioDotScale
                                            scaleY = radioDotScale
                                            alpha = radioDotScale
                                        }
                                        .clip(CircleShape)
                                        .background(Color(0xFF10B981))
                                )
                            }
                        }
                    }

                    if (index < APP_LOCK_TIMEOUT_OPTIONS.size - 1) {
                        AuraCardDivider(isDark = isDarkTheme)
                    }
                }
            }
        }
    }
}

// =========================================================================================
// 🧹 [二级全屏面板：清理图片缓存]
// 1:1 承载图片离线缓存实时扫描、一键极速深度释放及状态响应式刷新
// =========================================================================================

/**
 * 10KB 幽灵缓存过滤阈值：
 * Linux / Android (Ext4/F2FS) 文件夹本身会占用固定目录项字节，空目录或空子目录可能保留 4096 字节元数据；
 * 低于此阈值在界面统一视为无有效缓存，避免产生 "0.00 MB" 的视觉困扰并确保点击清理后能进入完成态。
 */
private const val CACHE_EFFECTIVE_THRESHOLD_BYTES = 1024L * 10L
private const val APK_EXTENSION = ".apk"

/**
 * 存储清理白名单扫描范围说明：
 * 仅统计与清理系统标准临时缓存目录（context.cacheDir、context.externalCacheDir 与 context.codeCacheDir）；
 * 显式豁免跳过 context.cacheDir/widgets 小组件渲染安全隔离区（由卡片删除时自动清理，不纳入全局缓存统计与清理）；
 * 严禁遍历或删除 context.filesDir 用户数据区（首页本地相片沙盒 filesDir/frames、Tab 2 贴纸目录与 DataStore 配置均位于 filesDir），
 * 确保一键清理缓存时绝对不会误删用户的纪念相片、贴纸资源或本地持久化状态。
 */
private fun calculateAppCacheSizeBytes(context: Context): Long {
    fun getDirectorySize(dir: File?, skipWidgetSubdir: Boolean = false): Long {
        if (dir == null || !dir.exists()) return 0L
        var total = 0L
        val files = dir.listFiles() ?: return 0L
        for (file in files) {
            if (skipWidgetSubdir && file.isDirectory && file.name == "widgets") {
                continue
            }
            total += if (file.isDirectory) {
                getDirectorySize(file)
            } else {
                file.length()
            }
        }
        return total
    }

    var totalBytes = 0L
    try {
        totalBytes += getDirectorySize(context.cacheDir, skipWidgetSubdir = true)
        totalBytes += getDirectorySize(context.externalCacheDir)
        totalBytes += getDirectorySize(context.codeCacheDir)
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return totalBytes
}

private fun formatCacheSize(bytes: Long): Pair<String, String> {
    if (bytes <= CACHE_EFFECTIVE_THRESHOLD_BYTES) return "0" to "MB" // 小于 10KB 视为完全清空
    val mb = bytes / (1024.0 * 1024.0)
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format(Locale.US, "%.2f", gb) to "GB"
        else -> String.format(Locale.US, "%.2f", mb) to "MB"
    }
}

private fun getApkDownloadDirs(context: Context): List<File> {
    val internalDownloadDir = File(context.filesDir, "Download")
    val externalDownloadDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
    return listOfNotNull(internalDownloadDir, externalDownloadDir)
        .distinctBy { runCatching { it.canonicalPath }.getOrDefault(it.absolutePath) }
}

/**
 * 🌟 扫描内部私有更新目录 (filesDir/Download) 及外部下载目录中的所有 .apk 安装包文件大小，并返回 (字节大小 to MB)
 */
private fun calculateApkCacheSize(context: Context): Pair<Long, Float> {
    var totalBytes = 0L
    try {
        getApkDownloadDirs(context).forEach { downloadDir ->
            if (downloadDir.exists()) {
                downloadDir.listFiles { file -> file.isFile && file.name.endsWith(APK_EXTENSION, ignoreCase = true) }
                    ?.forEach { apk ->
                        totalBytes += apk.length()
                    }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    val mb = (totalBytes.toDouble() / (1024.0 * 1024.0)).toFloat()
    return totalBytes to mb
}

/**
 * 🌟 一键粉碎删除更新安装包：
 * 物理扫描并彻底删除内部私有更新目录 (context.filesDir/Download) 及旧版外部下载目录
 * (context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)) 下所有遗留的 .apk 文件，
 * 包含 OTA 增量更新包及历史遗留安装包，深层释放应用存储空间。
 */
private fun deleteApkFiles(context: Context) {
    try {
        getApkDownloadDirs(context).forEach { downloadDir ->
            if (downloadDir.exists()) {
                downloadDir.listFiles { file -> file.isFile && file.name.endsWith(APK_EXTENSION, ignoreCase = true) }
                    ?.forEach { apk ->
                        try {
                            apk.delete()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

/**
 * 🪪 身份验证器专属二级页面 (符合 RFC 6238 与 Google Authenticator 规范的全套 2FA 功能)
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AuraAuthenticatorSubScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDarkTheme = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()
    val windowInfo = LocalWindowInfo.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current

    // BringIntoView 与输入框软键盘展开监听
    val verifyCardBringIntoView = remember { BringIntoViewRequester() }
    var isInputFocused by remember { mutableStateOf(false) }
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0

    // 当输入框获焦且系统键盘展开时，等待键盘动画完成并平滑顶起整张核验卡片
    LaunchedEffect(isInputFocused, isImeVisible) {
        if (isInputFocused && isImeVisible) {
            delay(150L)
            try {
                verifyCardBringIntoView.bringIntoView()
            } catch (_: Exception) {}
        }
    }

    // 持久化状态
    var isBound by remember { mutableStateOf(AuraTotpManager.isTotpBound(context)) }
    var isLockEnabled by remember { mutableStateOf(AuraTotpManager.isTotpLockEnabled(context)) }

    // 密钥库异常提示：若已持久化 Keystore 密文但解密失败，明确告知用户并保留底层密文
    LaunchedEffect(Unit) {
        if (AuraTotpManager.hasKeystoreDecryptError(context)) {
            Toast.makeText(context, "身份验证器密钥解密失败，原有密钥已保留", Toast.LENGTH_LONG).show()
        }
    }

    // 当前待激活或已激活的 Base32 密钥
    var currentSecret by remember {
        mutableStateOf(AuraTotpManager.getSecret(context) ?: AuraTotpManager.generateSecret())
    }

    // 官方 URI 与异步后台生成的二维码 Bitmap（避免主线程同步矩阵染色卡顿）
    val totpUri = remember(currentSecret) { AuraTotpManager.getTotpUri(currentSecret) }
    val qrBitmap by produceState<android.graphics.Bitmap?>(
        initialValue = null,
        key1 = totpUri,
        key2 = isBound
    ) {
        value = if (!isBound) {
            withContext(Dispatchers.Default) {
                AuraTotpManager.generateQrBitmap(totpUri, 512)
            }
        } else {
            null
        }
    }

    // 未激活校验状态与防重入标记
    var inputCode by remember { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }

    // 备用恢复码弹窗与数据
    var showBackupCodesDialog by remember { mutableStateOf(false) }
    var currentBackupCodes by remember { mutableStateOf<List<String>>(emptyList()) }
    var backupCodesDialogTitle by remember { mutableStateOf("备用恢复码") }

    // 重新绑定验证弹窗
    var showRebindDialog by remember { mutableStateOf(false) }

    // 解绑确认弹窗
    var showUnbindDialog by remember { mutableStateOf(false) }

    // 焦点 / 切回前台剪贴板 6 位纯数字自动捕获填充
    DisposableEffect(windowInfo.isWindowFocused) {
        if (windowInfo.isWindowFocused && !isBound && !isVerifying) {
            runCatching {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                val clipText = clipboard?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()?.trim() ?: ""
                if (clipText.matches(Regex("""^\d{6}$""")) && clipText != inputCode) {
                    inputCode = clipText
                    Toast.makeText(context, "已从剪贴板自动填入: $clipText", Toast.LENGTH_SHORT).show()
                }
            }
        }
        onDispose {}
    }

    // 统一核验并激活绑定回调 (输满 6 位自动触发，或点击按钮手动触发)
    val handleVerifyAndBind: () -> Unit = {
        if (!isVerifying) {
            if (inputCode.length != 6) {
                AuraHaptics.heavy(view)
                Toast.makeText(context, "请输入 6 位动态口令", Toast.LENGTH_SHORT).show()
            } else {
                isVerifying = true
                val verified = AuraTotpManager.verifyTotpWithSecret(currentSecret, inputCode)
                if (verified) {
                    AuraHaptics.tap(view)
                    // 🌟 核验成功：优先收起系统软键盘，避免遮挡后续弹出的备用恢复码弹窗
                    keyboardController?.hide()
                    val codes = AuraTotpManager.bindSecret(context, currentSecret)
                    // 🌟 二选一安全互斥：开启身份验证器锁定时，同步关闭系统生物识别锁
                    scope.launch {
                        context.dataStore.edit { prefs ->
                            prefs[BIOMETRIC_LOCK_KEY] = false
                        }
                    }
                    isBound = true
                    isLockEnabled = true
                    currentBackupCodes = codes
                    backupCodesDialogTitle = "🎉 绑定成功！请保存备用恢复码"
                    showBackupCodesDialog = true
                    inputCode = ""
                    isVerifying = false
                    Toast.makeText(context, "身份验证器绑定成功！", Toast.LENGTH_SHORT).show()
                } else {
                    AuraHaptics.heavy(view)
                    Toast.makeText(context, "口令错误或已过期，请重新输入", Toast.LENGTH_SHORT).show()
                    // 🌟 错误反馈缓冲 300ms 后自动清空，保留输入框焦点与键盘，第 1 格恢复待输入高亮
                    scope.launch {
                        delay(300L)
                        inputCode = ""
                        isVerifying = false
                    }
                }
            }
        }
    }

    val textPrimary = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
    val textSecondary = Color(0xFF8E8E95)
    val bgColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
    val scrollState = rememberScrollState()
    val fadeEndPx = with(density) { 108.dp.toPx() }
    val topAlphaMaskBrush = remember(fadeEndPx, bgColor) {
        Brush.verticalGradient(
            0.0f to bgColor.copy(alpha = 0.84f),
            0.55f to bgColor.copy(alpha = 0.76f),
            0.82f to bgColor.copy(alpha = 0.30f),
            1.0f to Color.Transparent,
            startY = 0f,
            endY = fadeEndPx
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .drawWithContent {
                    drawContent()
                    val h = size.height
                    if (h > 0f) {
                        drawRect(
                            brush = topAlphaMaskBrush,
                            topLeft = Offset.Zero,
                            size = Size(size.width, fadeEndPx.coerceAtMost(h))
                        )
                    }
                }
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.statusBarsPadding().height(76.dp))

        if (!isBound) {
            // =========================================================================
            // 🟡 [未绑定态] 四张结构统一的步骤卡片
            // =========================================================================

            // 第一张卡片：Google 身份验证器说明 + 一键添加按钮
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .auraSectionCard(isDarkTheme)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_google_authenticator),
                            contentDescription = "Google 身份验证器",
                            modifier = Modifier.size(34.dp),
                            contentScale = ContentScale.Fit
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Google 身份验证器",
                                fontSize = 16.sp,
                                fontWeight = FontWeight(450),
                                color = textPrimary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "由谷歌公司设计",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = textSecondary,
                                lineHeight = 17.sp
                            )
                        }

                        // 🌟 待激活态右侧居中 26.dp 红色实心圆形问号指示器
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "?",
                                fontSize = 14.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                style = androidx.compose.ui.text.TextStyle(
                                    fontFamily = GoogleSansFontFamily,
                                    platformStyle = @Suppress("DEPRECATION") androidx.compose.ui.text.PlatformTextStyle(
                                        includeFontPadding = false
                                    )
                                )
                            )
                        }
                    }
                }

                AuraCardDivider(isDark = isDarkTheme)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(totpUri))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "未检测到支持的身份验证器应用，请扫描下方二维码或手动复制密钥",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF10B981)
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_id_card_lanyard),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "快捷添加",
                                fontSize = 16.sp,
                                fontWeight = FontWeight(450),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 第二张卡片：2.扫描下方二维码添加
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .auraSectionCard(isDarkTheme)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 13.dp)
                ) {
                    Text(
                        text = "2.扫描下方二维码添加",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = textSecondary
                    )
                }

                AuraCardDivider(isDark = isDarkTheme)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(220.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White)
                                .border(
                                    width = 0.8.dp,
                                    color = auraCardBorderColor(isDarkTheme),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val currentQrBitmap = qrBitmap
                            if (currentQrBitmap != null) {
                                Image(
                                    bitmap = currentQrBitmap.asImageBitmap(),
                                    contentDescription = "TOTP 二维码",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "打开 Google 身份验证器、Microsoft Authenticator 扫描上方二维码",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 第三张卡片：3.无法扫码？手动添加密钥
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .auraSectionCard(isDarkTheme)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 13.dp)
                ) {
                    Text(
                        text = "3.无法扫码？手动添加密钥",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = textSecondary
                    )
                }

                AuraCardDivider(isDark = isDarkTheme)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "发行方: Jeesemmy-Aura", fontSize = 12.sp, color = textSecondary)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val formattedKey = remember(currentSecret) { Base32.formatGrouped(currentSecret) }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = formattedKey,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = if (isDarkTheme) Color(0xFF34D399) else Color(0xFF059669),
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF10B981).copy(alpha = 0.1f))
                                .clickable {
                                    AuraHaptics.tap(view)
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    val clip = ClipData.newPlainText("Aura TOTP 密钥", currentSecret).apply {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                            description.extras = PersistableBundle().apply {
                                                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                                            }
                                        }
                                    }
                                    clipboard?.setPrimaryClip(clip)
                                    Toast.makeText(context, "密钥已复制到剪贴板", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "复制",
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "复制密钥",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF10B981)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 第四张卡片：4.核验并激活
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewRequester(verifyCardBringIntoView)
                    .auraSectionCard(isDarkTheme)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 13.dp)
                ) {
                    Text(
                        text = "4.核验并激活",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = textSecondary
                    )
                }

                AuraCardDivider(isDark = isDarkTheme)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "请输入身份验证器中的 6 位动态口令：",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = textSecondary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 6 格数字输入框，底层绑定 BasicTextField 支持键盘与剪贴板输入
                        BasicTextField(
                            value = inputCode,
                            onValueChange = { newVal ->
                                if (isVerifying) return@BasicTextField
                                val clean = newVal.filter { it.isDigit() }.take(6)
                                val shouldAutoVerify = clean.length == 6 && clean != inputCode
                                inputCode = clean
                                if (shouldAutoVerify) {
                                    handleVerifyAndBind()
                                }
                            },
                            modifier = Modifier.onFocusChanged { focusState ->
                                isInputFocused = focusState.isFocused
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.NumberPassword,
                                imeAction = ImeAction.Done
                            ),
                            decorationBox = {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                                ) {
                                    for (i in 0 until 6) {
                                        val digit = inputCode.getOrNull(i)?.toString() ?: ""
                                        val isFocusedBox = inputCode.length == i || (i == 5 && inputCode.length == 6)
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp, 52.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA))
                                                .border(
                                                    width = if (isFocusedBox) 2.dp else 0.8.dp,
                                                    color = if (isFocusedBox) Color(0xFF10B981)
                                                    else if (isDarkTheme) Color(0xFF28282E) else Color(0xFFE2E2E7),
                                                    shape = RoundedCornerShape(12.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = digit,
                                                fontSize = 22.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                color = textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = handleVerifyAndBind,
                            enabled = inputCode.length == 6 && !isVerifying,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF10B981),
                                disabledContainerColor = Color(0xFF10B981).copy(alpha = 0.35f)
                            )
                        ) {
                            Text(
                                text = "立即核验",
                                fontSize = 16.sp,
                                fontWeight = FontWeight(450),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

        } else {
            // =========================================================================
            // 🟢 [已绑定态] 总控大开关 + 互斥说明 + 备用恢复码 + 重新绑定 + 解绑
            // =========================================================================

            // A. 顶部已绑定状态卡片
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .auraSectionCard(isDarkTheme)
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_google_authenticator),
                        contentDescription = "Google 身份验证器",
                        modifier = Modifier.size(34.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Google 身份验证器",
                            fontSize = 16.sp,
                            fontWeight = FontWeight(450),
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "账户: Jeesemmy-Aura",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = textSecondary
                        )
                    }

                    // 🌟 右侧居中 26.dp 品牌翠绿圆形对勾指示器 (仅开启时显示，关闭时平滑淡出消失)
                    AnimatedVisibility(
                        visible = isLockEnabled,
                        enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.82f, animationSpec = tween(220)),
                        exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.82f, animationSpec = tween(200))
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981)),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                val path = Path().apply {
                                    moveTo(w * 0.28f, h * 0.50f)
                                    lineTo(w * 0.44f, h * 0.68f)
                                    lineTo(w * 0.72f, h * 0.36f)
                                }
                                drawPath(
                                    path = path,
                                    color = Color.White,
                                    style = Stroke(
                                        width = 2.0.dp.toPx(),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // B. 启用身份验证器锁定总开关
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .auraSectionCard(isDarkTheme)
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "启用身份验证器",
                            fontSize = 16.sp,
                            fontWeight = FontWeight(450),
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (isLockEnabled) "进入应用时验证6位动态口令" else "已关闭",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    AuraToggleSwitch(
                        checked = isLockEnabled,
                        onCheckedChange = { checked ->
                            AuraHaptics.tap(view)
                            AuraTotpManager.setTotpLockEnabled(context, checked)
                            isLockEnabled = checked
                            if (checked) {
                                // 🌟 二选一安全互斥：开启身份验证器锁定时，同步关闭系统生物识别锁
                                scope.launch {
                                    context.dataStore.edit { prefs ->
                                        prefs[BIOMETRIC_LOCK_KEY] = false
                                    }
                                }
                                Toast.makeText(context, "已启用身份验证器", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "已关闭身份验证器", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))



            // C. 安全与密钥管理卡片
            Text(
                text = "安全与密钥管理",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = textSecondary,
                modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
            )

            val arrowTint = if (isDarkTheme) Color(0xFF5A5A64) else Color(0xFFB8B8C0)
            AuraSectionCard(isDark = isDarkTheme) {
                // 1. 查看备用恢复码
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val codesResult = AuraTotpManager.getBackupCodesResult(context)
                            if (codesResult.isSuccess) {
                                currentBackupCodes = codesResult.getOrDefault(emptyList())
                                backupCodesDialogTitle = "备用恢复码"
                                showBackupCodesDialog = true
                            } else {
                                Toast.makeText(context, "备用恢复码解密失败，请重试", Toast.LENGTH_LONG).show()
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_id_card_lanyard),
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "查看备用恢复码",
                            fontSize = 16.sp,
                            fontWeight = FontWeight(450),
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "用于无法使用验证器App时应急单次解锁",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = textSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = arrowTint,
                        modifier = Modifier.size(18.dp)
                    )
                }

                AuraCardDivider(isDark = isDarkTheme)

                // 2. 重新绑定密钥
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showRebindDialog = true
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "重新绑定密钥",
                            fontSize = 16.sp,
                            fontWeight = FontWeight(450),
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "更换验证器设备或重新生成新密钥",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = textSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = arrowTint,
                        modifier = Modifier.size(18.dp)
                    )
                }

                AuraCardDivider(isDark = isDarkTheme)

                // 3. 解除绑定 (危险红字操作)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showUnbindDialog = true
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✕",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEF4444)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "解除绑定",
                            fontSize = 16.sp,
                            fontWeight = FontWeight(450),
                            color = Color(0xFFEF4444)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "清除密钥并关闭验证器锁定",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = textSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = arrowTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
        }

        // 顶层透明悬浮固定主标题（不遮挡下方状态栏与标题区的 DstIn 柔和渐隐效果）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .defaultMinSize(minHeight = 48.dp)
                .padding(top = 10.dp, bottom = 18.dp)
        ) {
            Text(
                text = "身份验证器",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }

    // =========================================================================
    // 📋 [弹窗 1] 备用恢复码展示与重置弹窗
    // =========================================================================
    if (showBackupCodesDialog) {
        BackupCodesManagementDialog(
            title = backupCodesDialogTitle,
            codes = currentBackupCodes,
            onDismiss = { showBackupCodesDialog = false },
            onRegenerate = {
                AuraHaptics.tap(view)
                val newCodes = AuraTotpManager.regenerateBackupCodes(context)
                currentBackupCodes = newCodes
                Toast.makeText(context, "已生成 6 组全新备用恢复码，原恢复码已全部失效", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // =========================================================================
    // 🔄 [弹窗 2] 重新绑定前安全核验弹窗
    // =========================================================================
    if (showRebindDialog) {
        TotpSecurityVerifyDialog(
            title = "重新绑定安全核验",
            description = "为了您的数据安全，重新绑定前请输入当前 6 位动态验证码或 8 位备用恢复码：",
            onDismiss = { showRebindDialog = false },
            onVerified = {
                showRebindDialog = false
                AuraTotpManager.unbind(context)
                currentSecret = AuraTotpManager.generateSecret()
                isBound = false
                isLockEnabled = false
                inputCode = ""
                Toast.makeText(context, "安全核验通过，请添加并激活新密钥", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // =========================================================================
    // ⚠️ [弹窗 3] 解除绑定安全确认弹窗
    // =========================================================================
    if (showUnbindDialog) {
        TotpSecurityVerifyDialog(
            title = "解除身份验证器绑定",
            description = "⚠️ 警告：解除绑定后将清除密钥并关闭验证器锁定防护。\n请输入当前 6 位动态验证码或 8 位备用恢复码确认：",
            confirmButtonColor = Color(0xFFEF4444),
            confirmButtonText = "确认解除",
            onDismiss = { showUnbindDialog = false },
            onVerified = {
                showUnbindDialog = false
                AuraTotpManager.unbind(context)
                currentSecret = AuraTotpManager.generateSecret()
                isBound = false
                isLockEnabled = false
                inputCode = ""
                Toast.makeText(context, "已成功解除身份验证器绑定", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

/**
 * 备用恢复码展示与管理对话框
 */
@Composable
private fun BackupCodesManagementDialog(
    title: String,
    codes: List<String>,
    onDismiss: () -> Unit,
    onRegenerate: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDark = LocalIsDarkTheme.current
    val textPrimary = if (isDark) Color(0xFFF4F4F6) else Color(0xFF171717)
    val textSecondary = Color(0xFF8E8E95)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = auraCardBackgroundColor(isDark),
            border = BorderStroke(0.8.dp, auraCardBorderColor(isDark))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "请妥善保管以下 8 位备用恢复码。当无法接收动态口令时可用于应急解锁。每组仅可单次使用，使用后自动销毁。",
                    fontSize = 13.sp,
                    color = textSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2 列网格展示恢复码
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isDark) Color(0xFF0D0D0F) else Color(0xFFFAFAFA))
                        .border(
                            width = 0.8.dp,
                            color = auraCardBorderColor(isDark),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (codes.isEmpty()) {
                        Text(
                            text = "暂无有效备用恢复码，可点击下方按钮重新生成",
                            fontSize = 13.sp,
                            color = textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        )
                    } else {
                        val chunkedCodes = codes.chunked(2)
                        chunkedCodes.forEach { rowCodes ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowCodes.forEach { code ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(auraCardBackgroundColor(isDark))
                                            .border(
                                                width = 0.8.dp,
                                                color = auraCardBorderColor(isDark),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = code,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
                                        )
                                    }
                                }
                                if (rowCodes.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 复制全部与重新生成
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            AuraHaptics.tap(view)
                            if (codes.isEmpty()) return@OutlinedButton
                            val formatted = buildString {
                                appendLine("Aura 身份验证器备用恢复码：")
                                codes.forEachIndexed { i, c ->
                                    appendLine("${i + 1}. $c")
                                }
                                append("每组仅限单次使用，请妥善保管。")
                            }
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            val clip = ClipData.newPlainText("Aura 备用恢复码", formatted).apply {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    description.extras = PersistableBundle().apply {
                                        putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                                    }
                                }
                            }
                            clipboard?.setPrimaryClip(clip)
                            Toast.makeText(context, "已复制所有有效备用恢复码", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF10B981))
                    ) {
                        Text("复制全部", fontSize = 13.5.sp, color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = onRegenerate,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.8.dp, auraCardBorderColor(isDark))
                    ) {
                        Text("重新生成", fontSize = 13.5.sp, color = textPrimary, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Text("完成", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

/**
 * 身份验证器安全核验对话框 (支持 6 位动态口令或 8 位备用恢复码)
 */
@Composable
private fun TotpSecurityVerifyDialog(
    title: String,
    description: String,
    confirmButtonColor: Color = Color(0xFF10B981),
    confirmButtonText: String = "核验通过",
    onDismiss: () -> Unit,
    onVerified: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDark = LocalIsDarkTheme.current
    val textPrimary = if (isDark) Color(0xFFF4F4F6) else Color(0xFF171717)
    val textSecondary = Color(0xFF8E8E95)
    val scope = rememberCoroutineScope()

    var inputCode by remember { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = auraCardBackgroundColor(isDark),
            border = BorderStroke(0.8.dp, auraCardBorderColor(isDark))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = textSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = inputCode,
                    onValueChange = {
                        if (!isVerifying) {
                            inputCode = it.take(9).uppercase()
                        }
                    },
                    placeholder = { Text("6 位口令或 8 位恢复码") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = textPrimary,
                        unfocusedTextColor = textPrimary,
                        focusedPlaceholderColor = textSecondary.copy(alpha = 0.7f),
                        unfocusedPlaceholderColor = textSecondary.copy(alpha = 0.7f),
                        cursorColor = confirmButtonColor,
                        focusedBorderColor = confirmButtonColor,
                        unfocusedBorderColor = auraCardBorderColor(isDark)
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("取消", color = textSecondary)
                    }

                    Button(
                        onClick = {
                            if (isVerifying) return@Button
                            val clean = inputCode.trim()
                            if (clean.isEmpty()) {
                                AuraHaptics.heavy(view)
                                Toast.makeText(context, "请输入验证码", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            isVerifying = true
                            when (AuraTotpManager.verifyTotpOrBackupDetailed(context, clean)) {
                                AuraTotpManager.TotpVerifyStatus.VERIFIED -> {
                                    AuraHaptics.tap(view)
                                    isVerifying = false
                                    onVerified()
                                }
                                AuraTotpManager.TotpVerifyStatus.DECRYPT_ERROR -> {
                                    AuraHaptics.heavy(view)
                                    Toast.makeText(context, "本地安全密钥解密失败，原有密钥已保留，请重试", Toast.LENGTH_LONG).show()
                                    scope.launch {
                                        delay(300L)
                                        isVerifying = false
                                    }
                                }
                                AuraTotpManager.TotpVerifyStatus.INVALID_CODE -> {
                                    AuraHaptics.heavy(view)
                                    Toast.makeText(context, "验证码错误或恢复码已失效", Toast.LENGTH_SHORT).show()
                                    scope.launch {
                                        delay(300L)
                                        inputCode = ""
                                        isVerifying = false
                                    }
                                }
                            }
                        },
                        enabled = !isVerifying,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = confirmButtonColor)
                    ) {
                        Text(confirmButtonText, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@OptIn(coil.annotation.ExperimentalCoilApi::class)
@Composable
private fun AuraCacheCleanSubScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDarkTheme = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()
    val view = LocalView.current

    var cacheSizeBytes by remember { mutableLongStateOf(0L) }
    var apkSizeBytes by remember { mutableLongStateOf(0L) }
    var apkSizeMB by remember { mutableFloatStateOf(0f) }
    var isApkSelected by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var isCleaning by remember { mutableStateOf(false) }

    // 初始异步扫描本地图片及临时缓存大小，并同步扫描 APK 安装包大小
    LaunchedEffect(Unit) {
        isLoading = true
        withContext(Dispatchers.IO) {
            cacheSizeBytes = calculateAppCacheSizeBytes(context)
            val (bytes, mb) = calculateApkCacheSize(context)
            apkSizeBytes = bytes
            apkSizeMB = mb
            isApkSelected = bytes > 0L // 若发现残留安装包则默认勾选
        }
        isLoading = false
    }

    // 🌟 核心响应式联动：总大小 = 图片缓存大小 + (若 isApkSelected 为 true 则加上安装包大小)
    val totalEffectiveBytes = remember(cacheSizeBytes, apkSizeBytes, isApkSelected) {
        if (isApkSelected) {
            cacheSizeBytes + apkSizeBytes
        } else {
            cacheSizeBytes
        }
    }

    val hasEffectiveCache = totalEffectiveBytes > CACHE_EFFECTIVE_THRESHOLD_BYTES

    val (sizeValue, sizeUnit) = remember(totalEffectiveBytes, isLoading) {
        if (isLoading) {
            "..." to ""
        } else {
            formatCacheSize(totalEffectiveBytes)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // 1. 顶部居中标题栏 (沉浸式下推安全区)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .defaultMinSize(minHeight = 40.dp)
                .padding(top = 10.dp, bottom = 8.dp)
        ) {
            Text(
                text = "存储空间",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 2. 合并主卡片：上半区容量展示 + 通栏分割线 + 下半区更新安装包扫描清理
        val hasApk = apkSizeMB > 0f
        val cardAlpha by animateFloatAsState(
            targetValue = if (hasApk) 1f else 0.5f,
            animationSpec = tween(durationMillis = 250),
            label = "apkCardAlpha"
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .auraSectionCard(isDarkTheme)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 26.dp, horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // 核心数字高亮显示
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = sizeValue,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
                    )
                    if (sizeUnit.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = sizeUnit,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF8E8E95),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (sizeValue == "0") "已完成清理" else "包含图片缓存与临时数据",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = if (sizeValue == "0") Color(0xFF10B981) else Color(0xFF8E8E95)
                )
            }
            }

            AuraCardDivider(isDark = isDarkTheme)

            // 下半区：更新安装包扫描清理行 (极简单行排版 + 动态明暗状态感应)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(cardAlpha)
                    .clickable(enabled = hasApk) { isApkSelected = !isApkSelected }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左侧安装包图标
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDarkTheme) Color(0xFF78350F).copy(alpha = 0.35f) else Color(0xFFFEF3C7)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "APK Icon",
                        tint = if (isDarkTheme) Color(0xFFFBBF24) else Color(0xFFF59E0B),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // 单行文字与体积信息
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "更新安装包",
                        fontSize = 16.sp,
                        fontWeight = FontWeight(450),
                        color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(
                                if (hasApk) {
                                    if (isDarkTheme) Color(0xFF78350F).copy(alpha = 0.4f) else Color(0xFFFEF3C7)
                                } else {
                                    if (isDarkTheme) Color(0xFF28282E).copy(alpha = 0.6f) else Color(0xFFE2E2E7)
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 2.5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.2f MB", apkSizeMB),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (hasApk) {
                                if (isDarkTheme) Color(0xFFFBBF24) else Color(0xFFD97706)
                            } else {
                                Color(0xFF8E8E95)
                            },
                            maxLines = 1
                        )
                    }
                }

                // 右侧复选框 (绑定 isApkSelected)
                Checkbox(
                    checked = isApkSelected && hasApk,
                    onCheckedChange = { checked ->
                        if (hasApk) {
                            isApkSelected = checked
                        }
                    },
                    enabled = hasApk,
                    colors = CheckboxDefaults.colors(
                        checkedColor = if (isDarkTheme) Color(0xFFFBBF24) else Color(0xFFF59E0B),
                        uncheckedColor = Color(0xFF8E8E95),
                        checkmarkColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 4. 一键清理核心大按钮 (置底布局，智能沉睡与唤醒：有缓存高亮可点，无缓存变暗进入已清理状态)
        val isButtonEnabled = !isCleaning && !isLoading && hasEffectiveCache
        Button(
            onClick = {
                if (isCleaning) return@Button
                if (hasEffectiveCache) {
                    isCleaning = true
                    scope.launch {
                        try {
                            withContext(Dispatchers.IO + kotlinx.coroutines.NonCancellable) {
                                try {
                                    // 1. 先清空 Coil 磁盘与内存缓存，再清空标准缓存目录白名单（cacheDir / externalCacheDir / codeCacheDir）
                                    context.imageLoader.diskCache?.clear()
                                    context.imageLoader.memoryCache?.clear()

                                    // 显式跳过 cacheDir/widgets 小组件安全隔离区（避免清理后立即重建导致数字不归零），
                                    // 已移除多余的 refreshAllWidgets 调用，且绝不触及 filesDir 用户照片或贴纸目录
                                    val clearDirectory: (File?, Boolean) -> Unit = { dir, skipWidgetSubdir ->
                                        dir?.listFiles()?.forEach { file ->
                                            if (skipWidgetSubdir && file.isDirectory && file.name == "widgets") {
                                                return@forEach
                                            }
                                            try {
                                                file.deleteRecursively()
                                            } catch (e: Exception) {
                                                e.printStackTrace()
                                            }
                                        }
                                    }
                                    clearDirectory(context.cacheDir, true)
                                    clearDirectory(context.externalCacheDir, false)
                                    clearDirectory(context.codeCacheDir, false)

                                    // 2. 若勾选安装包，则一键粉碎内部及外部下载目录下的所有 .apk 安装包
                                    if (isApkSelected) {
                                        deleteApkFiles(context)
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }

                                val updatedCache = calculateAppCacheSizeBytes(context)
                                val (updatedApkBytes, updatedApkMB) = calculateApkCacheSize(context)

                                withContext(Dispatchers.Main) {
                                    cacheSizeBytes = updatedCache
                                    apkSizeBytes = updatedApkBytes
                                    apkSizeMB = updatedApkMB
                                    if (isApkSelected) {
                                        isApkSelected = false
                                    }
                                }
                            }
                            isCleaning = false
                            AuraHaptics.tap(view)
                            Toast.makeText(context, "缓存清理成功", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            if (e is kotlinx.coroutines.CancellationException) throw e
                            isCleaning = false
                        }
                    }
                }
            },
            enabled = isButtonEnabled,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFF59E0B),
                contentColor = Color.White,
                disabledContainerColor = if (isDarkTheme) Color(0xFF28282E).copy(alpha = 0.6f) else Color(0xFFF59E0B).copy(alpha = 0.45f),
                disabledContentColor = if (isDarkTheme) Color(0xFF8E8E95) else Color.White.copy(alpha = 0.8f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isCleaning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "正在深度清理中...",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Text(
                        text = if (hasEffectiveCache) "一键清理缓存" else "已是整洁状态",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/**
 * 【设置二级页面：分享二维码 - AuraQRCodeSubScreen】
 * 核心功能：
 * 1. 展示高清 1000×1000 原生二维码资源（双模式均保持纯白底色确保 100% 识别率）；
 * 2. 提供底部【保存到相册】按钮：Android 9 及以下自动申请 WRITE_EXTERNAL_STORAGE 权限，Android 10+ 走 MediaStore Scoped Storage 原子写入 Pictures/Aura 目录并及时回收位图内存。
 */

/**
 * 二维码相册持久化引擎：
 * 1. 禁用自动缩放（inScaled = false）保持 1000×1000 原始高清锐度，将内存占用严格控制在 ~3.8MB；
 * 2. Android 9 及以下前置校验 WRITE_EXTERNAL_STORAGE 权限兜底；Android 10+ 走 Scoped Storage 零权限沙箱；
 * 3. 基于 MediaStore IS_PENDING 状态实施原子写入保护，写入过程中对系统相册隐藏，避免其他应用读到损坏的半截文件；
 * 4. 异常回滚机制：若写入中断或异常，立即调用 resolver.delete 清理相册中残留的 0 字节损坏记录；
 * 5. finally 块中显式调用 bitmap.recycle() 回收原生位图内存，防止 Native 堆内存峰值与连续保存引起的 GC 抖动。
 */
/**
 * 生成带新版品牌 Logo 的高清 1000×1000 下载二维码位图（高容错 Version 4-H 动态绘制，码点紧贴中心图标边框）。
 */
private fun createBrandedDownloadQrBitmap(context: Context): Bitmap? {
    val qrSize = 1000
    val bitmap = Bitmap.createBitmap(qrSize, qrSize, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)

    val matrix = encodeQrVersion4H("https://github.com/Jeesemmy/Aura")
    val moduleCount = matrix.size
    val quietZone = qrSize * 0.04f
    val matrixPx = qrSize - quietZone * 2f
    val moduleSize = matrixPx / moduleCount

    val cx = qrSize / 2f
    val cy = qrSize / 2f
    val minDim = qrSize.toFloat()

    // 中心应用图标外框（保持 22% 尺寸与圆角细边框完全不变）
    val badgeSize = minDim * 0.22f
    val badgeHalf = badgeSize / 2f
    val badgeRadius = badgeSize * 0.26f
    val badgeRect = android.graphics.RectF(cx - badgeHalf, cy - badgeHalf, cx + badgeHalf, cy + badgeHalf)

    val qrPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        style = android.graphics.Paint.Style.FILL
        shader = android.graphics.LinearGradient(
            0f, 0f, qrSize.toFloat(), qrSize.toFloat(),
            intArrayOf(
                android.graphics.Color.rgb(87, 184, 91),   // #57B85B
                android.graphics.Color.rgb(24, 169, 121),  // #18A979
                android.graphics.Color.rgb(13, 143, 122)   // #0D8F7A
            ),
            floatArrayOf(0f, 0.52f, 1f),
            android.graphics.Shader.TileMode.CLAMP
        )
    }
    val whitePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = android.graphics.Paint.Style.FILL
    }

    fun isFinderZone(r: Int, c: Int): Boolean =
        (r < 7 && c < 7) || (r < 7 && c >= moduleCount - 7) || (r >= moduleCount - 7 && c < 7)

    // 绘制普通数据与对齐码点，紧贴中心图标外边框（仅跳过完全落入中心图标内的码点）
    val dotRadius = moduleSize * 0.30f
    for (r in 0 until moduleCount) {
        for (c in 0 until moduleCount) {
            if (!matrix[r][c] || isFinderZone(r, c)) continue
            val left = quietZone + c * moduleSize
            val top = quietZone + r * moduleSize
            val right = left + moduleSize
            val bottom = top + moduleSize
            if (left >= badgeRect.left && right <= badgeRect.right &&
                top >= badgeRect.top && bottom <= badgeRect.bottom
            ) {
                continue
            }
            canvas.drawRoundRect(
                android.graphics.RectF(left, top, right, bottom),
                dotRadius, dotRadius, qrPaint
            )
        }
    }

    // 绘制 3 个圆角码眼（定位框）
    fun drawFinder(startRow: Int, startCol: Int) {
        val x = quietZone + startCol * moduleSize
        val y = quietZone + startRow * moduleSize
        val outer = 7f * moduleSize
        canvas.drawRoundRect(
            android.graphics.RectF(x, y, x + outer, y + outer),
            moduleSize * 1.4f, moduleSize * 1.4f, qrPaint
        )
        canvas.drawRoundRect(
            android.graphics.RectF(x + moduleSize, y + moduleSize, x + outer - moduleSize, y + outer - moduleSize),
            moduleSize * 0.9f, moduleSize * 0.9f, whitePaint
        )
        canvas.drawRoundRect(
            android.graphics.RectF(x + 2f * moduleSize, y + 2f * moduleSize, x + outer - 2f * moduleSize, y + outer - 2f * moduleSize),
            moduleSize * 0.6f, moduleSize * 0.6f, qrPaint
        )
    }
    drawFinder(0, 0)
    drawFinder(0, moduleCount - 7)
    drawFinder(moduleCount - 7, 0)

    // 居中叠加绘制原封不动的圆角应用图标
    val clipPath = android.graphics.Path().apply {
        addRoundRect(badgeRect, badgeRadius, badgeRadius, android.graphics.Path.Direction.CW)
    }
    canvas.save()
    canvas.clipPath(clipPath)
    ContextCompat.getDrawable(context, R.drawable.ic_launcher_background)?.let { bgDrawable ->
        bgDrawable.setBounds(
            badgeRect.left.toInt(),
            badgeRect.top.toInt(),
            badgeRect.right.toInt(),
            badgeRect.bottom.toInt()
        )
        bgDrawable.draw(canvas)
    }
    ContextCompat.getDrawable(context, R.drawable.ic_launcher_foreground)?.let { fgDrawable ->
        val fgHalf = badgeHalf * 1.24f
        fgDrawable.setBounds(
            (cx - fgHalf).toInt(),
            (cy - fgHalf).toInt(),
            (cx + fgHalf).toInt(),
            (cy + fgHalf).toInt()
        )
        fgDrawable.draw(canvas)
    }
    canvas.restore()

    val borderStrokePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(72, 24, 169, 121) // #18A979 极淡青绿细描边
        style = android.graphics.Paint.Style.STROKE
        strokeWidth = 1f
    }
    canvas.drawRoundRect(badgeRect, badgeRadius, badgeRadius, borderStrokePaint)

    return bitmap
}

/**
 * 纯 Kotlin 原生 QR Version 4-H（33×33，30% 容错）编码器，无任何第三方依赖。
 */
private fun encodeQrVersion4H(content: String): Array<BooleanArray> {
    val size = 33
    val rawBytes = content.toByteArray(Charsets.UTF_8)
    val utf8Bytes = if (rawBytes.size > 34) rawBytes.copyOf(34) else rawBytes

    val bitBuffer = mutableListOf<Boolean>()
    fun appendBits(value: Int, len: Int) {
        for (i in len - 1 downTo 0) bitBuffer.add(((value ushr i) and 1) == 1)
    }
    appendBits(4, 4) // Byte mode
    appendBits(utf8Bytes.size, 8)
    for (b in utf8Bytes) appendBits(b.toInt() and 0xFF, 8)
    val totalDataBits = 36 * 8
    val termLen = minOf(4, totalDataBits - bitBuffer.size)
    appendBits(0, termLen)
    while (bitBuffer.size % 8 != 0) bitBuffer.add(false)
    val padBytes = intArrayOf(0xEC, 0x11)
    var padIdx = 0
    while (bitBuffer.size < totalDataBits) {
        appendBits(padBytes[padIdx % 2], 8)
        padIdx++
    }

    val dataBytes = ByteArray(36) { i ->
        var v = 0
        for (b in 0 until 8) {
            if (bitBuffer[i * 8 + b]) v = v or (1 shl (7 - b))
        }
        v.toByte()
    }

    // GF(256) Reed-Solomon (4 blocks: 9 data + 16 EC each)
    val gfExp = IntArray(512)
    val gfLog = IntArray(256)
    var gx = 1
    for (i in 0 until 255) {
        gfExp[i] = gx
        gfExp[i + 255] = gx
        gfLog[gx] = i
        gx = gx shl 1
        if (gx >= 256) gx = gx xor 0x11D
    }
    fun gfMul(a: Int, b: Int): Int = if (a == 0 || b == 0) 0 else gfExp[gfLog[a] + gfLog[b]]
    fun rsCompute(data: ByteArray, ecCount: Int): ByteArray {
        var gen = intArrayOf(1)
        for (i in 0 until ecCount) {
            val root = gfExp[i]
            val next = IntArray(gen.size + 1)
            for (j in gen.indices) {
                next[j] = next[j] xor gfMul(gen[j], root)
                next[j + 1] = next[j + 1] xor gen[j]
            }
            gen = next
        }
        val res = IntArray(ecCount)
        for (b in data) {
            val factor = (b.toInt() and 0xFF) xor res[0]
            for (i in 0 until ecCount - 1) {
                res[i] = res[i + 1] xor gfMul(gen[gen.size - 2 - i], factor)
            }
            res[ecCount - 1] = gfMul(gen[0], factor)
        }
        return ByteArray(ecCount) { res[it].toByte() }
    }

    val dataBlocks = Array(4) { b -> dataBytes.copyOfRange(b * 9, (b + 1) * 9) }
    val ecBlocks = Array(4) { b -> rsCompute(dataBlocks[b], 16) }
    val allBits = mutableListOf<Boolean>()
    for (i in 0 until 9) {
        for (b in 0 until 4) {
            val v = dataBlocks[b][i].toInt() and 0xFF
            for (bit in 7 downTo 0) allBits.add(((v ushr bit) and 1) == 1)
        }
    }
    for (i in 0 until 16) {
        for (b in 0 until 4) {
            val v = ecBlocks[b][i].toInt() and 0xFF
            for (bit in 7 downTo 0) allBits.add(((v ushr bit) and 1) == 1)
        }
    }

    val matrix = Array(size) { BooleanArray(size) }
    val isFunc = Array(size) { BooleanArray(size) }

    fun setFunc(r: Int, c: Int, dark: Boolean) {
        matrix[r][c] = dark
        isFunc[r][c] = true
    }

    fun placeFinder(sr: Int, sc: Int) {
        for (dr in -1..7) {
            for (dc in -1..7) {
                val r = sr + dr
                val c = sc + dc
                if (r !in 0 until size || c !in 0 until size) continue
                val dark = dr in 0..6 && dc in 0..6 &&
                    (dr == 0 || dr == 6 || dc == 0 || dc == 6 || (dr in 2..4 && dc in 2..4))
                setFunc(r, c, dark)
            }
        }
    }
    placeFinder(0, 0)
    placeFinder(0, size - 7)
    placeFinder(size - 7, 0)

    // Alignment pattern at (26, 26)
    for (dr in -2..2) {
        for (dc in -2..2) {
            val dark = kotlin.math.max(kotlin.math.abs(dr), kotlin.math.abs(dc)) != 1
            setFunc(26 + dr, 26 + dc, dark)
        }
    }

    // Timing patterns
    for (i in 8 until size - 8) {
        setFunc(6, i, i % 2 == 0)
        setFunc(i, 6, i % 2 == 0)
    }

    // Dark module & reserve format info
    setFunc(size - 8, 8, true)
    for (i in 0..8) {
        if (i != 6) {
            isFunc[8][i] = true
            isFunc[i][8] = true
        }
    }
    for (i in 0 until 8) {
        isFunc[8][size - 1 - i] = true
        if (i < 7) isFunc[size - 1 - i][8] = true
    }

    // Place data bits
    var bitIdx = 0
    var up = true
    var col = size - 1
    while (col > 0) {
        if (col == 6) col--
        val rows = if (up) (size - 1 downTo 0) else (0 until size)
        for (r in rows) {
            for (dc in 0..1) {
                val c = col - dc
                if (!isFunc[r][c]) {
                    matrix[r][c] = if (bitIdx < allBits.size) allBits[bitIdx++] else false
                }
            }
        }
        up = !up
        col -= 2
    }

    // Apply Mask 0 ((r + c) % 2 == 0) and write Level H (0b10) format info
    for (r in 0 until size) {
        for (c in 0 until size) {
            if (!isFunc[r][c] && (r + c) % 2 == 0) {
                matrix[r][c] = !matrix[r][c]
            }
        }
    }
    val formatData = (0b10 shl 3) or 0 // Level H = 10, Mask = 000
    var rem = formatData shl 10
    val poly = 0x537
    for (i in 14 downTo 10) {
        if (((rem ushr i) and 1) != 0) rem = rem xor (poly shl (i - 10))
    }
    val formatBits = ((formatData shl 10) or rem) xor 0x5412
    for (i in 0 until 15) {
        val dark = ((formatBits ushr i) and 1) == 1
        if (i < 6) matrix[i][8] = dark
        else if (i < 8) matrix[i + 1][8] = dark
        else matrix[size - 15 + i][8] = dark

        if (i < 8) matrix[8][size - 1 - i] = dark
        else if (i < 9) matrix[8][15 - i] = dark
        else matrix[8][14 - i] = dark
    }

    return matrix
}

private suspend fun saveQrCodeToGallery(context: Context) {
    withContext(Dispatchers.IO) {
        // 1. Android 9 及以下旧机型前置权限校验兜底 (Android 10+ 走零权限 Scoped Storage 沙箱机制)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "保存失败，请检查存储权限！", Toast.LENGTH_SHORT).show()
                }
                return@withContext
            }
        }

        var insertedUri: Uri? = null
        val resolver = context.contentResolver
        try {
        // 2. 禁用密度自动缩放，锁定原始 1000x1000 像素精准解码保持高清锐度，并叠加新版品牌 Logo
            val bitmap = createBrandedDownloadQrBitmap(context)
            if (bitmap == null) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "无法读取二维码图片", Toast.LENGTH_SHORT).show()
                }
                return@withContext
            }

            try {
                val filename = "Aura_Download_QR_${System.currentTimeMillis()}.png"
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Aura")
                        // IS_PENDING 原子写入保护：写入未完成前对系统相册隐藏
                        put(MediaStore.MediaColumns.IS_PENDING, 1)
                    }
                }

                insertedUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                if (insertedUri != null) {
                    resolver.openOutputStream(insertedUri)?.use { outStream ->
                        if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, outStream)) {
                            throw java.io.IOException("Bitmap compression failed")
                        }
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        contentValues.clear()
                        // 解除 IS_PENDING 挂起状态，正式在相册对外可见
                        contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                        resolver.update(insertedUri, contentValues, null, null)
                    }
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "已保存到相册！", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "保存失败，请检查存储权限！", Toast.LENGTH_SHORT).show()
                    }
                }
            } finally {
                // 3. 显式回收 1000×1000 原生位图内存，防止 Native 堆内存峰值
                if (!bitmap.isRecycled) {
                    bitmap.recycle()
                }
            }
        } catch (e: Exception) {
            Log.e("AuraShare", "Save image failed", e)
            // 4. 异常回滚机制：清除由于未完成写入而在相册残留的 0 字节或损坏幽灵记录
            insertedUri?.let { uri ->
                try {
                    resolver.delete(uri, null, null)
                } catch (rollbackEx: Exception) {
                    Log.e("AuraShare", "Rollback failed", rollbackEx)
                }
            }
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "保存发生异常: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}

/**
 * 🐙 GitHub 钱包层叠卡片数据模型
 */
private data class GitHubWalletCardSpec(
    val id: String,
    val headerLabel: String,
    val accentColor: Color,
    val iconRes: Int = R.drawable.ic_particle_github,
    val iconTint: Color = Color.White
)

/**
 * 🐙 GitHub 专属二级页面：黑白双生 · 独立双卡纵向列阵
 */
@Composable
private fun AuraGitHubSubScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDarkTheme = LocalIsDarkTheme.current
    var isCardArtworkReady by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(250L)
        isCardArtworkReady = true
    }

    val artworkAlpha by animateFloatAsState(
        targetValue = if (isCardArtworkReady) 1f else 0f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "githubCardArtworkAlpha"
    )
    val auraLogoPainter = if (isCardArtworkReady) {
        rememberVectorPainter(image = ImageVector.vectorResource(id = R.drawable.ic_launcher_foreground))
    } else {
        null
    }

    val cards = remember {
        listOf(
            GitHubWalletCardSpec(
                id = "aura_app",
                headerLabel = "Aura",
                accentColor = Color(0xFF63B939),
                iconRes = R.drawable.ic_launcher_foreground,
                iconTint = Color.Unspecified
            ),
            GitHubWalletCardSpec(
                id = "aura",
                headerLabel = "GitHub",
                accentColor = Color(0xFF8B949E)
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(vertical = 6.dp)
    ) {
        // 1. 顶部居中标题栏 (对齐全应用二级页面极简留白)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .defaultMinSize(minHeight = 40.dp)
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 12.dp)
        ) {
            Text(
                text = "GitHub",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 2. 黑白双生 · 独立双卡纵向列阵（小屏或超大字号下自动降级支持纵向滚动防裁切）
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            cards.forEach { card ->
                AuraGitHubHoloCard(
                    spec = card,
                    isArtworkReady = isCardArtworkReady,
                    artworkAlpha = artworkAlpha,
                    auraLogoPainter = if (card.id == "aura_app") auraLogoPainter else null,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 3. 底部双层级操作按钮区 (独立常亮，固定指向 Aura 官方仓库)
        AuraGitHubActionButtons(
            context = context,
            view = view,
            isDarkTheme = isDarkTheme,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)
        )
    }
}

/**
 * 🌟 高质感静态卡面：在 graphicsLayer/drawWithCache 阶段完成双卡材质光影，全程零重组
 */
@Composable
private fun AuraGitHubHoloCard(
    spec: GitHubWalletCardSpec,
    isArtworkReady: Boolean = true,
    artworkAlpha: Float = 1f,
    auraLogoPainter: Painter? = null,
    modifier: Modifier = Modifier
) {
    val isAuraCard = spec.id == "aura"
    val isAuraBrandCard = spec.id == "aura_app"
    val renderGitHubArtwork = isArtworkReady && isAuraCard
    val renderAuraBrandArtwork = isArtworkReady && isAuraBrandCard
    val cardShape = remember { RoundedCornerShape(24.dp) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(236.dp)
            .graphicsLayer {
                shadowElevation = 14.dp.toPx()
                shape = cardShape
                clip = true
                ambientShadowColor = Color.Black.copy(alpha = 0.28f)
                spotShadowColor = spec.accentColor.copy(alpha = 0.22f)
            }
            .drawWithCache {
                val w = size.width
                val h = size.height
                val cornerRadiusPx = 24.dp.toPx()
                val strokeWidthPx = 1.dp.toPx()
                val halfStrokePx = strokeWidthPx / 2f
                val borderStroke = Stroke(width = strokeWidthPx)

                // 1.dp 渐变光泽边框 (GitHub 冷银灰暗夜边界 / Aura 珠光钛白立体微棱边框)
                val cardBorderBrush = Brush.linearGradient(
                    colors = if (isAuraCard) {
                        listOf(
                            Color(0xFFC9D1D9).copy(alpha = 0.42f),
                            Color(0xFF8B949E).copy(alpha = 0.28f),
                            Color(0xFF30363D).copy(alpha = 0.48f),
                            Color(0xFF161B22).copy(alpha = 0.28f)
                        )
                    } else {
                        listOf(
                            Color(0xFFFFFFFF),
                            Color(0xFF94A3B8).copy(alpha = 0.46f),
                            Color(0xFF34D399).copy(alpha = 0.40f),
                            Color(0xFF94A3B8).copy(alpha = 0.50f)
                        )
                    },
                    start = Offset.Zero,
                    end = Offset(
                        if (w > 0f) w else 800f,
                        if (h > 0f) h else 500f
                    )
                )

                // 顶部 1.dp 玻璃亮边高光笔刷
                val topGlassRimBrush = Brush.horizontalGradient(
                    colors = if (isAuraCard) {
                        listOf(
                            Color.Transparent,
                            Color(0xFFF0F6FC).copy(alpha = 0.44f),
                            Color(0xFF8B949E).copy(alpha = 0.34f),
                            Color(0xFFC9D1D9).copy(alpha = 0.38f),
                            Color.Transparent
                        )
                    } else {
                        listOf(
                            Color.Transparent,
                            Color(0xFFFFFFFF).copy(alpha = 0.98f),
                            Color(0xFF94A3B8).copy(alpha = 0.44f),
                            Color(0xFF34D399).copy(alpha = 0.40f),
                            Color.Transparent
                        )
                    }
                )

                // 左上角柔和镜面环境微光笔刷
                val sweepWidth = (w * 0.62f).coerceAtLeast(180f)
                val sweepHeight = (h * 0.90f).coerceAtLeast(180f)
                val sweepHighlightBrush = Brush.linearGradient(
                    colors = if (isAuraCard) {
                        listOf(
                            Color.Transparent,
                            Color(0xFFF0F6FC).copy(alpha = 0.09f),
                            Color(0xFF8B949E).copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    } else {
                        listOf(
                            Color.Transparent,
                            Color(0xFFFFFFFF).copy(alpha = 0.44f),
                            Color(0xFF94A3B8).copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    },
                    start = Offset(-sweepWidth * 0.45f, -sweepHeight * 0.35f),
                    end = Offset(sweepWidth * 0.45f, sweepHeight * 0.35f)
                )

                // 🎨 卡片 1 专属：GitHub Obsidian 纯黑暗夜山湖画作资源（120Hz 零分配预缓存，首帧避峰延迟 1 帧构建）
                val horizonY = h * 0.66f
                val skyBrush = if (renderGitHubArtwork && h > 0f) {
                    Brush.verticalGradient(
                        0.00f to Color(0xFF010409),
                        0.34f to Color(0xFF090C10),
                        0.70f to Color(0xFF0D1117),
                        0.90f to Color(0xFF161B22),
                        1.00f to Color(0xFF21262D),
                        startY = 0f,
                        endY = horizonY
                    )
                } else null

                val auroraGlowBrush = if (renderGitHubArtwork && w > 0f && h > 0f) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF8B949E).copy(alpha = 0.12f),
                            Color(0xFF21262D).copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.58f, h * 0.30f),
                        radius = w * 0.56f
                    )
                } else null

                val warmHorizonGlowBrush = if (renderGitHubArtwork && w > 0f && h > 0f) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFC9D1D9).copy(alpha = 0.15f),
                            Color(0xFF8B949E).copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.72f, horizonY * 0.92f),
                        radius = w * 0.38f
                    )
                } else null

                val starPositions = if (renderGitHubArtwork && w > 0f && h > 0f) {
                    arrayOf(
                        Offset(w * 0.42f, h * 0.14f),
                        Offset(w * 0.54f, h * 0.10f),
                        Offset(w * 0.66f, h * 0.18f),
                        Offset(w * 0.79f, h * 0.12f),
                        Offset(w * 0.90f, h * 0.20f),
                        Offset(w * 0.34f, h * 0.25f),
                        Offset(w * 0.48f, h * 0.27f),
                        Offset(w * 0.61f, h * 0.25f),
                        Offset(w * 0.85f, h * 0.28f),
                        Offset(w * 0.26f, h * 0.34f),
                        Offset(w * 0.93f, h * 0.36f),
                        Offset(w * 0.14f, h * 0.36f)
                    )
                } else emptyArray()
                val starRadii = if (renderGitHubArtwork) {
                    floatArrayOf(
                        1.2f.dp.toPx(), 1.6f.dp.toPx(), 1.1f.dp.toPx(), 1.8f.dp.toPx(),
                        1.2f.dp.toPx(), 1.0f.dp.toPx(), 1.4f.dp.toPx(), 0.9f.dp.toPx(),
                        1.3f.dp.toPx(), 1.0f.dp.toPx(), 1.1f.dp.toPx(), 0.9f.dp.toPx()
                    )
                } else FloatArray(0)
                val starColors = if (renderGitHubArtwork) {
                    arrayOf(
                        Color(0xFFF0F6FC).copy(alpha = 0.80f),
                        Color(0xFFC9D1D9).copy(alpha = 0.86f),
                        Color(0xFF8B949E).copy(alpha = 0.70f),
                        Color(0xFFF0F6FC).copy(alpha = 0.90f),
                        Color(0xFFC9D1D9).copy(alpha = 0.74f),
                        Color(0xFF8B949E).copy(alpha = 0.56f),
                        Color(0xFFF0F6FC).copy(alpha = 0.70f),
                        Color(0xFF8B949E).copy(alpha = 0.50f),
                        Color(0xFFC9D1D9).copy(alpha = 0.68f),
                        Color(0xFF8B949E).copy(alpha = 0.60f),
                        Color(0xFFF0F6FC).copy(alpha = 0.58f),
                        Color(0xFF8B949E).copy(alpha = 0.46f)
                    )
                } else emptyArray()
                val starTrailPath = if (renderGitHubArtwork && starPositions.size >= 5) {
                    Path().apply {
                        moveTo(starPositions[0].x, starPositions[0].y)
                        lineTo(starPositions[1].x, starPositions[1].y)
                        lineTo(starPositions[2].x, starPositions[2].y)
                        lineTo(starPositions[3].x, starPositions[3].y)
                        lineTo(starPositions[4].x, starPositions[4].y)
                    }
                } else null
                val starTrailStroke = if (renderGitHubArtwork) {
                    Stroke(width = 0.6.dp.toPx(), cap = StrokeCap.Round)
                } else null
                val starTrailColor = Color(0xFF8B949E).copy(alpha = 0.22f)

                val farMountainPath = if (renderGitHubArtwork && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(0f, horizonY)
                        lineTo(0f, h * 0.50f)
                        lineTo(w * 0.14f, h * 0.44f)
                        lineTo(w * 0.28f, h * 0.48f)
                        lineTo(w * 0.40f, h * 0.39f)
                        lineTo(w * 0.53f, h * 0.46f)
                        lineTo(w * 0.66f, h * 0.36f)
                        lineTo(w * 0.79f, h * 0.34f)
                        lineTo(w * 0.92f, h * 0.43f)
                        lineTo(w, h * 0.40f)
                        lineTo(w, horizonY)
                        close()
                    }
                } else null
                val farMountainBrush = if (renderGitHubArtwork && h > 0f) {
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF161B22), Color(0xFF090C10)),
                        startY = h * 0.34f,
                        endY = horizonY
                    )
                } else null
                val farRimPath = if (renderGitHubArtwork && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(0f, h * 0.50f)
                        lineTo(w * 0.14f, h * 0.44f)
                        lineTo(w * 0.28f, h * 0.48f)
                        lineTo(w * 0.40f, h * 0.39f)
                        lineTo(w * 0.53f, h * 0.46f)
                        lineTo(w * 0.66f, h * 0.36f)
                        lineTo(w * 0.79f, h * 0.34f)
                        lineTo(w * 0.92f, h * 0.43f)
                        lineTo(w, h * 0.40f)
                    }
                } else null
                val farRimStroke = if (renderGitHubArtwork) {
                    Stroke(width = 0.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                } else null
                val farRimColor = Color(0xFF484F58).copy(alpha = 0.42f)

                val mainMountainPath = if (renderGitHubArtwork && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(0f, horizonY)
                        lineTo(0f, h * 0.56f)
                        lineTo(w * 0.12f, h * 0.52f)
                        lineTo(w * 0.24f, h * 0.47f)
                        lineTo(w * 0.37f, h * 0.54f)
                        lineTo(w * 0.49f, h * 0.49f)
                        lineTo(w * 0.68f, h * 0.27f)
                        lineTo(w * 0.83f, h * 0.44f)
                        lineTo(w * 0.93f, h * 0.49f)
                        lineTo(w, h * 0.47f)
                        lineTo(w, horizonY)
                        close()
                    }
                } else null
                val mainMountainBrush = if (renderGitHubArtwork && h > 0f) {
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF161B22), Color(0xFF0D1117)),
                        startY = h * 0.27f,
                        endY = horizonY
                    )
                } else null
                val mainRimPath = if (renderGitHubArtwork && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(w * 0.49f, h * 0.49f)
                        lineTo(w * 0.68f, h * 0.27f)
                        lineTo(w * 0.83f, h * 0.44f)
                        lineTo(w * 0.93f, h * 0.49f)
                        lineTo(w, h * 0.47f)
                    }
                } else null
                val mainRimBrush = if (renderGitHubArtwork && w > 0f) {
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF8B949E).copy(alpha = 0.54f),
                            Color(0xFFC9D1D9).copy(alpha = 0.42f),
                            Color(0xFF484F58).copy(alpha = 0.30f)
                        ),
                        startX = w * 0.48f,
                        endX = w
                    )
                } else null
                val mainRimStroke = if (renderGitHubArtwork) {
                    Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                } else null

                val nearShorePath = if (renderGitHubArtwork && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(0f, horizonY)
                        lineTo(0f, h * 0.61f)
                        lineTo(w * 0.16f, h * 0.59f)
                        lineTo(w * 0.34f, h * 0.635f)
                        lineTo(w * 0.56f, h * 0.645f)
                        lineTo(w * 0.78f, h * 0.605f)
                        lineTo(w, h * 0.625f)
                        lineTo(w, horizonY)
                        close()
                    }
                } else null
                val nearShoreColor = Color(0xFF090C10)

                val lakeBrush = if (renderGitHubArtwork && h > 0f) {
                    Brush.verticalGradient(
                        0.00f to Color(0xFF0D1117),
                        0.42f to Color(0xFF090C10),
                        1.00f to Color(0xFF010409),
                        startY = horizonY,
                        endY = h
                    )
                } else null

                val lakeAuroraBrush = if (renderGitHubArtwork && w > 0f && h > 0f) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF8B949E).copy(alpha = 0.13f),
                            Color(0xFF21262D).copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.68f, horizonY + (h - horizonY) * 0.20f),
                        radius = w * 0.42f
                    )
                } else null

                val reflectionPath = if (renderGitHubArtwork && w > 0f && h > 0f) {
                    Path().apply {
                        val lakeH = h - horizonY
                        moveTo(0f, horizonY)
                        lineTo(w * 0.24f, horizonY + lakeH * 0.36f)
                        lineTo(w * 0.37f, horizonY + lakeH * 0.24f)
                        lineTo(w * 0.49f, horizonY + lakeH * 0.34f)
                        lineTo(w * 0.68f, horizonY + lakeH * 0.74f)
                        lineTo(w * 0.83f, horizonY + lakeH * 0.42f)
                        lineTo(w, horizonY + lakeH * 0.32f)
                        lineTo(w, horizonY)
                        close()
                    }
                } else null
                val reflectionBrush = if (renderGitHubArtwork && h > 0f) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF161B22).copy(alpha = 0.62f),
                            Color(0xFF090C10).copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        startY = horizonY,
                        endY = horizonY + (h - horizonY) * 0.82f
                    )
                } else null

                val horizonMistBrush = if (renderGitHubArtwork && w > 0f) {
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF8B949E).copy(alpha = 0.30f),
                            Color(0xFFC9D1D9).copy(alpha = 0.22f),
                            Color(0xFF484F58).copy(alpha = 0.20f),
                            Color.Transparent
                        ),
                        startX = 0f,
                        endX = w
                    )
                } else null
                val horizonStrokePx = 1.dp.toPx()

                val lakeH = (h - horizonY).coerceAtLeast(1f)
                val rippleStartX = if (renderGitHubArtwork) floatArrayOf(w * 0.46f, w * 0.52f, w * 0.57f, w * 0.60f) else FloatArray(0)
                val rippleEndX = if (renderGitHubArtwork) floatArrayOf(w * 0.88f, w * 0.83f, w * 0.79f, w * 0.74f) else FloatArray(0)
                val rippleY = if (renderGitHubArtwork) {
                    floatArrayOf(
                        horizonY + lakeH * 0.16f,
                        horizonY + lakeH * 0.34f,
                        horizonY + lakeH * 0.54f,
                        horizonY + lakeH * 0.75f
                    )
                } else FloatArray(0)
                val rippleColors = if (renderGitHubArtwork) {
                    arrayOf(
                        Color(0xFFC9D1D9).copy(alpha = 0.26f),
                        Color(0xFFC9D1D9).copy(alpha = 0.19f),
                        Color(0xFFC9D1D9).copy(alpha = 0.14f),
                        Color(0xFF8B949E).copy(alpha = 0.12f)
                    )
                } else emptyArray()
                val rippleStrokePx = 0.9.dp.toPx()

                fun createFourPointStarPath(cx: Float, cy: Float, radius: Float): Path {
                    val waist = radius * 0.18f
                    return Path().apply {
                        moveTo(cx, cy - radius)
                        cubicTo(cx, cy - waist, cx + waist, cy, cx + radius, cy)
                        cubicTo(cx + waist, cy, cx, cy + waist, cx, cy + radius)
                        cubicTo(cx, cy + waist, cx - waist, cy, cx - radius, cy)
                        cubicTo(cx - waist, cy, cx, cy - waist, cx, cy - radius)
                        close()
                    }
                }

                // 🤍 卡片 4 专属：Aura 拉丝钛白金属、全息液态玻璃绸带与精密激光蚀刻（120Hz 零分配预缓存，首帧避峰延迟 1 帧构建）
                val auraBaseBrush = if (renderAuraBrandArtwork && w > 0f && h > 0f) {
                    Brush.linearGradient(
                        0.00f to Color(0xFFFFFFFF),
                        0.48f to Color(0xFFF1F5F9),
                        1.00f to Color(0xFFE2E8F0),
                        start = Offset.Zero,
                        end = Offset(w * 0.25f, h)
                    )
                } else null

                val auraMintMistCornerBrush = if (renderAuraBrandArtwork && w > 0f && h > 0f) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFD1FAE5).copy(alpha = 0.72f),
                            Color(0xFFD1FAE5).copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.92f, h * 0.92f),
                        radius = w * 0.68f
                    )
                } else null

                val auraPearlTopHighlightBrush = if (renderAuraBrandArtwork && w > 0f && h > 0f) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFFFFF).copy(alpha = 0.86f),
                            Color(0xFFFFFFFF).copy(alpha = 0.30f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.28f, h * 0.16f),
                        radius = w * 0.50f
                    )
                } else null

                val auraMintSheenBrush = if (renderAuraBrandArtwork && w > 0f && h > 0f) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF10B981).copy(alpha = 0.055f),
                            Color(0xFFA7F3D0).copy(alpha = 0.045f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.76f, h * 0.56f),
                        radius = w * 0.50f
                    )
                } else null

                // a) 2 层大曲率斜向全息棱镜折光绸带（避开左上角头栏区域）
                val auraRibbon1FillPath = if (renderAuraBrandArtwork && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(w * 0.34f, -h * 0.04f)
                        cubicTo(w * 0.54f, h * 0.28f, w * 0.76f, h * 0.50f, w * 1.04f, h * 0.68f)
                        lineTo(w * 1.04f, h * 0.98f)
                        cubicTo(w * 0.68f, h * 0.74f, w * 0.44f, h * 0.44f, w * 0.20f, -h * 0.04f)
                        close()
                    }
                } else null

                val auraRibbon1EdgePath = if (renderAuraBrandArtwork && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(w * 0.34f, -h * 0.04f)
                        cubicTo(w * 0.54f, h * 0.28f, w * 0.76f, h * 0.50f, w * 1.04f, h * 0.68f)
                    }
                } else null

                val auraRibbon1Brush = if (renderAuraBrandArtwork && w > 0f && h > 0f) {
                    Brush.linearGradient(
                        0.00f to Color.Transparent,
                        0.28f to Color(0xFF10B981).copy(alpha = 0.12f),
                        0.58f to Color(0xFF38BDF8).copy(alpha = 0.10f),
                        0.84f to Color(0xFFF59E0B).copy(alpha = 0.07f),
                        1.00f to Color.Transparent,
                        start = Offset(w * 0.28f, 0f),
                        end = Offset(w, h * 0.92f)
                    )
                } else null

                val auraRibbon2FillPath = if (renderAuraBrandArtwork && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(w * 0.54f, -h * 0.04f)
                        cubicTo(w * 0.68f, h * 0.42f, w * 0.84f, h * 0.76f, w * 1.04f, h * 1.02f)
                        lineTo(w * 0.80f, h * 1.04f)
                        cubicTo(w * 0.58f, h * 0.66f, w * 0.42f, h * 0.28f, w * 0.36f, -h * 0.04f)
                        close()
                    }
                } else null

                val auraRibbon2EdgePath = if (renderAuraBrandArtwork && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(w * 0.54f, -h * 0.04f)
                        cubicTo(w * 0.68f, h * 0.42f, w * 0.84f, h * 0.76f, w * 1.04f, h * 1.02f)
                    }
                } else null

                val auraRibbon2Brush = if (renderAuraBrandArtwork && w > 0f && h > 0f) {
                    Brush.linearGradient(
                        0.00f to Color.Transparent,
                        0.26f to Color(0xFF38BDF8).copy(alpha = 0.10f),
                        0.58f to Color(0xFF10B981).copy(alpha = 0.12f),
                        0.86f to Color(0xFFF59E0B).copy(alpha = 0.07f),
                        1.00f to Color.Transparent,
                        start = Offset(w * 0.42f, 0f),
                        end = Offset(w * 0.98f, h)
                    )
                } else null

                val auraRibbonEdgeBrush = if (renderAuraBrandArtwork && w > 0f) {
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.65f),
                            Color.White.copy(alpha = 0.65f),
                            Color.Transparent
                        ),
                        startX = w * 0.32f,
                        endX = w * 1.04f
                    )
                } else null
                val auraRibbonEdgeStroke = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)

                // b) 精密激光蚀刻弧线与折射四芒星芒
                val auraEtchPaths = if (renderAuraBrandArtwork && w > 0f && h > 0f) {
                    arrayOf(
                        Path().apply {
                            moveTo(w * 0.38f, h * 0.94f)
                            cubicTo(w * 0.58f, h * 0.64f, w * 0.76f, h * 0.40f, w * 0.98f, h * 0.20f)
                        },
                        Path().apply {
                            addArc(
                                oval = androidx.compose.ui.geometry.Rect(
                                    center = Offset(w * 0.78f, h * 0.68f),
                                    radius = w * 0.30f
                                ),
                                startAngleDegrees = -142f,
                                sweepAngleDegrees = 154f
                            )
                        },
                        Path().apply {
                            moveTo(w * 0.48f, h * 0.12f)
                            cubicTo(w * 0.66f, h * 0.30f, w * 0.82f, h * 0.52f, w * 0.96f, h * 0.78f)
                        }
                    )
                } else emptyArray()

                val auraEtchBrushes = if (renderAuraBrandArtwork && w > 0f) {
                    arrayOf(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF64748B).copy(alpha = 0.16f),
                                Color(0xFF10B981).copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            startX = w * 0.38f,
                            endX = w * 0.98f
                        ),
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF10B981).copy(alpha = 0.16f),
                                Color(0xFF64748B).copy(alpha = 0.14f)
                            ),
                            startX = w * 0.48f,
                            endX = w
                        ),
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF64748B).copy(alpha = 0.15f),
                                Color(0xFF38BDF8).copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            startX = w * 0.48f,
                            endX = w * 0.96f
                        )
                    )
                } else emptyArray()
                val auraEtchStroke = Stroke(width = 0.8.dp.toPx(), cap = StrokeCap.Round)

                val auraGlintCenters = if (renderAuraBrandArtwork && w > 0f && h > 0f) {
                    arrayOf(
                        Offset(w * 0.72f, h * 0.46f),
                        Offset(w * 0.61f, h * 0.62f),
                        Offset(w * 0.86f, h * 0.31f)
                    )
                } else emptyArray()

                val auraGlintPaths = if (renderAuraBrandArtwork && w > 0f && h > 0f) {
                    arrayOf(
                        createFourPointStarPath(auraGlintCenters[0].x, auraGlintCenters[0].y, 7.5.dp.toPx()),
                        createFourPointStarPath(auraGlintCenters[1].x, auraGlintCenters[1].y, 5.2.dp.toPx()),
                        createFourPointStarPath(auraGlintCenters[2].x, auraGlintCenters[2].y, 4.6.dp.toPx())
                    )
                } else emptyArray()

                val auraGlintOuterHaloRadii = if (renderAuraBrandArtwork) {
                    floatArrayOf(9.5.dp.toPx(), 6.8.dp.toPx(), 6.0.dp.toPx())
                } else FloatArray(0)
                val auraGlintInnerHaloRadii = if (renderAuraBrandArtwork) {
                    floatArrayOf(5.2.dp.toPx(), 3.8.dp.toPx(), 3.4.dp.toPx())
                } else FloatArray(0)
                val auraGlintOuterHaloColor = Color(0xFF10B981).copy(alpha = 0.11f)
                val auraGlintInnerHaloColor = Color(0xFF6EE7B7).copy(alpha = 0.24f)
                val auraGlintCoreColor = Color.White.copy(alpha = 0.95f)

                onDrawWithContent {
                    drawRect(color = if (isAuraCard) Color(0xFF0D1117) else Color(0xFFF1F5F9))
                    if (isArtworkReady && isAuraCard && skyBrush != null && lakeBrush != null) {
                        val artAlpha = artworkAlpha.coerceIn(0f, 1f)
                        // a) 顶部夜空与极光/星辉
                        drawRect(brush = skyBrush, topLeft = Offset.Zero, size = Size(w, horizonY), alpha = artAlpha)
                        auroraGlowBrush?.let {
                            drawRect(brush = it, topLeft = Offset.Zero, size = Size(w, horizonY), alpha = artAlpha)
                        }
                        warmHorizonGlowBrush?.let {
                            drawRect(brush = it, topLeft = Offset.Zero, size = Size(w, horizonY), alpha = artAlpha)
                        }
                        if (starTrailPath != null && starTrailStroke != null) {
                            drawPath(path = starTrailPath, color = starTrailColor, alpha = artAlpha, style = starTrailStroke)
                        }
                        for (i in starPositions.indices) {
                            drawCircle(
                                color = starColors[i],
                                radius = starRadii[i],
                                center = starPositions[i],
                                alpha = artAlpha
                            )
                        }

                        // b) 中景层叠山峰剪影与受光山脊线
                        if (farMountainPath != null && farMountainBrush != null) {
                            drawPath(path = farMountainPath, brush = farMountainBrush, alpha = artAlpha)
                        }
                        if (farRimPath != null && farRimStroke != null) {
                            drawPath(path = farRimPath, color = farRimColor, alpha = artAlpha, style = farRimStroke)
                        }
                        if (mainMountainPath != null && mainMountainBrush != null) {
                            drawPath(path = mainMountainPath, brush = mainMountainBrush, alpha = artAlpha)
                        }
                        if (mainRimPath != null && mainRimBrush != null && mainRimStroke != null) {
                            drawPath(path = mainRimPath, brush = mainRimBrush, alpha = artAlpha, style = mainRimStroke)
                        }
                        nearShorePath?.let {
                            drawPath(path = it, color = nearShoreColor, alpha = artAlpha)
                        }

                        // c) 底部静谧倒影湖面与水波高光
                        drawRect(
                            brush = lakeBrush,
                            topLeft = Offset(0f, horizonY),
                            size = Size(w, (h - horizonY).coerceAtLeast(0f)),
                            alpha = artAlpha
                        )
                        lakeAuroraBrush?.let {
                            drawRect(
                                brush = it,
                                topLeft = Offset(0f, horizonY),
                                size = Size(w, (h - horizonY).coerceAtLeast(0f)),
                                alpha = artAlpha
                            )
                        }
                        if (reflectionPath != null && reflectionBrush != null) {
                            drawPath(path = reflectionPath, brush = reflectionBrush, alpha = artAlpha)
                        }
                        horizonMistBrush?.let {
                            drawLine(
                                brush = it,
                                start = Offset(0f, horizonY),
                                end = Offset(w, horizonY),
                                strokeWidth = horizonStrokePx,
                                alpha = artAlpha
                            )
                        }
                        for (i in rippleY.indices) {
                            drawLine(
                                color = rippleColors[i],
                                start = Offset(rippleStartX[i], rippleY[i]),
                                end = Offset(rippleEndX[i], rippleY[i]),
                                strokeWidth = rippleStrokePx,
                                cap = StrokeCap.Round,
                                alpha = artAlpha
                            )
                        }
                    } else if (isArtworkReady && isAuraBrandCard && auraBaseBrush != null) {
                        val artAlpha = artworkAlpha.coerceIn(0f, 1f)
                        // a) 拉丝钛白金属基底与薄荷雾青角晕
                        drawRect(brush = auraBaseBrush, alpha = artAlpha)
                        auraMintMistCornerBrush?.let { drawRect(brush = it, alpha = artAlpha) }
                        auraPearlTopHighlightBrush?.let { drawRect(brush = it, alpha = artAlpha) }
                        auraMintSheenBrush?.let { drawRect(brush = it, alpha = artAlpha) }
                        // b) 全息棱镜折光绸带及纯白高光亮边
                        if (auraRibbon1FillPath != null && auraRibbon1Brush != null) {
                            drawPath(path = auraRibbon1FillPath, brush = auraRibbon1Brush, alpha = artAlpha)
                        }
                        if (auraRibbon2FillPath != null && auraRibbon2Brush != null) {
                            drawPath(path = auraRibbon2FillPath, brush = auraRibbon2Brush, alpha = artAlpha)
                        }
                        if (auraRibbon1EdgePath != null && auraRibbonEdgeBrush != null) {
                            drawPath(
                                path = auraRibbon1EdgePath,
                                brush = auraRibbonEdgeBrush,
                                alpha = artAlpha,
                                style = auraRibbonEdgeStroke
                            )
                        }
                        if (auraRibbon2EdgePath != null && auraRibbonEdgeBrush != null) {
                            drawPath(
                                path = auraRibbon2EdgePath,
                                brush = auraRibbonEdgeBrush,
                                alpha = artAlpha,
                                style = auraRibbonEdgeStroke
                            )
                        }
                        // c) 精密激光蚀刻弧线与折射四芒星芒
                        for (i in auraEtchPaths.indices) {
                            drawPath(
                                path = auraEtchPaths[i],
                                brush = auraEtchBrushes[i],
                                alpha = artAlpha,
                                style = auraEtchStroke
                            )
                        }
                        for (i in auraGlintPaths.indices) {
                            drawCircle(
                                color = auraGlintOuterHaloColor,
                                radius = auraGlintOuterHaloRadii[i],
                                center = auraGlintCenters[i],
                                alpha = artAlpha
                            )
                            drawCircle(
                                color = auraGlintInnerHaloColor,
                                radius = auraGlintInnerHaloRadii[i],
                                center = auraGlintCenters[i],
                                alpha = artAlpha
                            )
                            drawPath(path = auraGlintPaths[i], color = auraGlintCoreColor, alpha = artAlpha)
                        }
                    }

                    drawContent()

                    // 左上角静态镜面微光层
                    if (w > 0f && h > 0f) {
                        val sheenX = w * 0.14f
                        val sheenY = h * 0.16f
                        withTransform({
                            translate(left = sheenX, top = sheenY)
                        }) {
                            drawRect(
                                brush = sweepHighlightBrush,
                                topLeft = Offset(-sheenX, -sheenY),
                                size = Size(w, h),
                                alpha = 0.45f
                            )
                        }
                    }

                    // d) 1.dp 渐变光泽边框 + 顶部玻璃亮边
                    drawRoundRect(
                        brush = cardBorderBrush,
                        topLeft = Offset(halfStrokePx, halfStrokePx),
                        size = Size(
                            (w - strokeWidthPx).coerceAtLeast(0f),
                            (h - strokeWidthPx).coerceAtLeast(0f)
                        ),
                        cornerRadius = CornerRadius(
                            (cornerRadiusPx - halfStrokePx).coerceAtLeast(0f),
                            (cornerRadiusPx - halfStrokePx).coerceAtLeast(0f)
                        ),
                        style = borderStroke
                    )
                    drawLine(
                        brush = topGlassRimBrush,
                        start = Offset(cornerRadiusPx * 0.55f, halfStrokePx),
                        end = Offset((w - cornerRadiusPx * 0.55f).coerceAtLeast(cornerRadiusPx), halfStrokePx),
                        strokeWidth = strokeWidthPx
                    )
                }
            }
    ) {
        // ② 右下角低透明度暗纹/激光压印水印 (跨过 250ms 转场后随 180ms 柔光渐显，复用共享缓存矢量)
        if (isArtworkReady && isAuraCard) {
            Icon(
                painter = painterResource(id = R.drawable.ic_particle_github),
                contentDescription = null,
                tint = Color(0xFFF0F6FC).copy(alpha = 0.13f),
                modifier = Modifier
                    .size(148.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 24.dp, y = 24.dp)
                    .graphicsLayer {
                        rotationZ = -12f
                        alpha = artworkAlpha
                    }
            )
        } else if (isArtworkReady && isAuraBrandCard && auraLogoPainter != null) {
            Icon(
                painter = auraLogoPainter,
                contentDescription = null,
                tint = Color(0xFF10B981).copy(alpha = 0.11f),
                modifier = Modifier
                    .size(144.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 24.dp, y = 24.dp)
                    .graphicsLayer {
                        rotationZ = -12f
                        alpha = artworkAlpha
                    }
            )
        }

        // ③ 前景内容排版（顶栏在 54.dp 收起卡头内保持垂直居中与安全露边余量）
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 20.dp)
        ) {
            // 顶栏：卡面标识（Aura 徽标在装饰层就绪后复用共享缓存矢量随 180ms 柔光渐显，保留 30.dp 占位零抖动）
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isAuraBrandCard) {
                    if (auraLogoPainter != null) {
                        Icon(
                            painter = auraLogoPainter,
                            contentDescription = spec.headerLabel,
                            tint = spec.iconTint,
                            modifier = Modifier
                                .size(30.dp)
                                .graphicsLayer { alpha = artworkAlpha }
                        )
                    } else {
                        Spacer(modifier = Modifier.size(30.dp))
                    }
                } else {
                    Icon(
                        painter = painterResource(id = spec.iconRes),
                        contentDescription = spec.headerLabel,
                        tint = spec.iconTint,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(modifier = Modifier.width(11.dp))
                Text(
                    text = spec.headerLabel,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    color = if (isAuraBrandCard) Color(0xFF0F172A) else Color.White,
                    style = if (isAuraBrandCard) {
                        TextStyle(fontFamily = GoogleSansFontFamily)
                    } else {
                        TextStyle(
                            fontFamily = GoogleSansFontFamily,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.45f),
                                offset = Offset(0f, 1.5f),
                                blurRadius = 4f
                            )
                        )
                    }
                )
            }
        }
    }
}

/**
 * 🌟 模块 2：底部双层级操作按钮区 (复制仓库链接 + 在 GitHub 中探索)
 */
@Composable
private fun AuraGitHubActionButtons(
    context: Context,
    view: View,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val repoUrl = "https://github.com/Jeesemmy/Aura"
    var isLinkCopied by remember { mutableStateOf(false) }
    var copyResetJob by remember { mutableStateOf<Job?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. 上方次级按钮：复制仓库链接 (50.dp 高卡片式描边按钮，具备异常兜底与连点防抖重置)
        Button(
            onClick = {
                AuraHaptics.tap(view)
                try {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    if (clipboard != null) {
                        val clip = ClipData.newPlainText("GitHub Repository URL", repoUrl)
                        clipboard.setPrimaryClip(clip)
                        isLinkCopied = true
                        copyResetJob?.cancel()
                        copyResetJob = scope.launch {
                            delay(1800)
                            isLinkCopied = false
                        }
                    } else {
                        Toast.makeText(context, "复制失败: 剪贴板不可用", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "复制失败: ${e.localizedMessage ?: "系统限制"}", Toast.LENGTH_SHORT).show()
                }
            },
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(0.8.dp, auraCardBorderColor(isDarkTheme)),
            colors = ButtonDefaults.buttonColors(
                containerColor = auraCardBackgroundColor(isDarkTheme),
                contentColor = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isLinkCopied) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "已复制",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "已复制",
                        fontSize = 16.sp,
                        fontWeight = FontWeight(450),
                        color = Color(0xFF10B981)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "复制链接",
                        tint = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "复制仓库链接",
                        fontSize = 16.sp,
                        fontWeight = FontWeight(450),
                        color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
                    )
                }
            }
        }

        // 2. 下方主操作按钮：在 GitHub 中探索 (52.dp 高 Aura 品牌翠绿实心圆角按钮)
        Button(
            onClick = {
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(repoUrl))
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(context, "无法打开浏览器: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            },
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF10B981),
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_particle_github),
                    contentDescription = "GitHub",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "在 GitHub 中探索",
                    fontSize = 16.sp,
                    fontWeight = FontWeight(450),
                    color = Color.White
                )
            }
        }
    }
}

/**
 * 【设置二级页面：分享二维码 - AuraQrCodeSubScreen】
 * 核心功能：
 * 1. 展示高清 1000×1000 原生 GitHub 仓库二维码资源（双模式均保持纯白底色与 14.dp 静默区确保 100% 识别率）；
 * 2. 提供底部【保存到系统相册】按钮，基于 MediaStore 原子写入 Pictures/Aura 目录并自动释放位图内存。
 */
@Composable
private fun AuraQRCodeSubScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDarkTheme = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }
    val qrImageBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            createBrandedDownloadQrBitmap(context)?.asImageBitmap()
        }
    }

    val writeStoragePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (!isSaving) {
                isSaving = true
                scope.launch {
                    try {
                        saveQrCodeToGallery(context)
                    } finally {
                        isSaving = false
                    }
                }
            }
        } else {
            Toast.makeText(context, "保存失败，请检查存储权限！", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // 1. 顶部居中标题栏 (沉浸式下推安全区)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .defaultMinSize(minHeight = 40.dp)
                .padding(top = 10.dp, bottom = 8.dp)
        ) {
            Text(
                text = "分享二维码",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 2. 中央二维码预览：移除外层卡片容器与宽白边，保留必要扫码留白区直接干净居中呈现
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                qrImageBitmap?.let { brandedBitmap ->
                    Image(
                        bitmap = brandedBitmap,
                        contentDescription = "Aura Download QR Code",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. 独立核心操作主按钮：与上方卡片等宽，Aura 品牌翠绿，居中排布下载图标与文本
        Button(
            onClick = {
                if (isSaving) return@Button
                AuraHaptics.tap(view)
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                    ContextCompat.checkSelfPermission(
                        context,
                        android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    writeStoragePermissionLauncher.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    return@Button
                }
                isSaving = true
                scope.launch {
                    try {
                        saveQrCodeToGallery(context)
                    } finally {
                        isSaving = false
                    }
                }
            },
            enabled = !isSaving,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF10B981),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF10B981).copy(alpha = 0.65f),
                disabledContentColor = Color.White.copy(alpha = 0.8f)
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_download),
                    contentDescription = "Save to Gallery",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "保存到相册",
                    fontSize = 16.sp,
                    fontWeight = FontWeight(450),
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// =========================================================================================
// 🚀 [二级全屏面板：云端版本检测与更新日志 - AuraUpdateSubScreen]
// 【核心职责】：
// - 这是 Aura v23.0 的版本在线检测与官方发行日志展示子页面；
// - 对接 GitHub API（repos/Jeesemmy/Aura/releases/latest）获取官方最新 Release，并比较本地 versionName；
// - 通过 UpdateManager.downloadApk 协程流式下载 APK 至应用专属目录，并通过 FileProvider 拉起安装（支持浏览器跳转兜底）。
// =========================================================================================

@Composable
private fun AuraUpdateSubScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDarkTheme = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()

    val currentVersion = remember {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    context.packageName,
                    android.content.pm.PackageManager.PackageInfoFlags.of(0)
                ).versionName ?: UpdateManager.AURA_CURRENT_VERSION
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: UpdateManager.AURA_CURRENT_VERSION
            }
        } catch (e: Exception) {
            UpdateManager.AURA_CURRENT_VERSION
        }
    }

    var isChecking by remember { mutableStateOf(false) }
    var releaseInfo by remember { mutableStateOf(UpdateManager.latestReleaseInfo.value) }
    val currentRelease = releaseInfo
    var checkError by remember { mutableStateOf<String?>(null) }
    var lastCheckedTime by remember { mutableStateOf<String?>(null) }

    // 🌟 [阶段二：OTA 真实网络流与系统安装] 应用内 OTA 下载状态
    var showDownloadDialog by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var isDownloaded by remember { mutableStateOf(false) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }
    var downloadError by remember { mutableStateOf<String?>(null) }

    // 应用专属下载目录目标文件 (context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)/update.apk)
    val apkFile = remember {
        val downloadDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(context.filesDir, "Download")
        File(downloadDir, "update.apk")
    }

    // 🚀 启动真实网络流式下载并收集进度 Flow (增加并发防抖)
    val startRealDownload: () -> Unit = {
        if (downloadJob?.isActive != true) {
            val downloadUrl = releaseInfo?.downloadUrl?.trim()?.takeIf { it.isNotEmpty() }
            if (downloadUrl == null) {
                Toast.makeText(context, "未获取到有效安装包下载地址，请先检查更新或前往 GitHub 下载", Toast.LENGTH_SHORT).show()
            } else {
                downloadJob?.cancel()
                downloadProgress = 0f
                isDownloaded = false
                downloadError = null
                showDownloadDialog = true

                downloadJob = scope.launch {
                    try {
                        UpdateManager.downloadApk(downloadUrl, apkFile)
                            .collect { progress ->
                                downloadProgress = progress
                                if (progress >= 1.0f) {
                                    isDownloaded = true
                                }
                            }
                    } catch (e: CancellationException) {
                        // 用户点击取消或关闭，清理未完成的残缺临时文件
                        try {
                            if (apkFile.exists() && !isDownloaded) {
                                apkFile.delete()
                            }
                        } catch (_: Exception) {}
                    } catch (e: Exception) {
                        Log.e("AuraUpdate", "Download APK failed", e)
                        downloadError = e.localizedMessage ?: "下载失败，请检查网络"
                        Toast.makeText(context, "下载出错: $downloadError", Toast.LENGTH_SHORT).show()
                        try {
                            if (apkFile.exists() && !isDownloaded) {
                                apkFile.delete()
                            }
                        } catch (_: Exception) {}
                    }
                }
            }
        }
    }

    // 安全网络检查逻辑：生命周期与 try-catch 严格把控，绝无崩溃与泄漏
    val performCheck: () -> Unit = {
        if (!isChecking) {
            isChecking = true
            checkError = null

            scope.launch {
                try {
                    val result = UpdateManager.checkUpdate(currentVersion = currentVersion)
                    result.onSuccess { release ->
                        AuraHaptics.tap(view)
                        releaseInfo = release
                        checkError = null
                        lastCheckedTime = java.text.SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(java.util.Date())
                        if (release.hasNewVersion) {
                            Toast.makeText(context, "发现新版本！", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "当前已是最新版本 (v$currentVersion)", Toast.LENGTH_SHORT).show()
                        }
                    }.onFailure { err ->
                        checkError = err.localizedMessage ?: "检查更新失败，请稍后重试"
                        Toast.makeText(context, "检查更新失败: $checkError", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: CancellationException) {
                    // 页面退回或销毁时正常取消协程，杜绝泄漏
                    throw e
                } catch (e: Exception) {
                    e.printStackTrace()
                    checkError = e.localizedMessage ?: "网络或数据解析异常"
                    Toast.makeText(context, "检查更新失败: $checkError", Toast.LENGTH_SHORT).show()
                } finally {
                    isChecking = false
                }
            }
        }
    }

    // 页面初次进入时自动安全检查一次
    LaunchedEffect(Unit) {
        performCheck()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // 1. 顶部居中标题栏 (沉浸式下推安全区)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .defaultMinSize(minHeight = 40.dp)
                .padding(top = 10.dp, bottom = 8.dp)
        ) {
            Text(
                text = "检查更新",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 2. 合并主卡片：上半区检查新版本 + 通栏分割线 + 下半区更新内容
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .auraSectionCard(isDarkTheme)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {

            Column(modifier = Modifier.fillMaxWidth()) {

                // 顶部说明
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column {
                        Text(
                            text = "检查新版本",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (lastCheckedTime != null) "上次检测时间: $lastCheckedTime" else "直连 Release 镜像",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF8E8E95)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 双核心版本对比模块（通透原生卡片底色 + 中央细竖线对称布局）
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 块 1：当前版本 (Current Version)
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "当前",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF8E8E95)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "v$currentVersion",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "运行中",
                            fontSize = 11.sp,
                            color = Color(0xFF10B981),
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // 中间竖直分割线
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .width(0.8.dp)
                            .background(auraCardDividerColor(isDarkTheme))
                    )

                    // 块 2：最新版本 (Latest Version)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "最新",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF8E8E95)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val latestDisplay = when {
                            isChecking -> "检查中..."
                            currentRelease != null -> "v${currentRelease.versionName}"
                            checkError != null -> "获取失败"
                            else -> "待检测"
                        }
                        Text(
                            text = latestDisplay,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (currentRelease?.hasNewVersion == true) (if (isDarkTheme) Color(0xFF818CF8) else Color(0xFF4F46E5)) else (if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717))
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val statusSubtitle = when {
                            isChecking -> "正在连接 GitHub"
                            currentRelease?.hasNewVersion == true -> "有新版本可更新"
                            currentRelease != null -> "已是最新版"
                            checkError != null -> "网络异常"
                            else -> "点击按钮检测"
                        }
                        Text(
                            text = statusSubtitle,
                            fontSize = 12.sp,
                            color = if (currentRelease?.hasNewVersion == true) (if (isDarkTheme) Color(0xFFA5B4FC) else Color(0xFF6366F1)) else Color(0xFF8E8E95),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            }

            // 3. 发行日志区块 (如果已成功获取 ReleaseInfo 则通过通栏分割线衔接展示)
            if (currentRelease != null) {
                AuraCardDivider(isDark = isDarkTheme)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "📋 更新内容",
                            fontSize = 16.sp,
                            fontWeight = FontWeight(450),
                            color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = currentRelease.changelog.trim().ifEmpty { "暂无详细发行说明" },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            lineHeight = 19.sp,
                            color = Color(0xFF8E8E95)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 4. 核心主操作按钮组 (重新检查更新居上，下载最新版居下，间距 12.dp)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 4.1 上方次级按钮：重新检查更新
            Button(
                onClick = {
                    performCheck()
                },
                enabled = !isChecking,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(0.8.dp, auraCardBorderColor(isDarkTheme)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = auraCardBackgroundColor(isDarkTheme),
                    contentColor = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                    disabledContainerColor = auraCardBackgroundColor(isDarkTheme).copy(alpha = 0.6f),
                    disabledContentColor = (if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)).copy(alpha = 0.6f)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "正在连接 GitHub 校验...",
                            fontSize = 16.sp,
                            fontWeight = FontWeight(450),
                            color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_refresh_ccw),
                            contentDescription = "Check Now",
                            tint = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (currentRelease == null && checkError == null) "立即检查更新" else "重新检查更新",
                            fontSize = 16.sp,
                            fontWeight = FontWeight(450),
                            color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
                        )
                    }
                }
            }

            // 4.2 下方主按钮：若有新版本则显示「下载最新版 (vX.X)」
            if (currentRelease?.hasNewVersion == true) {
                val isDownloading = downloadJob?.isActive == true
                Button(
                    onClick = {
                        if (isDownloading) return@Button
                        AuraHaptics.tap(view)
                        // 🌟 [阶段二] 启动真实网络流式下载并弹出 OTA 下载器
                        startRealDownload()
                    },
                    enabled = !isDownloading,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF10B981),
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFF10B981).copy(alpha = 0.65f),
                        disabledContentColor = Color.White.copy(alpha = 0.8f)
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(id = if (isDownloading) R.drawable.ic_refresh_ccw else R.drawable.ic_download),
                            contentDescription = "Download Release",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isDownloading) "正在下载中..." else "下载最新版 (v${currentRelease.versionName})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // 🌟 [阶段二] 旗舰级应用内 OTA 下载三级弹窗 (真实网络流 + 防误触 + 居中圆润环形进度 + FileProvider 系统安装)
    if (showDownloadDialog) {
        AuraOtaDownloadDialog(
            versionName = currentRelease?.versionName ?: UpdateManager.AURA_CURRENT_VERSION,
            downloadProgress = { downloadProgress },
            isDownloaded = isDownloaded,
            downloadError = downloadError,
            onDismissRequest = {
                // 🌟 取消对应的 Coroutine Job 并删除未完成的残缺文件
                downloadJob?.cancel()
                downloadJob = null
                try {
                    if (apkFile.exists() && !isDownloaded) {
                        apkFile.delete()
                    }
                } catch (_: Exception) {}
                showDownloadDialog = false
            },
            onRetryClick = {
                startRealDownload()
            },
            onInstallClick = {
                // 🌟 通过 FileProvider 唤起 Android 系统安装器
                UpdateManager.installApk(context, apkFile)
            }
        )
    }
}

// =========================================================================================
// 🚀 [三级弹窗：应用内 OTA 下载器 - AuraOtaDownloadDialog]
// 【灵魂三问】：
// 1. 这是什么？
//    - 这是 Aura 21.0 的极简风格内置 OTA 下载模态对话框（阶段二：真实网络流与 FileProvider 安装）。
// 2. 它能干什么？
//    - 拦截跳出外部浏览器，在应用内原地呈现优雅的真实网络流下载体验；
//    - 强制配置 DialogProperties 杜绝误触外部遮罩与物理返回导致下载中断；
//    - 呈现 92.dp 大尺寸圆润环形进度指示器 (StrokeCap.Round) 与居中动态百分比；
//    - 操作按钮组严格将“安装”按钮绑定至 isDownloaded 状态，未完成下载时置灰，完成后高亮；
//    - 支持断网异常一键“重试 (Retry)”；
//    - 点击“安装”自动通过 FileProvider 安全调起系统包安装器。
// 3. 怎么调整参数？
//    - 弹窗外框圆角：修改 RoundedCornerShape(24.dp)。
//    - 环形条尺寸：修改 size(92.dp) 与 strokeWidth = 8.dp。
// =========================================================================================
@Composable
private fun AuraOtaDownloadDialog(
    versionName: String,
    downloadProgress: () -> Float,
    isDownloaded: Boolean,
    downloadError: String? = null,
    onDismissRequest: () -> Unit,
    onRetryClick: () -> Unit = {},
    onInstallClick: () -> Unit
) {
    val isDarkTheme = LocalIsDarkTheme.current
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnClickOutside = false, // 💡 强制防误触：禁止点击外部遮罩关闭弹窗
            dismissOnBackPress = false     // 💡 强制防误触：禁止物理返回键误关闭弹窗
        )
    ) {
        Surface(
            modifier = Modifier.width(320.dp), // 💡 对话框标准宽度 320.dp
            shape = RoundedCornerShape(24.dp),  // 💡 24.dp 大圆角，视觉通透呼吸感
            color = auraCardBackgroundColor(isDarkTheme), // 💡 纯白 / 深色模式底色
            border = BorderStroke(0.8.dp, auraCardBorderColor(isDarkTheme)),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. 顶部标题与版本
                Text(
                    text = when {
                        downloadError != null -> "下载中断"
                        isDownloaded -> "新版本准备就绪"
                        else -> "正在下载最新版本..."
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (downloadError != null) downloadError else "Aura v$versionName",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = if (downloadError != null) Color(0xFFEF4444) else Color(0xFF8E8E95),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 2. 核心视觉：圆润大尺寸环形进度指示器 + 居中百分比 (通过 Lambda 延迟读取，避免父级重组)
                Box(
                    modifier = Modifier.size(92.dp), // 💡 80~100.dp 旗舰大尺寸环形条
                    contentAlignment = Alignment.Center
                ) {
                    // 底轨浅灰底衬 (全圆无缝底轨)
                    CircularProgressIndicator(
                        progress = { 1f },
                        modifier = Modifier.size(92.dp),
                        color = if (isDarkTheme) Color(0xFF28282E) else Color(0xFFE2E2E7), // 柔和底轨色
                        strokeWidth = 8.dp,
                        trackColor = Color.Transparent,
                        strokeCap = StrokeCap.Round
                    )
                    // 动态圆润进度高亮条 (直接绑定 Lambda，避免多余重组)
                    CircularProgressIndicator(
                        progress = downloadProgress,
                        modifier = Modifier.size(92.dp),
                        color = when {
                            downloadError != null -> Color(0xFFEF4444) // 异常红
                            isDownloaded -> Color(0xFF10B981)          // 完成翡翠绿
                            else -> Color(0xFF6366F1)                  // 下载中深邃靛蓝
                        },
                        strokeWidth = 8.dp,
                        trackColor = Color.Transparent,
                        strokeCap = StrokeCap.Round
                    )
                    // 正中央实时百分比与状态文案
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (downloadError != null) "!" else "${(downloadProgress() * 100).toInt()}%",
                            fontSize = if (downloadError != null) 26.sp else 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (downloadError != null) Color(0xFFEF4444) else (if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717))
                        )
                        Text(
                            text = when {
                                downloadError != null -> "异常"
                                isDownloaded -> "已完成"
                                else -> "下载中"
                            },
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = when {
                                downloadError != null -> Color(0xFFEF4444)
                                isDownloaded -> Color(0xFF10B981)
                                else -> Color(0xFF8E8E95)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 3. 操作按钮组 (Row 布局)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 左侧：“关闭 / 取消”按钮
                    OutlinedButton(
                        onClick = onDismissRequest,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.8.dp, auraCardBorderColor(isDarkTheme)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF8E8E95)
                        )
                    ) {
                        Text(
                            text = if (isDownloaded || downloadError != null) "关闭" else "取消",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // 右侧：“重试”或“安装”按钮
                    if (downloadError != null) {
                        Button(
                            onClick = onRetryClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF6366F1),
                                contentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Text(
                                text = "重试",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        // 正常下载/安装链路
                        Button(
                            onClick = onInstallClick,
                            enabled = isDownloaded, // 💡 严格绑定：未完成下载时置灰，完成后恢复高亮强调色
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF10B981), // 💡 下载完成后高亮强调色
                                contentColor = Color.White,
                                disabledContainerColor = if (isDarkTheme) Color(0xFF28282E).copy(alpha = 0.6f) else Color(0xFFE2E2E7), // 💡 未完成时置灰背景
                                disabledContentColor = Color(0xFF8E8E95)    // 💡 未完成时置灰文字
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Text(
                                text = "安装",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================================
// ☁️ [Aura v23.0 云端账号同步引擎桥接与全屏二级页面（注册/登录 & 账号详情）]
// =========================================================================================

private val cloudSyncMutex = Mutex()
private val cloudPushMutex = Mutex()

/**
 * 双向云端档案同步与冲突合并：
 * - 通过 cloudSyncMutex 串行化并发请求，避免多入口同时触发产生 DataStore 与服务端覆写竞态；
 * - 勋章集合取本地与云端并集、解锁日期取更早时间、佩戴槽位与头像路径按云端优先/本地兜底策略回写；
 * - 任一步发生异常均安全封装为 Result.failure 返回上层处理。
 */
private suspend fun performCloudSyncAndMerge(context: Context): Result<String> = cloudSyncMutex.withLock {
    if (!AuraCloudAccountManager.currentSession(context).isLoggedIn) {
        return@withLock Result.failure(IllegalStateException("请先登录账号"))
    }
    return@withLock try {
        val cloudResult = AuraCloudAccountManager.fetchAndMergeProfile(context)
        if (cloudResult.isFailure) {
            return@withLock Result.failure(cloudResult.exceptionOrNull() ?: IllegalStateException("拉取云端档案失败"))
        }
        val cloudProfile = cloudResult.getOrNull()

        var finalNickname = ""
        var finalIds: Set<String> = emptySet()
        var finalDates: Map<String, String> = emptyMap()
        var localAvatarPathSnapshot = ""

        context.dataStore.edit { prefs ->
            val localNicknameRaw = prefs[PROFILE_NICKNAME_KEY]?.trim()?.takeIf {
                it.isNotEmpty() && it != LEGACY_DEFAULT_NICKNAME && it != DEFAULT_GUEST_NICKNAME
            }.orEmpty()
            localAvatarPathSnapshot = prefs[PROFILE_AVATAR_PATH_KEY]?.trim().orEmpty()
            val localIds = (prefs[UNLOCKED_MEDAL_IDS_KEY] ?: "")
                .split(",")
                .asSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()
            val localDates = parseUnlockedMedalDates(prefs[UNLOCKED_MEDAL_DATES_KEY] ?: "")

            val cloudIds = cloudProfile?.medals?.keys
                ?.asSequence()
                ?.map { it.trim() }
                ?.filter { it in AURA_RESTORABLE_MEDAL_IDS && it != "mystery_box" }
                ?.toSet()
                ?: emptySet()
            val cloudDates = cloudProfile?.medals ?: emptyMap()

            val mergedIds = (localIds + cloudIds).toSortedSet()
            val mergedDates = LinkedHashMap<String, String>()
            for (id in mergedIds) {
                mergedDates[id] = pickEarlierUnlockDate(localDates[id], cloudDates[id])
            }

            val cloudNick = cloudProfile?.nickname?.trim()?.take(20)?.takeIf {
                it.isNotEmpty() && it != LEGACY_DEFAULT_NICKNAME && it != DEFAULT_GUEST_NICKNAME
            }.orEmpty()
            val resolvedNick = if (cloudNick.isNotEmpty()) {
                prefs[PROFILE_NICKNAME_KEY] = cloudNick
                cloudNick
            } else {
                if (localNicknameRaw.isEmpty()) {
                    prefs.remove(PROFILE_NICKNAME_KEY)
                }
                localNicknameRaw
            }

            prefs[UNLOCKED_MEDAL_IDS_KEY] = mergedIds.joinToString(",")
            prefs[UNLOCKED_MEDAL_DATES_KEY] = serializeUnlockedMedalDates(mergedDates)

            finalNickname = resolvedNick
            finalIds = mergedIds
            finalDates = mergedDates
        }
        android.app.backup.BackupManager(context).dataChanged()

        val localEquipPrefs = context.getSharedPreferences(LOCAL_MEDAL_EQUIP_PREFS_NAME, Context.MODE_PRIVATE)
        val localEquipped = parseEquippedMedalIds(
            localEquipPrefs.getString(LOCAL_EQUIPPED_MEDAL_IDS_KEY, "") ?: "",
            finalIds
        )
        val cloudEquipped = sanitizeEquippedMedalIds(cloudProfile?.equippedMedals.orEmpty(), finalIds)
        val mergedEquippedMedals = if (cloudEquipped.isNotEmpty()) cloudEquipped else localEquipped
        localEquipPrefs.edit().putString(LOCAL_EQUIPPED_MEDAL_IDS_KEY, mergedEquippedMedals.joinToString(",")).apply()

        var resolvedAvatarUrl = cloudProfile?.avatarUrl?.trim()?.takeIf { it.isNotEmpty() }
        if (resolvedAvatarUrl != null) {
            val downloadedPath = AuraCloudAccountManager.downloadAvatarToLocalFile(context, resolvedAvatarUrl)
            if (!downloadedPath.isNullOrBlank()) {
                context.dataStore.edit { prefs ->
                    prefs[PROFILE_AVATAR_PATH_KEY] = downloadedPath
                }
            }
        } else if (localAvatarPathSnapshot.isNotEmpty()) {
            val localFile = File(localAvatarPathSnapshot)
            if (localFile.exists() && localFile.isFile) {
                val uploadRes = AuraCloudAccountManager.uploadAvatarAndGetUrl(context, localFile)
                if (uploadRes.isSuccess) {
                    resolvedAvatarUrl = uploadRes.getOrNull()
                }
            }
        }

        AuraCloudAccountManager.upsertProfile(
            context = context,
            nickname = finalNickname,
            unlockedMedalIds = finalIds,
            unlockedMedalDates = finalDates,
            equippedMedalIds = mergedEquippedMedals,
            avatarUrl = resolvedAvatarUrl
        )
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        Result.failure(e)
    }
}

/**
 * 静默将本地昵称、已解锁勋章与佩戴槽位推送至云端档案（受 cloudPushMutex 串行保护，异常静默吞吐避免干扰前台编辑交互）。
 */
private suspend fun pushLocalProfileToCloudSilently(context: Context) = cloudPushMutex.withLock {
    if (!AuraCloudAccountManager.currentSession(context).isLoggedIn) return@withLock
    try {
        val prefs = context.dataStore.data.first()
        val nickname = prefs[PROFILE_NICKNAME_KEY]?.trim()?.takeIf {
            it.isNotEmpty() && it != LEGACY_DEFAULT_NICKNAME && it != DEFAULT_GUEST_NICKNAME
        } ?: ""
        val unlockedIds = (prefs[UNLOCKED_MEDAL_IDS_KEY] ?: "")
            .split(",")
            .asSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
        val unlockedDates = parseUnlockedMedalDates(prefs[UNLOCKED_MEDAL_DATES_KEY] ?: "")
        val localEquipPrefs = context.getSharedPreferences(LOCAL_MEDAL_EQUIP_PREFS_NAME, Context.MODE_PRIVATE)
        val equippedIds = parseEquippedMedalIds(
            localEquipPrefs.getString(LOCAL_EQUIPPED_MEDAL_IDS_KEY, "") ?: "",
            unlockedIds
        )
        AuraCloudAccountManager.upsertProfile(
            context = context,
            nickname = nickname,
            unlockedMedalIds = unlockedIds,
            unlockedMedalDates = unlockedDates,
            equippedMedalIds = equippedIds
        )
    } catch (e: Exception) {
        if (e is CancellationException) throw e
    }
}

@Composable
private fun AuraAccountAuthSubScreen(
    onAuthAndSyncSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDarkTheme = LocalIsDarkTheme.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    val pageBgColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
    val cardBgColor = auraCardBackgroundColor(isDarkTheme)
    val cardBorderColor = auraCardBorderColor(isDarkTheme)
    val titleColor = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
    val bodyColor = Color(0xFF8E8E95)
    val accentColor = Color(0xFF10B981)

    val stepEmail = 0
    val stepPassword = 1
    val stepOtp = 2
    val stepResetOtp = 3
    val stepResetNewPwd = 4

    var isSignUpMode by rememberSaveable { mutableStateOf(false) }
    var isResetPasswordMode by rememberSaveable { mutableStateOf(false) }
    var currentStep by rememberSaveable { mutableIntStateOf(stepEmail) }
    var transitionDirection by remember { mutableIntStateOf(1) }

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var pendingVerifyEmail by rememberSaveable { mutableStateOf<String?>(null) }
    var otpCode by rememberSaveable { mutableStateOf("") }
    var resendCountdown by rememberSaveable { mutableIntStateOf(0) }
    var resetOtpCode by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var newPasswordVisible by remember { mutableStateOf(false) }
    var resetResendCountdown by rememberSaveable { mutableIntStateOf(0) }
    var isResending by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var errorTriggerId by remember { mutableIntStateOf(0) }

    val showError: (String) -> Unit = { message ->
        errorMessage = message
        errorTriggerId += 1
    }

    LaunchedEffect(errorMessage, errorTriggerId) {
        if (errorMessage != null) {
            delay(3000L)
            errorMessage = null
        }
    }

    val passwordFocusRequester = remember { FocusRequester() }
    val otpFocusRequester = remember { FocusRequester() }
    val resetOtpFocusRequester = remember { FocusRequester() }
    val newPasswordFocusRequester = remember { FocusRequester() }
    val arrowSprintAnim = remember { Animatable(0f) }

    LaunchedEffect(resendCountdown) {
        if (resendCountdown > 0) {
            delay(1000L)
            resendCountdown -= 1
        }
    }

    LaunchedEffect(resetResendCountdown) {
        if (resetResendCountdown > 0) {
            delay(1000L)
            resetResendCountdown -= 1
        }
    }

    val navigateToStep: (Int, Boolean) -> Unit = { targetStep, forward ->
        transitionDirection = if (forward) 1 else -1
        currentStep = targetStep
        errorMessage = null
    }

    val exitResetPasswordMode: () -> Unit = {
        transitionDirection = -1
        isResetPasswordMode = false
        currentStep = stepEmail
        password = ""
        passwordVisible = false
        pendingVerifyEmail = null
        otpCode = ""
        resetOtpCode = ""
        newPassword = ""
        newPasswordVisible = false
        errorMessage = null
    }

    val returnToEmailStep: () -> Unit = {
        transitionDirection = -1
        currentStep = stepEmail
        password = ""
        passwordVisible = false
        pendingVerifyEmail = null
        otpCode = ""
        resetOtpCode = ""
        newPassword = ""
        newPasswordVisible = false
        errorMessage = null
    }

    val switchAuthMode: (Boolean) -> Unit = { targetSignUp ->
        transitionDirection = if (targetSignUp) 1 else -1
        isResetPasswordMode = false
        isSignUpMode = targetSignUp
        currentStep = stepEmail
        password = ""
        passwordVisible = false
        pendingVerifyEmail = null
        otpCode = ""
        resetOtpCode = ""
        newPassword = ""
        newPasswordVisible = false
        errorMessage = null
    }

    // 🌟 接入 2｜账号认证多步骤（含密码 / 验证码校验 / 重置密码子步骤）预测性侧滑返回控制器
    // 支持跟手横向平移动画反馈，松手确认后回退上一步（如验证码步骤退回邮箱/前序步骤）并安全复位提交态；提交请求中拦截误触
    val stepBackAnim = remember { Animatable(0f) }
    var stepBackGeneration by remember { mutableIntStateOf(0) }
    PredictiveBackHandler(enabled = isSubmitting || isResending || currentStep != stepEmail || isResetPasswordMode) { backFlow ->
        val blockedByPendingRequest = isSubmitting || isResending
        val activeStepGen = ++stepBackGeneration
        try {
            backFlow.collect { backEvent ->
                if (!blockedByPendingRequest && !isSubmitting && !isResending && stepBackGeneration == activeStepGen) {
                    stepBackAnim.snapTo(backEvent.progress.coerceIn(0f, 1f))
                }
            }
            if (!blockedByPendingRequest && !isSubmitting && !isResending && stepBackGeneration == activeStepGen) {
                stepBackAnim.snapTo(0f)
                isSubmitting = false
                isResending = false
                when {
                    isResetPasswordMode && currentStep == stepResetNewPwd -> {
                        newPassword = ""
                        newPasswordVisible = false
                        navigateToStep(stepResetOtp, false)
                    }
                    isResetPasswordMode && currentStep == stepResetOtp -> {
                        returnToEmailStep()
                    }
                    isResetPasswordMode -> {
                        exitResetPasswordMode()
                    }
                    isSignUpMode && currentStep == stepOtp -> {
                        pendingVerifyEmail = null
                        otpCode = ""
                        navigateToStep(stepPassword, false)
                    }
                    currentStep == stepPassword -> {
                        returnToEmailStep()
                    }
                }
            }
        } catch (e: CancellationException) {
            if (!blockedByPendingRequest && stepBackGeneration == activeStepGen && stepBackAnim.value > 0f) {
                scope.launch {
                    if (stepBackGeneration == activeStepGen) {
                        stepBackAnim.animateTo(
                            targetValue = 0f,
                            animationSpec = AuraAxisCancelSpringSpec
                        )
                    }
                }
            }
            throw e
        }
    }

    val stageKey = Triple(isResetPasswordMode, isSignUpMode, currentStep)
    LaunchedEffect(stageKey, isSubmitting) {
        if (!isSubmitting && currentStep != stepEmail) {
            delay(80L)
            runCatching {
                when (currentStep) {
                    stepPassword -> passwordFocusRequester.requestFocus()
                    stepOtp -> otpFocusRequester.requestFocus()
                    stepResetOtp -> resetOtpFocusRequester.requestFocus()
                    stepResetNewPwd -> newPasswordFocusRequester.requestFocus()
                }
            }
        }
    }

    val triggerArrowSprint: () -> Unit = {
        scope.launch {
            arrowSprintAnim.snapTo(0f)
            arrowSprintAnim.animateTo(
                targetValue = 7.5f,
                animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing)
            )
            arrowSprintAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val strictEmailDomainRegex = remember {
        Regex("^[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")
    }
    val isValidStrictEmail: (String) -> Boolean = { raw ->
        val clean = raw.trim()
        if (clean.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(clean).matches()) {
            false
        } else {
            val atIndex = clean.indexOf('@')
            if (atIndex <= 0 || atIndex != clean.lastIndexOf('@')) {
                false
            } else {
                val localPart = clean.substring(0, atIndex)
                val domainPart = clean.substring(atIndex + 1)
                !localPart.startsWith('.') &&
                    !localPart.endsWith('.') &&
                    !localPart.contains("..") &&
                    strictEmailDomainRegex.matches(domainPart)
            }
        }
    }

    val submitAuthForm: () -> Unit = submitAuthForm@{
        if (isSubmitting || isResending) return@submitAuthForm
        AuraHaptics.tap(view)
        triggerArrowSprint()

        if (isResetPasswordMode) {
            when (currentStep) {
                stepEmail -> {
                    val cleanEmail = email.trim()
                    email = cleanEmail
                    if (!isValidStrictEmail(cleanEmail)) {
                        showError("请输入规范的邮箱地址")
                        return@submitAuthForm
                    }
                    keyboardController?.hide()
                    isSubmitting = true
                    errorMessage = null
                    scope.launch {
                        try {
                            val sendResult = AuraCloudAccountManager.sendPasswordResetOtp(cleanEmail)
                            if (sendResult.isFailure) {
                                showError(sendResult.exceptionOrNull()?.message ?: "发送失败，请重试")
                                return@launch
                            }
                            email = cleanEmail
                            resetOtpCode = ""
                            newPassword = ""
                            resetResendCountdown = 60
                            navigateToStep(stepResetOtp, true)
                        } catch (e: Exception) {
                            if (e is CancellationException) throw e
                            showError(e.localizedMessage ?: "网络异常，请重试")
                        } finally {
                            isSubmitting = false
                        }
                    }
                }
                stepResetOtp -> {
                    if (resetOtpCode.length !in 6..8) {
                        showError("请输入 6-8 位数字验证码")
                        return@submitAuthForm
                    }
                    navigateToStep(stepResetNewPwd, true)
                }
                else -> {
                    if (newPassword.isBlank() || newPassword.length < 6) {
                        showError("密码长度至少需要 6 位")
                        return@submitAuthForm
                    }
                    val cleanEmail = email.trim()
                    keyboardController?.hide()
                    isSubmitting = true
                    errorMessage = null
                    scope.launch {
                        try {
                            val resetResult = AuraCloudAccountManager.verifyRecoveryOtpAndResetPassword(
                                context = context,
                                email = cleanEmail,
                                token = resetOtpCode,
                                newPassword = newPassword
                            )
                            if (resetResult.isFailure) {
                                showError(resetResult.exceptionOrNull()?.message ?: "重置失败，请重试")
                                return@launch
                            }
                            val syncRes = performCloudSyncAndMerge(context)
                            if (syncRes.isFailure) {
                                Toast.makeText(context, "密码已重置，资料同步稍后重试", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "密码重置并登录成功", Toast.LENGTH_SHORT).show()
                            }
                            onAuthAndSyncSuccess()
                        } catch (e: Exception) {
                            if (e is CancellationException) throw e
                            showError(e.localizedMessage ?: "网络异常，请重试")
                        } finally {
                            isSubmitting = false
                        }
                    }
                }
            }
            return@submitAuthForm
        }

        if (isSignUpMode) {
            when (currentStep) {
                stepEmail -> {
                    val cleanEmail = email.trim()
                    email = cleanEmail
                    if (!isValidStrictEmail(cleanEmail)) {
                        showError("请输入规范的邮箱地址")
                        return@submitAuthForm
                    }
                    navigateToStep(stepPassword, true)
                }
                stepPassword -> {
                    if (password.isBlank() || password.length < 6) {
                        showError("密码长度至少需要 6 位")
                        return@submitAuthForm
                    }
                    val cleanEmail = email.trim()
                    keyboardController?.hide()
                    isSubmitting = true
                    errorMessage = null
                    scope.launch {
                        try {
                            val signUpResult = AuraCloudAccountManager.signUp(context, cleanEmail, password)
                            if (signUpResult.isFailure) {
                                showError(signUpResult.exceptionOrNull()?.message ?: "操作失败，请重试")
                                return@launch
                            }
                            val sessionState = signUpResult.getOrNull()
                            if (sessionState == null) {
                                pendingVerifyEmail = cleanEmail
                                otpCode = ""
                                resendCountdown = 60
                                navigateToStep(stepOtp, true)
                                return@launch
                            }
                            val syncRes = performCloudSyncAndMerge(context)
                            if (syncRes.isFailure) {
                                Toast.makeText(context, "注册成功，资料同步稍后重试", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "注册成功", Toast.LENGTH_SHORT).show()
                            }
                            onAuthAndSyncSuccess()
                        } catch (e: Exception) {
                            if (e is CancellationException) throw e
                            showError(e.localizedMessage ?: "网络异常，请重试")
                        } finally {
                            isSubmitting = false
                        }
                    }
                }
                else -> {
                    if (otpCode.length !in 6..8) {
                        showError("请输入 6-8 位数字验证码")
                        return@submitAuthForm
                    }
                    val activeVerifyEmail = pendingVerifyEmail ?: email.trim()
                    keyboardController?.hide()
                    isSubmitting = true
                    errorMessage = null
                    scope.launch {
                        try {
                            val verifyResult = AuraCloudAccountManager.verifySignUpOtp(
                                context = context,
                                email = activeVerifyEmail,
                                token = otpCode
                            )
                            if (verifyResult.isFailure) {
                                showError(verifyResult.exceptionOrNull()?.message ?: "操作失败，请重试")
                                return@launch
                            }
                            val syncRes = performCloudSyncAndMerge(context)
                            if (syncRes.isFailure) {
                                Toast.makeText(context, "注册成功，资料同步稍后重试", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "注册成功", Toast.LENGTH_SHORT).show()
                            }
                            onAuthAndSyncSuccess()
                        } catch (e: Exception) {
                            if (e is CancellationException) throw e
                            showError(e.localizedMessage ?: "网络异常，请重试")
                        } finally {
                            isSubmitting = false
                        }
                    }
                }
            }
            return@submitAuthForm
        }

        // 登录模式
        if (currentStep == stepEmail) {
            val cleanEmail = email.trim()
            email = cleanEmail
            if (!isValidStrictEmail(cleanEmail)) {
                showError("请输入规范的邮箱地址")
                return@submitAuthForm
            }
            navigateToStep(stepPassword, true)
        } else {
            if (password.isBlank() || password.length < 6) {
                showError("密码长度至少需要 6 位")
                return@submitAuthForm
            }
            val cleanEmail = email.trim()
            keyboardController?.hide()
            isSubmitting = true
            errorMessage = null
            scope.launch {
                try {
                    val signInResult = AuraCloudAccountManager.signIn(context, cleanEmail, password)
                    if (signInResult.isFailure) {
                        showError(signInResult.exceptionOrNull()?.message ?: "操作失败，请重试")
                        return@launch
                    }
                    val syncRes = performCloudSyncAndMerge(context)
                    if (syncRes.isFailure) {
                        Toast.makeText(context, "登录成功，资料同步稍后重试", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "登录成功", Toast.LENGTH_SHORT).show()
                    }
                    onAuthAndSyncSuccess()
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    showError(e.localizedMessage ?: "网络异常，请重试")
                } finally {
                    isSubmitting = false
                }
            }
        }
    }

    val isCurrentInputReady = when {
        isResetPasswordMode && currentStep == stepResetOtp -> resetOtpCode.length in 6..8
        isResetPasswordMode && currentStep == stepResetNewPwd -> newPassword.isNotBlank() && newPassword.length >= 6
        isSignUpMode && currentStep == stepOtp -> otpCode.length in 6..8
        currentStep == stepPassword -> password.isNotBlank() && password.length >= 6
        else -> isValidStrictEmail(email)
    }

    val actionLabel = if (isSubmitting) {
        when {
            isResetPasswordMode && currentStep == stepEmail -> "正在发送"
            isResetPasswordMode -> "正在重置"
            isSignUpMode && currentStep == stepPassword -> "正在发送"
            isSignUpMode && currentStep == stepOtp -> "正在注册"
            else -> "正在登录"
        }
    } else {
        when {
            isResetPasswordMode && currentStep == stepResetNewPwd -> "确认重置"
            isSignUpMode && currentStep == stepPassword -> "获取验证码"
            isSignUpMode && currentStep == stepOtp -> "完成注册"
            !isResetPasswordMode && !isSignUpMode && currentStep == stepPassword -> "登录"
            else -> "下一步"
        }
    }

    val buttonInteractionSource = remember { MutableInteractionSource() }
    val isButtonPressed by buttonInteractionSource.collectIsPressedAsState()

    val buttonSize by animateDpAsState(
        targetValue = if (isSubmitting) 88.dp else 72.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "authButtonSize"
    )
    val buttonFloatOffsetY by animateDpAsState(
        targetValue = if (isSubmitting) (-8).dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "authButtonFloatOffsetY"
    )
    val buttonShadowElevation by animateDpAsState(
        targetValue = if (isSubmitting) 24.dp else 12.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "authButtonShadowElevation"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isButtonPressed && !isSubmitting) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "authButtonPressScale"
    )

    val isArrowBreathActive = isCurrentInputReady && !isSubmitting
    val activeArrowBreathDp by if (isArrowBreathActive) {
        val idleArrowBreathTransition = rememberInfiniteTransition(label = "authArrowBreath")
        idleArrowBreathTransition.animateFloat(
            initialValue = 0f,
            targetValue = 3.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 880, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "authArrowBreathDp"
        )
    } else {
        animateFloatAsState(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 180),
            label = "authActiveArrowBreathDp"
        )
    }

    val fieldContainerBg = if (isDarkTheme) Color(0xFF17171B) else Color.White
    val pillBgColor = if (isDarkTheme) Color(0xFF1B1B20) else Color(0xFFF1F2F4)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(pageBgColor)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(top = 36.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedVisibility(
                visible = !isSubmitting,
                enter = fadeIn(tween(240)) + expandVertically(
                    animationSpec = tween(260, easing = FastOutSlowInEasing),
                    expandFrom = Alignment.Bottom
                ),
                exit = fadeOut(tween(180)) + shrinkVertically(
                    animationSpec = tween(240, easing = FastOutSlowInEasing),
                    shrinkTowards = Alignment.Bottom
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            val p = stepBackAnim.value
                            if (p > 0f) {
                                translationX = size.width * 0.14f * p
                                alpha = (1f - p * 0.45f).coerceIn(0f, 1f)
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!isResetPasswordMode && !isSignUpMode && currentStep == stepEmail) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = "Aura Logo",
                            modifier = Modifier
                                .size(76.dp)
                                .padding(bottom = 4.dp)
                        )
                    }
                    // 极简辅助行与错误警示共用固定 44.dp 槽位，弹窗/消失时输入框与下方按钮零纵向位移
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = errorMessage == null,
                            enter = fadeIn(tween(160)),
                            exit = fadeOut(tween(120))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(34.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                if (currentStep != stepEmail) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .clip(RoundedCornerShape(50))
                                            .background(pillBgColor)
                                            .clickable(enabled = !isResending) {
                                                returnToEmailStep()
                                            }
                                            .padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                            contentDescription = "返回修改邮箱",
                                            tint = bodyColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = (pendingVerifyEmail ?: email).trim(),
                                            fontSize = 12.5.sp,
                                            color = titleColor.copy(alpha = 0.86f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                } else if (isResetPasswordMode) {
                                    Text(
                                        text = "输入注册邮箱以重置密码",
                                        fontSize = 13.sp,
                                        color = bodyColor.copy(alpha = 0.65f),
                                        maxLines = 1
                                    )
                                } else if (isSignUpMode) {
                                    Text(
                                        text = "输入新邮箱",
                                        fontSize = 13.sp,
                                        color = bodyColor.copy(alpha = 0.65f),
                                        maxLines = 1
                                    )
                                } else {
                                    Text(
                                        text = "登录",
                                        fontSize = 13.sp,
                                        color = bodyColor.copy(alpha = 0.65f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        androidx.compose.animation.AnimatedVisibility(
                            visible = errorMessage != null,
                            enter = fadeIn(tween(180)),
                            exit = fadeOut(tween(140))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFEF4444).copy(alpha = 0.12f))
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = errorMessage.orEmpty(),
                                    fontSize = 13.sp,
                                    color = Color(0xFFEF4444),
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 中央单输入框舞台（AnimatedContent 实现前进右滑入 / 回退左滑入 + 淡入淡出）
                    AnimatedContent(
                        targetState = stageKey,
                        transitionSpec = {
                            val dir = if (transitionDirection >= 0) 1 else -1
                            (slideInHorizontally(
                                animationSpec = tween(240, easing = FastOutSlowInEasing)
                            ) { fullWidth -> dir * (fullWidth * 0.24f).roundToInt() } +
                                fadeIn(animationSpec = tween(220))) togetherWith
                                (slideOutHorizontally(
                                    animationSpec = tween(200, easing = FastOutSlowInEasing)
                                ) { fullWidth -> -dir * (fullWidth * 0.24f).roundToInt() } +
                                    fadeOut(animationSpec = tween(180)))
                        },
                        label = "authSingleInputStage"
                    ) { (resetModeActive, signUpActive, step) ->
                        when {
                            resetModeActive && step == stepResetOtp -> {
                                AuthSingleStageInputField(
                                    value = resetOtpCode,
                                    onValueChange = { input ->
                                        resetOtpCode = input.filter { it.isDigit() }.take(8)
                                        if (errorMessage != null) errorMessage = null
                                    },
                                    placeholder = "输入 6-8 位重置验证码",
                                    enabled = !isSubmitting,
                                    containerBg = fieldContainerBg,
                                    borderColor = cardBorderColor,
                                    accentColor = accentColor,
                                    textColor = titleColor,
                                    placeholderColor = bodyColor,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { submitAuthForm() }
                                    ),
                                    focusRequester = resetOtpFocusRequester,
                                    trailingContent = {
                                        OtpResendTrailingAction(
                                            isResending = isResending,
                                            countdown = resetResendCountdown,
                                            enabled = !isSubmitting && !isResending,
                                            bodyColor = bodyColor,
                                            accentColor = accentColor,
                                            onResend = {
                                                val cleanEmail = email.trim()
                                                AuraHaptics.tap(view)
                                                isResending = true
                                                errorMessage = null
                                                scope.launch {
                                                    try {
                                                        val resendResult = AuraCloudAccountManager.sendPasswordResetOtp(cleanEmail)
                                                        if (resendResult.isSuccess) {
                                                            resetResendCountdown = 60
                                                            errorMessage = null
                                                        } else {
                                                            showError(resendResult.exceptionOrNull()?.message ?: "发送失败，请稍后重试")
                                                        }
                                                    } catch (e: Exception) {
                                                        if (e is CancellationException) throw e
                                                        showError(e.localizedMessage ?: "网络异常，请重试")
                                                    } finally {
                                                        isResending = false
                                                    }
                                                }
                                            }
                                        )
                                    }
                                )
                            }
                            resetModeActive && step == stepResetNewPwd -> {
                                AuthSingleStageInputField(
                                    value = newPassword,
                                    onValueChange = {
                                        newPassword = it
                                        if (errorMessage != null) errorMessage = null
                                    },
                                    placeholder = "设置新密码（至少 6 位）",
                                    enabled = !isSubmitting,
                                    containerBg = fieldContainerBg,
                                    borderColor = cardBorderColor,
                                    accentColor = accentColor,
                                    textColor = titleColor,
                                    placeholderColor = bodyColor,
                                    visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { submitAuthForm() }
                                    ),
                                    focusRequester = newPasswordFocusRequester,
                                    trailingContent = {
                                        IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                                            Icon(
                                                painter = painterResource(
                                                    id = if (newPasswordVisible) R.drawable.ic_eye else R.drawable.ic_eye_closed
                                                ),
                                                contentDescription = if (newPasswordVisible) "隐藏密码" else "显示密码",
                                                tint = bodyColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                )
                            }
                            signUpActive && step == stepOtp -> {
                                val verifyEmail = pendingVerifyEmail ?: email.trim()
                                AuthSingleStageInputField(
                                    value = otpCode,
                                    onValueChange = { input ->
                                        otpCode = input.filter { it.isDigit() }.take(8)
                                        if (errorMessage != null) errorMessage = null
                                    },
                                    placeholder = "输入 6-8 位邮箱验证码",
                                    enabled = !isSubmitting,
                                    containerBg = fieldContainerBg,
                                    borderColor = cardBorderColor,
                                    accentColor = accentColor,
                                    textColor = titleColor,
                                    placeholderColor = bodyColor,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { submitAuthForm() }
                                    ),
                                    focusRequester = otpFocusRequester,
                                    trailingContent = {
                                        OtpResendTrailingAction(
                                            isResending = isResending,
                                            countdown = resendCountdown,
                                            enabled = !isSubmitting && !isResending,
                                            bodyColor = bodyColor,
                                            accentColor = accentColor,
                                            onResend = {
                                                AuraHaptics.tap(view)
                                                isResending = true
                                                errorMessage = null
                                                scope.launch {
                                                    try {
                                                        val resendResult = AuraCloudAccountManager.resendSignUpOtp(verifyEmail)
                                                        if (resendResult.isSuccess) {
                                                            resendCountdown = 60
                                                            errorMessage = null
                                                        } else {
                                                            showError(resendResult.exceptionOrNull()?.message ?: "重发失败，请稍后重试")
                                                        }
                                                    } catch (e: Exception) {
                                                        if (e is CancellationException) throw e
                                                        showError(e.localizedMessage ?: "网络异常，请重试")
                                                    } finally {
                                                        isResending = false
                                                    }
                                                }
                                            }
                                        )
                                    }
                                )
                            }
                            step == stepPassword -> {
                                AuthSingleStageInputField(
                                    value = password,
                                    onValueChange = {
                                        password = it
                                        if (errorMessage != null) errorMessage = null
                                    },
                                    placeholder = if (signUpActive) "设置登录密码（至少 6 位）" else "输入密码",
                                    enabled = !isSubmitting,
                                    containerBg = fieldContainerBg,
                                    borderColor = cardBorderColor,
                                    accentColor = accentColor,
                                    textColor = titleColor,
                                    placeholderColor = bodyColor,
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { submitAuthForm() }
                                    ),
                                    focusRequester = passwordFocusRequester,
                                    trailingContent = {
                                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                            Icon(
                                                painter = painterResource(
                                                    id = if (passwordVisible) R.drawable.ic_eye else R.drawable.ic_eye_closed
                                                ),
                                                contentDescription = if (passwordVisible) "隐藏密码" else "显示密码",
                                                tint = bodyColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                )
                            }
                            else -> {
                                AuthSingleStageInputField(
                                    value = email,
                                    onValueChange = {
                                        email = it
                                        if (errorMessage != null) errorMessage = null
                                    },
                                    placeholder = "输入邮箱",
                                    enabled = !isSubmitting,
                                    containerBg = fieldContainerBg,
                                    borderColor = cardBorderColor,
                                    accentColor = accentColor,
                                    textColor = titleColor,
                                    placeholderColor = bodyColor,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Email,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { submitAuthForm() }
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val bottomRightActionLabel = when {
                        !isSignUpMode && !isResetPasswordMode && currentStep == stepEmail -> "立即注册"
                        !isSignUpMode && !isResetPasswordMode && currentStep == stepPassword -> "忘记密码？"
                        isSignUpMode && currentStep == stepEmail -> "立即登录"
                        isResetPasswordMode && currentStep == stepEmail -> "返回登录"
                        else -> null
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        AnimatedContent(
                            targetState = bottomRightActionLabel,
                            transitionSpec = {
                                fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                            },
                            label = "authBottomRightAction"
                        ) { label ->
                            if (label != null) {
                                Text(
                                    text = label,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = accentColor,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(enabled = !isSubmitting && !isResending) {
                                            when (label) {
                                                "立即注册" -> switchAuthMode(true)
                                                "忘记密码？" -> {
                                                    transitionDirection = 1
                                                    isResetPasswordMode = true
                                                    currentStep = stepEmail
                                                    password = ""
                                                    passwordVisible = false
                                                    pendingVerifyEmail = null
                                                    otpCode = ""
                                                    resetOtpCode = ""
                                                    newPassword = ""
                                                    newPasswordVisible = false
                                                    errorMessage = null
                                                }
                                                "立即登录" -> switchAuthMode(false)
                                                "返回登录" -> exitResetPasswordMode()
                                            }
                                        }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            } else {
                                Spacer(modifier = Modifier.width(1.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                }
            }

            // 下方大号圆形动态主按钮（72.dp -> 88.dp 弹簧上浮居中放大 + 矢量双图标）
            Box(
                modifier = Modifier
                    .offset(y = buttonFloatOffsetY)
                    .graphicsLayer {
                        scaleX = pressScale
                        scaleY = pressScale
                    }
                    .size(buttonSize)
                    .shadow(
                        elevation = buttonShadowElevation,
                        shape = CircleShape,
                        ambientColor = accentColor.copy(alpha = 0.50f),
                        spotColor = accentColor.copy(alpha = 0.65f)
                    )
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF34D399),
                                accentColor,
                                Color(0xFF059669)
                            )
                        )
                    )
                    .clickable(
                        interactionSource = buttonInteractionSource,
                        indication = null,
                        enabled = !isSubmitting,
                        onClick = submitAuthForm
                    ),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(
                    targetState = isSubmitting,
                    animationSpec = tween(durationMillis = 220),
                    label = "authButtonIconCrossfade"
                ) { submitting ->
                    if (submitting) {
                        val loaderTransition = rememberInfiniteTransition(label = "authLoaderTransition")
                        val loaderRotation by loaderTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 360f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 880, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            ),
                            label = "authLoaderRotation"
                        )
                        val loaderBreathScale by loaderTransition.animateFloat(
                            initialValue = 0.93f,
                            targetValue = 1.07f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 780, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "authLoaderBreathScale"
                        )

                        val authDensity = LocalDensity.current
                        val loaderStroke = remember(authDensity) {
                            val strokePx = 2.4f * (with(authDensity) { 34.dp.toPx() } / 24f)
                            Stroke(width = strokePx, cap = StrokeCap.Round)
                        }
                        Canvas(modifier = Modifier.size(34.dp)) {
                            val scaleFactor = size.minDimension / 24f
                            val arcRadius = 9f * scaleFactor
                            val arcTopLeft = Offset(
                                x = center.x - arcRadius,
                                y = center.y - arcRadius
                            )
                            val arcSize = Size(arcRadius * 2f, arcRadius * 2f)

                            withTransform({
                                scale(
                                    scaleX = loaderBreathScale,
                                    scaleY = loaderBreathScale,
                                    pivot = center
                                )
                                rotate(degrees = loaderRotation, pivot = center)
                            }) {
                                drawArc(
                                    color = Color.White,
                                    startAngle = -55f,
                                    sweepAngle = 280f,
                                    useCenter = false,
                                    topLeft = arcTopLeft,
                                    size = arcSize,
                                    style = loaderStroke
                                )
                            }
                        }
                    } else {
                        val arrowPath = remember { Path() }
                        val authDensity = LocalDensity.current
                        val arrowStroke = remember(authDensity) {
                            val strokePx = 2.2f * (with(authDensity) { 30.dp.toPx() } / 24f)
                            Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        }
                        Canvas(modifier = Modifier.size(30.dp)) {
                            val scaleFactor = size.minDimension / 24f
                            val totalOffsetPx = (activeArrowBreathDp + arrowSprintAnim.value).dp.toPx()

                            arrowPath.reset()
                            arrowPath.moveTo(6f * scaleFactor, 9f * scaleFactor)
                            arrowPath.lineTo(12f * scaleFactor, 9f * scaleFactor)
                            arrowPath.lineTo(12f * scaleFactor, 5f * scaleFactor)
                            arrowPath.lineTo(19f * scaleFactor, 12f * scaleFactor)
                            arrowPath.lineTo(12f * scaleFactor, 19f * scaleFactor)
                            arrowPath.lineTo(12f * scaleFactor, 15f * scaleFactor)
                            arrowPath.lineTo(6f * scaleFactor, 15f * scaleFactor)
                            arrowPath.close()

                            withTransform({
                                translate(left = totalOffsetPx, top = 0f)
                            }) {
                                drawPath(
                                    path = arrowPath,
                                    color = Color.White,
                                    style = arrowStroke
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = isSubmitting,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(14.dp))

                    AnimatedContent(
                        targetState = actionLabel,
                        transitionSpec = {
                            fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                        },
                        label = "authActionLabelTransition"
                    ) { labelText ->
                        Text(
                            text = labelText,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = accentColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthSingleStageInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    enabled: Boolean,
    containerBg: Color,
    borderColor: Color,
    accentColor: Color,
    textColor: Color,
    placeholderColor: Color,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    focusRequester: FocusRequester? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    var isFocused by remember { mutableStateOf(false) }
    val activeBorderColor by animateColorAsState(
        targetValue = if (isFocused) accentColor else borderColor,
        animationSpec = tween(durationMillis = 180),
        label = "authFieldBorderColor"
    )
    val shape = RoundedCornerShape(18.dp)

    val fieldModifier = Modifier
        .fillMaxWidth()
        .height(56.dp)
        .clip(shape)
        .background(containerBg)
        .border(
            width = if (isFocused) 1.4.dp else 1.dp,
            color = activeBorderColor,
            shape = shape
        )
        .padding(start = 18.dp, end = if (trailingContent != null) 8.dp else 18.dp)

    Row(
        modifier = fieldModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val textFieldModifier = Modifier
            .weight(1f)
            .let { base ->
                if (focusRequester != null) base.focusRequester(focusRequester) else base
            }
            .onFocusChanged { isFocused = it.isFocused }

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            textStyle = TextStyle(
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Normal,
                color = textColor
            ),
            cursorBrush = SolidColor(accentColor),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            modifier = textFieldModifier,
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            fontSize = 15.sp,
                            color = placeholderColor.copy(alpha = 0.65f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    innerTextField()
                }
            }
        )

        if (trailingContent != null) {
            Spacer(modifier = Modifier.width(6.dp))
            trailingContent()
        }
    }
}

@Composable
private fun OtpResendTrailingAction(
    isResending: Boolean,
    countdown: Int,
    enabled: Boolean,
    bodyColor: Color,
    accentColor: Color,
    onResend: () -> Unit
) {
    when {
        isResending -> {
            Text(
                text = "发送中...",
                fontSize = 12.5.sp,
                color = bodyColor,
                modifier = Modifier.padding(end = 12.dp)
            )
        }
        countdown > 0 -> {
            Text(
                text = "${countdown}s 后重发",
                fontSize = 12.5.sp,
                color = bodyColor.copy(alpha = 0.7f),
                modifier = Modifier.padding(end = 12.dp)
            )
        }
        else -> {
            Text(
                text = "重新发送",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = enabled, onClick = onResend)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun AuraAccountDetailSubScreen(
    cloudSession: AuraCloudSessionState,
    onSyncNow: suspend () -> Result<String>,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDarkTheme = LocalIsDarkTheme.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    val pageBgColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
    val cardBgColor = auraCardBackgroundColor(isDarkTheme)
    val cardBorderColor = auraCardBorderColor(isDarkTheme)
    val dividerColor = auraCardDividerColor(isDarkTheme)
    val titleColor = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
    val bodyColor = Color(0xFF8E8E95)
    val accentColor = Color(0xFF10B981)

    var passwordVisible by remember { mutableStateOf(false) }
    var isSyncing by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var newPwdInput by remember { mutableStateOf("") }
    var confirmPwdInput by remember { mutableStateOf("") }
    var newPwdVisible by remember { mutableStateOf(false) }
    var confirmPwdVisible by remember { mutableStateOf(false) }
    var isUpdatingPassword by remember { mutableStateOf(false) }
    var changePwdError by remember { mutableStateOf<String?>(null) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var deleteConfirmText by remember { mutableStateOf("") }
    var isDeletingAccount by remember { mutableStateOf(false) }
    var deleteAccountError by remember { mutableStateOf<String?>(null) }

    val newPwdFocusRequester = remember { FocusRequester() }
    val confirmPwdFocusRequester = remember { FocusRequester() }

    /**
     * 账号安全退出 / 永久注销后的本地沙盒清理流程：
     * 清除本地昵称、头像路径及已解锁勋章 DataStore 记录，并删除 aura_profile 目录下的私有头像文件后回调 onSignOut()。
     */
    val performLocalAccountReset: suspend () -> Unit = {
        var oldAvatarPath: String? = null
        var oldLastCustomAvatarPath: String? = null
        context.dataStore.edit { prefs ->
            oldAvatarPath = prefs[PROFILE_AVATAR_PATH_KEY]
            oldLastCustomAvatarPath = prefs[LAST_CUSTOM_AVATAR_PATH_KEY]
            prefs.remove(PROFILE_AVATAR_PATH_KEY)
            prefs.remove(LAST_CUSTOM_AVATAR_PATH_KEY)
            prefs.remove(PROFILE_DEFAULT_AVATAR_STYLE_KEY)
            prefs.remove(PROFILE_NICKNAME_KEY)
            prefs.remove(UNLOCKED_MEDAL_IDS_KEY)
            prefs.remove(UNLOCKED_MEDAL_DATES_KEY)
        }
        android.app.backup.BackupManager(context).dataChanged()
        deletePrivateAvatarFileSafely(context, oldAvatarPath)
        if (!oldLastCustomAvatarPath.isNullOrBlank() && oldLastCustomAvatarPath != oldAvatarPath) {
            deletePrivateAvatarFileSafely(context, oldLastCustomAvatarPath)
        }
        withContext(Dispatchers.IO) {
            runCatching {
                val profileDir = File(context.filesDir, "aura_profile")
                if (profileDir.exists() && profileDir.isDirectory) {
                    profileDir.listFiles()?.forEach { file ->
                        if (file.isFile && file.name.startsWith("avatar_")) {
                            file.delete()
                        }
                    }
                }
            }
        }
        onSignOut()
    }

    val syncRotationState = if (isSyncing) {
        val infiniteTransition = rememberInfiniteTransition(label = "account_sync_spin")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "account_sync_angle"
        )
    } else {
        null
    }

    val detailLifecycleOwner = LocalLifecycleOwner.current
    val latestDetailSyncing by rememberUpdatedState(isSyncing)
    val latestDetailUpdatingPwd by rememberUpdatedState(isUpdatingPassword)
    val latestDetailDeleting by rememberUpdatedState(isDeletingAccount)
    DisposableEffect(detailLifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME &&
                !latestDetailSyncing &&
                !latestDetailUpdatingPwd &&
                !latestDetailDeleting
            ) {
                scope.launch {
                    isSyncing = true
                    try {
                        onSyncNow()
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                    } finally {
                        isSyncing = false
                    }
                }
            }
        }
        detailLifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            detailLifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    BackHandler(enabled = isSyncing || isUpdatingPassword || isDeletingAccount) { }

    if (showChangePasswordDialog) {
        val dialogFieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accentColor,
            unfocusedBorderColor = cardBorderColor,
            focusedLabelColor = accentColor,
            unfocusedLabelColor = bodyColor,
            focusedTextColor = titleColor,
            unfocusedTextColor = titleColor
        )
        val submitChangePassword: () -> Unit = submitChangePassword@{
            if (isUpdatingPassword) return@submitChangePassword
            if (newPwdInput.length < 6) {
                changePwdError = "密码长度至少需要 6 位"
                return@submitChangePassword
            }
            if (confirmPwdInput != newPwdInput) {
                changePwdError = "两次输入的密码不一致"
                return@submitChangePassword
            }
            AuraHaptics.tap(view)
            keyboardController?.hide()
            isUpdatingPassword = true
            changePwdError = null
            scope.launch {
                try {
                    val result = AuraCloudAccountManager.updatePassword(context, newPwdInput)
                    if (result.isSuccess) {
                        showChangePasswordDialog = false
                        newPwdInput = ""
                        confirmPwdInput = ""
                        newPwdVisible = false
                        confirmPwdVisible = false
                        changePwdError = null
                        Toast.makeText(context, "密码已更新", Toast.LENGTH_SHORT).show()
                    } else {
                        changePwdError = result.exceptionOrNull()?.message ?: "修改失败，请重试"
                    }
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    changePwdError = e.localizedMessage ?: "网络异常，请重试"
                } finally {
                    isUpdatingPassword = false
                }
            }
        }

        AlertDialog(
            onDismissRequest = {
                if (!isUpdatingPassword) showChangePasswordDialog = false
            },
            containerColor = auraCardBackgroundColor(isDarkTheme),
            title = {
                Text(
                    text = "修改密码",
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = newPwdInput,
                        onValueChange = {
                            newPwdInput = it
                            if (changePwdError != null) changePwdError = null
                        },
                        label = { Text("新密码（至少 6 位）") },
                        singleLine = true,
                        enabled = !isUpdatingPassword,
                        visualTransformation = if (newPwdVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { newPwdVisible = !newPwdVisible }) {
                                Icon(
                                    imageVector = if (newPwdVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (newPwdVisible) "隐藏密码" else "显示密码",
                                    tint = bodyColor
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { confirmPwdFocusRequester.requestFocus() }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = dialogFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(newPwdFocusRequester)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = confirmPwdInput,
                        onValueChange = {
                            confirmPwdInput = it
                            if (changePwdError != null) changePwdError = null
                        },
                        label = { Text("确认新密码") },
                        singleLine = true,
                        enabled = !isUpdatingPassword,
                        visualTransformation = if (confirmPwdVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { confirmPwdVisible = !confirmPwdVisible }) {
                                Icon(
                                    imageVector = if (confirmPwdVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (confirmPwdVisible) "隐藏密码" else "显示密码",
                                    tint = bodyColor
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { submitChangePassword() }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = dialogFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(confirmPwdFocusRequester)
                    )
                    if (changePwdError != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = changePwdError.orEmpty(),
                            fontSize = 12.5.sp,
                            color = Color(0xFFEF4444),
                            lineHeight = 18.sp
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isUpdatingPassword,
                    onClick = submitChangePassword
                ) {
                    if (isUpdatingPassword) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = accentColor,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "提交中...",
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "确认修改",
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isUpdatingPassword,
                    onClick = { showChangePasswordDialog = false }
                ) {
                    Text("取消", color = bodyColor)
                }
            }
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            containerColor = auraCardBackgroundColor(isDarkTheme),
            title = {
                Text(
                    text = "退出账号",
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
            },
            text = {
                Text(
                    text = "请牢记账号与密码。",
                    fontSize = 14.sp,
                    color = bodyColor,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        AuraHaptics.tap(view)
                        showSignOutDialog = false
                        scope.launch {
                            performLocalAccountReset()
                        }
                    }
                ) {
                    Text(
                        text = "确认",
                        color = Color(0xFFEF4444),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("取消", color = bodyColor)
                }
            }
        )
    }

    if (showDeleteAccountDialog) {
        val dangerColor = Color(0xFFEF4444)
        val isConfirmMatched = deleteConfirmText.trim() == "注销"
        val deleteFieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = dangerColor,
            unfocusedBorderColor = cardBorderColor,
            focusedLabelColor = dangerColor,
            unfocusedLabelColor = bodyColor,
            focusedTextColor = titleColor,
            unfocusedTextColor = titleColor
        )
        AlertDialog(
            onDismissRequest = {
                if (!isDeletingAccount) showDeleteAccountDialog = false
            },
            containerColor = auraCardBackgroundColor(isDarkTheme),
            title = {
                Text(
                    text = "二次确认",
                    fontWeight = FontWeight.Bold,
                    color = dangerColor
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "注销后将永久清空所有数据，且无法恢复",
                        fontSize = 14.sp,
                        color = bodyColor,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = deleteConfirmText,
                        onValueChange = {
                            deleteConfirmText = it
                            if (deleteAccountError != null) deleteAccountError = null
                        },
                        placeholder = { Text("请输入“注销”以确认") },
                        singleLine = true,
                        enabled = !isDeletingAccount,
                        shape = RoundedCornerShape(14.dp),
                        colors = deleteFieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (deleteAccountError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = deleteAccountError.orEmpty(),
                            fontSize = 12.sp,
                            color = dangerColor
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = isConfirmMatched && !isDeletingAccount,
                    onClick = {
                        if (!isConfirmMatched || isDeletingAccount) return@TextButton
                        AuraHaptics.heavy(view)
                        keyboardController?.hide()
                        isDeletingAccount = true
                        deleteAccountError = null
                        scope.launch {
                            try {
                                val result = AuraCloudAccountManager.deleteAccount(context)
                                if (result.isSuccess) {
                                    showDeleteAccountDialog = false
                                    deleteConfirmText = ""
                                    deleteAccountError = null
                                    Toast.makeText(context, "账号已永久注销", Toast.LENGTH_SHORT).show()
                                    performLocalAccountReset()
                                } else {
                                    val errMsg = result.exceptionOrNull()?.message ?: "注销失败，请稍后重试"
                                    deleteAccountError = errMsg
                                    Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                if (e is CancellationException) throw e
                                val errMsg = e.localizedMessage ?: "网络异常，注销已中止"
                                deleteAccountError = errMsg
                                Toast.makeText(context, errMsg, Toast.LENGTH_SHORT).show()
                            } finally {
                                isDeletingAccount = false
                            }
                        }
                    }
                ) {
                    if (isDeletingAccount) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = dangerColor,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "注销中...",
                            color = dangerColor,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "确认注销",
                            color = dangerColor.copy(alpha = if (isConfirmMatched) 1f else 0.38f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeletingAccount,
                    onClick = { showDeleteAccountDialog = false }
                ) {
                    Text("取消", color = bodyColor)
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(pageBgColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 40.dp)
                    .padding(top = 10.dp, bottom = 8.dp)
            ) {
                Text(
                    text = "账号设定",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = AuraCardShape,
                color = cardBgColor,
                border = BorderStroke(0.8.dp, cardBorderColor),
                shadowElevation = 0.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // 1. 账号区块
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                        Text(
                            text = "账号",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = bodyColor
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = cloudSession.email.ifBlank { "未知邮箱" },
                            fontSize = 16.sp,
                            fontWeight = FontWeight(450),
                            color = titleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    HorizontalDivider(
                        thickness = 0.75.dp,
                        color = dividerColor
                    )

                    // 2. 密码区块（默认掩码，点击整行切换显隐）
                    val passwordInteractionSource = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = passwordInteractionSource,
                                indication = null
                            ) {
                                passwordVisible = !passwordVisible
                            }
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "密码",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = bodyColor
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (!passwordVisible) "••••••••" else "已由云端加密托管（可在下方修改密码）",
                                fontSize = if (!passwordVisible) 16.sp else 13.sp,
                                fontWeight = FontWeight(450),
                                color = if (passwordVisible) bodyColor else titleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = 0.75.dp,
                        color = dividerColor
                    )

                    // 3. 同步时间区块（左侧相对时间 + 右侧小号绿色圆形刷新按钮）
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "同步时间",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = bodyColor
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = AuraCloudAccountManager.formatRelativeSyncTime(cloudSession.lastSyncAt),
                                fontSize = 16.sp,
                                fontWeight = FontWeight(450),
                                color = titleColor
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = if (isSyncing) 0.72f else 1f))
                                .clickable(enabled = !isSyncing && !isUpdatingPassword && !isDeletingAccount) {
                                    AuraHaptics.tap(view)
                                    isSyncing = true
                                    scope.launch {
                                        try {
                                            val syncResult = onSyncNow()
                                            if (syncResult.isSuccess) {
                                                Toast.makeText(context, syncResult.getOrNull() ?: "云端同步完成", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    syncResult.exceptionOrNull()?.message ?: "同步失败，请稍后重试",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        } catch (e: Exception) {
                                            if (e is CancellationException) throw e
                                            Toast.makeText(context, e.localizedMessage ?: "同步异常，请稍后重试", Toast.LENGTH_SHORT).show()
                                        } finally {
                                            isSyncing = false
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = if (isSyncing) "正在同步" else "立即同步",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer {
                                        rotationZ = syncRotationState?.value ?: 0f
                                    }
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = 0.75.dp,
                        color = dividerColor
                    )

                    // 4. 修改密码区块
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSyncing && !isUpdatingPassword && !isDeletingAccount) {
                                newPwdInput = ""
                                confirmPwdInput = ""
                                newPwdVisible = false
                                confirmPwdVisible = false
                                changePwdError = null
                                showChangePasswordDialog = true
                            }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "修改密码",
                            fontSize = 16.sp,
                            fontWeight = FontWeight(450),
                            color = accentColor.copy(alpha = if (isSyncing || isDeletingAccount) 0.5f else 1f)
                        )
                    }

                    HorizontalDivider(
                        thickness = 0.75.dp,
                        color = dividerColor
                    )

                    // 5. 注销账号区块
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSyncing && !isUpdatingPassword && !isDeletingAccount) {
                                deleteConfirmText = ""
                                deleteAccountError = null
                                showDeleteAccountDialog = true
                            }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "注销账号",
                            fontSize = 16.sp,
                            fontWeight = FontWeight(450),
                            color = Color(0xFFEF4444).copy(alpha = if (isSyncing || isDeletingAccount) 0.5f else 1f)
                        )
                    }

                    HorizontalDivider(
                        thickness = 0.75.dp,
                        color = dividerColor
                    )

                    // 6. 退出登录区块
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSyncing && !isUpdatingPassword && !isDeletingAccount) {
                                showSignOutDialog = true
                            }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "退出登录",
                            fontSize = 16.sp,
                            fontWeight = FontWeight(450),
                            color = titleColor.copy(alpha = if (isSyncing || isDeletingAccount) 0.5f else 1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}


// =========================================================================================
// 🎨 [Aura 物理果冻动力学实验场：AuraJellyPlayground]
// =========================================================================================

/**
 * 🌌 [Aura 物理果冻动力学常量配置中心]
 * 集中归拢粒子游乐场的弹性形变、力场排斥、阻尼与边界碰撞等所有物理参数。
 */
private object AuraPlaygroundPhysicsConfig {
    // 1. 弹性形变 (胡克定律弹簧模型)
    const val SPRING_STIFFNESS = 160f        // 弹簧劲度系数 (k)
    const val SPRING_DAMPING = 14f           // 阻尼系数 (c)
    const val SQUASH_SCALE_COMPRESS = 0.52f  // 碰壁挤压时的压缩尺度
    const val SQUASH_SCALE_STRETCH = 1.48f   // 碰壁挤压时的拉伸尺度
    const val SQUASH_VELOCITY = 4f           // 挤压形变回弹速度

    // 2. 斥力与切向导流力场（严格仅保留头像自身同心圆，无任何上方虚位力场）
    const val AVATAR_REPEL_ACCEL = 2600f     // 头像自身圆形边界最大排斥加速度
    const val AVATAR_TANGENT_FACTOR = 0.75f  // 流体力学切向导流加速度系数 (顺滑绕流避让)
    const val AVATAR_RESTITUTION = 0.5f      // 头像硬边界法向弹性反弹系数 (杜绝表面死平衡堆积)

    // 3. 摩擦阻尼与保活
    const val VELOCITY_FRICTION = 0.996f     // 粒子自然漂移空气阻尼
    const val MIN_SPEED_DP = 20f             // 微动保活最低速度 (dp/s)

    // 4. 边界碰撞与可视活动边界
    const val WALL_RESTITUTION = 0.88f       // 边框碰撞动能保留系数 (反弹衰减)

    // 5. 残影拖影 (Motion Trail)
    const val TRAIL_MIN_DIST_SQ = 4f         // 触发新残影记录的位移平方差阈值 (px^2)
    const val MAX_TRAIL_COUNT = 4            // 历史残影最大留存数量
    const val TRAIL_ALPHA_FACTOR = 0.36f     // 残影基础透明度衰减系数
    const val TRAIL_SCALE_START = 0.65f      // 残影最小初始缩放比例
    const val TRAIL_SCALE_STEP = 0.35f       // 残影梯级缩放增量

    // 6. 尺寸与圆角安全限制
    const val SCALE_MIN = 0.35f              // 最小形变缩放比
    const val SCALE_MAX = 2.2f               // 最大形变缩放比
    const val CORNER_RATIO_MIN = 0.4f        // 圆角最小自适应比
    const val CORNER_RATIO_MAX = 1.8f        // 圆角最大自适应比

    // 7. 几何间隙配置 (dp)
    const val FORCEFIELD_MARGIN_DP = 36f     // 头像周围同心圆缓冲外圈 默认32(dp)
    const val HARD_MARGIN_DP = 8f            // 物理硬边界紧贴间距 (dp)

    // 8. 粒子间轻触碰撞配置
    const val PARTICLE_RESTITUTION = 0.78f   // 粒子间柔和弹性恢复系数（略低于壁面 0.88f，轻盈不狂躁）
    const val MAX_SPEED_DP = 135f            // 最高速度柔和上限，防止多球连环挤压飞出 (dp/s)

    // 9. 头像聚能冲击波配置
    const val SHOCKWAVE_RED_MARGIN_DP = 64f          // 红圈检测外延半径（覆盖头像与昵称热区）
    const val SHOCKWAVE_BLUE_MARGIN_DP = 158f        // 蓝圈覆盖外延半径（覆盖设置页上半屏）
    const val SHOCKWAVE_TRIGGER_COUNT = 3            // 触发人数阈值（红圈内 > 3 个粒子时引爆）
    const val SHOCKWAVE_MAX_SPEED_DP = 460f          // 冲击波中心最大击退初速度 (dp/s)
    const val SHOCKWAVE_OVERSPEED_FRICTION = 0.968f  // 超速段空气阻尼
    const val SHOCKWAVE_COOLDOWN_SEC = 1.25f         // 冲击波触发冷却时间 (s)
    const val SHOCKWAVE_RIPPLE_DURATION_SEC = 0.48f  // 波纹扩散时长 (s)
}

/**
 * 🌟 [Aura 21.0 粒子系统核心类型定义]
 * 涵盖 Aura 基础基因果冻方块与 5 位专属伙伴彩蛋：Google、Gemini、Antigravity、GitHub、Android Studio
 */
enum class ParticleType {
    REGULAR,
    GOOGLE,
    GEMINI,
    ANTIGRAVITY,
    GITHUB,
    ANDROID_STUDIO
}

private class AuraJellyParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val sizePx: Float,
    val cornerRadiusPx: Float,
    var color: Color,
    val baseAlpha: Float,
    var scaleX: Float = 1f,
    var scaleY: Float = 1f,
    var scaleVelX: Float = 0f,
    var scaleVelY: Float = 0f,
    val particleType: ParticleType = ParticleType.REGULAR,
    var spawnDelaySec: Float = 0f,
    var spawnAlpha: Float = 0f
) {
    // 🌟 定长 FloatArray 复用残影历史坐标，彻底消灭每秒上万次 Offset 临时小对象分配
    val historyX = FloatArray(AuraPlaygroundPhysicsConfig.MAX_TRAIL_COUNT)
    val historyY = FloatArray(AuraPlaygroundPhysicsConfig.MAX_TRAIL_COUNT)
    var historyCount: Int = 0

    fun addHistory(newX: Float, newY: Float) {
        val max = AuraPlaygroundPhysicsConfig.MAX_TRAIL_COUNT
        if (historyCount < max) {
            historyX[historyCount] = newX
            historyY[historyCount] = newY
            historyCount++
        } else {
            for (i in 0 until max - 1) {
                historyX[i] = historyX[i + 1]
                historyY[i] = historyY[i + 1]
            }
            historyX[max - 1] = newX
            historyY[max - 1] = newY
        }
    }
}

/**
 * 🌌 [进程级粒子游乐场内存缓存]
 * 跨 Tab 销毁重建或进入子页时保持粒子位置、速度、形变与拖尾历史原地定格；
 * 仅在关闭「氛围特效」开关或进程销毁时清空重置。
 */
private object AuraPlaygroundStateCache {
    var cachedParticles: List<AuraJellyParticle>? = null
    var isInitialized: Boolean = false
    var cachedPartnerBitmaps: List<ImageBitmap?>? = null
}

internal fun clearAuraPlaygroundCache() {
    AuraPlaygroundStateCache.cachedParticles = null
    AuraPlaygroundStateCache.isInitialized = false
}

@Composable
fun AuraJellyPlayground(
    isPageVisible: Boolean = true,
    avatarCollisionState: FloatArray? = null,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val context = LocalContext.current
    val isDarkTheme = LocalIsDarkTheme.current

    // 🌟 提前预缓存密度转换像素值，杜绝物理帧内高频调用 dp.toPx()
    val forcefieldMargin = with(density) { AuraPlaygroundPhysicsConfig.FORCEFIELD_MARGIN_DP.dp.toPx() }
    val minSpeed = with(density) { AuraPlaygroundPhysicsConfig.MIN_SPEED_DP.dp.toPx() }
    val maxSpeed = with(density) { AuraPlaygroundPhysicsConfig.MAX_SPEED_DP.dp.toPx() }
    val hardMarginPx = with(density) { AuraPlaygroundPhysicsConfig.HARD_MARGIN_DP.dp.toPx() }
    val redMarginPx = with(density) { AuraPlaygroundPhysicsConfig.SHOCKWAVE_RED_MARGIN_DP.dp.toPx() }
    val blueMarginPx = with(density) { AuraPlaygroundPhysicsConfig.SHOCKWAVE_BLUE_MARGIN_DP.dp.toPx() }
    val shockwaveMaxSpeedPx = with(density) { AuraPlaygroundPhysicsConfig.SHOCKWAVE_MAX_SPEED_DP.dp.toPx() }
    val statusBarTopPx = WindowInsets.statusBars.getTop(density).toFloat()
    val defaultAvatarOffsetYPx = with(density) { 140.dp.toPx() }
    val defaultAvatarRadiusPx = with(density) { 56.dp.toPx() }
    val spawnBufferPx = with(density) { 12.dp.toPx() }
    val minEdgeMarginPx = with(density) { 16.dp.toPx() }

    val rippleColor = if (isDarkTheme) Color(0xFF7DD3FC) else Color(0xFF007AFF)
    val rippleOuterStroke = remember(density) { Stroke(width = with(density) { 2.dp.toPx() }) }
    val rippleInnerStroke = remember(density) { Stroke(width = with(density) { 12.dp.toPx() }) }

    // 🌟 提取 5 位专属伙伴图标（Google、Gemini、Antigravity、GitHub、Android Studio），优先复用进程级缓存位图，消除跨 Tab 重建时的重复栅格化开销
    val partnerBitmaps = remember(context) {
        AuraPlaygroundStateCache.cachedPartnerBitmaps ?: run {
            fun rasterizeVector(resId: Int): ImageBitmap? {
                val drawable = ContextCompat.getDrawable(context, resId) ?: return null
                val sizePx = 96
                val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(bitmap)
                drawable.setBounds(0, 0, sizePx, sizePx)
                drawable.draw(canvas)
                return bitmap.asImageBitmap()
            }
            listOf(
                rasterizeVector(R.drawable.google_logo),
                rasterizeVector(R.drawable.ic_gemini_color),
                rasterizeVector(R.drawable.ic_antigravity),
                rasterizeVector(R.drawable.ic_particle_github),
                rasterizeVector(R.drawable.ic_particle_android_studio)
            ).also {
                AuraPlaygroundStateCache.cachedPartnerBitmaps = it
            }
        }
    }
    val googleBitmap = partnerBitmaps[0]
    val geminiBitmap = partnerBitmaps[1]
    val antigravityBitmap = partnerBitmaps[2]
    val githubBitmap = partnerBitmaps[3]
    val androidStudioBitmap = partnerBitmaps[4]

    // 浅色日间模式：质感沉稳深灰 Color(0xFF24292F)；深色沉浸模式：浅银灰纯白 Color(0xFFF0F6FC)
    val githubTintColor = if (isDarkTheme) Color(0xFFF0F6FC) else Color(0xFF24292F)
    val githubColorFilter = remember(githubTintColor) { ColorFilter.tint(githubTintColor) }
    val githubAlpha = if (isDarkTheme) 0.55f else 0.38f // 浅色 0.38f 低调通透，深色 0.55f 银辉漫游

    var canvasSize by remember { mutableStateOf(Size.Zero) }

    // 🌟 挂接 Lifecycle 生命周期感知：退后台/锁屏自动暂停物理帧循环，杜绝耗电发热
    val lifecycleOwner = LocalLifecycleOwner.current
    var isLifecycleResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isLifecycleResumed = true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> isLifecycleResumed = false
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    val isResumed = isLifecycleResumed && isPageVisible

    // 初始化微粒矩阵：优先复用进程级缓存实例，仅当缓存为空时新建 16 颗粒子并写入缓存
    val neutralParticleColor = if (isDarkTheme) Color(0xFFA8B0BE) else Color(0xFF666D7A)
    val particles = remember {
        AuraPlaygroundStateCache.cachedParticles ?: run {
            val colors = listOf(
                Color(0xFF34C759), // Aura 绿
                Color(0xFF007AFF), // Aura 蓝
                neutralParticleColor, // 主题自适应中性灰
                neutralParticleColor  // 主题自适应中性灰
            )
            // 1. 常规 11 个圆角方块
            val regularList = List(11) { index ->
                val sizeDp = 11f + (index * 7 % 14) // 11dp ~ 24dp
                val sizePx = with(density) { sizeDp.dp.toPx() }
                val color = when (index) {
                    2 -> Color(0xFFFFCC00)  // 明黄色
                    6 -> Color(0xFFFF3B30)  // 正红色
                    10 -> Color(0xFFFF9500) // 活力橙
                    else -> colors[index % colors.size]
                }
                val baseAlpha = 0.62f + (index * 13 % 17) / 100f // 0.62f ~ 0.78f
                // 初始自然漂移速度 (30dp/s ~ 65dp/s)
                val angle = (index * 27.7f) * (kotlin.math.PI.toFloat() / 180f)
                val speed = with(density) { (30f + (index * 9 % 35)).dp.toPx() }
                AuraJellyParticle(
                    x = 0f,
                    y = 0f,
                    vx = kotlin.math.cos(angle) * speed,
                    vy = kotlin.math.sin(angle) * speed,
                    sizePx = sizePx,
                    cornerRadiusPx = sizePx * 0.28f,
                    color = color,
                    baseAlpha = baseAlpha,
                    particleType = ParticleType.REGULAR
                )
            }

            // 2. 🌟 必定生成且仅生成 5 个特殊的专属伙伴彩蛋粒子 (Google, Gemini, Antigravity, GitHub, Android Studio 各一个)
            val easterEggTypes = listOf(
                ParticleType.GOOGLE,
                ParticleType.GEMINI,
                ParticleType.ANTIGRAVITY,
                ParticleType.GITHUB,
                ParticleType.ANDROID_STUDIO
            )

            val easterEggList = easterEggTypes.mapIndexed { index, type ->
                val sizeDp = 27f
                val sizePx = with(density) { sizeDp.dp.toPx() }
                val baseAlpha = when (type) {
                    ParticleType.GITHUB -> 0.40f
                    ParticleType.ANDROID_STUDIO -> 0.85f
                    else -> 0.82f
                }
                val angle = ((index + 1) * 88.5f) * (kotlin.math.PI.toFloat() / 180f)
                val speed = with(density) { 36.dp.toPx() }
                AuraJellyParticle(
                    x = 0f,
                    y = 0f,
                    vx = kotlin.math.cos(angle) * speed,
                    vy = kotlin.math.sin(angle) * speed,
                    sizePx = sizePx,
                    cornerRadiusPx = sizePx * 0.28f,
                    color = Color.White,
                    baseAlpha = baseAlpha,
                    particleType = type
                )
            }

            (regularList + easterEggList).also {
                AuraPlaygroundStateCache.cachedParticles = it
            }
        }
    }

    LaunchedEffect(isDarkTheme) {
        val targetNeutral = if (isDarkTheme) Color(0xFFA8B0BE) else Color(0xFF666D7A)
        for (i in 0 until minOf(11, particles.size)) {
            if (i != 2 && i != 6 && i != 10 && (i % 4 == 2 || i % 4 == 3)) {
                particles[i].color = targetNeutral
            }
        }
    }

    var frameTick by remember { mutableLongStateOf(0L) }
    var rippleProgress by remember { mutableFloatStateOf(-1f) }

    // 独立 60fps/120fps 物理帧动画协程（绑定 isResumed 生命周期，退后台或进入子页即刻休眠）
    LaunchedEffect(canvasSize, isResumed) {
        if (!isResumed) return@LaunchedEffect
        if (canvasSize.width <= 0f || canvasSize.height <= 0f) return@LaunchedEffect

        val w = canvasSize.width
        val h = canvasSize.height
        val effectiveHeight = h

        // 初次基于红圈排除区之外全屏随机生成 + 随机初始运动方向；复用缓存时按当前画布边界兜底钳制
        if (!AuraPlaygroundStateCache.isInitialized) {
            val hasInitialAvatar = avatarCollisionState != null && avatarCollisionState.size >= 3 && avatarCollisionState[2] > 0f
            val avatarCenterX = if (hasInitialAvatar) avatarCollisionState!![0] else w * 0.5f
            val avatarCenterY = if (hasInitialAvatar) avatarCollisionState!![1] else statusBarTopPx + defaultAvatarOffsetYPx
            val avatarRadius = if (hasInitialAvatar) avatarCollisionState!![2] else defaultAvatarRadiusPx

            for (i in 0 until particles.size) {
                val p = particles[i]
                val exclusionRadius = avatarRadius + redMarginPx + p.sizePx * 0.5f + spawnBufferPx
                val exclusionRadiusSq = exclusionRadius * exclusionRadius
                val edgeMargin = p.sizePx.coerceAtLeast(minEdgeMarginPx)
                val minX = edgeMargin
                val maxX = (w - edgeMargin).coerceAtLeast(minX + 1f)
                val minY = edgeMargin
                val maxY = (effectiveHeight - edgeMargin).coerceAtLeast(minY + 1f)

                var placed = false
                for (attempt in 0 until 40) {
                    val rx = minX + kotlin.random.Random.nextFloat() * (maxX - minX)
                    val ry = minY + kotlin.random.Random.nextFloat() * (maxY - minY)
                    val dxA = rx - avatarCenterX
                    val dyA = ry - avatarCenterY
                    if (dxA * dxA + dyA * dyA <= exclusionRadiusSq) continue

                    var overlapsPrev = false
                    for (j in 0 until i) {
                        val prev = particles[j]
                        val minPairDist = (p.sizePx + prev.sizePx) * 0.6f
                        val pdx = rx - prev.x
                        val pdy = ry - prev.y
                        if (pdx * pdx + pdy * pdy <= minPairDist * minPairDist) {
                            overlapsPrev = true
                            break
                        }
                    }
                    if (!overlapsPrev) {
                        p.x = rx
                        p.y = ry
                        placed = true
                        break
                    }
                }

                if (!placed) {
                    val fallbackAngle = (i.toFloat() / particles.size) * 2f * kotlin.math.PI.toFloat()
                    val fallbackRadius = exclusionRadius + p.sizePx * 0.5f
                    p.x = (avatarCenterX + kotlin.math.cos(fallbackAngle) * fallbackRadius).coerceIn(minX, maxX)
                    p.y = (avatarCenterY + kotlin.math.sin(fallbackAngle) * fallbackRadius).coerceIn(minY, maxY)
                }

                val speed = kotlin.math.hypot(p.vx, p.vy)
                val randomDir = kotlin.random.Random.nextFloat() * 2f * kotlin.math.PI.toFloat()
                p.vx = kotlin.math.cos(randomDir) * speed
                p.vy = kotlin.math.sin(randomDir) * speed
                p.spawnDelaySec = i * 0.09f
                p.spawnAlpha = 0f
            }
            AuraPlaygroundStateCache.isInitialized = true
        } else {
            particles.forEach { p ->
                val half = p.sizePx * 0.5f
                val maxX = (w - half).coerceAtLeast(half)
                val maxY = (effectiveHeight - half).coerceAtLeast(half)
                p.x = p.x.coerceIn(half, maxX)
                p.y = p.y.coerceIn(half, maxY)
            }
        }

        var lastFrameNanos = 0L
        var shockwaveCooldown = 0f

        while (isResumed) {
            withFrameNanos { now ->
                if (lastFrameNanos == 0L) {
                    lastFrameNanos = now
                    return@withFrameNanos
                }
                val rawDt = (now - lastFrameNanos) / 1_000_000_000f
                lastFrameNanos = now
                val dt = rawDt.coerceIn(0.001f, 0.033f)

                val hasAvatarCollision = avatarCollisionState != null && avatarCollisionState.size >= 3 && avatarCollisionState[2] > 0f
                val currentAvatarCenterX = if (hasAvatarCollision) avatarCollisionState!![0] else 0f
                val currentAvatarCenterY = if (hasAvatarCollision) avatarCollisionState!![1] else 0f
                val currentAvatarRadius = if (hasAvatarCollision) avatarCollisionState!![2] else 0f

                val currentForcefieldRadius = currentAvatarRadius + forcefieldMargin
                val hardBoundary = currentAvatarRadius + hardMarginPx
                val avatarRepelAccel = AuraPlaygroundPhysicsConfig.AVATAR_REPEL_ACCEL
                val tangentFactor = AuraPlaygroundPhysicsConfig.AVATAR_TANGENT_FACTOR
                val restitutionFactor = 1f + AuraPlaygroundPhysicsConfig.AVATAR_RESTITUTION

                val count = particles.size
                val frameFriction = Math.pow(
                    AuraPlaygroundPhysicsConfig.VELOCITY_FRICTION.toDouble(),
                    (dt * 60f).toDouble()
                ).toFloat()
                val overspeedFriction = Math.pow(
                    AuraPlaygroundPhysicsConfig.SHOCKWAVE_OVERSPEED_FRICTION.toDouble(),
                    (dt * 60f).toDouble()
                ).toFloat()

                // 阶段 A1：遍历所有粒子，完成错峰进场门控、形变阻尼与头像热区排斥力场
                for (i in 0 until count) {
                    val p = particles[i]

                    if (p.spawnDelaySec > 0f) {
                        p.spawnDelaySec = (p.spawnDelaySec - dt).coerceAtLeast(0f)
                        if (p.spawnDelaySec > 0f) continue
                    }
                    if (p.spawnAlpha < 1f) {
                        p.spawnAlpha = (p.spawnAlpha + dt / 0.32f).coerceAtMost(1f)
                    }

                    // 1. 弹簧 Q 弹恢复力 (Squash & Stretch Restoring Force)
                    val dScaleX = -AuraPlaygroundPhysicsConfig.SPRING_STIFFNESS * (p.scaleX - 1f) - AuraPlaygroundPhysicsConfig.SPRING_DAMPING * p.scaleVelX
                    val dScaleY = -AuraPlaygroundPhysicsConfig.SPRING_STIFFNESS * (p.scaleY - 1f) - AuraPlaygroundPhysicsConfig.SPRING_DAMPING * p.scaleVelY
                    p.scaleVelX += dScaleX * dt
                    p.scaleVelY += dScaleY * dt
                    p.scaleX += p.scaleVelX * dt
                    p.scaleY += p.scaleVelY * dt

                    // 2. 真实圆形头像自身排斥力场（仅当头像可见时启用，避免撞击空气）
                    if (hasAvatarCollision) {
                        val dxAvatar = p.x - currentAvatarCenterX
                        val dyAvatar = p.y - currentAvatarCenterY
                        val distance = kotlin.math.hypot(dxAvatar, dyAvatar).coerceAtLeast(0.1f)

                        if (distance < currentForcefieldRadius) {
                            val penetration = 1f - distance / currentForcefieldRadius
                            val repelAccel = avatarRepelAccel * penetration * penetration
                            val nx = dxAvatar / distance
                            val ny = dyAvatar / distance

                            val tangentSign = if (dxAvatar >= 0f) 1f else -1f
                            val tx = -ny * tangentSign
                            val ty = nx * tangentSign
                            val dtAccel = repelAccel * dt

                            p.vx += (nx + tx * tangentFactor) * dtAccel
                            p.vy += (ny + ty * tangentFactor) * dtAccel

                            if (distance < hardBoundary) {
                                p.x = currentAvatarCenterX + nx * hardBoundary
                                p.y = currentAvatarCenterY + ny * hardBoundary

                                val vNormal = p.vx * nx + p.vy * ny
                                if (vNormal < 0f) {
                                    p.vx -= restitutionFactor * vNormal * nx
                                    p.vy -= restitutionFactor * vNormal * ny
                                }
                            }
                        }
                    }
                }

                // 2.5 头像聚能冲击波：红圈计数 -> 蓝圈距离衰减径向击退
                if (hasAvatarCollision) {
                    if (shockwaveCooldown > 0f) {
                        shockwaveCooldown = (shockwaveCooldown - dt).coerceAtLeast(0f)
                    }
                    if (rippleProgress >= 0f) {
                        rippleProgress += dt / AuraPlaygroundPhysicsConfig.SHOCKWAVE_RIPPLE_DURATION_SEC
                        if (rippleProgress > 1f) {
                            rippleProgress = -1f
                        }
                    }
                    if (shockwaveCooldown <= 0f) {
                        val redZoneRadius = currentAvatarRadius + redMarginPx
                        val redZoneRadiusSq = redZoneRadius * redZoneRadius
                        var redZoneCount = 0
                        for (i in 0 until count) {
                            val p = particles[i]
                            if (p.spawnDelaySec > 0f) continue
                            val dx = p.x - currentAvatarCenterX
                            val dy = p.y - currentAvatarCenterY
                            if (dx * dx + dy * dy < redZoneRadiusSq) {
                                redZoneCount++
                            }
                        }
                        if (redZoneCount > AuraPlaygroundPhysicsConfig.SHOCKWAVE_TRIGGER_COUNT) {
                            shockwaveCooldown = AuraPlaygroundPhysicsConfig.SHOCKWAVE_COOLDOWN_SEC
                            rippleProgress = 0f
                            val blueZoneRadius = currentAvatarRadius + blueMarginPx
                            for (i in 0 until count) {
                                val p = particles[i]
                                if (p.spawnDelaySec > 0f) continue
                                val dx = p.x - currentAvatarCenterX
                                val dy = p.y - currentAvatarCenterY
                                val dist = kotlin.math.hypot(dx, dy)
                                if (dist < blueZoneRadius) {
                                    val nx: Float
                                    val ny: Float
                                    if (dist < 0.1f) {
                                        val angle = (i.toFloat() / count) * 2f * kotlin.math.PI.toFloat()
                                        nx = kotlin.math.cos(angle)
                                        ny = kotlin.math.sin(angle)
                                    } else {
                                        nx = dx / dist
                                        ny = dy / dist
                                    }
                                    val proximity = (1f - dist / blueZoneRadius).coerceIn(0f, 1f)
                                    val falloff = 0.25f + 0.75f * proximity * proximity
                                    val targetRadialSpeed = shockwaveMaxSpeedPx * falloff
                                    val currentRadial = p.vx * nx + p.vy * ny
                                    if (currentRadial < targetRadialSpeed) {
                                        val delta = targetRadialSpeed - currentRadial
                                        p.vx += nx * delta
                                        p.vy += ny * delta
                                    }
                                    p.scaleX = 1.24f
                                    p.scaleY = 0.78f
                                }
                            }
                        }
                    }
                } else {
                    shockwaveCooldown = 0f
                    rippleProgress = -1f
                }

                // 阶段 A2：自然阻尼 / 超速阻尼、微动保活、放宽超速上限与位移积分
                for (i in 0 until count) {
                    val p = particles[i]
                    if (p.spawnDelaySec > 0f) continue

                    // 3. 自然阻尼、超速阻尼、微动保活与速度钳制
                    val preSpeed = kotlin.math.sqrt(p.vx * p.vx + p.vy * p.vy)
                    val activeFriction = if (preSpeed > maxSpeed) overspeedFriction else frameFriction
                    p.vx *= activeFriction
                    p.vy *= activeFriction
                    val currentSpeed = kotlin.math.sqrt(p.vx * p.vx + p.vy * p.vy)
                    if (currentSpeed < minSpeed) {
                        val boost = minSpeed / currentSpeed.coerceAtLeast(1f)
                        p.vx *= boost
                        p.vy *= boost
                    } else if (currentSpeed > shockwaveMaxSpeedPx) {
                        val clamp = shockwaveMaxSpeedPx / currentSpeed
                        p.vx *= clamp
                        p.vy *= clamp
                    }

                    // 4. 坐标更新
                    p.x += p.vx * dt
                    p.y += p.vy * dt
                }

                // 阶段 B：两两嵌套循环执行边缘轻触碰撞（位置防粘连分离 + 面积质量加权冲量反弹 + 轻量果冻挤压）
                for (i in 0 until count) {
                    val p1 = particles[i]
                    if (p1.spawnDelaySec > 0f) continue
                    val r1 = p1.sizePx * 0.5f * ((p1.scaleX + p1.scaleY) * 0.5f).coerceIn(0.85f, 1.15f)
                    val m1 = p1.sizePx * p1.sizePx
                    val invM1 = 1f / m1

                    for (j in i + 1 until count) {
                        val p2 = particles[j]
                        if (p2.spawnDelaySec > 0f) continue
                        val r2 = p2.sizePx * 0.5f * ((p2.scaleX + p2.scaleY) * 0.5f).coerceIn(0.85f, 1.15f)
                        val minDist = r1 + r2

                        val dx = p2.x - p1.x
                        val dy = p2.y - p1.y
                        val distSq = dx * dx + dy * dy
                        if (distSq >= minDist * minDist) continue

                        val dist: Float
                        val nx: Float
                        val ny: Float
                        if (distSq < 1e-4f) {
                            dist = 0f
                            nx = 1f
                            ny = 0f
                        } else {
                            dist = kotlin.math.sqrt(distSq)
                            nx = dx / dist
                            ny = dy / dist
                        }
                        val overlap = minDist - dist

                        val m2 = p2.sizePx * p2.sizePx
                        val invM2 = 1f / m2
                        val invMassSum = invM1 + invM2

                        val correction = (overlap / invMassSum) * 0.85f
                        p1.x -= nx * correction * invM1
                        p1.y -= ny * correction * invM1
                        p2.x += nx * correction * invM2
                        p2.y += ny * correction * invM2

                        val rvn = (p2.vx - p1.vx) * nx + (p2.vy - p1.vy) * ny
                        if (rvn < 0f) {
                            val impulse = -(1f + AuraPlaygroundPhysicsConfig.PARTICLE_RESTITUTION) * rvn / invMassSum
                            p1.vx -= impulse * invM1 * nx
                            p1.vy -= impulse * invM1 * ny
                            p2.vx += impulse * invM2 * nx
                            p2.vy += impulse * invM2 * ny

                            if (kotlin.math.abs(nx) >= kotlin.math.abs(ny)) {
                                p1.scaleX = minOf(p1.scaleX, 0.95f)
                                p1.scaleY = maxOf(p1.scaleY, 1.05f)
                                p1.scaleVelX = -2.4f
                                p1.scaleVelY = 2.4f

                                p2.scaleX = minOf(p2.scaleX, 0.95f)
                                p2.scaleY = maxOf(p2.scaleY, 1.05f)
                                p2.scaleVelX = -2.4f
                                p2.scaleVelY = 2.4f
                            } else {
                                p1.scaleY = minOf(p1.scaleY, 0.95f)
                                p1.scaleX = maxOf(p1.scaleX, 1.05f)
                                p1.scaleVelY = -2.4f
                                p1.scaleVelX = 2.4f

                                p2.scaleY = minOf(p2.scaleY, 0.95f)
                                p2.scaleX = maxOf(p2.scaleX, 1.05f)
                                p2.scaleVelY = -2.4f
                                p2.scaleVelX = 2.4f
                            }
                        }
                    }
                }

                // 阶段 C：遍历所有粒子，执行头像硬边界兜底、四壁碰撞反弹与轨迹历史记录
                val hardBoundarySq = hardBoundary * hardBoundary
                for (i in 0 until count) {
                    val p = particles[i]
                    if (p.spawnDelaySec > 0f) continue

                    if (hasAvatarCollision) {
                        val dxAvatar = p.x - currentAvatarCenterX
                        val dyAvatar = p.y - currentAvatarCenterY
                        val distSqAvatar = dxAvatar * dxAvatar + dyAvatar * dyAvatar
                        if (distSqAvatar < hardBoundarySq) {
                            val nx: Float
                            val ny: Float
                            if (distSqAvatar < 1e-4f) {
                                nx = 0f
                                ny = -1f
                            } else {
                                val distAvatar = kotlin.math.sqrt(distSqAvatar)
                                nx = dxAvatar / distAvatar
                                ny = dyAvatar / distAvatar
                            }
                            p.x = currentAvatarCenterX + nx * hardBoundary
                            p.y = currentAvatarCenterY + ny * hardBoundary
                            val vNormal = p.vx * nx + p.vy * ny
                            if (vNormal < 0f) {
                                p.vx -= restitutionFactor * vNormal * nx
                                p.vy -= restitutionFactor * vNormal * ny
                            }
                        }
                    }

                    // 5. 四周边框碰撞反弹与果冻挤压
                    val clampedScaleX = p.scaleX.coerceIn(AuraPlaygroundPhysicsConfig.SCALE_MIN, AuraPlaygroundPhysicsConfig.SCALE_MAX)
                    val clampedScaleY = p.scaleY.coerceIn(AuraPlaygroundPhysicsConfig.SCALE_MIN, AuraPlaygroundPhysicsConfig.SCALE_MAX)
                    val halfW = (p.sizePx * clampedScaleX) / 2f
                    val halfH = (p.sizePx * clampedScaleY) / 2f

                    if (p.x - halfW < 0f) {
                        p.x = halfW
                        p.vx = -p.vx * AuraPlaygroundPhysicsConfig.WALL_RESTITUTION
                        p.scaleX = AuraPlaygroundPhysicsConfig.SQUASH_SCALE_COMPRESS
                        p.scaleY = AuraPlaygroundPhysicsConfig.SQUASH_SCALE_STRETCH
                        p.scaleVelX = AuraPlaygroundPhysicsConfig.SQUASH_VELOCITY
                        p.scaleVelY = -AuraPlaygroundPhysicsConfig.SQUASH_VELOCITY
                    } else if (p.x + halfW > w) {
                        p.x = w - halfW
                        p.vx = -p.vx * AuraPlaygroundPhysicsConfig.WALL_RESTITUTION
                        p.scaleX = AuraPlaygroundPhysicsConfig.SQUASH_SCALE_COMPRESS
                        p.scaleY = AuraPlaygroundPhysicsConfig.SQUASH_SCALE_STRETCH
                        p.scaleVelX = AuraPlaygroundPhysicsConfig.SQUASH_VELOCITY
                        p.scaleVelY = -AuraPlaygroundPhysicsConfig.SQUASH_VELOCITY
                    }

                    if (p.y - halfH < 0f) {
                        p.y = halfH
                        p.vy = -p.vy * AuraPlaygroundPhysicsConfig.WALL_RESTITUTION
                        p.scaleY = AuraPlaygroundPhysicsConfig.SQUASH_SCALE_COMPRESS
                        p.scaleX = AuraPlaygroundPhysicsConfig.SQUASH_SCALE_STRETCH
                        p.scaleVelY = AuraPlaygroundPhysicsConfig.SQUASH_VELOCITY
                        p.scaleVelX = -AuraPlaygroundPhysicsConfig.SQUASH_VELOCITY
                    } else if (p.y + halfH > effectiveHeight) {
                        p.y = effectiveHeight - halfH
                        p.vy = -p.vy * AuraPlaygroundPhysicsConfig.WALL_RESTITUTION
                        p.scaleY = AuraPlaygroundPhysicsConfig.SQUASH_SCALE_COMPRESS
                        p.scaleX = AuraPlaygroundPhysicsConfig.SQUASH_SCALE_STRETCH
                        p.scaleVelY = AuraPlaygroundPhysicsConfig.SQUASH_VELOCITY
                        p.scaleVelX = -AuraPlaygroundPhysicsConfig.SQUASH_VELOCITY
                    }

                    // 7. 丝滑残影历史队列记录 (Motion Trail, 零对象分配)
                    if (p.historyCount == 0) {
                        p.addHistory(p.x, p.y)
                    } else {
                        val lastX = p.historyX[p.historyCount - 1]
                        val lastY = p.historyY[p.historyCount - 1]
                        val moveDistSq = (p.x - lastX) * (p.x - lastX) + (p.y - lastY) * (p.y - lastY)
                        if (moveDistSq >= AuraPlaygroundPhysicsConfig.TRAIL_MIN_DIST_SQ) {
                            p.addHistory(p.x, p.y)
                        }
                    }
                }

                frameTick++
            }
        }
    }

    if (!isPageVisible) return

    // 纯渲染画布：完全无任何 pointerInput 或交互监听，对触控绝对透明（Zero-Interference）
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { size ->
                canvasSize = Size(size.width.toFloat(), size.height.toFloat())
            }
    ) {
        if (canvasSize.width <= 0f || canvasSize.height <= 0f) return@Canvas
        val _tick = frameTick
        val effectiveHeight = canvasSize.height

        val activeRipple = rippleProgress
        if (activeRipple in 0f..1f) {
            if (avatarCollisionState != null && avatarCollisionState.size >= 3 && avatarCollisionState[2] > 0f) {
                val avatarCenter = Offset(avatarCollisionState[0], avatarCollisionState[1])
                val startRadius = avatarCollisionState[2]
                val endRadius = startRadius + blueMarginPx
                val rippleRadius = startRadius + (endRadius - startRadius) * activeRipple
                val fade = (1f - activeRipple).coerceIn(0f, 1f)
                val innerGlowAlpha = (if (isDarkTheme) 0.22f else 0.16f) * fade * fade
                val outerStrokeAlpha = (if (isDarkTheme) 0.55f else 0.42f) * fade
                drawCircle(
                    color = rippleColor,
                    radius = rippleRadius,
                    center = avatarCenter,
                    alpha = innerGlowAlpha,
                    style = rippleInnerStroke
                )
                drawCircle(
                    color = rippleColor,
                    radius = rippleRadius,
                    center = avatarCenter,
                    alpha = outerStrokeAlpha,
                    style = rippleOuterStroke
                )
            }
        }

        for (p in particles) {
            if (p.spawnDelaySec > 0f || p.spawnAlpha <= 0.001f) continue
            val iconBitmap = when (p.particleType) {
                ParticleType.GOOGLE -> googleBitmap
                ParticleType.GEMINI -> geminiBitmap
                ParticleType.ANTIGRAVITY -> antigravityBitmap
                ParticleType.GITHUB -> githubBitmap
                ParticleType.ANDROID_STUDIO -> androidStudioBitmap
                ParticleType.REGULAR -> null
            }

            val isGithub = p.particleType == ParticleType.GITHUB
            val activeFilter = if (isGithub) githubColorFilter else null
            val effectiveAlpha = (if (isGithub) githubAlpha else p.baseAlpha) * p.spawnAlpha

            val hCount = p.historyCount
            for (idx in 0 until hCount) {
                val trailX = p.historyX[idx]
                val trailY = p.historyY[idx]

                if (trailY > effectiveHeight) continue

                val trailFactor = (idx + 1).toFloat() / (hCount + 1)
                val trailAlpha = effectiveAlpha * trailFactor * AuraPlaygroundPhysicsConfig.TRAIL_ALPHA_FACTOR
                val trailScale = AuraPlaygroundPhysicsConfig.TRAIL_SCALE_START + AuraPlaygroundPhysicsConfig.TRAIL_SCALE_STEP * trailFactor
                val trailSize = p.sizePx * trailScale
                val trailCorner = p.cornerRadiusPx * trailScale

                val halfSize = trailSize / 2f
                val drawLeft = trailX - halfSize
                val drawTop = trailY - halfSize

                if (iconBitmap != null) {
                    drawImage(
                        image = iconBitmap,
                        dstOffset = IntOffset(drawLeft.roundToInt(), drawTop.roundToInt()),
                        dstSize = IntSize(trailSize.roundToInt().coerceAtLeast(1), trailSize.roundToInt().coerceAtLeast(1)),
                        alpha = trailAlpha,
                        colorFilter = activeFilter
                    )
                } else {
                    drawRoundRect(
                        color = p.color,
                        topLeft = Offset(drawLeft, drawTop),
                        size = Size(trailSize, trailSize),
                        cornerRadius = CornerRadius(trailCorner, trailCorner),
                        alpha = trailAlpha
                    )
                }
            }

            val clampedScaleX = p.scaleX.coerceIn(AuraPlaygroundPhysicsConfig.SCALE_MIN, AuraPlaygroundPhysicsConfig.SCALE_MAX)
            val clampedScaleY = p.scaleY.coerceIn(AuraPlaygroundPhysicsConfig.SCALE_MIN, AuraPlaygroundPhysicsConfig.SCALE_MAX)
            val spawnScale = 0.70f + 0.30f * p.spawnAlpha
            val currentW = p.sizePx * clampedScaleX * spawnScale
            val currentH = p.sizePx * clampedScaleY * spawnScale
            val corner = p.cornerRadiusPx * ((clampedScaleX + clampedScaleY) / 2f).coerceIn(
                AuraPlaygroundPhysicsConfig.CORNER_RATIO_MIN,
                AuraPlaygroundPhysicsConfig.CORNER_RATIO_MAX
            )

            val entityLeft = p.x - currentW / 2f
            val entityTop = p.y - currentH / 2f

            if (entityTop > effectiveHeight) continue

            if (iconBitmap != null) {
                drawImage(
                    image = iconBitmap,
                    dstOffset = IntOffset(entityLeft.roundToInt(), entityTop.roundToInt()),
                    dstSize = IntSize(currentW.roundToInt().coerceAtLeast(1), currentH.roundToInt().coerceAtLeast(1)),
                    alpha = effectiveAlpha,
                    colorFilter = activeFilter
                )
            } else {
                drawRoundRect(
                    color = p.color,
                    topLeft = Offset(entityLeft, entityTop),
                    size = Size(currentW, currentH),
                    cornerRadius = CornerRadius(corner, corner),
                    alpha = p.baseAlpha * p.spawnAlpha
                )
            }
        }
    }
}
