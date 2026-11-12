package com.mrsanglier.tsumegohero.collection.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_detail_empty_message
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_detail_empty_title
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_detail_fab_importSgf
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_detail_fab_manualEntry
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_newCollection_placeholder
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_menu
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_school
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_detail_menu_study
import com.mrsanglier.tsumegohero.app.coreui.resources.collection_study_stop
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_circle_no
import com.mrsanglier.tsumegohero.coreui.componants.modalbottomsheet.Composable
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_edit
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_import
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_puzzle
import com.mrsanglier.tsumegohero.collection.common.EmptyState
import com.mrsanglier.tsumegohero.collection.detail.composable.TsumegoGridItem
import com.mrsanglier.tsumegohero.collection.list.FabMenuContentPadding
import com.mrsanglier.tsumegohero.coreui.componants.fabmenu.THFabMenu
import com.mrsanglier.tsumegohero.coreui.componants.loading.BackHandler
import com.mrsanglier.tsumegohero.coreui.componants.loading.ScreenLoadingContent
import com.mrsanglier.tsumegohero.coreui.componants.fabmenu.rememberHideOnScrollState
import com.mrsanglier.tsumegohero.coreui.componants.fabmenu.THFabMenuItem
import com.mrsanglier.tsumegohero.coreui.componants.screen.THScreen
import com.mrsanglier.tsumegohero.coreui.componants.scrollbar.THLazyGridScrollbar
import com.mrsanglier.tsumegohero.coreui.componants.topbar.THTopBar
import com.mrsanglier.tsumegohero.coreui.componants.topbar.TopBarAction
import com.mrsanglier.tsumegohero.coreui.componants.topbar.TopBarTitleTextField
import com.mrsanglier.tsumegohero.coreui.extension.rememberTopBarElevation
import com.mrsanglier.tsumegohero.coreui.extension.toIconSpec
import com.mrsanglier.tsumegohero.coreui.extension.toTextSpec
import com.mrsanglier.tsumegohero.coreui.navigation.safeNavigation
import com.mrsanglier.tsumegohero.coreui.resources.THDrawable
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_clock
import com.mrsanglier.tsumegohero.app.coreui.resources.ic_close
import com.mrsanglier.tsumegohero.coreui.resources.THString
import com.mrsanglier.tsumegohero.coreui.theme.THTheme
import dev.chrisbanes.haze.HazeState
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import dev.chrisbanes.haze.hazeSource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CollectionDetailRoute(
    navScope: CollectionDetailNavScope,
    viewModel: CollectionDetailViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val bottomSheet by viewModel.bottomSheet.collectAsStateWithLifecycle()

    safeNavigation(viewModel.navEvent, viewModel::consumeNavigation) { event ->
        when (event) {
            CollectionDetailViewModel.NavEvent.Back -> navScope.navigateBack()
            is CollectionDetailViewModel.NavEvent.TsumegoEdition ->
                navScope.navigateToTsumegoEdition(event.collectionId, event.tsumegoId)

            is CollectionDetailViewModel.NavEvent.Problem -> navScope.navigateToProblem(event.collectionId, event.tsumegoId)
            is CollectionDetailViewModel.NavEvent.Training -> navScope.navigateToTraining(event.collectionId, event.mode)
        }
    }

    // Back leaves the edit mode first (and saves the name)
    BackHandler(enabled = uiState.isEditMode, onBack = viewModel::toggleEditMode)

    // No extension filter: .sgf has no reliable MIME type, so it may not be selectable on Android
    val sgfPicker = rememberFilePickerLauncher(
        type = FileKitType.File(),
        mode = FileKitMode.Multiple(),
    ) { files ->
        files?.let(viewModel::importSgfFiles)
    }

    CollectionDetailScreen(
        uiState = uiState,
        navigateBack = navScope.navigateBack,
        onToggleEditMode = viewModel::toggleEditMode,
        onNameChange = viewModel::onNameChange,
        onClickProblem = viewModel::openProblem,
        onLongClickProblem = viewModel::enterEditMode,
        onDeleteProblem = viewModel::deleteProblem,
        onStartStudy = viewModel::startStudy,
        // "Study" while the collection has no mode, "Stop studying" once it has one (the study panel starts it)
        fabItems = remember(viewModel, sgfPicker, uiState.studyPanel == null) {
            listOf(
                if (uiState.studyPanel == null) {
                    THFabMenuItem(
                        label = THString.collection_detail_menu_study.toTextSpec(),
                        icon = THDrawable.ic_school.toIconSpec(),
                        onClick = viewModel::openStudy,
                    )
                } else {
                    THFabMenuItem(
                        label = THString.collection_study_stop.toTextSpec(),
                        icon = THDrawable.ic_circle_no.toIconSpec(),
                        onClick = viewModel::stopStudy,
                        isDestructive = true,
                    )
                },
                THFabMenuItem(
                    label = THString.collection_detail_fab_manualEntry.toTextSpec(),
                    icon = THDrawable.ic_edit.toIconSpec(),
                    onClick = viewModel::addManually,
                ),
                THFabMenuItem(
                    label = THString.collection_detail_fab_importSgf.toTextSpec(),
                    icon = THDrawable.ic_import.toIconSpec(),
                    onClick = { sgfPicker.launch() },
                ),
            )
        },
    )

    bottomSheet?.Composable()
}

@Composable
private fun CollectionDetailScreen(
    uiState: CollectionDetailViewModelState,
    navigateBack: () -> Unit,
    onToggleEditMode: () -> Unit,
    onNameChange: (String) -> Unit,
    onClickProblem: (tsumegoId: String) -> Unit,
    onLongClickProblem: () -> Unit,
    onDeleteProblem: (tsumegoId: String) -> Unit,
    onStartStudy: () -> Unit,
    fabItems: List<THFabMenuItem>,
) {
    val density = LocalDensity.current
    // Keeps the last problems reachable above the study panel
    var studyPanelHeight by remember { mutableStateOf(0.dp) }
    val bottomOverlayPadding = FabMenuContentPadding + if (uiState.studyPanel == null) 0.dp else studyPanelHeight

    val gridState = rememberLazyGridState()
    val fabVisibility = rememberHideOnScrollState()
    val topBarHazeState = remember { HazeState() }
    val topBarElevation by rememberTopBarElevation(gridState)

    THScreen(
        topBar = {
            THTopBar(
                title = uiState.title,
                hazeState = topBarHazeState,
                elevation = topBarElevation,
                maxLines = 3,
                navAction = TopBarAction.back(navigateBack),
                titleContent = uiState.editedName?.let { name ->
                    {
                        TopBarTitleTextField(
                            value = name,
                            onValueChange = onNameChange,
                            placeholder = THString.collection_newCollection_placeholder.toTextSpec(),
                        )
                    }
                },
                trailingAction = if (uiState.problems == null) {
                    null
                } else {
                    TopBarAction.Icon(
                        icon = (if (uiState.isEditMode) THDrawable.ic_close else THDrawable.ic_edit).toIconSpec(),
                        onClick = onToggleEditMode,
                    )
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(fabVisibility.nestedScrollConnection),
        ) {
            when {
                uiState.problems == null -> ScreenLoadingContent(modifier = Modifier.padding(innerPadding))
                uiState.problems.isEmpty() -> EmptyState(
                    icon = THDrawable.ic_puzzle.toIconSpec(),
                    title = THString.collection_detail_empty_title.toTextSpec(),
                    message = THString.collection_detail_empty_message.toTextSpec(),
                    modifier = Modifier.padding(innerPadding),
                )

                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(GridColumnCount),
                    state = gridState,
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(topBarHazeState),
                    contentPadding = PaddingValues(
                        top = innerPadding.calculateTopPadding() + THTheme.spacing.small,
                        bottom = innerPadding.calculateBottomPadding() + bottomOverlayPadding,
                        start = THTheme.spacing.large,
                        end = THTheme.spacing.large,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(THTheme.spacing.large),
                    verticalArrangement = Arrangement.spacedBy(THTheme.spacing.large),
                ) {
                    items(
                        items = uiState.problems,
                        key = { it.id },
                        contentType = { "tsumego.item" },
                    ) { item ->
                        TsumegoGridItem(
                            state = item,
                            isEditMode = uiState.isEditMode,
                            onClick = { onClickProblem(item.id) },
                            onLongClick = onLongClickProblem.takeUnless { uiState.isEditMode },
                            onDelete = { onDeleteProblem(item.id) },
                        )
                    }
                }
            }

            if (!uiState.problems.isNullOrEmpty()) {
                // Track between the top bar and the FAB
                THLazyGridScrollbar(
                    state = gridState,
                    modifier = Modifier.padding(
                        top = innerPadding.calculateTopPadding() + THTheme.spacing.small,
                        bottom = innerPadding.calculateBottomPadding() + bottomOverlayPadding,
                    ),
                )
            }

            Column(
                // Full width: without the study panel, the column would shrink to the FAB and center it
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.End,
            ) {
                THFabMenu(
                    icon = THDrawable.ic_menu.toIconSpec(),
                    expandedIcon = THDrawable.ic_close.toIconSpec(),
                    items = fabItems,
                    // Shown with the content, hidden while scrolling down
                    visible = uiState.problems != null && fabVisibility.isVisible,
                    modifier = if (uiState.studyPanel == null) Modifier.navigationBarsPadding() else Modifier,
                )

                // Edit mode works on the problems: the study panel steps aside
                AnimatedVisibility(
                    visible = uiState.studyPanel != null && !uiState.isEditMode,
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                ) {
                    uiState.studyPanel?.let { panel ->
                        StudyPanel(
                            state = panel,
                            onStart = onStartStudy,
                            modifier = Modifier.onSizeChanged { size ->
                                studyPanelHeight = with(density) { size.height.toDp() }
                            },
                        )
                    }
                }
            }
        }
    }
}

private const val GridColumnCount: Int = 2
