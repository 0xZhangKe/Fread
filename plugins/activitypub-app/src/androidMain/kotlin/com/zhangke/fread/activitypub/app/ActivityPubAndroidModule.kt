package com.zhangke.fread.activitypub.app

import androidx.room.Room
import com.zhangke.fread.activitypub.app.internal.db.ActivityPubDatabases
import com.zhangke.fread.activitypub.app.internal.db.ActivityPubLoggedAccountDatabase
import com.zhangke.fread.activitypub.app.internal.db.push.PushSettingDatabases
import com.zhangke.fread.activitypub.app.internal.db.status.ActivityPubStatusDatabases
import com.zhangke.fread.activitypub.app.internal.db.status.ActivityPubStatusReadStateDatabases
import com.zhangke.fread.activitypub.app.internal.push.ActivityPubPushEventReceiver
import com.zhangke.fread.activitypub.app.internal.push.ActivityPubPushManager
import com.zhangke.fread.activitypub.app.internal.push.AndroidActivityPubPushManager
import com.zhangke.fread.activitypub.app.internal.push.AndroidPushManager
import com.zhangke.fread.activitypub.app.internal.push.OldVersionActivityPubPushManager
import com.zhangke.fread.activitypub.app.internal.push.PushChannelManager
import com.zhangke.fread.activitypub.app.internal.push.PushInfoDatabase
import com.zhangke.fread.activitypub.app.internal.push.PushInfoRepo
import com.zhangke.fread.activitypub.app.internal.push.PushSettingRepo
import com.zhangke.fread.activitypub.app.internal.push.notification.PushNotificationManager
import com.zhangke.fread.activitypub.app.internal.screen.push.PushSettingViewModel
import com.zhangke.fread.activitypub.app.internal.screen.push.setting.PushAccountSettingsViewModel
import com.zhangke.fread.activitypub.app.internal.usecase.BuildAccountPushSettingsUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.CleanLegacyPushRelayUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.GetAccountPushSettingsUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.GetOrSelectDefaultChannelUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.HandleEndpointInvalidatedUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.HandleNewEndpointUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.RemoveSubscriptionUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.RestorePushSubscriptionUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.SyncPushSubscriptionUseCase
import com.zhangke.fread.activitypub.app.internal.usecase.UpdatePushChannelUseCase
import com.zhangke.fread.common.push.PushEventReceiver
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind

actual fun Module.createPlatformModule() {

    viewModelOf(::PushSettingViewModel)
    viewModel { parameters ->
        PushAccountSettingsViewModel(
            accountManager = get(),
            pushManager = get(),
            accountUri = parameters[0],
            pushSettingsState = parameters[1],
        )
    }

    single<ActivityPubDatabases> {
        Room.databaseBuilder(
            androidContext(),
            ActivityPubDatabases::class.java,
            ActivityPubDatabases.DB_NAME,
        ).build()
    }
    single<ActivityPubLoggedAccountDatabase> {
        Room.databaseBuilder(
            androidContext(),
            ActivityPubLoggedAccountDatabase::class.java,
            ActivityPubLoggedAccountDatabase.DB_NAME,
        ).build()
    }
    single<ActivityPubStatusDatabases> {
        Room.databaseBuilder(
            androidContext(),
            ActivityPubStatusDatabases::class.java,
            ActivityPubStatusDatabases.DB_NAME,
        ).addMigrations(ActivityPubStatusDatabases.MIGRATION_1_2)
            .build()
    }
    single<ActivityPubStatusReadStateDatabases> {
        Room.databaseBuilder(
            androidContext(),
            ActivityPubStatusReadStateDatabases::class.java,
            ActivityPubStatusReadStateDatabases.DB_NAME,
        ).build()
    }
    single<PushInfoDatabase> {
        Room.databaseBuilder(
            androidContext(),
            PushInfoDatabase::class.java,
            PushInfoDatabase.DB_NAME,
        ).build()
    }
    single<PushSettingDatabases> {
        Room.databaseBuilder(
            androidContext(),
            PushSettingDatabases::class.java,
            PushSettingDatabases.DB_NAME,
        ).build()
    }
    singleOf(::AndroidPushManager)
    singleOf(::PushSettingRepo)
    singleOf(::PushInfoRepo)

    singleOf(::AndroidActivityPubPushManager) bind ActivityPubPushManager::class

    factoryOf(::PushNotificationManager)
    factoryOf(::OldVersionActivityPubPushManager)

    factoryOf(::GetAccountPushSettingsUseCase)
    factoryOf(::BuildAccountPushSettingsUseCase)
    factoryOf(::SyncPushSubscriptionUseCase)
    factoryOf(::GetOrSelectDefaultChannelUseCase)
    factoryOf(::UpdatePushChannelUseCase)
    factoryOf(::RemoveSubscriptionUseCase)
    factoryOf(::HandleNewEndpointUseCase)
    factoryOf(::HandleEndpointInvalidatedUseCase)
    factoryOf(::RestorePushSubscriptionUseCase)
    factoryOf(::CleanLegacyPushRelayUseCase)
    factoryOf(::PushChannelManager)

    factoryOf(::ActivityPubPushEventReceiver) bind PushEventReceiver::class
}
