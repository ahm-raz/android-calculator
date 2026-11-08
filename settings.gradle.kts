pluginManagement {
    repositories {
        google()
        maven("https://repo1.maven.org/maven2")   // Maven Central, direct address
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven("https://repo1.maven.org/maven2")
    }
}

rootProject.name = "Calculator"
include(":app")
