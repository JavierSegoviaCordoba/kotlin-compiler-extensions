package com.javiersc.kotlin.compiler.extensions.ir

import com.javiersc.kotlin.compiler.extensions.core.toName
import com.javiersc.kotlin.compiler.extensions.shared.shouldBe
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.descriptors.DescriptorVisibilities
import org.jetbrains.kotlin.ir.declarations.IrDeclarationOrigin
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.declarations.IrValueParameter
import org.jetbrains.kotlin.ir.expressions.IrGetValue
import org.jetbrains.kotlin.ir.expressions.IrReturn
import org.jetbrains.kotlin.ir.util.SYNTHETIC_OFFSET
import org.jetbrains.kotlin.name.SpecialNames

context(context: IrPluginContext)
internal fun checkIrFunctions(testFile: IrTestFile) {
    checkIrParameters(testFile)
    checkIrFunctionBuilders()

    val self: IrSimpleFunction = testFile.memberFunction("Greeter", "self")
    val dispatchReceiver: IrValueParameter? = self.dispatchReceiverParameter
    val selfValue: IrGetValue = self.toIrGetValue()
    selfValue.symbol shouldBe dispatchReceiver?.symbol
    selfValue.type shouldBe dispatchReceiver?.type
    selfValue.origin shouldBe null

    val copyright: IrSimpleFunction = testFile.function("copyright")
    val text: IrValueParameter = copyright.parameters.single()
    copyright.toIrGetValue(symbol = text.symbol).type shouldBe context.irBuiltIns.stringType

    (copyright.irReturn?.returnTargetSymbol) shouldBe copyright.symbol
    testFile.function("irText").irReturn shouldBe null
    val copied: IrReturn = copyright.copyIrReturn(string("copied"))
    copied.returnTargetSymbol shouldBe copyright.symbol
    copied.type shouldBe copyright.returnType
    copied.startOffset shouldBe SYNTHETIC_OFFSET
}

context(context: IrPluginContext)
private fun checkIrParameters(testFile: IrTestFile) {
    val greet: IrSimpleFunction = testFile.function("greet")
    greet.dispatchReceiver shouldBe null
    greet.contextParameters.map(IrValueParameter::name) shouldBe listOf("prefix".toName())
    greet.extensionReceiver?.isExtensionReceiver shouldBe true
    greet.regularParameters.map(IrValueParameter::name) shouldBe listOf("times".toName())
    greet.parameters.map(IrValueParameter::isContextParameter) shouldBe listOf(true, false, false)
    greet.parameters.map(IrValueParameter::isRegular) shouldBe listOf(false, false, true)

    val map: IrSimpleFunction = testFile.memberFunction("Greeter", "map")
    map.dispatchReceiver?.isDispatchReceiver shouldBe true
    map.extensionReceiver shouldBe null
    map.contextParameters.isEmpty() shouldBe true
    map.regularParameters.map(IrValueParameter::name) shouldBe listOf("transform".toName())

    val times: IrValueParameter = greet.regularParameters.single()
    val timesValue: IrGetValue = times.toIrGetValue()
    timesValue.symbol shouldBe times.symbol
    timesValue.type shouldBe context.irBuiltIns.intType
}

context(context: IrPluginContext)
private fun checkIrFunctionBuilders() {
    var isFunctionApplied = false
    val getter: IrSimpleFunction =
        createGetterIrSimpleFunction(
            name = "size".toName(),
            builder = { returnType = context.irBuiltIns.intType },
            function = { isFunctionApplied = true },
        )
    getter.name.asString() shouldBe "<get-size>"
    getter.origin shouldBe IrDeclarationOrigin.DEFAULT_PROPERTY_ACCESSOR
    getter.visibility shouldBe DescriptorVisibilities.LOCAL
    getter.isInline shouldBe true
    getter.returnType shouldBe context.irBuiltIns.intType
    isFunctionApplied shouldBe true
    createGetterIrSimpleFunction("size".toName()).name shouldBe getter.name
    createDefaultPropertyAccessor("<set-size>").name.asString() shouldBe "<set-size>"

    val lambda: IrSimpleFunction = createLambdaIrSimpleFunction()
    lambda.name shouldBe SpecialNames.ANONYMOUS
    lambda.origin shouldBe IrDeclarationOrigin.LOCAL_FUNCTION_FOR_LAMBDA
    lambda.visibility shouldBe DescriptorVisibilities.LOCAL
    lambda.returnType shouldBe context.irBuiltIns.nothingType
    lambda.isInline shouldBe false
    lambda.isSuspend shouldBe false
    lambda.isFakeOverride shouldBe false

    val fakeOverride: IrSimpleFunction =
        createLambdaIrSimpleFunction(
            origin = IrDeclarationOrigin.FAKE_OVERRIDE,
            name = "fake".toName(),
            returnType = context.irBuiltIns.stringType,
            isInline = true,
        ) {
            visibility = DescriptorVisibilities.PRIVATE
        }
    fakeOverride.isFakeOverride shouldBe true
    fakeOverride.name shouldBe "fake".toName()
    fakeOverride.isInline shouldBe true
    fakeOverride.visibility shouldBe DescriptorVisibilities.PRIVATE
}
