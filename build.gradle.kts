import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSetContainer

plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidKmpLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false

    alias(libs.plugins.koinCompiler) apply false
}

/*
 * Flat source-set layout for every Kotlin module (plain Gradle, no extra tooling):
 *
 *   src/            common code            test/            common tests
 *   src@android/    Android code           test@android/    Android host tests
 *   src@ios/        iOS code               test@ios/        iOS tests
 *   src@jvm/ ...    any other target       resources/, resources@<target>/
 *
 * `<target>` is the Kotlin source-set name without its "Main"/"Test" suffix
 * (android, ios, jvm, js, wasmJs, web, ...). Compose resources live in `composeResources/`.
 */
fun layoutDirs(sourceSetName: String): Pair<String, String>? {
    val (kind, target) = when {
        sourceSetName == "main" -> "src" to ""
        sourceSetName == "test" -> "test" to ""
        sourceSetName.endsWith("Main") -> "src" to sourceSetName.removeSuffix("Main")
        sourceSetName.endsWith("HostTest") -> "test" to sourceSetName.removeSuffix("HostTest")
        sourceSetName.endsWith("DeviceTest") -> "test" to sourceSetName.removeSuffix("Test")
        sourceSetName.endsWith("Test") -> "test" to sourceSetName.removeSuffix("Test")
        else -> return null
    }
    val suffix = if (target.isEmpty() || target == "common") "" else "@$target"
    val resources = if (kind == "src") "resources" else "test-resources"
    return "$kind$suffix" to "$resources$suffix"
}

subprojects {
    val applyLayout = Action<Plugin<*>> {
        extensions.getByType<KotlinSourceSetContainer>().sourceSets.configureEach {
            val (code, res) = layoutDirs(name) ?: return@configureEach
            kotlin.setSrcDirs(listOf(code))
            resources.setSrcDirs(listOf(res))
        }
    }
    plugins.withId("org.jetbrains.kotlin.multiplatform", applyLayout)
    plugins.withId("org.jetbrains.kotlin.jvm", applyLayout)
}
