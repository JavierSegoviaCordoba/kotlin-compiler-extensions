package com.javiersc.kotlin.compiler.extensions.fir

import com.javiersc.kotlin.compiler.extensions.shared.shouldBe
import org.jetbrains.kotlin.descriptors.Visibilities
import org.jetbrains.kotlin.descriptors.annotations.AnnotationUseSiteTarget
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.containingClassForStaticMemberAttr
import org.jetbrains.kotlin.fir.declarations.FirAnonymousFunction
import org.jetbrains.kotlin.fir.declarations.FirConstructor
import org.jetbrains.kotlin.fir.declarations.FirFunction
import org.jetbrains.kotlin.fir.declarations.FirTypeParameterRef
import org.jetbrains.kotlin.fir.expressions.FirAnnotation
import org.jetbrains.kotlin.fir.expressions.FirAnonymousFunctionExpression
import org.jetbrains.kotlin.fir.expressions.FirEnumEntryDeserializedAccessExpression
import org.jetbrains.kotlin.fir.expressions.FirFunctionCall
import org.jetbrains.kotlin.fir.expressions.FirLiteralExpression
import org.jetbrains.kotlin.fir.expressions.FirReturnExpression
import org.jetbrains.kotlin.fir.expressions.impl.FirEmptyAnnotationArgumentMapping
import org.jetbrains.kotlin.fir.references.FirResolvedNamedReference
import org.jetbrains.kotlin.fir.render
import org.jetbrains.kotlin.fir.renderWithType
import org.jetbrains.kotlin.fir.symbols.impl.FirClassLikeSymbol
import org.jetbrains.kotlin.fir.types.ConeStarProjection
import org.jetbrains.kotlin.fir.types.FirImplicitTypeRef
import org.jetbrains.kotlin.fir.types.FirTypeRef
import org.jetbrains.kotlin.fir.types.classId
import org.jetbrains.kotlin.fir.types.coneType
import org.jetbrains.kotlin.fir.types.impl.FirImplicitNothingTypeRef
import org.jetbrains.kotlin.name.Name
import org.jetbrains.kotlin.name.StandardClassIds
import org.jetbrains.kotlin.types.ConstantValueKind
import org.jetbrains.kotlin.types.Variance

context(session: FirSession)
internal fun checkFirBuilders(file: FirTestFile) {
    checkFirAnnotations()
    checkFirAnonymousFunctions()
    checkFirConstructors(file)
    checkFirExpressions()
    checkFirFunctions()
    checkFirTypeParameters(file)
    checkFirTreeNodes(file)
}

private fun checkFirAnnotations() {
    val marker: FirTypeRef = markerClassId.toFirTypeRef()
    val annotation: FirAnnotation = createFirAnnotation(marker)
    annotation.annotationTypeRef shouldBe marker
    annotation.argumentMapping shouldBe FirEmptyAnnotationArgumentMapping
    annotation.useSiteTarget shouldBe null

    val fieldAnnotation: FirAnnotation = marker.toFirAnnotation {
        useSiteTarget = AnnotationUseSiteTarget.FIELD
    }
    fieldAnnotation.annotationTypeRef shouldBe marker
    fieldAnnotation.useSiteTarget shouldBe AnnotationUseSiteTarget.FIELD

    listOf(marker, null).render() shouldBe "${marker.render()}\nnull\n"
}

context(session: FirSession)
private fun checkFirAnonymousFunctions() {
    val string: FirTypeRef = StandardClassIds.String.toFirTypeRef()
    val function: FirAnonymousFunction =
        createFirAnonymousFunction(origin = fakeOrigin, returnTypeRef = string)
    function.origin shouldBe fakeOrigin
    function.returnTypeRef shouldBe string
    function.isLambda shouldBe false
    function.hasExplicitParameterList shouldBe false
    (function.symbol.fir as FirFunction).name shouldBe function.symbol.callableId.callableName

    val lambda: FirAnonymousFunction =
        createFirAnonymousFunction(
            origin = otherOrigin,
            returnTypeRef = string,
            isLambda = true,
            hasExplicitParameterList = true,
        ) {
            annotations += markerClassId.toFirTypeRef().toFirAnnotation()
        }
    lambda.isLambda shouldBe true
    lambda.hasExplicitParameterList shouldBe true
    lambda.annotations.size shouldBe 1

    val expression: FirAnonymousFunctionExpression = createFirAnonymousFunctionExpression(lambda)
    expression.anonymousFunction shouldBe lambda
    var isBuilt = false
    createFirAnonymousFunctionExpression(lambda) { isBuilt = true }
    isBuilt shouldBe true

    val nothing: FirAnonymousFunctionExpression = nothingFirAnonymousFunctionExpression(FakeKey)
    nothing.anonymousFunction.origin shouldBe fakeOrigin
    nothing.anonymousFunction.returnTypeRef.coneType.classId shouldBe StandardClassIds.Nothing
    val otherNothing: FirAnonymousFunctionExpression =
        nothingFirAnonymousFunctionExpression(otherOrigin)
    otherNothing.anonymousFunction.origin shouldBe otherOrigin
}

context(session: FirSession)
private fun checkFirConstructors(file: FirTestFile) {
    var builtFor: FirClassLikeSymbol<*>? = null
    val constructor: FirConstructor =
        file.container.symbol.toPrimaryConstructor(FakeKey) { classSymbol ->
            builtFor = classSymbol
        }
    builtFor shouldBe file.container.symbol
    constructor.origin shouldBe fakeOrigin
    constructor.isPrimary shouldBe true
    constructor.returnTypeRef.coneType.classId shouldBe containerClassId
    constructor.containingClassForStaticMemberAttr?.classId shouldBe containerClassId

    var otherBuiltFor: FirClassLikeSymbol<*>? = null
    val otherConstructor: FirConstructor =
        file.container.symbol.toPrimaryConstructor(otherOrigin) { classSymbol ->
            otherBuiltFor = classSymbol
        }
    otherConstructor.origin shouldBe otherOrigin
    otherBuiltFor shouldBe file.container.symbol
    file.container.symbol.toPrimaryConstructor(FakeKey).origin shouldBe fakeOrigin
    file.container.symbol.toPrimaryConstructor(otherOrigin).origin shouldBe otherOrigin
}

private fun checkFirExpressions() {
    val hidden: FirEnumEntryDeserializedAccessExpression =
        createFirEnumEntryDeserializedAccessExpression(DeprecationLevel.HIDDEN)
    hidden.enumEntryName shouldBe Name.identifier("HIDDEN")
    hidden.enumClassId shouldBe StandardClassIds.DeprecationLevel

    val text: FirLiteralExpression = createFirLiteralExpression(ConstantValueKind.String, "text")
    text.kind shouldBe ConstantValueKind.String
    text.value shouldBe "text"
    text.annotations.isEmpty() shouldBe true
    val untyped: FirLiteralExpression =
        createFirLiteralExpression(ConstantValueKind.Int, 1, setType = false)
    untyped.value shouldBe 1
}

context(session: FirSession)
private fun checkFirFunctions() {
    val nothing: FirFunction = nothingFirFunction(FakeKey)
    nothing.origin shouldBe fakeOrigin
    nothing.symbol.callableId.callableName shouldBe Name.identifier("Nothing")
    nothing.status.visibility shouldBe Visibilities.Private
    (nothing.returnTypeRef is FirImplicitNothingTypeRef) shouldBe true
    nothingFirFunction(otherOrigin).origin shouldBe otherOrigin

    val call: FirFunctionCall = nothingFirFunctionCall
    val reference = call.calleeReference as FirResolvedNamedReference
    reference.name shouldBe StandardClassIds.Nothing.shortClassName
    (reference.resolvedSymbol as FirClassLikeSymbol<*>).classId shouldBe StandardClassIds.Nothing
    call.argumentList.arguments.isEmpty() shouldBe true
}

context(session: FirSession)
private fun checkFirTypeParameters(file: FirTestFile) {
    val owner = file.repeatText.symbol
    val string: FirTypeParameterRef = coneKotlinType<String>().toFirTypeParameter(FakeKey, owner)
    string.symbol.name shouldBe Name.identifier("String")
    string.symbol.fir.origin shouldBe fakeOrigin
    string.symbol.fir.containingDeclarationSymbol shouldBe owner
    string.symbol.fir.isReified shouldBe false
    string.symbol.fir.variance shouldBe Variance.INVARIANT

    val star: FirTypeParameterRef =
        ConeStarProjection.toFirTypeParameter(
            origin = otherOrigin,
            containingDeclarationSymbol = owner,
            isReified = true,
            variance = Variance.OUT_VARIANCE,
        )
    star.symbol.name shouldBe Name.special("<anonymous>")
    star.symbol.fir.isReified shouldBe true
    star.symbol.fir.variance shouldBe Variance.OUT_VARIANCE

    val named: FirTypeParameterRef =
        coneKotlinType<String>().toFirTypeParameter(FakeKey, owner, name = Name.identifier("S"))
    named.symbol.name shouldBe Name.identifier("S")

    val other: FirTypeParameterRef = coneKotlinType<String>().toFirTypeParameter(otherOrigin, owner)
    other.symbol.name shouldBe Name.identifier("String")
    other.symbol.fir.origin shouldBe otherOrigin
    other.symbol.fir.isReified shouldBe false
    other.symbol.fir.variance shouldBe Variance.INVARIANT
}

private fun checkFirTreeNodes(file: FirTestFile) {
    val tree: FirTreeNode = file.repeatText.toFirTreeNode()
    tree.value shouldBe file.repeatText
    tree.any { node -> node.value is FirReturnExpression } shouldBe true
    tree.children.all { child -> child.parent == tree } shouldBe true
    file.repeatText.treeNode.nodeCount shouldBe tree.nodeCount
    tree.render() shouldBe file.repeatText.render()
    tree.renderWithType() shouldBe file.repeatText.renderWithType()
    (file.repeatText.returnTypeRef is FirImplicitTypeRef) shouldBe false
}
