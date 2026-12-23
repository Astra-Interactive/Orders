package ru.astrainteractive.astraorders.gui.bukkit.action.bukkit

import ru.astrainteractive.astralibs.server.player.BukkitOnlineKPlayer
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.gui.api.action.api.SoundPlayer
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class BukkitSoundPlayer : SoundPlayer {
    override fun play(player: OnlineKPlayer, sound: String) {
        val bukkitPlayer = player.tryCast<BukkitOnlineKPlayer>()?.instance ?: return
        bukkitPlayer.playSound(
            bukkitPlayer.location,
            sound,
            VOLUME,
            PITCH
        )
    }

    companion object {
        private const val VOLUME = 1f
        private const val PITCH = 1f
    }
}
