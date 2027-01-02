import ru.astrainteractive.klibs.rules.core.unit.model.Checks
import ru.astrainteractive.klibs.rules.core.unit.model.RuleId
import ru.astrainteractive.klibs.rules.core.unit.model.UnitRole

plugins {
    id("org.jetbrains.kotlin.jvm")
    alias(libs.plugins.klibs.rules.gradle.linter)
    id("ru.astrainteractive.gradleplugin.java.version")
}

dependencies {
    compileOnly(libs.minecraft.kyori.api)
    implementation(libs.klibs.kstorage)
    implementation(libs.klibs.mikro.core)
    implementation(libs.kotlin.coroutines.core)
    implementation(libs.minecraft.astralibs.command)
    implementation(libs.minecraft.astralibs.core)
    implementation(projects.modules.core)
    implementation(projects.modules.data.dao)
}

linter {
    unit(
        UnitRole.Api(
            checks = Checks(
                disabled = mapOf(RuleId.USE_CASE_SHAPE to "A use case is composed of use cases with one action each")
            )
        )
    )
    rootPackage.set("ru.astrainteractive.astraorders.order.api")
}
