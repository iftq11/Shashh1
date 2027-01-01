package com.mashhad.tv

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusGroup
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onPreviewKeyEvent

private val Ink = Color(0xFF08090D)
private val Panel = Color(0xFF17151B)
private val Wine = Color(0xFF8F183B)
private val Silver = Color(0xFFF4F0F2)
private val Muted = Color(0xFFAAA2A8)
private val executor = Executors.newSingleThreadExecutor()
private val mainHandler = Handler(Looper.getMainLooper())

data class StremioAddon(val name: String, val url: String, val id: String)
private data class CatalogTitle(val title: String, val type: String, val poster: String, val id: String)
private data class ShelfItem(val title: String, val subtitle: String, val colors: List<Color>, val symbol: String)

private val demoShelves = listOf(
    "أكمل المشاهدة" to listOf(
        ShelfItem("الفصل الأخير", "دراما • 2026", listOf(Color(0xFF54233A), Color(0xFF17121D)), "01"),
        ShelfItem("ما وراء الليل", "غموض • 2025", listOf(Color(0xFF183A48), Color(0xFF10151E)), "02"),
        ShelfItem("خط العودة", "أكشن • 2026", listOf(Color(0xFF69412C), Color(0xFF1B1516)), "03"),
        ShelfItem("المدينة", "تشويق • 2025", listOf(Color(0xFF35365A), Color(0xFF12131D)), "04")
    ),
    "مختارات مَشهد" to listOf(
        ShelfItem("رحلة بعيدة", "مغامرة • فيلم", listOf(Color(0xFF38616A), Color(0xFF151B23)), "05"),
        ShelfItem("ظلّ القمر", "خيال • فيلم", listOf(Color(0xFF4D315F), Color(0xFF17121F)), "06"),
        ShelfItem("آخر محطة", "دراما • مسلسل", listOf(Color(0xFF72513A), Color(0xFF21191B)), "07"),
        ShelfItem("نبض", "إثارة • مسلسل", listOf(Color(0xFF7A2942), Color(0xFF1D121B)), "08")
    ),
    "الأكثر مشاهدة" to listOf(
        ShelfItem("المواجهة", "أكشن • فيلم", listOf(Color(0xFF653A2B), Color(0xFF17151A)), "09"),
        ShelfItem("المنعطف", "تشويق • مسلسل", listOf(Color(0xFF314C60), Color(0xFF111820)), "10"),
        ShelfItem("أرض بعيدة", "مغامرة • فيلم", listOf(Color(0xFF58603A), Color(0xFF171B16)), "11"),
        ShelfItem("ليلة صفر", "غموض • مسلسل", listOf(Color(0xFF493A65), Color(0xFF14131D)), "12")
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MashhadHome() }
    }
}

@Composable
private fun MashhadHome() {
    var selected by remember { mutableStateOf("الرئيسية") }
    var expanded by remember { mutableStateOf(false) }
    var selectedWork by remember { mutableStateOf<ShelfItem?>(null) }
    var focusedWork by remember { mutableStateOf<ShelfItem?>(null) }
    BackHandler { when { selectedWork != null -> selectedWork = null; expanded -> expanded = false; selected != "الرئيسية" -> selected = "الرئيسية"; else -> Unit } }
    val tabs = listOf("الرئيسية", "الأفلام", "المسلسلات", "بحث", "الإضافات")
    val installed = remember { mutableStateListOf<StremioAddon>() }
    val catalogTitles = remember { mutableStateListOf<CatalogTitle>() }
    var catalogMessage by remember { mutableStateOf("لم يتم تحميل كتالوج بعد.") }
    val prefs = LocalContext.current.getSharedPreferences("mashhad_addons", 0)

    LaunchedEffect(Unit) {
        try {
            val array = JSONArray(prefs.getString("items", "[]") ?: "[]")
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                installed.add(StremioAddon(item.optString("name"), item.optString("url"), item.optString("id")))
            }
        } catch (_: Exception) { }
    }

    Box(Modifier.fillMaxSize().background(Ink)) {
        Box(Modifier.fillMaxSize()) {
            if (selectedWork != null) DetailScreen(selectedWork!!, onBack = { selectedWork = null })
            else when (selected) {
                "الإضافات" -> AddonsScreen(installed, prefs, catalogTitles, catalogMessage) { addon ->\n                    catalogMessage = "جارٍ تحميل كتالوجات ${addon.name}…"\n                    executor.execute {\n                        val result = fetchAddonCatalogs(addon)\n                        mainHandler.post {\n                            result.onSuccess { rows -> catalogTitles.clear(); catalogTitles.addAll(rows); catalogMessage = "تم تحميل ${rows.size} عمل من ${addon.name}." }\n                                .onFailure { catalogMessage = it.message ?: "تعذر تحميل الكتالوج." }\n                        }\n                    }\n                }
                "بحث" -> SearchScreen()
                "الإعدادات" -> SettingsScreen()
                else -> HomeBrowse(selected, focusedWork, onFocus = { focusedWork = it }, onSelect = { selectedWork = it })
            }
        }
        if (!expanded) {
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 8.dp).size(width = 44.dp, height = 66.dp)
                .clip(RoundedCornerShape(14.dp)).background(Color(0xDD21141D))
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionRight) { expanded = true; true } else false
                }.clickable { expanded = true }.focusable(), contentAlignment = Alignment.Center) {
                Text("م", color = Color(0xFFE0A1B5), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        if (expanded) {
            Row(Modifier.fillMaxSize()) {
                Spacer(Modifier.weight(1f).fillMaxHeight().clickable { expanded = false })
                Column(Modifier.width(236.dp).fillMaxHeight().background(Brush.verticalGradient(listOf(Color(0xF51B151E), Color(0xF50A090E))))
                    .padding(horizontal = 18.dp, vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(13.dp), horizontalAlignment = Alignment.Start) {
                    Text("م", color = Color(0xFFE0A1B5), fontSize = 38.sp, fontWeight = FontWeight.Black)
                    Text("مَشهد", color = Silver, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("سينما بيتك", color = Color(0xFFD28AA1), fontSize = 10.sp)
                    Spacer(Modifier.height(18.dp))
                    tabs.forEachIndexed { index, tab ->
                        SideNavItem(tab, listOf("⌂", "▣", "▤", "⌕", "＋")[index], selected == tab, true) { selected = tab; selectedWork = null; expanded = false }
                    }
                    SideNavItem("الإعدادات", "⚙", selected == "الإعدادات", true) { selected = "الإعدادات"; selectedWork = null; expanded = false }
                    Spacer(Modifier.weight(1f))
                    Text("M A S H H A D", color = Color(0xFF655B63), fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
private fun SideNavItem(label: String, icon: String, active: Boolean, expanded: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.07f else 1f, label = "sideFocus")
    Row(
        Modifier.fillMaxWidth().scale(scale).onFocusChanged { focused = it.isFocused }
            .clip(RoundedCornerShape(13.dp))
            .background(if (active) Color(0xFF542037) else if (focused) Color(0xFF30242D) else Color.Transparent)
            .border(if (focused) 2.dp else 0.dp, if (focused) Color(0xFFD28AA1) else Color.Transparent, RoundedCornerShape(13.dp))
            .clickable(onClick = onClick).focusable().padding(horizontal = 13.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Text(icon, color = if (active) Silver else Muted, fontSize = 20.sp)
        AnimatedVisibility(expanded) { Text(label, color = if (active) Silver else Muted, fontSize = 14.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal) }
    }
}

@Composable
private fun HomeBrowse(section: String, focusedWork: ShelfItem?, onFocus: (ShelfItem?) -> Unit, onSelect: (ShelfItem) -> Unit) {
    val shelves = when (section) {
        "الأفلام" -> listOf(demoShelves[1], demoShelves[2])
        "المسلسلات" -> listOf(demoShelves[0], demoShelves[2])
        else -> demoShelves
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        HeroFeature(focusedWork, onClick = { onSelect(focusedWork ?: shelves.first().second.first()) })
        Spacer(Modifier.height(18.dp))
        Column(Modifier.padding(horizontal = 48.dp)) {
            Text(when (section) { "الأفلام" -> "الأفلام"; "المسلسلات" -> "المسلسلات"; else -> "شاهد شيئًا يستحق وقتك" }, color = Silver, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("اكتشف عالمًا جديدًا في كل مرة", color = Muted, fontSize = 12.sp)
        }
        Spacer(Modifier.height(12.dp))
        shelves.forEach { (title, shelfItems) ->
            Column(Modifier.padding(horizontal = 48.dp)) {
                Text(title, color = Silver, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                LazyRow(modifier = Modifier.focusGroup(), horizontalArrangement = Arrangement.spacedBy(16.dp), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp)) {
                    items(shelfItems) { item -> PosterCard(item, onFocus = { onFocus(item) }) { onSelect(item) } }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun HeroFeature(item: ShelfItem?, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.015f else 1f, label = "heroFocus")
    Box(
        Modifier.fillMaxWidth().height(420.dp).scale(scale).onFocusChanged { focused = it.isFocused }
            .background(Brush.linearGradient(item?.colors ?: listOf(Color(0xFF62263F), Color(0xFF291725), Color(0xFF10131A))))
            .clickable(onClick = onClick).focusable()
    ) {
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xEE0A0A0F), Color(0x99200F1A), Color(0x22100F16)))))
        Column(Modifier.align(Alignment.CenterStart).padding(start = 30.dp, end = 28.dp).widthIn(max = 470.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (item == null) "مَشهد ORIGINAL" else "مختارات مَشهد", color = Color(0xFFE0A1B5), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(item?.title ?: "ليلتك… لها حكاية", color = Silver, fontSize = 38.sp, fontWeight = FontWeight.ExtraBold)
            Text(item?.subtitle ?: "اكتشف حكايتك القادمة.", color = Color(0xFFD0C6CC), fontSize = 14.sp)
            Spacer(Modifier.height(5.dp))
            Text("استكشف الآن   ›", color = Silver, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(RoundedCornerShape(9.dp)).background(Wine).padding(horizontal = 18.dp, vertical = 11.dp))
        }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xAA08090D), Ink))))
    }
}

@Composable
private fun PosterCard(item: ShelfItem, onFocus: () -> Unit, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.08f else 1f, label = "posterFocus")
    Column(Modifier.width(156.dp).scale(scale)) {
        Box(
            Modifier.fillMaxWidth().height(202.dp).clip(RoundedCornerShape(13.dp))
                .background(Brush.verticalGradient(item.colors))
                .border(if (focused) 3.dp else 1.dp, if (focused) Color(0xFFE4A4B9) else Color(0xFF40323A), RoundedCornerShape(13.dp))
                .onFocusChanged { focused = it.isFocused; if (it.isFocused) onFocus() }
                .clickable(onClick = onClick).focusable(),
            contentAlignment = Alignment.Center
        ) {
            Text(item.symbol, color = Color(0x55FFFFFF), fontSize = 58.sp, fontWeight = FontWeight.Black)
            Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(72.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD09090D)))))
            Text("مَشهد", Modifier.align(Alignment.BottomStart).padding(12.dp), color = Silver, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text(item.title, color = Silver, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        Text(item.subtitle, color = Muted, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun DetailScreen(item: ShelfItem, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).background(Ink)) {
        Box(Modifier.fillMaxWidth().height(500.dp).background(Brush.verticalGradient(item.colors + listOf(Ink)))) {
            Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xDD08090D), Color(0x5508090D), Color.Transparent))))
            Column(Modifier.align(Alignment.CenterStart).padding(horizontal = 52.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Text("‹  رجوع", color = Color(0xFFD7A0B2), fontSize = 15.sp, modifier = Modifier.clickable(onClick = onBack).focusable())
                Spacer(Modifier.height(42.dp))
                Text("مَشهد", color = Color(0xFFE0A1B5), fontSize = 12.sp)
                Text(item.title, color = Silver, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                Text(item.subtitle, color = Muted, fontSize = 14.sp)
                Text("تفاصيل العمل ومصادر المشاهدة", color = Silver, fontSize = 13.sp)
            }
        }
        Column(Modifier.padding(horizontal = 52.dp, vertical = 28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("عن العمل", color = Silver, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("تفاصيل هذا العمل ستظهر هنا عند ربط كتالوجات الإضافات.", color = Muted, fontSize = 13.sp)
        }
    }
}

@Composable
private fun SettingsScreen() {
    Column(Modifier.fillMaxSize().padding(42.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("الإعدادات", color = Silver, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("إعدادات مَشهد", color = Color(0xFFD28AA1), fontSize = 16.sp)
        Text("سيتم إضافة خيارات الصورة والصوت والترجمة والتحكم لاحقًا.", color = Muted, fontSize = 14.sp)
        Text("مَشهد • إصدار تجريبي", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun SearchScreen() {
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(36.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("ابحث في مَشهد", color = Silver, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        BasicTextField(query, { query = it }, Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).padding(18.dp),
            textStyle = TextStyle(color = Silver, fontSize = 18.sp), singleLine = true,
            decorationBox = { inner -> Box { if (query.isEmpty()) Text("اسم فيلم أو مسلسل…", color = Muted); inner() } })
        Text("البحث في كتالوجات الإضافات يتطلب ربط موارد catalog.", color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun AddonsScreen(installed: MutableList<StremioAddon>, prefs: android.content.SharedPreferences, catalogTitles: List<CatalogTitle>, catalogMessage: String, onLoadCatalog: (StremioAddon) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(34.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("إضافات Stremio", color = Silver, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("أضف رابط Manifest لإضافة متوافقة. يتم التحقق من بياناتها وحفظها على الجهاز.", color = Muted, fontSize = 13.sp)
        SmallAction("تجربة كتالوجات Cinemeta") {\n            val demo = StremioAddon("Cinemeta", "https://v3-cinemeta.strem.io/manifest.json", "com.linvo.cinemeta")\n            if (installed.none { it.url == demo.url }) { installed.add(demo); saveAddons(installed, prefs) }\n            onLoadCatalog(demo)\n        }\n        AddonEntry { addon ->
            if (installed.none { it.url == addon.url }) installed.add(addon)
            saveAddons(installed, prefs)
        }
        Text("الإضافات المثبّتة  •  ${installed.size}", color = Silver, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        if (installed.isEmpty()) Text("لا توجد إضافات مثبتة حتى الآن.", color = Muted, fontSize = 13.sp)
        installed.toList().forEach { addon ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Panel).padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(addon.name, color = Silver, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(addon.url, color = Muted, fontSize = 10.sp, maxLines = 1)
                }
                SmallAction("حذف") {
                    installed.remove(addon)
                    saveAddons(installed, prefs)
                }
            }
        }
        Text(catalogMessage, color = Color(0xFFD39AAE), fontSize = 12.sp)\n        if (catalogTitles.isNotEmpty()) {\n            Text("نتائج الكتالوج", color = Silver, fontSize = 19.sp, fontWeight = FontWeight.Bold)\n            catalogTitles.forEach { row ->\n                Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(9.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {\n                    Column(Modifier.weight(1f)) { Text(row.title, color = Silver, fontSize = 13.sp, fontWeight = FontWeight.SemiBold); Text(row.type + " • " + row.id, color = Muted, fontSize = 10.sp) }\n                }\n            }\n        }
    }
}

private fun saveAddons(installed: List<StremioAddon>, prefs: android.content.SharedPreferences) {
    val array = JSONArray()
    installed.forEach { a -> array.put(JSONObject().put("name", a.name).put("url", a.url).put("id", a.id)) }
    prefs.edit().putString("items", array.toString()).apply()
}

@Composable
private fun AddonEntry(onInstalled: (StremioAddon) -> Unit) {
    var url by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("الصق رابط Manifest ثم اختر تثبيت.") }
    var busy by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BasicTextField(url, { url = it }, Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFF51414A), RoundedCornerShape(10.dp)).padding(16.dp),
            textStyle = TextStyle(color = Silver, fontSize = 15.sp), singleLine = true,
            decorationBox = { inner -> Box { if (url.isEmpty()) Text("https://example.com/manifest.json", color = Muted); inner() } })
        SmallAction(if (busy) "جارٍ التحقق…" else "تثبيت الإضافة") {
            if (!busy) {
                val candidate = url.trim()
                if (!(candidate.startsWith("https://") || candidate.startsWith("http://"))) message = "الرابط غير صحيح."
                else {
                    busy = true
                    message = "جارٍ التحقق من Manifest…"
                    executor.execute {
                        val result = validateAddon(candidate)
                        mainHandler.post {
                            busy = false
                            result.onSuccess { addon ->
                                onInstalled(addon)
                                message = "تم تثبيت ${addon.name} بنجاح."
                                url = ""
                            }.onFailure { message = it.message ?: "تعذر تثبيت الإضافة." }
                        }
                    }
                }
            }
        }
        Text(message, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun SmallAction(label: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(Modifier.onFocusChanged { focused = it.isFocused }.clip(RoundedCornerShape(10.dp))
        .background(if (focused) Color(0xFFB02A50) else Wine).clickable(onClick = onClick).focusable()
        .padding(horizontal = 19.dp, vertical = 12.dp)) {
        Text(label, color = Silver, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

private fun fetchAddonCatalogs(addon: StremioAddon): Result<List<CatalogTitle>> {
    return try {
        val manifestConnection = (URL(addon.url).openConnection() as HttpURLConnection).apply { connectTimeout = 12000; readTimeout = 12000 }
        val manifest = try { JSONObject(manifestConnection.inputStream.bufferedReader().use { it.readText() }) } finally { manifestConnection.disconnect() }
        val catalogs = manifest.optJSONArray("catalogs") ?: JSONArray()
        if (catalogs.length() == 0) throw Exception("الإضافة لا تعرّف أي كتالوج في Manifest.")
        val base = addon.url.substringBefore('?').removeSuffix("/manifest.json").removeSuffix("/")
        val output = mutableListOf<CatalogTitle>()
        for (i in 0 until minOf(catalogs.length(), 4)) {
            val catalog = catalogs.optJSONObject(i) ?: continue
            val type = catalog.optString("type")
            val id = catalog.optString("id")
            if (type.isBlank() || id.isBlank()) continue
            val endpoint = URL("$base/catalog/$type/$id.json")
            val connection = endpoint.openConnection() as HttpURLConnection
            connection.connectTimeout = 12000; connection.readTimeout = 12000
            try {
                val response = connection.responseCode
                if (response !in 200..299) continue
                val root = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                val metas = root.optJSONArray("metas") ?: JSONArray()
                for (j in 0 until metas.length()) {
                    val meta = metas.optJSONObject(j) ?: continue
                    val title = meta.optString("name").ifBlank { meta.optString("title") }
                    if (title.isNotBlank()) output.add(CatalogTitle(title, meta.optString("type", type), meta.optString("poster"), meta.optString("id")))
                    if (output.size >= 32) break
                }
            } finally { connection.disconnect() }
            if (output.size >= 32) break
        }
        if (output.isEmpty()) throw Exception("تم الاتصال بالإضافة لكن لم تُرجع أي نتائج كتالوج.")
        Result.success(output)
    } catch (e: Exception) { Result.failure(Exception(e.message ?: "تعذر جلب كتالوج الإضافة.")) }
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
            if (code !in 200..299) throw Exception("الخادم رجّع خطأ HTTP $code.")
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            if (body.length > 1024 * 1024) throw Exception("ملف Manifest أكبر من الحجم المسموح.")
            val manifest = JSONObject(body)
            val id = manifest.optString("id").trim()
            val name = manifest.optString("name").trim()
            val version = manifest.optString("version").trim()
            if (id.isEmpty() || name.isEmpty() || version.isEmpty()) throw Exception("Manifest غير صالح: الحقول id وname وversion مطلوبة.")
            if (!manifest.has("resources") || !manifest.has("types")) throw Exception("Manifest غير مكتمل: resources وtypes مطلوبان.")
            Result.success(StremioAddon(name, rawUrl, id))
        } finally { connection.disconnect() }
    } catch (e: Exception) { Result.failure(Exception(e.message ?: "فشل الاتصال بالإضافة.")) }
}
