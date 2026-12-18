@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.dareapp.truthordare

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        scheduleRefresh(applicationContext)
        Thread { RemoteCards.refresh(applicationContext) }.start()
        setContent { Root() }
    }
}

fun loadList(p: SharedPreferences, key: String): List<String> = try {
    val a = JSONArray(p.getString(key, "[]"))
    List(a.length()) { a.getString(it) }
} catch (e: Exception) {
    emptyList()
}

fun saveList(p: SharedPreferences, key: String, v: List<String>) {
    p.edit().putString(key, JSONArray(v).toString()).apply()
}

data class GameConfig(
    val players: List<String>,
    val cats: List<String>,
    val customTruths: List<String>,
    val customDares: List<String>
)

enum class Screen { AGE, HOME, GAME }

@Composable
fun Root() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("app", Context.MODE_PRIVATE) }
    var ageOk by remember { mutableStateOf(prefs.getBoolean("age_ok", false)) }
    var game by remember { mutableStateOf<GameConfig?>(null) }
    val lastGame = remember { arrayOfNulls<GameConfig>(1) }
    game?.let { lastGame[0] = it }

    // Kept here so choices survive moving between home and game
    val selected = remember { mutableStateListOf<String>().apply { addAll(Cards.categories) } }
    var homeTier by remember { mutableStateOf<String?>(null) }
    var gameTier by remember { mutableStateOf<String?>(null) }

    val screen = when {
        !ageOk -> Screen.AGE
        game != null -> Screen.GAME
        else -> Screen.HOME
    }
    val themeTier = if (screen == Screen.GAME) (gameTier ?: homeTier) else homeTier

    AppTheme(themeTier) {
        BackHandler(enabled = screen == Screen.GAME) {
            game = null
            gameTier = null
        }
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                if (targetState == Screen.GAME) {
                    (fadeIn(tween(400)) + slideInHorizontally(tween(400)) { it / 6 }) togetherWith
                        fadeOut(tween(250))
                } else {
                    fadeIn(tween(400)) togetherWith
                        (fadeOut(tween(250)) + slideOutHorizontally(tween(300)) { it / 6 })
                }
            },
            label = "screen"
        ) { s ->
            when (s) {
                Screen.AGE -> AgeGate(
                    onConfirm = {
                        prefs.edit().putBoolean("age_ok", true).apply()
                        ageOk = true
                    },
                    onDecline = { (ctx as? ComponentActivity)?.finishAffinity() }
                )
                Screen.HOME -> HomeScreen(
                    selected = selected,
                    homeTier = homeTier,
                    onTier = { homeTier = it },
                    onStart = { game = it }
                )
                Screen.GAME -> {
                    val cfg = game ?: lastGame[0]
                    if (cfg != null) {
                        GameScreen(
                            cfg = cfg,
                            onTier = { gameTier = it },
                            onExit = {
                                game = null
                                gameTier = null
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AgeGate(onConfirm: () -> Unit, onDecline: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("21+", fontSize = 72.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp))
        Text(
            "This game contains adult language and sexually explicit content. You must be 21 or older to play.",
            textAlign = TextAlign.Center,
            fontSize = 16.sp
        )
        Spacer(Modifier.height(32.dp))
        Button(onClick = onConfirm, modifier = Modifier.fillMaxWidth()) {
            Text("I'm 21 or older", modifier = Modifier.padding(8.dp))
        }
        TextButton(onClick = onDecline) { Text("I'm under 21") }
    }
}

@Composable
fun HomeScreen(
    selected: SnapshotStateList<String>,
    homeTier: String?,
    onTier: (String?) -> Unit,
    onStart: (GameConfig) -> Unit
) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("app", Context.MODE_PRIVATE) }
    val players = remember { mutableStateListOf<String>().apply { addAll(loadList(prefs, "players")) } }
    var name by remember { mutableStateOf("") }
    var customTruths by remember { mutableStateOf(loadList(prefs, "custom_truths")) }
    var customDares by remember { mutableStateOf(loadList(prefs, "custom_dares")) }
    var showAdd by remember { mutableStateOf(false) }

    val hasCustom = customTruths.isNotEmpty() || customDares.isNotEmpty()
    val cats = if (hasCustom) Cards.categories + "Custom" else Cards.categories

    fun addPlayer() {
        val n = name.trim()
        if (n.isNotEmpty() && players.size < 12 && n !in players) {
            players.add(n)
            saveList(prefs, "players", players.toList())
        }
        name = ""
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)
    ) {
        Text(
            "Truth or Dare 21+",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(20.dp))
        Text("Players (2 to 12)", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("Enter a name") }
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { addPlayer() }) { Text("Add") }
        }
        Spacer(Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            players.toList().forEach { n ->
                InputChip(
                    selected = false,
                    onClick = {
                        players.remove(n)
                        saveList(prefs, "players", players.toList())
                    },
                    label = { Text(n) },
                    trailingIcon = {
                        Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(18.dp))
                    }
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("Question types", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            cats.forEach { c ->
                val tt = Themes.of(c)
                FilterChip(
                    selected = c in selected,
                    onClick = {
                        if (c in selected) {
                            selected.remove(c)
                            if (homeTier == c) onTier(selected.lastOrNull())
                        } else {
                            selected.add(c)
                            onTier(c)
                        }
                    },
                    label = { Text(c) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = tt.primary,
                        selectedLabelColor = tt.onPrimary
                    )
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        AnimatedContent(
            targetState = Themes.of(homeTier).tagline,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) },
            label = "tagline"
        ) { t ->
            Text(t, color = MaterialTheme.colorScheme.secondary, fontSize = 14.sp)
        }
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Add your own truth or dare")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = {
                Thread {
                    val ok = RemoteCards.refresh(ctx.applicationContext)
                    Handler(Looper.getMainLooper()).post {
                        Toast.makeText(
                            ctx,
                            if (ok) "New cards downloaded" else "Couldn't reach your repo (check internet)",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }.start()
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Refresh cards now") }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                onStart(GameConfig(players.toList(), selected.toList(), customTruths, customDares))
            },
            enabled = players.size >= 2 && selected.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Start game", modifier = Modifier.padding(8.dp)) }
    }

    if (showAdd) {
        AddCardDialog(
            onDismiss = { showAdd = false },
            onAdd = { isTruth, text ->
                if (isTruth) {
                    customTruths = customTruths + text
                    saveList(prefs, "custom_truths", customTruths)
                } else {
                    customDares = customDares + text
                    saveList(prefs, "custom_dares", customDares)
                }
                if ("Custom" !in selected) selected.add("Custom")
                onTier("Custom")
                showAdd = false
            }
        )
    }
}

@Composable
fun AddCardDialog(onDismiss: () -> Unit, onAdd: (Boolean, String) -> Unit) {
    var isTruth by remember { mutableStateOf(true) }
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add your own card") },
        text = {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = isTruth, onClick = { isTruth = true }, label = { Text("Truth") })
                    FilterChip(selected = !isTruth, onClick = { isTruth = false }, label = { Text("Dare") })
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    placeholder = { Text("Type your truth or dare") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (text.isNotBlank()) onAdd(isTruth, text.trim()) }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

enum class Phase { IDLE, SPINNING, PICKED, CARD }

@Composable
fun Bottle() {
    val body = MaterialTheme.colorScheme.primary
    val neck = MaterialTheme.colorScheme.secondary
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.width(16.dp).height(46.dp)
                .background(neck, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
        )
        Box(
            Modifier.width(46.dp).height(96.dp)
                .background(body, RoundedCornerShape(18.dp))
        )
    }
}

@Composable
fun GameScreen(cfg: GameConfig, onTier: (String?) -> Unit, onExit: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val remote = remember { RemoteCards.load(ctx) }
    val seen = remember { mutableSetOf<String>() }
    val scores = remember { mutableStateMapOf<String, Int>().apply { cfg.players.forEach { put(it, 0) } } }
    val rot = remember { Animatable(0f) }

    var phase by remember { mutableStateOf(Phase.IDLE) }
    var current by remember { mutableIntStateOf(0) }
    var isTruth by remember { mutableStateOf(true) }
    var card by remember { mutableStateOf("") }
    var cardCat by remember { mutableStateOf<String?>(null) }
    var secs by remember { mutableIntStateOf(60) }
    var showScores by remember { mutableStateOf(false) }

    // Each card shifts the whole app to its tier's colors; between cards it eases back
    LaunchedEffect(phase, cardCat) {
        onTier(if (phase == Phase.CARD) cardCat else null)
    }

    fun pool(truth: Boolean): List<Pair<String, String>> {
        val out = mutableListOf<Pair<String, String>>()
        val builtin = if (truth) Cards.truths else Cards.dares
        val rem = if (truth) remote.first else remote.second
        for (c in cfg.cats) {
            builtin[c].orEmpty().forEach { out.add(c to it) }
            rem[c].orEmpty().forEach { out.add(c to it) }
        }
        if ("Custom" in cfg.cats) {
            (if (truth) cfg.customTruths else cfg.customDares).forEach { out.add("Custom" to it) }
        }
        return out
    }

    fun draw(truth: Boolean): Pair<String, String> {
        val fresh = pool(truth).filter { it.second !in seen }
        if (fresh.isNotEmpty() && Random.nextInt(100) < 70) {
            val c = fresh.random()
            seen.add(c.second)
            return c
        }
        val genCats = cfg.cats.filter { it != "Custom" }
        if (genCats.isNotEmpty()) {
            repeat(40) {
                val cat = genCats.random()
                val text = if (truth) Gen.truth(cat) else Gen.dare(cat)
                if (text.isNotEmpty() && text !in seen) {
                    seen.add(text)
                    return cat to text
                }
            }
        }
        if (fresh.isNotEmpty()) {
            val c = fresh.random()
            seen.add(c.second)
            return c
        }
        seen.clear()
        val all = pool(truth)
        return if (all.isEmpty()) {
            "Custom" to "No cards yet. Add your own on the home screen!"
        } else {
            all.random()
        }
    }

    fun spin() {
        if (phase != Phase.IDLE) return
        val n = cfg.players.size
        val next = Random.nextInt(n)
        val base = rot.value
        val target = next * 360f / n
        val delta = (((target - base) % 360f) + 360f) % 360f
        val end = base + 4 * 360f + delta
        phase = Phase.SPINNING
        scope.launch {
            rot.animateTo(end, tween(3200, easing = FastOutSlowInEasing))
            current = next
            phase = Phase.PICKED
        }
    }

    fun choose(truth: Boolean) {
        val (cat, text) = draw(truth)
        isTruth = truth
        card = text
        cardCat = cat
        phase = Phase.CARD
    }

    fun finish(done: Boolean) {
        if (done) {
            val name = cfg.players[current]
            scores[name] = (scores[name] ?: 0) + (if (isTruth) 1 else 2)
        }
        phase = Phase.IDLE
    }

    LaunchedEffect(phase, card) {
        if (phase == Phase.CARD && !isTruth) {
            secs = 60
            while (secs > 0) {
                delay(1000)
                secs--
            }
        }
    }

    Column(Modifier.fillMaxSize().padding(top = 12.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                cfg.players.forEach { p ->
                    AssistChip(onClick = {}, label = { Text("$p: ${scores[p] ?: 0}") })
                }
            }
            TextButton(onClick = { showScores = true }) { Text("End") }
        }

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val size = minOf(maxWidth, maxHeight)
            val radius = size * 0.38f
            val glow = MaterialTheme.colorScheme.primary
            Box(Modifier.size(size), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(size * 0.85f)
                        .background(
                            Brush.radialGradient(listOf(glow.copy(alpha = 0.30f), Color.Transparent)),
                            CircleShape
                        )
                )
                cfg.players.forEachIndexed { i, p ->
                    val a = i * 2.0 * Math.PI / cfg.players.size
                    val highlighted = i == current && (phase == Phase.PICKED || phase == Phase.CARD)
                    Box(
                        Modifier
                            .offset(x = radius * sin(a).toFloat(), y = -radius * cos(a).toFloat())
                            .widthIn(max = 90.dp)
                            .background(
                                if (highlighted) MaterialTheme.colorScheme.primary else Color(0x22FFFFFF),
                                RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            p,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.SemiBold,
                            color = if (highlighted) MaterialTheme.colorScheme.onPrimary else Color.White
                        )
                    }
                }
                Box(Modifier.graphicsLayer { rotationZ = rot.value }) { Bottle() }
            }
        }

        AnimatedContent(
            targetState = phase,
            transitionSpec = {
                (fadeIn(tween(280)) + slideInVertically(tween(280)) { it / 5 }) togetherWith
                    fadeOut(tween(150))
            },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            label = "panel"
        ) { ph ->
            val name = cfg.players[current]
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                when (ph) {
                    Phase.IDLE -> Button(onClick = { spin() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Spin the bottle", modifier = Modifier.padding(8.dp))
                    }
                    Phase.SPINNING -> Text("Spinning...", fontSize = 18.sp)
                    Phase.PICKED -> {
                        Text("$name, truth or dare?", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            FilledTonalButton(onClick = { choose(true) }, modifier = Modifier.weight(1f)) {
                                Text("Truth (+1)", modifier = Modifier.padding(6.dp))
                            }
                            Button(onClick = { choose(false) }, modifier = Modifier.weight(1f)) {
                                Text("Dare (+2)", modifier = Modifier.padding(6.dp))
                            }
                        }
                    }
                    Phase.CARD -> {
                        Text(
                            "$name  ·  ${if (isTruth) "TRUTH" else "DARE"}  ·  ${cardCat.orEmpty()}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(8.dp))
                        AnimatedContent(
                            targetState = card,
                            transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) },
                            label = "cardText"
                        ) { t ->
                            Text(t, textAlign = TextAlign.Center, fontSize = 20.sp)
                        }
                        if (!isTruth) {
                            Spacer(Modifier.height(8.dp))
                            Text("0:${secs.toString().padStart(2, '0')}", fontSize = 22.sp)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { choose(isTruth) }, modifier = Modifier.weight(1f)) { Text("Swap") }
                            OutlinedButton(onClick = { finish(false) }, modifier = Modifier.weight(1f)) { Text("Skip") }
                            Button(onClick = { finish(true) }, modifier = Modifier.weight(1f)) { Text("Done") }
                        }
                    }
                }
            }
        }
    }

    if (showScores) {
        val sorted = scores.entries.sortedByDescending { it.value }
        AlertDialog(
            onDismissRequest = { showScores = false },
            title = { Text("Scoreboard") },
            text = {
                Column {
                    sorted.forEach { e ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(e.key)
                            Text("${e.value}", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = onExit) { Text("Finish game") } },
            dismissButton = { TextButton(onClick = { showScores = false }) { Text("Keep playing") } }
        )
    }
}
