package com.logicmaze.educativo

import android.os.Bundle
import androidx.compose.animation.core.*
import androidx.compose.ui.platform.LocalView
import android.view.HapticFeedbackConstants
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.logicmaze.educativo.model.*

// Edite aqui os nomes exibidos na tela "Sobre os criadores".
private const val CRIADOR_1 = "Kanhakcin Bacame da Silva Vaz"
private const val CRIADOR_2 = "Matheus Artur Uller Monozzo"
private const val PROFESSOR = "Thiago Felski Pereira"

private val Night = Color(0xFF071229)
private val DeepBlue = Color(0xFF102149)
private val Panel = Color(0xFF12294A)
private val Aqua = Color(0xFF35E9DA)
private val Gold = Color(0xFFFFD56A)
private val Violet = Color(0xFF7954EF)
private val Muted = Color(0xFFB9C9E4)
private val White = Color(0xFFF3F7FF)
private val NeonBg = Brush.verticalGradient(listOf(Night, Color(0xFF0A1840), Color(0xFF140E39)))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LogicMazeApp() }
    }
}

@Composable
fun LogicMazeApp(vm: GameViewModel = viewModel()) {
    val game by vm.game.collectAsStateWithLifecycle()
    val completed by vm.completed.collectAsStateWithLifecycle()
    MaterialTheme(colorScheme = darkColorScheme(primary = Aqua, secondary = Gold, surface = Panel, background = Night)) {
        Box(Modifier.fillMaxSize().background(NeonBg)) {
            if (game == null) LevelMenu(vm, completed) else GameScreen(game!!, vm)
        }
    }
}

@Composable
private fun LevelMenu(vm: GameViewModel, completed: Set<Int>) {
    var confirmReset by remember { mutableStateOf(false) }
    var showCredits by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 18.dp)) {
        Text("◇ LogicMaze", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Aqua)
        Spacer(Modifier.height(7.dp))
        Text("Aprenda lógica jogando", color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("${completed.size} de 12 labirintos concluídos", color = Gold)
        Spacer(Modifier.height(12.dp))
        Text("Intermediário: complete os 4 primeiros. Avançado: complete os 8 primeiros.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(vm.levels) { maze ->
                val unlocked = vm.unlocked(maze.id)
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Brush.horizontalGradient(listOf(DeepBlue, Color(0xFF201D53)))).border(1.dp, Color(0xFF42648E), RoundedCornerShape(18.dp))) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${maze.id.toString().padStart(2, '0')}  ${maze.title}", color = White, fontWeight = FontWeight.Bold)
                            Text("${maze.tier} · ${maze.concept}", color = Muted, fontSize = 12.sp)
                        }
                        Button(onClick = { vm.open(maze.id) }, enabled = unlocked, colors = ButtonDefaults.buttonColors(containerColor = Aqua, contentColor = Night)) {
                            Text(if (maze.id in completed) "✓ Rever" else if (unlocked) "Jogar" else "🔒")
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { showCredits = true }) {
                Text("✦ Sobre os criadores", color = Aqua)
            }
            TextButton(onClick = { confirmReset = true }) {
                Text("Zerar progresso", color = Muted)
            }
        }
    }
    if (showCredits) AlertDialog(
        onDismissRequest = { showCredits = false },
        title = { Text("✦ Criadores do LogicMaze", color = Aqua, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Desenvolvido por", color = Muted)
                Text(CRIADOR_1, color = White, fontWeight = FontWeight.Bold)
                Text(CRIADOR_2, color = White, fontWeight = FontWeight.Bold)
                HorizontalDivider(color = Color(0xFF42648E))
                Text("Professor responsável", color = Muted)
                Text(PROFESSOR, color = White, fontWeight = FontWeight.Bold)
                Text("Projeto educativo de Programação de Dispositivos Móveis · UNIVALI",
                    color = Muted, fontSize = 12.sp)
                Text("Inspirado no jogo One Card Maze, com labirintos e interface próprios.",
                    color = Muted, fontSize = 12.sp)
            }
        },
        confirmButton = {
            TextButton(onClick = { showCredits = false }) { Text("Fechar", color = Aqua) }
        },
        containerColor = Panel
    )
    if (confirmReset) AlertDialog(onDismissRequest = { confirmReset = false },
        title = { Text("Zerar todo o progresso?") },
        text = { Text("Todos os níveis voltarão ao estado inicial.") },
        confirmButton = { TextButton(onClick = { vm.clearProgress(); confirmReset = false }) { Text("Zerar") } },
        dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancelar") } })
}

@Composable
private fun GameScreen(state: EstadoJogo, vm: GameViewModel) {
    var hintRequested by remember(state.maze.id, state.nodeId, state.orientation, state.node.face) { mutableStateOf(false) }
    val fullHints = hintRequested
    val partialHints = hintRequested
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val latestState by rememberUpdatedState(state)
    var attemptJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var invalidMove by remember { mutableStateOf(false) }
    LaunchedEffect(state.nodeId, state.orientation, state.node.face) { invalidMove = false }
    fun move(direction: Direction) {
        val before = latestState
        attemptJob?.cancel()
        invalidMove = false
        vm.move(direction)
        attemptJob = scope.launch {
            delay(220)
            val after = latestState
            if (!after.completed && after.maze.id == before.maze.id &&
                after.nodeId == before.nodeId && after.orientation == before.orientation &&
                after.node.face == before.node.face && after.history == before.history) {
                invalidMove = true
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                delay(650)
                invalidMove = false
            }
        }
    }
    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { attemptJob?.cancel(); vm.close() }, contentPadding = PaddingValues(horizontal = 4.dp)) {
                Text("← Níveis", color = Aqua, fontSize = 12.sp)
            }
            Spacer(Modifier.weight(1f))
            Text("◈ Logic", fontWeight = FontWeight.ExtraBold, color = White, fontSize = 16.sp)
            Text("Maze", fontWeight = FontWeight.ExtraBold, color = Aqua, fontSize = 16.sp)
            Spacer(Modifier.weight(1f))
            Text("✦ ${state.maze.id}/12", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Spacer(Modifier.height(6.dp))
        Text(state.maze.title, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold,
            color = White, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        MazeBoard(state, Modifier.fillMaxWidth().weight(1f), fullHints, partialHints, invalidMove)
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF252B43), Color(0xFF1C254E))))
            .border(1.dp, Color(0xFF5C5A85), RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text((if (state.completed) "★  " else "✦  ") + state.message,
                color = if (invalidMove) Color(0xFFFF8080) else Gold,
                textAlign = TextAlign.Center, fontSize = 13.sp)
        }
        if (!state.completed) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Passos: ${state.trail.zipWithNext().count { (a, b) -> a.nodeId != b.nodeId || a.face != b.face }}", color = Muted, fontSize = 12.sp)
                TextButton(onClick = { hintRequested = !hintRequested }) {
                    Text(if (hintRequested) "Ocultar dica" else "✦ Dica", color = Gold)
                }
            }
        }
        if (state.completed) {
            Spacer(Modifier.height(6.dp))
            val nextLevel = vm.levels.firstOrNull { it.id == state.maze.id + 1 }
            Button(
                onClick = {
                    attemptJob?.cancel()
                    invalidMove = false
                    if (nextLevel != null && vm.unlocked(nextLevel.id)) vm.open(nextLevel.id)
                    else vm.close()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Aqua, contentColor = Night),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(if (nextLevel != null) "Próximo labirinto →" else "✓ Ver níveis", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                NeonAction("⟳", "Recomeçar", true, { attemptJob?.cancel(); invalidMove = false; vm.restart() }, Modifier.weight(1f))
                NeonAction("☷", "Ver níveis", true, { attemptJob?.cancel(); vm.close() }, Modifier.weight(1f))
            }
        } else {
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                NeonAction("↶", "Desfazer", state.history.isNotEmpty(), { attemptJob?.cancel(); invalidMove = false; vm.undo() }, Modifier.weight(1f))
                NeonAction("⟳", "Girar", !state.completed, { attemptJob?.cancel(); invalidMove = false; vm.rotate() }, Modifier.weight(1f), partialHints && !state.completed)
                NeonAction("⇄", "Virar", state.node.flipTo != null && !state.completed, { attemptJob?.cancel(); invalidMove = false; vm.flip() }, Modifier.weight(1f), partialHints && state.node.flipTo != null && !state.completed)
            }
            Spacer(Modifier.height(6.dp))
            DirectionButton("↑", !state.completed, { move(Direction.UP) })
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                DirectionButton("←", !state.completed, { move(Direction.LEFT) })
                DirectionButton("↓", !state.completed, { move(Direction.DOWN) })
                DirectionButton("→", !state.completed, { move(Direction.RIGHT) })
            }
            Spacer(Modifier.height(6.dp))
            Button(onClick = { attemptJob?.cancel(); invalidMove = false; vm.restart() }, modifier = Modifier.fillMaxWidth(.86f).height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF075965), contentColor = White),
                shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Aqua)) {
                Text("⟳   Recomeçar", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun NeonAction(icon: String, title: String, enabled: Boolean, onClick: () -> Unit,
                       modifier: Modifier = Modifier, accent: Boolean = false) {
    OutlinedButton(onClick = onClick, enabled = enabled, modifier = modifier.height(48.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (accent) Color(0xFF064F5E) else Color(0xFF1B2C55),
            contentColor = White,
            disabledContainerColor = Color(0xFF15213D),
            disabledContentColor = Color(0xFF77839C)),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, if (accent) Aqua else Color(0xFF6687BF))) {
        Text("$icon $title", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
private fun DirectionButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = enabled, modifier = Modifier.size(width = 64.dp, height = 48.dp),
        shape = RoundedCornerShape(17.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Aqua, contentColor = Night,
            disabledContainerColor = Color(0xFF326C76), disabledContentColor = Color(0xFFB3D7D7)),
        contentPadding = PaddingValues(0.dp), border = BorderStroke(1.dp, Color(0xFF9AFFF1))) {
        Text(label, fontWeight = FontWeight.Black, fontSize = 25.sp)
    }
}

// Consulta as regras sem modificar o ViewModel nem gravar progresso.
private enum class MazeHint { MOVE, ROTATE, FLIP }
private data class HintKey(val node: String, val face: Face, val direction: Direction)
private fun hintKey(s: EstadoJogo) = HintKey(s.nodeId, s.node.face, s.orientation)
private data class HintSearch(val state: EstadoJogo, val first: MazeHint?)

// Procura um caminho mínimo em ações. Em empate, prefere caminhar.
private fun nextMazeHint(start: EstadoJogo): MazeHint? {
    if (start.completed) return null
    val queue = java.util.ArrayDeque<HintSearch>()
    val seen = mutableSetOf(hintKey(start))
    queue.add(HintSearch(start, null))
    var checked = 0
    while (queue.isNotEmpty() && checked++ < 4096) {
        val item = queue.removeFirst()
        val current = item.state
        val options = mutableListOf<Pair<MazeHint, EstadoJogo>>()
        for (direction in Direction.values()) {
            options.add(MazeHint.MOVE to GameRules.mover(current, direction))
        }
        options.add(MazeHint.ROTATE to GameRules.girar(current))
        if (current.node.flipTo != null) options.add(MazeHint.FLIP to GameRules.virar(current))
        for ((action, next) in options) {
            val first = item.first ?: action
            if (next.completed) return first
            if (seen.add(hintKey(next))) queue.add(HintSearch(next, first))
        }
    }
    return null // Sem solução confirmada, mantém a seta de orientação.
}

@Composable
private fun MazeBoard(state: EstadoJogo, modifier: Modifier, fullHints: Boolean,
                      partialHints: Boolean, invalidMove: Boolean) {
    val hint = remember(state.maze, state.nodeId, state.node.face, state.orientation, state.completed, fullHints) {
        if (fullHints) nextMazeHint(state) else null
    }
    val indicator = when {
        state.completed -> "★"
        hint == MazeHint.FLIP -> "⇄"
        hint == MazeHint.ROTATE -> "⟳"
        state.orientation == Direction.UP -> "↑"
        state.orientation == Direction.DOWN -> "↓"
        state.orientation == Direction.LEFT -> "←"
        else -> "→"
    }
    val indicatorColor = when {
        state.completed -> Gold
        hint == MazeHint.FLIP -> Color(0xFFFFA7D5)
        hint == MazeHint.ROTATE -> Gold
        else -> Aqua
    }
    val transition = rememberInfiniteTransition(label = "sinalizacao")
    val pulse by transition.animateFloat(initialValue = .35f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "pulso")
    val walked = state.trail.zipWithNext().filter { (a, b) ->
        a.face == state.node.face && b.face == state.node.face && a.nodeId != b.nodeId
    }.map { (a, b) -> setOf(a.nodeId, b.nodeId) }.toSet()
    val nodes = state.maze.nodes.filter { it.face == state.node.face }
    val visited = state.trail.filter { it.face == state.node.face }.map { it.nodeId }.toSet()
    val edges = state.maze.passages.filter { edge ->
        state.maze.node(edge.from).face == state.node.face &&
                state.maze.node(edge.to).face == state.node.face
    }
    Box(modifier.shadow(17.dp, RoundedCornerShape(31.dp))
        .clip(RoundedCornerShape(31.dp))
        .background(Brush.linearGradient(if (invalidMove) listOf(Color(0xFFFF5252), Violet) else if (state.completed) listOf(Gold, Gold.copy(alpha = pulse), Violet) else listOf(Aqua, Color(0xFF478CF9), Violet)))
        .padding(3.dp)
        .clip(RoundedCornerShape(28.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF063955), Color(0xFF101E4D), Color(0xFF321657))))) {

        // Padrão discreto: decoração da carta, não altera o grafo do jogo.
        Canvas(Modifier.fillMaxSize()) {
            val step = 20.dp.toPx()
            var x = step / 2f
            while (x < size.width) {
                var y = size.height * .67f
                while (y < size.height) {
                    drawCircle(Aqua.copy(alpha = .07f), radius = 1.1.dp.toPx(), center = Offset(x, y))
                    y += step
                }
                x += step
            }
            drawCircle(Aqua.copy(alpha = .04f), size.width * .45f,
                Offset(-size.width * .06f, size.height * .38f))
            drawCircle(Violet.copy(alpha = .07f), size.width * .40f,
                Offset(size.width * .95f, size.height * .88f))
        }

        Row(Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(horizontal = 15.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (state.node.face == Face.FRONT) "Face A · ◎ Saída" else "Face B · ◎ Saída", color = Aqua, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text("⟳ Giro  ⇄ Face  ▣ Porta", color = White, fontSize = 10.sp)
        }

        Canvas(Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 40.dp)) {
            if (nodes.isEmpty() || size.width <= 0f || size.height <= 0f) return@Canvas
            val minX = nodes.minOf { it.x }
            val maxX = nodes.maxOf { it.x }
            val minY = nodes.minOf { it.y }
            val maxY = nodes.maxOf { it.y }
            val spanX = (maxX - minX).coerceAtLeast(1)
            val spanY = (maxY - minY).coerceAtLeast(1)
            val unit = minOf(size.width / (spanX + .8f), size.height / (spanY + .8f))
                .coerceAtMost(116.dp.toPx())
            val x0 = (size.width - (maxX - minX) * unit) / 2f
            val y0 = (size.height - (maxY - minY) * unit) / 2f
            // Raio e linha independentes de coordenadas muito afastadas.
            val r = minOf(23.dp.toPx(), unit * .22f)
            fun point(id: String): Offset {
                val n = state.maze.node(id)
                return Offset(x0 + (n.x - minX) * unit, y0 + (n.y - minY) * unit)
            }
            edges.forEach { edge ->
                val p = point(edge.from)
                val q = point(edge.to)
                val open = edge.doorOrientation == null || edge.doorOrientation == state.orientation
                val stroke = minOf(16.dp.toPx(), unit * .14f)
                drawLine(Color(0xFF192047), p, q, strokeWidth = stroke + 7.dp.toPx(), cap = StrokeCap.Round)
                drawLine(if (open) Color(0xFFB6D3FF) else Color(0xFFB26D9B),
                    p, q, strokeWidth = stroke, cap = StrokeCap.Round)
                if (setOf(edge.from, edge.to) in walked) {
                    drawLine(Aqua.copy(alpha = .25f), p, q, strokeWidth = stroke + 5.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(Aqua, p, q, strokeWidth = stroke * .48f, cap = StrokeCap.Round)
                }
                val adjacent = (edge.from == state.nodeId && edge.direction == state.orientation) ||
                        (edge.bidirectional && edge.to == state.nodeId && edge.direction.opposite() == state.orientation)
                if (!state.completed && open && adjacent && (fullHints || partialHints)) {
                    val start = if (edge.from == state.nodeId) p else q
                    val end = if (edge.from == state.nodeId) q else p
                    val delta = end - start
                    val length = delta.getDistance()
                    if (length > 0f) {
                        val forward = delta / length
                        val normal = Offset(-forward.y, forward.x)
                        val center = start + delta * .5f
                        val a = minOf(7.dp.toPx(), length * .12f)
                        val color = Aqua.copy(alpha = if (fullHints) pulse else .65f)
                        if (fullHints) {
                            val tip = center + forward * a
                            val base = center - forward * a
                            drawLine(color, base + normal * a, tip, 3.dp.toPx(), StrokeCap.Round)
                            drawLine(color, base - normal * a, tip, 3.dp.toPx(), StrokeCap.Round)
                        } else {
                            drawCircle(color, a * .6f, center)
                        }
                    }
                }
                if (edge.doorOrientation != null) {
                    val center = Offset((p.x + q.x) / 2f, (p.y + q.y) / 2f)
                    drawCircle(Gold.copy(alpha = .21f), radius = r * .94f, center = center)
                    drawCircle(Gold, radius = r * .62f, center = center)
                    drawCircle(if (open) Aqua else Color(0xFF7F3E51), r * .36f, center)
                }
            }
            nodes.forEach { n ->
                val pos = point(n.id)
                val color = when {
                    n.id == state.nodeId -> indicatorColor
                    n.isExit -> Gold
                    n.id in visited -> Aqua.copy(alpha = .8f)
                    n.canRotate -> Color(0xFFC5A5FF)
                    n.flipTo != null -> Color(0xFFFFA7D5)
                    else -> White
                }
                drawCircle(color.copy(alpha = .12f), r * 1.75f, pos)
                drawCircle(color.copy(alpha = .26f), r * 1.28f, pos)
                drawCircle(Color(0xFF091B3A), r * .99f, pos)
                drawCircle(color, r * .80f, pos, style = Stroke(width = r * .29f))
                if (n.id == state.nodeId) {
                    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                        textAlign = android.graphics.Paint.Align.CENTER
                        textSize = r * 1.32f
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
                        this.color = indicatorColor.toArgb()
                    }
                    val baseline = pos.y - (paint.ascent() + paint.descent()) / 2f
                    drawContext.canvas.nativeCanvas.drawText(indicator, pos.x, baseline, paint)
                    if (fullHints || state.completed) drawCircle(
                        indicatorColor.copy(alpha = pulse),
                        r * (1.25f + pulse * .35f), pos, style = Stroke(width = 2.dp.toPx()))
                } else if (n.isExit) {
                    drawCircle(Gold, r * 1.18f, pos, style = Stroke(width = r * .12f))
                } else if (n.canRotate) {
                    drawCircle(color, r * .23f, pos)
                } else if (n.flipTo != null) {
                    drawLine(color, pos + Offset(-r*.32f, 0f), pos + Offset(r*.32f, 0f), strokeWidth = r*.18f)
                }
            }
        }

        val footer = when {
            state.completed -> "★  LABIRINTO CONCLUÍDO!"
            invalidMove -> "Movimento inválido — tente outra direção"
            hint == MazeHint.FLIP -> "⇄  Vire a carta"
            hint == MazeHint.ROTATE -> "⟳  Gire a carta"
            fullHints -> "Siga as setas nas passagens abertas"
            partialHints -> "Observe os pontos luminosos"
            else -> "Explore os caminhos"
        }
        Text(footer, Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
            color = if (invalidMove) Color(0xFFFF8080) else Gold, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
    }
}
