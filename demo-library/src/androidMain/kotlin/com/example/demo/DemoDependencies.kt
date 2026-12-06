package com.example.demo

/** Builds the greeting shown by the Form page. A seam that in-process tests can replace with a mock. */
interface GreetingService {
    fun greet(name: String): String
}

object DefaultGreetingService : GreetingService {
    override fun greet(name: String): String = "Hello, $name!"
}

/** Process-wide dependencies of the demo UI. Tests running inside the app process can swap them. */
object DemoDependencies {
    @Volatile
    var greetingService: GreetingService = DefaultGreetingService
}
