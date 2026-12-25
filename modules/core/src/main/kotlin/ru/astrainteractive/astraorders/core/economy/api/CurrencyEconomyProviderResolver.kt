package ru.astrainteractive.astraorders.core.economy.api

import ru.astrainteractive.astralibs.economy.EconomyFacade
import ru.astrainteractive.astraorders.core.economy.model.CurrencyId

interface CurrencyEconomyProviderResolver {
    fun findByCurrencyId(currencyId: CurrencyId): EconomyFacade?

    fun findDefault(): EconomyFacade?
}
