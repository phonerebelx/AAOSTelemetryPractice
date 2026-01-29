package com.example.aaostelemetrypractice.core

enum class SpanStatus(val code: Int) {
    UNSET(0),       // Default status
    OK(1),          // Operation completed successfully
    ERROR(2)        // Operation failed
}