package com.example.puzzlemaster.data

import com.example.puzzlemaster.model.PuzzleCategory

data class PuzzleData(
    val id: Int,
    val title: String,
    val category: PuzzleCategory,
    val location: String
)

object PuzzleCatalog {
    val ALL_PUZZLES = listOf(
        // 10 Popular Buildings
        PuzzleData(0, "Eiffel Tower", PuzzleCategory.BUILDING, "Paris, France"),
        PuzzleData(1, "Taj Mahal", PuzzleCategory.BUILDING, "Agra, India"),
        PuzzleData(2, "The Colosseum", PuzzleCategory.BUILDING, "Rome, Italy"),
        PuzzleData(3, "Big Ben", PuzzleCategory.BUILDING, "London, UK"),
        PuzzleData(4, "Great Wall of China", PuzzleCategory.BUILDING, "Huairou, China"),
        PuzzleData(5, "Statue of Liberty", PuzzleCategory.BUILDING, "New York, USA"),
        PuzzleData(6, "Pyramids of Giza", PuzzleCategory.BUILDING, "Giza, Egypt"),
        PuzzleData(7, "Sydney Opera House", PuzzleCategory.BUILDING, "Sydney, Australia"),
        PuzzleData(8, "Leaning Tower of Pisa", PuzzleCategory.BUILDING, "Pisa, Italy"),
        PuzzleData(9, "Burj Khalifa", PuzzleCategory.BUILDING, "Dubai, UAE"),

        // 10 Nature Scenes
        PuzzleData(10, "Enchanted Forest", PuzzleCategory.NATURE, "Deep Woodland"),
        PuzzleData(11, "Tropical Beach", PuzzleCategory.NATURE, "Maldives Island"),
        PuzzleData(12, "Alpine Mountain & Lake", PuzzleCategory.NATURE, "Swiss Alps"),
        PuzzleData(13, "Majestic Waterfall", PuzzleCategory.NATURE, "Iguazu Falls"),
        PuzzleData(14, "Golden Desert Dunes", PuzzleCategory.NATURE, "Sahara Desert"),
        PuzzleData(15, "Northern Lights Aurora", PuzzleCategory.NATURE, "Tromsø, Norway"),
        PuzzleData(16, "Grand Canyon", PuzzleCategory.NATURE, "Arizona, USA"),
        PuzzleData(17, "Golden Autumn Woods", PuzzleCategory.NATURE, "Vermont, USA"),
        PuzzleData(18, "Volcanic Lava Lake", PuzzleCategory.NATURE, "Hawaiʻi, USA"),
        PuzzleData(19, "Cherry Blossom Garden", PuzzleCategory.NATURE, "Kyoto, Japan")
    )
}
