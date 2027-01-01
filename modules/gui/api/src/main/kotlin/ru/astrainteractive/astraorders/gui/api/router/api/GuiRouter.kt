package ru.astrainteractive.astraorders.gui.api.router.api

import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.gui.api.item.model.ItemsQuery
import ru.astrainteractive.astraorders.gui.api.order.model.OrdersQuery

interface GuiRouter {
    sealed interface Route {
        val player: OnlineKPlayer

        sealed interface Searchable : Route

        sealed interface Form : Route

        data class Orders(override val player: OnlineKPlayer, val query: OrdersQuery) : Searchable

        data class Items(override val player: OnlineKPlayer, val query: ItemsQuery) : Searchable

        data class Storage(override val player: OnlineKPlayer) : Route

        data class Order(
            override val player: OnlineKPlayer,
            val orderId: OrderId,
            val origin: Orders
        ) : Route

        data class SearchForm(override val player: OnlineKPlayer, val origin: Searchable) : Form

        data class OrderForm(
            override val player: OnlineKPlayer,
            val item: ItemKey,
            val amount: String,
            val reward: String,
            val origin: Items
        ) : Form

        data class DeliveryForm(override val player: OnlineKPlayer, val origin: Order) : Form

        data class CancellationForm(override val player: OnlineKPlayer, val origin: Order) : Form
    }

    fun navigate(route: Route)
}
