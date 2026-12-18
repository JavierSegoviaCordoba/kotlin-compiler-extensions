// LANGUAGE: +ContextParameters

package com.javiersc.kotlin.compiler.extensions.playground

annotation class Marker

enum class Level {
    Low,
    High,
}

object Singleton {
    val text: String = "singleton"
}

class Greeter(val name: String) {
    fun self(): Greeter = TODO("The IR extension returns the dispatch receiver")

    fun <R> map(transform: (String) -> R): R = transform(name)
}

@JvmInline value class Id(val value: Int)

class Box<T>(val value: T)

class Counter {
    val initial: Int = 0
}

@Marker fun marked(): String = "marked"

context(prefix: String)
fun String.greet(times: Int): String = prefix + this.repeat(times)

fun copyright(text: String): String = "(c) $text"

fun calls(): String = with("Hi ") { "Ho".greet(2) } + Greeter("Ada").map { it.length } + marked()

// The IR extension replaces the bodies of the functions below.

fun irText(): String {
    TODO()
}

fun irVariable(): String = TODO()

fun irCopiedReturn(): String = TODO()

fun irBuilt(): String = TODO()

fun irDelegated(text: String): String = TODO()

fun irDeclared(text: String): String = TODO()

fun irGreeter(): Greeter = TODO()

fun irConstructed(): Greeter = TODO()

fun irBoxed(): Box<String> = TODO()

fun irLevel(): Level = TODO()

fun irSingleton(): Singleton = TODO()

fun irLambda(): () -> String = TODO()

fun box(): String {
    if (calls() != "Hi HoHo3marked") return "Fail: calls"
    if (irText() != "text") return "Fail: irText"
    if (irVariable() != "variable") return "Fail: irVariable"
    if (irCopiedReturn() != "copied") return "Fail: irCopiedReturn"
    if (irBuilt() != "built") return "Fail: irBuilt"
    if (irDelegated("delegated") != "(c) delegated") return "Fail: irDelegated"
    if (irDeclared("declared") != "(c) declared") return "Fail: irDeclared"
    if (irGreeter().name != "greeter") return "Fail: irGreeter"
    if (irConstructed().name != "constructed") return "Fail: irConstructed"
    if (irBoxed().value != "boxed") return "Fail: irBoxed"
    if (irLevel() != Level.High) return "Fail: irLevel"
    if (irSingleton().text != "singleton") return "Fail: irSingleton"
    if (irLambda()() != "lambda") return "Fail: irLambda"
    val greeter = Greeter("self")
    if (greeter.self() !== greeter) return "Fail: self"
    if (Counter().initial != 42) return "Fail: initial"
    if (Id(1).value != 1) return "Fail: id"
    return "OK"
}
