package com.javiersc.kotlin.compiler.extensions.fir

import org.jetbrains.kotlin.fir.types.ConeClassLikeType
import org.jetbrains.kotlin.fir.types.ConeTypeProjection
import org.jetbrains.kotlin.name.ClassId

@PublishedApi
internal expect fun coneClassLikeType(
    classId: ClassId,
    typeArguments: Array<out ConeTypeProjection>,
    isMarkedNullable: Boolean,
): ConeClassLikeType
