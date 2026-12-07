package com.usmanini.briojot.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.usmanini.briojot.domain.model.HomeFilter
import com.usmanini.briojot.domain.model.Note
import com.usmanini.briojot.domain.model.ViewMode
import com.usmanini.briojot.ui.components.EmptyState
import com.usmanini.briojot.ui.components.ExpandableFab
import com.usmanini.briojot.ui.components.NoteCard
import com.usmanini.briojot.ui.theme.BrioColors
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    snackbarHostState: SnackbarHostState,
    onOpenNote: (Long) -> Unit,
    onCreateNote: (isChecklist: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var fabExpanded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BrioColors.Background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "BrioJot",
                    style = MaterialTheme.typography.headlineMedium,
                    color = BrioColors.TextPrimary
                )
                IconButton(
                    onClick = {
                        fabExpanded = false
                        viewModel.toggleViewMode()
                    }
                ) {
                    Icon(
                        imageVector = if (state.viewMode == ViewMode.GRID) {
                            Icons.Outlined.ViewAgenda
                        } else {
                            Icons.Outlined.GridView
                        },
                        contentDescription = if (state.viewMode == ViewMode.GRID) {
                            "Switch to list view"
                        } else {
                            "Switch to grid view"
                        },
                        tint = BrioColors.TextPrimary
                    )
                }
            }

            // Instant local search bar
            SearchBarField(
                query = state.searchQuery,
                onQueryChange = viewModel::onSearchQueryChange,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Horizontal filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(HomeFilter.entries, key = { it.name }) { filter ->
                    val selected = state.selectedFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = {
                            fabExpanded = false
                            viewModel.onFilterSelected(filter)
                        },
                        label = {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else BrioColors.TextSecondary
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrioColors.AccentTeal,
                            containerColor = BrioColors.Surface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = BrioColors.HairlineBorder,
                            selectedBorderColor = BrioColors.AccentTeal
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Main notes area
            if (!state.isLoading && state.pinnedNotes.isEmpty() && state.otherNotes.isEmpty()) {
                val isFiltered = state.hasAnyNotes
                EmptyState(
                    icon = if (isFiltered) Icons.Outlined.SearchOff else Icons.Outlined.Description,
                    title = if (isFiltered) "No matching notes" else "Your workspace is ready",
                    subtitle = if (isFiltered) {
                        "Try clearing your search or switching filters."
                    } else {
                        "Tap + to jot down a quick note or create an interactive checklist."
                    }
                )
            } else {
                val columnCount = if (state.viewMode == ViewMode.GRID) 2 else 1
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(columnCount),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = 96.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalItemSpacing = 10.dp
                ) {
                    if (state.pinnedNotes.isNotEmpty()) {
                        item(
                            key = "header_pinned",
                            span = StaggeredGridItemSpan.FullLine
                        ) {
                            SectionHeader(title = "Pinned")
                        }

                        items(
                            items = state.pinnedNotes,
                            key = { "note_${it.id}" }
                        ) { note ->
                            SwipeableNoteCard(
                                note = note,
                                onOpen = {
                                    fabExpanded = false
                                    onOpenNote(note.id)
                                },
                                onArchive = {
                                    viewModel.archiveNote(note.id)
                                    scope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        val res = snackbarHostState.showSnackbar(
                                            message = "Note archived",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (res == SnackbarResult.ActionPerformed) {
                                            viewModel.unarchiveNote(note.id)
                                        }
                                    }
                                },
                                onTrash = {
                                    viewModel.moveToTrash(note.id)
                                    scope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        val res = snackbarHostState.showSnackbar(
                                            message = "Moved to Trash",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (res == SnackbarResult.ActionPerformed) {
                                            viewModel.restoreFromTrash(note.id)
                                        }
                                    }
                                }
                            )
                        }
                    }

                    if (state.otherNotes.isNotEmpty()) {
                        if (state.pinnedNotes.isNotEmpty()) {
                            item(
                                key = "header_others",
                                span = StaggeredGridItemSpan.FullLine
                            ) {
                                SectionHeader(
                                    title = "Others",
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                        }

                        items(
                            items = state.otherNotes,
                            key = { "note_${it.id}" }
                        ) { note ->
                            SwipeableNoteCard(
                                note = note,
                                onOpen = {
                                    fabExpanded = false
                                    onOpenNote(note.id)
                                },
                                onArchive = {
                                    viewModel.archiveNote(note.id)
                                    scope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        val res = snackbarHostState.showSnackbar(
                                            message = "Note archived",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (res == SnackbarResult.ActionPerformed) {
                                            viewModel.unarchiveNote(note.id)
                                        }
                                    }
                                },
                                onTrash = {
                                    viewModel.moveToTrash(note.id)
                                    scope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        val res = snackbarHostState.showSnackbar(
                                            message = "Moved to Trash",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (res == SnackbarResult.ActionPerformed) {
                                            viewModel.restoreFromTrash(note.id)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Scrim when FAB menu is expanded
        AnimatedVisibility(
            visible = fabExpanded,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.14f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        fabExpanded = false
                    }
            )
        }

        // Expandable FAB
        ExpandableFab(
            expanded = fabExpanded,
            onToggle = { fabExpanded = !fabExpanded },
            onNewNote = {
                fabExpanded = false
                onCreateNote(false)
            },
            onNewChecklist = {
                fabExpanded = false
                onCreateNote(true)
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 18.dp)
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = BrioColors.TextSecondary,
        modifier = modifier.padding(start = 4.dp, top = 2.dp, bottom = 2.dp)
    )
}

@Composable
private fun SearchBarField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = BrioColors.Surface,
        border = BorderStroke(1.dp, BrioColors.HairlineBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = BrioColors.TextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search notes & checklists...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrioColors.TextSecondary
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = BrioColors.TextPrimary
                    ),
                    cursorBrush = SolidColor(BrioColors.AccentTeal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Clear search",
                    tint = BrioColors.TextSecondary,
                    modifier = Modifier
                        .size(18.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { onQueryChange("") }
                )
            }
        }
    }
}

@Composable
private fun SwipeableNoteCard(
    note: Note,
    onOpen: () -> Unit,
    onArchive: () -> Unit,
    onTrash: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    onArchive()
                    true
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    onTrash()
                    true
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    LaunchedEffect(note.id, note.updatedAt) {
        if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val isArchive = direction == SwipeToDismissBoxValue.StartToEnd
            val bgColor = when (direction) {
                SwipeToDismissBoxValue.StartToEnd -> BrioColors.ArchiveTintBg
                SwipeToDismissBoxValue.EndToStart -> BrioColors.DangerRedBg
                SwipeToDismissBoxValue.Settled -> Color.Transparent
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(bgColor)
                    .padding(horizontal = 18.dp),
                contentAlignment = if (isArchive) Alignment.CenterStart else Alignment.CenterEnd
            ) {
                if (direction != SwipeToDismissBoxValue.Settled) {
                    Icon(
                        imageVector = if (isArchive) Icons.Outlined.Archive else Icons.Outlined.DeleteOutline,
                        contentDescription = if (isArchive) "Archive" else "Trash",
                        tint = if (isArchive) BrioColors.AccentTeal else BrioColors.DangerRed,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    ) {
        NoteCard(
            note = note,
            onClick = onOpen
        )
    }
}
