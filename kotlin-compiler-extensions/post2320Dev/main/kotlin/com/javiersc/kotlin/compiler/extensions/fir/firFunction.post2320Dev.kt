package com.javiersc.kotlin.compiler.extensions.fir

import com.javiersc.kotlin.compiler.extensions.core.toCallableId
import com.javiersc.kotlin.compiler.extensions.core.toName
import org.jetbrains.kotlin.descriptors.EffectiveVisibility
import org.jetbrains.kotlin.descriptors.Modality
import org.jetbrains.kotlin.descriptors.Visibilities
import org.jetbrains.kotlin.fir.FirModuleData
import org.jetbrains.kotlin.fir.declarations.FirDeclarationOrigin
import org.jetbrains.kotlin.fir.declarations.FirFunction
import org.jetbrains.kotlin.fir.declarations.builder.buildNamedFunction
import org.jetbrains.kotlin.fir.declarations.impl.FirResolvedDeclarationStatusImpl
import org.jetbrains.kotlin.fir.symbols.impl.FirNamedFunctionSymbol
import org.jetbrains.kotlin.fir.types.impl.FirImplicitNothingTypeRef
import org.jetbrains.kotlin.name.StandardClassIds

@PublishedApi
internal actual fun buildNothingNamedFunction(
    moduleData: FirModuleData,
    origin: FirDeclarationOrigin,
): FirFunction = buildNamedFunction {
    this.moduleData = moduleData
    this.origin = origin
    this.status =
        FirResolvedDeclarationStatusImpl(
            visibility = Visibilities.Private,
            modality = Modality.FINAL,
            effectiveVisibility = EffectiveVisibility.PrivateInFile,
        )
    this.returnTypeRef = FirImplicitNothingTypeRef(null)
    this.name = "Nothing".toName()
    this.symbol = FirNamedFunctionSymbol(StandardClassIds.Nothing.toCallableId())
    this.isLocal = false
}
