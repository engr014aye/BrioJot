package com.usmanini.briojot.ui.screens.trash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.usmanini.briojot.domain.model.Note
import com.usmanini.briojot.ui.components.ConfirmDialog
import com.usmanini.briojot.ui.components.EmptyState
import com.usmanini.briojot.ui.components.NoteCard
import com.usmanini.briojot.ui.theme.BrioColors
import kotlinx.coroutines.launch

@Composable
fun TrashScreen(
    viewModel: TrashViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var notePendingDelete by remember { mutableStateOf<Note?>(null) }
    var showEmptyTrashDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BrioColors.Background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Trash",
                style = MaterialTheme.typography.headlineMedium,
                color = BrioColors.TextPrimary
            )
            if (state.notes.isNotEmpty()) {
                TextButton(onClick = { showEmptyTrashDialog = true }) {
                    Text(
                        text = "Empty Trash",
                        style = MaterialTheme.typography.labelLarge,
                        color = BrioColors.DangerRed
                    )
                }
            }
        }

        if (!state.isLoading && state.notes.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.DeleteOutline,
                title = "Trash is empty",
                subtitle = "Deleted notes appear here so you can restore them or remove them forever."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.notes, key = { it.id }) { note ->
                    NoteCard(
                        note = note,
                        onClick = {
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    message = "Restore this note to edit it",
                                    duration = SnackbarDuration.Short
                                )
                            }
                        },
                        footerActions = {
                            Column {
                                HorizontalDivider(color = BrioColors.HairlineBorder, thickness = 1.dp)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(
                                        onClick = {
                                            viewModel.restoreNote(note.id)
                                            scope.launch {
                                                snackbarHostState.currentSnackbarData?.dismiss()
                                                snackbarHostState.showSnackbar(
                                                    message = "Note restored to Home",
                                                    duration = SnackbarDuration.Short
                                                )
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.RestoreFromTrash,
                                            contentDescription = null,
                                            tint = BrioColors.AccentTeal,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Restore", color = BrioColors.AccentTeal)
                                    }

                                    TextButton(
                                        onClick = { notePendingDelete = note }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteForever,
                                            contentDescription = null,
                                            tint = BrioColors.DangerRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Delete Forever", color = BrioColors.DangerRed)
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    notePendingDelete?.let { target ->
        ConfirmDialog(
            title = "Delete permanently?",
            message = "This note cannot be recovered once deleted.",
            confirmLabel = "Delete Forever",
            onConfirm = {
                viewModel.deletePermanently(target.id)
                notePendingDelete = null
            },
            onDismiss = { notePendingDelete = null }
        )
    }

    if (showEmptyTrashDialog) {
        ConfirmDialog(
            title = "Empty Trash?",
            message = "All ${state.notes.size} trashed items will be permanently deleted.",
            confirmLabel = "Empty Trash",
            onConfirm = {
                viewModel.emptyTrash()
                showEmptyTrashDialog = false
            },
            onDismiss = { showEmptyTrashDialog = false }
        )
    }
}
