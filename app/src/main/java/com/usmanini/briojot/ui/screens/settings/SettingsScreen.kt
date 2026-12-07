package com.usmanini.briojot.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.usmanini.briojot.R
import com.usmanini.briojot.domain.model.SortOrder
import com.usmanini.briojot.domain.model.ViewMode
import com.usmanini.briojot.ui.components.ConfirmDialog
import com.usmanini.briojot.ui.theme.BrioColors
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var showClearTrashDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BrioColors.Background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = BrioColors.TextPrimary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        // Default View Mode
        item {
            SettingsCard(title = "Default View Mode") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ViewModeOption(
                        label = "Grid",
                        icon = Icons.Outlined.GridView,
                        selected = state.preferences.viewMode == ViewMode.GRID,
                        onClick = { viewModel.setViewMode(ViewMode.GRID) },
                        modifier = Modifier.weight(1f)
                    )
                    ViewModeOption(
                        label = "List",
                        icon = Icons.Outlined.ViewAgenda,
                        selected = state.preferences.viewMode == ViewMode.LIST,
                        onClick = { viewModel.setViewMode(ViewMode.LIST) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Default Sort Order
        item {
            SettingsCard(title = "Default Sort Order") {
                Column {
                    SortOrder.entries.forEachIndexed { index, sortOrder ->
                        val selected = state.preferences.sortOrder == sortOrder
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { viewModel.setSortOrder(sortOrder) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { viewModel.setSortOrder(sortOrder) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = BrioColors.AccentTeal,
                                    unselectedColor = BrioColors.TextSecondary
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = sortOrder.label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = BrioColors.TextPrimary
                            )
                        }
                        if (index < SortOrder.entries.lastIndex) {
                            HorizontalDivider(
                                color = BrioColors.HairlineBorder,
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Clear All Trash
        item {
            SettingsCard(title = "Storage") {
                val hasTrashed = state.trashedCount > 0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = hasTrashed) { showClearTrashDialog = true }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = null,
                            tint = if (hasTrashed) BrioColors.DangerRed else BrioColors.TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Clear All Trash",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (hasTrashed) BrioColors.DangerRed else BrioColors.TextSecondary
                            )
                            Text(
                                text = if (hasTrashed) {
                                    "${state.trashedCount} item${if (state.trashedCount == 1) "" else "s"} in Trash"
                                } else {
                                    "Trash is currently empty"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrioColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // About BrioJot
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = BrioColors.Surface,
                border = BorderStroke(1.dp, BrioColors.HairlineBorder)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = BrioColors.AccentTeal
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                contentDescription = "BrioJot icon",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "About BrioJot",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrioColors.TextPrimary
                            )
                            Text(
                                text = "Version 1.0.0",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrioColors.AccentTeal
                            )
                        }
                    }

                    HorizontalDivider(color = BrioColors.HairlineBorder, thickness = 1.dp)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = BrioColors.AccentTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "100% Offline & Private — all data stays strictly on your device.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BrioColors.TextSecondary
                        )
                    }
                }
            }
        }
    }

    if (showClearTrashDialog) {
        ConfirmDialog(
            title = "Clear all Trash?",
            message = "All ${state.trashedCount} trashed items will be permanently removed from your device.",
            confirmLabel = "Clear Trash",
            onConfirm = {
                viewModel.clearAllTrash()
                showClearTrashDialog = false
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = "Trash cleared",
                        duration = SnackbarDuration.Short
                    )
                }
            },
            onDismiss = { showClearTrashDialog = false }
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = BrioColors.Surface,
        border = BorderStroke(1.dp, BrioColors.HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = BrioColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ViewModeOption(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) BrioColors.AccentTealSubtle else BrioColors.Background,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) BrioColors.AccentTeal else BrioColors.HairlineBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) BrioColors.AccentTeal else BrioColors.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) BrioColors.AccentTeal else BrioColors.TextPrimary
            )
        }
    }
}
