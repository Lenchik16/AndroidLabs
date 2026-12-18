package com.example.pokemonbrowser.ui

import java.util.concurrent.atomic.AtomicLong

data class UiError(
    val id: Long,
    val message: String
)

internal object UiErrorIdGenerator {
    private val counter = AtomicLong(0L)
    fun next(): Long = counter.incrementAndGet()
}
