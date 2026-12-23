package ru.astrainteractive.astraorders.order.api.util

import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPlayer

fun OnlineKPlayer.toOrderPlayer(): OrderPlayer = OrderPlayer(uuid, name)
