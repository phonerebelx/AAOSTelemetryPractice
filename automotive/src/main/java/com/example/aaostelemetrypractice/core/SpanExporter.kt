package com.example.aaostelemetrypractice.core

import com.example.aaostelemetrypractice.core.json.EnhancedSpanExporter

/**
 * Simple exporter that collects spans and forwards to EnhancedSpanExporter
 * This is a compatibility layer
 */
object SpanExporter {
    private val exportedSpans = mutableListOf<Span>()

    /**
     * Export a completed span
     */
    fun export(span: Span) {
        synchronized(exportedSpans) {
            exportedSpans.add(span)

            // Print to logcat
            android.util.Log.d("CustomTelemetry",
                "Span exported: ${span.name} (${span.getDurationMs()}ms)")
            android.util.Log.d("CustomTelemetry",
                "  TraceId: ${span.traceId}")
            android.util.Log.d("CustomTelemetry",
                "  SpanId: ${span.spanId}")
            android.util.Log.d("CustomTelemetry",
                "  Attributes: ${span.attributes}")

            // ALSO export to JSON file via EnhancedSpanExporter
            try {
                EnhancedSpanExporter.export(span)
            } catch (e: Exception) {
                android.util.Log.e("SpanExporter", "Failed to export to JSON", e)
            }
        }
    }

    /**
     * Get all exported spans (for debugging)
     */
    fun getExportedSpans(): List<Span> {
        synchronized(exportedSpans) {
            return exportedSpans.toList()
        }
    }

    /**
     * Clear all exported spans
     */
    fun clear() {
        synchronized(exportedSpans) {
            exportedSpans.clear()
        }
    }
}