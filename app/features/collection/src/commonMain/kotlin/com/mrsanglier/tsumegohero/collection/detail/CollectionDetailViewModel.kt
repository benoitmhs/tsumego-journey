package com.mrsanglier.tsumegohero.collection.detail

import androidx.lifecycle.SavedStateHandle
import co.touchlab.kermit.Logger
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_detail_untitledProblem
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_import_error
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_import_success
import com.mrsanglier.tsumegohero.core.result.THResult
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_detail_delete_confirm
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_detail_delete_message
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_detail_delete_title
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_detail_deleted
import com.mrsanglier.tsumegohero.core.extension.handleResult
import com.mrsanglier.tsumegohero.coreui.componants.alertdialog.AlertDialogAction
import com.mrsanglier.tsumegohero.coreui.componants.alertdialog.AlertDialogManager
import com.mrsanglier.tsumegohero.coreui.componants.alertdialog.common.CommonAlertDialogAction
import com.mrsanglier.tsumegohero.coreui.componants.alertdialog.common.DefaultAlertDialog
import com.mrsanglier.tsumegohero.coreui.componants.snackbar.showError
import com.mrsanglier.tsumegohero.domain.collection.usecase.DeleteUserTsumegoUseCase
import com.mrsanglier.tsumegohero.domain.collection.usecase.RenameCollectionUseCase
import kotlinx.coroutines.flow.combine
import com.mrsanglier.tsumegohero.coreui.componants.loading.LoadingManager
import com.mrsanglier.tsumegohero.coreui.componants.snackbar.SnackbarManager
import com.mrsanglier.tsumegohero.coreui.componants.snackbar.THSnackbarState
import com.mrsanglier.tsumegohero.coreui.componants.snackbar.showDone
import com.mrsanglier.tsumegohero.coreui.extension.toTextSpec
import com.mrsanglier.tsumegohero.coreui.resources.THPlurals
import com.mrsanglier.tsumegohero.coreui.resources.THString
import com.mrsanglier.tsumegohero.domain.collection.model.UserTsumegoPreview
import com.mrsanglier.tsumegohero.domain.collection.usecase.ImportUserTsumegoUseCase
import com.mrsanglier.tsumegohero.domain.collection.usecase.ObserveCollectionDetailUseCase
import com.mrsanglier.tsumegohero.game.game.section.BoardUiState
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_study_change_confirm
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_study_change_title
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_study_lostProgress_message
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_study_stop_confirm
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_study_stop_title
import com.mrsanglier.tsumegohero.coreui.componants.modalbottomsheet.THModalBottomSheetState
import com.mrsanglier.tsumegohero.coreui.extension.model.label
import com.mrsanglier.tsumegohero.data.model.game.TrainingMode
import com.mrsanglier.tsumegohero.domain.training.model.CollectionStudy
import com.mrsanglier.tsumegohero.domain.training.usecase.ObserveCollectionStudiesUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.ObserveLeechProblemsUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.ObserveProblemStudiesUseCase
import com.mrsanglier.tsumegohero.domain.training.model.ProblemStudy
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import com.mrsanglier.tsumegohero.domain.training.usecase.RequeueFinishedCollectionUseCase
import com.mrsanglier.tsumegohero.domain.training.usecase.SetCollectionStudyModeUseCase
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.onEach
import com.mrsanglier.tsumegohero.collection.common.StudyModeBadgeState
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.nameWithoutExtension
import io.github.vinceglb.filekit.readString

@OptIn(ExperimentalCoroutinesApi::class)
class CollectionDetailViewModel(
    private val snackbarManager: SnackbarManager,
    private val loadingManager: LoadingManager,
    private val importUserTsumegoUseCase: ImportUserTsumegoUseCase,
    private val deleteUserTsumegoUseCase: DeleteUserTsumegoUseCase,
    private val renameCollectionUseCase: RenameCollectionUseCase,
    private val alertDialogManager: AlertDialogManager,
    private val setCollectionStudyModeUseCase: SetCollectionStudyModeUseCase,
    private val requeueFinishedCollectionUseCase: RequeueFinishedCollectionUseCase,
    observeCollectionDetailUseCase: ObserveCollectionDetailUseCase,
    observeCollectionStudiesUseCase: ObserveCollectionStudiesUseCase,
    observeLeechProblemsUseCase: ObserveLeechProblemsUseCase,
    observeProblemStudiesUseCase: ObserveProblemStudiesUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val args: CollectionDetailDestination = savedStateHandle.toRoute()

    internal val navEvent = MutableStateFlow<NavEvent?>(null)

    private val isEditMode = MutableStateFlow(false)

    /** Name typed in the top bar while in edit mode */
    private val editedName = MutableStateFlow<String?>(null)
    private var collectionName: String? = null

    /** Current study of the collection, null when it is not studied */
    private var study: CollectionStudy? = null

    private val _bottomSheet = MutableStateFlow<THModalBottomSheetState?>(null)
    internal val bottomSheet: StateFlow<THModalBottomSheetState?> = _bottomSheet.asStateFlow()

    private val studyFlow = observeCollectionStudiesUseCase()
        .map { studies -> studies[args.collectionId] }
        .onEach { study = it }

    /** Study state of the problems, by problem id, in the mode of the collection */
    private val problemStudiesFlow = studyFlow
        .map { it?.mode }
        .distinctUntilChanged()
        .flatMapLatest { mode ->
            mode?.let { observeProblemStudiesUseCase(args.collectionId, it).map { studies -> mode to studies } }
                ?: flowOf(null)
        }

    internal val uiState: StateFlow<CollectionDetailViewModelState> =
        combine(
            observeCollectionDetailUseCase(args.collectionId)
                .onEach { detail ->
                    // The collection no longer exists: nothing to show
                    if (detail == null) navEvent.value = NavEvent.Back
                    collectionName = detail?.collection?.name
                },
            isEditMode,
            editedName,
            studyFlow,
            combine(observeLeechProblemsUseCase(args.collectionId), problemStudiesFlow, ::Pair),
        ) { detail, isEditMode, editedName, study, (leechIds, problemStudies) ->
            CollectionDetailViewModelState(
                title = (detail?.collection?.name ?: args.collectionName)?.toTextSpec(),
                problems = detail?.problems?.mapIndexed { index, problem ->
                    problem.toItemState(index).copy(
                        isLeech = problem.id in leechIds,
                        study = problemStudies
                            ?.takeUnless { isEditMode }
                            ?.let { (mode, studies) -> studies[problem.id]?.toUiState(mode) },
                    )
                },
                isEditMode = isEditMode,
                editedName = editedName.takeIf { isEditMode },
                studyPanel = study?.let { study ->
                    StudyPanelState(
                        badge = StudyModeBadgeState.of(study),
                        progressPercent = (study.progress * 100).roundToInt(),
                        canStart = study.problemCount > 0,
                    )
                },
            )
        }
            .stateIn(
                viewModelScope,
                // Kept while the screen is in the back stack: coming back does not rebuild every preview
                SharingStarted.Lazily,
                CollectionDetailViewModelState(title = args.collectionName?.toTextSpec()),
            )

    internal fun openStudy() {
        _bottomSheet.value = StudyModeBottomSheet(
            study = study,
            onModeSelected = ::onStudyModeSelected,
            onDismiss = { _bottomSheet.value = null },
        )
    }

    /** Changing or stopping the study loses the progress of the current mode: confirmed first when there is some. */
    private fun onStudyModeSelected(mode: TrainingMode?) {
        val currentStudy = study
        if (mode == currentStudy?.mode) return
        if (currentStudy == null || !currentStudy.hasProgress) {
            setStudyMode(mode)
            return
        }

        alertDialogManager.showDialog(
            DefaultAlertDialog(
                title = if (mode == null) {
                    THString.collection_study_stop_title.toTextSpec()
                } else {
                    THString.collection_study_change_title.toTextSpec()
                },
                description = THString.collection_study_lostProgress_message.toTextSpec(currentStudy.mode.label()),
                actions = listOf(
                    CommonAlertDialogAction.cancel(),
                    AlertDialogAction(
                        text = if (mode == null) {
                            THString.collection_study_stop_confirm.toTextSpec()
                        } else {
                            THString.collection_study_change_confirm.toTextSpec()
                        },
                        type = AlertDialogAction.Type.Dangerous,
                        onClick = { setStudyMode(mode) },
                    ),
                ),
            ),
        )
    }

    private fun setStudyMode(mode: TrainingMode?) {
        viewModelScope.launch {
            setCollectionStudyModeUseCase(collectionId = args.collectionId, mode = mode).handleResult(
                onSuccess = {},
                onError = snackbarManager::showError,
            )
        }
    }

    /** Trains on this collection alone, in its mode. */
    internal fun startStudy() {
        val mode = study?.mode ?: return
        navEvent.value = NavEvent.Training(collectionId = args.collectionId, mode = mode)
    }

    internal fun stopStudy() {
        onStudyModeSelected(null)
    }

    internal fun addManually() {
        navEvent.value = NavEvent.TsumegoEdition(collectionId = args.collectionId, tsumegoId = null)
    }

    /** Entering edit mode makes the name editable; leaving it saves the new name (a blank name is ignored). */
    internal fun toggleEditMode() {
        if (isEditMode.value) {
            val name = editedName.value
            isEditMode.value = false
            editedName.value = null
            if (name != null && name.trim() != collectionName) saveName(name)
        } else {
            editedName.value = collectionName.orEmpty()
            isEditMode.value = true
        }
    }

    /** Long click on a problem */
    internal fun enterEditMode() {
        if (!isEditMode.value) toggleEditMode()
    }

    internal fun onNameChange(name: String) {
        editedName.value = name
    }

    private fun saveName(name: String) {
        viewModelScope.launch {
            renameCollectionUseCase(collectionId = args.collectionId, name = name).handleResult(
                onSuccess = {},
                onError = snackbarManager::showError,
            )
        }
    }

    /** Opens the problem: edition flow in edit mode, game otherwise. */
    internal fun openProblem(tsumegoId: String) {
        navEvent.value = if (isEditMode.value) {
            NavEvent.TsumegoEdition(collectionId = args.collectionId, tsumegoId = tsumegoId)
        } else {
            NavEvent.Problem(collectionId = args.collectionId, tsumegoId = tsumegoId)
        }
    }

    /** Asks for confirmation, then deletes the problem. */
    internal fun deleteProblem(tsumegoId: String) {
        alertDialogManager.showDialog(
            DefaultAlertDialog(
                title = THString.collection_detail_delete_title.toTextSpec(),
                description = THString.collection_detail_delete_message.toTextSpec(),
                actions = listOf(
                    CommonAlertDialogAction.cancel(),
                    AlertDialogAction(
                        text = THString.collection_detail_delete_confirm.toTextSpec(),
                        type = AlertDialogAction.Type.Dangerous,
                        onClick = { confirmDelete(tsumegoId) },
                    ),
                ),
            ),
        )
    }

    private fun confirmDelete(tsumegoId: String) {
        viewModelScope.launch {
            deleteUserTsumegoUseCase(tsumegoId).handleResult(
                onSuccess = { snackbarManager.showDone(THString.collection_detail_deleted.toTextSpec()) },
                onError = snackbarManager::showError,
            )
        }
    }

    /** Imports each file as a problem, then reports successes and the files that could not be read. */
    internal fun importSgfFiles(files: List<PlatformFile>) {
        if (files.isEmpty()) return
        viewModelScope.launch {
            loadingManager.withLoading {
                val failedFiles = mutableListOf<String>()
                var importedCount = 0

                requeueFinishedCollectionUseCase(args.collectionId) {
                    files.forEach { file ->
                        val result = try {
                            importUserTsumegoUseCase(
                                collectionId = args.collectionId,
                                fileName = file.nameWithoutExtension,
                                sgf = file.readString(),
                            )
                        } catch (e: Exception) {
                            Logger.e(e) { "Cannot read ${file.name}" }
                            null
                        }
                        if (result is THResult.Success) importedCount++ else failedFiles += file.name
                    }
                }

                if (importedCount > 0) {
                    snackbarManager.showDone(
                        THPlurals.collection_import_success.toTextSpec(importedCount, importedCount),
                    )
                }
                if (failedFiles.isNotEmpty()) {
                    snackbarManager.showSnackBar(
                        THSnackbarState.Error(
                            text = THString.collection_import_error.toTextSpec(failedFiles.joinToString()),
                        ),
                    )
                }
            }
        }
    }

    internal fun consumeNavigation() {
        navEvent.value = null
    }

    private fun UserTsumegoPreview.toItemState(index: Int): TsumegoGridItemState = TsumegoGridItemState(
        id = id,
        title = title?.toTextSpec() ?: THString.collection_detail_untitledProblem.toTextSpec(index + 1),
        difficulty = rank?.rawValue?.lowercase()?.toTextSpec(),
        boardUiState = BoardUiState(
            boardSize = boardSize,
            blackStones = blackStones,
            whiteStones = whiteStones,
            cropBoard = cropBoard,
        ),
    )

    private fun ProblemStudy.toUiState(mode: TrainingMode): ProblemStudyUiState = when (this) {
        ProblemStudy.Mastered -> ProblemStudyUiState.Mastered(mode)
        is ProblemStudy.Assimilation -> ProblemStudyUiState.Assimilation(mode, ratio)
        is ProblemStudy.Series -> ProblemStudyUiState.Series(
            mode = mode,
            slots = List(requiredCount) { slot ->
                when {
                    slot < successCount -> ProblemStudyUiState.SeriesSlot.Success
                    slot == 0 && isFailed -> ProblemStudyUiState.SeriesSlot.Failure
                    else -> ProblemStudyUiState.SeriesSlot.Pending
                }
            },
        )
    }

    internal sealed interface NavEvent {
        data object Back : NavEvent
        data class TsumegoEdition(val collectionId: String, val tsumegoId: String?) : NavEvent
        data class Problem(val collectionId: String, val tsumegoId: String) : NavEvent
        data class Training(val collectionId: String, val mode: TrainingMode) : NavEvent
    }
}
