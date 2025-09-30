package com.jamilxt.liquidglassbb

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jamilxt.liquidglassbb.ui.components.LiquidGlassBottomBar
import com.jamilxt.liquidglassbb.ui.components.LiquidGlassBottomBarItem
import com.jamilxt.liquidglassbb.ui.theme.LiquidGlassBBTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LiquidGlassBBTheme {
                LiquidGlassBottomBarDemo()
            }
        }
    }
}

@Composable
fun LiquidGlassBottomBarDemo() {
    var selectedIndex by remember { mutableIntStateOf(0) }

    val bottomBarItems = listOf(
        LiquidGlassBottomBarItem(
            icon = Icons.Outlined.Home,
            activeIcon = Icons.Filled.Home,
            label = "Home",
            badge = null
        ),
        LiquidGlassBottomBarItem(
            icon = Icons.Outlined.Search,
            activeIcon = Icons.Filled.Search,
            label = "Search"
        ),
        LiquidGlassBottomBarItem(
            icon = Icons.Outlined.Notifications,
            activeIcon = Icons.Filled.Notifications,
            label = "Notifications",
            badge = 5
        ),
        LiquidGlassBottomBarItem(
            icon = Icons.Outlined.Person,
            activeIcon = Icons.Filled.Person,
            label = "Profile"
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1A2E),
                        Color(0xFF16213E),
                        Color(0xFF0F3460)
                    )
                )
            )
    ) {
        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Liquid Glass Bottom Bar",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Selected: ${bottomBarItems[selectedIndex].label}",
                fontSize = 18.sp,
                color = Color.White.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Features:\n• Frosted glass background\n• Sliding active pill animation\n• Badge support\n• Smooth transitions",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f),
                lineHeight = 20.sp
            )
        }

        // Liquid Glass Bottom Bar
        LiquidGlassBottomBar(
            items = bottomBarItems,
            currentIndex = selectedIndex,
            onTap = { selectedIndex = it },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LiquidGlassBottomBarDemoPreview() {
    LiquidGlassBBTheme {
        LiquidGlassBottomBarDemo()
    }
}