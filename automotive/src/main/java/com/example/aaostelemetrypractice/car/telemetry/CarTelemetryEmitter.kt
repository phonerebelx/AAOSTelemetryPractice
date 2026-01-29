package com.example.aaostelemetrypractice.car.telemetry


import com.example.aaostelemetrypractice.car.attributes.CarContextAttributes
import com.example.aaostelemetrypractice.core.SpanKind
import com.example.aaostelemetrypractice.core.Tracer

/**
 * Emits short-lived telemetry spans independent of UI lifecycle
 */
object CarTelemetryEmitter {

    private val tracer = Tracer("custom.instrumentation.car.snapshot")

    fun emitSnapshot(reason: String = "periodic") {
        val span = tracer.spanBuilder("Car.Telemetry.Snapshot")
            .setSpanKind(SpanKind.INTERNAL)
            .setAttribute("snapshot.reason", reason)
            .startSpan()

        CarContextAttributes.getAttributes()
            .forEach { (k, v) -> span.setAttribute(k, v) }

        span.end()
    }
}
