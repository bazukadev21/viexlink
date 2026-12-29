package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ImageUtils
import com.example.ui.theme.VexOutlineBright
import com.example.ui.theme.VexSurfaceHigh

@Composable
fun AvatarImage(
    name: String,
    photoBase64: String = "",
    photoUrl: String = "",
    size: Dp = 44.dp,
    ringWidth: Dp = 1.dp,
    accentColors: List<Color> = listOf(VexOutlineBright, VexOutlineBright),
    modifier: Modifier = Modifier,
) {
    val decodedBitmap = remember(photoBase64) {
        if (photoBase64.isNotBlank()) ImageUtils.decodeBase64ToBitmap(photoBase64)?.asImageBitmap() else null
    }
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "V"

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(
                width = ringWidth,
                brush = Brush.linearGradient(accentColors),
                shape = CircleShape,
            )
            .background(VexSurfaceHigh),
        contentAlignment = Alignment.Center,
    ) {
        when {
            decodedBitmap != null -> {
                Image(
                    bitmap = decodedBitmap,
                    contentDescription = "Foto de $name",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
            }
            photoUrl.isNotBlank() -> {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = "Foto de $name",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                )
            }
            else -> {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}
