package com.example.goldenpalette

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFD4AF37),
                    background = Color(0xFF121212),
                    surface = Color(0xFF1E1E1E)
                )
            ) {
                GoldenPaletteApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoldenPaletteApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var seedHue by remember { mutableFloatStateOf(45f) }
    val currentPalette = remember(seedHue) { generateGoldenPalette(seedHue) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Golden Palette Studio", color = Color(0xFFD4AF37)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF181818))
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF181818)) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Build, contentDescription = "Design") },
                    label = { Text("Design Live") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Face, contentDescription = "Clothes") },
                    label = { Text("Clothes Live") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (selectedTab) {
                0 -> DesignStudioScreen(
                    palette = currentPalette,
                    seedHue = seedHue,
                    onHueChange = { seedHue = it }
                )
                1 -> ClothesStudioScreen(
                    palette = currentPalette,
                    onSkinToneDetected = { detectedHue -> seedHue = detectedHue }
                )
            }
        }
    }
}

