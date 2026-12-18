package com.javiersc.kotlin.compiler.extensions.fir

import org.jetbrains.kotlin.fir.symbols.impl.FirValueParameterSymbol
import org.jetbrains.kotlin.name.Name

@PublishedApi
internal actual fun firValueParameterSymbol(name: Name): FirValueParameterSymbol =
    FirValueParameterSymbol(name)
