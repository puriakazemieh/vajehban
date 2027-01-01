package com.kazemieh.vajehban.feature.library.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.generated.resources.*
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import com.kazemieh.vajehban.domain.repository.StudyPackResult
import com.kazemieh.vajehban.domain.repository.StudyPackStatus
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun StudyPackDownloadCard(
    status: StudyPackStatus,
    busy: Boolean,
    result: StudyPackResult?,
    send: (LibraryIntent) -> Unit,
) {
    val colors = VajehbanTheme.colors
    val message = when (result) {
        StudyPackResult.Installed -> Res.string.study_pack_updated
        StudyPackResult.UpToDate -> Res.string.study_pack_current
        StudyPackResult.RolledBack -> Res.string.study_pack_rolled_back
        StudyPackResult.NoPrevious -> Res.string.study_pack_no_previous
        StudyPackResult.Failed, StudyPackResult.Unavailable -> Res.string.study_pack_update_failed
        null -> null
    }
    VajehbanCard(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(Res.string.study_pack_title), color = colors.ink, fontWeight = FontWeight.Bold)
            Text(stringResource(if (status.downloaded) Res.string.study_pack_downloaded else Res.string.study_pack_bundled,
                status.version.toFa()), color = colors.muted)
            VajehbanPrimaryButton(
                stringResource(if (busy) Res.string.study_pack_updating else Res.string.study_pack_update),
                { send(LibraryIntent.DownloadStudyPack) }, Modifier.fillMaxWidth(), enabled = !busy,
            )
            if (status.canRollback) {
                VajehbanSecondaryButton(stringResource(Res.string.study_pack_rollback),
                    { send(LibraryIntent.RollBackStudyPack) }, Modifier.fillMaxWidth(), enabled = !busy)
            }
            message?.let {
                Text(stringResource(it), Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    color = if (result == StudyPackResult.Failed) colors.error else colors.ink)
            }
        }
    }
}
