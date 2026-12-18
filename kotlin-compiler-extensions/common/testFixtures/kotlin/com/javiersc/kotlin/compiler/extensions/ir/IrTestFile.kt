package com.javiersc.kotlin.compiler.extensions.ir

import com.javiersc.kotlin.compiler.extensions.core.toName
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.UNDEFINED_OFFSET
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrFile
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.expressions.IrConst
import org.jetbrains.kotlin.ir.expressions.impl.IrConstImpl
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.FqName

internal val playground: FqName = FqName("com.javiersc.kotlin.compiler.extensions.playground")

internal fun playgroundClassId(name: String): ClassId = ClassId(playground, name.toName())

internal fun playgroundCallableId(name: String): CallableId = CallableId(playground, name.toName())

/** The same entries as the `Level` enum of `ir-extensions.kt`. */
internal enum class Level {
    Low,
    High,
}

/** The declarations of `ir-extensions.kt`, found with the IR extensions themselves. */
internal class IrTestFile(val file: IrFile) {

    context(context: IrPluginContext)
    fun irClass(name: String): IrClass = file.firstIrClass(playgroundClassId(name))

    context(context: IrPluginContext)
    fun function(name: String): IrSimpleFunction =
        file.firstIrSimpleFunction(playgroundCallableId(name))

    context(context: IrPluginContext)
    fun memberFunction(className: String, name: String): IrSimpleFunction =
        irClass(className).declarations.filterIsInstance<IrSimpleFunction>().first {
            "${it.name}" == name
        }
}

context(context: IrPluginContext)
internal fun string(value: String): IrConst =
    IrConstImpl.string(UNDEFINED_OFFSET, UNDEFINED_OFFSET, context.irBuiltIns.stringType, value)

context(context: IrPluginContext)
internal fun int(value: Int): IrConst =
    IrConstImpl.int(UNDEFINED_OFFSET, UNDEFINED_OFFSET, context.irBuiltIns.intType, value)
