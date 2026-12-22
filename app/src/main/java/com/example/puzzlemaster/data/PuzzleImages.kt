package com.example.puzzlemaster.data

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.puzzlemaster.R

/**
 * Loads the 20 photorealistic puzzle scenes, bundled as 800 x 800 JPEGs in res/drawable-nodpi
 * (generated with Google Gemini; full-size originals are kept outside the build).
 * Decoded bitmaps are cached by puzzle id.
 */
object PuzzleImages {

    private val sceneResources = intArrayOf(
        R.drawable.scene_01_eiffel_tower,
        R.drawable.scene_02_taj_mahal,
        R.drawable.scene_03_colosseum,
        R.drawable.scene_04_big_ben,
        R.drawable.scene_05_great_wall,
        R.drawable.scene_06_statue_of_liberty,
        R.drawable.scene_07_pyramids_of_giza,
        R.drawable.scene_08_sydney_opera_house,
        R.drawable.scene_09_leaning_tower_of_pisa,
        R.drawable.scene_10_burj_khalifa,
        R.drawable.scene_11_enchanted_forest,
        R.drawable.scene_12_tropical_beach,
        R.drawable.scene_13_alpine_mountain_lake,
        R.drawable.scene_14_majestic_waterfall,
        R.drawable.scene_15_golden_desert_dunes,
        R.drawable.scene_16_northern_lights,
        R.drawable.scene_17_grand_canyon,
        R.drawable.scene_18_golden_autumn_woods,
        R.drawable.scene_19_volcanic_lava_lake,
        R.drawable.scene_20_cherry_blossom_garden
    )

    private val cache = mutableMapOf<Int, ImageBitmap>()

    fun getPuzzleImage(context: Context, puzzleId: Int): ImageBitmap {
        return cache.getOrPut(puzzleId) {
            val res = sceneResources[puzzleId.mod(sceneResources.size)]
            val options = BitmapFactory.Options().apply { inScaled = false }
            BitmapFactory.decodeResource(context.resources, res, options).asImageBitmap()
        }
    }

    private val thumbnailCache = mutableMapOf<Int, ImageBitmap>()

    /** A 200 x 200 copy for the gallery, decoded at 1/4 size so 20 of them stay small in memory. */
    fun getThumbnail(context: Context, puzzleId: Int): ImageBitmap {
        return thumbnailCache.getOrPut(puzzleId) {
            val res = sceneResources[puzzleId.mod(sceneResources.size)]
            val options = BitmapFactory.Options().apply {
                inScaled = false
                inSampleSize = 4
            }
            BitmapFactory.decodeResource(context.resources, res, options).asImageBitmap()
        }
    }
}
