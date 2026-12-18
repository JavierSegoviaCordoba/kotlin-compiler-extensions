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
                dependencies {
                    implementation(gradleKotlinDsl())
                    implementation(hubdle.jetbrains.kotlin.gradle.plugin)
                }
            }
        }
    }
}

// `ProjectBuilder` injects classes into the `java.lang` package, which the JDK doesn't open.
tasks.named<Test>("integrationTest").configure {
    jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED")
}
