package com.example.puzzlemaster.data.art

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/** Colour from an 0xAARRGGBB literal. */
internal fun C(hex: Long): Int = hex.toInt()

/** Same colour with a new alpha (0-255). */
internal fun Int.a(alpha: Int): Int = (this and 0x00FFFFFF) or (alpha.coerceIn(0, 255) shl 24)

/** Linear mix of two colours. */
internal fun mix(c1: Int, c2: Int, t: Float): Int {
    fun ch(c: Int, s: Int) = (c shr s) and 0xFF
    fun m(s: Int) = (ch(c1, s) + (ch(c2, s) - ch(c1, s)) * t).toInt().coerceIn(0, 255)
    return (m(24) shl 24) or (m(16) shl 16) or (m(8) shl 8) or m(0)
}

/**
 * Drawing toolkit for the puzzle scenes. Every scene draws in a fixed 1000 x 1000 coordinate
 * space (the canvas is scaled to the bitmap size before drawing). [seed] makes the random
 * texture (stars, leaves, speckle) identical every time a scene is drawn.
 */
internal class Art(val c: Canvas, seed: Int) {
    val rnd = Random(seed)
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    fun r(a: Float, b: Float): Float = a + rnd.nextFloat() * (b - a)
    fun chance(x: Float): Boolean = rnd.nextFloat() < x
    fun pick(vararg colors: Int): Int = colors[rnd.nextInt(colors.size)]

    private fun fill(color: Int): Paint {
        p.reset()
        p.isAntiAlias = true
        p.style = Paint.Style.FILL
        p.color = color
        return p
    }

    private fun stroke(color: Int, width: Float): Paint {
        fill(color)
        p.style = Paint.Style.STROKE
        p.strokeWidth = width
        p.strokeCap = Paint.Cap.ROUND
        p.strokeJoin = Paint.Join.ROUND
        return p
    }

    // ---------- Basic shapes ----------

    fun rect(l: Float, t: Float, r: Float, b: Float, color: Int) = c.drawRect(l, t, r, b, fill(color))
    fun circle(x: Float, y: Float, rad: Float, color: Int) = c.drawCircle(x, y, rad, fill(color))
    fun oval(l: Float, t: Float, r: Float, b: Float, color: Int) = c.drawOval(RectF(l, t, r, b), fill(color))
    fun ovalC(x: Float, y: Float, rx: Float, ry: Float, color: Int) = oval(x - rx, y - ry, x + rx, y + ry, color)
    fun line(x1: Float, y1: Float, x2: Float, y2: Float, color: Int, width: Float) =
        c.drawLine(x1, y1, x2, y2, stroke(color, width))

    fun poly(color: Int, vararg pts: Float) = c.drawPath(polyPath(*pts), fill(color))

    fun polyPath(vararg pts: Float): Path = Path().apply {
        moveTo(pts[0], pts[1])
        var i = 2
        while (i < pts.size) {
            lineTo(pts[i], pts[i + 1]); i += 2
        }
        close()
    }

    fun path(color: Int, build: Path.() -> Unit) = c.drawPath(Path().apply(build), fill(color))
    fun fillPath(path: Path, color: Int) = c.drawPath(path, fill(color))
    fun strokePath(path: Path, color: Int, width: Float) = c.drawPath(path, stroke(color, width))
    fun strokePath(color: Int, width: Float, build: Path.() -> Unit) = strokePath(Path().apply(build), color, width)

    fun arcStroke(cx: Float, cy: Float, rx: Float, ry: Float, start: Float, sweep: Float, color: Int, width: Float) =
        c.drawArc(RectF(cx - rx, cy - ry, cx + rx, cy + ry), start, sweep, false, stroke(color, width))

    // ---------- Gradients ----------

    fun vGrad(l: Float, t: Float, r: Float, b: Float, colors: IntArray, pos: FloatArray? = null) {
        val pp = fill(0xFF000000.toInt())
        pp.shader = LinearGradient(0f, t, 0f, b, colors, pos, Shader.TileMode.CLAMP)
        c.drawRect(l, t, r, b, pp)
    }

    fun hGrad(l: Float, t: Float, r: Float, b: Float, colors: IntArray, pos: FloatArray? = null) {
        val pp = fill(0xFF000000.toInt())
        pp.shader = LinearGradient(l, 0f, r, 0f, colors, pos, Shader.TileMode.CLAMP)
        c.drawRect(l, t, r, b, pp)
    }

    /** Fills [path] with a linear gradient from (x0,y0) to (x1,y1). */
    fun gradPath(path: Path, x0: Float, y0: Float, x1: Float, y1: Float, colors: IntArray, pos: FloatArray? = null) {
        val pp = fill(0xFF000000.toInt())
        pp.shader = LinearGradient(x0, y0, x1, y1, colors, pos, Shader.TileMode.CLAMP)
        c.drawPath(path, pp)
    }

    fun sky(bottom: Float, colors: IntArray, pos: FloatArray? = null) = vGrad(0f, 0f, 1000f, bottom, colors, pos)

    /** Soft radial glow fading from [color] to transparent. */
    fun glow(x: Float, y: Float, rad: Float, color: Int, mid: Float = 0.35f) {
        val pp = fill(0xFF000000.toInt())
        pp.shader = RadialGradient(
            x, y, rad,
            intArrayOf(color, color.a(((color ushr 24) * 0.45f).toInt()), color.a(0)),
            floatArrayOf(0f, mid, 1f), Shader.TileMode.CLAMP
        )
        c.drawCircle(x, y, rad, pp)
    }

    /** Darkened edges, like a camera lens. */
    fun vignette(strength: Int = 110) {
        val pp = fill(0xFF000000.toInt())
        pp.shader = RadialGradient(
            500f, 500f, 760f,
            intArrayOf(0, C(0xFF000000).a(strength / 4), C(0xFF000000).a(strength)),
            floatArrayOf(0.55f, 0.8f, 1f), Shader.TileMode.CLAMP
        )
        c.drawRect(0f, 0f, 1000f, 1000f, pp)
    }

    // ---------- Canvas state helpers ----------

    fun clipped(path: Path, block: () -> Unit) {
        c.save(); c.clipPath(path); block(); c.restore()
    }

    fun clippedRect(l: Float, t: Float, r: Float, b: Float, block: () -> Unit) {
        c.save(); c.clipRect(l, t, r, b); block(); c.restore()
    }

    fun layer(alpha: Int, block: () -> Unit) {
        c.saveLayerAlpha(0f, 0f, 1000f, 1000f, alpha); block(); c.restore()
    }

    fun rotated(deg: Float, px: Float, py: Float, block: () -> Unit) {
        c.save(); c.rotate(deg, px, py); block(); c.restore()
    }

    /** Draws [block] mirrored about the horizontal line y = [axis], only below it (water reflection). */
    fun reflect(axis: Float, alpha: Int, bottom: Float = 1000f, block: () -> Unit) {
        c.saveLayerAlpha(0f, axis, 1000f, bottom, alpha)
        c.clipRect(0f, axis, 1000f, bottom)
        c.scale(1f, -1f, 0f, axis)
        block()
        c.restore()
    }

    // ---------- Texture & nature helpers ----------

    fun stars(count: Int, maxY: Float, color: Int = C(0xFFFFFFFF)) {
        repeat(count) {
            val x = r(0f, 1000f)
            val y = r(0f, maxY)
            val s = if (chance(0.08f)) r(1.8f, 2.8f) else r(0.6f, 1.5f)
            circle(x, y, s, color.a((r(0.35f, 1f) * 255 * (1f - y / maxY * 0.6f)).toInt()))
            if (s > 2f) glow(x, y, s * 5f, color.a(90))
        }
    }

    /** Random speckle inside a rectangle, for sand, stone and grass texture. */
    fun speckle(l: Float, t: Float, r: Float, b: Float, count: Int, size: Float, vararg colors: Int) {
        repeat(count) { circle(r(l, r), r(t, b), r(size * 0.4f, size), pick(*colors)) }
    }

    /** Horizontal shimmer lines on water, wider and more spaced towards the viewer. */
    fun ripples(top: Float, bottom: Float, count: Int, color: Int, xMin: Float = 0f, xMax: Float = 1000f) {
        repeat(count) {
            val y = r(top, bottom)
            val depth = (y - top) / (bottom - top)
            val len = 10f + depth * 70f * r(0.4f, 1f)
            val x = r(xMin, xMax)
            line(x - len / 2, y, x + len / 2, y, color, 1f + depth * 2.5f)
        }
    }

    fun cloud(x: Float, y: Float, size: Float, color: Int, shade: Int = color) {
        // Flat-bottomed cumulus: overlapping puffs, darker underside
        for (i in 0 until 7) {
            val px = x + (i - 3) * size * 0.32f + r(-0.08f, 0.08f) * size
            val rad = size * (0.32f + 0.22f * (1f - kotlin.math.abs(i - 3) / 3f)) * r(0.85f, 1.1f)
            val py = y - rad * 0.4f
            circle(px, py + rad * 0.12f, rad, shade)
            circle(px - rad * 0.08f, py, rad * 0.95f, color)
        }
    }

    /** Long thin sunset cloud streak with a lit underside. */
    fun streakCloud(x: Float, y: Float, len: Float, thick: Float, color: Int, lit: Int) {
        ovalC(x, y, len / 2, thick, color)
        ovalC(x + len * 0.06f, y + thick * 0.45f, len * 0.42f, thick * 0.45f, lit)
    }

    /**
     * Mountain ridge across the full width: heights interpolate through [ys] (evenly spaced
     * control points) plus random jaggedness. Closed down to [base].
     */
    fun ridge(ys: FloatArray, jag: Float, base: Float = 1000f, segments: Int = 80): Path {
        val path = Path()
        path.moveTo(0f, base)
        var drift = 0f
        for (i in 0..segments) {
            val x = i * 1000f / segments
            val t = i.toFloat() / segments * (ys.size - 1)
            val k = t.toInt().coerceAtMost(ys.size - 2)
            val y = ys[k] + (ys[k + 1] - ys[k]) * (t - k)
            drift = (drift + r(-jag, jag)) * 0.6f
            path.lineTo(x, y + drift)
        }
        path.lineTo(1000f, base)
        path.close()
        return path
    }

    /** Catmull-Rom spline through [pts], sampled [perSegment] times between points. */
    fun spline(pts: List<PointF>, perSegment: Int = 12): List<PointF> {
        val out = mutableListOf<PointF>()
        for (i in 0 until pts.size - 1) {
            val p0 = pts[maxOf(i - 1, 0)]
            val p1 = pts[i]
            val p2 = pts[i + 1]
            val p3 = pts[minOf(i + 2, pts.size - 1)]
            for (s in 0 until perSegment) {
                val t = s.toFloat() / perSegment
                val t2 = t * t
                val t3 = t2 * t
                fun cr(a: Float, b: Float, cc: Float, d: Float) =
                    0.5f * (2 * b + (-a + cc) * t + (2 * a - 5 * b + 4 * cc - d) * t2 + (-a + 3 * b - 3 * cc + d) * t3)
                out.add(PointF(cr(p0.x, p1.x, p2.x, p3.x), cr(p0.y, p1.y, p2.y, p3.y)))
            }
        }
        out.add(pts.last())
        return out
    }

    /** Pointed evergreen tree. */
    fun conifer(x: Float, base: Float, h: Float, color: Int, light: Int = color, snow: Boolean = false) {
        val w = h * 0.36f
        line(x, base, x, base - h * 0.15f, C(0xFF3A2A1E), h * 0.05f)
        val tiers = 4
        for (i in 0 until tiers) {
            val tb = base - h * 0.1f - i * h * 0.2f
            val tw = w * (1f - i * 0.2f)
            val tt = tb - h * 0.38f
            poly(color, x - tw, tb, x, tt, x + tw, tb)
            poly(light, x - tw * 0.1f, tb - 2f, x, tt, x - tw * 0.85f, tb - 2f)
            if (snow) poly(C(0xFFEFF6FF).a(220), x - tw * 0.7f, tb - h * 0.04f, x, tt + 2f, x + tw * 0.2f, tb - h * 0.12f)
        }
    }

    /** Round cluster of small leaves/blossoms. */
    fun foliage(x: Float, y: Float, rad: Float, count: Int, leaf: Float, vararg colors: Int) {
        repeat(count) {
            val ang = r(0f, (2 * PI).toFloat())
            val d = rad * kotlin.math.sqrt(rnd.nextFloat())
            circle(x + cos(ang) * d, y + sin(ang) * d * 0.85f, r(leaf * 0.5f, leaf), pick(*colors))
        }
    }

    /** Silhouette camel facing left, standing on y = [base], body size [s]. */
    fun camel(x: Float, base: Float, s: Float, color: Int) {
        val legTop = base - s * 0.9f
        for (dx in floatArrayOf(-0.45f, -0.3f, 0.35f, 0.5f)) line(x + dx * s, legTop, x + dx * s * 1.05f, base, color, s * 0.09f)
        ovalC(x, legTop - s * 0.12f, s * 0.62f, s * 0.26f, color)
        ovalC(x + s * 0.05f, legTop - s * 0.38f, s * 0.28f, s * 0.24f, color) // hump
        strokePath(color, s * 0.13f) {
            moveTo(x - s * 0.5f, legTop - s * 0.2f)
            quadTo(x - s * 0.85f, legTop - s * 0.1f, x - s * 0.9f, legTop - s * 0.55f)
        }
        ovalC(x - s * 1.0f, legTop - s * 0.6f, s * 0.16f, s * 0.08f, color)
    }

    /** Curved sun-glitter path on water below a light source at [x]. */
    fun glitter(x: Float, top: Float, bottom: Float, color: Int, spread: Float = 160f, count: Int = 140) {
        repeat(count) {
            val y = r(top, bottom)
            val depth = (y - top) / (bottom - top)
            val half = 12f + spread * depth
            val cx = x + r(-half, half)
            val len = 6f + 40f * depth * r(0.3f, 1f)
            line(cx - len / 2, y, cx + len / 2, y, color.a((r(0.4f, 1f) * (color ushr 24)).toInt()), 1.2f + depth * 2f)
        }
    }

    fun dist(x1: Float, y1: Float, x2: Float, y2: Float) = hypot(x2 - x1, y2 - y1)
}
