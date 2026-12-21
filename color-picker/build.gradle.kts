import kotlinx.kover.gradle.plugin.dsl.CoverageUnit

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.dokka)
    alias(libs.plugins.kover)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.roborazzi)
    `maven-publish`
}

android {
    namespace = "com.devddagnet.colorpicker.lib"
    compileSdk = 37

    defaultConfig {
        // Compose's own floor. Lowering it fails the manifest merge against
        // foundation rather than failing at runtime.
        minSdk = 23

        // AGP 9 defaults this to the module's own `compileSdk`, so leaving it out
        // tells every consumer to compile against 37 because this build happens
        // to. Nothing in the library needs more than the floor AndroidX sets, and
        // that floor is AndroidX's to state.
        aarMetadata {
            minCompileSdk = 30
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true

            all {
                // Robolectric reaches jdk.internal.access to set up the
                // application state, which java.base exports to nobody. Without
                // this every Robolectric test dies before it runs, with
                // "Failed to interact with raw FileDescriptor internals;
                // perhaps JRE has changed?", which names neither the module nor
                // the flag.
                it.jvmArgs("--add-exports=java.base/jdk.internal.access=ALL-UNNAMED")
                // ReadmeMediaCapture renders the README's frames only when this is
                // true: the command in docs/media/make-adaptive-gif.py sets it.
                it.systemProperty(
                    "colorpicker.readmeMedia",
                    providers.gradleProperty("colorpicker.readmeMedia").getOrElse("false"),
                )
            }
        }
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    val composeBom = platform(libs.androidx.compose.bom)
    api(composeBom)
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.foundation)
    // The sheet's title and buttons are Material 3 text and buttons, themed by
    // the host's MaterialTheme.
    api(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(composeBom)
    testImplementation(libs.junit)
    testImplementation(libs.assertj)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
}

roborazzi {
    // Beside the tests that write them, so a golden is reviewed in the same diff
    // as the change that moved it.
    outputDir.set(file("src/test/screenshots"))
}

kover {
    reports {
        filters {
            excludes {
                // Previews are a design aid run by the IDE; the four the goldens
                // capture are proven by the screenshot check, not by this count.
                annotatedBy("androidx.compose.ui.tooling.preview.Preview")
            }
        }
        verify {
            rule("The library overall") {
                // 90 where it measures 93.4. The uncovered lines are the paths
                // that need a real input device or a real hinge, which
                // Robolectric cannot supply. The color maths and the track
                // geometry are gated separately, at 100%, from the root build file.
                bound {
                    minValue = 90
                    coverageUnits = CoverageUnit.LINE
                }
                // 65 against a measured 70.6. Low because the Compose compiler
                // adds a skip check per parameter and a mask per default argument
                // to every composable, and those branches count here though no
                // caller-facing behaviour sits behind them. The bound is there so
                // new conditional code cannot arrive at zero, not as a target.
                bound {
                    minValue = 65
                    coverageUnits = CoverageUnit.BRANCH
                }
            }
        }
    }
}

dokka {
    // The name a reader sees at the top of the page, which is the artifact rather
    // than the Gradle path.
    moduleName.set("compose-color-picker")

    dokkaSourceSets.configureEach {
        // Fourteen source sets reach Dokka under AGP 9, one per Android source
        // set, and `main`, `debug` and `release` share every source root, which
        // Dokka refuses outright. `main` is the one that holds the published API,
        // and documenting the test and variant sets would be wrong anyway.
        suppress.set(name != "main")

        // Every link in the docs points at the tag, not at a branch: a page
        // published for 0.1.0 has to keep pointing at the code it documented
        // after `main` has moved on. The workflow passes the tag in; locally it
        // falls back to the trunk, where a stale link costs nothing.
        val ref = providers.gradleProperty("dokkaSourceRef").orElse("main")
        sourceLink {
            localDirectory.set(file("src/main/kotlin"))
            remoteUrl("https://github.com/damson/compose-color-picker/blob/${ref.get()}/color-picker/src/main/kotlin")
            remoteLineSuffix.set("#L")
        }

        // Android and Compose types resolve to their own documentation instead of
        // rendering as bare names.
        externalDocumentationLinks.register("androidx") {
            url("https://developer.android.com/reference/kotlin/")
            packageListUrl("https://developer.android.com/reference/kotlin/androidx/package-list")
        }
    }
}

publishing {
    publications {
        register<MavenPublication>("release") {
            groupId = "com.devddagnet"
            artifactId = "color-picker"
            version = providers.gradleProperty("VERSION_NAME").get()
            afterEvaluate { from(components["release"]) }

            // Without this block the POM carries coordinates and dependencies
            // and nothing else, so a consumer's licence report lists this
            // artifact as unknown rather than as Apache 2.0, and Maven Central
            // rejects it outright. It is also the only place a resolved
            // artifact can say where it came from.
            pom {
                name.set("compose-color-picker")
                description.set(
                    "A Compose color picker whose pieces are public: a saturation and value " +
                        "area, hue and opacity sliders, and an adaptive sheet that seats them.",
                )
                url.set("https://github.com/damson/compose-color-picker")
                licenses {
                    license {
                        name.set("The Apache License, Version 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                    }
                }
                developers {
                    developer {
                        id.set("damson")
                        url.set("https://github.com/damson")
                    }
                }
                scm {
                    url.set("https://github.com/damson/compose-color-picker")
                    connection.set("scm:git:https://github.com/damson/compose-color-picker.git")
                    developerConnection.set(
                        "scm:git:ssh://git@github.com/damson/compose-color-picker.git",
                    )
                }
            }
        }
    }
}

