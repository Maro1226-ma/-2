package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

import com.example.data.DEFAULT_SHARE_APP_LINK

fun shareArabicText(context: Context, text: String, title: String = "مشاركة") {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "$text\n\n— تطبيق نور")
    }
    context.startActivity(Intent.createChooser(intent, title))
}

fun shareApp(context: Context, appLink: String = DEFAULT_SHARE_APP_LINK) {
    val resolvedLink = appLink.trim().ifBlank { DEFAULT_SHARE_APP_LINK }
    val message = buildString {
        appendLine("جرّب تطبيق «نور» — رفيقك الإسلامي اليومي 🌙")
        appendLine()
        appendLine("• مواقيت الصلاة مع تنبيه اقتراب الأذان والأذان لجميع الصلوات")
        appendLine("• القرآن الكريم كاملاً (60 حزباً للتحفيظ والاختبار أوفلاين)، صحيح البخاري ومسلم، ومؤذنون بدون تكرار")
        appendLine("• خاصية الذكر الصوتي بالخلفية مع دعم عدة لغات (العربية، الفرنسية، الإنجليزية)")
        appendLine("• موسوعة 500 دعاء والأذكار اليومية والسبحة الإلكترونية وبوصلة القبلة")
        appendLine("• صحيح البخاري، فحص صحة الحديث، السيرة النبوية، الفقه والتجويد")
        appendLine("• ابني جنتك، حاسب نفسك، ذكّرني، التقويم الهجري، وأكثر من 500 سؤال وجواب")
        appendLine()
        appendLine("رابط تحميل التطبيق:")
        appendLine(resolvedLink)
        appendLine()
        append("الدالّ على الخير كفاعله، شاركه مع من تحب 🤍")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "تطبيق نور — رفيقك الإسلامي اليومي")
        putExtra(Intent.EXTRA_TEXT, message)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة تطبيق نور"))
}

@Suppress("DEPRECATION")
fun performGentleHaptic(context: Context, enabled: Boolean, strong: Boolean = false) {
    if (!enabled) return
    try {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val duration = if (strong) 65L else 18L
                val amplitude = if (strong) 180 else 90
                vibrator.vibrate(VibrationEffect.createOneShot(duration, amplitude))
            } else {
                vibrator.vibrate(if (strong) 65L else 18L)
            }
        }
    } catch (_: Exception) {
        // Ignore gracefully on devices without vibrator support
    }
}
