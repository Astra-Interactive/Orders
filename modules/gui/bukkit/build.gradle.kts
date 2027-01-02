plugins {
    id("org.jetbrains.kotlin.jvm")
    alias(libs.plugins.klibs.rules.gradle.linter)
    id("ru.astrainteractive.gradleplugin.java.version")
}

dependencies {
    compileOnly(libs.minecraft.itemsadder)
    compileOnly(libs.minecraft.paper.api)
    implementation(libs.klibs.kstorage)
    implementation(libs.klibs.mikro.core)
    implementation(libs.kotlin.coroutines.core)
    implementation(libs.minecraft.astralibs.command)
    implementation(libs.minecraft.astralibs.core)
    implementation(libs.minecraft.astralibs.bukkit.core)
    implementation(libs.minecraft.astralibs.menu.bukkit)
    implementation(projects.modules.core)
    implementation(projects.modules.data.dao)
    implementation(projects.modules.itemSearch)
    implementation(projects.modules.gui.api)
    implementation(projects.modules.order.api)
}

linter {
    unit(ru.astrainteractive.klibs.rules.core.unit.model.UnitRole.Platform())
    rootPackage.set("ru.astrainteractive.astraorders.gui.bukkit")
    extensionKinds.add("slot")
}
