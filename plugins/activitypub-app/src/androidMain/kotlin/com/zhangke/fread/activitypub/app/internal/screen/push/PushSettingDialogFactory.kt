package com.zhangke.fread.activitypub.app.internal.screen.push

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.zhangke.framework.composable.FreadDialog
import com.zhangke.framework.utils.appContext
import com.zhangke.framework.utils.extractActivity
import com.zhangke.fread.common.push.unified.UnifiedPushUtils
import com.zhangke.fread.localization.LocalizedString
import org.jetbrains.compose.resources.stringResource
import org.unifiedpush.android.connector.UnifiedPush

enum class PushSettingDialogType {
    Close,
    SwitchToFcm,
    SwitchToUnifiedPush,
    FcmNotAvailable,
    UnifiedPushNotAvailable,
    NoAccountSupportsUnifiedPush,
}

@Composable
fun PushSettingChannelDialog(
    onCloseRequest: () -> Unit,
    onUnifiedPushUnavailable: () -> Unit,
    type: PushSettingDialogType,
    onConfirmClick: () -> Unit,
) {
    val title = when (type) {
        PushSettingDialogType.Close -> stringResource(LocalizedString.setting_push_disable_confirm)
        PushSettingDialogType.SwitchToFcm -> null
        PushSettingDialogType.SwitchToUnifiedPush -> null
        PushSettingDialogType.FcmNotAvailable -> stringResource(LocalizedString.setting_push_fcm_unavailable_title)
        PushSettingDialogType.UnifiedPushNotAvailable -> stringResource(LocalizedString.setting_push_unified_push_unavailable_title)
        PushSettingDialogType.NoAccountSupportsUnifiedPush -> stringResource(LocalizedString.setting_push_unified_push_unsupported_title)
    }
    val message = when (type) {
        PushSettingDialogType.Close -> stringResource(LocalizedString.setting_push_disable_confirm_message)
        PushSettingDialogType.SwitchToFcm -> stringResource(LocalizedString.setting_push_switch_to_fcm_confirm)
        PushSettingDialogType.SwitchToUnifiedPush -> stringResource(LocalizedString.setting_push_switch_to_unified_push_confirm)
        PushSettingDialogType.FcmNotAvailable -> stringResource(LocalizedString.setting_push_fcm_unavailable_message)
        PushSettingDialogType.UnifiedPushNotAvailable -> stringResource(LocalizedString.setting_push_unified_push_unavailable_message)
        PushSettingDialogType.NoAccountSupportsUnifiedPush -> stringResource(LocalizedString.setting_push_unified_push_unsupported_message)
    }
    val context = LocalContext.current
    val showNegativeButton =
        type != PushSettingDialogType.FcmNotAvailable && type != PushSettingDialogType.UnifiedPushNotAvailable &&
                type != PushSettingDialogType.NoAccountSupportsUnifiedPush
    FreadDialog(
        onDismissRequest = onCloseRequest,
        title = title,
        contentText = message,
        positiveButtonText = when (type) {
            PushSettingDialogType.Close -> stringResource(LocalizedString.setting_push_disable_button)
            PushSettingDialogType.SwitchToFcm,
            PushSettingDialogType.SwitchToUnifiedPush -> stringResource(LocalizedString.setting_push_switch_button)

            PushSettingDialogType.FcmNotAvailable,
            PushSettingDialogType.UnifiedPushNotAvailable,
            PushSettingDialogType.NoAccountSupportsUnifiedPush -> stringResource(LocalizedString.gotIt)
        },
        onNegativeClick = if (showNegativeButton) {
            { onCloseRequest() }
        } else {
            null
        },
        onPositiveClick = {
            if (type == PushSettingDialogType.NoAccountSupportsUnifiedPush) {
                onCloseRequest()
            } else if (type == PushSettingDialogType.SwitchToUnifiedPush) {
                UnifiedPush.tryUseCurrentOrDefaultDistributor(context.extractActivity()!!) { success ->
                    when {
                        success -> onConfirmClick()
                        !UnifiedPushUtils.isAvailable(appContext) -> onUnifiedPushUnavailable()
                        else -> onCloseRequest()
                    }
                }
            } else {
                onConfirmClick()
            }
        },
    )
}

@Composable
fun PushSettingRetentionDialog(
    onCloseRequest: () -> Unit,
    onDiscardClick: () -> Unit,
) {
    FreadDialog(
        onDismissRequest = onCloseRequest,
        title = stringResource(LocalizedString.setting_push_discard_title),
        contentText = stringResource(LocalizedString.setting_push_discard_message),
        negativeButtonText = stringResource(LocalizedString.setting_push_keep_editing_button),
        positiveButtonText = stringResource(LocalizedString.setting_push_discard_button),
        onNegativeClick = onCloseRequest,
        onPositiveClick = {
            onCloseRequest()
            onDiscardClick()
        },
    )
}
