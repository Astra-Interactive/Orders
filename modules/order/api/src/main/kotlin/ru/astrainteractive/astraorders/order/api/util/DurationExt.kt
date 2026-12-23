package ru.astrainteractive.astraorders.order.api.util

import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replace
import ru.astrainteractive.astralibs.localization.component.replaceAll
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import kotlin.time.Duration

fun Duration.toText(time: PluginTranslation.Time): LocalizableComponent {
    return coerceAtLeast(Duration.ZERO).toComponents { days, hours, minutes, seconds, _ ->
        when {
            days > 0 -> time.daysHours.replaceAll(
                PlaceholderReplacement.plain("%days%", "$days"),
                PlaceholderReplacement.plain("%hours%", "$hours")
            )

            hours > 0 -> time.hoursMinutes.replaceAll(
                PlaceholderReplacement.plain("%hours%", "$hours"),
                PlaceholderReplacement.plain("%minutes%", "$minutes")
            )

            minutes > 0 -> time.minutes.replace("%minutes%", "$minutes")
            else -> time.seconds.replace("%seconds%", "$seconds")
        }
    }
}
