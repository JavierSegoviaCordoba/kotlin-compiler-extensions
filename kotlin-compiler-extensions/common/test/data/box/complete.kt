package com.javiersc.kotlin.compiler.extensions.playground

interface Shape {
    val area: Double
}

data class Rectangle(val width: Double, val height: Double) : Shape {
    override val area: Double
        get() = width * height
}

data class Square(val side: Double) : Shape {
    override val area: Double
        get() = side * side
}

sealed interface Result<out T> {
    data class Success<T>(val value: T) : Result<T>

    data class Failure(val message: String) : Result<Nothing>
}

enum class Color(val hex: String) {
    Red("#FF0000"),
    Green("#00FF00"),
    Blue("#0000FF"),
}

object Registry {
    private val items: MutableList<String> = mutableListOf()

    val size: Int
        get() = items.size

    fun register(item: String) {
        items += item
    }
}

class Box<T>(val value: T) {
    fun <R> map(transform: (T) -> R): Box<R> = Box(transform(value))
}

fun <T> Result<T>.getOrElse(default: T): T =
    when (this) {
        is Result.Success -> value
        is Result.Failure -> default
    }

inline fun <T> measure(block: () -> T): T = block()

fun String.shout(): String = uppercase() + "!"

fun box(): String {
    val shapes: List<Shape> = listOf(Rectangle(width = 2.0, height = 3.0), Square(side = 2.0))
    val totalArea: Double = shapes.sumOf(Shape::area)
    if (totalArea != 10.0) return "Fail: total area is $totalArea"

    val (width, height) = Rectangle(width = 1.0, height = 2.0)
    if (width + height != 3.0) return "Fail: destructuring"

    val success: Result<Int> = Result.Success(42)
    if (success.getOrElse(0) != 42) return "Fail: success"

    val failure: Result<Int> = Result.Failure("Error")
    if (failure.getOrElse(-1) != -1) return "Fail: failure"

    if (Color.entries.joinToString { it.hex } != "#FF0000, #00FF00, #0000FF") return "Fail: color"

    Registry.register("first")
    Registry.register("second")
    if (Registry.size != 2) return "Fail: registry size is ${Registry.size}"

    if (Box(21).map { it * 2 }.value != 42) return "Fail: box"

    val shouted: String = measure { "hello".shout() }
    if (shouted != "HELLO!") return "Fail: shouted is $shouted"

    return "OK"
}
