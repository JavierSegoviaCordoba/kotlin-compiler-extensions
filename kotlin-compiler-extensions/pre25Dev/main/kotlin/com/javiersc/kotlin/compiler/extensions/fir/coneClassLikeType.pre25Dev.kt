package com.javiersc.kotlin.compiler.extensions.fir

import org.jetbrains.kotlin.fir.symbols.impl.ConeClassLikeLookupTagImpl
import org.jetbrains.kotlin.fir.types.ConeClassLikeType
import org.jetbrains.kotlin.fir.types.ConeTypeProjection
import org.jetbrains.kotlin.fir.types.impl.ConeClassLikeTypeImpl
import org.jetbrains.kotlin.name.ClassId

@PublishedApi
internal actual fun coneClassLikeType(
    classId: ClassId,
    typeArguments: Array<out ConeTypeProjection>,
    isMarkedNullable: Boolean,
): ConeClassLikeType =
    ConeClassLikeTypeImpl(ConeClassLikeLookupTagImpl(classId), typeArguments, isMarkedNullable)
