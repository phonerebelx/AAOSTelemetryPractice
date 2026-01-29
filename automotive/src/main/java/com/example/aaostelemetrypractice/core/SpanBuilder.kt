package com.example.aaostelemetrypractice.core

class SpanBuilder(private val name: String) {
    private var kind: SpanKind = SpanKind.INTERNAL
    private var parentSpan: Span? = null
    private val attributes = mutableMapOf<String, String>()

    /**
     * Set the span kind
     */
    fun setSpanKind(kind: SpanKind): SpanBuilder {
        this.kind = kind
        return this
    }

    /**
     * Set the parent span
     */
    fun setParent(parent: Span?): SpanBuilder {
        this.parentSpan = parent
        return this
    }

    /**
     * Add an attribute
     */
    fun setAttribute(key: String, value: String): SpanBuilder {
        attributes[key] = value
        return this
    }

    /**
     * Start the span
     */
    fun startSpan(): Span {
        // Get parent from context if not explicitly set
        val parent = parentSpan ?: SpanContext.getCurrentSpan()

        return Span(
            name = name,
            kind = kind,
            parentSpanId = parent?.spanId,
            traceId = parent?.traceId ?: Span.generateTraceId(),
            attributes = attributes
        ).also {
            // Set as current span for child spans
            SpanContext.setCurrentSpan(it)
        }
    }
}
