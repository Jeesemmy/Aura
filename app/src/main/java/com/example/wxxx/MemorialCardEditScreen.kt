package com.example.wxxx

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.BitmapFactory
import android.media.ExifInterface
import android.net.Uri
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.wxxx.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar
import java.util.Locale

/**
 * 🛠️ [Aura 纪念大树：二级自定义编辑页面 (所见即所得)]
 * 严格包含：统一居中标题、顶部实时预览区 + 2×2/4×2 热切换胶囊、
 * 私有目录防丢图存储与全系大圆角设计规范。
 */
@SuppressLint("UnusedBoxWithConstraintsScope")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MemorialCardEditScreen(
    initialCard: MemorialCard,
    onSaveCard: (MemorialCard) -> Unit,
    onBack: () -> Unit,
    onBackEnabledChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val isDarkTheme = LocalIsDarkTheme.current
    val repository = remember { MemorialRepository.getInstance(context) }

    // 编辑中的状态 (为贴纸初始化图片库，兼容历史单图与多图数据)
    var currentCard by remember {
        val initialPaths = if (initialCard.type == MemorialCardType.STICKER) {
            if (initialCard.stickerImagePaths.isNotEmpty()) {
                initialCard.stickerImagePaths
            } else if (!initialCard.imagePath.isNullOrBlank()) {
                listOf(initialCard.imagePath!!)
            } else {
                emptyList()
            }
        } else {
            initialCard.stickerImagePaths
        }
        mutableStateOf(
            if (initialCard.type == MemorialCardType.STICKER) {
                initialCard.copy(
                    stickerImagePaths = initialPaths,
                    imagePath = initialPaths.firstOrNull()
                )
            } else {
                initialCard
            }
        )
    }
    var isSavingImage by remember { mutableStateOf(false) }

    val photoPaths = currentCard.stickerImagePaths
    val canRotate = photoPaths.size > 1

    // 核心状态联动：当图片库数量 <= 1 时，强制重置轮播状态为 false
    LaunchedEffect(canRotate) {
        if (!canRotate && currentCard.isRotationEnabled) {
            currentCard = currentCard.copy(isRotationEnabled = false)
        }
    }

    // 贴纸多图选择器 (统一固定入口，压缩存储至私有目录并追加到当前列表末尾，总上限 12 张)
    val stickerPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 12)
    ) { uris: List<Uri> ->
        MainActivity.skipNextBackgroundLock = false
        if (uris.isNotEmpty()) {
            val currentPaths = currentCard.stickerImagePaths
            val availableSlots = (12 - currentPaths.size).coerceAtLeast(0)
            if (availableSlots <= 0) {
                Toast.makeText(context, "最多添加12张哦~", Toast.LENGTH_SHORT).show()
                return@rememberLauncherForActivityResult
            }
            val urisToProcess = uris.take(availableSlots)
            if (uris.size > availableSlots) {
                Toast.makeText(context, "最多添加12张哦~", Toast.LENGTH_SHORT).show()
            }
            isSavingImage = true
            scope.launch {
                val savedPaths = repository.saveStickerImages(urisToProcess)
                if (savedPaths.isNotEmpty()) {
                    val updatedPaths = (currentPaths + savedPaths).distinct().take(12)
                    currentCard = currentCard.copy(
                        stickerImagePaths = updatedPaths,
                        imagePath = updatedPaths.firstOrNull(),
                        isRotationEnabled = false // 多选添加照片后默认关闭，必须由用户主动点击开启
                    )
                }
                isSavingImage = false
            }
        }
    }

    // 倒数日背景照片选择器
    val bgPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        MainActivity.skipNextBackgroundLock = false
        if (uri != null) {
            isSavingImage = true
            scope.launch {
                val savedPath = repository.saveImageToPrivateStorage(uri)
                if (savedPath != null) {
                    currentCard = currentCard.copy(
                        bgImagePath = savedPath,
                        imageCropScale = 1f,
                        imageCropOffsetX = 0f,
                        imageCropOffsetY = 0f
                    )
                }
                isSavingImage = false
            }
        }
    }

    val cardSurface = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
    val cardBorder = if (isDarkTheme) Color(0xFF28282E) else Color(0xFFE2E2E7)
    val cardBorderWidth = 0.8.dp

    val isCountdown = currentCard.type == MemorialCardType.COUNTDOWN

    // 贴纸 & 倒数日统一全屏三级子页面状态
    val canCropSticker = photoPaths.isNotEmpty()
    val canCropCountdown = !currentCard.bgImagePath.isNullOrBlank()
    var activeSubScreen by remember { mutableStateOf<StickerSubScreen?>(null) }
    var activeCountdownSubScreen by remember { mutableStateOf<CountdownSubScreen?>(null) }
    var subScreenUnderlayProgress by remember { mutableFloatStateOf(0f) }
    var draggingGalleryPath by remember { mutableStateOf<String?>(null) }

    var cropStickerPath by remember { mutableStateOf<String?>(null) }
    var draftStickerCropMap by remember { mutableStateOf<Map<String, ImageCropSpec>>(emptyMap()) }
    var draftStickerCropScale by remember { mutableFloatStateOf(1f) }
    var draftStickerCropOffsetX by remember { mutableFloatStateOf(0f) }
    var draftStickerCropOffsetY by remember { mutableFloatStateOf(0f) }
    var isStickerCropGestureActive by remember { mutableStateOf(false) }

    val stickerCropRowAlpha by animateFloatAsState(
        targetValue = if (canCropSticker) 1f else 0.45f,
        animationSpec = tween(220),
        label = "stickerCropRowAlpha"
    )

    // 倒数日日期滚轮抽屉折叠状态（默认收起）
    var isDateDrawerExpanded by remember { mutableStateOf(false) }

    var draftCropScale by remember { mutableFloatStateOf(currentCard.imageCropScale) }
    var draftCropOffsetX by remember { mutableFloatStateOf(currentCard.imageCropOffsetX) }
    var draftCropOffsetY by remember { mutableFloatStateOf(currentCard.imageCropOffsetY) }
    var isCropGestureActive by remember { mutableStateOf(false) }

    LaunchedEffect(canCropSticker, canCropCountdown, isCountdown) {
        if (activeSubScreen == StickerSubScreen.CROP) {
            if (!isCountdown && !canCropSticker) {
                activeSubScreen = null
            } else if (isCountdown && !canCropCountdown) {
                activeSubScreen = null
            }
        }
    }

    LaunchedEffect(activeSubScreen, photoPaths.size) {
        if (activeSubScreen != StickerSubScreen.GALLERY || photoPaths.size <= 1) {
            draggingGalleryPath = null
        }
    }

    val latestOnBackEnabledChanged by rememberUpdatedState(onBackEnabledChanged)
    val isBackGestureAllowed = !(isSavingImage || isStickerCropGestureActive || isCropGestureActive || activeSubScreen != null || activeCountdownSubScreen != null)
    LaunchedEffect(isBackGestureAllowed) {
        latestOnBackEnabledChanged(isBackGestureAllowed)
    }

    val cropCardAlpha by animateFloatAsState(
        targetValue = if (canCropCountdown) 1f else 0.45f,
        animationSpec = tween(220),
        label = "countdownCropCardAlpha"
    )

    val launchStickerPicker: () -> Unit = {
        if (currentCard.stickerImagePaths.size >= 12) {
            Toast.makeText(context, "最多添加12张哦~", Toast.LENGTH_SHORT).show()
        } else {
            MainActivity.skipNextBackgroundLock = true
            stickerPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }

    val deleteStickerPhoto: (String) -> Unit = { path ->
        AuraHaptics.heavy(view)
        val remaining = currentCard.stickerImagePaths.filter { it != path }
        currentCard = currentCard.copy(
            stickerImagePaths = remaining,
            isRotationEnabled = if (remaining.size <= 1) false else currentCard.isRotationEnabled,
            imagePath = remaining.firstOrNull(),
            stickerCropMap = currentCard.stickerCropMap - path
        )
        scope.launch {
            repository.deleteImageFileIfUnused(path)
        }
    }

    val openStickerCropSubScreen: () -> Unit = {
        val initialPath = photoPaths.firstOrNull()
        val spec = initialPath?.let { currentCard.stickerCropMap[it] } ?: ImageCropSpec()
        cropStickerPath = initialPath
        draftStickerCropMap = currentCard.stickerCropMap
        draftStickerCropScale = spec.scale
        draftStickerCropOffsetX = spec.offsetX
        draftStickerCropOffsetY = spec.offsetY
        activeCountdownSubScreen = null
        activeSubScreen = StickerSubScreen.CROP
    }

    // 🎨 模式感知的主题强调色：贴纸模式走翡翠绿，倒数日模式 1:1 对齐灵感愿望树果实同款晴空蓝
    val accentColor = if (isCountdown) {
        if (isDarkTheme) Color(0xFF38BDF8) else Color(0xFF0284C7)
    } else {
        Color(0xFF10B981)
    }
    val accentContentColor = if (isCountdown) {
        if (isDarkTheme) Color.Black else Color.White
    } else {
        Color.Black
    }

    val density = LocalDensity.current
    val scrollState = rememberScrollState()

    val isImeVisible = WindowInsets.ime.getBottom(density) > 0

    val bgColor = if (isDarkTheme) Color(0xFF0D0D0F) else Color(0xFFFAFAFA)
    val fadePx = with(density) { 100.dp.toPx() }
    val topAlphaMaskBrush = remember(bgColor, fadePx) {
        Brush.verticalGradient(
            0.0f to bgColor.copy(alpha = 0.84f),
            0.55f to bgColor.copy(alpha = 0.76f),
            0.82f to bgColor.copy(alpha = 0.30f),
            1.0f to Color.Transparent,
            startY = 0f,
            endY = fadePx
        )
    }

    // 🌟 全屏统一纯净底色基底 (浅色 #FAFAFA / 深色 #0D0D0F，彻底移除旧版光晕渐变)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        // 1. 主体配置内容 (底层全屏可垂直滚动，接入 imePadding 与轻量顶部边缘渐变遮罩)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .graphicsLayer {
                    alpha = auraAxisUnderlayAlpha(subScreenUnderlayProgress)
                    translationX = auraAxisUnderlayTranslationX(size.width, subScreenUnderlayProgress)
                }
                .drawWithContent {
                    drawContent()
                    val h = size.height
                    if (h > 0f) {
                        drawRect(
                            brush = topAlphaMaskBrush,
                            topLeft = Offset.Zero,
                            size = Size(size.width, fadePx.coerceAtMost(h))
                        )
                    }
                }
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.statusBarsPadding().height(68.dp))
            // --- 顶部去框化悬浮实时预览台 + 尺寸热切换 (120Hz 物理弹簧过渡与形变伸缩) ---
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = 0.82f,
                            stiffness = 380f
                        )
                    )
            ) {
                // 规格热切换胶囊 (丝滑药丸滑块 + 物理弹簧横移)
                BoxWithConstraints(
                    modifier = Modifier
                        .width(210.dp)
                        .height(34.dp)
                        .clip(CircleShape)
                        .background(if (isDarkTheme) Color(0xFF16161A) else Color(0xFFF2F2F5))
                        .border(if (isDarkTheme) 0.8.dp else 0.dp, cardBorder, CircleShape)
                        .padding(3.dp)
                ) {
                    val itemWidth = maxWidth / 2
                    val is4x2 = currentCard.size == MemorialCardSize.SIZE_4X2
                    val indicatorOffset by animateDpAsState(
                        targetValue = if (is4x2) itemWidth else 0.dp,
                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                        label = "IndicatorOffset"
                    )

                    // 独立高亮滑块药丸 (Indicator Pill)
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(indicatorOffset.roundToPx(), 0) }
                            .width(itemWidth)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(accentColor)
                    )

                    // 左右两个交互标签文本 (文字颜色平滑过渡)
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val color2x2 by animateColorAsState(
                            targetValue = if (!is4x2) accentContentColor else if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                            animationSpec = tween(220),
                            label = "TextColor2x2"
                        )
                        val color4x2 by animateColorAsState(
                            targetValue = if (is4x2) accentContentColor else if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                            animationSpec = tween(220),
                            label = "TextColor4x2"
                        )

                        // 2×2 切换项
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    if (currentCard.size != MemorialCardSize.SIZE_2X2) {
                                        currentCard = currentCard.copy(size = MemorialCardSize.SIZE_2X2)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "2×2 正方",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = color2x2
                            )
                        }

                        // 4×2 切换项
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    if (currentCard.size != MemorialCardSize.SIZE_4X2) {
                                        currentCard = currentCard.copy(size = MemorialCardSize.SIZE_4X2)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "4×2 宽幅",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = color4x2
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 实时卡片渲染区 (AnimatedContent 柔和交叉淡入与微缩放)
                AnimatedContent(
                    targetState = currentCard.size,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(220, delayMillis = 50)) +
                                scaleIn(initialScale = 0.96f, animationSpec = tween(240, easing = FastOutSlowInEasing)))
                            .togetherWith(
                                fadeOut(animationSpec = tween(140)) +
                                        scaleOut(targetScale = 0.97f, animationSpec = tween(140))
                            )
                    },
                    label = "CardPreviewAnimatedContent",
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) { targetSize ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        val cardModifier = if (targetSize == MemorialCardSize.SIZE_2X2) {
                            Modifier
                                .fillMaxWidth(0.62f)
                                .widthIn(max = 200.dp)
                        } else {
                            Modifier.fillMaxWidth()
                        }
                        val emptyStickerClickModifier = if (!isCountdown && photoPaths.isEmpty()) {
                            Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                launchStickerPicker()
                            }
                        } else {
                            Modifier
                        }
                        MemorialCardView(
                            card = currentCard.copy(size = targetSize),
                            modifier = cardModifier.then(emptyStickerClickModifier),
                            isPreview = true
                        )
                    }
                }

                if (isSavingImage) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "正在应用...",
                        fontSize = 11.5.sp,
                        color = accentColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // --- 区分模块配置项 ---
            if (currentCard.type == MemorialCardType.STICKER) {
                // ==================== 贴纸配置项 ====================
                Text(
                    text = "设定",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                    modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
                )

                // 1. 「照片设定」三合一分组聚合卡片 (1:1 对齐设置页 24.dp 圆角 + 0.8.dp 描边 + 0.75.dp 分割线)
                val rotationStatusText = when {
                    photoPaths.size <= 1 -> null
                    !currentCard.isRotationEnabled -> "已关闭"
                    currentCard.rotationIntervalMinutes >= 60 -> "每 ${currentCard.rotationIntervalMinutes / 60} 小时"
                    else -> "每 ${currentCard.rotationIntervalMinutes} 分钟"
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(cardSurface)
                        .border(cardBorderWidth, cardBorder, RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        PhotoSettingGroupedRow(
                            iconRes = R.drawable.ic_sticker_gallery,
                            iconContentDescription = "图库",
                            title = "图库",
                            statusText = if (photoPaths.isEmpty()) null else "${photoPaths.size}/12 张",
                            enabled = true,
                            contentAlpha = 1f,
                            showArrow = true,
                            isDarkTheme = isDarkTheme,
                            onClick = {
                                activeSubScreen = StickerSubScreen.GALLERY
                            }
                        )

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = cardBorder
                        )

                        PhotoSettingGroupedRow(
                            iconRes = R.drawable.ic_sticker_crop,
                            iconContentDescription = "调整尺寸",
                            title = "调整尺寸",
                            statusText = null,
                            enabled = canCropSticker,
                            contentAlpha = stickerCropRowAlpha,
                            showArrow = true,
                            isDarkTheme = isDarkTheme,
                            onClick = openStickerCropSubScreen
                        )

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = cardBorder
                        )

                        PhotoSettingGroupedRow(
                            iconRes = R.drawable.ic_sticker_rotation,
                            iconContentDescription = "图片轮换",
                            title = "图片轮换",
                            statusText = rotationStatusText,
                            enabled = canCropSticker,
                            contentAlpha = stickerCropRowAlpha,
                            showArrow = true,
                            isDarkTheme = isDarkTheme,
                            onClick = {
                                activeSubScreen = StickerSubScreen.ROTATION
                            }
                        )
                    }
                }

            } else {
                // ==================== 倒数日配置项 ====================
                val primaryColor = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
                val textPrimary = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                val textSecondary = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                val arrowTint = if (isDarkTheme) Color(0xFF5A5A64) else Color(0xFFB8B8C0)

                Text(
                    text = "文案与时间",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = textSecondary,
                    modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                )

                var isEventNameFocused by remember { mutableStateOf(false) }
                val countdown = calculateCountdown(currentCard)
                val isToday = remember(currentCard.targetDateMillis) {
                    val calNow = Calendar.getInstance()
                    val calTarget = Calendar.getInstance().apply { timeInMillis = currentCard.targetDateMillis }
                    calNow.get(Calendar.YEAR) == calTarget.get(Calendar.YEAR) &&
                        calNow.get(Calendar.DAY_OF_YEAR) == calTarget.get(Calendar.DAY_OF_YEAR)
                }

                // 1. 「文案与时间」二合一圆角分组卡片
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(cardSurface)
                        .border(cardBorderWidth, cardBorder, RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // 上半部分：事件名称输入行
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .padding(horizontal = 18.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (currentCard.eventName.isEmpty()) {
                                    Text(
                                        text = "倒数日事件名称",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = textSecondary.copy(alpha = 0.7f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = currentCard.eventName,
                                    onValueChange = { currentCard = currentCard.copy(eventName = it) },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = textPrimary
                                    ),
                                    cursorBrush = SolidColor(accentColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { focusState ->
                                            isEventNameFocused = focusState.isFocused
                                        }
                                )
                            }
                            if (currentCard.eventName.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f))
                                        .clickable {
                                            currentCard = currentCard.copy(eventName = "")
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "清除事件名称",
                                        tint = textSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            thickness = 0.75.dp,
                            color = cardBorder
                        )

                        // 下半部分：目标日期行 + 内嵌滚轮抽屉
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    isDateDrawerExpanded = !isDateDrawerExpanded
                                }
                                .padding(horizontal = 18.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(26.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_nav_calendar_check_2),
                                    contentDescription = "选择日期",
                                    tint = primaryColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "目标日期：${countdown.formattedTargetDate}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = countdown.fullDisplay,
                                    fontSize = 12.sp,
                                    color = accentColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            AnimatedVisibility(
                                visible = !isToday,
                                enter = fadeIn(animationSpec = tween(180)) + scaleIn(initialScale = 0.92f),
                                exit = fadeOut(animationSpec = tween(150)) + scaleOut(targetScale = 0.92f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(accentColor.copy(alpha = 0.12f))
                                        .clickable {
                                            currentCard = currentCard.copy(targetDateMillis = System.currentTimeMillis())
                                        }
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "今天",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor
                                    )
                                }
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = arrowTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        AnimatedVisibility(
                            visible = isDateDrawerExpanded,
                            enter = expandVertically(
                                animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
                                expandFrom = Alignment.Top
                            ) + fadeIn(
                                animationSpec = tween(durationMillis = 220, delayMillis = 30, easing = LinearOutSlowInEasing)
                            ),
                            exit = shrinkVertically(
                                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                                shrinkTowards = Alignment.Top
                            ) + fadeOut(
                                animationSpec = tween(durationMillis = 180, easing = FastOutLinearInEasing)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 18.dp, end = 18.dp, bottom = 16.dp)
                            ) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(bottom = 12.dp),
                                    thickness = 0.5.dp,
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
                                )

                                AuraDateWheelPicker(
                                    selectedDateMillis = currentCard.targetDateMillis,
                                    onDateSelected = { newDateMillis ->
                                        currentCard = currentCard.copy(targetDateMillis = newDateMillis)
                                    },
                                    accentColor = accentColor,
                                    isDarkTheme = isDarkTheme
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2. 「设定」五合一单行分组卡片
                Text(
                    text = "设定",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = textSecondary,
                    modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                )

                val activeTextColorHex = currentCard.textColorHex.ifBlank { "#FFFFFF" }
                val activeBackgroundName = if (!currentCard.bgImagePath.isNullOrBlank()) {
                    "已用照片"
                } else {
                    auraCountdownGradients.getOrElse(currentCard.gradientIndex) { auraCountdownGradients[1] }.name
                }
                val repeatShortText = when {
                    currentCard.repeatWeekly -> "每周"
                    currentCard.repeatMonthly -> "每月"
                    currentCard.repeatAnnually -> "每年"
                    else -> "不重复"
                }
                val hasBgPhoto = !currentCard.bgImagePath.isNullOrBlank()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(cardSurface)
                        .border(cardBorderWidth, cardBorder, RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // ① 选择照片
                        PhotoSettingGroupedRow(
                            iconRes = R.drawable.ic_sticker_gallery,
                            iconContentDescription = "选择照片",
                            title = "选择照片",
                            statusText = null,
                            enabled = true,
                            contentAlpha = 1f,
                            showArrow = true,
                            isDarkTheme = isDarkTheme,
                            trailingContent = if (hasBgPhoto) {
                                {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFFEF4444).copy(alpha = if (isDarkTheme) 0.16f else 0.10f))
                                            .clickable {
                                                currentCard = currentCard.copy(
                                                    bgImagePath = null,
                                                    imageCropScale = 1f,
                                                    imageCropOffsetX = 0f,
                                                    imageCropOffsetY = 0f
                                                )
                                            }
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "清除",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color(0xFFEF4444)
                                        )
                                    }
                                }
                            } else null,
                            onClick = {
                                MainActivity.skipNextBackgroundLock = true
                                bgPhotoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )

                        HorizontalDivider(thickness = 0.75.dp, color = cardBorder)

                        // ② 调整尺寸
                        PhotoSettingGroupedRow(
                            iconRes = R.drawable.ic_sticker_crop,
                            iconContentDescription = "调整尺寸",
                            title = "调整尺寸",
                            statusText = null,
                            enabled = canCropCountdown,
                            contentAlpha = cropCardAlpha,
                            showArrow = true,
                            isDarkTheme = isDarkTheme,
                            onClick = {
                                draftCropScale = currentCard.imageCropScale
                                draftCropOffsetX = currentCard.imageCropOffsetX
                                draftCropOffsetY = currentCard.imageCropOffsetY
                                activeCountdownSubScreen = null
                                activeSubScreen = StickerSubScreen.CROP
                            }
                        )

                        HorizontalDivider(thickness = 0.75.dp, color = cardBorder)

                        // ③ 文案颜色
                        PhotoSettingGroupedRow(
                            iconRes = R.drawable.ic_text_baseline,
                            iconContentDescription = "文案颜色",
                            title = "文案颜色",
                            statusText = null,
                            enabled = true,
                            contentAlpha = 1f,
                            showArrow = true,
                            isDarkTheme = isDarkTheme,
                            trailingContent = {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(parseAuraTextColor(activeTextColorHex))
                                        .border(0.8.dp, cardBorder, CircleShape)
                                )
                            },
                            onClick = {
                                activeSubScreen = null
                                activeCountdownSubScreen = CountdownSubScreen.TEXT_COLOR
                            }
                        )

                        HorizontalDivider(thickness = 0.75.dp, color = cardBorder)

                        // ④ 卡片背景
                        PhotoSettingGroupedRow(
                            iconRes = R.drawable.ic_paint_bucket,
                            iconContentDescription = "卡片背景",
                            title = "卡片背景",
                            statusText = activeBackgroundName,
                            enabled = true,
                            contentAlpha = 1f,
                            showArrow = true,
                            isDarkTheme = isDarkTheme,
                            onClick = {
                                activeSubScreen = null
                                activeCountdownSubScreen = CountdownSubScreen.BACKGROUND
                            }
                        )

                        HorizontalDivider(thickness = 0.75.dp, color = cardBorder)

                        // ⑤ 更多设定
                        PhotoSettingGroupedRow(
                            iconRes = R.drawable.ic_nav_settings,
                            iconContentDescription = "更多设定",
                            title = "更多设定",
                            statusText = repeatShortText,
                            enabled = true,
                            contentAlpha = 1f,
                            showArrow = true,
                            isDarkTheme = isDarkTheme,
                            onClick = {
                                activeSubScreen = null
                                activeCountdownSubScreen = CountdownSubScreen.MORE_SETTINGS
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.navigationBarsPadding().height(92.dp))
            }
        }

        // 2. 顶层悬浮标题栏 (纯居中标题，与二级/三级子页面顶栏统一)
        StickerSubScreenTopBar(
            title = if (currentCard.type == MemorialCardType.STICKER) "贴纸" else "倒数日",
            isDarkTheme = isDarkTheme,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .graphicsLayer {
                    alpha = auraAxisUnderlayAlpha(subScreenUnderlayProgress)
                }
        )

        // 2.5 底部正中悬浮保存按钮
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .graphicsLayer {
                    alpha = auraAxisUnderlayAlpha(subScreenUnderlayProgress)
                },
            contentAlignment = Alignment.Center
        ) {
            Surface(
                onClick = {
                    if (currentCard.type == MemorialCardType.STICKER && currentCard.stickerImagePaths.isEmpty() && currentCard.imagePath.isNullOrBlank()) {
                        AuraHaptics.reject(view)
                        Toast.makeText(context, "请先添加照片", Toast.LENGTH_SHORT).show()
                        return@Surface
                    }
                    val cardToSave = (if (currentCard.type == MemorialCardType.STICKER) {
                        val paths = currentCard.stickerImagePaths
                        val effectivePreview = paths.firstOrNull()
                        val updated = currentCard.copy(
                            imagePath = effectivePreview,
                            stickerImagePaths = paths,
                            isRotationEnabled = currentCard.isRotationEnabled && paths.size > 1,
                            rotationAnchorMillis = if (currentCard.rotationAnchorMillis == 0L) System.currentTimeMillis() else currentCard.rotationAnchorMillis
                        )
                        if (updated.isRotationEnabled && paths.size >= 2) {
                            if (!com.example.wxxx.widget.WidgetBindingStore.isWidgetKeepAliveGuideDismissed(context) &&
                                (!WidgetKeepAliveHelper.isIgnoringBatteryOptimizations(context) || !WidgetKeepAliveHelper.isExactAlarmGranted(context))
                            ) {
                                com.example.wxxx.widget.WidgetBindingStore.setPendingKeepAliveGuide(context, true)
                            }
                        }
                        updated
                    } else currentCard).let { saved ->
                        saved.copy(textColorHex = saved.textColorHex.ifBlank { "#FFFFFF" })
                    }
                    AuraHaptics.tap(view)
                    onSaveCard(cardToSave)
                },
                shape = RoundedCornerShape(24.dp),
                color = accentColor,
                modifier = Modifier
                    .height(48.dp)
                    .widthIn(min = 168.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "保存",
                        tint = accentContentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "保存",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentContentColor
                    )
                }
            }
        }

        // 3. 三级全屏子页面覆层（图片库 / 图片尺寸裁切 / 图片轮换，统一预测式侧滑隔离与悬浮顶栏规范）
        AuraPredictiveBackContainer(
            visible = activeSubScreen != null,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(20f),
            backEnabled = !isStickerCropGestureActive && !isCropGestureActive && draggingGalleryPath == null,
            enableEdgeFeather = true,
            onUnderlayProgressChanged = { subScreenUnderlayProgress = it },
            onDismiss = {
                draggingGalleryPath = null
                subScreenUnderlayProgress = 0f
                activeSubScreen = null
            }
        ) { requestDismiss ->
            when (activeSubScreen) {
                StickerSubScreen.GALLERY -> {
                    StickerGallerySubScreen(
                        photoPaths = photoPaths,
                        draggingGalleryPath = draggingGalleryPath,
                        onDraggingGalleryPathChange = { draggingGalleryPath = it },
                        bgColor = bgColor,
                        cardSurface = cardSurface,
                        cardBorder = cardBorder,
                        topAlphaMaskBrush = topAlphaMaskBrush,
                        fadePx = fadePx,
                        isDarkTheme = isDarkTheme,
                        onReorderPhotos = { reorderedPaths ->
                            currentCard = currentCard.copy(
                                stickerImagePaths = reorderedPaths,
                                imagePath = reorderedPaths.firstOrNull()
                            )
                        },
                        onDeletePhoto = deleteStickerPhoto,
                        onAddPhotos = launchStickerPicker,
                        onDone = {
                            draggingGalleryPath = null
                            requestDismiss()
                        }
                    )
                }

                StickerSubScreen.CROP -> {
                    val selectStickerCropPath: (String) -> Unit = { path ->
                        val nextMap = draftStickerCropMap.toMutableMap()
                        val prevPath = cropStickerPath
                        if (prevPath != null) {
                            nextMap[prevPath] = ImageCropSpec(
                                scale = draftStickerCropScale,
                                offsetX = draftStickerCropOffsetX,
                                offsetY = draftStickerCropOffsetY
                            )
                        }
                        draftStickerCropMap = nextMap
                        cropStickerPath = path
                        val nextSpec = nextMap[path] ?: ImageCropSpec()
                        draftStickerCropScale = nextSpec.scale
                        draftStickerCropOffsetX = nextSpec.offsetX
                        draftStickerCropOffsetY = nextSpec.offsetY
                    }
                    StickerAndCountdownCropSubScreen(
                        isStickerTarget = !isCountdown,
                        photoPaths = photoPaths,
                        cropStickerPath = cropStickerPath,
                        countdownBgPath = currentCard.bgImagePath,
                        is2x2 = currentCard.size == MemorialCardSize.SIZE_2X2,
                        bgColor = bgColor,
                        cardBorder = cardBorder,
                        isDarkTheme = isDarkTheme,
                        draftStickerCropScale = draftStickerCropScale,
                        draftStickerCropOffsetX = draftStickerCropOffsetX,
                        draftStickerCropOffsetY = draftStickerCropOffsetY,
                        isStickerCropGestureActive = isStickerCropGestureActive,
                        onStickerCropGestureActiveChange = { isStickerCropGestureActive = it },
                        onStickerCropChange = { s, x, y ->
                            draftStickerCropScale = s
                            draftStickerCropOffsetX = x
                            draftStickerCropOffsetY = y
                        },
                        onStickerCropReset = {
                            draftStickerCropScale = 1f
                            draftStickerCropOffsetX = 0f
                            draftStickerCropOffsetY = 0f
                        },
                        onSelectStickerCropPath = { path ->
                            selectStickerCropPath(path)
                        },
                        draftCropScale = draftCropScale,
                        draftCropOffsetX = draftCropOffsetX,
                        draftCropOffsetY = draftCropOffsetY,
                        isCropGestureActive = isCropGestureActive,
                        onCropGestureActiveChange = { isCropGestureActive = it },
                        onCountdownCropChange = { s, x, y ->
                            draftCropScale = s
                            draftCropOffsetX = x
                            draftCropOffsetY = y
                        },
                        onCountdownCropReset = {
                            draftCropScale = 1f
                            draftCropOffsetX = 0f
                            draftCropOffsetY = 0f
                        },
                        onDone = {
                            if (!isCountdown) {
                                val currentIndex = photoPaths.indexOf(cropStickerPath)
                                if (photoPaths.size > 1 && currentIndex in 0 until photoPaths.lastIndex) {
                                    selectStickerCropPath(photoPaths[currentIndex + 1])
                                } else {
                                    val updatedMap = draftStickerCropMap.toMutableMap()
                                    val activePath = cropStickerPath
                                    if (activePath != null) {
                                        updatedMap[activePath] = ImageCropSpec(
                                            scale = draftStickerCropScale,
                                            offsetX = draftStickerCropOffsetX,
                                            offsetY = draftStickerCropOffsetY
                                        )
                                    }
                                    currentCard = currentCard.copy(
                                        stickerCropMap = updatedMap,
                                        imagePath = photoPaths.firstOrNull()
                                    )
                                    requestDismiss()
                                }
                            } else {
                                currentCard = currentCard.copy(
                                    imageCropScale = draftCropScale,
                                    imageCropOffsetX = draftCropOffsetX,
                                    imageCropOffsetY = draftCropOffsetY
                                )
                                requestDismiss()
                            }
                        }
                    )
                }

                StickerSubScreen.ROTATION -> {
                    StickerRotationSubScreen(
                        canRotate = canRotate,
                        isRotationEnabled = currentCard.isRotationEnabled,
                        rotationIntervalMinutes = currentCard.rotationIntervalMinutes,
                        bgColor = bgColor,
                        cardSurface = cardSurface,
                        cardBorder = cardBorder,
                        topAlphaMaskBrush = topAlphaMaskBrush,
                        fadePx = fadePx,
                        isDarkTheme = isDarkTheme,
                        onToggleRotation = { isChecked ->
                            AuraHaptics.tap(view)
                            currentCard = currentCard.copy(
                                isRotationEnabled = isChecked,
                                rotationAnchorMillis = if (isChecked) System.currentTimeMillis() else currentCard.rotationAnchorMillis
                            )
                        },
                        onSelectInterval = { minutes ->
                            currentCard = currentCard.copy(
                                rotationIntervalMinutes = minutes,
                                rotationAnchorMillis = System.currentTimeMillis()
                            )
                        },
                        onDone = {
                            requestDismiss()
                        }
                    )
                }

                null -> Unit
            }
        }

        // 4. 倒数日三级全屏子页面覆层（文案颜色 / 卡片背景风格 / 更多设定，统一预测式侧滑隔离）
        AuraPredictiveBackContainer(
            visible = activeCountdownSubScreen != null,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(20f),
            backEnabled = true,
            enableEdgeFeather = true,
            onUnderlayProgressChanged = { subScreenUnderlayProgress = it },
            onDismiss = {
                subScreenUnderlayProgress = 0f
                activeCountdownSubScreen = null
            }
        ) { requestDismiss ->
            when (activeCountdownSubScreen) {
                CountdownSubScreen.TEXT_COLOR -> {
                    CountdownTextColorSubScreen(
                        card = currentCard,
                        bgColor = bgColor,
                        cardSurface = cardSurface,
                        cardBorder = cardBorder,
                        accentColor = accentColor,
                        accentContentColor = accentContentColor,
                        topAlphaMaskBrush = topAlphaMaskBrush,
                        fadePx = fadePx,
                        isDarkTheme = isDarkTheme,
                        onSelectColor = { hex ->
                            currentCard = currentCard.copy(textColorHex = hex)
                        },
                        onDone = {
                            requestDismiss()
                        }
                    )
                }

                CountdownSubScreen.BACKGROUND -> {
                    CountdownBackgroundSubScreen(
                        card = currentCard,
                        bgColor = bgColor,
                        cardSurface = cardSurface,
                        cardBorder = cardBorder,
                        accentColor = accentColor,
                        accentContentColor = accentContentColor,
                        topAlphaMaskBrush = topAlphaMaskBrush,
                        fadePx = fadePx,
                        isDarkTheme = isDarkTheme,
                        onSelectGradient = { index ->
                            currentCard = currentCard.copy(gradientIndex = index)
                        },
                        onDone = {
                            requestDismiss()
                        }
                    )
                }

                CountdownSubScreen.MORE_SETTINGS -> {
                    CountdownMoreSettingsSubScreen(
                        card = currentCard,
                        bgColor = bgColor,
                        cardSurface = cardSurface,
                        cardBorder = cardBorder,
                        accentColor = accentColor,
                        accentContentColor = accentContentColor,
                        topAlphaMaskBrush = topAlphaMaskBrush,
                        fadePx = fadePx,
                        isDarkTheme = isDarkTheme,
                        onSelectRepeat = { weekly, monthly, annually ->
                            currentCard = currentCard.copy(
                                repeatWeekly = weekly,
                                repeatMonthly = monthly,
                                repeatAnnually = annually
                            )
                        },
                        onDone = {
                            requestDismiss()
                        }
                    )
                }

                null -> Unit
            }
        }
    }

    // Material 3 日期选择弹窗已彻底移除，由卡片内嵌闹钟式 120Hz 三列滚轮选择器全面接管
}

private enum class StickerSubScreen {
    GALLERY,
    CROP,
    ROTATION
}

private enum class CountdownSubScreen {
    TEXT_COLOR,
    BACKGROUND,
    MORE_SETTINGS
}

private val auraCountdownTextColorPresets = listOf(
    "#FFFFFF" to "默认纯白",
    "#1C1C1E" to "曜石黑",
    "#FFE49E" to "香槟金",
    "#9CE5FF" to "冰川蓝",
    "#FFC8D8" to "柔雾粉",
    "#FFB067" to "落日橘"
)

@Composable
private fun PhotoSettingGroupedRow(
    @DrawableRes iconRes: Int,
    iconContentDescription: String,
    title: String,
    statusText: String?,
    enabled: Boolean,
    contentAlpha: Float,
    showArrow: Boolean,
    isDarkTheme: Boolean,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    onClick: () -> Unit
) {
    val primaryColor = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
    val textSecondary = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
    val arrowTint = if (isDarkTheme) Color(0xFF5A5A64) else Color(0xFFB8B8C0)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 18.dp, vertical = 15.dp)
            .alpha(contentAlpha),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(26.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = iconContentDescription,
                tint = primaryColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = primaryColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (trailingContent != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailingContent()
        } else if (!statusText.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = statusText,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = textSecondary,
                maxLines = 1
            )
        }

        if (showArrow) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = arrowTint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun StickerSubScreenTopBar(
    title: String,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
    topEndContent: @Composable (() -> Unit)? = null
) {
    val textPrimary = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.Center)
        )
        if (topEndContent != null) {
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                topEndContent()
            }
        }
    }
}

@Composable
private fun StickerSubScreenDoneButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color(0xFF10B981),
    contentColor: Color = Color.Black
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        modifier = modifier
            .height(48.dp)
            .widthIn(min = 168.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "完成",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}

@Composable
private fun CountdownSubScreenPreview(
    card: MemorialCard,
    modifier: Modifier = Modifier
) {
    val cardModifier = if (card.size == MemorialCardSize.SIZE_2X2) {
        Modifier
            .fillMaxWidth(0.56f)
            .widthIn(max = 188.dp)
    } else {
        Modifier.fillMaxWidth()
    }
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        MemorialCardView(
            card = card,
            modifier = cardModifier,
            isPreview = true
        )
    }
}

@Composable
private fun CountdownSingleSelectRow(
    title: String,
    selected: Boolean,
    accentColor: Color,
    isDarkTheme: Boolean,
    leadingBadge: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val textColor = if (isDarkTheme) {
        if (selected) Color(0xFFF4F4F6) else Color(0xFF8E8E95)
    } else {
        if (selected) Color(0xFF171717) else Color(0xFF44444A)
    }
    val radioDotScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "countdown_radio_dot_scale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingBadge != null) {
            leadingBadge()
            Spacer(modifier = Modifier.width(14.dp))
        }
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight(460),
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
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
                        .background(accentColor)
                )
            }
        }
    }
}

@Composable
private fun CountdownTextColorSubScreen(
    card: MemorialCard,
    bgColor: Color,
    cardSurface: Color,
    cardBorder: Color,
    accentColor: Color,
    accentContentColor: Color,
    topAlphaMaskBrush: Brush,
    fadePx: Float,
    isDarkTheme: Boolean,
    onSelectColor: (String) -> Unit,
    onDone: () -> Unit
) {
    val scrollState = rememberScrollState()
    val activeHex = card.textColorHex.ifBlank { "#FFFFFF" }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    val h = size.height
                    if (h > 0f) {
                        drawRect(
                            brush = topAlphaMaskBrush,
                            topLeft = Offset.Zero,
                            size = Size(size.width, fadePx.coerceAtMost(h))
                        )
                    }
                }
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.statusBarsPadding().height(68.dp))

            CountdownSubScreenPreview(card = card)

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(cardSurface)
                    .border(0.8.dp, cardBorder, RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    auraCountdownTextColorPresets.forEachIndexed { idx, (hex, name) ->
                        val isSelected = activeHex.equals(hex, ignoreCase = true)
                        CountdownSingleSelectRow(
                            title = name,
                            selected = isSelected,
                            accentColor = accentColor,
                            isDarkTheme = isDarkTheme,
                            leadingBadge = {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(parseAuraTextColor(hex))
                                        .border(0.8.dp, cardBorder, CircleShape)
                                )
                            },
                            onClick = { onSelectColor(hex) }
                        )
                        if (idx < auraCountdownTextColorPresets.lastIndex) {
                            HorizontalDivider(thickness = 0.75.dp, color = cardBorder)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.navigationBarsPadding().height(92.dp))
        }

        StickerSubScreenTopBar(
            title = "文案颜色",
            isDarkTheme = isDarkTheme,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            StickerSubScreenDoneButton(
                onClick = onDone,
                containerColor = accentColor,
                contentColor = accentContentColor
            )
        }
    }
}

@Composable
private fun CountdownBackgroundSubScreen(
    card: MemorialCard,
    bgColor: Color,
    cardSurface: Color,
    cardBorder: Color,
    accentColor: Color,
    accentContentColor: Color,
    topAlphaMaskBrush: Brush,
    fadePx: Float,
    isDarkTheme: Boolean,
    onSelectGradient: (Int) -> Unit,
    onDone: () -> Unit
) {
    val scrollState = rememberScrollState()
    val textSecondary = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
    val displayIndices = remember { listOf(1, 0, 2, 3, 4, 5) }
    val hasPhoto = !card.bgImagePath.isNullOrBlank()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    val h = size.height
                    if (h > 0f) {
                        drawRect(
                            brush = topAlphaMaskBrush,
                            topLeft = Offset.Zero,
                            size = Size(size.width, fadePx.coerceAtMost(h))
                        )
                    }
                }
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.statusBarsPadding().height(68.dp))

            CountdownSubScreenPreview(card = card)

            Spacer(modifier = Modifier.height(16.dp))

            if (hasPhoto) {
                Text(
                    text = "已添加背景照片，无图时展示所选背景",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = textSecondary,
                    modifier = Modifier.padding(start = 6.dp, bottom = 10.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(cardSurface)
                    .border(0.8.dp, cardBorder, RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    displayIndices.forEachIndexed { idx, index ->
                        val preset = auraCountdownGradients[index]
                        val isSelected = card.gradientIndex == index
                        CountdownSingleSelectRow(
                            title = preset.name,
                            selected = isSelected,
                            accentColor = accentColor,
                            isDarkTheme = isDarkTheme,
                            leadingBadge = {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(preset.brush)
                                        .border(0.8.dp, cardBorder, CircleShape)
                                )
                            },
                            onClick = { onSelectGradient(index) }
                        )
                        if (idx < displayIndices.lastIndex) {
                            HorizontalDivider(thickness = 0.75.dp, color = cardBorder)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.navigationBarsPadding().height(92.dp))
        }

        StickerSubScreenTopBar(
            title = "卡片背景",
            isDarkTheme = isDarkTheme,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            StickerSubScreenDoneButton(
                onClick = onDone,
                containerColor = accentColor,
                contentColor = accentContentColor
            )
        }
    }
}

@Composable
private fun CountdownMoreSettingsSubScreen(
    card: MemorialCard,
    bgColor: Color,
    cardSurface: Color,
    cardBorder: Color,
    accentColor: Color,
    accentContentColor: Color,
    topAlphaMaskBrush: Brush,
    fadePx: Float,
    isDarkTheme: Boolean,
    onSelectRepeat: (weekly: Boolean, monthly: Boolean, annually: Boolean) -> Unit,
    onDone: () -> Unit
) {
    val scrollState = rememberScrollState()
    val textSecondary = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)

    val repeatOptions = remember {
        listOf(
            Triple(false, false, false) to "不重复",
            Triple(true, false, false) to "每周重复",
            Triple(false, true, false) to "每月重复",
            Triple(false, false, true) to "每年重复"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    val h = size.height
                    if (h > 0f) {
                        drawRect(
                            brush = topAlphaMaskBrush,
                            topLeft = Offset.Zero,
                            size = Size(size.width, fadePx.coerceAtMost(h))
                        )
                    }
                }
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.statusBarsPadding().height(68.dp))

            Text(
                text = "重复周期",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = textSecondary,
                modifier = Modifier.padding(start = 6.dp, bottom = 10.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(cardSurface)
                    .border(0.8.dp, cardBorder, RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    repeatOptions.forEachIndexed { idx, (flags, label) ->
                        val (w, m, a) = flags
                        val isSelected = card.repeatWeekly == w && card.repeatMonthly == m && card.repeatAnnually == a
                        CountdownSingleSelectRow(
                            title = label,
                            selected = isSelected,
                            accentColor = accentColor,
                            isDarkTheme = isDarkTheme,
                            onClick = { onSelectRepeat(w, m, a) }
                        )
                        if (idx < repeatOptions.lastIndex) {
                            HorizontalDivider(thickness = 0.75.dp, color = cardBorder)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.navigationBarsPadding().height(92.dp))
        }

        StickerSubScreenTopBar(
            title = "更多设定",
            isDarkTheme = isDarkTheme,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            StickerSubScreenDoneButton(
                onClick = onDone,
                containerColor = accentColor,
                contentColor = accentContentColor
            )
        }
    }
}

@Composable
private fun StickerGallerySubScreen(
    photoPaths: List<String>,
    draggingGalleryPath: String?,
    onDraggingGalleryPathChange: (String?) -> Unit,
    bgColor: Color,
    cardSurface: Color,
    cardBorder: Color,
    topAlphaMaskBrush: Brush,
    fadePx: Float,
    isDarkTheme: Boolean,
    onReorderPhotos: (List<String>) -> Unit,
    onDeletePhoto: (String) -> Unit,
    onAddPhotos: () -> Unit,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    val textPrimary = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val textSecondary = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
    val dashStroke = remember {
        Stroke(
            width = 2.4f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
        )
    }
    val tileShape = remember { RoundedCornerShape(18.dp) }
    val liftShadowPx = remember(density) { with(density) { 10.dp.toPx() } }

    // 120Hz 零分配静态槽位索引坐标系（物理槽位坐标静止，杜绝异步重排跳动）
    var dragStartCenterX by remember { mutableFloatStateOf(0f) }
    var dragStartCenterY by remember { mutableFloatStateOf(0f) }
    var galleryDragOffsetX by remember { mutableFloatStateOf(0f) }
    var galleryDragOffsetY by remember { mutableFloatStateOf(0f) }
    var lastGallerySwapTimeMs by remember { mutableLongStateOf(0L) }
    val slotBounds = remember { HashMap<Int, Rect>(16) }
    var gridCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    val latestPhotoPaths by rememberUpdatedState(photoPaths)
    val latestDraggingPath by rememberUpdatedState(draggingGalleryPath)
    val latestOnReorderPhotos by rememberUpdatedState(onReorderPhotos)
    val latestOnDraggingPathChange by rememberUpdatedState(onDraggingGalleryPathChange)

    fun trySwapGalleryAtCurrentPosition() {
        val activePath = latestDraggingPath ?: return
        val nowMs = SystemClock.uptimeMillis()
        if (nowMs - lastGallerySwapTimeMs < 180L) return

        val currentList = latestPhotoPaths
        if (currentList.size <= 1) return
        val fromIdx = currentList.indexOf(activePath)
        if (fromIdx < 0) return

        val draggedCenterX = dragStartCenterX + galleryDragOffsetX
        val draggedCenterY = dragStartCenterY + galleryDragOffsetY

        for (targetSlot in 0 until currentList.size) {
            if (targetSlot == fromIdx) continue
            val targetBounds = slotBounds[targetSlot] ?: continue
            val halfCoreW = targetBounds.width * 0.19f
            val halfCoreH = targetBounds.height * 0.19f
            if (kotlin.math.abs(draggedCenterX - targetBounds.center.x) <= halfCoreW &&
                kotlin.math.abs(draggedCenterY - targetBounds.center.y) <= halfCoreH
            ) {
                val reordered = currentList.toMutableList()
                val moved = reordered.removeAt(fromIdx)
                reordered.add(targetSlot, moved)
                latestOnReorderPhotos(reordered)
                lastGallerySwapTimeMs = nowMs
                AuraHaptics.heavy(view)
                break
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    val h = size.height
                    if (h > 0f) {
                        drawRect(
                            brush = topAlphaMaskBrush,
                            topLeft = Offset.Zero,
                            size = Size(size.width, fadePx.coerceAtMost(h))
                        )
                    }
                }
                .verticalScroll(scrollState, enabled = draggingGalleryPath == null)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.statusBarsPadding().height(68.dp))

            if (photoPaths.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(cardSurface)
                        .border(0.8.dp, cardBorder, RoundedCornerShape(24.dp))
                        .padding(horizontal = 24.dp, vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF10B981).copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoLibrary,
                                contentDescription = null,
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "暂无贴纸",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "最多添加12张哦~",
                            fontSize = 13.sp,
                            color = textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Surface(
                            onClick = onAddPhotos,
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF10B981)
                        ) {
                            Text(
                                text = "从相册选择照片",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 11.dp)
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "最多添加12张哦~",
                    fontSize = 12.5.sp,
                    color = textSecondary,
                    modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                )

                val gridEntries: List<String?> = buildList(photoPaths.size + 1) {
                    addAll(photoPaths)
                    if (photoPaths.size < 12) add(null)
                }
                val rows = gridEntries.chunked(3)
                val canDragSort = photoPaths.size > 1

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(if (draggingGalleryPath != null) 5f else 0f)
                        .onGloballyPositioned { gridCoords = it }
                        .pointerInput(canDragSort) {
                            if (!canDragSort) return@pointerInput
                            detectDragGesturesAfterLongPress(
                                onDragStart = { startOffset ->
                                    val currentList = latestPhotoPaths
                                    var hitSlot = -1
                                    for (i in 0 until currentList.size) {
                                        if (slotBounds[i]?.contains(startOffset) == true) {
                                            hitSlot = i
                                            break
                                        }
                                    }
                                    if (hitSlot < 0) return@detectDragGesturesAfterLongPress
                                    val hitRect = slotBounds[hitSlot] ?: return@detectDragGesturesAfterLongPress
                                    AuraHaptics.heavy(view)
                                    dragStartCenterX = hitRect.center.x
                                    dragStartCenterY = hitRect.center.y
                                    galleryDragOffsetX = 0f
                                    galleryDragOffsetY = 0f
                                    latestOnDraggingPathChange(currentList[hitSlot])
                                },
                                onDrag = { change, dragAmount ->
                                    if (latestDraggingPath == null) return@detectDragGesturesAfterLongPress
                                    change.consume()
                                    galleryDragOffsetX += dragAmount.x
                                    galleryDragOffsetY += dragAmount.y
                                    trySwapGalleryAtCurrentPosition()
                                },
                                onDragEnd = {
                                    latestOnDraggingPathChange(null)
                                    galleryDragOffsetX = 0f
                                    galleryDragOffsetY = 0f
                                },
                                onDragCancel = {
                                    latestOnDraggingPathChange(null)
                                    galleryDragOffsetX = 0f
                                    galleryDragOffsetY = 0f
                                }
                            )
                        }
                ) {
                    rows.forEachIndexed { rowIdx, rowItems ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rowItems.forEachIndexed { colIdx, path ->
                                if (path == null) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(tileShape)
                                            .background(if (isDarkTheme) Color(0xFF141418) else Color(0xFFF3F4F6))
                                            .drawBehind {
                                                val r = 18.dp.toPx()
                                                drawRoundRect(
                                                    color = cardBorder,
                                                    cornerRadius = CornerRadius(r, r),
                                                    style = dashStroke
                                                )
                                            }
                                            .clickable(enabled = draggingGalleryPath == null, onClick = onAddPhotos),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = "添加照片",
                                                tint = Color(0xFF10B981),
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "添加照片",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = textSecondary
                                            )
                                        }
                                    }
                                } else {
                                    val slotIndex = rowIdx * 3 + colIdx
                                    key(path) {
                                        val isDragging = draggingGalleryPath == path
                                        val dragScale by animateFloatAsState(
                                            targetValue = if (isDragging) 1.045f else 1f,
                                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 420f),
                                            label = "galleryDragScale"
                                        )

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .zIndex(if (isDragging) 50f else 1f)
                                                .onGloballyPositioned { tileCoords ->
                                                    val gc = gridCoords
                                                    if (gc != null && gc.isAttached && tileCoords.isAttached) {
                                                        slotBounds[slotIndex] = gc.localBoundingBoxOf(tileCoords, clipBounds = false)
                                                    }
                                                }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .graphicsLayer {
                                                        if (isDragging) {
                                                            val currentSlotRect = slotBounds[slotIndex]
                                                            val currentCenterX = currentSlotRect?.center?.x ?: dragStartCenterX
                                                            val currentCenterY = currentSlotRect?.center?.y ?: dragStartCenterY
                                                            translationX = (dragStartCenterX + galleryDragOffsetX) - currentCenterX
                                                            translationY = (dragStartCenterY + galleryDragOffsetY) - currentCenterY
                                                            shadowElevation = liftShadowPx
                                                            shape = tileShape
                                                        } else {
                                                            translationX = 0f
                                                            translationY = 0f
                                                            shadowElevation = 0f
                                                        }
                                                        scaleX = dragScale
                                                        scaleY = dragScale
                                                    }
                                                    .clip(tileShape)
                                                    .background(if (isDarkTheme) Color(0xFF262626) else Color(0xFFE2E8F0))
                                                    .border(
                                                        width = 0.8.dp,
                                                        color = cardBorder,
                                                        shape = tileShape
                                                    )
                                            ) {
                                                AsyncImage(
                                                    model = ImageRequest.Builder(context)
                                                        .data(File(path))
                                                        .crossfade(true)
                                                        .build(),
                                                    contentDescription = "图片库缩略图",
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )

                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(6.dp)
                                                        .size(20.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFFEF4444))
                                                        .border(1.dp, Color.White, CircleShape)
                                                        .clickable(enabled = draggingGalleryPath == null) { onDeletePhoto(path) },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = "删除",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            repeat(3 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.navigationBarsPadding().height(92.dp))
        }

        StickerSubScreenTopBar(
            title = "图片库",
            isDarkTheme = isDarkTheme,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            StickerSubScreenDoneButton(onClick = onDone)
        }
    }
}

@Composable
private fun StickerAndCountdownCropSubScreen(
    isStickerTarget: Boolean,
    photoPaths: List<String>,
    cropStickerPath: String?,
    countdownBgPath: String?,
    is2x2: Boolean,
    bgColor: Color,
    cardBorder: Color,
    isDarkTheme: Boolean,
    draftStickerCropScale: Float,
    draftStickerCropOffsetX: Float,
    draftStickerCropOffsetY: Float,
    isStickerCropGestureActive: Boolean,
    onStickerCropGestureActiveChange: (Boolean) -> Unit,
    onStickerCropChange: (Float, Float, Float) -> Unit,
    onStickerCropReset: () -> Unit,
    onSelectStickerCropPath: (String) -> Unit,
    draftCropScale: Float,
    draftCropOffsetX: Float,
    draftCropOffsetY: Float,
    isCropGestureActive: Boolean,
    onCropGestureActiveChange: (Boolean) -> Unit,
    onCountdownCropChange: (Float, Float, Float) -> Unit,
    onCountdownCropReset: () -> Unit,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val cropAccentColor = if (isStickerTarget) {
        Color(0xFF10B981)
    } else {
        if (isDarkTheme) Color(0xFF38BDF8) else Color(0xFF0284C7)
    }
    val cropContentColor = if (isStickerTarget || isDarkTheme) Color.Black else Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(
                    top = 64.dp,
                    bottom = if (isStickerTarget && photoPaths.size > 1) 144.dp else 88.dp,
                    start = 20.dp,
                    end = 20.dp
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isStickerTarget) {
                AuraCropCanvas(
                    bgImagePath = cropStickerPath,
                    is2x2 = is2x2,
                    isDarkTheme = isDarkTheme,
                    accentColor = cropAccentColor,
                    scale = draftStickerCropScale,
                    offsetX = draftStickerCropOffsetX,
                    offsetY = draftStickerCropOffsetY,
                    isGestureActive = isStickerCropGestureActive,
                    onGestureActiveChange = onStickerCropGestureActiveChange,
                    onCropChange = onStickerCropChange,
                    onReset = onStickerCropReset
                )
            } else {
                AuraCropCanvas(
                    bgImagePath = countdownBgPath,
                    is2x2 = is2x2,
                    isDarkTheme = isDarkTheme,
                    accentColor = cropAccentColor,
                    scale = draftCropScale,
                    offsetX = draftCropOffsetX,
                    offsetY = draftCropOffsetY,
                    isGestureActive = isCropGestureActive,
                    onGestureActiveChange = onCropGestureActiveChange,
                    onCropChange = onCountdownCropChange,
                    onReset = onCountdownCropReset
                )
            }
        }

        StickerSubScreenTopBar(
            title = "图片尺寸裁切",
            isDarkTheme = isDarkTheme,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            if (isStickerTarget && photoPaths.size > 1) {
                val stripScrollState = rememberScrollState()
                // 底部多图横向选择条（与居中裁切画布分区隔离，避免与边缘侧滑冲突）
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .horizontalScroll(stripScrollState)
                        .padding(bottom = 14.dp)
                ) {
                    photoPaths.forEachIndexed { index, path ->
                        val isCurrent = path == cropStickerPath
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isCurrent) 2.dp else 0.8.dp,
                                    color = if (isCurrent) cropAccentColor else cardBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    if (path != cropStickerPath) {
                                        onSelectStickerCropPath(path)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(File(path))
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "照片 ${index + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            StickerSubScreenDoneButton(
                onClick = onDone,
                containerColor = cropAccentColor,
                contentColor = cropContentColor
            )
        }
    }
}

@Composable
private fun StickerRotationSubScreen(
    canRotate: Boolean,
    isRotationEnabled: Boolean,
    rotationIntervalMinutes: Int,
    bgColor: Color,
    cardSurface: Color,
    cardBorder: Color,
    topAlphaMaskBrush: Brush,
    fadePx: Float,
    isDarkTheme: Boolean,
    onToggleRotation: (Boolean) -> Unit,
    onSelectInterval: (Int) -> Unit,
    onDone: () -> Unit
) {
    val scrollState = rememberScrollState()
    val primaryColor = if (isDarkTheme) Color(0xFFF4F4F6) else Color(0xFF171717)
    val textPrimary = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
    val textSecondary = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
    val isEnabled = canRotate && isRotationEnabled
    var isHoursUnit by remember(rotationIntervalMinutes) {
        mutableStateOf(rotationIntervalMinutes >= 60)
    }
    val minuteOptions = remember {
        listOf(1 to "1分钟", 5 to "5分钟", 15 to "15分钟", 30 to "30分钟")
    }
    val hourOptions = remember {
        listOf(60 to "1小时", 180 to "3小时", 360 to "6小时", 720 to "12小时", 1440 to "24小时")
    }
    val currentOptions = if (!isHoursUnit) minuteOptions else hourOptions
    val intervalSummary = if (rotationIntervalMinutes >= 60) {
        "${rotationIntervalMinutes / 60} 小时"
    } else {
        "$rotationIntervalMinutes 分钟"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    val h = size.height
                    if (h > 0f) {
                        drawRect(
                            brush = topAlphaMaskBrush,
                            topLeft = Offset.Zero,
                            size = Size(size.width, fadePx.coerceAtMost(h))
                        )
                    }
                }
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.statusBarsPadding().height(68.dp))

            val frequencyCardAlpha by animateFloatAsState(
                targetValue = if (isEnabled) 1f else 0.45f,
                animationSpec = tween(200),
                label = "rotationFrequencyCardAlpha"
            )

            // 合并为单张圆角分组卡片：上方「定时轮换」总开关 + 通栏分割线 + 下方「轮换频率」设置区
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(cardSurface)
                    .border(0.8.dp, cardBorder, RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // 上半部分：「定时轮换」总开关行
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(26.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_clock_check),
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "定时轮换",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "按图片库顺序展示",
                                fontSize = 12.sp,
                                color = textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        AuraToggleSwitch(
                            checked = isEnabled,
                            enabled = canRotate,
                            onCheckedChange = onToggleRotation
                        )
                    }

                    HorizontalDivider(
                        thickness = 0.75.dp,
                        color = cardBorder
                    )

                    // 下半部分：「轮换频率」设置区
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(frequencyCardAlpha)
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                    ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "轮换频率",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF10B981).copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "每 $intervalSummary",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF10B981)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 分钟 / 小时 分段切换胶囊
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(if (isDarkTheme) Color(0xFF16161A) else Color(0xFFF2F2F5))
                            .border(if (isDarkTheme) 0.8.dp else 0.dp, cardBorder, CircleShape)
                            .padding(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (!isHoursUnit) Color(0xFF10B981) else Color.Transparent)
                                .clickable(enabled = isEnabled) {
                                    if (isHoursUnit) {
                                        isHoursUnit = false
                                        val newMinutes = if (rotationIntervalMinutes >= 60) 5 else rotationIntervalMinutes
                                        onSelectInterval(newMinutes)
                                    }
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "分钟",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (!isHoursUnit) Color.Black else textSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (isHoursUnit) Color(0xFF10B981) else Color.Transparent)
                                .clickable(enabled = isEnabled) {
                                    if (!isHoursUnit) {
                                        isHoursUnit = true
                                        val newMinutes = if (rotationIntervalMinutes < 60) 60 else rotationIntervalMinutes
                                        onSelectInterval(newMinutes)
                                    }
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "小时",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isHoursUnit) Color.Black else textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2 列圆角时间选项网格
                    val rows = currentOptions.chunked(2)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rows.forEach { rowItems ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                rowItems.forEach { (minutes, label) ->
                                    val isSelected = rotationIntervalMinutes == minutes
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                if (isSelected) Color(0xFF10B981).copy(alpha = 0.14f)
                                                else if (isDarkTheme) Color(0xFF16161A)
                                                else Color(0xFFF2F2F5)
                                            )
                                            .border(
                                                width = if (isSelected) 1.5.dp else 0.8.dp,
                                                color = if (isSelected) Color(0xFF10B981) else cardBorder,
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .clickable(enabled = isEnabled) {
                                                onSelectInterval(minutes)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 13.5.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color(0xFF10B981) else textPrimary
                                        )
                                    }
                                }
                                if (rowItems.size < 2) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.navigationBarsPadding().height(92.dp))
        }

        StickerSubScreenTopBar(
            title = "图片轮换",
            isDarkTheme = isDarkTheme,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            StickerSubScreenDoneButton(onClick = onDone)
        }
    }
}

private const val START_YEAR = 2000
private const val YEAR_COUNT = 100 // 2000 ~ 2099

/**
 * 🎯 结合 firstVisibleItemIndex 与 firstVisibleItemScrollOffset >= itemHeightPx / 2
 * 精准计算当前跨过中线的刻度索引
 */
private fun calculateCenteredIndex(listState: LazyListState, itemHeightPx: Int, maxCount: Int): Int {
    if (maxCount <= 0) return 0
    val offset = listState.firstVisibleItemScrollOffset
    val idx = listState.firstVisibleItemIndex
    val raw = if (offset >= itemHeightPx / 2) idx + 1 else idx
    return raw.coerceIn(0, maxCount - 1)
}

/**
 * ⏰ [Aura 120Hz 闹钟式三列日期滚轮选择器 (年 / 月 / 日)]
 * - 纯物理吸附：rememberSnapFlingBehavior 驱动，触感细腻
 * - 机械刻度震动：统一复用 AuraHaptics.tick 引擎，按视觉中线逐格精准触发
 * - 景深层次：居中贯通胶囊高亮 + 上下行渐隐 3D 透视
 * - 智能对齐：平闰年与大小月天数自动计算与钳制防崩
 * - 手势隔离：完全吸收未消费垂直滑动，杜绝冒泡至外层页面
 */
@Composable
fun AuraDateWheelPicker(
    selectedDateMillis: Long,
    onDateSelected: (Long) -> Unit,
    accentColor: Color,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val ticker: () -> Unit = remember(view) { { AuraHaptics.tick(view) } }
    val density = LocalDensity.current
    val itemHeightPx = remember(density) { with(density) { 44.dp.roundToPx() } }

    // 初始年月日解析
    val initialCal = remember {
        Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
    }
    var selectedYear by remember {
        mutableIntStateOf(initialCal.get(Calendar.YEAR).coerceIn(START_YEAR, START_YEAR + YEAR_COUNT - 1))
    }
    var selectedMonth by remember {
        mutableIntStateOf(initialCal.get(Calendar.MONTH) + 1) // 1..12
    }
    var selectedDay by remember {
        mutableIntStateOf(initialCal.get(Calendar.DAY_OF_MONTH))
    }

    // 动态计算当前年月的实际最大天数 (平闰年与大小月安全对齐)
    val maxDays = remember(selectedYear, selectedMonth) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    val yearListState = rememberLazyListState(
        initialFirstVisibleItemIndex = (selectedYear - START_YEAR).coerceIn(0, YEAR_COUNT - 1)
    )
    val monthListState = rememberLazyListState(
        initialFirstVisibleItemIndex = (selectedMonth - 1).coerceIn(0, 11)
    )
    val dayListState = rememberLazyListState(
        initialFirstVisibleItemIndex = (selectedDay - 1).coerceIn(0, maxDays - 1)
    )

    val yearCenterIndex by remember {
        derivedStateOf { calculateCenteredIndex(yearListState, itemHeightPx, YEAR_COUNT) }
    }
    val monthCenterIndex by remember {
        derivedStateOf { calculateCenteredIndex(monthListState, itemHeightPx, 12) }
    }
    val dayCenterIndex by remember {
        derivedStateOf { calculateCenteredIndex(dayListState, itemHeightPx, maxDays) }
    }

    // 滚轮当前居中刻度与内部状态实时同步
    LaunchedEffect(yearCenterIndex) {
        selectedYear = START_YEAR + yearCenterIndex
    }
    LaunchedEffect(monthCenterIndex) {
        selectedMonth = monthCenterIndex + 1
    }
    LaunchedEffect(dayCenterIndex) {
        selectedDay = dayCenterIndex + 1
    }

    // 大小月/闰平年切换时自动钳制天数并滚动至安全位置
    LaunchedEffect(maxDays) {
        if (selectedDay > maxDays) {
            selectedDay = maxDays
            dayListState.scrollToItem(maxDays - 1)
        }
    }

    // 内部选中状态变动 -> 回调通知外部构造新的毫秒值 (时分秒保持 0 点规范化)
    LaunchedEffect(selectedYear, selectedMonth, selectedDay) {
        val safeDay = selectedDay.coerceAtMost(maxDays)
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth - 1)
            set(Calendar.DAY_OF_MONTH, safeDay)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis != selectedDateMillis) {
            onDateSelected(cal.timeInMillis)
        }
    }

    // 嵌套纵向滑动隔离拦截器：消费所有未消费的垂直滑动量，杜绝向外层页面冒泡
    val scrollIsolator = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                return Offset(0f, available.y)
            }

            override suspend fun onPostFling(
                consumed: Velocity,
                available: Velocity
            ): Velocity {
                return Velocity(0f, available.y)
            }
        }
    }

    val slotBg = if (isDarkTheme) Color(0xFF181818).copy(alpha = 0.85f) else Color(0xFFF1F5F9).copy(alpha = 0.70f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(132.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(slotBg)
            .nestedScroll(scrollIsolator),
        contentAlignment = Alignment.Center
    ) {
        // 居中高亮贯通指示条 (微光圆角浅蓝胶囊)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .padding(horizontal = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accentColor.copy(alpha = if (isDarkTheme) 0.20f else 0.12f))
        )

        // 三列并排滚轮 (年 / 月 / 日)
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 第一列：年 (2000 ~ 2099)
            DateWheelColumn(
                itemCount = YEAR_COUNT,
                selectedIndex = yearCenterIndex,
                listState = yearListState,
                formatItem = { "${START_YEAR + it}年" },
                onItemClick = { index ->
                    scope.launch { yearListState.animateScrollToItem(index) }
                },
                onTick = ticker,
                isDarkTheme = isDarkTheme,
                modifier = Modifier.weight(1.3f)
            )

            // 第二列：月 (01 ~ 12)
            DateWheelColumn(
                itemCount = 12,
                selectedIndex = monthCenterIndex,
                listState = monthListState,
                formatItem = { String.format(Locale.getDefault(), "%02d月", it + 1) },
                onItemClick = { index ->
                    scope.launch { monthListState.animateScrollToItem(index) }
                },
                onTick = ticker,
                isDarkTheme = isDarkTheme,
                modifier = Modifier.weight(1.0f)
            )

            // 第三列：日 (01 ~ 当月最大天数)
            DateWheelColumn(
                itemCount = maxDays,
                selectedIndex = dayCenterIndex,
                listState = dayListState,
                formatItem = { String.format(Locale.getDefault(), "%02d日", it + 1) },
                onItemClick = { index ->
                    scope.launch { dayListState.animateScrollToItem(index) }
                },
                onTick = ticker,
                isDarkTheme = isDarkTheme,
                modifier = Modifier.weight(1.0f)
            )
        }

        // 顶部与底部柔和景深微光遮罩 (上下各 1 行渐隐)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            slotBg,
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            slotBg
                        )
                    )
                )
        )
    }
}

/**
 * 🌟 [三列日期滚轮刻度列：DateWheelColumn]
 * 独立滚轮列容器，具备双模式滚轮文本与自适应居中高亮逻辑（深色 0xFF38BDF8 / 浅色 0xFF0284C7 自适应选中态高亮）。
 */
@Composable
private fun DateWheelColumn(
    itemCount: Int,
    selectedIndex: Int,
    listState: LazyListState,
    formatItem: (Int) -> String,
    onItemClick: (Int) -> Unit,
    onTick: () -> Unit,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val itemHeightPx = remember(density) { with(density) { 44.dp.roundToPx() } }

    // 逐格精准跨越中线刻度监听 (拖拽 + 惯性滑行全覆盖，.drop(1) 防初始误震)
    LaunchedEffect(listState, itemCount) {
        snapshotFlow {
            calculateCenteredIndex(listState, itemHeightPx, itemCount)
        }
        .distinctUntilChanged()
        .drop(1)
        .collect {
            onTick()
        }
    }

    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxHeight(),
        contentPadding = PaddingValues(vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        flingBehavior = flingBehavior
    ) {
        items(
            count = itemCount,
            key = { it },
            contentType = { "date_wheel_item" }
        ) { index ->
            val isSelected = index == selectedIndex
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onItemClick(index)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatItem(index),
                    fontSize = if (isSelected) 17.5.sp else 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) {
                        if (isDarkTheme) Color(0xFF38BDF8) else Color(0xFF0284C7)
                    } else {
                        if (isDarkTheme) Color(0xFF94A3B8).copy(alpha = 0.50f) else Color(0xFF64748B).copy(alpha = 0.50f)
                    }
                )
            }
        }
    }
}

/**
 * ✂️ [Aura 图片尺寸剪裁画布]
 * - 严格保留全部现有视觉设计：外围安全区缓冲、暗角遮罩、高反差 L 型直角取景标、九宫格参考线、操作指引文案
 * - 倒数日与贴纸模块 100% 共用底层手势引擎与零拉伸比例算法
 * - Cover 基准铺满计算：消除深色空隙与 0 移动余量
 * - rememberUpdatedState 避免闭包锁死
 * - 单一 pointerInput(Unit) + awaitEachGesture 统一处理单指拖动、双指缩放与双击居中复位，100% 消费手势阻断页面滚动
 * - graphicsLayer 硬件加速 120Hz 跟手变换
 */
@Composable
private fun AuraCropCanvas(
    bgImagePath: String?,
    is2x2: Boolean,
    isDarkTheme: Boolean,
    accentColor: Color,
    scale: Float,
    offsetX: Float,
    offsetY: Float,
    isGestureActive: Boolean,
    onGestureActiveChange: (Boolean) -> Unit,
    onCropChange: (Float, Float, Float) -> Unit,
    onReset: () -> Unit
) {
    val density = LocalDensity.current

    // 读取并解析图片真实尺寸 (支持 EXIF 旋转感知)
    val (imgWidth, imgHeight) = remember(bgImagePath) {
        if (!bgImagePath.isNullOrBlank()) {
            try {
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(bgImagePath, options)
                val rawW = options.outWidth.toFloat()
                val rawH = options.outHeight.toFloat()
                val exif = ExifInterface(bgImagePath)
                val orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
                val isRotated = orientation == ExifInterface.ORIENTATION_ROTATE_90 ||
                        orientation == ExifInterface.ORIENTATION_ROTATE_270
                val finalW = if (isRotated) rawH else rawW
                val finalH = if (isRotated) rawW else rawH
                (finalW.takeIf { it > 0 } ?: 1000f) to (finalH.takeIf { it > 0 } ?: 1000f)
            } catch (e: Exception) {
                1000f to 1000f
            }
        } else {
            1000f to 1000f
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(if (isDarkTheme) Color(0xFF141414) else Color(0xFF1E293B))
        ) {
            val canvasW = constraints.maxWidth.toFloat()
            val canvasH = constraints.maxHeight.toFloat()

            // 比例跟随：2×2 锁定 1:1 比例，4×2 锁定 2:1 比例 (与桌面小组件及主页卡片 2:1 比例严格对齐)
            val vpTargetRatio = if (is2x2) 1.0f else 2.0f

            // 安全区留白 (16.dp 缓冲与隔离屏幕手势)
            val safePaddingPx = with(density) { 16.dp.toPx() }
            val availW = (canvasW - safePaddingPx * 2).coerceAtLeast(10f)
            val availH = (canvasH - safePaddingPx * 2).coerceAtLeast(10f)

            val (cropWidth, cropHeight) = if (availW / availH > vpTargetRatio) {
                (availH * vpTargetRatio) to availH
            } else {
                availW to (availW / vpTargetRatio)
            }

            val vpLeft = (canvasW - cropWidth) / 2f
            val vpTop = (canvasH - cropHeight) / 2f
            val vpRight = vpLeft + cropWidth
            val vpBottom = vpTop + cropHeight

            // 🌟 1. 精确 Cover 基准铺满尺寸计算：
            // 根据中心取景框当前实际像素宽高与图片长宽比，消除任何黑边留白与 0 移动余量
            val imageAspect = (imgWidth / imgHeight).takeIf { it > 0 } ?: 1f
            val cropAspect = cropWidth / cropHeight
            val (baseWidth, baseHeight) = if (imageAspect > cropAspect) {
                // 偏宽图：高度撑满取景框，宽度等比溢出
                (cropHeight * imageAspect) to cropHeight
            } else {
                // 偏高图/竖图：宽度撑满取景框，高度等比溢出
                cropWidth to (cropWidth / imageAspect)
            }

            // 🌟 2. 使用 rememberUpdatedState 实时解绑闭包陈旧值，防止 0f 锁死
            val currentCropWidth by rememberUpdatedState(cropWidth)
            val currentCropHeight by rememberUpdatedState(cropHeight)
            val currentBaseWidth by rememberUpdatedState(baseWidth)
            val currentBaseHeight by rememberUpdatedState(baseHeight)
            val currentScale by rememberUpdatedState(scale)
            val currentOffsetX by rememberUpdatedState(offsetX)
            val currentOffsetY by rememberUpdatedState(offsetY)
            val currentOnCropChange by rememberUpdatedState(onCropChange)
            val currentOnReset by rememberUpdatedState(onReset)
            val currentOnGestureActiveChange by rememberUpdatedState(onGestureActiveChange)

            val gridAlpha by animateFloatAsState(
                targetValue = if (isGestureActive) 0.65f else 0.0f,
                animationSpec = tween(180),
                label = "cropGridAlpha"
            )

            // 双击记录
            var lastTapTime by remember { mutableLongStateOf(0L) }
            var lastTapPos by remember { mutableStateOf(Offset.Zero) }
            val doubleTapTimeout = 280L
            val doubleTapMinDistance = with(density) { 24.dp.toPx() }

            // 🌟 3. 单一 pointerInput(Unit) + awaitEachGesture 统一手势循环
            val gestureModifier = Modifier.pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    currentOnGestureActiveChange(true)
                    val downTime = System.currentTimeMillis()
                    val downPos = down.position
                    var isDragOrPinch = false

                    do {
                        val event = awaitPointerEvent()
                        val zoomChange = event.calculateZoom()
                        val panChange = event.calculatePan()

                        if (event.changes.size > 1 || panChange.getDistance() > 1.5f || zoomChange != 1f) {
                            isDragOrPinch = true
                        }

                        if (isDragOrPinch) {
                            val cScale = currentScale
                            val cOffX = currentOffsetX
                            val cOffY = currentOffsetY
                            val bW = currentBaseWidth
                            val bH = currentBaseHeight
                            val cW = currentCropWidth
                            val cH = currentCropHeight

                            val oldMaxPanX = ((bW * cScale - cW) / 2f).coerceAtLeast(0f)
                            val oldMaxPanY = ((bH * cScale - cH) / 2f).coerceAtLeast(0f)

                            val newScale = (cScale * zoomChange).coerceIn(1.0f, 3.0f)
                            val newMaxPanX = ((bW * newScale - cW) / 2f).coerceAtLeast(0f)
                            val newMaxPanY = ((bH * newScale - cH) / 2f).coerceAtLeast(0f)

                            val curPixelX = cOffX * oldMaxPanX
                            val curPixelY = cOffY * oldMaxPanY

                            val nextPixelX = (curPixelX + panChange.x).coerceIn(-newMaxPanX, newMaxPanX)
                            val nextPixelY = (curPixelY + panChange.y).coerceIn(-newMaxPanY, newMaxPanY)

                            val nextNormX = if (newMaxPanX > 0.001f) (nextPixelX / newMaxPanX).coerceIn(-1f, 1f) else 0f
                            val nextNormY = if (newMaxPanY > 0.001f) (nextPixelY / newMaxPanY).coerceIn(-1f, 1f) else 0f

                            currentOnCropChange(newScale, nextNormX, nextNormY)
                        }

                        event.changes.forEach { if (it.positionChanged()) it.consume() }
                    } while (event.changes.any { it.pressed })

                    currentOnGestureActiveChange(false)

                    val upTime = System.currentTimeMillis()
                    if (!isDragOrPinch && (upTime - downTime) < 280L) {
                        val timeSinceLast = upTime - lastTapTime
                        val distSinceLast = (downPos - lastTapPos).getDistance()
                        if (timeSinceLast < doubleTapTimeout && distSinceLast < doubleTapMinDistance) {
                            currentOnReset()
                            lastTapTime = 0L
                        } else {
                            lastTapTime = upTime
                            lastTapPos = downPos
                        }
                    } else if (isDragOrPinch) {
                        lastTapTime = 0L
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(gestureModifier)
            ) {
                // 🌟 4. 底层图片层：精准设置布局尺寸为 baseWidth × baseHeight，居中对齐，graphicsLayer 硬件变换
                if (!bgImagePath.isNullOrBlank()) {
                    val maxPanPxX = ((baseWidth * scale - cropWidth) / 2f).coerceAtLeast(0f)
                    val maxPanPxY = ((baseHeight * scale - cropHeight) / 2f).coerceAtLeast(0f)
                    val translationX = offsetX.coerceIn(-1f, 1f) * maxPanPxX
                    val translationY = offsetY.coerceIn(-1f, 1f) * maxPanPxY

                    val baseWidthDp = with(density) { baseWidth.toDp() }
                    val baseHeightDp = with(density) { baseHeight.toDp() }

                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(File(bgImagePath))
                            .crossfade(true)
                            .build(),
                        contentDescription = "裁剪底图",
                        modifier = Modifier
                            .requiredSize(baseWidthDp, baseHeightDp)
                            .align(Alignment.Center)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                this.translationX = translationX
                                this.translationY = translationY
                            },
                        contentScale = ContentScale.Fit
                    )
                }

                // 2. 顶层：取景框透亮 + 外部 0.48f 暗角遮罩 + 四角 L 型取景标 + 动态九宫格构图线 (100% 保持现有视觉设计)
                val maskCornerPx = with(density) { 12.dp.toPx() }
                val reusableMaskPath = remember { Path() }
                val cachedMaskPath = remember(canvasW, canvasH, vpLeft, vpTop, vpRight, vpBottom, maskCornerPx) {
                    reusableMaskPath.apply {
                        rewind()
                        fillType = PathFillType.EvenOdd
                        addRect(Rect(0f, 0f, canvasW, canvasH))
                        addRoundRect(
                            RoundRect(
                                left = vpLeft,
                                top = vpTop,
                                right = vpRight,
                                bottom = vpBottom,
                                cornerRadius = CornerRadius(maskCornerPx, maskCornerPx)
                            )
                        )
                    }
                }
                val cropBorderStroke = remember(density) {
                    Stroke(width = with(density) { 1.5.dp.toPx() })
                }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // 半透明暗角遮罩 (EvenOdd 挖空取景框，复用缓存 Path 避免手势帧 GC)
                    drawPath(cachedMaskPath, color = Color.Black.copy(alpha = 0.48f))

                    // 取景框外沿高反差描边 (1.5.dp)
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.90f),
                        topLeft = Offset(vpLeft, vpTop),
                        size = Size(cropWidth, cropHeight),
                        cornerRadius = CornerRadius(maskCornerPx, maskCornerPx),
                        style = cropBorderStroke
                    )

                    // 四角精致 L 型直角取景标 (14.dp 边长，2.5.dp 粗，晴空蓝高亮)
                    val bracketLen = 14.dp.toPx()
                    val bracketStroke = 2.5.dp.toPx()
                    val bracketColor = accentColor

                    // 左上角 L
                    drawLine(bracketColor, Offset(vpLeft, vpTop + bracketLen), Offset(vpLeft, vpTop), bracketStroke)
                    drawLine(bracketColor, Offset(vpLeft, vpTop), Offset(vpLeft + bracketLen, vpTop), bracketStroke)

                    // 右上角 L
                    drawLine(bracketColor, Offset(vpRight - bracketLen, vpTop), Offset(vpRight, vpTop), bracketStroke)
                    drawLine(bracketColor, Offset(vpRight, vpTop), Offset(vpRight, vpTop + bracketLen), bracketStroke)

                    // 左下角 L
                    drawLine(bracketColor, Offset(vpLeft, vpBottom - bracketLen), Offset(vpLeft, vpBottom), bracketStroke)
                    drawLine(bracketColor, Offset(vpLeft, vpBottom), Offset(vpLeft + bracketLen, vpBottom), bracketStroke)

                    // 右下角 L
                    drawLine(bracketColor, Offset(vpRight - bracketLen, vpBottom), Offset(vpRight, vpBottom), bracketStroke)
                    drawLine(bracketColor, Offset(vpRight, vpBottom), Offset(vpRight, vpBottom - bracketLen), bracketStroke)

                    // 九宫格构图辅助线 (触摸手势激活时柔和淡入)
                    if (gridAlpha > 0.01f) {
                        val gridColor = Color.White.copy(alpha = gridAlpha)
                        val gridStroke = 0.8.dp.toPx()

                        // 竖线 (1/3 和 2/3)
                        drawLine(gridColor, Offset(vpLeft + cropWidth / 3f, vpTop), Offset(vpLeft + cropWidth / 3f, vpBottom), gridStroke)
                        drawLine(gridColor, Offset(vpLeft + 2f * cropWidth / 3f, vpTop), Offset(vpLeft + 2f * cropWidth / 3f, vpBottom), gridStroke)

                        // 横线 (1/3 和 2/3)
                        drawLine(gridColor, Offset(vpLeft, vpTop + cropHeight / 3f), Offset(vpRight, vpTop + cropHeight / 3f), gridStroke)
                        drawLine(gridColor, Offset(vpLeft, vpTop + 2f * cropHeight / 3f), Offset(vpRight, vpTop + 2f * cropHeight / 3f), gridStroke)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 操作指引文字
        Text(
            text = "单指拖动调位 · 双指捏合缩放 · 双击复位",
            fontSize = 11.5.sp,
            color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(4.dp))
    }
}
