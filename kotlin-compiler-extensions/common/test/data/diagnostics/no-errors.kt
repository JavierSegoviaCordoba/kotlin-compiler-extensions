// RUN_PIPELINE_TILL: BACKEND

package com.javiersc.kotlin.compiler.extensions.playground

interface Repository<T> {
    fun findAll(): List<T>

    fun findById(id: Int): T?
}

data class User(val id: Int, val name: String, val email: String?)

class InMemoryUserRepository(private val users: List<User>) : Repository<User> {
    override fun findAll(): List<User> = users

    override fun findById(id: Int): User? = users.firstOrNull { it.id == id }
}

sealed class Event {
    data class Created(val user: User) : Event()

    data class Deleted(val id: Int) : Event()

    data object Cleared : Event()
}

fun describe(event: Event): String =
    when (event) {
        is Event.Created -> "Created ${event.user.name}"
        is Event.Deleted -> "Deleted ${event.id}"
        Event.Cleared -> "Cleared"
    }

fun User.domain(): String? = email?.substringAfter('@')

fun noErrors(): List<String> {
    val repository: Repository<User> =
        InMemoryUserRepository(listOf(User(1, "Ada", "ada@kotlinlang.org"), User(2, "Alan", null)))
    val domains: List<String> = repository.findAll().mapNotNull(User::domain)
    val events: List<Event> = listOf(Event.Created(repository.findById(1)!!), Event.Deleted(2))
    return domains + events.map(::describe) + describe(Event.Cleared)
}
