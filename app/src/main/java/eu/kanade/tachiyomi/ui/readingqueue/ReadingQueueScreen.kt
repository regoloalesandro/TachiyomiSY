package eu.kanade.tachiyomi.ui.readingqueue

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.readingqueue.ReadingQueueScreen
import eu.kanade.tachiyomi.ui.reader.ReaderActivity
import mihon.core.navigation.LocalNavigator
import tachiyomi.presentation.core.screens.LoadingScreen

/**
 * SY-specific file
 */
@Composable
fun ReadingQueueScreen() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val viewModel = metroViewModel<ReadingQueueViewModel>()

    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose {}
    }

    val state by viewModel.state.collectAsStateWithLifecycle()
    val successState = state as? ReadingQueueScreenState.Success
    if (successState == null) {
        LoadingScreen()
        return
    }

    ReadingQueueScreen(
        items = successState.items,
        onClickItem = { item ->
            context.startActivity(ReaderActivity.newIntent(context, item.manga.id, item.chapter.id))
        },
        onClickRemove = viewModel::remove,
        onChangeOrder = viewModel::move,
        onClickClear = viewModel::clear,
        navigateUp = navigator::pop,
    )
}
