package ru.astrainteractive.astraorders.core.settings.model

import com.charleskorn.kaml.YamlComment
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.astralibs.localization.locale.MinecraftLocaleSerializer
import ru.astrainteractive.astralibs.localization.locale.MinecraftLocales
import ru.astrainteractive.astraorders.core.economy.model.CurrencyId
import java.util.Locale
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Serializable
data class PluginConfig(
    @SerialName("order")
    val order: OrderLimits = OrderLimits(),
    @SerialName("server_orders")
    val serverOrders: ServerOrders = ServerOrders(),
    @SerialName("broadcast")
    val broadcast: Broadcast = Broadcast(),
    @SerialName("digest")
    val digest: Digest = Digest(),
    @SerialName("completion")
    val completion: Completion = Completion(),
    @SerialName("currency_id")
    @YamlComment("The vault id of the currency, the default one when empty")
    val currencyId: CurrencyId? = null,
    @SerialName("item_names_locale")
    @YamlComment("Item names of this language are downloaded on start, for example ru_ru or uk_ua")
    @Serializable(MinecraftLocaleSerializer::class)
    val itemNamesLocale: Locale = MinecraftLocales.RU_RU,
    @SerialName("sounds")
    val sounds: Sounds = Sounds(),
    @SerialName("buttons")
    val buttons: Buttons = Buttons()
) {
    @Serializable
    data class OrderLimits(
        @SerialName("min_amount")
        val minAmount: Int = 1,
        @SerialName("max_amount")
        val maxAmount: Int = 3456,
        @SerialName("min_reward")
        val minReward: Double = 10.0,
        @SerialName("max_reward")
        val maxReward: Double = 1_000_000.0,
        @SerialName("max_active_orders")
        @YamlComment("Permission astra_orders.create_max.<N> raises this limit")
        val maxActiveOrders: Int = 3,
        @SerialName("duration")
        val duration: Duration = 7.days,
        @SerialName("commission_percent")
        @YamlComment("Taken on top of the reward and never returned")
        val commissionPercent: Double = 0.0,
        @SerialName("placement_cooldown")
        val placementCooldown: Duration = 10.seconds,
        @SerialName("item_blacklist")
        @YamlComment("A star stands for any text")
        val itemBlacklist: List<String> = listOf(
            "minecraft:bedrock",
            "minecraft:barrier",
            "minecraft:light",
            "minecraft:debug_stick",
            "minecraft:knowledge_book",
            "minecraft:end_portal_frame",
            "minecraft:spawner",
            "minecraft:trial_spawner",
            "minecraft:vault",
            "minecraft:structure_*",
            "minecraft:jigsaw",
            "minecraft:test_*",
            "minecraft:*command_block*",
            "minecraft:*_spawn_egg"
        )
    )

    @Serializable
    data class ServerOrders(
        @SerialName("payout_limit")
        @YamlComment("What one player can earn from server orders in one period")
        val payoutLimit: Double = 500.0,
        @SerialName("payout_period")
        val payoutPeriod: Duration = 7.days,
        @SerialName("orders")
        val orders: List<ServerOrder> = listOf(
            ServerOrder(
                id = ServerOrderId("logs"),
                item = "minecraft:oak_log",
                amount = 640,
                reward = 300.0
            ),
            ServerOrder(
                id = ServerOrderId("wheat"),
                item = "minecraft:wheat",
                amount = 1280,
                reward = 400.0
            )
        )
    )

    @Serializable
    data class ServerOrder(
        @SerialName("id")
        val id: ServerOrderId,
        @SerialName("item")
        val item: String,
        @SerialName("amount")
        val amount: Int,
        @SerialName("reward")
        val reward: Double,
        @SerialName("duration")
        val duration: Duration = 7.days
    )

    @Serializable
    data class Broadcast(
        @SerialName("enabled")
        @YamlComment("Tells online players about a new order")
        val isEnabled: Boolean = true
    )

    @Serializable
    data class Digest(
        @SerialName("enabled")
        @YamlComment("Sends new orders as one list, for example to Telegram and Discord")
        val isEnabled: Boolean = false,
        @SerialName("interval")
        val interval: Duration = 10.minutes,
        @SerialName("max_lines")
        val maxLines: Int = 10,
        @SerialName("line")
        val line: String = "%item% x%amount% - %reward%, %customer%",
        @SerialName("separator")
        val separator: String = " | ",
        @SerialName("commands")
        @YamlComment("Console commands, %orders% is the list of new orders")
        val commands: List<String> = emptyList()
    )

    @Serializable
    data class Completion(
        @SerialName("server_orders_included")
        val isServerOrderIncluded: Boolean = false,
        @SerialName("commands")
        @YamlComment(
            "Console commands for a completed order: %performer%, %customer%, %order_id%, %item%, %amount%",
            "A command with %performer% runs once for every performer"
        )
        val commands: List<String> = emptyList()
    )

    @Serializable
    data class Sounds(
        @SerialName("open")
        val open: String = "ui.button.click",
        @SerialName("click")
        val click: String = "ui.button.click",
        @SerialName("fail")
        val fail: String = "entity.villager.no",
        @SerialName("success")
        val success: String = "block.note_block.chime"
    )

    @Serializable
    data class Buttons(
        @SerialName("back")
        val back: Button = Button.Vanilla("REDSTONE_BLOCK"),
        @SerialName("previous")
        val previous: Button = Button.Vanilla("ARROW"),
        @SerialName("next")
        val next: Button = Button.Vanilla("ARROW"),
        @SerialName("sort")
        val sort: Button = Button.Vanilla("OBSERVER"),
        @SerialName("category")
        val category: Button = Button.Vanilla("COMPOSTER"),
        @SerialName("search")
        val search: Button = Button.Vanilla("OAK_SIGN"),
        @SerialName("create")
        val create: Button = Button.Vanilla("WRITABLE_BOOK"),
        @SerialName("my_orders")
        val myOrders: Button = Button.Vanilla("PLAYER_HEAD"),
        @SerialName("storage")
        val storage: Button = Button.Vanilla("CHEST"),
        @SerialName("refresh")
        val refresh: Button = Button.Vanilla("SUNFLOWER"),
        @SerialName("deliver_stack")
        val deliverStack: Button = Button.Vanilla("HOPPER"),
        @SerialName("deliver_all")
        val deliverAll: Button = Button.Vanilla("HOPPER_MINECART"),
        @SerialName("deliver_amount")
        val deliverAmount: Button = Button.Vanilla("NAME_TAG"),
        @SerialName("cancel")
        val cancel: Button = Button.Vanilla("BARRIER"),
        @SerialName("border")
        val border: Button = Button.Vanilla("BLACK_STAINED_GLASS_PANE")
    )

    @Serializable
    sealed interface Button {
        @Serializable
        @SerialName("material")
        data class Vanilla(
            @SerialName("material")
            val material: String,
            @SerialName("custom_model_data")
            val customModelData: Int = 0
        ) : Button

        @Serializable
        @SerialName("items_adder")
        data class ItemsAdder(
            @SerialName("namespace_id")
            val namespaceId: ItemsAdderId
        ) : Button
    }
}
