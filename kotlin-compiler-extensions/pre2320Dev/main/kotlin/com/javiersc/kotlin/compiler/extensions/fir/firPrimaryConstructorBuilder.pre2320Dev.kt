package com.javiersc.kotlin.compiler.extensions.fir

import org.jetbrains.kotlin.fir.declarations.builder.FirPrimaryConstructorBuilder

/** Before Kotlin 2.3.20 a primary constructor has no `isLocal`. */
@PublishedApi internal actual fun FirPrimaryConstructorBuilder.initializeIsLocal() {}
