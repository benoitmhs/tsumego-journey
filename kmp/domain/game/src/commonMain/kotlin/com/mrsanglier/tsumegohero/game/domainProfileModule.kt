package com.mrsanglier.tsumegohero.game

import com.mrsanglier.tsumegohero.game.delegate.DeriveTsumegoDelegateImpl
import com.mrsanglier.tsumegohero.game.delegate.GetCropBoardDelegateImpl
import com.mrsanglier.tsumegohero.game.delegate.ParseSgfTsumegoDelegateImpl
import com.mrsanglier.tsumegohero.game.delegate.PlayMoveBackDelegateImpl
import com.mrsanglier.tsumegohero.game.delegate.PlayMoveDelegateImpl
import com.mrsanglier.tsumegohero.game.delegate.UpdateLevelDelegateImpl
import com.mrsanglier.tsumegohero.game.usecase.NavigateReviewUseCase
import com.mrsanglier.tsumegohero.game.usecase.ObserveCurrentDailyObjectiveUseCase
import com.mrsanglier.tsumegohero.game.usecase.PlayBothColorsMoveUseCase
import com.mrsanglier.tsumegohero.game.usecase.PlayFreeMoveUseCase
import com.mrsanglier.tsumegohero.game.usecase.PlayOpponentMoveUseCase
import com.mrsanglier.tsumegohero.game.usecase.PlayPlayerMoveUseCase
import com.mrsanglier.tsumegohero.game.usecase.PlayReviewMoveUseCase
import com.mrsanglier.tsumegohero.game.usecase.RestartGameUseCase
import com.mrsanglier.tsumegohero.game.usecase.SendGameResultUseCase
import com.mrsanglier.tsumegohero.game.usecase.StartGameUseCase
import com.mrsanglier.tsumegohero.game.usecase.StartReviewUseCase
import com.mrsanglier.tsumegohero.game.usecase.SubmitSequenceUseCase
import com.mrsanglier.tsumegohero.game.usecase.GetNextRankingProblemUseCase
import com.mrsanglier.tsumegohero.game.usecase.ObserveRankingStatusUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val domainGameModule: Module = module {
    // UseCase
    singleOf(::NavigateReviewUseCase)
    singleOf(::PlayBothColorsMoveUseCase)
    singleOf(::PlayFreeMoveUseCase)
    singleOf(::PlayPlayerMoveUseCase)
    singleOf(::PlayReviewMoveUseCase)
    singleOf(::PlayOpponentMoveUseCase)
    singleOf(::RestartGameUseCase)
    singleOf(::SendGameResultUseCase)
    singleOf(::StartGameUseCase)
    singleOf(::StartReviewUseCase)
    singleOf(::SubmitSequenceUseCase)
    singleOf(::ObserveCurrentDailyObjectiveUseCase)
    singleOf(::GetNextRankingProblemUseCase)
    singleOf(::ObserveRankingStatusUseCase)

    // Delegate
    singleOf(::DeriveTsumegoDelegateImpl)
    singleOf(::GetCropBoardDelegateImpl)
    singleOf(::ParseSgfTsumegoDelegateImpl)
    singleOf(::PlayMoveDelegateImpl)
    singleOf(::PlayMoveBackDelegateImpl)
    singleOf(::UpdateLevelDelegateImpl)
}
