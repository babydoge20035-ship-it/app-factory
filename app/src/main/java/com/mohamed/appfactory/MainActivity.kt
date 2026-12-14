package com.mohamed.appfactory

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Space
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageButton
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import kotlin.math.min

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
        Dhikr("سبحان الله", "Subhan Allah", 33),
        Dhikr("الحمد لله", "Alhamdulillah", 33),
        Dhikr("لا إله إلا الله", "La ilaha illa Allah", 33),
        Dhikr("الله أكبر", "Allahu Akbar", 33),
        Dhikr("لا حول ولا قوة إلا بالله العلي العظيم", "La hawla wa la quwwata illa billah al-Aliyy al-Azim", 33),
        Dhikr("سبحان الله وبحمده سبحان الله العظيم", "Subhan Allahi wa bihamdihi, Subhan Allahi al-Azim", 33),
        Dhikr("أشهد أن لا إله إلا الله وأشهد أن سيدنا محمد رسول الله", "Ashhadu an la ilaha illa Allah, wa ashhadu anna sayyidana Muhammadan rasul Allah", 33),
        Dhikr("اللهم صل وسلم وبارك على سيدنا محمد", "Allahumma salli wa sallim wa barik ala sayyidina Muhammad", 33),
        Dhikr("اللهم إنك عفو كريم تحب العفو فاعفو عنا", "Allahumma innaka afuwwun karimun tuhibbul-afwa fa'fu anna", 33),
        Dhikr("استغفر الله العظيم وأتوب إليه", "Astaghfirullah al-Azim wa atubu ilayh", 33)
    )

    private var index = 0
    private var count = 0

    private lateinit var dhikrView: TextView
    private lateinit var transliterationView: TextView
    private lateinit var counter: CounterCircle
    private lateinit var progressView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(28), dp(44), dp(28), dp(44))
            setBackgroundColor(color(R.color.brand_background))
        }

        root.addView(TextView(this).apply {
            text = getString(R.string.app_name)
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(color(R.color.brand_text))
        })

        root.addView(TextView(this).apply {
            text = getString(R.string.subtitle)
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(withAlpha(color(R.color.brand_text), 170))
            setPadding(0, dp(6), 0, dp(20))
        })

        dhikrView = TextView(this).apply {
            textSize = 22f
            gravity = Gravity.CENTER
            maxLines = 3
            setTextColor(color(R.color.brand_accent))
        }
        root.addView(dhikrView)

        transliterationView = TextView(this).apply {
            textSize = 13f
            gravity = Gravity.CENTER
            setTextColor(withAlpha(color(R.color.brand_text), 170))
            setPadding(0, dp(8), 0, dp(4))
        }
        root.addView(transliterationView)

        counter = CounterCircle(this).apply {
            setColors(
                withAlpha(color(R.color.brand_text), 45),
                color(R.color.brand_accent),
                withAlpha(color(R.color.brand_primary), 70),
                color(R.color.brand_text)
            )
            layoutParams = LinearLayout.LayoutParams(dp(200), dp(200)).apply { topMargin = dp(16) }
            contentDescription = getString(R.string.tap_to_count)
            setOnClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                increment()
            }
        }
        root.addView(counter)

        progressView = TextView(this).apply {
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(withAlpha(color(R.color.brand_text), 150))
            setPadding(0, dp(14), 0, 0)
        }
        root.addView(progressView)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(26) }
        }
        actions.addView(
            circleButton(R.drawable.ic_reset, getString(R.string.reset)) { reset() }
        )
        actions.addView(Space(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(44), dp(1))
        })
        actions.addView(
            circleButton(R.drawable.ic_next, getString(R.string.next_dhikr)) { nextDhikr() }
        )
        root.addView(actions)

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(color(R.color.brand_background))
            addView(
                root,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
        setContentView(scroll)
        render()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun color(id: Int): Int = ContextCompat.getColor(this, id)

    private fun withAlpha(argb: Int, value: Int): Int = ColorUtils.setAlphaComponent(argb, value)

    private fun circleButton(iconRes: Int, description: String, onClick: () -> Unit): View {
        val size = dp(64)
        val shape = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(withAlpha(color(R.color.brand_primary), 80))
            setStroke(dp(2), withAlpha(color(R.color.brand_accent), 200))
        }
        return AppCompatImageButton(this).apply {
            setImageResource(iconRes)
            imageTintList = ColorStateList.valueOf(color(R.color.brand_text))
            scaleType = ImageView.ScaleType.CENTER
            setPadding(dp(18), dp(18), dp(18), dp(18))
            contentDescription = description
            background = RippleDrawable(
                ColorStateList.valueOf(withAlpha(color(R.color.brand_text), 60)),
                shape,
                null
            )
            layoutParams = LinearLayout.LayoutParams(size, size)
            setOnClickListener {
                it.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            }
        }
    }

    private fun increment() {
        val dhikr = dhikrList[index]
        if (count + 1 >= dhikr.target) {
            count = dhikr.target
            Toast.makeText(
                this,
                getString(R.string.target_reached),
                Toast.LENGTH_SHORT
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
        val progress = if (dhikr.target == 0) 0f else count.toFloat() / dhikr.target
        counter.setState(count, progress)
        progressView.text = "$count of ${dhikr.target}"
    }

    /** The big tappable circle: progress ring, filled disc and the count in the middle. */
    private class CounterCircle(context: Context) : View(context) {

        private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val progressPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val rect = RectF()
        private var progress = 0f
        private var count = 0

        init {
            val stroke = 12f * context.resources.displayMetrics.density
            trackPaint.style = Paint.Style.STROKE
            trackPaint.strokeWidth = stroke
            progressPaint.style = Paint.Style.STROKE
            progressPaint.strokeWidth = stroke
            progressPaint.strokeCap = Paint.Cap.ROUND
            fillPaint.style = Paint.Style.FILL
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isClickable = true
            isFocusable = true
        }

        fun setColors(track: Int, progressColor: Int, fill: Int, text: Int) {
            trackPaint.color = track
            progressPaint.color = progressColor
            fillPaint.color = fill
            textPaint.color = text
            invalidate()
        }

        fun setState(count: Int, progress: Float) {
            this.count = count
            this.progress = progress.coerceIn(0f, 1f)
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val size = min(width, height).toFloat()
            val stroke = progressPaint.strokeWidth
            rect.set(stroke / 2f, stroke / 2f, size - stroke / 2f, size - stroke / 2f)
            canvas.drawArc(rect, 0f, 360f, false, trackPaint)
            if (progress > 0f) {
                canvas.drawArc(rect, -90f, 360f * progress, false, progressPaint)
            }
            val innerInset = stroke + 10f * resources.displayMetrics.density
            canvas.drawCircle(size / 2f, size / 2f, size / 2f - innerInset, fillPaint)
            textPaint.textSize = size * 0.30f
            val baseline = size / 2f - (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(count.toString(), size / 2f, baseline, textPaint)
        }
    }
}
