package com.example.wxxx

import android.icu.util.ChineseCalendar
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// =========================================================================================
// 🎨 [Aura 首页节日微绘彩蛋组件：AuraHolidayDoodle]
// - 仅在全年 25 个指定中西方节日当天显现，非节日完全不占位、不绘制任何节点
// - 跨天刷新：通过 ON_RESUME 监听并比对 daySignature（YYYYMMDD），跨零点返回前台自动重算节日
// - 120Hz 零分配：外层 Modifier.drawWithCache 按 size / isDarkTheme / HolidayType 预缓存 Brush 与 Stroke，
//   配合预复用 Path，确保帧内零临时对象分配；离开首页或被遮挡时由 isPaused 挂起无限动画。
// - 严格使用 java.util.Calendar + android.icu.util.ChineseCalendar，兼容 minSdk = 24
// =========================================================================================

enum class HolidayType {
    CHUXI,              // 除夕
    SPRING_FESTIVAL,    // 春节
    LANTERN_FESTIVAL,   // 元宵节
    DRAGON_BOAT,        // 端午节
    QIXI,               // 七夕节
    MID_AUTUMN,         // 中秋节
    DOUBLE_NINTH,       // 重阳节
    NEW_YEAR,           // 元旦
    VALENTINES,         // 情人节
    LABOR_DAY,          // 劳动节
    CHILDRENS_DAY,      // 儿童节
    NATIONAL_DAY,       // 国庆节
    HALLOWEEN,          // 万圣夜
    CHRISTMAS,          // 圣诞节
    LABA,               // 腊八节
    NORTHERN_XIAONIAN,  // 北方小年
    SOUTHERN_XIAONIAN,  // 南方小年
    ARBOR_DAY,          // 植树节
    APRIL_FOOLS,        // 愚人节
    QINGMING,           // 清明节
    MOTHERS_DAY,        // 母亲节
    FATHERS_DAY,        // 父亲节
    ZHONGYUAN,          // 中元节
    TEACHERS_DAY,       // 教师节
    THANKSGIVING        // 感恩节
}

data class HolidayInfo(
    val type: HolidayType,
    val blessing: String
)

/**
 * 寿星二十四节气太阳黄经公式计算指定公历年份的清明节日期（4 月 4 日或 4 月 5 日）。
 */
private fun getQingmingDay(year: Int): Int {
    val y = year % 100
    val c = if (year >= 2000) 4.81 else 5.59
    return (y * 0.2422 + c).toInt() - (y / 4)
}

/**
 * 解析指定时刻对应的节日信息；非节日返回 null。
 * 优先级：非闰月农历节日 -> 公历 / 节气 / 动态星期节日。
 */
fun resolveTodayHoliday(nowMillis: Long = System.currentTimeMillis()): HolidayInfo? {
    val cal = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        // 统一锚定至当日正午，防止跨零点加减天受夏令时边界干扰
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val chineseCal = ChineseCalendar().apply {
        timeInMillis = cal.timeInMillis
    }
    val isLeapMonth = chineseCal.get(ChineseCalendar.IS_LEAP_MONTH) != 0
    val lunarMonth = chineseCal.get(ChineseCalendar.MONTH) + 1 // 1..12
    val lunarDay = chineseCal.get(ChineseCalendar.DAY_OF_MONTH)

    // 除夕判断：次日为非闰月农历正月初一
    val tomorrowCal = (cal.clone() as Calendar).apply {
        add(Calendar.DAY_OF_YEAR, 1)
    }
    val tomorrowChinese = ChineseCalendar().apply {
        timeInMillis = tomorrowCal.timeInMillis
    }
    val isTomorrowSpringFestival =
        tomorrowChinese.get(ChineseCalendar.IS_LEAP_MONTH) == 0 &&
            tomorrowChinese.get(ChineseCalendar.MONTH) == 0 &&
            tomorrowChinese.get(ChineseCalendar.DAY_OF_MONTH) == 1

    if (isTomorrowSpringFestival) {
        return HolidayInfo(HolidayType.CHUXI, "除夕夜 · 岁末安暖，万事胜意")
    }

    if (!isLeapMonth) {
        when {
            lunarMonth == 1 && lunarDay == 1 ->
                return HolidayInfo(HolidayType.SPRING_FESTIVAL, "新春快乐 · 岁岁常欢愉，万事皆胜意")
            lunarMonth == 1 && lunarDay == 15 ->
                return HolidayInfo(HolidayType.LANTERN_FESTIVAL, "元宵喜乐 · 花灯映月，人月两团圆")
            lunarMonth == 5 && lunarDay == 5 ->
                return HolidayInfo(HolidayType.DRAGON_BOAT, "端午安康 · 艾叶清香，顺遂无忧")
            lunarMonth == 7 && lunarDay == 7 ->
                return HolidayInfo(HolidayType.QIXI, "七夕今宵 · 星河璀璨，浪漫常伴")
            lunarMonth == 7 && lunarDay == 15 ->
                return HolidayInfo(HolidayType.ZHONGYUAN, "中元寄思 · 河灯映水，岁安人安")
            lunarMonth == 8 && lunarDay == 15 ->
                return HolidayInfo(HolidayType.MID_AUTUMN, "中秋快乐 · 月光所至，皆是温柔")
            lunarMonth == 9 && lunarDay == 9 ->
                return HolidayInfo(HolidayType.DOUBLE_NINTH, "重阳安康 · 秋高气爽，岁岁平安")
            lunarMonth == 12 && lunarDay == 8 ->
                return HolidayInfo(HolidayType.LABA, "腊八安康 · 粥暖岁寒，万事周全")
            lunarMonth == 12 && lunarDay == 23 ->
                return HolidayInfo(HolidayType.NORTHERN_XIAONIAN, "北方小年 · 糖瓜甜糯，静候新春")
            lunarMonth == 12 && lunarDay == 24 ->
                return HolidayInfo(HolidayType.SOUTHERN_XIAONIAN, "南方小年 · 辞旧迎新，岁岁平安")
        }
    }

    val solarYear = cal.get(Calendar.YEAR)
    val solarMonth = cal.get(Calendar.MONTH) + 1 // 1..12
    val solarDay = cal.get(Calendar.DAY_OF_MONTH)
    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    val weekOfMonth = cal.get(Calendar.DAY_OF_WEEK_IN_MONTH)
    return when {
        solarMonth == 1 && solarDay == 1 ->
            HolidayInfo(HolidayType.NEW_YEAR, "元旦快乐 · 新岁序开，共赴山海")
        solarMonth == 2 && solarDay == 14 ->
            HolidayInfo(HolidayType.VALENTINES, "情人节快乐 · 浪漫常伴左右")
        solarMonth == 3 && solarDay == 12 ->
            HolidayInfo(HolidayType.ARBOR_DAY, "植树节 · 种下春意，静待绿荫成林")
        solarMonth == 4 && solarDay == 1 ->
            HolidayInfo(HolidayType.APRIL_FOOLS, "愚人节 · 保持幽默，快乐整天不打烊")
        solarMonth == 4 && solarDay == getQingmingDay(solarYear) ->
            HolidayInfo(HolidayType.QINGMING, "清明时节 · 细雨润春，万物清明")
        solarMonth == 5 && solarDay == 1 ->
            HolidayInfo(HolidayType.LABOR_DAY, "五一快乐 · 致敬每一份热爱与闪耀")
        solarMonth == 5 && dayOfWeek == Calendar.SUNDAY && weekOfMonth == 2 ->
            HolidayInfo(HolidayType.MOTHERS_DAY, "母亲节快乐 · 愿时光温柔待她")
        solarMonth == 6 && solarDay == 1 ->
            HolidayInfo(HolidayType.CHILDRENS_DAY, "六一快乐 · 愿你永远保持童心与好奇")
        solarMonth == 6 && dayOfWeek == Calendar.SUNDAY && weekOfMonth == 3 ->
            HolidayInfo(HolidayType.FATHERS_DAY, "父亲节快乐 · 感谢沉默如山的守护")
        solarMonth == 9 && solarDay == 10 ->
            HolidayInfo(HolidayType.TEACHERS_DAY, "教师节快乐 · 桃李芬芳，感念师恩")
        solarMonth == 10 && solarDay == 1 ->
            HolidayInfo(HolidayType.NATIONAL_DAY, "国庆快乐 · 山河锦绣，国泰民安")
        solarMonth == 10 && solarDay == 31 ->
            HolidayInfo(HolidayType.HALLOWEEN, "万圣奇遇 · 今夜快乐无限")
        solarMonth == 11 && dayOfWeek == Calendar.THURSDAY && weekOfMonth == 4 ->
            HolidayInfo(HolidayType.THANKSGIVING, "感恩节快乐 · 感谢相遇，心怀暖阳")
        solarMonth == 12 && solarDay == 25 ->
            HolidayInfo(HolidayType.CHRISTMAS, "圣诞快乐 · 愿冬日惊喜如期而至")
        else -> null
    }
}

private fun currentDaySignature(): Int {
    val cal = Calendar.getInstance()
    return cal.get(Calendar.YEAR) * 10000 +
        (cal.get(Calendar.MONTH) + 1) * 100 +
        cal.get(Calendar.DAY_OF_MONTH)
}

/**
 * 首页主问候语右侧的「节日微绘彩蛋」。
 * 非节日当天直接 return，不占位、不创建任何布局节点。
 */
@Composable
fun AuraHolidayDoodle(
    isDarkTheme: Boolean,
    showBlessing: Boolean,
    onShowBlessingChange: (Boolean) -> Unit,
    isPaused: Boolean = false,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var daySignature by remember { mutableIntStateOf(currentDaySignature()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val latest = currentDaySignature()
                if (latest != daySignature) {
                    daySignature = latest
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val holiday = remember(daySignature) { resolveTodayHoliday() }
    if (holiday == null) {
        if (showBlessing) {
            LaunchedEffect(Unit) {
                onShowBlessingChange(false)
            }
        }
        return
    }

    val tapScale = remember { Animatable(1f) }
    var tapTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(tapTrigger) {
        if (tapTrigger > 0) {
            onShowBlessingChange(true)
            launch {
                tapScale.snapTo(1f)
                tapScale.animateTo(
                    targetValue = 1.12f,
                    animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing)
                )
                tapScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            delay(3000L)
            onShowBlessingChange(false)
        }
    }

    // 120Hz 微氛围循环动画（切至其他 Tab 或遮挡时由 isPaused 挂起，零后台帧空转）
    val ambientPhase by if (!isPaused) {
        val infiniteTransition = rememberInfiniteTransition(label = "holiday_doodle_ambient")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ambient_phase"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }
    val swayFactor by if (!isPaused) {
        val infiniteTransition = rememberInfiniteTransition(label = "holiday_doodle_sway")
        infiniteTransition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "sway_factor"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    // 预复用 Path 与虚线效果，杜绝帧内分配
    val workPathA = remember { Path() }
    val workPathB = remember { Path() }
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(8f, 7f), 0f) }
    val currentDarkTheme by rememberUpdatedState(isDarkTheme)
    val currentHolidayType by rememberUpdatedState(holiday.type)

    val pillBg = if (isDarkTheme) {
        Color(0xFF1E293B).copy(alpha = 0.86f)
    } else {
        Color.White.copy(alpha = 0.88f)
    }
    val pillBorder = if (isDarkTheme) {
        Color.White.copy(alpha = 0.14f)
    } else {
        Color(0xFF0F172A).copy(alpha = 0.08f)
    }
    val pillTextColor = if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFF334155)

    Box(
        modifier = modifier.height(46.dp),
        contentAlignment = Alignment.CenterEnd
    ) {
        Spacer(
            modifier = Modifier
                .size(width = 156.dp, height = 46.dp)
                .align(Alignment.CenterEnd)
                .graphicsLayer {
                    scaleX = tapScale.value
                    scaleY = tapScale.value
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    tapTrigger++
                }
                .drawWithCache {
                    val dark = currentDarkTheme
                    val type = currentHolidayType
                    val cache = buildHolidayDoodleCache(
                        w = size.width,
                        h = size.height,
                        isDarkTheme = dark,
                        type = type,
                        dashEffect = dashEffect
                    )
                    onDrawBehind {
                        drawHolidayScene(
                            type = type,
                            isDarkTheme = dark,
                            phase = ambientPhase,
                            sway = swayFactor,
                            pathA = workPathA,
                            pathB = workPathB,
                            cache = cache
                        )
                    }
                }
        )

        // 轻触后抽屉式滑入左侧祝福胶囊，避开右侧主图标区并释放完整横向空间
        androidx.compose.animation.AnimatedVisibility(
            visible = showBlessing,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(end = 68.dp),
            enter = fadeIn(tween(280, delayMillis = 60)) +
                slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { it / 3 },
            exit = fadeOut(tween(200)) +
                slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 3 }
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(pillBg)
                    .border(width = 0.75.dp, color = pillBorder, shape = RoundedCornerShape(999.dp))
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text(
                    text = holiday.blessing,
                    color = pillTextColor,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

private class HolidayDoodleCache(
    val stroke0_9: Stroke,
    val stroke1_0: Stroke,
    val stroke1_1Round: Stroke,
    val stroke1_2: Stroke,
    val stroke1_3Round: Stroke,
    val stroke1_4Dash: Stroke,
    val stroke1_5Round: Stroke,
    val stroke1_6Round: Stroke,
    val stroke1_8: Stroke,
    val stroke1_8Round: Stroke,
    val stroke2_4Round: Stroke,
    val stroke2_6Round: Stroke,
    val rainbowColors: List<Color>,
    val primaryBrush: Brush? = null,
    val secondaryBrush: Brush? = null,
    val tertiaryBrush: Brush? = null,
    val tierBrushes: Array<Brush>? = null
)

private fun androidx.compose.ui.unit.Density.buildHolidayDoodleCache(
    w: Float,
    h: Float,
    isDarkTheme: Boolean,
    type: HolidayType,
    dashEffect: PathEffect
): HolidayDoodleCache {
    val s09 = Stroke(width = 0.9.dp.toPx())
    val s10 = Stroke(width = 1.dp.toPx())
    val s11 = Stroke(width = 1.1.dp.toPx(), cap = StrokeCap.Round)
    val s12 = Stroke(width = 1.2.dp.toPx())
    val s13 = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round)
    val s14Dash = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round, pathEffect = dashEffect)
    val s15 = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
    val s16 = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
    val s18 = Stroke(width = 1.8.dp.toPx())
    val s18R = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
    val s24 = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
    val s26 = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
    val rainbow = listOf(
        Color(0xFFFB7185),
        Color(0xFFFBBF24),
        Color(0xFF34D399),
        Color(0xFF38BDF8)
    )

    var pBrush: Brush? = null
    var sBrush: Brush? = null
    var tBrush: Brush? = null
    var tiers: Array<Brush>? = null

    when (type) {
        HolidayType.CHUXI,
        HolidayType.SPRING_FESTIVAL -> {
            val gold = Color(0xFFFBBF24)
            val burstCenter = Offset(w * 0.44f, h * 0.40f)
            pBrush = Brush.radialGradient(
                colors = listOf(gold.copy(alpha = if (isDarkTheme) 0.34f else 0.24f), Color.Transparent),
                center = burstCenter,
                radius = h * 0.46f
            )
            // 灯笼原点局部渐变：绘制时 translate 至灯笼中心
            sBrush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF9F43).copy(alpha = 0.28f), Color.Transparent),
                center = Offset.Zero,
                radius = 20.dp.toPx() * 0.95f
            )
            tBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFF5A4E), Color(0xFFDC2626))
            )
        }
        HolidayType.LANTERN_FESTIVAL -> {
            val moonColor = if (isDarkTheme) Color(0xFFFDE68A) else Color(0xFFF59E0B)
            val gold = Color(0xFFFCD34D)
            val mx = w * 0.58f
            val my = h * 0.36f
            val mr = 9.dp.toPx()
            val r = 11.5.dp.toPx()
            pBrush = Brush.radialGradient(
                colors = listOf(moonColor.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(mx, my),
                radius = mr * 1.8f
            )
            sBrush = Brush.radialGradient(
                colors = listOf(gold.copy(alpha = 0.35f), Color.Transparent),
                center = Offset.Zero,
                radius = r * 1.65f
            )
            tBrush = Brush.radialGradient(
                colors = listOf(Color(0xFFFEF08A), Color(0xFFFF8A5B), Color(0xFFEA580C)),
                center = Offset(-r * 0.25f, -r * 0.25f),
                radius = r * 1.25f
            )
        }
        HolidayType.MID_AUTUMN -> {
            val moonCenter = Offset(w * 0.80f, h * 0.46f)
            val moonR = 16.5.dp.toPx()
            pBrush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFDE68A).copy(alpha = if (isDarkTheme) 0.36f else 0.45f),
                    Color.Transparent
                ),
                center = moonCenter,
                radius = moonR * 1.75f
            )
            sBrush = Brush.linearGradient(
                colors = listOf(Color(0xFFFEF3C7), Color(0xFFFCD34D)),
                start = Offset(moonCenter.x - moonR, moonCenter.y - moonR),
                end = Offset(moonCenter.x + moonR, moonCenter.y + moonR)
            )
        }
        HolidayType.DRAGON_BOAT -> {
            val r = 14.dp.toPx()
            pBrush = Brush.linearGradient(
                colors = listOf(Color(0xFF34D399), Color(0xFF059669)),
                start = Offset(-r, -r),
                end = Offset(r, r)
            )
        }
        HolidayType.QIXI,
        HolidayType.VALENTINES -> {
            val pink = Color(0xFFFB7185)
            val rose = Color(0xFFF43F5E)
            val purple = Color(0xFFC084FC)
            val violet = Color(0xFFA855F7)
            val glowColor = if (isDarkTheme) purple else pink
            pBrush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * 0.77f, h * 0.50f),
                radius = 28.dp.toPx()
            )
            sBrush = Brush.linearGradient(listOf(purple, violet))
            tBrush = Brush.linearGradient(listOf(Color(0xFFFDA4AF), pink, rose))
        }
        HolidayType.NATIONAL_DAY -> {
            val crimson = Color(0xFFEF4444)
            val gold = Color(0xFFFBBF24)
            pBrush = Brush.horizontalGradient(listOf(crimson.copy(alpha = 0.25f), crimson, gold))
            sBrush = Brush.horizontalGradient(listOf(gold.copy(alpha = 0.2f), gold, crimson))
            tBrush = Brush.radialGradient(
                colors = listOf(gold.copy(alpha = if (isDarkTheme) 0.35f else 0.25f), Color.Transparent),
                center = Offset.Zero,
                radius = 13.dp.toPx() * 1.2f
            )
        }
        HolidayType.NEW_YEAR -> {
            val champagne = Color(0xFFFBBF24)
            val skyBlue = Color(0xFF38BDF8)
            pBrush = Brush.radialGradient(
                colors = listOf(skyBlue.copy(alpha = if (isDarkTheme) 0.35f else 0.25f), Color.Transparent),
                center = Offset.Zero,
                radius = 14.5.dp.toPx() * 1.2f
            )
            sBrush = Brush.radialGradient(
                colors = listOf(champagne.copy(alpha = if (isDarkTheme) 0.35f else 0.25f), Color.Transparent),
                center = Offset.Zero,
                radius = 10.dp.toPx() * 1.2f
            )
        }
        HolidayType.CHRISTMAS -> {
            val pineTop = Color(0xFF34D399)
            val pineBot = Color(0xFF047857)
            val gold = Color(0xFFFBBF24)
            val cx = w * 0.80f
            val starCenter = Offset(cx, 6.5.dp.toPx())
            tiers = Array(3) { tier ->
                val topY = (19f - tier * 6f).dp.toPx()
                val botY = (39f - tier * 7.5f).dp.toPx()
                Brush.verticalGradient(listOf(pineTop, pineBot), startY = topY, endY = botY)
            }
            pBrush = Brush.radialGradient(
                colors = listOf(gold.copy(alpha = 0.42f), Color.Transparent),
                center = starCenter,
                radius = 8.dp.toPx()
            )
        }
        HolidayType.HALLOWEEN -> {
            val px = w * 0.84f
            val py = h * 0.58f
            val ph = 18.dp.toPx()
            pBrush = Brush.verticalGradient(
                listOf(Color(0xFFFB923C), Color(0xFFEA580C)),
                startY = py - ph * 0.5f,
                endY = py + ph * 0.5f
            )
        }
        HolidayType.LABOR_DAY -> {
            val sunColor = Color(0xFFFBBF24)
            val sunCenter = Offset(w * 0.85f, h * 0.34f)
            pBrush = Brush.radialGradient(
                colors = listOf(sunColor.copy(alpha = if (isDarkTheme) 0.35f else 0.40f), Color.Transparent),
                center = sunCenter,
                radius = 18.dp.toPx()
            )
            sBrush = Brush.linearGradient(listOf(Color(0xFFFDE047), Color(0xFFD97706)))
        }
        HolidayType.DOUBLE_NINTH -> {
            val sunColor = Color(0xFFF59E0B)
            val sunCenter = Offset(w * 0.64f, h * 0.38f)
            pBrush = Brush.radialGradient(
                colors = listOf(sunColor.copy(alpha = if (isDarkTheme) 0.30f else 0.32f), Color.Transparent),
                center = sunCenter,
                radius = 17.dp.toPx()
            )
            sBrush = Brush.verticalGradient(listOf(Color(0xFFFBBF24), Color(0xFFEA580C)))
        }
        HolidayType.LABA -> {
            val by = h * 0.60f
            val bowlH = 14.5.dp.toPx()
            pBrush = Brush.verticalGradient(
                listOf(Color(0xFFD97706), Color(0xFF9A3412)),
                startY = by,
                endY = by + bowlH
            )
        }
        HolidayType.NORTHERN_XIAONIAN -> {
            val gold = Color(0xFFFBBF24)
            val crimson = Color(0xFFEF4444)
            val paperCutCenter = Offset(w * 0.85f, h * 0.44f)
            pBrush = Brush.radialGradient(
                colors = listOf(gold.copy(alpha = if (isDarkTheme) 0.28f else 0.22f), Color.Transparent),
                center = paperCutCenter,
                radius = 18.dp.toPx()
            )
            sBrush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF6B6B), crimson, Color(0xFFB91C1C)),
                center = Offset(-1.dp.toPx(), -1.dp.toPx()),
                radius = 4.6.dp.toPx()
            )
            tBrush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B)))
        }
        HolidayType.SOUTHERN_XIAONIAN -> {
            pBrush = Brush.verticalGradient(listOf(Color(0xFF6EE7B7), Color(0xFF10B981)))
            sBrush = Brush.linearGradient(listOf(Color(0xFFFF7849), Color(0xFFEF4444)))
        }
        HolidayType.ARBOR_DAY -> {
            val sunColor = Color(0xFFFBBF24)
            val leafDark = Color(0xFF16A34A)
            val sunCenter = Offset(w * 0.88f, h * 0.26f)
            pBrush = Brush.radialGradient(
                colors = listOf(sunColor.copy(alpha = if (isDarkTheme) 0.34f else 0.42f), Color.Transparent),
                center = sunCenter,
                radius = 18.dp.toPx()
            )
            sBrush = Brush.linearGradient(listOf(Color(0xFF4ADE80), leafDark))
            tBrush = Brush.linearGradient(listOf(Color(0xFF86EFAC), leafDark))
        }
        HolidayType.APRIL_FOOLS -> {
            pBrush = Brush.horizontalGradient(listOf(Color(0xFFEF4444), Color(0xFF3B82F6)))
        }
        HolidayType.QINGMING -> {
            val qingtuanDark = Color(0xFF15803D)
            pBrush = Brush.verticalGradient(listOf(Color(0xFF4ADE80), qingtuanDark))
            sBrush = Brush.verticalGradient(listOf(Color(0xFF86EFAC), qingtuanDark))
        }
        HolidayType.MOTHERS_DAY -> {
            val pinkLight = Color(0xFFFBCFE8)
            val pinkMid = Color(0xFFF472B6)
            val pinkDeep = Color(0xFFDB2777)
            pBrush = Brush.verticalGradient(listOf(pinkLight, pinkMid))
            sBrush = Brush.verticalGradient(listOf(pinkMid, pinkDeep))
        }
        HolidayType.FATHERS_DAY -> {
            val navy = if (isDarkTheme) Color(0xFF3B82F6) else Color(0xFF1E3A8A)
            val navyDeep = if (isDarkTheme) Color(0xFF1D4ED8) else Color(0xFF0F172A)
            val cupColor = Color(0xFFB45309)
            pBrush = Brush.verticalGradient(listOf(navy, navyDeep))
            sBrush = Brush.verticalGradient(listOf(Color(0xFFD97706), cupColor))
        }
        HolidayType.ZHONGYUAN -> {
            pBrush = Brush.radialGradient(
                colors = listOf(Color(0xFFFDE047).copy(alpha = 0.36f), Color.Transparent),
                center = Offset.Zero,
                radius = 11.5.dp.toPx() * 1.1f
            )
            sBrush = Brush.verticalGradient(listOf(Color(0xFFFDA4AF), Color(0xFFFB923C)))
        }
        HolidayType.TEACHERS_DAY -> {
            pBrush = Brush.radialGradient(
                colors = listOf(Color(0xFFFCA5A5), Color(0xFFEF4444), Color(0xFFB91C1C)),
                center = Offset(-2.dp.toPx(), -2.dp.toPx()),
                radius = 9.dp.toPx()
            )
        }
        HolidayType.THANKSGIVING -> {
            val sunColor = Color(0xFFFBBF24)
            val sunCenter = Offset(w * 0.80f, h * 0.34f)
            pBrush = Brush.radialGradient(
                colors = listOf(sunColor.copy(alpha = if (isDarkTheme) 0.30f else 0.36f), Color.Transparent),
                center = sunCenter,
                radius = 20.dp.toPx()
            )
            sBrush = Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFF92400E)))
            tBrush = Brush.verticalGradient(listOf(Color(0xFFFB923C), Color(0xFFEA580C)))
            tiers = arrayOf(Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFFB91C1C))))
        }
        else -> Unit
    }

    return HolidayDoodleCache(
        stroke0_9 = s09,
        stroke1_0 = s10,
        stroke1_1Round = s11,
        stroke1_2 = s12,
        stroke1_3Round = s13,
        stroke1_4Dash = s14Dash,
        stroke1_5Round = s15,
        stroke1_6Round = s16,
        stroke1_8 = s18,
        stroke1_8Round = s18R,
        stroke2_4Round = s24,
        stroke2_6Round = s26,
        rainbowColors = rainbow,
        primaryBrush = pBrush,
        secondaryBrush = sBrush,
        tertiaryBrush = tBrush,
        tierBrushes = tiers
    )
}

private fun DrawScope.drawHolidayScene(
    type: HolidayType,
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    pathA: Path,
    pathB: Path,
    cache: HolidayDoodleCache
) {
    when (type) {
        HolidayType.CHUXI,
        HolidayType.SPRING_FESTIVAL -> drawSpringLanternsScene(phase, sway, pathA, cache)
        HolidayType.LANTERN_FESTIVAL -> drawLanternMoonScene(isDarkTheme, phase, sway, pathA, cache)
        HolidayType.MID_AUTUMN -> drawMidAutumnScene(isDarkTheme, phase, sway, cache)
        HolidayType.DRAGON_BOAT -> drawDragonBoatScene(isDarkTheme, phase, sway, pathA, pathB, cache)
        HolidayType.QIXI,
        HolidayType.VALENTINES -> drawRomanticHeartsScene(isDarkTheme, phase, sway, pathA, pathB, cache)
        HolidayType.NATIONAL_DAY -> drawNationalDayScene(phase, sway, pathA, pathB, cache)
        HolidayType.CHRISTMAS -> drawChristmasScene(isDarkTheme, phase, sway, pathA, pathB, cache)
        HolidayType.HALLOWEEN -> drawHalloweenScene(isDarkTheme, phase, sway, pathA, pathB, cache)
        HolidayType.NEW_YEAR -> drawNewYearScene(phase, sway, cache)
        HolidayType.CHILDRENS_DAY -> drawChildrensDayScene(isDarkTheme, phase, sway, pathA, pathB, cache)
        HolidayType.LABOR_DAY -> drawLaborDayScene(phase, sway, cache)
        HolidayType.DOUBLE_NINTH -> drawDoubleNinthScene(phase, sway, pathA, cache)
        HolidayType.LABA -> drawLabaScene(isDarkTheme, phase, sway, pathA, cache)
        HolidayType.NORTHERN_XIAONIAN -> drawNorthernXiaonianScene(phase, sway, pathA, cache)
        HolidayType.SOUTHERN_XIAONIAN -> drawSouthernXiaonianScene(isDarkTheme, phase, sway, pathA, cache)
        HolidayType.ARBOR_DAY -> drawArborDayScene(isDarkTheme, phase, sway, pathA, pathB, cache)
        HolidayType.APRIL_FOOLS -> drawAprilFoolsScene(isDarkTheme, phase, sway, pathA, pathB, cache)
        HolidayType.QINGMING -> drawQingmingScene(isDarkTheme, phase, sway, pathA, pathB, cache)
        HolidayType.MOTHERS_DAY -> drawMothersDayScene(isDarkTheme, phase, sway, pathA, pathB, cache)
        HolidayType.FATHERS_DAY -> drawFathersDayScene(isDarkTheme, phase, sway, pathA, pathB, cache)
        HolidayType.ZHONGYUAN -> drawZhongyuanScene(isDarkTheme, phase, sway, pathA, pathB, cache)
        HolidayType.TEACHERS_DAY -> drawTeachersDayScene(isDarkTheme, phase, sway, pathA, pathB, cache)
        HolidayType.THANKSGIVING -> drawThanksgivingScene(phase, sway, pathA, pathB, cache)
    }
}

private fun DrawScope.drawSpringLanternsScene(
    phase: Float,
    sway: Float,
    path: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val gold = Color(0xFFFBBF24)

    // 暖金烟花微光与金箔星点
    val burstPulse = 0.45f + 0.55f * sin(phase * 2f * PI.toFloat())
    val burstCenter = Offset(w * 0.44f, h * 0.40f)
    cache.primaryBrush?.let { brush ->
        drawCircle(
            brush = brush,
            center = burstCenter,
            radius = h * 0.46f
        )
    }
    for (k in 0 until 6) {
        val ang = k * (PI.toFloat() / 3f) + phase * 0.5f
        val r1 = h * 0.10f
        val r2 = h * (0.20f + 0.08f * burstPulse)
        drawLine(
            color = gold.copy(alpha = 0.72f),
            start = Offset(burstCenter.x + cos(ang) * r1, burstCenter.y + sin(ang) * r1),
            end = Offset(burstCenter.x + cos(ang) * r2, burstCenter.y + sin(ang) * r2),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // 漂浮金箔微粒
    for (i in 0 until 5) {
        val t = (phase + i * 0.2f) % 1f
        val px = w * (0.14f + i * 0.14f) + sin(t * 2f * PI.toFloat()) * 4.dp.toPx()
        val py = h * (0.85f - t * 0.7f)
        val alpha = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.75f
        drawCircle(color = gold.copy(alpha = alpha), radius = (1.5f + (i % 2) * 0.7f).dp.toPx(), center = Offset(px, py))
    }

    // 双盏红金灯笼轻摆（±4° 缓动）
    drawSingleLantern(
        pivot = Offset(w * 0.74f, 2.dp.toPx()),
        bodyW = 20.dp.toPx(),
        bodyH = 18.dp.toPx(),
        cordLen = 5.dp.toPx(),
        angleDeg = sway * 4f,
        gold = gold,
        path = path,
        cache = cache
    )
    drawSingleLantern(
        pivot = Offset(w * 0.90f, 1.dp.toPx()),
        bodyW = 16.dp.toPx(),
        bodyH = 14.5.dp.toPx(),
        cordLen = 8.dp.toPx(),
        angleDeg = -sway * 3.4f,
        gold = gold,
        path = path,
        cache = cache
    )
}

private fun DrawScope.drawSingleLantern(
    pivot: Offset,
    bodyW: Float,
    bodyH: Float,
    cordLen: Float,
    angleDeg: Float,
    gold: Color,
    path: Path,
    cache: HolidayDoodleCache
) {
    withTransform({ rotate(degrees = angleDeg, pivot = pivot) }) {
        val topY = pivot.y + cordLen
        drawLine(
            color = gold,
            start = pivot,
            end = Offset(pivot.x, topY),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )
        // 暖光晕（复用原点渐变）
        val center = Offset(pivot.x, topY + bodyH * 0.5f)
        cache.secondaryBrush?.let { glowBrush ->
            translate(left = center.x, top = center.y) {
                drawCircle(
                    brush = glowBrush,
                    center = Offset.Zero,
                    radius = bodyW * 0.95f
                )
            }
        }
        // 灯笼主体
        cache.tertiaryBrush?.let { bodyBrush ->
            drawRoundRect(
                brush = bodyBrush,
                topLeft = Offset(pivot.x - bodyW * 0.5f, topY),
                size = Size(bodyW, bodyH),
                cornerRadius = CornerRadius(bodyW * 0.42f, bodyH * 0.48f)
            )
        }
        // 内部柔光椭圆筋线
        drawOval(
            color = gold.copy(alpha = 0.45f),
            topLeft = Offset(pivot.x - bodyW * 0.23f, topY + 1.dp.toPx()),
            size = Size(bodyW * 0.46f, bodyH - 2.dp.toPx()),
            style = cache.stroke0_9
        )
        // 上下金帽
        val capW = bodyW * 0.52f
        val capH = 2.4.dp.toPx()
        drawRoundRect(
            color = gold,
            topLeft = Offset(pivot.x - capW * 0.5f, topY - capH * 0.4f),
            size = Size(capW, capH),
            cornerRadius = CornerRadius(capH * 0.5f)
        )
        drawRoundRect(
            color = gold,
            topLeft = Offset(pivot.x - capW * 0.5f, topY + bodyH - capH * 0.6f),
            size = Size(capW, capH),
            cornerRadius = CornerRadius(capH * 0.5f)
        )
        // 金色流苏
        val tasselTop = topY + bodyH + capH * 0.4f
        val tasselLen = 7.dp.toPx()
        path.reset()
        path.moveTo(pivot.x, tasselTop)
        path.lineTo(pivot.x - 2.2.dp.toPx(), tasselTop + tasselLen)
        path.moveTo(pivot.x, tasselTop)
        path.lineTo(pivot.x, tasselTop + tasselLen + 1.5.dp.toPx())
        path.moveTo(pivot.x, tasselTop)
        path.lineTo(pivot.x + 2.2.dp.toPx(), tasselTop + tasselLen)
        drawPath(path, color = gold, style = cache.stroke1_1Round)
    }
}

private fun DrawScope.drawLanternMoonScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    path: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val moonColor = if (isDarkTheme) Color(0xFFFDE68A) else Color(0xFFF59E0B)
    val gold = Color(0xFFFCD34D)

    // 弯月（双贝塞尔弧构成月牙，零对象分配）
    val mx = w * 0.58f
    val my = h * 0.36f
    val mr = 9.dp.toPx()
    cache.primaryBrush?.let { moonGlow ->
        drawCircle(
            brush = moonGlow,
            center = Offset(mx, my),
            radius = mr * 1.8f
        )
    }
    path.reset()
    path.moveTo(mx + mr * 0.25f, my - mr * 0.92f)
    path.cubicTo(
        mx - mr * 1.15f, my - mr * 0.72f,
        mx - mr * 1.10f, my + mr * 0.88f,
        mx + mr * 0.48f, my + mr * 0.86f
    )
    path.cubicTo(
        mx - mr * 0.42f, my + mr * 0.55f,
        mx - mr * 0.45f, my - mr * 0.55f,
        mx + mr * 0.25f, my - mr * 0.92f
    )
    path.close()
    drawPath(path, color = moonColor)

    // 浮游暖光斑
    for (i in 0 until 6) {
        val t = (phase + i * 0.17f) % 1f
        val ox = w * (0.12f + i * 0.12f) + cos(t * 2f * PI.toFloat() + i) * 3.dp.toPx()
        val oy = h * (0.82f - t * 0.66f)
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.65f
        drawCircle(
            color = (if (i % 2 == 0) gold else Color(0xFFFDBA74)).copy(alpha = a),
            radius = (1.8f + (i % 3) * 0.6f).dp.toPx(),
            center = Offset(ox, oy)
        )
    }

    // 主暖光圆花灯
    val pivot = Offset(w * 0.84f, 1.dp.toPx())
    val bobY = sway * 1.5.dp.toPx()
    withTransform({
        translate(top = bobY)
        rotate(degrees = sway * 3.5f, pivot = pivot)
    }) {
        val cx = pivot.x
        val cy = pivot.y + 16.dp.toPx()
        val r = 11.5.dp.toPx()
        drawLine(color = gold, start = pivot, end = Offset(cx, cy - r), strokeWidth = 1.3.dp.toPx())
        translate(left = cx, top = cy) {
            cache.secondaryBrush?.let { glowBrush ->
                drawCircle(
                    brush = glowBrush,
                    center = Offset.Zero,
                    radius = r * 1.65f
                )
            }
            cache.tertiaryBrush?.let { bodyBrush ->
                drawCircle(
                    brush = bodyBrush,
                    center = Offset.Zero,
                    radius = r
                )
            }
        }
        drawOval(
            color = gold.copy(alpha = 0.55f),
            topLeft = Offset(cx - r * 0.45f, cy - r + 1.dp.toPx()),
            size = Size(r * 0.9f, r * 2f - 2.dp.toPx()),
            style = cache.stroke0_9
        )
        drawRoundRect(
            color = gold,
            topLeft = Offset(cx - 4.5.dp.toPx(), cy - r - 1.5.dp.toPx()),
            size = Size(9.dp.toPx(), 2.4.dp.toPx()),
            cornerRadius = CornerRadius(1.2.dp.toPx())
        )
        drawRoundRect(
            color = gold,
            topLeft = Offset(cx - 4.dp.toPx(), cy + r - 1.dp.toPx()),
            size = Size(8.dp.toPx(), 2.4.dp.toPx()),
            cornerRadius = CornerRadius(1.2.dp.toPx())
        )
        drawLine(
            color = Color(0xFFFB7185),
            start = Offset(cx, cy + r + 1.4.dp.toPx()),
            end = Offset(cx, cy + r + 8.5.dp.toPx()),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawMidAutumnScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val moonCenter = Offset(w * 0.80f, h * 0.46f)
    val moonR = 16.5.dp.toPx()

    // 柔光满月光晕 + 月盘
    cache.primaryBrush?.let { glow ->
        drawCircle(
            brush = glow,
            center = moonCenter,
            radius = moonR * 1.75f
        )
    }
    cache.secondaryBrush?.let { disk ->
        drawCircle(
            brush = disk,
            center = moonCenter,
            radius = moonR
        )
    }

    // 玉兔剪影（身 + 头 + 双长耳 + 小尾巴）
    val rabbitColor = if (isDarkTheme) Color(0xFF334155).copy(alpha = 0.86f) else Color(0xFFB45309).copy(alpha = 0.72f)
    val rx = moonCenter.x + 2.dp.toPx()
    val ry = moonCenter.y + 4.dp.toPx() + sway * 0.5.dp.toPx()
    drawOval(
        color = rabbitColor,
        topLeft = Offset(rx - 5.5.dp.toPx(), ry - 3.5.dp.toPx()),
        size = Size(10.dp.toPx(), 7.dp.toPx())
    )
    drawCircle(
        color = rabbitColor,
        radius = 3.2.dp.toPx(),
        center = Offset(rx - 4.2.dp.toPx(), ry - 3.6.dp.toPx())
    )
    // 兔耳
    drawOval(
        color = rabbitColor,
        topLeft = Offset(rx - 6.dp.toPx(), ry - 10.5.dp.toPx()),
        size = Size(2.4.dp.toPx(), 6.dp.toPx())
    )
    drawOval(
        color = rabbitColor,
        topLeft = Offset(rx - 3.8.dp.toPx(), ry - 10.dp.toPx()),
        size = Size(2.3.dp.toPx(), 5.5.dp.toPx())
    )
    drawCircle(color = rabbitColor, radius = 1.6.dp.toPx(), center = Offset(rx + 4.8.dp.toPx(), ry - 0.5.dp.toPx()))

    // 流动云朵
    val cloudColor = if (isDarkTheme) Color(0xFFCBD5E1).copy(alpha = 0.32f) else Color.White.copy(alpha = 0.88f)
    val cloudShift = sin(phase * 2f * PI.toFloat()) * 6.dp.toPx()
    drawSoftCloud(Offset(w * 0.58f + cloudShift, h * 0.74f), 14.dp.toPx(), cloudColor)
    drawSoftCloud(Offset(w * 0.90f - cloudShift * 0.7f, h * 0.25f), 10.dp.toPx(), cloudColor.copy(alpha = cloudColor.alpha * 0.85f))

    // 金桂漂浮微粒
    val osmanthus = Color(0xFFF59E0B)
    for (i in 0 until 6) {
        val t = (phase + i * 0.165f) % 1f
        val gx = w * (0.12f + i * 0.11f) + sin(t * 2f * PI.toFloat() + i) * 4.dp.toPx()
        val gy = h * (0.15f + t * 0.74f)
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.82f
        drawCircle(color = osmanthus.copy(alpha = a), radius = (1.5f + (i % 2) * 0.6f).dp.toPx(), center = Offset(gx, gy))
    }
}

private fun DrawScope.drawSoftCloud(center: Offset, width: Float, color: Color) {
    val r1 = width * 0.30f
    val r2 = width * 0.24f
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x - width * 0.5f, center.y - r2 * 0.55f),
        size = Size(width, r2 * 1.25f),
        cornerRadius = CornerRadius(r2 * 0.6f)
    )
    drawCircle(color = color, radius = r1, center = Offset(center.x - width * 0.08f, center.y - r1 * 0.35f))
    drawCircle(color = color, radius = r2, center = Offset(center.x + width * 0.24f, center.y - r2 * 0.2f))
}

private fun DrawScope.drawDragonBoatScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    pathA: Path,
    pathB: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val rippleColor = if (isDarkTheme) Color(0xFF38BDF8) else Color(0xFF0EA5E9)
    val leafLight = Color(0xFF34D399)
    val goldCord = Color(0xFFFBBF24)

    // 碧波涟漪
    for (row in 0 until 2) {
        val ry = h * (0.74f + row * 0.13f)
        val shift = sin(phase * 2f * PI.toFloat() + row * 1.2f) * 4.dp.toPx()
        pathA.reset()
        val startX = w * (0.50f + row * 0.08f) + shift
        val seg = 11.dp.toPx()
        pathA.moveTo(startX, ry)
        pathA.quadraticTo(startX + seg * 0.5f, ry - 2.5.dp.toPx(), startX + seg, ry)
        pathA.quadraticTo(startX + seg * 1.5f, ry + 2.5.dp.toPx(), startX + seg * 2f, ry)
        pathA.quadraticTo(startX + seg * 2.5f, ry - 2.5.dp.toPx(), startX + seg * 3f, ry)
        drawPath(
            path = pathA,
            color = rippleColor.copy(alpha = 0.55f - row * 0.18f),
            style = cache.stroke1_6Round
        )
    }

    // 青翠粽子主体 + 金丝结
    val zx = w * 0.78f
    val zy = h * 0.45f + sway * 1.2.dp.toPx()
    val r = 14.dp.toPx()
    withTransform({
        translate(left = zx, top = zy)
        rotate(degrees = sway * 3f, pivot = Offset.Zero)
    }) {
        pathA.reset()
        pathA.moveTo(0f, -r)
        pathA.quadraticTo(r * 0.9f, -r * 0.15f, r * 0.95f, r * 0.65f)
        pathA.quadraticTo(0f, r * 0.92f, -r * 0.95f, r * 0.65f)
        pathA.quadraticTo(-r * 0.9f, -r * 0.15f, 0f, -r)
        pathA.close()
        cache.primaryBrush?.let { leafBrush ->
            drawPath(
                path = pathA,
                brush = leafBrush
            )
        }
        // 右侧叠叶层次
        pathB.reset()
        pathB.moveTo(0f, -r)
        pathB.quadraticTo(r * 0.9f, -r * 0.15f, r * 0.95f, r * 0.65f)
        pathB.quadraticTo(r * 0.25f, r * 0.35f, 0f, -r)
        pathB.close()
        drawPath(path = pathB, color = Color(0xFF047857).copy(alpha = 0.48f))

        // 金丝绳与结
        drawLine(
            color = goldCord,
            start = Offset(-r * 0.58f, r * 0.05f),
            end = Offset(r * 0.58f, r * 0.05f),
            strokeWidth = 1.7.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(color = goldCord, radius = 2.1.dp.toPx(), center = Offset(0f, r * 0.05f))
    }

    // 艾叶微粒
    for (i in 0 until 4) {
        val t = (phase + i * 0.25f) % 1f
        val lx = w * (0.20f + i * 0.13f)
        val ly = h * (0.20f + 0.55f * ((t + 0.3f) % 1f))
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.72f
        drawCircle(color = leafLight.copy(alpha = a), radius = 1.7.dp.toPx(), center = Offset(lx, ly))
    }
}

private fun DrawScope.drawRomanticHeartsScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    pathA: Path,
    pathB: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val pink = Color(0xFFFB7185)

    // 背景星河微光
    cache.primaryBrush?.let { glowBrush ->
        drawCircle(
            brush = glowBrush,
            center = Offset(w * 0.77f, h * 0.50f),
            radius = 28.dp.toPx()
        )
    }

    // 浅紫后层爱心
    val pCenter = Offset(w * 0.85f, h * 0.45f - sway * 1.2.dp.toPx())
    buildHeartPath(pathA, pCenter, 11.dp.toPx())
    withTransform({ rotate(degrees = 10f + sway * 2.5f, pivot = pCenter) }) {
        cache.secondaryBrush?.let { purpleBrush ->
            drawPath(
                path = pathA,
                brush = purpleBrush
            )
        }
    }

    // 柔粉前层爱心
    val rCenter = Offset(w * 0.71f, h * 0.52f + sway * 1.3.dp.toPx())
    buildHeartPath(pathB, rCenter, 13.dp.toPx())
    withTransform({ rotate(degrees = -10f - sway * 2f, pivot = rCenter) }) {
        cache.tertiaryBrush?.let { pinkBrush ->
            drawPath(
                path = pathB,
                brush = pinkBrush
            )
        }
    }

    // 漂浮星河星点
    val sparkleColor = if (isDarkTheme) Color(0xFFFDE68A) else Color(0xFFF59E0B)
    for (i in 0 until 6) {
        val t = (phase + i * 0.17f) % 1f
        val sx = w * (0.14f + i * 0.11f) + sin(t * 2f * PI.toFloat()) * 3.dp.toPx()
        val sy = h * (0.84f - t * 0.68f)
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.78f
        drawCircle(
            color = (if (i % 2 == 0) sparkleColor else pink).copy(alpha = a),
            radius = (1.5f + (i % 2) * 0.6f).dp.toPx(),
            center = Offset(sx, sy)
        )
    }
}

private fun buildHeartPath(path: Path, center: Offset, size: Float) {
    path.reset()
    val x = center.x
    val y = center.y
    path.moveTo(x, y + size * 0.72f)
    path.cubicTo(
        x - size * 1.15f, y + size * 0.05f,
        x - size * 0.95f, y - size * 0.85f,
        x, y - size * 0.30f
    )
    path.cubicTo(
        x + size * 0.95f, y - size * 0.85f,
        x + size * 1.15f, y + size * 0.05f,
        x, y + size * 0.72f
    )
    path.close()
}

private fun DrawScope.drawNationalDayScene(
    phase: Float,
    sway: Float,
    pathA: Path,
    pathB: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val crimson = Color(0xFFEF4444)
    val gold = Color(0xFFFBBF24)

    // 飘逸彩带弧线
    pathA.reset()
    pathA.moveTo(w * 0.44f, h * (0.72f + sway * 0.04f))
    pathA.cubicTo(
        w * 0.56f, h * 0.36f,
        w * 0.68f, h * 0.88f,
        w * 0.82f, h * 0.52f
    )
    cache.primaryBrush?.let { brushA ->
        drawPath(
            path = pathA,
            brush = brushA,
            style = cache.stroke2_6Round
        )
    }

    pathB.reset()
    pathB.moveTo(w * 0.48f, h * (0.84f - sway * 0.04f))
    pathB.cubicTo(
        w * 0.62f, h * 0.54f,
        w * 0.74f, h * 0.94f,
        w * 0.90f, h * 0.66f
    )
    cache.secondaryBrush?.let { brushB ->
        drawPath(
            path = pathB,
            brush = brushB,
            style = cache.stroke1_8Round
        )
    }

    // 红金礼花绽放（主 + 次）
    drawFireworkBurst(Offset(w * 0.82f, h * 0.34f), 13.dp.toPx(), (phase * 1.2f) % 1f, crimson, gold, cache.tertiaryBrush)
    drawFireworkBurst(Offset(w * 0.62f, h * 0.28f), 9.dp.toPx(), ((phase + 0.45f) * 1.2f) % 1f, gold, crimson, cache.tertiaryBrush)

    // 漂浮金点
    for (i in 0 until 5) {
        val t = (phase + i * 0.2f) % 1f
        val dx = w * (0.18f + i * 0.14f)
        val dy = h * (0.18f + t * 0.68f)
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.8f
        drawCircle(color = (if (i % 2 == 0) gold else crimson).copy(alpha = a), radius = 1.6.dp.toPx(), center = Offset(dx, dy))
    }
}

private fun DrawScope.drawFireworkBurst(
    center: Offset,
    maxRadius: Float,
    progress: Float,
    primary: Color,
    secondary: Color,
    glowBrush: Brush?
) {
    val expand = (0.35f + 0.65f * progress)
    val alpha = if (progress < 0.75f) 0.92f else ((1f - progress) / 0.25f).coerceIn(0f, 1f)
    if (glowBrush != null) {
        translate(left = center.x, top = center.y) {
            drawCircle(
                brush = glowBrush,
                center = Offset.Zero,
                radius = maxRadius * 1.2f,
                alpha = alpha
            )
        }
    }
    val rays = 10
    for (i in 0 until rays) {
        val ang = i * (2f * PI.toFloat() / rays)
        val rInner = maxRadius * 0.22f * expand
        val rOuter = maxRadius * expand
        val c = if (i % 2 == 0) primary else secondary
        drawLine(
            color = c.copy(alpha = alpha),
            start = Offset(center.x + cos(ang) * rInner, center.y + sin(ang) * rInner),
            end = Offset(center.x + cos(ang) * rOuter, center.y + sin(ang) * rOuter),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = c.copy(alpha = alpha),
            radius = 1.2.dp.toPx(),
            center = Offset(center.x + cos(ang) * (rOuter + 1.5.dp.toPx()), center.y + sin(ang) * (rOuter + 1.5.dp.toPx()))
        )
    }
}

private fun DrawScope.drawChristmasScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    pathA: Path,
    pathB: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.80f
    val gold = Color(0xFFFBBF24)

    // 树干
    drawRoundRect(
        color = Color(0xFF92400E),
        topLeft = Offset(cx - 2.6.dp.toPx(), h - 7.5.dp.toPx()),
        size = Size(5.2.dp.toPx(), 6.5.dp.toPx()),
        cornerRadius = CornerRadius(1.5.dp.toPx())
    )

    // 三层松绿圣诞树
    for (tier in 0 until 3) {
        val tierW = (24f - tier * 5f).dp.toPx()
        val topY = (19f - tier * 6f).dp.toPx()
        val botY = (39f - tier * 7.5f).dp.toPx()
        pathA.reset()
        pathA.moveTo(cx, topY)
        pathA.lineTo(cx + tierW * 0.5f, botY)
        pathA.lineTo(cx - tierW * 0.5f, botY)
        pathA.close()
        cache.tierBrushes?.getOrNull(tier)?.let { tierBrush ->
            drawPath(
                path = pathA,
                brush = tierBrush
            )
        }
    }

    // 树顶金星
    val starCenter = Offset(cx, 6.5.dp.toPx())
    val starScale = 1f + sway * 0.08f
    cache.primaryBrush?.let { starGlow ->
        drawCircle(
            brush = starGlow,
            center = starCenter,
            radius = 8.dp.toPx()
        )
    }
    buildStarPath(pathB, starCenter, 4.5.dp.toPx() * starScale, 2.0.dp.toPx() * starScale)
    drawPath(pathB, color = gold)

    // 树身装饰彩球
    drawCircle(color = Color(0xFFEF4444), radius = 1.6.dp.toPx(), center = Offset(cx - 3.5.dp.toPx(), 21.dp.toPx()))
    drawCircle(color = gold, radius = 1.6.dp.toPx(), center = Offset(cx + 4.dp.toPx(), 27.dp.toPx()))
    drawCircle(color = Color(0xFF38BDF8), radius = 1.6.dp.toPx(), center = Offset(cx - 5.dp.toPx(), 33.dp.toPx()))

    // 轻柔飘雪
    val snowColor = if (isDarkTheme) Color.White else Color(0xFF93C5FD)
    for (i in 0 until 7) {
        val t = (phase + i * 0.145f) % 1f
        val sx = w * (0.14f + i * 0.12f) + sin(t * 2f * PI.toFloat() + i) * 3.5.dp.toPx()
        val sy = h * (0.06f + t * 0.88f)
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.85f
        drawCircle(color = snowColor.copy(alpha = a), radius = (1.3f + (i % 3) * 0.55f).dp.toPx(), center = Offset(sx, sy))
    }
}

private fun buildStarPath(path: Path, center: Offset, outerR: Float, innerR: Float) {
    path.reset()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val ang = -PI.toFloat() / 2f + i * (PI.toFloat() / 5f)
        val px = center.x + cos(ang) * r
        val py = center.y + sin(ang) * r
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
}

private fun DrawScope.drawHalloweenScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    pathA: Path,
    pathB: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val glowYellow = Color(0xFFFDE047)

    // 俏皮漂浮小幽灵
    val gx = w * 0.62f + sin(phase * 2f * PI.toFloat()) * 3.dp.toPx()
    val gy = h * 0.44f + sway * 2.5.dp.toPx()
    val ghostColor = if (isDarkTheme) Color(0xFFF1F5F9).copy(alpha = 0.92f) else Color(0xFFE2E8F0)
    pathA.reset()
    val gr = 7.5.dp.toPx()
    pathA.moveTo(gx - gr, gy + gr * 0.95f)
    pathA.lineTo(gx - gr, gy)
    pathA.cubicTo(gx - gr, gy - gr * 1.15f, gx + gr, gy - gr * 1.15f, gx + gr, gy)
    pathA.lineTo(gx + gr, gy + gr * 0.95f)
    pathA.quadraticTo(gx + gr * 0.5f, gy + gr * 0.55f, gx, gy + gr * 0.95f)
    pathA.quadraticTo(gx - gr * 0.5f, gy + gr * 0.55f, gx - gr, gy + gr * 0.95f)
    pathA.close()
    drawPath(pathA, color = ghostColor)
    drawCircle(color = Color(0xFF1E293B), radius = 1.2.dp.toPx(), center = Offset(gx - 2.4.dp.toPx(), gy - 1.dp.toPx()))
    drawCircle(color = Color(0xFF1E293B), radius = 1.2.dp.toPx(), center = Offset(gx + 2.4.dp.toPx(), gy - 1.dp.toPx()))

    // 暖橙南瓜灯
    val px = w * 0.84f
    val py = h * 0.58f
    val pw = 24.dp.toPx()
    val ph = 18.dp.toPx()
    // 蒂
    drawRoundRect(
        color = Color(0xFF15803D),
        topLeft = Offset(px - 1.8.dp.toPx(), py - ph * 0.5f - 3.5.dp.toPx()),
        size = Size(3.6.dp.toPx(), 5.dp.toPx()),
        cornerRadius = CornerRadius(1.4.dp.toPx())
    )
    cache.primaryBrush?.let { pumpkinBrush ->
        drawOval(
            brush = pumpkinBrush,
            topLeft = Offset(px - pw * 0.5f, py - ph * 0.5f),
            size = Size(pw, ph)
        )
    }
    drawOval(
        color = Color(0xFFC2410C).copy(alpha = 0.45f),
        topLeft = Offset(px - pw * 0.24f, py - ph * 0.5f + 0.5.dp.toPx()),
        size = Size(pw * 0.48f, ph - 1.dp.toPx()),
        style = cache.stroke1_0
    )
    // 三角眼与笑嘴
    pathB.reset()
    pathB.moveTo(px - 5.dp.toPx(), py - 3.5.dp.toPx())
    pathB.lineTo(px - 2.2.dp.toPx(), py - 0.5.dp.toPx())
    pathB.lineTo(px - 6.8.dp.toPx(), py - 0.5.dp.toPx())
    pathB.close()
    pathB.moveTo(px + 5.dp.toPx(), py - 3.5.dp.toPx())
    pathB.lineTo(px + 6.8.dp.toPx(), py - 0.5.dp.toPx())
    pathB.lineTo(px + 2.2.dp.toPx(), py - 0.5.dp.toPx())
    pathB.close()
    drawPath(pathB, color = glowYellow)
    drawArc(
        color = glowYellow,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(px - 6.dp.toPx(), py - 0.5.dp.toPx()),
        size = Size(12.dp.toPx(), 6.5.dp.toPx()),
        style = cache.stroke1_6Round
    )

    // 星点
    val starColor = Color(0xFFC084FC)
    for (i in 0 until 5) {
        val t = (phase + i * 0.2f) % 1f
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.78f
        drawCircle(
            color = (if (i % 2 == 0) starColor else glowYellow).copy(alpha = a),
            radius = 1.5.dp.toPx(),
            center = Offset(w * (0.16f + i * 0.13f), h * (0.25f + (i % 3) * 0.25f))
        )
    }
}

private fun DrawScope.drawNewYearScene(
    phase: Float,
    sway: Float,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val champagne = Color(0xFFFBBF24)
    val skyBlue = Color(0xFF38BDF8)
    val coral = Color(0xFFFB7185)
    val mint = Color(0xFF34D399)

    // 双星芒烟花
    drawFireworkBurst(Offset(w * 0.83f, h * 0.42f), 14.5.dp.toPx(), (phase * 1.25f) % 1f, champagne, skyBlue, cache.primaryBrush)
    drawFireworkBurst(Offset(w * 0.58f, h * 0.36f + sway * 1.2.dp.toPx()), 10.dp.toPx(), ((phase + 0.5f) * 1.25f) % 1f, skyBlue, champagne, cache.secondaryBrush)

    // 飘落彩纸
    for (i in 0 until 7) {
        val t = (phase + i * 0.145f) % 1f
        val cx = w * (0.14f + i * 0.12f) + sin(t * 2f * PI.toFloat() + i) * 3.5.dp.toPx()
        val cy = h * (0.10f + t * 0.82f)
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.88f
        val color = when (i % 4) {
            0 -> champagne
            1 -> skyBlue
            2 -> coral
            else -> mint
        }
        withTransform({ rotate(degrees = t * 180f + i * 35f, pivot = Offset(cx, cy)) }) {
            drawRoundRect(
                color = color.copy(alpha = a),
                topLeft = Offset(cx - 2.dp.toPx(), cy - 1.1.dp.toPx()),
                size = Size(4.dp.toPx(), 2.2.dp.toPx()),
                cornerRadius = CornerRadius(0.8.dp.toPx())
            )
        }
    }
}

private fun DrawScope.drawChildrensDayScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    pathA: Path,
    pathB: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val rainbowColors = cache.rainbowColors

    // 柔和彩虹弧
    val arcCenter = Offset(w * 0.78f, h * 0.86f)
    for (i in rainbowColors.indices) {
        val r = (25f - i * 3.2f).dp.toPx()
        drawArc(
            color = rainbowColors[i].copy(alpha = if (isDarkTheme) 0.78f else 0.85f),
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(arcCenter.x - r, arcCenter.y - r),
            size = Size(r * 2f, r * 2f),
            style = cache.stroke2_4Round
        )
    }

    // 虚线航迹
    val planePos = Offset(w * 0.88f, h * 0.30f + sway * 2.dp.toPx())
    pathA.reset()
    pathA.moveTo(w * 0.36f, h * 0.76f)
    pathA.cubicTo(
        w * 0.50f, h * 0.52f,
        w * 0.68f, h * 0.68f,
        planePos.x - 10.dp.toPx(), planePos.y + 4.dp.toPx()
    )
    drawPath(
        path = pathA,
        color = (if (isDarkTheme) Color(0xFF93C5FD) else Color(0xFF3B82F6)).copy(alpha = 0.55f),
        style = cache.stroke1_4Dash
    )

    // 纸飞机
    val planeTop = if (isDarkTheme) Color(0xFFF8FAFC) else Color(0xFF38BDF8)
    val planeWing = if (isDarkTheme) Color(0xFFBAE6FD) else Color(0xFF0284C7)
    withTransform({ rotate(degrees = -16f + sway * 3f, pivot = planePos) }) {
        pathB.reset()
        pathB.moveTo(planePos.x + 8.dp.toPx(), planePos.y - 2.dp.toPx())
        pathB.lineTo(planePos.x - 8.dp.toPx(), planePos.y - 5.dp.toPx())
        pathB.lineTo(planePos.x - 4.dp.toPx(), planePos.y + 1.dp.toPx())
        pathB.close()
        drawPath(pathB, color = planeTop)

        pathB.reset()
        pathB.moveTo(planePos.x + 8.dp.toPx(), planePos.y - 2.dp.toPx())
        pathB.lineTo(planePos.x - 4.dp.toPx(), planePos.y + 1.dp.toPx())
        pathB.lineTo(planePos.x - 5.5.dp.toPx(), planePos.y + 5.5.dp.toPx())
        pathB.close()
        drawPath(pathB, color = planeWing)
    }

    // 漂浮童趣星点
    for (i in 0 until 4) {
        val t = (phase + i * 0.25f) % 1f
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.72f
        drawCircle(
            color = rainbowColors[i].copy(alpha = a),
            radius = 1.5.dp.toPx(),
            center = Offset(w * (0.20f + i * 0.14f), h * (0.24f + (i % 2) * 0.22f))
        )
    }
}

private fun DrawScope.drawLaborDayScene(
    phase: Float,
    sway: Float,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val sunColor = Color(0xFFFBBF24)
    val wheatGold = Color(0xFFD97706)

    // 暖阳微光
    val sunCenter = Offset(w * 0.85f, h * 0.34f)
    cache.primaryBrush?.let { sunBrush ->
        drawCircle(
            brush = sunBrush,
            center = sunCenter,
            radius = 18.dp.toPx()
        )
    }
    drawCircle(color = sunColor.copy(alpha = 0.90f), radius = 6.5.dp.toPx(), center = sunCenter)

    // 双束金色麦穗随风轻摆
    cache.secondaryBrush?.let { grainBrush ->
        drawWheatStalk(Offset(w * 0.72f, h - 4.dp.toPx()), 26.dp.toPx(), -14f + sway * 3.5f, wheatGold, grainBrush)
        drawWheatStalk(Offset(w * 0.82f, h - 3.dp.toPx()), 23.dp.toPx(), 10f + sway * 2.5f, wheatGold, grainBrush)
    }

    // 漂浮微光
    for (i in 0 until 5) {
        val t = (phase + i * 0.2f) % 1f
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.75f
        drawCircle(
            color = sunColor.copy(alpha = a),
            radius = 1.5.dp.toPx(),
            center = Offset(w * (0.16f + i * 0.14f), h * (0.78f - t * 0.62f))
        )
    }
}

private fun DrawScope.drawWheatStalk(
    base: Offset,
    len: Float,
    angleDeg: Float,
    dark: Color,
    grainBrush: Brush
) {
    withTransform({ rotate(degrees = angleDeg, pivot = base) }) {
        drawLine(
            color = dark,
            start = base,
            end = Offset(base.x, base.y - len),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
        val grainSize = Size(4.dp.toPx(), 4.dp.toPx())
        for (i in 0 until 4) {
            val gy = base.y - len * (0.38f + i * 0.16f)
            drawOval(
                brush = grainBrush,
                topLeft = Offset(base.x - 4.5.dp.toPx(), gy - 2.dp.toPx()),
                size = grainSize
            )
            drawOval(
                brush = grainBrush,
                topLeft = Offset(base.x + 0.5.dp.toPx(), gy - 2.5.dp.toPx()),
                size = grainSize
            )
        }
    }
}

private fun DrawScope.drawDoubleNinthScene(
    phase: Float,
    sway: Float,
    pathA: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val petalGold = Color(0xFFFBBF24)
    val petalAmber = Color(0xFFEA580C)

    // 暖秋夕阳微晕
    val sunCenter = Offset(w * 0.64f, h * 0.38f)
    cache.primaryBrush?.let { sunBrush ->
        drawCircle(
            brush = sunBrush,
            center = sunCenter,
            radius = 17.dp.toPx()
        )
    }

    // 秋菊剪影（10 瓣金色旋转花瓣 + 暖橙花蕊）
    val flowerCenter = Offset(w * 0.82f, h * 0.48f)
    withTransform({ rotate(degrees = sway * 4f, pivot = flowerCenter) }) {
        val petalCount = 10
        cache.secondaryBrush?.let { petalBrush ->
            for (i in 0 until petalCount) {
                val ang = i * (360f / petalCount)
                withTransform({ rotate(degrees = ang, pivot = flowerCenter) }) {
                    drawOval(
                        brush = petalBrush,
                        topLeft = Offset(flowerCenter.x - 2.3.dp.toPx(), flowerCenter.y - 13.5.dp.toPx()),
                        size = Size(4.6.dp.toPx(), 10.5.dp.toPx())
                    )
                }
            }
        }
        drawCircle(color = Color(0xFFFEF08A), radius = 3.8.dp.toPx(), center = flowerCenter)
    }

    // 银杏金叶与飘落秋叶微光
    val leafPos = Offset(w * 0.63f + sway * 1.5.dp.toPx(), h * 0.64f)
    pathA.reset()
    pathA.moveTo(leafPos.x, leafPos.y + 4.dp.toPx())
    pathA.lineTo(leafPos.x - 6.dp.toPx(), leafPos.y - 3.dp.toPx())
    pathA.quadraticTo(leafPos.x, leafPos.y - 7.dp.toPx(), leafPos.x + 6.dp.toPx(), leafPos.y - 3.dp.toPx())
    pathA.close()
    drawPath(pathA, color = petalGold.copy(alpha = 0.85f))

    // 漂浮秋光微粒
    for (i in 0 until 5) {
        val t = (phase + i * 0.2f) % 1f
        val lx = w * (0.14f + i * 0.13f) + sin(t * 2f * PI.toFloat() + i) * 3.dp.toPx()
        val ly = h * (0.16f + t * 0.72f)
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.75f
        drawCircle(
            color = (if (i % 2 == 0) petalGold else petalAmber).copy(alpha = a),
            radius = 1.6.dp.toPx(),
            center = Offset(lx, ly)
        )
    }
}

private fun DrawScope.drawLabaScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    pathA: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val bowlBot = Color(0xFF9A3412)
    val rimColor = Color(0xFFFDBA74)
    val porridgeColor = Color(0xFFFEF3C7)
    val steamColor = if (isDarkTheme) Color(0xFFF8FAFC) else Color(0xFFCBD5E1)

    val bx = w * 0.78f
    val by = h * 0.60f
    val bowlW = 28.dp.toPx()
    val bowlH = 14.5.dp.toPx()

    // 3 缕袅袅升腾的半透明乳白热气曲线
    for (s in 0 until 3) {
        val sx = bx + (s - 1) * 6.5.dp.toPx()
        val lift = ((phase + s * 0.33f) % 1f)
        val alpha = sin(lift * PI.toFloat()).coerceIn(0f, 1f) * (if (isDarkTheme) 0.56f else 0.72f)
        val wave = sin(phase * 2f * PI.toFloat() + s) * 2.2.dp.toPx() + sway * 1.1.dp.toPx()
        val yStart = by - 2.dp.toPx() - lift * 3.dp.toPx()
        val yEnd = yStart - 13.dp.toPx()
        pathA.reset()
        pathA.moveTo(sx, yStart)
        pathA.cubicTo(
            sx - 2.5.dp.toPx() + wave, (yStart + yEnd) * 0.65f,
            sx + 2.5.dp.toPx() - wave, (yStart + yEnd) * 0.35f,
            sx + wave * 0.5f, yEnd
        )
        drawPath(
            path = pathA,
            color = steamColor.copy(alpha = alpha),
            style = cache.stroke1_5Round
        )
    }

    // 碗底底座
    drawRoundRect(
        color = bowlBot,
        topLeft = Offset(bx - 6.dp.toPx(), by + bowlH - 1.dp.toPx()),
        size = Size(12.dp.toPx(), 2.8.dp.toPx()),
        cornerRadius = CornerRadius(1.2.dp.toPx())
    )

    // 暖陶红与赭棕圆润粥碗碗身
    pathA.reset()
    pathA.moveTo(bx - bowlW * 0.5f, by)
    pathA.cubicTo(
        bx - bowlW * 0.48f, by + bowlH * 0.95f,
        bx - bowlW * 0.25f, by + bowlH,
        bx, by + bowlH
    )
    pathA.cubicTo(
        bx + bowlW * 0.25f, by + bowlH,
        bx + bowlW * 0.48f, by + bowlH * 0.95f,
        bx + bowlW * 0.5f, by
    )
    pathA.close()
    cache.primaryBrush?.let { bowlBrush ->
        drawPath(
            path = pathA,
            brush = bowlBrush
        )
    }

    // 碗口椭圆与暖粥面
    drawOval(
        color = rimColor,
        topLeft = Offset(bx - bowlW * 0.5f, by - 3.6.dp.toPx()),
        size = Size(bowlW, 7.2.dp.toPx())
    )
    drawOval(
        color = porridgeColor,
        topLeft = Offset(bx - bowlW * 0.43f, by - 2.7.dp.toPx()),
        size = Size(bowlW * 0.86f, 5.2.dp.toPx())
    )

    // 碗面红枣、莲子、小米点缀
    drawCircle(color = Color(0xFFDC2626), radius = 1.9.dp.toPx(), center = Offset(bx - 4.2.dp.toPx(), by - 0.3.dp.toPx()))
    drawCircle(color = Color(0xFFDC2626), radius = 1.6.dp.toPx(), center = Offset(bx + 4.8.dp.toPx(), by + 0.1.dp.toPx()))
    drawCircle(color = Color(0xFFFDE68A), radius = 1.4.dp.toPx(), center = Offset(bx + 0.5.dp.toPx(), by - 0.6.dp.toPx()))
    drawCircle(color = Color(0xFF92400E), radius = 1.1.dp.toPx(), center = Offset(bx - 1.2.dp.toPx(), by + 0.8.dp.toPx()))

    // 左侧漂浮暖冬微光
    for (i in 0 until 4) {
        val t = (phase + i * 0.25f) % 1f
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.68f
        drawCircle(
            color = rimColor.copy(alpha = a),
            radius = 1.4.dp.toPx(),
            center = Offset(w * (0.20f + i * 0.12f), h * (0.78f - t * 0.58f))
        )
    }
}

private fun DrawScope.drawNorthernXiaonianScene(
    phase: Float,
    sway: Float,
    pathA: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val crimson = Color(0xFFEF4444)
    val gold = Color(0xFFFBBF24)

    // 贴窗剪纸窗花星芒（右侧背景点缀）
    val paperCutCenter = Offset(w * 0.85f, h * 0.44f)
    cache.primaryBrush?.let { glowBrush ->
        drawCircle(
            brush = glowBrush,
            center = paperCutCenter,
            radius = 18.dp.toPx()
        )
    }
    withTransform({ rotate(degrees = sway * 4f, pivot = paperCutCenter) }) {
        buildStarPath(pathA, paperCutCenter, 12.5.dp.toPx(), 6.dp.toPx())
        drawPath(pathA, color = crimson.copy(alpha = 0.88f))
        buildStarPath(pathA, paperCutCenter, 6.2.dp.toPx(), 2.8.dp.toPx())
        drawPath(pathA, color = gold.copy(alpha = 0.92f))
    }

    // 斜置糖葫芦串
    val skewerPivot = Offset(w * 0.65f, h * 0.52f)
    withTransform({ rotate(degrees = -28f + sway * 2.5f, pivot = skewerPivot) }) {
        drawLine(
            color = Color(0xFFD97706),
            start = Offset(skewerPivot.x, skewerPivot.y + 15.dp.toPx()),
            end = Offset(skewerPivot.x, skewerPivot.y - 16.dp.toPx()),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
        for (k in 0 until 3) {
            val cy = skewerPivot.y - 11.dp.toPx() + k * 7.5.dp.toPx()
            cache.secondaryBrush?.let { hawBrush ->
                translate(left = skewerPivot.x, top = cy) {
                    drawCircle(
                        brush = hawBrush,
                        radius = 3.8.dp.toPx(),
                        center = Offset.Zero
                    )
                }
            }
            drawCircle(
                color = Color.White.copy(alpha = 0.72f),
                radius = 0.9.dp.toPx(),
                center = Offset(skewerPivot.x - 1.2.dp.toPx(), cy - 1.2.dp.toPx())
            )
        }
    }

    // 金黄糖瓜
    val melonCenter = Offset(w * 0.77f, h * 0.72f)
    cache.tertiaryBrush?.let { melonBrush ->
        drawOval(
            brush = melonBrush,
            topLeft = Offset(melonCenter.x - 7.5.dp.toPx(), melonCenter.y - 5.dp.toPx()),
            size = Size(15.dp.toPx(), 10.dp.toPx())
        )
    }
    drawOval(
        color = Color(0xFFB45309).copy(alpha = 0.45f),
        topLeft = Offset(melonCenter.x - 3.6.dp.toPx(), melonCenter.y - 4.8.dp.toPx()),
        size = Size(7.2.dp.toPx(), 9.6.dp.toPx()),
        style = cache.stroke0_9
    )

    // 暖金喜庆微光
    for (i in 0 until 5) {
        val t = (phase + i * 0.2f) % 1f
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.80f
        drawCircle(
            color = (if (i % 2 == 0) gold else crimson).copy(alpha = a),
            radius = 1.5.dp.toPx(),
            center = Offset(w * (0.16f + i * 0.13f), h * (0.80f - t * 0.62f))
        )
    }
}

private fun DrawScope.drawSouthernXiaonianScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    pathA: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val handleGold = Color(0xFFD97706)
    val fuRed = Color(0xFFEF4444)
    val gold = Color(0xFFFBBF24)

    // 青碧小扫帚拂尘斜影
    val broomPivot = Offset(w * 0.66f, h * 0.34f)
    withTransform({ rotate(degrees = 24f + sway * 3.5f, pivot = broomPivot) }) {
        drawLine(
            color = handleGold,
            start = Offset(broomPivot.x, broomPivot.y - 12.dp.toPx()),
            end = Offset(broomPivot.x, broomPivot.y + 4.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        pathA.reset()
        pathA.moveTo(broomPivot.x - 2.dp.toPx(), broomPivot.y + 3.dp.toPx())
        pathA.lineTo(broomPivot.x + 2.dp.toPx(), broomPivot.y + 3.dp.toPx())
        pathA.lineTo(broomPivot.x + 8.dp.toPx(), broomPivot.y + 18.dp.toPx())
        pathA.lineTo(broomPivot.x - 8.dp.toPx(), broomPivot.y + 18.dp.toPx())
        pathA.close()
        cache.primaryBrush?.let { broomBrush ->
            drawPath(
                path = pathA,
                brush = broomBrush
            )
        }
        drawRoundRect(
            color = gold,
            topLeft = Offset(broomPivot.x - 3.2.dp.toPx(), broomPivot.y + 2.dp.toPx()),
            size = Size(6.4.dp.toPx(), 2.2.dp.toPx()),
            cornerRadius = CornerRadius(1.dp.toPx())
        )
    }

    // 暖橙红福字菱形挂饰轻摆
    val fuPivot = Offset(w * 0.85f, 3.dp.toPx())
    withTransform({ rotate(degrees = sway * 4f, pivot = fuPivot) }) {
        drawLine(color = gold, start = fuPivot, end = Offset(fuPivot.x, fuPivot.y + 7.dp.toPx()), strokeWidth = 1.2.dp.toPx())
        val cy = fuPivot.y + 18.dp.toPx()
        val dr = 11.dp.toPx()
        pathA.reset()
        pathA.moveTo(fuPivot.x, cy - dr)
        pathA.lineTo(fuPivot.x + dr, cy)
        pathA.lineTo(fuPivot.x, cy + dr)
        pathA.lineTo(fuPivot.x - dr, cy)
        pathA.close()
        cache.secondaryBrush?.let { fuBrush ->
            drawPath(
                path = pathA,
                brush = fuBrush
            )
        }
        drawPath(path = pathA, color = gold, style = cache.stroke1_2)
        // 简约金色“福”字几何笔画徽记
        drawLine(
            color = gold,
            start = Offset(fuPivot.x, cy - 4.dp.toPx()),
            end = Offset(fuPivot.x, cy + 4.dp.toPx()),
            strokeWidth = 1.3.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = gold,
            start = Offset(fuPivot.x - 4.dp.toPx(), cy),
            end = Offset(fuPivot.x + 4.dp.toPx(), cy),
            strokeWidth = 1.3.dp.toPx(),
            cap = StrokeCap.Round
        )
        // 挂饰流苏
        drawLine(
            color = fuRed,
            start = Offset(fuPivot.x, cy + dr),
            end = Offset(fuPivot.x, cy + dr + 7.dp.toPx()),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // 飘落金箔点
    for (i in 0 until 5) {
        val t = (phase + i * 0.2f) % 1f
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * (if (isDarkTheme) 0.85f else 0.75f)
        drawCircle(
            color = gold.copy(alpha = a),
            radius = 1.5.dp.toPx(),
            center = Offset(w * (0.16f + i * 0.13f), h * (0.14f + t * 0.74f))
        )
    }
}

private fun DrawScope.drawArborDayScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    pathA: Path,
    pathB: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val sunColor = Color(0xFFFBBF24)
    val leafLight = Color(0xFF4ADE80)
    val soilColor = if (isDarkTheme) Color(0xFF78350F) else Color(0xFF92400E)

    // 柔和阳光圆晕
    val sunCenter = Offset(w * 0.88f, h * 0.26f)
    cache.primaryBrush?.let { sunBrush ->
        drawCircle(
            brush = sunBrush,
            center = sunCenter,
            radius = 18.dp.toPx()
        )
    }
    drawCircle(color = sunColor.copy(alpha = 0.9f), radius = 5.5.dp.toPx(), center = sunCenter)

    // 破土小土丘
    val tx = w * 0.74f
    val ty = h - 4.dp.toPx()
    drawArc(
        color = soilColor,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(tx - 13.dp.toPx(), ty - 6.dp.toPx()),
        size = Size(26.dp.toPx(), 12.dp.toPx())
    )

    // 层叠翠绿小树苗
    val base = Offset(tx, ty - 4.dp.toPx())
    withTransform({ rotate(degrees = sway * 3.5f, pivot = base) }) {
        drawLine(
            color = Color(0xFF15803D),
            start = base,
            end = Offset(base.x, base.y - 23.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        // 左叶
        pathA.reset()
        pathA.moveTo(base.x, base.y - 12.dp.toPx())
        pathA.cubicTo(
            base.x - 10.dp.toPx(), base.y - 15.dp.toPx(),
            base.x - 12.dp.toPx(), base.y - 24.dp.toPx(),
            base.x - 1.dp.toPx(), base.y - 20.dp.toPx()
        )
        pathA.close()
        cache.secondaryBrush?.let { leftLeafBrush ->
            drawPath(pathA, brush = leftLeafBrush)
        }

        // 右叶
        pathB.reset()
        pathB.moveTo(base.x, base.y - 16.dp.toPx())
        pathB.cubicTo(
            base.x + 11.dp.toPx(), base.y - 19.dp.toPx(),
            base.x + 12.dp.toPx(), base.y - 28.dp.toPx(),
            base.x + 1.dp.toPx(), base.y - 23.dp.toPx()
        )
        pathB.close()
        cache.tertiaryBrush?.let { rightLeafBrush ->
            drawPath(pathB, brush = rightLeafBrush)
        }

        // 嫩芽顶叶
        drawCircle(color = leafLight, radius = 3.2.dp.toPx(), center = Offset(base.x, base.y - 25.dp.toPx()))
    }

    // 漂浮嫩绿新叶微粒
    for (i in 0 until 6) {
        val t = (phase + i * 0.165f) % 1f
        val lx = w * (0.14f + i * 0.11f) + sin(t * 2f * PI.toFloat() + i) * 3.5.dp.toPx()
        val ly = h * (0.82f - t * 0.68f)
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.80f
        drawCircle(
            color = (if (i % 2 == 0) leafLight else sunColor).copy(alpha = a),
            radius = (1.4f + (i % 2) * 0.5f).dp.toPx(),
            center = Offset(lx, ly)
        )
    }
}

private fun DrawScope.drawAprilFoolsScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    pathA: Path,
    pathB: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val red = Color(0xFFEF4444)
    val blue = Color(0xFF3B82F6)
    val gold = Color(0xFFFBBF24)
    val mint = Color(0xFF34D399)

    // 俏皮红蓝双色小丑帽（三尖铃铛顶珠随 sway 轻晃）
    val hx = w * 0.78f
    val hy = h * 0.74f
    withTransform({ rotate(degrees = sway * 3.5f, pivot = Offset(hx, hy)) }) {
        // 左侧红角
        pathA.reset()
        pathA.moveTo(hx - 10.dp.toPx(), hy - 3.dp.toPx())
        pathA.quadraticTo(hx - 18.dp.toPx(), hy - 14.dp.toPx(), hx - 16.dp.toPx(), hy - 22.dp.toPx())
        pathA.quadraticTo(hx - 8.dp.toPx(), hy - 14.dp.toPx(), hx - 3.dp.toPx(), hy - 5.dp.toPx())
        pathA.close()
        drawPath(pathA, color = red)

        // 右侧蓝角
        pathB.reset()
        pathB.moveTo(hx + 10.dp.toPx(), hy - 3.dp.toPx())
        pathB.quadraticTo(hx + 18.dp.toPx(), hy - 14.dp.toPx(), hx + 16.dp.toPx(), hy - 22.dp.toPx())
        pathB.quadraticTo(hx + 8.dp.toPx(), hy - 14.dp.toPx(), hx + 3.dp.toPx(), hy - 5.dp.toPx())
        pathB.close()
        drawPath(pathB, color = blue)

        // 中央顶角
        pathA.reset()
        pathA.moveTo(hx - 5.5.dp.toPx(), hy - 4.dp.toPx())
        pathA.quadraticTo(hx + sway * 2.dp.toPx(), hy - 18.dp.toPx(), hx + sway * 3.5.dp.toPx(), hy - 26.dp.toPx())
        pathA.quadraticTo(hx + 5.5.dp.toPx(), hy - 16.dp.toPx(), hx + 5.5.dp.toPx(), hy - 4.dp.toPx())
        pathA.close()
        cache.primaryBrush?.let { hatBrush ->
            drawPath(pathA, brush = hatBrush)
        }

        // 金色帽檐
        drawRoundRect(
            color = gold,
            topLeft = Offset(hx - 12.5.dp.toPx(), hy - 5.dp.toPx()),
            size = Size(25.dp.toPx(), 4.5.dp.toPx()),
            cornerRadius = CornerRadius(2.2.dp.toPx())
        )

        // 三枚铃铛顶珠
        drawCircle(color = gold, radius = 2.4.dp.toPx(), center = Offset(hx - 16.dp.toPx(), hy - 22.dp.toPx()))
        drawCircle(color = gold, radius = 2.4.dp.toPx(), center = Offset(hx + 16.dp.toPx(), hy - 22.dp.toPx()))
        drawCircle(color = gold, radius = 2.6.dp.toPx(), center = Offset(hx + sway * 3.5f, hy - 26.dp.toPx()))
    }

    // 彩纸屑与星点跳跃
    for (i in 0 until 6) {
        val t = (phase + i * 0.165f) % 1f
        val cx = w * (0.14f + i * 0.11f) + sin(t * 2f * PI.toFloat() + i) * 3.dp.toPx()
        val cy = h * (0.20f + 0.62f * kotlin.math.abs(sin(t * PI.toFloat() * 1.5f)))
        val c = when (i % 4) {
            0 -> red
            1 -> blue
            2 -> gold
            else -> mint
        }
        val a = (if (isDarkTheme) 0.90f else 0.85f) * sin(t * PI.toFloat()).coerceIn(0f, 1f)
        if (i % 2 == 0) {
            buildStarPath(pathA, Offset(cx, cy), 3.dp.toPx(), 1.3.dp.toPx())
            drawPath(pathA, color = c.copy(alpha = a))
        } else {
            drawCircle(color = c.copy(alpha = a), radius = 1.7.dp.toPx(), center = Offset(cx, cy))
        }
    }
}

private fun DrawScope.drawQingmingScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    pathA: Path,
    pathB: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val willowGreen = Color(0xFF4ADE80)
    val rainColor = if (isDarkTheme) Color(0xFF7DD3FC) else Color(0xFF38BDF8)
    val swallowColor = if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFF1E293B)

    // 斜织细雨丝
    for (i in 0 until 5) {
        val t = (phase + i * 0.2f) % 1f
        val rx = w * (0.16f + i * 0.14f) - t * 6.dp.toPx()
        val ry = h * (0.08f + t * 0.72f)
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.55f
        drawLine(
            color = rainColor.copy(alpha = a),
            start = Offset(rx, ry),
            end = Offset(rx - 3.dp.toPx(), ry + 6.5.dp.toPx()),
            strokeWidth = 1.1.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    // 嫩绿垂柳细枝随微风轻拂
    for (b in 0 until 3) {
        val topX = w * (0.72f + b * 0.10f)
        val tipShift = sway * (3.5f + b * 0.8f).dp.toPx()
        val len = (30f - b * 3f).dp.toPx()
        pathB.reset()
        pathB.moveTo(topX, 1.dp.toPx())
        pathB.quadraticTo(topX + tipShift * 0.45f, len * 0.5f, topX + tipShift, len)
        drawPath(pathB, color = willowGreen, style = cache.stroke1_3Round)
        for (l in 1..3) {
            val f = l * 0.27f
            val lx = topX + tipShift * f
            val ly = len * f
            drawOval(
                color = willowGreen.copy(alpha = 0.88f),
                topLeft = Offset(lx - 1.5.dp.toPx(), ly),
                size = Size(2.4.dp.toPx(), 4.5.dp.toPx())
            )
        }
    }

    // 飞舞燕子剪影（复用 pathA）
    val sx = w * 0.58f + sin(phase * 2f * PI.toFloat()) * 4.dp.toPx()
    val sy = h * 0.34f + sway * 1.8.dp.toPx()
    pathA.reset()
    pathA.moveTo(sx - 6.dp.toPx(), sy + 1.5.dp.toPx())
    pathA.quadraticTo(sx - 2.dp.toPx(), sy - 4.5.dp.toPx(), sx, sy)
    pathA.quadraticTo(sx + 2.5.dp.toPx(), sy - 5.dp.toPx(), sx + 7.dp.toPx(), sy + 1.dp.toPx())
    pathA.quadraticTo(sx + 2.dp.toPx(), sy - 2.dp.toPx(), sx, sy + 2.dp.toPx())
    pathA.quadraticTo(sx - 2.5.dp.toPx(), sy - 1.5.dp.toPx(), sx - 6.dp.toPx(), sy + 1.5.dp.toPx())
    pathA.close()
    drawPath(pathA, color = swallowColor.copy(alpha = 0.85f))

    // 青团点缀（右下角）
    val qx = w * 0.82f
    val qy = h - 7.dp.toPx()
    cache.primaryBrush?.let { q1 ->
        drawOval(
            brush = q1,
            topLeft = Offset(qx - 6.5.dp.toPx(), qy - 4.5.dp.toPx()),
            size = Size(13.dp.toPx(), 9.dp.toPx())
        )
    }
    cache.secondaryBrush?.let { q2 ->
        drawOval(
            brush = q2,
            topLeft = Offset(qx + 3.dp.toPx(), qy - 3.5.dp.toPx()),
            size = Size(10.dp.toPx(), 7.5.dp.toPx())
        )
    }
}

private fun DrawScope.drawMothersDayScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    pathA: Path,
    pathB: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val pinkLight = Color(0xFFFBCFE8)
    val pinkMid = Color(0xFFF472B6)
    val pinkDeep = Color(0xFFDB2777)
    val stemGreen = Color(0xFF10B981)

    val bx = w * 0.79f
    val by = h - 7.dp.toPx()

    // 花束绿茎
    drawLine(color = stemGreen, start = Offset(bx, by), end = Offset(bx - 7.dp.toPx(), h * 0.34f), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
    drawLine(color = stemGreen, start = Offset(bx, by), end = Offset(bx, h * 0.26f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
    drawLine(color = stemGreen, start = Offset(bx, by), end = Offset(bx + 7.dp.toPx(), h * 0.36f), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)

    // 三朵层叠粉红康乃馨
    drawCarnationFlower(Offset(bx - 7.5.dp.toPx(), h * 0.34f + sway * 0.8.dp.toPx()), 6.5.dp.toPx(), -14f, pinkLight, cache.primaryBrush, pathA)
    drawCarnationFlower(Offset(bx + 7.5.dp.toPx(), h * 0.36f - sway * 0.8.dp.toPx()), 6.5.dp.toPx(), 14f, pinkLight, cache.primaryBrush, pathA)
    drawCarnationFlower(Offset(bx, h * 0.25f + sway * 1.1.dp.toPx()), 7.8.dp.toPx(), 0f, pinkMid, cache.secondaryBrush, pathA)

    // 柔粉绸带蝴蝶结
    pathB.reset()
    pathB.moveTo(bx, by - 3.dp.toPx())
    pathB.cubicTo(bx - 7.dp.toPx(), by - 8.dp.toPx(), bx - 8.dp.toPx(), by + 1.dp.toPx(), bx, by - 2.dp.toPx())
    pathB.cubicTo(bx + 8.dp.toPx(), by + 1.dp.toPx(), bx + 7.dp.toPx(), by - 8.dp.toPx(), bx, by - 3.dp.toPx())
    pathB.close()
    drawPath(pathB, color = pinkDeep.copy(alpha = 0.9f))
    drawCircle(color = pinkLight, radius = 1.8.dp.toPx(), center = Offset(bx, by - 2.5.dp.toPx()))

    // 漂浮暖粉花瓣微光
    for (i in 0 until 6) {
        val t = (phase + i * 0.165f) % 1f
        val px = w * (0.14f + i * 0.11f) + sin(t * 2f * PI.toFloat() + i) * 3.5.dp.toPx()
        val py = h * (0.16f + t * 0.72f)
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * (if (isDarkTheme) 0.82f else 0.76f)
        drawCircle(
            color = (if (i % 2 == 0) pinkLight else pinkMid).copy(alpha = a),
            radius = (1.5f + (i % 2) * 0.5f).dp.toPx(),
            center = Offset(px, py)
        )
    }
}

private fun DrawScope.drawCarnationFlower(
    center: Offset,
    radius: Float,
    angleDeg: Float,
    light: Color,
    petalBrush: Brush?,
    path: Path
) {
    withTransform({ rotate(degrees = angleDeg, pivot = center) }) {
        path.reset()
        path.moveTo(center.x, center.y + radius * 0.55f)
        path.lineTo(center.x - radius, center.y - radius * 0.35f)
        path.quadraticTo(center.x - radius * 0.45f, center.y - radius * 0.95f, center.x, center.y - radius * 0.65f)
        path.quadraticTo(center.x + radius * 0.45f, center.y - radius * 0.95f, center.x + radius, center.y - radius * 0.35f)
        path.close()
        if (petalBrush != null) {
            drawPath(path, brush = petalBrush)
        }
        drawCircle(color = light.copy(alpha = 0.75f), radius = radius * 0.36f, center = Offset(center.x, center.y - radius * 0.3f))
    }
}

private fun DrawScope.drawFathersDayScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    pathA: Path,
    pathB: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val navyDeep = if (isDarkTheme) Color(0xFF1D4ED8) else Color(0xFF0F172A)
    val amberGold = Color(0xFFF59E0B)
    val cupColor = Color(0xFFB45309)
    val steamColor = if (isDarkTheme) Color(0xFFE2E8F0) else Color(0xFF94A3B8)

    // 藏青与琥珀金条纹领带
    val tx = w * 0.67f
    val ty = 5.dp.toPx()
    withTransform({ rotate(degrees = sway * 2.5f, pivot = Offset(tx, ty)) }) {
        // 领结
        pathA.reset()
        pathA.moveTo(tx - 4.5.dp.toPx(), ty)
        pathA.lineTo(tx + 4.5.dp.toPx(), ty)
        pathA.lineTo(tx + 2.8.dp.toPx(), ty + 5.5.dp.toPx())
        pathA.lineTo(tx - 2.8.dp.toPx(), ty + 5.5.dp.toPx())
        pathA.close()
        drawPath(pathA, color = navyDeep)

        // 领带主体
        pathB.reset()
        pathB.moveTo(tx - 2.6.dp.toPx(), ty + 5.5.dp.toPx())
        pathB.lineTo(tx + 2.6.dp.toPx(), ty + 5.5.dp.toPx())
        pathB.lineTo(tx + 5.8.dp.toPx(), ty + 29.dp.toPx())
        pathB.lineTo(tx, ty + 36.dp.toPx())
        pathB.lineTo(tx - 5.8.dp.toPx(), ty + 29.dp.toPx())
        pathB.close()
        cache.primaryBrush?.let { tieBrush ->
            drawPath(pathB, brush = tieBrush)
        }

        // 琥珀金斜条纹
        drawLine(color = amberGold, start = Offset(tx - 3.dp.toPx(), ty + 14.dp.toPx()), end = Offset(tx + 3.5.dp.toPx(), ty + 11.dp.toPx()), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
        drawLine(color = amberGold, start = Offset(tx - 4.2.dp.toPx(), ty + 22.dp.toPx()), end = Offset(tx + 4.5.dp.toPx(), ty + 19.dp.toPx()), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
        drawLine(color = amberGold, start = Offset(tx - 4.8.dp.toPx(), ty + 30.dp.toPx()), end = Offset(tx + 4.8.dp.toPx(), ty + 27.dp.toPx()), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
    }

    // 复古咖啡杯与袅袅热气
    val cx = w * 0.85f
    val cy = h * 0.62f
    for (s in 0 until 2) {
        val sx = cx + (s - 0.5f) * 4.5.dp.toPx()
        val lift = (phase + s * 0.5f) % 1f
        val a = sin(lift * PI.toFloat()).coerceIn(0f, 1f) * 0.65f
        val y0 = cy - 6.dp.toPx() - lift * 2.5.dp.toPx()
        pathA.reset()
        pathA.moveTo(sx, y0)
        pathA.quadraticTo(sx + sway * 2.dp.toPx(), y0 - 4.dp.toPx(), sx - sway * 1.5.dp.toPx(), y0 - 8.5.dp.toPx())
        drawPath(pathA, color = steamColor.copy(alpha = a), style = cache.stroke1_3Round)
    }
    drawArc(
        color = cupColor,
        startAngle = -90f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx + 4.dp.toPx(), cy - 2.dp.toPx()),
        size = Size(5.5.dp.toPx(), 7.dp.toPx()),
        style = cache.stroke1_8
    )
    cache.secondaryBrush?.let { cupBrush ->
        drawRoundRect(
            brush = cupBrush,
            topLeft = Offset(cx - 7.dp.toPx(), cy - 5.dp.toPx()),
            size = Size(14.dp.toPx(), 13.5.dp.toPx()),
            cornerRadius = CornerRadius(3.5.dp.toPx())
        )
    }

    // 沉稳星芒点缀
    for (i in 0 until 4) {
        val t = (phase + i * 0.25f) % 1f
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.72f
        buildStarPath(pathA, Offset(w * (0.20f + i * 0.13f), h * (0.28f + (i % 2) * 0.34f)), 2.6.dp.toPx(), 1.1.dp.toPx())
        drawPath(pathA, color = amberGold.copy(alpha = a))
    }
}

private fun DrawScope.drawZhongyuanScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    pathA: Path,
    pathB: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val indigoWave = if (isDarkTheme) Color(0xFF6366F1) else Color(0xFF4F46E5)
    val flameGold = Color(0xFFFDE047)

    // 静谧靛蓝水波纹
    for (row in 0 until 2) {
        val ry = h * (0.76f + row * 0.12f)
        val shift = sin(phase * 2f * PI.toFloat() + row) * 3.5.dp.toPx()
        pathA.reset()
        val startX = w * (0.46f + row * 0.08f) + shift
        val seg = 12.dp.toPx()
        pathA.moveTo(startX, ry)
        pathA.quadraticTo(startX + seg * 0.5f, ry - 2.dp.toPx(), startX + seg, ry)
        pathA.quadraticTo(startX + seg * 1.5f, ry + 2.dp.toPx(), startX + seg * 2f, ry)
        pathA.quadraticTo(startX + seg * 2.5f, ry - 2.dp.toPx(), startX + seg * 3f, ry)
        drawPath(
            path = pathA,
            color = indigoWave.copy(alpha = 0.52f - row * 0.16f),
            style = cache.stroke1_5Round
        )
    }

    // 两盏漂浮暖橙莲花河灯（灯芯微光呼吸）
    val glowPulse = 0.65f + 0.35f * sin(phase * 2f * PI.toFloat())
    drawLotusLantern(Offset(w * 0.66f, h * 0.60f + sway * 1.1.dp.toPx()), 9.5.dp.toPx(), glowPulse, flameGold, pathB, cache)
    drawLotusLantern(Offset(w * 0.85f, h * 0.52f - sway * 1.1.dp.toPx()), 11.5.dp.toPx(), glowPulse, flameGold, pathB, cache)

    // 萤火虫光点
    for (i in 0 until 5) {
        val t = (phase + i * 0.2f) % 1f
        val fx = w * (0.14f + i * 0.14f) + sin(t * 2f * PI.toFloat() + i) * 4.dp.toPx()
        val fy = h * (0.72f - t * 0.52f)
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.82f
        drawCircle(color = flameGold.copy(alpha = a), radius = 1.6.dp.toPx(), center = Offset(fx, fy))
    }
}

private fun DrawScope.drawLotusLantern(
    center: Offset,
    width: Float,
    glowPulse: Float,
    flameGold: Color,
    path: Path,
    cache: HolidayDoodleCache
) {
    // 暖光呼吸晕（复用原点渐变 + alpha）
    cache.primaryBrush?.let { glowBrush ->
        translate(left = center.x, top = center.y - 3.dp.toPx()) {
            drawCircle(
                brush = glowBrush,
                center = Offset.Zero,
                radius = width * 1.1f,
                alpha = glowPulse
            )
        }
    }
    // 左右外莲瓣 + 中央灯瓣
    path.reset()
    path.moveTo(center.x, center.y + 3.dp.toPx())
    path.quadraticTo(center.x - width * 0.9f, center.y + 1.dp.toPx(), center.x - width * 0.72f, center.y - 5.dp.toPx())
    path.quadraticTo(center.x - width * 0.25f, center.y - 2.dp.toPx(), center.x, center.y + 3.dp.toPx())
    path.close()
    cache.secondaryBrush?.let { petalBrush ->
        drawPath(path, brush = petalBrush)
    }

    path.reset()
    path.moveTo(center.x, center.y + 3.dp.toPx())
    path.quadraticTo(center.x + width * 0.9f, center.y + 1.dp.toPx(), center.x + width * 0.72f, center.y - 5.dp.toPx())
    path.quadraticTo(center.x + width * 0.25f, center.y - 2.dp.toPx(), center.x, center.y + 3.dp.toPx())
    path.close()
    cache.secondaryBrush?.let { petalBrush ->
        drawPath(path, brush = petalBrush)
    }

    path.reset()
    path.moveTo(center.x, center.y + 3.dp.toPx())
    path.quadraticTo(center.x - width * 0.38f, center.y - 3.dp.toPx(), center.x, center.y - 8.dp.toPx())
    path.quadraticTo(center.x + width * 0.38f, center.y - 3.dp.toPx(), center.x, center.y + 3.dp.toPx())
    path.close()
    drawPath(path, color = Color(0xFFFED7AA))

    // 灯芯微光
    drawCircle(color = flameGold, radius = (1.6f + 0.5f * glowPulse).dp.toPx(), center = Offset(center.x, center.y - 3.5.dp.toPx()))
}

private fun DrawScope.drawTeachersDayScene(
    isDarkTheme: Boolean,
    phase: Float,
    sway: Float,
    pathA: Path,
    pathB: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val bookCover = if (isDarkTheme) Color(0xFF38BDF8) else Color(0xFF0284C7)
    val pageIvory = Color(0xFFFFFBEB)
    val pageLine = Color(0xFFCBD5E1)
    val gold = Color(0xFFFBBF24)

    // 摊开的象牙白书本
    val bx = w * 0.72f
    val by = h * 0.68f
    drawRoundRect(
        color = bookCover,
        topLeft = Offset(bx - 16.dp.toPx(), by - 6.dp.toPx()),
        size = Size(32.dp.toPx(), 13.dp.toPx()),
        cornerRadius = CornerRadius(2.5.dp.toPx())
    )
    pathA.reset()
    pathA.moveTo(bx, by - 8.dp.toPx())
    pathA.quadraticTo(bx - 8.dp.toPx(), by - 12.dp.toPx(), bx - 14.5.dp.toPx(), by - 7.dp.toPx())
    pathA.lineTo(bx - 14.5.dp.toPx(), by + 4.dp.toPx())
    pathA.quadraticTo(bx - 8.dp.toPx(), by + 0.5.dp.toPx(), bx, by + 4.5.dp.toPx())
    pathA.close()
    drawPath(pathA, color = pageIvory)

    pathB.reset()
    pathB.moveTo(bx, by - 8.dp.toPx())
    pathB.quadraticTo(bx + 8.dp.toPx(), by - 12.dp.toPx(), bx + 14.5.dp.toPx(), by - 7.dp.toPx())
    pathB.lineTo(bx + 14.5.dp.toPx(), by + 4.dp.toPx())
    pathB.quadraticTo(bx + 8.dp.toPx(), by + 0.5.dp.toPx(), bx, by + 4.5.dp.toPx())
    pathB.close()
    drawPath(pathB, color = Color(0xFFFEF3C7))

    drawLine(color = pageLine, start = Offset(bx - 11.dp.toPx(), by - 4.dp.toPx()), end = Offset(bx - 3.dp.toPx(), by - 4.dp.toPx()), strokeWidth = 1.dp.toPx(), cap = StrokeCap.Round)
    drawLine(color = pageLine, start = Offset(bx - 11.dp.toPx(), by - 1.dp.toPx()), end = Offset(bx - 3.dp.toPx(), by - 1.dp.toPx()), strokeWidth = 1.dp.toPx(), cap = StrokeCap.Round)

    // 暖红苹果 + 绿叶
    val ax = w * 0.87f
    val ay = h * 0.54f + sway * 0.6.dp.toPx()
    cache.primaryBrush?.let { appleBrush ->
        translate(left = ax, top = ay) {
            drawCircle(
                brush = appleBrush,
                radius = 7.dp.toPx(),
                center = Offset.Zero
            )
        }
    }
    drawLine(color = Color(0xFF78350F), start = Offset(ax, ay - 6.5.dp.toPx()), end = Offset(ax + 1.dp.toPx(), ay - 10.dp.toPx()), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
    drawOval(color = Color(0xFF22C55E), topLeft = Offset(ax + 1.dp.toPx(), ay - 10.dp.toPx()), size = Size(4.5.dp.toPx(), 2.6.dp.toPx()))

    // 斜置粉笔
    val chalkPivot = Offset(w * 0.72f, h * 0.30f)
    withTransform({ rotate(degrees = -22f + sway * 1.5f, pivot = chalkPivot) }) {
        drawRoundRect(
            color = if (isDarkTheme) Color.White else Color(0xFF38BDF8),
            topLeft = Offset(chalkPivot.x - 5.dp.toPx(), chalkPivot.y - 1.5.dp.toPx()),
            size = Size(10.dp.toPx(), 3.dp.toPx()),
            cornerRadius = CornerRadius(1.dp.toPx())
        )
    }

    // 漂浮星光微粒
    for (i in 0 until 5) {
        val t = (phase + i * 0.2f) % 1f
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.78f
        buildStarPath(pathA, Offset(w * (0.16f + i * 0.13f), h * (0.76f - t * 0.58f)), 2.5.dp.toPx(), 1.1.dp.toPx())
        drawPath(pathA, color = gold.copy(alpha = a))
    }
}

private fun DrawScope.drawThanksgivingScene(
    phase: Float,
    sway: Float,
    pathA: Path,
    pathB: Path,
    cache: HolidayDoodleCache
) {
    val w = size.width
    val h = size.height
    val mapleRed = Color(0xFFEF4444)
    val sunColor = Color(0xFFFBBF24)

    // 暖阳微光
    val sunCenter = Offset(w * 0.80f, h * 0.34f)
    cache.primaryBrush?.let { sunBrush ->
        drawCircle(
            brush = sunBrush,
            center = sunCenter,
            radius = 20.dp.toPx()
        )
    }

    // 暖金丰收角（向左弯曲的角锥篮）
    val hx = w * 0.84f
    val hy = h * 0.62f
    pathA.reset()
    pathA.moveTo(hx - 12.dp.toPx(), hy - 7.dp.toPx())
    pathA.cubicTo(hx, hy - 14.dp.toPx(), hx + 11.dp.toPx(), hy - 6.dp.toPx(), hx + 12.dp.toPx(), hy + 5.dp.toPx())
    pathA.quadraticTo(hx + 3.dp.toPx(), hy + 8.dp.toPx(), hx - 12.dp.toPx(), hy + 6.dp.toPx())
    pathA.close()
    cache.secondaryBrush?.let { hornBrush ->
        drawPath(pathA, brush = hornBrush)
    }

    // 丰收橙南瓜
    val px = w * 0.68f
    val py = h * 0.64f
    cache.tertiaryBrush?.let { pumpkinBrush ->
        drawOval(
            brush = pumpkinBrush,
            topLeft = Offset(px - 7.5.dp.toPx(), py - 5.5.dp.toPx()),
            size = Size(15.dp.toPx(), 11.dp.toPx())
        )
    }
    drawOval(
        color = Color(0xFFC2410C).copy(alpha = 0.4f),
        topLeft = Offset(px - 3.5.dp.toPx(), py - 5.2.dp.toPx()),
        size = Size(7.dp.toPx(), 10.4.dp.toPx()),
        style = cache.stroke0_9
    )

    // 秋枫红叶拼簇
    val lx = w * 0.74f
    val ly = h * 0.38f + sway * 1.dp.toPx()
    withTransform({ rotate(degrees = -16f + sway * 3f, pivot = Offset(lx, ly)) }) {
        pathB.reset()
        pathB.moveTo(lx, ly - 7.dp.toPx())
        pathB.lineTo(lx + 2.5.dp.toPx(), ly - 2.dp.toPx())
        pathB.lineTo(lx + 7.dp.toPx(), ly - 2.5.dp.toPx())
        pathB.lineTo(lx + 3.dp.toPx(), ly + 2.dp.toPx())
        pathB.lineTo(lx, ly + 6.dp.toPx())
        pathB.lineTo(lx - 3.dp.toPx(), ly + 2.dp.toPx())
        pathB.lineTo(lx - 7.dp.toPx(), ly - 2.5.dp.toPx())
        pathB.lineTo(lx - 2.5.dp.toPx(), ly - 2.dp.toPx())
        pathB.close()
        cache.tierBrushes?.getOrNull(0)?.let { mapleBrush ->
            drawPath(pathB, brush = mapleBrush)
        }
    }

    // 飘落秋叶与暖阳微光
    for (i in 0 until 5) {
        val t = (phase + i * 0.2f) % 1f
        val ax = w * (0.14f + i * 0.13f) + sin(t * 2f * PI.toFloat() + i) * 3.5.dp.toPx()
        val ay = h * (0.14f + t * 0.74f)
        val a = sin(t * PI.toFloat()).coerceIn(0f, 1f) * 0.80f
        drawCircle(
            color = (if (i % 2 == 0) sunColor else mapleRed).copy(alpha = a),
            radius = 1.6.dp.toPx(),
            center = Offset(ax, ay)
        )
    }
}
