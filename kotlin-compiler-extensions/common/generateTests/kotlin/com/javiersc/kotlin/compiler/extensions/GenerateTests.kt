package com.javiersc.kotlin.compiler.extensions

import com.javiersc.kotlin.compiler.extensions.runners.AbstractFakeBoxTest
import com.javiersc.kotlin.compiler.extensions.runners.AbstractFakeDiagnosticTest
import org.jetbrains.kotlin.compiler.plugin.devkit.generateDevKitTestsWithJUnit5

public fun main(): Unit = generateDevKitTestsWithJUnit5 {
    testClass<AbstractFakeDiagnosticTest> { model("diagnostics") }
    testClass<AbstractFakeBoxTest> { model("box") }
}
