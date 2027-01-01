package ru.astrainteractive.astraorders.gui.api.di

import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.data.dao.order.di.OrderDataModule
import ru.astrainteractive.astraorders.gui.api.action.api.SoundPlayer
import ru.astrainteractive.astraorders.gui.api.action.component.PlayerActionComponent
import ru.astrainteractive.astraorders.gui.api.form.component.CancellationFormComponent
import ru.astrainteractive.astraorders.gui.api.form.component.DefaultCancellationFormComponent
import ru.astrainteractive.astraorders.gui.api.form.component.DefaultDeliveryFormComponent
import ru.astrainteractive.astraorders.gui.api.form.component.DefaultOrderFormComponent
import ru.astrainteractive.astraorders.gui.api.form.component.DefaultSearchFormComponent
import ru.astrainteractive.astraorders.gui.api.form.component.DeliveryFormComponent
import ru.astrainteractive.astraorders.gui.api.form.component.OrderFormComponent
import ru.astrainteractive.astraorders.gui.api.form.component.SearchFormComponent
import ru.astrainteractive.astraorders.gui.api.item.component.DefaultItemsComponent
import ru.astrainteractive.astraorders.gui.api.item.component.ItemsComponent
import ru.astrainteractive.astraorders.gui.api.order.component.DefaultOrderComponent
import ru.astrainteractive.astraorders.gui.api.order.component.DefaultOrdersComponent
import ru.astrainteractive.astraorders.gui.api.order.component.OrderComponent
import ru.astrainteractive.astraorders.gui.api.order.component.OrdersComponent
import ru.astrainteractive.astraorders.gui.api.order.util.buildOrdersQuery
import ru.astrainteractive.astraorders.gui.api.router.api.GuiRouter
import ru.astrainteractive.astraorders.gui.api.storage.component.DefaultStorageComponent
import ru.astrainteractive.astraorders.gui.api.storage.component.StorageComponent
import ru.astrainteractive.astraorders.itemsearch.di.ItemSearchModule
import ru.astrainteractive.astraorders.order.api.di.OrderModule
import ru.astrainteractive.astraorders.order.api.di.OrderPlatformModule

class GuiModule(
    private val coreModule: CoreModule,
    private val orderModule: OrderModule,
    private val dataModule: OrderDataModule,
    private val platformModule: OrderPlatformModule,
    private val itemSearchModule: ItemSearchModule,
    soundPlayer: SoundPlayer
) {
    val playerActionComponent = PlayerActionComponent(
        orderModule = orderModule,
        itemCatalog = platformModule.itemCatalog,
        soundPlayer = soundPlayer,
        configKrate = coreModule.configKrate,
        translationKrate = coreModule.pluginTranslationKrate
    )

    fun buildOrdersComponent(route: GuiRouter.Route.Orders): OrdersComponent {
        return DefaultOrdersComponent(
            query = route.query,
            viewer = OrdersComponent.Viewer(uuid = route.player.uuid, locale = route.player.locale),
            orderRepository = dataModule.orderRepository,
            itemCatalog = platformModule.itemCatalog,
            itemSearch = itemSearchModule.itemSearch,
            orderEventPublisher = orderModule.orderEventPublisher,
            clock = coreModule.clock
        )
    }

    fun buildItemsComponent(route: GuiRouter.Route.Items): ItemsComponent {
        return DefaultItemsComponent(
            query = route.query,
            locale = route.player.locale,
            itemCatalog = platformModule.itemCatalog,
            itemSearch = itemSearchModule.itemSearch,
            configKrate = coreModule.configKrate
        )
    }

    fun buildOrderComponent(route: GuiRouter.Route.Order): OrderComponent {
        return DefaultOrderComponent(
            player = route.player,
            orderId = route.orderId,
            orderRepository = dataModule.orderRepository,
            playerInventoryBridge = platformModule.playerInventoryBridge,
            playerActionComponent = playerActionComponent,
            orderEventPublisher = orderModule.orderEventPublisher
        )
    }

    fun buildStorageComponent(route: GuiRouter.Route.Storage): StorageComponent {
        return DefaultStorageComponent(
            player = route.player,
            storedItemRepository = dataModule.storedItemRepository,
            itemCatalog = platformModule.itemCatalog,
            playerActionComponent = playerActionComponent
        )
    }

    fun buildSearchFormComponent(route: GuiRouter.Route.SearchForm, router: GuiRouter): SearchFormComponent {
        return when (val origin = route.origin) {
            is GuiRouter.Route.Orders -> DefaultSearchFormComponent(
                search = origin.query.search,
                target = SearchFormComponent.Model.Target.ORDERS,
                onSubmittedCallback = { search ->
                    router.navigate(origin.copy(query = origin.query.copy(search = search, page = 0)))
                },
                onCancelledCallback = { router.navigate(origin) }
            )

            is GuiRouter.Route.Items -> DefaultSearchFormComponent(
                search = origin.query.search,
                target = SearchFormComponent.Model.Target.ITEMS,
                onSubmittedCallback = { search ->
                    router.navigate(origin.copy(query = origin.query.copy(search = search, page = 0)))
                },
                onCancelledCallback = { router.navigate(origin) }
            )
        }
    }

    fun buildOrderFormComponent(route: GuiRouter.Route.OrderForm, router: GuiRouter): OrderFormComponent {
        return DefaultOrderFormComponent(
            model = OrderFormComponent.Model(
                item = route.item,
                amount = route.amount,
                reward = route.reward
            ),
            player = route.player,
            playerActionComponent = playerActionComponent,
            ioScope = coreModule.ioScope,
            onPlacedCallback = {
                val query = buildOrdersQuery(search = null, isOwn = true)
                router.navigate(GuiRouter.Route.Orders(route.player, query))
            },
            onRejectedCallback = { amount, reward ->
                router.navigate(route.copy(amount = amount, reward = reward))
            },
            onCancelledCallback = { router.navigate(route.origin) }
        )
    }

    fun buildDeliveryFormComponent(route: GuiRouter.Route.DeliveryForm, router: GuiRouter): DeliveryFormComponent {
        return DefaultDeliveryFormComponent(
            player = route.player,
            orderId = route.origin.orderId,
            playerActionComponent = playerActionComponent,
            ioScope = coreModule.ioScope,
            onFinishedCallback = { router.navigate(route.origin) },
            onRejectedCallback = { router.navigate(route) },
            onCancelledCallback = { router.navigate(route.origin) }
        )
    }

    fun buildCancellationFormComponent(
        route: GuiRouter.Route.CancellationForm,
        router: GuiRouter
    ): CancellationFormComponent {
        return DefaultCancellationFormComponent(
            player = route.player,
            orderId = route.origin.orderId,
            playerActionComponent = playerActionComponent,
            ioScope = coreModule.ioScope,
            onOrderCancelledCallback = { router.navigate(route.origin.origin) },
            onRejectedCallback = { router.navigate(route.origin) },
            onDeclinedCallback = { router.navigate(route.origin) }
        )
    }
}
