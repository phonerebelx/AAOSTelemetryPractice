package com.example.aaostelemetrypractice


import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.ScrollView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ComponentActivity
import com.example.aaostelemetrypractice.core.json.EnhancedSpanExporter
import com.example.aaostelemetrypractice.network.tracer.CurrentNetworkAttributes
import com.example.aaostelemetrypractice.activity.SecondActivity

@SuppressLint("RestrictedApi")
class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        android.util.Log.i(TAG, "AAOS MainActivity onCreate")

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        // Title
        val titleText = TextView(this).apply {
            text = "🚗 AAOS Telemetry Demo"
            textSize = 24f
            setPadding(0, 0, 0, 32)
        }
        rootLayout.addView(titleText)

        // Network Info Display
        val networkInfoText = TextView(this).apply {
            id = VIEW_ID_NETWORK_INFO
            text = "Network info loading..."
            textSize = 14f
            setPadding(16, 16, 16, 16)
            setBackgroundColor(0xFFE3F2FD.toInt())
        }
        rootLayout.addView(networkInfoText)

        // Buttons
        val btnRefreshNetwork = Button(this).apply {
            text = "Refresh Network Info"
            setOnClickListener {
                android.util.Log.i(TAG, "Refresh network button clicked")
                updateNetworkInfo()
            }
        }
        rootLayout.addView(btnRefreshNetwork)

        val btnOpenSecondActivity = Button(this).apply {
            text = "🚀 Open Second Activity"
            setOnClickListener {
                android.util.Log.i(TAG, "Opening SecondActivity...")
                startActivity(android.content.Intent(this@MainActivity, SecondActivity::class.java))
            }
        }
        rootLayout.addView(btnOpenSecondActivity)

        val btnShowSpans = Button(this).apply {
            text = "Show Exported Spans"
            setOnClickListener {
                android.util.Log.i(TAG, "Show spans button clicked")
                showExportedSpans()
            }
        }
        rootLayout.addView(btnShowSpans)

        val btnShowJsonFiles = Button(this).apply {
            text = "Show JSON Files"
            setOnClickListener {
                android.util.Log.i(TAG, "Show JSON files button clicked")
                showJsonFiles()
            }
        }
        rootLayout.addView(btnShowJsonFiles)

        // Info Display Area
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val infoText = TextView(this).apply {
            id = VIEW_ID_INFO_DISPLAY
            text = "Click a button to see telemetry data"
            textSize = 12f
            setPadding(16, 16, 16, 16)
            setBackgroundColor(0xFFF5F5F5.toInt())
            typeface = android.graphics.Typeface.MONOSPACE
        }
        scrollView.addView(infoText)
        rootLayout.addView(scrollView)

        setContentView(rootLayout)

        updateNetworkInfo()
        Thread.sleep(50)
    }
    override fun onResume() {
        super.onResume()
        android.util.Log.i(TAG, "AAOS MainActivity onResume")
        updateNetworkInfo()
    }

    private fun updateNetworkInfo() {
        val networkAttrs = CurrentNetworkAttributes.getAttributes()

        val info = StringBuilder()
        info.append("🌐 AAOS Network Information:\n\n")

        if (networkAttrs.isEmpty()) {
            info.append("No network information available")
        } else {
            networkAttrs.forEach { (key, value) ->
                info.append("$key: $value\n")
            }
        }

        findViewById<TextView>(VIEW_ID_NETWORK_INFO).text = info.toString()
    }

    private fun showExportedSpans() {
        val spans = EnhancedSpanExporter.getExportedSpans()

        val spanInfo = StringBuilder()
        spanInfo.append("📊 Total Spans Exported: ${spans.size}\n\n")

        spans.forEach { span ->
            spanInfo.append("Span: ${span.name}\n")
            spanInfo.append("  Duration: ${span.getDurationMs()}ms\n")
            spanInfo.append("  Attributes:\n")
            span.attributes.forEach { (key, value) ->
                spanInfo.append("    $key: $value\n")
            }
            spanInfo.append("\n")
        }

        findViewById<TextView>(VIEW_ID_INFO_DISPLAY).text = spanInfo.toString()
    }

    private fun showJsonFiles() {
        val files = EnhancedSpanExporter.getAllJsonFiles()

        val fileInfo = StringBuilder()
        fileInfo.append("📁 Total JSON Files: ${files.size}\n\n")

        if (files.isEmpty()) {
            fileInfo.append("No files yet.\nTelemetry will be captured automatically!")
        } else {
            files.sortedByDescending { it.lastModified() }.take(3).forEach { file ->
                fileInfo.append("File: ${file.name}\n")
                fileInfo.append("  Size: ${file.length()} bytes\n")

                val content = EnhancedSpanExporter.readJsonFile(file)
                val preview = if (content.length > 200) {
                    content.substring(0, 200) + "..."
                } else {
                    content
                }
                fileInfo.append("  Preview:\n$preview\n")
                fileInfo.append("\n")
            }
        }

        findViewById<TextView>(VIEW_ID_INFO_DISPLAY).text = fileInfo.toString()
    }

    companion object {
        private const val TAG = "AAOS_MainActivity"
        private const val VIEW_ID_NETWORK_INFO = 1001
        private const val VIEW_ID_INFO_DISPLAY = 1002
    }
}