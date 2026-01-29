package com.example.aaostelemetrypractice.activity



import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ComponentActivity

/**
 * Second Activity - to demonstrate multiple activity tracking in AAOS
 */
@SuppressLint("RestrictedApi")
class SecondActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        android.util.Log.i(TAG, "onCreate called")

        // Create UI programmatically for AAOS
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(64, 64, 64, 64)
        }

        // Title
        val titleText = TextView(this).apply {
            text = "🚗 Second Activity (AAOS)"
            textSize = 28f
            setPadding(0, 0, 0, 48)
        }
        rootLayout.addView(titleText)

        // Description
        val descText = TextView(this).apply {
            text = "This activity's lifecycle is being tracked!\n\n" +
                    "When you close this activity, a span will be created\n" +
                    "with all lifecycle events and network context."
            textSize = 16f
            setPadding(0, 0, 0, 48)
        }
        rootLayout.addView(descText)

        // Info text
        val infoText = TextView(this).apply {
            text = "Simulating 100ms of work...\n" +
                    "Check logcat to see telemetry events!"
            textSize = 14f
            setPadding(16, 16, 16, 16)
            setBackgroundColor(0xFFE3F2FD.toInt())
        }
        rootLayout.addView(infoText)

        // Close button
        val btnClose = Button(this).apply {
            text = "Close Activity"
            textSize = 18f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 48
            }
            setOnClickListener {
                android.util.Log.i(TAG, "Closing activity...")
                finish()
            }
        }
        rootLayout.addView(btnClose)

        setContentView(rootLayout)

        // Simulate some longer work (like loading data)
        Thread.sleep(100) // 100ms work

        android.util.Log.i(TAG, "onCreate completed after 100ms work")
    }

    override fun onStart() {
        super.onStart()
        android.util.Log.i(TAG, "onStart called")
    }

    override fun onResume() {
        super.onResume()
        android.util.Log.i(TAG, "onResume called")
    }

    override fun onPause() {
        super.onPause()
        android.util.Log.i(TAG, "onPause called")
    }

    override fun onStop() {
        super.onStop()
        android.util.Log.i(TAG, "onStop called")
    }

    override fun onDestroy() {
        super.onDestroy()
        android.util.Log.i(TAG, "onDestroy called - span should be exported now!")
    }

    companion object {
        private const val TAG = "AAOS_SecondActivity"
    }
}