package com.javiersc.kotlin.compiler.extensions.fir

import com.javiersc.kotlin.compiler.extensions.shared.shouldBe
import com.javiersc.kotlin.compiler.extensions.shared.shouldFail
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.declarations.FirMemberDeclaration
import org.jetbrains.kotlin.fir.declarations.FirRegularClass
import org.jetbrains.kotlin.fir.declarations.FirTypeAlias
import org.jetbrains.kotlin.fir.symbols.FirBasedSymbol
import org.jetbrains.kotlin.fir.symbols.impl.FirRegularClassSymbol
import org.jetbrains.kotlin.fir.symbols.impl.FirTypeAliasSymbol
import org.jetbrains.kotlin.name.Name

internal fun checkFirCasts(file: FirTestFile) {
    file.container.asFir<FirRegularClass>() shouldBe file.container
    file.container.asFirOrNull<FirRegularClass>() shouldBe file.container
    file.container.asFirOrNull<FirTypeAlias>() shouldBe null
    shouldFail<ClassCastException> { file.container.asFir<FirTypeAlias>() }

    val symbol: FirBasedSymbol<*> = file.container.symbol
    symbol.asFirSymbol<FirRegularClassSymbol>() shouldBe file.container.symbol
    symbol.asFirSymbolOrNull<FirRegularClassSymbol>() shouldBe file.container.symbol
    symbol.asFirSymbolOrNull<FirTypeAliasSymbol>() shouldBe null
}

context(session: FirSession)
internal fun checkFirSymbols(file: FirTestFile) {
    val container: FirBasedSymbol<*> = file.container.symbol
    val nested: FirBasedSymbol<*> = file.nested.symbol
    val repeatText: FirBasedSymbol<*> = file.repeatText.symbol
    val texts: FirBasedSymbol<*> = file.texts.symbol
    val typeParameter: FirBasedSymbol<*> = file.container.typeParameters.single().symbol

    container.packageFqName shouldBe playground
    nested.packageFqName shouldBe playground
    repeatText.packageFqName shouldBe playground
    shouldFail<NotImplementedError> { typeParameter.packageFqName }

    container.isTopLevel shouldBe true
    container.isNested shouldBe false
    container.hasOwner shouldBe false
    nested.isTopLevel shouldBe false
    nested.isNested shouldBe true
    nested.hasOwner shouldBe true

    texts.isProperty() shouldBe true
    texts.isFunction() shouldBe false
    repeatText.isProperty() shouldBe false
    repeatText.isFunction() shouldBe true

    repeatText.name shouldBe Name.identifier("repeatText")
    container.name shouldBe Name.identifier("Container")
    shouldFail<NotImplementedError> { typeParameter.name }

    val members: List<FirMemberDeclaration> = listOf(file.repeatText, file.container, file.text)
    members.map(FirMemberDeclaration::name) shouldBe
        listOf("repeatText", "Container", "Text").map(Name::identifier)
}
