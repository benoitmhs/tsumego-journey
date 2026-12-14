package com.mrsanglier.tsumegohero.collection.detail.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.mrsanglier.tsumegohero.collection.common.EditionItemLayout
import com.mrsanglier.tsumegohero.collection.detail.TsumegoGridItemState
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_check
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_close
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_warning
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.mrsanglier.tsumegohero.collection.detail.ProblemStudyUiState
import com.mrsanglier.tsumegohero.coreui.extension.model.tintColor
import com.mrsanglier.tsumegohero.coreui.componants.icon.Content
import com.mrsanglier.tsumegohero.coreui.componants.icon.IconSize
import com.mrsanglier.tsumegohero.coreui.componants.text.THText
import com.mrsanglier.tsumegohero.coreui.extension.toIconSpec
import com.mrsanglier.tsumegohero.coreui.resources.THDrawable
import com.mrsanglier.tsumegohero.coreui.extension.thClickable
import com.mrsanglier.tsumegohero.coreui.theme.THTheme
import com.mrsanglier.tsumegohero.game.game.composable.Board

/** A problem of the collection. The whole item is clickable; edit mode adds the [EditionItemLayout] overlay. */
@Composable
internal fun TsumegoGridItem(
    state: TsumegoGridItemState,
    isEditMode: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EditionItemLayout(
        isEditMode = isEditMode,
        onDelete = onDelete,
        modifier = modifier
            .fillMaxWidth()
            .thClickable(onClick = onClick, onLongClick = onLongClick, role = Role.Button),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(THTheme.spacing.tiny),
        ) {
            Box {
                Board(
                    boardUiState = state.boardUiState,
                    onClickCell = null,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (state.study is ProblemStudyUiState.Mastered) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(THTheme.shape.roundSmall)
                            .background(THTheme.colors.surface1.copy(alpha = MasteredOverlayAlpha)),
                    )
                }
            }
            state.study?.let { study -> ProblemStudyIndicator(study) }
            Row(
                horizontalArrangement = Arrangement.spacedBy(THTheme.spacing.small),
            ) {
                THText(
                    text = state.title,
                    style = THTheme.typography.label100Medium,
                    maxLines = 3,
                    modifier = Modifier.weight(1f),
                )
                if (state.isLeech) {
                    THDrawable.ic_warning.toIconSpec().Content(
                        iconSize = IconSize.Small,
                        tint = THTheme.colors.contentCritical,
                    )
                }
                state.difficulty?.let { difficulty ->
                    THText(
                        text = difficulty,
                        style = THTheme.typography.label50,
                        color = THTheme.colors.contentSecondary,
                    )
                }
            }
        }
    }
}

/** Study state of the problem: assimilation bar (reflex), series of successes (precision), check once mastered. */
@Composable
private fun ProblemStudyIndicator(study: ProblemStudyUiState) {
    val color = study.mode.tintColor()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(IconSize.Small.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        when (study) {
            is ProblemStudyUiState.Mastered -> THDrawable.ic_check.toIconSpec().Content(
                iconSize = IconSize.Small,
                tint = color,
            )

            is ProblemStudyUiState.Assimilation -> LinearProgressIndicator(
                progress = { study.ratio },
                color = color,
                trackColor = THTheme.colors.surface2,
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(THTheme.spacing.tiny),
            )

            is ProblemStudyUiState.Series -> Row(
                horizontalArrangement = Arrangement.spacedBy(THTheme.spacing.tiny),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                study.slots.forEach { slot ->
                    when (slot) {
                        ProblemStudyUiState.SeriesSlot.Success -> THDrawable.ic_check.toIconSpec().Content(
                            iconSize = IconSize.Small,
                            tint = color,
                        )

                        ProblemStudyUiState.SeriesSlot.Failure -> THDrawable.ic_close.toIconSpec().Content(
                            iconSize = IconSize.Small,
                            tint = THTheme.colors.contentCritical,
                        )

                        ProblemStudyUiState.SeriesSlot.Pending -> Box(
                            modifier = Modifier.size(IconSize.Small.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = THTheme.spacing.small, height = THTheme.stroke.regular)
                                    .background(THTheme.colors.contentSecondary),
                            )
                        }
                    }
                }
            }
        }
    }
}

private const val MasteredOverlayAlpha: Float = 0.3f
