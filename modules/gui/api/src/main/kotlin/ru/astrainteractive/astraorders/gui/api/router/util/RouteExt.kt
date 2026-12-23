package ru.astrainteractive.astraorders.gui.api.router.util

import ru.astrainteractive.astraorders.gui.api.router.api.GuiRouter

fun GuiRouter.Route.withSearch(search: String?): GuiRouter.Route {
    return when (this) {
        is GuiRouter.Route.Orders -> copy(query = query.copy(search = search, page = 0))
        is GuiRouter.Route.Items -> copy(query = query.copy(search = search, page = 0))
        else -> this
    }
}

fun GuiRouter.Route.findSearch(): String? {
    return when (this) {
        is GuiRouter.Route.Orders -> query.search
        is GuiRouter.Route.Items -> query.search
        else -> null
    }
}
