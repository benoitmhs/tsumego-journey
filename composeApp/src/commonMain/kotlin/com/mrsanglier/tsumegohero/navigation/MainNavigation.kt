package com.mrsanglier.tsumegohero.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.mrsanglier.tsumegohero.collection.detail.CollectionDetailDestination
import com.mrsanglier.tsumegohero.collection.detail.CollectionDetailNavScope
import com.mrsanglier.tsumegohero.problemedition.create.CreateProblemDestination
import com.mrsanglier.tsumegohero.problemedition.create.CreateProblemNavScope
import com.mrsanglier.tsumegohero.problemedition.edit.EditProblemDestination
import com.mrsanglier.tsumegohero.problemedition.edit.EditProblemNavScope
import com.mrsanglier.tsumegohero.dashboard.navigation.DashboardDestination
import com.mrsanglier.tsumegohero.dashboard.navigation.DashboardNavScope
import com.mrsanglier.tsumegohero.game.promotion.LevelPromotionDestination
import com.mrsanglier.tsumegohero.game.promotion.LevelPromotionNavScope
import com.mrsanglier.tsumegohero.game.ranking.RankingDestination
import com.mrsanglier.tsumegohero.game.ranking.RankingNavScope
import com.mrsanglier.tsumegohero.game.rankestimation.RankEstimationDestination
import com.mrsanglier.tsumegohero.game.rankestimation.RankEstimationNavScope
import com.mrsanglier.tsumegohero.game.rankestimation.result.RankEstimationResultDestination
import com.mrsanglier.tsumegohero.game.rankestimation.result.RankEstimationResultNavScope
import com.mrsanglier.tsumegohero.game.review.ReviewDestination
import com.mrsanglier.tsumegohero.game.review.ReviewNavScope
import com.mrsanglier.tsumegohero.game.reflex.ReflexDestination
import com.mrsanglier.tsumegohero.game.reflex.ReflexNavScope
import com.mrsanglier.tsumegohero.game.training.TrainingDestination
import com.mrsanglier.tsumegohero.coreui.navigation.THDestination
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.game.training.TrainingNavScope
import com.mrsanglier.tsumegohero.game.usertsumego.UserTsumegoGameDestination
import com.mrsanglier.tsumegohero.game.usertsumego.UserTsumegoGameNavScope
import com.mrsanglier.tsumegohero.data.model.game.TsumegoSource
import com.mrsanglier.tsumegohero.navigation.animation.THNavHost
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun MainNavigation(
    viewModel: MainNavigationViewModel = koinViewModel(),
) {
    val navController = rememberNavController()

    THNavHost(
        navController = navController,
        startDestination = DashboardDestination,
    ) {
        DashboardDestination.composable(
            navGraphBuilder = this,
            navScope = DashboardNavScope(
                navigateToTraining = { trainingMode, collectionId ->
                    navController.navigate(trainingDestination(trainingMode, collectionId))
                },
                navigateToRanking = { navController.navigate(RankingDestination) },
                navigateToCollection = { collectionId, collectionName ->
                    navController.navigate(
                        CollectionDetailDestination(collectionId = collectionId, collectionName = collectionName)
                    )
                },
            ),
        )

        CollectionDetailDestination.composable(
            navGraphBuilder = this,
            navScope = CollectionDetailNavScope(
                navigateBack = navController::popBackStack,
                navigateToTsumegoEdition = { collectionId, tsumegoId ->
                    navController.navigate(
                        if (tsumegoId == null) {
                            CreateProblemDestination(collectionId = collectionId)
                        } else {
                            EditProblemDestination(collectionId = collectionId, tsumegoId = tsumegoId)
                        }
                    )
                },
                navigateToProblem = { collectionId, tsumegoId ->
                    navController.navigate(UserTsumegoGameDestination(collectionId = collectionId, tsumegoId = tsumegoId))
                },
                navigateToTraining = { collectionId, trainingMode ->
                    navController.navigate(trainingDestination(trainingMode, collectionId))
                },
            ),
        )

        UserTsumegoGameDestination.composable(
            navGraphBuilder = this,
            navScope = UserTsumegoGameNavScope(
                navigateBack = navController::popBackStack,
                navigateToReview = { tsumegoId ->
                    navController.navigate(
                        ReviewDestination(
                            tsumegoId = tsumegoId,
                            rotation = null,
                            changeColor = null,
                            source = TsumegoSource.UserCollection,
                        )
                    )
                },
                navigateToEdition = { collectionId, tsumegoId ->
                    navController.navigate(EditProblemDestination(collectionId = collectionId, tsumegoId = tsumegoId))
                },
            ),
        )

        CreateProblemDestination.composable(
            navGraphBuilder = this,
            navScope = CreateProblemNavScope(
                navigateBack = navController::popBackStack,
            ),
        )

        EditProblemDestination.composable(
            navGraphBuilder = this,
            navScope = EditProblemNavScope(
                navigateBack = navController::popBackStack,
            ),
        )

        ReflexDestination.composable(
            navGraphBuilder = this,
            navScope = ReflexNavScope(
                navigateBack = navController::popBackStack,
                navigateToReview = { tsumegoId, boardConfig ->
                    navController.navigate(
                        ReviewDestination(
                            tsumegoId = tsumegoId,
                            rotation = boardConfig.rotation,
                            changeColor = boardConfig.changeColor,
                            transpose = boardConfig.transpose,
                            source = TsumegoSource.UserCollection,
                        )
                    )
                },
            ),
        )

        TrainingDestination.composable(
            navGraphBuilder = this,
            navScope = TrainingNavScope(
                navigateBack = navController::popBackStack,
                navigateToReview = { tsumegoId, boardConfig, source ->
                    navController.navigate(
                        ReviewDestination(
                            tsumegoId = tsumegoId,
                            rotation = boardConfig.rotation,
                            changeColor = boardConfig.changeColor,
                            transpose = boardConfig.transpose,
                            source = source,
                        )
                    )
                },
            )
        )

        RankingDestination.composable(
            navGraphBuilder = this,
            navScope = RankingNavScope(
                navigateBack = navController::popBackStack,
                navigateToReview = { tsumegoId, boardConfig ->
                    navController.navigate(
                        ReviewDestination(
                            tsumegoId = tsumegoId,
                            rotation = boardConfig.rotation,
                            changeColor = boardConfig.changeColor,
                            transpose = boardConfig.transpose,
                        )
                    )
                },
                navigateToPromotion = { rank ->
                    navController.navigate(LevelPromotionDestination(rank = rank.rawValue))
                },
                navigateToRankEstimation = { tsumegoId ->
                    navController.navigate(RankEstimationDestination(tsumegoId = tsumegoId)) {
                        popUpTo<RankingDestination> { inclusive = true }
                    }
                },
            )
        )

        LevelPromotionDestination.composable(
            navGraphBuilder = this,
            navScope = LevelPromotionNavScope(
                close = navController::popBackStack,
            )
        )

        RankEstimationDestination.composable(
            navGraphBuilder = this,
            navScope = RankEstimationNavScope(
                navigateBack = navController::popBackStack,
                navigateToReview = { tsumegoId, boardConfig ->
                    navController.navigate(
                        ReviewDestination(
                            tsumegoId = tsumegoId,
                            rotation = boardConfig.rotation,
                            changeColor = boardConfig.changeColor,
                            transpose = boardConfig.transpose,
                        )
                    )
                },
                navigateToResult = { level ->
                    navController.navigate(
                        RankEstimationResultDestination(rank = level.rank.rawValue)
                    ) {
                        // The estimation is over: close, "Super" or a back gesture all lead back home
                        popUpTo<RankEstimationDestination> { inclusive = true }
                    }
                },
            )
        )

        RankEstimationResultDestination.composable(
            navGraphBuilder = this,
            navScope = RankEstimationResultNavScope(
                close = navController::popBackStack,
            )
        )

        ReviewDestination.composable(
            navGraphBuilder = this,
            navScope = ReviewNavScope(
                navigateBack = navController::popBackStack,
            )
        )
    }
}

/** Reflex is studied by spaced repetition, the other modes by the training screen. */
private fun trainingDestination(trainingMode: TrainingMode, collectionId: String?): THDestination =
    if (trainingMode == TrainingMode.Flash) {
        ReflexDestination(collectionId = collectionId)
    } else {
        TrainingDestination(trainingMode = trainingMode, collectionId = collectionId)
    }
