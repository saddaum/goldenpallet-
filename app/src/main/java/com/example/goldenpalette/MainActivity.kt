package com.example.goldenpalette

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GoldenPaletteTheme {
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

    Scaffold(
        containerColor = AppColors.Background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "Golden Palette",
                            fontWeight = FontWeight.Medium,
                            fontSize = 18.sp
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = AppColors.Background,
                        titleContentColor = AppColors.PrimaryText
                    )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(AppColors.Hairline)
                )
            }
        },
        bottomBar = {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(AppColors.Hairline)
                )
                NavigationBar(
                    containerColor = AppColors.Background,
                    tonalElevation = 0.dp
                ) {
                    val itemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AppColors.Accent,
                        selectedTextColor = AppColors.PrimaryText,
                        indicatorColor = AppColors.Raised,
                        unselectedIconColor = AppColors.MutedText,
                        unselectedTextColor = AppColors.MutedText
                    )
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Edit, contentDescription = "Palette") },
                        label = { Text("Palette") },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.Face, contentDescription = "Outfits") },
                        label = { Text("Outfits") },
                        colors = itemColors
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (selectedTab) {
                0 -> DesignStudioScreen(
                    seedHue = seedHue,
                    onHueChange = { seedHue = it }
                )
                1 -> ClothesStudioScreen()
            }
        }
    }
}
