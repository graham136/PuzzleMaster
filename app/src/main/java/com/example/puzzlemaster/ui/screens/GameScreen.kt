package com.example.puzzlemaster.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puzzlemaster.data.PuzzleArtGenerator
import com.example.puzzlemaster.data.PuzzleData
import com.example.puzzlemaster.data.PuzzleRepository
import com.example.puzzlemaster.model.Difficulty
import com.example.puzzlemaster.model.PuzzlePiece
import com.example.puzzlemaster.model.SavedGameState
import kotlin.math.roundToInt

@Composable
fun GameScreen(
    puzzleData: PuzzleData,
    difficulty: Difficulty,
    repository: PuzzleRepository,
    savedState: SavedGameState? = null,
    onBackToMenu: () -> Unit,
    onPlayNextPuzzle: () -> Unit
) {
    val cols = difficulty.cols
    val rows = difficulty.rows
    val totalPieces = difficulty.pieceCount

    // Load full puzzle image
    val fullBitmap = remember(puzzleData.id) {
        PuzzleArtGenerator.getPuzzleImage(puzzleData.id, width = 800, height = 800)
    }

    // Crop puzzle into pieces
    val piecesMap = remember(fullBitmap, cols, rows) {
        cropImageIntoPieces(fullBitmap, cols, rows)
    }

    // Placed pieces: slotIndex -> pieceId
    val placedPieces = remember { mutableStateMapOf<Int, Int>() }
    // Remaining pieces in tray: list of pieceIds
    var remainingPieceIds by remember { mutableStateOf<List<Int>>(emptyList()) }
    var selectedPieceId by remember { mutableStateOf<Int?>(null) }
    var showHintOverlay by remember { mutableStateOf(false) }
    var isViewingFullPuzzle by remember { mutableStateOf(false) }
    var isPuzzleCompleted by remember { mutableStateOf(false) }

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
            placedPieces.clear()
            val allIds = (0 until totalPieces).shuffled()
            remainingPieceIds = allIds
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
                    remainingPieceIds = remainingPieceIds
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

    // Placement handler
    fun tryPlacePiece(pieceId: Int, targetSlotIndex: Int): Boolean {
        if (pieceId == targetSlotIndex) {
            placedPieces[targetSlotIndex] = pieceId
            remainingPieceIds = remainingPieceIds.filter { it != pieceId }
            if (selectedPieceId == pieceId) selectedPieceId = null
            checkCompletion()
            return true
        }
        return false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF14071E))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            GameTopBar(
                title = puzzleData.title,
                location = puzzleData.location,
                progress = "${placedPieces.size} / $totalPieces",
                hintsAllowed = difficulty.hintsAllowed,
                showHintOverlay = showHintOverlay,
                isViewingFullPuzzle = isViewingFullPuzzle,
                onViewPressedChange = { isViewing ->
                    isViewingFullPuzzle = isViewing
                },
                onToggleHint = { showHintOverlay = !showHintOverlay },
                onBackClicked = {
                    saveProgress()
                    onBackToMenu()
                }
            )

            // Split Layout: Top 4/5 (80%) Puzzle Board, Bottom 1/5 (20%) Draggable Piece Tray
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                // Top Board Area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.74f)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BoardArea(
                        cols = cols,
                        rows = rows,
                        fullBitmap = fullBitmap,
                        piecesMap = piecesMap,
                        placedPieces = placedPieces,
                        selectedPieceId = selectedPieceId,
                        showHintOverlay = showHintOverlay && difficulty.hintsAllowed,
                        onSlotClicked = { slotIndex ->
                            selectedPieceId?.let { selId ->
                                tryPlacePiece(selId, slotIndex)
                            }
                        },
                        onSlotPositioned = { slotIndex, rect ->
                            slotBounds[slotIndex] = rect
                        }
                    )
                }

                // Bottom Draggable Tray Line (Larger scroll contact surface)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.26f) // Taller tray for expanded scroll touch target
                        .background(Color(0xFF231034))
                        .border(
                            BorderStroke(1.dp, Color(0xFFFF9800).copy(alpha = 0.5f))
                        )
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PieceTray(
                        remainingPieceIds = remainingPieceIds,
                        piecesMap = piecesMap,
                        selectedPieceId = selectedPieceId,
                        onPieceSelected = { id ->
                            selectedPieceId = if (selectedPieceId == id) null else id
                        },
                        onDragStart = { pieceId, startRootOffset ->
                            draggingPieceId = pieceId
                            dragPosition = startRootOffset
                        },
                        onDrag = { dragAmount ->
                            dragPosition += dragAmount
                        },
                        onDragEnd = {
                            draggingPieceId?.let { pId ->
                                for ((slotIdx, bounds) in slotBounds) {
                                    if (bounds.contains(dragPosition)) {
                                        if (tryPlacePiece(pId, slotIdx)) {
                                            break
                                        }
                                    }
                                }
                                draggingPieceId = null
                            }
                        }
                    )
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
                        .shadow(12.dp, CircleShape)
                        .alpha(0.9f)
                )
            }
        }

        // Full Puzzle Solution Overlay (Held View Button)
        if (isViewingFullPuzzle) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .clickable(enabled = false) {}, // Intercept touch events
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = puzzleData.title,
                        color = Color(0xFFFFD54F),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Image(
                        bitmap = fullBitmap,
                        contentDescription = "Full Puzzle Solution View",
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .border(BorderStroke(3.dp, Color(0xFFFF9800)), RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Fit
                    )

                    Text(
                        text = "Release View button to close overlay",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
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

@Composable
fun GameTopBar(
    title: String,
    location: String,
    progress: String,
    hintsAllowed: Boolean,
    showHintOverlay: Boolean,
    isViewingFullPuzzle: Boolean,
    onViewPressedChange: (Boolean) -> Unit,
    onToggleHint: () -> Unit,
    onBackClicked: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF28103A))
            .statusBarsPadding()
            .padding(top = 16.dp, bottom = 8.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Left Controls: Back button & View button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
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

            // View Button (Hold to preview complete puzzle)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isViewingFullPuzzle) Color(0xFFFF9800) else Color(0x33FFFFFF))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                onViewPressedChange(true)
                                tryAwaitRelease()
                                onViewPressedChange(false)
                            }
                        )
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    EyeIcon(tint = if (isViewingFullPuzzle) Color.Black else Color.White)
                    Text(
                        text = "View",
                        color = if (isViewingFullPuzzle) Color.Black else Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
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
        } else {
            Spacer(modifier = Modifier.size(44.dp))
        }
    }
}

@Composable
fun EyeIcon(tint: Color = Color.White) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val eyePath = Path().apply {
            moveTo(0f, h * 0.5f)
            cubicTo(w * 0.25f, h * 0.1f, w * 0.75f, h * 0.1f, w, h * 0.5f)
            cubicTo(w * 0.75f, h * 0.9f, w * 0.25f, h * 0.9f, 0f, h * 0.5f)
            close()
        }
        drawPath(
            path = eyePath,
            color = tint,
            style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(
            color = tint,
            center = Offset(w * 0.5f, h * 0.5f),
            radius = w * 0.18f
        )
    }
}

@Composable
fun BoardArea(
    cols: Int,
    rows: Int,
    fullBitmap: ImageBitmap,
    piecesMap: Map<Int, PuzzlePiece>,
    placedPieces: Map<Int, Int>,
    selectedPieceId: Int?,
    showHintOverlay: Boolean,
    onSlotClicked: (Int) -> Unit,
    onSlotPositioned: (Int, Rect) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        val maxW = maxWidth
        val maxH = maxHeight
        val aspect = cols.toFloat() / rows.toFloat()

        val boardW = if (maxW.value / aspect <= maxH.value) maxW else maxH * aspect
        val boardH = boardW / aspect

        Box(
            modifier = Modifier
                .size(boardW, boardH)
                .clip(RoundedCornerShape(12.dp))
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

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .border(
                                        BorderStroke(
                                            0.5.dp,
                                            if (selectedPieceId == slotIndex) Color(0xFFFFE082) else Color(0x44FFFFFF)
                                        )
                                    )
                                    .onGloballyPositioned { coordinates ->
                                        onSlotPositioned(slotIndex, coordinates.boundsInRoot())
                                    }
                                    .clickable { onSlotClicked(slotIndex) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (placedPieceId != null) {
                                    piecesMap[placedPieceId]?.let { piece ->
                                        Image(
                                            bitmap = piece.imageBitmap,
                                            contentDescription = "Placed piece $placedPieceId",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.FillBounds
                                        )
                                    }
                                } else {
                                    if (selectedPieceId == slotIndex && showHintOverlay) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color(0x55FF9800))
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
}

@Composable
fun PieceTray(
    remainingPieceIds: List<Int>,
    piecesMap: Map<Int, PuzzlePiece>,
    selectedPieceId: Int?,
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
            fontWeight = FontWeight.Bold
        )
    } else {
        LazyRow(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 10.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(remainingPieceIds, key = { it }) { pieceId ->
                piecesMap[pieceId]?.let { piece ->
                    PieceTrayItem(
                        piece = piece,
                        isSelected = selectedPieceId == pieceId,
                        onPieceSelected = onPieceSelected,
                        onDragStart = onDragStart,
                        onDrag = onDrag,
                        onDragEnd = onDragEnd
                    )
                }
            }
        }
    }
}

@Composable
fun PieceTrayItem(
    piece: PuzzlePiece,
    isSelected: Boolean,
    onPieceSelected: (Int) -> Unit,
    onDragStart: (Int, Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit
) {
    var itemBoundsInRoot by remember { mutableStateOf(Rect.Zero) }

    Box(
        modifier = Modifier
            .fillMaxHeight(0.72f) // Maintains constant piece size within taller container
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
            .pointerInput(piece.id) {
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
                            // If user drags upwards towards the puzzle board or drags more than threshold
                            if (totalDrag.y < -10f || totalDrag.getDistance() > 30f) {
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

// Helper to cut bitmap into pieces
private fun cropImageIntoPieces(
    fullImage: ImageBitmap,
    cols: Int,
    rows: Int
): Map<Int, PuzzlePiece> {
    val androidBitmap = fullImage.asAndroidBitmap()
    val width = androidBitmap.width
    val height = androidBitmap.height
    val pieceW = width / cols
    val pieceH = height / rows

    val map = mutableMapOf<Int, PuzzlePiece>()
    for (r in 0 until rows) {
        for (c in 0 until cols) {
            val id = r * cols + c
            val cropped = Bitmap.createBitmap(
                androidBitmap,
                c * pieceW,
                r * pieceH,
                pieceW,
                pieceH
            )
            map[id] = PuzzlePiece(
                id = id,
                correctRow = r,
                correctCol = c,
                imageBitmap = cropped.asImageBitmap()
            )
        }
    }
    return map
}
