package com.mrsanglier.tsumegohero.game.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_problemCount
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_book_open_filled
import com.mrsanglier.tsumegohero.app.coreui.resources.study_choose_empty
import com.mrsanglier.tsumegohero.app.coreui.resources.study_choose_seeCollections
import com.mrsanglier.tsumegohero.app.coreui.resources.study_choose_title
import com.mrsanglier.tsumegohero.coreui.extension.model.label
import com.mrsanglier.tsumegohero.coreui.componants.button.ButtonStyle
import com.mrsanglier.tsumegohero.coreui.componants.button.THButton
import com.mrsanglier.tsumegohero.coreui.componants.icon.Content
import com.mrsanglier.tsumegohero.coreui.componants.icon.IconSize
import com.mrsanglier.tsumegohero.coreui.componants.modalbottomsheet.THModalBottomSheetState
import com.mrsanglier.tsumegohero.coreui.componants.text.THText
import com.mrsanglier.tsumegohero.coreui.extension.model.icon
import com.mrsanglier.tsumegohero.coreui.extension.model.tintColor
import com.mrsanglier.tsumegohero.coreui.extension.thClickable
import com.mrsanglier.tsumegohero.coreui.extension.toIconSpec
import com.mrsanglier.tsumegohero.coreui.extension.toTextSpec
import com.mrsanglier.tsumegohero.coreui.resources.THDrawable
import com.mrsanglier.tsumegohero.coreui.resources.THPlurals
import com.mrsanglier.tsumegohero.coreui.resources.THString
import com.mrsanglier.tsumegohero.coreui.theme.THTheme
import com.mrsanglier.tsumegohero.data.model.collection.TsumegoCollectionSummary
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode

/**
 * Collections without study mode: the chosen one is studied in [mode].
 * Without any, invites to create, import or generate one from the collections tab.
 */
internal class ChooseStudyCollectionBottomSheet(
    private val mode: TrainingMode,
    private val collections: List<TsumegoCollectionSummary>,
    private val onChoose: (collectionId: String) -> Unit,
    private val onSeeCollections: () -> Unit,
    override val onDismiss: () -> Unit,
) : THModalBottomSheetState {

    @Composable
    override fun Content(hideBottomSheet: () -> Unit) {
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
                mode.icon().Content(
                    iconSize = IconSize.Regular,
                    tint = mode.tintColor(),
                )
                THText(
                    text = THString.study_choose_title.toTextSpec(mode.label()),
                    style = THTheme.typography.title100,
                )
            }

            if (collections.isEmpty()) {
                THText(
                    text = THString.study_choose_empty.toTextSpec(),
                    style = THTheme.typography.content200,
                    color = THTheme.colors.contentSecondary,
                    modifier = Modifier.padding(THTheme.spacing.large),
                )
                THButton(
                    text = THString.study_choose_seeCollections.toTextSpec(),
                    onClick = {
                        hideBottomSheet()
                        onSeeCollections()
                    },
                    style = ButtonStyle.Primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = THTheme.spacing.large),
                )
            } else {
                Column(
                    modifier = Modifier
                        .padding(top = THTheme.spacing.medium)
                        .verticalScroll(rememberScrollState()),
                ) {
                    collections.forEach { summary ->
                        CollectionRow(
                            summary = summary,
                            onClick = {
                                hideBottomSheet()
                                onChoose(summary.collection.id)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionRow(summary: TsumegoCollectionSummary, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .thClickable(onClick)
            .padding(horizontal = THTheme.spacing.large, vertical = THTheme.spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(THTheme.spacing.medium),
    ) {
        THDrawable.ic_book_open_filled.toIconSpec().Content(
            iconSize = IconSize.Regular,
            tint = THTheme.colors.contentTint,
        )
        Column(modifier = Modifier.weight(1f)) {
            THText(
                text = summary.collection.name.toTextSpec(),
                style = THTheme.typography.label200,
            )
            THText(
                text = THPlurals.collection_problemCount.toTextSpec(summary.problemCount, summary.problemCount),
                style = THTheme.typography.content100,
                color = THTheme.colors.contentSecondary,
            )
        }
    }
}
