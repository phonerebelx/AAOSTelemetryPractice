package com.example.aaostelemetrypractice.core


import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Represents a span - a unit of work or operation being tracked
 */
data class Span(
    // Unique identifier for the entire trace (group of related spans)
    val traceId: String = generateTraceId(),

    // Unique identifier for this specific span
    val spanId: String = generateSpanId(),

    // Parent span ID (null if this is a root span)
    val parentSpanId: String? = null,

    // Name of the operation (e.g., "Activity.onCreate")
    val name: String,

    // Type of span (INTERNAL, CLIENT, SERVER, etc.)
    val kind: SpanKind = SpanKind.INTERNAL,

    // When the span started (nanoseconds since epoch)
    val startTimeNanos: Long = System.nanoTime(),

    // When the span ended (null if still active)
    var endTimeNanos: Long? = null,

    // Key-value attributes describing this span
    val attributes: MutableMap<String, String> = mutableMapOf(),

    // Events that occurred during this span
    val events: MutableList<SpanEvent> = mutableListOf(),

    // Status of the span (OK, ERROR)
    var status: SpanStatus = SpanStatus.UNSET
) {

    /**
     * Add an attribute to this span
     */
    fun setAttribute(key: String, value: String): Span {
        attributes[key] = value
        return this
    }

    /**
     * Add an event to this span
     */
    fun addEvent(name: String, attributes: Map<String, String> = emptyMap()): Span {
        events.add(SpanEvent(
            name = name,
            timestampNanos = System.nanoTime(),
            attributes = attributes.toMutableMap()
        ))
        return this
    }

    /**
     * Record an exception in this span
     */
    fun recordException(exception: Throwable): Span {
        addEvent(
            name = "exception",
            attributes = mapOf(
                "exception.type" to exception.javaClass.name,
                "exception.message" to (exception.message ?: ""),
                "exception.stacktrace" to exception.stackTraceToString()
            )
        )
        status = SpanStatus.ERROR
        return this
    }

    /**
     * End this span
     */
    fun end() {
        if (endTimeNanos == null) {
            endTimeNanos = System.nanoTime()

            // Export the span when it ends
            SpanExporter.export(this)
        }
    }

    /**
     * Get duration in milliseconds
     */
    fun getDurationMs(): Long? {
        return endTimeNanos?.let {
            (it - startTimeNanos) / 1_000_000
        }
    }

    companion object {
        /**
         * Generate a random trace ID (32 hex characters)
         */
         fun generateTraceId(): String {
            return UUID.randomUUID().toString().replace("-", "") +
                    UUID.randomUUID().toString().replace("-", "").substring(0, 16)
        }

        /**
         * Generate a random span ID (16 hex characters)
         */
        fun generateSpanId(): String {
            return UUID.randomUUID().toString().replace("-", "").substring(0, 16)
        }
    }
}
fun Span.toJsonString(prettyPrint: Boolean = true): String {
    val json = JSONObject()
    json.put("traceId", traceId)
    json.put("spanId", spanId)
    json.put("parentSpanId", parentSpanId ?: JSONObject.NULL)
    json.put("name", name)
    json.put("kind", kind.name)
    json.put("startTimeNanos", startTimeNanos)
    json.put("endTimeNanos", endTimeNanos ?: JSONObject.NULL)
    json.put("durationMs", getDurationMs() ?: JSONObject.NULL)

    val attributesJson = JSONObject()
    attributes.forEach { (key, value) ->
        attributesJson.put(key, value)
    }
    json.put("attributes", attributesJson)

    val eventsJson = JSONArray()
    events.forEach { event ->
        val eventJson = JSONObject()
        eventJson.put("name", event.name)
        eventJson.put("timestampNanos", event.timestampNanos)
        json.put("events", eventsJson)
    }

    return if (prettyPrint) {
        json.toString(2)
    } else {
        json.toString()
    }
}