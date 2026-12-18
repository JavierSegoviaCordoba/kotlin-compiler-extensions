// RUN_PIPELINE_TILL: FRONTEND

package com.javiersc.kotlin.compiler.extensions.playground

interface Animal {
    val name: String

    fun sound(): String
}

<!ABSTRACT_MEMBER_NOT_IMPLEMENTED!>class Dog<!> : Animal {
    override val name: String = "Dog"
}

sealed interface Shape

class Circle(val radius: Double) : Shape

class Square(val side: Double) : Shape

class Counter {
    private var count: Int = 0

    val total: Int = 0
}

fun area(shape: Shape): Double =
    <!NO_ELSE_IN_WHEN!>when<!> (shape) {
        is Circle -> 3.14 * shape.radius * shape.radius
    }

fun errors(nullableName: String?) {
    val count: Int = <!INITIALIZER_TYPE_MISMATCH!>"one"<!>
    val length: Int = nullableName<!UNSAFE_CALL!>.<!>length
    val counter = Counter()
    counter.<!INVISIBLE_REFERENCE!>count<!> = 1
    counter.<!VAL_REASSIGNMENT!>total<!> = 2
    <!UNRESOLVED_REFERENCE!>unknownFunction<!>()
    area(<!ARGUMENT_TYPE_MISMATCH!>42<!>)
}
