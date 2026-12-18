package com.example.puzzlemaster.data

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.puzzlemaster.data.art.Art
import com.example.puzzlemaster.data.art.alpineMountain
import com.example.puzzlemaster.data.art.autumnWoods
import com.example.puzzlemaster.data.art.bigBen
import com.example.puzzlemaster.data.art.burjKhalifa
import com.example.puzzlemaster.data.art.cherryBlossomGarden
import com.example.puzzlemaster.data.art.colosseum
import com.example.puzzlemaster.data.art.desertDunes
import com.example.puzzlemaster.data.art.eiffelTower
import com.example.puzzlemaster.data.art.enchantedForest
import com.example.puzzlemaster.data.art.grandCanyon
import com.example.puzzlemaster.data.art.greatWall
import com.example.puzzlemaster.data.art.leaningTowerOfPisa
import com.example.puzzlemaster.data.art.northernLights
import com.example.puzzlemaster.data.art.pyramids
import com.example.puzzlemaster.data.art.statueOfLiberty
import com.example.puzzlemaster.data.art.sydneyOperaHouse
import com.example.puzzlemaster.data.art.tajMahal
import com.example.puzzlemaster.data.art.tropicalBeach
import com.example.puzzlemaster.data.art.volcano
import com.example.puzzlemaster.data.art.waterfall

/**
 * Draws the 20 puzzle scenes as detailed illustrations, entirely in code (no image assets).
 * Scenes are drawn in a 1000 x 1000 design space scaled to the requested size, and use a
 * fixed random seed each, so every render of a scene is identical.
 */
object PuzzleArtGenerator {

    private val cache = mutableMapOf<Int, ImageBitmap>()

    fun getPuzzleImage(puzzleId: Int, width: Int = 800, height: Int = 800): ImageBitmap {
        return cache.getOrPut(puzzleId) {
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.scale(width / 1000f, height / 1000f)
            val art = Art(canvas, seed = puzzleId * 7919 + 17)

            when (puzzleId) {
                0 -> art.eiffelTower()
                1 -> art.tajMahal()
                2 -> art.colosseum()
                3 -> art.bigBen()
                4 -> art.greatWall()
                5 -> art.statueOfLiberty()
                6 -> art.pyramids()
                7 -> art.sydneyOperaHouse()
                8 -> art.leaningTowerOfPisa()
                9 -> art.burjKhalifa()
                10 -> art.enchantedForest()
                11 -> art.tropicalBeach()
                12 -> art.alpineMountain()
                13 -> art.waterfall()
                14 -> art.desertDunes()
                15 -> art.northernLights()
                16 -> art.grandCanyon()
                17 -> art.autumnWoods()
                18 -> art.volcano()
                19 -> art.cherryBlossomGarden()
                else -> art.enchantedForest()
            }
            art.vignette()

            bitmap.asImageBitmap()
        }
    }
}
