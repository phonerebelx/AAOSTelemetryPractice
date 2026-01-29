package com.example.aaostelemetrypractice.core.json

import android.content.Context
import android.util.Log
import com.example.aaostelemetrypractice.core.Span
import java.io.File

object EnhancedSpanExporter {
    private val exportedSpans = mutableListOf<Span>()
    private var jsonExporter: JsonFileExporter? = null

    /**
     * Initialize with application context
     */
    fun initialize(context: Context) {
        jsonExporter = JsonFileExporter(context)
        Log.i("EnhancedSpanExporter", "JSON exporter initialized")
        Log.i("EnhancedSpanExporter", "Files will be saved to: ${jsonExporter?.getTelemetryDirectory()?.absolutePath}")
    }

    /**
     * Export a completed span
     */
    fun export(span: Span) {
        synchronized(exportedSpans) {
            exportedSpans.add(span)

            // Export to Logcat (existing behavior)
            android.util.Log.d("CustomTelemetry",
                "Span exported: ${span.name} (${span.getDurationMs()}ms)")
            android.util.Log.d("CustomTelemetry",
                "  TraceId: ${span.traceId}")
            android.util.Log.d("CustomTelemetry",
                "  SpanId: ${span.spanId}")
            android.util.Log.d("CustomTelemetry",
                "  Attributes: ${span.attributes}")

            // Export to JSON file
            jsonExporter?.exportSpan(span)
        }
    }

    /**
     * Export all spans to a single JSON file
     */
    fun exportAllToFile() {
        synchronized(exportedSpans) {
            jsonExporter?.exportSpans(exportedSpans)
        }
    }

    /**
     * Get all exported spans
     */
    fun getExportedSpans(): List<Span> {
        synchronized(exportedSpans) {
            return exportedSpans.toList()
        }
    }

    /**
     * Get all JSON files
     */
    fun getAllJsonFiles(): List<File> {
        return jsonExporter?.getAllTelemetryFiles() ?: emptyList()
    }

    /**
     * Read a JSON file
     */
    fun readJsonFile(file: File): String {
        return jsonExporter?.readJsonFile(file) ?: ""
    }

    /**
     * Clear all data
     */
    fun clear() {
        synchronized(exportedSpans) {
            exportedSpans.clear()
            jsonExporter?.clearAllFiles()
        }
    }
}
