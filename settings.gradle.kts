rootProject.name = "MemeCut"

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

// ---------------------------------------------------------------------------------------------------------------------
// Modules and module selection
//
// Project name -> folder. An optional, gitignored settings.local.properties at the repo root (see
// settings.local.properties.example) narrows the build so a task for one target loads only what it needs:
//   modules=desktopApp          -> only desktopApp plus every module it depends on (read from its build.gradle.kts:
//                                  `project(":name")` and typesafe `projects.camelName` references)
//   no file / empty `modules`   -> every module (fresh clones, CI Android job)
// One run without the file: ./gradlew -Pmemecut.modules=desktopApp ...   (the -P value wins over the file)
// ---------------------------------------------------------------------------------------------------------------------

val allModules = mapOf(
    "shared" to "shared",
    "androidApp" to "androidApp",
    "desktopApp" to "desktopApp",
    "webApp" to "webApp",
)

val localSettingsFile = "settings.local.properties"

fun readRootFile(name: String): String? =
    providers.fileContents(layout.rootDirectory.file(name)).asText.orNull

fun splitModuleList(value: String): List<String> =
    value.split(',', ' ', '\t').map { it.trim().removeSurrounding("\"").removeSurrounding("'") }.filter { it.isNotEmpty() }

// Typesafe project accessor name, as Gradle generates it: `my-module` -> `myModule`.
fun accessorName(module: String): String =
    module.split('-', '_').filter { it.isNotEmpty() }
        .mapIndexed { i, part -> if (i == 0) part else part.replaceFirstChar { it.uppercaseChar() } }
        .joinToString("")

val moduleByAccessor = allModules.keys.associateBy(::accessorName)
val projectPathRef = Regex("""project\(\s*"\s*:([^"]+?)\s*"\s*\)""")
val projectAccessorRef = Regex("""\bprojects\.([A-Za-z][A-Za-z0-9]*)""")

fun projectDependencies(module: String): Set<String> {
    val script = readRootFile("${allModules.getValue(module)}/build.gradle.kts") ?: return emptySet()
    val byPath = projectPathRef.findAll(script).map { it.groupValues[1] }.onEach { dep ->
        require(dep in allModules) { "$module depends on :$dep, which is not registered in settings.gradle.kts" }
    }
    val byAccessor = projectAccessorRef.findAll(script).mapNotNull { moduleByAccessor[it.groupValues[1]] }
    return (byPath + byAccessor).toSet()
}

fun withDependencies(requested: List<String>, source: String): Set<String> {
    val unknown = requested.filter { it !in allModules }
    require(unknown.isEmpty()) {
        "$source: unknown modules: ${unknown.joinToString()} (available: ${allModules.keys.joinToString()})"
    }
    val selected = linkedSetOf<String>()
    val queue = ArrayDeque(requested)
    while (queue.isNotEmpty()) {
        val module = queue.removeFirst()
        if (selected.add(module)) queue += projectDependencies(module) - selected
    }
    return selected
}

val localProperties = readRootFile(localSettingsFile)?.let { text ->
    java.util.Properties().apply { load(java.io.StringReader(text)) }.also { props ->
        val unknownKeys = props.stringPropertyNames() - setOf("modules")
        require(unknownKeys.isEmpty()) { "$localSettingsFile: unknown keys $unknownKeys (allowed: modules)" }
    }
}

val requestedModules: Pair<String, List<String>>? = when {
    providers.gradleProperty("memecut.modules").orNull?.let(::splitModuleList).orEmpty().isNotEmpty() ->
        "-Pmemecut.modules" to splitModuleList(providers.gradleProperty("memecut.modules").get())

    localProperties?.getProperty("modules")?.let(::splitModuleList).orEmpty().isNotEmpty() ->
        "$localSettingsFile modules" to splitModuleList(localProperties!!.getProperty("modules"))

    else -> null
}

val selectedNames: Set<String> =
    requestedModules?.let { (source, names) -> withDependencies(names, source) } ?: allModules.keys

if (selectedNames.size < allModules.size) {
    logger.lifecycle("MemeCut settings: ${requestedModules?.first} -> ${selectedNames.size} of ${allModules.size} modules (${selectedNames.joinToString()})")
}

allModules.filterKeys { it in selectedNames }.forEach { (name, dir) ->
    include(":$name")
    project(":$name").projectDir = file(dir)
}
