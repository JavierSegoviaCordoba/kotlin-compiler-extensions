package com.javiersc.kotlin.compiler.extensions.core

import kotlin.reflect.KFunction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.jetbrains.kotlin.name.CallableId
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.name.Name

internal class CoreTest {

    private val kotlinText: FqName = FqName("kotlin.text")

    @Test
    fun `a name comes from a string or from a function reference`() {
        assertEquals(Name.identifier("repeat"), "repeat".toName())
        val reverse: (String) -> String = String::reversed
        assertEquals(Name.identifier("reversed"), (reverse as KFunction<*>).toName())
    }

    @Test
    fun `a fq name comes from a string, a type or a class`() {
        assertEquals(FqName("kotlin.text.Regex"), "kotlin.text.Regex".toFqName())
        assertEquals(FqName("kotlin.text.Regex"), fqName<Regex>())
        assertEquals(kotlinText, packageFqName<Regex>())
        assertEquals(FqName("kotlin.text.Regex"), Regex::class.toFqName())
    }

    @Test
    fun `a class without qualified name has no fq name`() {
        val anonymous: Any = object {}
        assertFailsWith<IllegalArgumentException> { anonymous::class.toFqName() }
    }

    @Test
    fun `a class id comes from a string, a fq name or a type`() {
        val regex = ClassId(kotlinText, Name.identifier("Regex"))
        assertEquals(regex, "kotlin.text.Regex".toClassId())
        assertEquals(regex, FqName("kotlin.text.Regex").toClassId())
        assertEquals(regex, classId<Regex>())
    }

    @Test
    fun `a callable id comes from a string, a fq name, a class id or a type`() {
        val repeat = CallableId(kotlinText, Name.identifier("repeat"))
        assertEquals(repeat, "kotlin.text.repeat".toCallableId())
        assertEquals(repeat, FqName("kotlin.text.repeat").toCallableId())
        val regex = CallableId(kotlinText, Name.identifier("Regex"))
        assertEquals(regex, ClassId(kotlinText, Name.identifier("Regex")).toCallableId())
        assertEquals(regex, callableId<Regex>())
    }
}
