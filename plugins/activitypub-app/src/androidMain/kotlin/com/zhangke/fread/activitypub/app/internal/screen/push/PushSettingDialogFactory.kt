package com.zhangke.fread.activitypub.app.internal.screen.push

import androidx.compose.runtime.Composable
import com.zhangke.framework.composable.FreadDialog
import com.zhangke.fread.localization.LocalizedString
import org.jetbrains.compose.resources.stringResource

enum class PushSettingDialogType {
    Close,
    SwitchToFcm,
    SwitchToUnifiedPush,
    FcmNotAvailable,
    UnifiedPushNotAvailable,
}

@Composable
fun PushSettingChannelDialog(
    onCloseRequest: () -> Unit,
    type: PushSettingDialogType,
    onConfirmClick: () -> Unit,
) {
    val title = when (type) {
        PushSettingDialogType.Close -> stringResource(LocalizedString.setting_push_disable_confirm)
        PushSettingDialogType.SwitchToFcm -> null
        PushSettingDialogType.SwitchToUnifiedPush -> null
        PushSettingDialogType.FcmNotAvailable -> stringResource(LocalizedString.setting_push_fcm_unavailable_title)
        PushSettingDialogType.UnifiedPushNotAvailable -> stringResource(LocalizedString.setting_push_unified_push_unavailable_title)
    }
    val message = when (type) {
        PushSettingDialogType.Close -> stringResource(LocalizedString.setting_push_disable_confirm_message)
        PushSettingDialogType.SwitchToFcm -> stringResource(LocalizedString.setting_push_switch_to_fcm_confirm)
        PushSettingDialogType.SwitchToUnifiedPush -> stringResource(LocalizedString.setting_push_switch_to_unified_push_confirm)
        PushSettingDialogType.FcmNotAvailable -> stringResource(LocalizedString.setting_push_fcm_unavailable_message)
        PushSettingDialogType.UnifiedPushNotAvailable -> stringResource(LocalizedString.setting_push_unified_push_unavailable_message)
    }
    val showNegativeButton =
        type != PushSettingDialogType.FcmNotAvailable && type != PushSettingDialogType.UnifiedPushNotAvailable
    FreadDialog(
        onDismissRequest = onCloseRequest,
        title = title,
        contentText = message,
        positiveButtonText = when (type) {
            PushSettingDialogType.Close -> stringResource(LocalizedString.setting_push_disable_button)
            PushSettingDialogType.SwitchToFcm,
            PushSettingDialogType.SwitchToUnifiedPush -> stringResource(LocalizedString.setting_push_switch_button)

            PushSettingDialogType.FcmNotAvailable,
            PushSettingDialogType.UnifiedPushNotAvailable -> stringResource(LocalizedString.gotIt)
        },
        onNegativeClick = if (showNegativeButton) {
            { onCloseRequest() }
        } else {
            null
        },
        onPositiveClick = onConfirmClick,
    )
}
