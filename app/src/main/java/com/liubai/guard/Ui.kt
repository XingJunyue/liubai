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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.clickable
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

/** 旧的颜色名，全部指向 Tokens.kt 里的 Butter Hatch 色（界面代码照旧写 C.xxx）。 */
object C {
    /** 纸：整屏底色。 */
    val Cream get() = Tk.P.paper
    /** 面板 / 弹层：sheet（比纸亮一档）。 */
    val Card get() = Tk.P.sheet
    val Ink get() = Tk.P.ink
    val Soft get() = Tk.P.secondary
    /** 说明性小字：用 secondary 保证对比度；只做占位提示时用 Placeholder。 */
    val Faint get() = Tk.P.secondary
    val Placeholder get() = Tk.P.faint
    /** 主操作 / 进度 / 选中：墨色。 */
    val Clay get() = Tk.P.ink
    val ClayDeep get() = Tk.P.warmInk
    /** 「当前 / 提醒」的标记：黄油色（只做印块和当前标记）。 */
    val ClayPale get() = Tk.P.butter
    val Track get() = Tk.P.hairline
    val RingTrack get() = Tk.P.hairline
    /** 第二种墨（休息、普通等级）：暖墨。真正的「活」信号用 Tk.P.green。 */
    val Sage get() = Tk.P.warmInk
    val SageLight get() = Tk.P.butter
    val SagePale get() = Tk.P.well
    val SageInk get() = Tk.P.green
    val Sand get() = Tk.P.well
    val Hair get() = Tk.P.hairline
    val Gold get() = Tk.P.butter
    /** 墨色底上的字：纸色。 */
    val OnInk get() = Tk.P.paper
}

val LiubaiColors get() = lightColorScheme(
    primary = Tk.P.ink, onPrimary = Tk.P.paper, background = Tk.P.paper, surface = Tk.P.sheet,
    onBackground = Tk.P.ink, onSurface = Tk.P.ink, secondary = Tk.P.warmInk, onSecondary = Tk.P.paper,
    tertiary = Tk.P.green, onTertiary = Tk.P.sticker, error = Tk.P.brick,
    surfaceVariant = Tk.P.well, onSurfaceVariant = Tk.P.secondary, outline = Tk.P.ink, outlineVariant = Tk.P.hairline,
    surfaceContainer = Tk.P.sheet, surfaceContainerHigh = Tk.P.sheet, surfaceContainerLow = Tk.P.paper,
    surfaceContainerHighest = Tk.P.well, surfaceContainerLowest = Tk.P.sticker,
    primaryContainer = Tk.P.butter, onPrimaryContainer = Tk.P.ink, secondaryContainer = Tk.P.well, onSecondaryContainer = Tk.P.ink,
    scrim = Tk.Scrim
)

@Composable
fun LiubaiTheme(content: @Composable () -> Unit) {
    val c = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.remember { Look.init(c); 0 }
    MaterialTheme(colorScheme = LiubaiColors, typography = Tk.type(), content = content)
}

/**
 * 面板（DESIGN.md 的 Sheet）：#F7F5EC、20 圆角、1 发丝边、没有阴影、不倾斜。
 * 「外观」里的卡片不透明度照旧生效。
 */
@Composable
fun SoftCard(modifier: Modifier = Modifier, brush: Brush? = null, pad: Dp = Tk.S.sheetPad, content: @Composable ColumnScope.() -> Unit) {
    val shape = Tk.R.Sheet
    val a = Look.cardAlpha()
    Column(
        modifier
            .clip(shape)
            .then(if (brush != null) Modifier.background(brush, alpha = a) else Modifier.background(C.Card.copy(alpha = a)))
            .border(Tk.E.hairline, C.Hair.copy(alpha = a), shape)
            .padding(pad),
        content = content
    )
}

/** 标签：发丝边小胶囊里的说明字；warm = 提醒，前面一颗黄油色「当前」标记。 */
@Composable
fun Chip(text: String, warm: Boolean = false) {
    Row(
        Modifier.padding(top = 8.dp, end = 6.dp).clip(Tk.R.Pill).border(Tk.E.hairline, if (warm) Tk.P.ink.copy(alpha = 0.55f) else C.Hair, Tk.R.Pill)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (warm) {
            Box(Modifier.size(8.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Tk.P.butter).border(1.dp, Tk.P.ink, androidx.compose.foundation.shape.CircleShape))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, fontSize = 12.sp, color = if (warm) C.Ink else C.Soft, fontWeight = if (warm) FontWeight.Medium else FontWeight.Normal)
    }
}

/** 细进度条：4 高胶囊，发丝色轨道 + 墨色填充（DESIGN.md：never thicker, never green）。 */
@Composable
fun SoftBar(frac: Float, done: Boolean) {
    Box(Modifier.fillMaxWidth().height(4.dp).clip(Tk.R.Pill).background(C.Track)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(frac.coerceIn(0f, 1f)).clip(Tk.R.Pill).background(if (done) Tk.P.warmInk else C.Clay))
    }
}

@Composable
fun AppIcon(app: AppInfo, size: Dp = 46.dp) {
    val m = Modifier.size(size).clip(RoundedCornerShape(size * 0.3f))
    if (app.icon != null) Image(app.icon, null, m)
    else Box(m.background(C.Sand), contentAlignment = Alignment.Center) { Text(app.label.take(1), color = C.Soft, fontWeight = FontWeight.Bold) }
}

@Composable
fun Ring(frac: Float, size: Dp = 118.dp, stroke: Dp = 7.dp, track: Color = C.RingTrack, fill: Color = C.Clay, content: @Composable () -> Unit) {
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

/** 品牌标记：钢笔画的小芽（ring = 外面一圈留了缺口的时间环；moon = 夜里的版本，月亮 + 小芽）。 */
@Composable
fun Sprout(size: Dp, ring: Boolean = true, moon: Boolean = false) {
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        if (ring) Canvas(Modifier.fillMaxSize()) {
            val u = this.size.width / 108f
            drawArc(Tk.P.ink, -90f, -(360f - 60f), false, Offset(14f * u, 14f * u), Size(80f * u, 80f * u), style = Stroke(2.2f * u, cap = StrokeCap.Round))
        }
        PenDoodle(if (moon) Doodle.MOON else Doodle.SPROUT, if (ring) size * 0.62f else size, garnish = !ring)
    }
}

/**
 * 大按钮：墨色胶囊 56 高，纸色粗衬线字，没有阴影。sky 参数是旧接口（天空上的白胶囊），现在同样是墨色胶囊。
 * 用户在「外观」里改过颜色 / 圆角 / 高度 / 字号就用用户的。
 */
@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, sky: Boolean = false, onClick: () -> Unit) {
    val bg = Look.btnBg()
    val fg = Look.btnFg()
    val shape = RoundedCornerShape(Look.btnRadius().dp)
    Button(
        onClick, modifier.fillMaxWidth().height(Look.btnHeight().dp),
        enabled = enabled,
        shape = shape,
        elevation = null,
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg, disabledContainerColor = C.Track, disabledContentColor = C.Soft)
    ) { Text(Look.label("pb_${Tr.source(text)}", text), style = Tk.T.button, fontSize = Look.btnFont().sp, maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
}

/** 主按钮下面的替代选项：斜体链接 + 波浪下划线。 */
@Composable
fun TextLink(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, color: Color = Tk.P.warmInk, onClick: () -> Unit) {
    Column(modifier.clip(Tk.R.Field).clickable(enabled = enabled) { onClick() }.padding(horizontal = 14.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text, style = Tk.T.aside.copy(fontSize = 15.sp, fontStyle = Tk.AsideStyle), color = if (enabled) color else Tk.P.faint, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.height(3.dp))
        Squiggle(if (Tr.cjk) (text.length * 15).coerceIn(30, 220).dp else (text.length * 7).coerceIn(30, 220).dp, color = if (enabled) color else Tk.P.faint, stroke = 1.1.dp)
    }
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

/** 所有选应用的界面共用的搜索框：DESIGN.md 的输入框是一条线，不是一个框。 */
@androidx.compose.runtime.Composable
fun AppSearchBox(q: String, onChange: (String) -> Unit, modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    LineField(q, onChange, tr("搜索应用"), modifier)
}

/** 线形输入框：值 + 下面一条 1.5 墨线（空的时候是发丝线），占位字斜体淡色。 */
@Composable
fun LineField(q: String, onChange: (String) -> Unit, hint: String, modifier: Modifier = Modifier, size: androidx.compose.ui.unit.TextUnit = 16.sp) {
    val line = if (q.isEmpty()) Tk.P.hairline else Tk.P.ink
    val w = if (q.isEmpty()) Tk.E.hairline else Tk.E.pen
    Box(modifier.fillMaxWidth().drawBehind {
        drawLine(line, Offset(0f, this.size.height - w.toPx() / 2), Offset(this.size.width, this.size.height - w.toPx() / 2), w.toPx())
    }.padding(horizontal = 2.dp, vertical = 12.dp)) {
        if (q.isEmpty()) Text(hint, style = Tk.T.aside.copy(fontSize = size), color = Tk.P.faint)
        androidx.compose.foundation.text.BasicTextField(q, onChange, singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = size, color = C.Ink, fontFamily = Tk.Serif, fontWeight = FontWeight.Bold),
            cursorBrush = androidx.compose.ui.graphics.SolidColor(Tk.P.ink),
            modifier = Modifier.fillMaxWidth())
    }
}
