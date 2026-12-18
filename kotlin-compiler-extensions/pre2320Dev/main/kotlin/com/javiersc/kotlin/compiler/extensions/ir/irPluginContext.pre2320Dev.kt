package com.javiersc.kotlin.compiler.extensions.ir

import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.declarations.IrFile
import org.jetbrains.kotlin.ir.symbols.IrClassSymbol
import org.jetbrains.kotlin.ir.symbols.IrSimpleFunctionSymbol
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.ClassId

@PublishedApi
internal actual fun IrPluginContext.findFunctionSymbols(
    fromFile: IrFile?,
    callableId: CallableId,
): Collection<IrSimpleFunctionSymbol> = referenceFunctions(callableId)

@PublishedApi
internal actual fun IrPluginContext.findClassSymbol(
    fromFile: IrFile?,
    classId: ClassId,
): IrClassSymbol? = referenceClass(classId)
