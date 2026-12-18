@file:Suppress("NOTHING_TO_INLINE")

package com.javiersc.kotlin.compiler.extensions.fir

import org.jetbrains.kotlin.GeneratedDeclarationKey
import org.jetbrains.kotlin.fir.FirModuleData
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.declarations.FirDeclarationOrigin
import org.jetbrains.kotlin.fir.declarations.FirFunction
import org.jetbrains.kotlin.fir.declarations.origin
import org.jetbrains.kotlin.fir.moduleData

context(session: FirSession)
public inline fun nothingFirFunction(key: GeneratedDeclarationKey): FirFunction =
    nothingFirFunction(key.origin)

context(session: FirSession)
public inline fun nothingFirFunction(origin: FirDeclarationOrigin): FirFunction =
    buildNothingNamedFunction(moduleData = session.moduleData, origin = origin)

/**
 * Since Kotlin 2.3.20 the named function builder is `FirNamedFunctionBuilder` and needs `isLocal`.
 */
@PublishedApi
internal expect fun buildNothingNamedFunction(
    moduleData: FirModuleData,
    origin: FirDeclarationOrigin,
): FirFunction
