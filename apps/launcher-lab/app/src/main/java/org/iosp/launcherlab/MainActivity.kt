package org.iosp.launcherlab

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.WindowCompat

private val IconShape = RoundedCornerShape(percent = 23)
private val Wallpaper = Brush.verticalGradient(
    listOf(Color(0xFF16233F), Color(0xFF3C2A63), Color(0xFF181526))
)

data class AppEntry(val label: String, val icon: Bitmap, val component: ComponentName)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            val apps = remember { loadApps(this) }
            HomeScreen(apps) { app ->
                startActivity(
                    Intent(Intent.ACTION_MAIN)
                        .addCategory(Intent.CATEGORY_LAUNCHER)
                        .setComponent(app.component)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }
}

private fun loadApps(context: Context): List<AppEntry> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val infos = pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
    return infos.mapNotNull { info ->
        val activity = info.activityInfo ?: return@mapNotNull null
        AppEntry(
            label = info.loadLabel(pm).toString(),
            icon = info.loadIcon(pm).toBitmap(192, 192),
            component = ComponentName(activity.packageName, activity.name)
        )
    }.sortedBy { it.label.lowercase() }
}

@Composable
private fun HomeScreen(apps: List<AppEntry>, onLaunch: (AppEntry) -> Unit) {
    val dock = apps.take(4)
    val grid = apps.drop(4).take(24)
    Box(Modifier.fillMaxSize().background(Wallpaper)) {
        Column(Modifier.fillMaxSize().systemBarsPadding().padding(horizontal = 18.dp)) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(top = 24.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(grid, key = { it.component.flattenToString() }) { app ->
                    AppIcon(app, 62.dp) { onLaunch(app) }
                }
            }
            PageDots()
            Spacer(Modifier.height(10.dp))
            Dock(dock, onLaunch)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PageDots() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        repeat(3) { index ->
            Box(
                Modifier.padding(horizontal = 4.dp).size(6.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(Color.White.copy(alpha = if (index == 0) 0.95f else 0.35f))
            )
        }
    }
}

@Composable
private fun Dock(apps: List<AppEntry>, onLaunch: (AppEntry) -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.26f), Color.White.copy(alpha = 0.10f))
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(32.dp))
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        apps.forEach { app ->
            AppIcon(app, 56.dp, showLabel = false) { onLaunch(app) }
        }
    }
}

@Composable
private fun AppIcon(app: AppEntry, size: Dp, showLabel: Boolean = true, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(size).clip(IconShape).clickable(onClick = onClick)) {
            Image(
                bitmap = app.icon.asImageBitmap(),
                contentDescription = app.label,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.28f),
                        0.45f to Color.White.copy(alpha = 0.04f),
                        1f to Color.Transparent
                    )
                )
            )
            Box(Modifier.fillMaxSize().border(0.5.dp, Color.White.copy(alpha = 0.22f), IconShape))
        }
        if (showLabel) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = app.label,
                color = Color.White,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(shadow = Shadow(Color.Black.copy(alpha = 0.45f), blurRadius = 6f))
            )
        }
    }
}
