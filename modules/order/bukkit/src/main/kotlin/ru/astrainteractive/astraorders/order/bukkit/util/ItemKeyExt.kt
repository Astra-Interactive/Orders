package ru.astrainteractive.astraorders.order.bukkit.util

import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.Registry
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey

fun ItemKey.toMaterial(): Material? {
    return NamespacedKey.fromString(value)
        ?.let(Registry.MATERIAL::get)
        ?.takeIf(Material::isItem)
}
