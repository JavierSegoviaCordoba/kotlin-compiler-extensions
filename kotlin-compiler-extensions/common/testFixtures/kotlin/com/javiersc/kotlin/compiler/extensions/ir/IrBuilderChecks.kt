package com.javiersc.kotlin.compiler.extensions.ir

import com.javiersc.kotlin.compiler.extensions.core.toName
import com.javiersc.kotlin.compiler.extensions.shared.shouldBe
import com.javiersc.kotlin.compiler.extensions.shared.shouldFail
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.descriptors.DescriptorVisibilities
import org.jetbrains.kotlin.ir.IrElement
import org.jetbrains.kotlin.ir.UNDEFINED_OFFSET
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrConstructor
import org.jetbrains.kotlin.ir.declarations.IrDeclaration
import org.jetbrains.kotlin.ir.declarations.IrDeclarationOrigin
import org.jetbrains.kotlin.ir.declarations.IrField
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.declarations.IrValueParameter
import org.jetbrains.kotlin.ir.declarations.IrVariable
import org.jetbrains.kotlin.ir.expressions.IrBlockBody
import org.jetbrains.kotlin.ir.expressions.IrCall
import org.jetbrains.kotlin.ir.expressions.IrConst
import org.jetbrains.kotlin.ir.expressions.IrConstructorCall
import org.jetbrains.kotlin.ir.expressions.IrExpression
import org.jetbrains.kotlin.ir.expressions.IrFunctionExpression
import org.jetbrains.kotlin.ir.expressions.IrGetValue
import org.jetbrains.kotlin.ir.expressions.IrReturn
import org.jetbrains.kotlin.ir.expressions.IrStatementOrigin
import org.jetbrains.kotlin.ir.types.IrSimpleType
import org.jetbrains.kotlin.ir.types.IrType
import org.jetbrains.kotlin.ir.util.SYNTHETIC_OFFSET
import org.jetbrains.kotlin.ir.util.defaultType
import org.jetbrains.kotlin.ir.util.dump
import org.jetbrains.kotlin.ir.util.dumpKotlinLike
import org.jetbrains.kotlin.ir.util.primaryConstructor

context(context: IrPluginContext)
internal fun checkIrBuilders(testFile: IrTestFile) {
    checkIrBodies()
    checkIrFields(testFile)
    checkIrValues(testFile)
    checkIrConsts()
    checkIrCasts()
    checkIrCallBuilders(testFile)

    val copyright: IrSimpleFunction = testFile.function("copyright")
    DeclarationIrBuilder(copyright.symbol).scope.scopeOwnerSymbol shouldBe copyright.symbol
    DeclarationIrBuilder(copyright).scope.scopeOwnerSymbol shouldBe copyright.symbol

    val elements: List<IrElement> = listOf(string("a"), int(1))
    elements.dump() shouldBe elements.joinToString("\n") { element -> element.dump() }
    elements.dumpKotlinLike() shouldBe
        elements.joinToString("\n") { element -> element.dumpKotlinLike() }
}

context(context: IrPluginContext)
private fun checkIrBodies() {
    val empty: IrBlockBody = createIrBlockBody()
    empty.statements.isEmpty() shouldBe true
    empty.startOffset shouldBe UNDEFINED_OFFSET
    createIrBlockBody(startOffset = 1, endOffset = 2).endOffset shouldBe 2
    val text: IrConst = string("text")
    createIrBlockBody { statements += text }.statements shouldBe listOf(text)
    createIrBlockBody(statements = listOf(text)).statements shouldBe listOf(text)
    createExpressionBody(expression = text).expression shouldBe text
    createExpressionBody(startOffset = 1, endOffset = 2, expression = text).endOffset shouldBe 2
}

context(context: IrPluginContext)
private fun checkIrFields(testFile: IrTestFile) {
    val field: IrField = createIrField(name = "field".toName(), type = context.irBuiltIns.intType)
    field.name shouldBe "field".toName()
    field.type shouldBe context.irBuiltIns.intType
    field.visibility shouldBe DescriptorVisibilities.LOCAL
    field.origin shouldBe IrDeclarationOrigin.DEFINED
    field.isFinal shouldBe true
    field.isStatic shouldBe false
    field.isExternal shouldBe false

    val text: IrValueParameter = testFile.function("copyright").parameters.single()
    val textField: IrField = text.toIrField { isFinal = false }
    textField.name shouldBe text.name
    textField.type shouldBe text.type
    textField.isFinal shouldBe false
    val staticField: IrField =
        text.toIrField(
            name = "static".toName(),
            visibility = DescriptorVisibilities.PRIVATE,
            isStatic = true,
        )
    staticField.name shouldBe "static".toName()
    staticField.visibility shouldBe DescriptorVisibilities.PRIVATE
    staticField.isStatic shouldBe true
}

context(context: IrPluginContext)
private fun checkIrValues(testFile: IrTestFile) {
    val text: IrValueParameter = testFile.function("copyright").parameters.single()
    val textValue: IrGetValue = createIrGetValue(type = text.type, symbol = text.symbol)
    textValue.symbol shouldBe text.symbol
    textValue.origin shouldBe null
    var isApplied = false
    val variableValue: IrGetValue =
        createIrGetValue(
            type = text.type,
            symbol = text.symbol,
            origin = IrStatementOrigin.GET_LOCAL_PROPERTY,
            block = { isApplied = true },
        )
    variableValue.origin shouldBe IrStatementOrigin.GET_LOCAL_PROPERTY
    isApplied shouldBe true

    val stringType: IrType = context.irBuiltIns.stringType
    val variable: IrVariable = stringType.createIrVariable(name = "variable".toName())
    variable.type shouldBe stringType
    variable.isVar shouldBe false
    variable.origin shouldBe IrDeclarationOrigin.DEFINED
    variable.toIrGetValue().symbol shouldBe variable.symbol
    val lateinitVariable: IrVariable =
        createIrVariable(
            name = "lateinit".toName(),
            type = stringType,
            isVar = true,
            isLateinit = true,
        )
    lateinitVariable.isVar shouldBe true
    lateinitVariable.isLateinit shouldBe true
    lateinitVariable.toIrGetValue().type shouldBe stringType
    val defaultVariable: IrVariable = createIrVariable(name = "default".toName(), type = stringType)
    defaultVariable.isVar shouldBe false
    defaultVariable.isLateinit shouldBe false
    defaultVariable.isConst shouldBe false

    val function: IrSimpleFunction = createLambdaIrSimpleFunction(returnType = stringType)
    val functionType: IrType = context.irBuiltIns.anyType
    val expression: IrFunctionExpression =
        createIrFunctionExpression(
            type = functionType,
            function = function,
            origin = IrStatementOrigin.LAMBDA,
        )
    expression.function shouldBe function
    expression.origin shouldBe IrStatementOrigin.LAMBDA
    expression.irReturn shouldBe null

    val returned: IrReturn =
        createIrReturn(
            type = context.irBuiltIns.nothingType,
            returnTargetSymbol = function.symbol,
            value = string("returned"),
        )
    returned.returnTargetSymbol shouldBe function.symbol
    createIrReturn(
            startOffset = 1,
            type = context.irBuiltIns.nothingType,
            returnTargetSymbol = function.symbol,
            value = string("returned"),
        ) {
            value = string("changed")
        }
        .let { changed -> (changed.value as IrConst).value shouldBe "changed" }
}

context(context: IrPluginContext)
private fun checkIrConsts() {
    val five: IrExpression = int(5)
    five.toIrConst().value shouldBe 0
    five.toIrConst().startOffset shouldBe SYNTHETIC_OFFSET
    five.toIrConst(irType = context.irBuiltIns.booleanType).value shouldBe false
    five.toIrConstOrNull()?.value shouldBe 0
    five.toIrConstOrNull(irType = null) shouldBe null
    val missing: IrExpression? = null
    missing.toIrConstOrNull() shouldBe null
    string("text").toIrConstOrNull()?.value shouldBe null
}

context(context: IrPluginContext)
private fun checkIrCasts() {
    val text: IrElement = string("text")
    text.asIr<IrConst>() shouldBe text
    text.asIrOrNull<IrConst>() shouldBe text
    text.asIrOrNull<IrReturn>() shouldBe null
    val nullElement: IrElement? = null
    nullElement.asIrOrNull<IrConst>() shouldBe null

    val stringType: IrType = context.irBuiltIns.stringType
    stringType.asIr<IrSimpleType>() shouldBe stringType
    stringType.asIrOrNull<IrSimpleType>() shouldBe stringType
    val nullType: IrType? = null
    nullType.asIrOrNull<IrSimpleType>() shouldBe null
}

context(context: IrPluginContext)
private fun checkIrCallBuilders(testFile: IrTestFile) {
    val copyright: IrSimpleFunction = testFile.function("copyright")
    val text: IrValueParameter = copyright.parameters.single()
    val call: IrCall = copyright.toIrCall()
    call.symbol shouldBe copyright.symbol
    call.type shouldBe copyright.returnType
    (call.arguments.single() as IrGetValue).symbol shouldBe text.symbol
    (copyright.toIrFunctionAccessExpression() as IrCall).symbol shouldBe copyright.symbol

    val copyrightDeclaration: IrDeclaration = copyright
    (copyrightDeclaration.toIrFunctionAccessExpression() as IrCall).symbol shouldBe copyright.symbol
    (copyrightDeclaration.toIrExpression() as IrCall).symbol shouldBe copyright.symbol
    val textDeclaration: IrDeclaration = text
    (textDeclaration.toIrExpression() as IrGetValue).symbol shouldBe text.symbol
    val variable: IrDeclaration = context.irBuiltIns.stringType.createIrVariable("v".toName())
    (variable.toIrExpression() as IrGetValue).symbol shouldBe (variable as IrVariable).symbol

    val greeter: IrClass = testFile.irClass("Greeter")
    val greeterDeclaration: IrDeclaration = greeter
    shouldFail<NotImplementedError> { greeterDeclaration.toIrExpression() }
    shouldFail<NotImplementedError> { greeterDeclaration.toIrFunctionAccessExpression() }
    shouldFail<NotImplementedError> {
        greeterDeclaration.toIrFunctionAccessExpression(symbol = copyright.symbol)
    }

    val constructor: IrConstructor = checkNotNull(greeter.primaryConstructor)
    val constructorCall: IrConstructorCall = constructor.toIrConstructorCall()
    constructorCall.symbol shouldBe constructor.symbol
    constructorCall.type shouldBe greeter.defaultType
    (constructor.toIrFunctionAccessExpression() as IrConstructorCall).symbol shouldBe
        constructor.symbol

    val boxConstructor: IrConstructor = checkNotNull(testFile.irClass("Box").primaryConstructor)
    val boxCall: IrConstructorCall = boxConstructor.toIrConstructorCall()
    boxCall.typeArguments.size shouldBe 1
    boxCall.constructorTypeArgumentsCount shouldBe 0
    boxConstructor.toIrFunctionAccessExpression().typeArguments.size shouldBe 1
}
