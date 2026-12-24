import dev.detekt.gradle.extensions.DetektExtension
import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

plugins {
    // Both declared here, or a subproject asking for the other one is told the
    // plugin is already on the classpath with an unknown version.
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.binary.compatibility)
    alias(libs.plugins.kover)
    alias(libs.plugins.kotlinter) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.roborazzi) apply false
}

// Applied here rather than per module, so a module added later starts checked.
subprojects {
    apply(plugin = "org.jmailen.kotlinter")
    apply(plugin = "dev.detekt")

    // The pre-commit hook's tasks. Neither plugin has a per-file entry point,
    // so these take the staged list and keep this module's own files; `check`
    // still runs the whole-project tasks. NUL-separated, through a file,
    // because a comma is legal in a filename, and a list that resolves to
    // nothing is an empty source set, which runs green.
    val mine = providers.gradleProperty("stagedList").map { path ->
        rootProject.file(path).readText()
            .split('\u0000')
            .filter { it.isNotBlank() }
            .map { rootProject.file(it) }
            .filter { it.exists() && it.startsWith(projectDir) }
    }.orElse(emptyList())

    tasks.register<org.jmailen.gradle.kotlinter.tasks.LintTask>("lintStaged") {
        ktlintClasspath.from(configurations.named("ktlint"))
        source(mine)
    }

    tasks.register<dev.detekt.gradle.Detekt>("detektStaged") {
        detektClasspath.from(configurations.named("detekt"))
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        buildUponDefaultConfig.set(true)
        source(mine)
    }

    extensions.configure<DetektExtension> {
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        // The shipped defaults stay in force under the file above, which says
        // only where this project differs. Without this, every rule that file
        // does not mention is switched off.
        buildUponDefaultConfig.set(true)
        parallel.set(true)
    }
}

// A task rather than configuration-time work, so the build never rewrites git
// config behind you.
tasks.register("installGitHooks") {
    group = "verification"
    description = "Points git at .githooks, so the pre-commit style check runs."
    notCompatibleWithConfigurationCache("Writes git config, which is not a build output.")
    // Captured here: in the action, `user.dir` is wherever gradlew was launched
    // from, so `-p` would write the setting into whichever repo the shell is in.
    val here = layout.projectDirectory.asFile
    doLast {
        // ProcessBuilder rather than the exec providers: those capture the
        // project, which a task action may not hold.
        val run = ProcessBuilder("git", "config", "core.hooksPath", ".githooks")
            .directory(here)
            .redirectErrorStream(true)
            .start()
        val said = run.inputStream.bufferedReader().readText().trim()
        check(run.waitFor() == 0) { "git config failed: $said" }
        logger.lifecycle("git hooks installed: .githooks/pre-commit runs on commit")
        logger.lifecycle("This is per clone, shared by every worktree, and it takes")
        logger.lifecycle("precedence over a global core.hooksPath and over .git/hooks.")
    }
}

apiValidation {
    // The sample is not part of the published surface.
    ignoredProjects.add("sample")
    // Holders the Compose compiler generates for a file's composable lambdas.
    // Public in bytecode, unreachable from source, and their getters are named
    // by a hash that moves with every edit to the lambda. A new file with a
    // composable lambda adds one more here.
    ignoredClasses.addAll(
        listOf("ColorControlsKt", "ColorPickerKt", "ColorShowcaseKt", "HexFieldKt").map {
            "com.devddagnet.colorpicker.lib.ComposableSingletons\$$it"
        },
    )
}

// A second report, aggregating the library, filtered to the one package that has
// no excuse. Kover 0.9 has no per-rule filters, so a package-scoped gate and a
// whole-library gate cannot live in the same report: the module keeps the 90%
// line gate, and the 100% one lives here.
dependencies {
    kover(project(":color-picker"))
}

kover {
    reports {
        // Inside `total`, not beside it: filters set on `reports` itself are
        // defaults that the aggregated report does not pick up, and the gate then
        // measures the whole library and reads as a failure of the rule rather
        // than of the configuration.
        total {
            filters {
                includes {
                    classes("com.devddagnet.colorpicker.lib.HsvColor*", "com.devddagnet.colorpicker.lib.ThumbTrack*")
                }
            }

            verify {
                rule("The color maths and the track geometry are covered completely") {
                    // `HsvColor` and `ThumbTrack` are plain arithmetic on values they are handed, so
                    // nothing in it needs a window to test. An inline stdlib call
                    // brings its own branches into the count; when one does, the
                    // fix is a test of the behaviour that needs that input, or a
                    // narrower bound, never a test written to the counter.
                    bound {
                        minValue = 100
                        coverageUnits = CoverageUnit.LINE
                    }
                    bound {
                        minValue = 100
                        coverageUnits = CoverageUnit.BRANCH
                    }
                }
            }
        }
    }
}
