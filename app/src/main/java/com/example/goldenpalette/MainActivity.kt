package com.example.goldenpalette

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF5F6F8)) {
                    GoldenStudioRoot()
                }
            }
        }
    }
}

@Composable
fun GoldenStudioRoot() {
    var appMode by remember { mutableStateOf<String?>(null) }

    when (appMode) {
        null -> ModeSelectionScreen(onSelectMode = { appMode = it })
        "DESIGN" -> DesignStudioScreen(
            onSwitchMode = { appMode = "CLOTHES" },
            onHome = { appMode = null }
        )
        "CLOTHES" -> ClothesStylingScreen(
            onSwitchMode = { appMode = "DESIGN" },
            onHome = { appMode = null }
        )
    }
}

@Composable
fun ModeSelectionScreen(onSelectMode: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Golden Ratio Studio",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Choose what you are designing today",
            fontSize = 15.sp,
            color = Color(0xFF5F6368)
        )
        Spacer(modifier = Modifier.height(32.dp))

        ModeCard(
            title = "Graphic & UI Design",
            subtitle = "Photoshop picker, Golden Ratio palette & live Website, Mobile App, Brochure, and Brand Card previews.",
            accentColor = Color(0xFF1A73E8),
            onClick = { onSelectMode("DESIGN") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        ModeCard(
            title = "Clothes Mode",
            subtitle = "Camera skin scanner, tailored menswear colors, live outfit preview & 61.8% / 23.6% / 14.6% proportions.",
            accentColor = Color(0xFF2E8B57),
            onClick = { onSelectMode("CLOTHES") }
        )
    }
}

@Composable
fun ModeCard(title: String, subtitle: String, accentColor: Color, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(68.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accentColor)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A1A))
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = subtitle, fontSize = 13.sp, color = Color(0xFF555555), lineHeight = 18.sp)
            }
        }
    }
}
