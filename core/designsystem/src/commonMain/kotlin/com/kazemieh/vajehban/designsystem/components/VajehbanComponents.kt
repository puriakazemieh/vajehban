package com.kazemieh.vajehban.designsystem.components

import androidx.compose.foundation.progressSemantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.designsystem.theme.LocalReducedMotion
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme

@Composable
fun VajehbanCard(
    modifier: Modifier = Modifier,
    radius: Dp = VajehbanTheme.spacing.cardRadius,
    backgroundColor: Color = VajehbanTheme.colors.card,
    borderColor: Color = VajehbanTheme.colors.border,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(radius)
    val baseModifier = modifier
        .clip(shape)
        .background(backgroundColor, shape)
        .border(BorderStroke(1.dp, borderColor), shape)
        .let { if (onClick != null) it.clickable(role = Role.Button, onClick = onClick) else it }
    Column(
        modifier = baseModifier.padding(contentPadding),
        content = content,
    )
}

@Composable
fun VajehbanPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = VajehbanTheme.spacing.ctaHeight,
    radius: Dp = 16.dp,
) {
    val colors = VajehbanTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = height.coerceAtLeast(48.dp)),
        shape = RoundedCornerShape(radius),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.inverse,
            disabledContainerColor = colors.disabled,
            disabledContentColor = colors.muted,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Text(text = text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
fun VajehbanSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 44.dp,
    radius: Dp = 12.dp,
) {
    val colors = VajehbanTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = height.coerceAtLeast(48.dp)),
        shape = RoundedCornerShape(radius),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.brandTint,
            contentColor = colors.brand,
            disabledContainerColor = colors.surfaceNeutral,
            disabledContentColor = colors.textMuted,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(text = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
fun VajehbanDarkButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 50.dp,
) {
    val colors = VajehbanTheme.colors
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = height.coerceAtLeast(48.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.textPrimary,
            contentColor = colors.card,
            disabledContainerColor = colors.disabled,
            disabledContentColor = colors.card,
        ),
    ) {
        Text(text = text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
fun VajehbanFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "+",
) {
    val colors = VajehbanTheme.colors
    Box(
        modifier = modifier
            .size(VajehbanTheme.spacing.fabSize)
            .shadow(10.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.25f))
            .clip(CircleShape)
            .background(colors.fab)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (label == "+") {
            Icon(
                imageVector = VajehbanIcons.Add,
                contentDescription = stringResource(Res.string.rv_new),
                tint = colors.inverse,
                modifier = Modifier.size(26.dp),
            )
        } else {
            Text(
                text = label,
                color = colors.inverse,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun ExamProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val colors = VajehbanTheme.colors
    val fraction = progress.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f
    val animatedProgress = animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = if (LocalReducedMotion.current) 0 else 280),
        label = "exam_progress",
    ).value
    Box(
        modifier = modifier
            .progressSemantics(fraction)
            .fillMaxWidth()
            .height(7.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(colors.rail),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .height(7.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(colors.brand),
        )
    }
}

@Composable
fun ConicProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    strokeWidth: Dp = 6.dp,
    trackColor: Color = Color.White.copy(alpha = 0.25f),
    progressColor: Color = Color.White,
    centerContent: @Composable BoxScope.() -> Unit,
) {
    val fraction = progress.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f
    val animatedProgress = animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = if (LocalReducedMotion.current) 0 else 420),
        label = "ring_progress",
    ).value
    Box(
        modifier = modifier.size(size).progressSemantics(fraction),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
        }
        centerContent()
    }
}

@Composable
fun GenderBadge(
    article: String,
    modifier: Modifier = Modifier,
) {
    val colors = VajehbanTheme.colors
    val tint = colors.genderColor(article)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(tint.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        BidiText(
            text = article,
            color = tint,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun EmptyStateDashed(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = VajehbanTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.card),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRoundRect(
                color = colors.border,
                cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
                ),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = message,
                color = colors.textSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                VajehbanSecondaryButton(text = actionLabel, onClick = onAction)
            }
        }
    }
}

@Composable
fun OverlayTopBar(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
    closeIcon: String = "×",
) {
    val colors = VajehbanTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button, onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceNeutral),
                contentAlignment = Alignment.Center,
            ) {
                val isBack = closeIcon == "›" || closeIcon == "<" || closeIcon == ">"
                Icon(
                    imageVector = if (isBack) VajehbanIcons.ChevronBack else VajehbanIcons.Close,
                    contentDescription = stringResource(if (isBack) Res.string.review_back else Res.string.close),
                    tint = colors.textPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            color = colors.textPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        if (trailingText != null) {
            Text(
                text = trailingText,
                color = colors.textSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun VajehbanToast(
    message: String?,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.semantics { liveRegion = androidx.compose.ui.semantics.LiveRegionMode.Polite },
    ) {
        Surface(
            color = VajehbanTheme.colors.textPrimary,
            contentColor = VajehbanTheme.colors.card,
            shape = RoundedCornerShape(14.dp),
            shadowElevation = 6.dp,
        ) {
            Text(
                text = message.orEmpty(),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
fun VajehbanTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    inputDirection: androidx.compose.ui.text.style.TextDirection = androidx.compose.ui.text.style.TextDirection.Content,
    search: Boolean = false,
    clearLabel: String? = null,
    fieldIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    val colors = VajehbanTheme.colors
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    val fieldShape = RoundedCornerShape(if (search) 16.dp else 12.dp)
    // Draw the surface in the same composition as the text during live theme changes.
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = colors.textMuted, fontSize = if (search) 16.sp else 14.sp) },
        trailingIcon = trailingAction ?: if (search && value.isNotEmpty() && clearLabel != null) {
            {
                androidx.compose.material3.IconButton({ onValueChange("") }) {
                    Icon(VajehbanIcons.Close, clearLabel, Modifier.size(20.dp), colors.muted)
                }
            }
        } else if (search) {
            { androidx.compose.material3.Icon(VajehbanIcons.TabDictionary, null, Modifier.size(20.dp), colors.muted) }
        } else if (fieldIcon != null) {
            { Icon(fieldIcon, null, Modifier.size(21.dp), colors.muted) }
        } else null,
        singleLine = singleLine,
        keyboardOptions = if (search && singleLine) androidx.compose.foundation.text.KeyboardOptions(
            imeAction = androidx.compose.ui.text.input.ImeAction.Search,
        ) else androidx.compose.foundation.text.KeyboardOptions.Default,
        keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = { focus.clearFocus() }),
        textStyle = androidx.compose.material3.MaterialTheme.typography.bodyLarge.copy(
            textDirection = inputDirection,
            fontWeight = if (search) FontWeight.Medium else androidx.compose.material3.MaterialTheme.typography.bodyLarge.fontWeight,
        ),
        shape = fieldShape,
        colors = inputColors(search),
        modifier = modifier.fillMaxWidth().background(colors.card, fieldShape),
    )
}


@Composable
private fun inputColors(search: Boolean): androidx.compose.material3.TextFieldColors {
    val colors = VajehbanTheme.colors
    return OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.brand,
            unfocusedBorderColor = if (search) Color.Transparent else colors.border,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedTextColor = colors.textPrimary,
            unfocusedTextColor = colors.textPrimary,
        )
}

@Composable
fun VajehbanTextField(
    value: androidx.compose.ui.text.input.TextFieldValue,
    onValueChange: (androidx.compose.ui.text.input.TextFieldValue) -> Unit,
    placeholder: String,
    fieldIcon: androidx.compose.ui.graphics.vector.ImageVector,
    onDone: () -> Unit,
) {
    val colors = VajehbanTheme.colors
    val shape = RoundedCornerShape(16.dp)
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().background(colors.card, shape),
        placeholder = { Text(placeholder, color = colors.textMuted) },
        trailingIcon = { Icon(fieldIcon, null, Modifier.size(21.dp), colors.muted) },
        singleLine = true,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            imeAction = androidx.compose.ui.text.input.ImeAction.Done,
            autoCorrectEnabled = false,
        ),
        keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = {
            focus.clearFocus()
            onDone()
        }),
        textStyle = androidx.compose.material3.MaterialTheme.typography.bodyLarge.copy(
            textDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
        ),
        colors = inputColors(false),
        shape = shape,
    )
}
