import org.jetbrains.kotlin.compiler.plugin.devkit.BetaAndRc
import org.jetbrains.kotlin.gradle.internal.config.LanguageFeature

hubdle {
    config {
        analysis()
        binaryCompatibilityValidator()
        documentation { //
            api()
        }
        explicitApi()
        languageSettings { //
            enableLanguageFeatures(LanguageFeature.ContextParameters)
            experimentalContracts()
        }
        publishing()
    }

    kotlin {
        compilerLibrary {
            generatedClassesPackage("com.javiersc.kotlin.compiler.extensions")
            generateTests()
            cliVersions("2.2.0", betaAndRc = BetaAndRc.NONE)
            versionHierarchy {
                splitDev(2, 5)
                splitDev(2, 3, 20)
                splitDev(2, 2, 20)
            }

            main { //
                dependencies { //
                    api(hubdle.javiersc.kotlin.stdlib)
                }
            }
        }
    }
}

val compilerExtensionsTestsDir: Provider<Directory> =
    layout.buildDirectory.dir("compiler-extensions-tests")
val firTxtFile: Provider<RegularFile> = compilerExtensionsTestsDir.map { it.file("fir.txt") }
val irTxtFile: Provider<RegularFile> = compilerExtensionsTestsDir.map { it.file("ir.txt") }

val checkCompilerExtensionsAreCalled: TaskProvider<Task> =
    tasks.register("checkCompilerExtensionsAreCalled") {
        description = "Checks that the compiler extensions are called during the tests."
        inputs.files(compilerExtensionsTestsDir, firTxtFile, irTxtFile)
        doLast {
            check(firTxtFile.get().asFile.isFile) {
                "Fir file does not exist: ${firTxtFile.get().asFile}"
            }
            check(irTxtFile.get().asFile.isFile) {
                "Ir file does not exist: ${irTxtFile.get().asFile}"
            }
        }
    }

tasks.withType<Test>().configureEach {
    val testsDir: File = compilerExtensionsTestsDir.get().asFile
    systemProperty("compiler.extensions.tests.dir", testsDir.absolutePath)
    doFirst { testsDir.deleteRecursively() }
    finalizedBy(checkCompilerExtensionsAreCalled)
}

tasks.named("check").configure { dependsOn(checkCompilerExtensionsAreCalled) }
