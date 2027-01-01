package com.mashhad.tv

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

private val Ink = Color(0xFF08090D)
private val Panel = Color(0xFF17151B)
private val Wine = Color(0xFF8F183B)
private val Silver = Color(0xFFF4F0F2)
private val Muted = Color(0xFFAAA2A8)
private val executor = Executors.newSingleThreadExecutor()
private val mainHandler = Handler(Looper.getMainLooper())

data class StremioAddon(val name: String, val url: String, val id: String)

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
    val installed = remember { mutableStateListOf<StremioAddon>() }
    val prefs = androidx.compose.ui.platform.LocalContext.current.getSharedPreferences("mashhad_addons", 0)

    LaunchedEffect(Unit) {
        try {
            val array = JSONArray(prefs.getString("items", "[]") ?: "[]")
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                installed.add(StremioAddon(item.optString("name"), item.optString("url"), item.optString("id")))
            }
        } catch (_: Exception) { }
    }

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
            tabs.forEach { tab -> NavItem(tab, selected == tab) { selected = tab } }
            Spacer(Modifier.weight(1f))
            Text("نسخة تجريبية", color = Muted, fontSize = 11.sp)
        }
        Column(
            Modifier.fillMaxSize().padding(start = 28.dp, end = 36.dp, top = 28.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            if (selected == "الإضافات") {
                Text("إضافات Stremio", color = Silver, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("أدخل رابط Manifest لإضافة Stremio. سيتم التحقق منه وحفظه على الجهاز.", color = Muted, fontSize = 15.sp)
                AddonEntry { addon ->
                    if (installed.none { it.url == addon.url }) installed.add(addon)
                    val array = JSONArray()
                    installed.forEach { a -> array.put(JSONObject().put("name", a.name).put("url", a.url).put("id", a.id)) }
                    prefs.edit().putString("items", array.toString()).apply()
                }
                if (installed.isNotEmpty()) {
                    Text("الإضافات المثبّتة (" + installed.size + ")", color = Silver, fontSize = 19.sp)
                    installed.forEach { addon ->
                        Row(
                            Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp)).padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(addon.name, color = Silver, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text(addon.url, color = Muted, fontSize = 10.sp)
                            }
                            ActionTile("حذف", false) {
                                installed.remove(addon)
                                val array = JSONArray()
                                installed.forEach { a -> array.put(JSONObject().put("name", a.name).put("url", a.url).put("id", a.id)) }
                                prefs.edit().putString("items", array.toString()).apply()
                            }
                        }
                    }
                } else Text("لا توجد إضافات مثبتة حتى الآن.", color = Muted, fontSize = 13.sp)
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
                Text("أضف إضافات Stremio لعرض مكتبتك ومصادرك هنا.", color = Muted, fontSize = 15.sp)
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
            .background(Brush.horizontalGradient(listOf(Color(0xFF35101F), Color(0xFF170E16), Color(0xFF101015))), RoundedCornerShape(22.dp))
            .border(1.dp, Color(0xFF512235), RoundedCornerShape(22.dp)).padding(30.dp),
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
        Modifier.fillMaxWidth().scale(scale).onFocusChanged { focused = it.isFocused }
            .background(if (active) Color(0xFF421526) else if (focused) Color(0xFF29232A) else Color.Transparent, RoundedCornerShape(12.dp))
            .border(if (focused) 2.dp else 0.dp, if (focused) Color(0xFFD28AA1) else Color.Transparent, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick).focusable().padding(horizontal = 14.dp, vertical = 13.dp)
    ) { Text(label, color = if (active) Silver else Muted, fontSize = 15.sp) }
}

@Composable
private fun ActionTile(label: String, primary: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.05f else 1f, label = "tileScale")
    Box(
        Modifier.scale(scale).onFocusChanged { focused = it.isFocused }
            .background(if (focused) Color(0xFFB02A50) else if (primary) Wine else Panel, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick).focusable().padding(horizontal = 22.dp, vertical = 14.dp)
    ) { Text(label, color = Silver, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun AddonEntry(onInstalled: (StremioAddon) -> Unit) {
    var url by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("الصق رابط Manifest ثم اختر إضافة رابط.") }
    var busy by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BasicTextField(
            value = url, onValueChange = { url = it },
            modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp))
                .border(1.dp, Color(0xFF51414A), RoundedCornerShape(10.dp)).padding(16.dp).focusable(),
            textStyle = TextStyle(color = Silver, fontSize = 15.sp),
            singleLine = true,
            decorationBox = { inner ->
                Box {
                    if (url.isEmpty()) Text("https://example.com/manifest.json", color = Muted, fontSize = 14.sp)
                    inner()
                }
            }
        )
        ActionTile(if (busy) "جارٍ التحقق…" else "إضافة رابط", true) {
            if (!busy) {
                val candidate = url.trim()
                if (!(candidate.startsWith("https://") || candidate.startsWith("http://"))) {
                    message = "الرابط غير صحيح. تأكد أنه يبدأ بـ https:// أو http://"
                } else {
                    busy = true
                    message = "جارٍ الاتصال بالإضافة والتحقق من Manifest…"
                    executor.execute {
                        val result = validateAddon(candidate)
                        mainHandler.post {
                            busy = false
                            result.onSuccess { addon ->
                                onInstalled(addon)
                                message = "تم تثبيت " + addon.name + " بنجاح."
                                url = ""
                            }.onFailure { error ->
                                message = error.message ?: "تعذر تثبيت الإضافة. تحقق من الرابط والاتصال."
                            }
                        }
                    }
                }
            }
        }
        Text(message, color = Muted, fontSize = 13.sp)
    }
}

private fun validateAddon(rawUrl: String): Result<StremioAddon> {
    return try {
        val connection = (URL(rawUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12000
            readTimeout = 12000
            setRequestProperty("Accept", "application/json")
            instanceFollowRedirects = true
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw Exception("الخادم رجّع خطأ HTTP " + code + ". راجع رابط الإضافة.")
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            if (body.length > 1024 * 1024) throw Exception("ملف Manifest أكبر من الحجم المسموح.")
            val manifest = JSONObject(body)
            val id = manifest.optString("id").trim()
            val name = manifest.optString("name").trim()
            val version = manifest.optString("version").trim()
            if (id.isEmpty() || name.isEmpty() || version.isEmpty()) {
                throw Exception("الملف ليس Manifest صالحًا: تأكد من وجود id وname وversion.")
            }
            if (!manifest.has("resources") || !manifest.has("types")) {
                throw Exception("Manifest غير مكتمل: حقلا resources وtypes مطلوبان.")
            }
            Result.success(StremioAddon(name, rawUrl, id))
        } finally {
            connection.disconnect()
        }
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "فشل الاتصال بالإضافة."))
    }
}
