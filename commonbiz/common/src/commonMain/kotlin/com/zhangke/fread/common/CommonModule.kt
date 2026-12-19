package com.zhangke.fread.common

import com.zhangke.framework.architect.coroutines.ApplicationScope
import com.zhangke.framework.module.ModuleStartup
import com.zhangke.framework.nav.NavEntryProvider
import com.zhangke.fread.common.account.ActiveAccountsSynchronizer
import com.zhangke.fread.common.adapter.StatusUiStateAdapter
import com.zhangke.fread.common.ai.LLMClient
import com.zhangke.fread.common.ai.LLMModelConfigsRepo
import com.zhangke.fread.common.alttext.AltTextGenerator
import com.zhangke.fread.common.browser.BrowserLauncher
import com.zhangke.fread.common.browser.UrlRedirectViewModel
import com.zhangke.fread.common.bubble.BubbleManager
import com.zhangke.fread.common.config.FreadConfigManager
import com.zhangke.fread.common.config.LocalConfigManager
import com.zhangke.fread.common.content.FreadContentDbMigrateManager
import com.zhangke.fread.common.content.FreadContentRepo
import com.zhangke.fread.common.daynight.DayNightHelper
import com.zhangke.fread.common.deeplink.SelectAccountForPublishViewModel
import com.zhangke.fread.common.deeplink.SelectedContentSwitcher
import com.zhangke.fread.common.di.ApplicationCoroutineScope
import com.zhangke.fread.common.language.DetectPostLanguageUseCase
import com.zhangke.fread.common.language.LanguageDetector
import com.zhangke.fread.common.mixed.MixedStatusRepo
import com.zhangke.fread.common.notification.NotificationUnreadCounter
import com.zhangke.fread.common.onboarding.OnboardingComponent
import com.zhangke.fread.common.publish.PublishPostManager
import com.zhangke.fread.common.repo.FreadPushRepo
import com.zhangke.fread.common.repo.LinkPreviewCardRepo
import com.zhangke.fread.common.review.FreadReviewManager
import com.zhangke.fread.common.startup.FeedsRepoModuleStartup
import com.zhangke.fread.common.startup.FreadConfigModuleStartup
import com.zhangke.fread.common.startup.StartupManager
import com.zhangke.fread.common.status.StatusIdGenerator
import com.zhangke.fread.common.status.StatusUpdater
import com.zhangke.fread.common.status.adapter.ContentConfigAdapter
import com.zhangke.fread.common.status.usecase.FormatStatusDisplayTimeUseCase
import com.zhangke.fread.common.translate.PostTranslator
import com.zhangke.fread.common.update.AppUpdateManager
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.dsl.onClose

val commonModule = module {
    createPlatformModule()
    factoryOf(::CommonNavEntryProvider) bind NavEntryProvider::class
    factory<ApplicationCoroutineScope> { ApplicationScope }
    singleOf(::ActiveAccountsSynchronizer)
    singleOf(::BubbleManager)
    singleOf(::DayNightHelper)
    singleOf(::FreadConfigManager)
    singleOf(::FreadReviewManager)
    singleOf(::NotificationUnreadCounter)
    singleOf(::LocalConfigManager)
    singleOf(::OnboardingComponent)
    singleOf(::PublishPostManager)
    singleOf(::SelectedContentSwitcher)
    singleOf(::StartupManager)
    singleOf(::StatusUpdater)
    singleOf(::LanguageDetector).onClose { it?.close() }
    singleOf(::PostTranslator)

    factoryOf(::FreadPushRepo)
    factoryOf(::LinkPreviewCardRepo)
    singleOf(::LLMClient)
    factoryOf(::LLMModelConfigsRepo)
    singleOf(::AltTextGenerator)
    factoryOf(::AppUpdateManager)
    factoryOf(::BrowserLauncher)
    factoryOf(::ContentConfigAdapter)
    factoryOf(::DetectPostLanguageUseCase)
    factoryOf(::FreadContentDbMigrateManager)
    factoryOf(::FreadContentRepo)
    factoryOf(::FormatStatusDisplayTimeUseCase)
    factoryOf(::MixedStatusRepo)
    factoryOf(::StatusIdGenerator)
    factoryOf(::StatusUiStateAdapter)

    factoryOf(::CommonStartup) bind ModuleStartup::class
    factoryOf(::FreadConfigModuleStartup) bind ModuleStartup::class
    factoryOf(::FeedsRepoModuleStartup) bind ModuleStartup::class

    viewModelOf(::SelectAccountForPublishViewModel)
    viewModel { params ->
        UrlRedirectViewModel(
            browserInterceptorSet = getAll(),
            browserLauncher = get(),
            statusProvider = get(),
            selectedContentSwitcher = get(),
            uri = params.get(),
            locator = params.getOrNull(),
            isFromExternal = params.get(),
        )
    }
}

expect fun Module.createPlatformModule()
