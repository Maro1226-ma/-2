package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.example.MainActivity

/**
 * Displays a compact floating Adhan banner above other apps when the user
 * grants "Display over other apps" (SYSTEM_ALERT_WINDOW). Gracefully no-ops
 * if permission is absent so AdhanAlarmActivity / full-screen notification
 * still handles lock-screen presentation.
 */
object AdhanOverlayController {
    private const val TAG = "AdhanOverlayController"
    private val mainHandler = Handler(Looper.getMainLooper())
    private var overlayView: View? = null
    private var windowManager: WindowManager? = null

    fun canDrawOverlays(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)
    }

    fun show(
        context: Context,
        prayerName: String,
        muezzinName: String,
        onStopClicked: () -> Unit
    ) {
        val appCtx = context.applicationContext
        if (!canDrawOverlays(appCtx)) return

        mainHandler.post {
            dismissInternal()
            val wm = appCtx.getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: return@post
            try {
                val card = buildOverlayCard(appCtx, prayerName, muezzinName, onStopClicked)
                val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                } else {
                    @Suppress("DEPRECATION")
                    WindowManager.LayoutParams.TYPE_PHONE
                }
                val params = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    layoutType,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                    y = dp(appCtx, 36)
                }
                wm.addView(card, params)
                windowManager = wm
                overlayView = card
            } catch (e: Exception) {
                Log.w(TAG, "Failed to show Adhan overlay window: ${e.message}")
                dismissInternal()
            }
        }
    }

    fun dismiss() {
        mainHandler.post { dismissInternal() }
    }

    private fun dismissInternal() {
        val view = overlayView
        val wm = windowManager
        overlayView = null
        windowManager = null
        if (view != null && wm != null) {
            runCatching { wm.removeViewImmediate(view) }
        }
    }

    private fun buildOverlayCard(
        context: Context,
        prayerName: String,
        muezzinName: String,
        onStopClicked: () -> Unit
    ): View {
        val outer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            val padH = dp(context, 14)
            setPadding(padH, 0, padH, 0)
        }

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            val p = dp(context, 16)
            setPadding(p, p, p, p)
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.parseColor("#0A4736"), Color.parseColor("#062C22"))
            ).apply {
                cornerRadius = dp(context, 20).toFloat()
                setStroke(dp(context, 1), Color.parseColor("#80F6D992"))
            }
            elevation = dp(context, 10).toFloat()
        }

        val badge = TextView(context).apply {
            text = "الله أكبر • حان وقت الصلاة"
            setTextColor(Color.parseColor("#F6D992"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val title = TextView(context).apply {
            text = "أذان $prayerName"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(context, 4), 0, dp(context, 2))
        }

        val subtitle = TextView(context).apply {
            text = muezzinName
            setTextColor(Color.parseColor("#D5EBE2"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            gravity = Gravity.CENTER
            maxLines = 2
            setPadding(0, 0, 0, dp(context, 12))
        }

        val buttonsRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            gravity = Gravity.CENTER
        }

        val stopBtn = Button(context).apply {
            text = "إيقاف الأذان"
            setTextColor(Color.parseColor("#062C22"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            isAllCaps = false
            minimumHeight = dp(context, 48)
            contentDescription = "إيقاف صوت الأذان وإغلاق النافذة"
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#F6D992"))
                cornerRadius = dp(context, 14).toFloat()
            }
            setOnClickListener {
                dismissInternal()
                onStopClicked()
            }
        }

        val openBtn = Button(context).apply {
            text = "فتح نور"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            isAllCaps = false
            minimumHeight = dp(context, 48)
            contentDescription = "فتح تطبيق نور"
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#2AFFFFFF"))
                cornerRadius = dp(context, 14).toFloat()
                setStroke(dp(context, 1), Color.parseColor("#66FFFFFF"))
            }
            setOnClickListener {
                dismissInternal()
                runCatching {
                    val intent = Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    }
                    context.startActivity(intent)
                }
            }
        }

        val stopParams = LinearLayout.LayoutParams(0, dp(context, 48), 1.4f).apply {
            marginEnd = dp(context, 8)
        }
        val openParams = LinearLayout.LayoutParams(0, dp(context, 48), 1f)
        buttonsRow.addView(stopBtn, stopParams)
        buttonsRow.addView(openBtn, openParams)

        card.addView(badge)
        card.addView(title)
        card.addView(subtitle)
        card.addView(buttonsRow)

        outer.addView(
            card,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )
        return outer
    }

    private fun dp(context: Context, value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            context.resources.displayMetrics
        ).toInt()
}
