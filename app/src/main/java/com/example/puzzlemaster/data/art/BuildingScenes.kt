package com.example.puzzlemaster.data.art

import android.graphics.Path
import android.graphics.PointF
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// The 10 "Popular Buildings" scenes. All coordinates are in a 1000 x 1000 space.

/** Low city silhouette with lit windows along [base]. */
private fun Art.skyline(base: Float, minH: Float, maxH: Float, color: Int, window: Int, windowChance: Float, xFrom: Float = 0f, xTo: Float = 1000f) {
    var x = xFrom
    while (x < xTo) {
        val bw = r(18f, 46f)
        val bh = r(minH, maxH)
        rect(x, base - bh, x + bw, base, color)
        if (chance(0.25f)) poly(color, x, base - bh, x + bw / 2, base - bh - r(6f, 18f), x + bw, base - bh)
        var wy = base - bh + 6f
        while (wy < base - 6f) {
            var wx = x + 4f
            while (wx < x + bw - 6f) {
                if (chance(windowChance)) rect(wx, wy, wx + 3f, wy + 4f, window)
                wx += 7f
            }
            wy += 9f
        }
        x += bw + r(0f, 6f)
    }
}

// 1. Eiffel Tower — twilight sky, river Seine, illuminated tower, spire beacon & searchlight
internal fun Art.eiffelTower() {
    sky(760f, intArrayOf(C(0xFF0A1638), C(0xFF2A2C66), C(0xFF6E3B78), C(0xFFD8685A), C(0xFFF4AE68)), floatArrayOf(0f, 0.32f, 0.58f, 0.84f, 1f))
    stars(70, 380f)
    glow(500f, 720f, 520f, C(0xFFFFA866).a(110))
    streakCloud(200f, 470f, 300f, 14f, C(0xFF5A3566).a(160), C(0xFFF08A6A).a(120))
    streakCloud(820f, 520f, 260f, 12f, C(0xFF5A3566).a(150), C(0xFFF08A6A).a(110))

    // Searchlight beams from the top
    poly(C(0xFFFFF4C8).a(46), 500f, 128f, 1000f, 20f, 1000f, 70f)
    poly(C(0xFFFFF4C8).a(30), 500f, 128f, 0f, 160f, 0f, 200f)

    // Paris skyline & trees along the quay
    skyline(724f, 18f, 70f, C(0xFF2A2040), C(0xFFFFD27A).a(200), 0.18f)
    repeat(40) { foliage(r(0f, 1000f), r(706f, 722f), 18f, 10, 7f, C(0xFF1B2A24), C(0xFF243628), C(0xFF2E3B2A)) }

    val tower = Path().apply {
        moveTo(318f, 724f)
        quadTo(420f, 640f, 452f, 540f)
        lineTo(474f, 540f)
        quadTo(482f, 430f, 486f, 330f)
        lineTo(492f, 330f)
        lineTo(497f, 158f)
        lineTo(503f, 158f)
        lineTo(508f, 330f)
        lineTo(514f, 330f)
        quadTo(518f, 430f, 526f, 540f)
        lineTo(548f, 540f)
        quadTo(580f, 640f, 682f, 724f)
        lineTo(612f, 724f)
        quadTo(500f, 560f, 388f, 724f)
        close()
    }

    fun drawTower() {
        glow(500f, 420f, 300f, C(0xFFFFB85A).a(70))
        gradPath(tower, 0f, 150f, 0f, 724f, intArrayOf(C(0xFFFFE6A0), C(0xFFF2B256), C(0xFFB86A2A)))
        clipped(tower) {
            // Wrought-iron lattice
            var k = -400f
            while (k < 400f) {
                line(300f + k, 724f, 700f + k, 140f, C(0xFF6A3A12).a(130), 1.6f)
                line(700f - k, 724f, 300f - k, 140f, C(0xFF6A3A12).a(130), 1.6f)
                k += 16f
            }
            var y = 160f
            while (y < 724f) {
                line(300f, y, 700f, y, C(0xFF6A3A12).a(90), 1.2f); y += 22f
            }
            repeat(90) { circle(r(320f, 680f), r(160f, 720f), r(0.8f, 1.8f), C(0xFFFFFFE0).a(220)) }
        }
        rect(436f, 528f, 564f, 548f, C(0xFF8A4F1E)); rect(436f, 528f, 564f, 532f, C(0xFFFFE2A0))
        rect(474f, 320f, 526f, 334f, C(0xFF8A4F1E)); rect(474f, 320f, 526f, 323f, C(0xFFFFE2A0))
        rect(492f, 150f, 508f, 160f, C(0xFF8A4F1E))
        line(500f, 152f, 500f, 104f, C(0xFFE0B070), 3f)
        glow(500f, 118f, 46f, C(0xFFFFF6D8))
        circle(500f, 118f, 5f, C(0xFFFFFFFF))
    }
    drawTower()

    // Stone quay
    vGrad(0f, 724f, 1000f, 766f, intArrayOf(C(0xFF4A3A44), C(0xFF2C2230)))
    var lx = 40f
    while (lx < 1000f) {
        line(lx, 724f, lx, 700f, C(0xFF1C1620), 2.5f); glow(lx, 698f, 16f, C(0xFFFFD890)); lx += 110f
    }

    // River Seine with reflections
    vGrad(0f, 766f, 1000f, 1000f, intArrayOf(C(0xFF3A3466), C(0xFF141833)))
    reflect(766f, 90) { c.translate(0f, 42f); drawTower() }
    glitter(500f, 770f, 1000f, C(0xFFFFD07A).a(200), 150f, 160)
    ripples(770f, 1000f, 70, C(0xFF9AA0E0).a(60))
}

// 2. Taj Mahal — pastel morning sky, reflecting pool, white marble domes & minarets
internal fun Art.tajMahal() {
    sky(600f, intArrayOf(C(0xFF9CC4E8), C(0xFFE9C6D6), C(0xFFF9D2C6), C(0xFFFDE6CC)), floatArrayOf(0f, 0.45f, 0.75f, 1f))
    glow(760f, 470f, 260f, C(0xFFFFF0D0).a(200))
    cloud(200f, 170f, 150f, C(0xFFFFF4F2).a(170), C(0xFFE8C4D0).a(150))
    cloud(820f, 120f, 110f, C(0xFFFFF4F2).a(150), C(0xFFE8C4D0).a(130))

    // Distant tree line
    repeat(70) { foliage(r(0f, 1000f), r(548f, 575f), 22f, 8, 9f, C(0xFF6F8F6A), C(0xFF5E7E5C), C(0xFF7E9A76)) }

    val marble = intArrayOf(C(0xFFFFFFFF), C(0xFFF4EFEA), C(0xFFD9D0C8))

    fun minaret(x: Float, top: Float, base: Float, w: Float) {
        val body = polyPath(x - w, base, x - w * 0.75f, top, x + w * 0.75f, top, x + w, base)
        gradPath(body, x - w, 0f, x + w, 0f, marble)
        var y = top + (base - top) * 0.3f
        while (y < base - 10f) {
            rect(x - w * 1.25f, y - 4f, x + w * 1.25f, y + 2f, C(0xFFF7F2EC)); line(x - w * 1.2f, y + 2f, x + w * 1.2f, y + 2f, C(0xFFB9AFA6), 1.5f)
            y += (base - top) * 0.28f
        }
        rect(x - w * 1.1f, top - 14f, x + w * 1.1f, top, C(0xFFF2ECE6))
        path(C(0xFFF7F3EE)) {
            moveTo(x - w * 1.1f, top - 14f); cubicTo(x - w * 1.3f, top - 34f, x - w * 0.3f, top - 48f, x, top - 58f)
            cubicTo(x + w * 0.3f, top - 48f, x + w * 1.3f, top - 34f, x + w * 1.1f, top - 14f); close()
        }
        line(x, top - 58f, x, top - 70f, C(0xFFC9A24A), 2f)
    }

    fun onionDome(cx: Float, base: Float, rad: Float, h: Float) {
        val dome = Path().apply {
            moveTo(cx - rad, base)
            cubicTo(cx - rad * 1.3f, base - h * 0.45f, cx - rad * 0.5f, base - h * 0.8f, cx, base - h)
            cubicTo(cx + rad * 0.5f, base - h * 0.8f, cx + rad * 1.3f, base - h * 0.45f, cx + rad, base)
            close()
        }
        gradPath(dome, cx - rad, 0f, cx + rad, 0f, intArrayOf(C(0xFFFFFFFF), C(0xFFF5EFEA), C(0xFFCFC4BA)))
        line(cx, base - h, cx, base - h - h * 0.3f, C(0xFFD4AA4C), rad * 0.06f)
        circle(cx, base - h - h * 0.15f, rad * 0.06f, C(0xFFE6C068))
    }

    fun pointedArch(cx: Float, base: Float, w: Float, h: Float, color: Int) = path(color) {
        moveTo(cx - w / 2, base); lineTo(cx - w / 2, base - h * 0.62f)
        quadTo(cx - w / 2, base - h * 0.92f, cx, base - h)
        quadTo(cx + w / 2, base - h * 0.92f, cx + w / 2, base - h * 0.62f)
        lineTo(cx + w / 2, base); close()
    }

    fun building() {
        minaret(250f, 300f, 540f, 10f); minaret(750f, 300f, 540f, 10f)
        // Plinth
        vGrad(170f, 520f, 830f, 580f, intArrayOf(C(0xFFF6F0EA), C(0xFFD8CEC4)))
        line(170f, 522f, 830f, 522f, C(0xFFFFFFFF), 2f)
        // Main block with chamfered corners
        val body = polyPath(320f, 520f, 300f, 500f, 300f, 360f, 320f, 340f, 680f, 340f, 700f, 360f, 700f, 500f, 680f, 520f)
        gradPath(body, 300f, 0f, 700f, 0f, marble)
        pointedArch(500f, 520f, 110f, 170f, C(0xFFE9E1D8))
        pointedArch(500f, 520f, 84f, 148f, C(0xFF8D7A72))
        gradPath(polyPath(458f, 520f, 458f, 420f, 542f, 420f, 542f, 520f), 0f, 380f, 0f, 520f, intArrayOf(C(0xFF6A5650), C(0xFF3E302C)))
        for (side in floatArrayOf(-1f, 1f)) {
            for (row in 0..1) {
                val ax = 500f + side * 128f
                val ab = 520f - row * 86f
                pointedArch(ax, ab - 6f, 54f, 72f, C(0xFFE4DCD2))
                pointedArch(ax, ab - 10f, 40f, 60f, C(0xFF6E5E58))
            }
        }
        // Calligraphy band around the main arch
        strokePath(C(0xFF9C8A7C).a(160), 3f) { moveTo(436f, 520f); lineTo(436f, 352f); lineTo(564f, 352f); lineTo(564f, 520f) }
        // Chhatris (small domed kiosks) & main dome
        for (x in floatArrayOf(350f, 650f)) {
            rect(x - 26f, 312f, x + 26f, 342f, C(0xFFEDE6DE))
            for (k in -1..1) rect(x + k * 16f - 3f, 316f, x + k * 16f + 3f, 342f, C(0xFFCFC5BA))
            rect(x - 30f, 306f, x + 30f, 314f, C(0xFFF7F2EC))
            onionDome(x, 306f, 26f, 52f)
        }
        rect(410f, 300f, 590f, 342f, C(0xFFEDE6DE)); line(410f, 304f, 590f, 304f, C(0xFFFFFFFF), 2f)
        onionDome(500f, 302f, 92f, 175f)
    }
    building()

    // Gardens
    vGrad(0f, 580f, 1000f, 1000f, intArrayOf(C(0xFF6E9E58), C(0xFF3E7A3A)))
    speckle(0f, 580f, 1000f, 1000f, 500, 3f, C(0xFF5E8E48), C(0xFF84B066), C(0xFF497E3A))
    poly(C(0xFFE8DCCB), 455f, 582f, 545f, 582f, 720f, 1000f, 280f, 1000f) // walkway
    val pool = polyPath(476f, 584f, 524f, 584f, 640f, 1000f, 360f, 1000f)
    gradPath(pool, 0f, 584f, 0f, 1000f, intArrayOf(C(0xFFBFD8EA), C(0xFF7FA9CC)))
    clipped(pool) {
        reflect(582f, 150) { building() }
        ripples(590f, 1000f, 40, C(0xFFFFFFFF).a(70), 360f, 640f)
    }
    // Rows of cypress trees lining the pool
    for (side in floatArrayOf(-1f, 1f)) {
        for (i in 0 until 7) {
            val t = i / 6f
            val y = 590f + t * t * 400f
            val x = 500f + side * (60f + 230f * t)
            conifer(x, y, 40f + 150f * t, C(0xFF1F4A2A), C(0xFF2F6A3A))
        }
    }
}

// 3. The Colosseum — azure sky, golden sandstone arches & ruins
internal fun Art.colosseum() {
    sky(700f, intArrayOf(C(0xFF1663C9), C(0xFF4E95E2), C(0xFFA9D3F5)), floatArrayOf(0f, 0.5f, 1f))
    glow(860f, 140f, 220f, C(0xFFFFFAE0).a(200))
    cloud(260f, 190f, 160f, C(0xFFFFFFFF).a(220), C(0xFFD8E6F2).a(220))
    cloud(700f, 260f, 110f, C(0xFFFFFFFF).a(200), C(0xFFD8E6F2).a(200))
    path(C(0xFF8FAF8A)) { moveTo(0f, 640f); quadTo(300f, 590f, 600f, 630f); quadTo(820f, 600f, 1000f, 620f); lineTo(1000f, 720f); lineTo(0f, 720f); close() }

    fun off(x: Float): Float { val u = (x - 500f) / 400f; return 26f * (1f - u * u) }
    // Ruined top profile: full four tiers on the left, broken down on the right
    fun top(x: Float): Float = when {
        x < 600f -> 330f
        x < 640f -> 330f + (x - 600f) * 1.2f
        x < 860f -> 425f + sin(x * 0.12f) * 6f
        else -> 520f
    }

    // Inner far wall seen through the ruined part
    gradPath(polyPath(560f, 360f, 900f, 430f, 900f, 620f, 560f, 620f), 0f, 360f, 0f, 620f, intArrayOf(C(0xFFC79A5E), C(0xFF8A6238)))
    for (row in 0..2) for (k in 0..8) {
        val x = 590f + k * 34f
        val y = 400f + row * 60f + (x - 560f) * 0.15f
        rect(x, y, x + 14f, y + 32f, C(0xFF5A3C22))
    }

    val facade = Path().apply {
        moveTo(100f, 720f + off(100f))
        var x = 100f
        while (x <= 900f) { lineTo(x, top(x) + off(x)); x += 8f }
        lineTo(900f, 720f + off(900f))
        x = 900f
        while (x >= 100f) { lineTo(x, 720f + off(x)); x -= 8f }
        close()
    }
    gradPath(facade, 0f, 330f, 0f, 740f, intArrayOf(C(0xFFF0CB8A), C(0xFFD9A964), C(0xFFB3854C)))
    clipped(facade) {
        // Arches on the three lower tiers, flat windows on the attic
        for (tier in 0..3) {
            val yb = 720f - tier * 97f
            for (k in 0 until 16) {
                val x = 125f + k * 50f
                val baseY = yb + off(x)
                if (tier < 3) {
                    path(C(0xFF4A2C18)) {
                        moveTo(x - 15f, baseY - 6f); lineTo(x - 15f, baseY - 52f)
                        arcTo(android.graphics.RectF(x - 15f, baseY - 67f, x + 15f, baseY - 37f), 180f, 180f)
                        lineTo(x + 15f, baseY - 6f); close()
                    }
                    rect(x - 15f, baseY - 30f, x + 15f, baseY - 6f, C(0xFF2E1A0E).a(150))
                    rect(x + 22f, baseY - 92f, x + 28f, baseY - 4f, C(0xFFF6D69A).a(200)) // pilaster
                } else if (k % 2 == 0) {
                    rect(x - 8f, baseY - 60f, x + 8f, baseY - 40f, C(0xFF5A3A20))
                }
            }
            val yy = yb - 94f
            strokePath(C(0xFFFBE0A8), 4f) { moveTo(100f, yy + off(100f)); quadTo(500f, yy + 52f, 900f, yy + off(900f)) }
            strokePath(C(0xFF8A6034).a(160), 2f) { moveTo(100f, yy + 5f + off(100f)); quadTo(500f, yy + 57f, 900f, yy + 5f + off(900f)) }
        }
        repeat(260) { circle(r(100f, 900f), r(330f, 740f), r(1f, 4f), pick(C(0xFF8E6A3E).a(90), C(0xFFFFE6B0).a(80))) }
        hGrad(720f, 300f, 900f, 760f, intArrayOf(0, C(0xFF5A3A1E).a(120)))
    }

    // Ground and cobbles
    vGrad(0f, 735f, 1000f, 1000f, intArrayOf(C(0xFFC8A878), C(0xFF8E7048)))
    repeat(260) {
        val y = r(750f, 1000f)
        val s = 3f + (y - 740f) * 0.05f
        ovalC(r(0f, 1000f), y, s * 1.6f, s, pick(C(0xFFA88A60), C(0xFFB89A70), C(0xFF9A7A50)))
    }
    // Cypresses and an umbrella pine
    conifer(50f, 760f, 330f, C(0xFF1F3F26), C(0xFF2E5A34))
    conifer(960f, 770f, 300f, C(0xFF1F3F26), C(0xFF2E5A34))
    line(150f, 760f, 165f, 610f, C(0xFF4A3424), 10f)
    for (i in 0..5) ovalC(110f + i * 22f, 600f - abs(i - 2.5f) * 4f, 40f, 22f, pick(C(0xFF2E5A30), C(0xFF3C6E3A)))
}

// 4. Big Ben — dusk skyline, Thames reflections, glowing clock face
internal fun Art.bigBen() {
    sky(680f, intArrayOf(C(0xFF0D1A3E), C(0xFF35295E), C(0xFF9A4A62), C(0xFFE8844E), C(0xFFF6B566)), floatArrayOf(0f, 0.35f, 0.65f, 0.88f, 1f))
    stars(50, 300f)
    glow(250f, 650f, 360f, C(0xFFFFA25A).a(120))
    streakCloud(260f, 520f, 340f, 12f, C(0xFF4A3060).a(150), C(0xFFFF9A6A).a(120))

    fun palace() {
        // Palace of Westminster: long gothic facade with pinnacles and lit windows
        vGrad(0f, 500f, 1000f, 680f, intArrayOf(C(0xFF8C6A4C), C(0xFF4E3A30)))
        var x = 0f
        while (x < 1000f) {
            poly(C(0xFF6E543E), x, 500f, x + 5f, 472f, x + 10f, 500f)
            line(x + 5f, 500f, x + 5f, 680f, C(0xFF3A2A22).a(120), 1.5f)
            x += 26f
        }
        for (row in 0..3) {
            var wx = 8f
            while (wx < 1000f) {
                if (chance(0.7f)) rect(wx, 520f + row * 38f, wx + 8f, 540f + row * 38f, C(0xFFFFD27A).a(if (chance(0.5f)) 230 else 120))
                wx += 13f
            }
        }
        // Victoria Tower silhouette far left
        rect(40f, 380f, 120f, 500f, C(0xFF6A5040)); poly(C(0xFF6A5040), 36f, 380f, 80f, 350f, 124f, 380f)
    }

    fun tower() {
        val shaft = polyPath(650f, 680f, 650f, 270f, 730f, 270f, 730f, 680f)
        gradPath(shaft, 650f, 0f, 730f, 0f, intArrayOf(C(0xFFE0B878), C(0xFFB98E58), C(0xFF7A5A3A)))
        var y = 290f
        while (y < 680f) { line(650f, y, 730f, y, C(0xFF5A4028).a(120), 1.5f); y += 30f }
        for (k in 1..4) line(650f + k * 16f, 280f, 650f + k * 16f, 680f, C(0xFF5A4028).a(110), 1.5f)
        // Clock stage
        gradPath(polyPath(638f, 280f, 638f, 176f, 742f, 176f, 742f, 280f), 638f, 0f, 742f, 0f, intArrayOf(C(0xFFE8C488), C(0xFF9A7448)))
        glow(690f, 228f, 110f, C(0xFFFFE9A8).a(170))
        circle(690f, 228f, 40f, C(0xFF6A4A2A))
        circle(690f, 228f, 36f, C(0xFFFFF1C2))
        for (h in 0 until 12) {
            val a = h * PI.toFloat() / 6f
            line(690f + cos(a) * 30f, 228f + sin(a) * 30f, 690f + cos(a) * 35f, 228f + sin(a) * 35f, C(0xFF2A1E14), 2.5f)
        }
        line(690f, 228f, 690f, 202f, C(0xFF2A1E14), 3f)
        line(690f, 228f, 709f, 238f, C(0xFF2A1E14), 3f)
        // Belfry & spire with pinnacles
        rect(646f, 136f, 734f, 176f, C(0xFFB8905A))
        for (k in 0..3) path(C(0xFF3E2C1E)) {
            val ax = 656f + k * 20f
            moveTo(ax, 172f); lineTo(ax, 150f); quadTo(ax + 6f, 140f, ax + 12f, 150f); lineTo(ax + 12f, 172f); close()
        }
        gradPath(polyPath(640f, 136f, 690f, 30f, 740f, 136f), 640f, 0f, 740f, 0f, intArrayOf(C(0xFF8A7A6A), C(0xFF4A3E34)))
        for (x in floatArrayOf(640f, 740f)) poly(C(0xFF5A4A3A), x - 6f, 140f, x, 100f, x + 6f, 140f)
        line(690f, 30f, 690f, 10f, C(0xFFD8B060), 2f)
    }
    palace(); tower()

    // Westminster Bridge with lamps
    rect(0f, 676f, 560f, 692f, C(0xFF3A4A3A))
    for (k in 0..6) path(C(0xFF243024)) { moveTo(k * 84f, 692f); quadTo(k * 84f + 42f, 732f, k * 84f + 84f, 692f); lineTo(k * 84f + 84f, 706f); lineTo(k * 84f, 706f); close() }
    var lx = 20f
    while (lx < 560f) { line(lx, 676f, lx, 650f, C(0xFF1A221A), 2f); glow(lx, 648f, 14f, C(0xFFFFE0A0)); lx += 56f }

    // River Thames
    vGrad(0f, 692f, 1000f, 1000f, intArrayOf(C(0xFF34365E), C(0xFF10142C)))
    reflect(692f, 100) { palace(); tower() }
    glitter(690f, 700f, 1000f, C(0xFFFFE6A0).a(220), 60f, 90)
    glitter(260f, 700f, 1000f, C(0xFFFFB070).a(160), 200f, 120)
    ripples(700f, 1000f, 80, C(0xFFAAB0E0).a(50))
}

// 5. Great Wall of China — winding wall & watchtowers along rolling green ridges
internal fun Art.greatWall() {
    sky(520f, intArrayOf(C(0xFF6FA8DA), C(0xFFB9D6E8), C(0xFFE6EEF0)), floatArrayOf(0f, 0.6f, 1f))
    glow(220f, 140f, 260f, C(0xFFFFF8E0).a(200))
    cloud(700f, 160f, 130f, C(0xFFFFFFFF).a(200), C(0xFFDCE6EE).a(200))

    fillPath(ridge(floatArrayOf(380f, 330f, 360f, 300f, 350f, 390f), 10f), C(0xFFA6BCC4))
    fillPath(ridge(floatArrayOf(450f, 420f, 380f, 430f, 400f, 440f), 9f), C(0xFF7E9F8A))
    fillPath(ridge(floatArrayOf(520f, 470f, 430f, 480f, 520f, 500f), 7f), C(0xFF55835A))
    val near = ridge(floatArrayOf(640f, 560f, 600f, 700f, 640f, 660f), 5f)
    gradPath(near, 0f, 520f, 0f, 1000f, intArrayOf(C(0xFF4A8A48), C(0xFF2C5E2E)))
    clipped(near) { repeat(420) { foliage(r(0f, 1000f), r(540f, 1000f), 16f, 5, 7f, C(0xFF2A5A2C), C(0xFF3C7A3A), C(0xFF1F4A24)) } }

    // Wall path from far (upper right) to near (bottom left), widening with perspective
    val ctrl = listOf(
        PointF(860f, 418f), PointF(780f, 432f), PointF(700f, 470f), PointF(640f, 452f), PointF(570f, 486f),
        PointF(520f, 520f), PointF(470f, 505f), PointF(420f, 560f), PointF(410f, 620f), PointF(480f, 680f),
        PointF(560f, 760f), PointF(500f, 860f), PointF(330f, 930f), PointF(120f, 1010f)
    )
    val pts = spline(ctrl, 10)
    fun wallH(i: Int) = 6f + 90f * (i.toFloat() / (pts.size - 1)).let { it * it }
    val face = Path().apply {
        moveTo(pts[0].x, pts[0].y)
        for (i in pts.indices) lineTo(pts[i].x, pts[i].y)
        for (i in pts.indices.reversed()) lineTo(pts[i].x, pts[i].y - wallH(i))
        close()
    }
    gradPath(face, 0f, 400f, 0f, 1000f, intArrayOf(C(0xFFCBBFA6), C(0xFFA39478), C(0xFF7E705A)))
    clipped(face) {
        for (i in pts.indices step 2) {
            val h = wallH(i)
            var y = pts[i].y - h + h * 0.25f
            while (y < pts[i].y) { line(pts[i].x - h * 0.2f, y, pts[i].x + h * 0.2f, y, C(0xFF6A5C48).a(110), 0.6f + h * 0.02f); y += h * 0.22f + 2f }
        }
    }
    // Walkway top edge and crenellations
    for (i in 1 until pts.size) {
        val h0 = wallH(i - 1)
        line(pts[i - 1].x, pts[i - 1].y - h0, pts[i].x, pts[i].y - wallH(i), C(0xFFE2D8C2), 1f + h0 * 0.06f)
        if (i % 2 == 0) {
            val h = wallH(i)
            val bw = 1.5f + h * 0.12f
            rect(pts[i].x - bw, pts[i].y - h - bw * 1.6f, pts[i].x + bw, pts[i].y - h, C(0xFFB8AA90))
        }
    }
    // Watchtowers
    for (idx in intArrayOf(12, 52, 92)) {
        val pt = pts[idx]
        val h = wallH(idx)
        val tw = 10f + h * 0.55f
        val th = h * 1.6f + 10f
        gradPath(polyPath(pt.x - tw, pt.y, pt.x - tw, pt.y - th, pt.x + tw, pt.y - th, pt.x + tw, pt.y), pt.x - tw, 0f, pt.x + tw, 0f, intArrayOf(C(0xFFD8CCB2), C(0xFF9A8B70)))
        for (k in -1..1) {
            val wx = pt.x + k * tw * 0.5f
            rect(wx - tw * 0.1f, pt.y - th * 0.7f, wx + tw * 0.1f, pt.y - th * 0.45f, C(0xFF3A3024))
        }
        var cx = pt.x - tw
        while (cx < pt.x + tw) { rect(cx, pt.y - th - tw * 0.18f, cx + tw * 0.16f, pt.y - th, C(0xFFB8AA90)); cx += tw * 0.32f }
        if (idx == 52) poly(C(0xFF5A4A3E), pt.x - tw * 1.2f, pt.y - th - 2f, pt.x, pt.y - th - tw * 0.9f, pt.x + tw * 1.2f, pt.y - th - 2f)
    }
}

// 6. Statue of Liberty — fiery sunset harbor, copper statue holding a glowing torch
internal fun Art.statueOfLiberty() {
    sky(700f, intArrayOf(C(0xFF2A1240), C(0xFF7E1E44), C(0xFFD9442E), C(0xFFFF8A3A), C(0xFFFFD27A)), floatArrayOf(0f, 0.3f, 0.6f, 0.85f, 1f))
    glow(300f, 690f, 360f, C(0xFFFFC870).a(200))
    circle(300f, 690f, 56f, C(0xFFFFF0C0))
    streakCloud(260f, 420f, 380f, 16f, C(0xFF5A1A40).a(170), C(0xFFFF7A50).a(150))
    streakCloud(760f, 330f, 420f, 18f, C(0xFF4A1438).a(170), C(0xFFFF6A50).a(140))
    streakCloud(560f, 560f, 300f, 10f, C(0xFF6A2040).a(150), C(0xFFFFA060).a(140))
    skyline(702f, 10f, 60f, C(0xFF3A1A36), C(0xFFFFD890).a(180), 0.1f, 720f, 1000f)
    skyline(702f, 8f, 30f, C(0xFF4A2038), C(0xFFFFD890).a(160), 0.08f, 0f, 200f)

    // Sea with the sun's glitter path
    vGrad(0f, 700f, 1000f, 1000f, intArrayOf(C(0xFFB4503A), C(0xFF5A2440), C(0xFF221230)))
    glitter(300f, 702f, 1000f, C(0xFFFFD890).a(230), 170f, 220)
    ripples(705f, 1000f, 60, C(0xFFFF9A6A).a(60))

    // Liberty Island, star fort and pedestal
    path(C(0xFF2A1A22)) { moveTo(430f, 790f); quadTo(620f, 750f, 840f, 790f); lineTo(860f, 810f); lineTo(410f, 810f); close() }
    repeat(30) { foliage(r(450f, 820f), r(772f, 790f), 14f, 6, 7f, C(0xFF1E2A1E), C(0xFF2A3A26)) }
    val star = Path()
    for (i in 0 until 22) {
        val a = i * PI.toFloat() / 11f
        val rr = if (i % 2 == 0) 1f else 0.72f
        val x = 625f + cos(a) * 150f * rr
        val y = 772f + sin(a) * 24f * rr
        if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
    }
    star.close()
    fillPath(star, C(0xFF6A4A40))
    val pedestal = polyPath(560f, 772f, 572f, 560f, 678f, 560f, 690f, 772f)
    gradPath(pedestal, 560f, 0f, 690f, 0f, intArrayOf(C(0xFFE4B08A), C(0xFFA07A66), C(0xFF5E4A44)))
    for (y in floatArrayOf(600f, 640f, 700f)) rect(566f, y, 684f, y + 6f, C(0xFF7A5E52))
    for (k in 0..2) rect(592f + k * 24f, 655f, 602f + k * 24f, 690f, C(0xFF4A3632))
    rect(564f, 550f, 686f, 562f, C(0xFFC89A7A))

    // Statue (copper green with warm rim light)
    val copper = intArrayOf(C(0xFFE0A070), C(0xFF7CC2A8), C(0xFF3F8A78), C(0xFF24584E))
    val cpos = floatArrayOf(0f, 0.18f, 0.55f, 1f)
    val robe = Path().apply {
        moveTo(588f, 552f); lineTo(656f, 552f)
        quadTo(664f, 470f, 646f, 392f); quadTo(624f, 380f, 600f, 392f)
        quadTo(578f, 470f, 588f, 552f); close()
    }
    gradPath(robe, 580f, 0f, 664f, 0f, copper, cpos)
    for (k in 0..4) strokePath(C(0xFF1E4A42).a(150), 2f) { moveTo(598f + k * 12f, 400f + k * 6f); quadTo(596f + k * 12f, 480f, 602f + k * 13f, 550f) }
    // Raised arm and torch
    strokePath(C(0xFF4F9C88), 16f) { moveTo(606f, 398f); quadTo(590f, 320f, 586f, 236f) }
    strokePath(C(0xFFE0A070).a(200), 5f) { moveTo(600f, 398f); quadTo(584f, 320f, 580f, 238f) }
    rect(578f, 214f, 594f, 238f, C(0xFF3F8A78))
    path(C(0xFF4F9C88)) { moveTo(570f, 216f); lineTo(602f, 216f); lineTo(596f, 204f); lineTo(576f, 204f); close() }
    glow(586f, 186f, 120f, C(0xFFFFD27A).a(220))
    path(C(0xFFFFE07A)) { moveTo(574f, 206f); quadTo(570f, 180f, 586f, 150f); quadTo(600f, 180f, 598f, 206f); close() }
    path(C(0xFFFFFFF0)) { moveTo(580f, 204f); quadTo(578f, 186f, 586f, 168f); quadTo(594f, 186f, 592f, 204f); close() }
    // Head & crown
    circle(622f, 366f, 17f, C(0xFF5AAA94))
    circle(616f, 362f, 8f, C(0xFFE0A070).a(120))
    for (i in 0 until 7) {
        val a = (-160f + i * 23f) * PI.toFloat() / 180f
        poly(C(0xFF5AAA94), 622f + cos(a + 0.12f) * 14f, 360f + sin(a + 0.12f) * 14f, 622f + cos(a) * 40f, 360f + sin(a) * 40f, 622f + cos(a - 0.12f) * 14f, 360f + sin(a - 0.12f) * 14f)
    }
    // Tablet in the left arm
    rotated(-18f, 655f, 430f) { rect(640f, 404f, 668f, 456f, C(0xFF3F8A78)); rect(640f, 404f, 646f, 456f, C(0xFF7CC2A8)) }
    // Seagulls
    for ((x, y) in listOf(180f to 300f, 230f to 270f, 820f to 470f)) strokePath(C(0xFF2A1430), 2.5f) { moveTo(x - 12f, y); quadTo(x - 6f, y - 8f, x, y); quadTo(x + 6f, y - 8f, x + 12f, y) }
}

// 7. Pyramids of Giza — crimson desert sunset, Great Pyramid & Khafre pyramid, sand dunes
internal fun Art.pyramids() {
    sky(780f, intArrayOf(C(0xFF34091C), C(0xFF84162A), C(0xFFD43C26), C(0xFFF58E40), C(0xFFFFC870)), floatArrayOf(0f, 0.28f, 0.55f, 0.78f, 1f))
    glow(770f, 610f, 380f, C(0xFFFFB060).a(200))
    circle(770f, 610f, 70f, C(0xFFFFE6A8))
    streakCloud(300f, 260f, 420f, 14f, C(0xFF5A1028).a(160), C(0xFFFF7040).a(120))
    streakCloud(700f, 380f, 300f, 10f, C(0xFF6A1A2A).a(150), C(0xFFFF9050).a(130))
    vGrad(0f, 600f, 1000f, 700f, intArrayOf(0, C(0xFFFFB070).a(90)))

    fun pyramid(apexX: Float, apexY: Float, left: Float, right: Float, base: Float, front: Float, cap: Boolean) {
        val shadowFace = polyPath(left, base, apexX, apexY, front, base + 22f)
        val litFace = polyPath(front, base + 22f, apexX, apexY, right, base)
        gradPath(shadowFace, 0f, apexY, 0f, base, intArrayOf(C(0xFF8A4228), C(0xFF5E2A1C)))
        gradPath(litFace, front, 0f, right, 0f, intArrayOf(C(0xFFF4B070), C(0xFFD88A50)))
        for (face in listOf(shadowFace, litFace)) clipped(face) {
            var y = apexY + 8f
            while (y < base + 22f) { line(0f, y, 1000f, y, C(0xFF4A2010).a(50), 1.2f); y += 9f }
            repeat(120) { circle(r(left, right), r(apexY, base + 20f), r(1f, 3f), C(0xFF5A2A16).a(60)) }
        }
        if (cap) {
            val capH = (base - apexY) * 0.18f
            val t = capH / (base - apexY)
            poly(C(0xFFFBDDAA), front + (apexX - front) * (1 - t), apexY + capH + 22f * t, apexX, apexY, right + (apexX - right) * (1 - t), apexY + capH)
            poly(C(0xFFC28A60), left + (apexX - left) * (1 - t), apexY + capH, apexX, apexY, front + (apexX - front) * (1 - t), apexY + capH + 22f * t)
        }
    }
    pyramid(925f, 580f, 860f, 1000f, 660f, 940f, false) // Menkaure (far)
    pyramid(680f, 320f, 470f, 900f, 664f, 720f, true)   // Khafre (with casing cap)
    pyramid(300f, 290f, 40f, 580f, 690f, 360f, false)   // Great Pyramid

    // Sand dunes with ripples
    path(C(0xFFE09A58)) { moveTo(0f, 720f); quadTo(260f, 680f, 520f, 730f); quadTo(780f, 690f, 1000f, 720f); lineTo(1000f, 1000f); lineTo(0f, 1000f); close() }
    val dune = Path().apply { moveTo(0f, 860f); quadTo(300f, 760f, 600f, 840f); quadTo(820f, 790f, 1000f, 830f); lineTo(1000f, 1000f); lineTo(0f, 1000f); close() }
    gradPath(dune, 0f, 780f, 0f, 1000f, intArrayOf(C(0xFFF4B66C), C(0xFFC47A3C)))
    path(C(0xFFA0582A).a(200)) { moveTo(300f, 790f); quadTo(430f, 800f, 600f, 840f); quadTo(470f, 900f, 300f, 1000f); lineTo(180f, 1000f); quadTo(260f, 880f, 300f, 790f); close() }
    for (k in 0..14) strokePath(C(0xFFFFD69A).a(90), 1.5f) { val y = 860f + k * 10f; moveTo(620f, y); quadTo(800f, y - 14f, 1000f, y - 4f) }
    // Camel caravan on the far dune
    for ((i, x) in floatArrayOf(560f, 610f, 655f).withIndex()) camel(x, 724f - i * 2f, 22f, C(0xFF2A0E14))
    line(530f, 724f, 534f, 690f, C(0xFF2A0E14), 3f); circle(534f, 686f, 5f, C(0xFF2A0E14))
}

// 8. Sydney Opera House — harbour blue waters & white sail shells
internal fun Art.sydneyOperaHouse() {
    sky(600f, intArrayOf(C(0xFF1E6CC6), C(0xFF5DA0E4), C(0xFFBFE0F7)), floatArrayOf(0f, 0.55f, 1f))
    glow(120f, 120f, 240f, C(0xFFFFFCE6).a(200))
    cloud(720f, 150f, 120f, C(0xFFFFFFFF).a(230), C(0xFFD6E4F0).a(230))
    cloud(380f, 230f, 90f, C(0xFFFFFFFF).a(210), C(0xFFD6E4F0).a(210))

    skyline(590f, 20f, 120f, C(0xFF7E9CB8), C(0xFFDCEBF8).a(160), 0.12f, 620f, 1000f)

    fun bridge() {
        for (x in floatArrayOf(10f, 400f)) { rect(x, 470f, x + 40f, 590f, C(0xFFB8A890)); rect(x - 4f, 462f, x + 44f, 472f, C(0xFFCDBEA6)) }
        arcStroke(225f, 560f, 200f, 150f, 180f, 180f, C(0xFF56626E), 8f)
        arcStroke(225f, 560f, 200f, 120f, 180f, 180f, C(0xFF56626E), 6f)
        for (k in 1 until 20) {
            val x = 25f + k * 20f
            val u = (x - 225f) / 200f
            val yTop = 560f - 150f * kotlin.math.sqrt((1f - u * u).coerceAtLeast(0f))
            val yIn = 560f - 120f * kotlin.math.sqrt((1f - u * u).coerceAtLeast(0f))
            line(x, yTop, x + 10f, yIn, C(0xFF56626E), 2f)
            line(x, yIn, x, 530f, C(0xFF6A7680), 1.2f)
        }
        rect(0f, 526f, 450f, 536f, C(0xFF4A5660))
    }

    fun shell(bl: Float, br: Float, by: Float, tx: Float, ty: Float) {
        val sp = Path().apply {
            moveTo(bl, by)
            quadTo(bl + (tx - bl) * 0.15f, ty + (by - ty) * 0.15f, tx, ty)
            quadTo(br - (br - tx) * 0.05f, ty + (by - ty) * 0.55f, br, by)
            close()
        }
        gradPath(sp, tx, ty, (bl + br) / 2, by, intArrayOf(C(0xFFFFFFFF), C(0xFFF0F2F2), C(0xFFC9D2DA)))
        clipped(sp) {
            for (k in 1..6) strokePath(C(0xFFB0BCC8).a(170), 1.5f) {
                val f = k / 7f
                moveTo(tx, ty); quadTo(bl + (br - bl) * f, ty + (by - ty) * 0.4f, bl + (br - bl) * f, by)
            }
        }
        poly(C(0xFF8A6E52).a(210), bl + (br - bl) * 0.25f, by, tx + (br - tx) * 0.35f, ty + (by - ty) * 0.55f, br - (br - bl) * 0.1f, by)
    }

    fun opera() {
        gradPath(polyPath(370f, 640f, 390f, 590f, 960f, 590f, 980f, 640f), 0f, 590f, 0f, 640f, intArrayOf(C(0xFFB08A6C), C(0xFF7A5A46)))
        for (k in 0..4) line(380f + k * 4f, 600f + k * 8f, 970f - k * 4f, 600f + k * 8f, C(0xFF5E4434), 1.2f)
        shell(420f, 520f, 592f, 470f, 470f); shell(470f, 600f, 592f, 545f, 430f); shell(540f, 640f, 592f, 615f, 470f)
        shell(640f, 760f, 592f, 700f, 390f); shell(700f, 860f, 592f, 800f, 340f); shell(780f, 940f, 592f, 900f, 400f)
    }
    bridge(); opera()

    // Harbour
    vGrad(0f, 600f, 1000f, 1000f, intArrayOf(C(0xFF2C86C8), C(0xFF145A96), C(0xFF0B3A6A)))
    reflect(640f, 110) { opera() }
    reflect(600f, 80) { bridge() }
    ripples(600f, 1000f, 140, C(0xFFBFE4FF).a(90))
    repeat(40) { circle(r(0f, 1000f), r(610f, 1000f), r(1f, 2.5f), C(0xFFFFFFFF).a(180)) }
    // Sailboats
    for ((x, y, s) in listOf(Triple(240f, 760f, 1f), Triple(120f, 900f, 1.4f), Triple(860f, 820f, 1.1f))) {
        path(C(0xFF3A2A22)) { moveTo(x - 30f * s, y); lineTo(x + 30f * s, y); lineTo(x + 22f * s, y + 10f * s); lineTo(x - 22f * s, y + 10f * s); close() }
        poly(C(0xFFFFFFFF), x - 2f * s, y - 4f, x - 2f * s, y - 80f * s, x - 34f * s, y - 6f)
        poly(C(0xFFE8EEF4), x + 2f * s, y - 6f, x + 2f * s, y - 70f * s, x + 26f * s, y - 8f)
    }
}

// 9. Leaning Tower of Pisa — Tuscan lawn & ringed white marble leaning campanile
internal fun Art.leaningTowerOfPisa() {
    sky(660f, intArrayOf(C(0xFF2E7FD4), C(0xFF73B2EA), C(0xFFD2EAF8)), floatArrayOf(0f, 0.55f, 1f))
    glow(160f, 140f, 220f, C(0xFFFFFCE6).a(200))
    cloud(780f, 200f, 140f, C(0xFFFFFFFF).a(230), C(0xFFD8E4EE).a(230))
    cloud(300f, 300f, 90f, C(0xFFFFFFFF).a(200), C(0xFFD8E4EE).a(200))
    for (k in 0 until 6) conifer(820f + k * 34f, 660f, 140f + (k % 2) * 30f, C(0xFF2A4A2E), C(0xFF3A6A3C))

    // Cathedral (Duomo) on the left: striped marble with arcades and a pediment
    gradPath(polyPath(0f, 660f, 0f, 470f, 330f, 470f, 330f, 660f), 0f, 0f, 330f, 0f, intArrayOf(C(0xFFF8F4EC), C(0xFFDCD4C6)))
    var y = 480f
    while (y < 660f) { rect(0f, y, 330f, y + 5f, C(0xFFB8B0A2).a(150)); y += 16f }
    for (row in 0..1) for (k in 0 until 8) {
        val x = 18f + k * 40f
        val by = 640f - row * 80f
        path(C(0xFF8E857A)) { moveTo(x, by); lineTo(x, by - 40f); quadTo(x + 12f, by - 56f, x + 24f, by - 40f); lineTo(x + 24f, by); close() }
    }
    poly(C(0xFFF2EEE6), 60f, 470f, 200f, 400f, 330f, 470f)
    gradPath(Path().apply { moveTo(80f, 470f); quadTo(140f, 340f, 200f, 470f); close() }, 80f, 0f, 200f, 0f, intArrayOf(C(0xFFE6E0D4), C(0xFFB0A898)))

    // Tuscan lawn with mowing stripes
    vGrad(0f, 660f, 1000f, 1000f, intArrayOf(C(0xFF6DB54A), C(0xFF3E8A2E)))
    for (k in -6..12) poly(C(0xFF85C860).a(90), k * 90f, 1000f, k * 90f + 45f, 1000f, 500f + k * 8f + 4f, 660f, 500f + k * 8f, 660f)
    poly(C(0xFFE8DCC4), 380f, 1000f, 520f, 1000f, 590f, 770f, 560f, 770f)
    ovalC(700f, 775f, 150f, 22f, C(0xFF2E5A20).a(120)) // tower shadow

    rotated(4.2f, 600f, 770f) {
        val shades = intArrayOf(C(0xFFB4AA9C), C(0xFFEFE9DE), C(0xFFFFFFFF), C(0xFFF2ECE2), C(0xFFBDB3A4))
        val spos = floatArrayOf(0f, 0.3f, 0.45f, 0.7f, 1f)
        hGrad(525f, 250f, 675f, 770f, shades, spos)
        hGrad(545f, 188f, 655f, 252f, shades, spos)
        // Ground floor blind arcade
        for (k in 0 until 7) {
            val a = (-75f + k * 25f) * PI.toFloat() / 180f
            val x = 600f + 75f * sin(a)
            val w = 16f * cos(a) + 3f
            path(C(0xFFC8BFB0)) { moveTo(x - w, 768f); lineTo(x - w, 680f); quadTo(x, 660f, x + w, 680f); lineTo(x + w, 768f); close() }
        }
        // Six open galleries
        for (g in 0 until 6) {
            val gb = 650f - g * 66f
            rect(519f, gb - 4f, 681f, gb + 6f, C(0xFFFFFFFF))
            line(522f, gb + 7f, 678f, gb + 7f, C(0xFF8C8274).a(160), 2f)
            for (k in 0 until 9) {
                val a = (-80f + k * 20f) * PI.toFloat() / 180f
                val x = 600f + 75f * sin(a)
                val w = 7.5f * cos(a) + 1f
                path(C(0xFF5E564E)) { moveTo(x - w, gb - 6f); lineTo(x - w, gb - 44f); quadTo(x, gb - 56f, x + w, gb - 44f); lineTo(x + w, gb - 6f); close() }
                line(x + w + 1.5f, gb - 58f, x + w + 1.5f, gb - 6f, C(0xFFFFFFFF).a(200), 1.6f)
            }
        }
        rect(519f, 250f, 681f, 258f, C(0xFFFFFFFF))
        for (k in 0 until 6) {
            val a = (-70f + k * 28f) * PI.toFloat() / 180f
            val x = 600f + 52f * sin(a)
            val w = 6f * cos(a) + 1f
            path(C(0xFF4E4640)) { moveTo(x - w, 248f); lineTo(x - w, 212f); quadTo(x, 202f, x + w, 212f); lineTo(x + w, 248f); close() }
        }
        rect(541f, 184f, 659f, 192f, C(0xFFFFFFFF))
    }
}

// 10. Burj Khalifa — twilight Dubai skyline & needle spire with LED beacon
internal fun Art.burjKhalifa() {
    sky(800f, intArrayOf(C(0xFF070C28), C(0xFF1A2466), C(0xFF4E3888), C(0xFFC86A72), C(0xFFF2A872)), floatArrayOf(0f, 0.35f, 0.6f, 0.86f, 1f))
    stars(80, 420f)
    glow(500f, 800f, 560f, C(0xFFFFB070).a(110))

    fun city() {
        skyline(800f, 40f, 160f, C(0xFF2C2E5A), C(0xFFFFE0A0).a(170), 0.25f)
        // Mid-height towers with tapering crowns
        for ((x, w, h) in listOf(Triple(90f, 50f, 300f), Triple(180f, 40f, 240f), Triple(300f, 46f, 330f), Triple(660f, 44f, 300f), Triple(760f, 56f, 360f), Triple(880f, 40f, 260f))) {
            gradPath(polyPath(x, 800f, x, 800f - h, x + w * 0.5f, 800f - h - 30f, x + w, 800f - h, x + w, 800f), x, 0f, x + w, 0f, intArrayOf(C(0xFF3C4A80), C(0xFF1E2450)))
            var wy = 800f - h + 10f
            while (wy < 796f) {
                var wx = x + 5f
                while (wx < x + w - 5f) { if (chance(0.45f)) rect(wx, wy, wx + 4f, wy + 3f, C(0xFFFFF0C0).a(210)); wx += 8f }
                wy += 8f
            }
        }
    }

    fun burj() {
        val glass = intArrayOf(C(0xFF22325A), C(0xFF7E9CCB), C(0xFFE2EEFC), C(0xFF7A92BE), C(0xFF1E2C52))
        val gpos = floatArrayOf(0f, 0.3f, 0.48f, 0.7f, 1f)
        // Side wings stepping back at different heights (the Y-shaped plan)
        hGrad(410f, 640f, 452f, 800f, glass, gpos)
        hGrad(548f, 560f, 594f, 800f, glass, gpos)
        hGrad(430f, 470f, 460f, 640f, glass, gpos)
        hGrad(540f, 400f, 566f, 560f, glass, gpos)
        val tiers = listOf(800f to 66f, 600f to 52f, 450f to 40f, 330f to 29f, 230f to 20f, 160f to 12f, 118f to 7f)
        for (i in 0 until tiers.size - 1) hGrad(500f - tiers[i].second, tiers[i + 1].first, 500f + tiers[i].second, tiers[i].first, glass, gpos)
        poly(C(0xFFCFE0F4), 494f, 120f, 500f, 40f, 506f, 120f)
        for (k in -3..3) line(500f + k * 9f, 800f, 500f + k * 6f, 140f, C(0xFF1A2448).a(90), 1.2f)
        repeat(160) { val yy = r(160f, 790f); circle(500f + r(-40f, 40f) * (yy / 800f), yy, 1.2f, C(0xFFFFF4D0).a(200)) }
        hGrad(430f, 500f, 570f, 800f, intArrayOf(C(0xFFFFA070).a(70), 0))
    }
    city(); burj()
    // LED beacon
    glow(500f, 40f, 90f, C(0xFF9CF6FF).a(230))
    circle(500f, 40f, 4f, C(0xFFFFFFFF))
    poly(C(0xFF9CF6FF).a(40), 500f, 40f, 0f, 0f, 0f, 30f)
    poly(C(0xFF9CF6FF).a(40), 500f, 40f, 1000f, 0f, 1000f, 30f)

    // Fountain lake
    vGrad(0f, 800f, 1000f, 1000f, intArrayOf(C(0xFF2A2C5A), C(0xFF0C0E26)))
    reflect(800f, 100) { city(); burj() }
    for (k in 0 until 9) strokePath(C(0xFFE8F6FF).a(170), 2f) { val x = 250f + k * 62f; moveTo(x, 880f); quadTo(x + 10f, 800f - (k % 3) * 30f, x + 22f, 880f) }
    ripples(805f, 1000f, 70, C(0xFFB0C0FF).a(60))
}
