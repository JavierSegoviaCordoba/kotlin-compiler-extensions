package com.javiersc.kotlin.compiler.extensions.ir

import com.javiersc.kotlin.compiler.extensions.shared.shouldBe
import com.javiersc.kotlin.compiler.extensions.shared.shouldFail
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.IrElement
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrProperty
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.expressions.IrCall
import org.jetbrains.kotlin.ir.types.IrSimpleType
import org.jetbrains.kotlin.ir.types.IrType
import org.jetbrains.kotlin.ir.types.IrTypeArgument
import org.jetbrains.kotlin.ir.types.IrTypeProjection
import org.jetbrains.kotlin.ir.util.defaultType
import org.jetbrains.kotlin.ir.util.dumpKotlinLike
import org.jetbrains.kotlin.types.Variance

context(context: IrPluginContext)
internal fun checkIrTypes(testFile: IrTestFile) {
    val stringType: IrType = context.irBuiltIns.stringType
    val types: List<IrType?> = listOf(stringType, null)
    types.dumpKotlinLike() shouldBe "${stringType.dumpKotlinLike()}\nnull"

    val greeter: IrClass = testFile.irClass("Greeter")
    val copyright: IrElement = testFile.function("copyright")
    val text: IrElement = testFile.function("copyright").parameters.single()
    val name: IrElement = greeter.declarations.filterIsInstance<IrProperty>().single()
    val call: IrElement = testFile.function("calls").treeNode.filterIrIsInstance<IrCall>().first()
    copyright.irType shouldBe stringType
    (greeter as IrElement).irType shouldBe greeter.defaultType
    text.irType shouldBe stringType
    name.irType shouldBe stringType
    call.irType shouldBe (call as IrCall).type
    shouldFail<IllegalStateException> { string("text").irType }

    val map: IrSimpleFunction = testFile.memberFunction("Greeter", "map")
    val r: IrType = map.returnType
    r.substituteOrSelf(substitutionMap = null) shouldBe r
    r.substituteOrSelf(original = map, transformed = map) shouldBe r
    stringType.substituteOrSelf(original = map, transformed = map) shouldBe stringType

    val list: IrSimpleType = irType<List<*>>() as IrSimpleType
    val arguments: List<IrTypeArgument> = list.arguments
    val e: IrTypeArgument = arguments.single()
    e.type shouldBe (e as IrTypeProjection).type
    e.irType shouldBe e.type
    arguments.dumpKotlinLike() shouldBe e.type.dumpKotlinLike()
    listOf<IrTypeArgument?>(null).dumpKotlinLike() shouldBe "null"

    val projection: IrTypeProjection = stringType.toIrTypeProjection()
    projection.variance shouldBe Variance.INVARIANT
    projection.type shouldBe stringType
    stringType.toIrTypeProjection(Variance.OUT_VARIANCE).variance shouldBe Variance.OUT_VARIANCE
    stringType.toIrTypeProjectionOrNull()?.type shouldBe stringType
    val simpleType: IrSimpleType = stringType as IrSimpleType
    simpleType.toIrTypeProjection(Variance.IN_VARIANCE).variance shouldBe Variance.IN_VARIANCE
    simpleType.toIrTypeProjection().variance shouldBe Variance.INVARIANT
}
