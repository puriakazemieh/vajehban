package com.kazemieh.vajehban.feature.practice.ui

import androidx.compose.runtime.Composable
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal val grammarLabels: Map<String, Pair<StringResource, StringResource>> = mapOf(
    "presentVerb" to (Res.string.drill_presentverb to Res.string.drill_presentverb_tip),
    "pastAux" to (Res.string.drill_pastaux to Res.string.drill_pastaux_tip),
    "participle" to (Res.string.drill_participle to Res.string.drill_participle_tip),
    "modalVerb" to (Res.string.drill_modalverb to Res.string.drill_modalverb_tip),
    "pluralForm" to (Res.string.drill_pluralform to Res.string.drill_pluralform_tip),
    "negativeForm" to (Res.string.drill_negativeform to Res.string.drill_negativeform_tip),
    "pronouns" to (Res.string.drill_pronouns to Res.string.drill_pronouns_tip),
    "comparison" to (Res.string.drill_comparison to Res.string.drill_comparison_tip),
    "reflexive" to (Res.string.drill_reflexive to Res.string.drill_reflexive_tip),
    "questionWord" to (Res.string.drill_questionword to Res.string.drill_questionword_tip),
    "separable" to (Res.string.drill_separable to Res.string.drill_separable_tip),
)

@Composable
internal fun grammarItems() = grammarLabels.map { (id, labels) ->
    PracticeFeatureItem(id, "", stringResource(labels.first), stringResource(labels.second))
}
