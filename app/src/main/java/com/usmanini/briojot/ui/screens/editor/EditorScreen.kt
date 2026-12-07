package com.usmanini.briojot.ui.screens.editor

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.usmanini.briojot.domain.model.ChecklistItem
import com.usmanini.briojot.domain.model.NoteCategory
import com.usmanini.briojot.domain.model.NoteColor
import com.usmanini.briojot.ui.components.DateTimeFormatters
import com.usmanini.briojot.ui.theme.BrioColors
import com.usmanini.briojot.ui.theme.toComposeColor

@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showColorPicker by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }

    val animatedBg by animateColorAsState(
        targetValue = state.color.toComposeColor(),
        animationSpec = tween(durationMillis = 250),
        label = "editor_bg"
    )

    BackHandler(enabled = !state.isExiting) {
        viewModel.saveAndExit(onNavigateBack)
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(animatedBg),
        containerColor = animatedBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { viewModel.saveAndExit(onNavigateBack) }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Save and go back",
                        tint = BrioColors.TextPrimary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = viewModel::toggleChecklistMode
                    ) {
                        Icon(
                            imageVector = if (state.isChecklist) {
                                Icons.Outlined.Description
                            } else {
                                Icons.Outlined.CheckBox
                            },
                            contentDescription = null,
                            tint = BrioColors.AccentTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.isChecklist) "Text Note" else "Checklist",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrioColors.AccentTeal
                        )
                    }

                    IconButton(onClick = viewModel::togglePinned) {
                        Icon(
                            imageVector = if (state.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (state.isPinned) "Unpin" else "Pin",
                            tint = if (state.isPinned) BrioColors.AccentTeal else BrioColors.TextSecondary
                        )
                    }
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrioColors.Surface)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                AnimatedVisibility(
                    visible = showColorPicker,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column {
                        HorizontalDivider(color = BrioColors.HairlineBorder, thickness = 1.dp)
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(NoteColor.entries, key = { it.name }) { noteColor ->
                                val selected = state.color == noteColor
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(noteColor.toComposeColor())
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) BrioColors.AccentTeal else BrioColors.HairlineBorder,
                                            shape = CircleShape
                                        )
                                        .clickable { viewModel.setColor(noteColor) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = noteColor.label,
                                            tint = BrioColors.AccentTeal,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = BrioColors.HairlineBorder, thickness = 1.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showColorPicker = !showColorPicker }) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = "Pick note color",
                                tint = if (showColorPicker) BrioColors.AccentTeal else BrioColors.TextSecondary
                            )
                        }

                        Box {
                            Surface(
                                onClick = { showCategoryMenu = true },
                                shape = RoundedCornerShape(10.dp),
                                color = BrioColors.Background,
                                border = BorderStroke(1.dp, BrioColors.HairlineBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Label,
                                        contentDescription = "Select category",
                                        tint = BrioColors.AccentTeal,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = state.category.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BrioColors.TextPrimary
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showCategoryMenu,
                                onDismissRequest = { showCategoryMenu = false },
                                containerColor = BrioColors.Surface
                            ) {
                                NoteCategory.entries.forEach { category ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = category.label,
                                                color = if (state.category == category) {
                                                    BrioColors.AccentTeal
                                                } else {
                                                    BrioColors.TextPrimary
                                                },
                                                fontWeight = if (state.category == category) {
                                                    FontWeight.SemiBold
                                                } else {
                                                    FontWeight.Normal
                                                }
                                            )
                                        },
                                        onClick = {
                                            viewModel.setCategory(category)
                                            showCategoryMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.archiveAndExit(onNavigateBack) }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Archive,
                                contentDescription = "Archive note",
                                tint = BrioColors.TextSecondary
                            )
                        }
                        IconButton(
                            onClick = { viewModel.moveToTrashAndExit(onNavigateBack) }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Move to trash",
                                tint = BrioColors.DangerRed
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Title field
            item(key = "editor_title") {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (state.title.isEmpty()) {
                        Text(
                            text = "Title",
                            style = MaterialTheme.typography.headlineMedium,
                            color = BrioColors.TextSecondary.copy(alpha = 0.6f)
                        )
                    }
                    BasicTextField(
                        value = state.title,
                        onValueChange = viewModel::onTitleChange,
                        textStyle = MaterialTheme.typography.headlineMedium.copy(
                            color = BrioColors.TextPrimary
                        ),
                        cursorBrush = SolidColor(BrioColors.AccentTeal),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Live metadata bar: Last edited + word/character count
                val countLabel = if (state.isChecklist) {
                    val done = state.checklistItems.count { it.isChecked && it.text.isNotBlank() }
                    val total = state.checklistItems.count { it.text.isNotBlank() }
                    "$done/$total done · ${state.wordCount} words · ${state.charCount} chars"
                } else {
                    "${state.wordCount} words · ${state.charCount} chars"
                }
                Text(
                    text = "Edited ${DateTimeFormatters.formatEditedTimestamp(state.updatedAt)} · $countLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrioColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            if (state.isChecklist) {
                itemsIndexed(
                    items = state.checklistItems,
                    key = { _, item -> item.id }
                ) { index, item ->
                    ChecklistItemRow(
                        item = item,
                        canMoveUp = index > 0,
                        canMoveDown = index < state.checklistItems.lastIndex,
                        onCheckedChange = { checked ->
                            viewModel.onChecklistItemCheckedChange(item.id, checked)
                        },
                        onTextChange = { text ->
                            viewModel.onChecklistItemTextChange(item.id, text)
                        },
                        onMoveUp = { viewModel.moveChecklistItem(index, -1) },
                        onMoveDown = { viewModel.moveChecklistItem(index, 1) },
                        onDelete = { viewModel.deleteChecklistItem(item.id) },
                        onNextItem = { viewModel.appendEmptyChecklistItem() }
                    )
                }

                item(key = "add_checklist_item_row") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BrioColors.Surface.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, BrioColors.HairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                tint = BrioColors.AccentTeal,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (state.newItemText.isEmpty()) {
                                    Text(
                                        text = "Add checklist item...",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = BrioColors.TextSecondary
                                    )
                                }
                                BasicTextField(
                                    value = state.newItemText,
                                    onValueChange = viewModel::onNewItemTextChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                                        color = BrioColors.TextPrimary
                                    ),
                                    cursorBrush = SolidColor(BrioColors.AccentTeal),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Sentences,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = { viewModel.addChecklistItem() }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (state.newItemText.isNotBlank()) {
                                TextButton(onClick = viewModel::addChecklistItem) {
                                    Text("Add", color = BrioColors.AccentTeal)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            } else {
                item(key = "editor_body") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp)
                    ) {
                        if (state.content.isEmpty()) {
                            Text(
                                text = "Start writing your note...",
                                style = MaterialTheme.typography.bodyLarge,
                                color = BrioColors.TextSecondary.copy(alpha = 0.6f)
                            )
                        }
                        BasicTextField(
                            value = state.content,
                            onValueChange = viewModel::onContentChange,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = BrioColors.TextPrimary
                            ),
                            cursorBrush = SolidColor(BrioColors.AccentTeal),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences
                            ),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistItemRow(
    item: ChecklistItem,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onTextChange: (String) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    onNextItem: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.isChecked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = BrioColors.AccentTeal,
                uncheckedColor = BrioColors.TextSecondary,
                checkmarkColor = Color.White
            )
        )

        Box(modifier = Modifier.weight(1f)) {
            if (item.text.isEmpty()) {
                Text(
                    text = "List item",
                    style = MaterialTheme.typography.bodyLarge,
                    color = BrioColors.TextSecondary.copy(alpha = 0.5f)
                )
            }
            BasicTextField(
                value = item.text,
                onValueChange = onTextChange,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = if (item.isChecked) BrioColors.TextSecondary else BrioColors.TextPrimary,
                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                ),
                cursorBrush = SolidColor(BrioColors.AccentTeal),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { onNextItem() }
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (canMoveUp) {
            IconButton(
                onClick = onMoveUp,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowUp,
                    contentDescription = "Move item up",
                    tint = BrioColors.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        if (canMoveDown) {
            IconButton(
                onClick = onMoveDown,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = "Move item down",
                    tint = BrioColors.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(30.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Remove item",
                tint = BrioColors.TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
