package com.javiersc.kotlin.compiler.extensions.shared

/** The compiler extensions are checked inside the compilation, so a failed check fails the test. */
internal infix fun <T> T.shouldBe(expected: T) {
    check(this == expected) { "Expected `$expected`, but it was `$this`" }
}

internal inline fun <reified T : Throwable> shouldFail(block: () -> Any?) {
    val throwable: Throwable? = runCatching(block).exceptionOrNull()
    check(throwable is T) { "Expected `${T::class.simpleName}`, but it was `$throwable`" }
}
