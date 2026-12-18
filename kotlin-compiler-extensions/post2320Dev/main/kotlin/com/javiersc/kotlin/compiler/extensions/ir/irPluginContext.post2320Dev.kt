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
): Collection<IrSimpleFunctionSymbol> =
    if (fromFile != null) finderForSource(fromFile).findFunctions(callableId)
    else finderForBuiltins().findFunctions(callableId)

@PublishedApi
internal actual fun IrPluginContext.findClassSymbol(
    fromFile: IrFile?,
    classId: ClassId,
): IrClassSymbol? =
    if (fromFile != null) finderForSource(fromFile).findClass(classId)
    else finderForBuiltins().findClass(classId)
