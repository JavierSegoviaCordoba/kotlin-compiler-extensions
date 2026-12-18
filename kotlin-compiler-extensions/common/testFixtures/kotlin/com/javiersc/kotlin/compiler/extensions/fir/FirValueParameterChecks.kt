package com.javiersc.kotlin.compiler.extensions.fir

import com.javiersc.kotlin.compiler.extensions.shared.shouldBe
import com.javiersc.kotlin.compiler.extensions.shared.shouldFail
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.declarations.FirValueParameter
import org.jetbrains.kotlin.fir.symbols.impl.FirFunctionSymbol
import org.jetbrains.kotlin.fir.types.ConeKotlinType
import org.jetbrains.kotlin.fir.types.FirTypeRef
import org.jetbrains.kotlin.fir.types.classId
import org.jetbrains.kotlin.fir.types.coneType
import org.jetbrains.kotlin.fir.types.impl.FirImplicitTypeRefImplWithoutSource
import org.jetbrains.kotlin.name.Name
import org.jetbrains.kotlin.name.StandardClassIds

context(session: FirSession)
internal fun checkFirValueParameters(file: FirTestFile) {
    fun List<FirValueParameter>.names(): List<String> = map { parameter -> "${parameter.name}" }

    file.repeatText.symbol.valueParameters().names() shouldBe listOf("text", "times")
    file.container.symbol.valueParameters().names() shouldBe listOf("value", "count")
    file.texts.symbol.valueParameters().isEmpty() shouldBe true
    file.text.symbol.valueParameters().isEmpty() shouldBe true

    val function: FirFunctionSymbol<*> = file.repeatText.symbol
    val string: ConeKotlinType = coneKotlinType<String>()
    var blockTypeRef: FirTypeRef? = null
    val fromKey: FirValueParameter =
        string.toValueParameter(FakeKey, function) { typeRef -> blockTypeRef = typeRef }
    fromKey.name shouldBe Name.identifier("String")
    fromKey.origin shouldBe fakeOrigin
    fromKey.returnTypeRef shouldBe blockTypeRef
    fromKey.returnTypeRef.coneType shouldBe string
    fromKey.containingDeclarationSymbol shouldBe function
    fromKey.isVararg shouldBe false
    val fromOrigin: FirValueParameter = string.toValueParameter(otherOrigin, function)
    fromOrigin.origin shouldBe otherOrigin
    val t: ConeKotlinType = file.transform.returnTypeRef.coneType
    shouldFail<IllegalStateException> { t.toValueParameter(FakeKey, function) }

    val stringTypeRef: FirTypeRef = StandardClassIds.String.toFirTypeRef()
    stringTypeRef.toValueParameter(FakeKey, function).origin shouldBe fakeOrigin
    stringTypeRef.toValueParameterOrNull(FakeKey, function)?.origin shouldBe fakeOrigin
    stringTypeRef.toValueParameter(otherOrigin, function).origin shouldBe otherOrigin
    stringTypeRef.toValueParameterOrNull(otherOrigin, function)?.origin shouldBe otherOrigin
    stringTypeRef.toValueParameter(otherOrigin, function).returnTypeRef.coneType.classId shouldBe
        StandardClassIds.String

    val implicit: FirTypeRef = FirImplicitTypeRefImplWithoutSource
    implicit.toValueParameterOrNull(FakeKey, function) shouldBe null
    implicit.toValueParameterOrNull(otherOrigin, function) shouldBe null
}
