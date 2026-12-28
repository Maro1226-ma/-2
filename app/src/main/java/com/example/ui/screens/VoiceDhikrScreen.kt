package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.VoiceDhikrCatalog
import com.example.ui.NoorUiState
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors
import java.util.Locale

@Composable
fun VoiceDhikrScreen(
    state: NoorUiState,
    onToggleEnabled: (Boolean) -> Unit,
    onSelectInterval: (Int) -> Unit,
    onSelectRandomMode: (Boolean) -> Unit,
    onTogglePhrase: (String) -> Unit,
    onSaveCustomPhrase: (String) -> Unit,
    onChangeSpeechRate: (Float) -> Unit,
    onSpeakNow: (String?) -> Unit,
    onStopSpeaking: () -> Unit,
    onSelectLanguage: (String) -> Unit = {},
    onSelectReciter: (String) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val noorColors = LocalNoorColors.current
    val prefs = state.prefs

    var customInput by remember(prefs.voiceDhikrCustomText) {
        mutableStateOf(prefs.voiceDhikrCustomText)
    }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onToggleEnabled(true)
    }

    fun requestEnableVoiceDhikr(enable: Boolean) {
        if (!enable) {
            onToggleEnabled(false)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) onToggleEnabled(true)
            else notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onToggleEnabled(true)
        }
    }

    val remMin = state.voiceDhikrRemainingSec / 60
    val remSec = state.voiceDhikrRemainingSec % 60
    val countdownText = String.format(Locale.US, "%02d:%02d", remMin, remSec)

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SubScreenTopBar(
            title = "الذكر الصوتي التلقائي",
            subtitle = "يعمل كل ${prefs.voiceDhikrIntervalMinutes} دقائق حتى والشاشة مطفأة",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = if (prefs.voiceDhikrEnabled) {
                                        listOf(Color(0xFF0A4736), Color(0xFF106048), Color(0xFF073125))
                                    } else {
                                        listOf(Color(0xFF283A35), Color(0xFF1E2D29))
                                    }
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x33F6D992)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.RecordVoiceOver,
                                            contentDescription = null,
                                            tint = Color(0xFFF6D992),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = if (prefs.voiceDhikrEnabled) "الذكر الصوتي مفعّل" else "الذكر الصوتي متوقف",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                        Text(
                                            text = "كل ${prefs.voiceDhikrIntervalMinutes} دقائق • ${prefs.voiceDhikrTotalPlayed} مرة",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFCDE5DC)
                                        )
                                    }
                                }

                                Switch(
                                    checked = prefs.voiceDhikrEnabled,
                                    onCheckedChange = { requestEnableVoiceDhikr(it) },
                                    modifier = Modifier.testTag("voice_dhikr_master_switch")
                                )
                            }

                            if (prefs.voiceDhikrEnabled) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0x28FFFFFF),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "الذكر القادم بعد",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(0xFFDDEEE7)
                                        )
                                        Text(
                                            text = countdownText,
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontFeatureSettings = "tnum",
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color(0xFFF6D992)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onSpeakNow(null) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFF6D992),
                                        contentColor = Color(0xFF073125)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("voice_dhikr_test_button")
                                ) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("جرّب الصوت الآن", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                                }

                                if (state.voiceTtsState.isSpeaking) {
                                    OutlinedButton(
                                        onClick = onStopSpeaking,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
                                    ) {
                                        Icon(Icons.Rounded.Stop, contentDescription = "إيقاف", tint = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (state.voiceTtsState.error != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = noorColors.goldContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = noorColors.gold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = state.voiceTtsState.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = noorColors.onGoldContainer
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA))
                                        }.onFailure {
                                            runCatching {
                                                context.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("voice_install_arabic_button")
                                ) {
                                    Text(
                                        text = "تثبيت صوت اللغة العربية",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent("com.android.settings.TTS_SETTINGS"))
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("voice_tts_settings_button")
                                ) {
                                    Text(
                                        text = "إعدادات الصوت",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "لغة الصوت والأذكار",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VoiceDhikrCatalog.languageOptions.forEach { lang ->
                                val selected = prefs.voiceDhikrLanguage == lang.code
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectLanguage(lang.code) },
                                    label = { Text(lang.label, style = MaterialTheme.typography.labelLarge) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("voice_lang_${lang.code}")
                                )
                            }
                        }

                        if (prefs.voiceDhikrLanguage == "ar") {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "اختر صوت القارئ (صوت ذكوري حقيقي)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "تُشغَّل الأذكار والآيات المباركة بصوت القارئ الذي تختاره وتُحفظ للعمل بدون إنترنت",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                VoiceDhikrCatalog.reciters.forEach { reciter ->
                                    val selected = prefs.voiceDhikrReciterId == reciter.id
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectReciter(reciter.id) },
                                        label = { Text(reciter.nameAr, style = MaterialTheme.typography.labelLarge) },
                                        leadingIcon = if (selected) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        } else null,
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier.testTag("voice_reciter_${reciter.id}")
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "الفاصل الزمني للتذكير",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VoiceDhikrCatalog.intervalOptions.forEach { min ->
                                val selected = prefs.voiceDhikrIntervalMinutes == min
                                val label = if (min == 60) "كل ساعة" else "كل $min د"
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectInterval(min) },
                                    label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("voice_interval_$min")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = prefs.voiceDhikrRandomMode,
                                onClick = { onSelectRandomMode(true) },
                                label = { Text("تبديل عشوائي بين المختارات") },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                            FilterChip(
                                selected = !prefs.voiceDhikrRandomMode,
                                onClick = { onSelectRandomMode(false) },
                                label = { Text("ترتيب متسلسل") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("سرعة الصوت", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                String.format(Locale.US, "%.2fx", prefs.voiceDhikrSpeechRate),
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = prefs.voiceDhikrSpeechRate,
                            onValueChange = onChangeSpeechRate,
                            valueRange = 0.70f..1.30f
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "أضف ذكراً مخصّصاً ليُقال بصوتك المختار",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = customInput,
                            onValueChange = { customInput = it },
                            placeholder = { Text("مثال: رَبِّ اغْفِرْ لِي وَلِوَالِدَيَّ") },
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("voice_custom_input")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onSaveCustomPhrase(customInput) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("حفظ الذكر المخصّص")
                            }
                            if (customInput.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { onSpeakNow(customInput.trim()) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = "استماع", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            item {
                var pickedSurah by remember { mutableStateOf(2) }
                var pickedAyah by remember { mutableStateOf(255) }
                val maxAyah = com.example.data.QuranHizbData.surahAyahCounts.getOrElse(pickedSurah) { 1 }.coerceAtLeast(1)
                val safeAyah = pickedAyah.coerceIn(1, maxAyah)
                val ayahFile = com.example.data.QuranHizbData.ayahFileName(pickedSurah, safeAyah)
                val surahTitle = state.surahList.firstOrNull { it.number == pickedSurah }?.nameAr ?: "سورة رقم $pickedSurah"

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "ذكر مخصّص بصوت القرآن الكريم",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "اختر أي سورة (1–114) وأي آية للاستماع لها بصوت القارئ المختار وحفظها أوفلاين (6,236 آية)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { pickedSurah = if (pickedSurah > 1) pickedSurah - 1 else 114; pickedAyah = 1 },
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("−") }
                            Text(
                                text = "$surahTitle ($pickedSurah)",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                            OutlinedButton(
                                onClick = { pickedSurah = if (pickedSurah < 114) pickedSurah + 1 else 1; pickedAyah = 1 },
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("+") }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { pickedAyah = if (safeAyah > 1) safeAyah - 1 else maxAyah },
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("−") }
                            Text(
                                text = "الآية $safeAyah من $maxAyah",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                            OutlinedButton(
                                onClick = { pickedAyah = if (safeAyah < maxAyah) safeAyah + 1 else 1 },
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("+") }
                        }
                        Button(
                            onClick = { onSpeakNow(ayahFile) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("تشغيل الآية بصوت القارئ")
                        }
                    }
                }
            }

            item {
                Text(
                    text = "اختر الأذكار التي تودّ سماعها",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            val displayPhrases = VoiceDhikrCatalog.localizedPhrases(prefs.voiceDhikrLanguage)
            items(displayPhrases, key = { it.id }) { phrase ->
                val selected = phrase.id in prefs.voiceDhikrSelectedIds
                Surface(
                    onClick = { onTogglePhrase(phrase.id) },
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voice_phrase_${phrase.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = phrase.shortLabel,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = phrase.spokenText,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 18.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (phrase.surahRef.isNotBlank()) {
                                    Text(
                                        text = phrase.surahRef,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onSpeakNow(phrase.spokenText) }) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = "تشغيل تجريبي",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "ملاحظة: يعمل الذكر الصوتي عبر خدمة خلفية مخصّصة حتى عند قفل الشاشة أو إغلاق التطبيق، مع أزرار (اذكر الآن / إيقاف) من شاشة القفل. كل ذكر صوتي يمنحك +5 نقاط حسنات.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}
