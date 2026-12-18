package com.javiersc.kotlin.compiler.extensions.ir

import com.javiersc.kotlin.compiler.extensions.shared.shouldBe
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrDeclarationOrigin
import org.jetbrains.kotlin.ir.declarations.IrFile
import org.jetbrains.kotlin.ir.declarations.IrFunction
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.expressions.IrCall
import org.jetbrains.kotlin.ir.expressions.IrConst
import org.jetbrains.kotlin.ir.util.dump
import org.jetbrains.kotlin.ir.util.dumpKotlinLike
import org.jetbrains.kotlin.ir.util.render

context(context: IrPluginContext)
internal fun checkIrTreeNodes(testFile: IrTestFile) {
    val file: IrFile = testFile.file
    val tree: IrTreeNode = file.toIrTreeNode()
    tree.value shouldBe file
    file.treeNode.nodeCount shouldBe tree.nodeCount
    tree.dump() shouldBe file.dump()
    tree.dumpKotlinLike() shouldBe file.dumpKotlinLike()
    tree.render() shouldBe file.render()

    val greeter: IrClass = testFile.irClass("Greeter")
    val calls: IrSimpleFunction = testFile.function("calls")
    tree.firstIrOrNull<IrFile>() shouldBe file
    tree.firstIrOrNull<IrClass>() shouldBe file.declarations.filterIsInstance<IrClass>().first()
    tree.firstIrOrNull { function: IrSimpleFunction -> function.name == calls.name } shouldBe calls
    tree.firstIrOrNull { function: IrSimpleFunction -> "${function.name}" == "missing" } shouldBe
        null
    val nodes: List<IrTreeNode> = tree.toList()
    nodes.firstIrOrNull<IrClass>() shouldBe tree.firstIrOrNull<IrClass>()
    nodes.firstIrOrNull { irClass: IrClass -> irClass.name == greeter.name } shouldBe greeter
    nodes.asSequence().firstIrOrNull<IrClass>() shouldBe tree.firstIrOrNull<IrClass>()
    nodes.asSequence().firstIrOrNull { irClass: IrClass -> irClass.name == greeter.name } shouldBe
        greeter
    val functions: List<IrSimpleFunction> = tree.filterIrIsInstance()
    nodes.filterIrIsInstance<IrSimpleFunction>() shouldBe functions
    nodes.asSequence().filterIrIsInstance<IrSimpleFunction>().toList() shouldBe functions
    functions.contains(calls) shouldBe true

    val greet: IrTreeNode = tree.first { node ->
        val call: IrCall? = node.value.asIrOrNull()
        "${call?.symbol?.owner?.name}" == "greet"
    }
    greet.irFile shouldBe file
    greet.lineNumber shouldBe 37
    greet.parentIrClass shouldBe null
    val lambda: IrFunction? = greet.parentIrFunction
    lambda?.origin shouldBe IrDeclarationOrigin.LOCAL_FUNCTION_FOR_LAMBDA
    greet.parentIrDeclaration shouldBe lambda
    greet.parentIrDeclarationWithName shouldBe lambda

    val name: IrTreeNode = tree.first { node -> node.value == greeter.declarations.last() }
    name.parentIrClass shouldBe greeter

    val detached: IrTreeNode = string("detached").treeNode
    detached.firstIrOrNull<IrConst>()?.value shouldBe "detached"
    detached.irFile shouldBe null
    detached.lineNumber shouldBe null
    detached.parentIrClass shouldBe null
    detached.parentIrDeclaration shouldBe null
    detached.parentIrDeclarationWithName shouldBe null
    detached.parentIrFunction shouldBe null
}
