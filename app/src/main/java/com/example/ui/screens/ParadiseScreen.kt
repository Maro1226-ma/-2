package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Castle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EncyclopediaContent
import com.example.data.ParadiseItemDef
import com.example.ui.NoorUiState
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.performGentleHaptic
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors
import org.json.JSONArray
import org.json.JSONObject

private data class PlacedElement(val tool: String, val xFrac: Float, val yFrac: Float)

private fun parsePlacedElements(json: String): List<PlacedElement> {
    if (json.isBlank()) return emptyList()
    return runCatching {
        val arr = JSONArray(json)
        buildList(arr.length()) {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    PlacedElement(
                        tool = o.optString("t", "tree"),
                        xFrac = o.optDouble("x", 0.5).toFloat().coerceIn(0.05f, 0.95f),
                        yFrac = o.optDouble("y", 0.72).toFloat().coerceIn(0.45f, 0.94f)
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}

private fun encodePlacedElements(list: List<PlacedElement>): String {
    val arr = JSONArray()
    list.forEach { el ->
        arr.put(
            JSONObject()
                .put("t", el.tool)
                .put("x", el.xFrac.toDouble())
                .put("y", el.yFrac.toDouble())
        )
    }
    return arr.toString()
}

private val paradiseTools = listOf(
    "tree" to "شجرة",
    "palm" to "نخلة",
    "flower" to "روضة ورد",
    "fountain" to "نافورة",
    "lantern" to "قنديل",
    "bridge" to "جسر",
    "house" to "منزل",
    "palace" to "قصر",
    "mosque" to "مسجد"
)

private val skyThemes = listOf(
    0 to "فجر ذهبي",
    1 to "نهار مشرق",
    2 to "غروب وردي",
    3 to "ليل بالنجوم"
)

@Composable
fun ParadiseScreen(
    state: NoorUiState,
    onBuildItem: (String, Int) -> Unit,
    onSaveScene: (String) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val noorColors = LocalNoorColors.current
    val prefs = state.prefs

    var skyTheme by remember { mutableIntStateOf(0) }
    var selectedTool by remember { mutableStateOf("tree") }
    var placed by remember(prefs.paradiseSceneJson) {
        mutableStateOf(parsePlacedElements(prefs.paradiseSceneJson))
    }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "ابني جنتك",
            subtitle = "صمّم روضتك بيدك • المس الحديقة لإضافة المعالم",
            onBack = onBack,
            actions = {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = noorColors.goldContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Stars, contentDescription = null, tint = noorColors.gold, modifier = Modifier.size(16.dp))
                        Text(
                            text = "${prefs.hasanaatPoints}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                            color = noorColors.onGoldContainer
                        )
                    }
                }
            }
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sky & Time Theme Chips
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        skyThemes.forEach { (id, label) ->
                            FilterChip(
                                selected = skyTheme == id,
                                onClick = { skyTheme = id },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                // Live Interactive Visual Paradise Canvas Scene
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(270.dp)
                        ) {
                            ParadiseGardenCanvas(
                                skyTheme = skyTheme,
                                trees = prefs.paradiseTrees,
                                palms = prefs.paradisePalms,
                                houses = prefs.paradiseHouses,
                                rivers = prefs.paradiseRivers,
                                palaces = prefs.paradisePalaces,
                                customElements = placed,
                                onTapPlace = { xFrac, yFrac ->
                                    performGentleHaptic(context, prefs.hapticsEnabled, strong = false)
                                    val updated = (placed + PlacedElement(selectedTool, xFrac, yFrac)).takeLast(60)
                                    placed = updated
                                    onSaveScene(encodePlacedElements(updated))
                                },
                                modifier = Modifier.fillMaxSize()
                            )

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0x9906211A),
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "إجمالي المعالم: ${prefs.totalParadiseItems + placed.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFF6D992),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(shape = RoundedCornerShape(50), color = Color(0x8806211A)) {
                                    IconButton(
                                        onClick = {
                                            if (placed.isNotEmpty()) {
                                                val updated = placed.dropLast(1)
                                                placed = updated
                                                onSaveScene(encodePlacedElements(updated))
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Undo, contentDescription = "تراجع", tint = Color.White)
                                    }
                                }
                                Surface(shape = RoundedCornerShape(50), color = Color(0x8806211A)) {
                                    IconButton(
                                        onClick = {
                                            placed = emptyList()
                                            onSaveScene("")
                                        }
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "مسح التصميم", tint = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                // Interactive Placement Toolbar
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "أدوات التصميم التفاعلي (اختر أداة ثم المس الحديقة)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            paradiseTools.forEach { (id, label) ->
                                FilterChip(
                                    selected = selectedTool == id,
                                    onClick = { selectedTool = id },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }
                }

                // Inventory strip
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ParadiseCounterChip("أشجار", prefs.paradiseTrees, Modifier.weight(1f))
                        ParadiseCounterChip("نخيل", prefs.paradisePalms, Modifier.weight(1f))
                        ParadiseCounterChip("منازل", prefs.paradiseHouses, Modifier.weight(1f))
                        ParadiseCounterChip("وديان", prefs.paradiseRivers, Modifier.weight(1f))
                        ParadiseCounterChip("قصور", prefs.paradisePalaces, Modifier.weight(1f))
                    }
                }

                item {
                    Text(
                        text = "استبدل نقاط الطاعة بغِراس الجنة الدائمة",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(EncyclopediaContent.paradiseItems, key = { it.id }) { item ->
                    val canAfford = prefs.hasanaatPoints >= item.costPoints
                    ParadiseShopCard(
                        item = item,
                        canAfford = canAfford,
                        onBuild = {
                            performGentleHaptic(context, prefs.hapticsEnabled, strong = true)
                            onBuildItem(item.id, item.costPoints)
                        }
                    )
                }

                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = noorColors.gold)
                            Text(
                                text = "اجمع نقاط الطاعة من: الصلوات اليومية (+25)، جولات السبحة (+15)، إجابات المسابقة (+10)، حفظ القرآن (+50)، ومحاسبة النفس اليومية.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun ParadiseCounterChip(label: String, count: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.primary
            )
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ParadiseShopCard(
    item: ParadiseItemDef,
    canAfford: Boolean,
    onBuild: () -> Unit
) {
    val noorColors = LocalNoorColors.current
    val icon = when (item.id) {
        "tree", "palm" -> Icons.Rounded.Park
        "house" -> Icons.Rounded.Home
        "river" -> Icons.Rounded.Water
        else -> Icons.Rounded.Castle
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.titleAr,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily, fontSize = 19.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.descriptionAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "ذِكر مُلهم: ${item.dhikrHint}",
                    style = MaterialTheme.typography.labelSmall,
                    color = noorColors.gold
                )
            }

            Button(
                onClick = onBuild,
                enabled = canAfford,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("build_${item.id}")
            ) {
                Text("${item.costPoints}")
            }
        }
    }
}

@Composable
private fun ParadiseGardenCanvas(
    skyTheme: Int,
    trees: Int,
    palms: Int,
    houses: Int,
    rivers: Int,
    palaces: Int,
    customElements: List<PlacedElement>,
    onTapPlace: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures { offset ->
                if (size.width > 0 && size.height > 0) {
                    val xf = (offset.x / size.width.toFloat()).coerceIn(0.05f, 0.95f)
                    val yf = (offset.y / size.height.toFloat()).coerceIn(0.48f, 0.93f)
                    onTapPlace(xf, yf)
                }
            }
        }
    ) {
        val w = size.width
        val h = size.height

        val skyColors = when (skyTheme) {
            1 -> listOf(Color(0xFF1F7EA8), Color(0xFF6CC4D9), Color(0xFFDDF5E8))
            2 -> listOf(Color(0xFF47255B), Color(0xFFD96D68), Color(0xFFFAD390))
            3 -> listOf(Color(0xFF071626), Color(0xFF0E2F44), Color(0xFF1A4F5A))
            else -> listOf(Color(0xFF0E4D45), Color(0xFF2F8B78), Color(0xFFF3DCA4))
        }
        drawRect(brush = Brush.verticalGradient(colors = skyColors), size = size)

        if (skyTheme == 3) {
            val stars = listOf(0.12f to 0.14f, 0.28f to 0.22f, 0.44f to 0.10f, 0.62f to 0.18f, 0.78f to 0.12f, 0.88f to 0.26f, 0.35f to 0.31f, 0.71f to 0.29f)
            stars.forEach { (sx, sy) ->
                drawCircle(Color(0xFFFFF8D6), radius = 2.dp.toPx(), center = Offset(w * sx, h * sy))
            }
            // Crescent moon
            drawCircle(Color(0xFFFFF0B8), radius = 16.dp.toPx(), center = Offset(w * 0.20f, h * 0.22f))
            drawCircle(skyColors[0], radius = 13.dp.toPx(), center = Offset(w * 0.215f, h * 0.205f))
        } else {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFF6CF), Color(0x00F5D68B)),
                    center = Offset(w * 0.22f, h * 0.25f),
                    radius = h * 0.42f
                ),
                radius = h * 0.42f,
                center = Offset(w * 0.22f, h * 0.25f)
            )
        }

        // Distant mountains
        val mountain = Path().apply {
            moveTo(0f, h * 0.58f)
            lineTo(w * 0.18f, h * 0.40f)
            lineTo(w * 0.38f, h * 0.54f)
            lineTo(w * 0.65f, h * 0.38f)
            lineTo(w * 0.88f, h * 0.52f)
            lineTo(w, h * 0.44f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(mountain, color = if (skyTheme == 3) Color(0xFF0E3B3B) else Color(0xFF1A604D).copy(alpha = 0.75f))

        // Mid hills
        val farHill = Path().apply {
            moveTo(0f, h * 0.64f)
            quadraticTo(w * 0.25f, h * 0.46f, w * 0.55f, h * 0.60f)
            quadraticTo(w * 0.80f, h * 0.48f, w, h * 0.62f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(farHill, color = if (skyTheme == 3) Color(0xFF134D3E) else Color(0xFF1F7457))

        // Foreground lush meadow
        val nearHill = Path().apply {
            moveTo(0f, h * 0.72f)
            quadraticTo(w * 0.35f, h * 0.58f, w * 0.68f, h * 0.70f)
            quadraticTo(w * 0.88f, h * 0.63f, w, h * 0.74f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(nearHill, color = if (skyTheme == 3) Color(0xFF195E45) else Color(0xFF2D9358))

        // Flowing turquoise stream
        if (rivers > 0) {
            val stream = Path().apply {
                moveTo(w * 0.47f, h * 0.60f)
                cubicTo(w * 0.30f, h * 0.75f, w * 0.68f, h * 0.83f, w * 0.41f, h)
                lineTo(w * 0.65f, h)
                cubicTo(w * 0.84f, h * 0.81f, w * 0.45f, h * 0.74f, w * 0.55f, h * 0.60f)
                close()
            }
            drawPath(stream, brush = Brush.verticalGradient(listOf(Color(0xFFA7EEFF), Color(0xFF26A5C4))))
        }

        // Default earned items
        for (i in 0 until palaces.coerceAtMost(2)) {
            drawElement("palace", w * (0.48f + i * 0.24f), h * 0.60f)
        }
        for (i in 0 until houses.coerceAtMost(4)) {
            drawElement("house", w * (0.18f + i * 0.19f), h * 0.71f)
        }
        for (i in 0 until palms.coerceAtMost(6)) {
            drawElement("palm", w * (0.10f + i * 0.16f), h * (0.68f + (i % 2) * 0.08f))
        }
        for (i in 0 until trees.coerceAtMost(8)) {
            drawElement("tree", w * (0.06f + i * 0.125f), h * (0.78f + (i % 2) * 0.07f))
        }

        // User-placed interactive elements sorted by depth (y)
        customElements.sortedBy { it.yFrac }.forEach { el ->
            drawElement(el.tool, w * el.xFrac, h * el.yFrac)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawElement(tool: String, x: Float, y: Float) {
    when (tool) {
        "tree" -> {
            drawRect(Color(0xFF6D4C41), Offset(x - 2.5.dp.toPx(), y - 6.dp.toPx()), Size(5.dp.toPx(), 16.dp.toPx()))
            drawCircle(Color(0xFF14633E), 13.dp.toPx(), Offset(x, y - 12.dp.toPx()))
            drawCircle(Color(0xFF2EA368), 9.dp.toPx(), Offset(x - 3.dp.toPx(), y - 16.dp.toPx()))
            drawCircle(Color(0xFF56C987), 5.dp.toPx(), Offset(x + 4.dp.toPx(), y - 17.dp.toPx()))
        }
        "palm" -> {
            drawLine(Color(0xFF795548), Offset(x, y + 8.dp.toPx()), Offset(x + 4.dp.toPx(), y - 24.dp.toPx()), 4.dp.toPx())
            for (dx in listOf(-12f, -6f, 0f, 6f, 12f)) {
                drawCircle(Color(0xFF1C8752), 7.dp.toPx(), Offset(x + 4.dp.toPx() + dx.dp.toPx(), y - 24.dp.toPx() + kotlin.math.abs(dx) * 0.35f))
            }
        }
        "flower" -> {
            val colors = listOf(Color(0xFFFF7AA2), Color(0xFFFFD166), Color(0xFFFFFFFF), Color(0xFFF381FF))
            colors.forEachIndexed { idx, col ->
                drawCircle(col, 4.dp.toPx(), Offset(x + (idx - 1.5f) * 6.dp.toPx(), y + (idx % 2) * 3.dp.toPx()))
            }
        }
        "fountain" -> {
            drawOval(Color(0xFFE6EEF0), Offset(x - 18.dp.toPx(), y - 4.dp.toPx()), Size(36.dp.toPx(), 12.dp.toPx()))
            drawOval(Color(0xFF66D9F2), Offset(x - 14.dp.toPx(), y - 2.dp.toPx()), Size(28.dp.toPx(), 8.dp.toPx()))
            drawRect(Color(0xFFFAF6EB), Offset(x - 2.dp.toPx(), y - 18.dp.toPx()), Size(4.dp.toPx(), 18.dp.toPx()))
            drawCircle(Color(0xFFBFF4FF), 5.dp.toPx(), Offset(x, y - 20.dp.toPx()))
        }
        "lantern" -> {
            drawRect(Color(0xFF3E3529), Offset(x - 1.5.dp.toPx(), y - 24.dp.toPx()), Size(3.dp.toPx(), 28.dp.toPx()))
            drawCircle(Color(0x66FFE49B), 11.dp.toPx(), Offset(x, y - 25.dp.toPx()))
            drawCircle(Color(0xFFFFE590), 4.dp.toPx(), Offset(x, y - 25.dp.toPx()))
        }
        "bridge" -> {
            drawRoundRect(Color(0xFFC4A77D), Offset(x - 22.dp.toPx(), y - 6.dp.toPx()), Size(44.dp.toPx(), 8.dp.toPx()), CornerRadius(6.dp.toPx()))
            drawRoundRect(Color(0xFF8C6D46), Offset(x - 22.dp.toPx(), y - 10.dp.toPx()), Size(44.dp.toPx(), 3.dp.toPx()), CornerRadius(2.dp.toPx()))
        }
        "house" -> {
            drawRect(Color(0xFFF6EFE2), Offset(x - 15.dp.toPx(), y - 16.dp.toPx()), Size(30.dp.toPx(), 20.dp.toPx()))
            val roof = Path().apply {
                moveTo(x, y - 28.dp.toPx())
                lineTo(x - 19.dp.toPx(), y - 16.dp.toPx())
                lineTo(x + 19.dp.toPx(), y - 16.dp.toPx())
                close()
            }
            drawPath(roof, Color(0xFFC49234))
            drawRect(Color(0xFF0D5C46), Offset(x - 4.dp.toPx(), y - 7.dp.toPx()), Size(8.dp.toPx(), 11.dp.toPx()))
        }
        "mosque" -> {
            drawRect(Color(0xFFFAF6EE), Offset(x - 22.dp.toPx(), y - 18.dp.toPx()), Size(44.dp.toPx(), 24.dp.toPx()))
            drawCircle(Color(0xFF0D7A52), 14.dp.toPx(), Offset(x, y - 18.dp.toPx()))
            drawRect(Color(0xFFFAF6EE), Offset(x - 26.dp.toPx(), y - 34.dp.toPx()), Size(5.dp.toPx(), 40.dp.toPx()))
            drawCircle(Color(0xFFE0B45A), 3.dp.toPx(), Offset(x - 23.5.dp.toPx(), y - 36.dp.toPx()))
            drawCircle(Color(0xFFE0B45A), 3.dp.toPx(), Offset(x, y - 34.dp.toPx()))
        }
        else -> { // palace
            drawRoundRect(Color(0xFFFAF5E8), Offset(x - 26.dp.toPx(), y - 26.dp.toPx()), Size(52.dp.toPx(), 34.dp.toPx()), CornerRadius(4.dp.toPx()))
            drawCircle(Color(0xFFE0B45A), 17.dp.toPx(), Offset(x, y - 26.dp.toPx()))
            drawRect(Color(0xFFFAF5E8), Offset(x - 31.dp.toPx(), y - 42.dp.toPx()), Size(6.dp.toPx(), 50.dp.toPx()))
            drawRect(Color(0xFFFAF5E8), Offset(x + 25.dp.toPx(), y - 42.dp.toPx()), Size(6.dp.toPx(), 50.dp.toPx()))
            drawRect(Color(0xFF0D5C46), Offset(x - 6.dp.toPx(), y - 8.dp.toPx()), Size(12.dp.toPx(), 16.dp.toPx()))
        }
    }
}
