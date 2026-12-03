plugins {
    kotlin("jvm") version "2.3.0"
}

group = "dev.rudii14"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

tasks {
    wrapper {
        gradleVersion = "8.8"
    }

    register("genKtFiles") {
        group = "code generation"
        description = ""

        // Read command-line arguments with default fallbacks
        val year = project.findProperty("year")?.toString() ?: "2026"
        val day = project.findProperty("day")?.toString()?.padStart(2, '0') ?: "01"

        val ktTemplateFile = file("templates/SolutionV1.kt.template")
        val packageName = "dev.rudii14.aoc.y$year"

        val ktOutputDir = file("src/main/kotlin/${packageName.replace('.', '/')}")
        val ktOutputFile = file("$ktOutputDir/Day$day.kt")
        val inputFileNames = listOf("day$day.in", "day${day}_test.in")
        val inputBaseDir = file("src/main/resources/input/y$year")

        // Declare inputs and outputs so Gradle supports up-to-date checks
        inputs.file(ktTemplateFile)
        inputs.property("packageName", packageName)
        outputs.file(ktOutputFile)
        val inputFiles = inputFileNames.map { file("$inputBaseDir/$it") }

        doLast {
            if (!ktTemplateFile.exists()) {
                throw GradleException("Template not found at: ${ktTemplateFile.absolutePath}")
            }
            if (ktOutputFile.exists()) {
                throw GradleException("File already exists: ${ktOutputFile.absolutePath}")
            }

            ktOutputDir.mkdirs()
            inputBaseDir.mkdirs()

            val content = ktTemplateFile.readText()
                .replace("{{PACKAGE_NAME}}", packageName)
                .replace("{{TEST_FILE}}", inputFileNames[0])
                .replace("{{INPUT_FILE}}", inputFileNames[1])

            inputFiles.forEach { targetFile ->
                if (targetFile.createNewFile()) {
                    println("Created empty file: ${targetFile.path}")
                } else {
                    println("Skipped (already exists): ${targetFile.path}")
                }
            }

            ktOutputFile.writeText(content)
            println("Successfully generated: ${ktOutputFile.path}")
        }
    }
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
    implementation("org.jetbrains.kotlin:kotlin-reflect:2.0.0")
    implementation("io.ktor:ktor-client-core:3.3.2")
    implementation("io.ktor:ktor-client-cio:3.3.2")
    implementation("org.apache.commons:commons-math3:3.6.1")
    implementation("com.google.ortools:ortools-java:9.14.6206")
}
