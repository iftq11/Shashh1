package com.mashhad.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.foundation.lazy.list.TvLazyRow
import androidx.tv.foundation.lazy.list.items
import androidx.tv.material3.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MashhadAppScreen()
            }
        }
    }
}

@Composable
fun MashhadAppScreen() {
    val bg = Color(0xFF10131B)
    val surface = Color(0xFF1C2027)
    val textPrimary = Color(0xFFE0E2ED)
    val textMuted = Color(0xFFC0C6D6)
    val accent = Color(0xFF3E90FF)

    val items = listOf(
        "كثبان: الجزء الثاني" to "4K Dolby Vision",
        "صدى المدار" to "HDR10 • موسم ١",
        "ظلال طوكيو" to "4K UHD",
        "حصن الرمال" to "1080p • موسم ٢"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .padding(48.dp),
        verticalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "مَشهد", color = textPrimary, fontSize = 32.sp)
            Text(text = "الرئيسية  •  الأفلام  •  المسلسلات  •  المكتبة  •  الإضافات", color = textMuted, fontSize = 16.sp)
        }

        Text(text = "متابعة المشاهدة", color = textPrimary, fontSize = 24.sp)

        TvLazyRow(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            items(items) { (title, quality) ->
                var focused by remember { mutableStateOf(false) }
                val scale by animateFloatAsState(if (focused) 1.05f else 1f, label = "cardScale")

                Box(
                    modifier = Modifier
                        .width(300.dp)
                        .height(180.dp)
                        .scale(scale)
                        .onFocusChanged { focused = it.isFocused }
                        .background(surface, RoundedCornerShape(16.dp))
                        .border(
                            width = if (focused) 2.dp else 1.dp,
                            color = if (focused) accent else Color(0xFF414754),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .focusable()
                        .padding(20.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = quality, color = accent, fontSize = 12.sp)
                        Text(text = title, color = textPrimary, fontSize = 20.sp)
                    }
                }
            }
        }
    }
}
