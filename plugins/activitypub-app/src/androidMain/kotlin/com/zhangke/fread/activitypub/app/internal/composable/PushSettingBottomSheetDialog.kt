package com.zhangke.fread.activitypub.app.internal.composable

import androidx.compose.material3.BottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.zhangke.fread.activitypub.app.internal.screen.push.PushAccountSettingUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PushSettingBottomSheetDialog(
    modifier: Modifier,
    state: SheetState,
    pushAccountSettingUiState: PushAccountSettingUiState,
    onSaveClick: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    BottomSheet(
        state = state,
        dragHandle = {

        },
    ) {

    }
}
