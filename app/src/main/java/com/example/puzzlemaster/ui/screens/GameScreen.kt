package com.example.puzzlemaster.ui.screens

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puzzlemaster.data.PieceCutter
import com.example.puzzlemaster.data.PuzzleImages
import androidx.compose.ui.platform.LocalContext
import com.example.puzzlemaster.data.PuzzleData
import com.example.puzzlemaster.data.PuzzleRepository
import com.example.puzzlemaster.model.Difficulty
import com.example.puzzlemaster.model.PieceGeometry
import com.example.puzzlemaster.model.PieceStyle
import com.example.puzzlemaster.model.PuzzlePiece
import com.example.puzzlemaster.model.SavedGameState
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val WrongRed = Color(0xFFFF1744)

@Composable
fun GameScreen(
    puzzleData: PuzzleData,
    difficulty: Difficulty,
    pieceStyle: PieceStyle,
    repository: PuzzleRepository,
    savedState: SavedGameState? = null,
    onBackToMenu: () -> Unit,
    onPlayNextPuzzle: () -> Unit
) {
    val cols = difficulty.cols
    val rows = difficulty.rows
    val totalPieces = difficulty.pieceCount
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val haptic = LocalHapticFeedback.current

    // Load full puzzle image
    val context = LocalContext.current
    val fullBitmap = remember(puzzleData.id) {
        PuzzleImages.getPuzzleImage(context, puzzleData.id)
    }

    // Cut puzzle into pieces (seeded so a resumed game gets the same jigsaw cut)
    val cut = remember(fullBitmap, cols, rows, pieceStyle) {
        PieceCutter.cut(fullBitmap, cols, rows, pieceStyle, seed = puzzleData.id * 1000 + cols * 10 + rows)
    }
    val piecesMap = cut.pieces
    val geometry = cut.geometry

    // Placed pieces: slotIndex -> pieceId
    val placedPieces = remember { mutableStateMapOf<Int, Int>() }
    // Remaining pieces in tray: list of pieceIds
    var remainingPieceIds by remember { mutableStateOf<List<Int>>(emptyList()) }
    var selectedPieceId by remember { mutableStateOf<Int?>(null) }
    var showHintOverlay by remember { mutableStateOf(false) }
    var isPuzzleCompleted by remember { mutableStateOf(false) }

    // Wrong-placement feedback: slot flashed red, retriggered by bumping the counter
    var wrongSlot by remember { mutableStateOf<Int?>(null) }
    var wrongFeedbackCount by remember { mutableIntStateOf(0) }
    LaunchedEffect(wrongFeedbackCount) {
        if (wrongFeedbackCount > 0) {
            delay(900)
            wrongSlot = null
        }
    }

    // Drag & drop state
    var draggingPieceId by remember { mutableStateOf<Int?>(null) }
    var dragPosition by remember { mutableStateOf(Offset.Zero) }

    // Grid bounds for drag drop collision checking
    val slotBounds = remember { mutableStateMapOf<Int, Rect>() }

    // Initialize state from savedState or fresh game
    LaunchedEffect(puzzleData.id, difficulty) {
        placedPieces.clear()
        if (savedState != null && savedState.puzzleId == puzzleData.id && savedState.difficulty == difficulty) {
            placedPieces.putAll(savedState.placedPieces)
            remainingPieceIds = savedState.remainingPieceIds
        } else {
            remainingPieceIds = (0 until totalPieces).shuffled()
        }
    }

    // Save game state helper
    fun saveProgress() {
        if (!isPuzzleCompleted) {
            repository.saveGameState(
                SavedGameState(
                    puzzleId = puzzleData.id,
                    difficulty = difficulty,
                    placedPieces = placedPieces.toMap(),
                    remainingPieceIds = remainingPieceIds,
                    pieceStyle = pieceStyle
                )
            )
        }
    }

    // Check completion
    fun checkCompletion() {
        if (placedPieces.size == totalPieces) {
            isPuzzleCompleted = true
            repository.markPuzzleSolved(puzzleData.id)
        } else {
            saveProgress()
        }
    }

    // Placement handler: places the piece if it belongs in the slot, otherwise flashes the slot red
    fun tryPlacePiece(pieceId: Int, targetSlotIndex: Int): Boolean {
        if (pieceId == targetSlotIndex && placedPieces[targetSlotIndex] == null) {
            placedPieces[targetSlotIndex] = pieceId
            remainingPieceIds = remainingPieceIds.filter { it != pieceId }
            if (selectedPieceId == pieceId) selectedPieceId = null
            wrongSlot = null
            checkCompletion()
            return true
        }
        wrongSlot = targetSlotIndex
        wrongFeedbackCount++
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        return false
    }

    // System back gesture / button behaves like the top-bar Back button: save and return to menu
    BackHandler(enabled = !isPuzzleCompleted) {
        saveProgress()
        onBackToMenu()
    }

    val board: @Composable (Modifier) -> Unit = { modifier ->
        Box(modifier = modifier.padding(4.dp), contentAlignment = Alignment.Center) {
            BoardArea(
                cols = cols,
                rows = rows,
                fullBitmap = fullBitmap,
                piecesMap = piecesMap,
                geometry = geometry,
                pieceStyle = pieceStyle,
                placedPieces = placedPieces,
                selectedPieceId = selectedPieceId,
                wrongSlot = wrongSlot,
                showHintOverlay = showHintOverlay && difficulty.hintsAllowed,
                onSlotClicked = { slotIndex ->
                    selectedPieceId?.let { selId -> tryPlacePiece(selId, slotIndex) }
                },
                onSlotPositioned = { slotIndex, rect -> slotBounds[slotIndex] = rect }
            )
            WrongPlacementMessage(
                visible = wrongSlot != null,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp)
            )
        }
    }

    val tray: @Composable (Modifier) -> Unit = { modifier ->
        Box(
            modifier = modifier
                .background(Color(0xFF231034))
                .border(BorderStroke(1.dp, Color(0xFFFF9800).copy(alpha = 0.5f)))
                .then(if (isLandscape) Modifier else Modifier.navigationBarsPadding().padding(bottom = 12.dp)),
            contentAlignment = Alignment.Center
        ) {
            PieceTray(
                remainingPieceIds = remainingPieceIds,
                piecesMap = piecesMap,
                selectedPieceId = selectedPieceId,
                vertical = isLandscape,
                onPieceSelected = { id ->
                    selectedPieceId = if (selectedPieceId == id) null else id
                },
                onDragStart = { pieceId, startRootOffset ->
                    draggingPieceId = pieceId
                    dragPosition = startRootOffset
                },
                onDrag = { dragAmount -> dragPosition += dragAmount },
                onDragEnd = {
                    draggingPieceId?.let { pId ->
                        // Dropped back on the tray or off the board: piece just returns, no feedback
                        slotBounds.entries
                            .firstOrNull { it.value.contains(dragPosition) }
                            ?.let { tryPlacePiece(pId, it.key) }
                        draggingPieceId = null
                    }
                }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF14071E))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameTopBar(
                title = puzzleData.title,
                location = puzzleData.location,
                progress = "${placedPieces.size} / $totalPieces",
                hintsAllowed = difficulty.hintsAllowed,
                showHintOverlay = showHintOverlay,
                compact = isLandscape,
                onToggleHint = { showHintOverlay = !showHintOverlay },
                onBackClicked = {
                    saveProgress()
                    onBackToMenu()
                }
            )

            if (isLandscape) {
                // Landscape: board fills the left, tray runs down the right-hand side
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        // Clear a side navigation bar / camera cutout and the bottom gesture bar
                        .windowInsetsPadding(sideInsets())
                        .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                ) {
                    board(Modifier.fillMaxHeight().weight(0.8f))
                    tray(Modifier.fillMaxHeight().weight(0.2f))
                }
            } else {
                // Portrait: board fills the top (100% width), tray along the bottom
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    board(Modifier.fillMaxWidth().weight(0.74f))
                    tray(Modifier.fillMaxWidth().weight(0.26f))
                }
            }
        }

        // Floating Dragged Piece Preview Overlay
        draggingPieceId?.let { pId ->
            piecesMap[pId]?.let { piece ->
                Image(
                    bitmap = piece.imageBitmap,
                    contentDescription = "Dragging piece",
                    modifier = Modifier
                        .size(80.dp)
                        .offset {
                            IntOffset(
                                (dragPosition.x - 40.dp.toPx()).roundToInt(),
                                (dragPosition.y - 40.dp.toPx()).roundToInt()
                            )
                        }
                        .then(if (pieceStyle == PieceStyle.RECTANGLE) Modifier.shadow(12.dp, CircleShape) else Modifier)
                        .alpha(0.9f)
                )
            }
        }

        // Win Dialog
        if (isPuzzleCompleted) {
            WinDialog(
                puzzleTitle = puzzleData.title,
                onPlayNext = onPlayNextPuzzle,
                onBackToMenu = onBackToMenu
            )
        }
    }
}

/** Navigation bar and display cutout insets on the left and right edges of the screen. */
@Composable
private fun sideInsets(): WindowInsets =
    WindowInsets.navigationBars.union(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)

@Composable
private fun WrongPlacementMessage(visible: Boolean, modifier: Modifier = Modifier) {
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut(), modifier = modifier) {
        Text(
            text = "Not quite — that piece goes somewhere else",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .background(WrongRed.copy(alpha = 0.9f), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun GameTopBar(
    title: String,
    location: String,
    progress: String,
    hintsAllowed: Boolean,
    showHintOverlay: Boolean,
    compact: Boolean,
    onToggleHint: () -> Unit,
    onBackClicked: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF28103A))
            .statusBarsPadding()
            .windowInsetsPadding(sideInsets())
            .padding(top = if (compact) 2.dp else 16.dp, bottom = if (compact) 2.dp else 8.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Left Controls: Back button
        IconButton(onClick = onBackClicked) {
            Canvas(modifier = Modifier.size(24.dp)) {
                val w = size.width
                val h = size.height
                val path = Path().apply {
                    moveTo(w * 0.7f, h * 0.5f)
                    lineTo(w * 0.25f, h * 0.5f)
                    moveTo(w * 0.45f, h * 0.25f)
                    lineTo(w * 0.25f, h * 0.5f)
                    lineTo(w * 0.45f, h * 0.75f)
                }
                drawPath(
                    path = path,
                    color = Color.White,
                    style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                color = Color(0xFFFFD54F),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$location • $progress",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 11.sp
            )
        }

        if (hintsAllowed) {
            Box(
                modifier = Modifier.padding(end = 20.dp)
            ) {
                IconButton(
                    onClick = onToggleHint,
                    modifier = Modifier
                        .background(
                            color = if (showHintOverlay) Color(0xFFFF9800) else Color(0x33FFFFFF),
                            shape = CircleShape
                        )
                ) {
                    Canvas(modifier = Modifier.size(22.dp)) {
                        val w = size.width
                        val h = size.height
                        drawCircle(
                            color = if (showHintOverlay) Color.Black else Color.Yellow,
                            center = Offset(w * 0.5f, h * 0.4f),
                            radius = w * 0.35f
                        )
                        drawRect(
                            color = if (showHintOverlay) Color.Black else Color.Yellow,
                            topLeft = Offset(w * 0.38f, h * 0.72f),
                            size = androidx.compose.ui.geometry.Size(w * 0.24f, h * 0.18f)
                        )
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.size(44.dp).padding(end = 20.dp))
        }
    }
}

/**
 * Lays the content out at the size of a padded jigsaw bitmap, centred on the cell, so knobs
 * extend into neighbouring cells. Horizontal and vertical scale follow the (stretched) cell.
 */
private fun Modifier.expandToPiece(g: PieceGeometry): Modifier = layout { measurable, constraints ->
    val w = constraints.maxWidth
    val h = constraints.maxHeight
    val ew = (w * g.bitmapWidth / g.pieceWidth.toFloat()).roundToInt()
    val eh = (h * g.bitmapHeight / g.pieceHeight.toFloat()).roundToInt()
    val placeable = measurable.measure(Constraints.fixed(ew, eh))
    layout(w, h) {
        placeable.place(-(ew - w) / 2, -(eh - h) / 2)
    }
}

@Composable
fun BoardArea(
    cols: Int,
    rows: Int,
    fullBitmap: ImageBitmap,
    piecesMap: Map<Int, PuzzlePiece>,
    geometry: PieceGeometry,
    pieceStyle: PieceStyle,
    placedPieces: Map<Int, Int>,
    selectedPieceId: Int?,
    wrongSlot: Int?,
    showHintOverlay: Boolean,
    onSlotClicked: (Int) -> Unit,
    onSlotPositioned: (Int, Rect) -> Unit
) {
    val jigsaw = pieceStyle == PieceStyle.JIGSAW

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1B0B28))
            .border(BorderStroke(2.dp, Color(0xFFFF9800)))
    ) {
        // Background Hint Image (Translucent if enabled)
        if (showHintOverlay) {
            Image(
                bitmap = fullBitmap,
                contentDescription = "Hint Preview",
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.35f),
                contentScale = ContentScale.FillBounds
            )
        }

        // Grid of Slots
        Column(modifier = Modifier.fillMaxSize()) {
            for (r in 0 until rows) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    for (c in 0 until cols) {
                        val slotIndex = r * cols + c
                        val placedPieceId = placedPieces[slotIndex]
                        // Only reveal the selected piece's correct slot when hints are on
                        // (showHintOverlay is already false on Hard).
                        val hintHere = showHintOverlay && selectedPieceId == slotIndex && placedPieceId == null
                        val wrongHere = wrongSlot == slotIndex

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .then(
                                    if (jigsaw) Modifier else Modifier.border(
                                        BorderStroke(
                                            if (wrongHere) 2.dp else 0.5.dp,
                                            when {
                                                wrongHere -> WrongRed
                                                hintHere -> Color(0xFFFFE082)
                                                else -> Color(0x44FFFFFF)
                                            }
                                        )
                                    )
                                )
                                .onGloballyPositioned { coordinates ->
                                    onSlotPositioned(slotIndex, coordinates.boundsInRoot())
                                }
                                .clickable { onSlotClicked(slotIndex) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (jigsaw) {
                                JigsawSlot(
                                    piece = piecesMap[slotIndex],
                                    placed = placedPieceId != null,
                                    geometry = geometry,
                                    hintHere = hintHere,
                                    wrongHere = wrongHere
                                )
                            } else {
                                if (placedPieceId != null) {
                                    piecesMap[placedPieceId]?.let { piece ->
                                        Image(
                                            bitmap = piece.imageBitmap,
                                            contentDescription = "Placed piece $placedPieceId",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.FillBounds
                                        )
                                    }
                                }
                                if (hintHere || wrongHere) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(if (wrongHere) WrongRed.copy(alpha = 0.4f) else Color(0x55FF9800))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** One board cell in jigsaw mode: the placed piece, or the empty slot's jigsaw outline. */
@Composable
private fun JigsawSlot(
    piece: PuzzlePiece?,
    placed: Boolean,
    geometry: PieceGeometry,
    hintHere: Boolean,
    wrongHere: Boolean
) {
    if (piece == null) return
    Box(modifier = Modifier.expandToPiece(geometry)) {
        if (placed) {
            Image(
                bitmap = piece.imageBitmap,
                contentDescription = "Placed piece ${piece.id}",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
        }
        val outline = piece.outline
        if (outline != null && (!placed || wrongHere)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val sx = size.width / geometry.bitmapWidth
                val sy = size.height / geometry.bitmapHeight
                val strokePx = (if (wrongHere) 2.dp else 0.75.dp).toPx() / ((sx + sy) / 2f)
                withTransform({ scale(sx, sy, pivot = Offset.Zero) }) {
                    when {
                        wrongHere -> drawPath(outline, WrongRed.copy(alpha = 0.4f))
                        hintHere -> drawPath(outline, Color(0x55FF9800))
                    }
                    drawPath(
                        path = outline,
                        color = when {
                            wrongHere -> WrongRed
                            hintHere -> Color(0xFFFFE082)
                            else -> Color(0x44FFFFFF)
                        },
                        style = Stroke(width = strokePx)
                    )
                }
            }
        }
    }
}

@Composable
fun PieceTray(
    remainingPieceIds: List<Int>,
    piecesMap: Map<Int, PuzzlePiece>,
    selectedPieceId: Int?,
    vertical: Boolean,
    onPieceSelected: (Int) -> Unit,
    onDragStart: (Int, Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit
) {
    if (remainingPieceIds.isEmpty()) {
        Text(
            text = "All pieces placed! 🎉",
            color = Color(0xFFFFD54F),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        return
    }

    val item: @Composable (Int) -> Unit = { pieceId ->
        piecesMap[pieceId]?.let { piece ->
            PieceTrayItem(
                piece = piece,
                isSelected = selectedPieceId == pieceId,
                vertical = vertical,
                onPieceSelected = onPieceSelected,
                onDragStart = onDragStart,
                onDrag = onDrag,
                onDragEnd = onDragEnd
            )
        }
    }

    if (vertical) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(remainingPieceIds, key = { it }) { item(it) }
        }
    } else {
        LazyRow(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 10.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(remainingPieceIds, key = { it }) { item(it) }
        }
    }
}

@Composable
fun PieceTrayItem(
    piece: PuzzlePiece,
    isSelected: Boolean,
    vertical: Boolean,
    onPieceSelected: (Int) -> Unit,
    onDragStart: (Int, Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit
) {
    var itemBoundsInRoot by remember { mutableStateOf(Rect.Zero) }

    Box(
        modifier = Modifier
            // Constant piece size within the tray's cross-axis
            .then(if (vertical) Modifier.fillMaxWidth(0.72f) else Modifier.fillMaxHeight(0.72f))
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF381A4C))
            .border(
                BorderStroke(
                    if (isSelected) 3.dp else 1.dp,
                    if (isSelected) Color(0xFFFFD54F) else Color(0x66FFFFFF)
                ),
                shape = RoundedCornerShape(8.dp)
            )
            .onGloballyPositioned { coords ->
                itemBoundsInRoot = coords.boundsInRoot()
            }
            .clickable { onPieceSelected(piece.id) }
            .pointerInput(piece.id, vertical) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var isDraggingPiece = false
                    var totalDrag = Offset.Zero

                    while (true) {
                        val event = awaitPointerEvent()
                        val dragChange = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!dragChange.pressed) {
                            if (isDraggingPiece) {
                                onDragEnd()
                            }
                            break
                        }

                        val delta = dragChange.positionChange()
                        if (!isDraggingPiece) {
                            totalDrag += delta
                            // Board is above the tray in portrait, to the left of it in landscape
                            val towardsBoard = if (vertical) totalDrag.x < -10f else totalDrag.y < -10f
                            if (towardsBoard || totalDrag.getDistance() > 30f) {
                                isDraggingPiece = true
                                val rootTouch = itemBoundsInRoot.topLeft + dragChange.position
                                onDragStart(piece.id, rootTouch)
                                dragChange.consume()
                            }
                        } else {
                            onDrag(delta)
                            dragChange.consume()
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            bitmap = piece.imageBitmap,
            contentDescription = "Piece ${piece.id}",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun WinDialog(
    puzzleTitle: String,
    onPlayNext: () -> Unit,
    onBackToMenu: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { },
        title = {
            Text(
                text = "🎉 Puzzle Completed! 🎉",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD54F),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Text(
                text = "Congratulations! You completed '$puzzleTitle'!",
                fontSize = 16.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = onPlayNext,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
            ) {
                Text("Next Puzzle", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Button(
                onClick = onBackToMenu,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF555555))
            ) {
                Text("Main Menu")
            }
        },
        containerColor = Color(0xFF2A123D),
        shape = RoundedCornerShape(16.dp)
    )
}
