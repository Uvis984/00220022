package com.yourname.rangolimirror

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val palette = listOf(Color(0xFFEDE3D5), Color(0xFFE53935), Color(0xFFFFB300), Color(0xFF00897B))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("save", MODE_PRIVATE)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    var number by remember { mutableIntStateOf(prefs.getInt("level", 1)) }
                    key(number) {
                        GameScreen(number) {
                            number++
                            prefs.edit().putInt("level", number).apply()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameScreen(number: Int, onNext: () -> Unit) {
    val level = remember { makeLevel(number) }
    var board by remember { mutableStateOf(List(N * N) { 0 }) }
    var color by remember { mutableIntStateOf(1) }
    var moves by remember { mutableIntStateOf(0) }
    val won = board == level.target

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Level $number · ${level.symmetry}-way mirror", fontSize = 22.sp)
        Text("Copy this pattern")
        Board(level.target, Modifier.size(140.dp))
        Text("Moves: $moves · Best: ${level.par}")
        Board(board, Modifier.fillMaxWidth().aspectRatio(1f)) { r, c ->
            if (!won) {
                board = paint(board, r, c, color, level.symmetry)
                moves++
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            for (i in 1..3) Box(
                Modifier.size(52.dp).background(palette[i], CircleShape)
                    .border(if (color == i) 4.dp else 0.dp,
                        if (color == i) Color.Black else Color.Transparent, CircleShape)
                    .clickable { color = i }
            )
        }
        if (won) {
            Text("Beautiful! Solved in $moves moves.")
            Button(onClick = onNext) { Text("Next level") }
        } else {
            OutlinedButton(onClick = { board = List(N * N) { 0 }; moves = 0 }) { Text("Reset") }
        }
    }
}

@Composable
fun Board(cells: List<Int>, modifier: Modifier, onTap: ((Int, Int) -> Unit)? = null) {
    val tap by rememberUpdatedState(onTap)
    Canvas(
        modifier.pointerInput(Unit) {
            detectTapGestures { p ->
                val col = (p.x * N / size.width).toInt().coerceIn(0, N - 1)
                val row = (p.y * N / size.height).toInt().coerceIn(0, N - 1)
                tap?.invoke(row, col)
            }
        }
    ) {
        val cell = size.width / N
        cells.forEachIndexed { i, v ->
            drawCircle(palette[v], cell * 0.42f, Offset((i % N + 0.5f) * cell, (i / N + 0.5f) * cell))
        }
    }
}
