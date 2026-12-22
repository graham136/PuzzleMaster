package com.example.puzzlemaster.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as rowItems
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puzzlemaster.data.PuzzleCatalog
import com.example.puzzlemaster.data.PuzzleData
import com.example.puzzlemaster.data.PuzzleImages
import com.example.puzzlemaster.data.PuzzleRepository
import com.example.puzzlemaster.model.Difficulty
import com.example.puzzlemaster.model.PuzzleCategory
import com.example.puzzlemaster.ui.formatTime

/** All pictures, grouped by category. Solved ones carry a tick and the best time at [difficulty]. */
@Composable
fun GalleryScreen(
    difficulty: Difficulty,
    repository: PuzzleRepository,
    onPuzzleChosen: (PuzzleData) -> Unit,
    onBackClicked: () -> Unit
) {
    val completed = remember { repository.getCompletedPuzzleIds() }
    val sections = remember {
        PuzzleCategory.entries.map { c -> c to PuzzleCatalog.ALL_PUZZLES.filter { it.category == c } }
            .filter { it.second.isNotEmpty() }
    }
    // Grid index of each section heading, for the category chips to jump to
    val headingIndex = remember {
        var i = 0
        sections.associate { (c, puzzles) -> (c to i).also { i += puzzles.size + 1 } }
    }
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBackClicked) {
                Text("‹ Back", color = Color(0xFFFFCC80), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Choose a Picture", color = Color(0xFFFFD54F), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    "${difficulty.displayName} · ${difficulty.pieceCount} pieces · ${completed.size}/${PuzzleCatalog.ALL_PUZZLES.size} solved",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )
            }
            // Balances the back button so the title stays centred
            Box(modifier = Modifier.padding(horizontal = 36.dp))
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rowItems(sections.map { it.first }) { category ->
                Text(
                    text = category.displayName,
                    color = Color(0xFFFFCC80),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .border(BorderStroke(1.5.dp, Color(0xFFFFCC80)), RoundedCornerShape(50))
                        .clickable {
                            scope.launch { gridState.animateScrollToItem(headingIndex.getValue(category)) }
                        }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Adaptive(minSize = 150.dp),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            sections.forEach { (category, puzzles) ->
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        category.displayName,
                        color = Color(0xFFFFCC80),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(puzzles, key = { it.id }) { puzzle ->
                    GalleryTile(
                        puzzle = puzzle,
                        solved = puzzle.id in completed,
                        bestSeconds = repository.getBestTime(puzzle.id, difficulty),
                        onClick = { onPuzzleChosen(puzzle) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GalleryTile(puzzle: PuzzleData, solved: Boolean, bestSeconds: Int?, onClick: () -> Unit) {
    val context = LocalContext.current
    val thumbnail = remember(puzzle.id) { PuzzleImages.getThumbnail(context, puzzle.id) }

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF2A123D))
            .border(BorderStroke(1.dp, Color(0x55FFCC80)), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box {
            Image(
                bitmap = thumbnail,
                contentDescription = puzzle.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )
            if (solved) {
                Text(
                    "✓",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .background(Color(0xFF43A047), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(
                puzzle.title,
                color = Color(0xFFFFD54F),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = bestSeconds?.let { "Best ${formatTime(it)}" } ?: puzzle.location,
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
