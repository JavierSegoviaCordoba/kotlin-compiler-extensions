package com.javiersc.kotlin.compiler.extensions.ir

import com.javiersc.kotlin.compiler.extensions.core.fqName
import org.jetbrains.kotlin.ir.declarations.IrAnnotationContainer
import org.jetbrains.kotlin.ir.declarations.IrDeclaration
import org.jetbrains.kotlin.ir.declarations.IrFile
import org.jetbrains.kotlin.ir.util.hasAnnotation

public inline fun <reified T : Annotation> IrAnnotationContainer.hasAnnotation(): Boolean =
    annotations.hasAnnotation(fqName<T>())

/**
 * A declaration is both an `IrElement` and an [IrAnnotationContainer], so without this overload
 * `hasAnnotation<T>()` would be ambiguous between both.
 */
public inline fun <reified T : Annotation> IrDeclaration.hasAnnotation(): Boolean =
    annotations.hasAnnotation(fqName<T>())

/**
 * A file is both an `IrElement` and an [IrAnnotationContainer], so without this overload
 * `hasAnnotation<T>()` would be ambiguous between both.
 */
public inline fun <reified T : Annotation> IrFile.hasAnnotation(): Boolean =
    annotations.hasAnnotation(fqName<T>())
