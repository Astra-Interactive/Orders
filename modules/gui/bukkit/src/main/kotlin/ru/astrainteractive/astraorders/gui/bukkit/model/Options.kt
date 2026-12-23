package ru.astrainteractive.astraorders.gui.bukkit.model

import ru.astrainteractive.astralibs.localization.component.LocalizableComponent

internal class Options<T>(val labels: Map<T, LocalizableComponent>, val selected: T)
