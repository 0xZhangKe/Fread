package com.zhangke.fread.bluesky.internal.screen.feeds.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zhangke.framework.composable.ConsumeFlow
import com.zhangke.framework.composable.ConsumeSnackbarFlow
import com.zhangke.framework.composable.currentOrThrow
import com.zhangke.framework.composable.noRippleClick
import com.zhangke.framework.composable.rememberSnackbarHostState
import com.zhangke.framework.nav.LocalNavBackStack
import com.zhangke.framework.utils.formatToHumanReadable
import com.zhangke.fread.bluesky.internal.composable.FeedsAvatar
import com.zhangke.fread.bluesky.internal.model.BlueskyFeeds
import com.zhangke.fread.bluesky.internal.model.BlueskyProfile
import com.zhangke.fread.bluesky.internal.screen.user.detail.BskyUserDetailScreenNavKey
import com.zhangke.fread.common.handler.LocalTextHandler
import com.zhangke.fread.localization.LocalizedString
import com.zhangke.fread.status.model.PlatformLocator
import com.zhangke.fread.status.ui.action.likeAlt
import com.zhangke.fread.status.ui.action.likeIcon
import com.zhangke.fread.status.ui.action.pinAlt
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun rememberFeedsDetailBottomSheetState(): FeedsDetailBottomSheetState {
    return remember { FeedsDetailBottomSheetState() }
}

class FeedsDetailBottomSheetState {

    internal var feeds: BlueskyFeeds? = null

    internal var locator: PlatformLocator? = null

    internal var visible by mutableStateOf(false)

    fun show(locator: PlatformLocator, feeds: BlueskyFeeds) {
        this.locator = locator
        this.feeds = feeds
        visible = true
    }

    fun hide() {
        locator = null
        feeds = null
        visible = false
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedsDetailBottomSheet(
    state: FeedsDetailBottomSheetState,
    sheetState: SheetState,
    onFeedsUpdate: (BlueskyFeeds.Feeds) -> Unit,
) {
    val viewModel = koinViewModel<FeedsDetailViewModel>()
    if (!state.visible) {
        viewModel.clearState()
        return
    }
    val feeds = state.feeds ?: run {
        viewModel.clearState()
        return
    }
    val locator = state.locator ?: run {
        viewModel.clearState()
        return
    }
    DisposableEffect(feeds, locator) {
        viewModel.initialize(locator, feeds)
        onDispose {
            viewModel.clearState()
        }
    }
    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = {
            state.hide()
            viewModel.clearState()
        },
    ) {
        FeedsDetailContentHost(
            viewModel = viewModel,
            locator = locator,
            onFeedsUpdate = onFeedsUpdate,
        )
    }
}

@Composable
private fun FeedsDetailContentHost(
    viewModel: FeedsDetailViewModel,
    locator: PlatformLocator,
    onFeedsUpdate: (BlueskyFeeds.Feeds) -> Unit,
) {
    val backStack = LocalNavBackStack.currentOrThrow
    val uiState by viewModel.uiState.collectAsState()
    val textHandler = LocalTextHandler.current
    val snackbarHostState = rememberSnackbarHostState()
    val currentState = uiState ?: return
    FeedsDetailContent(
        uiState = currentState,
        snackbarHostState = snackbarHostState,
        onCreatorClick = {
            backStack.add(BskyUserDetailScreenNavKey(locator = locator, did = it.did))
        },
        onShareFeedsClick = { textHandler.shareUrl(url = it.uri, text = it.displayName) },
        onShareListClick = { textHandler.shareUrl(url = it.uri, text = it.name) },
        onLikeClick = viewModel::onLikeClick,
        onPinClick = viewModel::onPinClick,
    )
    ConsumeSnackbarFlow(snackbarHostState, viewModel.snackBarMessageFlow)
    ConsumeFlow(viewModel.feedsUpdateFlow) { onFeedsUpdate(it) }
}

@Composable
private fun FeedsDetailContent(
    uiState: FeedsDetailUiState,
    snackbarHostState: SnackbarHostState,
    onCreatorClick: (BlueskyProfile) -> Unit,
    onShareFeedsClick: (BlueskyFeeds.Feeds) -> Unit,
    onShareListClick: (BlueskyFeeds.List) -> Unit,
    onLikeClick: () -> Unit,
    onPinClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp)) {
        val feeds = uiState.feeds
        if (feeds is BlueskyFeeds.Feeds) {
            FeedsDetail(
                feeds = feeds,
                onCreatorClick = onCreatorClick,
                onShareClick = onShareFeedsClick,
                onLikeClick = onLikeClick,
                onPinClick = onPinClick,
            )
        } else if (feeds is BlueskyFeeds.List) {
            ListDetail(
                feeds = feeds,
                onShareClick = onShareListClick,
            )
        }
    }
    SnackbarHost(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        hostState = snackbarHostState,
    )
}

@Composable
private fun FeedsDetail(
    feeds: BlueskyFeeds.Feeds,
    onCreatorClick: (BlueskyProfile) -> Unit,
    onShareClick: (BlueskyFeeds.Feeds) -> Unit,
    onLikeClick: () -> Unit,
    onPinClick: () -> Unit,
) {
    FeedsBasicInfo(
        name = feeds.displayName(),
        authorHandle = feeds.creator.prettyHandle,
        avatar = feeds.avatar,
        description = feeds.description,
        onShareClick = { onShareClick(feeds) },
        onCreatorClick = { onCreatorClick(feeds.creator) },
    )
    Text(
        modifier = Modifier.fillMaxWidth()
            .padding(top = 8.dp, start = 16.dp, end = 16.dp),
        text = stringResource(
            LocalizedString.bsky_feeds_explorer_liked_by,
            (feeds.likeCount ?: 0L).formatToHumanReadable(),
        ),
        style = MaterialTheme.typography.labelMedium,
        maxLines = 1,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Start,
        overflow = TextOverflow.Ellipsis,
    )
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(start = 16.dp, top = 8.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onLikeClick,
        ) {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = likeIcon(liked = feeds.liked),
                contentDescription = likeAlt(),
                tint = if (feeds.liked) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        val pinBtnColors = if (feeds.pinned) {
            ButtonDefaults.textButtonColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        } else {
            ButtonDefaults.textButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        TextButton(
            modifier = Modifier.weight(1F),
            onClick = onPinClick,
            colors = pinBtnColors,
        ) {
            Text(pinAlt(feeds.pinned))
        }
    }
}


@Composable
private fun ListDetail(
    feeds: BlueskyFeeds.List,
    onShareClick: (BlueskyFeeds.List) -> Unit,
) {
    FeedsBasicInfo(
        name = feeds.name,
        avatar = feeds.avatar,
        authorHandle = null,
        description = feeds.description,
        onShareClick = { onShareClick(feeds) },
        onCreatorClick = {},
    )
}

@Composable
private fun FeedsBasicInfo(
    avatar: String?,
    name: String,
    authorHandle: String?,
    description: String?,
    onShareClick: () -> Unit,
    onCreatorClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FeedsAvatar(
            url = avatar,
            modifier = Modifier,
        )
        Column(
            modifier = Modifier.weight(1F).padding(start = 16.dp),
        ) {
            Text(
                text = name,
                maxLines = 1,
                style = MaterialTheme.typography.titleMedium
                    .copy(fontWeight = FontWeight.SemiBold),
            )
            if (!authorHandle.isNullOrEmpty()) {
                val authorPrefix =
                    stringResource(LocalizedString.bsky_feeds_detail_creator_prefix)
                val creator = remember(authorHandle) {
                    buildAnnotatedString {
                        append(authorPrefix)
                        append(" ")
                        append(authorHandle)
                        addStyle(
                            style = SpanStyle(textDecoration = TextDecoration.Underline),
                            start = authorPrefix.length,
                            end = length,
                        )
                    }
                }
                Text(
                    modifier = Modifier.noRippleClick { onCreatorClick() }
                        .padding(top = 1.dp),
                    text = creator,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
        IconButton(
            onClick = { onShareClick() },
        ) {
            Icon(
                imageVector = Icons.Default.Share,
                contentDescription = "Share",
            )
        }
    }
    if (!description.isNullOrEmpty()) {
        Text(
            modifier = Modifier.padding(top = 8.dp, start = 16.dp, end = 16.dp),
            text = description,
            textAlign = TextAlign.Start,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
