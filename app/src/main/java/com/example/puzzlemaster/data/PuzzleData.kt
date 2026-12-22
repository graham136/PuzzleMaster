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
        PuzzleData(11, "Tropical Beach", PuzzleCategory.NATURE, "Maldives"),
        PuzzleData(12, "Alpine Mountain & Lake", PuzzleCategory.NATURE, "Swiss Alps"),
        PuzzleData(13, "Majestic Waterfall", PuzzleCategory.NATURE, "Iguazu Falls"),
        PuzzleData(14, "Golden Desert Dunes", PuzzleCategory.NATURE, "Sahara"),
        PuzzleData(15, "Northern Lights Aurora", PuzzleCategory.NATURE, "Norway"),
        PuzzleData(16, "Grand Canyon", PuzzleCategory.NATURE, "Arizona, USA"),
        PuzzleData(17, "Golden Autumn Woods", PuzzleCategory.NATURE, "Vermont, USA"),
        PuzzleData(18, "Volcanic Lava Lake", PuzzleCategory.NATURE, "Hawaiʻi, USA"),
        PuzzleData(19, "Cherry Blossom Garden", PuzzleCategory.NATURE, "Kyoto, Japan"),

        // 10 Animals
        PuzzleData(20, "Red Fox in Snow", PuzzleCategory.ANIMAL, "Yellowstone, USA"),
        PuzzleData(21, "Elephants at Sunset", PuzzleCategory.ANIMAL, "Serengeti, Tanzania"),
        PuzzleData(22, "Cat on the Windowsill", PuzzleCategory.ANIMAL, "Cozy Cottage"),
        PuzzleData(23, "Golden Retriever Meadow", PuzzleCategory.ANIMAL, "English Countryside"),
        PuzzleData(24, "Bengal Tiger", PuzzleCategory.ANIMAL, "Ranthambore, India"),
        PuzzleData(25, "Rainforest Macaws", PuzzleCategory.ANIMAL, "Amazon, Brazil"),
        PuzzleData(26, "Sea Turtle Reef", PuzzleCategory.ANIMAL, "Great Barrier Reef, Australia"),
        PuzzleData(27, "Emperor Penguins", PuzzleCategory.ANIMAL, "Antarctica"),
        PuzzleData(28, "Highland Cow", PuzzleCategory.ANIMAL, "Scottish Highlands"),
        PuzzleData(29, "Hummingbird", PuzzleCategory.ANIMAL, "Costa Rica"),

        // 10 Flowers & Gardens
        PuzzleData(30, "Tulip Fields", PuzzleCategory.FLOWER, "Lisse, Netherlands"),
        PuzzleData(31, "Lavender Fields", PuzzleCategory.FLOWER, "Provence, France"),
        PuzzleData(32, "Sunflower Field", PuzzleCategory.FLOWER, "Tuscany, Italy"),
        PuzzleData(33, "English Rose Garden", PuzzleCategory.FLOWER, "Kent, UK"),
        PuzzleData(34, "Wisteria Tunnel", PuzzleCategory.FLOWER, "Kitakyushu, Japan"),
        PuzzleData(35, "Cottage Garden", PuzzleCategory.FLOWER, "Cotswolds, UK"),
        PuzzleData(36, "Alpine Wildflowers", PuzzleCategory.FLOWER, "Dolomites, Italy"),
        PuzzleData(37, "Lotus Pond", PuzzleCategory.FLOWER, "Hangzhou, China"),
        PuzzleData(38, "Poppy Field", PuzzleCategory.FLOWER, "Tuscany, Italy"),
        PuzzleData(39, "Flower Market Stall", PuzzleCategory.FLOWER, "Amsterdam, Netherlands"),

        // 10 Seasons & Holidays
        PuzzleData(40, "Christmas Village", PuzzleCategory.SEASON, "Alsace, France"),
        PuzzleData(41, "Winter Cabin", PuzzleCategory.SEASON, "Lapland, Finland"),
        PuzzleData(42, "Pumpkin Harvest", PuzzleCategory.SEASON, "Vermont, USA"),
        PuzzleData(43, "Spring Blossom Lane", PuzzleCategory.SEASON, "Bonn, Germany"),
        PuzzleData(44, "Beach Huts in Summer", PuzzleCategory.SEASON, "Cornwall, UK"),
        PuzzleData(45, "Reindeer in the Snow", PuzzleCategory.SEASON, "Norway"),
        PuzzleData(46, "Autumn Lake", PuzzleCategory.SEASON, "Ontario, Canada"),
        PuzzleData(47, "Spring Meadow", PuzzleCategory.SEASON, "Bavaria, Germany"),
        PuzzleData(48, "Lantern Festival", PuzzleCategory.SEASON, "Hoi An, Vietnam"),
        PuzzleData(49, "Christmas by the Fire", PuzzleCategory.SEASON, "Family Living Room"),

        // 10 Cozy Homes
        PuzzleData(50, "Thatched Cottage", PuzzleCategory.HOME, "Devon, UK"),
        PuzzleData(51, "Farmhouse Kitchen", PuzzleCategory.HOME, "Country Farmhouse"),
        PuzzleData(52, "Reading Nook", PuzzleCategory.HOME, "Cozy Library"),
        PuzzleData(53, "Summer Porch", PuzzleCategory.HOME, "Georgia, USA"),
        PuzzleData(54, "Mediterranean Terrace", PuzzleCategory.HOME, "Santorini, Greece"),
        PuzzleData(55, "Canal Houses", PuzzleCategory.HOME, "Amsterdam, Netherlands"),
        PuzzleData(56, "Alpine Chalet", PuzzleCategory.HOME, "Grindelwald, Switzerland"),
        PuzzleData(57, "Lakeside Cabin", PuzzleCategory.HOME, "British Columbia, Canada"),
        PuzzleData(58, "Colourful Houses", PuzzleCategory.HOME, "Burano, Italy"),
        PuzzleData(59, "Garden Greenhouse", PuzzleCategory.HOME, "Backyard Garden"),

        // 10 Food
        PuzzleData(60, "Fruit Market", PuzzleCategory.FOOD, "Barcelona, Spain"),
        PuzzleData(61, "Macarons", PuzzleCategory.FOOD, "Paris Patisserie"),
        PuzzleData(62, "Breakfast Table", PuzzleCategory.FOOD, "Sunny Kitchen"),
        PuzzleData(63, "Wood-Fired Pizza", PuzzleCategory.FOOD, "Naples, Italy"),
        PuzzleData(64, "Sushi Platter", PuzzleCategory.FOOD, "Tokyo, Japan"),
        PuzzleData(65, "Spice Market", PuzzleCategory.FOOD, "Marrakech, Morocco"),
        PuzzleData(66, "Cupcake Display", PuzzleCategory.FOOD, "Bakery Window"),
        PuzzleData(67, "Garden Harvest", PuzzleCategory.FOOD, "Kitchen Garden"),
        PuzzleData(68, "Gelato Counter", PuzzleCategory.FOOD, "Florence, Italy"),
        PuzzleData(69, "Afternoon Tea", PuzzleCategory.FOOD, "London, UK"),

        // 10 Art
        PuzzleData(70, "Impressionist Garden", PuzzleCategory.ART, "Oil Painting"),
        PuzzleData(71, "Watercolour Harbour", PuzzleCategory.ART, "Watercolour"),
        PuzzleData(72, "Moonlit Village", PuzzleCategory.ART, "Oil Painting"),
        PuzzleData(73, "Stained Glass Window", PuzzleCategory.ART, "Stained Glass"),
        PuzzleData(74, "Mountain Woodblock", PuzzleCategory.ART, "Woodblock Print"),
        PuzzleData(75, "Peacock Mosaic", PuzzleCategory.ART, "Mosaic"),
        PuzzleData(76, "Art Nouveau Seasons", PuzzleCategory.ART, "Art Nouveau"),
        PuzzleData(77, "Folk Art Village", PuzzleCategory.ART, "Folk Painting"),
        PuzzleData(78, "Still Life with Fruit", PuzzleCategory.ART, "Oil Painting"),
        PuzzleData(79, "Abstract Colours", PuzzleCategory.ART, "Abstract")
    )
}
