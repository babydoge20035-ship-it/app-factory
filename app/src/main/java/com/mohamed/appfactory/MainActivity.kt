package com.mohamed.appfactory

import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

/**
 * The whole app lives in this one file.
 *
 * To build a different app, replace this file (keep the package line and the
 * class name MainActivity) and push. GitHub Actions rebuilds and publishes a
 * new APK. Texts live in res/values/strings.xml, colours in res/values/colors.xml.
 */
class MainActivity : AppCompatActivity() {

    private data class Dhikr(val text: String, val transliteration: String, val target: Int)

    private val dhikrList = listOf(
        Dhikr("سُبْحَانَ اللَّهِ", "Subhan Allah", 33),
        Dhikr("الْحَمْدُ لِلَّهِ", "Alhamdulillah", 33),
        Dhikr("اللَّهُ أَكْبَرُ", "Allahu Akbar", 34)
    )

    private var index = 0
    private var count = 0

    private lateinit var dhikrView: TextView
    private lateinit var transliterationView: TextView
    private lateinit var countView: TextView
    private lateinit var progressView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(48, 120, 48, 64)
            setBackgroundColor(color(R.color.brand_background))
        }

        val title = TextView(this).apply {
            text = getString(R.string.app_name)
            textSize = 26f
            gravity = Gravity.CENTER
            setTextColor(color(R.color.brand_text))
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = getString(R.string.subtitle)
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(color(R.color.brand_text))
            setPadding(0, 8, 0, 64)
        }
        root.addView(subtitle)

        dhikrView = TextView(this).apply {
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(color(R.color.brand_accent))
        }
        root.addView(dhikrView)

        transliterationView = TextView(this).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(color(R.color.brand_text))
            setPadding(0, 12, 0, 48)
        }
        root.addView(transliterationView)

        countView = TextView(this).apply {
            textSize = 72f
            gravity = Gravity.CENTER
            setTextColor(color(R.color.brand_text))
        }
        root.addView(countView)

        progressView = TextView(this).apply {
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(color(R.color.brand_text))
            setPadding(0, 8, 0, 48)
        }
        root.addView(progressView)

        root.addView(
            Button(this).apply {
                text = getString(R.string.tap_to_count)
                setOnClickListener { increment() }
            },
            matchWidth()
        )

        root.addView(
            Button(this).apply {
                text = getString(R.string.reset)
                setOnClickListener { reset() }
            },
            matchWidth()
        )

        root.addView(
            Button(this).apply {
                text = getString(R.string.next_dhikr)
                setOnClickListener { nextDhikr() }
            },
            matchWidth()
        )

        setContentView(root)
        render()
    }

    private fun matchWidth(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 16 }

    private fun color(id: Int): Int = ContextCompat.getColor(this, id)

    private fun increment() {
        val dhikr = dhikrList[index]
        if (count + 1 >= dhikr.target) {
            count = dhikr.target
            android.widget.Toast.makeText(
                this,
                getString(R.string.target_reached),
                android.widget.Toast.LENGTH_SHORT
            ).show()
        } else {
            count += 1
        }
        render()
    }

    private fun reset() {
        count = 0
        render()
    }

    private fun nextDhikr() {
        index = (index + 1) % dhikrList.size
        count = 0
        render()
    }

    private fun render() {
        val dhikr = dhikrList[index]
        dhikrView.text = dhikr.text
        transliterationView.text = dhikr.transliteration
        countView.text = count.toString()
        progressView.text = "$count of ${dhikr.target}"
    }
}
