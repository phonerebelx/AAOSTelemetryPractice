package com.example.aaostelemetrypractice.core


object SpanContext {
    private val currentSpan = ThreadLocal<Span?>()

    /**
     * Get the currently active span
     */
    fun getCurrentSpan(): Span? = currentSpan.get()

    /**
     * Set the current active span
     */
    fun setCurrentSpan(span: Span?) {
        currentSpan.set(span)
    }

    /**
     * Clear the current span
     */
    fun clear() {
        currentSpan.remove()
    }
}
