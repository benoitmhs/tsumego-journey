package com.mrsanglier.tsumegohero.game.ranking

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mrsanglier.tsumegohero.coreui.componants.modalbottomsheet.Composable
import com.mrsanglier.tsumegohero.coreui.navigation.safeNavigation
import com.mrsanglier.tsumegohero.game.training.TrainingScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RankingRoute(
    navScope: RankingNavScope,
    viewModel: RankingViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val bottomSheet by viewModel.bottomSheet.collectAsStateWithLifecycle()

    safeNavigation(viewModel.navEvent, viewModel::consumeNavigation) { event ->
        when (event) {
            is RankingNavEvent.Review -> navScope.navigateToReview(event.tsumegoId, event.boardConfig)
            is RankingNavEvent.Promotion -> navScope.navigateToPromotion(event.rank)
            is RankingNavEvent.RankEstimation -> navScope.navigateToRankEstimation(event.tsumegoId)
            RankingNavEvent.Back -> navScope.navigateBack()
        }
    }

    TrainingScreen(
        uiState = uiState,
        navigateBack = navScope.navigateBack,
        onClickCell = viewModel::onClickCell,
    )

    bottomSheet?.Composable()
}
