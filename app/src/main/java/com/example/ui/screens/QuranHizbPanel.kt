package com.example.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HizbAudioCache
import com.example.data.HizbAyahItem
import com.example.data.QuranHizbData
import com.example.data.VoiceDhikrAudioCache
import com.example.data.VoiceDhikrCatalog
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.FileInputStream

@Composable
fun HizbRepetitionPanel(
    selectedReciterId: String,
    onSelectReciter: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val noorColors = LocalNoorColors.current

    var selectedHizbNum by remember { mutableIntStateOf(60) }
    var activeReciterId by remember(selectedReciterId) {
        mutableStateOf(VoiceDhikrCatalog.findReciterById(selectedReciterId).id)
    }
    var ayahs by remember { mutableStateOf<List<HizbAyahItem>>(emptyList()) }
    var isLoadingText by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }

    var isDownloading by remember { mutableStateOf(false) }
    var downloadDone by remember { mutableIntStateOf(0) }
    var downloadTotal by remember { mutableIntStateOf(0) }
    var isOfflineReady by remember { mutableStateOf(false) }

    var repeatTarget by remember { mutableIntStateOf(3) } // 0 = infinite
    var currentIndex by remember { mutableIntStateOf(0) }
    var currentRepeatDone by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var playError by remember { mutableStateOf<String?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    val hizb = remember(selectedHizbNum) { QuranHizbData.getHizb(selectedHizbNum) }

    fun releasePlayer() {
        runCatching {
            player?.stop()
            player?.reset()
            player?.release()
        }
        player = null
        isPlaying = false
    }

    DisposableEffect(Unit) {
        onDispose { releasePlayer() }
    }

    LaunchedEffect(selectedHizbNum, activeReciterId) {
        releasePlayer()
        currentIndex = 0
        currentRepeatDone = 0
        isLoadingText = true
        loadError = null
        isOfflineReady = withContext(Dispatchers.IO) {
            HizbAudioCache.isHizbFullyDownloaded(context, selectedHizbNum, activeReciterId)
        }
        HizbAudioCache.loadHizbText(context, selectedHizbNum)
            .onSuccess {
                ayahs = it
                isLoadingText = false
            }
            .onFailure {
                ayahs = emptyList()
                isLoadingText = false
                loadError = "اتصل بالإنترنت مرة واحدة لتحميل آيات هذا الحزب، وبعدها يعمل مجاناً بدون إنترنت."
            }
    }

    fun playAyahAt(index: Int, repeatAttempt: Int) {
        if (ayahs.isEmpty() || index !in ayahs.indices) {
            releasePlayer()
            return
        }
        val item = ayahs[index]
        currentIndex = index
        currentRepeatDone = repeatAttempt
        playError = null
        isPlaying = true

        scope.launch {
            val cachedFile = withContext(Dispatchers.IO) {
                VoiceDhikrAudioCache.downloadOrGetCached(context, activeReciterId, item.fileName)
            }
            releasePlayer()
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setOnPreparedListener {
                    isPlaying = true
                    it.start()
                }
                setOnCompletionListener {
                    val nextRep = repeatAttempt + 1
                    if (repeatTarget == 0 || nextRep < repeatTarget) {
                        playAyahAt(index, nextRep)
                    } else if (index + 1 < ayahs.size) {
                        playAyahAt(index + 1, 0)
                    } else {
                        releasePlayer()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    isPlaying = false
                    playError = "تعذّر تشغيل صوت الآية — جرّب تحميل الحزب أو التحقق من الاتصال."
                    true
                }
            }
            player = mp
            runCatching {
                if (cachedFile != null) {
                    FileInputStream(cachedFile).use { mp.setDataSource(it.fd) }
                } else {
                    val reciter = VoiceDhikrCatalog.findReciterById(activeReciterId)
                    mp.setDataSource(VoiceDhikrAudioCache.urlFor(reciter, item.fileName))
                }
                mp.prepareAsync()
            }.onFailure {
                isPlaying = false
                playError = "تعذّر تحميل الصوت."
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "التحفيظ بالتكرار — 60 حزباً كاملاً",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = hizb.titleAr + " (الجزء ${hizb.juz})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    // 60 Hizb horizontal picker
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (num in 1..60) {
                            FilterChip(
                                selected = selectedHizbNum == num,
                                onClick = { selectedHizbNum = num },
                                label = { Text("حزب $num") }
                            )
                        }
                    }

                    // Reciter chips
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VoiceDhikrCatalog.reciters.forEach { rec ->
                            FilterChip(
                                selected = activeReciterId == rec.id,
                                onClick = {
                                    activeReciterId = rec.id
                                    onSelectReciter(rec.id)
                                },
                                label = { Text(rec.nameAr.split(" ").take(2).joinToString(" ")) }
                            )
                        }
                    }

                    // Repeat count chips
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("التكرار:", style = MaterialTheme.typography.labelLarge)
                        listOf(1, 2, 3, 5, 7, 10, 0).forEach { count ->
                            FilterChip(
                                selected = repeatTarget == count,
                                onClick = { repeatTarget = count },
                                label = { Text(if (count == 0) "∞" else "${count}x") }
                            )
                        }
                    }

                    // Offline Download Row
                    if (isDownloading) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(
                                progress = {
                                    if (downloadTotal > 0) downloadDone.toFloat() / downloadTotal.toFloat() else 0f
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "جاري تحميل الحزب $selectedHizbNum: $downloadDone / $downloadTotal آية...",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                isDownloading = true
                                downloadDone = 0
                                downloadTotal = QuranHizbData.ayahCoordsForHizb(hizb).size
                                scope.launch {
                                    HizbAudioCache.downloadHizbForOffline(
                                        context = context,
                                        hizbNumber = selectedHizbNum,
                                        reciterId = activeReciterId
                                    ) { done, total ->
                                        downloadDone = done
                                        downloadTotal = total
                                    }.onSuccess {
                                        isOfflineReady = HizbAudioCache.isHizbFullyDownloaded(context, selectedHizbNum, activeReciterId)
                                        if (ayahs.isEmpty()) {
                                            HizbAudioCache.loadHizbText(context, selectedHizbNum).onSuccess { ayahs = it }
                                        }
                                    }
                                    isDownloading = false
                                }
                            },
                            enabled = !isOfflineReady,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = if (isOfflineReady) Icons.Rounded.CheckCircle else Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                if (isOfflineReady) "الحزب $selectedHizbNum محمّل — يعمل مجاناً بدون إنترنت"
                                else "تحميل الحزب $selectedHizbNum للعمل بدون إنترنت (مجاناً)"
                            )
                        }
                    }

                    // Audio Transport Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (currentIndex > 0) playAyahAt(currentIndex - 1, 0) }) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "الآية السابقة")
                        }
                        Button(
                            onClick = {
                                if (isPlaying) releasePlayer()
                                else playAyahAt(currentIndex, 0)
                            },
                            enabled = ayahs.isNotEmpty(),
                            shape = RoundedCornerShape(50)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل"
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                if (isPlaying) "إيقاف (${currentRepeatDone + 1}/${if (repeatTarget == 0) "∞" else repeatTarget})"
                                else "ابدأ التكرار"
                            )
                        }
                        IconButton(onClick = { if (currentIndex + 1 < ayahs.size) playAyahAt(currentIndex + 1, 0) }) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "الآية التالية")
                        }
                        IconButton(onClick = { releasePlayer() }) {
                            Icon(Icons.Rounded.Stop, contentDescription = "إيقاف كامل")
                        }
                    }

                    if (playError != null) {
                        Text(playError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        if (isLoadingText) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        } else if (loadError != null) {
            item {
                Text(loadError.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(16.dp))
            }
        } else {
            itemsIndexed(ayahs, key = { idx, it -> "${it.surahNumber}_${it.ayahNumber}_$idx" }) { idx, a ->
                val isCurrent = idx == currentIndex
                Card(
                    onClick = { playAyahAt(idx, 0) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCurrent) noorColors.goldContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, if (isCurrent) noorColors.gold else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${a.surahNameAr} • الآية ${a.ayahNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = a.text,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                lineHeight = 38.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}

@Composable
fun HizbTestMemorizationPanel(
    onAwardPoints: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val noorColors = LocalNoorColors.current

    var selectedHizbNum by remember { mutableIntStateOf(60) }
    var testMode by remember { mutableIntStateOf(0) } // 0 = Hide words, 1 = Next ayah quiz
    var ayahs by remember { mutableStateOf<List<HizbAyahItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }

    var hideWords by remember { mutableStateOf(true) }
    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var score by remember { mutableIntStateOf(0) }
    var answered by remember { mutableIntStateOf(0) }

    val hizb = remember(selectedHizbNum) { QuranHizbData.getHizb(selectedHizbNum) }

    LaunchedEffect(selectedHizbNum) {
        isLoading = true
        loadError = null
        quizIdx = 0
        selectedOption = -1
        HizbAudioCache.loadHizbText(context, selectedHizbNum)
            .onSuccess {
                ayahs = it
                isLoading = false
            }
            .onFailure {
                ayahs = emptyList()
                isLoading = false
                loadError = "اتصل بالإنترنت مرة واحدة لتحميل آيات هذا الحزب للاختبار أوفلاين."
            }
    }

    val quizOptions = remember(ayahs, quizIdx) {
        if (ayahs.size < 4 || quizIdx + 1 >= ayahs.size) emptyList()
        else {
            val correct = ayahs[quizIdx + 1]
            val distractors = ayahs.filter { it != correct && it != ayahs[quizIdx] }.shuffled().take(3)
            (listOf(correct) + distractors).shuffled()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().widthIn(max = 640.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "اختبر حفظك — 60 حزباً كاملاً",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${hizb.titleAr} • النتيجة: $score / $answered",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (num in 1..60) {
                            FilterChip(
                                selected = selectedHizbNum == num,
                                onClick = { selectedHizbNum = num },
                                label = { Text("حزب $num") }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = testMode == 0,
                            onClick = { testMode = 0 },
                            label = { Text("إخفاء الكلمات") }
                        )
                        FilterChip(
                            selected = testMode == 1,
                            onClick = { testMode = 1; selectedOption = -1 },
                            label = { Text("اختر الآية التالية") }
                        )
                    }
                }
            }
        }

        if (isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        } else if (loadError != null) {
            item {
                Text(loadError.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(16.dp))
            }
        } else if (testMode == 0) {
            item {
                Button(
                    onClick = { hideWords = !hideWords },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(if (hideWords) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff, contentDescription = null)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(if (hideWords) "إظهار الآيات للمراجعة" else "إخفاء الكلمات للتسميع")
                }
            }
            itemsIndexed(ayahs, key = { idx, it -> "t_${it.surahNumber}_${it.ayahNumber}_$idx" }) { _, a ->
                val displayText = if (hideWords) {
                    val words = a.text.split(" ")
                    if (words.size > 3) words.take(2).joinToString(" ") + "  ••••••  " + words.last()
                    else "••••••"
                } else a.text

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${a.surahNameAr} • آية ${a.ayahNumber}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = displayText,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily, fontSize = 21.sp, lineHeight = 36.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        } else if (quizOptions.isNotEmpty()) {
            val promptAyah = ayahs[quizIdx]
            val correctAyah = ayahs[quizIdx + 1]
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = noorColors.goldContainer.copy(alpha = 0.45f)),
                    border = BorderStroke(1.dp, noorColors.gold.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("ما هي الآية التي تلي هذه الآية؟ (${promptAyah.surahNameAr} ${promptAyah.ayahNumber})", style = MaterialTheme.typography.labelLarge, color = noorColors.onGoldContainer)
                        Text(
                            text = promptAyah.text,
                            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = AmiriFontFamily, lineHeight = 40.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            itemsIndexed(quizOptions) { idx, option ->
                val isSelected = selectedOption == idx
                val isCorrect = option == correctAyah
                val borderCol = when {
                    selectedOption == -1 -> MaterialTheme.colorScheme.outlineVariant
                    isCorrect -> MaterialTheme.colorScheme.primary
                    isSelected -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                Surface(
                    onClick = {
                        if (selectedOption == -1) {
                            selectedOption = idx
                            answered++
                            if (isCorrect) {
                                score++
                                onAwardPoints(10L)
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, borderCol),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = option.text,
                        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = AmiriFontFamily, fontSize = 19.sp, lineHeight = 32.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            item {
                OutlinedButton(
                    onClick = {
                        quizIdx = (quizIdx + 1) % (ayahs.size - 1).coerceAtLeast(1)
                        selectedOption = -1
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("السؤال التالي")
                }
            }
        }
        item { Spacer(modifier = Modifier.height(14.dp)) }
    }
}
