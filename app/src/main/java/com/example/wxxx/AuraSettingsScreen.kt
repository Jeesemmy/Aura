package com.example.wxxx

/**
 * =========================================================================================
 * ⚙️ Aura 21.0 设置中心与二级全屏交互系统 (AuraSettingsScreen.kt)
 * =========================================================================================
 * 【工程定位】：
 * 本文件承载 Aura 应用的二级配置中心、沉浸式子页面路由系统以及高级动态视效。
 *
 * 【核心系统一览】：
 * 1. 顶部静止涂鸦视差横幅与 112.dp 液态拉丝头像名片（104.dp 宽幅平滑羽化幕布 + 液态吸入前摄动效）
 * 2. 二级全屏子页面路由状态机（应用主题、安全应用锁、照片数量、缓存清理、推广二维码、检查更新）
 * 3. 沉浸式导航底栏联动隐藏机制（onSubScreenChange 驱动外部底栏滑出隐藏）
 * 4. 高清二维码生成与双胶囊操作区（【系统分享】与【保存到相册】对称布局）
 * 5. GitHub API 检查更新与 APK 离线安装拉起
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
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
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
import com.example.wxxx.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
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
 * 🛠️ AuraSettingsScreen - 官方主设置页 (ChatGPT 分组大卡片架构)
 *
 * 架构特点：
 * 1. 沉浸式流体背景：继承 Aura 动态呼吸渐变与果冻方块底层，通透玻璃拟态。
 * 2. 顶部静止涂鸦视差横幅：与 112.dp 液态拉丝头像名片及 104.dp 羽化幕布协同渲染。
 * 3. ChatGPT 风格分组卡片：统一 16.dp 圆角大卡片、0.5.dp 细分割线、统一高度与右向箭头。
 * 4. 二级全屏导航框架：内置平滑水平滑入/滑出动画架构，6 大核心功能专属二级控制台。
 */

data class AuraSettingsItemConfig(
    val id: String,
    val title: String,
    val iconRes: Int? = null,
    val iconVector: ImageVector? = null,
    val subtitle: String? = null,
    val badgeText: String? = null // 💡 状态驱动小灯牌文本（如 "新版本"），为 null 时完全不渲染
)

data class AuraSettingsSectionConfig(
    val title: String,
    val items: List<AuraSettingsItemConfig>
)

private val PROFILE_AVATAR_PATH_KEY = stringPreferencesKey("profile_avatar_path")
private val PROFILE_NICKNAME_KEY = stringPreferencesKey("profile_nickname")
private val UNLOCKED_MEDAL_IDS_KEY = stringPreferencesKey("unlocked_medal_ids")
private val UNLOCKED_MEDAL_DATES_KEY = stringPreferencesKey("unlocked_medal_dates")
private val EQUIPPED_MEDAL_IDS_KEY = stringPreferencesKey("equipped_medal_ids")
private const val LOCAL_MEDAL_EQUIP_PREFS_NAME = "aura_local_medal_equip"
private const val LOCAL_EQUIPPED_MEDAL_IDS_KEY = "equipped_medal_ids"
private val LATEST_MEDAL_KEY_NAME_KEY = stringPreferencesKey("latest_medal_key_name")
private val EXPORTED_MEDAL_KEY_URIS_KEY = stringPreferencesKey("exported_medal_key_uris")
private const val DEFAULT_PROFILE_NICKNAME = "Jeesemmy"
private const val PROFILE_SUBSCREEN_ID = "profile"
private const val MEDALS_SUBSCREEN_ID = "medals"
private const val MEDALS_REDEEM_SUBSCREEN_ID = "medals_redeem"
private const val MEDALS_BACKUP_SUBSCREEN_ID = "medals_backup"
private const val MEDALS_CELEBRATE_SUBSCREEN_ID = "medals_celebrate"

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
private fun rememberProfileAvatarPainter(avatarPath: String?): Painter {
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
    return decodedPainter ?: painterResource(id = R.drawable.avatar)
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
//    - 这是 Aura 21.0 的设置中枢与二级全屏子页面状态机调度容器。
// 2. 它能干什么？
//    - 展示画框数量滑块配置、应用主题切换、生物锁配置入口、清理缓存入口、分享与更新检测；
//    - 监听 activeSubScreenId 路由状态，在进入二级子页面时通过 onSubScreenChange(true) 通知外部隐藏底栏，
//      返回主设置时通过 onSubScreenChange(false) 恢复底栏显示；
//    - 接管物理返回键（BackHandler），优先退出子页面。
// 3. 怎么调整参数？
//    - 若需增加新的设置分组/条目：在 settingsSections 配置列表中添加 AuraSettingsSectionConfig。
//    - 若需调整默认画框数量：修改 currentCount 等参数默认值。
// =========================================================================================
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
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDarkTheme = LocalIsDarkTheme.current
    val view = LocalView.current
    val profileScope = rememberCoroutineScope()

    val profilePrefs by context.dataStore.data.collectAsState(initial = null)
    val avatarPath = profilePrefs?.get(PROFILE_AVATAR_PATH_KEY)?.takeIf { it.isNotBlank() }
    val nickname = profilePrefs?.get(PROFILE_NICKNAME_KEY)?.trim()?.takeIf { it.isNotEmpty() }
        ?: DEFAULT_PROFILE_NICKNAME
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
    val equippedMedalIds = remember(localEquippedMedalIdsState, unlockedMedalIds) {
        if (localEquippedMedalIdsState.isBlank()) {
            emptyList()
        } else {
            localEquippedMedalIdsState.split(",")
                .asSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() && it in unlockedMedalIds }
                .distinct()
                .take(5)
                .toList()
        }
    }
    LaunchedEffect(profilePrefs) {
        val prefsSnapshot = profilePrefs ?: return@LaunchedEffect
        if (prefsSnapshot.contains(EQUIPPED_MEDAL_IDS_KEY)) {
            val legacyRaw = prefsSnapshot[EQUIPPED_MEDAL_IDS_KEY].orEmpty()
            if (!localEquipPrefs.contains(LOCAL_EQUIPPED_MEDAL_IDS_KEY) && legacyRaw.isNotBlank()) {
                localEquipPrefs.edit().putString(LOCAL_EQUIPPED_MEDAL_IDS_KEY, legacyRaw).apply()
                localEquippedMedalIdsState = legacyRaw
            }
            try {
                context.dataStore.edit { prefs ->
                    prefs.remove(EQUIPPED_MEDAL_IDS_KEY)
                }
                android.app.backup.BackupManager(context).dataChanged()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }
    val latestMedalKeyName = profilePrefs?.get(LATEST_MEDAL_KEY_NAME_KEY).orEmpty()
    val onUpdateLatestMedalKeyName: (String) -> Unit = { fileName ->
        val cleaned = fileName.trim()
        if (cleaned.isNotEmpty()) {
            profileScope.launch {
                try {
                    context.dataStore.edit { prefs ->
                        prefs[LATEST_MEDAL_KEY_NAME_KEY] = cleaned
                    }
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                }
            }
        }
    }
    val exportedMedalKeyUrisRaw = profilePrefs?.get(EXPORTED_MEDAL_KEY_URIS_KEY).orEmpty()
    val exportedMedalKeyUris = remember(exportedMedalKeyUrisRaw) {
        exportedMedalKeyUrisRaw.split('\n')
            .asSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .toList()
    }
    val onUpdateExportedMedalKeyUris: (List<String>) -> Unit = { uris ->
        val cleaned = uris.asSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .toList()
        profileScope.launch {
            try {
                context.dataStore.edit { prefs ->
                    prefs[EXPORTED_MEDAL_KEY_URIS_KEY] = cleaned.joinToString("\n")
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }
    val onToggleEquipMedal: (String) -> Unit = { medalId ->
        if (medalId in unlockedMedalIds) {
            val current = (localEquipPrefs.getString(LOCAL_EQUIPPED_MEDAL_IDS_KEY, "") ?: "")
                .split(",")
                .asSequence()
                .map { it.trim() }
                .filter { it.isNotEmpty() && it in unlockedMedalIds }
                .distinct()
                .take(5)
                .toMutableList()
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
    val latestAvatarPath by rememberUpdatedState(avatarPath)

    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        MainActivity.skipNextBackgroundLock = false
        if (uri != null) {
            val previousPath = latestAvatarPath
            profileScope.launch {
                val newPath = saveCustomAvatarFromUri(context, uri, previousPath)
                if (newPath != null) {
                    context.dataStore.edit { prefs ->
                        prefs[PROFILE_AVATAR_PATH_KEY] = newPath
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

    // 🌟 路由栈（SnapshotStateList<String> + listSaver 状态持久化）集中管理子页面层级与转场状态机
    val subScreenBackStack = rememberSaveable(
        saver = listSaver(
            save = { it.toList() },
            restore = { it.toMutableStateList() }
        )
    ) { mutableStateListOf<String>() }
    var isForwardTransition by remember { mutableStateOf(true) }
    var lastItemClickTime by remember { mutableLongStateOf(0L) }
    val activeSubScreenId = subScreenBackStack.lastOrNull()
    val isProfileOpen = activeSubScreenId == PROFILE_SUBSCREEN_ID

    val heroProgress by animateFloatAsState(
        targetValue = if (isProfileOpen) 1f else 0f,
        animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing),
        label = "profileHeroProgress"
    )
    val cameraBadgeScale by animateFloatAsState(
        targetValue = if (isProfileOpen) 1f else 0f,
        animationSpec = if (isProfileOpen) {
            tween(durationMillis = 220, delayMillis = 110, easing = FastOutSlowInEasing)
        } else {
            tween(durationMillis = 120, delayMillis = 0, easing = FastOutSlowInEasing)
        },
        label = "profileCameraBadgeScale"
    )

    // 🌟 子页面 Push：带 400ms 防抖与立即同步通知底栏
    val pushSubScreen: (String) -> Unit = { screenId ->
        val now = SystemClock.elapsedRealtime()
        if (now - lastItemClickTime >= 400L) {
            lastItemClickTime = now
            if (subScreenBackStack.lastOrNull() != screenId) {
                isForwardTransition = true
                subScreenBackStack.add(screenId)
                onSubScreenChange(true)
            }
        }
    }

    // 🌟 子页面 Pop：立即出栈并同步恢复底栏
    val popSubScreen: () -> Unit = {
        if (subScreenBackStack.isNotEmpty()) {
            isForwardTransition = false
            subScreenBackStack.removeAt(subScreenBackStack.lastIndex)
            if (subScreenBackStack.isEmpty()) {
                onSubScreenChange(false)
            }
        }
    }

    // 🌟 栈顶替换：用于从三级兑换页无缝跃迁至四级庆祝页，返回时直接回到二级勋章列表
    val replaceTopSubScreen: (String) -> Unit = { screenId ->
        isForwardTransition = true
        if (subScreenBackStack.isNotEmpty()) {
            subScreenBackStack[subScreenBackStack.lastIndex] = screenId
        } else {
            subScreenBackStack.add(screenId)
        }
        onSubScreenChange(true)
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

    // 🌟 异步生命周期保底：确保在任何异常销毁分支同步恢复底栏
    LaunchedEffect(activeSubScreenId) {
        onSubScreenChange(activeSubScreenId != null)
    }
    DisposableEffect(Unit) {
        onDispose {
            onSubScreenChange(false)
        }
    }

    // 系统返回键集中调度：栈非空时依次出栈，清空后触发退出设置
    BackHandler(enabled = subScreenBackStack.isNotEmpty()) {
        popSubScreen()
    }
    BackHandler(enabled = subScreenBackStack.isEmpty()) {
        onBack()
    }

    // 四大核心分组数据配置 (依照草图 1:1 分组)
    val sections = remember(isBiometricLockEnabled, lockTimeoutMinutes, hasNewVersion, themeMode, isDarkTheme) {
        listOf(
            // Section 1 - 常规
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
                        iconRes = R.drawable.ic_sun_snow
                    ),
                    AuraSettingsItemConfig(
                        id = "swipe_count",
                        title = "照片展示数量",
                        iconRes = R.drawable.ic_arrow_up_1_0
                    ),
                    AuraSettingsItemConfig(
                        id = "time_tree",
                        title = "时间树",
                        iconRes = R.drawable.ic_tree_deciduous
                    )
                )
            ),

            // Section 2 - 安全与存储
            AuraSettingsSectionConfig(
                title = "",
                items = listOf(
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
                    )
                )
            ),

            // Section 4 - 其他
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

    // 🌟 外层沉浸式背景：半透明微白基底 + 垂直微光呼吸渐变
    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures { } } // 阻止事件穿透
            .background(if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC))
    ) {
        // 🌟 二级/三级页面无缝平滑滑动切换动画框架 (支持前进右入左出、返回右出左入)
        AnimatedContent(
            targetState = activeSubScreenId,
            transitionSpec = {
                if (initialState == PROFILE_SUBSCREEN_ID || targetState == PROFILE_SUBSCREEN_ID) {
                    fadeIn(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing))
                        .togetherWith(
                            fadeOut(animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing))
                        ).apply {
                            targetContentZIndex = if (targetState == PROFILE_SUBSCREEN_ID) 1f else -1f
                        }
                } else {
                    val slideSpec = tween<IntOffset>(durationMillis = 300, easing = FastOutSlowInEasing)
                    val fadeSpec = tween<Float>(durationMillis = 300, easing = FastOutSlowInEasing)

                    val isForward = isForwardTransition

                    if (isForward) {
                        // 进入更深层页面 (Push)：新页面由右向左滑入，旧页面向左微移推出
                        (slideInHorizontally(initialOffsetX = { fullWidth -> fullWidth }, animationSpec = slideSpec) +
                         fadeIn(animationSpec = fadeSpec))
                            .togetherWith(
                                slideOutHorizontally(targetOffsetX = { fullWidth -> -fullWidth / 4 }, animationSpec = slideSpec) +
                                fadeOut(animationSpec = fadeSpec)
                            ).apply {
                                targetContentZIndex = 1f
                            }
                    } else {
                        // 返回上一层页面 (Pop)：当前页面从左向右滑出屏幕（向右退回），底层页面由左向右滑回复位
                        (slideInHorizontally(initialOffsetX = { fullWidth -> -fullWidth / 4 }, animationSpec = slideSpec) +
                         fadeIn(animationSpec = fadeSpec))
                            .togetherWith(
                                slideOutHorizontally(targetOffsetX = { fullWidth -> fullWidth }, animationSpec = slideSpec) +
                                fadeOut(animationSpec = fadeSpec)
                            ).apply {
                                targetContentZIndex = -1f
                            }
                    }
                }
            },
            label = "SettingsScreenNavigation"
        ) { targetId ->
            if (targetId == null) {
                val density = LocalDensity.current
                val topFadeDp by remember(listState) {
                    derivedStateOf {
                        val scrollPx = if (listState.firstVisibleItemIndex > 0) {
                            60f
                        } else {
                            listState.firstVisibleItemScrollOffset.toFloat()
                        }
                        56.dp * (scrollPx / 60f).coerceIn(0f, 1f)
                    }
                }
                val bottomFadeDp = 96.dp
                val topFadePx = with(density) { topFadeDp.toPx() }
                val bottomFadePx = with(density) { bottomFadeDp.toPx() }
                val topFadeBrush = remember(topFadePx.toInt()) {
                    if (topFadePx > 0.5f) {
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.2f to Color.Black.copy(alpha = 0.08f),
                            0.4f to Color.Black.copy(alpha = 0.32f),
                            0.6f to Color.Black.copy(alpha = 0.68f),
                            0.8f to Color.Black.copy(alpha = 0.92f),
                            1.0f to Color.Black,
                            startY = 0f,
                            endY = topFadePx
                        )
                    } else {
                        null
                    }
                }
                val bottomFadeBrush = remember(bottomFadePx) {
                    Brush.verticalGradient(
                        0.0f to Color.Black,
                        0.2f to Color.Black.copy(alpha = 0.90f),
                        0.4f to Color.Black.copy(alpha = 0.62f),
                        0.6f to Color.Black.copy(alpha = 0.28f),
                        0.8f to Color.Black.copy(alpha = 0.06f),
                        1.0f to Color.Transparent,
                        startY = 0f,
                        endY = bottomFadePx
                    )
                }

                val bannerBgColor = if (isDarkTheme) Color(0xFF182232) else Color(0xFFEFEAE2)
                val doodleColor = if (isDarkTheme) {
                    Color(0xFF475569).copy(alpha = 0.36f)
                } else {
                    Color(0xFFC2B7A6).copy(alpha = 0.52f)
                }

                // 一级主设置列表全屏涂鸦架构（全屏静止涂鸦壁纸 -> 渐隐列表 -> 顶层液态拉丝头像）
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                ) {
                    // 第 1 层（最底层）：全屏静止 WhatsApp 涂鸦壁纸（120Hz drawWithCache 预缓存平铺，无上滑淡出）
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(bannerBgColor)
                            .clipToBounds()
                            .drawWithCache {
                                val strokeStyle = Stroke(
                                    width = 1.35.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                                val combinedDoodlePath = buildWhatsAppDoodlePatternPath(
                                    widthPx = size.width,
                                    heightPx = size.height,
                                    density = this
                                )
                                onDrawBehind {
                                    drawPath(
                                        path = combinedDoodlePath,
                                        color = doodleColor,
                                        style = strokeStyle
                                    )
                                }
                            }
                    )

                    // 第 3 层（中上层）：一级主设置列表 LazyColumn（保持顶部 56.dp / 底部 96.dp 渐隐）
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                            .drawWithContent {
                                drawContent()
                                val h = size.height
                                if (h > 0f) {
                                    if (topFadeBrush != null && topFadePx > 0.5f) {
                                        val safeTop = topFadePx.coerceAtMost(h * 0.5f)
                                        drawRect(
                                            brush = topFadeBrush,
                                            topLeft = Offset.Zero,
                                            size = Size(size.width, safeTop),
                                            blendMode = BlendMode.DstIn
                                        )
                                    }
                                    val safeBottom = bottomFadePx.coerceAtMost(h * 0.5f)
                                    withTransform({ translate(top = h - safeBottom) }) {
                                        drawRect(
                                            brush = bottomFadeBrush,
                                            topLeft = Offset.Zero,
                                            size = Size(size.width, safeBottom),
                                            blendMode = BlendMode.DstIn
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
                                listState = listState,
                                equippedMedalIds = equippedMedalIds,
                                onMedalsClick = { pushSubScreen(MEDALS_SUBSCREEN_ID) }
                            )
                        }

                        // 2. 各分组大卡片 (1:1 ChatGPT 风格)
                        sections.forEachIndexed { index, section ->
                            item(key = "section_$index", contentType = "settings_section") {
                                AuraSettingsSectionCard(
                                    section = section,
                                    onItemClick = { item ->
                                        pushSubScreen(item.id)
                                    },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                            }
                        }
                    }

                    // 第 3.5 层：首张设置卡片左上角轻量胶囊（1:1 随卡片同步顶起 + 接力浮现 + 状态栏安全退场）
                    val statusBarTopPx = WindowInsets.statusBars.getTop(density).toFloat()
                    val capsuleHeightPx = with(density) { 36.dp.toPx() }
                    val cardGapPx = with(density) { 10.dp.toPx() }
                    val capsuleStartPx = with(density) { 56.dp.toPx() }
                    val capsuleEndPx = with(density) { 92.dp.toPx() }
                    val clearanceFadePx = with(density) { 20.dp.toPx() }
                    val capsuleInteractionSource = remember { MutableInteractionSource() }
                    val isCapsuleInteractive by remember(
                        listState,
                        isProfileOpen,
                        statusBarTopPx,
                        capsuleHeightPx,
                        cardGapPx,
                        capsuleStartPx,
                        capsuleEndPx,
                        clearanceFadePx
                    ) {
                        derivedStateOf {
                            if (isProfileOpen || heroProgress != 0f) {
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
                    val capsuleTitleColor = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)

                    Surface(
                        shape = CircleShape,
                        color = if (isDarkTheme) Color(0xFF1E293B).copy(alpha = 0.90f) else Color.White.copy(alpha = 0.92f),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0)
                        ),
                        shadowElevation = 2.dp,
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
                                    alpha = easedIn * topClearanceAlpha * (1f - heroProgress)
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
                                            AuraHaptics.perform(view)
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
                            Image(
                                painter = avatarPainter,
                                contentDescription = "Profile Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                            )
                            Text(
                                text = nickname,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = capsuleTitleColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 140.dp)
                            )
                        }
                    }

                    // 第 4 层（最顶层）：纯视觉液态拉丝头像覆盖层（位于背景幕布与顶部渐隐层之上，严禁拦截手势）
                    SettingsLiquidAvatarOverlay(
                        listState = listState,
                        avatarPainter = avatarPainter,
                        hideStaticAvatarProvider = { isProfileOpen || heroProgress > 0f },
                        onAvatarClick = { pushSubScreen(PROFILE_SUBSCREEN_ID) },
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(1f)
                    )
                }
            } else {
                // 二级全屏页面 (应用主题、划动图片数量与应用锁定等已完全接入真实逻辑)
                // 🌟 底图层级加固：赋予完全不透明的实色基底 + 微光呼吸渐变材质，彻底阻断动画期间的底层 Overdraw
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC))
                        .navigationBarsPadding() // 🌟 动态避让系统导航条与三键导航，杜绝遮挡操作按钮
                ) {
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
                        nickname = nickname,
                        onPickAvatar = launchAvatarPicker,
                        onResetAvatar = {
                            val previousPath = latestAvatarPath
                            profileScope.launch {
                                context.dataStore.edit { prefs ->
                                    prefs.remove(PROFILE_AVATAR_PATH_KEY)
                                }
                                deletePrivateAvatarFileSafely(context, previousPath)
                            }
                        },
                        onSaveNickname = { newNickname ->
                            val cleaned = newNickname.trim().take(20)
                            if (cleaned.isNotEmpty()) {
                                profileScope.launch {
                                    context.dataStore.edit { prefs ->
                                        prefs[PROFILE_NICKNAME_KEY] = cleaned
                                    }
                                }
                            }
                        },
                        unlockedMedalIds = unlockedMedalIds,
                        unlockedMedalDates = unlockedMedalDates,
                        equippedMedalIds = equippedMedalIds,
                        onToggleEquipMedal = onToggleEquipMedal,
                        latestMedalKeyName = latestMedalKeyName,
                        onUpdateLatestMedalKeyName = onUpdateLatestMedalKeyName,
                        exportedMedalKeyUris = exportedMedalKeyUris,
                        onUpdateExportedMedalKeyUris = onUpdateExportedMedalKeyUris,
                        celebratingMedalId = celebratingMedalId,
                        pendingFocusMedalId = pendingFocusMedalId,
                        onConsumePendingFocusMedal = { pendingFocusMedalId = null },
                        onRedeemSuccess = { unlockedId ->
                            celebratingMedalId = unlockedId
                            pendingFocusMedalId = unlockedId
                            replaceTopSubScreen(MEDALS_CELEBRATE_SUBSCREEN_ID)
                        },
                        onNavigateSubScreen = { screenId -> pushSubScreen(screenId) },
                        onBack = popSubScreen
                    )
                }
            }
        }

        if (isProfileOpen || heroProgress > 0f) {
            ProfileSharedHeroAvatarOverlay(
                avatarPainter = avatarPainter,
                pageBgColor = if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC),
                heroProgressProvider = { heroProgress },
                cameraBadgeScaleProvider = { cameraBadgeScale },
                isInteractive = isProfileOpen,
                onAvatarClick = {
                    if (heroProgress >= 0.99f) {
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
 * 🌟 ChatGPT 风格分组大卡片组件：统一 16.dp 圆角、玻璃拟态背景、0.5.dp 细分割线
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
                color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
            )
        }

        // 统一 Aura 标准 22.dp 分组大卡片容器（主页专属半透明质感，不改动全局 AuraSectionCard）
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = AuraCardShape,
            color = if (isDarkTheme) {
                Color(0xFF1E293B).copy(alpha = 0.78f)
            } else {
                Color.White.copy(alpha = 0.78f)
            },
            border = BorderStroke(
                width = 1.dp,
                color = if (isDarkTheme) {
                    Color(0xFF334155).copy(alpha = 0.55f)
                } else {
                    Color.White.copy(alpha = 0.65f)
                }
            ),
            shadowElevation = 0.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                section.items.forEachIndexed { index, item ->
                    AuraSettingsItemRow(
                        item = item,
                        onClick = { onItemClick(item) }
                    )

                    // 内部细线分割：最后一个 Item 下方无分割线
                    if (index < section.items.size - 1) {
                        AuraCardDivider(
                            isDark = isDarkTheme,
                            startPadding = 62.dp,
                            endPadding = 18.dp
                        )
                    }
                }
            }
        }
    }
}

/**
 * 🌟 卡片内部统一 Item (1:1 X/Twitter 黑白极简线条风格)
 */
@Composable
private fun AuraSettingsItemRow(
    item: AuraSettingsItemConfig,
    onClick: () -> Unit
) {
    val isDarkTheme = LocalIsDarkTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp) // 统一标准高度
            .background(Color.Transparent) // 纯净透底
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 左侧功能图标 (1:1 X 纯黑/纯白线条风，彻底移除彩色，安全放大至 28.dp，GitHub 图标采用 24.dp 居中自适应双色模式)
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            if (item.id == "github" && item.iconRes != null) {
                val githubTintColor = if (isDarkTheme) Color(0xFFF0F6FC) else Color(0xFF24292F)
                Image(
                    painter = painterResource(id = item.iconRes),
                    contentDescription = item.title,
                    colorFilter = ColorFilter.tint(githubTintColor),
                    modifier = Modifier.size(24.dp)
                )
            } else {
                val iconTint = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1C1C1E)
                if (item.iconRes != null) {
                    Icon(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = item.title,
                        tint = iconTint,
                        modifier = Modifier.size(28.dp)
                    )
                } else if (item.iconVector != null) {
                    Icon(
                        imageVector = item.iconVector,
                        contentDescription = item.title,
                        tint = iconTint,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(16.dp)) // 1:1 X 紧凑干练间距

        // 中间单行主标题 (1:1 X 纯黑力量感 Bold 粗体，极致纯净左对齐)
        Text(
            text = item.title,
            fontSize = 16.5.sp,
            fontWeight = FontWeight.Bold, // 🌟 1:1 对齐 X (Twitter) 粗体
            color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1C1C1E),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // 🌟 [X App 风格专属状态小灯牌] 当且仅当有角标文本时优雅呈现（如静默检测到新版本）
        if (item.badgeText != null) {
            Spacer(modifier = Modifier.width(8.dp)) // 标题与灯牌之间的精致间距
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50)) // 🌟 全圆角胶囊造型 (对标 X App 极简圆角)
                    .background(Color(0xFF1D9BF0)) // 💡 X (Twitter) 经典社交蓝
                    .padding(horizontal = 6.dp, vertical = 2.dp), // 紧凑精致内边距，严防撑大 56.dp 行高
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.badgeText,
                    color = Color.White, // 纯白高对比度文字
                    fontSize = 10.5.sp, // 💡 调整此处更改灯牌字号（建议 10.sp ~ 11.sp）
                    fontWeight = FontWeight.Bold, // 加粗力量感
                    lineHeight = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

// =========================================================================================
// 👤 [设置页顶部 WhatsApp 风格个人名片：沉浸式涂鸦横幅 + 骑缝圆形头像 + 居中用户名]
// =========================================================================================

/**
 * 构建 WhatsApp 风格线性涂鸦基础矢量模板集合（单位坐标系 [-1, 1]）。
 * 含星星、气泡、叶片、纸飞机、月亮、音符、双圆环与四芒星 8 种极简线条图案。
 */
private fun buildWhatsAppDoodleMotifTemplates(): List<android.graphics.Path> {
    val star = android.graphics.Path().apply {
        for (i in 0 until 10) {
            val rad = (i * 36.0 - 90.0) * PI / 180.0
            val r = if (i % 2 == 0) 0.92f else 0.40f
            val x = (r * cos(rad)).toFloat()
            val y = (r * sin(rad)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

    val bubble = android.graphics.Path().apply {
        moveTo(-0.55f, -0.68f)
        lineTo(0.55f, -0.68f)
        quadTo(0.92f, -0.68f, 0.92f, -0.32f)
        lineTo(0.92f, 0.20f)
        quadTo(0.92f, 0.56f, 0.55f, 0.56f)
        lineTo(-0.18f, 0.56f)
        lineTo(-0.74f, 0.88f)
        lineTo(-0.58f, 0.50f)
        quadTo(-0.92f, 0.42f, -0.92f, 0.16f)
        lineTo(-0.92f, -0.32f)
        quadTo(-0.92f, -0.68f, -0.55f, -0.68f)
        close()
    }

    val leaf = android.graphics.Path().apply {
        moveTo(-0.84f, 0.72f)
        quadTo(-0.72f, -0.76f, 0.86f, -0.76f)
        quadTo(0.76f, 0.74f, -0.84f, 0.72f)
        close()
        moveTo(-0.68f, 0.56f)
        quadTo(0.06f, 0.04f, 0.54f, -0.44f)
    }

    val paperPlane = android.graphics.Path().apply {
        moveTo(-0.92f, 0.02f)
        lineTo(0.92f, -0.72f)
        lineTo(0.44f, 0.78f)
        lineTo(-0.10f, 0.30f)
        close()
        moveTo(0.92f, -0.72f)
        lineTo(-0.10f, 0.30f)
    }

    val moon = android.graphics.Path().apply {
        moveTo(0.28f, -0.88f)
        cubicTo(-0.84f, -0.76f, -0.84f, 0.76f, 0.28f, 0.88f)
        cubicTo(-0.32f, 0.50f, -0.32f, -0.50f, 0.28f, -0.88f)
        close()
    }

    val musicNote = android.graphics.Path().apply {
        addOval(-0.64f, 0.24f, 0.06f, 0.80f, android.graphics.Path.Direction.CW)
        moveTo(0.05f, 0.50f)
        lineTo(0.05f, -0.84f)
        quadTo(0.64f, -0.54f, 0.46f, -0.04f)
    }

    val ring = android.graphics.Path().apply {
        addOval(-0.78f, -0.78f, 0.78f, 0.78f, android.graphics.Path.Direction.CW)
        addOval(-0.28f, -0.28f, 0.28f, 0.28f, android.graphics.Path.Direction.CW)
    }

    val sparkle = android.graphics.Path().apply {
        moveTo(0f, -0.92f)
        quadTo(0.10f, -0.10f, 0.92f, 0f)
        quadTo(0.10f, 0.10f, 0f, 0.92f)
        quadTo(-0.10f, 0.10f, -0.92f, 0f)
        quadTo(-0.10f, -0.10f, 0f, -0.92f)
        close()
    }

    return listOf(star, bubble, leaf, paperPlane, moon, musicNote, ring, sparkle)
}

/**
 * 在指定像素尺寸内一次性平铺合成 WhatsApp 涂鸦底纹总路径，供 `drawWithCache` 缓存复用。
 */
private fun buildWhatsAppDoodlePatternPath(
    widthPx: Float,
    heightPx: Float,
    density: androidx.compose.ui.unit.Density
): Path {
    val combined = android.graphics.Path()
    if (widthPx <= 0f || heightPx <= 0f) return combined.asComposePath()

    val templates = buildWhatsAppDoodleMotifTemplates()
    val matrix = android.graphics.Matrix()

    val cellW = with(density) { 48.dp.toPx() }
    val cellH = with(density) { 42.dp.toPx() }
    val baseRadius = with(density) { 8.5.dp.toPx() }
    val jitterLimit = with(density) { 4.dp.toPx() }

    val cols = (widthPx / cellW).toInt() + 2
    val rows = (heightPx / cellH).toInt() + 2

    for (row in -1..rows) {
        val staggerX = if ((row and 1) != 0) cellW * 0.5f else 0f
        for (col in -1..cols) {
            val hash = ((row * 73856093) xor (col * 19349663)) and 0x7FFFFFFF
            val motifIdx = ((row * 3 + col * 5) % templates.size + templates.size) % templates.size
            val jitterX = ((hash % 9) - 4) / 4f * jitterLimit
            val jitterY = (((hash / 9) % 9) - 4) / 4f * jitterLimit
            val cx = col * cellW + staggerX + cellW * 0.5f + jitterX
            val cy = row * cellH + cellH * 0.5f + jitterY
            val angleDeg = (((hash / 81) % 7) - 3) * 14f
            val scale = baseRadius * (0.86f + ((hash / 567) % 5) * 0.06f)

            matrix.reset()
            matrix.setScale(scale, scale)
            matrix.postRotate(angleDeg)
            matrix.postTranslate(cx, cy)
            combined.addPath(templates[motifIdx], matrix)
        }
    }
    return combined.asComposePath()
}

/**
 * WhatsApp 风格个人头像名片占位头部（保持列表几何高度与卡片位置零偏移）：
 * - 涂鸦底纹横幅已移至外层静止底层，此处保留透明头像占位、"Jeesemmy" 用户名与 30.dp 底部间距
 */
@Composable
private fun WhatsAppProfileHeader(
    nickname: String = DEFAULT_PROFILE_NICKNAME,
    equippedMedalIds: List<String> = emptyList(),
    onMedalsClick: () -> Unit = {},
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val density = LocalDensity.current
    val view = LocalView.current

    val nameTextColor = if (isDarkTheme) Color(0xFFF8FAFC) else Color(0xFF111827)

    val statusBarTopDp = with(density) { WindowInsets.statusBars.getTop(density).toDp() }
    val avatarSize = 112.dp
    val avatarTopDp = statusBarTopDp + 84.dp
    val vaporizeRangePx = with(density) { 68.dp.toPx() }
    val upwardShiftPx = with(density) { 12.dp.toPx() }
    val vaporizeModifier = Modifier.graphicsLayer {
        val rawT = (listState.topScrollOffsetPx(vaporizeRangePx) / vaporizeRangePx.coerceAtLeast(1f)).coerceIn(0f, 1f)
        val easedT = rawT * rawT * (3f - 2f * rawT)
        val scale = 1f - 0.08f * easedT
        alpha = 1f - easedT
        translationY = -upwardShiftPx * easedT
        scaleX = scale
        scaleY = scale
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 纯透明头像占位：保持列表几何高度与卡片位置零偏移，静止涂鸦由外层第 1 层绘制、头像由第 4 层绘制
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
            val sheenTransition = rememberInfiniteTransition(label = "profileEquippedMedalsSheen")
            val sheenProgress by sheenTransition.animateFloat(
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
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = vaporizeModifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        AuraHaptics.perform(view)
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
            Spacer(modifier = Modifier.height(24.dp))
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
    hideStaticAvatarProvider: () -> Boolean = { false },
    onAvatarClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val density = LocalDensity.current
    val view = LocalView.current

    val pageBgColor = if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val statusBarTopPx = with(density) { WindowInsets.statusBars.getTop(density).toFloat() }
    val collapseRangePx = with(density) { 140.dp.toPx() }
    val cameraYPx = with(density) { 20.dp.toPx() }
    val cameraRadiusPx = with(density) { 11.dp.toPx() }
    val startRadiusPx = with(density) { 56.dp.toPx() }
    val startYPx = statusBarTopPx + collapseRangePx

    val snapSpring = remember {
        spring<Float>(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    }

    // 首项半程滚动区间松手磁吸回弹（滚过首项后绝不干扰长列表正常停留）
    LaunchedEffect(listState.isScrollInProgress, collapseRangePx) {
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

    val isOverlayVisible by remember(listState, collapseRangePx) {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 &&
                listState.firstVisibleItemScrollOffset < collapseRangePx.roundToInt()
        }
    }

    if (!isOverlayVisible) return

    Box(modifier = modifier) {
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

        // 2. 顶层圆形头像（112.dp 保持原尺寸，随进度平滑黑化、缩小并提前淡出 2.5.dp 外描边环）
        val isAvatarClickable by remember(listState) {
            derivedStateOf {
                listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset < 40
            }
        }
        val avatarInteractionSource = remember { MutableInteractionSource() }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(112.dp)
                .graphicsLayer {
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
                    translationY = currentY - startRadiusPx
                    scaleX = scale
                    scaleY = scale
                    alpha = if (hideStaticAvatarProvider()) 0f else overallAlpha
                }
                .clip(CircleShape)
                .then(
                    if (isAvatarClickable) {
                        Modifier.clickable(
                            interactionSource = avatarInteractionSource,
                            indication = null,
                            onClick = {
                                AuraHaptics.perform(view)
                                onAvatarClick()
                            }
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            Image(
                painter = avatarPainter,
                contentDescription = "Profile Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val ringStroke = Stroke(width = 2.5.dp.toPx())
                        onDrawBehind {
                            val progress = listState.firstItemCollapseProgress(collapseRangePx)
                            val blackoutRaw = ((progress - 0.24f) / (0.92f - 0.24f)).coerceIn(0f, 1f)
                            val blackoutAlpha = blackoutRaw * blackoutRaw * (3f - 2f * blackoutRaw)
                            if (blackoutAlpha > 0.001f) {
                                drawRect(Color.Black.copy(alpha = blackoutAlpha))
                            }

                            val strokeAlpha = 1f - (progress / 0.24f).coerceIn(0f, 1f)
                            if (strokeAlpha > 0.001f) {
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
 * 🌟 二级全屏页面路由宿主容器 (AuraSubScreenHost)
 * 调度各独立专属二级与三级 Composable 页面；彻底清理早期占位脚手架死代码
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
    nickname: String = DEFAULT_PROFILE_NICKNAME,
    onPickAvatar: () -> Unit = {},
    onResetAvatar: () -> Unit = {},
    onSaveNickname: (String) -> Unit = {},
    unlockedMedalIds: Set<String> = emptySet(),
    unlockedMedalDates: Map<String, String> = emptyMap(),
    equippedMedalIds: List<String> = emptyList(),
    onToggleEquipMedal: (String) -> Unit = {},
    latestMedalKeyName: String = "",
    onUpdateLatestMedalKeyName: (String) -> Unit = {},
    exportedMedalKeyUris: List<String> = emptyList(),
    onUpdateExportedMedalKeyUris: (List<String>) -> Unit = {},
    celebratingMedalId: String = "developer",
    pendingFocusMedalId: String? = null,
    onConsumePendingFocusMedal: () -> Unit = {},
    onRedeemSuccess: (String) -> Unit = {},
    onNavigateSubScreen: (String) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    when (subScreenId) {
        MEDALS_SUBSCREEN_ID -> {
            AuraMedalsSubScreen(
                unlockedMedalIds = unlockedMedalIds,
                unlockedMedalDates = unlockedMedalDates,
                equippedMedalIds = equippedMedalIds,
                onToggleEquipMedal = onToggleEquipMedal,
                initialFocusMedalId = pendingFocusMedalId,
                onConsumeInitialFocusMedal = onConsumePendingFocusMedal,
                onOpenRedeem = { onNavigateSubScreen(MEDALS_REDEEM_SUBSCREEN_ID) },
                modifier = modifier
            )
        }
        MEDALS_REDEEM_SUBSCREEN_ID -> {
            AuraMedalRedeemSubScreen(
                unlockedMedalIds = unlockedMedalIds,
                onRedeemSuccess = onRedeemSuccess,
                onOpenMedalBackup = { onNavigateSubScreen(MEDALS_BACKUP_SUBSCREEN_ID) },
                onBack = onBack,
                modifier = modifier
            )
        }
        MEDALS_BACKUP_SUBSCREEN_ID -> {
            AuraMedalBackupSubScreen(
                unlockedMedalIds = unlockedMedalIds,
                unlockedMedalDates = unlockedMedalDates,
                latestMedalKeyName = latestMedalKeyName,
                onUpdateLatestMedalKeyName = onUpdateLatestMedalKeyName,
                exportedMedalKeyUris = exportedMedalKeyUris,
                onUpdateExportedMedalKeyUris = onUpdateExportedMedalKeyUris,
                onRestoreMedalsFromKey = { restoredIds, restoredDates ->
                    restoreMedalsFromBackup(context, restoredIds, restoredDates)
                },
                onBack = onBack,
                modifier = modifier
            )
        }
        MEDALS_CELEBRATE_SUBSCREEN_ID -> {
            AuraMedalCelebrateSubScreen(
                medalId = celebratingMedalId,
                onDone = onBack,
                modifier = modifier
            )
        }
        PROFILE_SUBSCREEN_ID -> {
            AuraProfileSubScreen(
                avatarPath = avatarPath,
                nickname = nickname,
                onPickAvatar = onPickAvatar,
                onResetAvatar = onResetAvatar,
                onSaveNickname = onSaveNickname,
                onBack = onBack,
                modifier = modifier
            )
        }
        "time_tree" -> {
            // 完整嵌入的时间树三态设置页面
            TimeTreeWeatherSettingsScreen(
                onBack = onBack,
                modifier = modifier
            )
        }
        "app_theme" -> {
            // 🎨 完整接入的应用主题切换面板
            AuraThemeScreen(
                currentThemeMode = themeMode,
                onThemeSelected = onThemeChange,
                onBack = onBack,
                modifier = modifier
            )
        }
        "swipe_count" -> {
            // 设置页进入照片展示数量设置页面路由
            AuraSwipeCountSubScreen(
                currentCount = currentCount,
                onCountChange = onCountChange,
                onBack = onBack,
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
                onBack = onBack,
                modifier = modifier
            )
        }
        "authenticator" -> {
            // 身份验证器二级页面 (纯原生 TOTP 密钥生成、6组8位恢复码及防重放锁定)
            AuraAuthenticatorSubScreen(
                onBack = onBack,
                modifier = modifier
            )
        }
        "cache_clean" -> {
            // 🧹 完整接入的清理图片缓存真实功能面板
            AuraCacheCleanSubScreen(
                onBack = onBack,
                modifier = modifier
            )
        }
        "github" -> {
            // GitHub 二级页面：承载 3D 全息黑卡与仓库跳转一键直达
            AuraGitHubSubScreen(
                onBack = onBack,
                modifier = modifier
            )
        }
        "qr_share" -> {
            // 📱 完整接入的分享二维码专属全屏面板
            AuraQRCodeSubScreen(
                onBack = onBack,
                modifier = modifier
            )
        }
        "check_update" -> {
            // 🚀 完整接入的检查更新专属全屏面板
            AuraUpdateSubScreen(
                onBack = onBack,
                modifier = modifier
            )
        }
        "lab_reserve" -> {
            // 🧪 完整接入的实验性功能全屏面板 (二级面板)
            AuraExperimentalSubScreen(
                onNavigateToPerformance = { onNavigateSubScreen("performance") },
                onBack = onBack,
                modifier = modifier
            )
        }
        "performance" -> {
            // ⚡ 完整接入的设备性能实时看板 (三级面板)
            PerformanceScreen(
                onBack = onBack,
                modifier = modifier
            )
        }
        else -> Unit
    }
}

/**
 * 共享主角头像过渡容器（152.dp 固定布局尺寸 + GPU graphicsLayer 飞移缩放 + 44.dp 相机角标）
 */
@Composable
private fun ProfileSharedHeroAvatarOverlay(
    avatarPainter: Painter,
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
                                AuraHaptics.perform(view)
                                onAvatarClick()
                            }
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            Image(
                painter = avatarPainter,
                contentDescription = "Profile Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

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
                            AuraHaptics.perform(view)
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
    nickname: String,
    onPickAvatar: () -> Unit,
    onResetAvatar: () -> Unit,
    onSaveNickname: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val view = LocalView.current
    var showNicknameDialog by remember { mutableStateOf(false) }
    var draftNickname by remember { mutableStateOf(nickname) }
    val hasCustomAvatar = remember(avatarPath) {
        !avatarPath.isNullOrBlank() && File(avatarPath).let { it.exists() && it.isFile }
    }

    val pageBgColor = if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val titleColor = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val subtitleColor = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
    val iconContainerColor = Color(0xFF10B981).copy(alpha = if (isDarkTheme) 0.18f else 0.12f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(pageBgColor)
            .statusBarsPadding()
    ) {
        // 顶部栏：左侧返回胶囊 + 居中标题（与 152.dp 共享头像垂直坐标精确对齐）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp)
        ) {
            AuraBackButton(
                isDark = isDarkTheme,
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            Text(
                text = "个人主页",
                fontSize = 18.sp,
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
            // 1. 自定义更换头像
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        AuraHaptics.perform(view)
                        onPickAvatar()
                    }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(iconContainerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = "头像",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "头像",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = titleColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (hasCustomAvatar) "已设置自定义头像" else "点击从相册选择照片",
                        fontSize = 13.sp,
                        color = subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (hasCustomAvatar) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "恢复默认",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF10B981),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                AuraHaptics.perform(view)
                                onResetAvatar()
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }

            AuraCardDivider(
                isDark = isDarkTheme,
                startPadding = 72.dp,
                endPadding = 18.dp
            )

            // 2. 自定义更换昵称
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        AuraHaptics.perform(view)
                        draftNickname = nickname
                        showNicknameDialog = true
                    }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(iconContainerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_nav_user_round_pen),
                        contentDescription = "昵称",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "昵称",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = titleColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = nickname,
                        fontSize = 13.sp,
                        color = subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "编辑昵称",
                    tint = subtitleColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }

    if (showNicknameDialog) {
        val trimmedDraft = draftNickname.trim()
        val canSave = trimmedDraft.isNotEmpty()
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
                color = if (isDarkTheme) Color(0xFF1E293B) else Color.White,
                border = BorderStroke(
                    1.dp,
                    if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0)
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
                                text = "请输入昵称",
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
                            unfocusedBorderColor = if (isDarkTheme) Color(0xFF334155) else Color(0xFFCBD5E1),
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
                                if (canSave) {
                                    AuraHaptics.perform(view)
                                    onSaveNickname(trimmedDraft)
                                    showNicknameDialog = false
                                }
                            },
                            enabled = canSave,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF10B981),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF10B981).copy(alpha = 0.4f),
                                disabledContentColor = Color.White.copy(alpha = 0.7f)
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
        inscription = "开发者的老师其实是Gemini...",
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
    "blind_box_1" -> Color(0xFF1E296B)
    "blind_box_2" -> Color(0xFF113255)
    "blind_box_3" -> Color(0xFF0E3B33)
    "mystery_box" -> Color(0xFF1B1538)
    else -> Color(0xFF1B1538)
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
    unlockedMedalIds: Set<String>,
    unlockedMedalDates: Map<String, String> = emptyMap(),
    equippedMedalIds: List<String> = emptyList(),
    onToggleEquipMedal: (String) -> Unit = {},
    initialFocusMedalId: String? = null,
    onConsumeInitialFocusMedal: () -> Unit = {},
    onOpenRedeem: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    // 展厅固定排序：基础勋章在前，已解锁盲盒彩蛋居中，勋章盲盒入口永远置于末位
    val visibleMedals = remember(unlockedMedalIds) {
        AURA_DYNAMIC_MEDALS + AURA_BLIND_BOX_REWARD_MEDALS.filter { it.id in unlockedMedalIds } + listOf(AURA_MYSTERY_BOX_SPEC)
    }
    val blindBoxTotalCount = AURA_BLIND_BOX_REWARD_MEDALS.size
    val blindBoxUnlockedCount = remember(unlockedMedalIds) {
        AURA_BLIND_BOX_REWARD_MEDALS.count { it.id in unlockedMedalIds }
    }
    val initialPage = remember(visibleMedals) {
        if (initialFocusMedalId != null) {
            visibleMedals.indexOfFirst { it.id == initialFocusMedalId }.takeIf { it >= 0 } ?: 0
        } else {
            0
        }
    }
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { visibleMedals.size })
    LaunchedEffect(initialFocusMedalId) {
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
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                currentDateMillis = System.currentTimeMillis()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previousLightStatusBars = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = false
        onDispose {
            if (controller != null && previousLightStatusBars != null) {
                controller.isAppearanceLightStatusBars = previousLightStatusBars
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "auraMedalsSheen")
    val sheenProgress by infiniteTransition.animateFloat(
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
                val isUnlocked = medal.id in unlockedMedalIds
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
                                AuraHaptics.perform(view)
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
            val isCurrentUnlocked = activeMedal.id in unlockedMedalIds
            val remainingDays = if (isCurrentUnlocked || isActiveMysteryBox) {
                0
            } else {
                activeMedal.remainingUnlockDays(currentDateMillis)
            }
            val isCountdownLocked = remainingDays > 0
            val isCurrentExpired = !isCurrentUnlocked && !isActiveMysteryBox &&
                activeMedal.isUnlockExpired(currentDateMillis)
            val isButtonDisabled = isCountdownLocked || isCurrentExpired
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(visibleMedals.size) { index ->
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index == currentPage) Color.White else Color.White.copy(alpha = 0.32f)
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isActiveMysteryBox || !isCurrentUnlocked) {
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
                                        AuraHaptics.perform(view)
                                        onOpenRedeem()
                                    }
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when {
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
                                        AuraHaptics.perform(view)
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
    unlockedMedalIds: Set<String>,
    onRedeemSuccess: (String) -> Unit,
    onOpenMedalBackup: () -> Unit,
    onBack: () -> Unit,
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

    val pageBgColor = if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val titleColor = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val subtitleColor = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
    val boxBgColor = if (isDarkTheme) Color(0xFF1E293B) else Color.White
    val boxIdleBorderColor = if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0)

    var code by remember { mutableStateOf("") }
    var isFocused by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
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
        if (!isRedeemSubmitting && !isProcessing) {
            isRedeemSubmitting = true
            isProcessing = true
            scope.launch {
                var redeemSucceeded = false
                try {
                    val targetMedalId = when (input) {
                        "0000" -> "developer"
                        "0001" -> "open_source_pioneer"
                        "1126" -> "thanksgiving_2026"
                        "1224" -> "christmas_eve_2026"
                        "1225" -> "christmas_2026"
                        else -> AURA_BLIND_BOX_REWARD_MEDALS.firstOrNull { it.redeemCode == input }?.id
                    }
                    val targetMedal = targetMedalId?.let { id ->
                        AURA_DYNAMIC_MEDALS.firstOrNull { it.id == id }
                    }
                    val isBlockedByDate = targetMedal != null &&
                        (targetMedal.remainingUnlockDays() > 0 || targetMedal.isUnlockExpired())
                    if (targetMedalId != null && !isBlockedByDate) {
                        if (targetMedalId !in unlockedMedalIds) {
                            AuraHaptics.perform(view)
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
                            AuraHaptics.perform(view)
                            isError = false
                            feedbackColor = Color(0xFFF59E0B)
                            feedbackText = "该勋章已解锁，无需重复兑换"
                            delay(650L)
                            code = ""
                            feedbackText = null
                        }
                    } else {
                        AuraHaptics.perform(view)
                        isError = true
                        feedbackColor = Color(0xFFEF4444)
                        feedbackText = "口令错误，请重新输入"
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
                    isProcessing = false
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
                .padding(top = 10.dp, bottom = 16.dp)
        ) {
            AuraBackButton(
                isDark = isDarkTheme,
                onClick = {
                    if (isRedeemSubmitting) return@AuraBackButton
                    keyboardController?.hide()
                    onBack()
                },
                modifier = Modifier.align(Alignment.CenterStart)
            )
            Text(
                text = "口令兑换",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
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
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "输入 4 位数字解锁专属勋章",
                fontSize = 13.sp,
                color = subtitleColor,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            BasicTextField(
                value = code,
                onValueChange = { newVal ->
                    if (isProcessing || isRedeemSubmitting) return@BasicTextField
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
                            val borderWidth = if (isError || isActiveBox) 2.dp else 1.dp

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
                                } else if (isFocused && code.length == i && !isProcessing) {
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

            Spacer(modifier = Modifier.height(14.dp))

            val chipBgColor = if (isDarkTheme) {
                Color(0xFF10B981).copy(alpha = 0.12f)
            } else {
                Color(0xFF10B981).copy(alpha = 0.08f)
            }
            val chipBorderColor = if (isDarkTheme) {
                Color(0xFF10B981).copy(alpha = 0.28f)
            } else {
                Color(0xFF10B981).copy(alpha = 0.22f)
            }
            val chipContentColor = if (isDarkTheme) Color(0xFF6EE7B7) else Color(0xFF047857)
            Surface(
                onClick = {
                    AuraHaptics.perform(view)
                    keyboardController?.hide()
                    onOpenMedalBackup()
                },
                shape = RoundedCornerShape(999.dp),
                color = chipBgColor,
                border = BorderStroke(1.dp, chipBorderColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "勋章备份",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = chipContentColor
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = chipContentColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

private const val AURA_MEDAL_KEY_PREFIX = "AURA_MEDAL_KEY_V1:"
private const val AURA_MEDAL_KEY_SALT = "AURA_MEDAL_KEY_SALT_2026"
private const val MAX_MEDAL_KEY_BYTES = 256 * 1024

private val AURA_RESTORABLE_MEDAL_IDS: Set<String> by lazy {
    (AURA_DYNAMIC_MEDALS + AURA_BLIND_BOX_REWARD_MEDALS)
        .asSequence()
        .map { it.id }
        .filter { it != "mystery_box" }
        .toSet()
}

private fun sha256Hex(input: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(Locale.US, it) }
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

private fun encodeMedalBackupKey(
    unlockedMedalIds: Set<String>,
    unlockedMedalDates: Map<String, String>
): String? {
    val validIds = unlockedMedalIds
        .asSequence()
        .filter { it in AURA_RESTORABLE_MEDAL_IDS && it != "mystery_box" }
        .sorted()
        .toList()
    if (validIds.isEmpty()) return null

    val today = formatCurrentUnlockDate()
    val medalsArray = JSONArray().apply {
        validIds.forEach { put(it) }
    }
    val datesObject = JSONObject().apply {
        validIds.forEach { id ->
            val resolvedDate = unlockedMedalDates[id]?.takeIf { it.isNotBlank() } ?: today
            put(id, resolvedDate)
        }
    }
    val payloadStr = JSONObject().apply {
        put("v", 1)
        put("medals", medalsArray)
        put("dates", datesObject)
    }.toString()
    val sig = sha256Hex("$AURA_MEDAL_KEY_SALT|$payloadStr")
    val envelope = JSONObject().apply {
        put("payload", payloadStr)
        put("sig", sig)
    }.toString()
    val encoded = Base64.encodeToString(envelope.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
    return "$AURA_MEDAL_KEY_PREFIX$encoded"
}

private fun decodeMedalBackupKey(rawText: String): Pair<Set<String>, Map<String, String>>? {
    val trimmed = rawText.trim()
    if (!trimmed.startsWith(AURA_MEDAL_KEY_PREFIX)) return null
    val base64Body = trimmed.removePrefix(AURA_MEDAL_KEY_PREFIX).trim()
    if (base64Body.isEmpty()) return null

    val envelopeJson = runCatching {
        String(Base64.decode(base64Body, Base64.DEFAULT), Charsets.UTF_8)
    }.getOrNull() ?: return null
    val envelope = runCatching { JSONObject(envelopeJson) }.getOrNull() ?: return null

    val payloadStr = envelope.optString("payload", "")
    val sig = envelope.optString("sig", "").lowercase(Locale.US)
    if (payloadStr.isEmpty() || sig.isEmpty()) return null

    val expectedSig = sha256Hex("$AURA_MEDAL_KEY_SALT|$payloadStr")
    val sigMatch = MessageDigest.isEqual(
        sig.toByteArray(Charsets.UTF_8),
        expectedSig.toByteArray(Charsets.UTF_8)
    )
    if (!sigMatch) return null

    val payload = runCatching { JSONObject(payloadStr) }.getOrNull() ?: return null
    val medalsArray = payload.optJSONArray("medals") ?: return null
    val datesObject = payload.optJSONObject("dates")

    val restoredIds = LinkedHashSet<String>()
    val restoredDates = LinkedHashMap<String, String>()
    for (i in 0 until medalsArray.length()) {
        val medalId = medalsArray.optString(i, "").trim()
        if (medalId in AURA_RESTORABLE_MEDAL_IDS && medalId != "mystery_box") {
            restoredIds.add(medalId)
            val dateVal = datesObject?.optString(medalId, "")?.trim().orEmpty()
            if (dateVal.isNotEmpty()) {
                restoredDates[medalId] = dateVal
            }
        }
    }
    if (restoredIds.isEmpty()) return null
    return restoredIds to restoredDates
}

private suspend fun restoreMedalsFromBackup(
    context: Context,
    restoredIds: Set<String>,
    restoredDates: Map<String, String>
): Pair<Int, Int> {
    val validIds = restoredIds
        .asSequence()
        .filter { it in AURA_RESTORABLE_MEDAL_IDS && it != "mystery_box" }
        .toSet()
    if (validIds.isEmpty()) return 0 to 0

    var newlyUnlockedCount = 0
    context.dataStore.edit { prefs ->
        val existingIds = (prefs[UNLOCKED_MEDAL_IDS_KEY] ?: "")
            .split(",")
            .asSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toMutableSet()
        newlyUnlockedCount = validIds.count { it !in existingIds }
        existingIds.addAll(validIds)
        prefs[UNLOCKED_MEDAL_IDS_KEY] = existingIds.joinToString(",")

        val existingDates = parseUnlockedMedalDates(
            prefs[UNLOCKED_MEDAL_DATES_KEY] ?: ""
        ).toMutableMap()
        for (id in validIds) {
            existingDates[id] = pickEarlierUnlockDate(existingDates[id], restoredDates[id])
        }
        prefs[UNLOCKED_MEDAL_DATES_KEY] = serializeUnlockedMedalDates(existingDates)
    }
    android.app.backup.BackupManager(context).dataChanged()
    return validIds.size to newlyUnlockedCount
}

private fun resolveDisplayFileName(context: Context, uri: Uri, fallback: String): String {
    val queriedName = runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val colIdx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (colIdx >= 0) cursor.getString(colIdx)?.trim()?.takeIf { it.isNotEmpty() } else null
            } else {
                null
            }
        }
    }.getOrNull()
    return queriedName
        ?: uri.lastPathSegment?.substringAfterLast('/')?.trim()?.takeIf { it.isNotEmpty() }
        ?: fallback
}

/**
 * 全屏四级/三级页面：勋章备份中心（方法一：离线备份恢复密钥；方法二：Google 云端自动备份指引）
 */
@Composable
private fun AuraMedalBackupSubScreen(
    unlockedMedalIds: Set<String>,
    unlockedMedalDates: Map<String, String>,
    latestMedalKeyName: String,
    onUpdateLatestMedalKeyName: (String) -> Unit,
    exportedMedalKeyUris: List<String>,
    onUpdateExportedMedalKeyUris: (List<String>) -> Unit,
    onRestoreMedalsFromKey: suspend (Set<String>, Map<String, String>) -> Pair<Int, Int>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDarkTheme = LocalIsDarkTheme.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()

    val pageBgColor = if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val cardBgColor = if (isDarkTheme) Color(0xFF1E293B) else Color.White
    val cardBorderColor = if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0)
    val titleColor = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val bodyColor = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
    val emerald = Color(0xFF10B981)

    var isOperating by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var pendingDefaultKeyFileName by rememberSaveable { mutableStateOf("Aura.aurakey") }

    val latestUnlockedIds by rememberUpdatedState(unlockedMedalIds)
    val latestUnlockedDates by rememberUpdatedState(unlockedMedalDates)
    val latestExportedKeyUris by rememberUpdatedState(exportedMedalKeyUris)

    val createKeyLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri: Uri? ->
        MainActivity.skipNextBackgroundLock = false
        if (uri == null || isOperating) return@rememberLauncherForActivityResult
        val keyText = encodeMedalBackupKey(latestUnlockedIds, latestUnlockedDates)
        if (keyText == null) {
            statusIsError = true
            statusMessage = "暂无已解锁勋章可备份"
            return@rememberLauncherForActivityResult
        }
        val exportCount = latestUnlockedIds.count { it in AURA_RESTORABLE_MEDAL_IDS && it != "mystery_box" }
        val fallbackName = pendingDefaultKeyFileName
        isOperating = true
        scope.launch {
            try {
                val savedName = withContext(Dispatchers.IO) {
                    val written = context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(keyText.toByteArray(Charsets.UTF_8))
                        out.flush()
                        true
                    } ?: false
                    if (written) resolveDisplayFileName(context, uri, fallbackName) else null
                }
                if (savedName != null) {
                    runCatching {
                        context.contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                        )
                    }
                    val uriStr = uri.toString()
                    onUpdateExportedMedalKeyUris(latestExportedKeyUris.filter { it != uriStr } + uriStr)
                    onUpdateLatestMedalKeyName(savedName)
                    statusIsError = false
                    statusMessage = "已导出备份密钥（共 $exportCount 枚已解锁勋章）"
                } else {
                    statusIsError = true
                    statusMessage = "无法写入目标文件，请重试"
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                statusIsError = true
                statusMessage = "导出失败，请检查存储权限后重试"
            } finally {
                isOperating = false
            }
        }
    }

    val openKeyLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        MainActivity.skipNextBackgroundLock = false
        if (uri == null || isOperating) return@rememberLauncherForActivityResult
        isOperating = true
        scope.launch {
            try {
                val (rawText, pickedName) = withContext(Dispatchers.IO) {
                    val content = context.contentResolver.openInputStream(uri)?.use { input ->
                        val bytes = input.readBytes()
                        if (bytes.size > MAX_MEDAL_KEY_BYTES) {
                            null
                        } else {
                            bytes.toString(Charsets.UTF_8)
                        }
                    }
                    val displayName = resolveDisplayFileName(context, uri, "已恢复密钥文件")
                    content to displayName
                }
                val decoded = rawText?.let { decodeMedalBackupKey(it) }
                if (decoded == null) {
                    statusIsError = true
                    statusMessage = "密钥校验失败或文件已损坏，请选择有效的 .aurakey 文件"
                } else {
                    val (totalCount, newlyCount) = onRestoreMedalsFromKey(decoded.first, decoded.second)
                    val uriStr = uri.toString()
                    if (uriStr in latestExportedKeyUris) {
                        onUpdateExportedMedalKeyUris(latestExportedKeyUris.filter { it != uriStr } + uriStr)
                    }
                    onUpdateLatestMedalKeyName(pickedName)
                    statusIsError = false
                    statusMessage = if (newlyCount > 0) {
                        "恢复成功：共识别 $totalCount 枚勋章，新增解锁 $newlyCount 枚"
                    } else {
                        "恢复完成：共校验 $totalCount 枚勋章，已全部解锁"
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                statusIsError = true
                statusMessage = "读取密钥文件失败，请重试"
            } finally {
                isOperating = false
            }
        }
    }

    val cleanOldMedalKeys: () -> Unit = {
        if (!isOperating) {
            val uris = latestExportedKeyUris
            if (uris.isEmpty()) {
                statusIsError = false
                statusMessage = "暂无可清理的旧密钥"
            } else if (uris.size <= 1) {
                statusIsError = false
                statusMessage = "只有最新密钥，无需清理"
            } else {
                val latestUri = uris.last()
                val oldUris = uris.dropLast(1)
                isOperating = true
                scope.launch {
                    try {
                        val deletedCount = withContext(Dispatchers.IO) {
                            var count = 0
                            for (oldUriStr in oldUris) {
                                val oldUri = Uri.parse(oldUriStr)
                                val deleted = runCatching {
                                    android.provider.DocumentsContract.deleteDocument(
                                        context.contentResolver,
                                        oldUri
                                    )
                                }.getOrDefault(false)
                                if (deleted) {
                                    count++
                                }
                                runCatching {
                                    context.contentResolver.releasePersistableUriPermission(
                                        oldUri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                                    )
                                }
                            }
                            count
                        }
                        onUpdateExportedMedalKeyUris(listOf(latestUri))
                        statusIsError = false
                        statusMessage = if (deletedCount > 0) {
                            "已清理 $deletedCount 个旧密钥，已保留最新密钥"
                        } else {
                            "旧密钥已不存在，已保留最新密钥"
                        }
                    } finally {
                        isOperating = false
                    }
                }
            }
        }
    }

    val launchCreateKey: () -> Unit = {
        if (!isOperating) {
            val exportCount = latestUnlockedIds.count { it in AURA_RESTORABLE_MEDAL_IDS && it != "mystery_box" }
            if (exportCount == 0) {
                statusIsError = true
                statusMessage = "暂无已解锁勋章可备份"
            } else {
                val datePart = SimpleDateFormat("MMdd_HHmm", Locale.US).format(Date())
                val defaultName = "Aura_$datePart.aurakey"
                pendingDefaultKeyFileName = defaultName
                MainActivity.skipNextBackgroundLock = true
                try {
                    createKeyLauncher.launch(defaultName)
                } catch (_: Exception) {
                    MainActivity.skipNextBackgroundLock = false
                    statusIsError = true
                    statusMessage = "无法打开系统文件保存器"
                }
            }
        }
    }

    val launchOpenKey: () -> Unit = {
        if (!isOperating) {
            MainActivity.skipNextBackgroundLock = true
            try {
                openKeyLauncher.launch(arrayOf("*/*"))
            } catch (_: Exception) {
                MainActivity.skipNextBackgroundLock = false
                statusIsError = true
                statusMessage = "无法打开系统文件选择器"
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
                .padding(top = 10.dp, bottom = 16.dp)
        ) {
            AuraBackButton(
                isDark = isDarkTheme,
                onClick = {
                    if (!isOperating) {
                        onBack()
                    }
                },
                modifier = Modifier.align(Alignment.CenterStart)
            )
            Text(
                text = "勋章备份",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 方法一：离线备份密钥（创建 / 提取恢复）
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = cardBgColor,
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    val badgeTint = if (isDarkTheme) Color(0xFF34D399) else Color(0xFF059669)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color(0xFFF3F4F6)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_medal_key_round),
                                contentDescription = null,
                                tint = if (isDarkTheme) Color(0xFFFBBF24) else Color(0xFFD97706),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "方法一",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = titleColor
                            )
                            Text(
                                text = "本地加密密钥",
                                fontSize = 12.5.sp,
                                color = bodyColor
                            )
                        }
                        Surface(
                            modifier = Modifier.align(Alignment.Top),
                            shape = CircleShape,
                            color = badgeTint.copy(alpha = if (isDarkTheme) 0.16f else 0.12f),
                            border = BorderStroke(0.8.dp, badgeTint.copy(alpha = 0.28f))
                        ) {
                            Text(
                                text = "推荐",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = badgeTint,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "备份已解锁勋章，导出.aurakey 密钥文件离线保存，换机或重装后提取即可恢复。",
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = bodyColor
                    )

                    val msg = statusMessage
                    if (msg != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        val tipColor = if (statusIsError) Color(0xFFEF4444) else emerald
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = tipColor.copy(alpha = if (isDarkTheme) 0.14f else 0.08f),
                            border = BorderStroke(1.dp, tipColor.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = msg,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = if (statusIsError) {
                                    if (isDarkTheme) Color(0xFFFCA5A5) else Color(0xFFDC2626)
                                } else {
                                    if (isDarkTheme) Color(0xFF6EE7B7) else Color(0xFF047857)
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    val barBorderColor = if (isDarkTheme) Color.White.copy(alpha = 0.14f) else Color(0xFFE2E8F0)
                    val barBgColor = if (isDarkTheme) Color.White.copy(alpha = 0.05f) else Color(0xFFF8FAFC)
                    val keyPrefixColor = if (isDarkTheme) Color(0xFF34D399) else Color(0xFF059669)
                    val createBtnColor = Color(0xFF059669)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = barBgColor,
                            border = BorderStroke(1.dp, barBorderColor)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(42.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clickable(enabled = !isOperating) {
                                                AuraHaptics.perform(view)
                                                cleanOldMedalKeys()
                                            }
                                            .padding(horizontal = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "清理旧密钥（保留最新）",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = titleColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .fillMaxHeight()
                                            .background(barBorderColor)
                                    )

                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .clickable(enabled = !isOperating) {
                                                AuraHaptics.perform(view)
                                                launchOpenKey()
                                            }
                                            .padding(horizontal = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "提取",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = titleColor,
                                            maxLines = 1
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(barBorderColor)
                                )

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    Text(
                                        text = "最新密钥",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = keyPrefixColor
                                    )

                                    Spacer(modifier = Modifier.height(3.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = latestMedalKeyName.ifBlank { "暂无记录" },
                                            fontSize = 12.5.sp,
                                            fontWeight = if (latestMedalKeyName.isNotBlank()) {
                                                FontWeight.Medium
                                            } else {
                                                FontWeight.Normal
                                            },
                                            color = if (latestMedalKeyName.isNotBlank()) titleColor else bodyColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )

                                        if (latestMedalKeyName.isNotBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(keyPrefixColor.copy(alpha = 0.12f))
                                                    .clickable {
                                                        AuraHaptics.perform(view)
                                                        val clipboard = context.getSystemService(
                                                            Context.CLIPBOARD_SERVICE
                                                        ) as? ClipboardManager
                                                        clipboard?.setPrimaryClip(
                                                            ClipData.newPlainText(
                                                                "Aura 密钥文件名",
                                                                latestMedalKeyName
                                                            )
                                                        )
                                                        statusIsError = false
                                                        statusMessage = "已复制文件名：$latestMedalKeyName"
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ContentCopy,
                                                    contentDescription = "复制密钥文件名",
                                                    tint = keyPrefixColor,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Surface(
                            onClick = {
                                AuraHaptics.perform(view)
                                launchCreateKey()
                            },
                            enabled = !isOperating,
                            modifier = Modifier.size(50.dp),
                            shape = CircleShape,
                            color = createBtnColor
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "创建备份密钥",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 方法二：Google 云端自动备份指引
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = cardBgColor,
                border = BorderStroke(1.dp, cardBorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color(0xFFF3F4F6)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.google_logo),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "方法二",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = titleColor
                            )
                            Text(
                                text = "Google 云端自动备份",
                                fontSize = 12.5.sp,
                                color = bodyColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = titleColor)) {
                                    append("1.开启 Google 备份")
                                }
                                append("：在设置中找到 Google 服务，开启该应用的云端备份功能。 ")
                            },
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = bodyColor
                        )

                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = titleColor)) {
                                    append("2.卸载重装 / 换机")
                                }
                                append("：登录同一 Google 账号即可自动恢复全部勋章。")
                            },
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = bodyColor
                        )

                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = titleColor)) {
                                    append("3.提醒")
                                }
                                append("：备份前请勿点击-清除应用数据，以免清空本地存档。")
                            },
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = bodyColor
                        )
                    }
                }
            }
        }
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
            AuraHaptics.perform(view)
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
            AuraHaptics.perform(view)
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

    val infiniteTransition = rememberInfiniteTransition(label = "celebrateMedalSheen")
    val sheenProgress by infiniteTransition.animateFloat(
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
    LaunchedEffect(isRevealed) {
        if (!isRevealed) return@LaunchedEffect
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
                    AuraHaptics.perform(view)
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
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }
    }
}

/**
 * 划动选数快速预设值 (纯数字列表，消除每次重组时的重复对象与死字符串分配)
 */
private val PHOTO_COUNT_QUICK_PRESETS = listOf(3, 5, 7, MAX_FRAME_COUNT)

// 照片展示数量二级设置页面：包含顶部全宽叠层居中顶栏、动态预览卡片、4 枚档位胶囊与底部导航栏避让
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AuraSwipeCountSubScreen(
    currentCount: Int,
    onCountChange: (Int) -> Unit,
    onBack: () -> Unit,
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
        // 1. 顶部返回与居中标题 (沉浸式下推安全区)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 10.dp, bottom = 8.dp)
        ) {
            // 返回按钮
            AuraBackButton(
                isDark = isDarkTheme,
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            Text(
                text = "照片展示数量",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // 2. 核心 Hero 卡片：左展示 + 右垂直滑动拨杆双栏布局 (整体向右平移居中平衡，AuraSectionCard 22.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .auraSectionCard(isDarkTheme)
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
                // 左侧「当前展示 X 张」展示区 (居中偏左)
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "当前展示",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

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
                                color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                                lineHeight = 46.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Text(
                            text = "张",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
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
                                if (!isGrabbed) {
                                    // 距离较远时直接点按定位到手指高度
                                    val targetThumbY = down.position.y.coerceIn(topCenterYPx, bottomCenterYPx)
                                    val tapFraction = ((bottomCenterYPx - targetThumbY) / travelDistancePx).coerceIn(0f, 1f)
                                    dragFraction = tapFraction
                                    val tapStep = (tapFraction * 9f).roundToInt().coerceIn(0, 9) + 1
                                    if (tapStep != latestCount) {
                                        lastReportedStep = tapStep
                                        AuraHaptics.perform(view)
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
                                                AuraHaptics.perform(view)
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

        Spacer(modifier = Modifier.height(18.dp))

        // 3. 灵感快捷预设按钮组
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .auraSectionCard(isDarkTheme)
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "快速预设",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1E293B)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PHOTO_COUNT_QUICK_PRESETS.forEach { count ->
                        val isCurrent = count == activeCount
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isCurrent) Color(0xFF10B981) else if (isDarkTheme) Color(0xFF334155) else Color(0xFFF1F5F9)
                                )
                                .clickable {
                                    if (count != currentCount) {
                                        AuraHaptics.perform(view)
                                        onCountChange(count)
                                    }
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${count}张",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrent) Color.White else if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF475569)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 4. 实况矩阵预览卡片 (实时展现主页图库分布)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .auraSectionCard(isDarkTheme)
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
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1E293B)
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
                                color = if (isActivated) Color.White else Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================================
// 🔒 [二级全屏面板：应用锁定与生物识别安全中心 - AuraAppLockSubScreen]
// 【灵魂三问】：
// 1. 这是什么？
//    - 这是 Aura 21.0 的硬件级应用安全锁配置全屏二级页面。
// 2. 它能干什么？
//    - 控制应用私密锁总开关（调用系统 BiometricPrompt 校验合法性后开启/关闭）；
//    - 与 AuraTotpManager 保持互斥防冲突机制，确保生物识别与两步验证明确解耦、按序兜底不发生死锁；
//    - 提供“离开后立即锁定”、“5 分钟”、“15 分钟”等阶梯超时自动锁定时长选项；
//    - 详细展示生物密钥在系统安全飞地（TEE/SE）中的防护原理说明，让用户清晰感知安全边界。
// 3. 怎么调整参数？
//    - 超时预设：修改 APP_LOCK_TIMEOUT_OPTIONS 列表中的分钟阶梯（0代表立即锁定）。
//    - 开关外观与卡片圆角：修改 RoundedCornerShape(16.dp) 与 SwitchDefaults.colors。
// =========================================================================================

/**
 * 隐私应用锁自动锁定时长选项数据模型与顶层静态预设列表
 */
private data class AuraLockTimeoutOption(
    val minutes: Int,
    val title: String,
    val description: String
)

private val APP_LOCK_TIMEOUT_OPTIONS = listOf(
    AuraLockTimeoutOption(0, "立即", "离开 立即锁定"),
    AuraLockTimeoutOption(5, "5 分钟后", "离开 5 分钟后"),
    AuraLockTimeoutOption(15, "15 分钟后", "离开 15 分钟后")
)

@Composable
private fun AuraAppLockSubScreen(
    isBiometricEnabled: Boolean,
    currentTimeout: Int,
    onToggleBiometric: (Boolean) -> Unit,
    onTimeoutChange: (Int) -> Unit,
    onBack: () -> Unit,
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
        // 1. 顶部返回栏与居中标题 (沉浸式下推安全区)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 10.dp, bottom = 16.dp)
        ) {
            AuraBackButton(
                isDark = isDarkTheme,
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            Text(
                text = "应用锁定",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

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
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isBiometricEnabled) "启动应用/返回前台时验证身份" else "使用设备指纹/面容/密码",
                        fontSize = 12.5.sp,
                        color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                AuraToggleSwitch(
                    checked = isBiometricEnabled,
                    onCheckedChange = { targetState ->
                        AuraHaptics.perform(view)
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
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
            )

            AuraSectionCard(isDark = isDarkTheme) {
                APP_LOCK_TIMEOUT_OPTIONS.forEachIndexed { index, option ->
                    val isSelected = (currentTimeout == option.minutes)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = isBiometricEnabled) {
                                AuraHaptics.perform(view)
                                onTimeoutChange(option.minutes)
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.title,
                                fontSize = 15.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isDarkTheme) (if (isSelected) Color(0xFFF1F5F9) else Color(0xFFCBD5E1)) else (if (isSelected) Color(0xFF0F172A) else Color(0xFF334155))
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = option.description,
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }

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
                        AuraCardDivider(
                            isDark = isDarkTheme,
                            startPadding = 16.dp,
                            endPadding = 16.dp
                        )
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

private fun calculateAppCacheSizeBytes(context: Context): Long {
    fun getDirectorySize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var total = 0L
        val files = dir.listFiles() ?: return 0L
        for (file in files) {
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
        totalBytes += getDirectorySize(context.cacheDir)
        totalBytes += getDirectorySize(context.externalCacheDir)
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

/**
 * 🌟 扫描下载目录中的所有 .apk 安装包文件大小，并返回 (字节大小 to MB)
 */
private fun calculateApkCacheSize(context: Context): Pair<Long, Float> {
    var totalBytes = 0L
    try {
        val downloadDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        if (downloadDir != null && downloadDir.exists()) {
            downloadDir.listFiles { file -> file.isFile && file.name.endsWith(APK_EXTENSION, ignoreCase = true) }
                ?.forEach { apk ->
                    totalBytes += apk.length()
                }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    val mb = (totalBytes.toDouble() / (1024.0 * 1024.0)).toFloat()
    return totalBytes to mb
}

/**
 * 🌟 一键粉碎删除下载目录下的所有 .apk 安装包文件：
 * 物理扫描并彻底删除 context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) 下所有遗留的 .apk 文件，
 * 包含 OTA 增量更新包及历史遗留安装包，深层释放应用专有外部存储空间。
 */
private fun deleteApkFiles(context: Context) {
    try {
        val downloadDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        if (downloadDir != null && downloadDir.exists()) {
            downloadDir.listFiles { file -> file.isFile && file.name.endsWith(APK_EXTENSION, ignoreCase = true) }
                ?.forEach { apk ->
                    try {
                        apk.delete()
                    } catch (e: Exception) {
                        e.printStackTrace()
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
    onBack: () -> Unit,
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

    // 当前待激活或已激活的 Base32 密钥
    var currentSecret by remember {
        mutableStateOf(AuraTotpManager.getSecret(context) ?: AuraTotpManager.generateSecret())
    }

    // 官方 URI 与原生二维码 Bitmap
    val totpUri = remember(currentSecret) { AuraTotpManager.getTotpUri(currentSecret) }
    val qrBitmap = remember(currentSecret) { AuraTotpManager.generateQrBitmap(totpUri, 512) }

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
            AuraHaptics.perform(view)
            if (inputCode.length != 6) {
                Toast.makeText(context, "请输入 6 位动态口令", Toast.LENGTH_SHORT).show()
            } else {
                isVerifying = true
                val verified = AuraTotpManager.verifyTotpWithSecret(currentSecret, inputCode)
                if (verified) {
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
                    AuraHaptics.perform(view)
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

    val textPrimary = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val textSecondary = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        // 1. 顶部返回栏与居中标题 (固定在顶部，不随内容滚动)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 10.dp, bottom = 12.dp)
        ) {
            AuraBackButton(
                isDark = isDarkTheme,
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            Text(
                text = "身份验证器",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 2. 下方可滚动内容容器 (固定标题栏下方，接入 imePadding 与 verticalScroll)
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(scrollState)
        ) {

        if (!isBound) {
            // =========================================================================
            // 🟡 [未绑定态] 官方双通道引导 + 二维码 + 密钥复制 + 激活核验
            // =========================================================================

            // A. 顶部状态说明卡片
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
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "由谷歌公司设计",
                            fontSize = 12.sp,
                            color = textSecondary,
                            lineHeight = 16.sp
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
                                platformStyle = @Suppress("DEPRECATION") androidx.compose.ui.text.PlatformTextStyle(
                                    includeFontPadding = false
                                )
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // B. 官方直连通道：一键添加至 Google 身份验证器
            Button(
                onClick = {
                    AuraHaptics.perform(view)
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
                        text = "一键添加至 Google 身份验证器",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // C. 二维码扫码通道 (220.dp 原生黑白矩阵高对比容器)
            Text(
                text = "2.扫描下方二维码添加",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = textSecondary,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .auraSectionCard(isDarkTheme)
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
                                width = 1.dp,
                                color = if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "TOTP 二维码",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "打开 Google 身份验证器、Microsoft Authenticator 扫描上方二维码",
                        fontSize = 11.5.sp,
                        color = textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // D. 手动密钥通道 (4 位一组排版 + 一键复制)
            Text(
                text = "3.无法扫码？手动添加密钥",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = textSecondary,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .auraSectionCard(isDarkTheme)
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
                                AuraHaptics.perform(view)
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

            Spacer(modifier = Modifier.height(20.dp))

            // E. 激活核验通道 (6 格数字输入 + 立即核验并绑定按钮)
            Text(
                text = "4.核验并激活",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = textSecondary,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewRequester(verifyCardBringIntoView)
                    .auraSectionCard(isDarkTheme)
                    .padding(18.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "请输入身份验证器中的 6 位动态口令：",
                        fontSize = 12.5.sp,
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
                                            .background(if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFF8FAFC))
                                            .border(
                                                width = if (isFocusedBox) 2.dp else 1.dp,
                                                color = if (isFocusedBox) Color(0xFF10B981)
                                                else if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0),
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
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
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
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "账户: Jeesemmy-Aura",
                            fontSize = 12.sp,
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
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (isLockEnabled) "进入应用时验证6位动态口令" else "已关闭",
                            fontSize = 12.5.sp,
                            color = textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    AuraToggleSwitch(
                        checked = isLockEnabled,
                        onCheckedChange = { checked ->
                            AuraHaptics.perform(view)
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
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = textSecondary,
                modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
            )

            AuraSectionCard(isDark = isDarkTheme) {
                // 1. 查看备用恢复码
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            AuraHaptics.perform(view)
                            currentBackupCodes = AuraTotpManager.getBackupCodes(context)
                            backupCodesDialogTitle = "备用恢复码"
                            showBackupCodesDialog = true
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
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = textPrimary
                        )
                        Text(
                            text = "用于无法使用验证器App时应急单次解锁",
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                    }
                    Text(
                        text = "›",
                        fontSize = 18.sp,
                        color = textSecondary
                    )
                }

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0)
                )

                // 2. 重新绑定密钥
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            AuraHaptics.perform(view)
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
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = textPrimary
                        )
                        Text(
                            text = "更换验证器设备或重新生成新密钥",
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                    }
                    Text(
                        text = "›",
                        fontSize = 18.sp,
                        color = textSecondary
                    )
                }

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0)
                )

                // 3. 解除绑定 (危险红字操作)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            AuraHaptics.perform(view)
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
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFEF4444)
                        )
                        Text(
                            text = "清除密钥并关闭验证器锁定",
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                    }
                    Text(
                        text = "›",
                        fontSize = 18.sp,
                        color = textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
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
                AuraHaptics.perform(view)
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
    val textPrimary = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = if (isDark) Color(0xFF1E293B) else Color.White,
            border = BorderStroke(1.dp, if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "请妥善保管以下 8 位备用恢复码。当无法接收动态口令时可用于应急解锁。每组仅可单次使用，使用后自动销毁。",
                    fontSize = 12.5.sp,
                    color = textSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2 列网格展示恢复码
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC))
                        .border(
                            width = 1.dp,
                            color = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0),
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
                                            .background(if (isDark) Color(0xFF1E293B) else Color.White)
                                            .border(
                                                width = 1.dp,
                                                color = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0),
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
                            AuraHaptics.perform(view)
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
                        border = BorderStroke(1.dp, if (isDark) Color(0xFF475569) else Color(0xFFCBD5E1))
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
    val textPrimary = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val scope = rememberCoroutineScope()

    var inputCode by remember { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = if (isDark) Color(0xFF1E293B) else Color.White,
            border = BorderStroke(1.dp, if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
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
                        focusedTextColor = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                        unfocusedTextColor = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                        focusedPlaceholderColor = if (isDark) Color(0xFF94A3B8).copy(alpha = 0.7f) else Color(0xFF64748B).copy(alpha = 0.7f),
                        unfocusedPlaceholderColor = if (isDark) Color(0xFF94A3B8).copy(alpha = 0.7f) else Color(0xFF64748B).copy(alpha = 0.7f),
                        cursorColor = confirmButtonColor,
                        focusedBorderColor = confirmButtonColor,
                        unfocusedBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0)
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
                            AuraHaptics.perform(view)
                            val clean = inputCode.trim()
                            if (clean.isEmpty()) {
                                Toast.makeText(context, "请输入验证码", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            isVerifying = true
                            val ok = AuraTotpManager.verifyTotpOrBackup(context, clean)
                            if (ok) {
                                isVerifying = false
                                onVerified()
                            } else {
                                AuraHaptics.perform(view)
                                Toast.makeText(context, "验证码错误或恢复码已失效", Toast.LENGTH_SHORT).show()
                                scope.launch {
                                    delay(300L)
                                    inputCode = ""
                                    isVerifying = false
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
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDarkTheme = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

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
        // 1. 顶部返回栏与居中标题 (沉浸式下推安全区)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 10.dp, bottom = 16.dp)
        ) {
            AuraBackButton(
                isDark = isDarkTheme,
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            Text(
                text = "存储空间",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // 2. 中央 Hero 卡片：大尺寸展示当前缓存大小与状态 (极简瘦身版)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .auraSectionCard(isDarkTheme)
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
                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1E293B)
                    )
                    if (sizeUnit.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = sizeUnit,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (sizeValue == "0") "已完成清理" else "包含图片缓存与临时数据",
                    fontSize = 12.sp,
                    color = if (sizeValue == "0") Color(0xFF10B981) else Color(0xFF94A3B8)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. 一键清理核心大按钮 (智能沉睡与唤醒：有缓存高亮可点，无缓存变暗进入已清理状态)
        val isButtonEnabled = !isCleaning && !isLoading && hasEffectiveCache
        Button(
            onClick = {
                if (isCleaning) return@Button
                if (hasEffectiveCache) {
                    AuraHaptics.perform(haptic)
                    isCleaning = true
                    scope.launch {
                        try {
                            withContext(Dispatchers.IO + kotlinx.coroutines.NonCancellable) {
                                try {
                                    // 1. 深度清理图片缓存与应用内部及外部私有缓存
                                    context.imageLoader.diskCache?.clear()
                                    context.imageLoader.memoryCache?.clear()

                                    val clearDirectory: (File?) -> Unit = { dir ->
                                        dir?.listFiles()?.forEach { file ->
                                            try {
                                                file.deleteRecursively()
                                            } catch (e: Exception) {
                                                e.printStackTrace()
                                            }
                                        }
                                    }
                                    clearDirectory(context.cacheDir)
                                    clearDirectory(context.externalCacheDir)

                                    // 2. 若勾选安装包，则一键粉碎下载目录下的所有 .apk 安装包
                                    if (isApkSelected) {
                                        deleteApkFiles(context)
                                    }

                                    // 3. 联动刷新桌面微件：缓存清理后立即主动触发桌面小组件全量刷新，重新生成位图防止小组件失去缓存位图变空白
                                    runCatching {
                                        com.example.wxxx.widget.AuraWidgetProvider.refreshAllWidgets(context)
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }

                                val updatedCache = calculateAppCacheSizeBytes(context)
                                val (updatedApkBytes, updatedApkMB) = if (isApkSelected) {
                                    0L to 0f
                                } else {
                                    calculateApkCacheSize(context)
                                }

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
                            AuraHaptics.perform(haptic)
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
                disabledContainerColor = if (isDarkTheme) Color(0xFF334155).copy(alpha = 0.5f) else Color(0xFFF59E0B).copy(alpha = 0.45f),
                disabledContentColor = if (isDarkTheme) Color(0xFF94A3B8) else Color.White.copy(alpha = 0.8f)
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

        Spacer(modifier = Modifier.height(16.dp))

        // 4. [新增] 更新安装包扫描清理卡片 (极简单行排版 + 动态明暗状态感应)
        val hasApk = apkSizeMB > 0f
        val cardAlpha by animateFloatAsState(
            targetValue = if (hasApk) 1f else 0.5f,
            animationSpec = tween(durationMillis = 250),
            label = "apkCardAlpha"
        )

        Surface(
            onClick = {
                if (hasApk) {
                    isApkSelected = !isApkSelected
                }
            },
            enabled = hasApk,
            shape = AuraCardShape,
            color = auraCardBackgroundColor(isDarkTheme),
            border = BorderStroke(1.dp, auraCardBorderColor(isDarkTheme)),
            modifier = Modifier
                .fillMaxWidth()
                .alpha(cardAlpha)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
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
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1E293B),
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
                                    if (isDarkTheme) Color(0xFF334155).copy(alpha = 0.5f) else Color(0xFFF1F5F9)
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
                                Color(0xFF94A3B8)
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
                        uncheckedColor = if (isDarkTheme) Color(0xFF64748B) else Color(0xFFCBD5E1),
                        checkmarkColor = if (isDarkTheme) Color(0xFF0F172A) else Color.White
                    )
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

private const val AURA_LATEST_RELEASE_URL = "https://github.com/Jeesemmy/Aura/releases/latest"

/**
 * 二维码相册持久化引擎：
 * 1. 禁用自动缩放（inScaled = false）保持 1000×1000 原始高清锐度，将内存占用严格控制在 ~3.8MB；
 * 2. Android 9 及以下前置校验 WRITE_EXTERNAL_STORAGE 权限兜底；Android 10+ 走 Scoped Storage 零权限沙箱；
 * 3. 基于 MediaStore IS_PENDING 状态实施原子写入保护，写入过程中对系统相册隐藏，避免其他应用读到损坏的半截文件；
 * 4. 异常回滚机制：若写入中断或异常，立即调用 resolver.delete 清理相册中残留的 0 字节损坏记录；
 * 5. finally 块中显式调用 bitmap.recycle() 回收原生位图内存，防止 Native 堆内存峰值与连续保存引起的 GC 抖动。
 */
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
            // 2. 禁用密度自动缩放，锁定原始 1000x1000 像素精准解码保持高清锐度 (内存占用硬核降至 ~3.8MB)
            val options = BitmapFactory.Options().apply {
                inScaled = false
            }
            val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.ic_aura_download_qr, options)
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
 * 将线性索引差值归一化为圆环上的最短有向圆弧距离 (-N/2, +N/2]
 */
private fun wrapRingDelta(rawDelta: Float, count: Int): Float {
    val n = count.toFloat()
    val half = n * 0.5f
    var wrapped = ((rawDelta + half) % n + n) % n - half
    if (wrapped <= -half) wrapped += n
    return wrapped
}

/**
 * 🐙 GitHub 专属二级页面：首尾相连 360° 无限循环圆柱卡包（全程纯手势静态呈现，零传感器开销）
 */
@Composable
private fun AuraGitHubSubScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val isDarkTheme = LocalIsDarkTheme.current

    val cards = remember {
        listOf(
            GitHubWalletCardSpec(
                id = "aura",
                headerLabel = "GitHub",
                accentColor = Color(0xFF8B949E)
            ),
            GitHubWalletCardSpec(
                id = "gemini",
                headerLabel = "Gemini",
                accentColor = Color(0xFF4285F4),
                iconRes = R.drawable.ic_gemini_color,
                iconTint = Color.Unspecified
            ),
            GitHubWalletCardSpec(
                id = "antigravity",
                headerLabel = "Antigravity",
                accentColor = Color(0xFF38BDF8),
                iconRes = R.drawable.ic_antigravity,
                iconTint = Color.Unspecified
            ),
            GitHubWalletCardSpec(
                id = "aura_app",
                headerLabel = "Aura",
                accentColor = Color(0xFF63B939),
                iconRes = R.drawable.ic_aura_logo,
                iconTint = Color.Unspecified
            )
        )
    }

    val scrollProgress = remember { Animatable(0f) }
    val activeCardIndex by remember {
        derivedStateOf {
            ((scrollProgress.value.roundToInt() % cards.size) + cards.size) % cards.size
        }
    }
    val snapSpring = remember { spring<Float>(dampingRatio = 0.84f, stiffness = 460f) }
    val dragStepPx = with(density) { 105.dp.toPx() }
    val velocityTracker = remember { VelocityTracker() }

    var lastFeedbackIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(activeCardIndex) {
        if (activeCardIndex != lastFeedbackIndex) {
            lastFeedbackIndex = activeCardIndex
            AuraHaptics.perform(view)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(vertical = 6.dp)
    ) {
        // 1. 顶部返回栏与居中标题 (对齐全应用二级页面极简留白)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 12.dp)
        ) {
            AuraBackButton(
                isDark = isDarkTheme,
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            Text(
                text = "GitHub",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 2. 360° 无限循环圆柱卡包容器（支持无限双向垂直拖拽、惯性磁吸与最短圆弧点击滚转）
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds()
                .pointerInput(cards.size, dragStepPx) {
                    detectVerticalDragGestures(
                        onDragStart = {
                            velocityTracker.resetTracking()
                            scope.launch { scrollProgress.stop() }
                        },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            velocityTracker.addPointerInputChange(change)
                            val deltaProgress = -dragAmount / dragStepPx
                            val nextProgress = scrollProgress.value + deltaProgress
                            scope.launch {
                                scrollProgress.snapTo(nextProgress)
                            }
                        },
                        onDragEnd = {
                            val velocityY = velocityTracker.calculateVelocity().y
                            val progressVelocity = (-velocityY / dragStepPx).coerceIn(-12f, 12f)
                            val projected = scrollProgress.value + progressVelocity * 0.14f
                            val targetIndex = projected.roundToInt()
                            scope.launch {
                                scrollProgress.animateTo(
                                    targetValue = targetIndex.toFloat(),
                                    animationSpec = snapSpring,
                                    initialVelocity = progressVelocity
                                )
                            }
                        },
                        onDragCancel = {
                            val targetIndex = scrollProgress.value.roundToInt()
                            scope.launch {
                                scrollProgress.animateTo(
                                    targetValue = targetIndex.toFloat(),
                                    animationSpec = snapSpring
                                )
                            }
                        }
                    )
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                cards.forEachIndexed { index, card ->
                    AuraGitHubHoloCard(
                        spec = card,
                        isExpanded = index == activeCardIndex,
                        deltaProvider = { wrapRingDelta(index - scrollProgress.value, cards.size) },
                        onClick = {
                            if (index != activeCardIndex) {
                                val current = scrollProgress.value
                                val shortestDelta = wrapRingDelta(index - current, cards.size)
                                val target = (current + shortestDelta).roundToInt().toFloat()
                                scope.launch {
                                    scrollProgress.animateTo(
                                        targetValue = target,
                                        animationSpec = snapSpring
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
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
 * 🌟 高质感环形圆柱滚轮卡面：在 layout/graphicsLayer/drawWithCache 阶段完成 360° 闭合圆柱映射与玻璃光影，全程零重组
 */
@Composable
private fun AuraGitHubHoloCard(
    spec: GitHubWalletCardSpec,
    isExpanded: Boolean,
    deltaProvider: () -> Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAuraCard = spec.id == "aura"
    val isGeminiCard = spec.id == "gemini"
    val isAntigravityCard = spec.id == "antigravity"
    val isAuraBrandCard = spec.id == "aura_app"
    val cardShape = remember { RoundedCornerShape(24.dp) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(236.dp)
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                layout(placeable.width, placeable.height) {
                    val angleRad = deltaProvider().toDouble() * (Math.PI / 2.0)
                    val depthCos = kotlin.math.cos(angleRad).toFloat()
                    val dynamicZ = 100f + depthCos * 50f
                    placeable.placeRelative(0, 0, zIndex = dynamicZ)
                }
            }
            .graphicsLayer {
                val wrappedDelta = deltaProvider()
                val absDelta = kotlin.math.abs(wrappedDelta)
                val focusFactor = (1f - absDelta).coerceIn(0f, 1f)
                val angleRad = wrappedDelta.toDouble() * (Math.PI / 2.0)
                val sinAngle = kotlin.math.sin(angleRad).toFloat()
                val depthCos = kotlin.math.cos(angleRad).toFloat()

                translationY = 54.dp.toPx() * sinAngle

                val cardScale = 0.92f + 0.08f * depthCos
                scaleX = cardScale
                scaleY = cardScale

                alpha = ((1.85f - absDelta) / 0.70f).coerceIn(0f, 1f)

                shadowElevation = (4.dp + 14.dp * focusFactor).toPx()
                shape = cardShape
                clip = true
                ambientShadowColor = Color.Black.copy(alpha = 0.24f + 0.18f * focusFactor)
                spotShadowColor = spec.accentColor.copy(alpha = 0.08f + 0.22f * focusFactor)
            }
            .clickable(enabled = !isExpanded, onClick = onClick)
            .drawWithCache {
                val w = size.width
                val h = size.height
                val cornerRadiusPx = 24.dp.toPx()
                val strokeWidthPx = 1.dp.toPx()
                val halfStrokePx = strokeWidthPx / 2f
                val borderStroke = Stroke(width = strokeWidthPx)

                // 1.dp 渐变光泽边框 (卡片 1 冷银灰暗夜边界，卡片 2 冰蓝-淡紫边界，卡片 3 冰青-薄荷绿边界，卡片 4 珠光钛白立体微棱边框)
                val cardBorderBrush = Brush.linearGradient(
                    colors = when {
                        isAuraCard -> listOf(
                            Color(0xFFC9D1D9).copy(alpha = 0.42f),
                            Color(0xFF8B949E).copy(alpha = 0.28f),
                            Color(0xFF30363D).copy(alpha = 0.48f),
                            Color(0xFF161B22).copy(alpha = 0.28f)
                        )
                        isGeminiCard -> listOf(
                            Color(0xFFA8C7FA).copy(alpha = 0.46f),
                            Color(0xFF4285F4).copy(alpha = 0.36f),
                            Color(0xFF9B72CB).copy(alpha = 0.34f),
                            Color(0xFF161333).copy(alpha = 0.28f)
                        )
                        isAntigravityCard -> listOf(
                            Color(0xFF7DD3FC).copy(alpha = 0.44f),
                            Color(0xFF38BDF8).copy(alpha = 0.36f),
                            Color(0xFF10B981).copy(alpha = 0.34f),
                            Color(0xFF0D1F2D).copy(alpha = 0.28f)
                        )
                        else -> listOf(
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
                    colors = when {
                        isAuraCard -> listOf(
                            Color.Transparent,
                            Color(0xFFF0F6FC).copy(alpha = 0.44f),
                            Color(0xFF8B949E).copy(alpha = 0.34f),
                            Color(0xFFC9D1D9).copy(alpha = 0.38f),
                            Color.Transparent
                        )
                        isGeminiCard -> listOf(
                            Color.Transparent,
                            Color(0xFFE8EAED).copy(alpha = 0.48f),
                            Color(0xFF4285F4).copy(alpha = 0.38f),
                            Color(0xFF9B72CB).copy(alpha = 0.40f),
                            Color.Transparent
                        )
                        isAntigravityCard -> listOf(
                            Color.Transparent,
                            Color(0xFFE0F2FE).copy(alpha = 0.46f),
                            Color(0xFF38BDF8).copy(alpha = 0.38f),
                            Color(0xFF10B981).copy(alpha = 0.36f),
                            Color.Transparent
                        )
                        else -> listOf(
                            Color.Transparent,
                            Color(0xFFFFFFFF).copy(alpha = 0.98f),
                            Color(0xFF94A3B8).copy(alpha = 0.44f),
                            Color(0xFF34D399).copy(alpha = 0.40f),
                            Color.Transparent
                        )
                    }
                )

                // 滚转斜向柔和镜面扫光笔刷（停稳焦点时收敛于左上角环境微光）
                val sweepWidth = (w * 0.62f).coerceAtLeast(180f)
                val sweepHeight = (h * 0.90f).coerceAtLeast(180f)
                val sweepHighlightBrush = Brush.linearGradient(
                    colors = when {
                        isAuraCard -> listOf(
                            Color.Transparent,
                            Color(0xFFF0F6FC).copy(alpha = 0.09f),
                            Color(0xFF8B949E).copy(alpha = 0.05f),
                            Color.Transparent
                        )
                        isGeminiCard -> listOf(
                            Color.Transparent,
                            Color(0xFFA8C7FA).copy(alpha = 0.11f),
                            Color(0xFF9B72CB).copy(alpha = 0.06f),
                            Color.Transparent
                        )
                        isAntigravityCard -> listOf(
                            Color.Transparent,
                            Color(0xFF7DD3FC).copy(alpha = 0.11f),
                            Color(0xFF6EE7B7).copy(alpha = 0.06f),
                            Color.Transparent
                        )
                        else -> listOf(
                            Color.Transparent,
                            Color(0xFFFFFFFF).copy(alpha = 0.44f),
                            Color(0xFF94A3B8).copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    },
                    start = Offset(-sweepWidth * 0.45f, -sweepHeight * 0.35f),
                    end = Offset(sweepWidth * 0.45f, sweepHeight * 0.35f)
                )

                // 🎨 卡片 1 专属：GitHub Obsidian 纯黑暗夜山湖画作资源（120Hz 零分配预缓存）
                val horizonY = h * 0.66f
                val skyBrush = if (isAuraCard && h > 0f) {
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

                val auroraGlowBrush = if (isAuraCard && w > 0f && h > 0f) {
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

                val warmHorizonGlowBrush = if (isAuraCard && w > 0f && h > 0f) {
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

                val starPositions = if (isAuraCard && w > 0f && h > 0f) {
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
                val starRadii = if (isAuraCard) {
                    floatArrayOf(
                        1.2f.dp.toPx(), 1.6f.dp.toPx(), 1.1f.dp.toPx(), 1.8f.dp.toPx(),
                        1.2f.dp.toPx(), 1.0f.dp.toPx(), 1.4f.dp.toPx(), 0.9f.dp.toPx(),
                        1.3f.dp.toPx(), 1.0f.dp.toPx(), 1.1f.dp.toPx(), 0.9f.dp.toPx()
                    )
                } else FloatArray(0)
                val starColors = if (isAuraCard) {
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
                val starTrailPath = if (isAuraCard && starPositions.size >= 5) {
                    Path().apply {
                        moveTo(starPositions[0].x, starPositions[0].y)
                        lineTo(starPositions[1].x, starPositions[1].y)
                        lineTo(starPositions[2].x, starPositions[2].y)
                        lineTo(starPositions[3].x, starPositions[3].y)
                        lineTo(starPositions[4].x, starPositions[4].y)
                    }
                } else null
                val starTrailStroke = if (isAuraCard) {
                    Stroke(width = 0.6.dp.toPx(), cap = StrokeCap.Round)
                } else null
                val starTrailColor = Color(0xFF8B949E).copy(alpha = 0.22f)

                val farMountainPath = if (isAuraCard && w > 0f && h > 0f) {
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
                val farMountainBrush = if (isAuraCard && h > 0f) {
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF161B22), Color(0xFF090C10)),
                        startY = h * 0.34f,
                        endY = horizonY
                    )
                } else null
                val farRimPath = if (isAuraCard && w > 0f && h > 0f) {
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
                val farRimStroke = if (isAuraCard) {
                    Stroke(width = 0.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                } else null
                val farRimColor = Color(0xFF484F58).copy(alpha = 0.42f)

                val mainMountainPath = if (isAuraCard && w > 0f && h > 0f) {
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
                val mainMountainBrush = if (isAuraCard && h > 0f) {
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF161B22), Color(0xFF0D1117)),
                        startY = h * 0.27f,
                        endY = horizonY
                    )
                } else null
                val mainRimPath = if (isAuraCard && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(w * 0.49f, h * 0.49f)
                        lineTo(w * 0.68f, h * 0.27f)
                        lineTo(w * 0.83f, h * 0.44f)
                        lineTo(w * 0.93f, h * 0.49f)
                        lineTo(w, h * 0.47f)
                    }
                } else null
                val mainRimBrush = if (isAuraCard && w > 0f) {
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
                val mainRimStroke = if (isAuraCard) {
                    Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                } else null

                val nearShorePath = if (isAuraCard && w > 0f && h > 0f) {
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

                val lakeBrush = if (isAuraCard && h > 0f) {
                    Brush.verticalGradient(
                        0.00f to Color(0xFF0D1117),
                        0.42f to Color(0xFF090C10),
                        1.00f to Color(0xFF010409),
                        startY = horizonY,
                        endY = h
                    )
                } else null

                val lakeAuroraBrush = if (isAuraCard && w > 0f && h > 0f) {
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

                val reflectionPath = if (isAuraCard && w > 0f && h > 0f) {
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
                val reflectionBrush = if (isAuraCard && h > 0f) {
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

                val horizonMistBrush = if (isAuraCard && w > 0f) {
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
                val rippleStartX = if (isAuraCard) floatArrayOf(w * 0.46f, w * 0.52f, w * 0.57f, w * 0.60f) else FloatArray(0)
                val rippleEndX = if (isAuraCard) floatArrayOf(w * 0.88f, w * 0.83f, w * 0.79f, w * 0.74f) else FloatArray(0)
                val rippleY = if (isAuraCard) {
                    floatArrayOf(
                        horizonY + lakeH * 0.16f,
                        horizonY + lakeH * 0.34f,
                        horizonY + lakeH * 0.54f,
                        horizonY + lakeH * 0.75f
                    )
                } else FloatArray(0)
                val rippleColors = if (isAuraCard) {
                    arrayOf(
                        Color(0xFFC9D1D9).copy(alpha = 0.26f),
                        Color(0xFFC9D1D9).copy(alpha = 0.19f),
                        Color(0xFFC9D1D9).copy(alpha = 0.14f),
                        Color(0xFF8B949E).copy(alpha = 0.12f)
                    )
                } else emptyArray()
                val rippleStrokePx = 0.9.dp.toPx()

                // 🌌 卡片 2 专属：Gemini 深空靛蓝星云与四芒星画作资源（120Hz 零分配预缓存）
                val geminiBaseBrush = if (isGeminiCard && h > 0f) {
                    Brush.verticalGradient(
                        0.00f to Color(0xFF060914),
                        0.50f to Color(0xFF0C1631),
                        1.00f to Color(0xFF161333),
                        startY = 0f,
                        endY = h
                    )
                } else null

                val geminiBlueNebulaBrush = if (isGeminiCard && w > 0f && h > 0f) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF4285F4).copy(alpha = 0.30f),
                            Color(0xFF4285F4).copy(alpha = 0.11f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.72f, h * 0.44f),
                        radius = w * 0.54f
                    )
                } else null

                val geminiVioletNebulaBrush = if (isGeminiCard && w > 0f && h > 0f) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF9B72CB).copy(alpha = 0.26f),
                            Color(0xFF9B72CB).copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.85f, h * 0.65f),
                        radius = w * 0.48f
                    )
                } else null

                val geminiRoseNebulaBrush = if (isGeminiCard && w > 0f && h > 0f) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFD96570).copy(alpha = 0.14f),
                            Color(0xFFD96570).copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.62f, h * 0.77f),
                        radius = w * 0.36f
                    )
                } else null

                val geminiHeroStarHaloBrush = if (isGeminiCard && w > 0f && h > 0f) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFA8C7FA).copy(alpha = 0.20f),
                            Color(0xFF4285F4).copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.76f, h * 0.44f),
                        radius = w * 0.19f
                    )
                } else null

                val geminiOrbitPathPrimary = if (isGeminiCard && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(w * 0.28f, h * 0.88f)
                        cubicTo(
                            w * 0.48f, h * 0.66f,
                            w * 0.72f, h * 0.40f,
                            w * 1.04f, h * 0.16f
                        )
                    }
                } else null
                val geminiOrbitBrushPrimary = if (isGeminiCard && w > 0f) {
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFFA8C7FA).copy(alpha = 0.26f),
                            Color(0xFFD7AEFB).copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        startX = w * 0.28f,
                        endX = w * 1.04f
                    )
                } else null
                val geminiOrbitStrokePrimary = if (isGeminiCard) {
                    Stroke(width = 0.9.dp.toPx(), cap = StrokeCap.Round)
                } else null

                val geminiOrbitPathSecondary = if (isGeminiCard && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(w * 0.44f, h * 1.02f)
                        cubicTo(
                            w * 0.62f, h * 0.80f,
                            w * 0.82f, h * 0.58f,
                            w * 1.03f, h * 0.42f
                        )
                    }
                } else null
                val geminiOrbitBrushSecondary = if (isGeminiCard && w > 0f) {
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF9B72CB).copy(alpha = 0.20f),
                            Color(0xFFA8C7FA).copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        startX = w * 0.44f,
                        endX = w * 1.03f
                    )
                } else null
                val geminiOrbitStrokeSecondary = if (isGeminiCard) {
                    Stroke(width = 0.65.dp.toPx(), cap = StrokeCap.Round)
                } else null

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

                val geminiStarPaths = if (isGeminiCard && w > 0f && h > 0f) {
                    arrayOf(
                        createFourPointStarPath(w * 0.76f, h * 0.44f, 13.dp.toPx()),
                        createFourPointStarPath(w * 0.60f, h * 0.26f, 7.5.dp.toPx()),
                        createFourPointStarPath(w * 0.87f, h * 0.68f, 8.5.dp.toPx()),
                        createFourPointStarPath(w * 0.53f, h * 0.73f, 5.dp.toPx()),
                        createFourPointStarPath(w * 0.90f, h * 0.28f, 4.5.dp.toPx())
                    )
                } else emptyArray()

                val geminiStarColors = if (isGeminiCard) {
                    arrayOf(
                        Color(0xFFE8EAED).copy(alpha = 0.92f),
                        Color(0xFFA8C7FA).copy(alpha = 0.84f),
                        Color(0xFFD7AEFB).copy(alpha = 0.80f),
                        Color(0xFFA8C7FA).copy(alpha = 0.68f),
                        Color(0xFFE8EAED).copy(alpha = 0.64f)
                    )
                } else emptyArray()

                // 🪐 卡片 3 专属：Antigravity 零重力轨道与量子光井画作资源（120Hz 零分配预缓存）
                val agWellCenterX = w * 0.72f
                val agWellCenterY = h * 0.58f
                val agBaseBrush = if (isAntigravityCard && h > 0f) {
                    Brush.verticalGradient(
                        0.00f to Color(0xFF050912),
                        0.50f to Color(0xFF0A1628),
                        1.00f to Color(0xFF0D1F2D),
                        startY = 0f,
                        endY = h
                    )
                } else null

                val agCyanWellBrush = if (isAntigravityCard && w > 0f && h > 0f) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF38BDF8).copy(alpha = 0.26f),
                            Color(0xFF38BDF8).copy(alpha = 0.09f),
                            Color.Transparent
                        ),
                        center = Offset(agWellCenterX, agWellCenterY),
                        radius = w * 0.50f
                    )
                } else null

                val agEmeraldWellBrush = if (isAntigravityCard && w > 0f && h > 0f) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF10B981).copy(alpha = 0.18f),
                            Color(0xFF10B981).copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.80f, h * 0.64f),
                        radius = w * 0.44f
                    )
                } else null

                val agAmberWellBrush = if (isAntigravityCard && w > 0f && h > 0f) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFF59E0B).copy(alpha = 0.10f),
                            Color(0xFFF59E0B).copy(alpha = 0.03f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.60f, h * 0.40f),
                        radius = w * 0.34f
                    )
                } else null

                val agWellCoreBrush = if (isAntigravityCard && w > 0f && h > 0f) {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFE0F2FE).copy(alpha = 0.16f),
                            Color(0xFF38BDF8).copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(agWellCenterX, agWellCenterY),
                        radius = w * 0.17f
                    )
                } else null

                fun createTiltedOrbitPath(cx: Float, cy: Float, rx: Float, ry: Float, tiltDeg: Float): Path {
                    val kappa = 0.5522848f
                    val tiltRad = tiltDeg * (kotlin.math.PI / 180.0)
                    val cosT = kotlin.math.cos(tiltRad).toFloat()
                    val sinT = kotlin.math.sin(tiltRad).toFloat()
                    fun ptX(lx: Float, ly: Float) = cx + lx * cosT - ly * sinT
                    fun ptY(lx: Float, ly: Float) = cy + lx * sinT + ly * cosT
                    val kx = rx * kappa
                    val ky = ry * kappa
                    return Path().apply {
                        moveTo(ptX(rx, 0f), ptY(rx, 0f))
                        cubicTo(ptX(rx, ky), ptY(rx, ky), ptX(kx, ry), ptY(kx, ry), ptX(0f, ry), ptY(0f, ry))
                        cubicTo(ptX(-kx, ry), ptY(-kx, ry), ptX(-rx, ky), ptY(-rx, ky), ptX(-rx, 0f), ptY(-rx, 0f))
                        cubicTo(ptX(-rx, -ky), ptY(-rx, -ky), ptX(-kx, -ry), ptY(-kx, -ry), ptX(0f, -ry), ptY(0f, -ry))
                        cubicTo(ptX(kx, -ry), ptY(kx, -ry), ptX(rx, -ky), ptY(rx, -ky), ptX(rx, 0f), ptY(rx, 0f))
                        close()
                    }
                }

                fun mapOrbitPoint(cx: Float, cy: Float, rx: Float, ry: Float, tiltDeg: Float, phiDeg: Float): Offset {
                    val phiRad = phiDeg * (kotlin.math.PI / 180.0)
                    val lx = rx * kotlin.math.cos(phiRad).toFloat()
                    val ly = ry * kotlin.math.sin(phiRad).toFloat()
                    val tiltRad = tiltDeg * (kotlin.math.PI / 180.0)
                    val cosT = kotlin.math.cos(tiltRad).toFloat()
                    val sinT = kotlin.math.sin(tiltRad).toFloat()
                    return Offset(cx + lx * cosT - ly * sinT, cy + lx * sinT + ly * cosT)
                }

                val agOrbitPaths = if (isAntigravityCard && w > 0f && h > 0f) {
                    arrayOf(
                        createTiltedOrbitPath(agWellCenterX, agWellCenterY, w * 0.34f, h * 0.24f, -22f),
                        createTiltedOrbitPath(agWellCenterX, agWellCenterY, w * 0.26f, h * 0.17f, 18f),
                        createTiltedOrbitPath(w * 0.73f, h * 0.57f, w * 0.43f, h * 0.31f, -8f)
                    )
                } else emptyArray()

                val agOrbitBrushes = if (isAntigravityCard && w > 0f) {
                    arrayOf(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF7DD3FC).copy(alpha = 0.14f),
                                Color(0xFF7DD3FC).copy(alpha = 0.38f),
                                Color(0xFF6EE7B7).copy(alpha = 0.26f)
                            ),
                            startX = w * 0.34f,
                            endX = w
                        ),
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF6EE7B7).copy(alpha = 0.32f),
                                Color(0xFF7DD3FC).copy(alpha = 0.24f),
                                Color(0xFF6EE7B7).copy(alpha = 0.12f)
                            ),
                            startX = w * 0.42f,
                            endX = w
                        ),
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF7DD3FC).copy(alpha = 0.22f),
                                Color(0xFF6EE7B7).copy(alpha = 0.16f)
                            ),
                            startX = w * 0.28f,
                            endX = w
                        )
                    )
                } else emptyArray()

                val agOrbitStrokes = if (isAntigravityCard) {
                    arrayOf(
                        Stroke(width = 1.15.dp.toPx(), cap = StrokeCap.Round),
                        Stroke(width = 1.05.dp.toPx(), cap = StrokeCap.Round),
                        Stroke(width = 1.0.dp.toPx(), cap = StrokeCap.Round)
                    )
                } else emptyArray()

                val agNodeCenters = if (isAntigravityCard && w > 0f && h > 0f) {
                    arrayOf(
                        mapOrbitPoint(agWellCenterX, agWellCenterY, w * 0.34f, h * 0.24f, -22f, -34f),
                        mapOrbitPoint(agWellCenterX, agWellCenterY, w * 0.26f, h * 0.17f, 18f, 148f),
                        mapOrbitPoint(w * 0.73f, h * 0.57f, w * 0.43f, h * 0.31f, -8f, -138f),
                        mapOrbitPoint(agWellCenterX, agWellCenterY, w * 0.34f, h * 0.24f, -22f, 76f)
                    )
                } else emptyArray()

                val agNodeRadii = if (isAntigravityCard) {
                    floatArrayOf(3.1.dp.toPx(), 2.5.dp.toPx(), 2.2.dp.toPx(), 1.8.dp.toPx())
                } else FloatArray(0)

                val agNodeHaloRadii = if (isAntigravityCard) {
                    floatArrayOf(7.2.dp.toPx(), 5.8.dp.toPx(), 5.2.dp.toPx(), 4.2.dp.toPx())
                } else FloatArray(0)

                val agNodeColors = if (isAntigravityCard) {
                    arrayOf(
                        Color(0xFFE0F2FE).copy(alpha = 0.94f),
                        Color(0xFF6EE7B7).copy(alpha = 0.90f),
                        Color(0xFFFDE68A).copy(alpha = 0.86f),
                        Color(0xFFE0F2FE).copy(alpha = 0.78f)
                    )
                } else emptyArray()

                val agNodeHaloColors = if (isAntigravityCard) {
                    arrayOf(
                        Color(0xFF38BDF8).copy(alpha = 0.26f),
                        Color(0xFF10B981).copy(alpha = 0.24f),
                        Color(0xFFF59E0B).copy(alpha = 0.22f),
                        Color(0xFF7DD3FC).copy(alpha = 0.18f)
                    )
                } else emptyArray()

                // 🤍 卡片 4 专属：Aura 拉丝钛白金属、全息液态玻璃绸带与精密激光蚀刻（120Hz 零分配预缓存）
                val auraBaseBrush = if (isAuraBrandCard && w > 0f && h > 0f) {
                    Brush.linearGradient(
                        0.00f to Color(0xFFFFFFFF),
                        0.48f to Color(0xFFF1F5F9),
                        1.00f to Color(0xFFE2E8F0),
                        start = Offset.Zero,
                        end = Offset(w * 0.25f, h)
                    )
                } else null

                val auraMintMistCornerBrush = if (isAuraBrandCard && w > 0f && h > 0f) {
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

                val auraPearlTopHighlightBrush = if (isAuraBrandCard && w > 0f && h > 0f) {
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

                val auraMintSheenBrush = if (isAuraBrandCard && w > 0f && h > 0f) {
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
                val auraRibbon1FillPath = if (isAuraBrandCard && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(w * 0.34f, -h * 0.04f)
                        cubicTo(w * 0.54f, h * 0.28f, w * 0.76f, h * 0.50f, w * 1.04f, h * 0.68f)
                        lineTo(w * 1.04f, h * 0.98f)
                        cubicTo(w * 0.68f, h * 0.74f, w * 0.44f, h * 0.44f, w * 0.20f, -h * 0.04f)
                        close()
                    }
                } else null

                val auraRibbon1EdgePath = if (isAuraBrandCard && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(w * 0.34f, -h * 0.04f)
                        cubicTo(w * 0.54f, h * 0.28f, w * 0.76f, h * 0.50f, w * 1.04f, h * 0.68f)
                    }
                } else null

                val auraRibbon1Brush = if (isAuraBrandCard && w > 0f && h > 0f) {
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

                val auraRibbon2FillPath = if (isAuraBrandCard && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(w * 0.54f, -h * 0.04f)
                        cubicTo(w * 0.68f, h * 0.42f, w * 0.84f, h * 0.76f, w * 1.04f, h * 1.02f)
                        lineTo(w * 0.80f, h * 1.04f)
                        cubicTo(w * 0.58f, h * 0.66f, w * 0.42f, h * 0.28f, w * 0.36f, -h * 0.04f)
                        close()
                    }
                } else null

                val auraRibbon2EdgePath = if (isAuraBrandCard && w > 0f && h > 0f) {
                    Path().apply {
                        moveTo(w * 0.54f, -h * 0.04f)
                        cubicTo(w * 0.68f, h * 0.42f, w * 0.84f, h * 0.76f, w * 1.04f, h * 1.02f)
                    }
                } else null

                val auraRibbon2Brush = if (isAuraBrandCard && w > 0f && h > 0f) {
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

                val auraRibbonEdgeBrush = if (isAuraBrandCard && w > 0f) {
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
                val auraEtchPaths = if (isAuraBrandCard && w > 0f && h > 0f) {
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

                val auraEtchBrushes = if (isAuraBrandCard && w > 0f) {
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

                val auraGlintCenters = if (isAuraBrandCard && w > 0f && h > 0f) {
                    arrayOf(
                        Offset(w * 0.72f, h * 0.46f),
                        Offset(w * 0.61f, h * 0.62f),
                        Offset(w * 0.86f, h * 0.31f)
                    )
                } else emptyArray()

                val auraGlintPaths = if (isAuraBrandCard && w > 0f && h > 0f) {
                    arrayOf(
                        createFourPointStarPath(auraGlintCenters[0].x, auraGlintCenters[0].y, 7.5.dp.toPx()),
                        createFourPointStarPath(auraGlintCenters[1].x, auraGlintCenters[1].y, 5.2.dp.toPx()),
                        createFourPointStarPath(auraGlintCenters[2].x, auraGlintCenters[2].y, 4.6.dp.toPx())
                    )
                } else emptyArray()

                val auraGlintOuterHaloRadii = if (isAuraBrandCard) {
                    floatArrayOf(9.5.dp.toPx(), 6.8.dp.toPx(), 6.0.dp.toPx())
                } else FloatArray(0)
                val auraGlintInnerHaloRadii = if (isAuraBrandCard) {
                    floatArrayOf(5.2.dp.toPx(), 3.8.dp.toPx(), 3.4.dp.toPx())
                } else FloatArray(0)
                val auraGlintOuterHaloColor = Color(0xFF10B981).copy(alpha = 0.11f)
                val auraGlintInnerHaloColor = Color(0xFF6EE7B7).copy(alpha = 0.24f)
                val auraGlintCoreColor = Color.White.copy(alpha = 0.95f)

                onDrawWithContent {
                    val delta = deltaProvider()
                    val focusFactor = (1f - kotlin.math.abs(delta)).coerceIn(0f, 1f)

                    if (isAuraCard && skyBrush != null && lakeBrush != null) {
                        // a) 顶部夜空与极光/星辉
                        drawRect(brush = skyBrush, topLeft = Offset.Zero, size = Size(w, horizonY))
                        auroraGlowBrush?.let {
                            drawRect(brush = it, topLeft = Offset.Zero, size = Size(w, horizonY))
                        }
                        warmHorizonGlowBrush?.let {
                            drawRect(brush = it, topLeft = Offset.Zero, size = Size(w, horizonY))
                        }
                        if (starTrailPath != null && starTrailStroke != null) {
                            drawPath(path = starTrailPath, color = starTrailColor, style = starTrailStroke)
                        }
                        for (i in starPositions.indices) {
                            drawCircle(
                                color = starColors[i],
                                radius = starRadii[i],
                                center = starPositions[i]
                            )
                        }

                        // b) 中景层叠山峰剪影与受光山脊线
                        if (farMountainPath != null && farMountainBrush != null) {
                            drawPath(path = farMountainPath, brush = farMountainBrush)
                        }
                        if (farRimPath != null && farRimStroke != null) {
                            drawPath(path = farRimPath, color = farRimColor, style = farRimStroke)
                        }
                        if (mainMountainPath != null && mainMountainBrush != null) {
                            drawPath(path = mainMountainPath, brush = mainMountainBrush)
                        }
                        if (mainRimPath != null && mainRimBrush != null && mainRimStroke != null) {
                            drawPath(path = mainRimPath, brush = mainRimBrush, style = mainRimStroke)
                        }
                        nearShorePath?.let {
                            drawPath(path = it, color = nearShoreColor)
                        }

                        // c) 底部静谧倒影湖面与水波高光
                        drawRect(
                            brush = lakeBrush,
                            topLeft = Offset(0f, horizonY),
                            size = Size(w, (h - horizonY).coerceAtLeast(0f))
                        )
                        lakeAuroraBrush?.let {
                            drawRect(
                                brush = it,
                                topLeft = Offset(0f, horizonY),
                                size = Size(w, (h - horizonY).coerceAtLeast(0f))
                            )
                        }
                        if (reflectionPath != null && reflectionBrush != null) {
                            drawPath(path = reflectionPath, brush = reflectionBrush)
                        }
                        horizonMistBrush?.let {
                            drawLine(
                                brush = it,
                                start = Offset(0f, horizonY),
                                end = Offset(w, horizonY),
                                strokeWidth = horizonStrokePx
                            )
                        }
                        for (i in rippleY.indices) {
                            drawLine(
                                color = rippleColors[i],
                                start = Offset(rippleStartX[i], rippleY[i]),
                                end = Offset(rippleEndX[i], rippleY[i]),
                                strokeWidth = rippleStrokePx,
                                cap = StrokeCap.Round
                            )
                        }
                    } else if (isGeminiCard && geminiBaseBrush != null) {
                        // a) 深空靛蓝基底
                        drawRect(brush = geminiBaseBrush)
                        // b) Gemini 三色星云光晕
                        geminiBlueNebulaBrush?.let { drawRect(brush = it) }
                        geminiVioletNebulaBrush?.let { drawRect(brush = it) }
                        geminiRoseNebulaBrush?.let { drawRect(brush = it) }
                        geminiHeroStarHaloBrush?.let { drawRect(brush = it) }
                        // c) 星轨弧线与四芒星微光
                        if (geminiOrbitPathPrimary != null && geminiOrbitBrushPrimary != null && geminiOrbitStrokePrimary != null) {
                            drawPath(
                                path = geminiOrbitPathPrimary,
                                brush = geminiOrbitBrushPrimary,
                                style = geminiOrbitStrokePrimary
                            )
                        }
                        if (geminiOrbitPathSecondary != null && geminiOrbitBrushSecondary != null && geminiOrbitStrokeSecondary != null) {
                            drawPath(
                                path = geminiOrbitPathSecondary,
                                brush = geminiOrbitBrushSecondary,
                                style = geminiOrbitStrokeSecondary
                            )
                        }
                        for (i in geminiStarPaths.indices) {
                            drawPath(path = geminiStarPaths[i], color = geminiStarColors[i])
                        }
                    } else if (isAntigravityCard && agBaseBrush != null) {
                        // a) 深空冷曜石基底
                        drawRect(brush = agBaseBrush)
                        // b) 零重力量子光井光晕
                        agCyanWellBrush?.let { drawRect(brush = it) }
                        agEmeraldWellBrush?.let { drawRect(brush = it) }
                        agAmberWellBrush?.let { drawRect(brush = it) }
                        agWellCoreBrush?.let { drawRect(brush = it) }
                        // c) 悬浮椭圆引力轨道与微光节点
                        for (i in agOrbitPaths.indices) {
                            drawPath(
                                path = agOrbitPaths[i],
                                brush = agOrbitBrushes[i],
                                style = agOrbitStrokes[i]
                            )
                        }
                        for (i in agNodeCenters.indices) {
                            drawCircle(
                                color = agNodeHaloColors[i],
                                radius = agNodeHaloRadii[i],
                                center = agNodeCenters[i]
                            )
                            drawCircle(
                                color = agNodeColors[i],
                                radius = agNodeRadii[i],
                                center = agNodeCenters[i]
                            )
                        }
                    } else if (isAuraBrandCard && auraBaseBrush != null) {
                        // a) 拉丝钛白金属基底与薄荷雾青角晕
                        drawRect(brush = auraBaseBrush)
                        auraMintMistCornerBrush?.let { drawRect(brush = it) }
                        auraPearlTopHighlightBrush?.let { drawRect(brush = it) }
                        auraMintSheenBrush?.let { drawRect(brush = it) }
                        // b) 全息棱镜折光绸带及纯白高光亮边
                        if (auraRibbon1FillPath != null && auraRibbon1Brush != null) {
                            drawPath(path = auraRibbon1FillPath, brush = auraRibbon1Brush)
                        }
                        if (auraRibbon2FillPath != null && auraRibbon2Brush != null) {
                            drawPath(path = auraRibbon2FillPath, brush = auraRibbon2Brush)
                        }
                        if (auraRibbon1EdgePath != null && auraRibbonEdgeBrush != null) {
                            drawPath(
                                path = auraRibbon1EdgePath,
                                brush = auraRibbonEdgeBrush,
                                style = auraRibbonEdgeStroke
                            )
                        }
                        if (auraRibbon2EdgePath != null && auraRibbonEdgeBrush != null) {
                            drawPath(
                                path = auraRibbon2EdgePath,
                                brush = auraRibbonEdgeBrush,
                                style = auraRibbonEdgeStroke
                            )
                        }
                        // c) 精密激光蚀刻弧线与折射四芒星芒
                        for (i in auraEtchPaths.indices) {
                            drawPath(
                                path = auraEtchPaths[i],
                                brush = auraEtchBrushes[i],
                                style = auraEtchStroke
                            )
                        }
                        for (i in auraGlintPaths.indices) {
                            drawCircle(
                                color = auraGlintOuterHaloColor,
                                radius = auraGlintOuterHaloRadii[i],
                                center = auraGlintCenters[i]
                            )
                            drawCircle(
                                color = auraGlintInnerHaloColor,
                                radius = auraGlintInnerHaloRadii[i],
                                center = auraGlintCenters[i]
                            )
                            drawPath(path = auraGlintPaths[i], color = auraGlintCoreColor)
                        }
                    }

                    drawContent()

                    // 滚转镜面扫光层（随 delta 滑动；停稳焦点 delta == 0 时收敛为左上角细腻微光）
                    if (w > 0f && h > 0f) {
                        val sheenX = w * (0.14f - delta * 0.42f)
                        val sheenY = h * (0.16f + delta * 0.24f)
                        val sheenAlpha = (0.45f + 0.55f * (1f - focusFactor).coerceIn(0f, 1f)).coerceIn(0.45f, 1f)
                        withTransform({
                            translate(left = sheenX, top = sheenY)
                        }) {
                            drawRect(
                                brush = sweepHighlightBrush,
                                topLeft = Offset(-sheenX, -sheenY),
                                size = Size(w, h),
                                alpha = sheenAlpha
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
                        strokeWidth = strokeWidthPx,
                        alpha = 0.55f + 0.45f * focusFactor
                    )
                }
            }
    ) {
        // ② 右下角低透明度暗纹/激光压印水印 (卡片 1 保留章鱼猫，卡片 4 压印 Aura 叶片)
        if (isAuraCard) {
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
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
            )
        } else if (isAuraBrandCard) {
            Icon(
                painter = painterResource(id = R.drawable.ic_aura_logo),
                contentDescription = null,
                tint = Color(0xFF10B981).copy(alpha = 0.11f),
                modifier = Modifier
                    .size(144.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 24.dp, y = 24.dp)
                    .graphicsLayer {
                        rotationZ = -12f
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
            )
        }

        // ③ 前景内容排版（顶栏在 54.dp 收起卡头内保持垂直居中与安全露边余量）
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 20.dp)
        ) {
            // 顶栏：卡面标识（已清理全部右上角胶囊与失效兜底分支）
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = spec.iconRes),
                    contentDescription = spec.headerLabel,
                    tint = spec.iconTint,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(11.dp))
                Text(
                    text = spec.headerLabel,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    color = if (isAuraBrandCard) Color(0xFF0F172A) else Color.White,
                    style = if (isAuraBrandCard) {
                        TextStyle.Default
                    } else {
                        TextStyle(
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
                AuraHaptics.perform(view)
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
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0)),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color.White,
                contentColor = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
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
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF10B981)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "复制链接",
                        tint = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "复制仓库链接",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                    )
                }
            }
        }

        // 2. 下方主操作按钮：在 GitHub 中探索 (52.dp 高 Aura 品牌翠绿实心圆角按钮)
        Button(
            onClick = {
                AuraHaptics.perform(view)
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(repoUrl))
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(context, "无法打开浏览器: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            },
            shape = RoundedCornerShape(16.dp),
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
                    fontWeight = FontWeight.Bold,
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
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDarkTheme = LocalIsDarkTheme.current
    val scope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // 1. 顶部返回栏与居中标题 (沉浸式下推安全区)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 10.dp, bottom = 16.dp)
        ) {
            AuraBackButton(
                isDark = isDarkTheme,
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            Text(
                text = "分享二维码",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 2. 中央 Hero 卡片：高高清呈现二维码 (上下内边距 vertical = 28.dp, horizontal = 24.dp 达到视觉黄金对称留白)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .auraSectionCard(isDarkTheme)
                .padding(vertical = 28.dp, horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            // 二维码纯白高对比度画布容器 (纯白背景确保深浅色模式下最佳扫码识别率)
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_aura_download_qr),
                    contentDescription = "Aura Download QR Code",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. 核心操作主按钮：与上方卡片等宽，Aura 品牌翠绿，居中排布新版下载图标与文本
        Button(
            onClick = {
                if (isSaving) return@Button
                AuraHaptics.perform(view)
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
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// =========================================================================================
// 🚀 [二级全屏面板：云端版本检测与更新日志 - AuraUpdateSubScreen]
// 【灵魂三问】：
// 1. 这是什么？
//    - 这是 Aura 21.0 的版本在线检测与官方发行日志展示子页面。
// 2. 它能干什么？
//    - 对接 GitHub API（repos/Jeesemmy/Aura/releases/latest）获取官方最新 Release；
//    - 比对本地 VersionCode 与云端版本号，自动判定是否有新版本；
//    - 展示发行日志 Markdown、更新时间戳与资产文件列表；
//    - 触发系统 DownloadManager 后台下载 APK 并通过 FileProvider 拉起安全安装，支持备用系统浏览器跳转。
// 3. 怎么调整参数？
//    - 仓库源地址：在 UpdateManager 中配置。
//    - 发行日志卡片圆角：修改 RoundedCornerShape(18.dp)。
// =========================================================================================

@Composable
private fun AuraUpdateSubScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDarkTheme = LocalIsDarkTheme.current
    val haptic = LocalHapticFeedback.current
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
            val downloadUrl = releaseInfo?.downloadUrl?.ifEmpty { null }
                ?: AURA_LATEST_RELEASE_URL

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

    // 安全网络检查逻辑：生命周期与 try-catch 严格把控，绝无崩溃与泄漏
    val performCheck: () -> Unit = {
        if (!isChecking) {
            isChecking = true
            checkError = null
            AuraHaptics.perform(haptic)

            scope.launch {
                try {
                    val result = UpdateManager.checkUpdate(currentVersion = currentVersion)
                    result.onSuccess { release ->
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
        // 1. 顶部返回栏与居中标题 (沉浸式下推安全区)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 10.dp, bottom = 16.dp)
        ) {
            AuraBackButton(
                isDark = isDarkTheme,
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            )
            Text(
                text = "检查更新",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 2. 中央 Hero 卡片：双核心信息块【当前版本】与【最新版本】清晰对比
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .auraSectionCard(isDarkTheme)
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
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1E293B)
                        )
                        Text(
                            text = if (lastCheckedTime != null) "上次检测时间: $lastCheckedTime" else "直连 Release 镜像",
                            fontSize = 11.5.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 双核心版本对比模块
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDarkTheme) Color(0xFF1E293B) else Color(0xFFF8FAFC))
                        .padding(16.dp),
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
                            color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "v$currentVersion",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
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
                            .height(48.dp)
                            .width(1.dp)
                            .background(if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0))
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
                            color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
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
                            color = if (currentRelease?.hasNewVersion == true) (if (isDarkTheme) Color(0xFF818CF8) else Color(0xFF4F46E5)) else (if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A))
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
                            fontSize = 11.sp,
                            color = if (currentRelease?.hasNewVersion == true) (if (isDarkTheme) Color(0xFFA5B4FC) else Color(0xFF6366F1)) else Color(0xFF94A3B8),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. 发行日志卡片 (如果已成功获取 ReleaseInfo 则优雅展示)
        if (currentRelease != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .auraSectionCard(isDarkTheme)
                    .padding(18.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "📋 更新内容",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1E293B)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = currentRelease.changelog.trim().ifEmpty { "暂无详细发行说明" },
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        color = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF475569)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // 4. 核心主操作按钮组 (重新检查更新居上，下载最新版居下，间距 12.dp)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 4.1 上方次级按钮：重新检查更新
            Button(
                onClick = {
                    AuraHaptics.perform(view)
                    performCheck()
                },
                enabled = !isChecking,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDarkTheme) Color(0xFF1E293B) else Color.White,
                    contentColor = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                    disabledContainerColor = (if (isDarkTheme) Color(0xFF1E293B) else Color.White).copy(alpha = 0.6f),
                    disabledContentColor = (if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)).copy(alpha = 0.6f)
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
                            color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "正在连接 GitHub 校验...",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_refresh_ccw),
                            contentDescription = "Check Now",
                            tint = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (currentRelease == null && checkError == null) "立即检查更新" else "重新检查更新",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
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
                        AuraHaptics.perform(view)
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
            color = if (isDarkTheme) Color(0xFF1E293B) else Color.White, // 💡 纯白 / 深色模式底色
            border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0).copy(alpha = 0.85f)),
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
                    fontSize = 17.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (downloadError != null) downloadError else "Aura v$versionName",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (downloadError != null) Color(0xFFEF4444) else (if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)),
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
                        color = if (isDarkTheme) Color(0xFF334155) else Color(0xFFF1F5F9), // 柔和底轨色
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
                            color = if (downloadError != null) Color(0xFFEF4444) else (if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A))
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
                                else -> Color(0xFF94A3B8)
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
                        border = BorderStroke(1.dp, if (isDarkTheme) Color(0xFF334155) else Color(0xFFE2E8F0)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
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
                                disabledContainerColor = if (isDarkTheme) Color(0xFF334155).copy(alpha = 0.5f) else Color(0xFFF1F5F9), // 💡 未完成时置灰背景
                                disabledContentColor = if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8)    // 💡 未完成时置灰文字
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
