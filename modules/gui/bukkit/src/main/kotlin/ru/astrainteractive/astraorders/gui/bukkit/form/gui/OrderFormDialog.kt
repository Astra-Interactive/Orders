package ru.astrainteractive.astraorders.gui.bukkit.form.gui

import io.papermc.paper.dialog.Dialog
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replaceAll
import ru.astrainteractive.astraorders.data.dao.order.util.toMoney
import ru.astrainteractive.astraorders.data.dao.order.util.toText
import ru.astrainteractive.astraorders.gui.api.form.component.OrderFormComponent
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.form.model.FormText
import ru.astrainteractive.astraorders.gui.bukkit.form.util.buildDialog
import ru.astrainteractive.astraorders.gui.bukkit.form.util.buildTextInput
import ru.astrainteractive.astraorders.gui.bukkit.form.util.readText
import ru.astrainteractive.astraorders.order.api.util.resolveItemName

internal class OrderFormDialog(
    private val context: MenuContext,
    private val component: OrderFormComponent
) {
    fun buildDialog(): Dialog {
        val form = context.translation.form
        val limits = context.config.order
        val model = component.model
        val amountLabel = form.amountLabel.replaceAll(
            PlaceholderReplacement.plain("%min%", "${limits.minAmount}"),
            PlaceholderReplacement.plain("%max%", "${limits.maxAmount}")
        )
        val rewardLabel = form.rewardLabel.replaceAll(
            PlaceholderReplacement.plain("%min%", limits.minReward.toMoney().toText()),
            PlaceholderReplacement.plain("%max%", limits.maxReward.toMoney().toText())
        )
        val itemName = resolveItemName(model.item, context.itemCatalog.findItem(model.item))
        val text = FormText(
            title = context.render(form.orderTitle),
            body = listOf(context.render(itemName)),
            submit = context.render(form.submit),
            cancel = context.render(form.cancel)
        )
        return text.buildDialog(
            inputs = listOf(
                buildTextInput(
                    key = AMOUNT_KEY,
                    label = context.render(amountLabel),
                    initial = model.amount
                ),
                buildTextInput(
                    key = REWARD_KEY,
                    label = context.render(rewardLabel),
                    initial = model.reward
                )
            ),
            submitCallback = { response, _ ->
                component.onSubmit(amount = response.readText(AMOUNT_KEY), reward = response.readText(REWARD_KEY))
            },
            cancelCallback = { _, _ -> component.onCancel() }
        )
    }

    companion object {
        private const val AMOUNT_KEY = "amount"
        private const val REWARD_KEY = "reward"
    }
}
