package com.mrsanglier.tsumegohero.game.study

import com.mrsanglier.tsumegohero.core.extension.handleResult
import com.mrsanglier.tsumegohero.coreui.componants.modalbottomsheet.THModalBottomSheetState
import com.mrsanglier.tsumegohero.coreui.componants.snackbar.SnackbarManager
import com.mrsanglier.tsumegohero.coreui.componants.snackbar.showError
import com.mrsanglier.tsumegohero.coreui.navigation.DashboardTab
import com.mrsanglier.tsumegohero.coreui.navigation.DashboardTabManager
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.collection.usecase.ObserveCollectionsUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.GenerateCollectionUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.SetCollectionStudyModeUseCase
import com.mrsanglier.tsumegohero.game.generation.GenerateCollectionBottomSheet
import com.mrsanglier.tsumegohero.game.usecase.ObserveRankingStatusUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * A study mode launched without collection: choose one of the collections without mode, or generate one
 * from the bundled database, then [onReady] resumes the study.
 */
interface StudyCollectionSetupDelegate {
    val bottomSheet: StateFlow<THModalBottomSheetState?>

    fun CoroutineScope.chooseCollection(mode: TrainingMode, onReady: () -> Unit, onSeeCollections: () -> Unit)
    fun CoroutineScope.generateCollection(mode: TrainingMode, onReady: () -> Unit)
}

class StudyCollectionSetupDelegateImpl(
    private val observeCollectionsUseCase: ObserveCollectionsUseCase,
    private val setCollectionStudyModeUseCase: SetCollectionStudyModeUseCase,
    private val generateCollectionUseCase: GenerateCollectionUseCase,
    private val observeRankingStatusUseCase: ObserveRankingStatusUseCase,
    private val snackbarManager: SnackbarManager,
    private val dashboardTabManager: DashboardTabManager,
) : StudyCollectionSetupDelegate {

    private val _bottomSheet = MutableStateFlow<THModalBottomSheetState?>(null)
    override val bottomSheet: StateFlow<THModalBottomSheetState?> = _bottomSheet.asStateFlow()

    override fun CoroutineScope.chooseCollection(
        mode: TrainingMode,
        onReady: () -> Unit,
        onSeeCollections: () -> Unit,
    ) {
        launch {
            val collections = observeCollectionsUseCase().first()
                .filter { it.collection.trainingMode == null && it.problemCount > 0 }
            _bottomSheet.value = ChooseStudyCollectionBottomSheet(
                mode = mode,
                collections = collections,
                onChoose = { collectionId ->
                    launch {
                        setCollectionStudyModeUseCase(collectionId, mode).handleResult(
                            onSuccess = { onReady() },
                            onError = snackbarManager::showError,
                        )
                    }
                },
                onSeeCollections = {
                    dashboardTabManager.request(DashboardTab.Collections)
                    onSeeCollections()
                },
                onDismiss = ::dismiss,
            )
        }
    }

    override fun CoroutineScope.generateCollection(mode: TrainingMode, onReady: () -> Unit) {
        launch {
            _bottomSheet.value = GenerateCollectionBottomSheet(
                rankingRank = observeRankingStatusUseCase().first().rank,
                fixedMode = mode,
                onGenerate = { name, rank, count, generatedMode ->
                    dismiss()
                    launch {
                        generateCollectionUseCase(name, rank, count, generatedMode).handleResult(
                            onSuccess = { onReady() },
                            onError = snackbarManager::showError,
                        )
                    }
                },
                onDismiss = ::dismiss,
            )
        }
    }

    private fun dismiss() {
        _bottomSheet.value = null
    }
}
