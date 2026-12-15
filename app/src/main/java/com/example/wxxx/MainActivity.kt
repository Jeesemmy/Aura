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
 * 4. 实体画框展示流与底栏安全留白适配（已移除边缘渐变遮罩）
 * 5. 光感浮岛首屏公告弹窗
 * 6. Z 轴 9f 物理隔离防穿模白盾（彻底解决跨页面切换闪烁穿模）
 * 7. 液态玻璃灵动悬浮底栏 ExpandableFab 与独立添加按钮 LiquidHomePlusCapsule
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
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.MutableTransitionState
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
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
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
import com.example.wxxx.ui.theme.GoogleSansFontFamily
import com.example.wxxx.ui.theme.LocalIsDarkTheme
import com.example.wxxx.ui.theme.ThemeRevealContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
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
import kotlin.math.roundToInt
import kotlin.math.sin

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
//      * PHOTO_COUNT_KEY: 主页画框数量（1 - 10 动态调整，默认 7）
// 3. 怎么调整参数？
//    - 若需增加新的持久化字段：使用 stringPreferencesKey() / booleanPreferencesKey() / intPreferencesKey() 声明新 Key。
// =========================================================================================
val Context.dataStore by preferencesDataStore(name = "photo_settings")
val SAVED_URIS_KEY = stringPreferencesKey("saved_uris")
val BIOMETRIC_LOCK_KEY = booleanPreferencesKey("biometric_lock_enabled") // 生物识别锁开关（在 onCreate 阶段同步预读以避免冷启动首帧泄露）
private val BIOMETRIC_LOCK_TIMEOUT_KEY = intPreferencesKey("biometric_lock_timeout")

// 💡 [v23.0 首页最新公告清单]：在此处直接填入具体更新文案即可自动渲染展示（预留 5 个占位槽位）
private val v23AnnouncementItems = listOf(
    //公告文案位置
    "更换了新的应用图标。",
    "现在可以登录你的专属账号了，推荐使用 Gmail 和 outlook 邮箱。",
    "新增了许多限定勋章，去版本时间线中找找口令吧。",
    "引入了预测性返回动画，提升页面视觉效果。",
    "圣诞节快乐！"
)
private val PHOTO_COUNT_KEY = stringPreferencesKey("photo_count") // 存储图框数量（1-10）
val KEY_APP_THEME_MODE = intPreferencesKey("key_app_theme_mode")

const val MAX_FRAME_COUNT = 10 // 🌟 全局最大图框展示数量统一规范常量

// 左滑删除的状态枚举：Settled(静止/复位) | Dismissed(滑出删除)
enum class DragValue { Settled, Dismissed }

// 公告弹窗三态节日皮肤枚举：默认 | 圣诞节（12.14–12.29） | 跨年夜（12.30–12.31）
private enum class AnnouncementHolidaySkin { DEFAULT, CHRISTMAS, NEW_YEAR_EVE }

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
        // 启用 Android 12+ 系统冷启动闪屏页，零延迟交接 Compose 治愈蓝脸「破晓探头 · 笔触苏醒」开屏动效；
        // 日间底色 #FFFFFF / 夜间底色 #0F1216 与系统 Theme.App.Starting 无缝衔接，首帧就绪后立即移交舞台
        installSplashScreen().setKeepOnScreenCondition { !isInitReady }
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
        applyPreferredHighRefreshRate()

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

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyPreferredHighRefreshRate()
        }
    }

    /** 在匹配当前物理分辨率的前提下挑选最高刷新率显示模式并锁定至窗口，防止手势返回或切后台恢复后被 OEM 降频 */
    private fun applyPreferredHighRefreshRate() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
        val activeDisplay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display
        } else {
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay
        }
        val currentMode = activeDisplay?.mode
        val modes = activeDisplay?.supportedModes ?: emptyArray()
        val matchedModes = if (currentMode != null) {
            modes.filter {
                (it.physicalWidth == currentMode.physicalWidth && it.physicalHeight == currentMode.physicalHeight) ||
                    (it.physicalWidth == currentMode.physicalHeight && it.physicalHeight == currentMode.physicalWidth)
            }
        } else {
            emptyList()
        }
        val maxMode = (matchedModes.ifEmpty { modes.toList() }).maxByOrNull { it.refreshRate }
        maxMode?.let {
            val params = window.attributes
            if (params.preferredDisplayModeId != it.modeId) {
                params.preferredDisplayModeId = it.modeId
                window.attributes = params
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
    val scope = rememberCoroutineScope()// 协程作用域，用于执行异步任务（如存数据、播动画）
    val activity = context as? FragmentActivity

    var isLocked by rememberSaveable { mutableStateOf(initialLocked) } // 🛡️ 严格约束：由首帧同步预读及 DataStore 开关真实状态驱动
    var backgroundTimestamp by rememberSaveable { mutableLongStateOf(0L) }
    var biometricPromptTrigger by remember { mutableLongStateOf(0L) }
    var needsPromptOnResume by rememberSaveable { mutableStateOf(false) } // 🌟 记录切后台导致弹窗被系统取消的补偿标记
    var isTotpLockEnabled by remember { mutableStateOf(AuraTotpManager.isTotpLockEnabled(context)) }
    // 🌟 开屏遮罩与揭示进度使用 rememberSaveable 持久化，防止 Activity 配置变更或后台回收重建时重复播放开屏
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
    var selectedAuraVersion by remember { mutableStateOf<AuraVersionInfo?>(null) } // 🌟 Tab 3 版本时间线二级详情页选中项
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
            selectedAuraVersion = null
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
            selectedAuraVersion = null
            editingMemorialCard = null
            MainActivity.openMemorialTabSignal = false
            hostActivity?.intent?.removeExtra("EXTRA_OPEN_MEMORIAL_TAB")
        }
    }
    var showSortDialog by remember { mutableStateOf(false) } // 🌟 新增：控制独立排序弹窗的显示与隐藏
    var homeOverlayUnderlayFraction by remember { mutableFloatStateOf(0f) }
    val memorialUnderlayFraction = remember { mutableFloatStateOf(0f) }
    var timelineUnderlayFraction by remember { mutableFloatStateOf(0f) }
    var showAnnouncementDialog by rememberSaveable { mutableStateOf(false) }
    var hasDismissedAnnouncementInSession by rememberSaveable { mutableStateOf(false) }
    var hasCheckedAnnouncement by rememberSaveable { mutableStateOf(false) }
    var previewUri by rememberSaveable { mutableStateOf<Uri?>(null) }// 用于大图预览，如果非空就弹起全屏大图
    var titleVisible by remember { mutableStateOf(false) }

    // ----------------------------------------------------------------------
    // 📜 [列表滑动联动动画与防死锁状态机]
    // 注：showAlarmDialog / alarmLazyListState / isAlarmScrollingUp 为早期“闹钟”入口沿用的历史命名，
    // 实际均对应 Tab 3（杂志特刊版本时间线）的显隐状态、列表滚动状态与底栏联动方向。
    // 监听滚轮状态，控制顶部标题和底部胶囊的自动隐藏/浮现：
    // 1. 动态双向追踪：下滑时平滑收起底栏（主页含 + 胶囊为 +160.dp，其余 Tab 为 +100.dp），上滑时优雅回显（0.dp）；
    // 2. 防死锁自动复位规则：
    //    - 任意 Tab 切换时（onHomeClick/onTab2Click/onAlarmClick/onSettingsClick），强制将对应 Tab 的滚动显隐状态重置为 true（必定唤醒可见）；
    //    - 设置二级页面返回（isSettingsSubScreenOpen 由 true 变为 false）时，强制重置 isSettingsScrollingUp = true；
    //    - 当发生照片删除或列表处于顶部导致 !canScrollBackward（无法继续向上滑动触发恢复）时，强制重置为 true，彻底消除“隐藏后无法唤醒”的死锁问题。
    // ----------------------------------------------------------------------
    val lazyListState = rememberLazyListState()
    val helpScrollState = rememberScrollState()
    val settingsLazyListState = rememberLazyListState()
    val alarmLazyListState = rememberLazyListState()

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
    LaunchedEffect(alarmLazyListState, showAlarmDialog) {
        if (showAlarmDialog) {
            isAlarmScrollingUp = true
        }
        var previousIndex = alarmLazyListState.firstVisibleItemIndex
        var previousScrollOffset = alarmLazyListState.firstVisibleItemScrollOffset
        snapshotFlow {
            Triple(
                alarmLazyListState.firstVisibleItemIndex,
                alarmLazyListState.firstVisibleItemScrollOffset,
                alarmLazyListState.canScrollBackward
            )
        }.collect { (currentIndex, currentOffset, canScrollBack) ->
            if (!canScrollBack || (currentIndex == 0 && currentOffset == 0)) {
                isAlarmScrollingUp = true
            } else if (currentIndex != previousIndex) {
                isAlarmScrollingUp = currentIndex < previousIndex
            } else if (kotlin.math.abs(currentOffset - previousScrollOffset) > 4) {
                isAlarmScrollingUp = currentOffset < previousScrollOffset
            }
            previousIndex = currentIndex
            previousScrollOffset = currentOffset
        }
    }

    // 🌟 版本详情二级页返回强制复位：确保返回时间线列表时底栏可靠唤醒
    LaunchedEffect(selectedAuraVersion) {
        if (selectedAuraVersion == null) {
            isAlarmScrollingUp = true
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

    val isNavAutoHideEnabled by remember(context) { navBarAutoHideFlow(context) }.collectAsState(
        initial = if (ExperimentalPrefsCache.isHydrated) ExperimentalPrefsCache.isNavAutoHideEnabled else false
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
        showAlarmDialog && selectedAuraVersion != null -> "timeline_detail" // Tab 3 版本详情二级全屏页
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
    val showBottomBar = (currentRoute in topLevelRoutes) && !isImeVisible && hasCheckedAnnouncement && !showAnnouncementDialog && !showSortDialog && !isLocked
    // 🌟 开屏阶段四错峰揭幕：底栏主胶囊在 0.35f 率先滑入，主页 `+` 胶囊在 0.50f 滞后 15% 衔接升起
    val isNavSplashRevealed = !showSplashOverlay || splashRevealProgress > 0.35f
    val isPlusSplashRevealed = !showSplashOverlay || splashRevealProgress > 0.50f
    // 首页实际可见活跃态：仅当处于 home 路由且无开屏/公告/应用锁/排序全屏页遮挡时驱动底层无限循环动画（二级页面视差进度由 homeOverlayUnderlayFraction 独立驱动）
    val isHomeActive = (currentRoute == "home") && !showSplashOverlay && !showAnnouncementDialog && !isLocked && !showSortDialog
    val bottomBarOffset by animateDpAsState(
        targetValue = when {
            !isNavAutoHideEnabled || isScrollingUp -> 0.dp
            currentRoute == "home" && showBottomBar -> 160.dp
            else -> 100.dp
        },
        animationSpec = tween(durationMillis = 300),
        label = "BottomBar"
    )
    val bottomBarTransitionState = remember { MutableTransitionState(showBottomBar && isNavSplashRevealed) }
    bottomBarTransitionState.targetState = showBottomBar && isNavSplashRevealed
    // 🌟 离屏背景采样省电门控：仅当底栏处于入场/驻留可见且未被自动隐藏完全推离屏幕时录制背景，上浮前即刻恢复采样
    val hideCaptureThreshold = if (currentRoute == "home") 145.dp else 95.dp
    val isLiquidBackdropCaptureEnabled by remember(isNavAutoHideEnabled, isScrollingUp, hideCaptureThreshold) {
        derivedStateOf {
            val isTransitionVisible = bottomBarTransitionState.currentState || bottomBarTransitionState.targetState
            val isAutoHiddenOffscreen = isNavAutoHideEnabled && !isScrollingUp && bottomBarOffset >= hideCaptureThreshold
            isTransitionVisible && !isAutoHiddenOffscreen
        }
    }

    // ----------------------------------------------------------------------
    // 💾 [数据持久化存取]
    // ----------------------------------------------------------------------
    // 保存排序后的图片地址到手机本地存储
    val saveUrisToDisk = {
        scope.launch {
            // 🛡️ 核心微调：按照拖动后的【视觉顺序 itemOrder】重新组合数据并存储
            val data = itemOrder.map { selectedImageUris.getOrNull(it)?.toString() ?: "" }.joinToString("|")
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

    // 🌟 每次冷启动强制弹出公告 + 同会话防重建/锁屏恢复保护：
    // - 每次冷启动严格等待开屏遮罩完全退场卸载（!showSplashOverlay）且未被应用锁遮挡后，
    //   轻量延迟 80ms 待主页首帧与缩放位移落稳再触发公告，彻底避免开屏残影与公告卡片同屏重叠；
    // - 使用 rememberSaveable 记录当前会话是否已手动关闭，关闭后同会话内不再重复弹出，解锁后无缝挂载 AuraEmptySignatureCanvas。
    val isSplashFullyDismissed = !showSplashOverlay
    LaunchedEffect(
        isLocked,
        isSplashFullyDismissed,
        hasDismissedAnnouncementInSession,
        hasCheckedAnnouncement
    ) {
        if (!isLocked && isSplashFullyDismissed && !hasCheckedAnnouncement) {
            delay(80L)
            hasCheckedAnnouncement = true
            if (!hasDismissedAnnouncementInSession) {
                showAnnouncementDialog = true
            }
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
                var failedCount = 0
                var hasAnySaved = false
                for ((slot, sourceUri) in slotAssignments) {
                    val sandboxUri = saveImageToSandbox(context, sourceUri, slot)
                    if (sandboxUri != null) {
                        // 仅当新图成功落盘后，再安全清理原槽位旧沙盒文件，防止失败时误删原图
                        val oldUri = selectedImageUris.getOrNull(slot)
                        if (oldUri != null && oldUri != sandboxUri && oldUri.scheme == "file") {
                            try {
                                File(oldUri.path ?: "").delete()
                            } catch (_: Exception) {}
                        }
                        selectedImageUris[slot] = sandboxUri
                        hasAnySaved = true
                    } else {
                        failedCount++
                    }
                }

                if (failedCount > 0) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            context,
                            if (hasAnySaved) "部分图片保存失败，请重试" else "图片保存失败，请重试",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                if (hasAnySaved) {
                    saveUrisToDisk()
                }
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
    // - 清晨/早晨 (06:00 ~ 11:59)："早上好"，对应晨曦柔和光晕 (morningColor)
    // - 正午/午间 (12:00 ~ 13:59)："中午好"，对应晴空明亮光晕 (noonColor)
    // - 午后/傍晚 (14:00 ~ 18:59)："下午好"，对应落日余晖光晕 (afternoonColor)
    // - 静夜/深夜 (19:00 ~ 次日 05:59)："晚上好"，对应静谧星夜光晕 (nightColor)
    // ----------------------------------------------------------------------
    var hour by remember { mutableIntStateOf(java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) }

    val greetingText = when (hour) {
        in 6..11 -> "早上好"   // 早晨时段 (06:00 ~ 11:59)
        in 12..13 -> "中午好"  // 午间时段 (12:00 ~ 13:59)
        in 14..18 -> "下午好"  // 下午时段 (14:00 ~ 18:59)
        else -> "晚上好"       // 夜间时段 (19:00 ~ 次日 05:59)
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
    LaunchedEffect(experimentalState) {
        experimentalState?.let { prefs ->
            ExperimentalPrefsCache.hydrateFrom(context, prefs)
        }
    }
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
    val latestBiometricLockEnabled by rememberUpdatedState(isBiometricLockEnabled)
    val latestTimeoutMinutes by rememberUpdatedState(timeoutMinutes)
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
                    val biometricEnabledNow = latestBiometricLockEnabled
                    val timeoutMinutesNow = latestTimeoutMinutes
                    val isAnyLock = biometricEnabledNow || isTotpLockEnabled
                    if (!isBiometricPromptActive && backgroundTimestamp > 0L && isAnyLock) {
                        // 短路判断：如果 timeoutMinutes == 0（即选择了立即锁定），则无视后台驻留时间差，返回前台 100% 立即触发锁定
                        val shouldLock = if (timeoutMinutesNow == 0) {
                            true
                        } else {
                            val elapsedMillis = SystemClock.elapsedRealtime() - backgroundTimestamp
                            val timeoutMillis = timeoutMinutesNow * 60 * 1000L
                            elapsedMillis >= timeoutMillis
                        }

                        if (shouldLock) {
                            isLocked = true
                            isSettingsOpen = false
                            isSettingsSubScreenOpen = false
                            previewUri = null
                            showHelpDialog = false
                            editingMemorialCard = null
                            showAlarmDialog = false
                            selectedAuraVersion = null
                            showSortDialog = false
                            showAnnouncementDialog = false
                            if (!hasDismissedAnnouncementInSession) {
                                hasCheckedAnnouncement = false
                            }
                            if (biometricEnabledNow) {
                                biometricPromptTrigger = SystemClock.elapsedRealtime()
                            }
                        }
                    }
                    backgroundTimestamp = 0L
                    // 无论外部设置/弹窗是否触发 ON_STOP，返回前台后统一复位一次性豁免标记，防止后续切后台永久绕过锁屏
                    MainActivity.skipNextBackgroundLock = false

                    // 🌟 前后台切回弹窗补偿：若功能开启且仍处于锁定状态且由于切后台被系统取消，自动触发补弹，消除“多点一次屏幕”
                    if (biometricEnabledNow && isLocked && !isBiometricPromptActive && needsPromptOnResume) {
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
            .background(if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA))
    ) {
        // 🌟 视觉定格与丝滑展开：锁定态不露痕迹；解锁瞬间主页从 0.96 微缩状态优雅浮现展开
        if (!isAnyLockActive || effectiveOverlayAlpha < 1f) {
            Scaffold(
                // 🌟 主页入场与 2.35s 开屏退场衔接：
                // - 阶段四（1900ms ~ 2350ms）由 splashRevealProgress 同步驱动主画布缩放/透明/上浮揭示；
                // - 有未读公告路径：0.70f 尾声弹出公告，确认关闭后立即解锁空态签名；
                // - 无公告（已读）路径：2.35s 开屏卸载后零等待直通手写签名。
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
                containerColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA),
                floatingActionButtonPosition = FabPosition.Center,
                // =========================================================================================
                // 💊 [底部悬浮导航栏动态入场/离场系统 - AnimatedVisibility & Z 轴 20f 制空权]
                // 【灵魂三问】：
                // 1. 这是什么？
                //    - 这是 Aura 21.0 底部悬浮灵动导航栏的入场、离场动效与最高 Z 轴层级保障容器。
                // 2. 它能干什么？
                //    - 监听 showBottomBar 与 isNavSplashRevealed（splashRevealProgress > 0.35f）状态，在主 Tab 切换时以 260ms 垂直滑入 + 220ms 淡入显现；
                //    - 进入二级全屏页面或弹出公告时，通过 160ms slideOutVertically 向下滑出屏幕并淡出消失；
                //    - 软键盘 (IME) 弹出时自动平滑避让隐藏，键盘收起时优雅回弹恢复；
                //    - 严守全局 Z 轴层级设计（全屏锁定遮罩 zIndex(999f) > 排序全屏页 zIndex(25f) > 底部导航栏 zIndex(20f) > 二级子页面 zIndex(10f..12f) > 防穿模白盾 zIndex(9f)），杜绝层级错乱与穿模。
                // 3. 怎么调整参数？
                //    - 若需调整底栏滑入滑出速度：修改 tween(durationMillis = 260 / 160, easing = FastOutSlowInEasing)。
                //    - 若需调整滑出方向或初末偏移量：修改 initialOffsetY / targetOffsetY 的 Lambda 返回值。
                //    - 必须严守 zIndex 层级铁律，切勿调小。
                // =========================================================================================
                floatingActionButton = {
                    androidx.compose.animation.AnimatedVisibility(
                        visibleState = bottomBarTransitionState,
                        modifier = Modifier.zIndex(20f), // 💡 调整此处更改底栏胶囊层级（必须保持 20f > 二级全屏页 10f > 防穿模白盾 9f，防止层级错乱）
                        enter = slideInVertically(
                            initialOffsetY = { it }, // 💡 调整此处更改底栏滑入初始偏移（{ it } 代表从完全屏幕底部向上滑入）
                            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing) // 💡 调整此处更改底栏滑入时长
                        ) + fadeIn(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)),
                        exit = slideOutVertically(
                            targetOffsetY = { it }, // 💡 调整此处更改底栏退场目标偏移（{ it } 代表完全向下滑出屏幕之外）
                            animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing) // 💡 调整此处更改底栏滑出时长，避免进入二级页残留
                        ) + fadeOut(animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing))
                    ) {
                        Box(
                            modifier = Modifier
                                .offset { androidx.compose.ui.unit.IntOffset(0, bottomBarOffset.roundToPx()) }
                                .zIndex(20f) // 💡 调整此处保证容器 Box 与外层 AnimatedVisibility 共享 20f 最高层级
                        ) {
                            Column(
                                modifier = Modifier.wrapContentSize(),
                                horizontalAlignment = Alignment.End
                            ) {
                                // 🌟 首页专属 `+` 添加胶囊：仅在 home 路由且开屏揭幕过半（0.50f）后右对齐浮现于主栏上方，点击联动系统相册选图器
                                AnimatedVisibility(
                                    visible = (currentRoute == "home") && showBottomBar && isPlusSplashRevealed,
                                    enter = fadeIn(
                                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                                    ) + slideInVertically(
                                        initialOffsetY = { it / 2 },
                                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                                    ) + scaleIn(
                                        initialScale = 0.88f,
                                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.85f, 1.0f),
                                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                                    ),
                                    exit = fadeOut(
                                        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                                    ) + slideOutVertically(
                                        targetOffsetY = { it / 2 },
                                        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                                    ) + scaleOut(
                                        targetScale = 0.92f,
                                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.85f, 1.0f),
                                        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.wrapContentSize(),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        LiquidHomePlusCapsule(
                                            liquidBackdropState = liquidBackdropState,
                                            isNavHapticEnabled = isNavHapticEnabled,
                                            onClick = {
                                                val visibleSlots = itemOrder.take(displayCount)
                                                val hasEmptySlot = visibleSlots.any { selectedImageUris[it] == null }
                                                if (!hasEmptySlot) {
                                                    Toast.makeText(context, "当前画框已全部填满", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    pendingUndoItem?.let { item ->
                                                        if (item.uri.scheme == "file" && selectedImageUris.none { it == item.uri }) {
                                                            try { File(item.uri.path ?: "").delete() } catch (_: Exception) {}
                                                        }
                                                        pendingUndoItem = null
                                                    }
                                                    targetSlotIndex = null
                                                    MainActivity.skipNextBackgroundLock = true
                                                    photoPickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                }
                                            }
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                }
                                ExpandableFab(
                                    // 智能识别：告诉胶囊现在该滑到哪个图标下面
                                    selectedIndex = when {
                                        isSettingsOpen -> 3      // 对应右侧的“设置”按钮
                                        showAlarmDialog -> 2     // 对应第 3 个 Tab：时间线/纸飞机
                                        showHelpDialog -> 1      // 对应第 2 个 Tab：Tab 2 时间树主舞台与双入口面板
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
                                        selectedAuraVersion = null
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
                                        selectedAuraVersion = null
                                        editingMemorialCard = null
                                    },
                                    onAlarmClick = {
                                        isAlarmScrollingUp = true
                                        if (showAlarmDialog && selectedAuraVersion == null) {
                                            scope.launch { alarmLazyListState.animateScrollToItem(0) }
                                        }
                                        isSettingsOpen = false
                                        isSettingsSubScreenOpen = false
                                        showHelpDialog = false
                                        showAlarmDialog = true   // 🌟 独占打开闹钟
                                        selectedAuraVersion = null
                                        editingMemorialCard = null
                                    },
                                    onSettingsClick = {
                                        isSettingsScrollingUp = true
                                        isSettingsOpen = true
                                        isSettingsSubScreenOpen = false
                                        showHelpDialog = false
                                        showAlarmDialog = false  // 🌟 关闭闹钟
                                        selectedAuraVersion = null
                                        editingMemorialCard = null
                                    }
                                )
                            }
                        }
                    }
                }

            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .captureLiquidBackdrop(liquidBackdropState, enabled = isLiquidBackdropCaptureEnabled)
                ) {
                    // 统一纯净页面背景层 (浅色 #FAFAFA / 深色 #0D0D0F，彻底移除旧版光晕渐变)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA))
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val u = homeOverlayUnderlayFraction
                                alpha = auraAxisUnderlayAlpha(u)
                                translationX = auraAxisUnderlayTranslationX(size.width, u)
                            }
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
                            val topBarBaseColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
                            val topBarGradientBrush = remember(isDarkTheme) {
                                Brush.verticalGradient(
                                    0.0f to topBarBaseColor.copy(alpha = 0.38f),
                                    0.45f to topBarBaseColor.copy(alpha = 0.14f),
                                    0.80f to topBarBaseColor.copy(alpha = 0.03f),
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
                                    isPaused = !isHomeActive,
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

                        val isHomePhotosEmpty = itemOrder.take(displayCount).all { selectedImageUris.getOrNull(it) == null }
                        if (isHomePhotosEmpty && pendingUndoItem == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 140.dp, bottom = 100.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                // 🌟 严格遵循「开屏 → 公告 → 签名」三段式解锁顺序：仅在非锁定、开屏卸载、公告预检完成且未展示公告时挂载起笔
                                if (!isLocked && !showSplashOverlay && hasCheckedAnnouncement && !showAnnouncementDialog) {
                                    AuraEmptySignatureCanvas(
                                        isDarkTheme = isDarkTheme,
                                        isPaused = !isHomeActive,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(290.dp)
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                state = lazyListState,
                                modifier = Modifier
                                    .fillMaxSize(),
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
                                                    selectedImageUris[originalIndex] = item.uri
                                                    pendingUndoItem = null
                                                    saveUrisToDisk()
                                                }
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
                }

                // =========================================================================================
                // 🪟 [全家桶弹窗控制区]
                // 这里拦截并渲染 App 内的各种 Dialog 面板
                // =========================================================================================

                // =========================================================================================
                // 🪟 [1. 新版固定大卡片公告弹窗 - 每次冷启动强制弹出，外部点击/返回确认后仅记录当前会话已关闭并解锁签名]
                // =========================================================================================
                val dismissAnnouncement: () -> Unit = {
                    showAnnouncementDialog = false
                    hasDismissedAnnouncementInSession = true
                }
                BackHandler(enabled = showAnnouncementDialog) {
                    dismissAnnouncement()
                }
                AnimatedVisibility(
                    visible = showAnnouncementDialog,
                    modifier = Modifier.zIndex(50f),
                    enter = EnterTransition.None,
                    exit = ExitTransition.None
                ) {
                    val (holidaySkin, announcementSubLabel) = remember {
                        val cal = java.util.Calendar.getInstance()
                        val year = cal.get(java.util.Calendar.YEAR)
                        val month = cal.get(java.util.Calendar.MONTH)
                        val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
                        when {
                            year == 2026 && month == java.util.Calendar.DECEMBER && day in 14..29 -> {
                                val subLabel = when {
                                    day in 14..24 -> "倒计时 ${25 - day} 天"
                                    day == 25 -> "就在今天"
                                    else -> "2026年12月16日"
                                }
                                AnnouncementHolidaySkin.CHRISTMAS to subLabel
                            }
                            year == 2026 && month == java.util.Calendar.DECEMBER && day in 30..31 -> {
                                val subLabel = if (day == 30) "倒计时 1 天" else "就在今晚"
                                AnnouncementHolidaySkin.NEW_YEAR_EVE to subLabel
                            }
                            else -> AnnouncementHolidaySkin.DEFAULT to "2026年12月16日"
                        }
                    }
                    val cardBgColor = if (isDarkTheme) Color(0xFF1C1E22) else Color.White
                    val titleTextColor = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF111827)
                    val dateTextColor = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF6B7280)
                    val subTitleColor = if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFF1F2937)
                    val bodyTextColor = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF334155)

                    val holidayInfinite = if (holidaySkin != AnnouncementHolidaySkin.DEFAULT) {
                        rememberInfiniteTransition(label = "HolidayAnnouncementSkin")
                    } else {
                        null
                    }
                    val snowPhase by holidayInfinite?.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 14000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "HolidayBackdropMotion"
                    ) ?: remember { mutableFloatStateOf(0f) }
                    val glowPhase by holidayInfinite?.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 3600, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "HolidayLightsGlow"
                    ) ?: remember { mutableFloatStateOf(0f) }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .animateEnterExit(
                                    enter = fadeIn(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)),
                                    exit = fadeOut(animationSpec = tween(durationMillis = 180, easing = FastOutLinearInEasing))
                                )
                                .background(Color.Black.copy(alpha = 0.45f))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = dismissAnnouncement
                                )
                        ) {
                            if (holidaySkin != AnnouncementHolidaySkin.DEFAULT) {
                                Spacer(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .drawWithCache {
                                            val w = size.width
                                            val h = size.height
                                            val snowColor = Color(0xFFF8FAFC)
                                            val flakeCount = 11
                                            val sparkColors = listOf(
                                                Color(0xFFFFE066),
                                                Color(0xFFFFBF24),
                                                Color(0xFFFB923C)
                                            )
                                            val sparkCount = 13
                                            onDrawBehind {
                                                if (w > 0f && h > 0f) {
                                                    if (holidaySkin == AnnouncementHolidaySkin.CHRISTMAS) {
                                                        for (i in 0 until flakeCount) {
                                                            val speed = 0.85f + (i % 4) * 0.18f
                                                            val t = (snowPhase * speed + i * 0.091f) % 1f
                                                            val baseX = w * (0.06f + (i * 0.088f) % 0.88f)
                                                            val sway = sin((t * 2f * PI + i * 1.1).toDouble()).toFloat() * (10.dp.toPx() + (i % 3) * 4.dp.toPx())
                                                            val x = (baseX + sway).coerceIn(0f, w)
                                                            val y = -0.05f * h + t * 1.10f * h
                                                            val r = (1.6f + (i % 4) * 0.55f).dp.toPx()
                                                            val fadeEdge = sin(t * PI).toFloat().coerceIn(0f, 1f)
                                                            val baseAlpha = 0.25f + (i % 5) * 0.075f
                                                            val a = (baseAlpha * (0.45f + 0.55f * fadeEdge)).coerceIn(0.25f, 0.55f)
                                                            drawCircle(
                                                                color = snowColor.copy(alpha = a),
                                                                radius = r,
                                                                center = Offset(x, y)
                                                            )
                                                        }
                                                    } else if (holidaySkin == AnnouncementHolidaySkin.NEW_YEAR_EVE) {
                                                        for (i in 0 until sparkCount) {
                                                            val speed = 0.80f + (i % 4) * 0.16f
                                                            val rawT = (1f - snowPhase * speed + i * 0.077f)
                                                            val t = ((rawT % 1f) + 1f) % 1f
                                                            val baseX = w * (0.07f + (i * 0.074f) % 0.86f)
                                                            val sway = sin((t * 2f * PI + i * 1.3).toDouble()).toFloat() * (9.dp.toPx() + (i % 3) * 3.5.dp.toPx())
                                                            val x = (baseX + sway).coerceIn(0f, w)
                                                            val y = -0.04f * h + t * 1.10f * h
                                                            val r = (1.4f + (i % 3) * 0.55f).dp.toPx()
                                                            val fadeEdge = sin(t * PI).toFloat().coerceIn(0f, 1f)
                                                            val a = (0.35f + 0.45f * fadeEdge).coerceIn(0.25f, 0.80f)
                                                            val sparkColor = sparkColors[i % sparkColors.size]
                                                            drawCircle(
                                                                color = sparkColor.copy(alpha = a * 0.28f),
                                                                radius = r * 2.8f,
                                                                center = Offset(x, y)
                                                            )
                                                            drawCircle(
                                                                color = sparkColor.copy(alpha = a),
                                                                radius = r,
                                                                center = Offset(x, y)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                                .fillMaxHeight(0.66f)
                                .animateEnterExit(
                                    enter = fadeIn(animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)) +
                                        scaleIn(
                                            initialScale = 0.94f,
                                            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                                        ),
                                    exit = fadeOut(animationSpec = tween(durationMillis = 180, easing = FastOutLinearInEasing)) +
                                        scaleOut(
                                            targetScale = 0.96f,
                                            animationSpec = tween(durationMillis = 180, easing = FastOutLinearInEasing)
                                        )
                                )
                                .drawWithCache {
                                    val baseCorner = 26.dp.toPx()
                                    val pad1 = 2.dp.toPx()
                                    val pad2 = 6.dp.toPx()
                                    val pad3 = 11.dp.toPx()
                                    val dy1 = 2.dp.toPx()
                                    val dy2 = 5.dp.toPx()
                                    val dy3 = 8.dp.toPx()
                                    val cr1 = CornerRadius(baseCorner + pad1, baseCorner + pad1)
                                    val cr2 = CornerRadius(baseCorner + pad2, baseCorner + pad2)
                                    val cr3 = CornerRadius(baseCorner + pad3, baseCorner + pad3)
                                    val c1 = Color.Black.copy(alpha = if (isDarkTheme) 0.16f else 0.08f)
                                    val c2 = Color.Black.copy(alpha = if (isDarkTheme) 0.10f else 0.05f)
                                    val c3 = Color.Black.copy(alpha = if (isDarkTheme) 0.05f else 0.025f)
                                    onDrawBehind {
                                        drawRoundRect(
                                            color = c3,
                                            topLeft = Offset(-pad3, -pad3 + dy3),
                                            size = Size(size.width + pad3 * 2f, size.height + pad3 * 2f),
                                            cornerRadius = cr3
                                        )
                                        drawRoundRect(
                                            color = c2,
                                            topLeft = Offset(-pad2, -pad2 + dy2),
                                            size = Size(size.width + pad2 * 2f, size.height + pad2 * 2f),
                                            cornerRadius = cr2
                                        )
                                        drawRoundRect(
                                            color = c1,
                                            topLeft = Offset(-pad1, -pad1 + dy1),
                                            size = Size(size.width + pad1 * 2f, size.height + pad1 * 2f),
                                            cornerRadius = cr1
                                        )
                                    }
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {}
                                ),
                            shape = RoundedCornerShape(26.dp),
                            color = cardBgColor,
                            border = when (holidaySkin) {
                                AnnouncementHolidaySkin.CHRISTMAS -> BorderStroke(
                                    width = 1.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFFF5D076), Color(0xFFE5B84B))
                                    )
                                )
                                AnnouncementHolidaySkin.NEW_YEAR_EVE -> BorderStroke(
                                    width = 1.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFFFFE066), Color(0xFFC084FC), Color(0xFFF59E0B))
                                    )
                                )
                                AnnouncementHolidaySkin.DEFAULT -> null
                            },
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                if (holidaySkin == AnnouncementHolidaySkin.CHRISTMAS) {
                                    Spacer(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .drawWithCache {
                                                val w = size.width
                                                val h = size.height
                                                if (w <= 0f || h <= 0f) {
                                                    return@drawWithCache onDrawBehind {}
                                                }

                                                // 上下极淡暖金 / 冰蓝氛围晕染（保持正文高对比）
                                                val topWarmBrush = Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color(0xFFF5D076).copy(alpha = if (isDarkTheme) 0.08f else 0.11f),
                                                        Color.Transparent
                                                    ),
                                                    startY = 0f,
                                                    endY = h * 0.26f
                                                )
                                                val bottomCoolBrush = Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color.Transparent,
                                                        if (isDarkTheme) Color(0xFF60A5FA).copy(alpha = 0.08f) else Color(0xFFDBEAFE).copy(alpha = 0.35f)
                                                    ),
                                                    startY = h * 0.72f,
                                                    endY = h
                                                )

                                                // 顶部微型暖光彩灯串（6 颗迷你彩灯）
                                                val wireStartX = 20.dp.toPx()
                                                val wireEndX = w - 20.dp.toPx()
                                                val wireY0 = 8.dp.toPx()
                                                val wireSagY = 18.dp.toPx()
                                                val wirePath = Path().apply {
                                                    moveTo(wireStartX, wireY0)
                                                    quadraticTo(w * 0.5f, wireSagY, wireEndX, wireY0)
                                                }
                                                val wireStroke = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
                                                val wireColor = Color(0xFFE5B84B).copy(alpha = if (isDarkTheme) 0.55f else 0.65f)
                                                val bulbColors = listOf(
                                                    Color(0xFFFBBF24),
                                                    Color(0xFFEF4444),
                                                    Color(0xFF10B981)
                                                )
                                                val bulbCount = 6
                                                val bulbCenters = List(bulbCount) { idx ->
                                                    val u = (idx + 0.5f) / bulbCount.toFloat()
                                                    val inv = 1f - u
                                                    val bx = inv * inv * wireStartX + 2f * inv * u * (w * 0.5f) + u * u * wireEndX
                                                    val by = inv * inv * wireY0 + 2f * inv * u * wireSagY + u * u * wireY0 + 3.2.dp.toPx()
                                                    Offset(bx, by)
                                                }
                                                val bulbRadius = 2.6.dp.toPx()
                                                val haloRadius = 11.dp.toPx()
                                                val bulbGlowBrushes = List(bulbCount) { idx ->
                                                    val c = bulbColors[idx % bulbColors.size]
                                                    Brush.radialGradient(
                                                        colors = listOf(c.copy(alpha = 0.55f), c.copy(alpha = 0.14f), Color.Transparent),
                                                        center = bulbCenters[idx],
                                                        radius = haloRadius
                                                    )
                                                }
                                                val socketColor = Color(0xFF78716C).copy(alpha = 0.75f)

                                                // 底部积雪丘陵（约 56.dp 高度）
                                                val snowAreaH = 56.dp.toPx()
                                                val snowTopY = h - snowAreaH
                                                val farSnowPath = Path().apply {
                                                    moveTo(0f, snowTopY + snowAreaH * 0.34f)
                                                    cubicTo(
                                                        w * 0.24f, snowTopY + snowAreaH * 0.08f,
                                                        w * 0.50f, snowTopY + snowAreaH * 0.42f,
                                                        w * 0.76f, snowTopY + snowAreaH * 0.18f
                                                    )
                                                    cubicTo(
                                                        w * 0.88f, snowTopY + snowAreaH * 0.06f,
                                                        w * 0.96f, snowTopY + snowAreaH * 0.22f,
                                                        w, snowTopY + snowAreaH * 0.20f
                                                    )
                                                    lineTo(w, h)
                                                    lineTo(0f, h)
                                                    close()
                                                }
                                                val nearSnowPath = Path().apply {
                                                    moveTo(0f, snowTopY + snowAreaH * 0.54f)
                                                    cubicTo(
                                                        w * 0.28f, snowTopY + snowAreaH * 0.68f,
                                                        w * 0.54f, snowTopY + snowAreaH * 0.30f,
                                                        w * 0.82f, snowTopY + snowAreaH * 0.44f
                                                    )
                                                    cubicTo(
                                                        w * 0.92f, snowTopY + snowAreaH * 0.49f,
                                                        w * 0.97f, snowTopY + snowAreaH * 0.42f,
                                                        w, snowTopY + snowAreaH * 0.45f
                                                    )
                                                    lineTo(w, h)
                                                    lineTo(0f, h)
                                                    close()
                                                }
                                                val farSnowColor = if (isDarkTheme) Color(0xFF93C5FD).copy(alpha = 0.08f) else Color(0xFFEFF6FF)
                                                val nearSnowColor = if (isDarkTheme) Color(0xFFE0F2FE).copy(alpha = 0.12f) else Color(0xFFF8FAFC)

                                                // 右侧雪坡上的三层翡翠圣诞树
                                                val treeCx = w - 40.dp.toPx()
                                                val treeBaseY = h - 16.dp.toPx()
                                                val treeH = 34.dp.toPx()
                                                val treeW = 24.dp.toPx()
                                                val trunkW = 4.6.dp.toPx()
                                                val trunkH = 5.5.dp.toPx()
                                                val treeCrownPath = Path().apply {
                                                    val topY = treeBaseY - treeH
                                                    moveTo(treeCx, topY)
                                                    lineTo(treeCx + treeW * 0.26f, topY + treeH * 0.34f)
                                                    lineTo(treeCx + treeW * 0.13f, topY + treeH * 0.34f)
                                                    lineTo(treeCx + treeW * 0.38f, topY + treeH * 0.66f)
                                                    lineTo(treeCx + treeW * 0.20f, topY + treeH * 0.66f)
                                                    lineTo(treeCx + treeW * 0.50f, treeBaseY)
                                                    lineTo(treeCx - treeW * 0.50f, treeBaseY)
                                                    lineTo(treeCx - treeW * 0.20f, topY + treeH * 0.66f)
                                                    lineTo(treeCx - treeW * 0.38f, topY + treeH * 0.66f)
                                                    lineTo(treeCx - treeW * 0.13f, topY + treeH * 0.34f)
                                                    lineTo(treeCx - treeW * 0.26f, topY + treeH * 0.34f)
                                                    close()
                                                }
                                                val treeCrownBrush = Brush.verticalGradient(
                                                    colors = listOf(Color(0xFF34D399), Color(0xFF059669), Color(0xFF065F46)),
                                                    startY = treeBaseY - treeH,
                                                    endY = treeBaseY
                                                )
                                                val trunkTopLeft = Offset(treeCx - trunkW * 0.5f, treeBaseY - 1.dp.toPx())
                                                val trunkSize = Size(trunkW, trunkH)
                                                val trunkColor = Color(0xFF78350F)

                                                // 树顶五角星
                                                val starCenter = Offset(treeCx, treeBaseY - treeH - 1.5.dp.toPx())
                                                val starOuterR = 4.2.dp.toPx()
                                                val starInnerR = 1.8.dp.toPx()
                                                val topStarPath = Path().apply {
                                                    for (k in 0 until 10) {
                                                        val rad = (-90.0 + k * 36.0) * PI / 180.0
                                                        val r = if (k % 2 == 0) starOuterR else starInnerR
                                                        val px = starCenter.x + (cos(rad) * r).toFloat()
                                                        val py = starCenter.y + (sin(rad) * r).toFloat()
                                                        if (k == 0) moveTo(px, py) else lineTo(px, py)
                                                    }
                                                    close()
                                                }
                                                val starGlowBrush = Brush.radialGradient(
                                                    colors = listOf(Color(0xFFFDE68A).copy(alpha = 0.65f), Color.Transparent),
                                                    center = starCenter,
                                                    radius = 9.dp.toPx()
                                                )
                                                val treeBaubles = listOf(
                                                    Offset(treeCx - 3.2.dp.toPx(), treeBaseY - treeH * 0.56f) to Color(0xFFEF4444),
                                                    Offset(treeCx + 3.6.dp.toPx(), treeBaseY - treeH * 0.34f) to Color(0xFFFBBF24),
                                                    Offset(treeCx - 4.8.dp.toPx(), treeBaseY - treeH * 0.16f) to Color(0xFF38BDF8)
                                                )

                                                // 树旁迷你红金礼盒
                                                val giftSize = 10.dp.toPx()
                                                val giftLeft = treeCx - treeW * 0.5f - giftSize - 5.dp.toPx()
                                                val giftTop = treeBaseY - giftSize + 2.dp.toPx()
                                                val giftColor = Color(0xFFDC2626)
                                                val ribbonColor = Color(0xFFF5D076)

                                                // 雪坡上方 4 颗微闪四角星芒
                                                val twinkleCoords = listOf(
                                                    Offset(w * 0.16f, snowTopY - 4.dp.toPx()) to 3.4.dp.toPx(),
                                                    Offset(w * 0.34f, snowTopY + 6.dp.toPx()) to 2.6.dp.toPx(),
                                                    Offset(w * 0.58f, snowTopY - 6.dp.toPx()) to 3.0.dp.toPx(),
                                                    Offset(w - 18.dp.toPx(), snowTopY - 8.dp.toPx()) to 2.8.dp.toPx()
                                                )
                                                val twinklePaths = twinkleCoords.map { (c, outerR) ->
                                                    val innerR = outerR * 0.32f
                                                    Path().apply {
                                                        moveTo(c.x, c.y - outerR)
                                                        lineTo(c.x + innerR, c.y - innerR)
                                                        lineTo(c.x + outerR, c.y)
                                                        lineTo(c.x + innerR, c.y + innerR)
                                                        lineTo(c.x, c.y + outerR)
                                                        lineTo(c.x - innerR, c.y + innerR)
                                                        lineTo(c.x - outerR, c.y)
                                                        lineTo(c.x - innerR, c.y - innerR)
                                                        close()
                                                    }
                                                }
                                                val twinkleBaseColor = if (isDarkTheme) Color(0xFFFDE68A) else Color(0xFFE5B84B)

                                                onDrawBehind {
                                                    drawRect(brush = topWarmBrush)
                                                    drawRect(brush = bottomCoolBrush)

                                                    // 顶部彩灯串
                                                    drawPath(path = wirePath, color = wireColor, style = wireStroke)
                                                    for (idx in 0 until bulbCount) {
                                                        val center = bulbCenters[idx]
                                                        val wave = 0.5f + 0.5f * sin((glowPhase * 2f * PI + idx * 1.05).toDouble()).toFloat()
                                                        val haloAlpha = 0.35f + 0.65f * wave
                                                        drawCircle(
                                                            brush = bulbGlowBrushes[idx],
                                                            radius = haloRadius,
                                                            center = center,
                                                            alpha = haloAlpha
                                                        )
                                                        drawRect(
                                                            color = socketColor,
                                                            topLeft = Offset(center.x - 1.3.dp.toPx(), center.y - bulbRadius - 1.6.dp.toPx()),
                                                            size = Size(2.6.dp.toPx(), 1.8.dp.toPx())
                                                        )
                                                        drawCircle(
                                                            color = bulbColors[idx % bulbColors.size],
                                                            radius = bulbRadius,
                                                            center = center
                                                        )
                                                    }

                                                    // 底部双层雪坡
                                                    drawPath(path = farSnowPath, color = farSnowColor)
                                                    drawPath(path = nearSnowPath, color = nearSnowColor)

                                                    // 四角星芒闪烁
                                                    twinklePaths.forEachIndexed { idx, sPath ->
                                                        val sWave = 0.35f + 0.65f * (0.5f + 0.5f * sin((glowPhase * 2f * PI + idx * 1.57).toDouble()).toFloat())
                                                        drawPath(
                                                            path = sPath,
                                                            color = twinkleBaseColor.copy(alpha = sWave * (if (isDarkTheme) 0.78f else 0.72f))
                                                        )
                                                    }

                                                    // 迷你红金礼盒
                                                    drawRoundRect(
                                                        color = giftColor,
                                                        topLeft = Offset(giftLeft, giftTop),
                                                        size = Size(giftSize, giftSize),
                                                        cornerRadius = CornerRadius(2.dp.toPx())
                                                    )
                                                    drawRect(
                                                        color = ribbonColor,
                                                        topLeft = Offset(giftLeft + giftSize * 0.42f, giftTop),
                                                        size = Size(giftSize * 0.16f, giftSize)
                                                    )
                                                    drawRect(
                                                        color = ribbonColor,
                                                        topLeft = Offset(giftLeft, giftTop + giftSize * 0.36f),
                                                        size = Size(giftSize, giftSize * 0.16f)
                                                    )

                                                    // 三层翡翠圣诞树 + 装饰球 + 树顶星
                                                    drawRoundRect(
                                                        color = trunkColor,
                                                        topLeft = trunkTopLeft,
                                                        size = trunkSize,
                                                        cornerRadius = CornerRadius(1.dp.toPx())
                                                    )
                                                    drawPath(path = treeCrownPath, brush = treeCrownBrush)
                                                    treeBaubles.forEach { (bCenter, bColor) ->
                                                        drawCircle(color = bColor, radius = 1.5.dp.toPx(), center = bCenter)
                                                    }
                                                    val starPulse = 0.55f + 0.45f * sin((glowPhase * 2f * PI).toDouble()).toFloat()
                                                    drawCircle(
                                                        brush = starGlowBrush,
                                                        radius = 9.dp.toPx(),
                                                        center = starCenter,
                                                        alpha = starPulse
                                                    )
                                                    drawPath(path = topStarPath, color = Color(0xFFFBBF24))
                                                }
                                            }
                                    )
                                } else if (holidaySkin == AnnouncementHolidaySkin.NEW_YEAR_EVE) {
                                    Spacer(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .drawWithCache {
                                                val w = size.width
                                                val h = size.height
                                                if (w <= 0f || h <= 0f) {
                                                    return@drawWithCache onDrawBehind {}
                                                }

                                                // 上下极淡暮光紫 / 午夜靛紫氛围晕染（保持正文高对比）
                                                val topTwilightBrush = Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color(0xFFC084FC).copy(alpha = if (isDarkTheme) 0.11f else 0.08f),
                                                        Color(0xFFFFE066).copy(alpha = if (isDarkTheme) 0.05f else 0.06f),
                                                        Color.Transparent
                                                    ),
                                                    startY = 0f,
                                                    endY = h * 0.28f
                                                )
                                                val bottomNightBrush = Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color.Transparent,
                                                        if (isDarkTheme) Color(0xFF4C1D95).copy(alpha = 0.18f) else Color(0xFFEDE9FE).copy(alpha = 0.42f)
                                                    ),
                                                    startY = h * 0.68f,
                                                    endY = h
                                                )

                                                // 顶部「垂落星雨与流苏金线」
                                                val arcStartX = 20.dp.toPx()
                                                val arcEndX = w - 20.dp.toPx()
                                                val arcY0 = 7.dp.toPx()
                                                val arcSagY = 17.dp.toPx()
                                                val topArcPath = Path().apply {
                                                    moveTo(arcStartX, arcY0)
                                                    quadraticTo(w * 0.5f, arcSagY, arcEndX, arcY0)
                                                }
                                                val topArcStroke = Stroke(width = 0.9.dp.toPx(), cap = StrokeCap.Round)
                                                val topArcColor = Color(0xFFFFE066).copy(alpha = if (isDarkTheme) 0.50f else 0.62f)

                                                val tasselCount = 7
                                                val tasselDropsDp = listOf(12f, 20f, 15f, 24f, 14f, 21f, 13f)
                                                val tasselStarts = List(tasselCount) { idx ->
                                                    val u = (idx + 0.5f) / tasselCount.toFloat()
                                                    val inv = 1f - u
                                                    val tx = inv * inv * arcStartX + 2f * inv * u * (w * 0.5f) + u * u * arcEndX
                                                    val ty = inv * inv * arcY0 + 2f * inv * u * arcSagY + u * u * arcY0
                                                    Offset(tx, ty)
                                                }
                                                val tasselEnds = List(tasselCount) { idx ->
                                                    val s = tasselStarts[idx]
                                                    Offset(s.x, s.y + tasselDropsDp[idx].dp.toPx())
                                                }
                                                val tasselStroke = Stroke(width = 0.85.dp.toPx(), cap = StrokeCap.Round)
                                                val tasselThreadColor = Color(0xFFE5B84B).copy(alpha = if (isDarkTheme) 0.48f else 0.58f)
                                                val tasselStarPaths = tasselEnds.mapIndexed { idx, end ->
                                                    val outerR = if (idx % 2 == 1) 3.4.dp.toPx() else 2.6.dp.toPx()
                                                    val innerR = outerR * 0.32f
                                                    Path().apply {
                                                        moveTo(end.x, end.y - outerR)
                                                        lineTo(end.x + innerR, end.y - innerR)
                                                        lineTo(end.x + outerR, end.y)
                                                        lineTo(end.x + innerR, end.y + innerR)
                                                        lineTo(end.x, end.y + outerR)
                                                        lineTo(end.x - innerR, end.y + innerR)
                                                        lineTo(end.x - outerR, end.y)
                                                        lineTo(end.x - innerR, end.y - innerR)
                                                        close()
                                                    }
                                                }
                                                val tasselStarGlowRadius = 7.5.dp.toPx()
                                                val tasselStarGlowBrushes = tasselEnds.map { end ->
                                                    Brush.radialGradient(
                                                        colors = listOf(Color(0xFFFFE066).copy(alpha = 0.55f), Color.Transparent),
                                                        center = end,
                                                        radius = tasselStarGlowRadius
                                                    )
                                                }
                                                val tasselStarColor = if (isDarkTheme) Color(0xFFFFE066) else Color(0xFFE5B84B)

                                                // 底部「双层鎏金烟花盛典」底区（约 62.dp 高度）
                                                val bottomZoneH = 62.dp.toPx()
                                                val horizonTopY = h - bottomZoneH
                                                val horizonPath = Path().apply {
                                                    moveTo(0f, horizonTopY + bottomZoneH * 0.42f)
                                                    quadraticTo(w * 0.5f, horizonTopY + bottomZoneH * 0.08f, w, horizonTopY + bottomZoneH * 0.36f)
                                                    lineTo(w, h)
                                                    lineTo(0f, h)
                                                    close()
                                                }
                                                val horizonEdgePath = Path().apply {
                                                    moveTo(0f, horizonTopY + bottomZoneH * 0.42f)
                                                    quadraticTo(w * 0.5f, horizonTopY + bottomZoneH * 0.08f, w, horizonTopY + bottomZoneH * 0.36f)
                                                }
                                                val horizonFillColor = if (isDarkTheme) Color(0xFF312E81).copy(alpha = 0.24f) else Color(0xFFEDE9FE).copy(alpha = 0.55f)
                                                val horizonEdgeColor = if (isDarkTheme) Color(0xFFC084FC).copy(alpha = 0.28f) else Color(0xFFC4B5FD).copy(alpha = 0.50f)
                                                val horizonEdgeStroke = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)

                                                // 主烟花（右下角：琥珀鎏金，12 主射线 + 12 错位次射线 + 外圈星点）
                                                val fwMainCenter = Offset(w - 44.dp.toPx(), h - 29.dp.toPx())
                                                val fwMainR = 23.dp.toPx()
                                                val fwMainPrimaryPath = Path().apply {
                                                    for (i in 0 until 12) {
                                                        val rad = (i * 30.0) * PI / 180.0
                                                        val cosA = cos(rad).toFloat()
                                                        val sinA = sin(rad).toFloat()
                                                        moveTo(fwMainCenter.x + cosA * fwMainR * 0.25f, fwMainCenter.y + sinA * fwMainR * 0.25f)
                                                        lineTo(fwMainCenter.x + cosA * fwMainR, fwMainCenter.y + sinA * fwMainR)
                                                    }
                                                }
                                                val fwMainSecondaryPath = Path().apply {
                                                    for (i in 0 until 12) {
                                                        val rad = (i * 30.0 + 15.0) * PI / 180.0
                                                        val cosA = cos(rad).toFloat()
                                                        val sinA = sin(rad).toFloat()
                                                        moveTo(fwMainCenter.x + cosA * fwMainR * 0.18f, fwMainCenter.y + sinA * fwMainR * 0.18f)
                                                        lineTo(fwMainCenter.x + cosA * fwMainR * 0.72f, fwMainCenter.y + sinA * fwMainR * 0.72f)
                                                    }
                                                }
                                                val fwMainDots = List(12) { i ->
                                                    val rad = (i * 30.0) * PI / 180.0
                                                    Offset(
                                                        fwMainCenter.x + cos(rad).toFloat() * (fwMainR + 2.6.dp.toPx()),
                                                        fwMainCenter.y + sin(rad).toFloat() * (fwMainR + 2.6.dp.toPx())
                                                    )
                                                }
                                                val fwMainGlowBrush = Brush.radialGradient(
                                                    colors = listOf(
                                                        Color(0xFFFFE066).copy(alpha = if (isDarkTheme) 0.34f else 0.28f),
                                                        Color(0xFFFFB703).copy(alpha = 0.08f),
                                                        Color.Transparent
                                                    ),
                                                    center = fwMainCenter,
                                                    radius = fwMainR * 1.15f
                                                )
                                                val fwMainPrimaryStroke = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                                                val fwMainSecondaryStroke = Stroke(width = 1.05.dp.toPx(), cap = StrokeCap.Round)
                                                val fwMainPrimaryColor = if (isDarkTheme) Color(0xFFFFE066) else Color(0xFFD97706)
                                                val fwMainSecondaryColor = if (isDarkTheme) Color(0xFFFFB703) else Color(0xFFF59E0B)
                                                val fwMainDotR = 1.15.dp.toPx()

                                                // 副烟花（左上方：珊瑚紫金，12 主射线 + 12 错位次射线 + 外圈星点）
                                                val fwSubCenter = Offset(w - 92.dp.toPx(), h - 42.dp.toPx())
                                                val fwSubR = 15.5.dp.toPx()
                                                val fwSubPrimaryPath = Path().apply {
                                                    for (i in 0 until 12) {
                                                        val rad = (i * 30.0 + 10.0) * PI / 180.0
                                                        val cosA = cos(rad).toFloat()
                                                        val sinA = sin(rad).toFloat()
                                                        moveTo(fwSubCenter.x + cosA * fwSubR * 0.25f, fwSubCenter.y + sinA * fwSubR * 0.25f)
                                                        lineTo(fwSubCenter.x + cosA * fwSubR, fwSubCenter.y + sinA * fwSubR)
                                                    }
                                                }
                                                val fwSubSecondaryPath = Path().apply {
                                                    for (i in 0 until 12) {
                                                        val rad = (i * 30.0 + 25.0) * PI / 180.0
                                                        val cosA = cos(rad).toFloat()
                                                        val sinA = sin(rad).toFloat()
                                                        moveTo(fwSubCenter.x + cosA * fwSubR * 0.18f, fwSubCenter.y + sinA * fwSubR * 0.18f)
                                                        lineTo(fwSubCenter.x + cosA * fwSubR * 0.70f, fwSubCenter.y + sinA * fwSubR * 0.70f)
                                                    }
                                                }
                                                val fwSubDots = List(6) { i ->
                                                    val rad = (i * 60.0 + 10.0) * PI / 180.0
                                                    Offset(
                                                        fwSubCenter.x + cos(rad).toFloat() * (fwSubR + 2.2.dp.toPx()),
                                                        fwSubCenter.y + sin(rad).toFloat() * (fwSubR + 2.2.dp.toPx())
                                                    )
                                                }
                                                val fwSubGlowBrush = Brush.radialGradient(
                                                    colors = listOf(
                                                        Color(0xFFC084FC).copy(alpha = if (isDarkTheme) 0.28f else 0.22f),
                                                        Color(0xFFFB7185).copy(alpha = 0.08f),
                                                        Color.Transparent
                                                    ),
                                                    center = fwSubCenter,
                                                    radius = fwSubR * 1.18f
                                                )
                                                val fwSubPrimaryStroke = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Round)
                                                val fwSubSecondaryStroke = Stroke(width = 0.95.dp.toPx(), cap = StrokeCap.Round)
                                                val fwSubPrimaryColor = if (isDarkTheme) Color(0xFFFB7185) else Color(0xFFE11D48)
                                                val fwSubSecondaryColor = if (isDarkTheme) Color(0xFFC084FC) else Color(0xFF7C3AED)
                                                val fwSubDotColor = Color(0xFFFBBF24)
                                                val fwSubDotR = 1.0.dp.toPx()

                                                // 底部区域 4 颗微闪四角星芒
                                                val nyStarCoords = listOf(
                                                    Offset(w * 0.14f, horizonTopY + bottomZoneH * 0.24f) to 3.4.dp.toPx(),
                                                    Offset(w * 0.34f, horizonTopY + bottomZoneH * 0.56f) to 2.7.dp.toPx(),
                                                    Offset(w * 0.52f, horizonTopY + bottomZoneH * 0.20f) to 3.1.dp.toPx(),
                                                    Offset(w - 16.dp.toPx(), horizonTopY + bottomZoneH * 0.16f) to 2.9.dp.toPx()
                                                )
                                                val nyStarPaths = nyStarCoords.map { (c, outerR) ->
                                                    val innerR = outerR * 0.32f
                                                    Path().apply {
                                                        moveTo(c.x, c.y - outerR)
                                                        lineTo(c.x + innerR, c.y - innerR)
                                                        lineTo(c.x + outerR, c.y)
                                                        lineTo(c.x + innerR, c.y + innerR)
                                                        lineTo(c.x, c.y + outerR)
                                                        lineTo(c.x - innerR, c.y + innerR)
                                                        lineTo(c.x - outerR, c.y)
                                                        lineTo(c.x - innerR, c.y - innerR)
                                                        close()
                                                    }
                                                }
                                                val nyStarColor = if (isDarkTheme) Color(0xFFFFE066) else Color(0xFFD97706)

                                                onDrawBehind {
                                                    drawRect(brush = topTwilightBrush)
                                                    drawRect(brush = bottomNightBrush)

                                                    // 顶部垂落星雨与流苏金线
                                                    drawPath(path = topArcPath, color = topArcColor, style = topArcStroke)
                                                    for (idx in 0 until tasselCount) {
                                                        val wave = 0.38f + 0.62f * (0.5f + 0.5f * sin((glowPhase * 2f * PI + idx * 0.92).toDouble()).toFloat())
                                                        drawLine(
                                                            color = tasselThreadColor,
                                                            start = tasselStarts[idx],
                                                            end = tasselEnds[idx],
                                                            strokeWidth = tasselStroke.width,
                                                            cap = StrokeCap.Round
                                                        )
                                                        drawCircle(
                                                            brush = tasselStarGlowBrushes[idx],
                                                            radius = tasselStarGlowRadius,
                                                            center = tasselEnds[idx],
                                                            alpha = wave
                                                        )
                                                        drawPath(
                                                            path = tasselStarPaths[idx],
                                                            color = tasselStarColor.copy(alpha = wave * 0.90f)
                                                        )
                                                    }

                                                    // 底部弧形夜空地平线
                                                    drawPath(path = horizonPath, color = horizonFillColor)
                                                    drawPath(path = horizonEdgePath, color = horizonEdgeColor, style = horizonEdgeStroke)

                                                    // 副烟花（珊瑚紫金）错峰绽放呼吸
                                                    val subWave = 0.5f + 0.5f * sin((glowPhase * 2f * PI + PI * 0.85).toDouble()).toFloat()
                                                    val subScale = 0.84f + 0.18f * subWave
                                                    val subAlpha = 0.55f + 0.40f * subWave
                                                    withTransform({
                                                        scale(scaleX = subScale, scaleY = subScale, pivot = fwSubCenter)
                                                    }) {
                                                        drawCircle(
                                                            brush = fwSubGlowBrush,
                                                            radius = fwSubR * 1.18f,
                                                            center = fwSubCenter,
                                                            alpha = subAlpha
                                                        )
                                                        drawPath(path = fwSubSecondaryPath, color = fwSubSecondaryColor.copy(alpha = subAlpha * 0.85f), style = fwSubSecondaryStroke)
                                                        drawPath(path = fwSubPrimaryPath, color = fwSubPrimaryColor.copy(alpha = subAlpha), style = fwSubPrimaryStroke)
                                                        fwSubDots.forEach { dot ->
                                                            drawCircle(color = fwSubDotColor.copy(alpha = subAlpha), radius = fwSubDotR, center = dot)
                                                        }
                                                    }

                                                    // 主烟花（琥珀鎏金）错峰绽放呼吸
                                                    val mainWave = 0.5f + 0.5f * sin((glowPhase * 2f * PI).toDouble()).toFloat()
                                                    val mainScale = 0.86f + 0.16f * mainWave
                                                    val mainAlpha = 0.62f + 0.36f * mainWave
                                                    withTransform({
                                                        scale(scaleX = mainScale, scaleY = mainScale, pivot = fwMainCenter)
                                                    }) {
                                                        drawCircle(
                                                            brush = fwMainGlowBrush,
                                                            radius = fwMainR * 1.15f,
                                                            center = fwMainCenter,
                                                            alpha = mainAlpha
                                                        )
                                                        drawPath(path = fwMainSecondaryPath, color = fwMainSecondaryColor.copy(alpha = mainAlpha * 0.88f), style = fwMainSecondaryStroke)
                                                        drawPath(path = fwMainPrimaryPath, color = fwMainPrimaryColor.copy(alpha = mainAlpha), style = fwMainPrimaryStroke)
                                                        fwMainDots.forEach { dot ->
                                                            drawCircle(color = fwMainPrimaryColor.copy(alpha = mainAlpha), radius = fwMainDotR, center = dot)
                                                        }
                                                    }

                                                    // 底部 4 颗微闪四角星芒
                                                    nyStarPaths.forEachIndexed { idx, sPath ->
                                                        val sWave = 0.35f + 0.65f * (0.5f + 0.5f * sin((glowPhase * 2f * PI + idx * 1.45).toDouble()).toFloat())
                                                        drawPath(
                                                            path = sPath,
                                                            color = nyStarColor.copy(alpha = sWave * (if (isDarkTheme) 0.82f else 0.72f))
                                                        )
                                                    }
                                                }
                                            }
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.size(56.dp)) {
                                            Spacer(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .drawWithCache {
                                                        val w = size.width
                                                        val h = size.height
                                                        if (w <= 0f || h <= 0f) {
                                                            return@drawWithCache onDrawBehind {}
                                                        }

                                                        // 将 24x24 原始坐标系映射至画布中偏左下区域，为右上方帽尖与声波预留边界
                                                        val sc = (w * 0.72f) / 24f
                                                        val ox = 1.5.dp.toPx()
                                                        val oy = h - 22.5f * sc - 1.5.dp.toPx()

                                                        // 严格还原桌面 megaphone.svg 的 3 条几何轮廓路径
                                                        val bodyPath = PathParser().parsePathString(
                                                            "M11 6a13 13 0 0 0 8.4-2.8A1 1 0 0 1 21 4v12a1 1 0 0 1-1.6.8A13 13 0 0 0 11 14H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2z"
                                                        ).toPath()
                                                        val handlePath = PathParser().parsePathString(
                                                            "M6 14a12 12 0 0 0 2.4 7.2 2 2 0 0 0 3.2-2.4A8 8 0 0 1 10 14"
                                                        ).toPath()
                                                        val dividerPath = PathParser().parsePathString("M8 6v8").toPath()
                                                        val tailChamberPath = PathParser().parsePathString(
                                                            "M8 6H5a2 2 0 0 0-2 2v4a2 2 0 0 0 2 2h3z"
                                                        ).toPath()

                                                        // 液态玻璃内填与渐变圆头描边
                                                        val bodyFillBrush = Brush.linearGradient(
                                                            colors = listOf(
                                                                Color(0xFF10B981).copy(alpha = if (isDarkTheme) 0.32f else 0.24f),
                                                                Color(0xFF34D399).copy(alpha = if (isDarkTheme) 0.22f else 0.16f)
                                                            ),
                                                            start = Offset(3f, 3f),
                                                            end = Offset(21f, 17f)
                                                        )
                                                        val tailFillColor = Color(0xFF059669).copy(alpha = if (isDarkTheme) 0.26f else 0.18f)
                                                        val handleFillColor = Color(0xFF34D399).copy(alpha = if (isDarkTheme) 0.18f else 0.12f)
                                                        val strokeBrush = Brush.linearGradient(
                                                            colors = listOf(Color(0xFF059669), Color(0xFF10B981)),
                                                            start = Offset(3f, 4f),
                                                            end = Offset(21f, 18f)
                                                        )
                                                        val mainStroke = Stroke(
                                                            width = 2.35.dp.toPx() / sc,
                                                            cap = StrokeCap.Round,
                                                            join = StrokeJoin.Round
                                                        )

                                                        // 喇叭口声波与右下迷你四角星芒
                                                        val waveColor = Color(0xFF10B981).copy(alpha = if (isDarkTheme) 0.85f else 0.78f)
                                                        val waveStroke = Stroke(
                                                            width = 1.75.dp.toPx() / sc,
                                                            cap = StrokeCap.Round
                                                        )
                                                        val starCx = 26.6f
                                                        val starCy = 17.6f
                                                        val starOuterR = 2.3f
                                                        val starInnerR = 0.78f
                                                        val miniStarPath = Path().apply {
                                                            moveTo(starCx, starCy - starOuterR)
                                                            lineTo(starCx + starInnerR, starCy - starInnerR)
                                                            lineTo(starCx + starOuterR, starCy)
                                                            lineTo(starCx + starInnerR, starCy + starInnerR)
                                                            lineTo(starCx, starCy + starOuterR)
                                                            lineTo(starCx - starInnerR, starCy + starInnerR)
                                                            lineTo(starCx - starOuterR, starCy)
                                                            lineTo(starCx - starInnerR, starCy - starInnerR)
                                                            close()
                                                        }
                                                        val miniStarColor = when (holidaySkin) {
                                                            AnnouncementHolidaySkin.CHRISTMAS -> Color(0xFFF59E0B)
                                                            AnnouncementHolidaySkin.NEW_YEAR_EVE -> Color(0xFFFFE066)
                                                            AnnouncementHolidaySkin.DEFAULT -> Color(0xFF10B981)
                                                        }

                                                        // 直接戴在喇叭锥筒右上方斜坡 (13.2, 5.5) -> (21.2, 3.6) 的圣诞帽
                                                        val hatPath = Path().apply {
                                                            moveTo(13.6f, 5.2f)
                                                            quadraticTo(16.4f, -1.8f, 23.8f, -1.6f)
                                                            quadraticTo(22.2f, 1.4f, 20.8f, 3.7f)
                                                            close()
                                                        }
                                                        val hatBrush = Brush.linearGradient(
                                                            colors = listOf(Color(0xFFEF4444), Color(0xFFDC2626)),
                                                            start = Offset(14f, -1.6f),
                                                            end = Offset(21f, 5f)
                                                        )
                                                        val brimStart = Offset(13.2f, 5.5f)
                                                        val brimEnd = Offset(21.2f, 3.6f)
                                                        val brimBaseW = 3.1f
                                                        val outlinePx = 0.8.dp.toPx() / sc
                                                        val brimOutlineColor = Color(0xFFCBD5E1)
                                                        val pomCenter = Offset(24.2f, -1.1f)
                                                        val pomRadius = 1.9f
                                                        val hatPivot = Offset(17.2f, 4.6f)

                                                        // 跨年夜专属：星夜紫与香槟金条纹派对尖顶帽 + 帽尖四角星 + 右侧彩纸屑
                                                        val partyHatPath = Path().apply {
                                                            moveTo(13.5f, 5.3f)
                                                            lineTo(22.8f, -2.6f)
                                                            lineTo(20.9f, 3.7f)
                                                            close()
                                                        }
                                                        val partyHatBrush = Brush.linearGradient(
                                                            colors = listOf(Color(0xFF7C3AED), Color(0xFF4F46E5)),
                                                            start = Offset(14f, -2.5f),
                                                            end = Offset(21f, 5f)
                                                        )
                                                        val partyStripe1Start = Offset(15.6f, 3.5f)
                                                        val partyStripe1End = Offset(21.4f, 1.9f)
                                                        val partyStripe2Start = Offset(18.0f, 1.4f)
                                                        val partyStripe2End = Offset(22.0f, 0.1f)
                                                        val partyStripeColor = Color(0xFFFDE68A)
                                                        val partyStripeStroke = Stroke(width = 1.15f, cap = StrokeCap.Round)
                                                        val partyBrimWavePath = Path().apply {
                                                            moveTo(13.2f, 5.5f)
                                                            quadraticTo(15.2f, 4.1f, 17.2f, 4.55f)
                                                            quadraticTo(19.2f, 5.0f, 21.2f, 3.6f)
                                                        }
                                                        val partyBrimOutlineStroke = Stroke(width = brimBaseW + outlinePx * 2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                                        val partyBrimFillStroke = Stroke(width = brimBaseW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                                        val partyBrimFillColor = Color(0xFFFFFBEB)
                                                        val partyTipCx = 23.0f
                                                        val partyTipCy = -2.8f
                                                        val partyTipOuterR = 2.3f
                                                        val partyTipInnerR = 0.78f
                                                        val partyTipStarPath = Path().apply {
                                                            moveTo(partyTipCx, partyTipCy - partyTipOuterR)
                                                            lineTo(partyTipCx + partyTipInnerR, partyTipCy - partyTipInnerR)
                                                            lineTo(partyTipCx + partyTipOuterR, partyTipCy)
                                                            lineTo(partyTipCx + partyTipInnerR, partyTipCy + partyTipInnerR)
                                                            lineTo(partyTipCx, partyTipCy + partyTipOuterR)
                                                            lineTo(partyTipCx - partyTipInnerR, partyTipCy + partyTipInnerR)
                                                            lineTo(partyTipCx - partyTipOuterR, partyTipCy)
                                                            lineTo(partyTipCx - partyTipInnerR, partyTipCy - partyTipInnerR)
                                                            close()
                                                        }
                                                        val partyTipStarColor = Color(0xFFFFE066)
                                                        val partyTipGlowBrush = Brush.radialGradient(
                                                            colors = listOf(Color(0xFFFFE066).copy(alpha = 0.75f), Color.Transparent),
                                                            center = Offset(partyTipCx, partyTipCy),
                                                            radius = 4.2f
                                                        )
                                                        val confettiSpecs = listOf(
                                                            Triple(Offset(28.6f, 5.2f), 28f, Color(0xFFFBBF24)),
                                                            Triple(Offset(30.4f, 10.6f), -22f, Color(0xFFFB7185)),
                                                            Triple(Offset(28.0f, 14.8f), 36f, Color(0xFF34D399))
                                                        )
                                                        val confettiSize = Size(2.3f, 1.25f)
                                                        val confettiCorner = CornerRadius(0.45f)

                                                        onDrawBehind {
                                                            withTransform({
                                                                translate(left = ox, top = oy)
                                                                scale(scaleX = sc, scaleY = sc, pivot = Offset.Zero)
                                                            }) {
                                                                // 1. 液态玻璃内填
                                                                drawPath(path = handlePath, color = handleFillColor)
                                                                drawPath(path = bodyPath, brush = bodyFillBrush)
                                                                drawPath(path = tailChamberPath, color = tailFillColor)

                                                                // 2. 渐变圆头描边
                                                                drawPath(path = handlePath, brush = strokeBrush, style = mainStroke)
                                                                drawPath(path = bodyPath, brush = strokeBrush, style = mainStroke)
                                                                drawPath(path = dividerPath, brush = strokeBrush, style = mainStroke)

                                                                // 3. 喇叭口声波与迷你四角星芒
                                                                drawArc(
                                                                    color = waveColor,
                                                                    startAngle = -36f,
                                                                    sweepAngle = 72f,
                                                                    useCenter = false,
                                                                    topLeft = Offset(19.6f, 6.2f),
                                                                    size = Size(6.8f, 7.6f),
                                                                    style = waveStroke
                                                                )
                                                                drawArc(
                                                                    color = waveColor.copy(alpha = 0.55f),
                                                                    startAngle = -34f,
                                                                    sweepAngle = 68f,
                                                                    useCenter = false,
                                                                    topLeft = Offset(19.8f, 4.2f),
                                                                    size = Size(9.8f, 11.6f),
                                                                    style = waveStroke
                                                                )
                                                                drawPath(path = miniStarPath, color = miniStarColor)

                                                                // 4. 节日专属挂件：圣诞帽 / 跨年派对尖顶帽（含 ±2.5° 克制微摆）
                                                                if (holidaySkin == AnnouncementHolidaySkin.CHRISTMAS) {
                                                                    val swayDeg = 2.5f * sin((glowPhase * 2f * PI).toDouble()).toFloat()
                                                                    withTransform({
                                                                        rotate(degrees = swayDeg, pivot = hatPivot)
                                                                    }) {
                                                                        drawPath(path = hatPath, brush = hatBrush)
                                                                        // 帽檐浅暖灰外描边 + 白色蓬松内芯，略微盖住喇叭上沿绿边
                                                                        drawLine(
                                                                            color = brimOutlineColor,
                                                                            start = brimStart,
                                                                            end = brimEnd,
                                                                            strokeWidth = brimBaseW + outlinePx * 2f,
                                                                            cap = StrokeCap.Round
                                                                        )
                                                                        drawLine(
                                                                            color = Color.White,
                                                                            start = brimStart,
                                                                            end = brimEnd,
                                                                            strokeWidth = brimBaseW,
                                                                            cap = StrokeCap.Round
                                                                        )
                                                                        // 末端白色绒球 + 浅暖灰细描边
                                                                        drawCircle(
                                                                            color = brimOutlineColor,
                                                                            radius = pomRadius + outlinePx,
                                                                            center = pomCenter
                                                                        )
                                                                        drawCircle(
                                                                            color = Color.White,
                                                                            radius = pomRadius,
                                                                            center = pomCenter
                                                                        )
                                                                    }
                                                                } else if (holidaySkin == AnnouncementHolidaySkin.NEW_YEAR_EVE) {
                                                                    val swayDeg = 2.5f * sin((glowPhase * 2f * PI).toDouble()).toFloat()
                                                                    withTransform({
                                                                        rotate(degrees = swayDeg, pivot = hatPivot)
                                                                    }) {
                                                                        drawPath(path = partyHatPath, brush = partyHatBrush)
                                                                        drawLine(
                                                                            color = partyStripeColor,
                                                                            start = partyStripe1Start,
                                                                            end = partyStripe1End,
                                                                            strokeWidth = partyStripeStroke.width,
                                                                            cap = StrokeCap.Round
                                                                        )
                                                                        drawLine(
                                                                            color = partyStripeColor,
                                                                            start = partyStripe2Start,
                                                                            end = partyStripe2End,
                                                                            strokeWidth = partyStripeStroke.width,
                                                                            cap = StrokeCap.Round
                                                                        )
                                                                        drawPath(path = partyBrimWavePath, color = brimOutlineColor, style = partyBrimOutlineStroke)
                                                                        drawPath(path = partyBrimWavePath, color = partyBrimFillColor, style = partyBrimFillStroke)
                                                                        val tipPulse = 0.65f + 0.35f * sin((glowPhase * 2f * PI).toDouble()).toFloat()
                                                                        drawCircle(
                                                                            brush = partyTipGlowBrush,
                                                                            radius = 4.2f,
                                                                            center = Offset(partyTipCx, partyTipCy),
                                                                            alpha = tipPulse
                                                                        )
                                                                        drawPath(path = partyTipStarPath, color = partyTipStarColor)
                                                                    }
                                                                    // 声波外侧 3 枚倾斜迷你彩纸屑
                                                                    confettiSpecs.forEach { (center, deg, cColor) ->
                                                                        withTransform({
                                                                            rotate(degrees = deg, pivot = center)
                                                                        }) {
                                                                            drawRoundRect(
                                                                                color = cColor,
                                                                                topLeft = Offset(center.x - confettiSize.width * 0.5f, center.y - confettiSize.height * 0.5f),
                                                                                size = confettiSize,
                                                                                cornerRadius = confettiCorner
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column {
                                            Text(
                                                text = "公告",
                                                fontSize = 21.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = titleTextColor
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                val isHolidayCountdown = holidaySkin != AnnouncementHolidaySkin.DEFAULT &&
                                                    announcementSubLabel != "2026年12月16日"
                                                Text(
                                                    text = announcementSubLabel,
                                                    fontSize = 13.sp,
                                                    fontWeight = if (isHolidayCountdown) FontWeight.Medium else FontWeight.Normal,
                                                    color = dateTextColor
                                                )
                                                if (holidaySkin != AnnouncementHolidaySkin.DEFAULT) {
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    val pillBgColor = if (holidaySkin == AnnouncementHolidaySkin.NEW_YEAR_EVE) {
                                                        Color(0xFF7C3AED).copy(alpha = if (isDarkTheme) 0.24f else 0.12f)
                                                    } else {
                                                        Color(0xFFF5D076).copy(alpha = if (isDarkTheme) 0.16f else 0.18f)
                                                    }
                                                    val pillBorderColor = if (holidaySkin == AnnouncementHolidaySkin.NEW_YEAR_EVE) {
                                                        Color(0xFFFFE066).copy(alpha = 0.78f)
                                                    } else {
                                                        Color(0xFFE5B84B).copy(alpha = 0.75f)
                                                    }
                                                    val pillTextColor = if (holidaySkin == AnnouncementHolidaySkin.NEW_YEAR_EVE) {
                                                        if (isDarkTheme) Color(0xFFFEF08A) else Color(0xFF6D28D9)
                                                    } else {
                                                        if (isDarkTheme) Color(0xFFFDE68A) else Color(0xFFB45309)
                                                    }
                                                    val pillText = if (holidaySkin == AnnouncementHolidaySkin.NEW_YEAR_EVE) {
                                                        "✦ 跨年夜"
                                                    } else {
                                                        "✦ 圣诞节"
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(999.dp))
                                                            .background(pillBgColor)
                                                            .border(
                                                                width = 0.8.dp,
                                                                color = pillBorderColor,
                                                                shape = RoundedCornerShape(999.dp)
                                                            )
                                                            .padding(horizontal = 7.dp, vertical = 2.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = pillText,
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = pillTextColor
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(22.dp))

                                    Text(
                                        text = "v23.0 更新公告",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = subTitleColor
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        v23AnnouncementItems.filter { it.isNotBlank() }.forEachIndexed { index, content ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Text(
                                                    text = "${index + 1}. ",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    lineHeight = 22.sp,
                                                    color = bodyTextColor
                                                )
                                                Text(
                                                    text = content,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Normal,
                                                    lineHeight = 22.sp,
                                                    color = bodyTextColor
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
                // 🛡️ [跨页面切换防穿模白盾：White Shield Isolation]
                // 【灵魂三问】：
                // 1. 这是什么？
                //    - 这是 Aura 21.0 独创的物理层级防穿模保护层（处于 Z 轴 9f）。
                // 2. 它能干什么？
                //    - 当任意二级全屏页面（纪念大树、版本时间线、设置中心、卡片编辑页）开启时同步淡入；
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
                            .background(if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)) // 💡 统一页面底色防穿模隔离盾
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
                            liquidBackdropState = liquidBackdropState,
                            underlayProgressProvider = { memorialUnderlayFraction.floatValue },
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

                // 🌟 Tab 2 二级全屏自定义编辑页面（统一接入 AuraPredictiveBackContainer 预测式侧滑与纪念树双层视差）
                var isMemorialBackEnabled by remember { mutableStateOf(true) }
                LaunchedEffect(editingMemorialCard == null) {
                    if (editingMemorialCard == null) {
                        isMemorialBackEnabled = true
                    }
                }
                AuraPredictiveBackContainer(
                    visible = editingMemorialCard != null,
                    modifier = Modifier.zIndex(12f),
                    backEnabled = isMemorialBackEnabled,
                    enableEdgeFeather = true,
                    onUnderlayProgressChanged = { memorialUnderlayFraction.floatValue = it },
                    onDismiss = { editingMemorialCard = null }
                ) { requestDismiss ->
                    val cardToRender = editingMemorialCard
                    if (cardToRender != null) {
                        val memorialRepo = remember { MemorialRepository.getInstance(context) }
                        MemorialCardEditScreen(
                            initialCard = cardToRender,
                            onBackEnabledChanged = { isMemorialBackEnabled = it },
                            onSaveCard = { updatedCard ->
                                if (editingMemorialCard != null) {
                                    scope.launch {
                                        memorialRepo.saveCard(updatedCard)
                                    }
                                    requestDismiss()
                                }
                            },
                            onBack = requestDismiss
                        )
                    }
                }

                // 🌟 Tab 3 版本时间线：全屏可滚动时间轴 + 身份验证器同款顶部/底部渐行模糊
                androidx.compose.animation.AnimatedVisibility(
                    visible = showAlarmDialog,
                    modifier = androidx.compose.ui.Modifier.zIndex(10f),
                    enter = androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(250)),
                    exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(200))
                ) {
                    BackHandler(enabled = selectedAuraVersion == null) {
                        showAlarmDialog = false
                    }

                    val timelineDensity = LocalDensity.current
                    val timelineBg = if (isDarkTheme) Color(0xFF090B0F) else Color(0xFFFAFAFA)
                    val topFadePx = remember(timelineDensity) { with(timelineDensity) { 100.dp.toPx() } }
                    val bottomFadePx = remember(timelineDensity) { with(timelineDensity) { 116.dp.toPx() } }
                    val topAlphaMaskBrush = remember(topFadePx, timelineBg) {
                        Brush.verticalGradient(
                            0.0f to timelineBg.copy(alpha = 0.84f),
                            0.55f to timelineBg.copy(alpha = 0.76f),
                            0.82f to timelineBg.copy(alpha = 0.30f),
                            1.0f to Color.Transparent,
                            startY = 0f,
                            endY = topFadePx
                        )
                    }
                    val bottomAlphaMaskBrush = remember(bottomFadePx, timelineBg) {
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.18f to timelineBg.copy(alpha = 0.30f),
                            0.45f to timelineBg.copy(alpha = 0.76f),
                            1.0f to timelineBg.copy(alpha = 0.84f),
                            startY = 0f,
                            endY = bottomFadePx
                        )
                    }
                    val statusTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    val topPaddingPx = remember(timelineDensity, statusTopPadding) {
                        with(timelineDensity) { (statusTopPadding + 68.dp).toPx() }
                    }
                    val bottomPaddingPx = remember(timelineDensity, navBottomPadding) {
                        with(timelineDensity) { (navBottomPadding + 116.dp).toPx() }
                    }
                    val fallbackItemPitchPx = remember(timelineDensity) {
                        with(timelineDensity) { 114.dp.toPx() }
                    }
                    var isScrubberDragging by remember { mutableStateOf(false) }
                    var scrubFraction by remember { mutableStateOf<Float?>(null) }
                    var scrubberHeightPx by remember { mutableFloatStateOf(1f) }

                    // 基于当前可见卡片均高推算总内容高度，并对 itemPitchPx / viewportHeightPx / maxScrollPx 做 coerceAtLeast(1f) 防除零保护
                    val timelineMetrics by remember(alarmLazyListState, topPaddingPx, bottomPaddingPx, fallbackItemPitchPx) {
                        derivedStateOf {
                            val layoutInfo = alarmLazyListState.layoutInfo
                            val visibleItems = layoutInfo.visibleItemsInfo
                            val itemPitchPx = if (visibleItems.isNotEmpty()) {
                                val avgSize = visibleItems.sumOf { it.size }.toFloat() / visibleItems.size.toFloat()
                                (avgSize + layoutInfo.mainAxisItemSpacing.toFloat()).coerceAtLeast(1f)
                            } else {
                                fallbackItemPitchPx
                            }
                            val totalContentPx = topPaddingPx + auraMilestones.size * itemPitchPx + bottomPaddingPx
                            val viewportHeightPx = (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset)
                                .toFloat()
                                .coerceAtLeast(1f)
                            val maxScrollPx = (totalContentPx - viewportHeightPx).coerceAtLeast(1f)
                            itemPitchPx to maxScrollPx
                        }
                    }

                    // 归一化列表滚动进度 [0f, 1f]，并与左侧拖拽进度 scrubFraction 合并映射为 displayProgress
                    val scrollProgress by remember(alarmLazyListState) {
                        derivedStateOf {
                            val (itemPitchPx, maxScrollPx) = timelineMetrics
                            val currentScrollPx =
                                alarmLazyListState.firstVisibleItemIndex * itemPitchPx +
                                    alarmLazyListState.firstVisibleItemScrollOffset.toFloat()
                            (currentScrollPx / maxScrollPx).coerceIn(0f, 1f)
                        }
                    }

                    val displayProgress = scrubFraction ?: scrollProgress
                    val latestAccentColor = remember { auraMilestones.first().accentColor }
                    val scrubberView = LocalView.current
                    var chargeSurge by remember { mutableFloatStateOf(0f) }
                    val fullChargePulse = remember { Animatable(0f) }
                    var hasTriggeredFullCharge by remember { mutableStateOf(false) }

                    // 满充共鸣滞回防抖：displayProgress >= 0.995f 时触发单次触觉反馈与 520ms 扫光脉冲，回落至 < 0.95f 方可复位
                    LaunchedEffect(displayProgress) {
                        if (displayProgress >= 0.995f && !hasTriggeredFullCharge) {
                            hasTriggeredFullCharge = true
                            AuraHaptics.tick(scrubberView)
                            fullChargePulse.snapTo(1f)
                            fullChargePulse.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
                            )
                        } else if (displayProgress < 0.95f) {
                            hasTriggeredFullCharge = false
                        }
                    }

                    val isActivelyMoving = alarmLazyListState.isScrollInProgress || isScrubberDragging
                    val latestDisplayProgress by rememberUpdatedState(displayProgress)
                    LaunchedEffect(isActivelyMoving) {
                        var lastNanos = 0L
                        var prevProgress = latestDisplayProgress
                        while (isActivelyMoving || chargeSurge > 0.005f) {
                            withFrameNanos { nowNanos ->
                                if (lastNanos != 0L) {
                                    val dt = ((nowNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                                    val current = latestDisplayProgress
                                    val delta = kotlin.math.abs(current - prevProgress)
                                    prevProgress = current
                                    val instantRate = (delta / dt / 2.2f).coerceIn(0f, 1f)
                                    val targetSurge = if (isActivelyMoving) {
                                        maxOf(instantRate, if (isScrubberDragging) 0.25f else 0f)
                                    } else {
                                        0f
                                    }
                                    val lerpFactor = if (targetSurge > chargeSurge) {
                                        (dt * 14f).coerceIn(0f, 1f)
                                    } else {
                                        (dt * 6f).coerceIn(0f, 1f)
                                    }
                                    val next = chargeSurge + (targetSurge - chargeSurge) * lerpFactor
                                    chargeSurge = if (next < 0.003f && targetSurge == 0f) 0f else next
                                }
                                lastNanos = nowNanos
                            }
                        }
                    }

                    var starAccumPhase by remember { mutableFloatStateOf(0f) }
                    var waveAccumPhase by remember { mutableFloatStateOf(0f) }
                    var twinkleAccumRad by remember { mutableFloatStateOf(0f) }
                    // Tab 3 实际前台无遮挡活跃态：进入二级详情页或被开屏/公告/应用锁遮挡时立即挂起星尘与流光协程
                    val isTimelineActive = showAlarmDialog &&
                        selectedAuraVersion == null &&
                        !showSplashOverlay &&
                        !showAnnouncementDialog &&
                        !isLocked
                    // 基于 withFrameNanos 进行帧率无关的连续相位累加（% 1f 防浮点溢出），并按 lateBoost (50% -> 100%) 阶梯加速
                    LaunchedEffect(Unit) {
                        snapshotFlow { isTimelineActive }.collectLatest { active ->
                            if (active) {
                                var lastNanos = 0L
                                while (true) {
                                    withFrameNanos { nowNanos ->
                                        if (lastNanos != 0L) {
                                            val dtSeconds = ((nowNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                                            val lateBoost = ((latestDisplayProgress - 0.5f) / 0.5f).coerceIn(0f, 1f)
                                            val starSpeedPerSec = 0.10f + 0.16f * lateBoost + 0.26f * chargeSurge
                                            val waveSpeedPerSec = (1f / 2.2f) * (1f + 0.45f * lateBoost + 0.35f * chargeSurge)
                                            starAccumPhase = (starAccumPhase + dtSeconds * starSpeedPerSec) % 1f
                                            waveAccumPhase = (waveAccumPhase + dtSeconds * waveSpeedPerSec) % 1f
                                            twinkleAccumRad = (twinkleAccumRad + dtSeconds * (2.85f + 1.8f * lateBoost)) % 6.2831855f
                                        }
                                        lastNanos = nowNanos
                                    }
                                }
                            }
                        }
                    }
                    val shimmerBandPx = remember(timelineDensity) { with(timelineDensity) { 72.dp.toPx() } }
                    val shimmerBrush = remember(shimmerBandPx) {
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.35f to Color.White.copy(alpha = 0.24f),
                            0.50f to Color.White.copy(alpha = 0.58f),
                            0.65f to Color.White.copy(alpha = 0.24f),
                            1.0f to Color.Transparent,
                            startY = 0f,
                            endY = shimmerBandPx
                        )
                    }
                    val baseOpaqueAccent = remember(latestAccentColor) { latestAccentColor.copy(alpha = 1f) }
                    val pearlCrescentColor = remember(baseOpaqueAccent) {
                        lerp(baseOpaqueAccent, Color.White, 0.82f)
                    }
                    val pearlInnerRingColor = remember(baseOpaqueAccent) {
                        lerp(baseOpaqueAccent, Color.White, 0.45f)
                    }
                    val energyTubeBrush = remember(baseOpaqueAccent) {
                        Brush.verticalGradient(
                            0.0f to lerp(baseOpaqueAccent, Color.White, 0.28f),
                            0.50f to baseOpaqueAccent.copy(alpha = 0.96f),
                            1.0f to lerp(baseOpaqueAccent, Color.Black, 0.22f),
                            startY = 0f,
                            endY = 100f
                        )
                    }
                    val energyDeepBoostBrush = remember(baseOpaqueAccent) {
                        val mid = baseOpaqueAccent.copy(alpha = 0.45f)
                        val deep = lerp(baseOpaqueAccent, Color.Black, 0.22f)
                        Brush.verticalGradient(
                            0.0f to mid,
                            0.55f to deep.copy(alpha = 0.82f),
                            1.0f to deep,
                            startY = 0f,
                            endY = 100f
                        )
                    }
                    val stardustCount = 18
                    val stardustX = remember {
                        FloatArray(stardustCount) { i ->
                            0.2f + (((i * 37 + 13) % 19) / 18f) * 0.6f
                        }
                    }
                    val stardustY = remember {
                        FloatArray(stardustCount) { i ->
                            ((i * 53 + 7) % 29) / 29f
                        }
                    }
                    val stardustRadiusDp = remember {
                        FloatArray(stardustCount) { i ->
                            1.0f + (((i * 17 + 5) % 11) / 10f) * 1.2f
                        }
                    }
                    val stardustPhase = remember {
                        FloatArray(stardustCount) { i ->
                            (i.toFloat() / stardustCount.toFloat()) * 6.2831855f
                        }
                    }
                    val tubeClipPath = remember { Path() }
                    val pearlInnerRingStroke = remember(timelineDensity) {
                        Stroke(width = with(timelineDensity) { 1.dp.toPx() })
                    }
                    val pearlCrescentStroke = remember(timelineDensity) {
                        Stroke(width = with(timelineDensity) { 1.4.dp.toPx() }, cap = StrokeCap.Round)
                    }
                    val rippleStrokeLevels = remember(timelineDensity) {
                        Array(16) { idx ->
                            val t = idx / 15f
                            Stroke(width = with(timelineDensity) { (0.6f + 1.6f * t).dp.toPx() })
                        }
                    }

                    val pearlShadowColor = if (isDarkTheme) {
                        Color.Black.copy(alpha = 0.36f)
                    } else {
                        lerp(baseOpaqueAccent, Color.Black, 0.55f).copy(alpha = 0.24f)
                    }
                    val trackInsetPx = remember(timelineDensity) { with(timelineDensity) { 11.dp.toPx() } }

                    val scrubToY: (Float) -> Unit = { touchY ->
                        val usableSpan = (scrubberHeightPx - trackInsetPx * 2f).coerceAtLeast(1f)
                        val fraction = ((touchY - trackInsetPx) / usableSpan).coerceIn(0f, 1f)
                        scrubFraction = fraction
                        val (itemPitchPx, maxScrollPx) = timelineMetrics
                        val targetPx = fraction * maxScrollPx
                        val exactIndex = (targetPx / itemPitchPx).toInt().coerceIn(0, auraMilestones.lastIndex)
                        val exactOffsetPx = (targetPx - exactIndex * itemPitchPx).roundToInt().coerceAtLeast(0)
                        scope.launch {
                            alarmLazyListState.scrollToItem(
                                index = exactIndex,
                                scrollOffset = exactOffsetPx
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(timelineBg)
                            .pointerInput(Unit) { detectTapGestures { } }
                    ) {
                        // 🌟 Tab 3 底层视差容器：跟随二级版本详情页侧滑进度执行 ±14% SharedAxisX 视差推进与同步淡入
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val u = timelineUnderlayFraction
                                    alpha = auraAxisUnderlayAlpha(u)
                                    translationX = auraAxisUnderlayTranslationX(size.width, u)
                                }
                        ) {
                        LazyColumn(
                            state = alarmLazyListState,
                            modifier = Modifier
                                .fillMaxSize()
                                .drawWithContent {
                                    drawContent()
                                    val h = size.height
                                    if (h > 0f) {
                                        val safeTop = topFadePx.coerceAtMost(h * 0.5f)
                                        drawRect(
                                            brush = topAlphaMaskBrush,
                                            topLeft = Offset.Zero,
                                            size = Size(size.width, safeTop)
                                        )
                                        val safeBottom = bottomFadePx.coerceAtMost(h * 0.5f)
                                        withTransform({ translate(top = h - safeBottom) }) {
                                            drawRect(
                                                brush = bottomAlphaMaskBrush,
                                                topLeft = Offset.Zero,
                                                size = Size(size.width, safeBottom)
                                            )
                                        }
                                    }
                                },
                            contentPadding = PaddingValues(
                                start = 52.dp,
                                end = 20.dp,
                                top = statusTopPadding + 68.dp,
                                bottom = navBottomPadding + 116.dp
                            )
                        ) {
                            items(
                                count = auraMilestones.size,
                                key = { index -> auraMilestones[index].version },
                                contentType = { "milestone_item" }
                            ) { index ->
                                val item = auraMilestones[index]
                                AuraVersionTimelineRow(
                                    item = item,
                                    onClick = { selectedAuraVersion = item },
                                    modifier = Modifier.graphicsLayer {
                                        val layoutInfo = alarmLazyListState.layoutInfo
                                        val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
                                        if (itemInfo != null && itemInfo.size > 0) {
                                            val viewportStart = layoutInfo.viewportStartOffset.toFloat()
                                            val viewportEnd = layoutInfo.viewportEndOffset.toFloat()
                                            val itemStart = itemInfo.offset.toFloat()
                                            val itemEnd = itemStart + itemInfo.size.toFloat()
                                            val topFadeZone = topFadePx.coerceAtLeast(1f)
                                            val bottomFadeZone = bottomFadePx.coerceAtLeast(1f)
                                            val topVisibility = ((itemEnd - viewportStart) / topFadeZone).coerceIn(0f, 1f)
                                            val bottomVisibility = ((viewportEnd - itemStart) / bottomFadeZone).coerceIn(0f, 1f)
                                            val visibility = minOf(topVisibility, bottomVisibility)
                                            alpha = 0.22f + 0.78f * visibility
                                            val scale = 0.96f + 0.04f * visibility
                                            scaleX = scale
                                            scaleY = scale
                                        }
                                    }
                                )
                            }
                        }

                        // 左侧独立叠加：宽体琉璃胶囊光谱能量管（22.dp 宽 + 16.dp 内嵌纯白实心圆珠 + 管内星尘微粒）
                        Canvas(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(
                                    start = 10.dp,
                                    top = statusTopPadding + 74.dp,
                                    bottom = navBottomPadding + 120.dp
                                )
                                .width(32.dp)
                                .fillMaxHeight()
                                .onSizeChanged { scrubberHeightPx = it.height.toFloat().coerceAtLeast(1f) }
                                .pointerInput(auraMilestones.size) {
                                    detectTapGestures(
                                        onPress = { offset ->
                                            isScrubberDragging = true
                                            scrubToY(offset.y)
                                            tryAwaitRelease()
                                            isScrubberDragging = false
                                            scrubFraction = null
                                        }
                                    )
                                }
                                .pointerInput(auraMilestones.size) {
                                    detectVerticalDragGestures(
                                        onDragStart = { offset ->
                                            isScrubberDragging = true
                                            scrubToY(offset.y)
                                        },
                                        onDragEnd = {
                                            isScrubberDragging = false
                                            scrubFraction = null
                                        },
                                        onDragCancel = {
                                            isScrubberDragging = false
                                            scrubFraction = null
                                        },
                                        onVerticalDrag = { change, _ ->
                                            change.consume()
                                            scrubToY(change.position.y)
                                        }
                                    )
                                }
                        ) {
                            val trackW = 22.dp.toPx()
                            if (size.width <= 0f || size.height <= trackW) return@Canvas
                            val centerX = size.width * 0.5f
                            val trackRadius = trackW * 0.5f
                            val trackLeft = centerX - trackRadius
                            val trackSpan = (size.height - trackInsetPx * 2f).coerceAtLeast(1f)
                            val rawThumbCenterY = trackInsetPx + displayProgress * trackSpan
                            val maxH = size.height.coerceAtLeast(trackW)
                            val activeHeight = (rawThumbCenterY + trackRadius).coerceIn(trackW, maxH)
                            val thumbCenterY = activeHeight - trackRadius
                            val pulseValue = fullChargePulse.value
                            // 后半段（50% -> 100%）阶梯加速因子，驱动深色渐变、星尘密度与内环高光增强
                            val lateStageBoost = ((displayProgress - 0.5f) / 0.5f).coerceIn(0f, 1f)

                            // 1. 纯粹三阶同色系能量进度条本体 + 双波段流光 + 后半段阶梯增强星尘 + 满充冲击扫光
                            tubeClipPath.rewind()
                            tubeClipPath.asAndroidPath().addRoundRect(
                                trackLeft,
                                0f,
                                trackLeft + trackW,
                                activeHeight,
                                trackRadius,
                                trackRadius,
                                android.graphics.Path.Direction.CW
                            )
                            clipPath(tubeClipPath) {
                                val tubeScaleY = (size.height / 100f).coerceAtLeast(0.01f)
                                withTransform({ scale(scaleX = 1f, scaleY = tubeScaleY, pivot = Offset.Zero) }) {
                                    drawRect(
                                        brush = energyTubeBrush,
                                        topLeft = Offset(trackLeft, 0f),
                                        size = Size(trackW, 100f)
                                    )
                                    val deepAlpha = (lateStageBoost * 0.68f + pulseValue * 0.32f).coerceIn(0f, 1f)
                                    if (deepAlpha > 0.01f) {
                                        drawRect(
                                            brush = energyDeepBoostBrush,
                                            topLeft = Offset(trackLeft, 0f),
                                            size = Size(trackW, 100f),
                                            alpha = deepAlpha
                                        )
                                    }
                                }

                                // 双波段流光巡航（基于单调累加 waveAccumPhase，无缝永动）
                                val wavePhase1 = waveAccumPhase
                                val shimmerStartY1 = -shimmerBandPx + wavePhase1 * (activeHeight + shimmerBandPx)
                                val shimmerAlpha1 = (0.26f + 0.20f * lateStageBoost + 0.42f * chargeSurge + 0.35f * pulseValue)
                                    .coerceIn(0f, 0.95f)
                                withTransform({ translate(top = shimmerStartY1) }) {
                                    drawRect(
                                        brush = shimmerBrush,
                                        topLeft = Offset(trackLeft, 0f),
                                        size = Size(trackW, shimmerBandPx),
                                        alpha = shimmerAlpha1
                                    )
                                }

                                val secondWaveFactor = (lateStageBoost * 0.85f + chargeSurge * 0.5f).coerceIn(0f, 1f)
                                if (secondWaveFactor > 0.05f) {
                                    val wavePhase2 = (wavePhase1 + 0.5f) % 1f
                                    val shimmerStartY2 = -shimmerBandPx + wavePhase2 * (activeHeight + shimmerBandPx)
                                    withTransform({ translate(top = shimmerStartY2) }) {
                                        drawRect(
                                            brush = shimmerBrush,
                                            topLeft = Offset(trackLeft, 0f),
                                            size = Size(trackW, shimmerBandPx),
                                            alpha = (0.42f * secondWaveFactor).coerceIn(0f, 0.65f)
                                        )
                                    }
                                }

                                // 管内 18 颗预分配呼吸星尘微粒（基于单调累加 starAccumPhase 与 twinkleAccumRad，无缝连续漂浮）
                                val starLimitY = (activeHeight - 4.dp.toPx()).coerceAtLeast(0f)
                                val activeStarStep = if (lateStageBoost > 0.25f || chargeSurge > 0.2f) 1 else 2
                                for (i in 0 until stardustCount step activeStarStep) {
                                    val starY = ((stardustY[i] + starAccumPhase) % 1f) * size.height
                                    if (starY <= starLimitY) {
                                        val rawSin = 0.5f + 0.5f * kotlin.math.sin(
                                            twinkleAccumRad + stardustPhase[i]
                                        )
                                        val contrastTwinkle = if (lateStageBoost > 0.01f) {
                                            rawSin * rawSin * (1f - lateStageBoost * 0.3f) + rawSin * (lateStageBoost * 0.3f)
                                        } else {
                                            rawSin
                                        }
                                        val starAlpha = ((0.18f + 0.54f * contrastTwinkle) *
                                            (0.72f + 0.42f * lateStageBoost + 0.50f * chargeSurge + 0.45f * pulseValue))
                                            .coerceIn(0f, 0.96f)
                                        drawCircle(
                                            color = Color.White.copy(alpha = starAlpha),
                                            radius = stardustRadiusDp[i].dp.toPx() * (0.68f + 0.18f * lateStageBoost),
                                            center = Offset(trackLeft + stardustX[i] * trackW, starY)
                                        )
                                    }
                                }

                                // 100% 满充瞬时全管高亮冲击扫光（沿 1f - fullChargePulse.value 从顶部直贯末端）
                                if (pulseValue > 0.01f) {
                                    val sweepProgress = 1f - pulseValue
                                    val sweepY = -shimmerBandPx + sweepProgress * (activeHeight + shimmerBandPx)
                                    withTransform({ translate(top = sweepY) }) {
                                        drawRect(
                                            brush = shimmerBrush,
                                            topLeft = Offset(trackLeft, 0f),
                                            size = Size(trackW, shimmerBandPx),
                                            alpha = (pulseValue * 0.96f).coerceIn(0f, 1f)
                                        )
                                    }
                                }
                            }

                            // 2. 内嵌式纯白实心光珠滑块 + 同色外溢光晕 + 满充扩散波纹环
                            val pearlScale = (1.0f + 0.05f * chargeSurge.coerceIn(0f, 1f) + 0.03f * pulseValue).coerceIn(1f, 1.08f)
                            val pearlRadius = 8.dp.toPx() * pearlScale

                            // 同色外溢光晕（后半段显著增强）
                            val pearlGlowAlpha = (0.18f + 0.34f * lateStageBoost + 0.28f * chargeSurge + 0.36f * pulseValue)
                                .coerceIn(0f, 0.78f)
                            drawCircle(
                                color = baseOpaqueAccent.copy(alpha = pearlGlowAlpha),
                                radius = pearlRadius + (3.5.dp.toPx() + 3.dp.toPx() * lateStageBoost),
                                center = Offset(centerX, thumbCenterY)
                            )

                            // 100% 满充扩散能量波纹环（使用预分配 Stroke 档位消除逐帧对象分配）
                            if (pulseValue > 0.01f) {
                                val rippleProgress = 1f - pulseValue
                                val rippleRadius = pearlRadius + (2.dp.toPx() + 14.dp.toPx() * rippleProgress)
                                val strokeIdx = (pulseValue * 15f).roundToInt().coerceIn(0, 15)
                                drawCircle(
                                    color = baseOpaqueAccent.copy(alpha = (pulseValue * 0.72f).coerceIn(0f, 0.75f)),
                                    radius = rippleRadius,
                                    center = Offset(centerX, thumbCenterY),
                                    style = rippleStrokeLevels[strokeIdx]
                                )
                            }

                            // 柔和弥散阴影
                            drawCircle(
                                color = pearlShadowColor,
                                radius = pearlRadius + 1.5.dp.toPx(),
                                center = Offset(centerX, thumbCenterY + 1.2.dp.toPx())
                            )

                            // 纯白实心圆珠
                            drawCircle(
                                color = Color.White,
                                radius = pearlRadius,
                                center = Offset(centerX, thumbCenterY)
                            )

                            // 后半段内圈同色高光环
                            if (lateStageBoost > 0.05f || pulseValue > 0.01f) {
                                val innerRingAlpha = (0.45f * lateStageBoost + 0.45f * pulseValue).coerceIn(0f, 0.75f)
                                drawCircle(
                                    color = pearlInnerRingColor.copy(alpha = innerRingAlpha),
                                    radius = pearlRadius - 1.5.dp.toPx(),
                                    center = Offset(centerX, thumbCenterY),
                                    style = pearlInnerRingStroke
                                )
                            }

                            // 顶部微弱月牙高光（基于 latestAccentColor 派生）
                            val crescentInset = 2.dp.toPx()
                            drawArc(
                                color = pearlCrescentColor.copy(alpha = 0.85f),
                                startAngle = 210f,
                                sweepAngle = 120f,
                                useCenter = false,
                                topLeft = Offset(centerX - pearlRadius + crescentInset, thumbCenterY - pearlRadius + crescentInset),
                                size = Size((pearlRadius - crescentInset) * 2f, (pearlRadius - crescentInset) * 2f),
                                style = pearlCrescentStroke
                            )
                        }
                        }
                    }
                }

                // 🌟 接入 1｜Tab 3 版本时间线二级全屏更新详情页：双页视差 + 边缘羽化预测性侧滑返回
                // 支持跟手横向拖拽同步推进底层 Tab 3 时间线视差并平滑退场
                var displayedAuraVersion by remember { mutableStateOf<AuraVersionInfo?>(null) }
                if (selectedAuraVersion != null) {
                    displayedAuraVersion = selectedAuraVersion
                }
                AuraPredictiveBackContainer(
                    visible = selectedAuraVersion != null,
                    modifier = Modifier.zIndex(12f),
                    enableEdgeFeather = true,
                    onUnderlayProgressChanged = { timelineUnderlayFraction = it },
                    onDismiss = { selectedAuraVersion = null }
                ) { _ ->
                    displayedAuraVersion?.let { version ->
                        AuraVersionDetailScreen(
                            versionInfo = version
                        )
                    }
                }

                // 4. 沉浸式全屏「排序」页面（双列网格 2D 自由拖拽 + 自动排序 + 清空所有图片）
                var isSortModalOrDragging by remember { mutableStateOf(false) }
                var isSortBackActive by remember { mutableStateOf(false) }
                AuraPredictiveBackContainer(
                    visible = showSortDialog,
                    modifier = Modifier.zIndex(25f),
                    backEnabled = !isSortModalOrDragging,
                    onUnderlayProgressChanged = { homeOverlayUnderlayFraction = it },
                    onPredictiveBackActiveChanged = { isSortBackActive = it },
                    onDismiss = { showSortDialog = false }
                ) { requestDismiss ->
                    ImageSortScreen(
                        currentOrder = itemOrder,
                        uris = selectedImageUris,
                        displayCount = displayCount,
                        isPredictiveBackActive = isSortBackActive,
                        onDismiss = requestDismiss,
                        onModalOrDraggingChange = { isSortModalOrDragging = it },
                        onSave = { newOrder ->
                            itemOrder.clear()
                            itemOrder.addAll(newOrder)
                            saveUrisToDisk() // 自动持久化保存到 DataStore
                        },
                        onClearAll = {
                            pendingUndoItem?.let { item ->
                                if (item.uri.scheme == "file" && selectedImageUris.none { it == item.uri }) {
                                    try { File(item.uri.path ?: "").delete() } catch (_: Exception) {}
                                }
                                pendingUndoItem = null
                            }
                            for (i in 0 until MAX_FRAME_COUNT) {
                                val oldUri = selectedImageUris[i]
                                if (oldUri != null && oldUri.scheme == "file") {
                                    try { File(oldUri.path ?: "").delete() } catch (_: Exception) {}
                                }
                                selectedImageUris[i] = null
                            }
                            saveUrisToDisk()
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
                    var previewSubjectParallaxPx by remember { mutableFloatStateOf(0f) }
                    var zoomResetSignal by remember { mutableIntStateOf(0) }
                    val previewVignetteBrush = remember {
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.65f),
                                Color.Black.copy(alpha = 0.45f),
                                Color.Black.copy(alpha = 0.75f)
                            )
                        )
                    }

                    FullScreenDialog(
                        onDismiss = { previewUri = null },
                        isZoomed = isCurrentPageZoomed,
                        onResetZoom = { zoomResetSignal++ },
                        onUnderlayProgressChanged = { homeOverlayUnderlayFraction = it },
                        onSubjectParallaxChanged = { previewSubjectParallaxPx = it }
                    ) { pagerModifier, onTriggerExit ->
                        val currentBgIndex =
                            itemOrder.getOrNull(pagerState.currentPage) ?: pagerState.currentPage
                        val currentBgUri = selectedImageUris.getOrNull(currentBgIndex)

                        Box(modifier = Modifier.fillMaxSize()) {
                            // 🌟 纯黑底色 + 高斯模糊流光背景（铺满全屏，由外层 AuraPredictiveBackContainer 统一驱动进出场视差与透明）
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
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
                                    // 叠加一层缓存渐变暗角遮罩，让前景图片更突出且 120Hz 零逐帧分配
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(brush = previewVignetteBrush)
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

                                    val isZoomed = scale > 1.01f
                                    LaunchedEffect(isZoomed, pagerState.currentPage) {
                                        if (pagerState.currentPage == page) {
                                            isCurrentPageZoomed = isZoomed
                                        }
                                    }

                                    // 放大状态下响应侧滑复位指令时，由弹簧动画平滑归位至 1f / Offset.Zero
                                    LaunchedEffect(zoomResetSignal) {
                                        if (zoomResetSignal > 0 && pagerState.currentPage == page) {
                                            scale = 1f; offsetX = 0f; offsetY = 0f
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
                                                .graphicsLayer {
                                                    scaleX = animatedScale
                                                    scaleY = animatedScale
                                                    translationX = animatedOffsetX + previewSubjectParallaxPx
                                                    translationY = animatedOffsetY
                                                }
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
                        isPageVisible = isSettingsOpen && !isSettingsSubScreenOpen,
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

        // 🌟 冷启动治愈蓝脸开屏遮罩层（120Hz GPU 零分配绘制，2350ms 四阶段慢赏退场后自动卸载）
        if (showSplashOverlay && !isAnyLockActive) {
            AuraHealingFaceSplashOverlay(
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

/**
 * 🌟 主页专属底部悬浮液态玻璃「+」正圆按钮 (46.dp x 46.dp)
 * 悬浮于主导航栏右上方（仅在 home 路由显示），复用同源 LiquidBackdropState 折射材质与 300ms 防连点保护。
 */
@Composable
private fun LiquidHomePlusCapsule(
    liquidBackdropState: LiquidBackdropState,
    isNavHapticEnabled: Boolean,
    onClick: () -> Unit
) {
    val density = LocalDensity.current
    val view = LocalView.current
    val isDarkTheme = LocalIsDarkTheme.current

    val capsuleSize = 46.dp
    val capsuleSizePx = with(density) { capsuleSize.toPx() }
    val cornerRadiusPx = capsuleSizePx * 0.5f

    val trackRenderEffect = rememberLiquidTrackRenderEffect(
        widthPx = capsuleSizePx,
        heightPx = capsuleSizePx,
        cornerRadiusPx = cornerRadiusPx,
        blurRadiusPx = with(density) { 5.0.dp.toPx() },
        refractionHeightPx = with(density) { 8.5.dp.toPx() },
        refractionAmountPx = with(density) { 11.5.dp.toPx() },
        dispersionPx = with(density) { 0.48.dp.toPx() },
        isDarkTheme = isDarkTheme
    )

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

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f),
        label = "plusCapsuleScale"
    )
    var lastPlusClickTime by remember { mutableLongStateOf(0L) }

    var capsuleOffsetX by remember { mutableFloatStateOf(0f) }
    var capsuleOffsetY by remember { mutableFloatStateOf(0f) }
    val iconColor = if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFF0F172A)

    Box(
        modifier = Modifier
            .size(capsuleSize)
            .onGloballyPositioned { coordinates ->
                val pos = coordinates.positionInRoot()
                capsuleOffsetX = pos.x
                capsuleOffsetY = pos.y
            }
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin.Center
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    val currentTime = SystemClock.elapsedRealtime()
                    if (currentTime - lastPlusClickTime >= 300L) {
                        lastPlusClickTime = currentTime
                        AuraHaptics.navTap(view, isNavHapticEnabled)
                        onClick()
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    shape = CircleShape
                    clip = true
                    if (trackRenderEffect != null) {
                        renderEffect = trackRenderEffect
                    }
                }
                .drawBehind {
                    val backdrop = liquidBackdropState.graphicsLayer
                    val relX = capsuleOffsetX - liquidBackdropState.rootOffsetX
                    val relY = capsuleOffsetY - liquidBackdropState.rootOffsetY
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(border = containerBorder, shape = CircleShape)
        )

        Icon(
            painter = painterResource(id = R.drawable.ic_plus),
            contentDescription = "添加图片",
            tint = iconColor,
            modifier = Modifier.size(19.dp)
        )
    }
}

// =========================================================================================
// 💊 [底部灵动悬浮胶囊导航栏：ExpandableFab (Liquid Glass Design)]
// 【灵魂三问】：
// 1. 这是什么？
//    - 这是 Aura 21.0 的标志性底部灵动胶囊导航系统（分段式锐利图标 + 双态静止磨砂/运动凸透镜滑块）。
// 2. 它能干什么？
//    - 承载首页、时间树（Tab 2 纪念大树）、版本时间线（Tab 3）、设置（Tab 4）四个分段 Tab；
//    - 采用 iOS 旗舰级“液态玻璃（Liquid Glass）”设计：通过 LiquidBackdropState + AGSL 着色器实时采样折射底层画面，辅以 45° 对角双峰镜面高光描边；
//    - 内部由 sliderCenterX 与 tapPulseAnim / dragProgressAnim 联合驱动，静止态呈磨砂内凹胶囊，滑动与拖拽态切换为溢出轨道的纯透明凸透镜水滴。
// 3. 怎么调整参数？
//    - 尺寸比例：调整 rootHeight(76.dp)、trackWidth(296.dp)、containerHeight(62.dp) 及配套 `+` 胶囊(46.dp)。
//    - 胶囊圆角：调整 containerShape = RoundedCornerShape(31.dp)、restingShape = RoundedCornerShape(26.dp) 与 movingShape = RoundedCornerShape(37.dp)。
//    - 滑块回弹手感：调整 sliderCenterX 动画规范中的 spring(dampingRatio = 0.72f, stiffness = 350f)。
//    - 液态玻璃采样：通过 LiquidBackdropState 实时捕获底层背景并配合 RenderEffect（blur / refraction / dispersion）采样折射。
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
    1 -> R.drawable.ic_nav_tool_case
    2 -> R.drawable.ic_nav_search_sparkles
    else -> R.drawable.ic_nav_settings
}

private fun navTabContentDescription(index: Int): String = when (index) {
    0 -> "首页"
    1 -> "时间树"
    2 -> "版本时间线"
    else -> "设置"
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

    val containerShape = remember { RoundedCornerShape(31.dp) }
    val restingShape = remember { RoundedCornerShape(26.dp) }
    val movingShape = remember { RoundedCornerShape(37.dp) }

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
    val dragSnapChannel = remember { Channel<Float>(Channel.CONFLATED) }

    LaunchedEffect(dragSnapChannel) {
        for (targetX in dragSnapChannel) {
            if (isDragging) {
                sliderCenterX.snapTo(targetX)
            }
        }
    }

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
            var lastDecayFrameNanos = 0L
            while (isDragging) {
                withFrameNanos { nowNanos ->
                    val dt = if (lastDecayFrameNanos == 0L) {
                        0.0083f
                    } else {
                        ((nowNanos - lastDecayFrameNanos) / 1_000_000_000f).coerceIn(0.001f, 0.032f)
                    }
                    lastDecayFrameNanos = nowNanos
                    if (lastDragTimeNanos > 0L && nowNanos - lastDragTimeNanos > 32_000_000L) {
                        val frameDecay = Math.pow(0.78, (dt * 60f).toDouble()).toFloat()
                        dragVelocityPx *= frameDecay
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
            if (targetTab != selectedIndex) {
                AuraHaptics.navTap(view, isNavHapticEnabled)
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

    // 🌟 根容器高度 76.dp，绝不设置 clip = true，允许 74.dp 运动水滴溢出 62.dp 外层轨道上下边界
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

                        dragSnapChannel.trySend(initialCenter)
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
                            AuraHaptics.navTap(view, latestIsNavHapticEnabled)
                        }

                        dragSnapChannel.trySend(nextCenter)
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
                            if (targetTab != lastDragTab) {
                                AuraHaptics.navTap(view, latestIsNavHapticEnabled)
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

        // 1. 外层 62.dp 实时折射高透液态玻璃轨道（仅在轨道内部裁剪）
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
            // 静止态内层磨砂滑块渲染层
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

            // 静止态内层高光描边与微着色层
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = restingTintColor, shape = restingShape)
                    .border(width = 0.85.dp, brush = restingBorderBrush, shape = restingShape)
            )
        }

        // 3. 顶层 4 个 29.dp 锐利单色 Tab 图标矩阵（同步录制进 iconsLayer 供悬浮水滴无模糊折射放大）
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

        // 外层 62.dp 胶囊对角镜面高光玻璃描边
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
            // 运动态纯透明水滴折射层（叠加底层画面与图标图层）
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
// 🪟 [工具类] 全库单一公共侧滑返回容器：AuraPredictiveBackContainer（对齐设置页标杆物理参数）
// =========================================================================================
@Composable
fun AuraPredictiveBackContainer(
    visible: Boolean,
    modifier: Modifier = Modifier,
    backEnabled: Boolean = true,
    enableEdgeFeather: Boolean = false,
    onUnderlayProgressChanged: (Float) -> Unit = {},
    onSubjectParallaxChanged: ((Float) -> Unit)? = null,
    onPredictiveBackActiveChanged: ((Boolean) -> Unit)? = null,
    onExitHalfwayChanged: ((Boolean) -> Unit)? = null,
    onDismiss: () -> Unit,
    content: @Composable (requestDismiss: () -> Unit) -> Unit
) {
    if (!visible) return

    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val isDarkTheme = LocalIsDarkTheme.current
    val maxFeatherPx = with(density) { AURA_AXIS_MAX_FEATHER_DP.dp.toPx() }
    val progress = remember { Animatable(1f) }
    var isDismissing by remember { mutableStateOf(false) }
    var isCanceling by remember { mutableStateOf(false) }
    var isExitTransition by remember { mutableStateOf(false) }
    var gestureGeneration by remember { mutableIntStateOf(0) }
    var containerWidthPx by remember { mutableFloatStateOf(0f) }
    val hasSubjectParallaxCallback = onSubjectParallaxChanged != null
    val latestOnSubjectParallaxChanged by rememberUpdatedState(onSubjectParallaxChanged)
    val hasBackActiveCallback = onPredictiveBackActiveChanged != null
    val latestOnPredictiveBackActiveChanged by rememberUpdatedState(onPredictiveBackActiveChanged)
    val hasExitHalfwayCallback = onExitHalfwayChanged != null
    val latestOnExitHalfwayChanged by rememberUpdatedState(onExitHalfwayChanged)

    DisposableEffect(Unit) {
        onDispose {
            onUnderlayProgressChanged(0f)
            latestOnSubjectParallaxChanged?.invoke(0f)
        }
    }

    LaunchedEffect(Unit) {
        snapshotFlow { auraAxisUnderlayFraction(1f - progress.value, isExitTransition) }
            .collect { onUnderlayProgressChanged(it) }
    }

    LaunchedEffect(hasSubjectParallaxCallback) {
        if (hasSubjectParallaxCallback) {
            snapshotFlow {
                val v = auraAxisOverlayFraction(1f - progress.value, isExitTransition)
                auraAxisSubjectParallaxPx(v, containerWidthPx)
            }.collect { latestOnSubjectParallaxChanged?.invoke(it) }
        }
    }

    if (hasBackActiveCallback) {
        val isBackActive by remember {
            derivedStateOf { isExitTransition && progress.value > 0f && !isDismissing }
        }
        LaunchedEffect(isBackActive) {
            latestOnPredictiveBackActiveChanged?.invoke(isBackActive)
        }
        DisposableEffect(Unit) {
            onDispose {
                latestOnPredictiveBackActiveChanged?.invoke(false)
            }
        }
    }

    if (hasExitHalfwayCallback) {
        val isExitingPastHalf by remember {
            derivedStateOf {
                isExitTransition && auraAxisOverlayFraction(1f - progress.value, true) < 0.55f
            }
        }
        LaunchedEffect(isExitingPastHalf) {
            latestOnExitHalfwayChanged?.invoke(isExitingPastHalf)
        }
        DisposableEffect(Unit) {
            onDispose {
                latestOnExitHalfwayChanged?.invoke(false)
            }
        }
    }

    LaunchedEffect(Unit) {
        isExitTransition = false
        progress.animateTo(
            targetValue = 0f,
            animationSpec = AuraAxisCommitSpringSpec
        )
    }

    LaunchedEffect(backEnabled) {
        if (!backEnabled && !isDismissing && progress.value > 0f) {
            val resetGen = ++gestureGeneration
            isCanceling = true
            try {
                progress.animateTo(
                    targetValue = 0f,
                    animationSpec = AuraAxisCancelSpringSpec
                )
            } finally {
                if (gestureGeneration == resetGen && !isDismissing) {
                    isExitTransition = false
                }
                if (gestureGeneration == resetGen) {
                    isCanceling = false
                }
            }
        }
    }

    val requestDismiss: () -> Unit = {
        if (!isDismissing && !isCanceling) {
            val dismissGen = ++gestureGeneration
            isDismissing = true
            isExitTransition = true
            scope.launch {
                try {
                    progress.animateTo(
                        targetValue = 1f,
                        animationSpec = AuraAxisCommitSpringSpec
                    )
                    onDismiss()
                } finally {
                    if (gestureGeneration == dismissGen) {
                        isExitTransition = false
                    }
                    isDismissing = false
                }
            }
        }
    }

    // 🌟 手势代际令牌 + 退出/回弹互斥锁：退出或取消回弹未完成前消费并拒绝重入提交，防止连滑越级与回弹闪跳
    PredictiveBackHandler(enabled = visible && backEnabled && !isDismissing) { backFlow ->
        val blockedByTransition = isDismissing || isCanceling
        val activeGen = if (!blockedByTransition) ++gestureGeneration else gestureGeneration
        if (!blockedByTransition) {
            isExitTransition = true
        }
        try {
            backFlow.collect { backEvent ->
                if (!blockedByTransition && !isDismissing && !isCanceling && backEnabled && gestureGeneration == activeGen) {
                    progress.snapTo(backEvent.progress.coerceIn(0f, 1f))
                }
            }
            if (!blockedByTransition && backEnabled && !isDismissing && !isCanceling && gestureGeneration == activeGen) {
                requestDismiss()
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            if (!blockedByTransition && !isDismissing && !isCanceling && backEnabled && gestureGeneration == activeGen) {
                isCanceling = true
                scope.launch {
                    try {
                        if (!isDismissing && backEnabled && gestureGeneration == activeGen) {
                            progress.animateTo(
                                targetValue = 0f,
                                animationSpec = AuraAxisCancelSpringSpec
                            )
                        }
                    } finally {
                        if (gestureGeneration == activeGen && !isDismissing) {
                            isExitTransition = false
                        }
                        if (gestureGeneration == activeGen) {
                            isCanceling = false
                        }
                    }
                }
            } else if (!blockedByTransition && !isDismissing && gestureGeneration == activeGen) {
                isExitTransition = false
            }
            throw e
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { containerWidthPx = it.width.toFloat() }
            .pointerInput(isDismissing) {
                if (isDismissing) {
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
            .graphicsLayer {
                val v = auraAxisOverlayFraction(1f - progress.value, isExitTransition)
                alpha = v
                translationX = auraAxisOverlayTranslationX(size.width, v)
            }
            .auraPredictiveEdgeFeather(
                enabled = enableEdgeFeather,
                featherWidthProvider = {
                    val v = auraAxisOverlayFraction(1f - progress.value, isExitTransition)
                    auraAxisEdgeFeatherWidthPx(v, maxFeatherPx)
                },
                edgeColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
            )
    ) {
        content(requestDismiss)
    }
}

// =========================================================================================
// 🪟 [工具类] 大图预览用全屏蒙版（统一复用 AuraPredictiveBackContainer 侧滑进出场，放大态先拦截复位缩放）
// =========================================================================================
@Composable
fun FullScreenDialog(
    onDismiss: () -> Unit,
    isZoomed: Boolean = false,
    onResetZoom: () -> Unit = {},
    onUnderlayProgressChanged: (Float) -> Unit = {},
    onSubjectParallaxChanged: ((Float) -> Unit)? = null,
    content: @Composable (pagerModifier: Modifier, onTriggerExit: () -> Unit) -> Unit
) {
    val view = androidx.compose.ui.platform.LocalView.current
    val context = LocalContext.current
    val isDarkTheme = LocalIsDarkTheme.current
    var isExitingPastHalf by remember { mutableStateOf(false) }

    // 进入预览时将顶部时间/电量图标变为纯白色；浅色主题侧滑过半露出白底时动态反色，退出时自动恢复原有深浅模式
    LaunchedEffect(isExitingPastHalf, isDarkTheme) {
        val window = (context as? android.app.Activity)?.window
        val controller =
            window?.let { androidx.core.view.WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = isExitingPastHalf && !isDarkTheme
    }
    androidx.compose.runtime.DisposableEffect(isDarkTheme) {
        val window = (context as? android.app.Activity)?.window
        val controller =
            window?.let { androidx.core.view.WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = !isDarkTheme
        }
    }

    // 始终保持外层 AuraPredictiveBackContainer 的 PredictiveBackHandler 启用，杜绝放大态穿透退出 App
    AuraPredictiveBackContainer(
        visible = true,
        modifier = Modifier.zIndex(999f),
        backEnabled = true,
        enableEdgeFeather = true,
        onUnderlayProgressChanged = onUnderlayProgressChanged,
        onSubjectParallaxChanged = onSubjectParallaxChanged,
        onExitHalfwayChanged = { isExitingPastHalf = it },
        onDismiss = onDismiss
    ) { requestDismiss ->
        // 放大态优先拦截系统侧滑/返回手势：仅动画复位图片缩放与偏移，不关闭预览或退出 Activity
        PredictiveBackHandler(enabled = isZoomed) { backFlow ->
            backFlow.collect { }
            onResetZoom()
        }
        content(Modifier.fillMaxSize(), requestDismiss)
    }
}

// =========================================================================================
// 🖼️ [单张图框组件：AppListItem]
// 支持：长按呼出排序、左滑呼出删除按钮并触发弹簧效果
// ======================================================
// ✨ [主页空状态：5 秒循环「Aura 礼花盛放」动态手写签名（120Hz 零分配）]
// ======================================================
private class FireworkClusterData(
    val center: Offset,
    val maxRadius: Float,
    val delayFrac: Float,
    val color: Color,
    val rayCos: FloatArray,
    val raySin: FloatArray,
    val rayLenScale: FloatArray
)

private class SpiralRibbonData(
    val measure: PathMeasure,
    val length: Float,
    val dstPath: Path,
    val color: Color,
    val driftX: Float,
    val driftY: Float,
    val delayFrac: Float
)

private class ConfettiSeed(
    val origin: Offset,
    val vx: Float,
    val vy: Float,
    val gravity: Float,
    val initAngleDeg: Float,
    val spinSpeedDeg: Float,
    val tumblePhase: Float,
    val tumbleFreq: Float,
    val scale: Float,
    val shapeType: Int, // 0: 菱形纸屑, 1: 圆点, 2: 四角星芒
    val color: Color
)

private class AuraSignatureRenderCache(
    val mainMeasure: PathMeasure,
    val mainLength: Float,
    val leftEarMeasure: PathMeasure,
    val leftEarLength: Float,
    val rightEarMeasure: PathMeasure,
    val rightEarLength: Float,
    val dstMainPath: Path,
    val dstLeftEarPath: Path,
    val dstRightEarPath: Path,
    val thumbCuffMeasure: PathMeasure,
    val thumbCuffLength: Float,
    val thumbHandMeasure: PathMeasure,
    val thumbHandLength: Float,
    val dstThumbPath: Path,
    val thumbPivot: Offset,
    val thumbLiftPx: Float,
    val heartPath: Path,
    val heartCenter: Offset,
    val heartColor: Color,
    val heartStroke: Stroke,
    val heartSparkOffsets: List<Offset>,
    val fireworks: List<FireworkClusterData>,
    val spiralRibbons: List<SpiralRibbonData>,
    val confettiSeeds: List<ConfettiSeed>,
    val unitDiamondPath: Path,
    val unitStarPath: Path,
    val mainStroke: Stroke,
    val glowStroke: Stroke,
    val earStroke: Stroke,
    val thinStroke: Stroke,
    val rayStrokeWidth: Float,
    val accentBrush: Brush,
    val penTipColor: Color
)

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun AuraEmptySignatureCanvas(
    isDarkTheme: Boolean,
    isPaused: Boolean = false,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(290.dp)
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val heightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

        val cache = remember(widthPx, heightPx, isDarkTheme) {
            val sigW = with(density) { 220.dp.toPx() }.coerceAtMost(widthPx * 0.88f)
            val sigH = with(density) { 110.dp.toPx() }.coerceAtMost(heightPx * 0.60f)
            val sigLeft = (widthPx - sigW) * 0.5f
            val sigTop = (heightPx - sigH) * 0.5f

            fun sigPt(nx: Float, ny: Float) = Offset(sigLeft + nx * sigW, sigTop + ny * sigH)

            // 一笔连写斜体花体 Aura（严格居中于 220.dp x 110.dp 核心区域）
            val mainPath = Path().apply {
                moveTo(sigLeft + 0.12f * sigW, sigTop + 0.74f * sigH)
                cubicTo(
                    sigLeft + 0.17f * sigW, sigTop + 0.60f * sigH,
                    sigLeft + 0.22f * sigW, sigTop + 0.38f * sigH,
                    sigLeft + 0.27f * sigW, sigTop + 0.30f * sigH
                )
                cubicTo(
                    sigLeft + 0.29f * sigW, sigTop + 0.42f * sigH,
                    sigLeft + 0.31f * sigW, sigTop + 0.62f * sigH,
                    sigLeft + 0.34f * sigW, sigTop + 0.73f * sigH
                )
                cubicTo(
                    sigLeft + 0.32f * sigW, sigTop + 0.76f * sigH,
                    sigLeft + 0.20f * sigW, sigTop + 0.56f * sigH,
                    sigLeft + 0.21f * sigW, sigTop + 0.54f * sigH
                )
                cubicTo(
                    sigLeft + 0.22f * sigW, sigTop + 0.52f * sigH,
                    sigLeft + 0.35f * sigW, sigTop + 0.54f * sigH,
                    sigLeft + 0.41f * sigW, sigTop + 0.62f * sigH
                )
                cubicTo(
                    sigLeft + 0.42f * sigW, sigTop + 0.56f * sigH,
                    sigLeft + 0.43f * sigW, sigTop + 0.52f * sigH,
                    sigLeft + 0.43f * sigW, sigTop + 0.50f * sigH
                )
                cubicTo(
                    sigLeft + 0.42f * sigW, sigTop + 0.66f * sigH,
                    sigLeft + 0.45f * sigW, sigTop + 0.74f * sigH,
                    sigLeft + 0.49f * sigW, sigTop + 0.71f * sigH
                )
                cubicTo(
                    sigLeft + 0.52f * sigW, sigTop + 0.68f * sigH,
                    sigLeft + 0.54f * sigW, sigTop + 0.57f * sigH,
                    sigLeft + 0.55f * sigW, sigTop + 0.50f * sigH
                )
                cubicTo(
                    sigLeft + 0.55f * sigW, sigTop + 0.64f * sigH,
                    sigLeft + 0.56f * sigW, sigTop + 0.72f * sigH,
                    sigLeft + 0.59f * sigW, sigTop + 0.71f * sigH
                )
                cubicTo(
                    sigLeft + 0.61f * sigW, sigTop + 0.64f * sigH,
                    sigLeft + 0.63f * sigW, sigTop + 0.54f * sigH,
                    sigLeft + 0.64f * sigW, sigTop + 0.50f * sigH
                )
                cubicTo(
                    sigLeft + 0.65f * sigW, sigTop + 0.48f * sigH,
                    sigLeft + 0.68f * sigW, sigTop + 0.48f * sigH,
                    sigLeft + 0.69f * sigW, sigTop + 0.51f * sigH
                )
                cubicTo(
                    sigLeft + 0.69f * sigW, sigTop + 0.59f * sigH,
                    sigLeft + 0.69f * sigW, sigTop + 0.68f * sigH,
                    sigLeft + 0.70f * sigW, sigTop + 0.72f * sigH
                )
                cubicTo(
                    sigLeft + 0.71f * sigW, sigTop + 0.73f * sigH,
                    sigLeft + 0.73f * sigW, sigTop + 0.66f * sigH,
                    sigLeft + 0.76f * sigW, sigTop + 0.56f * sigH
                )
                cubicTo(
                    sigLeft + 0.79f * sigW, sigTop + 0.49f * sigH,
                    sigLeft + 0.82f * sigW, sigTop + 0.49f * sigH,
                    sigLeft + 0.83f * sigW, sigTop + 0.51f * sigH
                )
                cubicTo(
                    sigLeft + 0.79f * sigW, sigTop + 0.48f * sigH,
                    sigLeft + 0.74f * sigW, sigTop + 0.56f * sigH,
                    sigLeft + 0.75f * sigW, sigTop + 0.66f * sigH
                )
                cubicTo(
                    sigLeft + 0.76f * sigW, sigTop + 0.74f * sigH,
                    sigLeft + 0.81f * sigW, sigTop + 0.73f * sigH,
                    sigLeft + 0.84f * sigW, sigTop + 0.54f * sigH
                )
                cubicTo(
                    sigLeft + 0.84f * sigW, sigTop + 0.64f * sigH,
                    sigLeft + 0.84f * sigW, sigTop + 0.72f * sigH,
                    sigLeft + 0.87f * sigW, sigTop + 0.72f * sigH
                )
                cubicTo(
                    sigLeft + 0.89f * sigW, sigTop + 0.72f * sigH,
                    sigLeft + 0.91f * sigW, sigTop + 0.64f * sigH,
                    sigLeft + 0.93f * sigW, sigTop + 0.56f * sigH
                )
            }

            // 顶部对称小猫耳彩蛋（左侧 A 峰顶与右侧 a 峰顶上方 ^  ^）
            val leftEarPath = Path().apply {
                moveTo(sigLeft + 0.22f * sigW, sigTop + 0.24f * sigH)
                quadraticTo(
                    sigLeft + 0.25f * sigW, sigTop + 0.14f * sigH,
                    sigLeft + 0.27f * sigW, sigTop + 0.12f * sigH
                )
                quadraticTo(
                    sigLeft + 0.29f * sigW, sigTop + 0.14f * sigH,
                    sigLeft + 0.32f * sigW, sigTop + 0.24f * sigH
                )
            }
            val rightEarPath = Path().apply {
                moveTo(sigLeft + 0.75f * sigW, sigTop + 0.24f * sigH)
                quadraticTo(
                    sigLeft + 0.78f * sigW, sigTop + 0.14f * sigH,
                    sigLeft + 0.80f * sigW, sigTop + 0.12f * sigH
                )
                quadraticTo(
                    sigLeft + 0.82f * sigW, sigTop + 0.14f * sigH,
                    sigLeft + 0.85f * sigW, sigTop + 0.24f * sigH
                )
            }

            val mainMeasure = PathMeasure().apply { setPath(mainPath, false) }
            val leftEarMeasure = PathMeasure().apply { setPath(leftEarPath, false) }
            val rightEarMeasure = PathMeasure().apply { setPath(rightEarPath, false) }

            // 结尾 Lucide 风格线条大拇指与右上方 Q 弹小红心预缓存
            val thumbSize = with(density) { 56.dp.toPx() }
            val thumbCx = widthPx * 0.5f
            val thumbCy = heightPx * 0.5f
            val thumbLeft = thumbCx - thumbSize * 0.5f
            val thumbTop = thumbCy - thumbSize * 0.5f
            fun thumbX(nx: Float) = thumbLeft + (nx / 24f) * thumbSize
            fun thumbY(ny: Float) = thumbTop + (ny / 24f) * thumbSize

            val thumbCuffPath = Path().apply {
                moveTo(thumbX(3.8f), thumbY(10.5f))
                quadraticTo(thumbX(6.8f), thumbY(10.5f), thumbX(7.0f), thumbY(11.6f))
                lineTo(thumbX(7.0f), thumbY(20.4f))
                quadraticTo(thumbX(6.8f), thumbY(21.5f), thumbX(3.8f), thumbY(21.5f))
            }
            val thumbHandPath = Path().apply {
                moveTo(thumbX(7.0f), thumbY(10.5f))
                cubicTo(
                    thumbX(8.4f), thumbY(8.0f),
                    thumbX(9.4f), thumbY(5.4f),
                    thumbX(10.6f), thumbY(2.9f)
                )
                cubicTo(
                    thumbX(11.3f), thumbY(1.6f),
                    thumbX(13.6f), thumbY(1.8f),
                    thumbX(13.8f), thumbY(3.6f)
                )
                cubicTo(
                    thumbX(14.0f), thumbY(5.4f),
                    thumbX(13.4f), thumbY(7.8f),
                    thumbX(13.1f), thumbY(9.6f)
                )
                lineTo(thumbX(19.0f), thumbY(9.6f))
                cubicTo(
                    thumbX(20.9f), thumbY(9.6f),
                    thumbX(22.1f), thumbY(11.2f),
                    thumbX(21.7f), thumbY(13.1f)
                )
                cubicTo(
                    thumbX(21.2f), thumbY(15.6f),
                    thumbX(20.7f), thumbY(18.0f),
                    thumbX(20.2f), thumbY(19.8f)
                )
                cubicTo(
                    thumbX(19.8f), thumbY(21.1f),
                    thumbX(18.6f), thumbY(21.8f),
                    thumbX(17.2f), thumbY(21.8f)
                )
                lineTo(thumbX(8.5f), thumbY(21.8f))
                cubicTo(
                    thumbX(7.4f), thumbY(21.8f),
                    thumbX(7.0f), thumbY(21.0f),
                    thumbX(7.0f), thumbY(19.8f)
                )
                close()
            }
            val thumbCuffMeasure = PathMeasure().apply { setPath(thumbCuffPath, false) }
            val thumbHandMeasure = PathMeasure().apply { setPath(thumbHandPath, false) }
            val thumbPivot = Offset(thumbX(8.5f), thumbY(18.0f))
            val thumbLiftPx = with(density) { 3.dp.toPx() }

            val heartRadius = with(density) { 9.dp.toPx() }
            val heartPath = Path().apply {
                moveTo(0f, heartRadius * 0.85f)
                cubicTo(
                    -heartRadius * 1.15f, heartRadius * 0.20f,
                    -heartRadius * 1.10f, -heartRadius * 0.85f,
                    0f, -heartRadius * 0.30f
                )
                cubicTo(
                    heartRadius * 1.10f, -heartRadius * 0.85f,
                    heartRadius * 1.15f, heartRadius * 0.20f,
                    0f, heartRadius * 0.85f
                )
                close()
            }
            val heartCenter = Offset(
                thumbCx + with(density) { 24.dp.toPx() },
                thumbCy - with(density) { 22.dp.toPx() }
            )
            val heartColor = if (isDarkTheme) Color(0xFFFB7185) else Color(0xFFF43F5E)
            val heartStroke = Stroke(
                width = with(density) { 1.6.dp.toPx() },
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
            val heartSparkOffsets = listOf(
                Offset(heartRadius * 1.05f, -heartRadius * 1.00f),
                Offset(heartRadius * 1.55f, -heartRadius * 0.35f)
            )

            // 礼花调色板（浅色清透马卡龙色阶 / 深色低眩光柔光同色系）
            val goldColor = if (isDarkTheme) Color(0xFFFCD34D) else Color(0xFFF59E0B)
            val pinkColor = if (isDarkTheme) Color(0xFFF9A8D4) else Color(0xFFF472B6)
            val mintColor = if (isDarkTheme) Color(0xFF6EE7B7) else Color(0xFF10B981)
            val skyColor = if (isDarkTheme) Color(0xFF7DD3FC) else Color(0xFF38BDF8)
            val lavenderColor = if (isDarkTheme) Color(0xFFC4B5FD) else Color(0xFF8B5CF6)

            // 第一层：5 朵错落蒲公英礼花簇（拱形环抱于签名上方与左右外围，避开文字笔画中心）
            val marginPx = with(density) { 38.dp.toPx() }
            fun safeCenter(x: Float, y: Float) = Offset(
                x.coerceIn(marginPx, (widthPx - marginPx).coerceAtLeast(marginPx)),
                y.coerceIn(marginPx, (heightPx - marginPx).coerceAtLeast(marginPx))
            )

            val clusterConfigs = listOf(
                Triple(safeCenter(sigLeft - sigW * 0.14f, sigTop + sigH * 0.12f), with(density) { 28.dp.toPx() }, 0.44f to goldColor),
                Triple(safeCenter(sigLeft + sigW * 0.24f, sigTop - sigH * 0.42f), with(density) { 34.dp.toPx() }, 0.46f to pinkColor),
                Triple(safeCenter(sigLeft + sigW * 0.52f, sigTop - sigH * 0.58f), with(density) { 40.dp.toPx() }, 0.48f to lavenderColor),
                Triple(safeCenter(sigLeft + sigW * 0.80f, sigTop - sigH * 0.36f), with(density) { 31.dp.toPx() }, 0.47f to mintColor),
                Triple(safeCenter(sigLeft + sigW * 1.14f, sigTop + sigH * 0.16f), with(density) { 27.dp.toPx() }, 0.49f to skyColor)
            )
            val rayCount = 14
            val fireworks = clusterConfigs.mapIndexed { cIdx, (center, maxR, pair) ->
                val (delayFrac, color) = pair
                val rayCos = FloatArray(rayCount)
                val raySin = FloatArray(rayCount)
                val rayLenScale = FloatArray(rayCount)
                val phaseOffset = cIdx * 0.23f
                for (r in 0 until rayCount) {
                    val angle = (r.toFloat() / rayCount) * (2f * Math.PI.toFloat()) + phaseOffset
                    rayCos[r] = kotlin.math.cos(angle)
                    raySin[r] = kotlin.math.sin(angle)
                    rayLenScale[r] = if (r % 2 == 0) 1.0f else 0.60f
                }
                FireworkClusterData(
                    center = center,
                    maxRadius = maxR,
                    delayFrac = delayFrac,
                    color = color,
                    rayCos = rayCos,
                    raySin = raySin,
                    rayLenScale = rayLenScale
                )
            }

            // 第二层：6 条螺旋飘带路径（从签名左右两侧斜向弹出，金/青/粉/紫四色交替）
            val ribbonColors = listOf(goldColor, mintColor, pinkColor, lavenderColor, skyColor, goldColor)
            val ribbonSpecs = listOf(
                // 左侧 3 条向左上方/左方/左下方卷曲弹出
                listOf(sigPt(0.14f, 0.48f), Offset(-28f, -34f), Offset(-56f, -10f), Offset(-78f, -44f), -26f, -14f, 0.45f),
                listOf(sigPt(0.10f, 0.62f), Offset(-32f, -12f), Offset(-62f, 18f), Offset(-88f, -6f), -32f, 10f, 0.47f),
                listOf(sigPt(0.18f, 0.74f), Offset(-24f, 22f), Offset(-54f, 36f), Offset(-76f, 64f), -22f, 22f, 0.49f),
                // 右侧 3 条向右上方/右方/右下方卷曲弹出
                listOf(sigPt(0.88f, 0.44f), Offset(28f, -36f), Offset(58f, -12f), Offset(82f, -46f), 26f, -16f, 0.45f),
                listOf(sigPt(0.92f, 0.58f), Offset(34f, -10f), Offset(64f, 20f), Offset(90f, -4f), 32f, 12f, 0.47f),
                listOf(sigPt(0.86f, 0.72f), Offset(24f, 24f), Offset(54f, 38f), Offset(76f, 66f), 22f, 24f, 0.49f)
            )
            val spiralRibbons = ribbonSpecs.mapIndexed { idx, spec ->
                val origin = spec[0] as Offset
                val c1 = spec[1] as Offset
                val c2 = spec[2] as Offset
                val end = spec[3] as Offset
                val driftX = spec[4] as Float
                val driftY = spec[5] as Float
                val delayFrac = spec[6] as Float
                val p = Path().apply {
                    moveTo(origin.x, origin.y)
                    cubicTo(
                        origin.x + c1.x, origin.y + c1.y,
                        origin.x + c2.x, origin.y + c2.y,
                        origin.x + end.x, origin.y + end.y
                    )
                }
                val m = PathMeasure().apply { setPath(p, false) }
                SpiralRibbonData(
                    measure = m,
                    length = m.length,
                    dstPath = Path(),
                    color = ribbonColors[idx],
                    driftX = driftX,
                    driftY = driftY,
                    delayFrac = delayFrac
                )
            }

            // 第三层：28 枚翻滚纸屑与四角星芒种子数组
            val confettiPalette = listOf(goldColor, pinkColor, mintColor, skyColor, lavenderColor)
            val confettiSeeds = List(28) { i ->
                val angle = (i / 28f) * (2f * Math.PI.toFloat()) + (i % 3) * 0.14f
                val isLeft = kotlin.math.cos(angle) < 0f
                val originX = sigLeft + sigW * (if (isLeft) 0.20f + (i % 5) * 0.06f else 0.55f + (i % 5) * 0.08f)
                val originY = sigTop + sigH * (0.25f + (i % 4) * 0.16f)
                val speed = with(density) { (44f + (i % 5) * 16f).dp.toPx() }
                ConfettiSeed(
                    origin = Offset(originX, originY),
                    vx = kotlin.math.cos(angle) * speed,
                    vy = kotlin.math.sin(angle) * speed - with(density) { 26.dp.toPx() },
                    gravity = with(density) { 64.dp.toPx() },
                    initAngleDeg = (i * 37f) % 360f,
                    spinSpeedDeg = if (i % 2 == 0) 220f else -200f,
                    tumblePhase = i * 0.7f,
                    tumbleFreq = 7.5f + (i % 4) * 1.6f,
                    scale = 0.78f + (i % 4) * 0.16f,
                    shapeType = i % 3,
                    color = confettiPalette[i % confettiPalette.size]
                )
            }

            val rUnit = with(density) { 4.2.dp.toPx() }
            val unitDiamondPath = Path().apply {
                moveTo(0f, -rUnit)
                lineTo(rUnit * 0.65f, 0f)
                lineTo(0f, rUnit)
                lineTo(-rUnit * 0.65f, 0f)
                close()
            }
            val rStar = with(density) { 5.0.dp.toPx() }
            val unitStarPath = Path().apply {
                moveTo(0f, -rStar)
                quadraticTo(0f, 0f, rStar, 0f)
                quadraticTo(0f, 0f, 0f, rStar)
                quadraticTo(0f, 0f, -rStar, 0f)
                quadraticTo(0f, 0f, 0f, -rStar)
                close()
            }

            val accentBrush = Brush.linearGradient(
                colors = if (isDarkTheme) {
                    listOf(Color(0xFF6EE7B7), Color(0xFFF0FDFA), Color(0xFFC4B5FD))
                } else {
                    listOf(Color(0xFF10B981), Color(0xFF38BDF8), Color(0xFF8B5CF6))
                },
                start = Offset(sigLeft, 0f),
                end = Offset(sigLeft + sigW, 0f)
            )

            AuraSignatureRenderCache(
                mainMeasure = mainMeasure,
                mainLength = mainMeasure.length,
                leftEarMeasure = leftEarMeasure,
                leftEarLength = leftEarMeasure.length,
                rightEarMeasure = rightEarMeasure,
                rightEarLength = rightEarMeasure.length,
                dstMainPath = Path(),
                dstLeftEarPath = Path(),
                dstRightEarPath = Path(),
                thumbCuffMeasure = thumbCuffMeasure,
                thumbCuffLength = thumbCuffMeasure.length,
                thumbHandMeasure = thumbHandMeasure,
                thumbHandLength = thumbHandMeasure.length,
                dstThumbPath = Path(),
                thumbPivot = thumbPivot,
                thumbLiftPx = thumbLiftPx,
                heartPath = heartPath,
                heartCenter = heartCenter,
                heartColor = heartColor,
                heartStroke = heartStroke,
                heartSparkOffsets = heartSparkOffsets,
                fireworks = fireworks,
                spiralRibbons = spiralRibbons,
                confettiSeeds = confettiSeeds,
                unitDiamondPath = unitDiamondPath,
                unitStarPath = unitStarPath,
                mainStroke = Stroke(
                    width = with(density) { 3.2.dp.toPx() },
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                ),
                glowStroke = Stroke(
                    width = with(density) { 6.8.dp.toPx() },
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                ),
                earStroke = Stroke(
                    width = with(density) { 2.6.dp.toPx() },
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                ),
                thinStroke = Stroke(
                    width = with(density) { 2.1.dp.toPx() },
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                ),
                rayStrokeWidth = with(density) { 1.6.dp.toPx() },
                accentBrush = accentBrush,
                penTipColor = if (isDarkTheme) Color(0xFFF0FDFA) else Color(0xFF38BDF8)
            )
        }

        val entranceAlpha = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            entranceAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 300,
                    easing = FastOutSlowInEasing
                )
            )
        }

        val t by if (!isPaused) {
            val infiniteTransition = rememberInfiniteTransition(label = "auraEmptySignature")
            infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 5000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "auraSignatureProgress"
            )
        } else {
            remember { mutableFloatStateOf(0f) }
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = entranceAlpha.value }
        ) {
            // 前段：主体连笔 Aura 与顶部对称双猫耳 (t: 0.04..0.75)
            if (t in 0.04f..0.75f) {
                val bodyAlpha = if (t < 0.62f) {
                    1f
                } else {
                    (1f - (t - 0.62f) / 0.13f).coerceIn(0f, 1f)
                }

                if (bodyAlpha > 0.01f) {
                    val writeP = ((t - 0.04f) / 0.36f).coerceIn(0f, 1f)
                    val easedWrite = 1f - (1f - writeP) * (1f - writeP) * (1f - writeP)
                    val segLen = cache.mainLength * easedWrite
                    if (segLen > 0.5f) {
                        cache.dstMainPath.reset()
                        cache.mainMeasure.getSegment(0f, segLen, cache.dstMainPath, true)
                        if (isDarkTheme) {
                            drawPath(
                                path = cache.dstMainPath,
                                brush = cache.accentBrush,
                                alpha = 0.20f * bodyAlpha,
                                style = cache.glowStroke
                            )
                        }
                        drawPath(
                            path = cache.dstMainPath,
                            brush = cache.accentBrush,
                            alpha = bodyAlpha,
                            style = cache.mainStroke
                        )

                        // 书写笔尖微亮光点
                        if (t in 0.04f..0.41f) {
                            val tip = cache.mainMeasure.getPosition(segLen)
                            drawCircle(
                                color = cache.penTipColor,
                                radius = 6.5f,
                                center = tip,
                                alpha = 0.30f
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 3.0f,
                                center = tip,
                                alpha = 0.92f
                            )
                        }
                    }

                    // 对称猫耳彩蛋 (t: 0.38..0.48)
                    if (t >= 0.38f) {
                        val earP = ((t - 0.38f) / 0.10f).coerceIn(0f, 1f)
                        val easedEar = 1f - (1f - earP) * (1f - earP)
                        val leftLen = cache.leftEarLength * easedEar
                        val rightLen = cache.rightEarLength * easedEar
                        if (leftLen > 0.5f) {
                            cache.dstLeftEarPath.reset()
                            cache.leftEarMeasure.getSegment(0f, leftLen, cache.dstLeftEarPath, true)
                            if (isDarkTheme) {
                                drawPath(
                                    path = cache.dstLeftEarPath,
                                    brush = cache.accentBrush,
                                    alpha = 0.18f * bodyAlpha,
                                    style = cache.glowStroke
                                )
                            }
                            drawPath(
                                path = cache.dstLeftEarPath,
                                brush = cache.accentBrush,
                                alpha = bodyAlpha,
                                style = cache.earStroke
                            )
                        }
                        if (rightLen > 0.5f) {
                            cache.dstRightEarPath.reset()
                            cache.rightEarMeasure.getSegment(0f, rightLen, cache.dstRightEarPath, true)
                            if (isDarkTheme) {
                                drawPath(
                                    path = cache.dstRightEarPath,
                                    brush = cache.accentBrush,
                                    alpha = 0.18f * bodyAlpha,
                                    style = cache.glowStroke
                                )
                            }
                            drawPath(
                                path = cache.dstRightEarPath,
                                brush = cache.accentBrush,
                                alpha = bodyAlpha,
                                style = cache.earStroke
                            )
                        }
                    }
                }
            }

            // 中段：三层礼花盛放与彩带纸屑飘落消散 (t: 0.44..0.78)
            if (t in 0.44f..0.78f) {
                // 1) 5 朵错落蒲公英礼花簇
                for (cIdx in cache.fireworks.indices) {
                    val fw = cache.fireworks[cIdx]
                    if (t >= fw.delayFrac) {
                        val fp = ((t - fw.delayFrac) / (0.78f - fw.delayFrac)).coerceIn(0f, 1f)
                        val expandP = 1f - (1f - fp) * (1f - fp) * (1f - fp)
                        val fwAlpha = if (fp < 0.18f) {
                            (fp / 0.18f).coerceIn(0f, 1f)
                        } else {
                            (1f - (fp - 0.18f) / 0.82f).coerceIn(0f, 1f)
                        }
                        if (fwAlpha > 0.01f) {
                            val droopY = fp * fp * 14f
                            val cx = fw.center.x
                            val cy = fw.center.y + droopY * 0.35f
                            val innerStartFrac = (expandP * 0.42f).coerceAtMost(0.42f)
                            for (r in fw.rayCos.indices) {
                                val rMax = fw.maxRadius * fw.rayLenScale[r]
                                val rOuter = rMax * expandP
                                val rInner = rMax * innerStartFrac
                                val cosA = fw.rayCos[r]
                                val sinA = fw.raySin[r]
                                val sx = cx + cosA * rInner
                                val sy = cy + sinA * rInner + droopY * 0.25f
                                val ex = cx + cosA * rOuter
                                val ey = cy + sinA * rOuter + droopY
                                drawLine(
                                    color = fw.color,
                                    start = Offset(sx, sy),
                                    end = Offset(ex, ey),
                                    strokeWidth = cache.rayStrokeWidth,
                                    cap = StrokeCap.Round,
                                    alpha = fwAlpha * 0.85f
                                )
                                if (r % 2 == 0) {
                                    drawCircle(
                                        color = fw.color,
                                        radius = 2.6f * (1f - fp * 0.35f),
                                        center = Offset(ex, ey),
                                        alpha = fwAlpha
                                    )
                                }
                            }
                        }
                    }
                }

                // 2) 6 条螺旋飘带
                for (i in cache.spiralRibbons.indices) {
                    val rib = cache.spiralRibbons[i]
                    if (t >= rib.delayFrac) {
                        val rp = ((t - rib.delayFrac) / (0.78f - rib.delayFrac)).coerceIn(0f, 1f)
                        val easedR = 1f - (1f - rp) * (1f - rp)
                        val ribAlpha = if (rp < 0.18f) {
                            (rp / 0.18f).coerceIn(0f, 1f)
                        } else {
                            (1f - (rp - 0.18f) / 0.82f).coerceIn(0f, 1f)
                        }
                        if (ribAlpha > 0.01f) {
                            val tailStart = ((rp - 0.35f) / 0.65f).coerceIn(0f, 0.72f) * rib.length
                            val headEnd = (easedR * 1.15f).coerceIn(0f, 1f) * rib.length
                            if (headEnd - tailStart > 0.5f) {
                                rib.dstPath.reset()
                                rib.measure.getSegment(tailStart, headEnd, rib.dstPath, true)
                                translate(
                                    left = rib.driftX * easedR,
                                    top = rib.driftY * easedR + rp * rp * 16f
                                ) {
                                    drawPath(
                                        path = rib.dstPath,
                                        color = rib.color,
                                        alpha = ribAlpha * 0.86f,
                                        style = cache.thinStroke
                                    )
                                }
                            }
                        }
                    }
                }

                // 3) 28 枚翻滚纸屑与四角星芒
                val cp = ((t - 0.44f) / 0.34f).coerceIn(0f, 1f)
                val cpAlpha = if (cp < 0.16f) {
                    (cp / 0.16f).coerceIn(0f, 1f)
                } else {
                    (1f - (cp - 0.16f) / 0.84f).coerceIn(0f, 1f)
                }
                if (cpAlpha > 0.01f) {
                    for (i in cache.confettiSeeds.indices) {
                        val seed = cache.confettiSeeds[i]
                        val px = seed.origin.x + seed.vx * cp
                        val py = seed.origin.y + seed.vy * cp + 0.5f * seed.gravity * cp * cp
                        val angle = seed.initAngleDeg + seed.spinSpeedDeg * cp
                        val tumbleScaleX = kotlin.math.cos(seed.tumblePhase + cp * seed.tumbleFreq)
                            .let { if (kotlin.math.abs(it) < 0.18f) 0.18f else it }
                        when (seed.shapeType) {
                            0 -> {
                                translate(left = px, top = py) {
                                    rotate(degrees = angle, pivot = Offset.Zero) {
                                        scale(scaleX = tumbleScaleX * seed.scale, scaleY = seed.scale, pivot = Offset.Zero) {
                                            drawPath(
                                                path = cache.unitDiamondPath,
                                                color = seed.color,
                                                alpha = cpAlpha * 0.90f
                                            )
                                        }
                                    }
                                }
                            }
                            1 -> {
                                drawCircle(
                                    color = seed.color,
                                    radius = 3.0f * seed.scale,
                                    center = Offset(px, py),
                                    alpha = cpAlpha * 0.85f
                                )
                            }
                            else -> {
                                translate(left = px, top = py) {
                                    rotate(degrees = angle * 0.6f, pivot = Offset.Zero) {
                                        scale(scaleX = seed.scale, scaleY = seed.scale, pivot = Offset.Zero) {
                                            drawPath(
                                                path = cache.unitStarPath,
                                                color = seed.color,
                                                alpha = cpAlpha * 0.92f
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 结尾：渐变线条大拇指微倾点赞 + 右上方 Q 弹小红心收尾 (t: 0.74..1.00)
            if (t >= 0.74f) {
                val endAlpha = if (t < 0.95f) {
                    1f
                } else {
                    (1f - (t - 0.95f) / 0.05f).coerceIn(0f, 1f)
                }
                if (endAlpha > 0.01f) {
                    // 阶段 B：大拇指点赞发力微倾回弹 (t: 0.83..0.90)
                    val pulseP = ((t - 0.83f) / 0.07f).coerceIn(0f, 1f)
                    val pulseWave = kotlin.math.sin(pulseP * Math.PI).toFloat().coerceIn(0f, 1f)
                    val tiltDeg = -10f * pulseWave
                    val liftY = -cache.thumbLiftPx * pulseWave

                    // 阶段 A：梯度渐变线条大拇指顺滑勾勒 (t: 0.74..0.85)
                    translate(left = 0f, top = liftY) {
                        rotate(degrees = tiltDeg, pivot = cache.thumbPivot) {
                            val cuffP = ((t - 0.74f) / 0.05f).coerceIn(0f, 1f)
                            val easedCuff = 1f - (1f - cuffP) * (1f - cuffP)
                            val cuffLen = cache.thumbCuffLength * easedCuff
                            if (cuffLen > 0.5f) {
                                cache.dstThumbPath.reset()
                                cache.thumbCuffMeasure.getSegment(0f, cuffLen, cache.dstThumbPath, true)
                                if (isDarkTheme) {
                                    drawPath(
                                        path = cache.dstThumbPath,
                                        brush = cache.accentBrush,
                                        alpha = 0.20f * endAlpha,
                                        style = cache.glowStroke
                                    )
                                }
                                drawPath(
                                    path = cache.dstThumbPath,
                                    brush = cache.accentBrush,
                                    alpha = endAlpha,
                                    style = cache.mainStroke
                                )
                            }

                            if (t >= 0.76f) {
                                val handP = ((t - 0.76f) / 0.09f).coerceIn(0f, 1f)
                                val easedHand = 1f - (1f - handP) * (1f - handP)
                                val handLen = cache.thumbHandLength * easedHand
                                if (handLen > 0.5f) {
                                    cache.dstThumbPath.reset()
                                    cache.thumbHandMeasure.getSegment(0f, handLen, cache.dstThumbPath, true)
                                    if (isDarkTheme) {
                                        drawPath(
                                            path = cache.dstThumbPath,
                                            brush = cache.accentBrush,
                                            alpha = 0.20f * endAlpha,
                                            style = cache.glowStroke
                                        )
                                    }
                                    drawPath(
                                        path = cache.dstThumbPath,
                                        brush = cache.accentBrush,
                                        alpha = endAlpha,
                                        style = cache.mainStroke
                                    )
                                }
                            }
                        }
                    }

                    // 阶段 C：右上方小红心 Q 弹绽放 (t: 0.84..0.95+)
                    if (t >= 0.84f) {
                        val hp = ((t - 0.84f) / 0.10f).coerceIn(0f, 1f)
                        val heartScale = when {
                            hp < 0.45f -> {
                                val u = hp / 0.45f
                                val e = 1f - (1f - u) * (1f - u)
                                1.18f * e
                            }
                            hp < 0.75f -> {
                                val u = (hp - 0.45f) / 0.30f
                                1.18f - 0.22f * u
                            }
                            else -> {
                                val u = (hp - 0.75f) / 0.25f
                                0.96f + 0.04f * u
                            }
                        }
                        if (heartScale > 0.01f) {
                            translate(left = cache.heartCenter.x, top = cache.heartCenter.y) {
                                rotate(degrees = -8f, pivot = Offset.Zero) {
                                    scale(scaleX = heartScale, scaleY = heartScale, pivot = Offset.Zero) {
                                        if (isDarkTheme) {
                                            drawPath(
                                                path = cache.heartPath,
                                                color = cache.heartColor,
                                                alpha = 0.22f * endAlpha,
                                                style = cache.glowStroke
                                            )
                                        }
                                        drawPath(
                                            path = cache.heartPath,
                                            color = cache.heartColor,
                                            alpha = endAlpha
                                        )
                                        drawPath(
                                            path = cache.heartPath,
                                            color = cache.heartColor,
                                            alpha = endAlpha,
                                            style = cache.heartStroke
                                        )
                                    }
                                }
                            }
                        }

                        // 心形斜上方 2 粒暖色微光点 (t: 0.85..0.93)
                        if (t in 0.85f..0.93f) {
                            val sp = ((t - 0.85f) / 0.08f).coerceIn(0f, 1f)
                            val spAlpha = kotlin.math.sin(sp * Math.PI).toFloat().coerceIn(0f, 1f) * endAlpha
                            if (spAlpha > 0.01f) {
                                for (idx in cache.heartSparkOffsets.indices) {
                                    val off = cache.heartSparkOffsets[idx]
                                    drawCircle(
                                        color = cache.heartColor,
                                        radius = if (idx == 0) 2.8f else 2.1f,
                                        center = Offset(
                                            cache.heartCenter.x + off.x * (0.85f + 0.25f * sp),
                                            cache.heartCenter.y + off.y * (0.85f + 0.25f * sp)
                                        ),
                                        alpha = spAlpha * 0.90f
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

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
    onPreview: (Uri) -> Unit,
    onDelete: () -> Unit,
    onLongPress: () -> Unit = {} // 🌟 新增：长按的回调参数
) {
    val view = LocalView.current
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

        // 🌟 分段触发时序对齐：
        // - thresholdPx = cardWidthPx * 0.4f 为完整 1.0 进度基准；
        // - isLidOpen = progress >= 0.75f（即左滑达 0.75 * 0.4 = 30% 宽度）触发垃圾桶开盖与震动反馈；
        // - positionalThreshold = distance * 0.3f 与之严格对齐，确保开盖震动后松手必删、回滑合盖松手安全复位。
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
                            AuraHaptics.tap(view)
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
                    color = if (isDark) Color(0xFF242529) else Color(0xFFFFF1F2),
                    border = BorderStroke(1.dp, if (isDark) Color(0xFF3A3D45) else Color(0xFFFCA5A5))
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
                                AuraHaptics.heavy(view)
                                onLongPress()
                            }
                        )
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF1C1C1E) else MaterialTheme.colorScheme.surfaceVariant
                ),
                border = if (isDark) BorderStroke(0.8.dp, Color(0xFF3A3D45)) else null,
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
        // 🌟 2. 无图片空白占位状态：纯透明占位 / 3 秒居中「撤回」按钮
        // =====================================================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            contentAlignment = Alignment.Center
        ) {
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
                    color = if (isDark) Color(0xFF0D0D0F) else Color(0xFFFAFAFA),
                    border = BorderStroke(0.8.dp, if (isDark) Color(0xFF28282E) else Color(0xFFE2E2E7))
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
 * 返回内部沙盒文件的持久化 file:// Uri；若解码或拷贝失败则清理残余空文件并返回 null（严禁回退临时 Uri）。
 */
private suspend fun saveImageToSandbox(
    context: Context,
    sourceUri: Uri,
    slotIndex: Int
): Uri? = withContext(Dispatchers.IO) {
    var targetFile: File? = null
    try {
        // 若来源已是沙盒内的本地文件且有效存在，直接复用
        if (sourceUri.scheme == "file") {
            val existingFile = File(sourceUri.path ?: "")
            if (existingFile.exists() && existingFile.length() > 0) {
                return@withContext sourceUri
            }
            return@withContext null
        }

        val framesDir = File(context.filesDir, "frames").apply {
            if (!exists()) mkdirs()
        }
        val outFile = File(
            framesDir,
            "frame_${slotIndex}_${System.currentTimeMillis()}_${(1000..9999).random()}.jpg"
        )
        targetFile = outFile

        // 1. 仅解析图片尺寸，判断是否需要下采样 (最大长边限制 2560px)
        var inSampleSize = 1
        var outMimeType: String? = null
        val boundsOpened = context.contentResolver.openInputStream(sourceUri)?.use { input ->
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
            options.outWidth > 0 && options.outHeight > 0
        } ?: false

        if (!boundsOpened) {
            if (outFile.exists()) outFile.delete()
            return@withContext null
        }

        // 2. 根据尺寸决定是采样压缩还是流式直存
        if (inSampleSize > 1) {
            // 超大图：按采样比例安全解码并压缩落盘，阻断 OOM
            val isPng = outMimeType?.contains("png", ignoreCase = true) == true
            val compressFormat = if (isPng) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
            val decodeConfig = if (isPng) Bitmap.Config.ARGB_8888 else Bitmap.Config.RGB_565

            val decodedSuccess = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                val decodeOptions = BitmapFactory.Options().apply {
                    this.inSampleSize = inSampleSize
                    inPreferredConfig = decodeConfig
                }
                val bitmap = BitmapFactory.decodeStream(input, null, decodeOptions)
                if (bitmap != null) {
                    try {
                        FileOutputStream(outFile).use { out ->
                            bitmap.compress(compressFormat, 90, out)
                            out.flush()
                        }
                        true
                    } finally {
                        bitmap.recycle()
                    }
                } else {
                    false
                }
            } ?: false

            if (!decodedSuccess) {
                if (outFile.exists()) outFile.delete()
                return@withContext null
            }
        } else {
            // 常规尺寸：采用高性能流式边读边写直接落盘，零内存膨胀
            val copied = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                    output.flush()
                }
                true
            } ?: false

            if (!copied) {
                if (outFile.exists()) outFile.delete()
                return@withContext null
            }
        }

        if (outFile.exists() && outFile.length() > 0) {
            Uri.fromFile(outFile)
        } else {
            if (outFile.exists()) outFile.delete()
            null
        }
    } catch (e: Exception) {
        e.printStackTrace()
        try {
            if (targetFile != null && targetFile.exists()) {
                targetFile.delete()
            }
        } catch (_: Exception) {}
        null
    }
}

// =========================================================================================
// 🔄 [沉浸式全屏「排序」页面：ImageSortScreen]
// 【灵魂三问】：
// 1. 这是什么？
//    - 这是 Aura 全屏双列网格 2D 自由拖拽排序页面，替代旧版单列弹窗。
// 2. 它能干什么？
//    - 展示当前生效的 displayCount 个画框卡槽（2 列圆角网格，支持纵向滚动）；
//    - 顶部提供「自动排序」（非空图片紧凑前移，空槽顺延至末尾）与「清空所有图片」（二次确认后清空全部槽位并落盘）；
//    - 支持按住任意卡片跨列、跨行自由拖拽换位（120Hz 零分配 graphicsLayer 位移与浮起缩放），松手立即持久化。
// 3. 怎么调整参数？
//    - 网格卡片高度/圆角/间距：修改 cardHeightDp = 128.dp、RoundedCornerShape(16.dp) 与 spacingDp = 12.dp。
// =========================================================================================
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun ImageSortScreen(
    modifier: Modifier = Modifier,
    currentOrder: List<Int>,
    uris: List<Uri?>,
    displayCount: Int,
    isPredictiveBackActive: Boolean = false,
    onDismiss: () -> Unit,
    onModalOrDraggingChange: (Boolean) -> Unit = {},
    onSave: (List<Int>) -> Unit,
    onClearAll: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDark = LocalIsDarkTheme.current
    val screenBg = if (isDark) Color(0xFF0B0D0F) else Color(0xFFFAFAFA)
    val subtleBorder = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
    val primaryTextColor = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val secondaryTextColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    val tempOrder = remember { mutableStateListOf<Int>().apply { addAll(currentOrder) } }
    val safeCount = displayCount.coerceIn(0, tempOrder.size)
    val nonNullPositions = (0 until safeCount).filter { uris.getOrNull(tempOrder[it]) != null }
    val nonNullOrder = nonNullPositions.map { tempOrder[it] }
    val nonNullCount = nonNullOrder.size
    val gridRowCount = ((nonNullCount + 1) / 2).coerceAtLeast(1)
    val currentNonNullPositions by rememberUpdatedState(nonNullPositions)
    val latestIsPredictiveBackActive by rememberUpdatedState(isPredictiveBackActive)

    var showClearConfirmDialog by remember { mutableStateOf(false) }

    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    var draggedOriginalIndex by remember { mutableStateOf<Int?>(null) }
    var draggedIndex by remember { mutableStateOf<Int?>(null) }
    var dragBaseX by remember { mutableFloatStateOf(0f) }
    var dragBaseY by remember { mutableFloatStateOf(0f) }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val autoScrollSpeed = remember { mutableFloatStateOf(0f) }

    LaunchedEffect(showClearConfirmDialog, draggedOriginalIndex) {
        onModalOrDraggingChange(showClearConfirmDialog || draggedOriginalIndex != null)
    }
    DisposableEffect(Unit) {
        onDispose {
            onModalOrDraggingChange(false)
        }
    }

    val statusBarTopPx = WindowInsets.statusBars.getTop(density).toFloat()
    val fadeEndPx = statusBarTopPx + with(density) { 44.dp.toPx() }
    val gridTopOffsetPx = statusBarTopPx + with(density) { (54 + 42 + 12).dp.toPx() }
    val topAlphaMaskBrush = remember(fadeEndPx, screenBg) {
        Brush.verticalGradient(
            0.0f to screenBg.copy(alpha = 0.84f),
            0.55f to screenBg.copy(alpha = 0.76f),
            0.82f to screenBg.copy(alpha = 0.30f),
            1.0f to Color.Transparent,
            startY = 0f,
            endY = fadeEndPx
        )
    }
    val topEdgeZonePx = gridTopOffsetPx + with(density) { 48.dp.toPx() }
    val bottomEdgeZonePx = with(density) { 80.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg)
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        // 1. 双列圆角网格滚动区（轻量顶部渐变遮罩，零 Offscreen FBO）
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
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
        ) {
            val spacingDp = 12.dp
            val cardHeightDp = 128.dp
            val horizontalPaddingDp = 16.dp
            val colWidthDp = (maxWidth - horizontalPaddingDp * 2f - spacingDp) / 2f
            val spacingPx = with(density) { spacingDp.toPx() }
            val cardHeightPx = with(density) { cardHeightDp.toPx() }
            val colWidthPx = with(density) { colWidthDp.toPx() }
            val stepXPx = colWidthPx + spacingPx
            val stepYPx = cardHeightPx + spacingPx
            val viewportHeightPx = with(density) { maxHeight.toPx() }
            val containerMaxHeight = maxHeight
            val totalGridHeightDp = cardHeightDp * gridRowCount + spacingDp * (gridRowCount - 1)

            // 边缘自动滚动（120Hz/60Hz 帧同步归一化）
            LaunchedEffect(draggedOriginalIndex, viewportHeightPx, nonNullCount) {
                if (draggedOriginalIndex == null || nonNullCount <= 1) return@LaunchedEffect
                var lastFrameNanos = 0L
                while (true) {
                    val dt = withFrameNanos { nowNanos ->
                        val delta = if (lastFrameNanos == 0L) {
                            0.0083f
                        } else {
                            ((nowNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0.001f, 0.032f)
                        }
                        lastFrameNanos = nowNanos
                        delta
                    }
                    val speed = autoScrollSpeed.floatValue
                    if (speed != 0f) {
                        val consumed = scrollState.scrollBy(speed * (dt * 60f))
                        if (consumed != 0f) {
                            // 边缘自动滚动同步补偿：将列表滚动消费量累加至 dragOffsetY，保证拖拽卡片视觉位置始终锚定手指触点
                            dragOffsetY += consumed
                            // 跨中心线网格坐标映射：以卡片中心点除以单元格步长直接定位 (targetRow, targetCol)，防拖拽跳变
                            val centerX = dragBaseX + dragOffsetX + colWidthPx * 0.5f
                            val centerY = dragBaseY + dragOffsetY + cardHeightPx * 0.5f
                            val targetCol = (centerX / stepXPx).toInt().coerceIn(0, 1)
                            val targetRow = (centerY / stepYPx).toInt().coerceIn(0, (gridRowCount - 1).coerceAtLeast(0))
                            val targetIdx = (targetRow * 2 + targetCol).coerceIn(0, (nonNullCount - 1).coerceAtLeast(0))
                            val curr = draggedIndex
                            if (curr != null && targetIdx != curr) {
                                val positions = currentNonNullPositions
                                val updated = positions.map { tempOrder[it] }.toMutableList()
                                if (curr in updated.indices && targetIdx in updated.indices) {
                                    val moved = updated.removeAt(curr)
                                    updated.add(targetIdx, moved)
                                    for (k in positions.indices) {
                                        tempOrder[positions[k]] = updated[k]
                                    }
                                    draggedIndex = targetIdx
                                    AuraHaptics.heavy(view)
                                }
                            }
                        }
                    }
                }
            }

            // 2D 双列网格内容区（支持 120Hz 零分配拖拽位移与跨列重排）
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = horizontalPaddingDp)
            ) {
                Spacer(modifier = Modifier.statusBarsPadding().height(54.dp))

                // 整行圆角单按钮胶囊栏（居中：清空所有）
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(50))
                        .border(
                            width = 0.8.dp,
                            color = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.07f),
                            shape = RoundedCornerShape(50)
                        )
                        .clickable {
                            val hasAnyImage = (0 until MAX_FRAME_COUNT).any { uris.getOrNull(it) != null }
                            if (!hasAnyImage) {
                                Toast.makeText(context, "当前没有可清空的图片", Toast.LENGTH_SHORT).show()
                            } else {
                                showClearConfirmDialog = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "清空所有",
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (nonNullCount == 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = (containerMaxHeight - 132.dp).coerceAtLeast(240.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "快去添加图片吧！",
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = primaryTextColor
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(totalGridHeightDp)
                    ) {
                        for (index in 0 until nonNullCount) {
                            val originalIndex = nonNullOrder[index]
                            androidx.compose.runtime.key(originalIndex) {
                                val uri = uris.getOrNull(originalIndex)
                                val isDragging = draggedOriginalIndex == originalIndex
                                val col = index % 2
                                val row = index / 2
                                val targetX = col * stepXPx
                                val targetY = row * stepYPx

                                val animatedX by animateFloatAsState(
                                    targetValue = targetX,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    ),
                                    label = "SortCardX"
                                )
                                val animatedY by animateFloatAsState(
                                    targetValue = targetY,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    ),
                                    label = "SortCardY"
                                )

                                val slotShape = RoundedCornerShape(16.dp)

                                Box(
                                    modifier = Modifier
                                        .width(colWidthDp)
                                        .height(cardHeightDp)
                                        .zIndex(if (isDragging) 10f else 1f)
                                        .graphicsLayer {
                                            translationX = if (isDragging) (dragBaseX + dragOffsetX) else animatedX
                                            translationY = if (isDragging) (dragBaseY + dragOffsetY) else animatedY
                                            if (isDragging) {
                                                scaleX = 1.04f
                                                scaleY = 1.04f
                                            }
                                        }
                                        .shadow(
                                            elevation = if (isDragging) 12.dp else 0.dp,
                                            shape = slotShape
                                        )
                                        .clip(slotShape)
                                        .pointerInput(originalIndex, nonNullCount, colWidthPx, cardHeightPx, spacingPx) {
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = {
                                                    if (latestIsPredictiveBackActive) {
                                                        return@detectDragGesturesAfterLongPress
                                                    }
                                                    val positions = currentNonNullPositions
                                                    val startIdx = positions.indexOfFirst { tempOrder[it] == originalIndex }
                                                    if (startIdx >= 0) {
                                                        draggedOriginalIndex = originalIndex
                                                        draggedIndex = startIdx
                                                        dragBaseX = (startIdx % 2) * stepXPx
                                                        dragBaseY = (startIdx / 2) * stepYPx
                                                        dragOffsetX = 0f
                                                        dragOffsetY = 0f
                                                        autoScrollSpeed.floatValue = 0f
                                                        AuraHaptics.heavy(view)
                                                    }
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    dragOffsetX += dragAmount.x
                                                    dragOffsetY += dragAmount.y

                                                    val centerX = dragBaseX + dragOffsetX + colWidthPx * 0.5f
                                                    val centerY = dragBaseY + dragOffsetY + cardHeightPx * 0.5f
                                                    val targetCol = (centerX / stepXPx).toInt().coerceIn(0, 1)
                                                    val targetRow = (centerY / stepYPx).toInt().coerceIn(0, (gridRowCount - 1).coerceAtLeast(0))
                                                    val targetIdx = (targetRow * 2 + targetCol).coerceIn(0, (nonNullCount - 1).coerceAtLeast(0))

                                                    val curr = draggedIndex
                                                    if (curr != null && targetIdx != curr) {
                                                        val positions = currentNonNullPositions
                                                        val updated = positions.map { tempOrder[it] }.toMutableList()
                                                        if (curr in updated.indices && targetIdx in updated.indices) {
                                                            val moved = updated.removeAt(curr)
                                                            updated.add(targetIdx, moved)
                                                            for (k in positions.indices) {
                                                                tempOrder[positions[k]] = updated[k]
                                                            }
                                                            draggedIndex = targetIdx
                                                            AuraHaptics.heavy(view)
                                                        }
                                                    }

                                                    val visualTop = gridTopOffsetPx + (dragBaseY + dragOffsetY) - scrollState.value
                                                    val maxSpd = 16f
                                                    autoScrollSpeed.floatValue = when {
                                                        visualTop < topEdgeZonePx -> {
                                                            -maxSpd * (1f - (visualTop / topEdgeZonePx)).coerceIn(0f, 1f)
                                                        }
                                                        visualTop + cardHeightPx > viewportHeightPx - bottomEdgeZonePx -> {
                                                            val bottomDist = (visualTop + cardHeightPx) - (viewportHeightPx - bottomEdgeZonePx)
                                                            maxSpd * (bottomDist / bottomEdgeZonePx).coerceIn(0f, 1f)
                                                        }
                                                        else -> 0f
                                                    }
                                                },
                                                onDragEnd = {
                                                    val hadActiveDrag = draggedOriginalIndex != null
                                                    draggedOriginalIndex = null
                                                    draggedIndex = null
                                                    dragOffsetX = 0f
                                                    dragOffsetY = 0f
                                                    autoScrollSpeed.floatValue = 0f
                                                    if (hadActiveDrag) {
                                                        onSave(tempOrder.toList())
                                                    }
                                                },
                                                onDragCancel = {
                                                    draggedOriginalIndex = null
                                                    draggedIndex = null
                                                    dragOffsetX = 0f
                                                    dragOffsetY = 0f
                                                    autoScrollSpeed.floatValue = 0f
                                                }
                                            )
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .border(
                                                width = if (isDragging) 1.5.dp else 0.8.dp,
                                                color = if (isDragging) {
                                                    if (isDark) Color(0xFF818CF8) else Color(0xFF6366F1)
                                                } else {
                                                    if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f)
                                                },
                                                shape = slotShape
                                            )
                                    ) {
                                        AsyncImage(
                                            model = uri,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.navigationBarsPadding().height(24.dp))
            }
        }

        // 2. 悬浮极简顶栏（zIndex 2f，透明背景让上滑内容柔和穿透至标题与状态栏）
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(2f)
                .statusBarsPadding()
                .padding(top = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "排序",
                    fontFamily = GoogleSansFontFamily,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryTextColor,
                    letterSpacing = (-0.3).sp
                )
            }
        }

        // 清空所有图片二次确认对话框
        if (showClearConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showClearConfirmDialog = false },
                containerColor = if (isDark) Color(0xFF16181D) else Color(0xFFFFFFFF),
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = "清空所有图片",
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = primaryTextColor
                    )
                },
                text = {
                    Text(
                        text = "确定要清空主页全部照片吗？此操作无法撤销。",
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = secondaryTextColor
                    )
                },
                dismissButton = {
                    TextButton(
                        onClick = { showClearConfirmDialog = false }
                    ) {
                        Text(
                            text = "取消",
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            color = secondaryTextColor
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showClearConfirmDialog = false
                            AuraHaptics.heavy(view)
                            onClearAll()
                            Toast.makeText(context, "已清空所有图片", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFEF4444),
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "确认清空",
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            )
        }
    }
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
    val view = LocalView.current
    val isDark = LocalIsDarkTheme.current

    // 经典开屏页基底色（统一对齐全局双模式 Token：深色极夜黑，浅色柔光白）
    val backgroundColor = if (isDark) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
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
                // 柔和的环境光晕（营造高级私密空间感，兼顾深浅色模式清晰度）
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = if (isDark) {
                                    listOf(
                                        Color.White.copy(alpha = 0.16f),
                                        Color(0xFF8CD7FB).copy(alpha = 0.10f),
                                        Color.Transparent
                                    )
                                } else {
                                    listOf(
                                        Color(0xFF24B8F8).copy(alpha = 0.12f),
                                        Color.Transparent
                                    )
                                }
                            ),
                            shape = CircleShape
                        )
                )

                // 官方矢量 Logo
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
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
                    AuraHaptics.tap(view)
                    onTriggerUnlock()
                },
                shape = RoundedCornerShape(24.dp),
                color = if (isDark) Color(0xFF0D0D0F) else Color(0xFFFAFAFA),
                border = androidx.compose.foundation.BorderStroke(
                    width = 0.8.dp,
                    color = if (isDark) Color(0xFF28282E) else Color(0xFFE2E2E7)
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
// 🌟 [空间 3 专属] Aura 杂志特刊版本时间线数据源、卡片行与全屏预测性返回二级详情页组件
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
        version = "v23.0",
        title = "个性化",
        date = "",
        isLatest = true,
        accentColor = Color(0xFFF47829), // 沿用个人化图标暖橙主色，契合桌面治愈蓝脸与账号个性化升级
        highlights = listOf(
            "更换了新材质的应用图标。",
            "现在可以登录你的专属账号了，推荐使用 Gmail 和 outlook 邮箱。",
            "新增跨年夜2026、元旦2027与年度限定勋章，快去兑换吧。\n[1231] [2711] [2026] [2027]",
            "引入了预测性返回动画，提升页面视觉效果。",
            "新增桌面小组件后台保活功能，防止误杀后台。",
            "首页加入了动效签名，提升视觉效果。",
            "重构了粒子游乐场的交互显示效果。",
            "重构了贴纸/倒数日小组件页面，减少无用性能开销。",
            "重构了版本时间线页面，沉浸式查阅。",
            "优化了制作贴纸/倒数日卡片的交互逻辑。",
            "优化了深色模式下的视觉效果。",
            "优化了120Hz+的高刷显示链路。",
            "新增了一些实验室功能。",
            "修复了往期版本中存在的一些问题。"
        )
    ),
    AuraVersionInfo(
        version = "v22.0",
        title = "荣誉勋章",
        date = "2026.12",
        isLatest = false,
        accentColor = Color(0xFF0891B2), // 深海青绿
        highlights = listOf(
            "全新勋章系统已上线，快去瞧瞧吧！",
            "开发者勋章 · 限时兑换中 [0000]",
            "GitHub勋章 · 常驻兑换中 [0001]",
            "感恩节勋章 · 限时兑换中 [1126]"
        )
    ),
    AuraVersionInfo(
        version = "v21.0",
        title = "节日彩蛋",
        date = "2026.11",
        isLatest = false,
        accentColor = Color(0xFFE91E63), // 珊瑚玫瑰红
        highlights = listOf(
            "新增节日彩蛋效果，在偶然的巧合下你会发现的。",
            "感恩节快乐🥰"
        )
    ),
    AuraVersionInfo(
        version = "v20.0",
        title = "小组件",
        date = "2026.11",
        isLatest = false,           // 已归档为历史版本
        accentColor = Color(0xFF2589F5), // 质感钴晴蓝（沿用个人纪念图标与时间树主视觉色系）
        highlights = listOf(
            "新增桌面小组件功能。",
            "新增贴纸/倒数日卡片。",
            "新增全天候天气背景效果。",
            "新增安全功能-身份验证器。"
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
            "新增实验室功能-性能监测。"
        )
    ),
    AuraVersionInfo(
        version = "v18.0",
        title = "全新视觉",
        date = "2026.11",
        isLatest = false,
        accentColor = Color(0xFF2EAD5B), // 森系翠绿
        highlights = listOf(
            "本次更新带来了许多新功能，一起来体验吧QAQ",
            "新增应用分享，扫描二维码跳转。",
            "新增应用锁功能，保护您的隐私。",
            "全新的底部导航栏，提升视觉效果。",
            "全新版本日志时间线，提升查阅体验。",
            "页面美术升级，提升视觉效果。",
            "升级了清理缓存空间功能。",
            "使用AI-Agent对应用进行了17项专项体检优化。"
        )
    ),
    AuraVersionInfo(
        version = "v17.0",
        title = "光晕调色",
        date = "2026.10",
        isLatest = false,
        accentColor = Color(0xFF007AFF), // Aura 蓝
        highlights = listOf(
            "新增背景调色功能。"
        )
    ),
    AuraVersionInfo(
        version = "v16.0",
        title = "大图动画",
        date = "2026.10",
        isLatest = false,
        accentColor = Color(0xFF4F74B8), // 石板靛蓝
        highlights = listOf(
            "优化了大图预览动画的视觉效果。"
        )
    ),
    AuraVersionInfo(
        version = "v15.0",
        title = "检测更新",
        date = "2026.10",
        isLatest = false,
        accentColor = Color(0xFFE86A82), // 质感玫瑰粉
        highlights = listOf(
            "大图预览新增下拉跟手返回动画。",
            "新增检测更新功能，下载进度条与实时弹窗。",
            "升级了清理缓存功能，释放无用文件。"
        )
    ),
    AuraVersionInfo(
        version = "v14.0",
        title = "视觉底栏",
        date = "2026.10",
        isLatest = false,
        accentColor = Color(0xFFD99B16), // 暖琥珀金
        highlights = listOf(
            "优化了主页背景色彩的视觉效果。",
            "优化了导航栏的视觉效果。",
            "优化长按自定义排序功能。"
        )
    ),
    AuraVersionInfo(
        version = "v13.0",
        title = "渐变背景",
        date = "2026.09",
        isLatest = false,
        accentColor = Color(0xFFA855F7), // 兰花紫
        highlights = listOf(
            "新增了时态渐变色彩，打破视觉沉闷。"
        )
    ),
    AuraVersionInfo(
        version = "v12.0",
        title = "副标题",
        date = "2026.09",
        isLatest = false,
        accentColor = Color(0xFF14A38B), // 松石青绿
        highlights = listOf(
            "支持长按副标题自定义修改文案。",
            "优化了大图预览页面。"
        )
    ),
    AuraVersionInfo(
        version = "v11.0",
        title = "轮换标题",
        date = "2026.08",
        isLatest = false,
        accentColor = Color(0xFFD946EF), // 质感洋红紫
        highlights = listOf(
            "新增主标语时态轮换功能。"
        )
    ),
    AuraVersionInfo(
        version = "v10.0",
        title = "性能提速",
        date = "2026.08",
        isLatest = false,
        accentColor = Color(0xFFD4921D), // 焦糖琥珀金
        highlights = listOf(
            "优化了页面跟手滑动隐藏效果。",
            "优化了应用运行的性能开销。"
        )
    ),
    AuraVersionInfo(
        version = "v9.0",
        title = "手势升级",
        date = "2026.07",
        isLatest = false,
        accentColor = Color(0xFF2E7D96), // 深湖青
        highlights = listOf(
            "新增滑动隐藏效果。"
        )
    ),
    AuraVersionInfo(
        version = "v8.0",
        title = "多选优化",
        date = "2026.06",
        isLatest = false,
        accentColor = Color(0xFF673AB7), // 经典深紫色 (Material Deep Purple)
        highlights = listOf(
            "支持自定义多选图片。"
        )
    ),
    AuraVersionInfo(
        version = "v7.0",
        title = "高刷适配",
        date = "2026.05",
        isLatest = false,
        accentColor = Color(0xFF0097B2), // 电光湖蓝
        highlights = listOf(
            "适配了 120Hz 帧模式。",
            "新增了长按自定义排序功能。",
            "修复了特定场景下大图预览显示顺序异常的问题。"
        )
    ),
    AuraVersionInfo(
        version = "v6.0",
        title = "存储优化",
        date = "2026.05",
        isLatest = false,
        accentColor = Color(0xFF9E5A67), // 复古梅紫
        highlights = listOf(
            "重构底层加载链路，大幅降低滑动负载。",
            "新增清理缓存功能。"
        )
    ),
    AuraVersionInfo(
        version = "v5.0",
        title = "稳态修复",
        date = "2026.04",
        isLatest = false,
        accentColor = Color(0xFFC026D3), // 品红紫
        highlights = listOf(
            "优化了大图预览功能。",
            "修复了特定机型进入大图预览时的闪退 Bug。"
        )
    ),
    AuraVersionInfo(
        version = "v4.0",
        title = "跟手优化",
        date = "2026.03",
        isLatest = false,
        accentColor = Color(0xFF0284C7), // 深天青蓝
        highlights = listOf(
            "首页标题新增动画效果。",
            "大幅提升界面滑动流畅度。",
            "优化了应用底层架构。"
        )
    ),
    AuraVersionInfo(
        version = "v3.0",
        title = "日志记录",
        date = "2026.03",
        isLatest = false,
        accentColor = Color(0xFF0D9488), // 碧玉青
        highlights = listOf(
            "新增了照片数量调节功能。",
            "新增版本更新日志。"
        )
    ),
    AuraVersionInfo(
        version = "v2.0",
        title = "大图预览",
        date = "2026.02",
        isLatest = false,
        accentColor = Color(0xFF8C7365), // 暖陶棕
        highlights = listOf(
            "新增大图预览功能。",
            "修复已知 Bug。"
        )
    ),
    AuraVersionInfo(
        version = "v1.0",
        title = "初步设计",
        date = "2026.02",
        isLatest = false,
        accentColor = Color(0xFF475569), // 清朗石板蓝灰
        highlights = listOf(
            "设计页面基础布局，引入新功能。",
            "底部新增交互按钮，使用帮助与基础设置。"
        )
    ),
    AuraVersionInfo(
        version = "Beta",
        title = "Aura",
        date = "2026.01",
        isLatest = false,
        accentColor = Color(0xFFE53935), // 质感朱砂红
        highlights = listOf(
            "这是一个照片墙App，用于展示你喜欢的照片。",
            "目前最多添加 4 张。",
            "适配了沉浸式状态栏。",
            "随着AI时代的崛起，似乎悄然发生了一些变化。"
        )
    )
)

private fun versionWatermarkAlpha(isDarkTheme: Boolean, isLatest: Boolean): Float = when {
    isDarkTheme && isLatest -> 0.26f
    isDarkTheme -> 0.22f
    isLatest -> 0.22f
    else -> 0.18f
}

@Composable
fun AuraVersionTimelineRow(
    item: AuraVersionInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val view = LocalView.current
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "TimelineCardPressScale"
    )
    LaunchedEffect(isPressed) {
        if (isPressed) {
            AuraHaptics.tick(view)
        }
    }

    val watermarkText = remember(item.version) {
        if (item.version.equals("Beta", ignoreCase = true)) {
            "β"
        } else {
            item.version.removePrefix("v").substringBefore('.')
        }
    }
    val displayDate = item.date.ifBlank { "2026.12" }
    val cardShape = RoundedCornerShape(22.dp)

    // 纯净云母卡片
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(cardShape)
            .background(
                if (isDarkTheme) {
                    Color(0xFF1C1C1E).copy(alpha = 0.88f)
                } else {
                    Color.White.copy(alpha = 0.92f)
                }
            )
            .then(
                if (!isDarkTheme && item.isLatest) {
                    Modifier.background(item.accentColor.copy(alpha = 0.06f))
                } else {
                    Modifier
                }
            )
            .then(
                if (isDarkTheme) {
                    Modifier.border(
                        width = 0.5.dp,
                        color = Color.White.copy(alpha = 0.09f),
                        shape = cardShape
                    )
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // 右下角巨幅刊号水印（轻微裁切出血）
        Text(
            text = watermarkText,
            fontSize = 64.sp,
            fontWeight = FontWeight.Bold,
            color = item.accentColor.copy(alpha = versionWatermarkAlpha(isDarkTheme, item.isLatest)),
            lineHeight = 64.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 6.dp, y = 14.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = displayDate,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = onSurfaceVariant.copy(alpha = 0.72f),
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
                if (item.isLatest) {
                    Text(
                        text = " · 最新",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = item.accentColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.title,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp,
                color = if (isDarkTheme) Color(0xFFF5F5F7) else Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =========================================================================================
// 📄 [空间 3 专属] 全屏二级版本更新详情页：AuraVersionDetailScreen（iOS 特刊封面风）
// - 顶部大数字水印透明度遵循浅色 0.18f / 深色 0.22f 历史版本梯次（较最新卡片低 0.04f，避免干扰正文阅读）
// - 顶部 100.dp / 底部 156.dp 采用 Offscreen + BlendMode.DstIn 实现上下渐隐模糊过渡
// =========================================================================================
@Composable
fun AuraVersionDetailScreen(
    versionInfo: AuraVersionInfo,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = LocalIsDarkTheme.current
    val density = LocalDensity.current
    val scrollState = key(versionInfo.version) { rememberScrollState() }
    val bgColor = if (isDarkTheme) Color(0xFF090B0F) else Color(0xFFFAFAFA)
    val textPrimary = if (isDarkTheme) Color(0xFFF5F5F7) else Color(0xFF0F172A)

    val topFadePx = remember(density) { with(density) { 100.dp.toPx() } }
    val bottomFadePx = remember(density) { with(density) { 156.dp.toPx() } }
    val topAlphaMaskBrush = remember(topFadePx, bgColor) {
        Brush.verticalGradient(
            0.0f to bgColor.copy(alpha = 0.84f),
            0.55f to bgColor.copy(alpha = 0.76f),
            0.82f to bgColor.copy(alpha = 0.30f),
            1.0f to Color.Transparent,
            startY = 0f,
            endY = topFadePx
        )
    }
    val bottomAlphaMaskBrush = remember(bottomFadePx, bgColor) {
        Brush.verticalGradient(
            0.0f to Color.Transparent,
            0.18f to bgColor.copy(alpha = 0.30f),
            0.45f to bgColor.copy(alpha = 0.76f),
            1.0f to bgColor.copy(alpha = 0.84f),
            startY = 0f,
            endY = bottomFadePx
        )
    }

    val watermarkText = remember(versionInfo.version) {
        if (versionInfo.version.equals("Beta", ignoreCase = true)) {
            "β"
        } else {
            versionInfo.version.removePrefix("v").substringBefore('.')
        }
    }
    val coverHeaderBrush = remember(versionInfo.accentColor) {
        Brush.verticalGradient(
            colors = listOf(
                versionInfo.accentColor.copy(alpha = 0.13f),
                Color.Transparent
            )
        )
    }
    val statusTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val highlightItems = remember(versionInfo.highlights) {
        versionInfo.highlights.filter { it.isNotBlank() }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        // 可滚动内容区（轻量顶部 100.dp / 底部 156.dp 边缘渐隐遮罩，零 Offscreen FBO）
        Column(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    val h = size.height
                    if (h > 0f) {
                        val safeTop = topFadePx.coerceAtMost(h * 0.5f)
                        drawRect(
                            brush = topAlphaMaskBrush,
                            topLeft = Offset.Zero,
                            size = Size(size.width, safeTop)
                        )
                        val safeBottom = bottomFadePx.coerceAtMost(h * 0.5f)
                        withTransform({ translate(top = h - safeBottom) }) {
                            drawRect(
                                brush = bottomAlphaMaskBrush,
                                topLeft = Offset.Zero,
                                size = Size(size.width, safeBottom)
                            )
                        }
                    }
                }
                .verticalScroll(scrollState)
                .padding(bottom = navBottomPadding + 64.dp)
        ) {
            // 顶部特刊渐变头图
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(coverHeaderBrush)
                    .padding(
                        start = 22.dp,
                        end = 22.dp,
                        top = statusTopPadding + 28.dp,
                        bottom = 24.dp
                    )
            ) {
                // 右上角巨幅半透明版本号水印
                Text(
                    text = watermarkText,
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold,
                    color = versionInfo.accentColor.copy(alpha = versionWatermarkAlpha(isDarkTheme, versionInfo.isLatest)),
                    lineHeight = 96.sp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-12).dp)
                )

                val displayDate = versionInfo.date.ifBlank { "2026.12" }
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (versionInfo.isLatest) "$displayDate（最新）" else displayDate,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = versionInfo.accentColor,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = versionInfo.title,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.4).sp,
                        color = textPrimary,
                        lineHeight = 36.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // 0.5.dp 极细分割线
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.5.dp)
                            .background(
                                if (isDarkTheme) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f)
                            )
                    )
                }
            }

            // iOS 分组圆角亮点卡片列表
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                highlightItems.forEachIndexed { index, note ->
                    val cardShape = RoundedCornerShape(18.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(
                                if (isDarkTheme) {
                                    Color(0xFF1C1C1E).copy(alpha = 0.88f)
                                } else {
                                    Color.White.copy(alpha = 0.92f)
                                }
                            )
                            .border(
                                width = 0.5.dp,
                                color = if (isDarkTheme) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.06f),
                                shape = cardShape
                            )
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = (index + 1).toString().padStart(2, '0'),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = versionInfo.accentColor,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = note,
                            fontSize = 15.sp,
                            color = if (isDarkTheme) Color(0xFFE5E5EA) else Color(0xFF1E293B),
                            lineHeight = 23.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================================
// 💙 [冷启动开屏动画：AuraHealingFaceSplashOverlay]
// 【1:1 复刻新桌面治愈蓝脸图标 + 2350ms 四阶段慢赏动画时序（120Hz 零逐帧对象分配）】
// - 阶段一 (0ms ~ 650ms)：图标舞台由 0.90f 柔和缩放至 1.0f，#24B8F8 高拱头顶从舞台底部探头升起
// - 阶段二 (550ms ~ 1250ms)：PathMeasure.getSegment 渐进描摹左右闭眼与微笑嘴角，#A1E3FF 腮红柔和晕开
// - 阶段三 (1250ms ~ 1850ms)：600ms 静谧驻足观赏窗口，轻柔呼吸微胀 (1.0f -> 1.035f -> 1.0f) 与外圈微光呼吸
// - 阶段四 (1850ms ~ 2350ms)：遮罩 480ms 淡出且舞台叠加外扩（峰值 1.10f）上浮；1900ms 起 450ms 上浮揭示主页
// =========================================================================================

@Composable
private fun AuraHealingFaceSplashOverlay(
    isDarkTheme: Boolean,
    onRevealProgressChange: (Float) -> Unit,
    onFinished: () -> Unit
) {
    val latestOnRevealProgressChange by rememberUpdatedState(onRevealProgressChange)
    val latestOnFinished by rememberUpdatedState(onFinished)

    val stagePop = remember { Animatable(0f) }
    val eyeProgress = remember { Animatable(0f) }
    val smileProgress = remember { Animatable(0f) }
    val blushProgress = remember { Animatable(0f) }
    val breatheProgress = remember { Animatable(0f) }
    val exitExpandProgress = remember { Animatable(0f) }
    val bubblePhase = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }
    val revealAnim = remember { Animatable(0f) }

    val bubbleXOffsets = remember { floatArrayOf(-0.62f, -0.48f, -0.34f, 0.38f, 0.52f, 0.64f) }
    val bubbleStartYs = remember { floatArrayOf(0.45f, 0.62f, 0.54f, 0.48f, 0.60f, 0.52f) }
    val bubbleRadiusRatios = remember { floatArrayOf(0.022f, 0.016f, 0.026f, 0.018f, 0.024f, 0.015f) }
    val bubbleSpeeds = remember { floatArrayOf(0.95f, 1.15f, 0.85f, 1.05f, 0.90f, 1.20f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            val bubbleJob = launch {
                bubblePhase.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 2350,
                        easing = LinearEasing
                    )
                )
            }

            val stage1Job = launch {
                stagePop.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 650,
                        easing = CubicBezierEasing(0.22f, 1.06f, 0.36f, 1.0f)
                    )
                )
            }

            val stage2EyesJob = launch {
                delay(550L)
                eyeProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 500,
                        easing = FastOutSlowInEasing
                    )
                )
            }

            val stage2SmileJob = launch {
                delay(750L)
                smileProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 500,
                        easing = FastOutSlowInEasing
                    )
                )
            }

            val stage2BlushJob = launch {
                delay(750L)
                blushProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 500,
                        easing = FastOutSlowInEasing
                    )
                )
            }

            val stage3BreatheJob = launch {
                delay(1250L)
                breatheProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 600,
                        easing = FastOutSlowInEasing
                    )
                )
            }

            val stage4AlphaJob = launch {
                delay(1850L)
                overlayAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = 480,
                        easing = FastOutSlowInEasing
                    )
                )
            }

            val stage4ExpandJob = launch {
                delay(1850L)
                exitExpandProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 480,
                        easing = FastOutSlowInEasing
                    )
                )
            }

            val stage4RevealJob = launch {
                delay(1900L)
                revealAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = 450,
                        easing = FastOutSlowInEasing
                    )
                ) {
                    latestOnRevealProgressChange(value)
                }
            }

            listOf(
                bubbleJob,
                stage1Job,
                stage2EyesJob,
                stage2SmileJob,
                stage2BlushJob,
                stage3BreatheJob,
                stage4AlphaJob,
                stage4ExpandJob,
                stage4RevealJob
            ).joinAll()
        }
        latestOnRevealProgressChange(1f)
        latestOnFinished()
    }

    val backgroundColor = if (isDarkTheme) Color(0xFF0F1216) else Color(0xFFFFFFFF)
    val stageSurfaceColor = if (isDarkTheme) Color(0xFF161B22) else Color(0xFFFFFFFF)
    val faceBlue = Color(0xFF24B8F8)
    val featureBlack = Color(0xFF0D1117)
    val blushBlue = Color(0xFFA1E3FF)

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
                .size(184.dp)
                .graphicsLayer {
                    val breatheWave = sin(PI.toFloat() * breatheProgress.value)
                    val s = (0.90f + 0.10f * stagePop.value) +
                        0.035f * breatheWave +
                        0.10f * exitExpandProgress.value
                    scaleX = s
                    scaleY = s
                    translationY = -24.dp.toPx() * exitExpandProgress.value
                }
                .drawWithCache {
                    if (size.width <= 0f || size.height <= 0f) {
                        return@drawWithCache onDrawBehind {}
                    }
                    val stageSize = size.width
                    val scaleUnit = stageSize / 1024f
                    val cornerRadiusPx = 48.dp.toPx()
                    val stageCenter = Offset(stageSize * 0.5f, stageSize * 0.5f)
                    val glowRadius = stageSize * 0.85f
                    if (glowRadius <= 0f) {
                        return@drawWithCache onDrawBehind {}
                    }
                    val rippleStroke = Stroke(width = 1.6.dp.toPx())

                    val glowBrush = Brush.radialGradient(
                        colors = listOf(
                            faceBlue.copy(alpha = if (isDarkTheme) 0.34f else 0.26f),
                            faceBlue.copy(alpha = if (isDarkTheme) 0.12f else 0.08f),
                            Color.Transparent
                        ),
                        center = stageCenter,
                        radius = glowRadius
                    )

                    val stageClipPath = Path().apply {
                        addRoundRect(
                            RoundRect(
                                left = 0f,
                                top = 0f,
                                right = stageSize,
                                bottom = stageSize,
                                radiusX = cornerRadiusPx,
                                radiusY = cornerRadiusPx
                            )
                        )
                    }

                    val archPath = Path().apply {
                        moveTo(30.77f * scaleUnit, 835.23f * scaleUnit)
                        arcTo(
                            rect = Rect(
                                left = (512f - 481.23f) * scaleUnit,
                                top = (835.23f - 481.23f) * scaleUnit,
                                right = (512f + 481.23f) * scaleUnit,
                                bottom = (835.23f + 481.23f) * scaleUnit
                            ),
                            startAngleDegrees = 180f,
                            sweepAngleDegrees = 180f,
                            forceMoveTo = false
                        )
                        lineTo(1024f * scaleUnit, 835.23f * scaleUnit)
                        lineTo(1024f * scaleUnit, 1024f * scaleUnit)
                        lineTo(0f, 1024f * scaleUnit)
                        lineTo(0f, 835.23f * scaleUnit)
                        close()
                    }

                    // 严格应用 <group> 变换：pivot = (512, 515.91), scale = 0.58f, translateY = -34f
                    fun gx(x: Float): Float = ((x - 512f) * 0.58f + 512f) * scaleUnit
                    fun gy(y: Float): Float = ((y - 515.91f) * 0.58f + 515.91f - 34f) * scaleUnit

                    val leftEyePath = Path().apply {
                        moveTo(gx(261f), gy(476f))
                        cubicTo(
                            gx(282f), gy(542f),
                            gx(404f), gy(542f),
                            gx(425f), gy(476f)
                        )
                    }
                    val rightEyePath = Path().apply {
                        moveTo(gx(602f), gy(475f))
                        cubicTo(
                            gx(623f), gy(541f),
                            gx(744f), gy(541f),
                            gx(765f), gy(475f)
                        )
                    }
                    val smilePath = Path().apply {
                        moveTo(gx(398f), gy(710f))
                        cubicTo(
                            gx(436f), gy(772f),
                            gx(588f), gy(772f),
                            gx(625f), gy(709f)
                        )
                    }

                    val leftEyeMeasure = PathMeasure().apply { setPath(leftEyePath, false) }
                    val rightEyeMeasure = PathMeasure().apply { setPath(rightEyePath, false) }
                    val smileMeasure = PathMeasure().apply { setPath(smilePath, false) }
                    val leftEyeLen = leftEyeMeasure.length
                    val rightEyeLen = rightEyeMeasure.length
                    val smileLen = smileMeasure.length

                    val dstLeftEye = Path()
                    val dstRightEye = Path()
                    val dstSmile = Path()

                    val featureStroke = Stroke(
                        width = 45f * 0.58f * scaleUnit,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )

                    val leftBlushCenter = Offset(gx(299f), gy(716f))
                    val rightBlushCenter = Offset(gx(725f), gy(716f))
                    val blushRadius = 63f * 0.58f * scaleUnit
                    val stageCornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadiusPx, cornerRadiusPx)

                    onDrawBehind {
                        val breatheWave = sin(PI.toFloat() * breatheProgress.value)
                        val glowAlpha = (0.14f + 0.14f * stagePop.value + 0.05f * breatheWave).coerceIn(0f, 1f)
                        drawCircle(
                            brush = glowBrush,
                            radius = glowRadius,
                            center = stageCenter,
                            alpha = glowAlpha
                        )

                        val rippleP = breatheProgress.value
                        if (rippleP > 0.001f) {
                            val rippleR = stageSize * (0.52f + 0.20f * rippleP)
                            val rippleAlpha = 0.22f * sin(PI.toFloat() * rippleP)
                            drawCircle(
                                color = faceBlue,
                                radius = rippleR,
                                center = stageCenter,
                                alpha = rippleAlpha,
                                style = rippleStroke
                            )
                        }

                        val bubbleP = bubblePhase.value
                        val bubbleFadeOut = 1f - exitExpandProgress.value
                        if (bubbleFadeOut > 0.005f) {
                            for (i in 0 until 6) {
                                val t = (bubbleP * bubbleSpeeds[i] + i * 0.14f) % 1f
                                val bx = stageCenter.x + bubbleXOffsets[i] * stageSize +
                                    sin((t * 2f * PI + i).toDouble()).toFloat() * (stageSize * 0.03f)
                                val by = stageCenter.y + bubbleStartYs[i] * stageSize - t * (stageSize * 1.15f)
                                val br = bubbleRadiusRatios[i] * stageSize
                                val ba = (0.45f * sin(PI.toFloat() * t)).coerceIn(0f, 0.45f) * bubbleFadeOut
                                if (ba > 0.005f) {
                                    drawCircle(
                                        color = blushBlue,
                                        radius = br,
                                        center = Offset(bx, by),
                                        alpha = ba
                                    )
                                }
                            }
                        }

                        drawRoundRect(
                            color = stageSurfaceColor,
                            cornerRadius = stageCornerRadius
                        )

                        clipPath(stageClipPath) {
                            val archOffsetY = (1f - stagePop.value) * (stageSize * 0.36f)
                            translate(left = 0f, top = archOffsetY) {
                                drawPath(
                                    path = archPath,
                                    color = faceBlue
                                )
                            }

                            val blushP = blushProgress.value
                            if (blushP > 0.001f) {
                                val r = blushRadius * (0.2f + 0.8f * blushP)
                                val a = blushP.coerceIn(0f, 1f)
                                drawCircle(
                                    color = blushBlue,
                                    radius = r,
                                    center = leftBlushCenter,
                                    alpha = a
                                )
                                drawCircle(
                                    color = blushBlue,
                                    radius = r,
                                    center = rightBlushCenter,
                                    alpha = a
                                )
                            }

                            val eyeP = eyeProgress.value.coerceIn(0f, 1f)
                            if (eyeP > 0.001f) {
                                dstLeftEye.reset()
                                dstRightEye.reset()
                                leftEyeMeasure.getSegment(0f, leftEyeLen * eyeP, dstLeftEye, true)
                                rightEyeMeasure.getSegment(0f, rightEyeLen * eyeP, dstRightEye, true)
                                drawPath(
                                    path = dstLeftEye,
                                    color = featureBlack,
                                    style = featureStroke
                                )
                                drawPath(
                                    path = dstRightEye,
                                    color = featureBlack,
                                    style = featureStroke
                                )
                            }

                            val smileP = smileProgress.value.coerceIn(0f, 1f)
                            if (smileP > 0.001f) {
                                dstSmile.reset()
                                smileMeasure.getSegment(0f, smileLen * smileP, dstSmile, true)
                                drawPath(
                                    path = dstSmile,
                                    color = featureBlack,
                                    style = featureStroke
                                )
                            }
                        }
                    }
                }
        )
    }
}
