package com.example.puzzlemaster.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.puzzlemaster.data.DailyPuzzle
import com.example.puzzlemaster.data.PuzzleCatalog
import com.example.puzzlemaster.data.PuzzleData
import com.example.puzzlemaster.data.PuzzleRepository
import com.example.puzzlemaster.model.Difficulty
import com.example.puzzlemaster.model.PieceStyle
import com.example.puzzlemaster.model.SavedGameState
import com.example.puzzlemaster.ui.screens.GalleryScreen
import com.example.puzzlemaster.ui.screens.GameScreen
import com.example.puzzlemaster.ui.screens.MainMenuScreen
import com.example.puzzlemaster.ui.screens.NewPuzzleScreen
import com.example.puzzlemaster.ui.screens.SplashScreen
import com.example.puzzlemaster.ui.screens.StatsScreen

sealed class Screen {
    object Splash : Screen()
    object MainMenu : Screen()
    object NewPuzzle : Screen()
    object Gallery : Screen()
    object Stats : Screen()
    data class Game(
        val puzzleData: PuzzleData,
        val difficulty: Difficulty,
        val pieceStyle: PieceStyle,
        val rotationMode: Boolean,
        val dailyDay: Int? = null,
        val savedState: SavedGameState? = null,
        // Makes every game a distinct screen, even the same puzzle twice in a row
        val session: Long = System.nanoTime()
    ) : Screen()
}

@Composable
fun MainApp() {
    val context = LocalContext.current
    val repository = remember { PuzzleRepository(context) }

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Splash) }
    var savedGame by remember { mutableStateOf(repository.loadGameState()) }
    var pieceStyle by remember { mutableStateOf(repository.getPieceStyle()) }
    var difficulty by remember { mutableStateOf(repository.getDifficulty()) }
    var rotationMode by remember { mutableStateOf(repository.getRotationMode()) }
    var background by remember { mutableStateOf(repository.getBackground()) }

    fun refreshSavedGameState() {
        savedGame = repository.loadGameState()
    }

    /** Starts a fresh game with the current settings; any saved game is discarded. */
    fun startGame(puzzle: PuzzleData, gameDifficulty: Difficulty = difficulty, dailyDay: Int? = null) {
        repository.clearSavedGame()
        currentScreen = Screen.Game(puzzle, gameDifficulty, pieceStyle, rotationMode, dailyDay)
    }

    fun resume(saved: SavedGameState) {
        val puzzle = PuzzleCatalog.ALL_PUZZLES.firstOrNull { it.id == saved.puzzleId } ?: return
        currentScreen = Screen.Game(
            puzzleData = puzzle,
            difficulty = saved.difficulty,
            pieceStyle = saved.pieceStyle,
            rotationMode = saved.rotationMode,
            dailyDay = saved.dailyDay,
            savedState = saved
        )
    }

    fun toMenu() {
        refreshSavedGameState()
        currentScreen = Screen.MainMenu
    }

    // Back from the sub-screens goes to the menu (the game screen handles back itself)
    BackHandler(enabled = currentScreen is Screen.NewPuzzle || currentScreen is Screen.Stats) { toMenu() }
    BackHandler(enabled = currentScreen is Screen.Gallery) { currentScreen = Screen.NewPuzzle }

    Crossfade(targetState = currentScreen, label = "ScreenNavigation") { screen ->
        when (screen) {
            is Screen.Splash -> {
                SplashScreen(onSplashFinished = { toMenu() })
            }
            is Screen.MainMenu -> {
                val today = DailyPuzzle.today()
                MainMenuScreen(
                    hasSavedGame = savedGame != null,
                    dailyInProgress = savedGame?.dailyDay == today,
                    dailyDone = repository.isDailyDone(today),
                    dailyStreak = repository.getDailyStreak(),
                    onContinueClicked = { savedGame?.let { resume(it) } },
                    onDailyClicked = {
                        val saved = savedGame
                        if (saved != null && saved.dailyDay == today) {
                            resume(saved)
                        } else {
                            startGame(DailyPuzzle.puzzleFor(today), DailyPuzzle.DIFFICULTY, dailyDay = today)
                        }
                    },
                    onNewPuzzleClicked = { currentScreen = Screen.NewPuzzle },
                    onStatsClicked = { currentScreen = Screen.Stats },
                    onExitClicked = { }
                )
            }
            is Screen.NewPuzzle -> {
                NewPuzzleScreen(
                    difficulty = difficulty,
                    pieceStyle = pieceStyle,
                    rotationMode = rotationMode,
                    background = background,
                    onDifficultyChanged = { difficulty = it; repository.setDifficulty(it) },
                    onPieceStyleChanged = { pieceStyle = it; repository.setPieceStyle(it) },
                    onRotationModeChanged = { rotationMode = it; repository.setRotationMode(it) },
                    onBackgroundChanged = { background = it; repository.setBackground(it) },
                    onChoosePicture = { currentScreen = Screen.Gallery },
                    onSurpriseMe = { startGame(repository.getNextPuzzle()) },
                    onBackClicked = { toMenu() }
                )
            }
            is Screen.Gallery -> {
                GalleryScreen(
                    difficulty = difficulty,
                    repository = repository,
                    onPuzzleChosen = { startGame(it) },
                    onBackClicked = { currentScreen = Screen.NewPuzzle }
                )
            }
            is Screen.Stats -> {
                StatsScreen(stats = repository.getStats(), onBackClicked = { toMenu() })
            }
            is Screen.Game -> {
                GameScreen(
                    puzzleData = screen.puzzleData,
                    difficulty = screen.difficulty,
                    pieceStyle = screen.pieceStyle,
                    rotationMode = screen.rotationMode,
                    dailyDay = screen.dailyDay,
                    background = background,
                    repository = repository,
                    savedState = screen.savedState,
                    onBackToMenu = { toMenu() },
                    onPlayNextPuzzle = { startGame(repository.getNextPuzzle(), screen.difficulty) }
                )
            }
        }
    }
}
