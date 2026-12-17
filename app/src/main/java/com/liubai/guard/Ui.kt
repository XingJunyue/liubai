package com.liubai.guard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 旧的颜色名，全部指向 Tokens.kt 里的 Cumulus Tile 色（界面代码照旧写 C.xxx）。 */
object C {
    val Cream get() = Tk.P.canvas
    val Card get() = Tk.P.surface
    val Ink get() = Tk.P.text
    val Soft get() = Tk.P.secondary
    /** 说明性小字：用 secondary 保证对比度；只做占位提示时用 Placeholder。 */
    val Faint get() = Tk.P.secondary
    val Placeholder get() = Tk.P.tertiary
    /** 主操作 / 进度 / 选中：umber。 */
    val Clay get() = Tk.P.ink
    val ClayDeep get() = Tk.P.ink
    val ClayPale get() = Tk.P.goldSoft
    val Track get() = Tk.P.well
    val RingTrack get() = Tk.P.well
    /** 完成 / 光：gold。 */
    val Sage get() = Tk.P.gold
    val SageLight get() = Tk.P.goldSoft
    val SagePale get() = Tk.P.well
    val SageInk get() = Tk.P.ink
    val Sand get() = Tk.P.well
    val Hair get() = Tk.P.hairline
    val Gold get() = Tk.P.gold
    /** umber 底上的字：奶油色。 */
    val OnInk get() = Tk.P.canvas
}

val LiubaiColors get() = lightColorScheme(
    primary = Tk.P.ink, onPrimary = Tk.P.canvas, background = Tk.P.canvas, surface = Tk.P.surface,
    onBackground = Tk.P.text, onSurface = Tk.P.text, secondary = Tk.P.gold, onSecondary = Tk.P.text,
    surfaceVariant = Tk.P.well, onSurfaceVariant = Tk.P.secondary, outline = Tk.P.hairline, outlineVariant = Tk.P.hairline,
    surfaceContainer = Tk.P.surface, surfaceContainerHigh = Tk.P.surface, surfaceContainerLow = Tk.P.canvas,
    surfaceContainerHighest = Tk.P.well, surfaceContainerLowest = Tk.P.surface,
    primaryContainer = Tk.P.goldSoft, onPrimaryContainer = Tk.P.ink, secondaryContainer = Tk.P.well, onSecondaryContainer = Tk.P.ink
)

@Composable
fun LiubaiTheme(content: @Composable () -> Unit) {
    val c = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.remember { Look.init(c); 0 }
    MaterialTheme(colorScheme = LiubaiColors, typography = Tk.Type, content = content)
}

/** 纸面卡片：白底、26 圆角、0.5 发丝描边、很淡的 umber 阴影。 */
@Composable
fun SoftCard(modifier: Modifier = Modifier, brush: Brush? = null, pad: Dp = Tk.S.cardPad, content: @Composable ColumnScope.() -> Unit) {
    val shape = Tk.R.Card
    val a = Look.cardAlpha()
    Column(
        modifier
            .shadow((Tk.E.card.value * a * a).dp, shape, ambientColor = Tk.ShadowPaper, spotColor = Tk.ShadowPaper)
            .clip(shape)
            .then(if (brush != null) Modifier.background(brush, alpha = a) else Modifier.background(C.Card.copy(alpha = a)))
            .border(Tk.E.hairline, C.Hair.copy(alpha = a), shape)
            .padding(pad),
        content = content
    )
}

/** 标签：胶囊形。warm = 提醒（gold soft 底），否则是 well 底。 */
@Composable
fun Chip(text: String, warm: Boolean = false) {
    Text(
        text,
        fontSize = 12.sp,
        color = C.Clay,
        modifier = Modifier
            .padding(top = 8.dp, end = 6.dp)
            .clip(Tk.R.Pill)
            .background(if (warm) C.ClayPale else C.Sand)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

/** 进度条：well 轨道上的胶囊，进行中 umber，用完 gold。 */
@Composable
fun SoftBar(frac: Float, done: Boolean) {
    Box(Modifier.fillMaxWidth().height(8.dp).clip(Tk.R.Pill).background(C.Track)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(frac.coerceIn(0f, 1f)).clip(Tk.R.Pill).background(if (done) C.Gold else C.Clay))
    }
}

@Composable
fun AppIcon(app: AppInfo, size: Dp = 46.dp) {
    val m = Modifier.size(size).clip(RoundedCornerShape(size * 0.3f))
    if (app.icon != null) Image(app.icon, null, m)
    else Box(m.background(C.Sand), contentAlignment = Alignment.Center) { Text(app.label.take(1), color = C.Soft, fontWeight = FontWeight.Bold) }
}

@Composable
fun Ring(frac: Float, size: Dp = 118.dp, stroke: Dp = 11.dp, track: Color = C.RingTrack, fill: Color = C.Clay, content: @Composable () -> Unit) {
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = stroke.toPx()
            val tl = Offset(sw / 2, sw / 2)
            val sz = Size(this.size.width - sw, this.size.height - sw)
            drawArc(track, 0f, 360f, false, tl, sz, style = Stroke(sw))
            if (frac > 0f) drawArc(fill, -90f, 360f * frac.coerceIn(0f, 1f), false, tl, sz, style = Stroke(sw, cap = StrokeCap.Round))
        }
        content()
    }
}

/** 品牌标记：留了缺口的时间环 + 小芽。 */
@Composable
fun Sprout(size: Dp, ring: Boolean = true, moon: Boolean = false) {
    Canvas(Modifier.size(size)) {
        val u = this.size.width / 108f
        if (ring) {
            val sw = 7f * u
            drawArc(Tk.P.ink, -90f, -(360f - 60f), false, Offset(24f * u, 24f * u), Size(60f * u, 60f * u), style = Stroke(sw, cap = StrokeCap.Round))
        }
        if (moon) {
            drawCircle(Tk.P.tile, 46f * u, Offset(54f * u, 54f * u))
            drawCircle(Tk.P.gold, 15f * u, Offset(64f * u, 40f * u))
            drawCircle(Tk.P.tile, 13f * u, Offset(70f * u, 35f * u))
        }
        val oy = if (moon) 14f * u else 0f
        drawLine(Tk.P.ink, Offset(54f * u, 70f * u + oy), Offset(54f * u, 54f * u + oy), 3.6f * u, StrokeCap.Round)
        val l = Path().apply {
            moveTo(54f * u, 56f * u + oy); cubicTo(51f * u, 47f * u + oy, 44f * u, 43f * u + oy, 37f * u, 45f * u + oy)
            cubicTo(39f * u, 53f * u + oy, 46f * u, 58f * u + oy, 54f * u, 56f * u + oy); close()
        }
        val r = Path().apply {
            moveTo(54f * u, 52f * u + oy); cubicTo(57f * u, 43f * u + oy, 64f * u, 39f * u + oy, 71f * u, 41f * u + oy)
            cubicTo(69f * u, 49f * u + oy, 62f * u, 54f * u + oy, 54f * u, 52f * u + oy); close()
        }
        drawPath(l, Tk.P.ink); drawPath(r, Tk.P.gold)
    }
}

/**
 * 大按钮：胶囊形。纸面上是 umber 底奶油字；sky = true 时是天空上的白胶囊黑字。
 * 用户在「外观」里改过颜色 / 圆角 / 高度 / 字号就用用户的。
 */
@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, sky: Boolean = false, onClick: () -> Unit) {
    val bg = if (sky && !Look.has("btn_bg")) Color.White else Look.btnBg()
    val fg = if (sky && !Look.has("btn_fg")) Tk.CapsuleInk else Look.btnFg()
    val shape = RoundedCornerShape(Look.btnRadius().dp)
    Button(
        onClick, modifier.fillMaxWidth().height(Look.btnHeight().dp)
            .then(if (sky && enabled) Modifier.shadow(Tk.E.capsule, shape, ambientColor = Tk.ShadowCapsule, spotColor = Tk.ShadowCapsule) else Modifier),
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg, disabledContainerColor = C.Track, disabledContentColor = C.Soft)
    ) { Text(Look.label("pb_${Tr.source(text)}", text), style = Tk.T.button, fontSize = Look.btnFont().sp) }
}

/**
 * 只在界面真正显示在前台时才循环执行：切到后台、锁屏后立即停下，回来再继续。
 * （之前的 while(true) 循环在后台也一直跑，白白耗电。）
 */
@Composable
fun Every(ms: Long, now: Boolean = true, block: () -> Unit) {
    val owner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    var resumed by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(owner.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED))
    }
    androidx.compose.runtime.DisposableEffect(owner) {
        val o = androidx.lifecycle.LifecycleEventObserver { _, _ ->
            resumed = owner.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)
        }
        owner.lifecycle.addObserver(o)
        onDispose { owner.lifecycle.removeObserver(o) }
    }
    val cb = androidx.compose.runtime.rememberUpdatedState(block)
    androidx.compose.runtime.LaunchedEffect(resumed) {
        if (resumed && now) cb.value()
        while (resumed) { kotlinx.coroutines.delay(ms); cb.value() }
    }
}


/** 应用列表的搜索：按应用名或包名，不分大小写。 */
fun AppInfo.matches(q: String): Boolean { val k = q.trim(); return k.isEmpty() || label.contains(k, ignoreCase = true) || pkg.contains(k, ignoreCase = true) }

/** 所有选应用的界面共用的搜索框。 */
@androidx.compose.runtime.Composable
fun AppSearchBox(q: String, onChange: (String) -> Unit, modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    androidx.compose.foundation.layout.Box(modifier.fillMaxWidth().clip(Tk.R.Field).background(C.Card).border(Tk.E.hairline, C.Hair, Tk.R.Field).padding(horizontal = 16.dp, vertical = 13.dp)) {
        if (q.isEmpty()) androidx.compose.material3.Text(tr("搜索应用"), fontSize = 14.sp, color = C.Placeholder)
        androidx.compose.foundation.text.BasicTextField(q, onChange, singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = C.Ink), modifier = androidx.compose.ui.Modifier.fillMaxWidth())
    }
}
