package com.kazemieh.vajehban.feature.practice.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WorkplaceMaterialsPanel(packId: String, speak: (String) -> Unit) {
    val materials = workplaceMaterials.getValue(packId)
    val colors = VajehbanTheme.colors
    var selectedGroup by rememberSaveable(packId) { mutableStateOf("") }
    var selectedItem by rememberSaveable(packId) { mutableStateOf("") }

    WorkplaceMaterialKind.entries.forEach { kind ->
        val group = materials.filter { it.kind == kind }
        val active = selectedGroup == kind.name
        val label = stringResource(when (kind) {
            WorkplaceMaterialKind.Dialogue -> Res.string.work_material_dialogue
            WorkplaceMaterialKind.Document -> Res.string.work_material_document
            WorkplaceMaterialKind.RolePlay -> Res.string.work_material_role
        }, group.size.toFa())
        VajehbanSecondaryButton(label, {
            selectedGroup = if (active) "" else kind.name
            selectedItem = ""
        }, Modifier.fillMaxWidth())
        if (active) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (item in group) {
                    val open = item.titleFa == selectedItem
                    VajehbanSecondaryButton(item.titleFa, {
                        selectedItem = if (open) "" else item.titleFa
                    }, Modifier.fillMaxWidth())
                    if (open) {
                        BidiText(item.lines[0], Modifier.fillMaxWidth(), color = colors.ink,
                            fontWeight = FontWeight.Medium)
                        val second = item.lines.getOrNull(1)
                        if (kind == WorkplaceMaterialKind.Dialogue && second != null) {
                            BidiText(second, Modifier.fillMaxWidth(), color = colors.brand)
                        } else if (second != null) {
                            Text(second, color = colors.textSecondary)
                        }
                        if (kind != WorkplaceMaterialKind.RolePlay) {
                            VajehbanSecondaryButton(stringResource(Res.string.review_speak),
                                { speak(item.lines.joinToString(" ")) }, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}
