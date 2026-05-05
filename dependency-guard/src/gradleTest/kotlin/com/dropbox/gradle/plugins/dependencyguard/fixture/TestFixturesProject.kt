package com.dropbox.gradle.plugins.dependencyguard.fixture

import com.dropbox.gradle.plugins.dependencyguard.util.createDirectories
import com.dropbox.gradle.plugins.dependencyguard.util.writeText
import java.nio.file.Path

class TestFixturesProject(
    private val projectType: ProjectType,
) : AbstractProject() {

    enum class ProjectType {
        ANDROID,
        JAVA,
    }

    init {
        projectDir.resolve("gradle.properties").writeText(
            """
            org.gradle.jvmargs=-Dfile.encoding=UTF-8
            android.useAndroidX=true
            android.experimental.enableTestFixturesKotlinSupport=true
            """.trimIndent()
        )

        projectDir.resolve("settings.gradle").writeText(
            """
            pluginManagement {
              repositories {
                google()
                gradlePluginPortal()
                mavenCentral()
              }
            }

            dependencyResolutionManagement {
              repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
              repositories {
                google()
                mavenCentral()
              }
            }

            rootProject.name = 'project-under-test'
            include ':consumer'
            include ':fixture-lib'
            """.trimIndent()
        )

        createFixtureLibrary()
        createConsumer()
    }

    private fun createFixtureLibrary() {
        val fixtureLib = projectDir.resolve("fixture-lib").createDirectories()
        when (projectType) {
            ProjectType.ANDROID -> fixtureLib.createAndroidFixtureLibrary()
            ProjectType.JAVA -> fixtureLib.createJavaFixtureLibrary()
        }
    }

    private fun createConsumer() {
        val consumer = projectDir.resolve("consumer").createDirectories()
        when (projectType) {
            ProjectType.ANDROID -> consumer.createAndroidConsumer()
            ProjectType.JAVA -> consumer.createJavaConsumer()
        }
    }

    private fun Path.createJavaFixtureLibrary() {
        resolve("build.gradle").writeText(
            """
            plugins {
              id 'java-library'
              id 'java-test-fixtures'
            }

            group = 'com.example'
            version = '1.0'
            """.trimIndent()
        )

        resolve("src/testFixtures/java/com/example/FixtureValue.java").writeJavaSource(
            """
            package com.example;

            public final class FixtureValue {
              public static final String VALUE = "fixture";
            }
            """.trimIndent()
        )
    }

    private fun Path.createJavaConsumer() {
        resolve("build.gradle").writeText(
            """
            plugins {
              id 'java-library'
              id 'com.dropbox.dependency-guard'
            }

            dependencies {
              implementation(testFixtures(project(':fixture-lib')))
            }

            dependencyGuard {
              configuration('compileClasspath') {
                modules = true
                allowedDependencyFilter = { dependency ->
                  if (dependency.name == ':fixture-lib' &&
                      dependency.isTestFixture()) {
                    return false
                  }
                  return true
                }
              }
            }
            """.trimIndent()
        )
    }

    private fun Path.createAndroidFixtureLibrary() {
        resolve("build.gradle").writeText(
            """
            buildscript {
              repositories {
                google()
                mavenCentral()
              }
              dependencies {
                classpath 'org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.10'
              }
            }

            plugins {
              id 'com.android.library' version '8.13.2'
            }

            apply plugin: 'org.jetbrains.kotlin.android'

            group = 'com.example'
            version = '1.0'

            android {
              namespace 'com.example.fixturelib'
              compileSdk 36

              defaultConfig {
                minSdk 23
              }

              testFixtures {
                enable = true
              }
            }
            """.trimIndent()
        )

        resolve("src/main/AndroidManifest.xml").writeXml(
            """
            <manifest />
            """.trimIndent()
        )
        resolve("src/testFixtures/kotlin/com/example/FixtureValue.kt").writeSource(
            """
            package com.example

            object FixtureValue {
              const val VALUE = "fixture"
            }
            """.trimIndent()
        )
    }

    private fun Path.createAndroidConsumer() {
        resolve("build.gradle").writeText(
            """
            buildscript {
              repositories {
                google()
                mavenCentral()
              }
              dependencies {
                classpath 'org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.10'
              }
            }

            plugins {
              id 'com.android.library' version '8.13.2'
              id 'com.dropbox.dependency-guard'
            }

            android {
              namespace 'com.example.consumer'
              compileSdk 36

              defaultConfig {
                minSdk 23
              }
            }

            dependencies {
              implementation(testFixtures(project(':fixture-lib')))
            }

            dependencyGuard {
              configuration('debugCompileClasspath') {
                modules = true
                allowedDependencyFilter = { dependency ->
                  if (dependency.name == ':fixture-lib' &&
                      dependency.isTestFixture()) {
                    return false
                  }
                  return true
                }
              }
            }
            """.trimIndent()
        )

        resolve("src/main/AndroidManifest.xml").writeXml(
            """
            <manifest />
            """.trimIndent()
        )
    }

    private fun Path.writeJavaSource(content: String) {
        writeSource(content)
    }

    private fun Path.writeSource(content: String) {
        parent.createDirectories()
        writeText(content)
    }

    private fun Path.writeXml(content: String) {
        parent.createDirectories()
        writeText(content)
    }
}
