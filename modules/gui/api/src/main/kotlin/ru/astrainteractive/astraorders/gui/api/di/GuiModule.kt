package ru.astrainteractive.astraorders.gui.api.di

import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.data.dao.order.di.OrderDataModule
import ru.astrainteractive.astraorders.gui.api.action.api.SoundPlayer
import ru.astrainteractive.astraorders.gui.api.action.component.PlayerActionComponent
import ru.astrainteractive.astraorders.gui.api.form.component.FormComponent
import ru.astrainteractive.astraorders.gui.api.item.component.DefaultItemsComponent
import ru.astrainteractive.astraorders.gui.api.item.component.ItemsComponent
import ru.astrainteractive.astraorders.gui.api.order.component.DefaultOrderComponent
import ru.astrainteractive.astraorders.gui.api.order.component.DefaultOrdersComponent
import ru.astrainteractive.astraorders.gui.api.order.component.OrderComponent
import ru.astrainteractive.astraorders.gui.api.order.component.OrdersComponent
import ru.astrainteractive.astraorders.gui.api.router.api.GuiRouter
import ru.astrainteractive.astraorders.gui.api.storage.component.DefaultStorageComponent
import ru.astrainteractive.astraorders.gui.api.storage.component.StorageComponent
import ru.astrainteractive.astraorders.order.api.di.OrderModule
import ru.astrainteractive.astraorders.order.api.di.OrderPlatformModule

class GuiModule(
    private val coreModule: CoreModule,
    private val orderModule: OrderModule,
    private val dataModule: OrderDataModule,
    private val platformModule: OrderPlatformModule,
    soundPlayer: SoundPlayer
) {
    val playerActionComponent = PlayerActionComponent(
        orderModule = orderModule,
        itemCatalog = platformModule.itemCatalog,
        soundPlayer = soundPlayer,
        configKrate = coreModule.configKrate,
        translationKrate = coreModule.pluginTranslationKrate
    )

    val formComponent = FormComponent(playerActionComponent, coreModule.pluginTranslationKrate)

    fun createOrdersComponent(route: GuiRouter.Route.Orders): OrdersComponent {
        return DefaultOrdersComponent(
            query = route.query,
            player = route.player,
            orderRepository = dataModule.orderRepository,
            itemCatalog = platformModule.itemCatalog,
            orderEventPublisher = orderModule.orderEventPublisher,
            clock = coreModule.clock
        )
    }

    fun createItemsComponent(route: GuiRouter.Route.Items): ItemsComponent {
        return DefaultItemsComponent(
            query = route.query,
            itemCatalog = platformModule.itemCatalog,
            configKrate = coreModule.configKrate
        )
    }

    fun createOrderComponent(route: GuiRouter.Route.Order): OrderComponent {
        return DefaultOrderComponent(
            player = route.player,
            orderId = route.orderId,
            orderRepository = dataModule.orderRepository,
            playerInventoryBridge = platformModule.playerInventoryBridge,
            playerActionComponent = playerActionComponent,
            orderEventPublisher = orderModule.orderEventPublisher
        )
    }

    fun createStorageComponent(route: GuiRouter.Route.Storage): StorageComponent {
        return DefaultStorageComponent(
            player = route.player,
            storedItemRepository = dataModule.storedItemRepository,
            itemCatalog = platformModule.itemCatalog,
            playerActionComponent = playerActionComponent
        )
    }
}
