package com.mrsanglier.tsumegohero.domain.training

import com.mrsanglier.tsumegohero.domain.training.usecase.ObserveTrainingCollectionUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.ResetCollectionProgressUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.SetTrainingCollectionUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val domainTrainingModule: Module = module {
    singleOf(::ObserveTrainingCollectionUseCase)
    singleOf(::SetTrainingCollectionUseCase)
    singleOf(::ResetCollectionProgressUseCase)
}
