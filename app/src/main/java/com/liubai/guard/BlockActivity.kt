package com.liubai.guard

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class BlockActivity : ComponentActivity() {
    private fun home() {
        val w = intent.getStringExtra("why")
        if ((w == "focus" || w == "scholar" || w == "class") && Focus.phase(this) == Focus.WORK)
            startActivity(Intent(this, MainActivity::class.java).putExtra("open", "focus")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        else
            startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }

    override fun onResume() { super.onResume(); GuardService.instance?.uncoverAfterDraw(this) }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) { override fun handleOnBackPressed() = home() })
        val pkg = intent.getStringExtra("pkg") ?: ""
        val name = Apps.info(this, pkg).label
        val why = intent.getStringExtra("why") ?: "daily"
        val x = Store.extraActive(this, pkg)
        val bed = Store.bedNow(this) ?: Store.bedsActive(this).first()
        val (title, sub) = when {
            why == "scholar" -> tr("无敌模式") to tr("专注还剩 {0} 分钟，这会儿只开放白名单里的应用", (Focus.leftMs(this) / 60_000L + 1))
            why == "focus" -> tr("正在专注") to tr("这个番茄还剩 {0} 分钟，先把手上的事做完", (Focus.leftMs(this) / 60_000L + 1))
            why == "bed" && bed.id == Bed.MAIN -> tr("该睡觉啦") to tr("睡前锁定到 {0}，{1} 明早再见", Rules.clock(bed.to), name)
            why == "bed" -> tr("{0}时间到啦", bedLabel(bed)) to tr("{0}锁定到 {1}，{2} 到时候再见", bedLabel(bed), Rules.clock(bed.to), name)
            why == "class" || why == "scene" -> {
                val s = Scenes.now(this)
                (if (why == "class") tr("正在上课") else "${s?.name ?: tr("这段时间")}") to tr("{0} {1} 结束，{2} 到时候再见", s?.name ?: "", Rules.clock(s?.to ?: 0), name).trim()
            }
            why == "opens" -> tr("今天打开{0}的次数用完啦", name) to tr("一共 {0} 次，明天 0:00 再见", x.opens)
            why == "hard" -> tr("{0}今天不开放", name) to tr("这是你给自己定的，明天 0:00 才能改回来")
            why == "window" -> tr("现在不是{0}的时间", name) to tr("它只在 {0}–{1} 开放", Rules.clock(x.from), Rules.clock(x.to))
            why == "cool" -> {
                val m = ((Store.coolUntil(this, pkg) - System.currentTimeMillis()) / 60_000L + 1).coerceAtLeast(1)
                tr("这一轮刷够啦") to tr("单次 {0} 分钟已满，歇 {1} 分钟再来", x.session, m)
            }
            why.startsWith("group:") -> {
                val g = Store.groupsActive(this).firstOrNull { it.id == why.removePrefix("group:") }
                tr("「{0}」今天的时间用完啦", g?.name ?: tr("分组")) to tr("明天 0:00 再见 · 还有 {0}", Stats.untilMidnight())
            }
            else -> tr("今天的{0}时间用完啦", name) to tr("明天 0:00 再见 · 还有 {0}", Stats.untilMidnight())
        }
        val tips = listOf(
            Doodle.CUP to tr("去倒杯温水"),
            Doodle.SPROUT to tr("站起来伸个懒腰"),
            Doodle.LEAF to tr("看看窗外，让眼睛歇一会儿"),
            Doodle.PHONE to tr("给想念的人发条消息"),
            Doodle.MOON to tr("早点睡，明天的你会感谢现在的你")
        ).shuffled().take(3)
        setContent {
            LiubaiTheme {
                Box(Modifier.fillMaxSize().background(Tk.P.paper)) {
                    Column(
                        Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(Modifier.height(40.dp))
                        // 歪着的大盘子：暖黑底上黄油色线描的月亮和小芽，顶边挂书签
                        Box {
                            Plate(112.dp, Tk.P.plateDark, Modifier.padding(top = 8.dp), tilt = -3f, serial = "No. " + java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)) {
                                PenDoodle(if (why == "bed") Doodle.MOON else Doodle.SPROUT, 72.dp, Modifier.padding(top = 22.dp), onDark = true, garnish = true)
                            }
                            Ribbon(Modifier.align(Alignment.TopEnd).padding(end = 18.dp))
                        }
                        Spacer(Modifier.height(24.dp))
                        Text(title, style = Tk.T.display, color = Tk.P.ink, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                        Aside(sub, size = 15.sp, align = TextAlign.Center)
                        Spacer(Modifier.height(24.dp))
                        // 便签贴纸：三件小事，每件一张小钢笔画；右上角挂一支铅笔
                        Box(Modifier.fillMaxWidth()) {
                            Column(Modifier.fillMaxWidth().padding(top = 10.dp, end = 6.dp).sticker(tilt = -1.4f, shape = Tk.R.Note).padding(start = 18.dp, end = 30.dp, top = 10.dp, bottom = 10.dp)) {
                                tips.forEachIndexed { i, (d, t) ->
                                    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        PenDoodle(d, 34.dp, spot = i == 0, garnish = false)
                                        Spacer(Modifier.width(14.dp))
                                        Text(t, style = Tk.T.rowTitle.copy(fontSize = 15.sp), color = C.Ink)
                                    }
                                    if (i != tips.lastIndex) Hairline(Modifier.padding(start = 48.dp))
                                }
                            }
                            PenDoodle(Doodle.PENCIL, 52.dp, Modifier.align(Alignment.TopEnd).offset(x = 10.dp, y = (-26).dp), garnish = false)
                        }
                        Spacer(Modifier.weight(1f))
                        // 紧急用一下：每周几次，等 20 秒，放行 5 分钟；专注、无敌模式、重要课不行
                        val canSos = why !in setOf("focus", "scholar", "class") && Store.sosMax(this@BlockActivity) > 0
                        var sos by remember { mutableStateOf(-1) }
                        val left = remember { Store.sosLeft(this@BlockActivity) }
                        if (sos > 0) LaunchedEffect(sos) { kotlinx.coroutines.delay(1000); sos-- }
                        if (sos == 0) LaunchedEffect(Unit) {
                            Store.useSos(this@BlockActivity, pkg, 5)
                            GuardService.instance?.pass(pkg)
                            finish()
                            packageManager.getLaunchIntentForPackage(Virt.real(pkg))?.let { try { startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (e: Exception) {} }
                        }
                        if (canSos) TextLink(
                            when { sos > 0 -> tr("{0} 秒后放行 5 分钟…", sos); left > 0 -> tr("有急事？紧急用 5 分钟 · 本周剩 {0} 次", left); else -> tr("本周的紧急次数用完了") },
                            Modifier.padding(bottom = 8.dp), enabled = left > 0 && sos < 0
                        ) { sos = 20 }
                        PrimaryButton(if (why == "focus" || why == "scholar" || (why == "class" && Focus.phase(this@BlockActivity) == Focus.WORK)) tr("回到专注") else tr("回到桌面"), Modifier.padding(start = 8.dp, end = 8.dp, bottom = 24.dp), sky = true) { home() }
                    }
                }
            }
        }
    }
}
