package com.fitbs.app.ui.screens.training

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fitbs.app.data.local.entity.ExerciseEntity
import com.fitbs.app.ui.theme.FitBSSpacing
import com.fitbs.app.ui.theme.FitBSType
import com.fitbs.app.ui.theme.OrangePrimary
import com.fitbs.app.ui.theme.OrangeSecondary

enum class GuidePhase { START, END }

/**
 * Shows a local exercise image when present (res/drawable/exercise_<slug>_start|end
 * or a name stored on the exercise), otherwise renders a distinct technique diagram
 * for the exercise's movement pattern and phase. Never claims to be a photo.
 */
@Composable
fun ExerciseDiagram(
    exercise: ExerciseEntity,
    phase: GuidePhase,
    modifier: Modifier = Modifier,
    showCaption: Boolean = true
) {
    val context = LocalContext.current
    val guide = ExerciseVisuals.guide(exercise)
    val res = ExerciseVisuals.resolveImage(context, exercise, phase == GuidePhase.END)
    val label = if (phase == GuidePhase.START) guide.startLabel else guide.endLabel
    val description = if (phase == GuidePhase.START) guide.startingPosition else guide.movement

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center
        ) {
            if (res != 0) {
                Image(
                    painter = painterResource(res),
                    contentDescription = "$label de ${exercise.name}",
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                MovementPoseCanvas(
                    pattern = guide.pattern,
                    isEnd = phase == GuidePhase.END,
                    modifier = Modifier.matchParentSize()
                )
            }
            Text(
                text = label.uppercase(),
                style = FitBSType.Eyebrow,
                color = OrangePrimary,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        if (showCaption) {
            Spacer(Modifier.height(FitBSSpacing.CardTitleToSubtitle))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Start
            )
        }
    }
}

private data class Pose(
    val head: Offset,
    val shoulder: Offset,
    val hip: Offset,
    val knee: Offset,
    val ankle: Offset,
    val elbow: Offset,
    val hand: Offset,
    val bar: Pair<Offset, Offset>? = null,
    val bench: Pair<Offset, Offset>? = null
)

private fun pt(x: Float, y: Float) = Offset(x, y)

private fun poseFor(pattern: MovementPattern, isEnd: Boolean): Pose = when (pattern) {
    MovementPattern.PRESS -> if (!isEnd) Pose(
        pt(0.16f, 0.52f), pt(0.28f, 0.58f), pt(0.55f, 0.60f), pt(0.62f, 0.76f), pt(0.66f, 0.88f),
        pt(0.30f, 0.42f), pt(0.32f, 0.24f),
        bar = pt(0.20f, 0.24f) to pt(0.56f, 0.24f),
        bench = pt(0.22f, 0.66f) to pt(0.62f, 0.66f)
    ) else Pose(
        pt(0.16f, 0.52f), pt(0.28f, 0.58f), pt(0.55f, 0.60f), pt(0.62f, 0.76f), pt(0.66f, 0.88f),
        pt(0.40f, 0.56f), pt(0.32f, 0.52f),
        bar = pt(0.20f, 0.52f) to pt(0.56f, 0.52f),
        bench = pt(0.22f, 0.66f) to pt(0.62f, 0.66f)
    )
    MovementPattern.SQUAT -> if (!isEnd) Pose(
        pt(0.50f, 0.20f), pt(0.50f, 0.32f), pt(0.50f, 0.56f), pt(0.50f, 0.72f), pt(0.50f, 0.88f),
        pt(0.62f, 0.36f), pt(0.66f, 0.26f),
        bar = pt(0.40f, 0.26f) to pt(0.66f, 0.26f)
    ) else Pose(
        pt(0.38f, 0.34f), pt(0.43f, 0.45f), pt(0.42f, 0.66f), pt(0.62f, 0.72f), pt(0.50f, 0.88f),
        pt(0.55f, 0.48f), pt(0.62f, 0.36f),
        bar = pt(0.34f, 0.36f) to pt(0.62f, 0.36f)
    )
    MovementPattern.LUNGE -> if (!isEnd) Pose(
        pt(0.50f, 0.20f), pt(0.50f, 0.32f), pt(0.50f, 0.56f), pt(0.50f, 0.72f), pt(0.50f, 0.88f),
        pt(0.46f, 0.48f), pt(0.44f, 0.62f)
    ) else Pose(
        pt(0.50f, 0.30f), pt(0.50f, 0.42f), pt(0.50f, 0.62f), pt(0.66f, 0.72f), pt(0.72f, 0.88f),
        pt(0.46f, 0.56f), pt(0.44f, 0.68f)
    )
    MovementPattern.HINGE -> if (!isEnd) Pose(
        pt(0.50f, 0.20f), pt(0.50f, 0.32f), pt(0.50f, 0.56f), pt(0.50f, 0.72f), pt(0.50f, 0.88f),
        pt(0.54f, 0.48f), pt(0.54f, 0.64f)
    ) else Pose(
        pt(0.68f, 0.42f), pt(0.62f, 0.48f), pt(0.44f, 0.60f), pt(0.52f, 0.74f), pt(0.50f, 0.88f),
        pt(0.64f, 0.64f), pt(0.62f, 0.76f)
    )
    MovementPattern.PULL -> if (!isEnd) Pose(
        pt(0.50f, 0.20f), pt(0.50f, 0.32f), pt(0.50f, 0.56f), pt(0.50f, 0.72f), pt(0.50f, 0.88f),
        pt(0.50f, 0.50f), pt(0.50f, 0.66f),
        bar = pt(0.34f, 0.66f) to pt(0.66f, 0.66f)
    ) else Pose(
        pt(0.50f, 0.20f), pt(0.50f, 0.32f), pt(0.50f, 0.56f), pt(0.50f, 0.72f), pt(0.50f, 0.88f),
        pt(0.62f, 0.42f), pt(0.60f, 0.34f),
        bar = pt(0.34f, 0.34f) to pt(0.66f, 0.34f)
    )
    MovementPattern.CURL -> if (!isEnd) Pose(
        pt(0.46f, 0.20f), pt(0.46f, 0.32f), pt(0.46f, 0.56f), pt(0.46f, 0.72f), pt(0.46f, 0.88f),
        pt(0.46f, 0.50f), pt(0.46f, 0.66f)
    ) else Pose(
        pt(0.46f, 0.20f), pt(0.46f, 0.32f), pt(0.46f, 0.56f), pt(0.46f, 0.72f), pt(0.46f, 0.88f),
        pt(0.46f, 0.50f), pt(0.64f, 0.40f)
    )
    MovementPattern.CORE -> if (!isEnd) Pose(
        pt(0.18f, 0.58f), pt(0.28f, 0.62f), pt(0.52f, 0.66f), pt(0.70f, 0.74f), pt(0.84f, 0.88f),
        pt(0.30f, 0.76f), pt(0.30f, 0.88f)
    ) else Pose(
        pt(0.22f, 0.48f), pt(0.32f, 0.62f), pt(0.56f, 0.72f), pt(0.72f, 0.56f), pt(0.86f, 0.88f),
        pt(0.36f, 0.50f), pt(0.46f, 0.44f)
    )
    MovementPattern.RAISE -> if (!isEnd) Pose(
        pt(0.50f, 0.20f), pt(0.50f, 0.32f), pt(0.50f, 0.56f), pt(0.50f, 0.72f), pt(0.50f, 0.88f),
        pt(0.42f, 0.50f), pt(0.40f, 0.66f)
    ) else Pose(
        pt(0.50f, 0.20f), pt(0.50f, 0.32f), pt(0.50f, 0.56f), pt(0.50f, 0.72f), pt(0.50f, 0.88f),
        pt(0.32f, 0.34f), pt(0.18f, 0.32f)
    )
    MovementPattern.CUSTOM -> if (!isEnd) Pose(
        pt(0.50f, 0.20f), pt(0.50f, 0.32f), pt(0.50f, 0.56f), pt(0.50f, 0.72f), pt(0.50f, 0.88f),
        pt(0.40f, 0.48f), pt(0.38f, 0.64f)
    ) else Pose(
        pt(0.52f, 0.20f), pt(0.52f, 0.32f), pt(0.50f, 0.56f), pt(0.50f, 0.72f), pt(0.50f, 0.88f),
        pt(0.62f, 0.44f), pt(0.66f, 0.32f)
    )
}

@Composable
private fun MovementPoseCanvas(
    pattern: MovementPattern,
    isEnd: Boolean,
    modifier: Modifier = Modifier
) {
    val base = MaterialTheme.colorScheme.onSurfaceVariant
    val active = if (isEnd) OrangePrimary else OrangeSecondary
    val guideColor = OrangePrimary.copy(alpha = 0.22f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        fun o(p: Offset) = Offset(p.x * w, p.y * h)
        val pose = poseFor(pattern, isEnd)

        // Subtle grid / ground reference
        drawLine(
            color = guideColor,
            start = Offset(0f, h * 0.88f),
            end = Offset(w, h * 0.88f),
            strokeWidth = 2f
        )
        for (i in 1..3) {
            drawLine(
                color = guideColor.copy(alpha = 0.5f),
                start = Offset(w * i / 4f, h * 0.1f),
                end = Offset(w * i / 4f, h * 0.9f),
                strokeWidth = 1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
            )
        }

        pose.bench?.let { (a, b) ->
            drawLine(color = base.copy(alpha = 0.65f), start = o(a), end = o(b), strokeWidth = 7f)
            drawLine(color = base.copy(alpha = 0.45f), start = Offset(o(b).x, o(b).y), end = Offset(o(b).x, h * 0.88f), strokeWidth = 5f)
        }
        pose.bar?.let { (a, b) ->
            drawLine(color = OrangePrimary, start = o(a), end = o(b), strokeWidth = 5f)
        }

        val limbWidth = 9f
        drawLine(color = base, start = o(pose.shoulder), end = o(pose.hip), strokeWidth = limbWidth + 2f)
        drawLine(color = base, start = o(pose.hip), end = o(pose.knee), strokeWidth = limbWidth)
        drawLine(color = base, start = o(pose.knee), end = o(pose.ankle), strokeWidth = limbWidth)
        drawLine(color = active, start = o(pose.shoulder), end = o(pose.elbow), strokeWidth = limbWidth)
        drawLine(color = active, start = o(pose.elbow), end = o(pose.hand), strokeWidth = limbWidth)

        drawCircle(color = Color.White, radius = 14f, center = o(pose.head))
        drawCircle(color = active, radius = 5f, center = o(pose.hand))
        drawCircle(color = base, radius = 5f, center = o(pose.ankle))
    }
}
