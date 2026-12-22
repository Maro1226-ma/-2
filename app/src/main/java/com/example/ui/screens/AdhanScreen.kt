package com.example.ui.screens

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.LockClock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.AdhanData
import com.example.data.MuezzinInfo
import com.example.data.PrayerType
import com.example.data.VoiceDhikrCatalog
import com.example.ui.NoorUiState
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors

@Composable
fun AdhanScreen(
    state: NoorUiState,
    onSelectMuezzin: (MuezzinInfo) -> Unit,
    onPlayOrStop: (MuezzinInfo) -> Unit,
    onTogglePrayerAlert: (PrayerType, Boolean) -> Unit,
    onEnableAllPrayers: (Boolean) -> Unit = {},
    onTogglePreAdhan: (Boolean) -> Unit = {},
    onSelectPreAdhanMinutes: (Int) -> Unit = {},
    onTogglePrayerShade: (Boolean) -> Unit = {},
    onRefreshPrayerShade: () -> Unit = {},
    onRefreshCatalog: () -> Unit,
    onTestBackgroundAdhan: () -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val noorColors = LocalNoorColors.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("الكل") }
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var permRefreshTick by remember { mutableIntStateOf(0) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permRefreshTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permRefreshTick++
        if (granted) {
            pendingNotificationAction?.invoke()
        }
        pendingNotificationAction = null
    }

    fun runWithNotificationPermission(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                action()
            } else {
                pendingNotificationAction = action
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            action()
        }
    }

    fun requestAlertToggle(type: PrayerType, enable: Boolean) {
        if (!enable) {
            onTogglePrayerAlert(type, false)
            return
        }
        runWithNotificationPermission { onTogglePrayerAlert(type, true) }
    }

    val selectedMuezzin = remember(state.muezzins, state.prefs.selectedMuezzinId) {
        AdhanData.findById(state.muezzins, state.prefs.selectedMuezzinId)
    }

    val filtered = remember(state.muezzins, selectedCategory, searchQuery) {
        val q = searchQuery.trim()
        state.muezzins.filter { m ->
            val matchCat = selectedCategory == "الكل" || m.category == selectedCategory
            val matchQuery = q.isEmpty() ||
                m.nameAr.contains(q, ignoreCase = true) ||
                m.locationAr.contains(q, ignoreCase = true) ||
                m.category.contains(q, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SubScreenTopBar(
            title = "الأذان والمؤذنون",
            subtitle = "${state.muezzins.size} أذان ومؤذن متاح",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = onRefreshCatalog,
                    modifier = Modifier.testTag("adhan_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "تحديث قائمة المؤذنين",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val isPlayingSelected = state.adhanPlayerState.currentId == selectedMuezzin.id &&
                    state.adhanPlayerState.isPlaying
                val isBufferingSelected = state.adhanPlayerState.currentId == selectedMuezzin.id &&
                    state.adhanPlayerState.isBuffering

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF0A4736), Color(0xFF0D5943), Color(0xFF073226))
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0x33F6D992)
                                ) {
                                    Text(
                                        text = "المؤذن الافتراضي المختار",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFF6D992),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = selectedMuezzin.nameAr,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${selectedMuezzin.locationAr} • ${state.muezzins.size} تسجيلاً",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFCDE5DC)
                                )
                            }

                            Spacer(modifier = Modifier.size(12.dp))

                            Surface(
                                onClick = { onPlayOrStop(selectedMuezzin) },
                                shape = CircleShape,
                                color = Color(0xFFF6D992),
                                modifier = Modifier
                                    .size(56.dp)
                                    .testTag("adhan_play_selected")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    when {
                                        isBufferingSelected -> CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            color = Color(0xFF073226),
                                            strokeWidth = 2.5.dp
                                        )
                                        isPlayingSelected -> Icon(
                                            imageVector = Icons.Rounded.Stop,
                                            contentDescription = "إيقاف الأذان",
                                            tint = Color(0xFF073226),
                                            modifier = Modifier.size(28.dp)
                                        )
                                        else -> Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "تشغيل الأذان",
                                            tint = Color(0xFF073226),
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (state.adhanPlayerState.error != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.adhanPlayerState.error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            if (state.isLoadingMuezzins) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "جارٍ تحميل مكتبة الأذان العالمية…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (state.muezzinsError != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = noorColors.goldContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.muezzinsError,
                            style = MaterialTheme.typography.bodySmall,
                            color = noorColors.onGoldContainer,
                            modifier = Modifier.padding(12.dp)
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
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = noorColors.gold,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "تنبيه الأذان اليومي للصلوات",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        val obligatoryNames = remember {
                            PrayerType.entries.filter { it.isObligatory }.map { it.name }.toSet()
                        }
                        val allFiveEnabled = obligatoryNames.all { it in state.prefs.enabledAdhanPrayers }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (allFiveEnabled) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                1.dp,
                                if (allFiveEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    if (allFiveEnabled) onEnableAllPrayers(false)
                                    else runWithNotificationPermission { onEnableAllPrayers(true) }
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "تفعيل المؤذن لجميع الصلوات الخمس",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "يؤذن تلقائياً في الفجر والظهر والعصر والمغرب والعشاء",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = allFiveEnabled,
                                    onCheckedChange = { enable ->
                                        if (enable) runWithNotificationPermission { onEnableAllPrayers(true) }
                                        else onEnableAllPrayers(false)
                                    },
                                    modifier = Modifier.testTag("adhan_enable_all_switch")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            state.daySchedule.entries.filter { it.type.isObligatory }.forEach { entry ->
                                val enabled = entry.type.name in state.prefs.enabledAdhanPrayers
                                FilterChip(
                                    selected = enabled,
                                    onClick = { requestAlertToggle(entry.type, !enabled) },
                                    label = {
                                        Text(
                                            text = "${entry.type.nameAr} ${entry.formattedTime}",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (enabled) Icons.Rounded.NotificationsActive else Icons.Outlined.NotificationsActive,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("adhan_alert_${entry.type.name.lowercase()}")
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    val next = !state.prefs.preAdhanAlertEnabled
                                    if (next) runWithNotificationPermission { onTogglePreAdhan(true) }
                                    else onTogglePreAdhan(false)
                                }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "تنبيه اقتراب وقت الأذان",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "إشعار قبل كل صلاة بـ ${state.prefs.preAdhanMinutesBefore} دقائق للاستعداد للوضوء",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.prefs.preAdhanAlertEnabled,
                                onCheckedChange = { enable ->
                                    if (enable) runWithNotificationPermission { onTogglePreAdhan(true) }
                                    else onTogglePreAdhan(false)
                                },
                                modifier = Modifier.testTag("pre_adhan_alert_switch")
                            )
                        }

                        if (state.prefs.preAdhanAlertEnabled) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                VoiceDhikrCatalog.preAdhanMinuteOptions.forEach { mins ->
                                    val selected = state.prefs.preAdhanMinutesBefore == mins
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectPreAdhanMinutes(mins) },
                                        label = {
                                            Text(
                                                text = "قبل $mins د",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier.testTag("pre_adhan_minutes_$mins")
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    val next = !state.prefs.prayerShadeNotificationEnabled
                                    if (next) runWithNotificationPermission { onTogglePrayerShade(true) }
                                    else onTogglePrayerShade(false)
                                }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "شريط الأذان والتاريخ في الإشعارات",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "عند سحب لوحة الإشعارات يظهر وقت الأذان القادم، العدّاد المتبقي والتاريخ الهجري والميلادي",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = state.prefs.prayerShadeNotificationEnabled,
                                onCheckedChange = { enable ->
                                    if (enable) runWithNotificationPermission { onTogglePrayerShade(true) }
                                    else onTogglePrayerShade(false)
                                },
                                modifier = Modifier.testTag("prayer_shade_switch")
                            )
                        }

                        if (state.prefs.prayerShadeNotificationEnabled) {
                            OutlinedButton(
                                onClick = {
                                    runWithNotificationPermission { onRefreshPrayerShade() }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("prayer_shade_refresh_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("عرض / تحديث الشريط في الإشعارات الآن")
                            }
                        }

                        Text(
                            text = "يعمل الأذان كمنبّه صوتي مع شاشة كاملة فوق القفل حتى عند إطفاء الشاشة، ويحفظ صوت المؤذن على الهاتف مع نغمة احتياطية عند انقطاع الإنترنت.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = { runWithNotificationPermission { onTestBackgroundAdhan() } },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("adhan_test_background_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "اختبار الأذان في الخلفية",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        val notifEnabled = remember(context, permRefreshTick) {
                            val runtimeGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                            runtimeGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
                        }
                        val fullScreenAllowed = remember(context, permRefreshTick) {
                            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                            Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE ||
                                (nm?.canUseFullScreenIntent() == true)
                        }
                        val canScheduleExact = remember(context, permRefreshTick) {
                            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
                            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                                (am?.canScheduleExactAlarms() == true)
                        }
                        val ignoringBatteryOpt = remember(context, permRefreshTick) {
                            val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                            pm?.isIgnoringBatteryOptimizations(context.packageName) == true
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Text(
                            text = "حالة الصلاحيات للعمل والشاشة مطفأة",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        PermissionStatusRow(
                            title = "الإشعارات",
                            granted = notifEnabled,
                            actionLabel = "تفعيل",
                            testTag = "perm_notifications_button",
                            onAction = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    runCatching {
                                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        }
                                        context.startActivity(intent)
                                    }
                                }
                            }
                        )

                        val overlayAllowed = remember(context, permRefreshTick) {
                            Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)
                        }

                        PermissionStatusRow(
                            title = "الإظهار فوق شاشة القفل",
                            granted = fullScreenAllowed,
                            actionLabel = "فتح الإعداد",
                            testTag = "perm_fullscreen_button",
                            onAction = {
                                runCatching {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                                        val intent = Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                        context.startActivity(intent)
                                    }
                                }.onFailure {
                                    runCatching {
                                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                        context.startActivity(intent)
                                    }
                                }
                            }
                        )

                        PermissionStatusRow(
                            title = "الإظهار فوق التطبيقات الأخرى",
                            granted = overlayAllowed,
                            actionLabel = "تفعيل",
                            testTag = "perm_overlay_button",
                            onAction = {
                                runCatching {
                                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                    context.startActivity(intent)
                                }.onFailure {
                                    runCatching {
                                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                        context.startActivity(intent)
                                    }
                                }
                            }
                        )

                        PermissionStatusRow(
                            title = "المنبّهات الدقيقة",
                            granted = canScheduleExact,
                            actionLabel = "تفعيل",
                            testTag = "perm_exact_alarm_button",
                            onAction = {
                                runCatching {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                        context.startActivity(intent)
                                    }
                                }.onFailure {
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                                    }
                                }
                            }
                        )

                        PermissionStatusRow(
                            title = "تحسين البطارية (دون تقييد)",
                            granted = ignoringBatteryOpt,
                            actionLabel = "فتح الإعداد",
                            testTag = "perm_battery_button",
                            onAction = {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                                }
                            }
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث عن مؤذن أو مسجد أو بلد…") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Outlined.Clear, contentDescription = "مسح البحث")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("adhan_search_field")
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdhanData.categories.forEach { cat ->
                        val selected = selectedCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { muezzin ->
                val isSelected = state.prefs.selectedMuezzinId == muezzin.id
                val isPlaying = state.adhanPlayerState.currentId == muezzin.id && state.adhanPlayerState.isPlaying
                val isBuffering = state.adhanPlayerState.currentId == muezzin.id && state.adhanPlayerState.isBuffering

                MuezzinRowCard(
                    muezzin = muezzin,
                    isSelected = isSelected,
                    isPlaying = isPlaying,
                    isBuffering = isBuffering,
                    onSelect = { onSelectMuezzin(muezzin) },
                    onPlayOrStop = { onPlayOrStop(muezzin) }
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = noorColors.goldContainer.copy(alpha = 0.48f)
                    ),
                    border = BorderStroke(1.dp, noorColors.gold.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "كلمات الأذان المبارك",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = noorColors.onGoldContainer
                        )
                        Text(
                            text = AdhanData.adhanText,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                lineHeight = 36.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "الدعاء بعد الأذان",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = noorColors.gold
                        )
                        Text(
                            text = AdhanData.duaAfterAdhan,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 19.sp,
                                lineHeight = 34.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun MuezzinRowCard(
    muezzin: MuezzinInfo,
    isSelected: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onSelect: () -> Unit,
    onPlayOrStop: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = when {
            isPlaying -> MaterialTheme.colorScheme.primary
            isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else -> MaterialTheme.colorScheme.outlineVariant
        },
        label = "muezzinBorder"
    )

    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("muezzin_row_${muezzin.id}")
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
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isPlaying) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = if (isPlaying) MaterialTheme.colorScheme.onPrimary
                        else if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = muezzin.nameAr,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = if (isSelected || isPlaying) FontWeight.Bold else FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${muezzin.locationAr} • ${muezzin.category}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onPlayOrStop,
                modifier = Modifier.testTag("muezzin_play_${muezzin.id}")
            ) {
                when {
                    isBuffering -> CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    isPlaying -> Icon(
                        imageVector = Icons.Rounded.Stop,
                        contentDescription = "إيقاف",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    else -> Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "استماع",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionStatusRow(
    title: String,
    granted: Boolean,
    actionLabel: String,
    testTag: String,
    onAction: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (granted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                    contentDescription = if (granted) "مفعّل" else "يحتاج تفعيل",
                    tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (granted) "مفعّل" else "غير مفعّل — اضغط للتفعيل",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }

            if (!granted) {
                OutlinedButton(
                    onClick = onAction,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag(testTag)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
