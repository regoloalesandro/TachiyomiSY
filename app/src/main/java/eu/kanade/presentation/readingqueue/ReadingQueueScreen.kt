package eu.kanade.presentation.readingqueue

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.tachiyomi.ui.readingqueue.ReadingQueueItem
import kotlinx.collections.immutable.persistentListOf
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.DeleteSweep
import mihon.icons.materialsymbols.rounded.DragHandle
import mihon.icons.materialsymbols.roundedfilled.PlayArrow
import sh.calvin.reorderable.ReorderableCollectionItemScope
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import tachiyomi.i18n.MR
import tachiyomi.i18n.sy.SYMR
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.components.material.topSmallPaddingValues
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.util.plus
import tachiyomi.presentation.core.util.shouldExpandFAB

/**
 * SY-specific file
 */
@Composable
fun ReadingQueueScreen(
    items: List<ReadingQueueItem>,
    onClickItem: (ReadingQueueItem) -> Unit,
    onClickRemove: (ReadingQueueItem) -> Unit,
    onChangeOrder: (ReadingQueueItem, Int) -> Unit,
    onClickClear: () -> Unit,
    navigateUp: () -> Unit,
) {
    val lazyListState = rememberLazyListState()
    var showClearDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(SYMR.strings.reading_queue),
                navigateUp = navigateUp,
                actions = {
                    if (items.isNotEmpty()) {
                        AppBarActions(
                            persistentListOf(
                                AppBar.Action(
                                    title = stringResource(SYMR.strings.reading_queue_clear),
                                    icon = MaterialSymbols.Rounded.DeleteSweep,
                                    onClick = { showClearDialog = true },
                                ),
                            ),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            val first = items.firstOrNull()
            if (first != null) {
                SmallExtendedFloatingActionButton(
                    text = { Text(text = stringResource(MR.strings.action_start)) },
                    icon = { Icon(imageVector = MaterialSymbols.RoundedFilled.PlayArrow, contentDescription = null) },
                    onClick = { onClickItem(first) },
                    expanded = lazyListState.shouldExpandFAB(),
                )
            }
        },
    ) { paddingValues ->
        if (items.isEmpty()) {
            EmptyScreen(
                stringRes = SYMR.strings.reading_queue_empty,
                modifier = Modifier.padding(paddingValues),
            )
            return@Scaffold
        }

        ReadingQueueContent(
            items = items,
            lazyListState = lazyListState,
            paddingValues = paddingValues,
            onClickItem = onClickItem,
            onClickRemove = onClickRemove,
            onChangeOrder = onChangeOrder,
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(text = stringResource(SYMR.strings.reading_queue_clear)) },
            text = { Text(text = stringResource(SYMR.strings.reading_queue_clear_confirmation)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClickClear()
                    },
                ) {
                    Text(text = stringResource(MR.strings.action_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(text = stringResource(MR.strings.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun ReadingQueueContent(
    items: List<ReadingQueueItem>,
    lazyListState: LazyListState,
    paddingValues: PaddingValues,
    onClickItem: (ReadingQueueItem) -> Unit,
    onClickRemove: (ReadingQueueItem) -> Unit,
    onChangeOrder: (ReadingQueueItem, Int) -> Unit,
) {
    val itemsState = remember { items.toMutableStateList() }
    val reorderableState = rememberReorderableLazyListState(lazyListState, paddingValues) { from, to ->
        val item = itemsState.removeAt(from.index)
        itemsState.add(to.index, item)
        onChangeOrder(item, to.index)
    }

    LaunchedEffect(items) {
        if (!reorderableState.isAnyItemDragging) {
            itemsState.clear()
            itemsState.addAll(items)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = lazyListState,
        contentPadding = paddingValues +
            topSmallPaddingValues +
            PaddingValues(horizontal = MaterialTheme.padding.medium),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.padding.small),
    ) {
        items(
            items = itemsState,
            key = { item -> "queued-${item.chapter.id}" },
        ) { item ->
            ReorderableItem(reorderableState, "queued-${item.chapter.id}") {
                ReadingQueueListItem(
                    item = item,
                    onClick = { onClickItem(item) },
                    onRemove = { onClickRemove(item) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

@Composable
private fun ReorderableCollectionItemScope.ReadingQueueListItem(
    item: ReadingQueueItem,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = MaterialTheme.padding.small)
                .padding(start = MaterialTheme.padding.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = MaterialSymbols.Rounded.DragHandle,
                contentDescription = null,
                modifier = Modifier
                    .padding(MaterialTheme.padding.medium)
                    .draggableHandle(),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.manga.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.chapter.name,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = MaterialSymbols.Rounded.Close,
                    contentDescription = stringResource(SYMR.strings.reading_queue_remove),
                )
            }
        }
    }
}
