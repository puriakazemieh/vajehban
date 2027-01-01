package com.kazemieh.vajehban.feature.dictionary.ui

import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.GenderBadge
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.linguistics.GermanLinguistics
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.CancellationException
import org.koin.compose.koinInject

/**
 * Global reusable WordPopupSheet (Phase 14):
 * Triggered by tapping any German word inside Graded Readers, Videos, Songs, Lessons, or Notes.
 */
@Composable
fun WordPopupSheet(
    token: String,
    onDismiss: () -> Unit,
    onSpeak: (String) -> Unit,
    onAddToLeitner: (de: String, fa: String, article: String?, sourceRef: String?) -> Unit,
    onAddToBag: (de: String, fa: String, article: String?, sourceRef: String?) -> Unit,
) {
    val colors = VajehbanTheme.colors
    val dictionary: BundledDictionary = koinInject()
    val index = remember(dictionary) { mutableStateOf(dictionary.seed) }
    LaunchedEffect(dictionary) {
        try {
            index.value = dictionary.load()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // The bundled seed remains available if the expanded resource cannot be read.
        }
    }
    val choices = remember(token, index.value) {
        dictionary.seed.lookupCandidates(token).ifEmpty { index.value.lookupCandidates(token) }
    }
    val chosen = remember(token) { mutableIntStateOf(0) }
    val hit = choices.getOrNull(chosen.intValue)
    val compound = if (hit == null) GermanLinguistics.splitCompound(token) else null
    val displayDe = hit?.entry?.lemma ?: token.trim('.', ',', '!', '?')
    val displayFa = hit?.entry?.meaningsFa?.joinToString("، ")
        ?: compound?.parts?.joinToString(" + ") { it.meaningFa }
        ?: "ذخیره برای مرور و ترجمه"
    val article = hit?.entry?.article ?: compound?.inferredArticle

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                .background(colors.card)
                .clickable(enabled = false) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    article?.let { GenderBadge(it) }
                    BidiText(displayDe, color = colors.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("🔊", fontSize = 20.sp, modifier = Modifier.clickable { onSpeak(displayDe) })
                    Text("×", color = colors.textSecondary, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onDismiss))
                }
            }
            if (choices.size > 1) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    choices.forEachIndexed { index, candidate ->
                        FilterChip(
                            selected = chosen.intValue == index,
                            onClick = { chosen.intValue = index },
                            label = { Text(candidate.entry.meaningsFa.first()) },
                        )
                    }
                }
            }
            hit?.entry?.let { entry ->
                val pronunciation = entry.ipa.takeIf { it.isNotBlank() }?.let { "/$it/" }
                val details = listOfNotNull(pronunciation, entry.cefrLevel.takeIf { it.isNotBlank() })
                if (details.isNotEmpty()) {
                    BidiText(details.joinToString(" · "), color = colors.textSecondary, fontSize = 12.sp)
                }
                if (entry.isImported) DictionaryAttribution()
            }
            hit?.matchedInflectionTag?.let { infl ->
                Text("↩ فرم صرف‌شده: $infl", color = colors.brand, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Text(displayFa, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            hit?.entry?.examples?.firstOrNull()?.let { ex ->
                BidiText(ex.de, color = colors.textSecondary, fontSize = 13.sp)
                Text(ex.fa, color = colors.textMuted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VajehbanPrimaryButton(
                    text = "＋ لایتنر",
                    onClick = {
                        onAddToLeitner(displayDe, displayFa, article, hit?.entry?.senseRef())
                        onDismiss()
                    },
                    height = 44.dp,
                    radius = 12.dp,
                    modifier = Modifier.weight(1f),
                )
                VajehbanSecondaryButton(
                    text = "🎒 کیف لغت",
                    onClick = {
                        onAddToBag(displayDe, displayFa, article, hit?.entry?.senseRef())
                        onDismiss()
                    },
                    height = 44.dp,
                    radius = 12.dp,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
