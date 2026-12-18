package com.javiersc.kotlin.compiler.extensions.ir

import com.javiersc.kotlin.compiler.extensions.core.toName
import com.javiersc.kotlin.compiler.extensions.shared.shouldBe
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.builders.irBlockBody
import org.jetbrains.kotlin.ir.builders.irReturn
import org.jetbrains.kotlin.ir.builders.irString
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrConstructor
import org.jetbrains.kotlin.ir.declarations.IrDeclaration
import org.jetbrains.kotlin.ir.declarations.IrField
import org.jetbrains.kotlin.ir.declarations.IrProperty
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.declarations.IrVariable
import org.jetbrains.kotlin.ir.expressions.IrExpression
import org.jetbrains.kotlin.ir.expressions.IrStatementOrigin
import org.jetbrains.kotlin.ir.types.typeWith
import org.jetbrains.kotlin.ir.util.defaultType
import org.jetbrains.kotlin.ir.util.primaryConstructor

/** The box test runs the code that these bodies, built with the IR extensions, return. */
context(context: IrPluginContext)
internal fun replaceIrBodies(testFile: IrTestFile) {
    testFile.function("irText").returns { string("text") }
    testFile.function("irCopiedReturn").apply {
        body = createIrBlockBody(statements = listOf(copyIrReturn(string("copied"))))
    }
    testFile.function("irBuilt").apply {
        body = DeclarationIrBuilder(this).irBlockBody { +irReturn(irString("built")) }
    }
    replaceIrVariableBody(testFile.function("irVariable"))
    replaceIrCallBodies(testFile)

    val level: IrClass = testFile.irClass("Level")
    testFile.function("irLevel").returns {
        level.defaultType.toIrGetEnumValue(checkNotNull(level.enumEntry(Level.High)))
    }
    testFile.function("irSingleton").returns { testFile.irClass("Singleton").toIrGetObjectValue() }
    testFile.memberFunction("Greeter", "self").apply { returns { toIrGetValue() } }
    replaceIrLambdaBody(testFile.function("irLambda"))

    val counter: IrClass = testFile.irClass("Counter")
    val initial: IrField =
        checkNotNull(counter.declarations.filterIsInstance<IrProperty>().single().backingField)
    initial.initializer = createExpressionBody(expression = int(42))
}

context(context: IrPluginContext)
private fun replaceIrVariableBody(function: IrSimpleFunction) {
    val variable: IrVariable =
        context.irBuiltIns.stringType.createIrVariable(
            name = "variable".toName(),
            parent = function,
        ) {
            initializer = string("variable")
        }
    function.body = createIrBlockBody {
        statements += variable
        statements += function.irReturnOf(variable.toIrGetValue())
    }
}

context(context: IrPluginContext)
private fun replaceIrCallBodies(testFile: IrTestFile) {
    val copyright: IrSimpleFunction = testFile.function("copyright")
    testFile.function("irDelegated").apply {
        returns { copyright.toIrCall { arguments[0] = parameters[0].toIrGetValue() } }
    }

    var blockCalls = 0
    val copyrightDeclaration: IrDeclaration = copyright
    testFile.function("irDeclared").apply {
        returns {
            copyrightDeclaration.toIrFunctionAccessExpression {
                blockCalls++
                arguments[0] = parameters[0].toIrExpression()
            }
        }
    }
    blockCalls shouldBe 1

    val constructor: IrConstructor = checkNotNull(testFile.irClass("Greeter").primaryConstructor)
    testFile.function("irGreeter").returns {
        constructor.toIrFunctionAccessExpression {
            blockCalls++
            arguments[0] = string("greeter")
        }
    }
    blockCalls shouldBe 2
    testFile.function("irConstructed").returns {
        constructor.toIrConstructorCall { arguments[0] = string("constructed") }
    }

    val stringType = context.irBuiltIns.stringType
    val box: IrClass = testFile.irClass("Box")
    testFile.function("irBoxed").returns {
        checkNotNull(box.primaryConstructor).toIrConstructorCall(type = box.typeWith(stringType)) {
            typeArguments[0] = stringType
            arguments[0] = string("boxed")
        }
    }
}

context(context: IrPluginContext)
private fun replaceIrLambdaBody(function: IrSimpleFunction) {
    val stringType = context.irBuiltIns.stringType
    val lambda: IrSimpleFunction =
        createLambdaIrSimpleFunction(returnType = stringType) {
            parent = function
            returns { string("lambda") }
        }
    function.returns {
        createIrFunctionExpression(
            type = context.irBuiltIns.functionN(0).typeWith(stringType),
            function = lambda,
            origin = IrStatementOrigin.LAMBDA,
        )
    }
}

context(context: IrPluginContext)
private fun IrSimpleFunction.returns(value: () -> IrExpression) {
    body = createIrBlockBody(statements = listOf(irReturnOf(value())))
}

context(context: IrPluginContext)
private fun IrSimpleFunction.irReturnOf(value: IrExpression) =
    createIrReturn(
        type = context.irBuiltIns.nothingType,
        returnTargetSymbol = symbol,
        value = value,
    )
