package ru.astrainteractive.astraorders.core.di

import kotlinx.coroutines.CoroutineScope
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers

interface CoroutineModule {
    val ioScope: CoroutineScope
    val mainScope: CoroutineScope
    val unconfinedScope: CoroutineScope
    val dispatchers: KotlinDispatchers
}
