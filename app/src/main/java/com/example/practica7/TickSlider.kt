package com.example.practica7.ui

import android.animation.ObjectAnimator
import android.content.Context
import android.os.Parcel
import android.os.Parcelable
import android.util.AttributeSet
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.accessibility.AccessibilityEvent
import android.widget.FrameLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.practica7.R
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

class TickSlider @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = R.attr.tickSliderStyle
) : FrameLayout(context, attrs, defStyleAttr) {

    private val seek: SeekBar
    private val bubble: TextView

    var minValue = 0f
    var maxValue = 100f
    var step = 1f
    var value = 0f
        set(v) {
            field = clamp(v)
            updateFromValue(field)
        }

    var labelFormat = "%.0f"
    var hapticsEnabled = true
    var animateBubble = true

    init {
        View.inflate(context, R.layout.view_tick_slider, this)
        seek = findViewById(R.id.seek)
        bubble = findViewById(R.id.bubble)

        context.obtainStyledAttributes(attrs, R.styleable.TickSlider, defStyleAttr, 0).apply {
            minValue = getFloat(R.styleable.TickSlider_ts_min, 0f)
            maxValue = getFloat(R.styleable.TickSlider_ts_max, 100f)
            step = getFloat(R.styleable.TickSlider_ts_step, 1f)
            value = getFloat(R.styleable.TickSlider_ts_value, minValue)
            labelFormat = getString(R.styleable.TickSlider_ts_labelFormat) ?: "%.0f"
            hapticsEnabled = getBoolean(R.styleable.TickSlider_ts_hapticsEnabled, true)
            animateBubble = getBoolean(R.styleable.TickSlider_ts_animateBubble, true)
            recycle()
        }

        seek.max = ((maxValue - minValue) / step).toInt()
        seek.progress = ((value - minValue) / step).toInt()
        bubble.text = String.format(labelFormat, value)

        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                value = minValue + p * step
                updateBubble(fromUser)
                if (fromUser && hapticsEnabled) performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
    }

    private fun clamp(v: Float) = min(maxValue, max(minValue, v))

    private fun updateBubble(animate: Boolean) {
        bubble.text = String.format(labelFormat, value)
        bubble.post {
            val track = width - seek.paddingLeft - seek.paddingRight
            val frac = seek.progress.toFloat() / seek.max
            val x = seek.paddingLeft + frac * track - bubble.width / 2f
            if (animate && animateBubble) {
                ObjectAnimator.ofFloat(bubble, View.X, bubble.x, x).setDuration(120).start()
            } else {
                bubble.x = x
            }
        }
        contentDescription = resources.getString(R.string.tickslider_cd, value)
        sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED)
    }

    private fun updateFromValue(v: Float) {
        val p = ((v - minValue) / step).toInt()
        if (seek.progress != p) seek.progress = p
        updateBubble(false)
    }

    override fun onSaveInstanceState(): Parcelable? {
        val superState = super.onSaveInstanceState()
        return SavedState(superState, value)
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state is SavedState) {
            super.onRestoreInstanceState(state.superState)
            value = state.value
            updateFromValue(value)
        } else {
            super.onRestoreInstanceState(state)
        }
    }

    class SavedState : BaseSavedState {
        val value: Float
        constructor(superState: Parcelable?, v: Float) : super(superState) { value = v }
        private constructor(p: Parcel) : super(p) { value = p.readFloat() }
        override fun writeToParcel(out: Parcel, flags: Int) {
            super.writeToParcel(out, flags); out.writeFloat(value)
        }
        companion object CREATOR : Parcelable.Creator<SavedState> {
            override fun createFromParcel(p: Parcel) = SavedState(p)
            override fun newArray(size: Int) = arrayOfNulls<SavedState?>(size)
        }
    }
}
