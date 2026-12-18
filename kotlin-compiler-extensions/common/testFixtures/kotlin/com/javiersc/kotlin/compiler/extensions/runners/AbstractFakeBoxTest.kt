package com.javiersc.kotlin.compiler.extensions.runners

import com.javiersc.kotlin.compiler.extensions.FakeComponentRegistrar
import org.jetbrains.kotlin.compiler.plugin.devkit.runners.DevKitJvmBoxTest
import org.jetbrains.kotlin.compiler.plugin.devkit.services.configurePlugin

public open class AbstractFakeBoxTest :
    DevKitJvmBoxTest({ configurePlugin(FakeComponentRegistrar()) })
