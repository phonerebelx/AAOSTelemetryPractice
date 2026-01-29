package com.example.aaostelemetrypractice.core

class Tracer(private val instrumentationScope: String) {

    /**
     * Create a span builder
     */
    fun spanBuilder(name: String): SpanBuilder {
        return SpanBuilder(name)
    }
}