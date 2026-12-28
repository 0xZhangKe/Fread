package com.zhangke.fread.activitypub.app.internal.screen.push

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhangke.framework.composable.ConsumeSnackbarFlow
import com.zhangke.framework.composable.LoadingDialog
import com.zhangke.framework.composable.SingleSelectButtonGroup
import com.zhangke.framework.composable.Toolbar
import com.zhangke.framework.composable.currentOrThrow
import com.zhangke.framework.composable.rememberSnackbarHostState
import com.zhangke.framework.composable.textString
import com.zhangke.framework.nav.LocalNavBackStack
import com.zhangke.framework.utils.LoadState
import com.zhangke.fread.activitypub.app.internal.composable.SimpleAccountInfoBar
import com.zhangke.fread.activitypub.app.internal.model.PushSettings
import com.zhangke.fread.activitypub.app.internal.screen.push.setting.PushAccountSettingsScreenKey
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.common.push.unified.UnifiedPushUtils
import com.zhangke.fread.commonbiz.Res
import com.zhangke.fread.commonbiz.fcm_logo
import com.zhangke.fread.commonbiz.unified_push_logo
import com.zhangke.fread.localization.LocalizedString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PushSettingScreen() {
    val viewModel: PushSettingViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val backStack = LocalNavBackStack.currentOrThrow
    val snackbarHost = rememberSnackbarHostState()
    ConsumeSnackbarFlow(
        hostState = snackbarHost,
        messageTextFlow = viewModel.snackbarMessage,
    )
    LoadingDialog(
        loading = uiState.pageLoadingDialogVisible,
        onDismissRequest = {},
    )
    LaunchedEffect(Unit) {
        viewModel.onRefresh(false)
    }
    Scaffold(
        topBar = {
            Toolbar(
                title = stringResource(LocalizedString.setting_group_push),
                onBackClick = { backStack.removeLastOrNull() },
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHost)
        },
    ) { innerPaddings ->
        val refreshState = rememberPullToRefreshState()
        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPaddings),
            isRefreshing = uiState.showRefreshIndicator,
            state = refreshState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = refreshState,
                    modifier = Modifier.align(Alignment.TopCenter),
                    isRefreshing = uiState.showRefreshIndicator,
                )
            },
            onRefresh = { viewModel.onRefresh(true) },
        ) {
            if (uiState.accountList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPaddings)
                ) {
                    when (uiState.pageLoadingState) {
                        is LoadState.Loading -> {
                            LoadingIndicator(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(106.dp)
                            )
                        }

                        is LoadState.Failed -> {
                            val errorMessage =
                                (uiState.pageLoadingState as LoadState.Failed).message
                                    ?.let { textString(it) }
                                    ?: stringResource(LocalizedString.unknownError)
                            Text(
                                modifier = Modifier.align(Alignment.Center),
                                text = errorMessage,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        is LoadState.Idle -> {
                            Text(
                                modifier = Modifier.align(Alignment.Center),
                                text = stringResource(LocalizedString.noAvailableAccountLoggedIn),
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    PushChannelSelector(
                        modifier = Modifier.fillMaxWidth(),
                        uiState = uiState,
                        onPushChannelSelect = viewModel::onPushChannelSelect,
                    )
                    for (account in uiState.accountList) {
                        PushSettingAccount(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            accountSettings = account,
                            channelType = uiState.selectChannelType,
                            onAccountSettingsClick = {
                                backStack.add(
                                    PushAccountSettingsScreenKey(
                                        accountUri = it.account.uri,
                                        pushSettingsState = it.pushSettingsState,
                                    )
                                )
                            },
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun PushChannelSelector(
    modifier: Modifier,
    uiState: PushSettingUiState,
    onPushChannelSelect: (PushChannelType?) -> Unit,
) {
    val context = LocalContext.current
    var showingDialogType: PushSettingDialogType? by remember { mutableStateOf(null) }
    if (showingDialogType != null) {
        PushSettingChannelDialog(
            onCloseRequest = { showingDialogType = null },
            type = showingDialogType!!,
            onUnifiedPushUnavailable = {
                showingDialogType = PushSettingDialogType.UnifiedPushNotAvailable
            },
            onConfirmClick = {
                when (showingDialogType) {
                    PushSettingDialogType.Close -> onPushChannelSelect(null)
                    PushSettingDialogType.SwitchToFcm -> onPushChannelSelect(PushChannelType.FCM)
                    PushSettingDialogType.SwitchToUnifiedPush -> onPushChannelSelect(PushChannelType.UNIFIED)
                    else -> {}
                }
                showingDialogType = null
            },
        )
    }
    Column(
        modifier = modifier.padding(start = 16.dp, end = 16.dp),
    ) {
        Text(
            modifier = Modifier,
            fontSize = 14.sp,
            text = stringResource(LocalizedString.setting_item_push_channel_title),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val offText = stringResource(LocalizedString.off)
            val options = remember {
                listOf(offText, "FCM", "UnifiedPush")
            }
            val selectedOption = when (uiState.selectChannelType) {
                null -> options[0]
                PushChannelType.FCM -> options[1]
                PushChannelType.UNIFIED -> options[2]
            }
            SingleSelectButtonGroup(
                modifier = Modifier,
                options = options,
                selectedOption = selectedOption,
                showCheckmark = false,
                selectedItemWeight = 1.2F,
                label = { option ->
                    val selected = option == selectedOption
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        if (selected) {
                            Icon(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .size(14.dp),
                                painter = getChannelIcon(options.toType(option)),
                                contentDescription = null,
                            )
                        }
                        Text(
                            modifier = Modifier,
                            text = option,
                            fontSize = 12.sp,
                        )
                    }
                },
                onOptionSelected = {
                    val type = options.toType(it)
                    when (type) {
                        null -> showingDialogType = PushSettingDialogType.Close
                        PushChannelType.FCM -> {
                            showingDialogType = if (uiState.fcmAvailable) {
                                PushSettingDialogType.SwitchToFcm
                            } else {
                                PushSettingDialogType.FcmNotAvailable
                            }
                        }

                        PushChannelType.UNIFIED -> {
                            showingDialogType = when {
                                uiState.accountList.none { it.isSupportUnifiedPushChannel } ->
                                    PushSettingDialogType.NoAccountSupportsUnifiedPush

                                !UnifiedPushUtils.isAvailable(context) ->
                                    PushSettingDialogType.UnifiedPushNotAvailable

                                else -> PushSettingDialogType.SwitchToUnifiedPush
                            }
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun getChannelIcon(type: PushChannelType?): Painter {
    return when (type) {
        null -> rememberVectorPainter(Icons.Outlined.NotificationsOff)
        PushChannelType.FCM -> painterResource(Res.drawable.fcm_logo)
        PushChannelType.UNIFIED -> painterResource(Res.drawable.unified_push_logo)
    }
}

private fun List<String>.toType(option: String): PushChannelType? {
    val index = this.indexOf(option)
    return when (index) {
        0 -> null
        1 -> PushChannelType.FCM
        2 -> PushChannelType.UNIFIED
        else -> null
    }
}

@Composable
private fun PushSettingAccount(
    modifier: Modifier,
    channelType: PushChannelType?,
    accountSettings: PushAccountSettingUiState,
    onAccountSettingsClick: (PushAccountSettingUiState) -> Unit,
) {
    Card(
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            PushSettingAccountHeader(
                modifier = Modifier.fillMaxWidth(),
                accountSettings = accountSettings,
                channelType = channelType,
                onAccountSettingsClick = onAccountSettingsClick,
            )
            when (val settingsState = accountSettings.pushSettingsState) {
                is PushAccountSettingState.TurnOff -> {
                    TurnOffSettingContent(modifier = Modifier.fillMaxWidth())
                }

                is PushAccountSettingState.TurnOn -> {
                    TurnOnSettingContent(
                        modifier = Modifier.fillMaxWidth(),
                        channelType = channelType,
                        isSupportUnifiedPush = accountSettings.isSupportUnifiedPushChannel,
                        settings = settingsState.pushSettings,
                    )
                }
            }
        }
    }
}

@Composable
private fun PushSettingAccountHeader(
    modifier: Modifier,
    channelType: PushChannelType?,
    accountSettings: PushAccountSettingUiState,
    onAccountSettingsClick: (PushAccountSettingUiState) -> Unit,
) {
    SimpleAccountInfoBar(
        modifier = modifier.padding(start = 16.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
        account = accountSettings.account,
        action = {
            if (channelType != null) {
                IconButton(
                    modifier = Modifier,
                    onClick = { onAccountSettingsClick(accountSettings) },
                ) {
                    Icon(
                        modifier = Modifier.size(18.dp),
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(LocalizedString.settings),
                    )
                }
            }
        },
    )
}

@Composable
private fun TurnOffSettingContent(modifier: Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                modifier = Modifier.size(16.dp),
                imageVector = Icons.Outlined.NotificationsOff,
                contentDescription = null,
            )
            Text(
                modifier = Modifier.padding(start = 4.dp),
                text = stringResource(LocalizedString.setting_push_account_disabled_title),
            )
        }
        Text(
            modifier = Modifier.padding(top = 8.dp),
            text = stringResource(LocalizedString.setting_push_account_disabled_message),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun TurnOnSettingContent(
    modifier: Modifier,
    channelType: PushChannelType?,
    isSupportUnifiedPush: Boolean,
    settings: PushSettings,
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
    ) {
        if (channelType == PushChannelType.UNIFIED && !isSupportUnifiedPush) {
            Text(
                modifier = Modifier.padding(bottom = 8.dp),
                text = stringResource(LocalizedString.setting_push_unified_push_account_unsupported),
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
            )
        }
        if (settings.policyAvailable) {
            PushSettingsSection(
                title = stringResource(LocalizedString.setting_push_policy_title),
                items = listOf(
                    settings.policy.displayName()
                ),
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        PushSettingsSection(
            title = stringResource(LocalizedString.setting_push_enabled_types),
            items = settings.enabledTypesName(),
        )
        Spacer(modifier = Modifier.height(16.dp))
        PushSettingsSection(
            title = stringResource(LocalizedString.setting_push_ignored_types),
            items = settings.disabledTypesName(),
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun PushSettingsSection(
    title: String,
    items: List<String>,
) {
    Text(
        modifier = Modifier,
        fontSize = 12.sp,
        text = title,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Text(
        modifier = Modifier.padding(top = 4.dp),
        fontSize = 14.sp,
        text = if (items.isEmpty()) {
            stringResource(LocalizedString.none)
        } else {
            items.joinToString(separator = " · ")
        },
    )
}
