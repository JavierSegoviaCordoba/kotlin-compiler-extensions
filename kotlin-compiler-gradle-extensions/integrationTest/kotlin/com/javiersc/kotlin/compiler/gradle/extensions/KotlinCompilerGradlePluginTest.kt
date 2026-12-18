package com.javiersc.kotlin.compiler.gradle.extensions

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.DependencyHandlerScope
import org.gradle.kotlin.dsl.getByType
import org.gradle.testfixtures.ProjectBuilder
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinCompilation
import org.jetbrains.kotlin.gradle.plugin.SubpluginArtifact
import org.jetbrains.kotlin.gradle.plugin.SubpluginOption

internal class KotlinCompilerGradlePluginTest {

    private val projectDir: File = createTempDirectory("kotlin-compiler-gradle-plugin").toFile()

    private val project: Project = ProjectBuilder.builder().withProjectDir(projectDir).build()

    private val compilerClasspath: Configuration
        get() = project.configurations.getByName("compilerClasspath")

    @AfterTest
    fun deleteProjectDir() {
        projectDir.deleteRecursively()
    }

    @Test
    fun `the compiler classpath excludes the Kotlin artifacts`() {
        FakeCompilerGradlePlugin.apply(project)

        val excludedGroups: List<String?> = compilerClasspath.excludeRules.map { it.group }
        assertEquals(
            listOf("org.jetbrains", "org.jetbrains.kotlin", "org.jetbrains.kotlinx"),
            excludedGroups,
        )
        assertTrue(compilerClasspath.dependencies.isEmpty())
    }

    @Test
    fun `a compiler classpath dependency comes from a string, a dependency or a provider`() {
        FakeCompilerGradlePlugin.apply(project)

        val dependencies = DependencyHandlerScope.of(project.dependencies)
        with(FakeCompilerGradlePlugin) {
            dependencies.compilerClasspath("com.example:string:1.0.0")
            dependencies.compilerClasspath(
                project.dependencies.create("com.example:dependency:2.0.0")
            )
            dependencies.compilerClasspath(project.provider { "com.example:provider:3.0.0" })
        }

        val coordinates: List<String> =
            compilerClasspath.dependencies.map { "${it.group}:${it.name}:${it.version}" }
        val expected: List<String> =
            listOf(
                "com.example:string:1.0.0",
                "com.example:dependency:2.0.0",
                "com.example:provider:3.0.0",
            )
        assertEquals(expected, coordinates)
    }

    @Test
    fun `an unsupported compiler classpath dependency fails`() {
        FakeCompilerGradlePlugin.apply(project)

        val dependencies = DependencyHandlerScope.of(project.dependencies)
        val exception: IllegalStateException =
            assertFailsWith<IllegalStateException> {
                with(FakeCompilerGradlePlugin) { dependencies.compilerClasspath(42) }
            }
        assertEquals("The type of 42 is not supported: class kotlin.Int", exception.message)
    }

    @Test
    fun `a multiplatform project passes the existing compiler classpath files with -Xplugin`() {
        project.pluginManager.apply("org.jetbrains.kotlin.multiplatform")
        FakeCompilerGradlePlugin.apply(project)
        val first: File = projectDir.resolve("first.jar").apply(File::createNewFile)
        val second: File = projectDir.resolve("second.jar").apply(File::createNewFile)
        val missing: File = projectDir.resolve("missing.jar")
        project.dependencies.add("compilerClasspath", project.files(first, missing, second))

        val kotlin: KotlinMultiplatformExtension = project.extensions.getByType()
        val xplugin = "-Xplugin=${first.absolutePath},${second.absolutePath}"
        assertEquals(listOf(xplugin), kotlin.compilerOptions.freeCompilerArgs.get())
    }

    @Test
    fun `a project without the multiplatform plugin gets no compiler arguments`() {
        project.pluginManager.apply("org.jetbrains.kotlin.jvm")
        FakeCompilerGradlePlugin.apply(project)

        assertTrue(project.extensions.findByType(KotlinMultiplatformExtension::class.java) == null)
        assertTrue(compilerClasspath.dependencies.isEmpty())
    }
}

private object FakeCompilerGradlePlugin : KotlinCompilerGradlePlugin {

    override fun applyToCompilation(
        kotlinCompilation: KotlinCompilation<*>
    ): Provider<List<SubpluginOption>> = kotlinCompilation.project.provider { emptyList() }

    override fun getCompilerPluginId(): String = "com.javiersc.kotlin.compiler.fake"

    override fun getPluginArtifact(): SubpluginArtifact =
        SubpluginArtifact(groupId = "com.javiersc.kotlin", artifactId = "fake")

    override fun isApplicable(kotlinCompilation: KotlinCompilation<*>): Boolean = true
}
