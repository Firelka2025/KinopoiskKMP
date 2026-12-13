pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositories { google(); mavenCentral() }
}
rootProject.name = "KinopoiskKMP"
include(":androidApp", ":desktopApp", ":shared")
include(":core:domain", ":core:network", ":core:db")
include(":features:main", ":features:detail", ":features:favorites")
include(":core:ui")
