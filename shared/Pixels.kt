package kaiju.pocket

import kotlin.math.*

const val WIDTH = 288
const val TILE = 32
const val BOARD_X = 16
const val INK = 0x0c1029
const val PAPER = 0xfff4d6
const val GREY = 0xbab9dc
const val GREEN = 0x70ffb5
const val GOLD = 0xffcd60
const val CORAL = 0xff707e

fun mix(a: Int, b: Int, t: Float): Int {
    fun channel(shift: Int): Int {
        val c = a shr shift and 255
        return c + (((b shr shift and 255) - c) * t).roundToInt()
    }
    return channel(16) shl 16 or (channel(8) shl 8) or channel(0)
}

// A tiny integer-pixel drawing surface. Both ports display this ARGB buffer unfiltered.
class Pixels(val width: Int, val height: Int) {
    val data = IntArray(width * height)
    fun box(x: Int, y: Int, w: Int, h: Int, c: Int) {
        val l = x.coerceAtLeast(0)
        val r = (x + w).coerceAtMost(width)
        if (l >= r) return
        val color = c or -0x1000000
        for (j in max(0, y) until min(height, y + h)) {
            val i = j * width
            data.fill(color, i + l, i + r)
        }
    }

    fun dot(x: Int, y: Int, c: Int) {
        if (x in 0 until width && y in 0 until height) data[y * width + x] = c or -0x1000000
    }

    fun panel(x: Int, y: Int, w: Int, h: Int, c: Int, cut: Int = 2) {
        box(x + cut, y, w - cut * 2, h, c)
        box(x, y + cut, w, h - cut * 2, c)
        if (cut >= 3) box(x + 1, y + 1, w - 2, h - 2, c)
    }

    fun oval(x: Int, y: Int, rx: Int, ry: Int, c: Int) {
        for (i in -ry..ry) {
            val w = (rx * sqrt(1.0 - i.toDouble() * i / (ry * ry))).roundToInt()
            box(x - w, y + i, 2 * w + 1, 1, c)
        }
    }

    fun shade() {
        for (i in data.indices) data[i] = ((data[i] and 0xfcfcfc) ushr 2) + 0x080b21 or -0x1000000
    }

    fun art(lines: List<String>, palette: Map<Char, Int>, x: Int, y: Int,
            size: Int = 1, flip: Boolean = false) {
        for ((j, line) in lines.withIndex()) for ((i, key) in line.withIndex()) {
            val c = palette[key] ?: continue
            val dx = if (flip) lines[0].length - i - 1 else i
            box(x + dx * size, y + j * size, size, size, c)
        }
    }

    fun text(s: String, x: Int, y: Int, color: Int, scale: Int = 1, center: Boolean = false,
             shadow: Int? = null) {
        val left = if (center) x - measure(s, scale) / 2 else x
        if (shadow != null) text(s, left, y + scale, shadow, scale)
        var cursor = left
        for (ch in s.uppercase()) {
            val rows = font[ch] ?: font.getValue(' ')
            for ((j, bits) in rows.withIndex()) for (i in 0..4) {
                if (bits and (16 shr i) != 0) box(cursor + i * scale, y + j * scale, scale, scale, color)
            }
            cursor += advance(ch) * scale
        }
    }

    // Medium weight for action labels on narrow phones.
    fun label(s: String, x: Int, y: Int, color: Int) {
        var cursor = x
        for (ch in s.uppercase()) {
            val rows = font[ch] ?: font.getValue(' ')
            for (j in rows.indices) for (i in 0..4) {
                if (rows[j] and (16 shr i) == 0) continue
                val u = i * 7 / 5
                val v = j * 10 / 7
                box(cursor+u,y+v,(i+1)*7/5-u,(j+1)*10/7-v,color)
            }
            cursor += 9
        }
    }
}

private fun advance(c: Char) = when(c) {
    ' ' -> 4
    '!', '.', ':', '\'', ',' -> 3
    else -> 6
}
fun measure(s: String, z: Int = 1) = (s.sumOf { advance(it) } - 1) * z

// Seven five-bit rows per glyph.
private val font = mapOf(
    'A' to listOf(14,17,17,31,17,17,17), 'B' to listOf(30,17,17,30,17,17,30),
    'C' to listOf(15,16,16,16,16,16,15), 'D' to listOf(30,17,17,17,17,17,30),
    'E' to listOf(31,16,16,30,16,16,31), 'F' to listOf(31,16,16,30,16,16,16),
    'G' to listOf(15,16,16,23,17,17,15), 'H' to listOf(17,17,17,31,17,17,17),
    'I' to listOf(31,4,4,4,4,4,31), 'J' to listOf(7,2,2,2,2,18,12),
    'K' to listOf(17,18,20,24,20,18,17), 'L' to listOf(16,16,16,16,16,16,31),
    'M' to listOf(17,27,21,21,17,17,17), 'N' to listOf(17,25,25,21,19,19,17),
    'O' to listOf(14,17,17,17,17,17,14), 'P' to listOf(30,17,17,30,16,16,16),
    'Q' to listOf(14,17,17,17,21,18,13), 'R' to listOf(30,17,17,30,20,18,17),
    'S' to listOf(15,16,16,14,1,1,30), 'T' to listOf(31,4,4,4,4,4,4),
    'U' to listOf(17,17,17,17,17,17,14), 'V' to listOf(17,17,17,17,17,10,4),
    'W' to listOf(17,17,17,21,21,21,10), 'X' to listOf(17,17,10,4,10,17,17),
    'Y' to listOf(17,17,10,4,4,4,4), 'Z' to listOf(31,1,2,4,8,16,31),
    '0' to listOf(14,17,19,21,25,17,14), '1' to listOf(4,12,4,4,4,4,14),
    '2' to listOf(30,1,1,14,16,16,31), '3' to listOf(30,1,1,14,1,1,30),
    '4' to listOf(2,6,10,18,31,2,2), '5' to listOf(31,16,16,30,1,1,30),
    '6' to listOf(14,16,16,30,17,17,14), '7' to listOf(31,1,2,4,8,8,8),
    '8' to listOf(14,17,17,14,17,17,14), '9' to listOf(14,17,17,15,1,1,14),
    '?' to listOf(14,17,1,2,4,0,4), '!' to listOf(16,16,16,16,16,0,16),
    ':' to listOf(0,0,16,0,0,16,0), '.' to listOf(0,0,0,0,0,0,16),
    ',' to listOf(0,0,0,0,0,16,16), '\'' to listOf(16,16,0,0,0,0,0),
    '/' to listOf(1,1,2,4,8,16,16), '-' to listOf(0,0,0,31,0,0,0),
    '+' to listOf(0,4,4,31,4,4,0), ' ' to emptyList()
)
