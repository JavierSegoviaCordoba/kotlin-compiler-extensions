hubdle {
    config {
        analysis()
        binaryCompatibilityValidator()
        documentation { //
            api()
        }
        explicitApi()
        languageSettings { //
            experimentalContracts()
        }
        publishing()
        projectConfig()
    }

    kotlin { //
        jvm {
            main { //
                dependencies { //
                    implementation(gradleKotlinDsl())
                    compileOnly(hubdle.jetbrains.kotlin.gradle.plugin)
                }
            }

            integrationTest {
                dependencies { //
                    implementation(hubdle.jetbrains.kotlin.gradle.plugin)
                }
            }
        }
    }

    gradle { //
        library { //
            extendedGradle(false)
        }
    }
}
