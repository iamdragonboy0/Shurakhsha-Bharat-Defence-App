pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google(); mavenCentral() } }
rootProject.name = "ShurakhshaBharatDefence"
include(":app", ":domain", ":data")

// On CI, repeat build errors as annotations so they can be read from the run page.
if (System.getenv("GITHUB_ACTIONS") == "true") {
    gradle.taskGraph.whenReady {
        allTasks.forEach { task ->
            task.logging.addStandardErrorListener { text ->
                if (text.startsWith("e: ")) println("::error::" + text.toString().trim())
            }
        }
    }
    gradle.buildFinished {
        var cause: Throwable? = failure
        while (cause != null) {
            println("::error::" + cause.message.orEmpty().replace("\n", "%0A").take(900))
            cause = cause.cause
        }
    }
}
