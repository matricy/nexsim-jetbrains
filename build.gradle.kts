plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.4.0"
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "dev.nexsim"
version = providers.gradleProperty("pluginVersion").orElse("0.2.0").get()

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        intellijIdea("2026.2")
        bundledPlugin("org.jetbrains.plugins.textmate")
    }
}

intellijPlatform {
    buildSearchableOptions = false

    pluginConfiguration {
        id = "dev.nexsim.vhdl"
        name = "Nexsim VHDL"
        version = project.version.toString()
        changeNotes = """
            See the <a href="https://github.com/matricy/nexsim-releases/releases/tag/v${project.version}">v${project.version} release notes</a>.
        """.trimIndent()

        vendor {
            name = "Nexsim"
            url = "https://nexsim.dev"
        }

        ideaVersion {
            sinceBuild = "262"
            untilBuild = provider { null }
        }
    }

    publishing {
        token = providers.environmentVariable("JETBRAINS_PUBLISH_TOKEN")
    }
}
