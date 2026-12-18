package com.javiersc.kotlin.compiler.extensions.ir

import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.declarations.IrFile
import org.jetbrains.kotlin.ir.symbols.IrClassSymbol
import org.jetbrains.kotlin.ir.symbols.IrSimpleFunctionSymbol
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.ClassId

@PublishedApi
internal expect fun IrPluginContext.findFunctionSymbols(
    fromFile: IrFile?,
    callableId: CallableId,
): Collection<IrSimpleFunctionSymbol>

@PublishedApi
internal expect fun IrPluginContext.findClassSymbol(
    fromFile: IrFile?,
    classId: ClassId,
): IrClassSymbol?
