package com.javiersc.kotlin.compiler.extensions.fir

import org.jetbrains.kotlin.fir.declarations.builder.FirPrimaryConstructorBuilder

/** Since Kotlin 2.3.20 a primary constructor can't be built until `isLocal` is set. */
@PublishedApi internal expect fun FirPrimaryConstructorBuilder.initializeIsLocal()
