package ru.astrainteractive.astraorders.gui.api.action.api

import ru.astrainteractive.astralibs.server.player.OnlineKPlayer

interface SoundPlayer {
    fun play(player: OnlineKPlayer, sound: String)
}
