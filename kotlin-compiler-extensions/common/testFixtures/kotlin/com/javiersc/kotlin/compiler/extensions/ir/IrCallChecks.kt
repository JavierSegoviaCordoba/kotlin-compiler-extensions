package com.javiersc.kotlin.compiler.extensions.ir

import com.javiersc.kotlin.compiler.extensions.core.fqName
import com.javiersc.kotlin.compiler.extensions.core.toName
import com.javiersc.kotlin.compiler.extensions.shared.shouldBe
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.IrElement
import org.jetbrains.kotlin.ir.declarations.IrValueParameter
import org.jetbrains.kotlin.ir.expressions.IrCall
import org.jetbrains.kotlin.ir.expressions.IrConst
import org.jetbrains.kotlin.ir.expressions.IrConstructorCall
import org.jetbrains.kotlin.ir.expressions.IrFunctionAccessExpression
import org.jetbrains.kotlin.ir.expressions.IrFunctionExpression
import org.jetbrains.kotlin.ir.util.constructedClass

context(context: IrPluginContext)
internal fun checkIrCalls(testFile: IrTestFile) {
    val calls: List<IrCall> = testFile.function("calls").treeNode.filterIrIsInstance<IrCall>()
    fun call(name: String): IrCall = calls.first { call -> "${call.name}" == name }

    val greet: IrCall = call("greet")
    greet.argumentsMap().values.toList() shouldBe greet.symbol.owner.parameters
    greet.dispatchReceiverArgument shouldBe null
    greet.contextParameterArguments shouldBe listOf(greet.arguments[0])
    (greet.extensionReceiverArgument as IrConst).value shouldBe "Ho"
    greet.regularArguments.map { argument -> (argument as IrConst).value } shouldBe listOf(2)
    greet.callableId shouldBe playgroundCallableId("greet")
    greet.packageFqName shouldBe playground
    greet.name shouldBe "greet".toName()
    greet.annotations.isEmpty() shouldBe true
    val greetAccess: IrFunctionAccessExpression = greet
    greetAccess.extensionReceiverIndex shouldBe 1
    greetAccess.extensionReceiverArgument shouldBe greet.arguments[1]

    val map: IrCall = call("map")
    (map.dispatchReceiverArgument is IrConstructorCall) shouldBe true
    map.extensionReceiverArgument shouldBe null
    map.contextParameterArguments.isEmpty() shouldBe true
    val mapAccess: IrFunctionAccessExpression = map
    mapAccess.extensionReceiverIndex shouldBe -1
    mapAccess.extensionReceiverArgument shouldBe null
    val transform = map.regularArguments.single() as IrFunctionExpression
    transform.irReturn shouldBe transform.function.irReturn
    (transform.irReturn?.returnTargetSymbol) shouldBe transform.function.symbol

    val marked: IrCall = call("marked")
    marked.annotations.map { annotation -> annotation.symbol.owner.constructedClass.name } shouldBe
        listOf("Marker".toName())
    val markedElement: IrElement = marked
    markedElement.hasAnnotation(playgroundClassId("Marker").asSingleFqName()) shouldBe true
    markedElement.hasAnnotation(fqName<JvmInline>()) shouldBe false
    marked.regularArguments.isEmpty() shouldBe true
    marked.argumentsMap().isEmpty() shouldBe true
    marked.symbol.owner.parameters.map(IrValueParameter::name).isEmpty() shouldBe true
}
