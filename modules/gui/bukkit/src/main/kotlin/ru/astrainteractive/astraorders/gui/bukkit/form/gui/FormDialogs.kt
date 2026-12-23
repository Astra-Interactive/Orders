package ru.astrainteractive.astraorders.gui.bukkit.form.gui

import io.papermc.paper.dialog.Dialog
import io.papermc.paper.dialog.DialogResponseView
import io.papermc.paper.registry.data.dialog.input.DialogInput
import io.papermc.paper.registry.data.dialog.input.TextDialogInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replaceAll
import ru.astrainteractive.astraorders.data.dao.order.util.toMoney
import ru.astrainteractive.astraorders.data.dao.order.util.toText
import ru.astrainteractive.astraorders.gui.api.form.component.FormComponent
import ru.astrainteractive.astraorders.gui.api.router.api.GuiRouter
import ru.astrainteractive.astraorders.gui.api.router.util.findSearch
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.form.model.FormText
import ru.astrainteractive.astraorders.gui.bukkit.form.util.createDialog
import ru.astrainteractive.astraorders.order.api.util.toDisplayName

internal class FormDialogs(
    private val context: MenuContext,
    private val component: FormComponent,
    private val router: GuiRouter,
    private val scope: CoroutineScope
) {
    private val form get() = context.translation.form

    private fun createText(title: LocalizableComponent, body: List<LocalizableComponent>): FormText {
        return FormText(
            title = context.render(title),
            body = body.map(context::render),
            submit = context.render(form.submit),
            cancel = context.render(form.cancel)
        )
    }

    private fun createInput(
        key: String,
        label: LocalizableComponent,
        initial: String
    ): TextDialogInput {
        return DialogInput.text(key, context.render(label))
            .initial(initial.take(MAX_INPUT_LENGTH))
            .maxLength(MAX_INPUT_LENGTH)
            .build()
    }

    private fun follow(submit: suspend () -> GuiRouter.Route) {
        scope.launch { router.navigate(submit.invoke()) }
    }

    private fun DialogResponseView.readText(key: String): String = getText(key).orEmpty()

    fun createSearch(route: GuiRouter.Route.SearchForm): Dialog {
        return createDialog(
            text = createText(form.searchTitle, emptyList()),
            inputs = listOf(
                createInput(
                    key = SEARCH_KEY,
                    label = form.searchLabel,
                    initial = route.origin.findSearch().orEmpty()
                )
            ),
            submitCallback = { response, _ -> follow { component.submitSearch(route, response.readText(SEARCH_KEY)) } },
            cancelCallback = { _, _ -> router.navigate(route.origin) }
        )
    }

    fun createOrder(route: GuiRouter.Route.OrderForm): Dialog {
        val limits = context.config.order
        val amountLabel = form.amountLabel.replaceAll(
            PlaceholderReplacement.plain("%min%", "${limits.minAmount}"),
            PlaceholderReplacement.plain("%max%", "${limits.maxAmount}")
        )
        val rewardLabel = form.rewardLabel.replaceAll(
            PlaceholderReplacement.plain("%min%", limits.minReward.toMoney().toText()),
            PlaceholderReplacement.plain("%max%", limits.maxReward.toMoney().toText())
        )
        return createDialog(
            text = createText(form.orderTitle, listOf(context.itemCatalog.toDisplayName(route.item))),
            inputs = listOf(
                createInput(
                    key = AMOUNT_KEY,
                    label = amountLabel,
                    initial = route.amount
                ),
                createInput(
                    key = REWARD_KEY,
                    label = rewardLabel,
                    initial = route.reward
                )
            ),
            submitCallback = { response, _ ->
                follow {
                    component.submitOrder(
                        route = route,
                        amount = response.readText(AMOUNT_KEY),
                        reward = response.readText(REWARD_KEY)
                    )
                }
            },
            cancelCallback = { _, _ -> router.navigate(route.origin) }
        )
    }

    fun createDelivery(route: GuiRouter.Route.DeliveryForm): Dialog {
        return createDialog(
            text = createText(form.deliverTitle, emptyList()),
            inputs = listOf(
                createInput(
                    key = AMOUNT_KEY,
                    label = form.deliverLabel,
                    initial = ""
                )
            ),
            submitCallback = { response, _ ->
                follow { component.submitDelivery(route, response.readText(AMOUNT_KEY)) }
            },
            cancelCallback = { _, _ -> router.navigate(route.origin) }
        )
    }

    fun createCancellation(route: GuiRouter.Route.CancellationForm): Dialog {
        val info = context.translation.orderInfo
        val text = FormText(
            title = context.render(context.translation.menu.cancelTitle),
            body = emptyList(),
            submit = context.render(info.confirm),
            cancel = context.render(info.decline)
        )
        return createDialog(
            text = text,
            inputs = emptyList(),
            submitCallback = { _, _ -> follow { component.submitCancellation(route) } },
            cancelCallback = { _, _ -> router.navigate(route.origin) }
        )
    }

    companion object {
        private const val AMOUNT_KEY = "amount"
        private const val REWARD_KEY = "reward"
        private const val SEARCH_KEY = "search"
        private const val MAX_INPUT_LENGTH = 64
    }
}
