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
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhangke.framework.composable.ConsumeSnackbarFlow
import com.zhangke.framework.composable.SingleSelectButtonGroup
import com.zhangke.framework.composable.Toolbar
import com.zhangke.framework.composable.currentOrThrow
import com.zhangke.framework.composable.rememberSnackbarHostState
import com.zhangke.framework.composable.textString
import com.zhangke.framework.nav.LocalNavBackStack
import com.zhangke.framework.utils.LoadState
import com.zhangke.fread.activitypub.app.internal.model.ActivityPubLoggedAccount
import com.zhangke.fread.activitypub.app.internal.model.PushSettings
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.commonbiz.Res
import com.zhangke.fread.commonbiz.fcm_logo
import com.zhangke.fread.commonbiz.unified_push_logo
import com.zhangke.fread.localization.LocalizedString
import com.zhangke.fread.status.ui.BlogAuthorAvatar
import com.zhangke.fread.status.ui.richtext.FreadRichText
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
        PullToRefreshBox(
            isRefreshing = uiState.pageLoadingState is LoadState.Loading,
            onRefresh = viewModel::onRefresh,
        ) {
            if (uiState.accountList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPaddings)
                ) {
                    when (uiState.pageLoadingState) {
                        is LoadState.Loading -> {
                            LoadingIndicator(modifier = Modifier.align(Alignment.Center))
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
                        .verticalScroll(rememberScrollState())
                        .padding(innerPaddings),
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
                        )
                    }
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
    var showingDialogType: PushSettingDialogType? by remember { mutableStateOf(null) }
    if (showingDialogType != null) {
        PushSettingChannelDialog(
            onCloseRequest = { showingDialogType = null },
            type = showingDialogType!!,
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
                                    .size(16.dp),
                                painter = getChannelIcon(options.toType(option)),
                                contentDescription = null,
                            )
                        }
                        Text(
                            modifier = Modifier,
                            text = option,
                            fontSize = 14.sp,
                        )
                    }
                },
                onOptionSelected = {
                    val type = options.toType(it)
                    when (type) {
                        null -> showingDialogType = PushSettingDialogType.Close
                        PushChannelType.FCM -> {
                            if (uiState.fcmAvailable) {
                                showingDialogType = PushSettingDialogType.SwitchToFcm
                            } else {
                                showingDialogType = PushSettingDialogType.FcmNotAvailable
                            }
                        }

                        PushChannelType.UNIFIED -> {
                            if (uiState.unifiedPushAvailable) {
                                showingDialogType = PushSettingDialogType.SwitchToUnifiedPush
                            } else {
                                showingDialogType = PushSettingDialogType.UnifiedPushNotAvailable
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
    accountSettings: PushAccountSettingUiState,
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
            )
            when (val settingsState = accountSettings.pushSettingsState) {
                is PushAccountSettingState.TurnOff -> {
                    TurnOffSettingContent(
                        modifier = Modifier.fillMaxWidth(),
                        accountSettings = accountSettings,
                    )
                }

                is PushAccountSettingState.TurnOn -> {
                    TurnOnSettingContent(
                        modifier = Modifier.fillMaxWidth(),
                        account = accountSettings.account,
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
    accountSettings: PushAccountSettingUiState,
) {
    Row(
        modifier = modifier.padding(start = 16.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BlogAuthorAvatar(
            modifier = Modifier.size(32.dp),
            imageUrl = accountSettings.account.avatar,
        )
        Column(
            modifier = Modifier
                .weight(1F)
                .padding(horizontal = 8.dp),
        ) {
            FreadRichText(
                modifier = Modifier.weight(weight = 1F, fill = false),
                richText = accountSettings.account.humanizedName,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                modifier = Modifier.padding(top = 4.dp),
                text = accountSettings.account.prettyHandle,
                fontSize = 12.sp,
                lineHeight = 12.sp,
            )
        }
        IconButton(
            modifier = Modifier,
            onClick = {

            },
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
        ) {
            Icon(
                modifier = Modifier.size(18.dp),
                imageVector = Icons.Outlined.Settings,
                contentDescription = stringResource(LocalizedString.settings),
            )
        }
    }
}

@Composable
private fun TurnOffSettingContent(
    modifier: Modifier,
    accountSettings: PushAccountSettingUiState,
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.padding(top = 24.dp),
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
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
            text = stringResource(LocalizedString.setting_push_account_disabled_message),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TurnOnSettingContent(
    modifier: Modifier,
    account: ActivityPubLoggedAccount,
    settings: PushSettings,
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
    ) {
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
