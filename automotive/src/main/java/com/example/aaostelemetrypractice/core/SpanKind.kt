package com.example.aaostelemetrypractice.core


enum class SpanKind(val value: Int) {
    INTERNAL(0),    // Internal operation
    SERVER(1),      // Server handling a request
    CLIENT(2),      // Client making a request
    PRODUCER(3),    // Message producer
    CONSUMER(4)     // Message consumer
}