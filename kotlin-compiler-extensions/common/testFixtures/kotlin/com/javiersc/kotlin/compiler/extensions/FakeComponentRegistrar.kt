package com.javiersc.kotlin.compiler.extensions

import com.javiersc.kotlin.compiler.extensions.fir.FakeFirExtensionRegistrar
import com.javiersc.kotlin.compiler.extensions.ir.FakeIrExtension
import org.jetbrains.kotlin.backend.common.extensions.IrGenerationExtension
import org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar
import org.jetbrains.kotlin.compiler.plugin.devkit.DevKitComponentRegistrar
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.fir.extensions.FirExtensionRegistrarAdapter

internal class FakeComponentRegistrar : DevKitComponentRegistrar {

    override fun CompilerPluginRegistrar.ExtensionStorage.registerExtensions(
        configuration: CompilerConfiguration
    ) {
        FirExtensionRegistrarAdapter.registerExtension(FakeFirExtensionRegistrar())
        IrGenerationExtension.registerExtension(FakeIrExtension())
    }
}
