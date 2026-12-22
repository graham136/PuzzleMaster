package com.example.puzzlemaster.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.puzzlemaster.R

/**
 * Loads the 80 puzzle scenes (8 categories of 10), bundled as 800 x 800 JPEGs in
 * res/drawable-nodpi (generated with Google Gemini; full-size originals are kept outside the
 * build). The last few full-size pictures and every gallery thumbnail are cached by puzzle id.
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
        R.drawable.scene_20_cherry_blossom_garden,
        R.drawable.scene_21_red_fox_snow,
        R.drawable.scene_22_african_elephants,
        R.drawable.scene_23_ginger_cat_window,
        R.drawable.scene_24_golden_retriever_meadow,
        R.drawable.scene_25_bengal_tiger,
        R.drawable.scene_26_macaws_rainforest,
        R.drawable.scene_27_coral_reef_turtle,
        R.drawable.scene_28_emperor_penguins,
        R.drawable.scene_29_highland_cow,
        R.drawable.scene_30_hummingbird_flowers,
        R.drawable.scene_31_tulip_fields,
        R.drawable.scene_32_lavender_provence,
        R.drawable.scene_33_sunflower_field,
        R.drawable.scene_34_english_rose_garden,
        R.drawable.scene_35_wisteria_tunnel,
        R.drawable.scene_36_cottage_garden,
        R.drawable.scene_37_wildflower_meadow,
        R.drawable.scene_38_lotus_pond,
        R.drawable.scene_39_poppy_field,
        R.drawable.scene_40_flower_market,
        R.drawable.scene_41_christmas_village,
        R.drawable.scene_42_winter_cabin,
        R.drawable.scene_43_pumpkin_harvest,
        R.drawable.scene_44_spring_blossom_lane,
        R.drawable.scene_45_summer_beach_huts,
        R.drawable.scene_46_snowy_reindeer,
        R.drawable.scene_47_autumn_lake_reflections,
        R.drawable.scene_48_easter_spring_meadow,
        R.drawable.scene_49_lantern_festival,
        R.drawable.scene_50_fireside_christmas,
        R.drawable.scene_51_thatched_cottage,
        R.drawable.scene_52_farmhouse_kitchen,
        R.drawable.scene_53_reading_nook,
        R.drawable.scene_54_porch_rocking_chairs,
        R.drawable.scene_55_mediterranean_terrace,
        R.drawable.scene_56_canal_houses,
        R.drawable.scene_57_alpine_chalet,
        R.drawable.scene_58_lakeside_cabin,
        R.drawable.scene_59_colourful_houses,
        R.drawable.scene_60_greenhouse_potting,
        R.drawable.scene_61_fruit_market,
        R.drawable.scene_62_macarons,
        R.drawable.scene_63_breakfast_table,
        R.drawable.scene_64_pizza_oven,
        R.drawable.scene_65_sushi_platter,
        R.drawable.scene_66_spice_market,
        R.drawable.scene_67_cupcakes,
        R.drawable.scene_68_vegetable_basket,
        R.drawable.scene_69_ice_cream_gelato,
        R.drawable.scene_70_afternoon_tea,
        R.drawable.scene_71_impressionist_garden,
        R.drawable.scene_72_watercolour_harbour,
        R.drawable.scene_73_moonlit_village,
        R.drawable.scene_74_stained_glass,
        R.drawable.scene_75_japanese_woodblock,
        R.drawable.scene_76_mosaic_peacock,
        R.drawable.scene_77_art_nouveau_poster,
        R.drawable.scene_78_folk_art_village,
        R.drawable.scene_79_oil_still_life,
        R.drawable.scene_80_abstract_colours
    )

    // Each decoded 800 x 800 picture is 2.5 MB, so only the last few are kept
    private val cache = LruCache<Int, ImageBitmap>(3)

    fun getPuzzleImage(context: Context, puzzleId: Int): ImageBitmap {
        cache.get(puzzleId)?.let { return it }
        val res = sceneResources[puzzleId.mod(sceneResources.size)]
        val options = BitmapFactory.Options().apply { inScaled = false }
        val image = BitmapFactory.decodeResource(context.resources, res, options).asImageBitmap()
        cache.put(puzzleId, image)
        return image
    }

    private val thumbnailCache = mutableMapOf<Int, ImageBitmap>()

    /** A 200 x 200 copy for the gallery, decoded at 1/4 size in 16-bit colour (80 KB each). */
    fun getThumbnail(context: Context, puzzleId: Int): ImageBitmap {
        return thumbnailCache.getOrPut(puzzleId) {
            val res = sceneResources[puzzleId.mod(sceneResources.size)]
            val options = BitmapFactory.Options().apply {
                inScaled = false
                inSampleSize = 4
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeResource(context.resources, res, options).asImageBitmap()
        }
    }
}
