package com.kazemieh.vajehban.feature.dictionary.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.DetailHeading
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanTextField
import com.kazemieh.vajehban.designsystem.components.WordIllustration
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CompoundScreen(state: DictionaryState, send: (DictionaryIntent) -> Unit) {
    val colors = VajehbanTheme.colors
    val compound = state.compoundResult
    Box(Modifier.fillMaxSize().background(colors.canvas)) {
        Column(Modifier.fillMaxSize()) {
            DetailHeading(stringResource(Res.string.dict_compound), { send(DictionaryIntent.OpenCompound(false)) })
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                VajehbanTextField(state.query, { send(DictionaryIntent.QueryChanged(it)) },
                    stringResource(Res.string.dictionary_search), Modifier.fillMaxWidth(), search = true)
                if (compound == null) {
                    Text(stringResource(Res.string.dict_compound_empty), color = colors.muted)
                } else {
                    WordIllustration(compound.original, 158.dp)
                    BidiText(compound.original, Modifier.fillMaxWidth(), color = colors.ink,
                        fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr,
                    ) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            compound.parts.forEach { part ->
                                BidiText(part.text, Modifier.background(colors.lavender, RoundedCornerShape(12.dp)).padding(12.dp),
                                    color = colors.brand, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    compound.parts.forEach { part ->
                        VajehbanCard(Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(part.meaningFa, Modifier.weight(1f), color = colors.muted)
                                BidiText(part.text, Modifier.weight(1f), color = colors.ink, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    if (compound.inferredArticle != null) Text(stringResource(Res.string.dict_compound_rule), color = colors.muted)
                    if (state.compoundFailed == state.compoundEntry?.id && state.compoundFailed != null) {
                        Text(stringResource(Res.string.dict_failed), color = colors.error)
                    }
                }
            }
            state.compoundEntry?.let { entry ->
                val saved = state.compoundSaved == entry.id
                VajehbanPrimaryButton(stringResource(if (saved) Res.string.dict_bag_saved else Res.string.book_add),
                    { send(DictionaryIntent.SaveCompound) }, Modifier.fillMaxWidth().padding(18.dp),
                    enabled = !state.saving && !saved)
            }
        }
    }
}
