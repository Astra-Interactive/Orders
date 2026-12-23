package ru.astrainteractive.astraorders.service.di

import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.service.IntervalService
import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.data.dao.order.di.OrderDataModule
import ru.astrainteractive.astraorders.order.api.di.OrderModule
import ru.astrainteractive.astraorders.order.api.di.OrderPlatformModule
import ru.astrainteractive.astraorders.service.event.OrderCompletionListener
import ru.astrainteractive.astraorders.service.event.OrderEventListener
import ru.astrainteractive.astraorders.service.event.OrderNoticeListener
import ru.astrainteractive.astraorders.service.service.OrderDigestTask
import ru.astrainteractive.astraorders.service.service.OrderExpiryTask
import ru.astrainteractive.astraorders.service.warmup.DisputedOperationWarmUp
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import kotlin.time.Duration.Companion.minutes

class ServiceModule(
    coreModule: CoreModule,
    orderModule: OrderModule,
    dataModule: OrderDataModule,
    platformModule: OrderPlatformModule
) {
    private val disputedOperationWarmUp = DisputedOperationWarmUp(
        disputedOperationRepository = dataModule.disputedOperationRepository,
        clock = coreModule.clock
    )

    private val orderDigestTask = OrderDigestTask(
        itemCatalog = platformModule.itemCatalog,
        serverConsole = platformModule.serverConsole,
        configKrate = coreModule.configKrate
    )

    private val orderNoticeListener = OrderNoticeListener(
        platformServer = coreModule.platformServer,
        itemCatalog = platformModule.itemCatalog,
        notifyCustomerUseCase = orderModule.notifyCustomerUseCase,
        configKrate = coreModule.configKrate,
        translationKrate = coreModule.pluginTranslationKrate
    )

    private val orderCompletionListener = OrderCompletionListener(
        orderDeliveryRepository = dataModule.orderDeliveryRepository,
        serverConsole = platformModule.serverConsole,
        configKrate = coreModule.configKrate
    )

    private val expiryService = IntervalService(
        interval = EXPIRY_INTERVAL,
        scope = coreModule.ioScope,
        logger = JUtiltLogger("AstraOrders-ExpiryService").withoutParentHandlers(),
        task = OrderExpiryTask(
            orderRepository = dataModule.orderRepository,
            closeOrderUseCase = orderModule.closeOrderUseCase,
            refreshServerOrdersUseCase = orderModule.refreshServerOrdersUseCase,
            clock = coreModule.clock
        )
    )

    private val digestService = IntervalService(
        interval = flow { emit(coreModule.configKrate.cachedValue.digest.interval) },
        scope = coreModule.ioScope,
        logger = JUtiltLogger("AstraOrders-DigestService").withoutParentHandlers(),
        task = orderDigestTask
    )

    private val orderEventListener = OrderEventListener(
        orderEventPublisher = orderModule.orderEventPublisher,
        orderNoticeListener = orderNoticeListener,
        orderCompletionListener = orderCompletionListener,
        orderDigestQueue = orderDigestTask,
        ioScope = coreModule.ioScope
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = {
            coreModule.ioScope.launch { disputedOperationWarmUp.warmUp() }
            orderEventListener.onEnable()
            expiryService.onEnable()
            digestService.onEnable()
        },
        onReload = {
            expiryService.onReload()
            digestService.onReload()
        },
        onDisable = {
            digestService.onDisable()
            expiryService.onDisable()
            orderEventListener.onDisable()
        }
    )

    companion object {
        private val EXPIRY_INTERVAL = 1.minutes
    }
}
