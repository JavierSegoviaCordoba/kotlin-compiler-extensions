@file:Suppress("NOTHING_TO_INLINE")

package com.javiersc.kotlin.compiler.extensions.ir

import org.jetbrains.kotlin.ir.expressions.IrConst
import org.jetbrains.kotlin.ir.expressions.IrExpression
import org.jetbrains.kotlin.ir.expressions.impl.IrConstImpl
import org.jetbrains.kotlin.ir.types.IrType
import org.jetbrains.kotlin.ir.util.SYNTHETIC_OFFSET
import org.jetbrains.kotlin.ir.util.defaultValueForType

public inline fun IrExpression.toIrConst(
    irType: IrType = type,
    startOffset: Int = SYNTHETIC_OFFSET,
    endOffset: Int = SYNTHETIC_OFFSET,
): IrConst =
    IrConstImpl.defaultValueForType(
        startOffset = startOffset,
        endOffset = endOffset,
        type = irType,
    )

public inline fun IrExpression?.toIrConstOrNull(
    irType: IrType? = this?.type,
    startOffset: Int = SYNTHETIC_OFFSET,
    endOffset: Int = SYNTHETIC_OFFSET,
): IrConst? =
    if (this != null && irType != null) {
        runCatching { toIrConst(irType = irType, startOffset = startOffset, endOffset = endOffset) }
            .getOrNull()
    } else {
        null
    }
