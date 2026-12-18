package com.javiersc.kotlin.compiler.extensions.ir

import com.javiersc.kotlin.compiler.extensions.core.fqName
import com.javiersc.kotlin.compiler.extensions.core.toName
import com.javiersc.kotlin.compiler.extensions.ir.IrClassExhaustiveKind.AnnotationClass
import com.javiersc.kotlin.compiler.extensions.ir.IrClassExhaustiveKind.Class
import com.javiersc.kotlin.compiler.extensions.ir.IrClassExhaustiveKind.CompanionObject
import com.javiersc.kotlin.compiler.extensions.ir.IrClassExhaustiveKind.DataClass
import com.javiersc.kotlin.compiler.extensions.ir.IrClassExhaustiveKind.DataObject
import com.javiersc.kotlin.compiler.extensions.ir.IrClassExhaustiveKind.EnumClass
import com.javiersc.kotlin.compiler.extensions.ir.IrClassExhaustiveKind.EnumEntry
import com.javiersc.kotlin.compiler.extensions.ir.IrClassExhaustiveKind.ExpectAnnotationClass
import com.javiersc.kotlin.compiler.extensions.ir.IrClassExhaustiveKind.ExpectClass
import com.javiersc.kotlin.compiler.extensions.ir.IrClassExhaustiveKind.ExpectInterface
import com.javiersc.kotlin.compiler.extensions.ir.IrClassExhaustiveKind.FunInterface
import com.javiersc.kotlin.compiler.extensions.ir.IrClassExhaustiveKind.InnerClass
import com.javiersc.kotlin.compiler.extensions.ir.IrClassExhaustiveKind.Interface
import com.javiersc.kotlin.compiler.extensions.ir.IrClassExhaustiveKind.Object
import com.javiersc.kotlin.compiler.extensions.ir.IrClassExhaustiveKind.ValueClass
import com.javiersc.kotlin.compiler.extensions.shared.shouldBe
import com.javiersc.kotlin.compiler.extensions.shared.shouldFail
import org.jetbrains.kotlin.backend.common.extensions.IrPluginContext
import org.jetbrains.kotlin.descriptors.ClassKind
import org.jetbrains.kotlin.ir.IrElement
import org.jetbrains.kotlin.ir.builders.declarations.IrClassBuilder
import org.jetbrains.kotlin.ir.builders.declarations.buildClass
import org.jetbrains.kotlin.ir.declarations.IrAnnotationContainer
import org.jetbrains.kotlin.ir.declarations.IrClass
import org.jetbrains.kotlin.ir.declarations.IrSimpleFunction
import org.jetbrains.kotlin.ir.expressions.IrGetObjectValue
import org.jetbrains.kotlin.ir.expressions.IrGetValue
import org.jetbrains.kotlin.ir.util.defaultType

context(context: IrPluginContext)
internal fun checkIrClasses(testFile: IrTestFile) {
    checkIrClassExhaustiveKinds(testFile)

    val level: IrClass = testFile.irClass("Level")
    val greeter: IrClass = testFile.irClass("Greeter")
    val id: IrClass = testFile.irClass("Id")
    level.enumEntry(Level.High)?.name shouldBe "High".toName()
    level.enumEntry(Level.Low)?.name shouldBe "Low".toName()
    greeter.enumEntry(Level.High) shouldBe null

    val idContainer: IrAnnotationContainer = id
    val greeterContainer: IrAnnotationContainer = greeter
    idContainer.hasAnnotation<JvmInline>() shouldBe true
    greeterContainer.hasAnnotation<JvmInline>() shouldBe false
    id.hasAnnotation<JvmInline>() shouldBe true
    greeter.hasAnnotation<JvmInline>() shouldBe false
    testFile.file.hasAnnotation<JvmInline>() shouldBe false
    val idElement: IrElement = id
    idElement.hasAnnotation<JvmInline>() shouldBe true
    val marked: IrElement = testFile.function("marked")
    marked.hasAnnotation(playgroundClassId("Marker").asSingleFqName()) shouldBe true
    marked.hasAnnotation(fqName<JvmInline>()) shouldBe false
    string("text").hasAnnotation(fqName<JvmInline>()) shouldBe false

    val greeterElement: IrElement = greeter
    greeterElement.contextParameters.isEmpty() shouldBe true
    val greet: IrElement = testFile.function("greet")
    greet.contextParameters.single().name shouldBe "prefix".toName()
    shouldFail<NotImplementedError> { string("text").contextParameters }

    val map: IrSimpleFunction = testFile.memberFunction("Greeter", "map")
    val mapElement: IrElement = map
    mapElement.typeParameters.single().name shouldBe "R".toName()
    mapElement.typeParameterSymbols shouldBe listOf(map.typeParameters.single().symbol)
    shouldFail<IllegalStateException> { string("text").typeParameters }
    shouldFail<IllegalStateException> { string("text").typeParameterSymbols }

    val singleton: IrClass = testFile.irClass("Singleton")
    val singletonValue: IrGetObjectValue = singleton.toIrGetObjectValue()
    singletonValue.symbol shouldBe singleton.symbol
    singletonValue.type shouldBe singleton.defaultType

    val greeterValue: IrGetValue = greeter.toIrGetValue()
    greeterValue.symbol shouldBe greeter.thisReceiver?.symbol
    greeterValue.type shouldBe greeter.defaultType
    shouldFail<IllegalStateException> { syntheticClass().toIrGetValue() }
}

context(context: IrPluginContext)
private fun checkIrClassExhaustiveKinds(testFile: IrTestFile) {
    val kinds: List<Pair<IrClass, IrClassExhaustiveKind>> =
        listOf(
            syntheticClass() to Class,
            syntheticClass(ClassKind.INTERFACE) to Interface,
            syntheticClass(ClassKind.ENUM_CLASS) to EnumClass,
            syntheticClass(ClassKind.ENUM_ENTRY) to EnumEntry,
            syntheticClass(ClassKind.ANNOTATION_CLASS) to AnnotationClass,
            syntheticClass(ClassKind.OBJECT) to Object,
            syntheticClass(ClassKind.OBJECT) { isCompanion = true } to CompanionObject,
            syntheticClass { isInner = true } to InnerClass,
            syntheticClass { isData = true } to DataClass,
            syntheticClass(ClassKind.OBJECT) { isData = true } to DataObject,
            syntheticClass { isValue = true } to ValueClass,
            syntheticClass { isExpect = true } to ExpectClass,
            syntheticClass(ClassKind.INTERFACE) { isExpect = true } to ExpectInterface,
            syntheticClass(ClassKind.ANNOTATION_CLASS) { isExpect = true } to ExpectAnnotationClass,
            syntheticClass(ClassKind.INTERFACE) { isFun = true } to FunInterface,
        )
    kinds.map { (irClass, _) -> irClass.exhaustiveKind } shouldBe kinds.map { (_, kind) -> kind }
    kinds.map { (_, kind) -> kind } shouldBe IrClassExhaustiveKind.entries
    ExpectAnnotationClass.toString() shouldBe "expect annotation class"
    FunInterface.toString() shouldBe "fun interface"
    Class.toString() shouldBe "class"

    testFile.irClass("Greeter").exhaustiveKind shouldBe Class
    testFile.irClass("Level").exhaustiveKind shouldBe EnumClass
    testFile.irClass("Singleton").exhaustiveKind shouldBe Object
    testFile.irClass("Id").exhaustiveKind shouldBe ValueClass
    testFile.irClass("Marker").exhaustiveKind shouldBe AnnotationClass
}

context(context: IrPluginContext)
internal fun syntheticClass(
    kind: ClassKind = ClassKind.CLASS,
    builder: IrClassBuilder.() -> Unit = {},
): IrClass =
    context.irFactory.buildClass {
        this.name = "Synthetic".toName()
        this.kind = kind
        builder()
    }
