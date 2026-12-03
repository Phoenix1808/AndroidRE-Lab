package io.relab.ciphernest

import android.app.Activity
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

internal object Ui {
    fun screen(act: Activity, vararg views: View): LinearLayout {
        val col = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            val p = (24 * act.resources.displayMetrics.density).toInt()
            setPadding(p, p, p, p)
        }
        views.forEach { col.addView(it) }
        act.setContentView(ScrollView(act).apply { addView(col) })
        return col
    }

    fun text(act: Activity, s: String, size: Float = 16f) = TextView(act).apply {
        text = s
        textSize = size
        setPadding(0, 16, 0, 16)
        setTextIsSelectable(true)
    }
}
