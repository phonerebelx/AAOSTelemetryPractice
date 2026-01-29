package com.example.aaostelemetrypractice.CallbackRegisteration

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.util.Log
import com.example.aaostelemetrypractice.car.attributes.CarContextAttributes
import com.example.aaostelemetrypractice.core.Span
import com.example.aaostelemetrypractice.core.SpanKind
import com.example.aaostelemetrypractice.core.Tracer
import com.example.aaostelemetrypractice.network.tracer.CurrentNetworkAttributes

class ActivityLifecycleTracer : Application.ActivityLifecycleCallbacks {

    private val tracer = Tracer("custom.instrumentation.activity")
    private val activitySpans = mutableMapOf<Activity, Span>()

    fun install(application: Application) {
        application.registerActivityLifecycleCallbacks(this)
        android.util.Log.i(TAG, "Installed - now tracking all activities")
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        android.util.Log.d(TAG, "onActivityCreated: ${activity.javaClass.simpleName}")

        val span = tracer.spanBuilder("Activity.Lifecycle")
            .setSpanKind(SpanKind.INTERNAL)
            .setAttribute("activity.name", activity.javaClass.simpleName)
            .setAttribute("activity.hashcode", activity.hashCode().toString())
            .setAttribute("lifecycle.state", "created")
            .startSpan()

        // ←  Add network attributes to the span
        addNetworkAttributes(span)

        span.addEvent("onCreate", mapOf(
            "savedInstanceState" to if (savedInstanceState != null) "present" else "null"
        ))

        activitySpans[activity] = span
    }

    override fun onActivityStarted(activity: Activity) {
        android.util.Log.d(TAG, "onActivityStarted: ${activity.javaClass.simpleName}")

        activitySpans[activity]?.let { span ->
            span.addEvent("onStart")
            span.setAttribute("lifecycle.state", "started")

            // ←  Update network attributes
            addNetworkAttributes(span)


        }
    }

    override fun onActivityResumed(activity: Activity) {
        android.util.Log.d(TAG, "onActivityResumed: ${activity.javaClass.simpleName}")

        activitySpans[activity]?.let { span ->
            span.addEvent("onResume")
            span.setAttribute("lifecycle.state", "resumed")

            // ←  Update network attributes
            addNetworkAttributes(span)


        }
    }

    override fun onActivityPaused(activity: Activity) {
        android.util.Log.d(TAG, "onActivityPaused: ${activity.javaClass.simpleName}")

        activitySpans[activity]?.let { span ->
            span.addEvent("onPause")
            span.setAttribute("lifecycle.state", "paused")
        }
    }

    override fun onActivityStopped(activity: Activity) {
        android.util.Log.d(TAG, "onActivityStopped: ${activity.javaClass.simpleName}")

        activitySpans[activity]?.let { span ->
            span.addEvent("onStop")
            span.setAttribute("lifecycle.state", "stopped")


        }
    }

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {
        android.util.Log.d(TAG, "onActivitySaveInstanceState: ${activity.javaClass.simpleName}")

        activitySpans[activity]?.let { span ->
            span.addEvent("onSaveInstanceState")
        }
    }

    override fun onActivityDestroyed(activity: Activity) {
        android.util.Log.d(TAG, "onActivityDestroyed: ${activity.javaClass.simpleName}")

        activitySpans[activity]?.let { span ->
            span.addEvent("onDestroy")
            span.setAttribute("lifecycle.state", "destroyed")

            // ←  Final network attributes before ending
            addNetworkAttributes(span)

            span.end()

            android.util.Log.i(TAG,
                "Activity span completed: ${activity.javaClass.simpleName} " +
                        "(duration: ${span.getDurationMs()}ms)")
        }

        activitySpans.remove(activity)
    }

    // ← ADD THIS METHOD: Add current network attributes to span
    private fun addNetworkAttributes(span: Span) {
        val networkAttributes = CurrentNetworkAttributes.getAttributes()
        networkAttributes.forEach { (key, value) ->
            span.setAttribute(key, value)
            Log.d( "ç: ",value)
        }

        val carAttributes = CarContextAttributes.getAttributes()
        carAttributes.forEach { (key, value) ->
            span.setAttribute(key, value)

        }
    }

    companion object {
        private const val TAG = "ActivityLifecycleTracer"
    }
}