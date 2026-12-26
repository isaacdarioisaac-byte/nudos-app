package com.isaacbyte.nudosapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF17557F),
                    secondary = Color(0xFFF5B544),
                    surfaceVariant = Color(0xFFE8EEF3)
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NudosApp()
                }
            }
        }
    }
}

private fun difficultyLabel(d: Int): String = when (d) {
    1 -> "Fácil"
    2 -> "Media"
    else -> "Difícil"
}

@Composable
private fun NudosApp() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("nudos_app", Context.MODE_PRIVATE)
    }
    var favorites by remember {
        mutableStateOf(prefs.getStringSet("favs", emptySet())?.toSet() ?: emptySet())
    }
    fun toggleFavorite(name: String) {
        favorites = if (name in favorites) favorites - name else favorites + name
        prefs.edit().putStringSet("favs", favorites).apply()
    }

    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<String?>(null) }
    var favOnly by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Knot?>(null) }

    val categories = remember { knots.map { it.category }.distinct() }
    val filtered = remember(query, category, favOnly, favorites) {
        knots.filter { k ->
            (category == null || k.category == category) &&
                (!favOnly || k.name in favorites) &&
                (query.isBlank() ||
                    k.name.contains(query, true) ||
                    k.use.contains(query, true) ||
                    k.category.contains(query, true))
        }
    }

    val current = selected
    if (current != null) {
        KnotDetail(
            knot = current,
            isFavorite = current.name in favorites,
            onToggleFavorite = { toggleFavorite(current.name) },
            onBack = { selected = null }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Nudos", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text(
            "100 nudos paso a paso · funciona sin conexión",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Buscar nudo, uso o categoría") }
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = category == null,
                onClick = { category = null },
                label = { Text("Todos") }
            )
            categories.forEach { c ->
                FilterChip(
                    selected = category == c,
                    onClick = { category = if (category == c) null else c },
                    label = { Text(c) }
                )
            }
            FilterChip(
                selected = favOnly,
                onClick = { favOnly = !favOnly },
                label = { Text("★ Favoritos") }
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "${filtered.size} nudos",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (filtered.isEmpty()) {
            Text(
                "Ningún nudo coincide. Prueba otra búsqueda o desactiva Favoritos.",
                modifier = Modifier.padding(top = 24.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered) { knot ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { selected = knot },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    knot.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${knot.category} · ${difficultyLabel(knot.difficulty)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    knot.use,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            TextButton(onClick = { toggleFavorite(knot.name) }) {
                                Text(
                                    if (knot.name in favorites) "★" else "☆",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KnotDetail(
    knot: Knot,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { knot.steps.size })
    val scope = rememberCoroutineScope()
    var replayKey by remember(knot.name) { mutableIntStateOf(0) }
    val step = pagerState.currentPage

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("← Volver") }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onToggleFavorite) {
                Text(if (isFavorite) "★ Quitar de favoritos" else "☆ Añadir a favoritos")
            }
        }
        Text(knot.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "${knot.category} · Dificultad ${difficultyLabel(knot.difficulty)} · ${knot.steps.size} pasos",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(10.dp))
        Text("Para qué sirve", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(knot.use, style = MaterialTheme.typography.bodyLarge)

        Spacer(Modifier.height(14.dp))
        AnimatedRope(step = step, total = knot.steps.size, replayKey = replayKey)
        Row(modifier = Modifier.padding(top = 6.dp)) {
            TextButton(onClick = { replayKey++ }) { Text("↻ Repetir animación") }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().height(190.dp)
        ) { page ->
            Card(
                modifier = Modifier.fillMaxSize().padding(end = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        "Paso ${page + 1} de ${knot.steps.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(knot.steps[page], style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            knot.steps.indices.forEach { i ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(
                            if (i == step) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                        )
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { scope.launch { pagerState.animateScrollToPage(step - 1) } },
                enabled = step > 0
            ) { Text("← Anterior") }
            Text("Paso ${step + 1}/${knot.steps.size}")
            Button(
                onClick = { scope.launch { pagerState.animateScrollToPage(step + 1) } },
                enabled = step < knot.steps.lastIndex
            ) { Text("Siguiente →") }
        }

        if (knot.note.isNotBlank()) {
            Spacer(Modifier.height(14.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    "Ojo: ${knot.note}",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "Guía educativa: sigue los pasos con calma, comprueba el resultado y no dependas de un solo nudo donde tu seguridad esté en juego.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(8.dp))
    }
}

@Composable
private fun AnimatedRope(step: Int, total: Int, replayKey: Int) {
    val anim = remember(step, replayKey) { Animatable(0f) }
    LaunchedEffect(step, replayKey) {
        anim.snapTo(0f)
        anim.animateTo(1f, animationSpec = tween(durationMillis = 1400, easing = LinearEasing))
    }
    val primary = MaterialTheme.colorScheme.primary
    val accent = MaterialTheme.colorScheme.secondary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val a = min(size.width, size.height) * 0.36f
            val rot = step * 0.55f
            fun point(t: Float): Offset {
                val x = a * sin(t)
                val y = a * 1.45f * sin(t) * cos(t)
                val xr = x * cos(rot) - y * sin(rot)
                val yr = x * sin(rot) + y * cos(rot)
                return Offset(cx + xr, cy + yr)
            }
            val n = 140
            val faint = primary.copy(alpha = 0.25f)
            for (i in 0 until n) {
                val t0 = (i.toFloat() / n) * 2f * Math.PI.toFloat()
                val t1 = ((i + 1).toFloat() / n) * 2f * Math.PI.toFloat()
                drawLine(faint, point(t0), point(t1), strokeWidth = 9f, cap = StrokeCap.Round)
            }
            val startFrac = step.toFloat() / total.coerceAtLeast(1)
            val endFrac = (step + 1).toFloat() / total.coerceAtLeast(1)
            val uptoFrac = startFrac + (endFrac - startFrac) * anim.value
            for (i in 0 until n) {
                val f0 = i.toFloat() / n
                val f1 = (i + 1).toFloat() / n
                if (f0 >= startFrac && f1 <= uptoFrac + 0.001f) {
                    val t0 = f0 * 2f * Math.PI.toFloat()
                    val t1 = f1 * 2f * Math.PI.toFloat()
                    drawLine(primary, point(t0), point(t1), strokeWidth = 15f, cap = StrokeCap.Round)
                }
            }
            val endT = uptoFrac * 2f * Math.PI.toFloat()
            drawCircle(accent, radius = 13f, center = point(endT))
            drawCircle(primary, radius = 5f, center = point(endT))
            drawCircle(primary, radius = 8f, center = point(startFrac * 2f * Math.PI.toFloat()))
        }
        Text(
            "Animación esquemática · paso ${step + 1} de $total",
            modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
