package com.example.setwallpaperactivity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
class SetWallpaperActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                WallpaperGrid(
                    wallpapers = listOf(
                        Wallpaper(R.raw.wallpaper, R.drawable.wall),
                        Wallpaper(R.raw.wallpaper2, R.drawable.wall2),
                        Wallpaper(R.raw.wallpaper3, R.drawable.wall3),
                        Wallpaper(R.raw.wallpaper4, R.drawable.wall4)
                    )
                )
            }
        }
    }
}
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WallpaperGrid(wallpapers: List<Wallpaper>) {
    val context = LocalContext.current // Get context inside composable
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        items(wallpapers) { wallpaper ->
            Card(
                modifier = Modifier
                    .padding(8.dp)
                    .height(200.dp)
                    .clip(RectangleShape)
                    .clickable {
                        // Create intent and start PreviewActivity on click
                        val intent = Intent(context, WallpaperPreviewActivity::class.java).apply {
                            putExtra("VIDEO_RES_ID", wallpaper.videoRes)
                        }
                        context.startActivity(intent)
                    }
            ) {
                Image(
                    painter = painterResource(id = wallpaper.thumbnailRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}