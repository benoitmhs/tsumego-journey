package com.mrsanglier.tsumegohero.game.generation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import com.mrsanglier.tsumegohero.app.coreui.resources.generate_button
import com.mrsanglier.tsumegohero.app.coreui.resources.generate_count
import com.mrsanglier.tsumegohero.app.coreui.resources.generate_defaultName
import com.mrsanglier.tsumegohero.app.coreui.resources.generate_mode
import com.mrsanglier.tsumegohero.app.coreui.resources.generate_mode_none
import com.mrsanglier.tsumegohero.app.coreui.resources.generate_name_placeholder
import com.mrsanglier.tsumegohero.app.coreui.resources.generate_rank
import com.mrsanglier.tsumegohero.app.coreui.resources.generate_title
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_add
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_auto_awesome
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_remove
import com.mrsanglier.tsumegohero.coreui.componants.button.ButtonStyle
import com.mrsanglier.tsumegohero.coreui.componants.button.THButton
import com.mrsanglier.tsumegohero.coreui.componants.icon.IconSize
import com.mrsanglier.tsumegohero.coreui.componants.icon.THIcon
import com.mrsanglier.tsumegohero.coreui.componants.iconbutton.FOIconButton
import com.mrsanglier.tsumegohero.coreui.componants.modalbottomsheet.THModalBottomSheetState
import com.mrsanglier.tsumegohero.coreui.componants.selector.THSegment
import com.mrsanglier.tsumegohero.coreui.componants.selector.THSegmentedSelector
import com.mrsanglier.tsumegohero.coreui.componants.text.THText
import com.mrsanglier.tsumegohero.coreui.componants.text.TextSpec
import com.mrsanglier.tsumegohero.coreui.componants.textfield.InputType
import com.mrsanglier.tsumegohero.coreui.componants.textfield.THTextField
import com.mrsanglier.tsumegohero.coreui.extension.model.label
import com.mrsanglier.tsumegohero.coreui.extension.toIconSpec
import com.mrsanglier.tsumegohero.coreui.extension.toTextSpec
import com.mrsanglier.tsumegohero.coreui.resources.THDrawable
import com.mrsanglier.tsumegohero.coreui.resources.THString
import com.mrsanglier.tsumegohero.coreui.theme.THTheme
import com.mrsanglier.tsumegohero.data.model.game.Rank
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.training.CollectionGenerationRules
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/**
 * Generates a collection from the bundled database: name, rank, number of problems and study mode.
 *
 * @param rankingRank ranking rank the proposed rank derives from, null when not estimated
 * @param fixedMode study mode imposed by the caller (study launched without collection), null to let the user choose
 */
class GenerateCollectionBottomSheet(
    private val rankingRank: Rank?,
    private val fixedMode: TrainingMode?,
    private val onGenerate: (name: String, rank: Rank, count: Int, mode: TrainingMode?) -> Unit,
    override val onDismiss: () -> Unit,
) : THModalBottomSheetState {

    @Composable
    override fun Content(hideBottomSheet: () -> Unit) {
        var mode by rememberSaveable { mutableStateOf(fixedMode) }
        var rankIndex by rememberSaveable {
            mutableIntStateOf(Rank.entries.indexOf(CollectionGenerationRules.suggestedRank(rankingRank, fixedMode)))
        }
        var count by rememberSaveable { mutableIntStateOf(CollectionGenerationRules.DEFAULT_COUNT) }
        // Null until the user types a name: the default one follows the rank and the count
        var customName by rememberSaveable { mutableStateOf<String?>(null) }

        val rank = Rank.entries[rankIndex]
        val defaultName = stringResource(THString.generate_defaultName, rank.label(), count)
        val name = customName ?: defaultName

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(THTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(THTheme.spacing.large),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(THTheme.spacing.small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                THIcon(icon = THDrawable.ic_auto_awesome.toIconSpec(), iconSize = IconSize.Regular)
                THText(text = THString.generate_title.toTextSpec(), style = THTheme.typography.title100)
            }

            THTextField(
                value = name,
                onValueChange = { customName = it },
                description = "".toTextSpec(),
                placeholder = THString.generate_name_placeholder.toTextSpec(),
                keyboardOptions = InputType.Default.getKeyboardOption(imeAction = ImeAction.Done),
            )

            if (fixedMode == null) {
                Section(title = THString.generate_mode.toTextSpec()) {
                    val modes = listOf<TrainingMode?>(null) + TrainingMode.entries
                    THSegmentedSelector(
                        segments = modes.map { THSegment(label = it?.label() ?: THString.generate_mode_none.toTextSpec()) },
                        selectedIndex = modes.indexOf(mode),
                        onSelect = { index ->
                            mode = modes[index]
                            rankIndex = Rank.entries.indexOf(CollectionGenerationRules.suggestedRank(rankingRank, mode))
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Section(title = THString.generate_rank.toTextSpec()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FOIconButton(
                        icon = THDrawable.ic_remove.toIconSpec(),
                        onClick = { rankIndex-- },
                        enabled = rankIndex > 0,
                    )
                    THText(
                        text = rank.label().toTextSpec(),
                        style = THTheme.typography.title100,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    FOIconButton(
                        icon = THDrawable.ic_add.toIconSpec(),
                        onClick = { rankIndex++ },
                        enabled = rankIndex < Rank.entries.lastIndex,
                    )
                }
            }

            Section(title = THString.generate_count.toTextSpec(), value = count.toString()) {
                Slider(
                    value = count.toFloat(),
                    onValueChange = { count = it.roundToInt() },
                    valueRange = CollectionGenerationRules.MIN_COUNT.toFloat()..CollectionGenerationRules.MAX_COUNT.toFloat(),
                    steps = CountSteps,
                    colors = SliderDefaults.colors(
                        thumbColor = THTheme.colors.contentTint,
                        activeTrackColor = THTheme.colors.contentTint,
                        activeTickColor = THTheme.colors.contentTint,
                        inactiveTrackColor = THTheme.colors.contentDisable,
                        inactiveTickColor = THTheme.colors.contentDisable,
                    ),
                )
            }

            THButton(
                text = THString.generate_button.toTextSpec(),
                onClick = {
                    hideBottomSheet()
                    onGenerate(name.ifBlank { defaultName }, rank, count, mode)
                },
                style = ButtonStyle.Primary,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun Section(title: TextSpec, value: String? = null, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(THTheme.spacing.small)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            THText(
                text = title,
                style = THTheme.typography.label200,
                modifier = Modifier.weight(1f),
            )
            value?.let {
                THText(text = it.toTextSpec(), style = THTheme.typography.label200, color = THTheme.colors.contentTint)
            }
        }
        content()
    }
}

/** Ranks are displayed lowercase across the app ("5k", "5k+"). */
private fun Rank.label(): String = rawValue.lowercase()

/** Positions between the min and the max of the slider, one per [CollectionGenerationRules.COUNT_STEP]. */
private val CountSteps: Int =
    (CollectionGenerationRules.MAX_COUNT - CollectionGenerationRules.MIN_COUNT) / CollectionGenerationRules.COUNT_STEP - 1
