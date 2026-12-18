// RUN_PIPELINE_TILL: BACKEND

package com.javiersc.kotlin.compiler.extensions.playground

annotation class Marker

class Container<T>(val value: T, val count: Int) {
    class Nested

    fun <R> transform(block: (T) -> R): R = block(value)
}

typealias Text = String

fun repeatText(text: String, times: Int): String = text.repeat(times)

val texts: Map<String, List<Int>> = emptyMap()

val stars: List<*> = emptyList<Int>()

val lineSeparator = System.lineSeparator()
