package com.zhangke.fread.activitypub.app.internal.screen.push

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhangke.framework.composable.SingleSelectButtonGroup
import com.zhangke.framework.composable.Toolbar
import com.zhangke.framework.composable.currentOrThrow
import com.zhangke.framework.nav.LocalNavBackStack
import com.zhangke.fread.common.push.PushChannelType
import com.zhangke.fread.commonbiz.Res
import com.zhangke.fread.commonbiz.fcm_logo
import com.zhangke.fread.commonbiz.unified_push_logo
import com.zhangke.fread.localization.LocalizedString
import com.zhangke.fread.status.account.LoggedAccount
import com.zhangke.fread.status.ui.BlogAuthorAvatar
import com.zhangke.fread.status.ui.richtext.FreadRichText
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PushSettingScreen() {
    val viewModel: PushSettingViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val backStack = LocalNavBackStack.currentOrThrow
    Scaffold(
        topBar = {
            Toolbar(
                title = stringResource(LocalizedString.setting_group_push),
                onBackClick = { backStack.removeLastOrNull() },
            )
        },
    ) { innerPaddings ->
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
                    account = account,
                )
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
    Column(
        modifier = modifier.padding(start = 16.dp, end = 16.dp),
    ) {
        Text(
            modifier = Modifier,
            fontSize = 12.sp,
            text = "Select Push Channel",
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                label = { option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val icon = getChannelIcon(options.toType(option))
                        Image(
                            modifier = Modifier.size(18.dp),
                            painter = icon,
                            contentDescription = null,
                        )
                        Text(
                            text = option,
                        )
                    }
                },
                onOptionSelected = {
                    onPushChannelSelect(options.toType(it))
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
    account: LoggedAccount,
) {
    Card(
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BlogAuthorAvatar(
                modifier = Modifier.size(36.dp),
                imageUrl = account.avatar,
            )
            Column(
                modifier = Modifier
                    .weight(1F)
                    .padding(start = 8.dp),
            ) {
                FreadRichText(
                    modifier = Modifier,
                    maxLines = 1,
                    lineHeight = 16.sp,
                    fontSize = 14.sp,
                    overflow = TextOverflow.Ellipsis,
                    richText = account.humanizedName,
                )
                Text(
                    modifier = Modifier.padding(top = 2.dp),
                    text = account.prettyHandle,
                    fontSize = 12.sp,
                    lineHeight = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
