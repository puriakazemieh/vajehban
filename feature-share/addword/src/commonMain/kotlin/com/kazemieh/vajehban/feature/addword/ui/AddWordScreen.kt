package com.kazemieh.vajehban.feature.addword.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.GenderBadge
import com.kazemieh.vajehban.designsystem.components.OverlayTopBar
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanTextField
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.generated.resources.add_word_title
import com.kazemieh.vajehban.designsystem.generated.resources.save
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AddWordScreen(
    importOnly: Boolean = false,
    onPickWords: (((String) -> Unit) -> Unit)? = null,
    initialDest: String = "leitner",
    onNavigateBack: () -> Unit,
    onShowToast: (String) -> Unit,
    viewModel: AddWordViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = VajehbanTheme.colors
    val spacing = VajehbanTheme.spacing

    LaunchedEffect(initialDest) {
        viewModel.setInitialDestination(initialDest)
        if (importOnly) viewModel.onIntent(AddWordIntent.SetTab(AddWordTab.BULK))
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is AddWordEffect.ShowToast -> onShowToast(effect.message)
                AddWordEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            OverlayTopBar(
                title = stringResource(if (importOnly) Res.string.wid_anki else Res.string.add_word_title),
                onClose = { viewModel.onIntent(AddWordIntent.Close) },
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.pagePadding, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (importOnly) {
                    Text(stringResource(Res.string.wid_file_help), color = colors.muted)
                    if (onPickWords != null) VajehbanSecondaryButton(stringResource(Res.string.wid_file), {
                        onPickWords { viewModel.onIntent(AddWordIntent.Paste(it)) }
                    }, Modifier.fillMaxWidth())
                } else Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceNeutral)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    listOf(AddWordTab.MANUAL to "تک‌واژه", AddWordTab.BULK to "افزودن دسته‌ای").forEach { (tab, label) ->
                        val active = state.activeTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) colors.textPrimary else Color.Transparent)
                                .clickable { viewModel.onIntent(AddWordIntent.SetTab(tab)) }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = if (active) colors.card else colors.textSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                // Destination Selector
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        WordDestination.LEITNER to "🗂️ جعبه لایتنر",
                        WordDestination.BAG to "🎒 کیف لغت",
                    ).forEach { (dest, label) ->
                        val active = state.destination == dest
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) colors.brandTint else colors.card)
                                .border(1.dp, if (active) colors.brand else colors.border, RoundedCornerShape(12.dp))
                                .clickable { viewModel.onIntent(AddWordIntent.SetDestination(dest)) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = if (active) colors.brand else colors.textSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                if (!importOnly && state.activeTab == AddWordTab.MANUAL) {
                    if (state.saveFailed) Text(stringResource(Res.string.wid_failed), color = colors.error)
                    VajehbanTextField(
                        value = state.german,
                        inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                        onValueChange = { viewModel.onIntent(AddWordIntent.GermanChanged(it)) },
                        placeholder = "واژه‌ی آلمانی (مثلاً Schmetterling)",
                    )
                    VajehbanTextField(
                        value = state.persian,
                        onValueChange = { viewModel.onIntent(AddWordIntent.PersianChanged(it)) },
                        placeholder = "معنی فارسی (مثلاً پروانه)",
                    )

                    // Article selector (der / die / das)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("der", "die", "das").forEach { art ->
                            val selected = state.selectedArticle == art
                            val artColor = colors.genderColor(art)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) artColor.copy(alpha = 0.16f) else colors.card)
                                    .border(1.5.dp, if (selected) artColor else colors.border, RoundedCornerShape(10.dp))
                                    .clickable { viewModel.onIntent(AddWordIntent.ArticleSelected(art)) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                BidiText(art, color = if (selected) artColor else colors.textSecondary, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }

                    VajehbanTextField(
                        value = state.exampleDe,
                        inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                        onValueChange = { viewModel.onIntent(AddWordIntent.ExampleChanged(it)) },
                        placeholder = "جمله‌ی نمونه آلمانی (اختیاری)",
                    )
                    VajehbanTextField(
                        value = state.mnemonic,
                        onValueChange = { viewModel.onIntent(AddWordIntent.MnemonicChanged(it)) },
                        placeholder = "کدگذاری ذهنی / Mnemonic فارسی (اختیاری)",
                    )
                    VajehbanTextField(
                        value = state.tagInput,
                        onValueChange = { viewModel.onIntent(AddWordIntent.TagChanged(it)) },
                        placeholder = "برچسب‌ها با ویرگول (مثلاً سفر، A2)",
                    )

                    VajehbanPrimaryButton(
                        text = stringResource(Res.string.save),
                        onClick = { viewModel.onIntent(AddWordIntent.SaveManual) },
                        enabled = state.canSaveManual && !state.isSaving,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    VajehbanTextField(
                        state.pasted, { viewModel.onIntent(AddWordIntent.Paste(it)) },
                        stringResource(Res.string.bulk_hint), singleLine = false,
                        inputDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
                    )
                    if (state.saveFailed) Text(stringResource(Res.string.bulk_failed), color = colors.error)
                    if (state.pasted.isNotBlank()) {
                        val preview = state.preview
                        Text(
                            stringResource(
                                Res.string.bulk_report, preview.words.size.toFa(),
                                preview.duplicateLines.size.toFa(), preview.invalidLines.size.toFa(),
                            ),
                            color = if (preview.invalidLines.isEmpty()) colors.success else colors.error,
                        )
                        preview.words.take(10).forEach { word ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(word.fa, Modifier.weight(1f), color = colors.ink)
                                BidiText(listOfNotNull(word.article, word.de).joinToString(" "), Modifier.weight(1f), color = colors.brand)
                            }
                        }
                        VajehbanPrimaryButton(
                            text = stringResource(Res.string.bulk_submit, preview.words.size.toFa()),
                            onClick = { viewModel.onIntent(AddWordIntent.SaveBulk) },
                            enabled = !state.isSaving && preview.words.isNotEmpty() && preview.invalidLines.isEmpty(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        if (importOnly) return@Column
                        Text(stringResource(Res.string.bulk_catalog), color = colors.ink)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("افعال", "سفر", "غذا", "مهاجرت").forEach { cat ->
                                val selected = state.selectedCategory == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) colors.primary else colors.card)
                                        .border(1.dp, if (selected) colors.brand else colors.border, RoundedCornerShape(10.dp))
                                        .clickable { viewModel.onIntent(AddWordIntent.CategorySelected(cat)) }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    Text(cat, color = if (selected) Color.White else colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        state.filteredCandidates.forEach { item ->
                            val checked = item.de in state.selectedBulkDe
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (checked) colors.brandTint else colors.card)
                                    .border(1.dp, if (checked) colors.brand else colors.border, RoundedCornerShape(14.dp))
                                    .clickable { viewModel.onIntent(AddWordIntent.ToggleBulkItem(item.de)) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(if (checked) "☑" else "☐", color = if (checked) colors.brand else colors.textMuted, fontSize = 16.sp)
                                item.article?.let { GenderBadge(it) }
                                BidiText(item.de, color = colors.textPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(item.fa, color = colors.textSecondary, fontSize = 13.sp)
                            }
                        }

                        VajehbanPrimaryButton(
                            text = "افزودن (${state.selectedBulkDe.size.toFa()} لغت)",
                            onClick = { viewModel.onIntent(AddWordIntent.SaveBulk) },
                            enabled = state.selectedBulkDe.isNotEmpty() && !state.isSaving,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
