package com.zhangke.fread.bluesky

import com.zhangke.framework.nav.NavEntryProvider
import com.zhangke.framework.network.FormalBaseUrl
import com.zhangke.fread.bluesky.internal.account.BlueskyLoggedAccountManager
import com.zhangke.fread.bluesky.internal.adapter.BlueskyAccountAdapter
import com.zhangke.fread.bluesky.internal.adapter.BlueskyFeedsAdapter
import com.zhangke.fread.bluesky.internal.adapter.BlueskyNotificationAdapter
import com.zhangke.fread.bluesky.internal.adapter.BlueskyProfileAdapter
import com.zhangke.fread.bluesky.internal.adapter.BlueskyStatusAdapter
import com.zhangke.fread.bluesky.internal.client.BlueskyClientManager
import com.zhangke.fread.bluesky.internal.client.BlueskyLabelersCache
import com.zhangke.fread.bluesky.internal.content.BlueskyContentManager
import com.zhangke.fread.bluesky.internal.db.BlueskyLoggedAccountDatabase
import com.zhangke.fread.bluesky.internal.migrate.BlueskyContentMigrator
import com.zhangke.fread.bluesky.internal.repo.BlueskyLoggedAccountRepo
import com.zhangke.fread.bluesky.internal.repo.BlueskyPlatformRepo
import com.zhangke.fread.bluesky.internal.screen.add.AddBlueskyContentViewModel
import com.zhangke.fread.bluesky.internal.screen.content.BlueskyContentContainerViewModel
import com.zhangke.fread.bluesky.internal.screen.feeds.detail.FeedsDetailViewModel
import com.zhangke.fread.bluesky.internal.screen.feeds.explorer.ExplorerFeedsViewModel
import com.zhangke.fread.bluesky.internal.screen.feeds.following.BskyFollowingFeedsViewModel
import com.zhangke.fread.bluesky.internal.screen.feeds.home.HomeFeedsContainerViewModel
import com.zhangke.fread.bluesky.internal.screen.publish.PublishPostViewModel
import com.zhangke.fread.bluesky.internal.screen.search.SearchStatusViewModel
import com.zhangke.fread.bluesky.internal.screen.threaded.BlueskyThreadedViewViewModel
import com.zhangke.fread.bluesky.internal.screen.user.detail.BskyUserDetailViewModel
import com.zhangke.fread.bluesky.internal.screen.user.edit.EditProfileViewModel
import com.zhangke.fread.bluesky.internal.screen.user.list.UserListViewModel
import com.zhangke.fread.bluesky.internal.uri.platform.PlatformUriTransformer
import com.zhangke.fread.bluesky.internal.uri.user.UserUriTransformer
import com.zhangke.fread.bluesky.internal.usecase.BskyStatusInteractiveUseCase
import com.zhangke.fread.bluesky.internal.usecase.CreateRecordUseCase
import com.zhangke.fread.bluesky.internal.usecase.DeleteRecordUseCase
import com.zhangke.fread.bluesky.internal.usecase.GetAllListsUseCase
import com.zhangke.fread.bluesky.internal.usecase.GetAtIdentifierUseCase
import com.zhangke.fread.bluesky.internal.usecase.GetCompletedNotificationUseCase
import com.zhangke.fread.bluesky.internal.usecase.GetFeedsStatusUseCase
import com.zhangke.fread.bluesky.internal.usecase.GetFollowingFeedsUseCase
import com.zhangke.fread.bluesky.internal.usecase.GetStatusContextUseCase
import com.zhangke.fread.bluesky.internal.usecase.LoginToBskyUseCase
import com.zhangke.fread.bluesky.internal.usecase.PinFeedsUseCase
import com.zhangke.fread.bluesky.internal.usecase.PublishingPostUseCase
import com.zhangke.fread.bluesky.internal.usecase.RefreshLabelersSubscriptionUseCase
import com.zhangke.fread.bluesky.internal.usecase.RefreshSessionUseCase
import com.zhangke.fread.bluesky.internal.usecase.UnblockUserWithoutUriUseCase
import com.zhangke.fread.bluesky.internal.usecase.UnpinFeedsUseCase
import com.zhangke.fread.bluesky.internal.usecase.UpdateBlockUseCase
import com.zhangke.fread.bluesky.internal.usecase.UpdateHomeTabUseCase
import com.zhangke.fread.bluesky.internal.usecase.UpdatePinnedFeedsOrderUseCase
import com.zhangke.fread.bluesky.internal.usecase.UpdatePreferencesUseCase
import com.zhangke.fread.bluesky.internal.usecase.UpdateProfileRecordUseCase
import com.zhangke.fread.bluesky.internal.usecase.UpdateRelationshipUseCase
import com.zhangke.fread.bluesky.internal.usecase.UploadBlobUseCase
import com.zhangke.fread.bluesky.internal.usecase.UploadImageByImageUrlUseCase
import com.zhangke.framework.module.ModuleStartup
import com.zhangke.fread.bluesky.internal.push.BskyPushManager
import com.zhangke.fread.common.browser.BrowserInterceptor
import com.zhangke.fread.status.IStatusProvider
import com.zhangke.fread.status.model.PlatformLocator
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val blueskyModule = module {

    createPlatformModule()

    factoryOf(::BlueskyNavEntryProvider) bind NavEntryProvider::class

    singleOf(::BlueskyContentManager)
    singleOf(::BlueskyScreenProvider)
    single { get<BlueskyLoggedAccountDatabase>().getDao() }
    singleOf(::BlueskyLoggedAccountRepo)
    singleOf(::BlueskyClientManager)
    singleOf(::BlueskyLabelersCache)
    singleOf(::BlueskyPlatformRepo)

    factoryOf(::BlueskyAccountManager)
    factoryOf(::BlueskyPublishManager)
    singleOf(::BlueskySearchEngine)
    factoryOf(::BlueskyNotificationResolver)
    factoryOf(::BlueskyStatusResolver)
    factoryOf(::BlueskyStatusSourceResolver)
    factoryOf(::BskyStartup) bind ModuleStartup::class
    factoryOf(::BlueskyContentMigrator)
    factoryOf(::BlueskyLoggedAccountManager)
    factoryOf(::BskyPushManager)

    factoryOf(::BlueskyStatusAdapter)
    factoryOf(::BlueskyAccountAdapter)
    factoryOf(::BlueskyNotificationAdapter)
    factoryOf(::BlueskyFeedsAdapter)
    factoryOf(::BlueskyProfileAdapter)
    factoryOf(::UserUriTransformer)
    factoryOf(::PlatformUriTransformer)
    factoryOf(::LoginToBskyUseCase)
    factoryOf(::UpdateBlockUseCase)
    factoryOf(::UpdateHomeTabUseCase)
    factoryOf(::UpdatePinnedFeedsOrderUseCase)
    factoryOf(::UnpinFeedsUseCase)
    factoryOf(::UpdateRelationshipUseCase)
    factoryOf(::UpdatePreferencesUseCase)
    factoryOf(::GetAllListsUseCase)
    factoryOf(::GetFollowingFeedsUseCase)
    factoryOf(::GetFeedsStatusUseCase)
    factoryOf(::GetCompletedNotificationUseCase)
    factoryOf(::GetStatusContextUseCase)
    factoryOf(::GetAtIdentifierUseCase)
    factoryOf(::CreateRecordUseCase)
    factoryOf(::DeleteRecordUseCase)
    factoryOf(::PublishingPostUseCase)
    factoryOf(::UploadBlobUseCase)
    factoryOf(::UnblockUserWithoutUriUseCase)
    factoryOf(::BskyStatusInteractiveUseCase)
    factoryOf(::UpdateProfileRecordUseCase)
    factoryOf(::PinFeedsUseCase)
    factoryOf(::RefreshSessionUseCase)
    factoryOf(::RefreshLabelersSubscriptionUseCase)
    factoryOf(::UploadImageByImageUrlUseCase)

    viewModel { params ->
        AddBlueskyContentViewModel(
            loginToBluesky = get(),
            contentRepo = get(),
            platformRepo = get(),
            onboardingComponent = get(),
            baseUrl = params.values.getOrNull(0) as FormalBaseUrl?,
            loginMode = params.values[1] as Boolean,
            avatar = params.values.getOrNull(2) as String?,
            displayName = params.values.getOrNull(3) as String?,
            handle = params.values.getOrNull(4) as String?,
        )
    }
    viewModelOf(::BlueskyContentContainerViewModel)
    viewModelOf(::HomeFeedsContainerViewModel)
    viewModel { params ->
        BskyFollowingFeedsViewModel(
            getFollowingFeeds = get(),
            contentRepo = get(),
            updatePinnedFeedsOrder = get(),
            accountManager = get(),
            contentId = params.getOrNull<String>(),
            locator = params.getOrNull<PlatformLocator>(),
        )
    }
    viewModelOf(::ExplorerFeedsViewModel)
    viewModelOf(::FeedsDetailViewModel)
    viewModelOf(::SearchStatusViewModel)
    viewModelOf(::BskyUserDetailViewModel)
    viewModelOf(::EditProfileViewModel)
    viewModel { params ->
        BlueskyThreadedViewViewModel(
            clientManager = get(),
            locator = params[0],
            postUri = params[1],
            opDid = params[2],
        )
    }
    viewModel { params ->
        UserListViewModel(
            clientManager = get(),
            accountAdapter = get(),
            updateRelationship = get(),
            updateBlock = get(),
            statusAdapter = get(),
            platformRepo = get(),
            locator = params[0],
            type = params[1],
            postUri = params.values.getOrNull(2) as? String?,
            userDid = params.values.getOrNull(3) as? String?,
        )
    }
    viewModel { params ->
        PublishPostViewModel(
            clientManager = get(),
            getAllLists = get(),
            platformUriHelper = get(),
            configManager = get(),
            publishingPost = get(),
            linkPreviewCardRepo = get(),
            detectPostLanguage = get(),
            locator = params[0],
            defaultText = params.values.getOrNull(1) as String?,
            replyBlogJsonString = params.values.getOrNull(2) as String?,
            quoteBlogJsonString = params.values.getOrNull(3) as String?,
        )
    }

    factoryOf(::BlueskyProvider) bind IStatusProvider::class
    factoryOf(::BskyUrlInterceptor) bind BrowserInterceptor::class

}

expect fun Module.createPlatformModule()
