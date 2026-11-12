package com.mrsanglier.tsumegohero.game.training

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mrsanglier.tsumegohero.coreui.componants.modalbottomsheet.Composable
import com.mrsanglier.tsumegohero.coreui.componants.screen.THScreen
import com.mrsanglier.tsumegohero.coreui.componants.text.THText
import com.mrsanglier.tsumegohero.game.end.TrainingEndContent
import androidx.compose.ui.text.style.TextAlign
import com.mrsanglier.tsumegohero.coreui.componants.topbar.THTopBar
import com.mrsanglier.tsumegohero.coreui.componants.topbar.TopBarAction
import com.mrsanglier.tsumegohero.coreui.extension.rememberTopBarElevation
import com.mrsanglier.tsumegohero.coreui.navigation.safeNavigation
import com.mrsanglier.tsumegohero.coreui.theme.THTheme
import com.mrsanglier.tsumegohero.game.game.section.BoardSection
import com.mrsanglier.tsumegohero.game.training.composable.CurrentDailyObectiveProgress
import com.mrsanglier.tsumegohero.game.game.section.GameActionsSection
import com.mrsanglier.tsumegohero.game.model.Cell
import dev.chrisbanes.haze.HazeState
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun TrainingRoute(
    navScope: TrainingNavScope,
    viewModel: TrainingViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val bottomSheet by viewModel.bottomSheet.collectAsStateWithLifecycle()

    safeNavigation(viewModel.navEvent, viewModel::consumeNavigation) { event ->
        when (event) {
            is TrainingNavEvent.Review -> navScope.navigateToReview(event.tsumegoId, event.boardConfig, event.source)
            TrainingNavEvent.Back -> navScope.navigateBack()
        }
    }
    TrainingScreen(
        uiState = uiState,
        navigateBack = navScope.navigateBack,
        onClickCell = viewModel::onClickCell,
    )

    bottomSheet?.Composable()
}

@Composable
internal fun TrainingScreen(
    uiState: TrainingViewModelState,
    navigateBack: () -> Unit,
    onClickCell: (Cell) -> Unit,
) {
    val scrollState = rememberScrollState()
    val topBarHazeState = remember { HazeState() }
    val topBarElevation by rememberTopBarElevation(scrollState)

    THScreen(
        topBar = {
            THTopBar(
                title = uiState.title,
                hazeState = topBarHazeState,
                navAction = TopBarAction.back(navigateBack),
                elevation = topBarElevation,
                bottomContent = uiState.subtitle?.let { subtitle ->
                    {
                        THText(
                            text = subtitle,
                            style = THTheme.typography.content100,
                            color = THTheme.colors.contentSecondary,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = THTheme.spacing.large)
                                .padding(bottom = THTheme.spacing.small),
                        )
                    }
                },
            )
        }
    ) { innerPadding ->
        val end = uiState.end
        if (end != null) {
            TrainingEndContent(
                state = end,
                modifier = Modifier.padding(innerPadding),
            )
            return@THScreen
        }

        Column(
            modifier = Modifier.padding(innerPadding),
        ) {
            if (uiState.currentDailyObectiveProgress.attempts.isNotEmpty()) {
                uiState.currentDailyObectiveProgress.Content(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = THTheme.spacing.large)
                        .padding(bottom = THTheme.spacing.xlarge),
                )
            }

            BoardSection(
                boardState = uiState.boardState,
                modifier = Modifier.weight(1f),
                onClickCell = onClickCell,
            )

            GameActionsSection(uiState.gameActionState)
        }
    }
}
