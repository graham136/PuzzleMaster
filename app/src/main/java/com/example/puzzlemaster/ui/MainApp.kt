package com.example.puzzlemaster.ui

import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.puzzlemaster.data.PuzzleCatalog
import com.example.puzzlemaster.data.PuzzleData
import com.example.puzzlemaster.data.PuzzleRepository
import com.example.puzzlemaster.model.Difficulty
import com.example.puzzlemaster.model.PieceStyle
import com.example.puzzlemaster.model.SavedGameState
import com.example.puzzlemaster.ui.screens.DifficultyScreen
import com.example.puzzlemaster.ui.screens.GameScreen
import com.example.puzzlemaster.ui.screens.MainMenuScreen
import com.example.puzzlemaster.ui.screens.SplashScreen

sealed class Screen {
    object Splash : Screen()
    object MainMenu : Screen()
    object DifficultySelect : Screen()
    data class Game(
        val puzzleData: PuzzleData,
        val difficulty: Difficulty,
        val pieceStyle: PieceStyle,
        val savedState: SavedGameState? = null
    ) : Screen()
}

@Composable
fun MainApp() {
    val context = LocalContext.current
    val repository = remember { PuzzleRepository(context) }

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Splash) }
    var hasSavedGame by remember { mutableStateOf(repository.hasSavedGame()) }
    var pieceStyle by remember { mutableStateOf(repository.getPieceStyle()) }

    fun refreshSavedGameState() {
        hasSavedGame = repository.hasSavedGame()
    }

    Crossfade(targetState = currentScreen, label = "ScreenNavigation") { screen ->
        when (screen) {
            is Screen.Splash -> {
                SplashScreen(
                    onSplashFinished = {
                        refreshSavedGameState()
                        currentScreen = Screen.MainMenu
                    }
                )
            }
            is Screen.MainMenu -> {
                refreshSavedGameState()
                MainMenuScreen(
                    hasSavedGame = hasSavedGame,
                    onContinueClicked = {
                        val saved = repository.loadGameState()
                        if (saved != null) {
                            val puzzle = PuzzleCatalog.ALL_PUZZLES.firstOrNull { it.id == saved.puzzleId }
                                ?: repository.getNextPuzzle()
                            currentScreen = Screen.Game(
                                puzzleData = puzzle,
                                difficulty = saved.difficulty,
                                pieceStyle = saved.pieceStyle,
                                savedState = saved
                            )
                        } else {
                            val nextPuzzle = repository.getNextPuzzle()
                            currentScreen = Screen.Game(nextPuzzle, Difficulty.EASY, pieceStyle)
                        }
                    },
                    onNewPuzzleClicked = {
                        currentScreen = Screen.DifficultySelect
                    },
                    onExitClicked = { }
                )
            }
            is Screen.DifficultySelect -> {
                DifficultyScreen(
                    pieceStyle = pieceStyle,
                    onPieceStyleChanged = { style ->
                        pieceStyle = style
                        repository.setPieceStyle(style)
                    },
                    onDifficultySelected = { difficulty ->
                        repository.clearSavedGame()
                        refreshSavedGameState()
                        val nextPuzzle = repository.getNextPuzzle()
                        currentScreen = Screen.Game(
                            puzzleData = nextPuzzle,
                            difficulty = difficulty,
                            pieceStyle = pieceStyle,
                            savedState = null
                        )
                    },
                    onBackClicked = {
                        refreshSavedGameState()
                        currentScreen = Screen.MainMenu
                    }
                )
            }
            is Screen.Game -> {
                GameScreen(
                    puzzleData = screen.puzzleData,
                    difficulty = screen.difficulty,
                    pieceStyle = screen.pieceStyle,
                    repository = repository,
                    savedState = screen.savedState,
                    onBackToMenu = {
                        refreshSavedGameState()
                        currentScreen = Screen.MainMenu
                    },
                    onPlayNextPuzzle = {
                        val nextPuzzle = repository.getNextPuzzle()
                        currentScreen = Screen.Game(
                            puzzleData = nextPuzzle,
                            difficulty = screen.difficulty,
                            pieceStyle = pieceStyle,
                            savedState = null
                        )
                    }
                )
            }
        }
    }
}
