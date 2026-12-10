package com.onwardscorch.sudoku.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onwardscorch.sudoku.core.Difficulty
import com.onwardscorch.sudoku.core.SudokuEngine
import com.onwardscorch.sudoku.core.SudokuGame
import com.onwardscorch.sudoku.data.GameStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SudokuApp() {
    val context = LocalContext.current
    val store = remember(context) { GameStore(context) }
    var game by remember(store) {
        val restored = store.load()
        mutableStateOf(
            restored ?: SudokuGame.fromPuzzle(
                Difficulty.EASY,
                SudokuEngine.generatePuzzle(Difficulty.EASY)
            ).also(store::save)
        )
    }
    var isGenerating by remember { mutableStateOf(false) }
    var generationFailed by remember { mutableStateOf(false) }
    var showVictory by remember { mutableStateOf(game.completed) }
    var showNewGameConfirmation by remember { mutableStateOf(false) }
    var pendingDifficulty by remember { mutableStateOf(game.difficulty) }
    val scope = rememberCoroutineScope()

    val updateGame: (SudokuGame) -> Unit = { next ->
        game = next
        store.save(next)
        if (next.completed) showVictory = true
    }

    val startNewGame: (Difficulty) -> Unit = { difficulty ->
        if (!isGenerating) {
            isGenerating = true
            generationFailed = false
            scope.launch {
                try {
                    val puzzle = withContext(Dispatchers.Default) {
                        SudokuEngine.generatePuzzle(difficulty)
                    }
                    updateGame(SudokuGame.fromPuzzle(difficulty, puzzle))
                    showVictory = false
                } catch (_: Exception) {
                    generationFailed = true
                } finally {
                    isGenerating = false
                }
            }
        }
    }

    LaunchedEffect(game.completed, isGenerating) {
        if (!game.completed && !isGenerating) {
            while (true) {
                delay(1_000L)
                val next = game.tick()
                game = next
                store.save(next)
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SudokuColors.canvas)
            .systemBarsPadding()
    ) {
        val wideLayout = maxWidth >= 760.dp && maxHeight >= 560.dp

        if (wideLayout) {
            val boardSize = minOf(
                560.dp,
                (maxHeight - 150.dp).coerceAtLeast(340.dp),
                maxWidth * 0.44f
            )
            Row(
                modifier = Modifier
                    .widthIn(max = 1_180.dp)
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 28.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1.16f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Header(
                        isGenerating = isGenerating,
                        onNewGame = {
                        pendingDifficulty = game.difficulty
                        showNewGameConfirmation = true
                    },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (generationFailed) GenerationError()
                    Spacer(Modifier.height(22.dp))
                    SudokuBoard(
                        game = game,
                        onSelect = { updateGame(game.selectCell(it)) },
                        modifier = Modifier.size(boardSize)
                    )
                    Spacer(Modifier.height(16.dp))
                    Instruction()
                }
                Column(
                    modifier = Modifier
                        .weight(0.94f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    StatsRow(
                        game = game,
                        onDifficultySelected = {
                            pendingDifficulty = it
                            showNewGameConfirmation = true
                        }
                    )
                    SectionLabel("MAKE YOUR NEXT MOVE")
                    NumberPad(game = game, onNumber = { updateGame(game.enterNumber(it)) })
                    ActionRow(
                        game = game,
                        onToggleNotes = { updateGame(game.toggleNoteMode()) },
                        onErase = { updateGame(game.eraseSelectedCell()) },
                        onHint = { updateGame(game.revealHint()) },
                        onUndo = { updateGame(game.undo()) },
                        onRedo = { updateGame(game.redo()) },
                        onAutoNotes = { updateGame(game.fillNotes()) }
                    )
                    Text(
                        text = "Pencil marks help you keep track of possibilities. Hints fill one empty square.",
                        color = SudokuColors.muted,
                        fontSize = 12.sp,
                        lineHeight = 19.sp
                    )
                    Footer()
                }
            }
        } else {
            val boardMaxWidth = minOf(520.dp, maxWidth - 36.dp).coerceAtLeast(260.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Header(
                    isGenerating = isGenerating,
                    onNewGame = {
                    pendingDifficulty = game.difficulty
                    showNewGameConfirmation = true
                },
                    modifier = Modifier.fillMaxWidth()
                )
                if (generationFailed) {
                    Spacer(Modifier.height(8.dp))
                    GenerationError()
                }
                Spacer(Modifier.height(18.dp))
                StatsRow(
                    game = game,
                    onDifficultySelected = {
                        pendingDifficulty = it
                        showNewGameConfirmation = true
                    }
                )
                Spacer(Modifier.height(18.dp))
                SudokuBoard(
                    game = game,
                    onSelect = { updateGame(game.selectCell(it)) },
                    modifier = Modifier
                        .widthIn(max = boardMaxWidth)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                )
                Spacer(Modifier.height(14.dp))
                Instruction()
                Spacer(Modifier.height(18.dp))
                NumberPad(game = game, onNumber = { updateGame(game.enterNumber(it)) })
                Spacer(Modifier.height(12.dp))
                ActionRow(
                    game = game,
                    onToggleNotes = { updateGame(game.toggleNoteMode()) },
                    onErase = { updateGame(game.eraseSelectedCell()) },
                    onHint = { updateGame(game.revealHint()) },
                    onUndo = { updateGame(game.undo()) },
                    onRedo = { updateGame(game.redo()) },
                    onAutoNotes = { updateGame(game.fillNotes()) }
                )
                Spacer(Modifier.height(22.dp))
                Footer()
            }
        }

        if (showNewGameConfirmation) {
            AlertDialog(
                onDismissRequest = { showNewGameConfirmation = false },
                containerColor = SudokuColors.paper,
                title = {
                    Text(
                        text = "Start a fresh puzzle?",
                        color = SudokuColors.ink,
                        fontFamily = FontFamily.Serif,
                        fontSize = 24.sp
                    )
                },
                text = {
                    Text(
                        text = "Your current progress will be replaced. This cannot be undone.",
                        color = SudokuColors.muted,
                        lineHeight = 22.sp
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showNewGameConfirmation = false
                        startNewGame(pendingDifficulty)
                    }) {
                        Text("NEW GAME", color = SudokuColors.accent)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showNewGameConfirmation = false }) {
                        Text("KEEP PLAYING", color = SudokuColors.muted)
                    }
                }
            )
        }

        if (showVictory) {
            AlertDialog(
                onDismissRequest = { showVictory = false },
                containerColor = SudokuColors.paper,
                title = {
                    Text(
                        text = "Nicely done.",
                        color = SudokuColors.ink,
                        fontFamily = FontFamily.Serif,
                        fontSize = 26.sp
                    )
                },
                text = {
                    Text(
                        text = "You completed the " + game.difficulty.label.lowercase() +
                            " puzzle in " + formatTime(game.elapsedSeconds) + " with " +
                            game.mistakes + " " +
                            if (game.mistakes == 1) "mistake." else "mistakes.",
                        color = SudokuColors.muted,
                        lineHeight = 22.sp
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showVictory = false
                        startNewGame(game.difficulty)
                    }) {
                        Text("NEW PUZZLE", color = SudokuColors.accent)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showVictory = false }) {
                        Text("KEEP LOOKING", color = SudokuColors.muted)
                    }
                }
            )
        }
    }
}

@Composable
private fun Header(
    isGenerating: Boolean,
    onNewGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "STILL",
                color = SudokuColors.accent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp
            )
            Text(
                text = "SUDOKU",
                color = SudokuColors.ink,
                fontFamily = FontFamily.Serif,
                fontSize = 29.sp,
                letterSpacing = 1.5.sp
            )
        }
        Surface(
            modifier = Modifier
                .height(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(enabled = !isGenerating, onClick = onNewGame),
            color = SudokuColors.accent,
            shape = RoundedCornerShape(14.dp)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isGenerating) "CREATING…" else "NEW PUZZLE",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
private fun StatsRow(
    game: SudokuGame,
    onDifficultySelected: (Difficulty) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DifficultyPicker(
            difficulty = game.difficulty,
            onSelected = onDifficultySelected,
            modifier = Modifier.weight(1.12f)
        )
        StatPill(
            label = "TIME",
            value = formatTime(game.elapsedSeconds),
            modifier = Modifier.weight(1f)
        )
        StatPill(
            label = "MISTAKES",
            value = game.mistakes.toString(),
            modifier = Modifier.weight(0.9f)
        )
    }
}

@Composable
private fun DifficultyPicker(
    difficulty: Difficulty,
    onSelected: (Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier.height(62.dp)) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .clickable { expanded = true },
            color = SudokuColors.paper,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SudokuColors.border)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "LEVEL  ⌄",
                    color = SudokuColors.muted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = difficulty.label,
                    color = SudokuColors.ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Difficulty.entries.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.label,
                            color = if (option == difficulty) SudokuColors.accent else SudokuColors.ink
                        )
                    },
                    onClick = {
                        expanded = false
                        if (option != difficulty) onSelected(option)
                    }
                )
            }
        }
    }
}

@Composable
private fun StatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(62.dp),
        color = SudokuColors.paper,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SudokuColors.border)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                color = SudokuColors.muted,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
            Text(
                text = value,
                color = SudokuColors.ink,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = if (label == "TIME") FontFamily.Monospace else FontFamily.SansSerif
            )
        }
    }
}

@Composable
private fun SudokuBoard(
    game: SudokuGame,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SudokuColors.paper)
            .semantics { contentDescription = "Sudoku board, nine rows and nine columns" }
    ) {
        val selectedRow = game.selectedCell / 9
        val selectedColumn = game.selectedCell % 9
        val selectedValue = game.values[game.selectedCell]
        val numberSize = when {
            maxWidth >= 430.dp -> 24.sp
            maxWidth >= 340.dp -> 20.sp
            else -> 17.sp
        }

        Column(Modifier.fillMaxSize()) {
            repeat(9) { row ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    repeat(9) { column ->
                        val index = row * 9 + column
                        val value = game.values[index]
                        val isSelected = index == game.selectedCell
                        val inSelectedRegion = row == selectedRow ||
                            column == selectedColumn ||
                            (row / 3 == selectedRow / 3 && column / 3 == selectedColumn / 3)
                        val isSameNumber = selectedValue != 0 && value == selectedValue
                        val isWrong = value != 0 && !game.fixed[index] &&
                            value != game.solution[index]
                        val cellColor = when {
                            isWrong -> SudokuColors.wrongSoft
                            isSelected -> SudokuColors.accentSoft
                            isSameNumber -> SudokuColors.sameNumber
                            inSelectedRegion -> SudokuColors.related
                            else -> SudokuColors.paper
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(cellColor)
                                .clickable { onSelect(index) }
                                .semantics {
                                    contentDescription = "Row " + (row + 1) +
                                        ", column " + (column + 1) + ", " +
                                        if (value == 0) "empty" else value.toString()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (value != 0) {
                                Text(
                                    text = value.toString(),
                                    color = when {
                                        isWrong -> SudokuColors.wrong
                                        game.fixed[index] -> SudokuColors.ink
                                        else -> SudokuColors.accent
                                    },
                                    fontSize = numberSize,
                                    fontWeight = if (game.fixed[index]) {
                                        FontWeight.SemiBold
                                    } else {
                                        FontWeight.Medium
                                    }
                                )
                            } else if (game.notes[index] != 0) {
                                NotesGrid(mask = game.notes[index])
                            }
                        }
                    }
                }
            }
        }

        Canvas(Modifier.fillMaxSize()) {
            val cell = size.width / 9f
            for (line in 0..9) {
                val position = line * cell
                val strong = line % 3 == 0
                val stroke = if (strong) 2.dp.toPx() else 0.7.dp.toPx()
                val color = if (strong) SudokuColors.gridStrong else SudokuColors.grid
                drawLine(color, Offset(position, 0f), Offset(position, size.height), stroke)
                drawLine(color, Offset(0f, position), Offset(size.width, position), stroke)
            }

            val selectedX = (game.selectedCell % 9) * cell
            val selectedY = (game.selectedCell / 9) * cell
            drawRect(
                color = SudokuColors.accent,
                topLeft = Offset(selectedX, selectedY),
                size = Size(cell, cell),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

@Composable
private fun NotesGrid(mask: Int) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(1.dp)
    ) {
        repeat(3) { row ->
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                repeat(3) { column ->
                    val number = row * 3 + column + 1
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (mask and (1 shl number) != 0) {
                            Text(
                                text = number.toString(),
                                color = SudokuColors.muted,
                                fontSize = 8.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberPad(game: SudokuGame, onNumber: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        (1..9).forEach { number ->
            val count = game.values.count { it == number }
            val enabled = game.canEditSelectedCell
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(58.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (enabled) SudokuColors.paper else Color(0xFFF0F0EB))
                    .border(1.dp, SudokuColors.border, RoundedCornerShape(10.dp))
                    .clickable(enabled = enabled) { onNumber(number) },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = number.toString(),
                        color = if (enabled) SudokuColors.ink else SudokuColors.muted,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = (9 - count).coerceAtLeast(0).toString(),
                        color = SudokuColors.muted,
                        fontSize = 8.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionRow(
    game: SudokuGame,
    onToggleNotes: () -> Unit,
    onErase: () -> Unit,
    onHint: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onAutoNotes: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionPill(
                label = if (game.noteMode) "PENCIL ON" else "PENCIL",
                active = game.noteMode,
                enabled = !game.completed,
                modifier = Modifier.weight(1f),
                onClick = onToggleNotes
            )
            ActionPill(
                label = "ERASE",
                active = false,
                enabled = game.canEditSelectedCell,
                modifier = Modifier.weight(1f),
                onClick = onErase
            )
            ActionPill(
                label = "HINT",
                active = false,
                enabled = !game.completed,
                modifier = Modifier.weight(1f),
                onClick = onHint
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionPill(
                label = "UNDO",
                active = false,
                enabled = game.canUndo,
                modifier = Modifier.weight(1f),
                onClick = onUndo
            )
            ActionPill(
                label = "REDO",
                active = false,
                enabled = game.canRedo,
                modifier = Modifier.weight(1f),
                onClick = onRedo
            )
            ActionPill(
                label = "AUTO NOTES",
                active = false,
                enabled = !game.completed,
                modifier = Modifier.weight(1f),
                onClick = onAutoNotes
            )
        }
    }
}

@Composable
private fun ActionPill(
    label: String,
    active: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(13.dp))
            .clickable(enabled = enabled, onClick = onClick),
        color = if (enabled && active) SudokuColors.accentSoft else SudokuColors.paper,
        shape = RoundedCornerShape(13.dp),
        border = BorderStroke(1.dp, SudokuColors.border)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (enabled && active) SudokuColors.accent else SudokuColors.muted,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = SudokuColors.muted,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 2.sp
    )
}

@Composable
private fun Instruction() {
    Text(
        text = "Choose an empty square, then enter a number.",
        color = SudokuColors.muted,
        fontSize = 12.sp,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun GenerationError() {
    Text(
        text = "A new puzzle could not be created. Please try again.",
        color = SudokuColors.wrong,
        fontSize = 12.sp
    )
}

@Composable
private fun Footer() {
    Text(
        text = "A QUIETER WAY TO PLAY",
        color = SudokuColors.muted,
        fontSize = 9.sp,
        letterSpacing = 2.sp
    )
}

private fun formatTime(seconds: Long): String {
    val minutes = seconds / 60L
    val remainingSeconds = seconds % 60L
    return "%02d:%02d".format(minutes, remainingSeconds)
}
