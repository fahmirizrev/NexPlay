package com.nexplay.app.ui.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.nexplay.app.data.media.MediaLibraryRepository
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.ui.components.NexPlayEmptyState
import com.nexplay.app.ui.components.NexPlayHeaderActionButton
import com.nexplay.app.ui.components.NexPlayScrollbar
import com.nexplay.app.ui.components.NexPlaySpacing

@Composable
internal fun SearchScreen(
    repository: MediaLibraryRepository,
    onBack: () -> Unit,
    onPlayResult: (MediaItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by repository.state.collectAsState()
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val listState =
        rememberLazyListState()

    var query by rememberSaveable {
        mutableStateOf("")
    }

    val results =
        filterSearchResults(
            items = state.items,
            query = query,
        )

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = modifier.fillMaxSize(),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        start = NexPlaySpacing.screenPaddingX,
                        top = NexPlaySpacing.headerPaddingTop,
                        end = NexPlaySpacing.screenPaddingX,
                        bottom = NexPlaySpacing.headerPaddingBottom,
                    ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NexPlayHeaderActionButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                onClick = onBack,
            )

            Spacer(
                modifier = Modifier.width(12.dp),
            )

            TextField(
                value = query,
                onValueChange = { nextQuery ->
                    query = nextQuery
                },
                modifier =
                    Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                placeholder = {
                    Text("Search local media")
                },
                trailingIcon =
                    if (query.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = {
                                    query = ""
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search",
                                )
                            }
                        }
                    } else {
                        null
                    },
                singleLine = true,
                keyboardOptions =
                    KeyboardOptions(
                        imeAction = ImeAction.Search,
                    ),
                colors =
                    TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                    ),
            )
        }

        if (query.trim().isEmpty()) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            horizontal =
                                NexPlaySpacing.screenPaddingX,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                NexPlayEmptyState(
                    icon = Icons.Outlined.PermMedia,
                    title = "Search your local media",
                    subtitle =
                        "Type a title, filename, artist, album, or folder name.",
                )
            }
            return@Column
        }

        if (results.isEmpty()) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            horizontal =
                                NexPlaySpacing.screenPaddingX,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                NexPlayEmptyState(
                    icon = Icons.Outlined.PermMedia,
                    title = "No media found",
                    subtitle =
                        "Try another title, filename, artist, or album.",
                )
            }
            return@Column
        }

        Box(
            modifier =
                Modifier.fillMaxSize(),
        ) {
            LazyColumn(
                state = listState,
                modifier =
                    Modifier.fillMaxSize(),
                contentPadding =
                    PaddingValues(
                        top = 4.dp,
                        bottom =
                            NexPlaySpacing.contentPaddingBottom,
                    ),
            ) {
                items(
                    items = results,
                    key = MediaItem::uri,
                ) { item ->
                    SearchResultRow(
                        item = item,
                        onClick = {
                            focusManager.clearFocus()
                            onPlayResult(item)
                        },
                    )
                }
            }

            NexPlayScrollbar(
                listState = listState,
                modifier =
                    Modifier.align(
                        Alignment.CenterEnd,
                    ),
            )
        }
    }
}
