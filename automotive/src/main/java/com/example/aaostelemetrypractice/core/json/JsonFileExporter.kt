package com.example.aaostelemetrypractice.core.json


import android.content.Context
import android.util.Log
import com.example.aaostelemetrypractice.core.Span
import com.example.aaostelemetrypractice.core.SpanEvent
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

/**
 * Exports spans to a JSON file in the app's internal storage
 *
 * File location: /data/data/[package]/files/telemetry/spans_[timestamp].json
 */
class JsonFileExporter(private val context: Context) {

    private val telemetryDir: File
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)

    init {
        // Create telemetry directory
        telemetryDir = File(context.filesDir, "telemetry")


        if (!telemetryDir.exists()) {
            telemetryDir.mkdirs()
            Log.i(TAG, "Created telemetry directory: ${telemetryDir.absolutePath}")
        }

        dateFormat.timeZone = TimeZone.getTimeZone("UTC")
    }

    /**
     * Export a single span to JSON file
     */
    fun exportSpan(span: Span) {
        try {
            val jsonSpan = spanToJson(span)
            writeToFile(jsonSpan, isSingleSpan = true)

            Log.i(TAG, "Span exported to JSON file: ${span.name}")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to export span to JSON", e)
        }
    }

    /**
     * Export multiple spans to a single JSON file
     */
    fun exportSpans(spans: List<Span>) {
        try {
            val jsonArray = JSONArray()
            spans.forEach { span ->
                jsonArray.put(spanToJson(span))
            }

            val jsonObject = JSONObject()
            jsonObject.put("spans", jsonArray)
            jsonObject.put("exportTime", dateFormat.format(Date()))
            jsonObject.put("totalSpans", spans.size)

            writeToFile(jsonObject, isSingleSpan = false)

            Log.i(TAG, "${spans.size} spans exported to JSON file")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to export spans to JSON", e)
        }
    }

    /**
     * Convert a Span to JSON format
     */
    private fun spanToJson(span: Span): JSONObject {
        val json = JSONObject()

        // Basic span info
        json.put("traceId", span.traceId)
        json.put("spanId", span.spanId)
        json.put("parentSpanId", span.parentSpanId ?: JSONObject.NULL)
        json.put("name", span.name)
        json.put("kind", span.kind.name)

        // Timing
        json.put("startTimeNanos", span.startTimeNanos)
        json.put("endTimeNanos", span.endTimeNanos ?: JSONObject.NULL)
        json.put("durationMs", span.getDurationMs() ?: JSONObject.NULL)

        // Convert nanoseconds to human-readable timestamps
        json.put("startTime", nanoToTimestamp(span.startTimeNanos))
        span.endTimeNanos?.let {
            json.put("endTime", nanoToTimestamp(it))
        }

        // Attributes
        val attributesJson = JSONObject()
        span.attributes.forEach { (key, value) ->
            attributesJson.put(key, value)
        }
        json.put("attributes", attributesJson)

        // Events
        val eventsJson = JSONArray()
        span.events.forEach { event ->
            eventsJson.put(eventToJson(event))
        }
        json.put("events", eventsJson)

        // Status
        val statusJson = JSONObject()
        statusJson.put("code", span.status.code)
        statusJson.put("name", span.status.name)
        json.put("status", statusJson)

        return json
    }

    /**
     * Convert a SpanEvent to JSON
     */
    private fun eventToJson(event: SpanEvent): JSONObject {
        val json = JSONObject()
        json.put("name", event.name)
        json.put("timestampNanos", event.timestampNanos)
        json.put("timestamp", nanoToTimestamp(event.timestampNanos))

        val attributesJson = JSONObject()
        event.attributes.forEach { (key, value) ->
            attributesJson.put(key, value)
        }
        json.put("attributes", attributesJson)

        return json
    }

    /**
     * Convert nanoseconds to human-readable timestamp
     */
    private fun nanoToTimestamp(nanos: Long): String {
        // Convert System.nanoTime() to actual timestamp
        // Note: System.nanoTime() is relative, so we approximate
        val millis = System.currentTimeMillis()
        return dateFormat.format(Date(millis))
    }

    /**
     * Write JSON to file
     */
    private fun writeToFile(json: JSONObject, isSingleSpan: Boolean) {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val filename = if (isSingleSpan) {
            "span_$timestamp.json"
        } else {
            "spans_$timestamp.json"
        }

        val file = File(telemetryDir, filename)

        FileWriter(file).use { writer ->
            // Pretty print JSON with 2-space indentation
            writer.write(json.toString(2))
        }

        Log.i(TAG, "JSON written to: ${file.absolutePath}")
        Log.i(TAG, "File size: ${file.length()} bytes")
    }

    /**
     * Get all telemetry JSON files
     */
    fun getAllTelemetryFiles(): List<File> {
        return telemetryDir.listFiles()?.toList() ?: emptyList()
    }

    /**
     * Read a JSON file and return its content
     */
    fun readJsonFile(file: File): String {
        return file.readText()
    }

    /**
     * Clear all telemetry files
     */
    fun clearAllFiles() {
        telemetryDir.listFiles()?.forEach { file ->
            file.delete()
            Log.i(TAG, "Deleted: ${file.name}")
        }
        Log.i(TAG, "All telemetry files cleared")
    }

    /**
     * Get the telemetry directory path
     */
    fun getTelemetryDirectory(): File = telemetryDir

    companion object {
        private const val TAG = "JsonFileExporter"
    }
}
