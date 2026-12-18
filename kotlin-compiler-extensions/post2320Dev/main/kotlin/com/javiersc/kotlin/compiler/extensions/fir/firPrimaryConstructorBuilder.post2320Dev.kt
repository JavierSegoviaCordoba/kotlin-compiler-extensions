package com.javiersc.kotlin.compiler.extensions.fir

import org.jetbrains.kotlin.fir.declarations.builder.FirPrimaryConstructorBuilder

@PublishedApi
internal actual fun FirPrimaryConstructorBuilder.initializeIsLocal() {
    isLocal = false
}
