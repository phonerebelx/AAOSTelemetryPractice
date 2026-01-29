package com.example.aaostelemetrypractice.core

data class SpanEvent(
    val name: String,
    val timestampNanos: Long = System.nanoTime(),
    val attributes: MutableMap<String, String> = mutableMapOf()
)