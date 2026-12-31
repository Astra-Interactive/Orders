package ru.astrainteractive.astraorders.order.api.di

import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.data.dao.order.di.OrderDataModule
import ru.astrainteractive.astraorders.order.api.api.OrderEventPublisher
import ru.astrainteractive.astraorders.order.api.memory.InMemoryOrderEventPublisher
import ru.astrainteractive.astraorders.order.api.usecase.CloseOrderUseCase
import ru.astrainteractive.astraorders.order.api.usecase.CollectItemsUseCase
import ru.astrainteractive.astraorders.order.api.usecase.DeliverItemsUseCase
import ru.astrainteractive.astraorders.order.api.usecase.DisputeOperationUseCase
import ru.astrainteractive.astraorders.order.api.usecase.ExpireRemovedServerOrdersUseCase
import ru.astrainteractive.astraorders.order.api.usecase.ExpireServerOrderUseCase
import ru.astrainteractive.astraorders.order.api.usecase.FindCustomerUseCase
import ru.astrainteractive.astraorders.order.api.usecase.FinishOperationUseCase
import ru.astrainteractive.astraorders.order.api.usecase.GiveStoredItemsUseCase
import ru.astrainteractive.astraorders.order.api.usecase.NotifyCustomerUseCase
import ru.astrainteractive.astraorders.order.api.usecase.PayDeliveryUseCase
import ru.astrainteractive.astraorders.order.api.usecase.PayPlayerUseCase
import ru.astrainteractive.astraorders.order.api.usecase.PlaceOrderUseCase
import ru.astrainteractive.astraorders.order.api.usecase.RefreshServerOrdersUseCase
import ru.astrainteractive.astraorders.order.api.usecase.RefundOrderUseCase
import ru.astrainteractive.astraorders.order.api.usecase.RenewServerOrderUseCase
import ru.astrainteractive.astraorders.order.api.usecase.ResolveOperationUseCase
import ru.astrainteractive.astraorders.order.api.usecase.RevertOperationUseCase
import ru.astrainteractive.astraorders.order.api.usecase.StartDeliveryUseCase
import ru.astrainteractive.astraorders.order.api.usecase.StartPlacementUseCase
import ru.astrainteractive.astraorders.order.api.usecase.TakeDeliveryItemsUseCase
import ru.astrainteractive.astraorders.order.api.usecase.TakePlacementMoneyUseCase

class OrderModule(
    coreModule: CoreModule,
    dataModule: OrderDataModule,
    platformModule: OrderPlatformModule
) {
    val orderEventPublisher: OrderEventPublisher = InMemoryOrderEventPublisher()

    private val disputeOperationUseCase = DisputeOperationUseCase(
        orderOperationRepository = dataModule.orderOperationRepository
    )

    private val revertOperationUseCase = RevertOperationUseCase(
        orderOperationRepository = dataModule.orderOperationRepository,
        disputeOperationUseCase = disputeOperationUseCase,
        clock = coreModule.clock
    )

    private val finishOperationUseCase = FinishOperationUseCase(
        orderOperationRepository = dataModule.orderOperationRepository,
        disputeOperationUseCase = disputeOperationUseCase,
        orderEventPublisher = orderEventPublisher,
        clock = coreModule.clock
    )

    private val payPlayerUseCase = PayPlayerUseCase(
        playerWallet = platformModule.playerWallet,
        disputeOperationUseCase = disputeOperationUseCase
    )

    private val startPlacementUseCase = StartPlacementUseCase(
        orderOperationRepository = dataModule.orderOperationRepository,
        itemCatalog = platformModule.itemCatalog,
        clock = coreModule.clock,
        configKrate = coreModule.configKrate
    )

    private val takePlacementMoneyUseCase = TakePlacementMoneyUseCase(
        playerWallet = platformModule.playerWallet,
        revertOperationUseCase = revertOperationUseCase,
        disputeOperationUseCase = disputeOperationUseCase
    )

    val placeOrderUseCase = PlaceOrderUseCase(
        startPlacementUseCase = startPlacementUseCase,
        takePlacementMoneyUseCase = takePlacementMoneyUseCase,
        finishOperationUseCase = finishOperationUseCase
    )

    private val startDeliveryUseCase = StartDeliveryUseCase(
        orderRepository = dataModule.orderRepository,
        orderOperationRepository = dataModule.orderOperationRepository,
        playerInventoryBridge = platformModule.playerInventoryBridge,
        clock = coreModule.clock,
        configKrate = coreModule.configKrate
    )

    private val takeDeliveryItemsUseCase = TakeDeliveryItemsUseCase(
        orderOperationRepository = dataModule.orderOperationRepository,
        playerInventoryBridge = platformModule.playerInventoryBridge,
        revertOperationUseCase = revertOperationUseCase,
        disputeOperationUseCase = disputeOperationUseCase
    )

    private val payDeliveryUseCase = PayDeliveryUseCase(
        playerWallet = platformModule.playerWallet,
        revertOperationUseCase = revertOperationUseCase,
        disputeOperationUseCase = disputeOperationUseCase
    )

    val deliverItemsUseCase = DeliverItemsUseCase(
        startDeliveryUseCase = startDeliveryUseCase,
        takeDeliveryItemsUseCase = takeDeliveryItemsUseCase,
        payDeliveryUseCase = payDeliveryUseCase,
        finishOperationUseCase = finishOperationUseCase
    )

    private val refundOrderUseCase = RefundOrderUseCase(
        orderOperationRepository = dataModule.orderOperationRepository,
        payPlayerUseCase = payPlayerUseCase,
        finishOperationUseCase = finishOperationUseCase,
        clock = coreModule.clock
    )

    private val expireServerOrderUseCase = ExpireServerOrderUseCase(
        orderRepository = dataModule.orderRepository,
        orderEventPublisher = orderEventPublisher
    )

    val closeOrderUseCase = CloseOrderUseCase(
        orderRepository = dataModule.orderRepository,
        refundOrderUseCase = refundOrderUseCase,
        expireServerOrderUseCase = expireServerOrderUseCase
    )

    private val giveStoredItemsUseCase = GiveStoredItemsUseCase(
        orderOperationRepository = dataModule.orderOperationRepository,
        playerInventoryBridge = platformModule.playerInventoryBridge,
        disputeOperationUseCase = disputeOperationUseCase,
        clock = coreModule.clock
    )

    val collectItemsUseCase = CollectItemsUseCase(
        orderOperationRepository = dataModule.orderOperationRepository,
        giveStoredItemsUseCase = giveStoredItemsUseCase,
        clock = coreModule.clock
    )

    val resolveOperationUseCase = ResolveOperationUseCase(
        disputedOperationRepository = dataModule.disputedOperationRepository,
        payPlayerUseCase = payPlayerUseCase,
        finishOperationUseCase = finishOperationUseCase,
        revertOperationUseCase = revertOperationUseCase
    )

    private val expireRemovedServerOrdersUseCase = ExpireRemovedServerOrdersUseCase(
        orderRepository = dataModule.orderRepository,
        configKrate = coreModule.configKrate
    )

    private val renewServerOrderUseCase = RenewServerOrderUseCase(
        orderRepository = dataModule.orderRepository,
        itemCatalog = platformModule.itemCatalog,
        orderEventPublisher = orderEventPublisher,
        clock = coreModule.clock
    )

    val refreshServerOrdersUseCase = RefreshServerOrdersUseCase(
        orderRepository = dataModule.orderRepository,
        expireRemovedServerOrdersUseCase = expireRemovedServerOrdersUseCase,
        renewServerOrderUseCase = renewServerOrderUseCase,
        clock = coreModule.clock,
        configKrate = coreModule.configKrate
    )

    val findCustomerUseCase = FindCustomerUseCase(
        orderRepository = dataModule.orderRepository,
        platformServer = coreModule.platformServer
    )

    val notifyCustomerUseCase = NotifyCustomerUseCase(
        orderDeliveryRepository = dataModule.orderDeliveryRepository,
        itemCatalog = platformModule.itemCatalog,
        translationKrate = coreModule.pluginTranslationKrate
    )
}
