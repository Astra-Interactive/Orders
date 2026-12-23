plugins {
    id("org.jetbrains.kotlin.jvm")
    alias(libs.plugins.klibs.rules.gradle.linter)
    id("ru.astrainteractive.gradleplugin.java.version")
}

dependencies {
    implementation(libs.klibs.mikro.core)
    implementation(libs.kotlin.coroutines.core)
}

linter {
    unit(ru.astrainteractive.klibs.rules.core.unit.model.UnitRole.StorageContract())
    rootPackage.set("ru.astrainteractive.astraorders.data.dao")
}
