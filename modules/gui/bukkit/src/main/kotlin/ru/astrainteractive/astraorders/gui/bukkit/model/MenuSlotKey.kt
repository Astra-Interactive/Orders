package ru.astrainteractive.astraorders.gui.bukkit.model

internal enum class MenuSlotKey {
    BACK,
    BORDER,
    CANCEL,
    CATEGORY,
    CONTENT,
    CREATE,
    DELIVER_ALL,
    DELIVER_AMOUNT,
    DELIVER_STACK,
    MY_ORDERS,
    NEXT,
    ORDER,
    PREVIOUS,
    REFRESH,
    SEARCH,
    SORT,
    STORAGE;

    companion object {
        const val ROW_SIZE = 9
        const val CONTENT_ROWS = 5
    }
}
