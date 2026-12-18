package com.javiersc.kotlin.compiler.extensions.fir

import com.javiersc.kotlin.compiler.extensions.core.toClassId
import org.jetbrains.kotlin.GeneratedDeclarationKey
import org.jetbrains.kotlin.fir.declarations.DirectDeclarationsAccess
import org.jetbrains.kotlin.fir.declarations.FirDeclarationOrigin
import org.jetbrains.kotlin.fir.declarations.FirFile
import org.jetbrains.kotlin.fir.declarations.FirFunction
import org.jetbrains.kotlin.fir.declarations.FirMemberDeclaration
import org.jetbrains.kotlin.fir.declarations.FirProperty
import org.jetbrains.kotlin.fir.declarations.FirRegularClass
import org.jetbrains.kotlin.fir.declarations.FirTypeAlias
import org.jetbrains.kotlin.fir.declarations.origin
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.FqName

internal object FakeKey : GeneratedDeclarationKey()

internal val fakeOrigin: FirDeclarationOrigin = FakeKey.origin

internal object OtherKey : GeneratedDeclarationKey()

internal val otherOrigin: FirDeclarationOrigin = OtherKey.origin

internal val playground: FqName = FqName("com.javiersc.kotlin.compiler.extensions.playground")

internal val markerClassId: ClassId = "$playground.Marker".toClassId()

internal val containerClassId: ClassId = "$playground.Container".toClassId()

/** The declarations of `fir-extensions.kt`, found with the FIR extensions themselves. */
@OptIn(DirectDeclarationsAccess::class)
internal class FirTestFile(file: FirFile) {

    private val declarations: List<FirMemberDeclaration> =
        file.declarations.filterIsInstance<FirMemberDeclaration>()

    private fun declaration(name: String): FirMemberDeclaration =
        declarations.first { declaration ->
            "${declaration.name}" == name
        }

    val marker: FirRegularClass = declaration("Marker").asFir()

    val container: FirRegularClass = declaration("Container").asFir()

    val nested: FirRegularClass =
        container.declarations.filterIsInstance<FirRegularClass>().single()

    val transform: FirFunction =
        container.declarations
            .filterIsInstance<FirMemberDeclaration>()
            .first { declaration -> "${declaration.name}" == "transform" }
            .asFir()

    val text: FirTypeAlias = declaration("Text").asFir()

    val repeatText: FirFunction = declaration("repeatText").asFir()

    val texts: FirProperty = declaration("texts").asFir()

    val stars: FirProperty = declaration("stars").asFir()

    val lineSeparator: FirProperty = declaration("lineSeparator").asFir()
}
