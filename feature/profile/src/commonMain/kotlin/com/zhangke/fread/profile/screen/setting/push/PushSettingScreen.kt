package com.zhangke.fread.profile.screen.setting.push

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import com.zhangke.framework.composable.Toolbar
import com.zhangke.framework.composable.currentOrThrow
import com.zhangke.framework.nav.LocalNavBackStack
import com.zhangke.fread.localization.LocalizedString
import com.zhangke.fread.status.account.LoggedAccount
import com.zhangke.fread.status.ui.BlogAuthorAvatar
import com.zhangke.fread.status.ui.richtext.FreadRichText
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Serializable
object PushSettingNavKey : NavKey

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
            modifier = Modifier.padding(innerPaddings),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            for (account in uiState.accountList) {
                PushSettingAccount(
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    account = account,
                )
            }
        }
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
            modifier = Modifier.fillMaxWidth()
                .padding(start = 8.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BlogAuthorAvatar(
                modifier = Modifier.size(36.dp),
                imageUrl = account.avatar,
            )
            Column(
                modifier = Modifier.weight(1F)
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
