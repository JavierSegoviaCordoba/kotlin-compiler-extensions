package com.javiersc.kotlin.compiler.extensions.fir

import org.jetbrains.kotlin.fir.symbols.impl.FirValueParameterSymbol
import org.jetbrains.kotlin.name.Name

@PublishedApi internal expect fun firValueParameterSymbol(name: Name): FirValueParameterSymbol
