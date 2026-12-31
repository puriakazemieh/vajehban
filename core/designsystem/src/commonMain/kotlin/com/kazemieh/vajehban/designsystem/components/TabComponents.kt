package com.kazemieh.vajehban.designsystem.components

import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.*
import com.kazemieh.vajehban.designsystem.generated.resources.review_back
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme

@Composable
fun TabHeading(
    title: String,
    action: String,
    icon: ImageVector = VajehbanIcons.Bookmark,
    active: Boolean = false,
    onAction: () -> Unit,
) {
    val c = VajehbanTheme.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f).semantics { heading() }, color = c.ink, fontSize = 24.sp,
            fontWeight = FontWeight(850), lineHeight = 34.sp)
        IconButton(onAction) {
            Icon(icon, action, Modifier.size(23.dp), tint = if (active) c.brand else c.ink)
        }
    }
}

@Composable
fun CategoryTile(
    modifier: Modifier,
    title: String,
    detail: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    background: Color,
    tint: Color,
    onClick: () -> Unit,
) {
    val colors = VajehbanTheme.colors
    VajehbanCard(modifier.fillMaxHeight(), radius = 20.dp, backgroundColor = background,
        borderColor = background, contentPadding = PaddingValues(14.dp), onClick = onClick) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, Modifier.size(26.dp), tint)
            Icon(VajehbanIcons.Next, null, Modifier.size(17.dp), colors.muted)
        }
        Spacer(Modifier.height(4.dp))
        Text(title, color = colors.ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(4.dp))
        Text(detail, color = colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun DetailHeading(
    title: String,
    onBack: () -> Unit,
    action: String? = null,
    onAction: (() -> Unit)? = null,
    icon: ImageVector = VajehbanIcons.More,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
) {
    val c = VajehbanTheme.colors
    Row(modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onBack) {
            Icon(VajehbanIcons.ArrowRight, org.jetbrains.compose.resources.stringResource(
                com.kazemieh.vajehban.designsystem.generated.resources.Res.string.review_back
            ), Modifier.size(23.dp), c.ink)
        }
        Text(title, Modifier.weight(1f).semantics { heading() }, color = c.ink, fontSize = 24.sp,
            fontWeight = FontWeight(850), lineHeight = 34.sp)
        if (trailingText != null) {
            Text(trailingText, Modifier.padding(horizontal = 12.dp), color = c.muted,
                fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        if (action != null && onAction != null) {
            IconButton(onAction) { Icon(icon, action, Modifier.size(23.dp), c.ink) }
        }
    }
}

@Composable
fun RetryPanel(
    message: String,
    label: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    details: @Composable ColumnScope.() -> Unit = {},
) {
    val colors = VajehbanTheme.colors
    Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
        ) {
            VajehbanCard(Modifier.fillMaxWidth(), borderColor = colors.surface, contentPadding = PaddingValues(20.dp)) {
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    details()
                    Text(
                        message, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        color = colors.error, textAlign = TextAlign.Center,
                    )
                }
            }
        }
        VajehbanPrimaryButton(label, onRetry, Modifier.fillMaxWidth())
    }
}

@Composable
fun SettingsLink(title: String, detail: String, icon: ImageVector, onOpen: () -> Unit) {
    val colors = VajehbanTheme.colors
    VajehbanCard(
        Modifier.fillMaxWidth(), radius = 18.dp, borderColor = colors.surface,
        contentPadding = PaddingValues(12.dp), onClick = onOpen,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier.size(44.dp).background(colors.lavender, androidx.compose.foundation.shape.RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, Modifier.size(23.dp), colors.brand)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, color = colors.ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(detail, color = colors.muted, fontSize = 13.sp)
            }
            Icon(VajehbanIcons.Next, null, Modifier.size(17.dp), colors.muted)
        }
    }
}
