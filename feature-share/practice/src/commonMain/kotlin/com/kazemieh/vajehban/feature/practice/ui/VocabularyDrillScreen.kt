package com.kazemieh.vajehban.feature.practice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.designsystem.components.*
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.linguistics.OfflineDictionaryEngine
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun VocabularyDrillScreen(state: PracticeDrillState, send: (PracticeIntent) -> Unit) {
    val c = VajehbanTheme.colors
    val daily = state.drillType == "wordday"
    val saved = state.familyIndex in state.savedFamilies
    val family = PracticeCatalog.wordFamilies[state.familyIndex]
    val prompt = stringResource(Res.string.dr9_meaning)
    Box(Modifier.fillMaxSize().background(c.canvas)) {
        Column(Modifier.fillMaxSize().imePadding()) {
            DetailHeading(stringResource(if (daily) Res.string.daily_word else Res.string.d41_family),
                { send(PracticeIntent.Close) },
                when {
                    daily -> stringResource(Res.string.daily_word_sentence)
                    state.savingFamily || saved -> null
                    else -> stringResource(Res.string.dr9_add_all)
                },
                { send(if (daily) PracticeIntent.ToggleHint else PracticeIntent.AddFamilyToLeitner) },
                if (daily) VajehbanIcons.Pencil else VajehbanIcons.Add)
            Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val scroll = key(state.familyIndex, state.showingHint) { rememberScrollState() }
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    if (!daily) {
                        WordIllustration(family.root, 164.dp)
                        BidiText(family.root, Modifier.fillMaxWidth(), color = c.ink, fontSize = 30.sp,
                            fontWeight = FontWeight.Bold, textAlign = TextAlign.Left)
                        Text(family.fa, color = c.muted, fontSize = 15.sp)
                        family.members.forEach { (de, fa, article) ->
                            SpokenRow(listOfNotNull(article, de).joinToString(" "), fa, send)
                        }
                        Row(Modifier.horizontalScroll(rememberScrollState()).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PracticeCatalog.wordFamilies.forEachIndexed { index, entry ->
                                val active = index == state.familyIndex
                                BidiText(entry.root, Modifier.clip(RoundedCornerShape(14.dp))
                                    .background(if (active) c.primary else c.secondary)
                                    .selectable(active, enabled = !state.savingFamily, role = Role.Tab) { send(PracticeIntent.SelectFamily(index)) }.padding(14.dp),
                                    color = if (active) c.inverse else c.ink, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else DailyEntry(state, send)
                }
                if (!daily) {
                    when {
                        state.savingFamily -> Text(stringResource(Res.string.d41_saving), color = c.muted)
                        saved -> Text(stringResource(Res.string.family_saved), color = c.success)
                        state.familySaveFailed -> Text(stringResource(Res.string.family_failed), color = c.error)
                    }
                    VajehbanPrimaryButton(stringResource(Res.string.dr9_family),
                        { send(PracticeIntent.DrillWords(family.members, prompt)) }, Modifier.fillMaxWidth(), enabled = !state.savingFamily)
                } else if (state.dailyWord != null) {
                    if (state.dailySaveFailed) Text(stringResource(Res.string.d41_save_error), color = c.error)
                    VajehbanPrimaryButton(stringResource(when {
                        state.dailySaving -> Res.string.d41_saving
                        state.dailySaved -> Res.string.d41_saved
                        else -> Res.string.dr9_add
                    }), { send(PracticeIntent.SaveDaily) }, Modifier.fillMaxWidth(), enabled = !state.dailySaving && !state.dailySaved)
                }
            }
        }
    }
}

@Composable
private fun SpokenRow(de: String, fa: String, send: (PracticeIntent) -> Unit) {
    val c = VajehbanTheme.colors
    Row(Modifier.fillMaxWidth().heightIn(min = 54.dp).clip(RoundedCornerShape(16.dp))
        .background(c.surface).clickable(role = Role.Button) { send(PracticeIntent.Speak(de)) }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(fa, Modifier.weight(1f), color = c.muted, fontSize = 14.sp)
        BidiText(de, Modifier.weight(1.3f), color = c.ink, textAlign = TextAlign.Left, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Icon(VajehbanIcons.Speaker, stringResource(Res.string.speak_term, de), Modifier.size(20.dp), c.brand)
    }
}

@Composable
private fun DailyEntry(state: PracticeDrillState, send: (PracticeIntent) -> Unit) {
    val c = VajehbanTheme.colors
    val word = state.dailyWord
    if (state.dailyLoading) {
        androidx.compose.material3.LinearProgressIndicator(Modifier.fillMaxWidth())
        return
    }
    if (state.dailyFailed) {
        Text(stringResource(Res.string.d41_load_error), color = c.error)
        VajehbanSecondaryButton(stringResource(Res.string.rv_retry), { send(PracticeIntent.StartDrill("wordday")) })
        return
    }
    if (state.showingHint || word == null) {
        if (word == null) Text(stringResource(Res.string.daily_word_empty), color = c.muted)
        else BidiText(word.de, color = c.ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(Res.string.daily_word_sentence), color = c.ink, fontWeight = FontWeight.Bold)
        VajehbanTextField(state.userSentence, { send(PracticeIntent.UserSentenceChanged(it)) },
            stringResource(Res.string.daily_word_hint), inputDirection = TextDirection.Ltr)
        VajehbanPrimaryButton(stringResource(Res.string.daily_word_check), { send(PracticeIntent.CheckUserSentence) },
            Modifier.fillMaxWidth(), enabled = state.userSentence.isNotBlank())
        state.sentenceFeedback?.let { Text(it, color = c.brand) }
        return
    }
    val entry = remember(word) { OfflineDictionaryEngine.lookupExactOrInflected(word.de)?.entry }
    val term = listOfNotNull(word.article ?: entry?.article, word.de).joinToString(" ")
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { send(PracticeIntent.Speak(term)) },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        BidiText(term, Modifier.weight(1f), fontSize = 32.sp, fontWeight = FontWeight.Bold, color = c.ink, textAlign = TextAlign.Left)
        Icon(VajehbanIcons.Speaker, stringResource(Res.string.daily_word_speak), Modifier.size(30.dp), c.brand)
    }
    val plural = word.plural ?: entry?.plural
    val details = listOfNotNull(entry?.pos, entry?.cefrLevel,
        plural?.let { stringResource(Res.string.d41_plural, it) }, word.ipa ?: entry?.ipa).filter { it.isNotBlank() }
    if (details.isNotEmpty()) Text(details.joinToString("   •   "), color = c.muted, fontSize = 14.sp)
    WordIllustration(word.de, 174.dp, word.exampleDe ?: entry?.examples?.firstOrNull()?.de)
    Text(word.fa, color = c.ink, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
    val example = entry?.examples?.firstOrNull()
    val exampleDe = word.exampleDe ?: example?.de
    val exampleFa = word.exampleFa ?: example?.fa?.takeIf { example.de == exampleDe }
    if (!exampleDe.isNullOrBlank()) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(c.lavender)
            .clickable { send(PracticeIntent.Speak(exampleDe)) }.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BidiText(exampleDe, Modifier.fillMaxWidth(), textAlign = TextAlign.Left, color = c.ink,
                fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
            if (!exampleFa.isNullOrBlank()) Text(exampleFa, color = c.muted, fontSize = 16.sp)
        }
    }
    val related = remember(word, entry) {
        val saved = state.familyIndex in state.savedFamilies
    val family = PracticeCatalog.wordFamilies.firstOrNull { group ->
            group.root.equals(word.de, true) || group.members.any { it.first.equals(word.de, true) }
        }
        val siblings = family?.members.orEmpty().filterNot { it.first.equals(word.de, true) }
            .map { (de, fa, article) -> listOfNotNull(article, de).joinToString(" ") to fa }
        val linked = entry?.let(OfflineDictionaryEngine::relatedTo).orEmpty().mapNotNull { link ->
            val meaning = link.meaningsFa.firstOrNull() ?: return@mapNotNull null
            listOfNotNull(link.article, link.lemma).joinToString(" ") to meaning
        }
        (siblings + linked + entry?.collocations.orEmpty()).distinctBy { it.first }.take(3)
    }
    if (related.isNotEmpty()) {
        Text(stringResource(Res.string.dict_related), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = c.ink)
        related.forEach { (de, fa) -> SpokenRow(de, fa, send) }
    }
}
