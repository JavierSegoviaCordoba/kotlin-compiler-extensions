package com.javiersc.kotlin.compiler.extensions.fir

import org.jetbrains.kotlin.diagnostics.DiagnosticReporter
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.analysis.checkers.MppCheckerKind
import org.jetbrains.kotlin.fir.analysis.checkers.context.CheckerContext
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.DeclarationCheckers
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.FirFileChecker
import org.jetbrains.kotlin.fir.analysis.extensions.FirAdditionalCheckersExtension
import org.jetbrains.kotlin.fir.declarations.FirFile

internal class FakeFirCheckers(session: FirSession) : FirAdditionalCheckersExtension(session) {

    override val declarationCheckers: DeclarationCheckers =
        object : DeclarationCheckers() {
            override val fileCheckers: Set<FirFileChecker> = setOf(FirExtensionsChecker)
        }
}

/** It checks the FIR extensions against the resolved declarations of `fir-extensions.kt`. */
private object FirExtensionsChecker : FirFileChecker(MppCheckerKind.Common) {

    context(context: CheckerContext, reporter: DiagnosticReporter)
    override fun check(declaration: FirFile) {
        if (declaration.name != "fir-extensions.kt") return
        with(context.session) {
            val file = FirTestFile(declaration)
            checkFirCasts(file)
            checkFirSymbols(file)
            checkConeTypes(file)
            checkFirTypeRefs(file)
            checkFirBuilders(file)
            checkFirValueParameters(file)
        }
    }
}
