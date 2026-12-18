package com.javiersc.kotlin.compiler.extensions.ir

import com.javiersc.kotlin.compiler.extensions.core.classId
import com.javiersc.kotlin.compiler.extensions.core.toCallableId
import com.javiersc.kotlin.compiler.extensions.shared.shouldBe
import com.javiersc.kotlin.compiler.extensions.shared.shouldFail
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrFile
import org.jetbrains.kotlin.ir.symbols.IrSimpleFunctionSymbol
import org.jetbrains.kotlin.ir.types.classFqName
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.FqName

context(context: IrPluginContext)
internal fun checkIrLookups(testFile: IrTestFile) {
    checkIrClassLookups(testFile.file)
    checkIrFunctionLookups(testFile.file)

    irType<Regex>().classFqName shouldBe FqName("kotlin.text.Regex")
    testFile.file.irType<Regex>().classFqName shouldBe FqName("kotlin.text.Regex")
}

context(context: IrPluginContext)
private fun checkIrClassLookups(file: IrFile) {
    val greeterId: ClassId = playgroundClassId("Greeter")
    val greeter: IrClass = file.firstIrClass(greeterId)
    greeter.name.asString() shouldBe "Greeter"
    file.firstIrClassOrNull(greeterId) shouldBe greeter
    file.firstIrClassSymbol(greeterId) shouldBe greeter.symbol
    file.firstIrClassSymbolOrNull(greeterId) shouldBe greeter.symbol

    val missing: ClassId = playgroundClassId("Missing")
    file.firstIrClassOrNull(missing) shouldBe null
    file.firstIrClassSymbolOrNull(missing) shouldBe null
    shouldFail<NullPointerException> { file.firstIrClass(missing) }
    shouldFail<NullPointerException> { file.firstIrClassSymbol(missing) }

    val regexId: ClassId = classId<Regex>()
    val regex: IrClass = firstIrClass(regexId)
    regex.name.asString() shouldBe "Regex"
    firstIrClassOrNull(regexId) shouldBe regex
    firstIrClassSymbol(regexId) shouldBe regex.symbol
    firstIrClassSymbolOrNull(regexId) shouldBe regex.symbol
    firstIrClassOrNull(missing) shouldBe null
    firstIrClassSymbolOrNull(missing) shouldBe null
}

context(context: IrPluginContext)
private fun checkIrFunctionLookups(file: IrFile) {
    val copyrightId: CallableId = playgroundCallableId("copyright")
    val copyright: IrSimpleFunctionSymbol = file.firstIrSimpleFunctionSymbol(copyrightId)
    copyright.owner.name.asString() shouldBe "copyright"
    file.firstIrSimpleFunctionSymbolOrNull(copyrightId) shouldBe copyright
    file.firstIrFunctionSymbol(copyrightId) shouldBe copyright
    file.firstIrFunctionSymbolOrNull(copyrightId) shouldBe copyright
    file.firstIrSimpleFunction(copyrightId) shouldBe copyright.owner
    file.firstIrSimpleFunctionOrNull(copyrightId) shouldBe copyright.owner
    file.firstIrFunction(copyrightId) shouldBe copyright.owner
    file.firstIrFunctionOrNull(copyrightId) shouldBe copyright.owner

    val missing: CallableId = playgroundCallableId("missing")
    file.firstIrSimpleFunctionSymbolOrNull(missing) shouldBe null
    file.firstIrFunctionSymbolOrNull(missing) shouldBe null
    file.firstIrSimpleFunctionOrNull(missing) shouldBe null
    file.firstIrFunctionOrNull(missing) shouldBe null

    val repeatId: CallableId = "kotlin.text.repeat".toCallableId()
    val repeat: IrSimpleFunctionSymbol = firstIrSimpleFunctionSymbol(repeatId)
    repeat.owner.name.asString() shouldBe "repeat"
    firstIrSimpleFunctionSymbolOrNull(repeatId) shouldBe repeat
    firstIrFunctionSymbol(repeatId) shouldBe repeat
    firstIrFunctionSymbolOrNull(repeatId) shouldBe repeat
    firstIrSimpleFunction(repeatId) shouldBe repeat.owner
    firstIrSimpleFunctionOrNull(repeatId) shouldBe repeat.owner
    firstIrFunction(repeatId) shouldBe repeat.owner
    firstIrFunctionOrNull(repeatId) shouldBe repeat.owner
    firstIrSimpleFunctionOrNull(missing) shouldBe null
    firstIrFunctionOrNull(missing) shouldBe null
    firstIrSimpleFunctionSymbolOrNull(missing) shouldBe null
    firstIrFunctionSymbolOrNull(missing) shouldBe null
}
