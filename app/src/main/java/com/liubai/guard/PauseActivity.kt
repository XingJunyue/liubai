package com.liubai.guard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** 打开受守护的应用前，先停几秒、跟着呼吸一下。 */
class PauseActivity : ComponentActivity() {
    private fun home() {
        Store.addWalkedAway(this)
        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }

    private fun proceed(pkg: String) {
        GuardService.instance?.pass(pkg)
        finish()
        packageManager.getLaunchIntentForPackage(Virt.real(pkg))?.let {
            try { startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (x: Exception) {}
        }
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) { override fun handleOnBackPressed() = home() })
        val pkg = intent.getStringExtra("pkg") ?: ""
        val sec = intent.getIntExtra("sec", 5).coerceIn(1, 60)
        val name = Apps.info(this, pkg).label
        val walked = Store.walkedAway(this)
        val ask = intent.getBooleanExtra("ask", false)
        val light = intent.getBooleanExtra("light", false)
        val again = intent.getIntExtra("again", 0)
        setContent {
            LiubaiTheme {
                var left by remember { mutableStateOf(sec) }
                var why by remember { mutableStateOf<String?>(null) }
                LaunchedEffect(Unit) { while (left > 0) { delay(1000); left-- } }
                val t = rememberInfiniteTransition(label = "breath")
                val s by t.animateFloat(
                    0.72f, 1f,
                    infiniteRepeatable(tween(4000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "s"
                )
                val inhale = s > 0.86f
                Box(Modifier.fillMaxSize().background(Tk.P.paper)) {
                    Column(
                        Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(Modifier.height(56.dp))
                        CapsLabel(when { again > 0 -> tr("{0} 已经连续刷了 {1} 分钟", name, again); light -> tr("水课时间，要打开{0} 了", name); else -> tr("要打开{0} 了", name) }, align = TextAlign.Center)
                        Text(if (again > 0) tr("歇一下吗") else tr("先停一下"), style = Tk.T.cover.copy(fontSize = if (Tr.cjk) 46.sp else 44.sp, lineHeight = if (Tr.cjk) 54.sp else 48.sp), color = Tk.P.ink, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
                        val big = if (ask) 160.dp else 210.dp
                        Spacer(Modifier.height(if (ask) 26.dp else 40.dp))
                        // 呼吸：钢笔画的圆 + 错位的黄油色印块，跟着呼吸缩放；外圈一道发丝线
                        Box(Modifier.size(big), contentAlignment = Alignment.Center) {
                            Box(Modifier.size(big).scale(s).clip(CircleShape).border(Tk.E.hairline, Tk.P.hairline, CircleShape))
                            Box(Modifier.size(big * 0.68f).scale(s).offset(big * 0.03f, big * 0.025f).clip(CircleShape).background(Tk.P.butter))
                            Box(Modifier.size(big * 0.68f).scale(s).clip(CircleShape).border(1.8.dp, Tk.P.ink, CircleShape))
                            Text(if (inhale) tr("呼") else tr("吸"), fontSize = 31.sp, color = Tk.P.ink, fontFamily = Tk.Serif, fontWeight = FontWeight.Bold)
                            Canvas(Modifier.size(big)) {
                                // 两颗笔画星
                                fun star(cx: Float, cy: Float, r: Float) { for (i in 0 until 4) { val a = Math.PI * i / 4; val dx = (Math.cos(a) * r).toFloat(); val dy = (Math.sin(a) * r).toFloat()
                                    drawLine(Tk.P.ink, androidx.compose.ui.geometry.Offset(cx - dx, cy - dy), androidx.compose.ui.geometry.Offset(cx + dx, cy + dy), 1.4.dp.toPx(), androidx.compose.ui.graphics.StrokeCap.Round) } }
                                star(size.width * 0.88f, size.height * 0.16f, 6.dp.toPx())
                                star(size.width * 0.10f, size.height * 0.80f, 4.dp.toPx())
                            }
                        }
                        Spacer(Modifier.height(32.dp))
                        if (ask && again == 0) {
                            Text(tr("现在想做什么？"), style = Tk.T.rowTitle, color = Tk.P.ink)
                            FlowRowLite {
                                for (w in listOf(tr("回消息"), tr("查东西"), tr("放松一下"), tr("没想好"))) {
                                    TextTab(w, why == w, Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) { why = w }
                                }
                            }
                            if (why == tr("没想好")) Aside(tr("没想好的话，就先不刷吧"), Modifier.padding(top = 4.dp), color = Tk.P.ink)
                        } else Aside(
                            if (again > 0) tr("眼睛和脑子都需要留一点空白") else tr("现在真的想刷吗？\n还是只是手习惯性地点开了"),
                            size = 19.sp, color = Tk.P.warmInk, align = TextAlign.Center
                        )
                        if (walked > 0) Chip(tr("今天已经忍住 {0} 次", walked))
                        Spacer(Modifier.weight(1f))
                        PrimaryButton(if (again > 0) tr("好，歇一下") else tr("算了，不刷了"), sky = true) { home() }
                        val needWhy = ask && again == 0 && (why == null || why == tr("没想好"))
                        TextLink(
                            when { left > 0 -> tr("{0} 秒后可以继续", left); needWhy -> tr("先选一下想做什么"); again > 0 -> tr("再看一会儿"); else -> tr("继续打开{0}", name) },
                            Modifier.padding(top = 10.dp, bottom = 22.dp), enabled = left == 0 && !needWhy
                        ) { why?.let { Store.addIntent(this@PauseActivity, it) }; proceed(pkg) }
                    }
                }
            }
        }
    }
}
