package com.fitbs.app.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fitbs.app.ui.theme.BlackDeep
import com.fitbs.app.ui.theme.FitBSSpacing
import com.fitbs.app.ui.theme.FitBSType
import com.fitbs.app.ui.theme.OrangePrimary
import com.fitbs.app.ui.theme.OrangeSecondary

/** FitBS geometric mark: an angular "F"/lightning silhouette in orange gradient. */
@Composable
fun FitBSLogoMark(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(BlackDeep),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(40.dp)) {
            val w = size.width
            val h = size.height
            val brush = Brush.linearGradient(
                colors = listOf(OrangeSecondary, OrangePrimary),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
            val path = Path().apply {
                moveTo(w * 0.24f, h * 0.08f)
                lineTo(w * 0.78f, h * 0.08f)
                lineTo(w * 0.78f, h * 0.27f)
                lineTo(w * 0.46f, h * 0.27f)
                lineTo(w * 0.42f, h * 0.44f)
                lineTo(w * 0.70f, h * 0.44f)
                lineTo(w * 0.70f, h * 0.62f)
                lineTo(w * 0.37f, h * 0.62f)
                lineTo(w * 0.30f, h * 0.92f)
                lineTo(w * 0.10f, h * 0.92f)
                lineTo(w * 0.24f, h * 0.08f)
                close()
            }
            drawPath(path = path, brush = brush)
            drawLine(
                color = OrangeSecondary,
                start = Offset(w * 0.56f, h * 0.70f),
                end = Offset(w * 0.86f, h * 0.70f),
                strokeWidth = 4f
            )
            drawLine(
                color = OrangeSecondary,
                start = Offset(w * 0.50f, h * 0.84f),
                end = Offset(w * 0.78f, h * 0.84f),
                strokeWidth = 4f
            )
        }
    }
}

@Composable
fun FitBSBrandHeader(
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FitBSLogoMark()
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                text = "FITBS",
                style = FitBSType.Wordmark,
                color = OrangePrimary
            )
            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun FitBSAvatar(
    name: String,
    photoBitmap: Bitmap? = null,
    size: androidx.compose.ui.unit.Dp = 52.dp,
    modifier: Modifier = Modifier
) {
    val initials = name.trim().split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "FB" }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(OrangePrimary.copy(alpha = 0.35f), OrangeSecondary.copy(alpha = 0.12f))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (photoBitmap != null) {
            androidx.compose.foundation.Image(
                bitmap = photoBitmap.asImageBitmap(),
                contentDescription = "Foto de perfil de $name",
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.size(size)
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleLarge,
                color = OrangePrimary
            )
        }
    }
}

@Composable
fun FitBSEyebrow(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 18.dp, height = 3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(OrangePrimary)
        )
        Text(
            text = text.uppercase(),
            style = FitBSType.Eyebrow,
            color = OrangePrimary
        )
    }
}

@Composable
fun FitBSScreenHeader(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            FitBSEyebrow(eyebrow)
            Spacer(Modifier.height(FitBSSpacing.EyebrowToTitle))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Spacer(Modifier.height(FitBSSpacing.TitleToSubtitle))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun FitBSSectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            androidx.compose.material3.TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    color = OrangePrimary,
                    style = FitBSType.TextButton
                )
            }
        }
    }
}

@Composable
fun FitBSBackTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Orange decorative hairline used to separate visual blocks without extra cards. */
@Composable
fun FitBSDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    )
}

/** Subtle orange accent bar for highlighted rows. */
@Composable
fun FitBSAccentBar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width = 3.dp, height = 36.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(
                Brush.verticalGradient(listOf(OrangeSecondary, OrangePrimary))
            )
    )
}
