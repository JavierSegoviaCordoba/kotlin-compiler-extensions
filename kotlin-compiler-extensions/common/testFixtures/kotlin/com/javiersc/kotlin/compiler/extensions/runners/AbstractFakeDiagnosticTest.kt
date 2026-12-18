package com.javiersc.kotlin.compiler.extensions.runners

import com.javiersc.kotlin.compiler.extensions.FakeComponentRegistrar
import org.jetbrains.kotlin.compiler.plugin.devkit.runners.DevKitJvmDiagnosticTest
import org.jetbrains.kotlin.compiler.plugin.devkit.services.configurePlugin

public open class AbstractFakeDiagnosticTest :
    DevKitJvmDiagnosticTest({ configurePlugin(FakeComponentRegistrar()) })
