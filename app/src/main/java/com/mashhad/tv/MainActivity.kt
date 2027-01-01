package com.mashhad.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text

private val Ink = Color(0xFF08090D)
private val Panel = Color(0xFF17151B)
private val Wine = Color(0xFF8F183B)
private val Silver = Color(0xFFF4F0F2)
private val Muted = Color(0xFFAAA2A8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MashhadHome() }
    }
}

@Composable
private fun MashhadHome() {
    var selected by remember { mutableStateOf("الرئيسية") }
    val tabs = listOf("الرئيسية", "الأفلام", "المسلسلات", "بحث", "الإضافات")
    val installed = remember { mutableStateListOf<String>() }

    Row(Modifier.fillMaxSize().background(Ink)) {
        Column(
            Modifier.width(210.dp).fillMaxHeight()
                .background(Brush.verticalGradient(listOf(Color(0xFF171018), Ink)))
                .padding(start = 24.dp, end = 16.dp, top = 34.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("مَشهد", color = Silver, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text("عالمك… على مزاجك", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(24.dp))
            tabs.forEach { tab ->
                NavItem(tab, selected == tab) { selected = tab }
            }
            Spacer(Modifier.weight(1f))
            Text("نسخة تجريبية", color = Muted, fontSize = 11.sp)
        }

        Column(
            Modifier.fillMaxSize().padding(start = 28.dp, end = 36.dp, top = 28.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            if (selected == "الإضافات") {
                Text("إضافات Stremio", color = Silver, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("أضف مصادر المحتوى إلى مَشهد باستخدام رابط Manifest الخاص بالإضافة.", color = Muted, fontSize = 15.sp)
                AddonEntry()
                if (installed.isNotEmpty()) {
                    Text("الإضافات المضافة", color = Silver, fontSize = 19.sp)
                    installed.forEach { Text("• $it", color = Muted, fontSize = 14.sp) }
                }
            } else {
                HeroPanel()
                Text(
                    when (selected) {
                        "الأفلام" -> "اكتشف الأفلام"
                        "المسلسلات" -> "اكتشف المسلسلات"
                        "بحث" -> "ابحث عن عملك القادم"
                        else -> "ابدأ رحلتك"
                    },
                    color = Silver, fontSize = 23.sp, fontWeight = FontWeight.SemiBold
                )
                Text(
                    "أضف إضافات Stremio لعرض مكتبتك ومصادرك هنا.",
                    color = Muted, fontSize = 15.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionTile("إدارة الإضافات", true) { selected = "الإضافات" }
                    ActionTile("استكشاف", false) { selected = "الأفلام" }
                }
            }
        }
    }
}

@Composable
private fun HeroPanel() {
    Box(
        Modifier.fillMaxWidth().height(260.dp)
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF35101F), Color(0xFF170E16), Color(0xFF101015))
                ), RoundedCornerShape(22.dp)
            )
            .border(1.dp, Color(0xFF512235), RoundedCornerShape(22.dp))
            .padding(30.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("M A S H H A D", color = Color(0xFFD48AA1), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("ليلتك تبدأ هنا", color = Silver, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text("أفلامك ومسلسلاتك في تجربة واحدة.", color = Muted, fontSize = 16.sp)
        }
    }
}

@Composable
private fun NavItem(label: String, active: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.04f else 1f, label = "navScale")
    Box(
        Modifier.fillMaxWidth().scale(scale)
            .onFocusChanged { focused = it.isFocused }
            .background(if (active) Color(0xFF421526) else if (focused) Color(0xFF29232A) else Color.Transparent, RoundedCornerShape(12.dp))
            .border(if (focused) 2.dp else 0.dp, if (focused) Color(0xFFD28AA1) else Color.Transparent, RoundedCornerShape(12.dp))
            .focusable()
            .padding(horizontal = 14.dp, vertical = 13.dp)
    ) {
        androidx.tv.material3.ClickableSurface(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.tv.material3.ClickableSurfaceDefaults.colors(
                containerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent
            )
        ) {
            Text(label, color = if (active) Silver else Muted, fontSize = 15.sp)
        }
    }
}

@Composable
private fun ActionTile(label: String, primary: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.05f else 1f, label = "tileScale")
    androidx.tv.material3.ClickableSurface(
        onClick = onClick,
        modifier = Modifier.scale(scale).onFocusChanged { focused = it.isFocused },
        colors = androidx.tv.material3.ClickableSurfaceDefaults.colors(
            containerColor = if (primary) Wine else Panel,
            focusedContainerColor = Color(0xFFB02A50)
        ),
        shape = androidx.tv.material3.ClickableSurfaceDefaults.shape(RoundedCornerShape(12.dp))
    ) {
        Box(Modifier.padding(horizontal = 22.dp, vertical = 14.dp)) {
            Text(label, color = Silver, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AddonEntry() {
    var url by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("لم تتم إضافة أي إضافة بعد.") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        androidx.compose.foundation.text.BasicTextField(
            value = url,
            onValueChange = { url = it },
            modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp))
                .border(1.dp, Color(0xFF51414A), RoundedCornerShape(10.dp)).padding(16.dp),
            textStyle = androidx.compose.ui.text.TextStyle(color = Silver, fontSize = 15.sp),
            singleLine = true,
            decorationBox = { inner ->
                Box {
                    if (url.isEmpty()) Text("https://example.com/manifest.json", color = Muted, fontSize = 14.sp)
                    inner()
                }
            }
        )
        ActionTile("إضافة رابط", true) {
            message = if (url.startsWith("https://") || url.startsWith("http://")) {
                "تم استلام الرابط. التحقق من Manifest وربط كتالوج الإضافة قيد التطوير."
            } else "أدخل رابط Manifest صحيحًا يبدأ بـ http أو https."
        }
        Text(message, color = Muted, fontSize = 13.sp)
    }
}
