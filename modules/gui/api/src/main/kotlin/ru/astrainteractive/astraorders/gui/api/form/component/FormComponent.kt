package ru.astrainteractive.astraorders.gui.api.form.component

import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.astraorders.data.dao.order.util.toMoneyOrNull
import ru.astrainteractive.astraorders.gui.api.action.component.PlayerActionComponent
import ru.astrainteractive.astraorders.gui.api.order.util.buildOrdersQuery
import ru.astrainteractive.astraorders.gui.api.router.api.GuiRouter
import ru.astrainteractive.astraorders.order.api.model.OrderDraft
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

class FormComponent internal constructor(
    private val playerActionComponent: PlayerActionComponent,
    translationKrate: CachedKrate<PluginTranslation>
) {
    private val translation by translationKrate

    fun submitSearch(route: GuiRouter.Route.SearchForm, search: String): GuiRouter.Route {
        val text = search.trim().takeIf(String::isNotEmpty)
        return when (val origin = route.origin) {
            is GuiRouter.Route.Orders -> origin.copy(query = origin.query.copy(search = text, page = 0))
            is GuiRouter.Route.Items -> origin.copy(query = origin.query.copy(search = text, page = 0))
            else -> origin
        }
    }

    suspend fun submitOrder(
        route: GuiRouter.Route.OrderForm,
        amount: String,
        reward: String
    ): GuiRouter.Route {
        val filledRoute = route.copy(amount = amount, reward = reward)
        val itemAmount = amount.trim().toIntOrNull()
        val money = reward.toMoneyOrNull()
        if (itemAmount == null || money == null) {
            route.player.sendMessage(translation.error.invalidNumber)
            return filledRoute
        }
        val draft = OrderDraft(
            item = route.item,
            amount = itemAmount,
            reward = money
        )
        if (!playerActionComponent.place(route.player, draft)) return filledRoute
        return GuiRouter.Route.Orders(route.player, buildOrdersQuery(search = null, isOwn = true))
    }

    suspend fun submitDelivery(route: GuiRouter.Route.DeliveryForm, amount: String): GuiRouter.Route {
        val itemAmount = amount.trim().toIntOrNull()
        if (itemAmount == null) {
            route.player.sendMessage(translation.error.invalidNumber)
            return route
        }
        playerActionComponent.deliver(
            player = route.player,
            orderId = route.origin.orderId,
            amount = itemAmount
        )
        return route.origin
    }

    suspend fun submitCancellation(route: GuiRouter.Route.CancellationForm): GuiRouter.Route {
        val isCancelled = playerActionComponent.cancel(route.player, route.origin.orderId)
        return if (isCancelled) route.origin.origin else route.origin
    }
}
