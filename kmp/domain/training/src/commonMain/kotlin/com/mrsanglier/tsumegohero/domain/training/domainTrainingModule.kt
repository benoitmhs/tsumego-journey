package com.mrsanglier.tsumegohero.domain.training

import com.mrsanglier.tsumegohero.domain.training.delegate.RequeueFinishedCollectionDelegateImpl
import com.mrsanglier.tsumegohero.domain.training.delegate.SelectCollectionProblemDelegateImpl
import com.mrsanglier.tsumegohero.domain.training.srs.Sm2SrsSchedulerDelegateImpl
import com.mrsanglier.tsumegohero.domain.training.srs.SrsSchedulerDelegate
import com.mrsanglier.tsumegohero.domain.training.usecase.CreateSrsCardUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.GetDaysToNextReviewUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.GetDueReviewsUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.GetNextStudyProblemUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.IsReviewPileLowUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.GetNextTrainingProblemUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.IsCollectionStudiedUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.MarkProblemKnownUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.ReviewSrsCardUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.RecordCollectionResultUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.ObserveCollectionStudiesUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.ObserveLeechProblemsUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.ObserveProblemStudiesUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.ObserveTrainingOverviewUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.RequeueFinishedCollectionUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.ResetCollectionProgressUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.SetCollectionStudyModeUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.GenerateCollectionUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val domainTrainingModule: Module = module {
    singleOf(::ObserveCollectionStudiesUseCase)
    singleOf(::SetCollectionStudyModeUseCase)
    singleOf(::ResetCollectionProgressUseCase)
    singleOf(::RequeueFinishedCollectionUseCase)

    singleOf(::GetNextTrainingProblemUseCase)
    singleOf(::RecordCollectionResultUseCase)
    singleOf(::CreateSrsCardUseCase)
    singleOf(::ReviewSrsCardUseCase)
    singleOf(::MarkProblemKnownUseCase)
    singleOf(::GetNextStudyProblemUseCase)
    singleOf(::IsCollectionStudiedUseCase)
    singleOf(::GetDueReviewsUseCase)
    singleOf(::IsReviewPileLowUseCase)
    singleOf(::GetDaysToNextReviewUseCase)
    singleOf(::ObserveLeechProblemsUseCase)
    singleOf(::ObserveProblemStudiesUseCase)
    singleOf(::ObserveTrainingOverviewUseCase)
    singleOf(::GenerateCollectionUseCase)

    // Spaced repetition algorithm: replacing it (e.g. by FSRS) only changes this line
    single<SrsSchedulerDelegate> { Sm2SrsSchedulerDelegateImpl() }

    // Delegate
    singleOf(::RequeueFinishedCollectionDelegateImpl)
    singleOf(::SelectCollectionProblemDelegateImpl)
}
