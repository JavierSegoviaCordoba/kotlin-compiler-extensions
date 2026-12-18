package com.javiersc.kotlin.compiler.extensions.fir

import com.javiersc.kotlin.compiler.extensions.shared.shouldBe
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.types.ConeKotlinType
import org.jetbrains.kotlin.fir.types.ConeTypeParameterType
import org.jetbrains.kotlin.fir.types.FirResolvedTypeRef
import org.jetbrains.kotlin.fir.types.FirTypeRef
import org.jetbrains.kotlin.fir.types.classId
import org.jetbrains.kotlin.fir.types.coneType
import org.jetbrains.kotlin.name.Name
import org.jetbrains.kotlin.name.StandardClassIds

context(session: FirSession)
internal fun checkFirTypeRefs(file: FirTestFile) {
    val string: ConeKotlinType = coneKotlinType<String>()

    val stringTypeRef: FirTypeRef = StandardClassIds.String.toFirTypeRef()
    stringTypeRef.toClassId() shouldBe StandardClassIds.String
    stringTypeRef.toClassIdOrNull() shouldBe StandardClassIds.String
    file.transform.returnTypeRef.toClassIdOrNull() shouldBe null

    val listOfStrings: FirTypeRef = StandardClassIds.List.toFirTypeRef(string)
    listOfStrings.coneType.typeArguments.toList() shouldBe listOf(string)

    val container: ConeKotlinType = file.container.symbol.toFirTypeRef().coneType
    container.classId shouldBe containerClassId
    val t: ConeKotlinType = container.typeArguments.single() as ConeKotlinType
    (t as ConeTypeParameterType).lookupTag.name shouldBe Name.identifier("T")

    val resolved: FirResolvedTypeRef = createFirResolvedTypeRef(string)
    resolved.coneType shouldBe string
    resolved.annotations.isEmpty() shouldBe true
    val annotated: FirResolvedTypeRef =
        createFirResolvedTypeRef(string) {
            annotations += markerClassId.toFirTypeRef().toFirAnnotation()
        }
    annotated.annotations.single().annotationTypeRef.coneType.classId shouldBe markerClassId
}
