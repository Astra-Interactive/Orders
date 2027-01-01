package ru.astrainteractive.astraorders.gui.bukkit.form.util

import io.papermc.paper.dialog.DialogResponseView

internal fun DialogResponseView.readText(key: String): String = getText(key).orEmpty()
