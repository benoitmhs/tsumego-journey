package com.mrsanglier.tsumegohero.game

import com.mrsanglier.tsumegohero.game.game.delegate.BoardViewModelDelegateImpl
import com.mrsanglier.tsumegohero.game.game.delegate.GameViewModelDelegateImpl
import com.mrsanglier.tsumegohero.game.rankestimation.RankEstimationViewModel
import com.mrsanglier.tsumegohero.game.review.ReviewViewModel
import com.mrsanglier.tsumegohero.game.reflex.ReflexViewModel
import com.mrsanglier.tsumegohero.game.training.TrainingViewModel
import com.mrsanglier.tsumegohero.game.usertsumego.UserTsumegoGameViewModel
import com.mrsanglier.tsumegohero.game.ranking.RankingViewModel
import com.mrsanglier.tsumegohero.game.study.StudyCollectionSetupDelegateImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val gameModule = module {
    factoryOf(::BoardViewModelDelegateImpl)
    factoryOf(::GameViewModelDelegateImpl)
    factoryOf(::StudyCollectionSetupDelegateImpl)

    viewModelOf(::TrainingViewModel)
    viewModelOf(::ReflexViewModel)
    viewModelOf(::RankingViewModel)
    viewModelOf(::RankEstimationViewModel)
    viewModelOf(::ReviewViewModel)
    viewModelOf(::UserTsumegoGameViewModel)
}
