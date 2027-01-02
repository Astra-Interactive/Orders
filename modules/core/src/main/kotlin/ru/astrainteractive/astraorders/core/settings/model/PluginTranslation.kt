@file:Suppress("MaxLineLength")

package ru.astrainteractive.astraorders.core.settings.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.astralibs.command.api.exception.CommandErrorMessages
import ru.astrainteractive.astralibs.command.api.reload.ReloadMessages
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.duration.DurationTranslation
import ru.astrainteractive.astralibs.localization.locale.MinecraftLocales
import ru.astrainteractive.astralibs.localization.text.LocalizedText

@Serializable
data class PluginTranslation(
    @SerialName("menu")
    val menu: Menu = Menu(),
    @SerialName("sort")
    val sort: Sort = Sort(),
    @SerialName("category")
    val category: Category = Category(),
    @SerialName("order_info")
    val orderInfo: OrderInfo = OrderInfo(),
    @SerialName("form")
    val form: Form = Form(),
    @SerialName("time")
    val time: Time = Time(),
    @SerialName("notice")
    val notice: Notice = Notice(),
    @SerialName("admin")
    val admin: Admin = Admin(),
    @SerialName("reload")
    val reload: Reload = Reload(),
    @SerialName("error")
    val error: Error = Error()
) {
    @Serializable
    data class Menu(
        @SerialName("orders_title")
        val ordersTitle: LocalizedText = localized(en = "&6Orders", ru = "&6Заказы"),
        @SerialName("my_orders_title")
        val myOrdersTitle: LocalizedText = localized(en = "&6My orders", ru = "&6Мои заказы"),
        @SerialName("player_orders_title")
        val playerOrdersTitle: LocalizedText = localized(en = "&6Orders of %player%", ru = "&6Заказы игрока %player%"),
        @SerialName("items_title")
        val itemsTitle: LocalizedText = localized(en = "&6What do you need?", ru = "&6Что вам нужно?"),
        @SerialName("order_title")
        val orderTitle: LocalizedText = localized(en = "&6Order #%order_id%", ru = "&6Заказ №%order_id%"),
        @SerialName("storage_title")
        val storageTitle: LocalizedText = localized(en = "&6Delivered items", ru = "&6Принесённые предметы"),
        @SerialName("cancel_title")
        val cancelTitle: LocalizedText = localized(en = "&6Cancel the order?", ru = "&6Отменить заказ?"),
        @SerialName("previous_page")
        val previousPage: LocalizedText = localized(en = "&6Previous", ru = "&6Раньше"),
        @SerialName("next_page")
        val nextPage: LocalizedText = localized(en = "&6Next", ru = "&6Дальше"),
        @SerialName("page")
        val page: LocalizedText = localized(en = "&7Page %page% of %pages%", ru = "&7Страница %page% из %pages%"),
        @SerialName("back")
        val back: LocalizedText = localized(en = "&6Back", ru = "&6Назад"),
        @SerialName("refresh")
        val refresh: LocalizedText = localized(en = "&6Refresh", ru = "&6Обновить"),
        @SerialName("create")
        val create: LocalizedText = localized(en = "&6New order", ru = "&6Новый заказ"),
        @SerialName("create_hint")
        val createHint: LocalizedText = localized(
            en = "&7Pick an item, its amount and the reward",
            ru = "&7Выберите предмет, количество и награду"
        ),
        @SerialName("my_orders")
        val myOrders: LocalizedText = localized(en = "&6My orders", ru = "&6Мои заказы"),
        @SerialName("storage")
        val storage: LocalizedText = localized(en = "&6Delivered items", ru = "&6Принесённые предметы"),
        @SerialName("storage_hint")
        val storageHint: LocalizedText = localized(
            en = "&7Items wait here with no time limit",
            ru = "&7Предметы лежат здесь без срока"
        ),
        @SerialName("search")
        val search: LocalizedText = localized(en = "&6Search", ru = "&6Поиск"),
        @SerialName("search_hint")
        val searchHint: LocalizedText = localized(
            en = "&#d6a213LMB &#18dbd1- find an item or a player",
            ru = "&#d6a213ЛКМ &#18dbd1- найти предмет или игрока"
        ),
        @SerialName("search_item_hint")
        val searchItemHint: LocalizedText = localized(
            en = "&#d6a213LMB &#18dbd1- find an item",
            ru = "&#d6a213ЛКМ &#18dbd1- найти предмет"
        ),
        @SerialName("search_query")
        val searchQuery: LocalizedText = localized(en = "&7Now: &#d6a213%query%", ru = "&7Сейчас: &#d6a213%query%"),
        @SerialName("own_item_hint")
        val ownItemHint: LocalizedText = localized(
            en = "&7Or click an item in your inventory",
            ru = "&7Или нажмите на предмет в своём инвентаре"
        ),
        @SerialName("search_reset")
        val searchReset: LocalizedText = localized(
            en = "&#d6a213RMB &#18dbd1- reset",
            ru = "&#d6a213ПКМ &#18dbd1- сбросить"
        ),
        @SerialName("empty")
        val empty: LocalizedText = localized(en = "&7Nothing here yet", ru = "&7Здесь пока пусто")
    )

    @Serializable
    data class Sort(
        @SerialName("title")
        val title: LocalizedText = localized(en = "&6Sorting", ru = "&6Сортировка"),
        @SerialName("newest")
        val newest: LocalizedText = localized(en = "Newest", ru = "Сначала новые"),
        @SerialName("ending")
        val ending: LocalizedText = localized(en = "Ending soon", ru = "Скоро истекают"),
        @SerialName("reward")
        val reward: LocalizedText = localized(en = "Highest reward", ru = "Сначала дорогие"),
        @SerialName("price_per_item")
        val pricePerItem: LocalizedText = localized(en = "Highest price per item", ru = "Дороже за штуку"),
        @SerialName("delivered")
        val delivered: LocalizedText = localized(en = "Most delivered", ru = "Больше всего принесено"),
        @SerialName("name_ascending")
        val nameAscending: LocalizedText = localized(en = "Name A-Z", ru = "Название А-Я"),
        @SerialName("name_descending")
        val nameDescending: LocalizedText = localized(en = "Name Z-A", ru = "Название Я-А")
    )

    @Serializable
    data class Category(
        @SerialName("title")
        val title: LocalizedText = localized(en = "&6Category", ru = "&6Категория"),
        @SerialName("all")
        val all: LocalizedText = localized(en = "All", ru = "Все"),
        @SerialName("blocks")
        val blocks: LocalizedText = localized(en = "Blocks", ru = "Блоки"),
        @SerialName("food")
        val food: LocalizedText = localized(en = "Food", ru = "Еда"),
        @SerialName("equipment")
        val equipment: LocalizedText = localized(en = "Tools and armor", ru = "Инструменты и броня"),
        @SerialName("materials")
        val materials: LocalizedText = localized(en = "Other", ru = "Остальное")
    )

    @Serializable
    data class OrderInfo(
        @SerialName("customer")
        val customer: LocalizedText = localized(
            en = "&7Customer: &#d6a213%customer%",
            ru = "&7Заказчик: &#d6a213%customer%"
        ),
        @SerialName("server")
        val server: LocalizedText = localized(en = "Server", ru = "Сервер"),
        @SerialName("progress")
        val progress: LocalizedText = localized(
            en = "&7Delivered: &#d6a213%delivered% &7of &#d6a213%amount%",
            ru = "&7Принесено: &#d6a213%delivered% &7из &#d6a213%amount%"
        ),
        @SerialName("reward")
        val reward: LocalizedText = localized(
            en = "&7Reward: &#d6a213%reward% &7(%price% per item)",
            ru = "&7Награда: &#d6a213%reward% &7(%price% за штуку)"
        ),
        @SerialName("reward_left")
        val rewardLeft: LocalizedText = localized(
            en = "&7Left to pay: &#d6a213%money%",
            ru = "&7Осталось выплатить: &#d6a213%money%"
        ),
        @SerialName("time_left")
        val timeLeft: LocalizedText = localized(en = "&7Time left: &#d6a213%time%", ru = "&7Осталось: &#d6a213%time%"),
        @SerialName("open_hint")
        val openHint: LocalizedText = localized(
            en = "&#d6a213LMB &#18dbd1- open",
            ru = "&#d6a213ЛКМ &#18dbd1- открыть"
        ),
        @SerialName("stored_amount")
        val storedAmount: LocalizedText = localized(
            en = "&7In storage: &#d6a213%amount%",
            ru = "&7В хранилище: &#d6a213%amount%"
        ),
        @SerialName("take_stack")
        val takeStack: LocalizedText = localized(
            en = "&#d6a213LMB &#18dbd1- take a stack",
            ru = "&#d6a213ЛКМ &#18dbd1- взять стак"
        ),
        @SerialName("take_all")
        val takeAll: LocalizedText = localized(
            en = "&#d6a213Shift+LMB &#18dbd1- take all that fits",
            ru = "&#d6a213Shift+ЛКМ &#18dbd1- взять всё, что поместится"
        ),
        @SerialName("deliver_stack")
        val deliverStack: LocalizedText = localized(en = "&6Deliver a stack", ru = "&6Сдать стак"),
        @SerialName("deliver_all")
        val deliverAll: LocalizedText = localized(en = "&6Deliver everything", ru = "&6Сдать всё"),
        @SerialName("deliver_amount")
        val deliverAmount: LocalizedText = localized(en = "&6Deliver some", ru = "&6Сдать часть"),
        @SerialName("deliver_pay")
        val deliverPay: LocalizedText = localized(
            en = "&7You deliver &#d6a213%amount% &7and get &#d6a213%money%",
            ru = "&7Вы сдаёте &#d6a213%amount% &7и получаете &#d6a213%money%"
        ),
        @SerialName("deliver_nothing")
        val deliverNothing: LocalizedText = localized(
            en = "&7You have no such items",
            ru = "&7У вас нет таких предметов"
        ),
        @SerialName("cancel")
        val cancel: LocalizedText = localized(en = "&cCancel the order", ru = "&cОтменить заказ"),
        @SerialName("cancel_refund")
        val cancelRefund: LocalizedText = localized(
            en = "&7You get back &#d6a213%money%&7, delivered items stay yours",
            ru = "&7Вернётся &#d6a213%money%&7, принесённое останется вам"
        ),
        @SerialName("confirm")
        val confirm: LocalizedText = localized(en = "&aYes, cancel", ru = "&aДа, отменить"),
        @SerialName("decline")
        val decline: LocalizedText = localized(en = "&cNo, keep it", ru = "&cНет, оставить")
    )

    @Serializable
    data class Form(
        @SerialName("search_title")
        val searchTitle: LocalizedText = localized(en = "Search", ru = "Поиск"),
        @SerialName("search_label")
        val searchLabel: LocalizedText = localized(en = "Item or player", ru = "Предмет или игрок"),
        @SerialName("search_item_label")
        val searchItemLabel: LocalizedText = localized(en = "Item", ru = "Предмет"),
        @SerialName("order_title")
        val orderTitle: LocalizedText = localized(en = "New order", ru = "Новый заказ"),
        @SerialName("amount_label")
        val amountLabel: LocalizedText = localized(en = "Amount, %min%-%max%", ru = "Количество, %min%-%max%"),
        @SerialName("reward_label")
        val rewardLabel: LocalizedText = localized(
            en = "Reward for the whole order, %min%-%max%",
            ru = "Награда за весь заказ, %min%-%max%"
        ),
        @SerialName("deliver_title")
        val deliverTitle: LocalizedText = localized(en = "Delivery", ru = "Сдача"),
        @SerialName("deliver_label")
        val deliverLabel: LocalizedText = localized(en = "How many items", ru = "Сколько предметов"),
        @SerialName("submit")
        val submit: LocalizedText = localized(en = "Confirm", ru = "Готово"),
        @SerialName("cancel")
        val cancel: LocalizedText = localized(en = "Back", ru = "Назад")
    )

    @Serializable
    data class Time(
        @SerialName("days_hours")
        val daysHours: LocalizedText = localized(en = "%days%d %hours%h", ru = "%days% дн. %hours% ч."),
        @SerialName("hours_minutes")
        override val hoursMinutes: LocalizedText = localized(
            en = "%hours%h %minutes%m",
            ru = "%hours% ч. %minutes% мин."
        ),
        @SerialName("minutes")
        override val minutes: LocalizedText = localized(en = "%minutes%m", ru = "%minutes% мин."),
        @SerialName("seconds")
        override val seconds: LocalizedText = localized(en = "%seconds%s", ru = "%seconds% сек.")
    ) : DurationTranslation {
        override val daysHoursMinutes: LocalizableComponent
            get() = daysHours
    }

    @Serializable
    data class Notice(
        @SerialName("placed")
        val placed: LocalizedText = prefixed(
            en = "&#18dbd1Order #%order_id% placed: &#d6a213%item% x%amount%&#18dbd1 for &#d6a213%reward%",
            ru = "&#18dbd1Заказ №%order_id% создан: &#d6a213%item% x%amount%&#18dbd1 за &#d6a213%reward%"
        ),
        @SerialName("delivered")
        val delivered: LocalizedText = prefixed(
            en = "&#18dbd1You delivered &#d6a213%item% x%amount%&#18dbd1 and got &#d6a213%money%",
            ru = "&#18dbd1Вы сдали &#d6a213%item% x%amount%&#18dbd1 и получили &#d6a213%money%"
        ),
        @SerialName("cancelled")
        val cancelled: LocalizedText = prefixed(
            en = "&#18dbd1Order #%order_id% closed, &#d6a213%money%&#18dbd1 returned",
            ru = "&#18dbd1Заказ №%order_id% закрыт, возвращено &#d6a213%money%"
        ),
        @SerialName("expired")
        val expired: LocalizedText = prefixed(
            en = "&#18dbd1Order #%order_id% expired, &#d6a213%money%&#18dbd1 returned",
            ru = "&#18dbd1Срок заказа №%order_id% истёк, возвращено &#d6a213%money%"
        ),
        @SerialName("completed")
        val completed: LocalizedText = prefixed(
            en = "&#18dbd1Order #%order_id% completed: &#d6a213%item% x%amount%",
            ru = "&#18dbd1Заказ №%order_id% выполнен: &#d6a213%item% x%amount%"
        ),
        @SerialName("collected")
        val collected: LocalizedText = prefixed(
            en = "&#18dbd1You took &#d6a213%item% x%amount%",
            ru = "&#18dbd1Вы забрали &#d6a213%item% x%amount%"
        ),
        @SerialName("broadcast")
        val broadcast: LocalizedText = prefixed(
            en = "&#d6a213%customer%&#18dbd1 needs &#d6a213%item% x%amount%&#18dbd1 for &#d6a213%reward%&#18dbd1: /orders",
            ru = "&#d6a213%customer%&#18dbd1 ищет &#d6a213%item% x%amount%&#18dbd1 за &#d6a213%reward%&#18dbd1: /orders"
        ),
        @SerialName("brought_title")
        val broughtTitle: LocalizedText = prefixed(
            en = "&#18dbd1Items for your orders arrived, they're waiting in /orders storage:",
            ru = "&#18dbd1По вашим заказам принесли предметы, они ждут в /orders storage:"
        ),
        @SerialName("brought_line")
        val broughtLine: LocalizedText = prefixed(
            en = "&#d6a213%item% x%amount%&#18dbd1 - %performers%",
            ru = "&#d6a213%item% x%amount%&#18dbd1 - %performers%"
        )
    )

    @Serializable
    data class Admin(
        @SerialName("pending_title")
        val pendingTitle: LocalizedText = prefixed(
            en = "&#18dbd1Unfinished operations: %amount%",
            ru = "&#18dbd1Незавершённые операции: %amount%"
        ),
        @SerialName("pending_empty")
        val pendingEmpty: LocalizedText = prefixed(
            en = "&#18dbd1No unfinished operations",
            ru = "&#18dbd1Незавершённых операций нет"
        ),
        @SerialName("pending_line")
        val pendingLine: LocalizedText = prefixed(
            en = "&#d6a213#%id% %kind%&7, %stage%, order %order_id%, &#d6a213%player%&7, %item% x%amount%, %money%",
            ru = "&#d6a213#%id% %kind%&7, %stage%, заказ %order_id%, &#d6a213%player%&7, %item% x%amount%, %money%"
        ),
        @SerialName("resolved")
        val resolved: LocalizedText = prefixed(
            en = "&#18dbd1Operation #%id% closed",
            ru = "&#18dbd1Операция №%id% закрыта"
        )
    )

    @Serializable
    data class Reload(
        @SerialName("started")
        override val started: LocalizedText = prefixed(
            en = "&#dbbb18Reloading the plugin",
            ru = "&#dbbb18Перезагружаю плагин"
        ),
        @SerialName("completed")
        override val completed: LocalizedText = prefixed(
            en = "&#42f596Reload complete",
            ru = "&#42f596Плагин перезагружен"
        )
    ) : ReloadMessages

    @Serializable
    data class Error(
        @SerialName("no_permission")
        override val noPermission: LocalizedText = prefixed(
            en = "&#f55442You don't have permission",
            ru = "&#f55442У вас нет прав"
        ),
        @SerialName("only_player_command")
        val onlyPlayerCommand: LocalizedText = prefixed(
            en = "&#f55442This command is for players only",
            ru = "&#f55442Эта команда только для игроков"
        ),
        @SerialName("wrong_usage")
        override val wrongUsage: LocalizedText = prefixed(
            en = "&#f55442Wrong usage",
            ru = "&#f55442Команда введена неверно"
        ),
        @SerialName("item_not_allowed")
        val itemNotAllowed: LocalizedText = prefixed(
            en = "&#f55442You can't order this item",
            ru = "&#f55442Этот предмет нельзя заказать"
        ),
        @SerialName("amount_out_of_range")
        val amountOutOfRange: LocalizedText = prefixed(
            en = "&#f55442The amount must be from %min% to %max%",
            ru = "&#f55442Количество должно быть от %min% до %max%"
        ),
        @SerialName("reward_out_of_range")
        val rewardOutOfRange: LocalizedText = prefixed(
            en = "&#f55442The reward must be from %min% to %max%",
            ru = "&#f55442Награда должна быть от %min% до %max%"
        ),
        @SerialName("invalid_number")
        val invalidNumber: LocalizedText = prefixed(en = "&#f55442This is not a number", ru = "&#f55442Это не число"),
        @SerialName("economy_unavailable")
        val economyUnavailable: LocalizedText = prefixed(
            en = "&#f55442Money is unavailable right now, try again later",
            ru = "&#f55442Деньги сейчас недоступны, попробуйте позже"
        ),
        @SerialName("not_enough_money")
        val notEnoughMoney: LocalizedText = prefixed(
            en = "&#f55442You don't have %money%",
            ru = "&#f55442У вас нет %money%"
        ),
        @SerialName("not_enough_items")
        val notEnoughItems: LocalizedText = prefixed(
            en = "&#f55442You don't have the right items",
            ru = "&#f55442У вас нет нужных предметов"
        ),
        @SerialName("not_owner")
        val notOwner: LocalizedText = prefixed(en = "&#f55442This is not your order", ru = "&#f55442Это не ваш заказ"),
        @SerialName("payout_failed")
        val payoutFailed: LocalizedText = prefixed(
            en = "&#f55442The payment failed, your items are in /orders storage",
            ru = "&#f55442Выплата не прошла, ваши предметы лежат в /orders storage"
        ),
        @SerialName("operation_disputed")
        val operationDisputed: LocalizedText = prefixed(
            en = "&#f55442Operation #%id% was interrupted, an administrator will resolve it",
            ru = "&#f55442Операция №%id% прервана, её разберёт администратор"
        ),
        @SerialName("inventory_full")
        val inventoryFull: LocalizedText = prefixed(
            en = "&#f55442Your inventory is full",
            ru = "&#f55442В инвентаре нет места"
        ),
        @SerialName("order_not_active")
        val orderNotActive: LocalizedText = prefixed(
            en = "&#f55442This order is already closed",
            ru = "&#f55442Этот заказ уже закрыт"
        ),
        @SerialName("order_full")
        val orderFull: LocalizedText = prefixed(
            en = "&#f55442This order needs no more items",
            ru = "&#f55442По этому заказу больше ничего не нужно"
        ),
        @SerialName("unknown_player")
        val unknownPlayer: LocalizedText = prefixed(
            en = "&#f55442Player %player% not found",
            ru = "&#f55442Игрок %player% не найден"
        ),
        @SerialName("own_order")
        val ownOrder: LocalizedText = prefixed(
            en = "&#f55442You can't deliver to your own order",
            ru = "&#f55442Нельзя сдавать предметы в свой заказ"
        ),
        @SerialName("order_busy")
        val orderBusy: LocalizedText = prefixed(
            en = "&#f55442The order has an unfinished operation, try again later",
            ru = "&#f55442По заказу есть незавершённая операция, попробуйте позже"
        ),
        @SerialName("too_many_orders")
        val tooManyOrders: LocalizedText = prefixed(
            en = "&#f55442You already have %limit% active orders",
            ru = "&#f55442У вас уже %limit% активных заказов"
        ),
        @SerialName("cooldown")
        val cooldown: LocalizedText = prefixed(
            en = "&#f55442You can place the next order in %time%",
            ru = "&#f55442Следующий заказ можно создать через %time%"
        ),
        @SerialName("server_payout_limit")
        val serverPayoutLimit: LocalizedText = prefixed(
            en = "&#f55442Server orders pay at most %limit% per period",
            ru = "&#f55442Заказы сервера платят не больше %limit% за период"
        ),
        @SerialName("not_enough_stored")
        val notEnoughStored: LocalizedText = prefixed(
            en = "&#f55442The storage doesn't hold that many",
            ru = "&#f55442В хранилище столько не лежит"
        ),
        @SerialName("operation_closed")
        val operationClosed: LocalizedText = prefixed(
            en = "&#f55442There is no such unfinished operation",
            ru = "&#f55442Такой незавершённой операции нет"
        ),
        @SerialName("unexpected")
        val unexpected: LocalizedText = prefixed(en = "&#f55442Unexpected error", ru = "&#f55442Непредвиденная ошибка")
    ) : CommandErrorMessages {
        override val playersOnly: LocalizableComponent
            get() = onlyPlayerCommand

        override val playerNotFound: LocalizableComponent
            get() = wrongUsage

        override val invalidArgument: LocalizableComponent
            get() = wrongUsage

        override val unknownError: LocalizableComponent
            get() = unexpected
    }

    companion object {
        private val Prefix = localized(en = "&7[&6ORDERS&7] ", ru = "&7[&6ЗАКАЗЫ&7] ")

        private fun localized(en: String, ru: String): LocalizedText {
            return LocalizedText.build {
                translation(MinecraftLocales.RU_RU, ru)
                translation(MinecraftLocales.EN_US, en)
            }
        }

        private fun prefixed(en: String, ru: String): LocalizedText = Prefix.concat(localized(en, ru))
    }
}
