package com.example.wxxx

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.BitmapFactory
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesomeMotion
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.FilterFrames
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.wxxx.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val isDarkTheme = LocalIsDarkTheme.current
    val repository = remember { MemorialRepository.getInstance(context) }

    BackHandler { onBack() }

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
                    imagePath = initialCard.imagePath ?: initialPaths.firstOrNull()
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
                Toast.makeText(context, "最多支持添加 12 张照片", Toast.LENGTH_SHORT).show()
                return@rememberLauncherForActivityResult
            }
            val urisToProcess = uris.take(availableSlots)
            if (uris.size > availableSlots) {
                Toast.makeText(context, "最多支持添加 12 张照片", Toast.LENGTH_SHORT).show()
            }
            isSavingImage = true
            scope.launch {
                val savedPaths = repository.saveStickerImages(urisToProcess)
                if (savedPaths.isNotEmpty()) {
                    val updatedPaths = (currentPaths + savedPaths).distinct().take(12)
                    val wasEmpty = currentPaths.isEmpty()
                    val newPreview = if (wasEmpty) updatedPaths.firstOrNull() else currentCard.imagePath ?: updatedPaths.firstOrNull()
                    currentCard = currentCard.copy(
                        stickerImagePaths = updatedPaths,
                        imagePath = newPreview,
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

    val cardSurface = if (isDarkTheme) Color(0xFF1E293B) else Color.White
    val cardBorder = if (isDarkTheme) Color(0xFF334155).copy(alpha = 0.6f) else Color(0xFFE2E8F0)
    val cardBorderWidth = 1.dp

    val isCountdown = currentCard.type == MemorialCardType.COUNTDOWN

    // 贴纸背景图片尺寸剪裁状态 (逐图独立取景记忆 + 多图轮换深度协同)
    val canCropSticker = photoPaths.isNotEmpty()
    var isStickerCropExpanded by remember { mutableStateOf(false) }
    var sessionHasSavedAnyCrop by remember { mutableStateOf(false) }

    LaunchedEffect(canCropSticker) {
        if (!canCropSticker) {
            isStickerCropExpanded = false
            sessionHasSavedAnyCrop = false
        }
    }

    LaunchedEffect(isStickerCropExpanded) {
        if (isStickerCropExpanded) {
            sessionHasSavedAnyCrop = false
        }
    }

    val selectedPreviewPath = currentCard.imagePath?.takeIf { it in photoPaths } ?: photoPaths.firstOrNull()
    val currentStickerCropSpec = remember(selectedPreviewPath, currentCard.stickerCropMap) {
        selectedPreviewPath?.let { currentCard.stickerCropMap[it] } ?: ImageCropSpec()
    }

    var draftStickerCropScale by remember(selectedPreviewPath, isStickerCropExpanded) {
        mutableFloatStateOf(currentStickerCropSpec.scale)
    }
    var draftStickerCropOffsetX by remember(selectedPreviewPath, isStickerCropExpanded) {
        mutableFloatStateOf(currentStickerCropSpec.offsetX)
    }
    var draftStickerCropOffsetY by remember(selectedPreviewPath, isStickerCropExpanded) {
        mutableFloatStateOf(currentStickerCropSpec.offsetY)
    }
    var isStickerCropGestureActive by remember { mutableStateOf(false) }

    val hasStickerCropChanged = remember(
        draftStickerCropScale, draftStickerCropOffsetX, draftStickerCropOffsetY,
        currentStickerCropSpec
    ) {
        kotlin.math.abs(draftStickerCropScale - currentStickerCropSpec.scale) > 0.005f ||
        kotlin.math.abs(draftStickerCropOffsetX - currentStickerCropSpec.offsetX) > 0.005f ||
        kotlin.math.abs(draftStickerCropOffsetY - currentStickerCropSpec.offsetY) > 0.005f
    }
    val isStickerCheckmarkEnabled = !isStickerCropGestureActive && (hasStickerCropChanged || sessionHasSavedAnyCrop)
    val stickerCropCardAlpha by animateFloatAsState(
        targetValue = if (canCropSticker) 1f else 0.45f,
        animationSpec = tween(220),
        label = "stickerCropCardAlpha"
    )

    // 倒数日功能卡片抽屉折叠状态（默认收起）
    var isDateDrawerExpanded by remember { mutableStateOf(false) }
    var isTextColorDrawerExpanded by remember { mutableStateOf(false) }
    var isBackgroundDrawerExpanded by remember { mutableStateOf(false) }
    var isMoreSettingsDrawerExpanded by remember { mutableStateOf(false) }

    // 倒数日背景图片尺寸剪裁状态 (安全区取景 + 双指缩放 + 静止点亮确认)
    val canCropCountdown = !currentCard.bgImagePath.isNullOrBlank()
    var isCropExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(canCropCountdown) {
        if (!canCropCountdown) {
            isCropExpanded = false
        }
    }

    var draftCropScale by remember(currentCard.imageCropScale, isCropExpanded) {
        mutableFloatStateOf(currentCard.imageCropScale)
    }
    var draftCropOffsetX by remember(currentCard.imageCropOffsetX, isCropExpanded) {
        mutableFloatStateOf(currentCard.imageCropOffsetX)
    }
    var draftCropOffsetY by remember(currentCard.imageCropOffsetY, isCropExpanded) {
        mutableFloatStateOf(currentCard.imageCropOffsetY)
    }
    var isCropGestureActive by remember { mutableStateOf(false) }

    val hasCropChanged = remember(
        draftCropScale, draftCropOffsetX, draftCropOffsetY,
        currentCard.imageCropScale, currentCard.imageCropOffsetX, currentCard.imageCropOffsetY
    ) {
        kotlin.math.abs(draftCropScale - currentCard.imageCropScale) > 0.005f ||
        kotlin.math.abs(draftCropOffsetX - currentCard.imageCropOffsetX) > 0.005f ||
        kotlin.math.abs(draftCropOffsetY - currentCard.imageCropOffsetY) > 0.005f
    }
    val isCropCheckmarkEnabled = hasCropChanged && !isCropGestureActive
    val cropCardAlpha by animateFloatAsState(
        targetValue = if (canCropCountdown) 1f else 0.45f,
        animationSpec = tween(220),
        label = "countdownCropCardAlpha"
    )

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
    val accentContainerColor = if (isCountdown) {
        if (isDarkTheme) Color(0xFF0284C7).copy(alpha = 0.25f) else Color(0xFF0284C7).copy(alpha = 0.18f)
    } else {
        Color(0xFF10B981).copy(alpha = 0.15f)
    }

    val density = LocalDensity.current
    val scrollState = rememberScrollState()

    // 拍立得底部寄语输入框 BringIntoView 与软键盘自适应
    val polaroidCaptionBringIntoView = remember { BringIntoViewRequester() }
    var isPolaroidCaptionFocused by remember { mutableStateOf(false) }
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    var pendingScrollToPolaroidNonce by remember { mutableIntStateOf(0) }

    // 🌟 用户主动切换至「拍立得留白」时，无延迟单次平滑滚出底部寄语输入框（彻底消除两段式顿挫）
    LaunchedEffect(pendingScrollToPolaroidNonce, currentCard.frameStyle) {
        if (pendingScrollToPolaroidNonce > 0 && currentCard.frameStyle == StickerFrameStyle.POLAROID) {
            withFrameNanos { }
            scrollState.animateScrollTo(
                scrollState.maxValue,
                animationSpec = tween(260, easing = FastOutSlowInEasing)
            )
        }
    }

    // 🌟 软键盘弹出且拍立得寄语输入框获焦时，平滑顶起输入框至键盘上方零遮挡（对齐身份验证器页）
    LaunchedEffect(isPolaroidCaptionFocused, isImeVisible) {
        if (isPolaroidCaptionFocused && isImeVisible) {
            delay(150L)
            try {
                polaroidCaptionBringIntoView.bringIntoView()
            } catch (_: Exception) {}
            scrollState.animateScrollTo(
                scrollState.maxValue,
                animationSpec = tween(150, easing = FastOutSlowInEasing)
            )
        }
    }

    // 🌟 倒数日「更多设定」抽屉（及关闭自动识别后的手动模式切换条）展开时，初始差值单段桥接 + 逐帧 scrollTo 1:1 锁定同步
    var wasMoreSettingsExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(isMoreSettingsDrawerExpanded, currentCard.autoMode) {
        val justOpenedDrawer = isMoreSettingsDrawerExpanded && !wasMoreSettingsExpanded
        val expandedManualBar = isMoreSettingsDrawerExpanded && !currentCard.autoMode
        wasMoreSettingsExpanded = isMoreSettingsDrawerExpanded
        if (!justOpenedDrawer && !expandedManualBar) return@LaunchedEffect

        val startScroll = scrollState.value
        val startMax = scrollState.maxValue
        val initialGap = (startMax - startScroll).coerceAtLeast(0)
        val bridgedGap = Animatable(0f)
        val bridgeJob = if (initialGap > 0) {
            launch {
                bridgedGap.animateTo(
                    targetValue = initialGap.toFloat(),
                    animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)
                )
            }
        } else {
            null
        }

        try {
            withTimeoutOrNull(300L) {
                snapshotFlow { scrollState.maxValue to bridgedGap.value }
                    .distinctUntilChanged()
                    .collect { (currentMax, bridgedGapValue) ->
                        val delta = (currentMax - startMax).coerceAtLeast(0)
                        val targetScroll = (startScroll + bridgedGapValue + delta)
                            .toInt()
                            .coerceIn(0, currentMax)
                        scrollState.scrollTo(targetScroll)
                    }
            }
            if (scrollState.value < scrollState.maxValue) {
                scrollState.scrollTo(scrollState.maxValue)
            }
        } finally {
            bridgeJob?.cancel()
        }
    }

    // 🌟 全屏统一纯净底色基底 (浅色 #F8FAFC / 深色 #0F172A，彻底移除旧版光晕渐变)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDarkTheme) Color(0xFF0F172A) else Color(0xFFF8FAFC))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
        // 1. 顶部导航与保存 (统一左上角 AuraBackButton，严格居中标题与圆角保存按钮)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            AuraBackButton(
                isDark = isDarkTheme,
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            )

            Text(
                text = if (currentCard.type == MemorialCardType.STICKER) "贴纸" else "倒数日",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                modifier = Modifier.align(Alignment.Center)
            )

            // 保存确认按钮 (大圆角微光胶囊)
            Surface(
                onClick = {
                    if (currentCard.type == MemorialCardType.STICKER && currentCard.stickerImagePaths.isEmpty() && currentCard.imagePath.isNullOrBlank()) {
                        AuraHaptics.perform(haptic)
                        Toast.makeText(context, "请先选择贴纸照片", Toast.LENGTH_SHORT).show()
                        return@Surface
                    }
                    val cardToSave = (if (currentCard.type == MemorialCardType.STICKER) {
                        val paths = currentCard.stickerImagePaths
                        val effectivePreview = currentCard.imagePath?.takeIf { it in paths } ?: paths.firstOrNull()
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
                    AuraHaptics.perform(haptic)
                    onSaveCard(cardToSave)
                },
                shape = RoundedCornerShape(18.dp),
                color = accentColor,
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "保存",
                        tint = accentContentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "保存",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentContentColor
                    )
                }
            }
        }

        // 2. 主体配置内容 (可垂直滚动，接入 imePadding 与固定顶部栏)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // --- 顶部实时预览区 + 尺寸热切换 (120Hz 物理弹簧过渡与形变伸缩) ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = 0.82f,
                            stiffness = 360f
                        )
                    )
                    .clip(RoundedCornerShape(24.dp))
                    .background(cardSurface)
                    .border(cardBorderWidth, cardBorder, RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // 规格热切换胶囊 (丝滑药丸滑块 + 物理弹簧横移)
                    BoxWithConstraints(
                        modifier = Modifier
                            .width(210.dp)
                            .height(38.dp)
                            .clip(CircleShape)
                            .background(if (isDarkTheme) Color(0xFF262626) else Color(0xFFF1F5F9))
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
                                            AuraHaptics.perform(haptic)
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
                                            AuraHaptics.perform(haptic)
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

                    Spacer(modifier = Modifier.height(14.dp))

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
                            val previewCard = if (isStickerCropExpanded && selectedPreviewPath != null) {
                                currentCard.copy(
                                    size = targetSize,
                                    stickerCropMap = currentCard.stickerCropMap + (selectedPreviewPath to ImageCropSpec(draftStickerCropScale, draftStickerCropOffsetX, draftStickerCropOffsetY))
                                )
                            } else if (isCropExpanded) {
                                currentCard.copy(
                                    size = targetSize,
                                    imageCropScale = draftCropScale,
                                    imageCropOffsetX = draftCropOffsetX,
                                    imageCropOffsetY = draftCropOffsetY
                                )
                            } else {
                                currentCard.copy(size = targetSize)
                            }
                            MemorialCardView(
                                card = previewCard,
                                modifier = cardModifier,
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
            }

            Spacer(modifier = Modifier.height(18.dp))

            // --- 区分模块配置项 ---
            if (currentCard.type == MemorialCardType.STICKER) {
                // ==================== 贴纸配置项 ====================
                Text(
                    text = "照片设定",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                    modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                )

                // 1. 照片选择统一入口大卡片 (固定文案、统一添加入口、多选追加)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(cardSurface)
                        .border(cardBorderWidth, cardBorder, RoundedCornerShape(22.dp))
                        .clickable {
                            if (currentCard.stickerImagePaths.size >= 12) {
                                AuraHaptics.perform(haptic)
                                Toast.makeText(context, "最多支持添加 12 张照片", Toast.LENGTH_SHORT).show()
                            } else {
                                AuraHaptics.perform(haptic)
                                MainActivity.skipNextBackgroundLock = true
                                stickerPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF10B981).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = "选图",
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = "从相册选择照片",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2. 新增独立卡片 ①：「图片库」（仅在已添加图片数量 >= 1 时平滑展开）
                AnimatedVisibility(
                    visible = photoPaths.isNotEmpty(),
                    enter = fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.95f),
                    exit = fadeOut(animationSpec = tween(180)) + scaleOut(targetScale = 0.95f)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(cardSurface)
                                .border(cardBorderWidth, cardBorder, RoundedCornerShape(22.dp))
                                .padding(16.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // 卡片标题栏：左侧「图片库」，右侧计数「已添加 X 张」
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "图片库",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                    )
                                    Text(
                                        text = "共 ${photoPaths.size} 张",
                                        fontSize = 12.sp,
                                        color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // 4 列自适应网格
                                val rows = photoPaths.chunked(4)
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    rows.forEach { rowItems ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            rowItems.forEach { path ->
                                                val isCurrentPreview = currentCard.imagePath == path
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .aspectRatio(1f)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(if (isDarkTheme) Color(0xFF262626) else Color(0xFFE2E8F0))
                                                        .border(
                                                            width = if (isCurrentPreview) 2.dp else 0.8.dp,
                                                            color = if (isCurrentPreview) Color(0xFF10B981) else if (isDarkTheme) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f),
                                                            shape = RoundedCornerShape(12.dp)
                                                        )
                                                        .clickable {
                                                            AuraHaptics.perform(haptic)
                                                            currentCard = currentCard.copy(imagePath = path)
                                                        }
                                                ) {
                                                    AsyncImage(
                                                        model = ImageRequest.Builder(LocalContext.current)
                                                            .data(File(path))
                                                            .crossfade(true)
                                                            .build(),
                                                        contentDescription = "图片库缩略图",
                                                        modifier = Modifier.fillMaxSize(),
                                                        contentScale = ContentScale.Crop
                                                    )

                                                    // 右上角微小圆形红色「×」删除按钮 (约 18.dp，背景 0xFFEF4444，居中白色 × 图标 11.dp，带细微白边)
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(3.dp)
                                                            .size(18.dp)
                                                            .clip(CircleShape)
                                                            .background(Color(0xFFEF4444))
                                                            .border(1.dp, Color.White, CircleShape)
                                                            .clickable {
                                                                AuraHaptics.perform(haptic)
                                                                val remaining = photoPaths.filter { it != path }
                                                                val nextPreview = if (currentCard.imagePath == path) {
                                                                    remaining.firstOrNull()
                                                                } else {
                                                                    currentCard.imagePath?.takeIf { it in remaining } ?: remaining.firstOrNull()
                                                                }
                                                                currentCard = currentCard.copy(
                                                                    stickerImagePaths = remaining,
                                                                    isRotationEnabled = if (remaining.size <= 1) false else currentCard.isRotationEnabled,
                                                                    imagePath = nextPreview,
                                                                    stickerCropMap = currentCard.stickerCropMap - path
                                                                )
                                                                scope.launch {
                                                                    repository.deleteImageFileIfUnused(path)
                                                                }
                                                            },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Close,
                                                            contentDescription = "删除",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(11.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            // 不足 4 个的尾部位置用纯透明 Spacer 对齐
                                            val emptyCount = 4 - rowItems.size
                                            repeat(emptyCount) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                }

                // 2.5 独立卡片：贴纸图片尺寸剪裁 (逐图独立取景记忆 + 多图轮换深度协同)
                val stickerCropSubtitle = if (!canCropSticker) {
                    "添加照片后解锁"
                } else if (photoPaths.size == 1) {
                    val isCropped = currentCard.stickerCropMap[selectedPreviewPath]?.let {
                        it.scale != 1f || it.offsetX != 0f || it.offsetY != 0f
                    } == true
                    if (!isStickerCropExpanded) {
                        if (isCropped) "点击进入" else "点击进入"
                    } else {
                        "轻触收起"
                    }
                } else {
                    val currentIdx = photoPaths.indexOf(selectedPreviewPath).coerceAtLeast(0)
                    val croppedCount = photoPaths.count { p ->
                        currentCard.stickerCropMap[p]?.let { it.scale != 1f || it.offsetX != 0f || it.offsetY != 0f } == true
                    }
                    if (!isStickerCropExpanded) {
                        if (croppedCount > 0) {
                            "已裁切 ${croppedCount}/${photoPaths.size} 张"
                        } else {
                            "点击进入"
                        }
                    } else {
                        if (croppedCount >= photoPaths.size) {
                            "已全部裁切 (${photoPaths.size}/${photoPaths.size})"
                        } else {
                            "正在裁切第 ${currentIdx + 1}/${photoPaths.size} 张"
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(cardSurface)
                        .border(cardBorderWidth, cardBorder, RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(stickerCropCardAlpha)
                    ) {
                        // 卡片头部
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (canCropSticker) {
                                        Modifier.clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            AuraHaptics.perform(haptic)
                                            if (isStickerCropExpanded) {
                                                if (hasStickerCropChanged) {
                                                    // 未点 ✔ 而直接收起，放弃草稿
                                                    draftStickerCropScale = currentStickerCropSpec.scale
                                                    draftStickerCropOffsetX = currentStickerCropSpec.offsetX
                                                    draftStickerCropOffsetY = currentStickerCropSpec.offsetY
                                                }
                                                sessionHasSavedAnyCrop = false
                                            }
                                            isStickerCropExpanded = !isStickerCropExpanded
                                        }
                                    } else Modifier
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 左侧剪刀图标徽章 (44.dp，翡翠绿主题)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (canCropSticker) Color(0xFF10B981).copy(alpha = 0.14f)
                                        else if (isDarkTheme) Color.White.copy(alpha = 0.06f)
                                        else Color.Black.copy(alpha = 0.04f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCut,
                                    contentDescription = "裁剪尺寸",
                                    tint = if (canCropSticker) Color(0xFF10B981) else if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8),
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "图片尺寸裁切",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stickerCropSubtitle,
                                    fontSize = 12.sp,
                                    color = if (canCropSticker && isStickerCropExpanded) Color(0xFF10B981) else if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                                    fontWeight = if (canCropSticker && isStickerCropExpanded) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // 右侧确认与切换操作区：仅在展开时显示（单图仅 ✔，多图显示 → 与 ✔ 双按钮联动）
                            AnimatedVisibility(
                                visible = isStickerCropExpanded,
                                enter = fadeIn(animationSpec = tween(180)) + scaleIn(animationSpec = tween(180), initialScale = 0.8f),
                                exit = fadeOut(animationSpec = tween(140)) + scaleOut(animationSpec = tween(140), targetScale = 0.8f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // 左侧切换箭头按钮（→）：仅在多图模式下呈现
                                    if (photoPaths.size > 1) {
                                        val isNextArrowEnabled = !isStickerCropGestureActive
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isNextArrowEnabled) {
                                                        Color(0xFF10B981).copy(alpha = if (isDarkTheme) 0.22f else 0.14f)
                                                    } else {
                                                        if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
                                                    }
                                                )
                                                .clickable(enabled = isNextArrowEnabled) {
                                                    AuraHaptics.perform(haptic)
                                                    val currentIdx = photoPaths.indexOf(selectedPreviewPath).coerceAtLeast(0)
                                                    val nextIdx = (currentIdx + 1) % photoPaths.size
                                                    val nextPath = photoPaths[nextIdx]

                                                    val effectiveMap = if (hasStickerCropChanged && selectedPreviewPath != null) {
                                                        currentCard.stickerCropMap.toMutableMap().apply {
                                                            put(
                                                                selectedPreviewPath,
                                                                ImageCropSpec(
                                                                    scale = draftStickerCropScale,
                                                                    offsetX = draftStickerCropOffsetX,
                                                                    offsetY = draftStickerCropOffsetY
                                                                )
                                                            )
                                                        }
                                                    } else {
                                                        currentCard.stickerCropMap
                                                    }

                                                    if (hasStickerCropChanged && selectedPreviewPath != null) {
                                                        currentCard = currentCard.copy(
                                                            stickerCropMap = effectiveMap,
                                                            imagePath = nextPath
                                                        )
                                                        sessionHasSavedAnyCrop = true
                                                    } else {
                                                        currentCard = currentCard.copy(imagePath = nextPath)
                                                    }

                                                    val nextSpec = effectiveMap[nextPath] ?: ImageCropSpec()
                                                    draftStickerCropScale = nextSpec.scale
                                                    draftStickerCropOffsetX = nextSpec.offsetX
                                                    draftStickerCropOffsetY = nextSpec.offsetY
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = "裁切下一张",
                                                tint = if (isNextArrowEnabled) {
                                                    Color(0xFF10B981)
                                                } else {
                                                    if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8)
                                                },
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    // 右侧确认对勾 (✔) 按钮：执行三态逻辑
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isStickerCheckmarkEnabled) Color(0xFF10B981)
                                                else if (isDarkTheme) Color.White.copy(alpha = 0.08f)
                                                else Color.Black.copy(alpha = 0.06f)
                                            )
                                            .clickable(enabled = isStickerCheckmarkEnabled) {
                                                AuraHaptics.perform(haptic)
                                                if (hasStickerCropChanged && selectedPreviewPath != null) {
                                                    val updatedMap = currentCard.stickerCropMap.toMutableMap()
                                                    updatedMap[selectedPreviewPath] = ImageCropSpec(
                                                        scale = draftStickerCropScale,
                                                        offsetX = draftStickerCropOffsetX,
                                                        offsetY = draftStickerCropOffsetY
                                                    )
                                                    currentCard = currentCard.copy(stickerCropMap = updatedMap)
                                                }
                                                sessionHasSavedAnyCrop = false
                                                isStickerCropExpanded = false
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "确认裁剪",
                                            tint = if (isStickerCheckmarkEnabled) Color.White else if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // 抽屉展开区域 (顶部锚定平滑展开与收起)
                        AnimatedVisibility(
                            visible = canCropSticker && isStickerCropExpanded,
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
                            Column(modifier = Modifier.fillMaxWidth()) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    thickness = 0.5.dp,
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
                                )

                                AuraCropCanvas(
                                    bgImagePath = selectedPreviewPath,
                                    is2x2 = currentCard.size == MemorialCardSize.SIZE_2X2,
                                    isDarkTheme = isDarkTheme,
                                    accentColor = Color(0xFF10B981),
                                    scale = draftStickerCropScale,
                                    offsetX = draftStickerCropOffsetX,
                                    offsetY = draftStickerCropOffsetY,
                                    isGestureActive = isStickerCropGestureActive,
                                    onGestureActiveChange = { isStickerCropGestureActive = it },
                                    onCropChange = { newScale, newX, newY ->
                                        draftStickerCropScale = newScale
                                        draftStickerCropOffsetX = newX
                                        draftStickerCropOffsetY = newY
                                    },
                                    onReset = {
                                        draftStickerCropScale = 1f
                                        draftStickerCropOffsetX = 0f
                                        draftStickerCropOffsetY = 0f
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3. 独立卡片 ②：「图片轮换」（整卡条件唤醒模式：photoPaths.size > 1 才点亮与可交互）
                val cardContentAlpha by animateFloatAsState(
                    targetValue = if (canRotate) 1f else 0.45f,
                    animationSpec = tween(220),
                    label = "rotationCardAlpha"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(cardSurface)
                        .border(cardBorderWidth, cardBorder, RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(cardContentAlpha)
                    ) {
                        // 卡片头部 (纯视觉展示，仅保留右侧 Switch 为单一交互入口)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (canRotate) Color(0xFF10B981).copy(alpha = 0.15f)
                                        else if (isDarkTheme) Color.White.copy(alpha = 0.06f)
                                        else Color.Black.copy(alpha = 0.04f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesomeMotion,
                                    contentDescription = "图片轮换",
                                    tint = if (canRotate) Color(0xFF10B981) else if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "图片轮换",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                )
                            }

                            // 轮换开关
                            AuraToggleSwitch(
                                checked = canRotate && currentCard.isRotationEnabled,
                                enabled = canRotate,
                                onCheckedChange = { isChecked ->
                                    AuraHaptics.perform(haptic)
                                    currentCard = currentCard.copy(
                                        isRotationEnabled = isChecked,
                                        rotationAnchorMillis = if (isChecked) System.currentTimeMillis() else currentCard.rotationAnchorMillis
                                    )
                                }
                            )
                        }

                        // 默认折叠频率区：只要开关处于关闭状态 (或图片库数量 <= 1)，自动收起隐藏；展开/收起顶部锚定平滑顺滑动画
                        AnimatedVisibility(
                            visible = canRotate && currentCard.isRotationEnabled,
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
                            Column(modifier = Modifier.fillMaxWidth()) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    thickness = 0.5.dp,
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
                                )

                                var isHoursUnit by remember(currentCard.rotationIntervalMinutes) {
                                    mutableStateOf(currentCard.rotationIntervalMinutes >= 60)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "轮换频率",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                    )

                                    // 分钟 / 小时 药丸切换
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isDarkTheme) Color(0xFF262626) else Color(0xFFF1F5F9))
                                            .border(if (isDarkTheme) 0.8.dp else 0.dp, cardBorder, CircleShape)
                                            .padding(2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val minutesBg = if (!isHoursUnit) Color(0xFF10B981) else Color.Transparent
                                        val minutesText = if (!isHoursUnit) Color.Black else if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)

                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(minutesBg)
                                                .clickable {
                                                    if (isHoursUnit) {
                                                        AuraHaptics.perform(haptic)
                                                        isHoursUnit = false
                                                        val newMinutes = if (currentCard.rotationIntervalMinutes >= 60) 5 else currentCard.rotationIntervalMinutes
                                                        currentCard = currentCard.copy(
                                                            rotationIntervalMinutes = newMinutes,
                                                            rotationAnchorMillis = System.currentTimeMillis()
                                                        )
                                                    }
                                                }
                                                .padding(horizontal = 10.dp, vertical = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "分钟",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = minutesText
                                            )
                                        }

                                        val hoursBg = if (isHoursUnit) Color(0xFF10B981) else Color.Transparent
                                        val hoursText = if (isHoursUnit) Color.Black else if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)

                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(hoursBg)
                                                .clickable {
                                                    if (!isHoursUnit) {
                                                        AuraHaptics.perform(haptic)
                                                        isHoursUnit = true
                                                        val newMinutes = if (currentCard.rotationIntervalMinutes < 60) 60 else currentCard.rotationIntervalMinutes
                                                        currentCard = currentCard.copy(
                                                            rotationIntervalMinutes = newMinutes,
                                                            rotationAnchorMillis = System.currentTimeMillis()
                                                        )
                                                    }
                                                }
                                                .padding(horizontal = 10.dp, vertical = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "小时",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = hoursText
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // 横向快捷时间胶囊
                                val minuteOptions = listOf(1 to "1分钟", 5 to "5分钟", 15 to "15分钟", 30 to "30分钟")
                                val hourOptions = listOf(60 to "1小时", 180 to "3小时", 360 to "6小时", 720 to "12小时", 1440 to "24小时")
                                val currentOptions = if (!isHoursUnit) minuteOptions else hourOptions

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    currentOptions.forEach { (minutes, label) ->
                                        val isSelected = currentCard.rotationIntervalMinutes == minutes
                                        val capsuleBg = if (isSelected) Color(0xFF10B981) else if (isDarkTheme) Color(0xFF262626) else Color(0xFFF1F5F9)
                                        val capsuleText = if (isSelected) Color.Black else if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(capsuleBg)
                                                .clickable {
                                                    AuraHaptics.perform(haptic)
                                                    currentCard = currentCard.copy(
                                                        rotationIntervalMinutes = minutes,
                                                        rotationAnchorMillis = System.currentTimeMillis()
                                                    )
                                                }
                                                .padding(vertical = 7.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = capsuleText,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3. 三款圆角相框风格选择
                Text(
                    text = "贴纸风格",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                    modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val frameStyles = listOf(
                        Triple(StickerFrameStyle.BORDERLESS, "无边框原图", Icons.Rounded.CropFree),
                        Triple(StickerFrameStyle.POLAROID, "拍立得留白", Icons.Rounded.FilterFrames),
                        Triple(StickerFrameStyle.FROSTED_GLASS, "边框毛玻璃", Icons.Rounded.Style)
                    )

                    frameStyles.forEach { (style, name, icon) ->
                        val isSelected = currentCard.frameStyle == style
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isSelected) Color(0xFF10B981).copy(alpha = 0.16f) else cardSurface
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else cardBorderWidth,
                                    color = if (isSelected) Color(0xFF10B981) else cardBorder,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable {
                                    if (currentCard.frameStyle != style) {
                                        AuraHaptics.perform(haptic)
                                        currentCard = currentCard.copy(frameStyle = style)
                                        if (style == StickerFrameStyle.POLAROID) {
                                            pendingScrollToPolaroidNonce++
                                        }
                                    }
                                }
                                .padding(vertical = 14.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = name,
                                    tint = if (isSelected) Color(0xFF10B981) else if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = name,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color(0xFF10B981) else if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF1E293B)
                                )
                            }
                        }
                    }
                }

                // 若选中拍立得，展示留白短句输入框 (支持瞬时定高淡入与 BringIntoView 软键盘无遮挡顶起)
                AnimatedVisibility(
                    visible = currentCard.frameStyle == StickerFrameStyle.POLAROID,
                    enter = fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing)),
                    exit = shrinkVertically(animationSpec = tween(200, easing = FastOutSlowInEasing)) + fadeOut(animationSpec = tween(150))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(polaroidCaptionBringIntoView)
                    ) {
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = currentCard.polaroidCaption,
                            onValueChange = { currentCard = currentCard.copy(polaroidCaption = it) },
                            label = { Text("拍立得底部寄语") },
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { focusState ->
                                    if (focusState.isFocused && !isPolaroidCaptionFocused) {
                                        AuraHaptics.perform(haptic)
                                    }
                                    isPolaroidCaptionFocused = focusState.isFocused
                                },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                                unfocusedTextColor = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                                focusedPlaceholderColor = if (isDarkTheme) Color(0xFF94A3B8).copy(alpha = 0.7f) else Color(0xFF64748B).copy(alpha = 0.7f),
                                unfocusedPlaceholderColor = if (isDarkTheme) Color(0xFF94A3B8).copy(alpha = 0.7f) else Color(0xFF64748B).copy(alpha = 0.7f),
                                cursorColor = Color(0xFF10B981),
                                focusedBorderColor = Color(0xFF10B981),
                                unfocusedBorderColor = cardBorder,
                                focusedContainerColor = cardSurface,
                                unfocusedContainerColor = cardSurface
                            ),
                            singleLine = true
                        )
                    }
                }

            } else {
                // ==================== 倒数日配置项 ====================
                Text(
                    text = "文案与时间设定",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                    modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                )

                var isEventNameFocused by remember { mutableStateOf(false) }
                // 1. 事件名称输入框
                OutlinedTextField(
                    value = currentCard.eventName,
                    onValueChange = { currentCard = currentCard.copy(eventName = it) },
                    label = { Text("倒数日事件名称") },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused && !isEventNameFocused) {
                                AuraHaptics.perform(haptic)
                            }
                            isEventNameFocused = focusState.isFocused
                        },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                        unfocusedTextColor = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                        focusedPlaceholderColor = if (isDarkTheme) Color(0xFF94A3B8).copy(alpha = 0.7f) else Color(0xFF64748B).copy(alpha = 0.7f),
                        unfocusedPlaceholderColor = if (isDarkTheme) Color(0xFF94A3B8).copy(alpha = 0.7f) else Color(0xFF64748B).copy(alpha = 0.7f),
                        focusedBorderColor = accentColor,
                        cursorColor = accentColor,
                        focusedLabelColor = accentColor,
                        unfocusedBorderColor = cardBorder,
                        focusedContainerColor = cardSurface,
                        unfocusedContainerColor = cardSurface
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 2. 内嵌 120Hz 闹钟式三列日期滚轮选择器卡片 (抽屉式折叠，默认收起)
                val countdown = calculateCountdown(currentCard)
                val isToday = remember(currentCard.targetDateMillis) {
                    val calNow = Calendar.getInstance()
                    val calTarget = Calendar.getInstance().apply { timeInMillis = currentCard.targetDateMillis }
                    calNow.get(Calendar.YEAR) == calTarget.get(Calendar.YEAR) &&
                    calNow.get(Calendar.DAY_OF_YEAR) == calTarget.get(Calendar.DAY_OF_YEAR)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(cardSurface)
                        .border(cardBorderWidth, cardBorder, RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // 上半部分：顶部标题栏 (点击展开/收起日期滚轮)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    AuraHaptics.perform(haptic)
                                    isDateDrawerExpanded = !isDateDrawerExpanded
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accentContainerColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = "选择日期",
                                    tint = accentColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "目标日期：${countdown.formattedTargetDate}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${countdown.fullDisplay}",
                                    fontSize = 12.sp,
                                    color = accentColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // 右上角「今天」状态识别标签 (仅当当前选中的年月日为今天时平滑显示，纯展示无点击事件)
                            AnimatedVisibility(
                                visible = isToday,
                                enter = fadeIn(animationSpec = tween(180)) + scaleIn(initialScale = 0.92f),
                                exit = fadeOut(animationSpec = tween(150)) + scaleOut(targetScale = 0.92f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(accentColor.copy(alpha = 0.12f))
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
                        }

                        // 下半部分：内嵌闹钟式三列滚轮选择器 (年 / 月 / 日，双向平滑抽屉展开/收起)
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
                            Column(modifier = Modifier.fillMaxWidth()) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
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

                // 3. 照片定制 (1:1 严格对齐贴纸页样式：独立大圆角卡片 + 44dp 晴空蓝相机底托 + 单行居中文案)
                Text(
                    text = "照片设定",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                    modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(cardSurface)
                        .border(cardBorderWidth, cardBorder, RoundedCornerShape(22.dp))
                        .clickable {
                            AuraHaptics.perform(haptic)
                            MainActivity.skipNextBackgroundLock = true
                            bgPhotoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(accentContainerColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = "选图",
                                tint = accentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = if (currentCard.bgImagePath != null) "更换照片" else "从相册选择照片",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3.5 独立卡片：图片尺寸剪裁 (安全区取景 + 双指缩放 + 静止点亮确认)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(cardSurface)
                        .border(cardBorderWidth, cardBorder, RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(cropCardAlpha)
                    ) {
                        // 卡片头部
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (canCropCountdown) {
                                        Modifier.clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            AuraHaptics.perform(haptic)
                                            if (isCropExpanded && hasCropChanged) {
                                                // 未点 ✔ 而直接收起，放弃草稿
                                                draftCropScale = currentCard.imageCropScale
                                                draftCropOffsetX = currentCard.imageCropOffsetX
                                                draftCropOffsetY = currentCard.imageCropOffsetY
                                            }
                                            isCropExpanded = !isCropExpanded
                                        }
                                    } else Modifier
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 左侧剪刀图标徽章 (44.dp)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (canCropCountdown) accentContainerColor
                                        else if (isDarkTheme) Color.White.copy(alpha = 0.06f)
                                        else Color.Black.copy(alpha = 0.04f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCut,
                                    contentDescription = "裁剪尺寸",
                                    tint = if (canCropCountdown) accentColor else if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8),
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "图片尺寸裁切",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (!canCropCountdown) "添加照片后解锁"
                                    else if (!isCropExpanded) "点击进入"
                                    else "轻触收起",
                                    fontSize = 12.sp,
                                    color = if (canCropCountdown && isCropExpanded) accentColor else if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                                    fontWeight = if (canCropCountdown && isCropExpanded) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // 右侧确认对勾 (✔) 按钮：仅在展开时显示，执行三态逻辑
                            AnimatedVisibility(
                                visible = isCropExpanded,
                                enter = fadeIn(animationSpec = tween(180)) + scaleIn(animationSpec = tween(180), initialScale = 0.8f),
                                exit = fadeOut(animationSpec = tween(140)) + scaleOut(animationSpec = tween(140), targetScale = 0.8f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isCropCheckmarkEnabled) accentColor
                                            else if (isDarkTheme) Color.White.copy(alpha = 0.08f)
                                            else Color.Black.copy(alpha = 0.06f)
                                        )
                                        .clickable(enabled = isCropCheckmarkEnabled) {
                                            AuraHaptics.perform(haptic)
                                            currentCard = currentCard.copy(
                                                imageCropScale = draftCropScale,
                                                imageCropOffsetX = draftCropOffsetX,
                                                imageCropOffsetY = draftCropOffsetY
                                            )
                                            isCropExpanded = false
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "确认裁剪",
                                        tint = if (isCropCheckmarkEnabled) Color.White else if (isDarkTheme) Color(0xFF64748B) else Color(0xFF94A3B8),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // 抽屉展开区域 (顶部锚定平滑展开与收起)
                        AnimatedVisibility(
                            visible = canCropCountdown && isCropExpanded,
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
                            Column(modifier = Modifier.fillMaxWidth()) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    thickness = 0.5.dp,
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
                                )

                                AuraCropCanvas(
                                    bgImagePath = currentCard.bgImagePath,
                                    is2x2 = currentCard.size == MemorialCardSize.SIZE_2X2,
                                    isDarkTheme = isDarkTheme,
                                    accentColor = accentColor,
                                    scale = draftCropScale,
                                    offsetX = draftCropOffsetX,
                                    offsetY = draftCropOffsetY,
                                    isGestureActive = isCropGestureActive,
                                    onGestureActiveChange = { isCropGestureActive = it },
                                    onCropChange = { newScale, newX, newY ->
                                        draftCropScale = newScale
                                        draftCropOffsetX = newX
                                        draftCropOffsetY = newY
                                    },
                                    onReset = {
                                        draftCropScale = 1f
                                        draftCropOffsetX = 0f
                                        draftCropOffsetY = 0f
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3.8 独立卡片：文案颜色 (6 款固定色板，无需添加照片即可直接选择)
                val textColorPresets = remember {
                    listOf(
                        "#FFFFFF" to "默认纯白",
                        "#1C1C1E" to "曜石黑",
                        "#FFE49E" to "香槟金",
                        "#9CE5FF" to "冰川蓝",
                        "#FFC8D8" to "柔雾粉",
                        "#FFB067" to "落日橘"
                    )
                }
                val activeTextColorHex = currentCard.textColorHex.ifBlank { "#FFFFFF" }
                val activeTextColorName = textColorPresets.firstOrNull {
                    it.first.equals(activeTextColorHex, ignoreCase = true)
                }?.second ?: "默认纯白"

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(cardSurface)
                        .border(cardBorderWidth, cardBorder, RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    AuraHaptics.perform(haptic)
                                    isTextColorDrawerExpanded = !isTextColorDrawerExpanded
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accentContainerColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FormatColorText,
                                    contentDescription = "文案颜色",
                                    tint = accentColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "文案颜色",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isTextColorDrawerExpanded) "轻触收起" else "当前：$activeTextColorName",
                                    fontSize = 12.sp,
                                    color = if (isTextColorDrawerExpanded) accentColor else if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                                    fontWeight = if (isTextColorDrawerExpanded) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = isTextColorDrawerExpanded,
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
                                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                            )
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    thickness = 0.5.dp,
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val swatchBorderColor = if (isDarkTheme) {
                                        Color.White.copy(alpha = 0.22f)
                                    } else {
                                        Color(0xFFCBD5E1)
                                    }
                                    textColorPresets.forEach { (hex, _) ->
                                        val isSelected = activeTextColorHex.equals(hex, ignoreCase = true)
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .then(
                                                    if (isSelected) {
                                                        Modifier.border(2.dp, accentColor, CircleShape)
                                                    } else Modifier
                                                )
                                                .clickable {
                                                    if (!isSelected) {
                                                        AuraHaptics.perform(haptic)
                                                        currentCard = currentCard.copy(textColorHex = hex)
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(parseAuraTextColor(hex))
                                                    .border(1.dp, swatchBorderColor, CircleShape)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 4. 卡片背景风格 (抽屉式折叠卡片，默认收起)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(cardSurface)
                        .border(cardBorderWidth, cardBorder, RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // 顶部标题栏 (点击展开/收起渐变底纹色块)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    AuraHaptics.perform(haptic)
                                    isBackgroundDrawerExpanded = !isBackgroundDrawerExpanded
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 左侧调色盘图标徽章 (44.dp)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accentContainerColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = "卡片背景风格",
                                    tint = accentColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "卡片背景风格",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (!isBackgroundDrawerExpanded) "有图时可跳过此项" else "轻触收起",
                                    fontSize = 12.sp,
                                    color = if (isBackgroundDrawerExpanded) accentColor else if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                                    fontWeight = if (isBackgroundDrawerExpanded) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // 下半部分：预设主题渐变色轮选（双向平滑抽屉展开/收起）
                        AnimatedVisibility(
                            visible = isBackgroundDrawerExpanded,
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
                            Column(modifier = Modifier.fillMaxWidth()) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    thickness = 0.5.dp,
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val gradientDisplayIndices = remember { listOf(1, 0, 2, 3, 4, 5) }
                                    gradientDisplayIndices.forEach { index ->
                                        val preset = auraCountdownGradients[index]
                                        val isSelected = currentCard.gradientIndex == index && currentCard.bgImagePath == null
                                        val swatchBorderWidth = when {
                                            isSelected -> 2.5.dp
                                            index == 0 -> 1.dp
                                            else -> 0.dp
                                        }
                                        val swatchBorderColor = when {
                                            index == 0 && isSelected -> accentColor
                                            index == 0 -> if (isDarkTheme) Color.White.copy(alpha = 0.22f) else Color(0xFFCBD5E1)
                                            else -> Color.White
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(42.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(preset.brush)
                                                .border(
                                                    width = swatchBorderWidth,
                                                    color = swatchBorderColor,
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                .clickable {
                                                    AuraHaptics.perform(haptic)
                                                    currentCard = currentCard.copy(gradientIndex = index, bgImagePath = null)
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = if (index == 0) Color(0xFF1E293B) else Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 5. 更多设定 (抽屉式折叠卡片，默认收起)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(cardSurface)
                        .border(cardBorderWidth, cardBorder, RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // 顶部标题栏 (点击展开/收起设定项)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    AuraHaptics.perform(haptic)
                                    isMoreSettingsDrawerExpanded = !isMoreSettingsDrawerExpanded
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 左侧调节滑块图标徽章 (44.dp)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accentContainerColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "更多设定",
                                    tint = accentColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "更多设定",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (!isMoreSettingsDrawerExpanded) "点击进入" else "轻触收起",
                                    fontSize = 12.sp,
                                    color = if (isMoreSettingsDrawerExpanded) accentColor else if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B),
                                    fontWeight = if (isMoreSettingsDrawerExpanded) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // 下半部分：含周/月/年重复周期与正倒数模式设定 (双向平滑抽屉展开/收起)
                        AnimatedVisibility(
                            visible = isMoreSettingsDrawerExpanded,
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
                            Column(modifier = Modifier.fillMaxWidth()) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    thickness = 0.5.dp,
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
                                )

                                // ① 每周重复
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "每周重复",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                        )
                                        Text(
                                            text = "当前结束后进入下一周倒计时",
                                            fontSize = 12.sp,
                                            color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                                        )
                                    }
                                    AuraToggleSwitch(
                                        checked = currentCard.repeatWeekly,
                                        checkedTrackColor = accentColor,
                                        onCheckedChange = { isChecked ->
                                            AuraHaptics.perform(haptic)
                                            currentCard = if (isChecked) {
                                                currentCard.copy(repeatWeekly = true, repeatMonthly = false, repeatAnnually = false)
                                            } else {
                                                currentCard.copy(repeatWeekly = false)
                                            }
                                        }
                                    )
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    thickness = 0.5.dp,
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
                                )

                                // ② 每月重复
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "每月重复",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                        )
                                        Text(
                                            text = "当前结束后进入次月倒计时",
                                            fontSize = 12.sp,
                                            color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                                        )
                                    }
                                    AuraToggleSwitch(
                                        checked = currentCard.repeatMonthly,
                                        checkedTrackColor = accentColor,
                                        onCheckedChange = { isChecked ->
                                            AuraHaptics.perform(haptic)
                                            currentCard = if (isChecked) {
                                                currentCard.copy(repeatMonthly = true, repeatWeekly = false, repeatAnnually = false)
                                            } else {
                                                currentCard.copy(repeatMonthly = false)
                                            }
                                        }
                                    )
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    thickness = 0.5.dp,
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
                                )

                                // ③ 每年重复
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "每年重复",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                        )
                                        Text(
                                            text = "当前结束后进入次年倒计时",
                                            fontSize = 12.sp,
                                            color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                                        )
                                    }
                                    AuraToggleSwitch(
                                        checked = currentCard.repeatAnnually,
                                        checkedTrackColor = accentColor,
                                        onCheckedChange = { isChecked ->
                                            AuraHaptics.perform(haptic)
                                            currentCard = if (isChecked) {
                                                currentCard.copy(repeatAnnually = true, repeatWeekly = false, repeatMonthly = false)
                                            } else {
                                                currentCard.copy(repeatAnnually = false)
                                            }
                                        }
                                    )
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    thickness = 0.5.dp,
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
                                )

                                // ④ 自动识别正反倒数
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "自动识别正反日期",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDarkTheme) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                        )
                                        Text(
                                            text = if (currentCard.autoMode) "建议保持开启" else "已切换为手动显示模式",
                                            fontSize = 12.sp,
                                            color = if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                                        )
                                    }
                                    AuraToggleSwitch(
                                        checked = currentCard.autoMode,
                                        checkedTrackColor = accentColor,
                                        onCheckedChange = {
                                            AuraHaptics.perform(haptic)
                                            currentCard = currentCard.copy(autoMode = it)
                                        }
                                    )
                                }

                                // 若关闭了自动识别，平滑展开手动模式切换条
                                AnimatedVisibility(
                                    visible = !currentCard.autoMode,
                                    enter = expandVertically(
                                        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                                        expandFrom = Alignment.Top
                                    ) + fadeIn(
                                        animationSpec = tween(durationMillis = 180, easing = LinearOutSlowInEasing)
                                    ),
                                    exit = shrinkVertically(
                                        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                                        shrinkTowards = Alignment.Top
                                    ) + fadeOut(
                                        animationSpec = tween(durationMillis = 140, easing = FastOutLinearInEasing)
                                    )
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(CircleShape)
                                                .background(if (isDarkTheme) Color(0xFF262626) else Color(0xFFF1F5F9))
                                                .border(if (isDarkTheme) 0.8.dp else 0.dp, cardBorder, CircleShape)
                                                .padding(3.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(CircleShape)
                                                    .background(if (currentCard.manualMode == CountdownMode.DAYS_REMAINING) accentColor else Color.Transparent)
                                                    .clickable {
                                                        AuraHaptics.perform(haptic)
                                                        currentCard = currentCard.copy(manualMode = CountdownMode.DAYS_REMAINING)
                                                    }
                                                    .padding(vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "「还有 X 天」",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (currentCard.manualMode == CountdownMode.DAYS_REMAINING) accentContentColor else if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                                                )
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(CircleShape)
                                                    .background(if (currentCard.manualMode == CountdownMode.DAYS_PASSED) accentColor else Color.Transparent)
                                                    .clickable {
                                                        AuraHaptics.perform(haptic)
                                                        currentCard = currentCard.copy(manualMode = CountdownMode.DAYS_PASSED)
                                                    }
                                                    .padding(vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "「已过 X 天」",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (currentCard.manualMode == CountdownMode.DAYS_PASSED) accentContentColor else if (isDarkTheme) Color(0xFF94A3B8) else Color(0xFF64748B)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))
            }
        }
    }

    // Material 3 日期选择弹窗已彻底移除，由卡片内嵌闹钟式 120Hz 三列滚轮选择器全面接管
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
 * ⚙️ [Aura 物理机械棘轮触感引擎]
 * - 优先调用 LocalView.performHapticFeedback(CLOCK_TICK, FLAG_IGNORE_VIEW_SETTING)
 * - 兜底硬件级 Vibrator / VibratorManager (EFFECT_TICK 或 8ms 轻触短脉冲)
 * - 18ms 轻量节流保护：慢速拨动逐格清脆，快速甩动连续棘轮不发闷
 */
@Composable
private fun rememberMechanicalTicker(): () -> Unit {
    val view = LocalView.current
    val context = LocalContext.current
    val vibrator = remember(context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
    var lastVibrateTime by remember { mutableLongStateOf(0L) }

    return remember(view, vibrator) {
        {
            val now = SystemClock.uptimeMillis()
            if (now - lastVibrateTime >= 18L) {
                lastVibrateTime = now
                var handled = false
                try {
                    handled = view.performHapticFeedback(
                        HapticFeedbackConstants.LONG_PRESS,
                        HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
                    )
                } catch (_: Throwable) {}

                if (!handled && vibrator != null && vibrator.hasVibrator()) {
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            vibrator.vibrate(VibrationEffect.createOneShot(8L, VibrationEffect.DEFAULT_AMPLITUDE))
                        } else {
                            @Suppress("DEPRECATION")
                            vibrator.vibrate(8L)
                        }
                    } catch (_: Throwable) {}
                }
            }
        }
    }
}

/**
 * ⏰ [Aura 120Hz 闹钟式三列日期滚轮选择器 (年 / 月 / 日)]
 * - 纯物理吸附：rememberSnapFlingBehavior 驱动，触感细腻
 * - 机械刻度震动：CLOCK_TICK + Vibrator 硬件兜底，按视觉中线逐格精准触发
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
    val ticker = rememberMechanicalTicker()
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
            key = { it }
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
    val haptic = LocalHapticFeedback.current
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
                            AuraHaptics.perform(haptic)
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
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // 半透明暗角遮罩 (EvenOdd 挖空取景框)
                    val maskPath = Path().apply {
                        fillType = PathFillType.EvenOdd
                        addRect(Rect(0f, 0f, size.width, size.height))
                        addRoundRect(
                            RoundRect(
                                left = vpLeft,
                                top = vpTop,
                                right = vpRight,
                                bottom = vpBottom,
                                cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                            )
                        )
                    }
                    drawPath(maskPath, color = Color.Black.copy(alpha = 0.48f))

                    // 取景框外沿高反差描边 (1.5.dp)
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.90f),
                        topLeft = Offset(vpLeft, vpTop),
                        size = Size(cropWidth, cropHeight),
                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
                        style = Stroke(width = 1.5.dp.toPx())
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
