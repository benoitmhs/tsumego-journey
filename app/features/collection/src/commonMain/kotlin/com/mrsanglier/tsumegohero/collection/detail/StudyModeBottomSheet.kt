package com.mrsanglier.tsumegohero.collection.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_study_progress
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_study_stop
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_study_title
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_check
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_circle_no
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_school
import com.mrsanglier.tsumegohero.collection.common.StudyModeBadge
import com.mrsanglier.tsumegohero.collection.common.StudyModeBadgeState
import com.mrsanglier.tsumegohero.coreui.componants.icon.Content
import com.mrsanglier.tsumegohero.coreui.componants.icon.IconSize
import com.mrsanglier.tsumegohero.coreui.componants.icon.IconSpec
import com.mrsanglier.tsumegohero.coreui.componants.modalbottomsheet.THModalBottomSheetState
import com.mrsanglier.tsumegohero.coreui.componants.text.THText
import com.mrsanglier.tsumegohero.coreui.componants.text.TextSpec
import com.mrsanglier.tsumegohero.coreui.extension.model.description
import com.mrsanglier.tsumegohero.coreui.extension.model.icon
import com.mrsanglier.tsumegohero.coreui.extension.model.label
import com.mrsanglier.tsumegohero.coreui.extension.model.tintColor
import com.mrsanglier.tsumegohero.coreui.extension.thClickable
import com.mrsanglier.tsumegohero.coreui.extension.toIconSpec
import com.mrsanglier.tsumegohero.coreui.extension.toTextSpec
import com.mrsanglier.tsumegohero.coreui.resources.THDrawable
import com.mrsanglier.tsumegohero.coreui.resources.THString
import com.mrsanglier.tsumegohero.coreui.theme.THTheme
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.training.model.CollectionStudy

/**
 * Picks the mode the collection is studied in.
 * @param study current study of the collection, null when it is not studied
 */
internal class StudyModeBottomSheet(
    private val study: CollectionStudy?,
    private val onModeSelected: (TrainingMode?) -> Unit,
    override val onDismiss: () -> Unit,
) : THModalBottomSheetState {

    @Composable
    override fun Content(hideBottomSheet: () -> Unit) {
        val select: (TrainingMode?) -> Unit = { mode ->
            hideBottomSheet()
            onModeSelected(mode)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = THTheme.spacing.large),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = THTheme.spacing.large),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(THTheme.spacing.small),
            ) {
                THDrawable.ic_school.toIconSpec().Content(
                    iconSize = IconSize.Regular,
                    tint = THTheme.colors.contentTint,
                )
                THText(
                    text = THString.collection_study_title.toTextSpec(),
                    style = THTheme.typography.title100,
                )
            }

            Column(modifier = Modifier.padding(top = THTheme.spacing.medium)) {
                TrainingMode.entries.forEach { mode ->
                    val currentStudy = study?.takeIf { it.mode == mode }
                    StudyModeRow(
                        mode = mode,
                        study = currentStudy,
                        onClick = { select(mode) },
                    )
                }

                if (study != null) {
                    StopStudyRow(onClick = { select(null) })
                }
            }
        }
    }
}

/** The selected mode shows the study progress around its icon and a check. */
@Composable
private fun StudyModeRow(
    mode: TrainingMode,
    study: CollectionStudy?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .thClickable(onClick)
            .padding(horizontal = THTheme.spacing.large, vertical = THTheme.spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(THTheme.spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StudyModeBadge(
            state = study?.let(StudyModeBadgeState::of) ?: StudyModeBadgeState.empty(mode),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(THTheme.spacing.tiny),
        ) {
            THText(
                text = mode.label(),
                style = THTheme.typography.label200,
            )
            THText(
                text = study?.let { progressText(it) } ?: mode.description(),
                style = THTheme.typography.content100,
                color = THTheme.colors.contentSecondary,
            )
        }

        if (study != null) {
            THDrawable.ic_check.toIconSpec().Content(
                iconSize = IconSize.Small,
                tint = mode.tintColor(),
            )
        }
    }
}

@Composable
private fun StopStudyRow(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .thClickable(onClick)
            .padding(horizontal = THTheme.spacing.large, vertical = THTheme.spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(THTheme.spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StopIcon(THDrawable.ic_circle_no.toIconSpec())
        THText(
            text = THString.collection_study_stop.toTextSpec(),
            style = THTheme.typography.label200,
            color = THTheme.colors.contentSecondary,
        )
    }
}

/** Same footprint as a study badge, so labels stay aligned. */
@Composable
private fun StopIcon(icon: IconSpec) {
    Row(
        modifier = Modifier.size(BadgeSize),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon.Content(
            iconSize = IconSize.Small,
            tint = THTheme.colors.contentSecondary,
        )
    }
}

private fun progressText(study: CollectionStudy): TextSpec =
    THString.collection_study_progress.toTextSpec(study.completedCount, study.problemCount)

private val BadgeSize = 40.dp
