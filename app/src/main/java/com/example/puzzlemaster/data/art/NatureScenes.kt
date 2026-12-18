package com.example.puzzlemaster.data.art

import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// The 10 "Nature Scenes". All coordinates are in a 1000 x 1000 space.

/** Thick tree trunk with bark grooves. */
private fun Art.trunk(x: Float, top: Float, base: Float, w: Float, colors: IntArray, groove: Int) {
    val tp = polyPath(x - w * 0.42f, top, x + w * 0.42f, top, x + w * 0.5f, base - 30f, x + w * 0.8f, base, x - w * 0.8f, base, x - w * 0.5f, base - 30f)
    gradPath(tp, x - w / 2, 0f, x + w / 2, 0f, colors)
    clipped(tp) {
        var gx = x - w / 2
        while (gx < x + w / 2) {
            strokePath(groove, 1.5f + w * 0.02f) {
                moveTo(gx, top)
                var y = top
                while (y < base) { y += 40f; lineTo(gx + r(-3f, 3f), y) }
            }
            gx += w / 7f
        }
    }
}

/** Glowing toadstool. */
private fun Art.mushroom(x: Float, base: Float, s: Float, cap: Int, glowColor: Int) {
    glow(x, base - s * 0.9f, s * 2.4f, glowColor.a(140))
    path(C(0xFFF2EEDC)) { moveTo(x - s * 0.18f, base); quadTo(x - s * 0.12f, base - s * 0.5f, x - s * 0.14f, base - s * 0.8f); lineTo(x + s * 0.14f, base - s * 0.8f); quadTo(x + s * 0.12f, base - s * 0.5f, x + s * 0.18f, base); close() }
    val capPath = Path().apply { moveTo(x - s * 0.6f, base - s * 0.72f); quadTo(x - s * 0.55f, base - s * 1.35f, x, base - s * 1.38f); quadTo(x + s * 0.55f, base - s * 1.35f, x + s * 0.6f, base - s * 0.72f); quadTo(x, base - s * 0.86f, x - s * 0.6f, base - s * 0.72f); close() }
    gradPath(capPath, 0f, base - s * 1.4f, 0f, base - s * 0.7f, intArrayOf(C(0xFFFFFFFF).a(230), cap, mix(cap, C(0xFF000000), 0.3f)), floatArrayOf(0f, 0.35f, 1f))
    for ((dx, dy) in listOf(-0.3f to 1.08f, 0.05f to 1.2f, 0.3f to 1.0f, -0.05f to 0.95f)) circle(x + dx * s, base - dy * s, s * 0.07f, C(0xFFFFFFF0).a(220))
}

/** Fern clump: arching fronds with leaflets. */
private fun Art.fern(x: Float, base: Float, s: Float, color: Int) {
    for (k in 0 until 7) {
        val ang = (-160f + k * 23f) * PI.toFloat() / 180f
        val ex = x + cos(ang) * s
        val ey = base + sin(ang) * s * 0.7f
        val mx = x + cos(ang) * s * 0.5f
        val my = base + sin(ang) * s * 0.7f - s * 0.25f
        strokePath(color, 2f) { moveTo(x, base); quadTo(mx, my, ex, ey) }
        for (j in 1..7) {
            val t = j / 8f
            val px = (1 - t) * (1 - t) * x + 2 * (1 - t) * t * mx + t * t * ex
            val py = (1 - t) * (1 - t) * base + 2 * (1 - t) * t * my + t * t * ey
            val l = s * 0.12f * (1f - t * 0.6f)
            line(px, py, px - l * 0.4f, py - l, color, 1.6f)
            line(px, py, px + l * 0.4f, py + l * 0.3f - l * 0.2f, color, 1.6f)
        }
    }
}

/** Palm tree with ringed, curved trunk and feathered fronds. */
private fun Art.palm(baseX: Float, baseY: Float, topX: Float, topY: Float, s: Float, trunkColor: Int, frondColor: Int, rim: Int) {
    val ctrlX = (baseX + topX) / 2 + (baseX - topX) * 0.4f
    val ctrlY = (baseY + topY) / 2
    for (i in 0..90) {
        val t = i / 90f
        val x = (1 - t) * (1 - t) * baseX + 2 * (1 - t) * t * ctrlX + t * t * topX
        val y = (1 - t) * (1 - t) * baseY + 2 * (1 - t) * t * ctrlY + t * t * topY
        val w = s * (0.075f - t * 0.03f)
        circle(x, y, w, trunkColor)
        circle(x - w * 0.35f, y, w * 0.45f, rim)
        if (i % 4 == 0) line(x - w, y, x + w, y + w * 0.3f, C(0xFF000000).a(90), 1.5f)
    }
    for (k in 0 until 9) {
        val ang = (-200f + k * 28f + r(-8f, 8f)) * PI.toFloat() / 180f
        val len = s * r(0.75f, 1f)
        val ex = topX + cos(ang) * len
        val ey = topY + sin(ang) * len * 0.55f + len * 0.35f
        val mx = topX + cos(ang) * len * 0.5f
        val my = topY + sin(ang) * len * 0.45f - len * 0.12f
        strokePath(frondColor, 3f) { moveTo(topX, topY); quadTo(mx, my, ex, ey) }
        for (j in 1..12) {
            val t = j / 13f
            val px = (1 - t) * (1 - t) * topX + 2 * (1 - t) * t * mx + t * t * ex
            val py = (1 - t) * (1 - t) * topY + 2 * (1 - t) * t * my + t * t * ey
            val l = s * 0.16f * (1f - t * 0.5f)
            line(px, py, px - l * 0.3f, py + l, frondColor, 2.2f)
            line(px, py, px + l * 0.3f, py + l, frondColor, 2.2f)
        }
    }
    for (k in 0..2) circle(topX - 6f + k * 7f, topY + 8f, s * 0.035f, C(0xFF4A3018))
}

// 11. Enchanted Forest — emerald canopy, god rays, redwood trunks & glowing magic mushrooms
internal fun Art.enchantedForest() {
    vGrad(0f, 0f, 1000f, 1000f, intArrayOf(C(0xFF06241A), C(0xFF124A30), C(0xFF2E6A40), C(0xFF163A22)), floatArrayOf(0f, 0.4f, 0.62f, 1f))
    // Distant misty trunks
    for (k in 0 until 14) { val x = r(0f, 1000f); val w = r(14f, 30f); rect(x, 0f, x + w, 760f, C(0xFF5A8A6A).a(110)) }
    vGrad(0f, 420f, 1000f, 800f, intArrayOf(0, C(0xFFCFF2D8).a(90), 0))
    for (k in 0 until 8) { val x = r(0f, 1000f); trunk(x, 0f, 780f, r(36f, 60f), intArrayOf(C(0xFF5A3A2E), C(0xFF7A4E3A), C(0xFF4A2E24)), C(0xFF2E1A12).a(120)) }
    vGrad(0f, 500f, 1000f, 820f, intArrayOf(0, C(0xFFBFF0D0).a(70), 0))

    // God rays through the canopy
    layer(120) {
        for ((x, w, sk) in listOf(Triple(260f, 70f, 150f), Triple(470f, 50f, 120f), Triple(640f, 90f, 170f), Triple(820f, 40f, 110f))) {
            val ray = polyPath(x, 0f, x + w, 0f, x + w + sk + w * 1.5f, 900f, x + sk - w * 0.3f, 900f)
            gradPath(ray, 0f, 0f, 0f, 900f, intArrayOf(C(0xFFF8FFD8).a(150), C(0xFFE8FFC8).a(60), 0))
        }
    }

    // Forest floor
    val floor = Path().apply { moveTo(0f, 780f); quadTo(500f, 740f, 1000f, 790f); lineTo(1000f, 1000f); lineTo(0f, 1000f); close() }
    gradPath(floor, 0f, 760f, 0f, 1000f, intArrayOf(C(0xFF3E7A36), C(0xFF1E4A1E)))
    clipped(floor) { repeat(600) { circle(r(0f, 1000f), r(740f, 1000f), r(1.5f, 5f), pick(C(0xFF4E8E3E), C(0xFF2E5E2A), C(0xFF6AAA4A).a(180))) } }

    // Giant redwood trunks in front
    trunk(120f, 0f, 840f, 150f, intArrayOf(C(0xFF4A1E14), C(0xFF9A4A2E), C(0xFFB65E3A), C(0xFF5A2618)), C(0xFF2A0E08).a(150))
    trunk(860f, 0f, 860f, 180f, intArrayOf(C(0xFF4A1E14), C(0xFF9A4A2E), C(0xFFB65E3A), C(0xFF5A2618)), C(0xFF2A0E08).a(150))
    trunk(560f, 0f, 790f, 70f, intArrayOf(C(0xFF5A2A1C), C(0xFF8A4A30), C(0xFF4A2014)), C(0xFF2A0E08).a(130))
    for (x in floatArrayOf(120f, 860f)) repeat(40) { circle(x + r(-70f, 70f), r(560f, 840f), r(3f, 9f), pick(C(0xFF4E8A34).a(200), C(0xFF6AA040).a(180))) } // moss

    // Emerald canopy
    repeat(70) { foliage(r(-50f, 1050f), r(-20f, 200f), r(40f, 90f), 40, 14f, C(0xFF0E5A2A), C(0xFF1E7A3A), C(0xFF2FA052), C(0xFF47C46A).a(220)) }

    fern(330f, 900f, 120f, C(0xFF3E8A3A)); fern(720f, 930f, 140f, C(0xFF2E7A30)); fern(40f, 960f, 110f, C(0xFF3E8A3A))
    mushroom(260f, 880f, 46f, C(0xFF2FD8E0), C(0xFF7CF6FF))
    mushroom(300f, 900f, 30f, C(0xFF2FD8E0), C(0xFF7CF6FF))
    mushroom(620f, 860f, 40f, C(0xFFE04AE8), C(0xFFFF8CFF))
    mushroom(655f, 875f, 26f, C(0xFFE04AE8), C(0xFFFF8CFF))
    mushroom(940f, 930f, 36f, C(0xFFFFB02E), C(0xFFFFE08A))
    mushroom(470f, 950f, 52f, C(0xFF2FD8E0), C(0xFF7CF6FF))
    repeat(26) { val x = r(80f, 920f); val y = r(420f, 860f); glow(x, y, 12f, C(0xFFFFF59A).a(200)); circle(x, y, 2f, C(0xFFFFFFE0)) } // fireflies
}

// 12. Tropical Beach (Maldives) — turquoise ocean waves, golden sand, palm trees & sunset
internal fun Art.tropicalBeach() {
    sky(540f, intArrayOf(C(0xFF35287A), C(0xFFA6468A), C(0xFFFF6E5A), C(0xFFFFB86A), C(0xFFFFE09A)), floatArrayOf(0f, 0.35f, 0.65f, 0.88f, 1f))
    glow(560f, 530f, 340f, C(0xFFFFD080).a(220))
    circle(560f, 530f, 54f, C(0xFFFFF2C8))
    streakCloud(240f, 300f, 360f, 14f, C(0xFF6A3A8A).a(150), C(0xFFFF9A8A).a(150))
    streakCloud(780f, 220f, 320f, 12f, C(0xFF5A3080).a(150), C(0xFFFFA08A).a(140))
    streakCloud(420f, 440f, 260f, 9f, C(0xFF8A3A7A).a(140), C(0xFFFFC080).a(150))

    // Ocean: deep blue far, turquoise shallows near
    vGrad(0f, 530f, 1000f, 790f, intArrayOf(C(0xFF1F6A9A), C(0xFF1CA6B8), C(0xFF48DCD0)), floatArrayOf(0f, 0.5f, 1f))
    rect(0f, 529f, 1000f, 532f, C(0xFFFFE0A0).a(150))
    glitter(560f, 534f, 760f, C(0xFFFFE6A8).a(230), 120f, 160)
    // Overwater bungalows on the horizon
    rect(30f, 556f, 330f, 560f, C(0xFF5A3A2A))
    for (k in 0 until 5) {
        val x = 50f + k * 60f
        for (dx in floatArrayOf(4f, 30f)) line(x + dx, 560f, x + dx, 574f, C(0xFF4A2E20), 2f)
        rect(x, 540f, x + 34f, 560f, C(0xFF8A5A3A))
        poly(C(0xFFB0824A), x - 6f, 542f, x + 17f, 522f, x + 40f, 542f)
        rect(x + 13f, 547f, x + 20f, 556f, C(0xFFFFD890))
    }
    // Wave crests with foam
    for (row in 0 until 6) {
        val y = 600f + row * 32f
        val amp = 4f + row * 2f
        strokePath(C(0xFFFFFFFF).a(120 + row * 18), 1.5f + row * 0.6f) {
            moveTo(0f, y)
            var x = 0f
            while (x < 1000f) { quadTo(x + 25f, y - amp, x + 50f, y); x += 50f }
        }
    }
    // Shore with foam edge and wet sand
    val sand = Path().apply {
        moveTo(0f, 800f)
        var x = 0f
        while (x < 1000f) { quadTo(x + 40f, 784f, x + 80f, 796f); x += 80f }
        lineTo(1000f, 1000f); lineTo(0f, 1000f); close()
    }
    gradPath(sand, 0f, 780f, 0f, 1000f, intArrayOf(C(0xFFC99A5E), C(0xFFF2C987), C(0xFFE0AA62)), floatArrayOf(0f, 0.25f, 1f))
    strokePath(C(0xFFFFFFFF).a(220), 6f) {
        moveTo(0f, 798f)
        var x = 0f
        while (x < 1000f) { quadTo(x + 40f, 782f, x + 80f, 794f); x += 80f }
    }
    clipped(sand) { speckle(0f, 790f, 1000f, 1000f, 700, 2.2f, C(0xFFB88A4E), C(0xFFFFE0A8), C(0xFFD8A866)) }
    for ((x, y) in listOf(620f to 900f, 760f to 950f, 450f to 960f)) { ovalC(x, y, 10f, 7f, C(0xFFFFE6E0)); line(x - 6f, y, x + 6f, y, C(0xFFE0A8A0), 1f) }

    palm(170f, 1000f, 330f, 360f, 300f, C(0xFF5A3A24), C(0xFF1E3A20), C(0xFFFF9A5A).a(120))
    palm(900f, 1000f, 780f, 470f, 230f, C(0xFF4A3020), C(0xFF1A321C), C(0xFFFF9A5A).a(110))
    palm(70f, 1000f, 60f, 560f, 180f, C(0xFF4A3020), C(0xFF1A321C), C(0xFFFF9A5A).a(100))
}

// 13. Alpine Mountain & Lake (Swiss Alps) — jagged snowcapped peak reflected in a mirror lake
internal fun Art.alpineMountain() {
    sky(600f, intArrayOf(C(0xFF1F5FB8), C(0xFF5C9CDC), C(0xFFB8DCF4)), floatArrayOf(0f, 0.55f, 1f))
    cloud(170f, 160f, 110f, C(0xFFFFFFFF).a(220), C(0xFFD6E2EE).a(220))
    cloud(860f, 250f, 90f, C(0xFFFFFFFF).a(200), C(0xFFD6E2EE).a(200))

    // Jagged summit outline
    val summit = listOf(
        0f to 470f, 90f to 430f, 150f to 455f, 210f to 380f, 260f to 400f, 320f to 300f, 360f to 320f, 410f to 220f,
        450f to 240f, 500f to 120f, 530f to 165f, 560f to 150f, 600f to 230f, 640f to 215f, 700f to 320f,
        740f to 300f, 800f to 390f, 860f to 370f, 920f to 440f, 1000f to 430f
    )
    fun mountains() {
        fillPath(ridge(floatArrayOf(460f, 420f, 440f, 400f, 430f, 450f), 12f, 600f), C(0xFF9CB4CE))
        val peak = Path().apply { moveTo(0f, 600f); for ((x, y) in summit) lineTo(x, y); lineTo(1000f, 600f); close() }
        gradPath(peak, 0f, 120f, 0f, 600f, intArrayOf(C(0xFF6E7A8C), C(0xFF4A5464), C(0xFF3A4450)))
        clipped(peak) {
            // Sun from the left: lit west faces, shaded east faces
            hGrad(0f, 100f, 1000f, 600f, intArrayOf(C(0xFFB8C2D0).a(120), C(0xFFB8C2D0).a(40), C(0xFF1A2230).a(40), C(0xFF1A2230).a(120)), floatArrayOf(0f, 0.45f, 0.55f, 1f))
            for (i in 0 until summit.size - 1) {
                val (x1, y1) = summit[i]
                val (x2, y2) = summit[i + 1]
                // Short rock ridges running down from each summit point
                if (y2 > y1) poly(C(0xFF2A3240).a(70), x1, y1, x2, y2, x1 + (x2 - x1) * 0.2f, y1 + 160f)
                else poly(C(0xFFC8D2DE).a(60), x1, y1, x2, y2, x2 - (x2 - x1) * 0.2f, y2 + 160f)
            }
            // Snow cap with ragged lower edge and couloirs
            val snow = Path().apply {
                moveTo(0f, 0f); lineTo(1000f, 0f); lineTo(1000f, 440f)
                var x = 1000f
                while (x > 0f) {
                    val dist = kotlin.math.abs(x - 500f) / 500f
                    lineTo(x, 300f + dist * 160f + r(-30f, 40f))
                    x -= 22f
                }
                lineTo(0f, 460f); close()
            }
            gradPath(snow, 300f, 0f, 700f, 0f, intArrayOf(C(0xFFFFFFFF), C(0xFFF2F6FA), C(0xFFB8C8DC)))
            for (k in 0 until 10) { val x = r(300f, 700f); val y = r(200f, 300f); strokePath(C(0xFF7A8494).a(110), r(2f, 4f)) { moveTo(x, y); lineTo(x + r(-20f, 20f), y + r(40f, 90f)) } }
        }
        // Pine forest on the shore
        repeat(60) { conifer(r(0f, 1000f), r(596f, 612f), r(40f, 90f), C(0xFF163A24), C(0xFF24563A)) }
    }
    mountains()

    // Crystal mirror lake
    vGrad(0f, 610f, 1000f, 880f, intArrayOf(C(0xFF3C7AA8), C(0xFF1E4E78)))
    reflect(610f, 150, 880f) { c.translate(0f, -10f); sky(600f, intArrayOf(C(0xFF1F5FB8), C(0xFF5C9CDC), C(0xFFB8DCF4)), floatArrayOf(0f, 0.55f, 1f)); mountains() }
    ripples(612f, 880f, 60, C(0xFFFFFFFF).a(70))

    // Meadow with wildflowers and rocks
    val meadow = Path().apply { moveTo(0f, 870f); quadTo(500f, 850f, 1000f, 880f); lineTo(1000f, 1000f); lineTo(0f, 1000f); close() }
    gradPath(meadow, 0f, 850f, 0f, 1000f, intArrayOf(C(0xFF6AAE48), C(0xFF3C7E2E)))
    clipped(meadow) { speckle(0f, 850f, 1000f, 1000f, 320, 4f, C(0xFFFFFFFF), C(0xFFFFE04A), C(0xFFD84AE0), C(0xFF4AA0FF), C(0xFF8ACB5A)) }
    ovalC(800f, 930f, 60f, 26f, C(0xFF7A7E86)); ovalC(790f, 920f, 46f, 16f, C(0xFF9AA0A8))
    ovalC(170f, 960f, 40f, 18f, C(0xFF6E727A))
}

// 14. Majestic Waterfall (Iguazu Falls) — cascading white falls, jungle cliffs & rainbow mist
internal fun Art.waterfall() {
    sky(360f, intArrayOf(C(0xFF4E9BDE), C(0xFFA8D4F2), C(0xFFE0F0FA)), floatArrayOf(0f, 0.6f, 1f))
    cloud(780f, 140f, 120f, C(0xFFFFFFFF).a(230), C(0xFFD8E6F0).a(230))

    // Horseshoe cliff: upper falls drop to a ledge, lower falls into the gorge
    val upperTop = Path().apply { moveTo(0f, 300f); quadTo(500f, 400f, 1000f, 300f); lineTo(1000f, 1000f); lineTo(0f, 1000f); close() }
    gradPath(upperTop, 0f, 300f, 0f, 800f, intArrayOf(C(0xFF4A3A2C), C(0xFF2A2018)))
    // Jungle on the cliff top and ledge
    repeat(120) { foliage(r(0f, 1000f), r(250f, 330f) + 60f * sin(r(0f, 3.14f)), 30f, 12, 12f, C(0xFF1E6A2A), C(0xFF2E8A36), C(0xFF4AAA42), C(0xFF145020)) }

    fun cascade(x1: Float, x2: Float, top: Float, bottom: Float) {
        val fall = polyPath(x1, top, x2, top, x2 + 8f, bottom, x1 - 8f, bottom)
        gradPath(fall, 0f, top, 0f, bottom, intArrayOf(C(0xFFF4FAFF), C(0xFFD8ECF6), C(0xFFF8FCFF)))
        clipped(fall) {
            repeat(((x2 - x1) / 3).toInt()) {
                val x = r(x1, x2)
                line(x, top + r(0f, 30f), x + r(-3f, 3f), bottom, pick(C(0xFFFFFFFF).a(200), C(0xFFB8D4E4).a(160)), r(1f, 3f))
            }
        }
        line(x1, top, x2, top, C(0xFFFFFFFF), 4f)
    }
    // Upper tier
    for ((a, b) in listOf(40f to 150f, 180f to 330f, 360f to 470f, 520f to 650f, 680f to 800f, 830f to 960f)) {
        val t = 300f + 100f * (1f - ((a + b) / 2 - 500f).let { it * it } / 250000f)
        cascade(a, b, t, 560f)
    }
    // Rocky ledge with greenery between tiers
    path(C(0xFF3A2E24)) { moveTo(0f, 560f); quadTo(500f, 600f, 1000f, 560f); lineTo(1000f, 600f); quadTo(500f, 640f, 0f, 600f); close() }
    repeat(90) { foliage(r(0f, 1000f), r(555f, 600f), 18f, 8, 9f, C(0xFF1E6A2A), C(0xFF3A9A3A), C(0xFF145020)) }
    // Lower tier
    for ((a, b) in listOf(60f to 260f, 300f to 560f, 600f to 760f, 800f to 940f)) cascade(a, b, 600f, 780f)

    // Plunge pool
    vGrad(0f, 770f, 1000f, 1000f, intArrayOf(C(0xFF8FB8B4), C(0xFF3E7A78), C(0xFF2A5654)))
    repeat(80) { ovalC(r(0f, 1000f), r(780f, 1000f), r(10f, 40f), r(3f, 8f), C(0xFFFFFFFF).a(110)) }
    // Mist & rainbow
    layer(200) { repeat(26) { glow(r(0f, 1000f), r(700f, 840f), r(80f, 160f), C(0xFFFFFFFF).a(160)) } }
    val bands = intArrayOf(C(0xFFFF3B30), C(0xFFFF9500), C(0xFFFFE620), C(0xFF34C759), C(0xFF30A0FF), C(0xFF5856D6), C(0xFFAF52DE))
    for ((i, col) in bands.withIndex()) arcStroke(520f, 860f, 360f - i * 9f, 330f - i * 9f, 195f, 150f, col.a(90), 9f)

    // Large jungle leaves framing the corners
    for ((x, y, ang) in listOf(Triple(-20f, 980f, -50f), Triple(40f, 1020f, -80f), Triple(1010f, 990f, -130f), Triple(960f, 1030f, -100f))) {
        rotated(ang, x, y) {
            path(C(0xFF1E5A24)) { moveTo(x, y); quadTo(x + 120f, y - 80f, x + 260f, y); quadTo(x + 120f, y + 80f, x, y); close() }
            line(x, y, x + 250f, y, C(0xFF4A8A3A), 2f)
        }
    }
}

// 15. Golden Desert Dunes (Sahara) — fluid sand dunes with sharp windward & shadow contrast
internal fun Art.desertDunes() {
    sky(480f, intArrayOf(C(0xFF3E7CC4), C(0xFF8FB8DA), C(0xFFF2D6A6), C(0xFFF8C88A)), floatArrayOf(0f, 0.45f, 0.85f, 1f))
    glow(820f, 230f, 260f, C(0xFFFFF6D0).a(220))
    circle(820f, 230f, 34f, C(0xFFFFFCF0))

    fun dune(crest: List<Pair<Float, Float>>, shadowDrop: Float, lit: IntArray, shade: Int) {
        val pts = spline(crest.map { android.graphics.PointF(it.first, it.second) }, 24)
        val top = pts.minOf { it.y }
        val body = Path().apply { moveTo(pts[0].x, 1000f); for (pt in pts) lineTo(pt.x, pt.y); lineTo(pts.last().x, 1000f); close() }
        gradPath(body, 0f, top, 0f, 1000f, lit)
        clipped(body) {
            // Ripples on the windward side
            for (k in 0 until 24) {
                val y = top + 24f + k * 15f
                strokePath(C(0xFFFFF0C8).a(60), 1.3f) { moveTo(0f, y); quadTo(300f, y - 12f, 600f, y + 4f); quadTo(800f, y + 12f, 1000f, y) }
            }
            // Lee (shadow) face below each descending stretch of the crest, sweeping down-left
            // Two passes: soft outer shadow, then the deep shadow right under the crest
            for ((depth, alpha) in listOf(1.6f to 110, 0.8f to 255)) {
                for (i in 1 until pts.size) {
                    val p0 = pts[i - 1]; val p1 = pts[i]
                    if (p1.y > p0.y) {
                        val f0 = ((p0.y - top) / 120f).coerceIn(0.15f, 1f)
                        val f1 = ((p1.y - top) / 120f).coerceIn(0.15f, 1f)
                        val d0 = shadowDrop * depth * f0
                        val d1 = shadowDrop * depth * f1
                        poly(shade.a(alpha), p0.x, p0.y, p1.x + 1f, p1.y, p1.x - d1 * 0.35f + 1f, p1.y + d1, p0.x - d0 * 0.35f, p0.y + d0)
                    }
                }
            }
        }
        // Sharp sunlit crest line
        strokePath(C(0xFFFFF4D8).a(210), 2f) { moveTo(pts[0].x, pts[0].y); for (pt in pts) lineTo(pt.x, pt.y) }
    }
    dune(listOf(0f to 470f, 300f to 440f, 600f to 470f, 1000f to 450f), 30f, intArrayOf(C(0xFFF0C890), C(0xFFE0A86A)), C(0xFFC8885A))
    dune(listOf(-50f to 560f, 250f to 500f, 520f to 560f, 800f to 520f, 1050f to 560f), 60f, intArrayOf(C(0xFFF2B868), C(0xFFD8903E)), C(0xFFA05A2A))
    dune(listOf(-50f to 700f, 350f to 600f, 700f to 690f, 1050f to 640f), 120f, intArrayOf(C(0xFFF6B85E), C(0xFFE09A40)), C(0xFF8E4A22))
    dune(listOf(-50f to 880f, 400f to 800f, 750f to 860f, 1050f to 830f), 160f, intArrayOf(C(0xFFF8C26A), C(0xFFE8A048)), C(0xFF8A4520))
    for ((i, x) in floatArrayOf(240f, 290f, 335f, 380f).withIndex()) camel(x, 500f + i * 6f + (x - 250f) * 0.08f, 20f, C(0xFF3A2010))
    line(205f, 505f, 208f, 476f, C(0xFF3A2010), 3f); circle(208f, 472f, 4.5f, C(0xFF3A2010))
}

// 16. Northern Lights Aurora (Norway) — green/violet aurora curtains over arctic snow peaks
internal fun Art.northernLights() {
    sky(700f, intArrayOf(C(0xFF02040F), C(0xFF071433), C(0xFF0F2A48), C(0xFF1A3E52)), floatArrayOf(0f, 0.4f, 0.8f, 1f))
    stars(240, 650f)

    fun aurora() {
        val pp = Paint(Paint.ANTI_ALIAS_FLAG)
        pp.strokeWidth = 7f
        pp.strokeCap = Paint.Cap.ROUND
        for (band in 0 until 3) {
            val baseY = 360f + band * 70f
            val h = 260f - band * 50f
            var x = -20f
            while (x < 1020f) {
                val y0 = baseY + sin(x * 0.006f + band * 2f) * 80f + sin(x * 0.021f + band) * 25f
                val hh = h * (0.7f + 0.3f * sin(x * 0.013f + band * 1.3f)) * r(0.85f, 1.05f)
                pp.shader = LinearGradient(
                    x, y0, x, y0 - hh,
                    intArrayOf(C(0xFF6CFFB0).a(170 - band * 30), C(0xFF2EE08A).a(120 - band * 20), C(0xFF8A5CFF).a(90), C(0xFFC07AFF).a(0)),
                    floatArrayOf(0f, 0.25f, 0.65f, 1f), Shader.TileMode.CLAMP
                )
                c.drawLine(x, y0, x + 4f, y0 - hh, pp)
                x += 5f
            }
        }
    }
    layer(220) { aurora() }

    fun peaks() {
        val back = ridge(floatArrayOf(560f, 470f, 520f, 430f, 500f, 540f), 14f, 720f)
        gradPath(back, 0f, 430f, 0f, 720f, intArrayOf(C(0xFFDCF0F0), C(0xFF8AAABC), C(0xFF3A5468)))
        clipped(back) { repeat(24) { val x = r(0f, 1000f); val y = r(520f, 620f); poly(C(0xFF2A3E50).a(90), x, y, x + r(8f, 16f), y + r(50f, 90f), x - r(8f, 16f), y + r(50f, 90f)) } }
        val front = ridge(floatArrayOf(640f, 600f, 660f, 590f, 650f, 620f), 10f, 720f)
        gradPath(front, 0f, 590f, 0f, 720f, intArrayOf(C(0xFFEAF6F8), C(0xFFA8C4D4)))
        hGrad(0f, 420f, 1000f, 720f, intArrayOf(C(0xFF6CFFB0).a(40), 0, C(0xFF8A5CFF).a(30)))
    }
    peaks()

    // Frozen fjord reflecting the sky
    vGrad(0f, 720f, 1000f, 860f, intArrayOf(C(0xFF16344A), C(0xFF0C1E30)))
    reflect(720f, 110, 860f) { layer(200) { aurora() }; peaks() }
    ripples(722f, 860f, 30, C(0xFFCFF6FF).a(60))

    // Snowy foreground with a red cabin and snowy pines
    val snow = Path().apply { moveTo(0f, 850f); quadTo(260f, 820f, 520f, 860f); quadTo(780f, 830f, 1000f, 850f); lineTo(1000f, 1000f); lineTo(0f, 1000f); close() }
    gradPath(snow, 0f, 820f, 0f, 1000f, intArrayOf(C(0xFFF4FAFF), C(0xFFB8CCE0)))
    rect(640f, 800f, 760f, 862f, C(0xFF9A1E1E))
    poly(C(0xFFF2F8FF), 628f, 804f, 700f, 760f, 772f, 804f)
    rect(660f, 820f, 684f, 842f, C(0xFFFFD27A)); glow(672f, 831f, 46f, C(0xFFFFC870).a(170))
    rect(724f, 770f, 736f, 796f, C(0xFF5A1414))
    for (k in 0..4) circle(732f + k * 6f, 760f - k * 16f, 8f + k * 3f, C(0xFFB8C8D8).a(90 - k * 15))
    for ((x, h) in listOf(560f to 120f, 590f to 90f, 820f to 140f, 860f to 100f, 120f to 150f, 160f to 110f)) conifer(x, 870f, h, C(0xFF0E2A22), C(0xFF163A2E), snow = true)
}

// 17. Grand Canyon (Arizona) — red/terracotta rock strata layers & Colorado river
internal fun Art.grandCanyon() {
    sky(380f, intArrayOf(C(0xFF3E86D6), C(0xFF8EBEE8), C(0xFFEBDCC8)), floatArrayOf(0f, 0.6f, 1f))
    cloud(260f, 140f, 120f, C(0xFFFFFFFF).a(220), C(0xFFDCD8DC).a(220))
    cloud(760f, 110f, 150f, C(0xFFFFFFFF).a(230), C(0xFFDCD8DC).a(230))
    // Hazy canyon depths behind every formation
    vGrad(0f, 370f, 1000f, 1000f, intArrayOf(C(0xFFC8A2A6), C(0xFF8A4A44), C(0xFF4A2030), C(0xFF2E1622)), floatArrayOf(0f, 0.25f, 0.6f, 1f))
    val strata = intArrayOf(C(0xFFE0A070), C(0xFFC0583A), C(0xFFEAB888), C(0xFFA8452E), C(0xFFD8784C), C(0xFF8E3A26), C(0xFFE8C090), C(0xFFB4502E))

    fun formation(outline: Path, top: Float, bottom: Float, haze: Int, bandH: Float) {
        clipped(outline) {
            var y = top
            var i = 0
            while (y < bottom) {
                val h = bandH * r(0.6f, 1.4f)
                rect(0f, y, 1000f, y + h + 1f, strata[i % strata.size])
                y += h; i++
            }
            hGrad(0f, top, 1000f, bottom, intArrayOf(0, C(0xFF3A1A2A).a(70), 0, C(0xFF3A1A2A).a(110)))
            repeat(20) { val x = r(0f, 1000f); strokePath(C(0xFF4A1E14).a(90), r(2f, 5f)) { moveTo(x, top); lineTo(x + r(-20f, 20f), bottom) } }
            rect(0f, top, 1000f, bottom, haze)
        }
    }
    // Far rim (hazy), middle buttes, near walls
    formation(polyPath(0f, 380f, 0f, 340f, 1000f, 345f, 1000f, 380f), 330f, 420f, C(0xFFC8A8B8).a(160), 10f)
    formation(polyPath(0f, 470f, 60f, 400f, 300f, 400f, 330f, 450f, 360f, 700f, 450f, 700f, 470f, 390f, 640f, 390f, 660f, 700f, 740f, 700f, 760f, 410f, 1000f, 410f, 1000f, 700f, 0f, 700f), 385f, 700f, C(0xFFB89AA8).a(110), 16f)
    formation(polyPath(0f, 1000f, 0f, 520f, 120f, 515f, 170f, 560f, 230f, 700f, 330f, 830f, 360f, 1000f), 510f, 1000f, C(0xFF000000).a(10), 24f)
    formation(polyPath(1000f, 1000f, 1000f, 500f, 860f, 495f, 800f, 560f, 760f, 640f, 680f, 720f, 600f, 860f, 560f, 1000f), 490f, 1000f, C(0xFF000000).a(30), 24f)
    formation(polyPath(380f, 700f, 420f, 590f, 520f, 585f, 560f, 700f), 585f, 700f, C(0xFFB89AA8).a(60), 12f) // central butte

    // Colorado River at the canyon floor
    val river = Path().apply {
        moveTo(360f, 1000f); cubicTo(420f, 900f, 640f, 860f, 520f, 770f); quadTo(470f, 730f, 600f, 700f)
        lineTo(620f, 706f); quadTo(500f, 740f, 556f, 776f); cubicTo(680f, 870f, 470f, 920f, 470f, 1000f); close()
    }
    gradPath(river, 0f, 700f, 0f, 1000f, intArrayOf(C(0xFF5E9E8E), C(0xFF2E7A6E)))
    clipped(river) { ripples(700f, 1000f, 60, C(0xFFCFFFF0).a(110), 360f, 700f) }
    for ((x, y) in listOf(60f to 560f, 110f to 580f, 900f to 540f, 940f to 560f)) foliage(x, y, 16f, 14, 6f, C(0xFF4A6A3A), C(0xFF3A5A2E))
}

// 18. Golden Autumn Woods (Vermont) — crimson, orange & gold leaf canopy with a forest path
internal fun Art.autumnWoods() {
    vGrad(0f, 0f, 1000f, 600f, intArrayOf(C(0xFFE89A40), C(0xFFFBE0A6), C(0xFFF4C070)), floatArrayOf(0f, 0.6f, 1f))
    glow(500f, 520f, 360f, C(0xFFFFF4D0).a(230))
    // Hazy distant trees
    repeat(40) { foliage(r(0f, 1000f), r(420f, 560f), 50f, 20, 12f, C(0xFFE8A050).a(160), C(0xFFD87A3A).a(150), C(0xFFF0C060).a(160)) }

    // Leaf-littered ground and the path to the vanishing point
    vGrad(0f, 560f, 1000f, 1000f, intArrayOf(C(0xFFB8642A), C(0xFF7A3A18)))
    speckle(0f, 560f, 1000f, 1000f, 1400, 5f, C(0xFFC0272D), C(0xFFF07A1A), C(0xFFF5C02A), C(0xFF9A4A1A), C(0xFFD85A20))
    val pathP = polyPath(486f, 570f, 514f, 570f, 780f, 1000f, 230f, 1000f)
    gradPath(pathP, 0f, 570f, 0f, 1000f, intArrayOf(C(0xFFE8C08A), C(0xFFB88A55)))
    clipped(pathP) { repeat(160) { val y = r(580f, 1000f); val s = 2f + (y - 570f) * 0.015f; ovalC(r(200f, 800f), y, s * 1.6f, s, pick(C(0xFFC0272D), C(0xFFF07A1A), C(0xFFF5C02A), C(0xFF8A4A20))) } }

    // Trunks on both sides, getting smaller towards the vanishing point
    for (side in floatArrayOf(-1f, 1f)) {
        for (k in 0 until 6) {
            val t = 1f - k / 6f
            val base = 580f + 420f * t * t
            val x = 500f + side * (40f + 420f * t) + r(-20f, 20f)
            val w = 8f + 60f * t * t
            val birch = (k + if (side > 0) 1 else 0) % 2 == 0
            if (birch) {
                rect(x - w / 2, 0f, x + w / 2, base, C(0xFFF2EEE4))
                repeat((base / 40).toInt()) { val y = r(0f, base); rect(x - w / 2, y, x - w / 2 + w * r(0.3f, 0.8f), y + w * 0.1f + 2f, C(0xFF2A2420)) }
                rect(x + w * 0.2f, 0f, x + w / 2, base, C(0xFF000000).a(40))
            } else {
                gradPath(polyPath(x - w / 2, 0f, x + w / 2, 0f, x + w * 0.6f, base, x - w * 0.6f, base), x - w / 2, 0f, x + w / 2, 0f, intArrayOf(C(0xFF3A2418), C(0xFF6A4430), C(0xFF2E1C12)))
            }
        }
    }
    // Light rays
    layer(90) { for (k in 0..4) poly(C(0xFFFFF6D8), 380f + k * 60f, 0f, 420f + k * 60f, 0f, 520f + k * 10f, 600f, 500f + k * 10f, 600f) }
    // Crimson, orange & gold canopy
    repeat(110) { foliage(r(-60f, 1060f), r(-40f, 300f), r(50f, 110f), 45, 13f, C(0xFFC0272D), C(0xFFE0451E), C(0xFFF07A1A), C(0xFFF5C02A), C(0xFFFFD45A), C(0xFF9A1E22)) }
    // Falling leaves
    repeat(40) {
        val x = r(0f, 1000f)
        val y = r(250f, 800f)
        val col = pick(C(0xFFC0272D), C(0xFFF07A1A), C(0xFFF5C02A))
        rotated(r(0f, 180f), x, y) { ovalC(x, y, 7f, 4f, col) }
    }
}

// 19. Volcanic Lava Lake (Hawaiʻi) — smouldering crater, basalt rock & glowing lava streams
internal fun Art.volcano() {
    sky(800f, intArrayOf(C(0xFF0C0610), C(0xFF2A0E1C), C(0xFF6A1E1C), C(0xFFB8401E)), floatArrayOf(0f, 0.45f, 0.8f, 1f))
    stars(60, 300f)
    // Smoke plume lit from below
    for (i in 0 until 22) {
        val y = 360f - i * 16f
        val x = 500f + sin(i * 0.5f) * 40f + i * 8f
        val rad = 50f + i * 7f
        circle(x, y, rad, mix(C(0xFF8A3A22), C(0xFF2A1E22), i / 22f).a(200 - i * 6))
    }
    glow(500f, 380f, 400f, C(0xFFFF6A1A).a(150))

    // Volcano cone
    val cone = polyPath(0f, 820f, 120f, 640f, 330f, 380f, 670f, 380f, 880f, 640f, 1000f, 820f)
    gradPath(cone, 0f, 380f, 0f, 820f, intArrayOf(C(0xFF4A2A28), C(0xFF241A1C), C(0xFF141012)))
    clipped(cone) { repeat(40) { val x = r(100f, 900f); strokePath(C(0xFF0A0808).a(150), r(2f, 5f)) { moveTo(500f + (x - 500f) * 0.3f, 400f); lineTo(x, 820f) } } }
    // Crater rim and lava lake
    ovalC(500f, 386f, 175f, 32f, C(0xFF1A1212))
    val lake = Path().apply { addOval(android.graphics.RectF(340f, 362f, 660f, 404f), Path.Direction.CW) }
    gradPath(lake, 0f, 362f, 0f, 404f, intArrayOf(C(0xFFFFF0A0), C(0xFFFF9A2A), C(0xFFD8401A)))
    clipped(lake) {
        repeat(14) {
            val x = r(350f, 640f); val y = r(366f, 400f)
            poly(C(0xFF3A1A12), x, y, x + r(14f, 30f), y + r(-3f, 3f), x + r(10f, 24f), y + r(4f, 8f), x - r(4f, 10f), y + r(3f, 6f))
        }
    }
    glow(500f, 384f, 220f, C(0xFFFFC04A).a(160))

    // Lava streams flowing down the flanks
    for ((sx, ex, wob) in listOf(Triple(420f, 230f, 40f), Triple(560f, 720f, -50f), Triple(480f, 450f, 60f))) {
        val stream = Path().apply { moveTo(sx, 395f); cubicTo(sx + wob, 520f, ex - wob, 640f, ex, 820f) }
        strokePath(stream, C(0xFFFF6A1A).a(90), 34f)
        strokePath(stream, C(0xFFFF8A2A), 14f)
        strokePath(stream, C(0xFFFFE07A), 5f)
    }

    // Basalt foreground with glowing cracks
    vGrad(0f, 800f, 1000f, 1000f, intArrayOf(C(0xFF2A1E1E), C(0xFF0E0A0C)))
    var y = 810f
    while (y < 1000f) {
        var x = r(-40f, 0f)
        val hgt = 30f + (y - 800f) * 0.25f
        while (x < 1000f) {
            val w = hgt * r(1.2f, 2.2f)
            val rock = polyPath(x + 4f, y + 4f, x + w * 0.5f, y - 2f, x + w - 4f, y + 4f, x + w - 2f, y + hgt - 4f, x + w * 0.5f, y + hgt, x + 2f, y + hgt - 4f)
            gradPath(rock, 0f, y, 0f, y + hgt, intArrayOf(C(0xFF3E3034), C(0xFF1A1416)))
            x += w
        }
        y += hgt * 0.8f
    }
    repeat(30) { val x = r(0f, 1000f); val yy = r(820f, 1000f); strokePath(C(0xFFFF7A1A).a(200), 2f) { moveTo(x, yy); lineTo(x + r(-30f, 30f), yy + r(10f, 30f)); lineTo(x + r(-40f, 40f), yy + r(30f, 50f)) } }
    ovalC(780f, 930f, 90f, 22f, C(0xFFFF8A2A)); ovalC(780f, 930f, 60f, 12f, C(0xFFFFE07A)); glow(780f, 930f, 140f, C(0xFFFF7A1A).a(150))
    repeat(60) { val ex = r(300f, 700f); val ey = r(100f, 400f); circle(ex, ey, r(1f, 2.5f), C(0xFFFFB04A).a(220)) } // embers
}

// 20. Cherry Blossom Garden (Kyoto) — sakura blossoms, red bridge & koi pond pagoda
internal fun Art.cherryBlossomGarden() {
    sky(640f, intArrayOf(C(0xFFA8CDEE), C(0xFFD8E6F6), C(0xFFFBE2EA)), floatArrayOf(0f, 0.55f, 1f))
    fillPath(ridge(floatArrayOf(560f, 520f, 540f, 500f, 530f, 550f), 6f, 660f), C(0xFFB8C4D8))
    fillPath(ridge(floatArrayOf(600f, 590f, 570f, 590f, 580f, 600f), 4f, 660f), C(0xFF9AB0A8))

    fun pagoda() {
        val cx = 760f
        val tiers = 5
        for (i in 0 until tiers) {
            val base = 640f - i * 86f
            val w = 110f - i * 14f
            rect(cx - w * 0.62f, base - 56f, cx + w * 0.62f, base, C(0xFFC0392B))
            for (k in -2..2) line(cx + k * w * 0.25f, base - 54f, cx + k * w * 0.25f, base, C(0xFF7A1E16), 2f)
            rect(cx - w * 0.5f, base - 48f, cx + w * 0.5f, base - 36f, C(0xFFF2E6D0))
            // Upswept roof
            val roof = Path().apply {
                moveTo(cx - w * 1.15f, base - 50f); quadTo(cx - w * 0.9f, base - 58f, cx - w * 0.75f, base - 76f)
                lineTo(cx + w * 0.75f, base - 76f); quadTo(cx + w * 0.9f, base - 58f, cx + w * 1.15f, base - 50f)
                quadTo(cx, base - 62f, cx - w * 1.15f, base - 50f); close()
            }
            gradPath(roof, 0f, base - 76f, 0f, base - 50f, intArrayOf(C(0xFF4A3E44), C(0xFF221A1E)))
            line(cx - w * 1.15f, base - 50f, cx + w * 1.15f, base - 50f, C(0xFF8A2A20), 2f)
        }
        line(cx, 640f - tiers * 86f + 10f, cx, 130f, C(0xFF8A7A50), 5f)
        for (k in 0 until 7) rect(cx - 9f, 220f - k * 12f, cx + 9f, 224f - k * 12f, C(0xFFC8A858))
        rect(cx - 80f, 640f, cx + 80f, 660f, C(0xFFB8B0A6))
    }
    pagoda()

    fun bridge() {
        // Taiko (drum) bridge spanning the pond
        strokePath(C(0xFF8A1E16), 26f) { moveTo(80f, 720f); quadTo(330f, 560f, 580f, 720f) }
        strokePath(C(0xFFD8402E), 18f) { moveTo(80f, 714f); quadTo(330f, 556f, 580f, 714f) }
        strokePath(C(0xFFD8402E), 6f) { moveTo(80f, 668f); quadTo(330f, 508f, 580f, 668f) }
        for (k in 0..10) {
            val t = k / 10f
            val x = (1 - t) * (1 - t) * 80f + 2 * (1 - t) * t * 330f + t * t * 580f
            val yb = (1 - t) * (1 - t) * 714f + 2 * (1 - t) * t * 556f + t * t * 714f
            line(x, yb, x, yb - 46f, C(0xFFC0392B), 5f)
            if (k % 5 == 0) circle(x, yb - 50f, 6f, C(0xFF2A2020))
        }
        for (x in floatArrayOf(150f, 330f, 510f)) line(x, 740f, x, if (x == 330f) 640f else 700f, C(0xFF4A2A22), 8f)
    }

    // Koi pond
    vGrad(0f, 660f, 1000f, 1000f, intArrayOf(C(0xFF6A9E96), C(0xFF2E6A66), C(0xFF1E4E4E)))
    reflect(664f, 110) { pagoda() }
    reflect(724f, 120) { bridge() }
    ripples(668f, 1000f, 50, C(0xFFFFFFFF).a(60))
    for ((x, y, s) in listOf(Triple(140f, 900f, 34f), Triple(380f, 950f, 28f), Triple(860f, 860f, 30f), Triple(700f, 970f, 40f))) {
        ovalC(x, y, s, s * 0.45f, C(0xFF3E8A3A))
        poly(C(0xFF2E6A66), x, y, x + s, y - s * 0.12f, x + s, y + s * 0.12f)
    }
    for ((x, y, ang, col) in listOf(
        listOf(260f, 840f, 20f, C(0xFFFF7A1A)), listOf(560f, 880f, -30f, C(0xFFFFFFFF)),
        listOf(760f, 760f, 160f, C(0xFFFF5A1A)), listOf(460f, 790f, 200f, C(0xFFFFB04A)), listOf(900f, 940f, 110f, C(0xFFFFFFFF))
    ).map { Quad(it[0].toFloat(), it[1].toFloat(), it[2].toFloat(), it[3].toInt()) }) {
        rotated(ang, x, y) {
            ovalC(x, y, 26f, 9f, col)
            poly(col, x - 22f, y, x - 40f, y - 10f, x - 40f, y + 10f)
            circle(x + 6f, y - 2f, 4f, C(0xFFE02A1A)); circle(x - 8f, y + 2f, 3.5f, C(0xFF1A1A1A).a(180))
        }
    }
    bridge()
    // Stones along the bank
    for (k in 0 until 9) ovalC(600f + k * 48f, 668f, 26f, 10f, pick(C(0xFF8A8A86), C(0xFF6E6E6A), C(0xFFA0A09A)))

    // Cherry trees with sakura blossom clouds
    fun branch(x: Float, y: Float, ang: Float, len: Float, w: Float, depth: Int) {
        val ex = x + cos(ang) * len
        val ey = y + sin(ang) * len
        line(x, y, ex, ey, C(0xFF3A2420), w)
        if (depth == 0) {
            foliage(ex, ey, 70f, 70, 8f, C(0xFFF8BBD0), C(0xFFF48FB1), C(0xFFFFE4EE), C(0xFFFFFFFF), C(0xFFEC7FA6))
            return
        }
        branch(ex, ey, ang - r(0.3f, 0.6f), len * 0.72f, w * 0.65f, depth - 1)
        branch(ex, ey, ang + r(0.3f, 0.6f), len * 0.72f, w * 0.65f, depth - 1)
    }
    branch(60f, 1000f, -1.25f, 300f, 30f, 3)
    branch(-20f, 400f, -0.25f, 200f, 18f, 3)
    branch(1040f, 120f, 3.5f, 180f, 16f, 2)
    // Falling petals
    repeat(70) { ovalC(r(0f, 1000f), r(0f, 1000f), r(3f, 6f), r(2f, 3.5f), pick(C(0xFFF8BBD0), C(0xFFFFE4EE), C(0xFFF48FB1)).a(230)) }
}

private data class Quad(val a: Float, val b: Float, val c: Float, val d: Int)
