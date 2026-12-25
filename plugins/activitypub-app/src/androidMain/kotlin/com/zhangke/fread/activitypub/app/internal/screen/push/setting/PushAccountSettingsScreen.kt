package com.zhangke.fread.activitypub.app.internal.screen.push.setting

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.zhangke.framework.composable.ConsumeFlow
import com.zhangke.framework.composable.ConsumeSnackbarFlow
import com.zhangke.framework.composable.LoadingDialog
import com.zhangke.framework.composable.PopupMenu
import com.zhangke.framework.composable.Toolbar
import com.zhangke.framework.composable.rememberSnackbarHostState
import com.zhangke.framework.composable.textString
import com.zhangke.framework.nav.LocalNavBackStack
import com.zhangke.framework.utils.LoadState
import com.zhangke.fread.activitypub.app.internal.composable.SimpleAccountInfoBar
import com.zhangke.fread.activitypub.app.internal.model.PushSettings
import com.zhangke.fread.activitypub.app.internal.screen.push.PushAccountSettingState
import com.zhangke.fread.activitypub.app.internal.screen.push.PushSettingRetentionDialog
import com.zhangke.fread.localization.LocalizedString
import com.zhangke.fread.status.uri.FormalUri
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
data class PushAccountSettingsScreenKey(
    val accountUri: FormalUri,
    val pushSettingsState: PushAccountSettingState,
) : NavKey

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PushAccountSettingsScreen(navKey: PushAccountSettingsScreenKey) {
    val viewModel: PushAccountSettingsViewModel = koinViewModel {
        parametersOf(navKey.accountUri, navKey.pushSettingsState)
    }
    val backStack = LocalNavBackStack.current!!
    val uiState by viewModel.uiState.collectAsState()

    val snackbarHostState = rememberSnackbarHostState()
    ConsumeSnackbarFlow(snackbarHostState, viewModel.snackbarMessageFlow)

    ConsumeFlow(viewModel.finishPageFlow) { backStack.removeLastOrNull() }
    var showRetentionDialog by remember { mutableStateOf(false) }
    fun onBack() {
        if (viewModel.shouldShowRetentionDialog()) {
            showRetentionDialog = true
        } else {
            backStack.removeLastOrNull()
        }
    }
    BackHandler {
        onBack()
    }
    if (showRetentionDialog) {
        PushSettingRetentionDialog(
            onCloseRequest = { showRetentionDialog = false },
            onDiscardClick = { backStack.removeLastOrNull() },
        )
    }
    Scaffold(
        topBar = {
            Toolbar(
                title = stringResource(LocalizedString.setting_push_account_title),
                onBackClick = { onBack() },
                actions = {
                    TextButton(onClick = viewModel::onSaveClick) {
                        Text(
                            text = stringResource(LocalizedString.save),
                        )
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPaddings ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPaddings),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                val account = uiState.account ?: return@Column
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SimpleAccountInfoBar(
                            modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp),
                            account = account,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, top = 16.dp, end = 8.dp, bottom = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1F)
                                    .padding(end = 8.dp),
                            ) {
                                Text(
                                    text = stringResource(LocalizedString.setting_push_account_enable),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    modifier = Modifier.padding(top = 2.dp),
                                    text = stringResource(LocalizedString.setting_push_account_enable_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = uiState.pushSettingsState is PushAccountSettingState.TurnOn,
                                onCheckedChange = { isChecked ->
                                    viewModel.onPushToggle(isChecked)
                                },
                            )
                        }
                    }
                }
                when (uiState.pushSettingLoadState) {
                    is LoadState.Loading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                        ) {
                            LoadingIndicator(modifier = Modifier.align(Alignment.Center))
                        }
                    }

                    is LoadState.Failed -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                modifier = Modifier,
                                text = (uiState.pushSettingLoadState as LoadState.Failed).message
                                    ?.let { textString(it) }
                                    ?: stringResource(LocalizedString.unknownError),
                            )
                            Button(
                                modifier = Modifier.padding(top = 16.dp),
                                onClick = viewModel::onPushSettingsRetryClick,
                            ) {
                                Text(
                                    text = stringResource(LocalizedString.retry),
                                )
                            }
                        }
                    }

                    is LoadState.Idle -> {
                        when (val pushSettingsState = uiState.pushSettingsState) {
                            is PushAccountSettingState.TurnOff -> {}

                            is PushAccountSettingState.TurnOn -> {
                                PushSettingsTurnOnContent(
                                    modifier = Modifier.fillMaxWidth(),
                                    pushSettings = pushSettingsState.pushSettings,
                                    onCheckedChange = viewModel::onPushSettingsChange,
                                )
                            }
                        }
                    }
                }
            }
            LoadingDialog(
                loading = uiState.pageLoadingDialogVisible,
                onDismissRequest = {},
            )
        }
    }
}

@Composable
private fun PushSettingsTurnOnContent(
    modifier: Modifier = Modifier,
    pushSettings: PushSettings,
    onCheckedChange: ((PushSettings) -> PushSettings) -> Unit,
) {
    Column(modifier = modifier) {
        if (pushSettings.policyAvailable) {
            PushPolicySelector(
                modifier = Modifier.fillMaxWidth(),
                pushSettings = pushSettings,
                onCheckedChange = onCheckedChange,
            )
        }
        SwitchableRow(pushSettings.mentionLabelName, pushSettings.mention) { checked ->
            onCheckedChange { it.copy(mention = checked) }
        }
        SwitchableRow(pushSettings.favouriteLabelName, pushSettings.favourite) { checked ->
            onCheckedChange { it.copy(favourite = checked) }
        }
        SwitchableRow(pushSettings.reblogLabelName, pushSettings.reblog) { checked ->
            onCheckedChange { it.copy(reblog = checked) }
        }
        SwitchableRow(pushSettings.followLabelName, pushSettings.follow) { checked ->
            onCheckedChange { it.copy(follow = checked) }
        }
        SwitchableRow(pushSettings.followRequestLabelName, pushSettings.followRequest) { checked ->
            onCheckedChange { it.copy(followRequest = checked) }
        }
        SwitchableRow(pushSettings.pollLabelName, pushSettings.poll) { checked ->
            onCheckedChange { it.copy(poll = checked) }
        }
        SwitchableRow(pushSettings.statusLabelName, pushSettings.status) { checked ->
            onCheckedChange { it.copy(status = checked) }
        }
        if (pushSettings.updateAvailable) {
            SwitchableRow(pushSettings.updateLabelName, pushSettings.update) { checked ->
                onCheckedChange { it.copy(update = checked) }
            }
        }
        if (pushSettings.quoteAvailable) {
            SwitchableRow(pushSettings.quoteLabelName, pushSettings.quote) { checked ->
                onCheckedChange { it.copy(quote = checked) }
            }
        }
        if (pushSettings.quotedUpdateAvailable) {
            SwitchableRow(
                pushSettings.quotedUpdateLabelName,
                pushSettings.quotedUpdate
            ) { checked ->
                onCheckedChange { it.copy(quotedUpdate = checked) }
            }
        }
        if (pushSettings.adminAvailable) {
            SwitchableRow(pushSettings.adminSignUpLabelName, pushSettings.adminSignUp) { checked ->
                onCheckedChange { it.copy(adminSignUp = checked) }
            }
            SwitchableRow(pushSettings.adminReportLabelName, pushSettings.adminReport) { checked ->
                onCheckedChange { it.copy(adminReport = checked) }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun PushPolicySelector(
    modifier: Modifier = Modifier,
    pushSettings: PushSettings,
    onCheckedChange: ((PushSettings) -> PushSettings) -> Unit,
) {
    var policySelectorVisible by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .clickable { policySelectorVisible = true }
            .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier,
            text = stringResource(LocalizedString.setting_push_policy_title),
        )
        Spacer(modifier = Modifier.weight(1F))
        Text(
            modifier = Modifier,
            text = pushSettings.policy.displayName(),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Icon(
                modifier = Modifier.size(16.dp),
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
            )
            PopupMenu(
                expanded = policySelectorVisible,
                onDismissRequest = { policySelectorVisible = false },
            ) {
                PushSettings.Policy.entries.forEach { policy ->
                    DropdownMenuItem(
                        text = {
                            Text(text = policy.displayName())
                        },
                        onClick = {
                            onCheckedChange { it.copy(policy = policy) }
                            policySelectorVisible = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SwitchableRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 8.dp, end = 24.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier
                .weight(1F)
                .padding(end = 8.dp),
            text = title,
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
