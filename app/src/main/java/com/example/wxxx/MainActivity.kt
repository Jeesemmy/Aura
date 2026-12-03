package com.example.wxxx

/**
 * =========================================================================================
 * 🌌 Aura 21.0 核心主控工程架构与 UI 运行时 (MainActivity.kt)
 * =========================================================================================
 * 【工程定位】：
 * 本文件为 Aura 应用的核心逻辑与界面枢纽，集成 Jetpack Compose 现代化声明式 UI、
 * Edge-to-Edge 无界全屏沉浸视效、时态光晕背景计算引擎、液态玻璃悬浮底栏、
 * 以及企业级安全生物识别拦截机制。
 *
 * 【核心系统一览】：
 * 1. DataStore Preferences 本地持久化中枢（画框路径、安全锁、时态光晕）
 * 2. 顶级路由状态机与二级页面底栏智能滑出隐藏机制 (showBottomBar)
 * 3. 动态时态视觉引擎（早/中/晚/夜时态色彩插值与光晕背景）
 * 4. Fading Edge 渐变消散上下边缘模糊画框展示流
 * 5. 光感浮岛首屏公告弹窗
 * 6. Z 轴 9f 物理隔离防穿模白盾（彻底解决跨页面切换闪烁穿模）
 * 7. 液态玻璃灵动悬浮底栏 ExpandableFab（双层磨砂微白通透底板 + 弹簧滑块）
 * 8. 私密空间生物锁屏覆盖层 BiometricLockOverlay 与毫秒级驻留监控
 * =========================================================================================
 */

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.SystemClock
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.gestures.snapTo
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.wxxx.ui.theme.LocalIsDarkTheme
import com.example.wxxx.ui.theme.ThemeRevealContainer
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// =========================================================================================
// 💡 [底层数据存储配置区 - DataStore Preferences]
// 【灵魂三问】：
// 1. 这是什么？
//    - 这是 Aura 21.0 应用的全局持久化存储中枢（Jetpack DataStore Preferences）。
//    - 集中管理应用设置、安全策略、时态光晕以及自定义画框的所有配置键名（Key）。
// 2. 它能干什么？
//    - 负责把用户的个人设定持久化保存在本地沙盒中，即使关闭 App 或重启手机，设置依然完好无损。
//    - 核心存储项包括：
//      * SAVED_URIS_KEY: 存储画框选取的图片绝对 Uri 路径（以 "|" 分隔的多选列表）
//      * BIOMETRIC_LOCK_KEY / TIMEOUT: 应用私密锁开关与后台切出超时自动锁定时长（毫秒级判断）
//      * SHOW_ANNOUNCEMENT_KEY: 首屏光感浮岛更新公告弹窗的展示标记（v21.0 专属 Key，勾选“不再显示”后置为 false）
//      * PHOTO_COUNT_KEY: 主页画框数量（1 - 10 动态调整，默认 7）
// 3. 怎么调整参数？
//    - 若需增加新的持久化字段：使用 stringPreferencesKey() / booleanPreferencesKey() / intPreferencesKey() 声明新 Key。
// =========================================================================================
val Context.dataStore by preferencesDataStore(name = "photo_settings")
val SAVED_URIS_KEY = stringPreferencesKey("saved_uris")
val BIOMETRIC_LOCK_KEY = booleanPreferencesKey("biometric_lock_enabled") // 生物识别锁开关（在 onCreate 阶段同步预读以避免冷启动首帧泄露）
private val BIOMETRIC_LOCK_TIMEOUT_KEY = intPreferencesKey("biometric_lock_timeout")
private val SHOW_ANNOUNCEMENT_KEY = booleanPreferencesKey("show_announcement_v22_0")
private val PHOTO_COUNT_KEY = stringPreferencesKey("photo_count") // 存储图框数量（1-10）
val KEY_APP_THEME_MODE = intPreferencesKey("key_app_theme_mode")

const val MAX_FRAME_COUNT = 10 // 🌟 全局最大图框展示数量统一规范常量

// 左滑删除的状态枚举：Settled(静止/复位) | Dismissed(滑出删除)
enum class DragValue { Settled, Dismissed }

// 🌟 3 秒原地撤回暂存数据模型
data class PendingUndoPhoto(
    val slotIndex: Int,
    val uri: Uri
)

// =========================================================================================
// 💡 [App 全局入口：MainActivity]
// 【灵魂三问】：
// 1. 这是什么？
//    - 这是 Aura 21.0 Android 应用的单 Activity 宿主入口（继承自 FragmentActivity 以支持硬件级生物认证）。
// 2. 它能干什么？
//    - 安装 Android 12+ 标准启动闪屏（installSplashScreen）。
//    - 全面开启无边界沉浸式体验（Edge-to-Edge），将状态栏和导航栏彻底变为全透明，消除系统生硬边框。
//    - 在主线程以 runBlocking 短暂读取本地 DataStore，决定冷启动阶段是否直接拉起安全锁屏拦截层。
//    - 根容器 Compose 布局树 (ThemeRevealContainer -> AuraTheme -> MainScreen 单例双模式渲染树)。
// 3. 怎么调整参数？
//    - 若需修改系统栏前景色/行为：调整 enableEdgeToEdge(statusBarStyle = ..., navigationBarStyle = ...)。
//    - 若需修改冷启动应用锁判定：调整 initialLockEnabled 逻辑。
// =========================================================================================

class MainActivity : androidx.fragment.app.FragmentActivity() {

    companion object {
        var openMemorialTabSignal by mutableStateOf(false)
        var directEditCardIdSignal by mutableStateOf<String?>(null)
        var skipNextBackgroundLock by mutableStateOf(false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        isBiometricPromptActive = false
        val directEditId = intent?.getStringExtra("EXTRA_DIRECT_EDIT_CARD_ID")
            ?: intent?.getStringExtra("EXTRA_CARD_ID")
        if (!directEditId.isNullOrBlank()) {
            directEditCardIdSignal = directEditId
            openMemorialTabSignal = true
        } else if (intent?.getBooleanExtra("EXTRA_OPEN_MEMORIAL_TAB", false) == true) {
            openMemorialTabSignal = true
        }
        var isInitReady = false
        installSplashScreen().setKeepOnScreenCondition { !isInitReady } // 启用原生冷启动闪屏页，零延迟交接 Compose 四叶风车动效
        super.onCreate(savedInstanceState)

        // 开启全面屏沉浸式体验 (Edge-to-Edge)，把状态栏和底部导航栏彻底变透明
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        // 【120Hz 高刷与原画分辨率协商】在匹配当前物理分辨率的前提下挑选最高刷新率，避免误选低分辨率显示模式
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                display
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay
            }
            val currentMode = display?.mode
            val modes = display?.supportedModes ?: emptyArray()
            // 筛选支持当前原生分辨率的最高刷新率模式（优先锁定 120Hz，兼顾横竖屏与 LTPO）
            val matchedModes = if (currentMode != null) {
                modes.filter {
                    (it.physicalWidth == currentMode.physicalWidth && it.physicalHeight == currentMode.physicalHeight) ||
                    (it.physicalWidth == currentMode.physicalHeight && it.physicalHeight == currentMode.physicalWidth)
                }
            } else emptyList()
            val maxMode = (matchedModes.ifEmpty { modes.toList() }).maxByOrNull { it.refreshRate }
            maxMode?.let {
                val params = window.attributes
                params.preferredDisplayModeId = it.modeId
                window.attributes = params
            }
        }

        // 🌟 [阅后即焚] 应用启动时在后台静默抹除上一版本遗留的 OTA 安装包残余，深藏功与名
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val downloadDir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                if (downloadDir != null && downloadDir.exists()) {
                    val updateApk = File(downloadDir, "update.apk")
                    if (updateApk.exists()) {
                        updateApk.delete()
                    }
                    // 同时防御性扫描并清理该目录下可能残留的其他 .apk 安装包
                    downloadDir.listFiles { file -> file.isFile && file.name.endsWith(".apk", ignoreCase = true) }
                        ?.forEach { apk ->
                            try { apk.delete() } catch (_: Exception) {}
                        }
                }
            } catch (_: Exception) {}
        }

        // 🌟 初始化时间树天气状态引擎，确保首帧前预热本地天气偏好，杜绝冷启动首帧晴天闪烁
        TreeWeatherState.init(applicationContext)

        // 🌟 同步预读持久化主题模式、生物识别锁定状态与身份验证器 (2FA) 状态，彻底消除深色模式与隐私锁冷启动首帧泄露
        var initialLocked = false
        var initialBiometricLockEnabled = false
        var initialTimeoutMinutes = 0
        val initialTotpLockEnabled = AuraTotpManager.isTotpLockEnabled(applicationContext)

        val initialThemeMode = runBlocking(Dispatchers.IO) {
            try {
                val prefs = applicationContext.dataStore.data.first()
                initialBiometricLockEnabled = prefs[BIOMETRIC_LOCK_KEY] ?: false
                initialTimeoutMinutes = prefs[BIOMETRIC_LOCK_TIMEOUT_KEY] ?: 0
                initialLocked = initialBiometricLockEnabled || initialTotpLockEnabled
                prefs[KEY_APP_THEME_MODE] ?: AppThemeMode.MODE_LIGHT.value
            } catch (_: Exception) {
                initialLocked = initialTotpLockEnabled
                AppThemeMode.MODE_LIGHT.value
            } finally {
                isInitReady = true
            }
        }

        // 🌟 动态绑定全局 FLAG_SECURE 防止后台多任务卡片（Recents）截屏泄露
        if (initialBiometricLockEnabled || initialTotpLockEnabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }

        // 挂载 Compose UI 主界面（集成 ThemeRevealContainer 全屏水波纹揭示动画承载底层架构）
        setContent {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val themeModeInt by remember(context) {
                context.dataStore.data
                    .catch { if (it is java.io.IOException) emit(androidx.datastore.preferences.core.emptyPreferences()) else throw it }
                    .map { it[KEY_APP_THEME_MODE] ?: initialThemeMode }
                    .distinctUntilChanged()
            }.collectAsState(initial = initialThemeMode)
            val currentThemeMode = remember(themeModeInt) { AppThemeMode.fromValue(themeModeInt) }

            ThemeRevealContainer(
                initialThemeMode = currentThemeMode,
                onPersistTheme = { newMode ->
                    scope.launch {
                        context.dataStore.edit { prefs ->
                            prefs[KEY_APP_THEME_MODE] = newMode.value
                        }
                    }
                }
            ) {
                // 传递首帧同步预读的真实锁定状态 (合并生物识别应用锁与 2FA 身份验证器锁)，杜绝冷启动首帧未鉴权曝光
                MainScreen(
                    initialLocked = initialLocked,
                    initialBiometricEnabled = initialBiometricLockEnabled,
                    initialTimeout = initialTimeoutMinutes
                )
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // 🔄 返回桌面即时对表：切到后台瞬间触发多图贴纸桌面微件画面对齐，杜绝视觉不同步
        com.example.wxxx.widget.AuraWidgetProvider.refreshRotatingWidgets(applicationContext)
    }

    override fun onDestroy() {
        super.onDestroy()
        isBiometricPromptActive = false
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val directEditId = intent.getStringExtra("EXTRA_DIRECT_EDIT_CARD_ID")
            ?: intent.getStringExtra("EXTRA_CARD_ID")
        if (!directEditId.isNullOrBlank()) {
            directEditCardIdSignal = directEditId
            openMemorialTabSignal = true
        } else if (intent.getBooleanExtra("EXTRA_OPEN_MEMORIAL_TAB", false)) {
            openMemorialTabSignal = true
        }
    }
}

// =========================================================================================
// 💡 [核心主屏幕：MainScreen]
// 这是 Aura App 的心脏，所有的主页 UI、状态管理、动画都聚集在这里。
// ==============================================================
@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    initialLocked: Boolean = false,
    initialBiometricEnabled: Boolean = false,
    initialTimeout: Int = 0
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current// 震动马达控制器8.0
    val scope = rememberCoroutineScope()// 协程作用域，用于执行异步任务（如存数据、播动画）
    val activity = context as? FragmentActivity

    var isLocked by rememberSaveable { mutableStateOf(initialLocked) } // 🛡️ 严格约束：由首帧同步预读及 DataStore 开关真实状态驱动
    var backgroundTimestamp by rememberSaveable { mutableLongStateOf(0L) }
    var biometricPromptTrigger by remember { mutableLongStateOf(0L) }
    var needsPromptOnResume by rememberSaveable { mutableStateOf(false) } // 🌟 记录切后台导致弹窗被系统取消的补偿标记
    var isTotpLockEnabled by remember { mutableStateOf(AuraTotpManager.isTotpLockEnabled(context)) }
    var showSplashOverlay by rememberSaveable { mutableStateOf(!initialLocked) }
    var splashRevealProgress by rememberSaveable { mutableFloatStateOf(if (initialLocked) 1f else 0f) }


    // ----------------------------------------------------------------------
    // 📊 [全局状态管理区 (State Management)]
    // 这里定义了 UI 需要记住的所有数据，数据一变，UI 自动刷新。
    // ----------------------------------------------------------------------
    var displayCount by remember { mutableIntStateOf(7) }// 当前显示的画框数量
    val selectedImageUris = remember { mutableStateListOf<Uri?>().apply { repeat(MAX_FRAME_COUNT) { add(null) } } }// 存放最多 MAX_FRAME_COUNT 张图的真实地址
    val itemOrder = remember { mutableStateListOf<Int>().apply { addAll(0 until MAX_FRAME_COUNT) } }// 图片视觉排序的索引清单
    var targetSlotIndex by remember { mutableStateOf<Int?>(null) } // 🎯 记录用户点击选择图片的具体画框真实序号
    var savePhotoCountJob by remember { mutableStateOf<Job?>(null) } // 🌟 画框展示数量持久化防抖 Job (300ms 防抖消除滚轮快速滑动的并发写盘 I/O 阻塞)
    var saveThemeJob by remember { mutableStateOf<Job?>(null) } // 🌟 主题模式持久化协程 Job，取消前序未决任务防高频重叠写盘
    var pendingUndoItem by remember { mutableStateOf<PendingUndoPhoto?>(null) } // 🌟 3 秒原地撤回暂存数据项

    // 🌟 3 秒自动超时：延迟清理无用本地缓存文件并平滑隐藏撤回按钮
    LaunchedEffect(pendingUndoItem) {
        val item = pendingUndoItem ?: return@LaunchedEffect
        delay(3000L)
        if (pendingUndoItem == item) {
            val uriToClean = item.uri
            pendingUndoItem = null
            if (uriToClean.scheme == "file" && selectedImageUris.none { it == uriToClean }) {
                try { File(uriToClean.path ?: "").delete() } catch (_: Exception) {}
            }
        }
    }

    // 各种弹窗和面板的开关控制
    var isFabExpanded by remember { mutableStateOf(false) }
    val hostActivity = context as? android.app.Activity
    val isMemorialIntent = remember {
        hostActivity?.intent?.getBooleanExtra("EXTRA_OPEN_MEMORIAL_TAB", false) == true ||
        !hostActivity?.intent?.getStringExtra("EXTRA_DIRECT_EDIT_CARD_ID").isNullOrBlank() ||
        !hostActivity?.intent?.getStringExtra("EXTRA_CARD_ID").isNullOrBlank() ||
        MainActivity.openMemorialTabSignal ||
        MainActivity.directEditCardIdSignal != null
    }
    var showHelpDialog by rememberSaveable { mutableStateOf(isMemorialIntent) }
    var editingMemorialCard by remember { mutableStateOf<MemorialCard?>(null) } // 🌟 Tab 2 纪念大树二级自定义编辑卡片
    var showAlarmDialog by rememberSaveable { mutableStateOf(false) } // 闹钟大房子开关
    var isSettingsOpen by rememberSaveable { mutableStateOf(false) }
    var isSettingsSubScreenOpen by rememberSaveable { mutableStateOf(false) } // 🌟 二级设置全屏页状态

    // 🌟 切换离开当前 Tab 时自动清空撤回暂存并清理旧缓存，防止按钮悬空遮挡
    LaunchedEffect(showHelpDialog, showAlarmDialog, isSettingsOpen) {
        if (showHelpDialog || showAlarmDialog || isSettingsOpen) {
            pendingUndoItem?.let { item ->
                if (item.uri.scheme == "file" && selectedImageUris.none { it == item.uri }) {
                    try { File(item.uri.path ?: "").delete() } catch (_: Exception) {}
                }
                pendingUndoItem = null
            }
        }
    }

    // 🌟 首帧与热唤醒直达 Tab 2 纪念大树或直达二级编辑页：彻底消除跨 Tab 或点击桌面组件时的首帧闪烁
    LaunchedEffect(MainActivity.openMemorialTabSignal, MainActivity.directEditCardIdSignal) {
        val targetCardId = MainActivity.directEditCardIdSignal
        if (!targetCardId.isNullOrBlank()) {
            showHelpDialog = true
            isSettingsOpen = false
            isSettingsSubScreenOpen = false
            showAlarmDialog = false
            MainActivity.directEditCardIdSignal = null
            MainActivity.openMemorialTabSignal = false
            hostActivity?.intent?.removeExtra("EXTRA_DIRECT_EDIT_CARD_ID")
            hostActivity?.intent?.removeExtra("EXTRA_CARD_ID")
            hostActivity?.intent?.removeExtra("EXTRA_OPEN_MEMORIAL_TAB")

            val targetCard = com.example.wxxx.widget.AuraWidgetProvider.getCardById(context, targetCardId)
            if (targetCard != null) {
                editingMemorialCard = targetCard
            }
        } else if (MainActivity.openMemorialTabSignal) {
            showHelpDialog = true
            isSettingsOpen = false
            isSettingsSubScreenOpen = false
            showAlarmDialog = false
            editingMemorialCard = null
            MainActivity.openMemorialTabSignal = false
            hostActivity?.intent?.removeExtra("EXTRA_OPEN_MEMORIAL_TAB")
        }
    }
    var showSortDialog by remember { mutableStateOf(false) } // 🌟 新增：控制独立排序弹窗的显示与隐藏
    var showAnnouncementDialog by rememberSaveable { mutableStateOf(false) }
    var previewUri by rememberSaveable { mutableStateOf<Uri?>(null) }// 用于大图预览，如果非空就弹起全屏大图
    var titleVisible by remember { mutableStateOf(false) }

    // ----------------------------------------------------------------------
    // 📜 [列表滑动联动动画与防死锁状态机]
    // 监听滚轮状态，控制顶部标题和底部胶囊的自动隐藏/浮现：
    // 1. 动态双向追踪：下滑时平滑收起底栏（+100.dp），上滑时优雅回显（0.dp）；
    // 2. 防死锁自动复位规则：
    //    - 任意 Tab 切换时（onHomeClick/onTab2Click/onAlarmClick/onSettingsClick），强制将对应 Tab 的滚动显隐状态重置为 true（必定唤醒可见）；
    //    - 设置二级页面返回（isSettingsSubScreenOpen 由 true 变为 false）时，强制重置 isSettingsScrollingUp = true；
    //    - 当发生照片删除或列表处于顶部导致 !canScrollBackward（无法继续向上滑动触发恢复）时，强制重置为 true，彻底消除“隐藏后无法唤醒”的死锁问题。
    // ----------------------------------------------------------------------
    val lazyListState = rememberLazyListState()
    val helpScrollState = rememberScrollState()
    val settingsLazyListState = rememberLazyListState()
    val alarmScrollState = rememberScrollState()

    var isMainScrollingUp by remember { mutableStateOf(true) }
    var isHelpScrollingUp by remember { mutableStateOf(true) }
    var isAlarmScrollingUp by remember { mutableStateOf(true) }
    var isSettingsScrollingUp by remember { mutableStateOf(true) }

    // 🌟 Tab 1 主页画框：滑动显隐与自动唤醒状态机 (防死锁：到顶或内容不足一屏无法向后滚动时自动复位)
    LaunchedEffect(lazyListState) {
        var previousIndex = lazyListState.firstVisibleItemIndex
        var previousScrollOffset = lazyListState.firstVisibleItemScrollOffset
        snapshotFlow {
            Triple(lazyListState.firstVisibleItemIndex, lazyListState.firstVisibleItemScrollOffset, lazyListState.canScrollBackward)
        }.collect { (currentIndex, currentOffset, canScrollBack) ->
            if (!canScrollBack || (currentIndex == 0 && currentOffset == 0)) {
                isMainScrollingUp = true
            } else if (currentIndex != previousIndex) {
                isMainScrollingUp = currentIndex < previousIndex
            } else if (kotlin.math.abs(currentOffset - previousScrollOffset) > 4) {
                isMainScrollingUp = currentOffset < previousScrollOffset
            }
            previousIndex = currentIndex
            previousScrollOffset = currentOffset
        }
    }

    // 🌟 Tab 2 纪念大树：滑动自动显隐状态机 (1:1 严格对齐 21.0 Tab 1/3/4，带到顶强制回显与防抖死区)
    LaunchedEffect(helpScrollState, showHelpDialog) {
        if (showHelpDialog) {
            isHelpScrollingUp = true
        }
        var previousValue = helpScrollState.value
        snapshotFlow { helpScrollState.value }
            .collect { currentValue ->
                if (currentValue == 0 || !helpScrollState.canScrollBackward) {
                    // 到顶强制回显：处于最顶部或无法向下滚动回顶时，底栏必须完全显示
                    isHelpScrollingUp = true
                    previousValue = 0
                } else if (kotlin.math.abs(currentValue - previousValue) > 4) {
                    // 防抖死区：位移差超过 4px 才切换状态，彻底杜绝点击卡片时的微小位移误触发
                    isHelpScrollingUp = currentValue < previousValue
                    previousValue = currentValue
                }
            }
    }

    // 🌟 Tab 3 版本时间线：滑动自动显隐状态机 (带到顶强制回显与防抖死区)
    LaunchedEffect(alarmScrollState, showAlarmDialog) {
        if (showAlarmDialog) {
            isAlarmScrollingUp = true
        }
        var previousValue = alarmScrollState.value
        snapshotFlow { alarmScrollState.value }
            .collect { currentValue ->
                if (currentValue == 0 || !alarmScrollState.canScrollBackward) {
                    isAlarmScrollingUp = true
                    previousValue = 0
                } else if (kotlin.math.abs(currentValue - previousValue) > 4) {
                    isAlarmScrollingUp = currentValue < previousValue
                    previousValue = currentValue
                }
            }
    }

    // 🌟 Tab 4 设置中心：滑动显隐与自动唤醒状态机 (含二级页面返回与 canScrollBackward 触顶自动复位)
    LaunchedEffect(settingsLazyListState) {
        var previousIndex = settingsLazyListState.firstVisibleItemIndex
        var previousScrollOffset = settingsLazyListState.firstVisibleItemScrollOffset
        snapshotFlow {
            Triple(settingsLazyListState.firstVisibleItemIndex, settingsLazyListState.firstVisibleItemScrollOffset, settingsLazyListState.canScrollBackward)
        }.collect { (currentIndex, currentOffset, canScrollBack) ->
            if (!canScrollBack || (currentIndex == 0 && currentOffset == 0)) {
                isSettingsScrollingUp = true
            } else if (currentIndex != previousIndex) {
                isSettingsScrollingUp = currentIndex < previousIndex
            } else if (kotlin.math.abs(currentOffset - previousScrollOffset) > 4) {
                isSettingsScrollingUp = currentOffset < previousScrollOffset
            }
            previousIndex = currentIndex
            previousScrollOffset = currentOffset
        }
    }

    // 🌟 设置二级页面返回强制复位：当 isSettingsSubScreenOpen 由 true 变为 false 时强制唤醒底栏
    LaunchedEffect(isSettingsSubScreenOpen) {
        if (!isSettingsSubScreenOpen) {
            isSettingsScrollingUp = true
        }
    }

    // 🌟 动态路由：根据当前打开的页面，决定胶囊听谁的指挥
    val isScrollingUp = when {
        showHelpDialog -> isHelpScrollingUp
        showAlarmDialog -> isAlarmScrollingUp
        isSettingsOpen -> isSettingsScrollingUp
        else -> isMainScrollingUp
    }

    val topBarOffset by animateDpAsState(
        targetValue = if (isScrollingUp) 0.dp else (-170).dp,// 往下滑时把标题收上去
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "TopBar"
    )

    val isNavAutoHideEnabled by remember(context) { navBarAutoHideFlow(context) }.collectAsState(initial = true)

    val bottomBarOffset by animateDpAsState(
        targetValue = if (!isNavAutoHideEnabled || isScrollingUp) 0.dp else 100.dp,// 往下滑且开启隐藏效果时把底部胶囊藏起来
        animationSpec = tween(durationMillis = 300),
        label = "BottomBar"
    )

    // =========================================================================================
    // 🧭 [顶级主 Tab 路由状态机与沉浸式二级页面底栏智能显隐]
    // 【灵魂三问】：
    // 1. 这是什么？
    //    - 这是 Aura 21.0 全局导航路由状态机与底部悬浮导航栏的显示控制判定中心。
    // 2. 它能干什么？
    //    - 实时监听多层状态组合，解析出当前处于哪个具体页面（如 preview、settings_detail、settings、time、calendar、home）。
    //    - 维护 4 个主 Tab 路由白名单（topLevelRoutes）；只要用户在 4 个主级功能间切换，底栏稳定常驻；
    //    - 一旦用户点击进入任何深层二级全屏子页面（如设置子项、大图全屏预览），立刻触发 showBottomBar = false，
    //      通知外部 AnimatedVisibility 联动滑出隐藏，提供极致的 Edge-to-Edge 全屏沉浸体验。
    // 3. 怎么调整参数？
    //    - 若未来新增了第 5 个主 Tab：将新 Tab 的路由标识字符串追加到 topLevelRoutes 的 listOf(...) 中。
    //    - 若希望某个二级页面在特定条件下不隐藏底栏：修改 val showBottomBar = ... 的条件表达式。
    // =========================================================================================
    val currentRoute = when {
        previewUri != null -> "preview"
        editingMemorialCard != null -> "memorial_edit"                 // 🌟 Tab 2 纪念大树二级自定义编辑全屏页
        isSettingsOpen && isSettingsSubScreenOpen -> "settings_detail" // 二级设置全屏页
        isSettingsOpen -> "settings"                                   // 第 4 个主 Tab：设置
        showAlarmDialog -> "time"                                      // 第 3 个主 Tab：版本时间线
        showHelpDialog -> "calendar"                                   // 第 2 个主 Tab：纪念大树
        else -> "home"                                                 // 第 1 个主 Tab：主页
    }

    // 🌟 4 个有效主 Tab 路由白名单：确保在主 Tab 间任意切换时底栏常驻显示（净化历史死代码路由）
    val topLevelRoutes = remember {
        listOf(
            "home",
            "calendar",
            "time",
            "settings"
        )
    }
    // 🌟 软键盘弹出自动平滑避让隐藏，键盘收起自动回弹恢复 (通过 WindowInsets.ime 判定键盘高度)
    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    val showBottomBar = (currentRoute in topLevelRoutes) && !isImeVisible

    // ----------------------------------------------------------------------
    // 💾 [数据持久化存取]
    // ----------------------------------------------------------------------
    // 保存排序后的图片地址到手机本地存储
    val saveUrisToDisk = {
        scope.launch {
            // 🛡️ 核心微调：按照拖动后的【视觉顺序 itemOrder】重新组合数据并存储
            val data = itemOrder.map { selectedImageUris[it]?.toString() ?: "" }.joinToString("|")
            context.dataStore.edit { it[SAVED_URIS_KEY] = data }
        }
    }

    // App 冷启动时，读取本地保存的数据 (数量、图片地址、标语)
    LaunchedEffect(Unit) {
        val prefs = context.dataStore.data.first()
        // 🛡️ 注入极值防爆兜底：严防非法值、0 或负数进入系统状态，杜绝大图预览 Pager 抛出 IllegalArgumentException
        displayCount = (prefs[PHOTO_COUNT_KEY]?.toIntOrNull() ?: 7).coerceIn(1, MAX_FRAME_COUNT)

        val savedString = prefs[SAVED_URIS_KEY] ?: ""
        if (savedString.isNotEmpty()) {
            savedString.split("|").forEachIndexed { index, path ->
                if (path.isNotEmpty() && index < MAX_FRAME_COUNT) {
                    selectedImageUris[index] = Uri.parse(path)
                }
            }
        }

        // 🛡️ 严正约束：仅在用户明确开启应用锁 (BIOMETRIC_LOCK_KEY == true) 或 身份验证器锁时才派发锁定与鉴权
        val lockEnabled = prefs[BIOMETRIC_LOCK_KEY] ?: false
        val totpLock = AuraTotpManager.isTotpLockEnabled(context)
        isTotpLockEnabled = totpLock
        if (lockEnabled) {
            isLocked = true
            biometricPromptTrigger = SystemClock.elapsedRealtime()
        } else if (totpLock) {
            isLocked = true
        } else {
            isLocked = false
        }
    }

    // 🌟 开屏阶段四启动主界面淡入后，协同触发顶部问候栏与节日彩蛋入场
    val hasSplashStartedReveal = !showSplashOverlay || splashRevealProgress > 0.15f
    LaunchedEffect(hasSplashStartedReveal, isLocked) {
        if (!isLocked && hasSplashStartedReveal) {
            titleVisible = true
        }
    }

    // 判断是否需要弹出版本公告（待开屏动画退场完毕且非锁定态后再触发）
    var hasCheckedAnnouncement by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(isLocked, showSplashOverlay) {
        if (!isLocked && !showSplashOverlay && !hasCheckedAnnouncement) {
            val prefs = context.dataStore.data.first()
            if (prefs[SHOW_ANNOUNCEMENT_KEY] ?: true) {
                showAnnouncementDialog = true
            }
            hasCheckedAnnouncement = true
        }
    }

    // 5.2 升级：支持多选图片并优化填充逻辑
    // 相册多选图选择器（私有沙盒安全落盘 + 槽位精准映射）
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = MAX_FRAME_COUNT)
    ) { uris ->
        MainActivity.skipNextBackgroundLock = false
        if (uris.isNotEmpty()) {
            scope.launch {
                val currentDisplayCount = displayCount
                val visibleSlots = itemOrder.take(currentDisplayCount)

                // 目标槽位：优先取记录的 targetSlotIndex，若未指定则取当前可见的第一个空槽位
                val targetSlot = targetSlotIndex
                    ?: visibleSlots.firstOrNull { selectedImageUris[it] == null }
                    ?: visibleSlots.firstOrNull()
                    ?: 0

                // 其余空槽位（排除已作为目标槽位的 targetSlot）
                val remainingEmptySlots = visibleSlots.filter { it != targetSlot && selectedImageUris[it] == null }

                // 槽位分配：第一个图片填入目标槽位，后续图片按序填入空余槽位
                val slotAssignments = mutableListOf<Pair<Int, Uri>>()
                slotAssignments.add(targetSlot to uris[0])

                val remainingUris = uris.drop(1)
                for (i in 0 until minOf(remainingUris.size, remainingEmptySlots.size)) {
                    slotAssignments.add(remainingEmptySlots[i] to remainingUris[i])
                }

                // 超选友好 Toast 提示（当用户挑选数量大于可填入的槽位数时）
                if (uris.size > slotAssignments.size) {
                    val filledCount = slotAssignments.size
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "已填入 ${filledCount} 张，超出数量已忽略", Toast.LENGTH_SHORT).show()
                    }
                }

                // 在 Dispatchers.IO 协程中执行沙盒安全拷贝、防爆下采样落盘与旧文件清理
                for ((slot, sourceUri) in slotAssignments) {
                    // 若原槽位已有沙盒文件，安全清理旧文件防止无用占用
                    val oldUri = selectedImageUris.getOrNull(slot)
                    if (oldUri?.scheme == "file") {
                        try {
                            File(oldUri.path ?: "").delete()
                        } catch (_: Exception) {}
                    }

                    val sandboxUri = saveImageToSandbox(context, sourceUri, slot)
                    selectedImageUris[slot] = sandboxUri
                }

                saveUrisToDisk()
                targetSlotIndex = null
            }
        } else {
            targetSlotIndex = null
        }
    }

    // ----------------------------------------------------------------------
    // 🎨 [时态视觉引擎 (Gemini Style)]
    // 根据当前 24 小时制时间，动态计算问候语和底部光晕颜色
    // 时段划分业务规范：
    // - 清晨/早晨 (07:00 ~ 11:59)："早上好"，对应晨曦柔和光晕 (morningColor)
    // - 正午/午间 (12:00 ~ 13:59)："中午好"，对应晴空明亮光晕 (noonColor)
    // - 午后/傍晚 (14:00 ~ 19:59)："下午好"，对应落日余晖光晕 (afternoonColor)
    // - 静夜/深夜 (20:00 ~ 次日 06:59)："晚上好"，对应静谧星夜光晕 (nightColor)
    // ----------------------------------------------------------------------
    var hour by remember { mutableIntStateOf(java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) }

    val greetingText = when (hour) {
        in 7..11 -> "早上好"   // 早晨时段 (07:00 ~ 11:59)
        in 12..13 -> "中午好"  // 午间时段 (12:00 ~ 13:59)
        in 14..19 -> "下午好"  // 傍晚时段 (14:00 ~ 19:59)
        else -> "晚上好"       // 夜间时段 (20:00 ~ 次日 06:59)
    }

    // 2. 统一计算底部光晕颜色（支持从 DataStore 动态响应与平滑过渡）
    val isDarkTheme = LocalIsDarkTheme.current
    val preferencesState by context.dataStore.data.collectAsState(initial = null)
    val isBiometricLockEnabled = preferencesState?.get(BIOMETRIC_LOCK_KEY) ?: initialBiometricEnabled
    val timeoutMinutes = preferencesState?.get(BIOMETRIC_LOCK_TIMEOUT_KEY) ?: initialTimeout
    val themeModeInt = preferencesState?.get(KEY_APP_THEME_MODE) ?: AppThemeMode.MODE_LIGHT.value
    val currentThemeMode = remember(themeModeInt) { AppThemeMode.fromValue(themeModeInt) }

    // 🌟 实验室「导航栏振动」响应式状态流：优先读取 experimentalDataStore，缺失时安全回退旧版 SharedPreferences
    val experimentalState by context.experimentalDataStore.data.collectAsState(initial = null)
    val isNavHapticEnabled = experimentalState?.get(NAV_BAR_HAPTIC_KEY) ?: remember {
        context.getSharedPreferences(AURA_PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_NAV_BAR_HAPTIC_ENABLED, false)
    }

    // 🌟 动态同步全局 FLAG_SECURE 防护，防止后台多任务卡片（Recents）截屏泄露
    LaunchedEffect(isBiometricLockEnabled, isTotpLockEnabled) {
        activity?.let { act ->
            if (isBiometricLockEnabled || isTotpLockEnabled) {
                act.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            } else {
                act.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
    }

    // 监听前后台生命周期切换（基于 ON_STOP 计时及系统 PhotoPicker 豁免防误锁机制）
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    if (isBiometricPromptActive && isLocked) {
                        // 正在弹出生物识别时切后台，系统会取消弹窗，标记恢复时补偿弹窗
                        needsPromptOnResume = true
                    }
                }
                Lifecycle.Event.ON_STOP -> {
                    // 若非生物识别鉴权弹窗本身引起的失焦，且未被系统 PhotoPicker 豁免，才记录离开前台的高精度系统运行时间戳
                    if (!isBiometricPromptActive && !MainActivity.skipNextBackgroundLock) {
                        backgroundTimestamp = SystemClock.elapsedRealtime()
                    }
                }
                Lifecycle.Event.ON_START -> {
                    if (MainActivity.skipNextBackgroundLock) {
                        MainActivity.skipNextBackgroundLock = false
                        backgroundTimestamp = 0L
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    // 🌟 桌面小组件点击跳转直达 Tab 2 纪念大树或对应卡片二级编辑页
                    val hostAct = context as? android.app.Activity
                    val directCardId = hostAct?.intent?.getStringExtra("EXTRA_DIRECT_EDIT_CARD_ID")
                        ?: hostAct?.intent?.getStringExtra("EXTRA_CARD_ID")
                        ?: MainActivity.directEditCardIdSignal

                    if (!directCardId.isNullOrBlank()) {
                        showHelpDialog = true
                        isSettingsOpen = false
                        isSettingsSubScreenOpen = false
                        showAlarmDialog = false
                        MainActivity.directEditCardIdSignal = null
                        MainActivity.openMemorialTabSignal = false
                        hostAct?.intent?.removeExtra("EXTRA_DIRECT_EDIT_CARD_ID")
                        hostAct?.intent?.removeExtra("EXTRA_CARD_ID")
                        hostAct?.intent?.removeExtra("EXTRA_OPEN_MEMORIAL_TAB")

                        val targetCard = com.example.wxxx.widget.AuraWidgetProvider.getCardById(context, directCardId)
                        if (targetCard != null) {
                            editingMemorialCard = targetCard
                        }
                    } else if (hostAct?.intent?.getBooleanExtra("EXTRA_OPEN_MEMORIAL_TAB", false) == true || MainActivity.openMemorialTabSignal) {
                        showHelpDialog = true
                        isSettingsOpen = false
                        isSettingsSubScreenOpen = false
                        showAlarmDialog = false
                        editingMemorialCard = null
                        MainActivity.openMemorialTabSignal = false
                        hostAct?.intent?.removeExtra("EXTRA_OPEN_MEMORIAL_TAB")
                    }

                    // 🌟 返回前台时重新校准当前系统小时数，确保时态问候语与光晕精准对应
                    hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                    isTotpLockEnabled = AuraTotpManager.isTotpLockEnabled(context)
                    val isAnyLock = isBiometricLockEnabled || isTotpLockEnabled
                    if (!isBiometricPromptActive && backgroundTimestamp > 0L && isAnyLock) {
                        // 短路判断：如果 timeoutMinutes == 0（即选择了立即锁定），则无视后台驻留时间差，返回前台 100% 立即触发锁定
                        val shouldLock = if (timeoutMinutes == 0) {
                            true
                        } else {
                            val elapsedMillis = SystemClock.elapsedRealtime() - backgroundTimestamp
                            val timeoutMillis = timeoutMinutes * 60 * 1000L
                            elapsedMillis >= timeoutMillis
                        }

                        if (shouldLock) {
                            isLocked = true
                            isSettingsOpen = false
                            previewUri = null
                            showHelpDialog = false
                            showAlarmDialog = false
                            if (isBiometricLockEnabled) {
                                biometricPromptTrigger = SystemClock.elapsedRealtime()
                            }
                        }
                    }
                    backgroundTimestamp = 0L

                    // 🌟 前后台切回弹窗补偿：若功能开启且仍处于锁定状态且由于切后台被系统取消，自动触发补弹，消除“多点一次屏幕”
                    if (isBiometricLockEnabled && isLocked && !isBiometricPromptActive && needsPromptOnResume) {
                        needsPromptOnResume = false
                        biometricPromptTrigger = SystemClock.elapsedRealtime()
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            pendingUndoItem?.let { item ->
                if (item.uri.scheme == "file" && selectedImageUris.none { it == item.uri }) {
                    try { File(item.uri.path ?: "").delete() } catch (_: Exception) {}
                }
                pendingUndoItem = null
            }
        }
    }

    // 锁定状态下自动唤起生物识别 (严正门控：仅在功能开启且处于锁定态时执行)
    LaunchedEffect(isLocked, biometricPromptTrigger, isBiometricLockEnabled) {
        if (isBiometricLockEnabled && isLocked && activity != null && !isBiometricPromptActive) {
            showBiometricPrompt(
                activity = activity,
                onSuccess = {
                    isLocked = false
                    needsPromptOnResume = false
                },
                onError = { errorCode, errString ->
                    // 1. 用户按 Home 键切后台或系统取消验证时，记录补偿标记，返回前台时自动补弹
                    if (errorCode == BiometricPrompt.ERROR_USER_CANCELED || errorCode == BiometricPrompt.ERROR_CANCELED) {
                        needsPromptOnResume = true
                    } else if (errorCode == BiometricPrompt.ERROR_LOCKOUT || errorCode == BiometricPrompt.ERROR_LOCKOUT_PERMANENT) {
                        // 2. 补充连续输错冻结的用户反馈 Toast，消除用户指纹被冻结时的假死感
                        Toast.makeText(context, errString.ifBlank { "尝试次数过多，请稍后再试" }, Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }

    val isAnyLockActive = (isBiometricLockEnabled || isTotpLockEnabled) && isLocked
    var isColdStartLock by rememberSaveable { mutableStateOf(initialLocked) }

    LaunchedEffect(isAnyLockActive) {
        if (isAnyLockActive) {
            showSplashOverlay = false
            splashRevealProgress = 1f
        }
    }

    val overlayAlpha by animateFloatAsState(
        targetValue = if (isAnyLockActive) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "overlayAlpha"
    )

    val effectiveOverlayAlpha = if (isColdStartLock && isLocked) 1f else overlayAlpha

    // 🌟 主页专属入场微缩放控制器 (0.96f -> 1.0f)
    val homeScale by animateFloatAsState(
        targetValue = if (isAnyLockActive) 0.96f else 1.0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "homeScale"
    )

    // 🌟 主页专属入场透明度控制器 (0f -> 1.0f)
    val homeAlpha by animateFloatAsState(
        targetValue = if (isAnyLockActive) 0f else 1.0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "homeAlpha"
    )

    val liquidBackdropState = rememberLiquidBackdropState()

    // =========================================================================================
    // 🖼️ [页面主骨架：Scaffold & UI 树]
    // ==============================================
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC))
    ) {
        // 🌟 视觉定格与丝滑展开：锁定态不露痕迹；解锁瞬间主页从 0.96 微缩状态优雅浮现展开
        if (!isAnyLockActive || effectiveOverlayAlpha < 1f) {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val revealScale = 0.965f + 0.035f * splashRevealProgress
                        alpha = homeAlpha * splashRevealProgress
                        scaleX = homeScale * revealScale
                        scaleY = homeScale * revealScale
                        translationY = (1f - splashRevealProgress) * 18.dp.toPx()
                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin.Center
                    },
                containerColor = if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC),
                floatingActionButtonPosition = FabPosition.Center,
                // =========================================================================================
                // 💊 [底部悬浮导航栏动态入场/离场系统 - AnimatedVisibility & Z 轴 20f 制空权]
                // 【灵魂三问】：
                // 1. 这是什么？
                //    - 这是 Aura 21.0 底部悬浮灵动导航栏的入场、离场动效与最高 Z 轴层级保障容器。
                // 2. 它能干什么？
                //    - 监听 showBottomBar 状态，在主 Tab 切换时以 350ms 优雅的垂直滑入 (slideInVertically) + 淡入 (fadeIn) 显现；
                //    - 进入二级全屏页面时，通过 slideOutVertically 向下滑出屏幕并淡出消失；
                //    - 软键盘 (IME) 弹出时自动平滑隐藏避让，键盘收起时优雅回弹恢复；
                //    - 严守全局 Z 轴层级设计（全屏锁定遮罩 zIndex(20f) > 二级页面 zIndex(10f) > 底部导航栏 zIndex(5f) / 悬浮槽位 zIndex(20f) > 防穿模白盾 zIndex(9f)），杜绝层级错乱与穿模。
                // 3. 怎么调整参数？
                //    - 若需调整底栏滑入滑出速度：修改 tween(durationMillis = 350, easing = FastOutSlowInEasing)。
                //    - 若需调整滑出方向或初末偏移量：修改 initialOffsetY / targetOffsetY 的 Lambda 返回值。
                //    - 必须严守 zIndex 层级铁律，切勿调小。
                // =========================================================================================
                floatingActionButton = {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showBottomBar,
                        modifier = Modifier.zIndex(20f), // 💡 调整此处更改底栏胶囊层级（必须保持 20f > 二级全屏页 10f > 防穿模白盾 9f，防止层级错乱）
                        enter = slideInVertically(
                            initialOffsetY = { it }, // 💡 调整此处更改底栏滑入初始偏移（{ it } 代表从完全屏幕底部向上滑入）
                            animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing) // 💡 调整此处更改底栏滑入时长（默认 350ms）
                        ) + fadeIn(animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)),
                        exit = slideOutVertically(
                            targetOffsetY = { it }, // 💡 调整此处更改底栏退场目标偏移（{ it } 代表完全向下滑出屏幕之外）
                            animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing) // 💡 调整此处更改底栏滑出时长（默认 350ms）
                        ) + fadeOut(animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing))
                    ) {
                        Box(
                            modifier = Modifier
                                .offset { androidx.compose.ui.unit.IntOffset(0, bottomBarOffset.roundToPx()) }
                                .zIndex(20f) // 💡 调整此处保证容器 Box 与外层 AnimatedVisibility 共享 20f 最高层级
                        ) {
                            ExpandableFab(
                                // 智能识别：告诉胶囊现在该滑到哪个图标下面
                                selectedIndex = when {
                                    isSettingsOpen -> 3      // 对应右侧的“设置”按钮
                                    showAlarmDialog -> 2     // 对应第 3 个 Tab：时间线/纸飞机
                                    showHelpDialog -> 1      // 对应第 2 个 Tab：Tab 2 实验性功能/探索空间占位弹窗
                                    else -> 0                // 默认主页
                                },
                                liquidBackdropState = liquidBackdropState,
                                isNavHapticEnabled = isNavHapticEnabled,
                                onHomeClick = {
                                    isMainScrollingUp = true
                                    isSettingsOpen = false
                                    isSettingsSubScreenOpen = false
                                    showHelpDialog = false
                                    showAlarmDialog = false  // 🌟 关闭闹钟
                                    editingMemorialCard = null
                                },
                                onTab2Click = {
                                    isHelpScrollingUp = true
                                    if (showHelpDialog) {
                                        scope.launch { helpScrollState.animateScrollTo(0) }
                                    }
                                    isSettingsOpen = false
                                    isSettingsSubScreenOpen = false
                                    showHelpDialog = true
                                    showAlarmDialog = false  // 🌟 关闭闹钟
                                    editingMemorialCard = null
                                    isHelpScrollingUp = true
                                },
                                onAlarmClick = {
                                    isAlarmScrollingUp = true
                                    isSettingsOpen = false
                                    isSettingsSubScreenOpen = false
                                    showHelpDialog = false
                                    showAlarmDialog = true   // 🌟 独占打开闹钟
                                    editingMemorialCard = null
                                },
                                onSettingsClick = {
                                    isSettingsScrollingUp = true
                                    isSettingsOpen = true
                                    isSettingsSubScreenOpen = false
                                    showHelpDialog = false
                                    showAlarmDialog = false  // 🌟 关闭闹钟
                                    editingMemorialCard = null
                                }
                            )
                        }
                    }
                }

            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .captureLiquidBackdrop(liquidBackdropState)
                ) {
                    // 统一纯净页面背景层 (浅色 #F8FAFC / 深色 #0F172A，彻底移除旧版光晕渐变)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC))
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    ) {
                    Box(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // ----------------------------------------------------------------------
                        // ✨ 顶部标题栏区域 (AnimatedVisibility 负责滑动隐藏/展示动画)
                        // --------------------------------------------------------
                        AnimatedVisibility(
                            visible = titleVisible,
                            modifier = Modifier
                                .offset {
                                    androidx.compose.ui.unit.IntOffset(
                                        0,
                                        topBarOffset.roundToPx()
                                    )
                                }
                                .zIndex(1f),
                            enter = fadeIn(animationSpec = tween(800)) +
                                    slideInVertically(
                                        initialOffsetY = { 50 },
                                        animationSpec = tween(600)
                                    )
                        ) {
                            var isHolidayBlessingVisible by remember { mutableStateOf(false) }
                            val topBarBaseColor = if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC)
                            val topBarGradientBrush = remember(isDarkTheme) {
                                Brush.verticalGradient(
                                    0.0f to topBarBaseColor.copy(alpha = 0.96f),
                                    0.58f to topBarBaseColor.copy(alpha = 0.86f),
                                    0.82f to topBarBaseColor.copy(alpha = 0.42f),
                                    1.0f to topBarBaseColor.copy(alpha = 0.0f)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth() // 👈 2. 撑满宽度
                                    // 👇 3. 核心升级：平滑垂直渐变光晕遮罩，彻底消除矩形底框硬边界
                                    .background(brush = topBarGradientBrush)
                                    // 👇 2. 新增这行！在背景之后加状态栏 padding，把文字安全地挤下来
                                    .statusBarsPadding() // 👈 这里保留，保证“你好”文字在状态栏下面，不被摄像头遮挡

                                    // 👇 加上这一行：单纯把整行元素在视觉上往下平移
                                    .offset(y = 20.dp)
                                    // 👇 4. 底部延伸渐变过渡区，平滑消融底边
                                    .padding(top = 14.dp, bottom = 28.dp, start = 24.dp, end = 24.dp)
                            ) {
                                // 底层/左侧大标题抽屉动画
                                AnimatedVisibility(
                                    visible = !isHolidayBlessingVisible,
                                    modifier = Modifier.align(Alignment.CenterStart),
                                    enter = fadeIn(tween(280, delayMillis = 50)) +
                                        slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { -it / 2 },
                                    exit = fadeOut(tween(200)) +
                                        slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { -it / 2 }
                                ) {
                                    // 👇 2. 修改 Text，让它使用我们刚刚计算出来的 greetingText
                                    Text(
                                        text = greetingText, // 👈 替换掉写死的 "你好"
                                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color.Black,
                                        fontSize = 40.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.5.sp
                                    )
                                }

                                // 上层/全宽节日彩蛋组件
                                AuraHolidayDoodle(
                                    isDarkTheme = isDarkTheme,
                                    showBlessing = isHolidayBlessingVisible,
                                    onShowBlessingChange = { isHolidayBlessingVisible = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.CenterEnd)
                                )
                            }
                        }

                        // =========================================================================================
                        // 📱 [画框主列表：LazyColumn 极简清晰实体呈现]
                        // 【灵魂三问】：
                        // 1. 这是什么？
                        //    - 这是 Aura 主页画框卡片的动态滚动列表，移除上下边缘渐变遮罩，使相框在滚动至边缘时保持原本清晰的实体呈现。
                        // 2. 它能干什么？
                        //    - 展示最多 10 个可交互相框卡片（点击选图/预览大图，长按触发独立排序弹窗）；
                        //    - 保持顶部与底部安全避让间距（top = 140.dp, bottom = 100.dp），防止列表内容被顶栏或底栏截断或穿模。
                        // 3. 怎么调整参数？
                        //    - 若需调整卡片垂直间距：修改 verticalArrangement = Arrangement.spacedBy(16.dp)。
                        //    - 若需调整列表上下安全避让：修改 contentPadding 的 top = 140.dp 与 bottom = 100.dp。
                        // =========================================================================================
                        val topFadeDp = (138.dp + topBarOffset).coerceAtLeast(48.dp)
                        val bottomFadeDp = 96.dp
                        val topFadePx = with(density) { topFadeDp.toPx() }
                        val bottomFadePx = with(density) { bottomFadeDp.toPx() }
                        val topFadeBrush = remember(topFadePx) {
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

                        LazyColumn(
                            state = lazyListState,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                                .drawWithContent {
                                    drawContent()
                                    val h = size.height
                                    if (h > 0f) {
                                        val safeTop = topFadePx.coerceAtMost(h * 0.5f)
                                        val safeBottom = bottomFadePx.coerceAtMost(h * 0.5f)
                                        drawRect(
                                            brush = topFadeBrush,
                                            topLeft = Offset.Zero,
                                            size = Size(size.width, safeTop),
                                            blendMode = BlendMode.DstIn
                                        )
                                        withTransform({ translate(top = h - safeBottom) }) {
                                            drawRect(
                                                brush = bottomFadeBrush,
                                                topLeft = Offset.Zero,
                                                size = Size(size.width, safeBottom),
                                                blendMode = BlendMode.DstIn
                                            )
                                        }
                                    }
                                }
                                .clickable(enabled = isFabExpanded) { isFabExpanded = false },
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 140.dp,
                                bottom = 100.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(
                                items = itemOrder.take(displayCount),
                                key = { originalIndex -> "slot_$originalIndex" },
                                contentType = { "photo_card" }
                            ) { originalIndex ->
                                Box(
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = null,
                                        fadeOutSpec = null,
                                        placementSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessLow
                                        )
                                    )
                                ) {
                                    AppListItem(
                                        uri = selectedImageUris.getOrNull(originalIndex),
                                        isUndoVisible = pendingUndoItem?.slotIndex == originalIndex,
                                        onUndo = {
                                            val item = pendingUndoItem
                                            if (item != null && item.slotIndex == originalIndex) {
                                                AuraHaptics.perform(haptic)
                                                selectedImageUris[originalIndex] = item.uri
                                                pendingUndoItem = null
                                                saveUrisToDisk()
                                            }
                                        },
                                        onSelect = {
                                            pendingUndoItem?.let { item ->
                                                if (item.uri.scheme == "file" && selectedImageUris.none { it == item.uri }) {
                                                    try { File(item.uri.path ?: "").delete() } catch (_: Exception) {}
                                                }
                                                pendingUndoItem = null
                                            }
                                            targetSlotIndex = originalIndex
                                            MainActivity.skipNextBackgroundLock = true
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        onPreview = { uri ->
                                            previewUri = uri
                                        },
                                        onDelete = {
                                            if (originalIndex in selectedImageUris.indices) {
                                                val oldUri = selectedImageUris[originalIndex]
                                                if (oldUri != null) {
                                                    // 若此前已有未超时的暂存项，立即清理其不再被引用的本地缓存文件
                                                    pendingUndoItem?.let { prev ->
                                                        if (prev.uri != oldUri && prev.uri.scheme == "file" && selectedImageUris.none { it == prev.uri }) {
                                                            try { File(prev.uri.path ?: "").delete() } catch (_: Exception) {}
                                                        }
                                                    }
                                                    // 暂存被删图片数据（延迟清理）
                                                    pendingUndoItem = PendingUndoPhoto(slotIndex = originalIndex, uri = oldUri)
                                                    selectedImageUris[originalIndex] = null
                                                    saveUrisToDisk()
                                                }
                                            }
                                        },
                                        onLongPress = {
                                            pendingUndoItem?.let { item ->
                                                if (item.uri.scheme == "file" && selectedImageUris.none { it == item.uri }) {
                                                    try { File(item.uri.path ?: "").delete() } catch (_: Exception) {}
                                                }
                                                pendingUndoItem = null
                                            }
                                            showSortDialog = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // =========================================================================================
                // 🪟 [全家桶弹窗控制区]
                // 这里拦截并渲染 App 内的各种 Dialog 面板
                // =========================================================================================

                // =========================================================================================
                // 🪟 [1. 版本公告弹窗 - 光感浮岛旗舰级升级]
                // 【灵魂三问】：
                // 1. 这是什么？
                //    - 这是 Aura 21.0 全新重构的光感浮岛版本公告对话框（showAnnouncementDialog）。
                // 2. 它能干什么？
                //    - 冷启动时根据 DataStore 中的 SHOW_ANNOUNCEMENT_KEY 自动判断拉起；
                //    - 以双色光感渐变标题（✨ Aura 最新公告）展现版本特性；
                //    - 提供支持垂直滚动的呼吸感特性列表及 Google / 骁龙 / 天玑芯片合作伙伴无背景微标；
                //    - 底部提供【我知道了】（曜石黑胶囊流体按钮）与【不再显示】（持久化标记置灰关闭）主次双操作。
                // 3. 怎么调整参数？
                //    - 浮岛圆角：修改 RoundedCornerShape(32.dp)；浮岛高度：修改 tonalElevation = 8.dp。
                //    - 边框描边：修改 dialogBorder 的 1.dp 半透明高光色。
                //    - 标题渐变：修改 Brush.linearGradient 的色彩清单（日间：Indigo -> Cyan；夜间：亮紫 -> 青蓝）。
                //    - 列表间距：修改 verticalArrangement = Arrangement.spacedBy(14.dp)。
                //    - 主按钮样式：修改【我知道了】的 containerColor（默认曜石黑 0xFF2C2C2C / 0xFF383D47）与 RoundedCornerShape(50)。
                // =========================================================================================
                if (showAnnouncementDialog) {
                    val dialogBg = if (isDarkTheme) Color(0xFF1E1E1E) else Color.White
                    val dialogBorder = if (isDarkTheme) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.05f)
                    val sectionHeaderColor = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1F2937)
                    val itemTextColor = if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFF334155)
                    val dismissTextColor = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                    val maxDialogHeight = (androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp * 0.72f).dp

                    AlertDialog(
                        modifier = Modifier
                            .widthIn(min = 320.dp, max = 350.dp) // 💡 调整此处更改公告弹窗宽度范围（默认 min=320.dp, max=350.dp）
                            .heightIn(max = maxDialogHeight) // 💡 调整此处更改弹窗最大高度限制（默认屏幕高 72%）
                            .border(
                                width = 1.dp, // 💡 调整此处更改外层极细质感描边粗细（默认 1.dp）
                                color = dialogBorder,
                                shape = RoundedCornerShape(32.dp) // 💡 调整此处更改描边圆角弧度（需与下行 shape 严格同步）
                            ),
                        shape = RoundedCornerShape(32.dp), // 💡 调整此处更改光感浮岛外层超大圆角（默认 32.dp 旗舰圆角，建议 28-36.dp）
                        containerColor = dialogBg, // 💡 调整此处更改弹窗底色（深色模式：0xFF1E1E1E；浅色模式：纯白）
                        tonalElevation = 0.dp, // 💡 彻底设为 0.dp，消除 Material 3 浅色模式下的主题淡绿染色
                        onDismissRequest = { showAnnouncementDialog = false },
                        title = {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp)
                            ) {
                                Text(
                                    text = "✨最新公告",
                                    fontSize = 20.sp, // 💡 调整此处更改大标题文字字号（默认 20.sp，加粗）
                                    fontWeight = FontWeight.Bold,
                                    style = androidx.compose.ui.text.TextStyle(
                                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                            colors = if (isDarkTheme) listOf(Color(0xFF38BDF8), Color(0xFF22D3EE)) // 💡 深色模式高饱和亮蓝 -> 亮青
                                                     else listOf(Color(0xFF4F46E5), Color(0xFF0891B2)) // 💡 浅色模式渐变色：极客靛蓝 -> 深湖青
                                        )
                                    ),
                                    letterSpacing = (-0.3).sp // 💡 调整此处更改标题字间距（-0.3.sp 营造现代紧凑高级感）
                                )

                                Spacer(modifier = Modifier.height(12.dp)) // 💡 调整此处更改标题与分割线之间的上下留白（默认 12.dp）

                                androidx.compose.material3.HorizontalDivider(
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.06f), // 💡 调整此处更改极浅分割线透明度
                                    thickness = 0.8.dp // 💡 调整此处更改极浅分割线厚度（默认 0.8.dp 纤细分割）
                                )
                            }
                        },
                        text = {
                            // 💡 [v22.0 首页最新公告清单]：在此处直接填入具体更新文案即可自动渲染展示
                            val v22AnnouncementItems = listOf(
                                "勋章系统已上线，赶快去瞧瞧吧！",
                                "版本日志内藏有彩蛋哦~"
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                                    .padding(top = 2.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp) // 💡 调整此处更改更新条目之间的垂直行间距（默认 14.dp 充足呼吸感）
                            ) {
                                Text(
                                    text = "更新内容：",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = sectionHeaderColor,
                                    letterSpacing = 0.2.sp
                                )

                                v22AnnouncementItems.forEachIndexed { index, content ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = "${index + 1}. ",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            lineHeight = 20.sp,
                                            color = itemTextColor
                                        )
                                        Text(
                                            text = content,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Normal,
                                            lineHeight = 20.sp,
                                            color = itemTextColor
                                        )
                                    }
                                }
                            }
                        },

                        confirmButton = {
                            androidx.compose.material3.Button(
                                onClick = { showAnnouncementDialog = false },
                                shape = RoundedCornerShape(50), // 💡 调整此处更改【我知道了】主按钮胶囊流体圆角（50 为全胶囊）
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = if (isDarkTheme) Color(0xFF10B981) else Color(0xFF2C2C2C), // 💡 深色模式下使用品牌主题绿底，浅色模式保持曜石黑
                                    contentColor = Color.White // 💡 调整此处更改主按钮字体颜色（默认纯白高对比度）
                                ),
                                elevation = androidx.compose.material3.ButtonDefaults.buttonElevation(
                                    defaultElevation = 2.dp, // 💡 调整此处更改按钮静止默认阴影高度（默认 2.dp 浮动触感）
                                    pressedElevation = 4.dp // 💡 调整此处更改按钮按下时的投影高度（默认 4.dp）
                                ),
                                modifier = Modifier
                                    .height(30.dp) // 💡 调整此处更改主按钮高度（默认 36.dp，精致小巧）
                                    .padding(start = 4.dp), // 💡 调整此处更改主次按钮防误触横向间距
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = "我知道了",
                                    fontSize = 13.sp, // 💡 调整此处更改主按钮字号（默认 13.sp，精致协调）
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        },
                        dismissButton = {
                            androidx.compose.material3.TextButton(
                                onClick = {
                                    scope.launch {
                                        context.dataStore.edit { it[SHOW_ANNOUNCEMENT_KEY] = false }
                                    }
                                    showAnnouncementDialog = false
                                },
                                shape = RoundedCornerShape(50), // 💡 调整此处更改【不再显示】次按钮胶囊圆角
                                colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                                    contentColor = dismissTextColor // 💡 调整此处更改次级按钮低调文字颜色
                                ),
                                modifier = Modifier
                                    .height(30.dp) // 💡 调整此处更改次按钮高度（与主按钮保持 36.dp 高度一致）
                                    .padding(end = 4.dp), // 💡 调整此处更改次按钮右侧边距
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    text = "不再显示",
                                    fontSize = 12.5.sp, // 💡 调整此处更改次按钮字号（默认 12.5.sp，略小以拉开主次层次）
                                    fontWeight = FontWeight.Normal,
                                    color = dismissTextColor
                                )
                            }
                        }
                    )
                }

                // =========================================================================================
                // 🛡️ [跨页面切换防穿模白盾：White Shield Isolation]
                // 【灵魂三问】：
                // 1. 这是什么？
                //    - 这是 Aura 21.0 独创的物理层级防穿模保护层（处于 Z 轴 9f）。
                // 2. 它能干什么？
                //    - 当任意二级全屏 Dialog（探索空间占位、时间看板、设置中心）开启时同步淡入；
                //    - 严格垫在 10f 的二级全屏大窗口正下方、0f 的主页元素正上方；
                //    - 彻底遮蔽底层主页的标题与 "+" 号，根除跨页面切换时由于透明度叠加或过渡插值造成的主页元素闪烁漏出。
                // 3. 怎么调整参数？
                //    - 必须严守 Z 轴排序：底栏(20f) > 二级全屏页(10f) > 白盾(9f) > 主页(0f)，不可随意调换。
                //    - 渐隐渐显速度：修改 tween(250) 和 tween(200)。
                // =========================================================================================
                val isAnyPageOpen = showHelpDialog || showAlarmDialog || isSettingsOpen || (editingMemorialCard != null)
                androidx.compose.animation.AnimatedVisibility(
                    visible = isAnyPageOpen,
                    modifier = androidx.compose.ui.Modifier.zIndex(9f), // 💡 调整此处更改防穿模白盾层级（严格维持 9f，垫在二级全屏页 10f 之下、主页 0f 之上）
                    enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(250)), // 💡 调整此处更改白盾淡入动画时长（默认 250ms）
                    exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(200))  // 💡 调整此处更改白盾淡出动画时长（默认 200ms）
                ) {
                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.ui.Modifier
                            .fillMaxSize()
                            .background(if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC)) // 💡 统一页面底色防穿模隔离盾
                    )
                }

                // 3. 底栏第 2 个 Tab：纪念大树（自定义贴纸与倒数日模块，全屏覆盖模式保持底层组件存活）
                androidx.compose.animation.AnimatedVisibility(
                    visible = showHelpDialog,
                    modifier = androidx.compose.ui.Modifier.zIndex(10f),
                    enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(250)),
                    exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(200))
                ) {
                    BackHandler { showHelpDialog = false }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Transparent)
                    ) {
                        MemorialTreeScreen(
                            scrollState = helpScrollState,
                            isPaused = editingMemorialCard != null,
                            onOpenCreateCard = { type, size ->
                                editingMemorialCard = MemorialCard(
                                    type = type,
                                    size = size,
                                    gradientIndex = if (type == MemorialCardType.COUNTDOWN) 1 else 0
                                )
                            },
                            onEditCard = { card ->
                                editingMemorialCard = card
                            }
                        )
                    }
                }

                // 🌟 Tab 2 二级全屏自定义编辑页面（带非空快照防闪烁缓存与 120Hz 物理微缩放转场）
                var cachedEditingCard by remember { mutableStateOf<MemorialCard?>(null) }
                if (editingMemorialCard != null) {
                    cachedEditingCard = editingMemorialCard
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = editingMemorialCard != null,
                    modifier = androidx.compose.ui.Modifier.zIndex(12f),
                    enter = fadeIn(animationSpec = tween(240, easing = FastOutSlowInEasing)) +
                            scaleIn(initialScale = 0.97f, animationSpec = tween(240, easing = FastOutSlowInEasing)),
                    exit = fadeOut(animationSpec = tween(200, easing = FastOutSlowInEasing)) +
                            scaleOut(targetScale = 0.97f, animationSpec = tween(200, easing = FastOutSlowInEasing))
                ) {
                    val cardToRender = editingMemorialCard ?: cachedEditingCard
                    if (cardToRender != null) {
                        val memorialRepo = remember { MemorialRepository.getInstance(context) }
                        Box(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            MemorialCardEditScreen(
                                initialCard = cardToRender,
                                onSaveCard = { updatedCard ->
                                    if (editingMemorialCard != null) {
                                        scope.launch {
                                            memorialRepo.saveCard(updatedCard)
                                        }
                                        editingMemorialCard = null
                                    }
                                },
                                onBack = {
                                    if (editingMemorialCard != null) {
                                        editingMemorialCard = null
                                    }
                                }
                            )

                            // 防连点保护：退出动画播放阶段（editingMemorialCard == null）屏蔽编辑页内部交互
                            if (editingMemorialCard == null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable(
                                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                            indication = null
                                        ) {}
                                )
                            }
                        }
                    }
                }

                // 🌟 预留的闹钟/便签全屏沉浸式页面 (大房子毛坯房)
                androidx.compose.animation.AnimatedVisibility(
                    visible = showAlarmDialog,
                    modifier = androidx.compose.ui.Modifier.zIndex(10f), // 🌟 核心修复：提升 Z 轴层级
                    enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(250)),
                    exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(200))
                ) {
                    var selectedAuraVersion by remember { mutableStateOf<AuraVersionInfo?>(null) }
                    var displayedAuraVersion by remember { mutableStateOf<AuraVersionInfo?>(null) }
                    if (selectedAuraVersion != null) {
                        displayedAuraVersion = selectedAuraVersion
                    }

                    BackHandler {
                        if (selectedAuraVersion != null) {
                            selectedAuraVersion = null
                        } else {
                            showAlarmDialog = false
                        }
                    }

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC))
                            .pointerInput(Unit) { detectTapGestures { } } // 拦截穿透点击
                    ) {
                        val density = androidx.compose.ui.platform.LocalDensity.current
                        val maxCollapsePx = remember(density) { with(density) { 140.dp.toPx() } }

                        // 🌟 精准消除父容器多余滚动距离 (Over-scroll Gap)：
                        // 卡片总高为 636.dp (216.dp 顶部留白 + 420.dp 卡片)，目标最大滚动阈值恰好为 140.dp (头像完全收缩点)
                        // 动态计算底部留白高度，使父容器滚动到底时 maxValue 恰好等于 140.dp (maxHeight - 496.dp)
                        val bottomSpacerHeight = (maxHeight - 496.dp).coerceAtLeast(0.dp)

                        // 🌟 物理硬顶拦截器：即使发生极端 Fling，一旦头像收缩完毕 (达到 140.dp) 绝不允许向上多推 1 像素
                        val parentClampConnection = remember(maxCollapsePx) {
                            object : NestedScrollConnection {
                                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                                    if (available.y < 0f && alarmScrollState.value >= maxCollapsePx.roundToInt()) {
                                        return available
                                    }
                                    if (available.y < 0f) {
                                        val current = alarmScrollState.value
                                        val maxAllowed = maxCollapsePx.roundToInt()
                                        val delta = -available.y
                                        if (current + delta > maxAllowed) {
                                            val allowed = (maxAllowed - current).coerceAtLeast(0)
                                            val excess = delta - allowed
                                            return Offset(0f, -excess)
                                        }
                                    }
                                    return Offset.Zero
                                }

                                override suspend fun onPreFling(available: Velocity): Velocity {
                                    if (available.y < 0f && alarmScrollState.value >= maxCollapsePx.roundToInt()) {
                                        return available
                                    }
                                    return Velocity.Zero
                                }
                            }
                        }

                        // 🌟 红区回弹平移动画增强 (Card List Spring Bounce Animation)：
                        // 捕获 parentScrollState 的滚动位移，使用 Spring 弹簧规格产生物理回弹阻尼感
                        val rawScrollY = alarmScrollState.value.toFloat()
                        val animatedScrollY by animateFloatAsState(
                            targetValue = rawScrollY,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy, // 中等回弹
                                stiffness = Spring.StiffnessMedium // 提高到中等刚度，敏捷紧凑跟手，大幅减少位移时间差并保留停靠回弹
                            ),
                            label = "CardListBounceAnimation"
                        )
                        val animatedOffsetY = rawScrollY - animatedScrollY

                        // 🌟 头像视觉真实中心与物理半径状态容器 (仅由头像自身圆形控件在 onGloballyPositioned 中动态上报)
                        var avatarPositionState by remember { mutableStateOf<Pair<Offset, Float>?>(null) }

                        // 0. 最底层沉浸式全屏背景：Aura 基因果冻方块游乐场 (全屏独立悬浮，仅保留头像自身力场，彻底清除上方虚位力场)
                        AuraJellyPlayground(
                            scrollState = alarmScrollState,
                            avatarPositionProvider = { avatarPositionState },
                            modifier = Modifier.fillMaxSize()
                        )

                        // 1. 中层：可滚动内容区（蓝区全局滚动：在顶部头像旁或底部留白滑动，控制父容器滚动及头像丝滑收缩）
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(1f) // 🌟 视差层级保护：卡片内容区悬浮于头像图层之上，彻底杜绝快速下拉时头像遮挡卡片
                                .nestedScroll(parentClampConnection)
                                .verticalScroll(alarmScrollState)
                        ) {
                            // 顶部留白：为初始状态居中大头像留出完整展示空间 (适配 startY = 140.dp，保持与卡片 30.dp 和谐间距)
                            Spacer(modifier = Modifier.height(216.dp))

                            // 🌟 极简圆角大卡片与 1:1 等大二级版本更新弹窗容器（红区：严格约束高度 420.dp，注入物理回弹动画）
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                                    .height(420.dp)
                                    .zIndex(1f) // 🌟 红区视差保护
                                    .graphicsLayer { translationY = animatedOffsetY }
                            ) {
                                // 1. 常驻底层大卡片（极客发光灯牌 + 历代版本时间线）
                                AuraMainDashboardCard(
                                    onSelectVersion = { version -> selectedAuraVersion = version },
                                    modifier = Modifier.fillMaxSize()
                                )

                                // 2. 1:1 等大重合的二级版本更新弹窗 (无缝覆盖层，入场与退场对称 120Hz 极简微动效)
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = selectedAuraVersion != null,
                                    enter = fadeIn(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)) +
                                            scaleIn(initialScale = 0.95f, animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)),
                                    exit = fadeOut(animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)) + // 💡 调整此处更改弹窗退出淡出耗时（默认 200ms）
                                           scaleOut(targetScale = 0.95f, animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)), // 💡 调整此处更改弹窗退出缩放比例与耗时（默认 0.95f，200ms）
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    displayedAuraVersion?.let { version ->
                                        AuraReleaseNotesModal(
                                            versionInfo = version,
                                            onClose = { selectedAuraVersion = null },
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }

                            // 底部留白（蓝区）：动态精确切除多余距离，确保触底后卡片稳如泰山
                            Spacer(modifier = Modifier.height(bottomSpacerHeight))
                        }

                        // 2. 顶层：Telegram 液态水滴头像吸入摄像头动效层 (直达屏幕物理最顶部，由头像自身精准上报真实视觉中心)
                        TelegramAvatarHeader(
                            scrollState = alarmScrollState,
                            onAvatarPositioned = { center, radius ->
                                avatarPositionState = center to radius
                            }
                        )
                    }
                }

                // 4. 图片自由排序弹窗
                if (showSortDialog) {
                    ImageSortDialog(
                        currentOrder = itemOrder,
                        uris = selectedImageUris,
                        displayCount = displayCount,
                        onDismiss = { showSortDialog = false },
                        onSave = { newOrder ->
                            itemOrder.clear()
                            itemOrder.addAll(newOrder)
                            saveUrisToDisk() // 自动持久化保存到 DataStore
                        }
                    )
                }

                // 5. 大图全屏预览页面 (带有 3D 翻页和丝滑双指缩放)
                if (previewUri != null) {
                    val safeInitialPage = remember(previewUri, displayCount) {
                        val rawIndex = selectedImageUris.indexOf(previewUri)
                        val rawPage = itemOrder.indexOf(rawIndex).coerceAtLeast(0)
                        rawPage.coerceIn(0, (displayCount - 1).coerceAtLeast(0))
                    }
                    val pagerState = rememberPagerState(initialPage = safeInitialPage, pageCount = { displayCount })
                    var isCurrentPageZoomed by remember { mutableStateOf(false) }

                    FullScreenDialog(
                        onDismiss = { previewUri = null },
                        isZoomed = isCurrentPageZoomed
                    ) { pagerModifier, bgAlpha, onTriggerExit ->
                        val currentBgIndex =
                            itemOrder.getOrNull(pagerState.currentPage) ?: pagerState.currentPage
                        val currentBgUri = selectedImageUris.getOrNull(currentBgIndex)

                        Box(modifier = Modifier.fillMaxSize()) {
                            // 🌟 纯黑底色 + 高斯模糊流光背景（铺满全屏，不缩放，随 bgAlpha 从 0 平滑淡入，第0帧绝对透明零闪黑）
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = bgAlpha }
                                    .background(Color(0xFF0F1115))
                            ) {
                                if (currentBgUri != null) {
                                    val bgImageRequest = remember(currentBgUri) {
                                        ImageRequest.Builder(context)
                                            .data(currentBgUri)
                                            .size(coil.size.Size(100, 100))
                                            .bitmapConfig(android.graphics.Bitmap.Config.RGB_565)
                                            .allowHardware(true)
                                            .crossfade(true)
                                            .build()
                                    }
                                    AsyncImage(
                                        model = bgImageRequest,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .blur(45.dp), // 高斯模糊营造氛围光晕
                                        contentScale = ContentScale.Crop
                                    )
                                    // 叠加一层渐变暗角遮罩，让前景图片更突出
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color.Black.copy(alpha = 0.65f),
                                                        Color.Black.copy(alpha = 0.45f),
                                                        Color.Black.copy(alpha = 0.75f)
                                                    )
                                                )
                                            )
                                    )
                                }
                            }

                            // 支持 3D 翻页过渡与丝滑缩放的主画廊
                            // 核心 Pager (主体图片滑动区：绑定专属呼吸放大与下拉缩小动效)
                            HorizontalPager(
                                state = pagerState,
                                modifier = pagerModifier,
                                userScrollEnabled = !isCurrentPageZoomed,
                                beyondViewportPageCount = 1
                            ) { page ->
                                val realIndex = itemOrder.getOrNull(page) ?: page
                                val currentUri = selectedImageUris.getOrNull(realIndex)

                                if (currentUri != null) {
                                    var scale by rememberSaveable(page) { mutableFloatStateOf(1f) }
                                    var offsetX by rememberSaveable(page) { mutableFloatStateOf(0f) }
                                    var offsetY by rememberSaveable(page) { mutableFloatStateOf(0f) }

                                    val isZoomed = scale > 1.05f
                                    LaunchedEffect(isZoomed, pagerState.currentPage) {
                                        if (pagerState.currentPage == page) {
                                            isCurrentPageZoomed = isZoomed
                                        }
                                    }

                                    // 当切走页面时，自动将上一页的缩放复位
                                    LaunchedEffect(pagerState.currentPage) {
                                        if (pagerState.currentPage != page) {
                                            scale = 1f; offsetX = 0f; offsetY = 0f
                                        }
                                    }

                                    // 丝滑弹簧动画驱动缩放与位移
                                    val animatedScale by androidx.compose.animation.core.animateFloatAsState(
                                        targetValue = scale,
                                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        label = "zoomScale"
                                    )
                                    val animatedOffsetX by androidx.compose.animation.core.animateFloatAsState(
                                        targetValue = offsetX,
                                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        label = "offsetX"
                                    )
                                    val animatedOffsetY by androidx.compose.animation.core.animateFloatAsState(
                                        targetValue = offsetY,
                                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        label = "offsetY"
                                    )

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                val pageOffset = kotlin.math.abs((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f)
                                                scaleX = 1f - (pageOffset * 0.12f)
                                                scaleY = 1f - (pageOffset * 0.12f)
                                                alpha = 1f - (pageOffset * 0.4f)
                                            }
                                            .pointerInput(page) {
                                                // 专属双击放大缩小手势
                                                detectTapGestures(
                                                    onDoubleTap = { offset ->
                                                        if (scale > 1f) {
                                                            // 已经是放大状态，双击恢复原图
                                                            scale = 1f
                                                            offsetX = 0f
                                                            offsetY = 0f
                                                        } else {
                                                            // 原图状态，双击放大 2.5 倍
                                                            scale = 2.5f

                                                            // 计算放大后，点击的位置应该如何平移，才能让点击的点在屏幕中心
                                                            val maxOffsetX = (size.width * (scale - 1f) / 2f) / scale
                                                            val maxOffsetY = (size.height * (scale - 1f) / 2f) / scale

                                                            val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                                                            val targetOffsetX = (center.x - offset.x) * (scale - 1f) / scale
                                                            val targetOffsetY = (center.y - offset.y) * (scale - 1f) / scale

                                                            offsetX = targetOffsetX.coerceIn(-maxOffsetX, maxOffsetX)
                                                            offsetY = targetOffsetY.coerceIn(-maxOffsetY, maxOffsetY)
                                                        }
                                                    }
                                                )
                                            }

                                            .pointerInput(page) {
                                                // 经典双指拖动与放大缩小算法
                                                awaitEachGesture {
                                                    awaitFirstDown(requireUnconsumed = false)
                                                    do {
                                                        val event = awaitPointerEvent()
                                                        val zoom = event.calculateZoom()
                                                        val pan = event.calculatePan()
                                                        val isMultiTouch = event.changes.size > 1
                                                        val deltaZoom = 1f + (zoom - 1f) * 0.85f
                                                        val newScale = (scale * deltaZoom).coerceIn(1f, 5f)

                                                        if (newScale > 1.02f || isMultiTouch) {
                                                            if (newScale > 1.02f) {

                                                                val maxOffsetX = (size.width * (newScale - 1f) / 2f) / newScale
                                                                val maxOffsetY = (size.height * (newScale - 1f) / 2f) / newScale
                                                                val nextOffsetX = offsetX + (pan.x / newScale)
                                                                if (nextOffsetX in -maxOffsetX..maxOffsetX) {
                                                                    event.changes.forEach { if (it.positionChanged()) it.consume() }
                                                                }

                                                                offsetX = nextOffsetX.coerceIn(-maxOffsetX, maxOffsetX)
                                                                offsetY = (offsetY + (pan.y / newScale)).coerceIn(-maxOffsetY, maxOffsetY)

                                                                scale = newScale
                                                            } else {
                                                                scale = 1f; offsetX = 0f; offsetY = 0f
                                                            }
                                                        }
                                                    } while (event.changes.any { it.pressed })

                                                    if (scale < 1.08f) {
                                                        scale = 1f; offsetX = 0f; offsetY = 0f
                                                    }
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val displayMetrics = context.resources.displayMetrics
                                        val painter = rememberAsyncImagePainter(
                                            model = ImageRequest.Builder(context)
                                                .data(currentUri)
                                                .size(coil.size.Size(displayMetrics.widthPixels, displayMetrics.heightPixels))
                                                .bitmapConfig(android.graphics.Bitmap.Config.RGB_565)
                                                .allowHardware(true)
                                                .crossfade(true)
                                                .build()
                                        )
                                        val intrinsicSize = painter.intrinsicSize
                                        val imageRatio = if (intrinsicSize != androidx.compose.ui.geometry.Size.Unspecified && intrinsicSize.height > 0f && intrinsicSize.width > 0f) {
                                            intrinsicSize.width / intrinsicSize.height
                                        } else {
                                            val successDrawable = (painter.state as? coil.compose.AsyncImagePainter.State.Success)?.result?.drawable
                                            if (successDrawable != null && successDrawable.intrinsicHeight > 0 && successDrawable.intrinsicWidth > 0) {
                                                successDrawable.intrinsicWidth.toFloat() / successDrawable.intrinsicHeight.toFloat()
                                            } else {
                                                null
                                            }
                                        }

                                        Image(
                                            painter = painter,
                                            contentDescription = "预览图片",
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = if (scale <= 1.05f) 12.dp else 0.dp)
                                                .wrapContentSize(Alignment.Center)
                                                .then(
                                                    if (imageRatio != null) Modifier.aspectRatio(imageRatio) else Modifier.fillMaxWidth()
                                                )
                                                .graphicsLayer(
                                                    scaleX = animatedScale,
                                                    scaleY = animatedScale,
                                                    translationX = animatedOffsetX,
                                                    translationY = animatedOffsetY
                                                )
                                                .clip(RoundedCornerShape(if (scale <= 1.05f) 16.dp else 0.dp)),
                                            contentScale = ContentScale.Fit
                                        )
                                    }
                                } else {
                                    // 升级版轻量空画框提示 (纯净玻璃框)
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = Color.White.copy(alpha = 0.06f),
                                            border = androidx.compose.foundation.BorderStroke(
                                                0.5.dp,
                                                Color.White.copy(alpha = 0.12f)
                                            )
                                        ) {
                                            Text(
                                                text = "这个画框还是空的哦 ~",
                                                color = Color.White.copy(alpha = 0.65f),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium,
                                                modifier = Modifier.padding(
                                                    horizontal = 24.dp,
                                                    vertical = 14.dp
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            // 顶部悬浮胶囊栏
                            // 悬浮顶部操作栏 (页码展示和关闭按钮)
                            Row(
                                modifier = Modifier
                                    .graphicsLayer { alpha = bgAlpha }
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(horizontal = 20.dp, vertical = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // 左侧：页码胶囊（如 2 / 7）
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color.Black.copy(alpha = 0.45f),
                                    border = androidx.compose.foundation.BorderStroke(
                                        0.5.dp,
                                        Color.White.copy(alpha = 0.2f)
                                    )
                                ) {
                                    Text(
                                        text = "${pagerState.currentPage + 1} / $displayCount",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }

                                // 右侧：独立圆形关闭按钮
                                Surface(
                                    onClick = onTriggerExit,
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.45f),
                                    border = androidx.compose.foundation.BorderStroke(
                                        0.5.dp,
                                        Color.White.copy(alpha = 0.2f)
                                    ),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            "✕",
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // 🌟 核心升级 4：底部灵动圆点指示器 (动态避让系统三键导航栏)
                            Row(
                                modifier = Modifier
                                    .graphicsLayer { alpha = bgAlpha }
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(bottom = 24.dp)
                                    .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(displayCount) { index ->
                                    val isSelected = pagerState.currentPage == index
                                    val dotWidth by animateDpAsState(
                                        targetValue = if (isSelected) 18.dp else 6.dp,
                                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        label = "dotWidth"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .height(6.dp)
                                            .width(dotWidth)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) Color.White else Color.White.copy(alpha = 0.35f)
                                            )
                                    )
                                }
                            }
                        }
                    }
                }

                // 6. 系统设置大面板 (已切流至 V2 ChatGPT 风格分组大卡片)
                androidx.compose.animation.AnimatedVisibility(
                    visible = isSettingsOpen,
                    modifier = androidx.compose.ui.Modifier.zIndex(10f), // 🌟 核心修复：提升 Z 轴层级
                    enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(250)),
                    exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(200))
                ) {
                    AuraSettingsScreen(
                        currentCount = displayCount,
                        onCountChange = { newCount ->
                            // 1. 内存状态实时更新：确保滚轮滑动、大字号与图框矩阵点亮绝对丝滑跟手
                            val safeCount = newCount.coerceIn(1, MAX_FRAME_COUNT)
                            displayCount = safeCount
                            // 2. DataStore 磁盘写入 300ms 防抖：杜绝快速滑动滚轮时并发触发写盘事务导致的 I/O 阻塞
                            savePhotoCountJob?.cancel()
                            savePhotoCountJob = scope.launch {
                                delay(300L)
                                context.dataStore.edit {
                                    it[PHOTO_COUNT_KEY] = safeCount.toString()
                                }
                            }
                        },
                        themeMode = currentThemeMode,
                        onThemeChange = { newMode ->
                            saveThemeJob?.cancel()
                            saveThemeJob = scope.launch {
                                context.dataStore.edit { prefs ->
                                    prefs[KEY_APP_THEME_MODE] = newMode.value
                                }
                            }
                        },
                        isBiometricLockEnabled = isBiometricLockEnabled,
                        lockTimeoutMinutes = timeoutMinutes,
                        onToggleBiometricLock = { targetState ->
                            val biometricManager = BiometricManager.from(context)
                            val canAuth = biometricManager.canAuthenticate(
                                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
                            )
                            if (canAuth != BiometricManager.BIOMETRIC_SUCCESS &&
                                canAuth != BiometricManager.BIOMETRIC_STATUS_UNKNOWN
                            ) {
                                Toast.makeText(
                                    context,
                                    "设备未设置指纹/面容或密码，请先在系统设置中录入",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                val act = context as? FragmentActivity
                                if (act != null) {
                                    showBiometricPrompt(
                                        activity = act,
                                        title = if (targetState) "开启应用锁" else "关闭应用锁",
                                        subtitle = "需要身份验证",
                                        onSuccess = {
                                            if (targetState) {
                                                AuraTotpManager.setTotpLockEnabled(context, false)
                                                isTotpLockEnabled = false
                                            }
                                            scope.launch {
                                                context.dataStore.edit { prefs ->
                                                    prefs[BIOMETRIC_LOCK_KEY] = targetState
                                                }
                                            }
                                            Toast.makeText(
                                                context,
                                                if (targetState) "应用锁已开启" else "应用锁已关闭",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        onError = { errorCode, errString ->
                                            if (errorCode == BiometricPrompt.ERROR_LOCKOUT || errorCode == BiometricPrompt.ERROR_LOCKOUT_PERMANENT) {
                                                Toast.makeText(context, errString.ifBlank { "尝试次数过多，请稍后再试" }, Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    )
                                }
                            }
                        },
                        onTimeoutChange = { minutes ->
                            scope.launch {
                                context.dataStore.edit { prefs ->
                                    prefs[BIOMETRIC_LOCK_TIMEOUT_KEY] = minutes
                                }
                            }
                        },
                        listState = settingsLazyListState,
                        onSubScreenChange = { isOpen -> isSettingsSubScreenOpen = isOpen },
                        onBack = {
                            isSettingsSubScreenOpen = false
                            isSettingsOpen = false
                        }
                    )
                }
                }

                // 🌟 设置面板收起时：若仍有未落盘的防抖写入任务，立即兜底刷盘，确保零数据丢失
                LaunchedEffect(isSettingsOpen) {
                    if (!isSettingsOpen && savePhotoCountJob?.isActive == true) {
                        savePhotoCountJob?.cancel()
                        context.dataStore.edit {
                            it[PHOTO_COUNT_KEY] = displayCount.toString()
                        }
                    }
                }
            }
        }

        // 🌟 冷启动四色 Aura 叶片风车开屏遮罩层（120Hz GPU 零分配绘制，退场完毕后自动卸载）
        if (showSplashOverlay && !isAnyLockActive) {
            AuraFourLeafSplashOverlay(
                isDarkTheme = isDarkTheme,
                onRevealProgressChange = { splashRevealProgress = it },
                onFinished = {
                    splashRevealProgress = 1f
                    showSplashOverlay = false
                }
            )
        }

        // 🌟 私密空间锁拦截层 (在生物识别锁或身份验证器锁开启且处于锁定状态时展示)
        if (isBiometricLockEnabled && (effectiveOverlayAlpha > 0f || (isColdStartLock && isLocked))) {
            BiometricLockOverlay(
                alpha = effectiveOverlayAlpha,
                isLocked = isLocked,
                onTriggerUnlock = {
                    if (activity != null && !isBiometricPromptActive) {
                        showBiometricPrompt(
                            activity = activity,
                            onSuccess = {
                                isLocked = false
                                isColdStartLock = false
                                needsPromptOnResume = false
                            },
                            onError = { errorCode, errString ->
                                if (errorCode == BiometricPrompt.ERROR_USER_CANCELED || errorCode == BiometricPrompt.ERROR_CANCELED) {
                                    needsPromptOnResume = true
                                } else if (errorCode == BiometricPrompt.ERROR_LOCKOUT || errorCode == BiometricPrompt.ERROR_LOCKOUT_PERMANENT) {
                                    Toast.makeText(context, errString.ifBlank { "尝试次数过多，请稍后再试" }, Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
                }
            )
        } else if (isTotpLockEnabled && (effectiveOverlayAlpha > 0f || (isColdStartLock && isLocked))) {
            TotpLockOverlay(
                alpha = effectiveOverlayAlpha,
                isLocked = isLocked,
                onUnlocked = {
                    isLocked = false
                    isColdStartLock = false
                    needsPromptOnResume = false
                }
            )
        }

        // 拦截系统返回键：仅在功能开启且锁定状态下按返回键直接退出应用，防止绕过锁屏
        BackHandler(enabled = (isBiometricLockEnabled || isTotpLockEnabled) && isLocked) {
            activity?.finish()
        }
    }
}

// =========================================================================================
// 💊 [底部灵动悬浮胶囊导航栏：ExpandableFab (Liquid Glass Design)]
// 【灵魂三问】：
// 1. 这是什么？
//    - 这是 Aura 21.0 的标志性底部灵动胶囊导航系统（分段式静态图标 + 底部物理弹簧果冻滑块）。
// 2. 它能干什么？
//    - 承载主页（首页）、探索空间（Tab 2 实验性功能）、时间线（版本看板）、设置（偏好中心）四个分段 Tab；
//    - 采用 iOS 旗舰级“液态玻璃（Liquid Glass）”设计：微白通透底板（40% Alpha）+ 渐变高光边框 + 弥散悬浮阴影；
//    - 内部拥有物理弹性指示器（indicatorOffset），在 Tab 切换时伴随阻尼回弹优雅滑移；
//    - 设置齿轮集成弹簧阻尼旋转物理反馈（settingsGearRotation）。
// 3. 怎么调整参数？
//    - 尺寸比例：调整 containerHeight（默认 68.dp）、indicatorHeight（默认 56.dp）、itemWidth（默认 76.dp）。
//    - 胶囊圆角：调整 containerShape = RoundedCornerShape(28.dp) 与 indicatorShape = RoundedCornerShape(20.dp)。
//    - 滑块回弹手感：调整 indicatorOffset 动画规范中的 spring(dampingRatio = 0.6f, stiffness = 400f)。
//    - 玻璃通透感：修改 Surface 的 color = Color.White.copy(alpha = 0.40f) 与边框高光 Gradient。
// =========================================================================================

/**
 * 🌟 底部导航栏纯点击交互槽位 (Jelly Nav Tab Item)
 * - 无水波纹点击与居中对齐，保持图标原始尺寸；
 * - 内置 120Hz 零分配微对比度光晕保护，防止高透液态玻璃透出强反差背景时吞没图标；
 * - 触觉震动反馈统一收敛至 ExpandableFab 路由切换分发逻辑中（仅在 targetTab != selectedIndex 且开关开启时触发）。
 */
@Composable
private fun JellyNavTabItem(
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val contrastHaloBrush = remember(isDarkTheme) {
        val haloColor = if (isDarkTheme) {
            Color(0xFF0F172A).copy(alpha = 0.14f)
        } else {
            Color.White.copy(alpha = 0.10f)
        }
        Brush.radialGradient(
            colors = listOf(haloColor, Color.Transparent)
        )
    }
    Box(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(brush = contrastHaloBrush)
        )
        content()
    }
}

private fun navTabIconRes(index: Int): Int = when (index) {
    0 -> R.drawable.ic_nav_house
    1 -> R.drawable.ic_nav_trees
    2 -> R.drawable.ic_nav_user_round_pen
    else -> R.drawable.ic_nav_settings
}

private fun navTabContentDescription(index: Int): String = when (index) {
    0 -> "Home"
    1 -> "Explore"
    2 -> "Paper Plane"
    else -> "Settings"
}

@Composable
fun ExpandableFab(
    selectedIndex: Int,
    liquidBackdropState: LiquidBackdropState,
    isNavHapticEnabled: Boolean = false,
    onHomeClick: () -> Unit,
    onTab2Click: () -> Unit,
    onAlarmClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    // 🌟 1. 外层轨道与双态滑块尺寸参数（等比例 ~1.12x 放大，保持光学比例不失真）
    val rootHeight = 76.dp
    val trackWidth = 296.dp
    val containerHeight = 62.dp
    val horizontalPadding = 7.dp
    val itemWidth = (trackWidth - horizontalPadding * 2) / 4f // 70.5.dp

    val restingWidth = 74.dp
    val restingHeight = 52.dp
    val movingWidth = 94.dp
    val movingHeight = 74.dp

    val rootHeightPx = with(density) { rootHeight.toPx() }
    val trackWidthPx = with(density) { trackWidth.toPx() }
    val containerHeightPx = with(density) { containerHeight.toPx() }
    val horizontalPaddingPx = with(density) { horizontalPadding.toPx() }
    val itemWidthPx = with(density) { itemWidth.toPx() }
    val trackTopPx = (rootHeightPx - containerHeightPx) * 0.5f

    val restingWidthPx = with(density) { restingWidth.toPx() }
    val restingHeightPx = with(density) { restingHeight.toPx() }
    val restingTopPx = (rootHeightPx - restingHeightPx) * 0.5f

    val movingWidthPx = with(density) { movingWidth.toPx() }
    val movingHeightPx = with(density) { movingHeight.toPx() }
    val movingTopPx = (rootHeightPx - movingHeightPx) * 0.5f

    val containerCornerRadiusPx = with(density) { 31.dp.toPx() }
    val trackBlurRadiusPx = with(density) { 5.2.dp.toPx() }
    val trackRefractionHeightPx = with(density) { 13.5.dp.toPx() }
    val trackRefractionAmountPx = with(density) { 20.dp.toPx() }
    val trackDispersionPx = with(density) { 1.6.dp.toPx() }

    val restingBlurRadiusPx = with(density) { 8.2.dp.toPx() }
    val movingCornerRadiusPx = with(density) { 37.dp.toPx() }
    val movingRefractionHeightPx = with(density) { 13.5.dp.toPx() }
    val movingRefractionAmountPx = with(density) { 20.5.dp.toPx() }
    val movingDispersionPx = with(density) { 1.2.dp.toPx() }
    val referenceSpeedPx = with(density) { 1200.dp.toPx() }

    val isDarkTheme = LocalIsDarkTheme.current
    val inactiveColor = if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFF0F172A)
    val activeColor = if (isDarkTheme) Color(0xFF0A84FF) else Color(0xFF007AFF)

    val containerShape = RoundedCornerShape(31.dp)
    val restingShape = RoundedCornerShape(26.dp)
    val movingShape = RoundedCornerShape(37.dp)

    // 🌟 2. 预缓存三组 RenderEffect 与纯净图标录制图层（过渡动画期间 0 帧内对象分配）
    val trackRenderEffect = rememberLiquidTrackRenderEffect(
        widthPx = trackWidthPx,
        heightPx = containerHeightPx,
        cornerRadiusPx = containerCornerRadiusPx,
        blurRadiusPx = trackBlurRadiusPx,
        refractionHeightPx = trackRefractionHeightPx,
        refractionAmountPx = trackRefractionAmountPx,
        dispersionPx = trackDispersionPx,
        isDarkTheme = isDarkTheme
    )
    val restingFrostedRenderEffect = rememberRestingFrostedRenderEffect(
        blurRadiusPx = restingBlurRadiusPx
    )
    val movingLensEffect = rememberLiquidLensRenderEffect(
        widthPx = movingWidthPx,
        heightPx = movingHeightPx,
        cornerRadiusPx = movingCornerRadiusPx,
        refractionHeightPx = movingRefractionHeightPx,
        refractionAmountPx = movingRefractionAmountPx,
        magnification = 0.90f,
        dispersionPx = movingDispersionPx,
        isDarkTheme = isDarkTheme
    )
    val iconsLayer = rememberGraphicsLayer()

    // 🌟 3. 双态物理动画状态（全部原语/Animatable 维护，仅在 Layout/Draw 阶段读取，120Hz 零重组）
    fun slotCenterX(index: Int): Float =
        horizontalPaddingPx + (index.coerceIn(0, 3) + 0.5f) * itemWidthPx

    val minCenterX = slotCenterX(0)
    val maxCenterX = slotCenterX(3)

    val sliderCenterX = remember { Animatable(slotCenterX(selectedIndex)) }
    val tapPulseAnim = remember { Animatable(0f) }
    val dragProgressAnim = remember { Animatable(0f) }

    var isDragging by remember { mutableStateOf(false) }
    var dragVelocityPx by remember { mutableFloatStateOf(0f) }
    var lastDragTimeNanos by remember { mutableLongStateOf(0L) }
    var dragAnchorOffsetPx by remember { mutableFloatStateOf(0f) }
    var lastDragTab by remember { mutableIntStateOf(selectedIndex.coerceIn(0, 3)) }
    var skipNextTapPulse by remember { mutableStateOf(false) }
    var hasInitializedSelection by remember { mutableStateOf(false) }
    var dragSettleJob by remember { mutableStateOf<Job?>(null) }

    val latestSelectedIndex by rememberUpdatedState(selectedIndex)
    val latestIsNavHapticEnabled by rememberUpdatedState(isNavHapticEnabled)
    val latestOnHomeClick by rememberUpdatedState(onHomeClick)
    val latestOnTab2Click by rememberUpdatedState(onTab2Click)
    val latestOnAlarmClick by rememberUpdatedState(onAlarmClick)
    val latestOnSettingsClick by rememberUpdatedState(onSettingsClick)

    LaunchedEffect(selectedIndex, itemWidthPx) {
        val targetX = slotCenterX(selectedIndex)
        if (!hasInitializedSelection) {
            hasInitializedSelection = true
            sliderCenterX.snapTo(targetX)
            return@LaunchedEffect
        }
        if (!isDragging) {
            val shouldPulse = !skipNextTapPulse
            skipNextTapPulse = false
            if (shouldPulse) {
                dragSettleJob?.cancel()
                dragSettleJob = null
                launch {
                    sliderCenterX.animateTo(
                        targetValue = targetX,
                        animationSpec = spring(
                            dampingRatio = 0.72f,
                            stiffness = 350f
                        )
                    )
                }
                launch {
                    tapPulseAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
                    )
                    // 跨 Tab 飞行全程保持通透水滴态，接近落点后再优雅回落融入，彻底消除途中磨砂闪白
                    snapshotFlow { kotlin.math.abs(sliderCenterX.value - targetX) }
                        .first { it < itemWidthPx * 0.42f }
                    tapPulseAnim.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = 0.78f,
                            stiffness = 240f
                        )
                    )
                }
            }
        }
    }

    LaunchedEffect(isDragging) {
        if (isDragging) {
            while (isDragging) {
                withFrameNanos { nowNanos ->
                    if (lastDragTimeNanos > 0L && nowNanos - lastDragTimeNanos > 32_000_000L) {
                        dragVelocityPx *= 0.78f
                        if (kotlin.math.abs(dragVelocityPx) < 12f) {
                            dragVelocityPx = 0f
                        }
                    }
                }
            }
        } else {
            dragVelocityPx = 0f
        }
    }

    // 🌟 300ms 防抖判定与有效切换触觉反馈（仅在实际切换 Tab 时触发震动）
    var lastClickTime by remember { mutableLongStateOf(0L) }
    val handleTabClick: (targetTab: Int, action: () -> Unit) -> Unit = { targetTab, action ->
        val currentTime = SystemClock.elapsedRealtime()
        if (currentTime - lastClickTime >= 300L) {
            lastClickTime = currentTime
            if (targetTab != selectedIndex && isNavHapticEnabled) {
                AuraHaptics.perform(view)
            }
            action()
        }
    }

    // 🌟 缓存 iOS 26 45° 对角双峰镜面描边与静止内凹胶囊笔刷
    val containerBorder = remember(isDarkTheme) {
        BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                0.00f to if (isDarkTheme) Color.White.copy(alpha = 0.52f) else Color.White.copy(alpha = 0.98f),
                0.32f to if (isDarkTheme) Color.White.copy(alpha = 0.14f) else Color(0xFFCBD5E1).copy(alpha = 0.34f),
                0.68f to if (isDarkTheme) Color.White.copy(alpha = 0.10f) else Color(0xFF94A3B8).copy(alpha = 0.22f),
                1.00f to if (isDarkTheme) Color.White.copy(alpha = 0.36f) else Color.White.copy(alpha = 0.78f)
            )
        )
    }
    val restingBorderBrush = remember(isDarkTheme) {
        Brush.linearGradient(
            0.00f to if (isDarkTheme) Color.White.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.55f),
            0.50f to Color.Transparent,
            1.00f to if (isDarkTheme) Color.White.copy(alpha = 0.12f) else Color(0xFF0F172A).copy(alpha = 0.06f)
        )
    }
    val restingTintColor = if (isDarkTheme) {
        Color.White.copy(alpha = 0.135f)
    } else {
        Color(0xFF0F172A).copy(alpha = 0.068f)
    }

    // 🌟 根容器高度 68.dp，绝不设置 clip = true，允许 66.dp 运动水滴溢出 56.dp 外层轨道上下边界
    Box(
        modifier = Modifier
            .size(width = trackWidth, height = rootHeight)
            .onGloballyPositioned { coordinates ->
                val pos = coordinates.positionInRoot()
                liquidBackdropState.barOffsetX = pos.x
                liquidBackdropState.barOffsetY = pos.y
            }
            .pointerInput(itemWidthPx) {
                detectHorizontalDragGestures(
                    onDragStart = { startOffset ->
                        dragSettleJob?.cancel()
                        dragSettleJob = null
                        isDragging = true
                        lastDragTimeNanos = System.nanoTime()
                        dragVelocityPx = 0f

                        val currentCenter = sliderCenterX.value
                        val touchedInsideSlider =
                            kotlin.math.abs(startOffset.x - currentCenter) <= restingWidthPx * 0.55f
                        dragAnchorOffsetPx = if (touchedInsideSlider) {
                            startOffset.x - currentCenter
                        } else {
                            0f
                        }

                        val initialCenter = (startOffset.x - dragAnchorOffsetPx)
                            .coerceIn(minCenterX, maxCenterX)
                        lastDragTab = ((initialCenter - minCenterX) / itemWidthPx)
                            .roundToInt()
                            .coerceIn(0, 3)

                        scope.launch(start = CoroutineStart.UNDISPATCHED) {
                            sliderCenterX.snapTo(initialCenter)
                        }
                        scope.launch {
                            dragProgressAnim.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing)
                            )
                        }
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val nowNanos = System.nanoTime()
                        val dtSec = if (lastDragTimeNanos > 0L) {
                            ((nowNanos - lastDragTimeNanos) / 1_000_000_000f).coerceIn(0.002f, 0.05f)
                        } else {
                            0.0083f
                        }
                        lastDragTimeNanos = nowNanos

                        val prevCenter = sliderCenterX.value
                        val nextCenter = (change.position.x - dragAnchorOffsetPx)
                            .coerceIn(minCenterX, maxCenterX)
                        val instantVel = (nextCenter - prevCenter) / dtSec
                        dragVelocityPx = dragVelocityPx * 0.55f + instantVel * 0.45f

                        val hoveredTab = ((nextCenter - minCenterX) / itemWidthPx)
                            .roundToInt()
                            .coerceIn(0, 3)
                        if (hoveredTab != lastDragTab) {
                            lastDragTab = hoveredTab
                            if (latestIsNavHapticEnabled) {
                                AuraHaptics.perform(view)
                            }
                        }

                        scope.launch(start = CoroutineStart.UNDISPATCHED) {
                            sliderCenterX.snapTo(nextCenter)
                        }
                    },
                    onDragEnd = {
                        val releaseVelocity = dragVelocityPx
                        val targetTab = ((sliderCenterX.value - minCenterX) / itemWidthPx)
                            .roundToInt()
                            .coerceIn(0, 3)
                        val targetX = slotCenterX(targetTab)
                        isDragging = false
                        dragVelocityPx = 0f

                        if (targetTab != latestSelectedIndex) {
                            lastClickTime = SystemClock.elapsedRealtime()
                            skipNextTapPulse = true
                            if (latestIsNavHapticEnabled && targetTab != lastDragTab) {
                                AuraHaptics.perform(view)
                            }
                            when (targetTab) {
                                0 -> latestOnHomeClick()
                                1 -> latestOnTab2Click()
                                2 -> latestOnAlarmClick()
                                3 -> latestOnSettingsClick()
                            }
                        }
                        dragSettleJob?.cancel()
                        dragSettleJob = scope.launch {
                            launch {
                                sliderCenterX.animateTo(
                                    targetValue = targetX,
                                    animationSpec = spring(
                                        dampingRatio = 0.72f,
                                        stiffness = 350f
                                    ),
                                    initialVelocity = releaseVelocity
                                )
                            }
                            launch {
                                snapshotFlow { kotlin.math.abs(sliderCenterX.value - targetX) }
                                    .first { it < itemWidthPx * 0.42f }
                                dragProgressAnim.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.78f,
                                        stiffness = 240f
                                    )
                                )
                            }
                        }
                    },
                    onDragCancel = {
                        val targetTab = latestSelectedIndex.coerceIn(0, 3)
                        val targetX = slotCenterX(targetTab)
                        isDragging = false
                        dragVelocityPx = 0f
                        dragSettleJob?.cancel()
                        dragSettleJob = scope.launch {
                            launch {
                                sliderCenterX.animateTo(
                                    targetValue = targetX,
                                    animationSpec = spring(
                                        dampingRatio = 0.72f,
                                        stiffness = 350f
                                    )
                                )
                            }
                            launch {
                                dragProgressAnim.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = 0.78f,
                                        stiffness = 240f
                                    )
                                )
                            }
                        }
                    }
                )
            }
    ) {
        // 0. 外层轨道轻盈弥散阴影
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(width = trackWidth, height = containerHeight)
                .shadow(
                    elevation = 16.dp,
                    shape = containerShape,
                    spotColor = if (isDarkTheme) Color.Black.copy(alpha = 0.34f) else Color(0xFF0F172A).copy(alpha = 0.12f),
                    ambientColor = if (isDarkTheme) Color.Black.copy(alpha = 0.18f) else Color(0xFF0F172A).copy(alpha = 0.06f)
                )
        )

        // 1. 外层 56.dp 实时折射高透液态玻璃轨道（仅在轨道内部裁剪）
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(width = trackWidth, height = containerHeight)
                .graphicsLayer {
                    shape = containerShape
                    clip = true
                    if (trackRenderEffect != null) {
                        renderEffect = trackRenderEffect
                    }
                }
                .drawBehind {
                    val backdrop = liquidBackdropState.graphicsLayer
                    val relX = liquidBackdropState.barOffsetX - liquidBackdropState.rootOffsetX
                    val relY = liquidBackdropState.barOffsetY - liquidBackdropState.rootOffsetY + trackTopPx
                    if (backdrop.size.width > 0 && backdrop.size.height > 0) {
                        translate(left = -relX, top = -relY) {
                            drawLayer(backdrop)
                        }
                    } else {
                        drawRect(if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC))
                    }
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                        val fallbackColor = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            if (isDarkTheme) Color(0xFF0A0F1A).copy(alpha = 0.36f) else Color.White.copy(alpha = 0.28f)
                        } else {
                            if (isDarkTheme) Color(0xFF0A0F1A).copy(alpha = 0.62f) else Color.White.copy(alpha = 0.66f)
                        }
                        drawRect(fallbackColor)
                    }
                }
        )

        // 2A. 静止内凹柔光玻璃胶囊（透明度 1f - motionProgress，位于图标层之下，绝不糊化图标）
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (sliderCenterX.value - restingWidthPx * 0.5f).roundToInt(),
                        y = restingTopPx.roundToInt()
                    )
                }
                .size(width = restingWidth, height = restingHeight)
                .graphicsLayer {
                    val activeVel = if (isDragging) dragVelocityPx else sliderCenterX.velocity
                    val velRatio = (kotlin.math.abs(activeVel) / referenceSpeedPx).coerceIn(0f, 1f)
                    val m = maxOf(tapPulseAnim.value, dragProgressAnim.value, velRatio).coerceIn(0f, 1f)
                    val jellyStretchX = 1f + 0.14f * velRatio

                    alpha = (1f - m).coerceIn(0f, 1f)
                    scaleX = (1f + (movingWidthPx / restingWidthPx - 1f) * m) * jellyStretchX
                    scaleY = 1f + (movingHeightPx / restingHeightPx - 1f) * m
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin.Center
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        shape = restingShape
                        clip = true
                        if (restingFrostedRenderEffect != null) {
                            renderEffect = restingFrostedRenderEffect
                        }
                    }
                    .drawBehind {
                        val activeVel = if (isDragging) dragVelocityPx else sliderCenterX.velocity
                        val velRatio = (kotlin.math.abs(activeVel) / referenceSpeedPx).coerceIn(0f, 1f)
                        val m = maxOf(tapPulseAnim.value, dragProgressAnim.value, velRatio).coerceIn(0f, 1f)
                        val jellyStretchX = 1f + 0.14f * velRatio
                        val curScaleX = (1f + (movingWidthPx / restingWidthPx - 1f) * m) * jellyStretchX
                        val curScaleY = 1f + (movingHeightPx / restingHeightPx - 1f) * m

                        val leftInRootPx = sliderCenterX.value - restingWidthPx * 0.5f
                        val backdrop = liquidBackdropState.graphicsLayer
                        val relX = liquidBackdropState.barOffsetX - liquidBackdropState.rootOffsetX
                        val relY = liquidBackdropState.barOffsetY - liquidBackdropState.rootOffsetY

                        scale(
                            scaleX = 1f / curScaleX,
                            scaleY = 1f / curScaleY,
                            pivot = Offset(restingWidthPx * 0.5f, restingHeightPx * 0.5f)
                        ) {
                            if (backdrop.size.width > 0 && backdrop.size.height > 0) {
                                translate(left = -(relX + leftInRootPx), top = -(relY + restingTopPx)) {
                                    drawLayer(backdrop)
                                }
                            }
                        }
                    }
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = restingTintColor, shape = restingShape)
                    .border(width = 0.85.dp, brush = restingBorderBrush, shape = restingShape)
            )
        }

        // 3. 顶层 4 个 26.dp 锐利单色 Tab 图标矩阵（同步录制进 iconsLayer 供悬浮水滴无模糊折射放大）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    iconsLayer.record {
                        this@drawWithContent.drawContent()
                    }
                    drawLayer(iconsLayer)
                }
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(width = trackWidth, height = containerHeight)
                    .padding(horizontal = horizontalPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (tabIndex in 0..3) {
                    val isSelected = tabIndex == selectedIndex
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) activeColor else inactiveColor,
                        animationSpec = tween(durationMillis = 150),
                        label = "navTabIconTint"
                    )
                    JellyNavTabItem(
                        isDarkTheme = isDarkTheme,
                        modifier = Modifier.size(width = itemWidth, height = containerHeight),
                        onClick = {
                            handleTabClick(tabIndex) {
                                when (tabIndex) {
                                    0 -> onHomeClick()
                                    1 -> onTab2Click()
                                    2 -> onAlarmClick()
                                    else -> onSettingsClick()
                                }
                            }
                        }
                    ) {
                        Icon(
                            painter = painterResource(id = navTabIconRes(tabIndex)),
                            contentDescription = navTabContentDescription(tabIndex),
                            tint = iconTint,
                            modifier = Modifier.size(29.dp)
                        )
                    }
                }
            }
        }

        // 外层 56.dp 胶囊对角镜面高光玻璃描边
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(width = trackWidth, height = containerHeight)
                .border(border = containerBorder, shape = containerShape)
        )

        // 2B. 运动态纯透明晶莹凸透镜水滴（无二次模糊，直接折射未模糊底层画面 + 锐利图标，溢出轨道边界）
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (sliderCenterX.value - movingWidthPx * 0.5f).roundToInt(),
                        y = movingTopPx.roundToInt()
                    )
                }
                .size(width = movingWidth, height = movingHeight)
                .graphicsLayer {
                    val activeVel = if (isDragging) dragVelocityPx else sliderCenterX.velocity
                    val velRatio = (kotlin.math.abs(activeVel) / referenceSpeedPx).coerceIn(0f, 1f)
                    val m = maxOf(tapPulseAnim.value, dragProgressAnim.value, velRatio).coerceIn(0f, 1f)
                    val jellyStretchX = 1f + 0.14f * velRatio
                    val baseScaleX = restingWidthPx / movingWidthPx
                    val baseScaleY = restingHeightPx / movingHeightPx

                    alpha = (m * 1.8f).coerceIn(0f, 1f)
                    scaleX = (baseScaleX + (1f - baseScaleX) * m) * jellyStretchX
                    scaleY = baseScaleY + (1f - baseScaleY) * m
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin.Center
                }
                .shadow(
                    elevation = 4.dp,
                    shape = movingShape,
                    spotColor = if (isDarkTheme) Color.Black.copy(alpha = 0.26f) else Color(0xFF0F172A).copy(alpha = 0.09f),
                    ambientColor = if (isDarkTheme) Color.Black.copy(alpha = 0.14f) else Color(0xFF0F172A).copy(alpha = 0.04f)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        shape = movingShape
                        clip = true
                        if (movingLensEffect != null) {
                            renderEffect = movingLensEffect
                        }
                    }
                    .drawBehind {
                        val activeVel = if (isDragging) dragVelocityPx else sliderCenterX.velocity
                        val velRatio = (kotlin.math.abs(activeVel) / referenceSpeedPx).coerceIn(0f, 1f)
                        val m = maxOf(tapPulseAnim.value, dragProgressAnim.value, velRatio).coerceIn(0f, 1f)
                        val jellyStretchX = 1f + 0.14f * velRatio
                        val baseScaleX = restingWidthPx / movingWidthPx
                        val baseScaleY = restingHeightPx / movingHeightPx
                        val curScaleX = (baseScaleX + (1f - baseScaleX) * m) * jellyStretchX
                        val curScaleY = baseScaleY + (1f - baseScaleY) * m

                        val leftInRootPx = sliderCenterX.value - movingWidthPx * 0.5f
                        val backdrop = liquidBackdropState.graphicsLayer
                        val relX = liquidBackdropState.barOffsetX - liquidBackdropState.rootOffsetX
                        val relY = liquidBackdropState.barOffsetY - liquidBackdropState.rootOffsetY

                        scale(
                            scaleX = 1f / curScaleX,
                            scaleY = 1f / curScaleY,
                            pivot = Offset(movingWidthPx * 0.5f, movingHeightPx * 0.5f)
                        ) {
                            if (backdrop.size.width > 0 && backdrop.size.height > 0) {
                                translate(left = -(relX + leftInRootPx), top = -(relY + movingTopPx)) {
                                    drawLayer(backdrop)
                                }
                            } else {
                                drawRect(if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC))
                            }
                            if (iconsLayer.size.width > 0 && iconsLayer.size.height > 0) {
                                translate(left = -leftInRootPx, top = -movingTopPx) {
                                    drawLayer(iconsLayer)
                                }
                            }
                        }

                        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                            drawRect(
                                color = if (isDarkTheme) {
                                    Color(0xFF94A3B8).copy(alpha = 0.08f)
                                } else {
                                    Color.White.copy(alpha = 0.10f)
                                }
                            )
                        }
                    }
            )

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                val fallbackMovingBorder = remember(isDarkTheme) {
                    Brush.linearGradient(
                        0.00f to if (isDarkTheme) Color.White.copy(alpha = 0.62f) else Color.White.copy(alpha = 0.92f),
                        0.50f to Color.Transparent,
                        1.00f to if (isDarkTheme) Color.White.copy(alpha = 0.28f) else Color(0xFF0F172A).copy(alpha = 0.12f)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = 1.dp,
                            brush = fallbackMovingBorder,
                            shape = movingShape
                        )
                )
            }
        }
    }
}

// =========================================================================================
// 🪟 [工具类] 大图预览用全屏蒙版（支持 Telegram 级跟手下滑缩小 & 侧滑返回手势）
// ======================================================
@Composable
fun FullScreenDialog(
    onDismiss: () -> Unit,
    isZoomed: Boolean = false,
    content: @Composable (pagerModifier: Modifier, bgAlpha: Float, onTriggerExit: () -> Unit) -> Unit
) {
    val view = androidx.compose.ui.platform.LocalView.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    // 进入预览时将顶部时间/电量图标变为纯白色，退出预览时自动恢复原有深浅模式
    androidx.compose.runtime.DisposableEffect(Unit) {
        val window = (context as? android.app.Activity)?.window
        val controller =
            window?.let { androidx.core.view.WindowCompat.getInsetsController(it, view) }
        val prevLight = controller?.isAppearanceLightStatusBars ?: true
        controller?.isAppearanceLightStatusBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = prevLight
        }
    }

    // 核心物理动效控制器：缩放、位移Y、圆角半径、底层遮罩透明度、卡片内容透明度
    // 🌟 初始第0帧状态：alpha=0f（彻底杜绝首帧黑屏闪现），主体卡片 scale=0.9f，radius=20dp
    val animScale = remember { androidx.compose.animation.core.Animatable(0.9f) }
    val animOffsetY = remember { androidx.compose.animation.core.Animatable(0f) }
    val animRadius = remember { androidx.compose.animation.core.Animatable(20f) }
    val animScrimAlpha = remember { androidx.compose.animation.core.Animatable(0f) }
    val animCardAlpha = remember { androidx.compose.animation.core.Animatable(0f) }

    var isDismissing by remember { mutableStateOf(false) }

    // 屏幕内直接下滑拖拽手势 (Drag-to-Dismiss)
    var dragAccumulatedY by remember { mutableFloatStateOf(0f) }
    val dismissThresholdPx = with(density) { 120.dp.toPx() }

    // 统一的多轨惯性退场动画闭环：下拉释放与右上角关闭共用
    val triggerExit: () -> Unit = {
        if (!isDismissing) {
            isDismissing = true
            scope.launch {
                val exitOffsetY = animOffsetY.value + dragAccumulatedY + with(density) { 360.dp.toPx() }
                val targetScale = (animScale.value * 0.85f).coerceAtLeast(0.65f)

                val jobY = launch {
                    animOffsetY.animateTo(
                        targetValue = exitOffsetY,
                        animationSpec = tween(
                            durationMillis = 280,
                            easing = FastOutLinearInEasing
                        )
                    )
                }
                val jobScale = launch {
                    animScale.animateTo(
                        targetValue = targetScale,
                        animationSpec = tween(
                            durationMillis = 280,
                            easing = FastOutLinearInEasing
                        )
                    )
                }
                val jobCardAlpha = launch {
                    animCardAlpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(
                            durationMillis = 240,
                            easing = LinearOutSlowInEasing
                        )
                    )
                }
                val jobScrim = launch {
                    animScrimAlpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(
                            durationMillis = 260,
                            easing = FastOutSlowInEasing
                        )
                    )
                }

                // 等待渐隐动画完全演进完毕后再闭环退出
                jobCardAlpha.join()
                jobScrim.join()
                jobY.join()
                jobScale.join()
                onDismiss()
            }
        }
    }

    // 安全系统返回拦截（全机型兼容，优雅退场）
    androidx.activity.compose.BackHandler(enabled = true, onBack = triggerExit)

    // 开场柔和呼吸感入场动效（恢复经典 Q 弹回弹，MediumBouncy + StiffnessMediumLow）
    LaunchedEffect(Unit) {
        launch {
            animScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            animCardAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
            )
        }
        launch {
            animRadius.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            animScrimAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            )
        }
    }

    // 统一复位回弹动画（抽取私有 Lambda 消除重复代码）
    val resetDrag: () -> Unit = {
        if (!isDismissing && dragAccumulatedY > 0f) {
            scope.launch {
                val startY = dragAccumulatedY
                androidx.compose.animation.core.Animatable(startY).animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) {
                    dragAccumulatedY = value
                }
            }
        }
    }

    // 轻量状态直驱：从 dragAccumulatedY 计算手势插值（0 协程开销）
    val dragRatio = (dragAccumulatedY / 500f).coerceIn(0f, 1f)
    val dragScale = (1f - dragRatio * 0.22f).coerceIn(0.78f, 1f)
    val dragRadius = (dragRatio * 28f).coerceIn(0f, 28f)
    val dragScrimAlpha = (1f - dragRatio * 0.75f).coerceIn(0f, 1f)
    val dragCardAlpha = (1f - dragRatio * 0.15f).coerceIn(0.6f, 1f)

    val currentCardAlpha = (animCardAlpha.value * dragCardAlpha).coerceIn(0f, 1f)
    val currentBgAlpha = (animScrimAlpha.value * dragScrimAlpha).coerceIn(0f, 1f)
    val currentRadius = if (dragAccumulatedY > 0f) dragRadius else animRadius.value.coerceAtLeast(0f)

    // 🌟 单独赋给内部 HorizontalPager 的专属修饰符：承担呼吸缩放、下滑位移与圆角，绝不影响外层铺满的黑底
    val pagerModifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
            val scale = (animScale.value * dragScale).coerceAtLeast(0.5f)
            scaleX = scale
            scaleY = scale
            translationY = animOffsetY.value + dragAccumulatedY
            alpha = currentCardAlpha
            clip = currentRadius > 0.1f
            shape = RoundedCornerShape(currentRadius.dp)
        }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(999f)
            .pointerInput(Unit) { detectTapGestures { } } // 拦截穿透点击
            .pointerInput(isZoomed) {
                detectVerticalDragGestures(
                    onDragStart = {
                        if (!isDismissing && !isZoomed) {
                            dragAccumulatedY = 0f
                        }
                    },
                    onDragEnd = {
                        if (!isDismissing && !isZoomed) {
                            if (dragAccumulatedY > dismissThresholdPx) {
                                // 🌟 超过阈值：多轨惯性协同退场，卡片与背景如薄雾般柔和消散，彻底告别硬切
                                triggerExit()
                            } else {
                                // 未达阈值：物理弹簧柔和归位
                                resetDrag()
                            }
                        }
                    },
                    onDragCancel = {
                        if (!isDismissing && !isZoomed) {
                            resetDrag()
                        }
                    },
                    onVerticalDrag = { change, dragAmount ->
                        if (!isDismissing && !isZoomed) {
                            dragAccumulatedY = (dragAccumulatedY + dragAmount).coerceAtLeast(0f)
                            if (dragAccumulatedY > 0f) {
                                change.consume()
                            }
                        }
                    }
                )
            }
    ) {
        content(pagerModifier, currentBgAlpha, triggerExit)
    }
}

// =========================================================================================
// 🖼️ [单张图框组件：AppListItem]
// 支持：长按呼出排序、左滑呼出删除按钮并触发弹簧效果
// ======================================================
// 🗑️ [动态开盖垃圾桶 Canvas 绘图组件]
// ======================================================
@Composable
fun TrashCanCanvas(
    isLidOpen: Boolean,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFEF4444)
) {
    val lidRotation by animateFloatAsState(
        targetValue = if (isLidOpen) -28f else 0f,
        animationSpec = tween(160, easing = FastOutSlowInEasing),
        label = "lidRotation"
    )
    val lidOffsetY by animateFloatAsState(
        targetValue = if (isLidOpen) -1.5f else 0f,
        animationSpec = tween(160, easing = FastOutSlowInEasing),
        label = "lidOffsetY"
    )

    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height

        // 绘制桶身 (Body)
        val bodyTop = h * 0.32f
        val bodyBottom = h * 0.94f
        val bodyLeft = w * 0.22f
        val bodyRight = w * 0.78f
        val bottomInset = w * 0.05f

        val bodyPath = Path().apply {
            moveTo(bodyLeft, bodyTop)
            lineTo(bodyLeft + bottomInset, bodyBottom - 2f)
            quadraticTo(
                bodyLeft + bottomInset, bodyBottom,
                bodyLeft + bottomInset + 3f, bodyBottom
            )
            lineTo(bodyRight - bottomInset - 3f, bodyBottom)
            quadraticTo(
                bodyRight - bottomInset, bodyBottom,
                bodyRight - bottomInset, bodyBottom - 2f
            )
            lineTo(bodyRight, bodyTop)
            close()
        }
        drawPath(
            path = bodyPath,
            color = color,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // 桶身竖条纹（2条竖线）
        val stripeTop = bodyTop + (bodyBottom - bodyTop) * 0.22f
        val stripeBottom = bodyBottom - (bodyBottom - bodyTop) * 0.18f
        val stripe1X = w * 0.41f
        val stripe2X = w * 0.59f
        drawLine(
            color = color,
            start = Offset(stripe1X, stripeTop),
            end = Offset(stripe1X, stripeBottom),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(stripe2X, stripeTop),
            end = Offset(stripe2X, stripeBottom),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )

        // 绘制桶盖 (Lid) - 绕左上角枢轴旋转并向上微移
        val pivotX = bodyLeft - w * 0.04f
        val pivotY = bodyTop
        val offsetYPx = lidOffsetY.dp.toPx()

        withTransform({
            translate(top = offsetYPx)
            rotate(degrees = lidRotation, pivot = Offset(pivotX, pivotY))
        }) {
            // 桶盖主横梁
            val lidBarLeft = bodyLeft - w * 0.08f
            val lidBarRight = bodyRight + w * 0.08f
            val lidBarY = bodyTop - 1f
            drawLine(
                color = color,
                start = Offset(lidBarLeft, lidBarY),
                end = Offset(lidBarRight, lidBarY),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )

            // 桶盖顶部的微型提手 (handle)
            val handleWidth = w * 0.24f
            val handleLeft = (w - handleWidth) / 2f
            val handleRight = handleLeft + handleWidth
            val handleTop = lidBarY - h * 0.14f
            val handlePath = Path().apply {
                moveTo(handleLeft, lidBarY)
                lineTo(handleLeft, handleTop)
                lineTo(handleRight, handleTop)
                lineTo(handleRight, lidBarY)
            }
            drawPath(
                path = handlePath,
                color = color,
                style = Stroke(
                    width = 1.8.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

// ======================================================
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppListItem(
    uri: Uri?,
    isUndoVisible: Boolean = false,
    onUndo: () -> Unit = {},
    onSelect: () -> Unit,
    onPreview: (Uri) -> Unit,
    onDelete: () -> Unit,
    onLongPress: () -> Unit = {} // 🌟 新增：长按的回调参数
) {
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkTheme.current
    var isLoadError by remember(uri) { mutableStateOf(false) }

    if (uri != null && !isLoadError) {
        // =====================================================================
        // 🌟 1. 有图片状态：完整的 SwipeToDismiss 滑动删除与带 8.dp 阴影的 Card 容器
        // =====================================================================
        val decayAnimationSpec = rememberSplineBasedDecay<Float>()
        val density = LocalDensity.current
        val scope = rememberCoroutineScope()
        val configuration = androidx.compose.ui.platform.LocalConfiguration.current
        val fallbackWidthPx = with(density) { (configuration.screenWidthDp - 32).dp.toPx() }
        var cardWidthPx by remember(uri) { mutableFloatStateOf(fallbackWidthPx) }

        // 🌟 40% 安全滑动判定阈值
        val thresholdPx = cardWidthPx * 0.4f

        // 追踪左滑删除组件的物理锚点和当前位置 (支持滑出全宽)
        val state = remember(uri) {
            AnchoredDraggableState(
                initialValue = DragValue.Settled,
                positionalThreshold = { distance -> distance * 0.3f }, // 🌟 严格对齐桶盖打开状态(0.75 * 0.4 = 30%)：开盖震动后松手即删，回滑合盖松手即安全取消
                velocityThreshold = { with(density) { 125.dp.toPx() } },
                snapAnimationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                decayAnimationSpec = decayAnimationSpec
            )
        }

        // 🌟 垃圾桶开盖瞬间触觉反馈（上升沿监听）：isLidOpen 从 false 变为 true 瞬间立即触发一次清脆震动
        var hasVibratedLidOpen by remember(uri) { mutableStateOf(false) }
        var isDeleted by remember(uri) { mutableStateOf(false) }

        LaunchedEffect(state, thresholdPx) {
            snapshotFlow { state.offset }
                .collect { offset ->
                    if (!offset.isNaN() && thresholdPx > 0f && !isDeleted) {
                        val currentProgress = if (offset < 0f) (-offset / thresholdPx).coerceIn(0f, 1.2f) else 0f
                        val isLidOpening = currentProgress >= 0.75f
                        if (isLidOpening && !hasVibratedLidOpen) {
                            AuraHaptics.perform(haptic)
                            hasVibratedLidOpen = true
                        } else if (!isLidOpening && hasVibratedLidOpen) {
                            hasVibratedLidOpen = false
                        }
                    }
                }
        }

        // 🌟 松手即删：卡片完全滑出屏幕到达 Dismissed 锚点时，执行删除回调并彻底归零状态
        LaunchedEffect(state) {
            snapshotFlow { state.settledValue }
                .distinctUntilChanged()
                .collect { settled ->
                    if (settled == DragValue.Dismissed) {
                        isDeleted = true
                        hasVibratedLidOpen = false
                        onDelete()
                        // 🌟 强制将锚点偏移重置归零，彻底消灭删除后的残留 Bug
                        state.snapTo(DragValue.Settled)
                    } else if (settled == DragValue.Settled) {
                        hasVibratedLidOpen = false
                    }
                }
        }

        SideEffect {
            state.updateAnchors(newAnchors = DraggableAnchors {
                DragValue.Settled at 0f
                DragValue.Dismissed at -cardWidthPx // 扩宽至整卡宽度，支持完全滑出屏幕
            })
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .onSizeChanged { size ->
                    if (size.width > 0) {
                        cardWidthPx = size.width.toFloat()
                    }
                }
        ) {
            val currentOffset = if (isDeleted || state.offset.isNaN() || state.offset >= 0f) 0f else state.offset
            val progress = if (thresholdPx > 0f) ((-currentOffset) / thresholdPx).coerceIn(0f, 1.2f) else 0f

            // 🌟 动态垃圾桶缩放与透明度：彻底移除铺满整张卡片的全红背景，保持底层透明干净
            // progress: 0f -> 0.85f 对应 alpha 0f -> 1f, scale 0.55f -> 1.0f；达到阈值 progress >= 1.0f 弹到 1.06f
            val trashAlpha = if (isDeleted || currentOffset >= -1f) {
                0f
            } else {
                (progress / 0.85f).coerceIn(0f, 1f)
            }

            val targetScale = if (isDeleted || currentOffset >= -1f) {
                0.55f
            } else if (progress >= 1.0f) {
                1.06f
            } else {
                0.55f + 0.45f * (progress / 0.85f).coerceIn(0f, 1f)
            }

            val trashScale by animateFloatAsState(
                targetValue = targetScale,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "trashScale"
            )

            // 开盖判定：progress >= 0.75f 开启桶盖，小于 0.75f 闭合
            val isLidOpen = progress >= 0.75f && !isDeleted

            // 右侧小圆形删除指示器：居中靠右 padding(end = 20.dp)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .graphicsLayer {
                            scaleX = trashScale
                            scaleY = trashScale
                            alpha = trashAlpha
                            shape = CircleShape
                            clip = true
                        }
                        .clip(CircleShape),
                    shape = CircleShape,
                    color = Color(0xFFFFF1F2),
                    border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        TrashCanCanvas(
                            isLidOpen = isLidOpen,
                            color = Color(0xFFEF4444)
                        )
                    }
                }
            }

            // 顶层主图框展示区域 (Card 容器，带圆角与 8.dp 阴影)
            Card(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = if (isDeleted) 0 else state.offset.let { if (it.isNaN()) 0 else it.roundToInt() },
                            y = 0
                        )
                    }
                    .anchoredDraggable(state, Orientation.Horizontal)
                    .fillMaxSize()
                    .pointerInput(uri) {
                        detectTapGestures(
                            onTap = { onPreview(uri) },
                            onLongPress = {
                                AuraHaptics.perform(haptic)
                                onLongPress()
                            }
                        )
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 8.dp
                )
            ) {
                val context = LocalContext.current
                val imageRequest = remember(uri) {
                    ImageRequest.Builder(context)
                        .data(uri)
                        .size(coil.size.Size(1080, 600))
                        .bitmapConfig(android.graphics.Bitmap.Config.RGB_565)
                        .allowHardware(true)
                        .crossfade(true)
                        .build()
                }

                AsyncImage(
                    model = imageRequest,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    onError = {
                        isLoadError = true
                    }
                )
            }
        }
    } else {
        // =====================================================================
        // 🌟 2. 无图片空白占位状态：水印引导图标 / 3 秒居中「撤回」按钮
        // =====================================================================
        val infiniteTransition = rememberInfiniteTransition(label = "PlaceholderBreathTransition")
        val breathAlpha by infiniteTransition.animateFloat(
            initialValue = 0.2f, // 💡 调整此处更改呼吸动效最小透明度（默认 0.2f）
            targetValue = 0.5f,  // 💡 调整此处更改呼吸动效最大透明度（默认 0.5f）
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing), // 💡 调整此处更改单次呼吸过渡周期（建议 1500ms ~ 2000ms）
                repeatMode = RepeatMode.Reverse
            ),
            label = "PlaceholderAlpha"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { onSelect() },
                        onLongPress = {
                            AuraHaptics.perform(haptic)
                            onLongPress()
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // 占位引导图标（呼吸动效）
            androidx.compose.animation.AnimatedVisibility(
                visible = !isUndoVisible,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(180))
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_add_photo),
                    contentDescription = "添加图片",
                    modifier = Modifier
                        .size(30.dp) // 💡 水印级紧凑相框引导图标大小 (30.dp)
                        .graphicsLayer { alpha = breathAlpha },
                    tint = MaterialTheme.colorScheme.onSurface // 💡 调整此处更改占位图标基础颜色（半透明水印质感）
                )
            }

            // 🌟 3 秒原地居中「撤回」胶囊按钮
            androidx.compose.animation.AnimatedVisibility(
                visible = isUndoVisible,
                enter = scaleIn(initialScale = 0.82f) + fadeIn(tween(180)),
                exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.9f)
            ) {
                Surface(
                    modifier = Modifier
                        .height(40.dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .clickable { onUndo() },
                    shape = CircleShape,
                    color = if (isDark) Color(0xFF1E293B) else Color.White,
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF334155) else Color(0xFFE5E7EB))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = "撤回",
                            tint = if (isDark) Color(0xFFF1F5F9) else Color(0xFF1F2937),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "撤回",
                            fontSize = 13.5.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                            color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF1F2937)
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================================
// 🧰 [拓展工具区]
// =========================================================================================

/**
 * 🛡️ [私有沙盒安全落盘与大图防爆下采样]
 * 将外部 Uri (如 PhotoPicker 的临时 content:// Uri) 安全保存至内部私有目录 files/frames。
 * 针对几千万像素/数十 MB 的超大单反原图进行长边上限采样 (maxAllowed = 2560px)，彻底阻断 OOM。
 * 返回内部沙盒文件的持久化 file:// Uri。
 */
private suspend fun saveImageToSandbox(
    context: Context,
    sourceUri: Uri,
    slotIndex: Int
): Uri = withContext(Dispatchers.IO) {
    try {
        // 若来源已是沙盒内的本地文件且有效存在，直接复用
        if (sourceUri.scheme == "file") {
            val existingFile = File(sourceUri.path ?: "")
            if (existingFile.exists() && existingFile.length() > 0) {
                return@withContext sourceUri
            }
        }

        val framesDir = File(context.filesDir, "frames").apply {
            if (!exists()) mkdirs()
        }
        val targetFile = File(
            framesDir,
            "frame_${slotIndex}_${System.currentTimeMillis()}_${(1000..9999).random()}.jpg"
        )

        // 1. 仅解析图片尺寸，判断是否需要下采样 (最大长边限制 2560px)
        var inSampleSize = 1
        var outMimeType: String? = null
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeStream(input, null, options)
            outMimeType = options.outMimeType
            val maxDimension = maxOf(options.outWidth, options.outHeight)
            val maxAllowedDimension = 2560
            if (maxDimension > maxAllowedDimension) {
                var sample = 1
                while ((maxDimension / (sample * 2)) >= maxAllowedDimension) {
                    sample *= 2
                }
                inSampleSize = sample
            }
        }

        // 2. 根据尺寸决定是采样压缩还是流式直存
        if (inSampleSize > 1) {
            // 超大图：按采样比例安全解码并压缩落盘，阻断 OOM
            val isPng = outMimeType?.contains("png", ignoreCase = true) == true
            val compressFormat = if (isPng) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
            val decodeConfig = if (isPng) Bitmap.Config.ARGB_8888 else Bitmap.Config.RGB_565

            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                val decodeOptions = BitmapFactory.Options().apply {
                    this.inSampleSize = inSampleSize
                    inPreferredConfig = decodeConfig
                }
                val bitmap = BitmapFactory.decodeStream(input, null, decodeOptions)
                if (bitmap != null) {
                    FileOutputStream(targetFile).use { out ->
                        bitmap.compress(compressFormat, 90, out)
                        out.flush()
                    }
                    bitmap.recycle()
                }
            }
        } else {
            // 常规尺寸：采用高性能流式边读边写直接落盘，零内存膨胀
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                    output.flush()
                }
            }
        }

        if (targetFile.exists() && targetFile.length() > 0) {
            Uri.fromFile(targetFile)
        } else {
            sourceUri
        }
    } catch (e: Exception) {
        e.printStackTrace()
        sourceUri
    }
}

// =========================================================================================
// 🔄 [画框卡片顺序动态重排弹窗：ImageSortDialog]
// 【灵魂三问】：
// 1. 这是什么？
//    - 这是 Aura 21.0 的多画框拖拽排序模态窗口组件。
// 2. 它能干什么？
//    - 展示当前已启用槽位的所有图片缩略图列表；
//    - 支持手势上下长按拖拽，拖动时卡片提升至最高 Z 轴（zIndex = 99f），并实时渲染 translationY 位移；
//    - 用户松手确认后，将新视觉索引列表回传（onSave），无损刷新主列表并同步持久化到 DataStore（SAVED_URIS_KEY）。
// 3. 怎么调整参数？
//    - 弹窗尺寸：修改 height(400.dp) 与 RoundedCornerShape(28.dp)。
//    - 拖拽卡片尺寸：修改 height(110.dp) 与 RoundedCornerShape(16.dp)。
//    - 排序拖拽灵敏度与防误触阈值：修改 PointerInput 手势监听内的判定常量。
// =========================================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageSortDialog(
    currentOrder: List<Int>,
    uris: List<Uri?>,
    displayCount: Int,
    onDismiss: () -> Unit,
    onSave: (List<Int>) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkTheme.current
    val dialogBg = if (isDark) Color(0xFF1E1E1E) else Color.White
    val dialogBorder = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.05f)
    val tempOrder = remember { mutableStateListOf<Int>().apply { addAll(currentOrder) } }
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    var draggedIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    // --- 新增：在这里提前算好几个关键的物理高度尺寸 ---
    val cardHeightPx = with(density) { (110 + 12).dp.toPx() }// 卡片自身高度 + 间距补偿
    val viewportHeightPx = with(density) { 400.dp.toPx() }// 弹窗可见高度
    val edgeZonePx = with(density) { 80.dp.toPx() }// 上下滚动的敏感边缘距离
    val autoScrollSpeed = remember { mutableFloatStateOf(0f) }

    // 核心物理引擎：计算当前拖拽的位置是否跨越了临界点，从而执行列表内的卡片交换 (仅内存重排，不触发写盘)
    val updatePhysics = {
        val curr = draggedIndex
        if (curr != null) {
            val lastIdx = (minOf(displayCount, tempOrder.size) - 1).coerceAtLeast(0)

            // 下划交换判定
            if (dragOffsetY > cardHeightPx * 0.5f && curr < lastIdx) {
                val item = tempOrder.removeAt(curr)
                tempOrder.add(curr + 1, item)
                draggedIndex = curr + 1
                dragOffsetY -= cardHeightPx
                AuraHaptics.perform(haptic)

                // 上划交换判定
            } else if (dragOffsetY < -cardHeightPx * 0.5f && curr > 0) {
                val item = tempOrder.removeAt(curr)
                tempOrder.add(curr - 1, item)
                draggedIndex = curr - 1
                dragOffsetY += cardHeightPx
                AuraHaptics.perform(haptic)
            }

            // 边缘自动滚动测速逻辑：越靠近边缘滑动得越快
            val currentVisualY = (curr * cardHeightPx) - scrollState.value + dragOffsetY
            val maxSpd = 16f
            autoScrollSpeed.floatValue = when {
                currentVisualY < edgeZonePx -> -maxSpd * (1f - currentVisualY / edgeZonePx).coerceIn(
                    0f,
                    1f
                )

                currentVisualY + cardHeightPx > viewportHeightPx - edgeZonePx -> {
                    val bottomDist =
                        (currentVisualY + cardHeightPx) - (viewportHeightPx - edgeZonePx)
                    maxSpd * (bottomDist / edgeZonePx).coerceIn(0f, 1f)
                }
                else -> 0f
            }
        }
    }

    // 挂载一个死循环马达，每隔 16 毫秒扫描一次是否需要滚动屏幕
    LaunchedEffect(draggedIndex) {
        if (draggedIndex == null) return@LaunchedEffect
        while (true) {
            val speed = autoScrollSpeed.floatValue
            if (speed != 0f) {
                val consumed = scrollState.scrollBy(speed)
                dragOffsetY += consumed // 补偿手指位移
                updatePhysics() // 🌟 新增：列表自动滚动后，立刻进行物理结算！防止卡片脱手！
            }
            kotlinx.coroutines.delay(16)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .widthIn(min = 320.dp, max = 360.dp)
            .border(
                width = 1.dp,
                color = dialogBorder,
                shape = RoundedCornerShape(32.dp)
            ),
        shape = RoundedCornerShape(32.dp),
        containerColor = dialogBg,
        tonalElevation = 0.dp,
        title = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
            ) {
                Text(
                    text = "调整图片顺序",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    style = androidx.compose.ui.text.TextStyle(
                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = if (isDark) listOf(Color(0xFF818CF8), Color(0xFF22D3EE))
                                     else listOf(Color(0xFF4F46E5), Color(0xFF0891B2))
                        )
                    ),
                    letterSpacing = (-0.3).sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "长按右侧划块，上下拖动即可调整顺序",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 18.sp,
                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                )

                Spacer(modifier = Modifier.height(12.dp))

                androidx.compose.material3.HorizontalDivider(
                    color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f),
                    thickness = 0.8.dp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                tempOrder.take(displayCount).forEachIndexed { index, originalIndex ->
                    val uri = uris.getOrNull(originalIndex)
                    val isDragging = draggedIndex == index

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .zIndex(if (isDragging) 99f else 1f) // 正在拖拽的卡片提高 Z 轴，浮在最表面
                            .graphicsLayer {
                                translationY = if (isDragging) dragOffsetY else 0f
                                if (isDragging) {
                                    scaleX = 1.02f
                                    scaleY = 1.02f
                                }
                            }
                            .shadow(
                                elevation = if (isDragging) 8.dp else 0.dp,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                width = if (isDragging) 1.5.dp else 1.dp,
                                color = if (isDragging) (if (isDark) Color(0xFF818CF8) else Color(0xFF6366F1))
                                        else (if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .background(if (isDark) Color(0xFF262C36) else Color(0xFFF8FAFC))
                    ) {
                        // 背景图片与遮罩
                        if (uri != null) {
                            AsyncImage(
                                model = uri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.52f),
                                                Color.Black.copy(alpha = 0.12f),
                                                Color.Black.copy(alpha = 0.52f)
                                            )
                                        )
                                    )
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(if (isDark) Color(0xFF262C36) else Color(0xFFF1F5F9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "这个画框还是空的哦 ~",
                                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // 🌟 浮岛化卡片内层控件排版 (去生硬感，圆角精致微浮雕)
                        Box(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // 左上角浮动胶囊数字标号 (去生硬感，精致圆角毛玻璃微卡片)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(start = 10.dp, top = 10.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (uri != null) Color.Black.copy(alpha = 0.48f)
                                        else (if (isDark) Color(0xFF1E222B).copy(alpha = 0.9f) else Color.White.copy(alpha = 0.92f))
                                    )
                                    .border(
                                        width = 0.5.dp,
                                        color = if (uri != null) Color.White.copy(alpha = 0.22f)
                                                else (if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f)),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (index + 1 < 10) "0${index + 1}" else "${index + 1}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    letterSpacing = 0.5.sp,
                                    color = if (uri != null) Color.White else (if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155))
                                )
                            }

                            // 右侧拖动手柄 (长按滑动交互区，外层大范围触控，内层精致现代把手)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .fillMaxHeight()
                                    .width(56.dp)
                                    .pointerInput(displayCount) {
                                        detectDragGesturesAfterLongPress(
                                            onDragStart = {
                                                draggedIndex = index
                                                dragOffsetY = 0f
                                                autoScrollSpeed.floatValue = 0f
                                                AuraHaptics.perform(haptic)
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragOffsetY += dragAmount.y
                                                updatePhysics() // 物理碰撞与顺序重排
                                            },
                                            onDragEnd = {
                                                draggedIndex = null
                                                dragOffsetY = 0f
                                                autoScrollSpeed.floatValue = 0f
                                            },
                                            onDragCancel = {
                                                draggedIndex = null
                                                dragOffsetY = 0f
                                                autoScrollSpeed.floatValue = 0f
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 36.dp, height = 44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (uri != null) Color.Black.copy(alpha = 0.48f)
                                            else (if (isDark) Color(0xFF1E222B).copy(alpha = 0.9f) else Color.White.copy(alpha = 0.92f))
                                        )
                                        .border(
                                            width = 0.5.dp,
                                            color = if (uri != null) Color.White.copy(alpha = 0.22f)
                                                    else (if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f)),
                                            shape = RoundedCornerShape(10.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Menu,
                                        contentDescription = "拖拽排序",
                                        tint = if (uri != null) Color.White.copy(alpha = 0.92f)
                                               else (if (isDark) Color(0xFFCBD5E1) else Color(0xFF64748B)),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.Button(
                onClick = {
                    AuraHaptics.perform(haptic)
                    onSave(tempOrder.toList())
                    onDismiss()
                },
                shape = RoundedCornerShape(50),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFF383D47) else Color(0xFF2C2C2C),
                    contentColor = Color.White
                ),
                elevation = androidx.compose.material3.ButtonDefaults.buttonElevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 4.dp
                ),
                modifier = Modifier
                    .height(32.dp)
                    .padding(end = 4.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp)
            ) {
                Text(
                    text = "完成",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    )
}


// =========================================================================================
// 🔒 [私密空间安全锁屏全屏拦截层：BiometricLockOverlay]
// 【灵魂三问】：
// 1. 这是什么？
//    - 这是 Aura 21.0 的硬件级私密锁屏全屏遮罩组件与认证调度中枢。
// 2. 它能干什么？
//    - 在应用冷启动、或切到后台驻留超过设定超时时间（timeoutMinutes）返回前台时立即拦截；
//    - 呈现定格的纯净开屏视觉（曜黑/冷白高对比基底 + Aura 官方品牌绿 Logo）；
//    - 彻底拦截系统物理返回键（BackHandler），防止恶意绕过；
//    - 认证成功后触发 650ms 丝滑渐隐，Logo 伴随 1.0f -> 1.12f 微量扩张优雅退场。
// 3. 怎么调整参数？
//    - 品牌主色：修改 brandGreen = Color(0xFF63B939)。
//    - 解锁动效曲线：修改 logoScale 动画规范 tween(durationMillis = 650, easing = FastOutSlowInEasing)。
//    - 底色主题：修改 backgroundColor（深色：0xFF111317；浅色：0xFFFFFFFF）。
// =========================================================================================
@Composable
fun BiometricLockOverlay(
    alpha: Float,
    isLocked: Boolean,
    onTriggerUnlock: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val isDark = LocalIsDarkTheme.current

    // 经典开屏页基底色（统一对齐全局双模式 Token：深色深石板蓝，浅色纯净冷白）
    val backgroundColor = if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val brandGreen = Color(0xFF63B939) // Aura 官方经典品牌绿
    val textPrimary = if (isDark) Color(0xFFF1F5F9) else Color(0xFF1E293B)

    // 解锁动效：Logo 在解锁瞬间从 1.0f 微微扩张至 1.12f 伴随淡出
    val logoScale by animateFloatAsState(
        targetValue = if (isLocked) 1f else 1.12f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "logoScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(999f)
            .graphicsLayer { this.alpha = alpha }
            // 锁定状态拦截底层所有手势防穿透，点击全屏任意位置可直接唤起指纹/面容
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (isLocked) {
                    AuraHaptics.perform(haptic)
                    onTriggerUnlock()
                }
            }
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            // 🌟 1. 经典绿色 Aura Logo（带有微缩放与微光环境层）
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = logoScale
                        scaleY = logoScale
                    }
            ) {
                // 柔和的环境光晕（营造高级私密空间感）
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = listOf(
                                    brandGreen.copy(alpha = if (isDark) 0.16f else 0.10f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )

                // 官方矢量 Logo
                Image(
                    painter = painterResource(id = R.drawable.ic_aura_logo),
                    contentDescription = "Aura Logo",
                    modifier = Modifier.size(120.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 🌟 2. 标题与状态提示文案
            Text(
                text = "解锁 Aura",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = textPrimary,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // 🌟 3. 极简轻触验证按钮
            Surface(
                onClick = {
                    AuraHaptics.perform(haptic)
                    onTriggerUnlock()
                },
                shape = RoundedCornerShape(24.dp),
                color = if (isDark) Color(0xFF1E222B) else Color(0xFFF1F5F9),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = brandGreen.copy(alpha = 0.35f)
                ),
                tonalElevation = 2.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "指纹验证",
                        modifier = Modifier.size(20.dp),
                        tint = brandGreen
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "使用生物识别",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = textPrimary
                    )
                }
            }
        }
    }
}

// 标记生物识别原生弹窗是否处于活跃展示状态，避免弹窗抢焦点触发 PAUSE/RESUME 导致误重复判定锁定
private var isBiometricPromptActive: Boolean = false

// 唤起系统原生 BiometricPrompt
fun showBiometricPrompt(
    activity: FragmentActivity,
    title: String = "需要身份验证",
    subtitle: String = "使用生物识别解锁应用",
    onSuccess: () -> Unit,
    onError: (errorCode: Int, errString: String) -> Unit = { _, _ -> }
) {
    val executor = ContextCompat.getMainExecutor(activity)
    val biometricManager = BiometricManager.from(activity)

    // 判断设备是否支持 PIN/图案/密码等锁屏凭据与生物识别组合
    val canDeviceCredential = biometricManager.canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
    ) == BiometricManager.BIOMETRIC_SUCCESS

    val promptInfoBuilder = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setSubtitle(subtitle)

    if (canDeviceCredential) {
        promptInfoBuilder.setAllowedAuthenticators(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )
    } else {
        promptInfoBuilder.setNegativeButtonText("取消")
        promptInfoBuilder.setAllowedAuthenticators(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
        )
    }

    val biometricPrompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                isBiometricPromptActive = false
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                isBiometricPromptActive = false
                onError(errorCode, errString.toString())
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
            }
        }
    )

    try {
        isBiometricPromptActive = true
        biometricPrompt.authenticate(promptInfoBuilder.build())
    } catch (e: Exception) {
        isBiometricPromptActive = false
        e.printStackTrace()
        onError(-1, e.message ?: "启动生物识别异常")
    }
}

// =========================================================================================
// 🎨 [Aura 物理果冻动力学实验场：AuraJellyPlayground]
// 【灵魂三问】：
// 1. 这是什么？
//    - 这是 Aura 21.0 的 2D 物理粒子与触控冲击波交互游乐场组件。
// 2. 它能干什么？
//    - 模拟具备弹性形变、速度衰减、边界碰撞反弹、以及手势轻触冲击波扩散的果冻微粒；
//    - 支持粒子尾迹拖影与排斥力场计算，营造极客动感视觉。
// 3. 怎么调整参数？
//    - 物理参数统一收敛于 AuraPlaygroundPhysicsConfig 常量配置中心。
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
    val color: Color,
    val baseAlpha: Float,
    var scaleX: Float = 1f,
    var scaleY: Float = 1f,
    var scaleVelX: Float = 0f,
    var scaleVelY: Float = 0f,
    val particleType: ParticleType = ParticleType.REGULAR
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

@Composable
fun AuraJellyPlayground(
    scrollState: androidx.compose.foundation.ScrollState,
    avatarPositionProvider: (() -> Pair<Offset, Float>?)? = null,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val context = LocalContext.current
    val isDarkTheme = LocalIsDarkTheme.current
    val collapseRangePx = with(density) { 140.dp.toPx() } // 与 TelegramAvatarHeader 保持 100% 几何一致
    val cameraYPx = with(density) { 20.dp.toPx() }
    val cameraRadiusPx = with(density) { 11.dp.toPx() }
    val startYPx = with(density) { 140.dp.toPx() }
    val startRadiusPx = with(density) { 46.dp.toPx() }

    // 🌟 提前预缓存密度转换像素值，杜绝物理帧内高频调用 dp.toPx()
    val forcefieldMargin = with(density) { AuraPlaygroundPhysicsConfig.FORCEFIELD_MARGIN_DP.dp.toPx() }
    val minSpeed = with(density) { AuraPlaygroundPhysicsConfig.MIN_SPEED_DP.dp.toPx() }
    val maxSpeed = with(density) { AuraPlaygroundPhysicsConfig.MAX_SPEED_DP.dp.toPx() }
    val hardMarginPx = with(density) { AuraPlaygroundPhysicsConfig.HARD_MARGIN_DP.dp.toPx() }

    // 🌟 提取 5 位专属伙伴图标（Google、Gemini、Antigravity、GitHub、Android Studio），统一预渲染为 96x96 高清 ARGB_8888 位图以实现 120Hz 零分配绘制
    val partnerBitmaps = remember(context) {
        fun rasterizeVector(resId: Int): ImageBitmap? {
            val drawable = ContextCompat.getDrawable(context, resId) ?: return null
            val sizePx = 96
            val bitmap = android.graphics.Bitmap.createBitmap(sizePx, sizePx, android.graphics.Bitmap.Config.ARGB_8888)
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
        )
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

    // 🌟 将 scrollState.value 依赖封装为按需计算 Lambda，彻底杜绝列表滚动时 AuraJellyPlayground 发生无效高频重组
    val calculateAvatarGeometry = {
        val scrollVal = scrollState.value.toFloat()
        val progress = (scrollVal / collapseRangePx).coerceIn(0f, 1f)
        val yProgress = progress.pow(1.75f)
        val centerY = startYPx + (cameraYPx - startYPx) * yProgress
        val radius = startRadiusPx + (cameraRadiusPx - startRadiusPx) * progress
        centerY to radius
    }

    var canvasSize by remember { mutableStateOf(Size.Zero) }

    // 🌟 挂接 Lifecycle 生命周期感知：退后台/锁屏自动暂停物理帧循环，杜绝耗电发热
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var isResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isResumed = true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> isResumed = false
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // 初始化微粒矩阵：常规 11 个 Aura 基因方块 + 必定生成且仅生成 5 个专属伙伴彩蛋 (Google, Gemini, Antigravity, GitHub, Android Studio)
    val particles = remember {
        val colors = listOf(
            Color(0xFF34C759), // Aura 绿
            Color(0xFF007AFF), // Aura 蓝
            Color(0xFFFFFFFF), // 纯净白
            Color(0xFFE2E8F0)  // 浅灰
        )
        // 1. 常规 11 个圆角方块
        val regularList = List(11) { index ->
            val sizeDp = 11f + (index * 7 % 14) // 11dp ~ 24dp
            val sizePx = with(density) { sizeDp.dp.toPx() }
            val color = colors[index % colors.size]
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

        regularList + easterEggList
    }

    var initialized by remember { mutableStateOf(false) }
    var frameTick by remember { mutableLongStateOf(0L) }

    // 独立 60fps/120fps 物理帧动画协程（绑定 isResumed 生命周期，退后台即刻休眠）
    LaunchedEffect(canvasSize, isResumed) {
        if (!isResumed) return@LaunchedEffect
        if (canvasSize.width <= 0f || canvasSize.height <= 0f) return@LaunchedEffect

        val w = canvasSize.width
        val h = canvasSize.height
        val effectiveHeight = h
        val centerX = w / 2f
        val centerY = effectiveHeight / 2f

        // 初次基于全屏宽高均匀散布在屏幕上下左右各个区域
        if (!initialized) {
            particles.forEachIndexed { i, p ->
                val angle = (i.toFloat() / particles.size) * 2f * kotlin.math.PI.toFloat()
                val radiusX = (w / 2f - p.sizePx) * (0.35f + (i % 5) * 0.12f)
                val radiusY = (effectiveHeight / 2f - p.sizePx) * (0.28f + ((i * 2) % 5) * 0.15f)
                p.x = (centerX + kotlin.math.cos(angle) * radiusX).coerceIn(p.sizePx, w - p.sizePx)
                p.y = (centerY + kotlin.math.sin(angle) * radiusY).coerceIn(p.sizePx, effectiveHeight - p.sizePx)
            }
            initialized = true
        }

        var lastFrameNanos = 0L

        while (isResumed) {
            withFrameNanos { now ->
                if (lastFrameNanos == 0L) {
                    lastFrameNanos = now
                    return@withFrameNanos
                }
                val rawDt = (now - lastFrameNanos) / 1_000_000_000f
                lastFrameNanos = now
                val dt = rawDt.coerceIn(0.001f, 0.033f)

                // 物理帧内部优先采用头像自身在 onGloballyPositioned 中上报的真实视觉中心与物理半径，杜绝人为重心偏移
                val avatarReported = avatarPositionProvider?.invoke()
                val currentAvatarCenterX: Float
                val currentAvatarCenterY: Float
                val currentAvatarRadius: Float

                if (avatarReported != null && avatarReported.second > 0f) {
                    currentAvatarCenterX = avatarReported.first.x
                    currentAvatarCenterY = avatarReported.first.y
                    currentAvatarRadius = avatarReported.second
                } else {
                    val (geomY, geomRadius) = calculateAvatarGeometry()
                    currentAvatarCenterX = centerX
                    currentAvatarCenterY = geomY
                    currentAvatarRadius = geomRadius
                }

                val currentForcefieldRadius = currentAvatarRadius + forcefieldMargin
                val hardBoundary = currentAvatarRadius + hardMarginPx
                val avatarRepelAccel = AuraPlaygroundPhysicsConfig.AVATAR_REPEL_ACCEL
                val tangentFactor = AuraPlaygroundPhysicsConfig.AVATAR_TANGENT_FACTOR
                val restitutionFactor = 1f + AuraPlaygroundPhysicsConfig.AVATAR_RESTITUTION

                val count = particles.size

                // 阶段 A：遍历所有粒子，完成形变阻尼、头像力场、速度钳制与位移积分
                for (i in 0 until count) {
                    val p = particles[i]

                    // 1. 弹簧 Q 弹恢复力 (Squash & Stretch Restoring Force)
                    val dScaleX = -AuraPlaygroundPhysicsConfig.SPRING_STIFFNESS * (p.scaleX - 1f) - AuraPlaygroundPhysicsConfig.SPRING_DAMPING * p.scaleVelX
                    val dScaleY = -AuraPlaygroundPhysicsConfig.SPRING_STIFFNESS * (p.scaleY - 1f) - AuraPlaygroundPhysicsConfig.SPRING_DAMPING * p.scaleVelY
                    p.scaleVelX += dScaleX * dt
                    p.scaleVelY += dScaleY * dt
                    p.scaleX += p.scaleVelX * dt
                    p.scaleY += p.scaleVelY * dt

                    // 2. 真实圆形头像自身排斥力场 (严格以纯同心圆欧几里得距离为基准，保持上方空白与前摄通道 100% 自由运动)
                    val dxAvatar = p.x - currentAvatarCenterX
                    val dyAvatar = p.y - currentAvatarCenterY
                    val distance = kotlin.math.hypot(dxAvatar, dyAvatar).coerceAtLeast(0.1f)

                    if (distance < currentForcefieldRadius) {
                        val penetration = 1f - distance / currentForcefieldRadius
                        val repelAccel = avatarRepelAccel * penetration * penetration
                        val nx = dxAvatar / distance
                        val ny = dyAvatar / distance

                        // 🌟 切向导流：打破头顶死平衡，引导粒子沿圆周切线优雅绕流滑开
                        val tangentSign = if (dxAvatar >= 0f) 1f else -1f
                        val tx = -ny * tangentSign
                        val ty = nx * tangentSign
                        val dtAccel = repelAccel * dt

                        p.vx += (nx + tx * tangentFactor) * dtAccel
                        p.vy += (ny + ty * tangentFactor) * dtAccel

                        // 强推侵入边界 (确保视觉绝对纯净) 并施加物理法向弹性反弹 (Restitution)
                        if (distance < hardBoundary) {
                            p.x = currentAvatarCenterX + nx * hardBoundary
                            p.y = currentAvatarCenterY + ny * hardBoundary

                            // 计算粒子朝向圆心的法向相对速度，向外弹性反射，彻底消除头顶滞留与表面卡死
                            val vNormal = p.vx * nx + p.vy * ny
                            if (vNormal < 0f) { // 仅当粒子正向圆心运动时进行反弹
                                p.vx -= restitutionFactor * vNormal * nx
                                p.vy -= restitutionFactor * vNormal * ny
                            }
                        }
                    }

                    // 3. 自然阻尼、微动保活与柔和最高速度钳制
                    p.vx *= AuraPlaygroundPhysicsConfig.VELOCITY_FRICTION
                    p.vy *= AuraPlaygroundPhysicsConfig.VELOCITY_FRICTION
                    val currentSpeed = kotlin.math.sqrt(p.vx * p.vx + p.vy * p.vy)
                    if (currentSpeed < minSpeed) {
                        val boost = minSpeed / currentSpeed.coerceAtLeast(1f)
                        p.vx *= boost
                        p.vy *= boost
                    } else if (currentSpeed > maxSpeed) {
                        val clamp = maxSpeed / currentSpeed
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
                    val r1 = p1.sizePx * 0.5f * ((p1.scaleX + p1.scaleY) * 0.5f).coerceIn(0.85f, 1.15f)
                    val m1 = p1.sizePx * p1.sizePx
                    val invM1 = 1f / m1

                    for (j in i + 1 until count) {
                        val p2 = particles[j]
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

                        // 防粘连位置分离
                        val correction = (overlap / invMassSum) * 0.85f
                        p1.x -= nx * correction * invM1
                        p1.y -= ny * correction * invM1
                        p2.x += nx * correction * invM2
                        p2.y += ny * correction * invM2

                        // 法向冲量反弹与轻量果冻挤压（仅当两球相向靠近时触发）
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

                    // 头像硬边界兜底推离（防止多球互撞将粒子挤入顶部头像圆内）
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

                    // 5. 四周边框碰撞反弹与果冻挤压 (严格约束在 effectiveHeight 顶部活动窗口内)
                    val clampedScaleX = p.scaleX.coerceIn(AuraPlaygroundPhysicsConfig.SCALE_MIN, AuraPlaygroundPhysicsConfig.SCALE_MAX)
                    val clampedScaleY = p.scaleY.coerceIn(AuraPlaygroundPhysicsConfig.SCALE_MIN, AuraPlaygroundPhysicsConfig.SCALE_MAX)
                    val halfW = (p.sizePx * clampedScaleX) / 2f
                    val halfH = (p.sizePx * clampedScaleY) / 2f

                    // 左右边框反弹与挤压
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

                    // 上下边框反弹与挤压 (下边界严格限制在 effectiveHeight)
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

        // 绘制方块残影与果冻实体 (全屏独立悬浮，永远自由跳动)
        for (p in particles) {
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
            val effectiveAlpha = if (isGithub) githubAlpha else p.baseAlpha

            // 绘制 Alpha 渐减的运动历史残影 (Motion Trail, 0 内存对象分配)
            val hCount = p.historyCount
            for (idx in 0 until hCount) {
                val trailX = p.historyX[idx]
                val trailY = p.historyY[idx]

                // 🌟 越入下方不透明卡片区域，安全跳过绘制以消除 Overdraw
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

            // 绘制当前果冻实体 (Squash & Stretch 形变)
            val clampedScaleX = p.scaleX.coerceIn(AuraPlaygroundPhysicsConfig.SCALE_MIN, AuraPlaygroundPhysicsConfig.SCALE_MAX)
            val clampedScaleY = p.scaleY.coerceIn(AuraPlaygroundPhysicsConfig.SCALE_MIN, AuraPlaygroundPhysicsConfig.SCALE_MAX)
            val currentW = p.sizePx * clampedScaleX
            val currentH = p.sizePx * clampedScaleY
            val corner = p.cornerRadiusPx * ((clampedScaleX + clampedScaleY) / 2f).coerceIn(
                AuraPlaygroundPhysicsConfig.CORNER_RATIO_MIN,
                AuraPlaygroundPhysicsConfig.CORNER_RATIO_MAX
            )

            val entityLeft = p.x - currentW / 2f
            val entityTop = p.y - currentH / 2f

            // 🌟 越入下方不透明卡片区域，安全跳过绘制以消除 Overdraw
            if (entityTop > effectiveHeight) continue

            if (iconBitmap != null) {
                // 🌟 绘制彩蛋图标实体（完美融入 Squash & Stretch 物理果冻挤压形变）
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
                    alpha = p.baseAlpha
                )
            }
        }
    }
}

// =========================================================================================
// 🌟 [空间 3 专属] Aura 极客灯牌、版本时间线与等大 1:1 二级版本更新弹窗组件
// =========================================================================================
@Immutable
data class AuraVersionInfo(
    val version: String,
    val title: String,
    val date: String,
    val isLatest: Boolean,
    val accentColor: Color,
    val highlights: List<String>
)

val auraMilestones = listOf(
    AuraVersionInfo(
        version = "v22.0",
        title = "荣誉勋章",
        date = "2026.12",
        isLatest = true,
        accentColor = Color(0xFF06B6D4), // 极光青专属配色（与 v21.0 玫瑰紫、v20.0 琥珀金区分）
        highlights = listOf(
            "全新勋章系统已上线，快去瞧瞧吧！",
            "开发者勋章 · 限时兑换中 [0000]",
            "GitHub勋章 · 常驻兑换中 [0001]",
            "感恩节勋章 · 限时兑换中 [1126]"
        )
    ),
    AuraVersionInfo(
        version = "v21.0",
        // 【v21.0 版本主题词】可按需修改
        title = "节日彩蛋",
        date = "2026.11",
        isLatest = false,
        accentColor = Color(0xE1E91E63), // 星云浅紫罗兰色系（与 v20.0 琥珀金、v19.0 翠绿、v18.0 青蓝区分）
        highlights = listOf(
            // 【v21.0 更新内容 】请在此处填入具体更新文案
            "新增节日彩蛋效果，在偶然的巧合下你会发现的。",
            "感恩节快乐🥰"
        )
    ),
    AuraVersionInfo(
        version = "v20.0",
        title = "时间树",
        date = "2026.11",
        isLatest = false,           // 已归档为历史版本
        accentColor = Color(0xFFF59E0B), // 暖琥珀金里程碑专属配色（兼容深浅色模式，与 v19.0 浅紫、v18.0 浅绿和谐区分）
        highlights = listOf(
            // 💡 [v20.0 更新内容 1] 请在此直接填入具体更新文案
            "新增桌面小组件功能。",
            // 💡 [v20.0 更新内容 2] 请在此直接填入具体更新文案
            "新增贴纸/倒数日卡片。",
            // 💡 [v20.0 更新内容 3] 请在此直接填入具体更新文案
            "新增时间树天气背景效果。",
            // 💡 [v20.0 更新内容 4] 请在此直接填入具体更新文案
            "新增安全功能-身份验证器。",
            // 💡 [v20.0 更新内容 5] 请在此直接填入具体更新文案
            "新增项目仓库地址,一键直达。"
        )
    ),
    AuraVersionInfo(
        version = "v19.0",
        title = "实验室",
        date = "2026.11",
        isLatest = false,
        accentColor = Color(0xFF8445F2),
        highlights = listOf(
            "适配了深色模式。",
            "带来了实验室功能-性能监测。",
            "深度适配了120Hz刷新率。",
        )
    ),
    AuraVersionInfo(
        version = "v18.0",
        title = "全新视觉",
        date = "2026.11",
        isLatest = false,
        accentColor = Color(0xFF34C759), // Aura 绿
        highlights = listOf(
            "本次更新带来了许多新功能，一起来体验吧QAQ",
            "新增应用分享，扫描二维码跳转。",
            "新增应用锁功能，保护您的隐私。",
            "全新的底部导航栏，提升视觉效果。",
            "全新版本日志时间线，提升查阅体验。",
            "页面美术升级，提升视觉效果。",
            "升级了清理缓存空间功能。",
            "预留了实验室功能页面。",
            "预留了Tab 2卡片页面。",
            "使用Agent对应用进行了17次专项体检。",
        )
    ),
    AuraVersionInfo(
        version = "v17.0",
        title = "光晕调色",
        date = "2026.10",
        isLatest = false,
        accentColor = Color(0xFF007AFF), // Aura 蓝
        highlights = listOf(
            "新增光晕调色功能。",
            "深度优化了部分视觉效果，质感再提升。"
        )
    ),
    AuraVersionInfo(
        version = "v16.0",
        title = "大图动画",
        date = "2026.10",
        isLatest = false,
        accentColor = Color(0x700284C7), // 天空蓝
        highlights = listOf(
            "全面优化大图预览动画与视觉效果，转场更丝滑。"
        )
    ),
    AuraVersionInfo(
        version = "v15.0",
        title = "交互进化",
        date = "2026.10",
        isLatest = false,
        accentColor = Color(0xFFF5A3BD), // 浅玫瑰粉色 (Light Pink)
        highlights = listOf(
            "大图预览新增下拉跟手返回，回弹更加 Q 弹自然。",
            "替换全新功能扩展图标，修复多项历史版本 UI 细节。",
            "全新联网检测，新增专属进度条实时弹窗。",
            "清理缓存功能进阶，彻底释放无用临时文件。"
        )
    ),
    AuraVersionInfo(
        version = "v14.0",
        title = "视觉底栏",
        date = "2026.10",
        isLatest = false,
        accentColor = Color(0xFFD0DC51), // 橄榄黄绿 (Lime / Yellow-Green)
        highlights = listOf(
            "优化主页背景色彩随时间流转的视觉体验。",
            "深度优化底栏视觉表现，更沉浸更优雅。",
            "优化长按自定义排序逻辑，拖拽更跟手。"
        )
    ),
    AuraVersionInfo(
        version = "v13.0",
        title = "手势跃升",
        date = "2026.09",
        isLatest = false,
        accentColor = Color(0xFFA855F7), // 兰花紫
        highlights = listOf(
            "主页背景视觉全面升级，引入高级感设计。",
            "首次新增时态渐变色彩，打破视觉沉闷。",
            "大图预览手势深度优化，滑动更自然跟手。"
        )
    ),
    AuraVersionInfo(
        version = "v12.0",
        title = "大图焕新",
        date = "2026.09",
        isLatest = false,
        accentColor = Color(0xFF97D0CA), // 淡罗兰
        highlights = listOf(
            "支持长按小标题进行自定义修改，你的应用你做主。",
            "大图预览页面美术风格全面升级，质感凸显。"
        )
    ),
    AuraVersionInfo(
        version = "v11.0",
        title = "轮换标语",
        date = "2026.08",
        isLatest = false,
        accentColor = Color(0xFFE879F9), // 霓虹紫
        highlights = listOf(
            "新增应用专属徽章，彰显独特身份。",
            "新增主标语时态轮换功能，每次打开都有新意。",
            "重构图片局部显示逻辑，视觉呈现更精准。"
        )
    ),
    AuraVersionInfo(
        version = "v10.0",
        title = "性能提速",
        date = "2026.08",
        isLatest = false,
        accentColor = Color(0xFFE7CA6D), // 浅卡其金黄 (Khaki Gold)
        highlights = listOf(
            "优化标题栏与底栏跟手滑动隐藏效果，视野更开阔。",
            "深度移动端性能优化，应用运行效率大幅提升。",
            "新增精密滚轮交互，优雅调整图片展示数量。",
            "完善应用通知权限，重要信息不漏接。"
        )
    ),
    AuraVersionInfo(
        version = "v9.0",
        title = "全屏空间",
        date = "2026.07",
        isLatest = false,
        accentColor = Color(0xFFF48093), // 珊瑚红
        highlights = listOf(
            "首次新增标题栏与底栏滑动隐藏，打造全屏沉浸感。",
            "新增 GitHub 主页一键跳转按钮。"
        )
    ),
    AuraVersionInfo(
        version = "v8.0",
        title = "架构奠基",
        date = "2026.06",
        isLatest = false,
        accentColor = Color(0xFF673AB7), // 经典深紫色 (Material Deep Purple)
        highlights = listOf(
            "拖动图片与按钮触发清脆的物理震感。",
            "支持自定义多选与长按空间排序规则。",
            "环境色彩调和，根据时辰自动律动渐变底色。"
        )
    ),
    AuraVersionInfo(
        version = "v7.0",
        title = "高刷适配",
        date = "2026.05",
        isLatest = false,
        accentColor = Color(0xFF00E5FF), // 荧光亮青色 (Electric Cyan)
        highlights = listOf(
            "全面适配 120Hz 帧模式，体验前所未有的丝滑。",
            "新增长按大图自定义排序，照片按你心意排布。",
            "解决特定场景下大图预览显示顺序异常问题。"
        )
    ),
    AuraVersionInfo(
        version = "v6.0",
        title = "存储优化",
        date = "2026.05",
        isLatest = false,
        accentColor = Color(0xFFEAB308), // 明亮黄
        highlights = listOf(
            "重构底层加载算法，大幅降低滑动时的 CPU 负载。",
            "新增缓存清理引擎，一键释放多余空间。",
            "中枢控制面板：全新添加设置入口，功能配置更集中。"
        )
    ),
    AuraVersionInfo(
        version = "v5.0",
        title = "稳态修复",
        date = "2026.04",
        isLatest = false,
        accentColor = Color(0xFFE040FB), // 荧光紫罗兰 (Violet / Magenta)
        highlights = listOf(
            "矩阵式多选引擎：解锁图片多选能力，批量操作更高效。",
            "预览体验进化：深度优化大图预览功能，视觉无死角。",
            "架构稳态防线：攻克特定机型进入大图时的计算闪退 Bug。"
        )
    ),
    AuraVersionInfo(
        version = "v4.0",
        title = "跟手优化",
        date = "2026.03",
        isLatest = false,
        accentColor = Color(0xFF03A9F4), // 晴空浅蓝色 (Material Light Blue)
        highlights = listOf(
            "首页标题新增微动效，呼吸感呼之欲出。",
            "大幅提升界面滑动阻尼算法，如丝般顺滑。",
            "全面优化应用架构，基石级稳定性提升。"
        )
    ),
    AuraVersionInfo(
        version = "v3.0",
        title = "档案记录",
        date = "2026.03",
        isLatest = false,
        accentColor = Color(0xFF14B8A6), // 青碧
        highlights = listOf(
            "添加了照片数量统计展示。",
            "首次加入版本更新日志，记录 Aura 进化的每一步。",
            "新增“关于此应用”，移除繁冗的使用帮助。"
        )
    ),
    AuraVersionInfo(
        version = "v2.0",
        title = "视界重构",
        date = "2026.02",
        isLatest = false,
        accentColor = Color(0xFFEAEAB2), // 蓝绿
        highlights = listOf(
            "上线大图预览功能，细节纤毫毕现。",
            "完美适配横屏比例，打破握持姿势限制。",
            "修复已知 Bug，打磨基础体验。"
        )
    ),
    AuraVersionInfo(
        version = "v1.0",
        title = "交互新生",
        date = "2026.02",
        isLatest = false,
        accentColor = Color(0xFF64748B), // 经典石板灰
        highlights = listOf(
            "重构页面基础布局，比例更协调。",
            "底部新增交互按钮，奠定 Aura 操控逻辑。",
            "首次提供使用帮助与基础设置选项。"
        )
    ),
    AuraVersionInfo(
        version = "Beta",
        title = "一切开始的起点",
        date = "2026.01",
        isLatest = false,
        accentColor = Color(0xFFF41203), // 烈火鲜烈红 (Fire Engine Red)
        highlights = listOf(
            "一款专为极客打造的自定义照片墙应用正式诞生。",
            "左滑精准删除，初始支持最多 4 张高定图片载入。",
            "首发即适配沉浸式状态栏功能，打破系统边界。"
        )
    )
)

@Composable
fun AuraVersionTimelineRow(
    item: AuraVersionInfo,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp),
        shape = RoundedCornerShape(16.dp),
        // 1. 边框颜色：始终跟随自身的 accentColor
        border = BorderStroke(
            width = 1.dp,
            color = item.accentColor.copy(alpha = if (item.isLatest) 0.45f else 0.25f)
        ),
        colors = CardDefaults.cardColors(
            // 全版本动态通透：最新版 8% 高亮微透，旧版本 4% 浅色微透（粒子完全穿透无遮挡）
            containerColor = item.accentColor.copy(
                alpha = if (item.isLatest) 0.08f else 0.04f
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 版本标徽
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(item.accentColor.copy(alpha = 0.15f))
                    .border(
                        width = 1.dp,
                        color = item.accentColor.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 9.dp, vertical = 6.dp)
            ) {
                Text(
                    text = item.version,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = item.accentColor,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // 单行主标题
            Text(
                text = item.title,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (LocalIsDarkTheme.current) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// =========================================================================================
// 📊 [主系统状态与版本演进看板：AuraMainDashboardCard]
// 【灵魂三问】：
// 1. 这是什么？
//    - 这是 Aura 21.0 的主系统状态监控与版本全景看板组件。
// 2. 它能干什么？
//    - 汇总展示内存负载、安全锁防护状态、图片总存储容量以及版本演进历史轴；
//    - 配备手势黑洞拦截器（NestedScrollConnection），实现列表顺畅内滚并彻底杜绝手势穿透冲突。
// 3. 怎么调整参数？
//    - 卡片尺寸与内边距：修改 modifier 的 height 与 padding。
//    - 手势滚动隔离：调整 isolateScrollConnection 的消费逻辑。
// =========================================================================================

/**
 * 🌟 [手势黑洞隔离拦截器: rememberIsolateScrollConnection]
 * 子列表优先消费滚动，未消费剩余的位移/惯性在 Post 阶段被完全吸收消费，绝不冒泡传递给外层父容器。
 */
@Composable
fun rememberIsolateScrollConnection(): NestedScrollConnection {
    return remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset = available

            override suspend fun onPostFling(
                consumed: Velocity,
                available: Velocity
            ): Velocity = available
        }
    }
}

@Composable
fun AuraMainDashboardCard(
    onSelectVersion: (AuraVersionInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // 🌟 红区专属：手势黑洞隔离拦截器 (复用通用隔离连接)
    val isolateScrollConnection = rememberIsolateScrollConnection()

    val isDarkTheme = LocalIsDarkTheme.current

    androidx.compose.material3.Surface(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(28.dp),
                spotColor = Color.Black.copy(alpha = if (isDarkTheme) 0.25f else 0.05f),
                ambientColor = Color.Black.copy(alpha = if (isDarkTheme) 0.15f else 0.03f)
            ),
        shape = RoundedCornerShape(28.dp),
        color = if (isDarkTheme) Color(0xFF1E1E1E).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.82f),
        shadowElevation = 0.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (isDarkTheme) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.95f)
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // 1. 顶部固定标题栏 (Pinned Header - 不随列表滚动)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .height(14.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0xFF34C759))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Aura 版本时间线",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1E293B),
                            letterSpacing = 0.5.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isDarkTheme) Color(0xFF334155).copy(alpha = 0.5f) else Color(0xFFF1F5F9))
                            .padding(horizontal = 8.dp, vertical = 3.5.dp)
                    ) {
                        Text(
                            text = "共 ${auraMilestones.size} 个",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                    }
                }

                // 2. 独立版本时间线可滚动列表流 (红区：挂载手势黑洞拦截器)
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .nestedScroll(isolateScrollConnection),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = auraMilestones,
                        key = { it.version },
                        contentType = { "milestone_item" }
                    ) { item ->
                        AuraVersionTimelineRow(
                            item = item,
                            onClick = { onSelectVersion(item) }
                        )
                    }
                }
            }

            // 3. 底部浮动轻量“返回顶部”辅助小按钮 (derivedStateOf 性能守卫：杜绝 120Hz 下高频无效重组)
            val showScrollToTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 1 } }
            androidx.compose.animation.AnimatedVisibility(
                visible = showScrollToTop,
                enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(200)) +
                        androidx.compose.animation.slideInVertically(
                            initialOffsetY = { it / 2 },
                            animationSpec = androidx.compose.animation.core.tween(200)
                        ),
                exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(150)) +
                       androidx.compose.animation.slideOutVertically(
                           targetOffsetY = { it / 2 },
                           animationSpec = androidx.compose.animation.core.tween(150)
                       ),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .shadow(
                            elevation = 6.dp,
                            shape = RoundedCornerShape(20.dp),
                            spotColor = Color.Black.copy(alpha = 0.15f)
                        )
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF0F172A).copy(alpha = 0.88f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                        .clickable {
                            coroutineScope.launch {
                                listState.animateScrollToItem(0)
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "↑ 返回顶部",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun AuraReleaseNotesModal(
    versionInfo: AuraVersionInfo,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val modalScrollConnection = rememberIsolateScrollConnection()

    androidx.compose.material3.Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(420.dp) // 💡 调整此处更改弹窗固定高度（默认 420.dp，与大卡片 1:1 等大重合，保持绝对规整）
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(28.dp),
                spotColor = Color.Black.copy(alpha = 0.25f),
                ambientColor = Color.Black.copy(alpha = 0.12f)
            ),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF0F172A).copy(alpha = 0.96f), // 深色极客暗晶质感
        border = androidx.compose.foundation.BorderStroke(
            width = 1.2.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    versionInfo.accentColor,
                    Color(0xFF00E5FF),
                    Color(0xFF007AFF)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp)
        ) {
            // 🌟 1. 固定头部结构 (Pinned Header)：版本标签 + 主标题 + 霓虹分割线 (绝对锚定，无权重)
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // 顶部状态标签（版本标徽 + 发布时间，极简纯粹，已移除右上角冗余 X 按钮）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(versionInfo.accentColor.copy(alpha = 0.2f))
                            .border(1.dp, versionInfo.accentColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = versionInfo.version,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = versionInfo.accentColor,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "${versionInfo.date} RELEASE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.6f),
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(14.dp)) // 💡 调整此处更改顶部状态与主标题之间的间距

                // 版本主标题
                Text(
                    text = versionInfo.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(10.dp)) // 💡 调整此处更改分割线上方间距（默认 10.dp，确保紧凑贴合主标题）

                // 分割细线
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    versionInfo.accentColor.copy(alpha = 0.6f),
                                    Color.White.copy(alpha = 0.1f)
                                )
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(12.dp)) // 💡 调整此处更改分割线与日志列表间距

            // 🌟 2. 可滚动内容区：更新日志列表强行占用全部剩余空间（weight(1f)），彻底锚定头部位置
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f) // 🌟 核心锚定：占满中间剩余空间，无论日志多长多短，头部位置绝对零偏移
                    .nestedScroll(modalScrollConnection)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                versionInfo.highlights.forEach { note ->
                    Text(
                        text = "•  $note",
                        fontSize = 11.sp,
                        color = Color(0xFFE2E8F0),
                        lineHeight = 15.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp)) // 💡 调整此处更改日志列表与底部确认按钮间距

            // 🌟 3. 底部固定确认关闭按钮
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                versionInfo.accentColor,
                                Color(0xFF007AFF)
                            )
                        )
                    )
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "确认",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

// =========================================================================================
// 💧 [空间 3 专属] Telegram 液态水滴头像吸入摄像头动效组件
// =========================================================================================
@Composable
fun TelegramAvatarHeader(
    scrollState: androidx.compose.foundation.ScrollState,
    onAvatarPositioned: ((Offset, Float) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val collapseRangePx = with(density) { 140.dp.toPx() } // 自适应拉长跑道行程
    val cameraYPx = with(density) { 20.dp.toPx() }
    val cameraRadiusPx = with(density) { 11.dp.toPx() }
    val startYPx = with(density) { 140.dp.toPx() }        // 🌟 下调头像初始纵坐标 (140.dp)，提供充足纵向拉伸距离
    val startRadiusPx = with(density) { 46.dp.toPx() }

    // 归一化折叠进度 [0f, 1f]
    val progress = (scrollState.value / collapseRangePx).coerceIn(0f, 1f)

    // 🌟 制造 Y 轴平移的“物理滞后感” (Damped Movement)：
    // 前中段缓慢移离原点、抵抗上拉（模拟被卡片与重力拉扯），终段加速贴合至摄像头
    val yProgress = progress.pow(1.75f)

    // 动态坐标与尺寸插值
    val currentAvatarY = startYPx + (cameraYPx - startYPx) * yProgress
    val currentRadius = startRadiusPx + (cameraRadiusPx - startRadiusPx) * progress

    // 🌟 重新审视渐黑遮罩 (Blackout) 时机：
    // 在阶段一萌生轻微变黑 (0.20f -> 0.92f)，在 0.64f 延迟吸附瞬间达到 ~66% 浓度，最终融合时 100% 同化
    val blackoutRaw = ((progress - 0.20f) / (0.92f - 0.20f)).coerceIn(0f, 1f)
    val blackoutAlpha = blackoutRaw * blackoutRaw * (3f - 2f * blackoutRaw)

    // 整体渐隐透明度 (progress > 0.96f 时渐隐，与物理黑孔无缝融为一体)
    val overallAlpha = when {
        progress <= 0.96f -> 1f
        progress >= 1.0f -> 0f
        else -> 1f - (progress - 0.96f) / (1.0f - 0.96f)
    }

    // 完善物理弹性反馈：Q 弹自然的物理吸入与回弹曲线
    val snapSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    // 松手磁吸物理回弹 (Snap Behavior)
    LaunchedEffect(scrollState.isScrollInProgress) {
        if (!scrollState.isScrollInProgress) {
            val currentValue = scrollState.value
            if (currentValue in 1 until collapseRangePx.roundToInt()) {
                if (progress < 0.64f) {
                    scrollState.animateScrollTo(0, animationSpec = snapSpring)
                } else {
                    scrollState.animateScrollTo(collapseRangePx.roundToInt(), animationSpec = snapSpring)
                }
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // 🌟 两阶段真实物理状态机 (Two-Stage Fluid Physics)：
        // 临界吸附阈值 snapThreshold = 0.64f（让头像充分靠近至极近距离）
        // 阶段一 (0.05f <= progress < 0.64f)：双向极限引力形变（悬滴与小耳朵靠近、展开并零间隙相切）
        // 阶段二 (0.64f <= progress <= 0.98f)：连续表面张力拉丝（在 0.64f 处以 100% C1 连续性衔接并平滑展宽）
        val snapThreshold = 0.64f

        if (progress in 0.05f..0.98f) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = overallAlpha }
            ) {
                val screenWidthPx = size.width
                val centerX = screenWidthPx / 2f
                val r1 = cameraRadiusPx
                val y1 = cameraYPx
                val r2 = currentRadius
                val y2 = currentAvatarY
                val deltaY = (y2 - y1).coerceAtLeast(1f)

                // 物理接触几何基准：
                val airGap = (deltaY - r1 - r2).coerceAtLeast(0f)
                val contactY = y1 + r1 + airGap * 0.50f // 摄像头与头像正中央的精确物理接触平面
                val w0 = r1 * 0.34f                     // 临界吸附接缝处基准半宽 (~4.76dp)

                if (progress < snapThreshold) {
                    // =================================================================
                    // 💧 阶段一：双向引力形变 (未连接状态，尖端平滑展宽并在 0.64f 达成 0 间隙相切)
                    // =================================================================
                    val stage1Progress = ((progress - 0.05f) / (snapThreshold - 0.05f)).coerceIn(0f, 1f)
                    val stage1Alpha = ((progress - 0.05f) / (0.14f - 0.05f)).coerceIn(0f, 1f)
                    val curvedT = stage1Progress.pow(1.30f) // 物理引力非线性指数拉伸

                    // 尖端展宽因子 (Tip Spread Hermite Smoothstep)：在最后冲刺阶段平滑展宽至 w0
                    val tipSpreadT = ((stage1Progress - 0.60f) / 0.40f).coerceIn(0f, 1f)
                    val smoothTipSpread = tipSpreadT * tipSpreadT * (3f - 2f * tipSpreadT)
                    val tipHalfWidth = w0 * smoothTipSpread

                    // 1px 亚像素微搭接：消除双多边形相切处的光栅化抗锯齿缝隙
                    val contactOverlap = 1f * smoothTipSpread

                    // 1. 摄像头黑孔底部向下延伸的纯黑“悬滴” (Pendant Droplet)
                    // 极限帧 0.64f 精确延伸至 contactY，两端水滴在临界点达成 0 间隙相切
                    val cameraDropLength = airGap * 0.50f * (0.12f + 0.88f * curvedT) + contactOverlap * 0.5f
                    val cameraTipY = y1 + r1 + cameraDropLength
                    val tipSharpness = r1 * 0.25f * (1f - 0.55f * stage1Progress)

                    val cameraPath = Path()
                    // 摄像头上半圆 (顺时针 180° -> 0°)
                    cameraPath.moveTo(centerX - r1, y1)
                    cameraPath.arcTo(
                        rect = Rect(
                            left = centerX - r1,
                            top = y1 - r1,
                            right = centerX + r1,
                            bottom = y1 + r1
                        ),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = false
                    )
                    // 从右侧切向向下延伸、收束为向下的水滴
                    cameraPath.cubicTo(
                        x1 = centerX + r1 * (0.95f - 0.22f * stage1Progress),
                        y1 = y1 + r1 * 0.65f + (cameraTipY - y1 - r1) * 0.25f,
                        x2 = centerX + tipHalfWidth + tipSharpness,
                        y2 = cameraTipY - tipSharpness * 0.25f,
                        x3 = centerX + tipHalfWidth,
                        y3 = cameraTipY
                    )
                    // 尖端底线平滑过渡
                    if (tipHalfWidth > 0.5f) {
                        cameraPath.lineTo(centerX - tipHalfWidth, cameraTipY)
                    } else {
                        cameraPath.lineTo(centerX, cameraTipY)
                    }
                    // 从尖端对称回连至左侧
                    cameraPath.cubicTo(
                        x1 = centerX - tipHalfWidth - tipSharpness,
                        y1 = cameraTipY - tipSharpness * 0.25f,
                        x2 = centerX - r1 * (0.95f - 0.22f * stage1Progress),
                        y2 = y1 + r1 * 0.65f + (cameraTipY - y1 - r1) * 0.25f,
                        x3 = centerX - r1,
                        y3 = y1
                    )
                    cameraPath.close()

                    drawPath(
                        path = cameraPath,
                        color = Color.Black.copy(alpha = stage1Alpha)
                    )

                    // 2. 头像正上方受引力拉扯向上凸起的纯黑“小耳朵/水滴表面” (Upward Bulge)
                    // 极限帧 0.64f 同样精确延伸至 contactY，与上方滴落水滴在 contactY 零缝隙对接
                    val avatarBulgeHeight = airGap * 0.50f * (0.12f + 0.88f * curvedT) + contactOverlap * 0.5f
                    val avatarApexY = y2 - r2 - avatarBulgeHeight
                    val stage1AttachSpread = ((stage1Progress - 0.40f) / 0.60f).coerceIn(0f, 1f)
                    val smoothAttach = stage1AttachSpread * stage1AttachSpread * (3f - 2f * stage1AttachSpread)
                    val bulgeBaseRadius = r1 * (1.05f + 0.40f * smoothAttach)
                    val baseOffsetY = r2 - sqrt((r2 * r2 - bulgeBaseRadius * bulgeBaseRadius).coerceAtLeast(0f))
                    val baseAttachY = y2 - r2 + baseOffsetY
                    val earSharpness = bulgeBaseRadius * 0.28f * (1f - 0.50f * stage1Progress)

                    val avatarBulgePath = Path()
                    avatarBulgePath.moveTo(centerX + bulgeBaseRadius, baseAttachY)
                    // 从右侧基座向上隆起为向上的小耳朵凸起
                    avatarBulgePath.cubicTo(
                        x1 = centerX + bulgeBaseRadius * (0.90f - 0.15f * stage1Progress),
                        y1 = y2 - r2 - (y2 - r2 - avatarApexY) * 0.35f,
                        x2 = centerX + tipHalfWidth + earSharpness,
                        y2 = avatarApexY + earSharpness * 0.25f,
                        x3 = centerX + tipHalfWidth,
                        y3 = avatarApexY
                    )
                    // 耳朵顶线平滑过渡
                    if (tipHalfWidth > 0.5f) {
                        avatarBulgePath.lineTo(centerX - tipHalfWidth, avatarApexY)
                    } else {
                        avatarBulgePath.lineTo(centerX, avatarApexY)
                    }
                    // 从耳朵顶点对称滑向左侧基座
                    avatarBulgePath.cubicTo(
                        x1 = centerX - tipHalfWidth - earSharpness,
                        y1 = avatarApexY + earSharpness * 0.25f,
                        x2 = centerX - bulgeBaseRadius * (0.90f - 0.15f * stage1Progress),
                        y2 = y2 - r2 - (y2 - r2 - avatarApexY) * 0.35f,
                        x3 = centerX - bulgeBaseRadius,
                        y3 = baseAttachY
                    )
                    // 闭合在头像球体内部
                    avatarBulgePath.lineTo(centerX, y2)
                    avatarBulgePath.close()

                    drawPath(
                        path = avatarBulgePath,
                        color = Color.Black.copy(alpha = stage1Alpha)
                    )

                } else {
                    // =================================================================
                    // 🌊 阶段二：表面张力贯通拉丝 (在 0.64f 处以 100% C1 连续性衔接并平滑展宽)
                    // =================================================================
                    val stage2Progress = ((progress - snapThreshold) / (0.98f - snapThreshold)).coerceIn(0f, 1f)
                    val smoothNeck = stage2Progress * stage2Progress * (3f - 2f * stage2Progress)
                    val bridgeAlpha = if (progress > 0.95f) ((0.98f - progress) / (0.98f - 0.95f)).coerceIn(0f, 1f) else 1f

                    // 临界承接：在 0.64f 瞬间脖颈宽度精准为 w0，随后随 smoothNeck 平滑展宽至 r1
                    val baseNeck = w0 + (r1 - w0) * smoothNeck

                    // 基座承接：在 0.64f 瞬间头像附着点精准为 r1 * 1.45f，随后平滑延展至 r2 (赤道)
                    val initialAttachRadius = r1 * 1.45f
                    val currentAttachRadius = initialAttachRadius + (r2 - initialAttachRadius) * smoothNeck
                    val attachOffsetY = r2 - sqrt((r2 * r2 - currentAttachRadius * currentAttachRadius).coerceAtLeast(0f))
                    val attachY = y2 - r2 + attachOffsetY

                    val stage2TipSharpness = r1 * 0.25f * 0.45f * (1f - 0.50f * smoothNeck)
                    val stage2EarSharpness = initialAttachRadius * 0.14f * (1f - 0.50f * smoothNeck)

                    val connectedPath = Path()

                    // 顶部摄像头圆弧（顺时针 180° -> 0°）
                    connectedPath.moveTo(centerX - r1, y1)
                    connectedPath.arcTo(
                        rect = Rect(
                            left = centerX - r1,
                            top = y1 - r1,
                            right = centerX + r1,
                            bottom = y1 + r1
                        ),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 180f,
                        forceMoveTo = false
                    )

                    // 右侧上半段：从摄像头顺畅滑入中央颈部 (contactY)
                    connectedPath.cubicTo(
                        x1 = centerX + r1 * (0.95f - 0.22f),
                        y1 = y1 + r1 * 0.65f + (contactY - y1 - r1) * 0.25f,
                        x2 = centerX + baseNeck + stage2TipSharpness,
                        y2 = contactY - stage2TipSharpness * 0.25f,
                        x3 = centerX + baseNeck,
                        y3 = contactY
                    )

                    // 右侧下半段：从中央颈部 (contactY) 顺畅延展至头像附着点
                    connectedPath.cubicTo(
                        x1 = centerX + baseNeck + stage2EarSharpness,
                        y1 = contactY + stage2EarSharpness * 0.25f,
                        x2 = centerX + currentAttachRadius * (0.90f - 0.15f),
                        y2 = y2 - r2 - (y2 - r2 - contactY) * 0.35f,
                        x3 = centerX + currentAttachRadius,
                        y3 = attachY
                    )

                    // 头像圆弧部分：从 attachY 顺时针环绕底部到左侧对称附着点
                    val attachAngleRad = kotlin.math.asin(((attachY - y2) / r2).coerceIn(-1f, 1f))
                    val attachAngleDeg = attachAngleRad * (180f / kotlin.math.PI.toFloat())
                    val sweepAngle = 180f - 2f * attachAngleDeg

                    connectedPath.arcTo(
                        rect = Rect(
                            left = centerX - r2,
                            top = y2 - r2,
                            right = centerX + r2,
                            bottom = y2 + r2
                        ),
                        startAngleDegrees = attachAngleDeg,
                        sweepAngleDegrees = sweepAngle,
                        forceMoveTo = false
                    )

                    // 左侧下半段：从左侧附着点回连至中央颈部
                    connectedPath.cubicTo(
                        x1 = centerX - currentAttachRadius * (0.90f - 0.15f),
                        y1 = y2 - r2 - (y2 - r2 - contactY) * 0.35f,
                        x2 = centerX - baseNeck - stage2EarSharpness,
                        y2 = contactY + stage2EarSharpness * 0.25f,
                        x3 = centerX - baseNeck,
                        y3 = contactY
                    )

                    // 左侧上半段：从中央颈部回连至顶部摄像头圆弧左端
                    connectedPath.cubicTo(
                        x1 = centerX - baseNeck - stage2TipSharpness,
                        y1 = contactY - stage2TipSharpness * 0.25f,
                        x2 = centerX - r1 * (0.95f - 0.22f),
                        y2 = y1 + r1 * 0.65f + (contactY - y1 - r1) * 0.25f,
                        x3 = centerX - r1,
                        y3 = y1
                    )

                    connectedPath.close()

                    drawPath(
                        path = connectedPath,
                        color = Color.Black.copy(alpha = bridgeAlpha)
                    )
                }
            }
        }

        // 2. 顶层：圆形头像及渐黑遮罩
        val currentAvatarYDp = with(density) { currentAvatarY.toDp() }
        val currentRadiusDp = with(density) { currentRadius.toDp() }
        val currentDiameterDp = currentRadiusDp * 2
        val avatarTopDp = currentAvatarYDp - currentRadiusDp

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = avatarTopDp)
                .size(currentDiameterDp)
                .graphicsLayer { alpha = overallAlpha }
                .clip(CircleShape)
                .onGloballyPositioned { coordinates ->
                    if (coordinates.isAttached) {
                        val bounds = coordinates.boundsInRoot()
                        // 🌟 严格仅由圆形头像自身上报真实视觉中心与物理半径，杜绝任何二次扣减导致的悬浮偏移
                        onAvatarPositioned?.invoke(bounds.center, bounds.width / 2f)
                    }
                }
        ) {
            Image(
                painter = painterResource(id = R.drawable.avatar),
                contentDescription = "Telegram Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            if (blackoutAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = blackoutAlpha))
                )
            }
        }
    }
}

// =========================================================================================
// 🌿 [冷启动开屏动画：AuraFourLeafSplashOverlay]
// 【1:1 复刻 Google AI Edge Gallery 轨道公转与螺旋收束节奏 + 纯净 Aura 水滴叶片轮廓】
// - 阶段一 (0ms -> 380ms)：4 片叶子顺时针 55ms 错峰弹性绽放 (spring 0.62f, 420f) + 向心聚拢 + 舒展
// - 阶段二 (240ms + i*45ms，680ms)：带 45ms 顺时针相位差的独立轨道公转 180° + 柔和呼吸摆动 (±8°)
// - 阶段三 (880ms + i*45ms -> 1160ms)：顺时针错峰螺旋向心收束至 0.dp，同步缩放归 0f 并末段淡出
// - 阶段四 (1000ms -> 1340ms)：100% 不透明底板淡出并驱动主界面上浮渐显，完成后彻底卸载遮罩
// =========================================================================================

// 裁剪移除原图 M390,1031 附近隐藏于 "a" 底部的弯曲细柄，平滑闭合为纯净一端圆润一端收尖的 Aura 水滴叶形
private const val AURA_SPLASH_LEAF_PATH_DATA =
    "M374.1,1072.3C378.6,1078.5 381.7,1085.2 385,1092C385.9,1093.9 386.9,1095.7 387.8,1097.6C405.9,1133.1 417.9,1171.9 411,1212C410.9,1212.6 410.9,1212.6 410.4,1215.4C405.5,1240.7 392.9,1264.9 377,1285C376.3,1285 375.7,1285 375,1285C374.9,1285.3 374.9,1285.3 374.3,1286.6C372.5,1289.8 370.5,1292.3 368,1295C367.3,1295 366.7,1295 366,1295C365.9,1295.3 365.9,1295.3 365.2,1296.8C364,1299.1 362.7,1300.6 360.8,1302.4C360.2,1303.1 359.5,1303.7 358.9,1304.3C358.2,1305 357.6,1305.6 356.9,1306.3C356.2,1307 355.5,1307.7 354.8,1308.4C317.9,1344.6 270.5,1369.1 222.8,1387.9C220.3,1388.9 217.8,1389.9 215.3,1391C214.9,1391.1 214.9,1391.1 213.2,1391.8C211.5,1392.6 209.7,1393.3 208,1394C204.7,1395.1 202.4,1395.6 199,1395C196,1391.7 194.1,1388.5 192.4,1384.3C192,1383.2 191.6,1382.2 191.1,1381C190.6,1379.9 190.2,1378.7 189.7,1377.5C189.2,1376.3 188.7,1375.1 188.2,1373.8C184.1,1363.4 180.2,1352.8 177,1342C176.7,1341.1 176.5,1340.3 176.2,1339.4C172.5,1326.9 170,1314.2 167.7,1301.3C167.6,1301 167.6,1301 167.3,1299.1C164.8,1284.9 163.8,1271 163.9,1256.6C163.9,1254.1 163.9,1251.6 163.9,1249.1C163.8,1198.1 180.2,1149.1 214.9,1111.3C217,1109 217,1109 218.9,1106.5C221.2,1103.8 223.5,1101.8 226.3,1099.6C229.5,1097 232.7,1094.4 235.7,1091.6C240.2,1087.7 245,1084.5 250.1,1081.4C251.1,1080.9 252,1080.3 252.9,1079.7C260.1,1075.4 267.1,1071.9 275,1069C276.3,1068.5 277.6,1068 279,1067.5C299,1059.9 318.7,1058 339.9,1057.4C341.2,1057.4 342.4,1057.3 343.7,1057.3C344.9,1057.3 346,1057.2 347.2,1057.2C358,1057 368,1062 374.1,1072.3Z"

private val AURA_SPLASH_LEAF_COLORS = listOf(
    Color(0xFFEA4335), // 左上叶：珊瑚红
    Color(0xFF4285F4), // 右上叶：晴空蓝
    Color(0xFF34A853), // 右下叶：翡翠绿
    Color(0xFFFBBC05)  // 左下叶：暖阳黄
)

private val AURA_SPLASH_BASE_ANGLES = floatArrayOf(-135f, -45f, 45f, 135f)

@Composable
private fun AuraFourLeafSplashOverlay(
    isDarkTheme: Boolean,
    onRevealProgressChange: (Float) -> Unit,
    onFinished: () -> Unit
) {
    val latestOnRevealProgressChange by rememberUpdatedState(onRevealProgressChange)
    val latestOnFinished by rememberUpdatedState(onFinished)

    val leafPops = remember { List(4) { Animatable(0f) } }
    val leafOrbits = remember { List(4) { Animatable(0f) } }
    val leafCollapses = remember { List(4) { Animatable(0f) } }
    val overlayAlpha = remember { Animatable(1f) }
    val revealAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            val stage1Jobs = List(4) { index ->
                launch {
                    if (index > 0) delay(index * 55L)
                    leafPops[index].animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = 0.62f,
                            stiffness = 420f
                        )
                    )
                }
            }

            val stage2Jobs = List(4) { index ->
                launch {
                    delay(240L + index * 45L)
                    leafOrbits[index].animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = 680,
                            easing = CubicBezierEasing(0.35f, 0.0f, 0.20f, 1.0f)
                        )
                    )
                }
            }

            val stage3Jobs = List(4) { index ->
                launch {
                    delay(880L + index * 45L)
                    leafCollapses[index].animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = 145,
                            easing = FastOutLinearInEasing
                        )
                    )
                }
            }

            val stage4BgJob = launch {
                delay(1000L)
                overlayAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = 320,
                        easing = FastOutSlowInEasing
                    )
                )
            }

            val stage4RevealJob = launch {
                delay(1000L)
                revealAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 340,
                        easing = FastOutSlowInEasing
                    )
                ) {
                    latestOnRevealProgressChange(value)
                }
            }

            (stage1Jobs + stage2Jobs + stage3Jobs + listOf(
                stage4BgJob,
                stage4RevealJob
            )).joinAll()
        }
        latestOnRevealProgressChange(1f)
        latestOnFinished()
    }

    val backgroundColor = if (isDarkTheme) Color(0xFF0F172A) else Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(30f)
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(108.dp)
                .drawWithCache {
                    val canvasCenter = Offset(size.width * 0.5f, size.height * 0.5f)
                    val leafLengthPx = 52.dp.toPx()
                    val restOrbitRadiusPx = 33.dp.toPx()
                    val radialEntryOffsetPx = 6.dp.toPx()
                    val breatheRadiusOffsetPx = 2.dp.toPx()
                    val degToRad = (PI / 180.0).toFloat()

                    val leafPath = PathParser().parsePathString(AURA_SPLASH_LEAF_PATH_DATA).toPath()
                    val rawBounds = leafPath.getBounds()
                    val androidLeafPath = leafPath.asAndroidPath()
                    val rotateMatrix = android.graphics.Matrix().apply {
                        postTranslate(-rawBounds.center.x, -rawBounds.center.y)
                        // 纯净叶片尖端 (199,1395) 朝向左下 (~116°)，旋转 -116° 使叶尖精确朝向本地 +X (0°)
                        postRotate(-116f)
                    }
                    androidLeafPath.transform(rotateMatrix)

                    val rotBounds = leafPath.getBounds()
                    val normScale = leafLengthPx / rotBounds.width.coerceAtLeast(1f)
                    val fitMatrix = android.graphics.Matrix().apply {
                        postTranslate(-rotBounds.center.x, -rotBounds.center.y)
                        postScale(normScale, normScale)
                    }
                    androidLeafPath.transform(fitMatrix)

                    onDrawBehind {
                        for (i in 0 until 4) {
                            val pop = leafPops[i].value
                            val collapse = leafCollapses[i].value
                            if (pop <= 0.001f || collapse >= 0.999f) continue

                            val orbit = leafOrbits[i].value
                            val thetaDeg = AURA_SPLASH_BASE_ANGLES[i] + orbit * 180f + collapse * 55f
                            val thetaRad = thetaDeg * degToRad

                            val baseRadius = restOrbitRadiusPx +
                                (1f - pop) * radialEntryOffsetPx +
                                breatheRadiusOffsetPx * sin(PI.toFloat() * orbit)
                            val currentRadius = baseRadius * (1f - collapse)

                            val lx = canvasCenter.x + currentRadius * cos(thetaRad)
                            val ly = canvasCenter.y + currentRadius * sin(thetaRad)

                            val leafScale = (pop * (1f - collapse)).coerceAtLeast(0f)
                            if (leafScale <= 0.001f) continue

                            val popAlpha = (pop / 0.25f).coerceIn(0f, 1f)
                            val tailFadeOut = 1f - ((collapse - 0.55f) / 0.45f).coerceIn(0f, 1f)
                            val leafAlpha = popAlpha * tailFadeOut
                            if (leafAlpha <= 0.001f) continue

                            val unfoldAngle = (1f - pop) * -22f
                            val swayAngle = 8f * sin(PI.toFloat() * orbit)
                            val leafRotation = thetaDeg + 180f + unfoldAngle + swayAngle

                            withTransform({
                                translate(left = lx, top = ly)
                                rotate(degrees = leafRotation, pivot = Offset.Zero)
                                scale(scaleX = leafScale, scaleY = leafScale, pivot = Offset.Zero)
                            }) {
                                drawPath(
                                    path = leafPath,
                                    color = AURA_SPLASH_LEAF_COLORS[i],
                                    alpha = leafAlpha
                                )
                            }
                        }
                    }
                }
        )
    }
}
