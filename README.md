# AstraOrders

Buy orders for a Minecraft server. A player asks for items and pays the whole reward at once, other
players bring the items in any portions and are paid for their share immediately. The items wait for the
customer in a storage without a time limit.

## Supported version

- **Loader:** Paper (and forks)
- **Minecraft:** built against 26.1.2, native dialogs need 1.21.7 or newer
- **Java:** 25
- **Economy:** Vault with any economy plugin
- **Optional:** PlaceholderAPI

## Features

- [x] Partial deliveries by any number of players, payouts sum up to the reward to the kopeck
- [x] Reward is reserved when the order is placed, cancellation and expiry return the unpaid part
- [x] Storage for brought items, a full inventory loses nothing
- [x] Paged menus with sorting, categories and search by item or player
- [x] Item picker with search, creation and delivery forms in native dialogs
- [x] Items are searched by their names in the client language, by English names and by ids
- [x] Server orders from the config with a payout limit per player and period
- [x] Notice on join about everything that was brought
- [x] Journal of operations: an interrupted one is never repeated, an administrator completes or returns it
- [x] Console commands for a completed order and for a digest of new orders
- [x] English and Russian texts in each player's client language
- [x] H2, SQLite, MySQL and MariaDB storage

## Item names in other languages

The server jar has only English item names, so the plugin downloads the other ones from Mojang into
`plugins/AstraOrders/lang/<minecraft version>/<language>.json`. The language of `item_names_locale` in
`config.yml` (`ru_ru` by default) is downloaded on start and reload, any other client language when a player who uses it
joins or switches to it. A search downloads nothing: it reads the English names from the server jar and the names of the
client language from that file every time, they are not kept in memory. When a download fails, the console shows the link
and the path to save the file to by hand, and the next reload or join tries again. Until then items are found by English
names and ids.

## Commands & permissions

`/order` is an alias of `/orders`.

| Command                                      | Description                                  | Permission            |
|:---------------------------------------------|:---------------------------------------------|:----------------------|
| `/orders`                                    | Open all orders                              | `astra_orders.use`    |
| `/orders search <text>`                      | Find orders by item or player                | `astra_orders.use`    |
| `/orders my`                                 | Open own orders                              | `astra_orders.use`    |
| `/orders player <name>`                      | Open the orders of one player                | `astra_orders.use`    |
| `/orders storage`                            | Collect brought items                        | `astra_orders.use`    |
| `/orders create`                             | Choose an item for a new order               | `astra_orders.create` |
| `/orders create <item> <amount> <reward>`    | Place an order, the reward is for all items  | `astra_orders.create` |
| `/orders admin pending`                      | List unfinished operations                   | `astra_orders.admin`  |
| `/orders admin complete <id> [record_only]`  | Finish an operation                          | `astra_orders.admin`  |
| `/orders admin return <id> [record_only]`    | Undo an operation                            | `astra_orders.admin`  |
| `/orders admin close <order>`                | Close an order and refund the customer       | `astra_orders.admin`  |
| `/orders reload`                             | Reload config, translations and database     | `astra_orders.reload` |
| `/aordersreload`                             | The same as `/orders reload`                 | `astra_orders.reload` |

`record_only` closes the operation in the journal without moving money or items. Use it when the transfer
had already happened before the interruption.

| Permission                    | Effect                                        |
|:------------------------------|:----------------------------------------------|
| `astra_orders.deliver`        | Deliver items for orders                      |
| `astra_orders.broadcast`      | Receive a message about a new order           |
| `astra_orders.create_max.<N>` | Raise the limit of active orders to `N`       |

## Placeholders

| Placeholder                    | Value                                                                               |
|:-------------------------------|:------------------------------------------------------------------------------------|
| `%astraorders_completed%`      | Number of completed orders of others the player delivered to                        |
| `%astraorders_week_customers%` | Different players whose completed orders the player delivered to in the last 7 days |

## Digest of new orders

With `digest.enabled` new orders are collected and the `digest.commands` console commands run at most once per
`digest.interval`. `%orders%` is the combined list, so any plugin with a console command can post it to
Telegram or Discord. Nothing breaks when that plugin is off.

## Modules

| Module                      | Content                                                         |
|:----------------------------|:----------------------------------------------------------------|
| `modules/core`              | Settings, translations and shared dependencies                  |
| `modules/core-bukkit`       | Paper implementation of the core                                |
| `modules/data/dao`          | Storage contracts, models and rules of money                    |
| `modules/data/exposed`      | Database implementation                                         |
| `modules/item-search`       | Item names of Mojang and search over items                      |
| `modules/order/api`         | Use cases and platform contracts                                |
| `modules/order/bukkit`      | Inventory, item catalog, wallet and console of Paper            |
| `modules/gui/api`           | Menu state and navigation without a platform                    |
| `modules/gui/bukkit`        | Paper menus and dialogs                                         |
| `modules/command`           | Command tree                                                    |
| `modules/service`           | Expiry, digest, notices and completion commands                 |
| `modules/event-bukkit`      | Paper listeners                                                 |
| `modules/integration-papi`  | Placeholders                                                    |
| `instances/bukkit`          | Plugin entry point                                              |

A new platform needs its own `core`, `order`, `gui` and entry point modules, everything else stays as it is.

## Build

```shell
./gradlew :instances:bukkit:build
```
