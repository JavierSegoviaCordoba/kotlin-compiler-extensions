package com.javiersc.kotlin.compiler.extensions.fir

import com.javiersc.kotlin.compiler.extensions.shared.shouldBe
import com.javiersc.kotlin.compiler.extensions.shared.shouldFail
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.types.ConeClassLikeType
import org.jetbrains.kotlin.fir.types.ConeKotlinType
import org.jetbrains.kotlin.fir.types.ConeTypeParameterType
import org.jetbrains.kotlin.fir.types.ConeTypeProjection
import org.jetbrains.kotlin.fir.types.classId
import org.jetbrains.kotlin.fir.types.coneType
import org.jetbrains.kotlin.name.StandardClassIds

context(session: FirSession)
internal fun checkConeTypes(file: FirTestFile) {
    val string: ConeKotlinType = coneKotlinType<String>()
    val charSequence: ConeKotlinType = coneKotlinType<CharSequence>()
    string.classId shouldBe StandardClassIds.String
    isSubtypeOf(subType = string, superType = charSequence) shouldBe true
    isSubtypeOf(subType = charSequence, superType = string) shouldBe false

    val listOfStrings: ConeKotlinType = coneKotlinType<List<*>>(string)
    listOfStrings.classId shouldBe StandardClassIds.List
    listOfStrings.typeArguments.toList() shouldBe listOf(string)
    val emptyArguments: Array<ConeTypeProjection> = emptyArray()
    coneKotlinType<String>(emptyArguments) shouldBe string

    StandardClassIds.String.toConeType().classId shouldBe StandardClassIds.String
    val mapOfStrings: ConeClassLikeType = StandardClassIds.Map.toConeType(arrayOf(string, string))
    mapOfStrings.typeArguments.toList() shouldBe listOf(string, string)
    mapOfStrings.isMarkedNullable shouldBe false

    file.repeatText.symbol.coneKotlinType.classId shouldBe StandardClassIds.String
    file.repeatText.symbol.coneKotlinTypeOrNull?.classId shouldBe StandardClassIds.String
    file.container.symbol.coneKotlinTypeOrNull shouldBe null
    shouldFail<IllegalStateException> { file.container.symbol.coneKotlinType }

    checkConeTypeTreeNodes(file)
}

private fun checkConeTypeTreeNodes(file: FirTestFile) {
    val texts: ConeKotlinType = file.texts.returnTypeRef.coneType
    val textsTree: ConeKotlinTypeTreeNode = texts.toTreeNode()
    val textsNode: ConeNode.ClassLike = textsTree.value as ConeNode.ClassLike
    textsNode.classId shouldBe StandardClassIds.Map
    textsNode.lookupTag.classId shouldBe StandardClassIds.Map
    textsNode.type shouldBe texts
    textsTree.children.map { child -> (child.value as ConeNode.ClassLike).classId } shouldBe
        listOf(StandardClassIds.String, StandardClassIds.List)
    val intNode: ConeNode = textsTree.children[1].children.single().value
    (intNode as ConeNode.ClassLike).classId shouldBe StandardClassIds.Int
    texts.treeNode.value shouldBe textsNode
    texts.isTypeParameterType shouldBe false

    val r: ConeKotlinType = file.transform.returnTypeRef.coneType
    r.isTypeParameterType shouldBe true
    val rNode: ConeNode.TypeParameter = r.toTreeNode().value as ConeNode.TypeParameter
    rNode.type shouldBe r
    rNode.lookupTag shouldBe (r as ConeTypeParameterType).lookupTag

    shouldFail<NotImplementedError> { file.stars.returnTypeRef.coneType.toTreeNode() }
    shouldFail<NotImplementedError> { file.lineSeparator.returnTypeRef.coneType.toTreeNode() }
}
