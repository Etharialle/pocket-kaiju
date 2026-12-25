package kaiju.pocket

import kotlin.math.*

// Hand-lettered title. The slant and layered edges are applied after scaling.
private val letters = mapOf(
    'P' to listOf(126,127,99,99,127,126,96,96,96),
    'O' to listOf(62,127,99,99,99,99,99,127,62),
    'C' to listOf(62,127,99,96,96,96,99,127,62),
    'K' to listOf(99,99,102,108,120,124,110,103,99),
    'E' to listOf(127,127,96,96,124,96,96,127,127),
    'T' to listOf(126,126,24,24,24,24,24,24,24),
    'A' to listOf(28,62,119,99,99,127,127,99,99),
    'I' to listOf(60,60,24,24,24,24,24,60,60),
    'J' to listOf(31,31,6,6,6,6,102,126,60),
    'U' to listOf(99,99,99,99,99,99,99,127,62)
)

private fun Pixels.logo(y: Int) {
    for (layer in 0..2) {
        var left = 19
        for ((n,ch) in "POCKET KAIJU".withIndex()) {
            if (ch == ' ') { left += 8; continue }
            val green = n > 6
            val offset = if (ch == 'I') -3 else 0
            for ((j,bits) in letters.getValue(ch).withIndex()) {
                for (i in 0..6) if (bits and (64 shr i) != 0) {
                    val x = left + i*3 + (8-j)/2 + offset
                    val top = y + j*3
                    when (layer) {
                        0 -> box(x-2,top-2,7,12,INK)
                        1 -> box(x-1,top+3,4,4,if (green) 0x036366 else 0xa83f4d)
                        else -> {
                            val c = if (green) when {
                                j >= 7 -> 0x20c989
                                j >= 4 -> 0x46e99b
                                else -> 0x7bffaf
                            } else when {
                                j >= 7 -> 0xffa24d
                                j >= 4 -> 0xffda79
                                else -> 0xfff1b2
                            }
                            box(x,top,3,3,c)
                            if (j == 0) box(x,top,3,1,0xfffeed)
                        }
                    }
                }
            }
            left += when(ch) { 'I' -> 15; 'T' -> 19; 'J' -> 21; else -> 23 }
        }
    }
}

fun Pixels.twinkle(x: Int, y: Int, color: Int) {
    box(x-2,y,5,1,color)
    box(x,y-2,1,5,color)
    dot(x,y,0xffffff)
}

fun Pixels.sky(h: Int, tick: Int, level: Int) {
    val hi = listOf(0x211946,0x101e48,0x2b163a)[level]
    val mid = listOf(0x734395,0x217eab,0xb0416d)[level]
    val low = listOf(0xff896c,0x88f5d7,0xffb868)[level]
    for (j in 0 until h) {
        val t = j.toFloat()/h
        box(0,j,WIDTH,1,if (t < 0.55f) mix(hi,mid,t/0.55f) else mix(mid,low,(t-.55f)/.45f))
    }
    val sunY = h*43/100
    oval(244,sunY,22,22,mix(mid,low,.38f))
    oval(244,sunY,19,19,0xffa274)
    oval(244,sunY-2,18,17,0xffd28a)
    oval(244,sunY-4,16,14,0xffe69e)
    for (i in 0..37) {
        val x = (19 + 107*i + i*i*3) % WIDTH
        val y = (17*i+i*i*3+4) % (h*2/3)
        if (abs(x-244) < 21 && abs(y-sunY)<21) continue
        val bright = ((i*7+tick/4)%21 < 5)
        if (bright && i % 4 == 1) twinkle(x,y,0xffdfaf)
        else dot(x,y,if (bright) PAPER else 0xc595ca)
    }
    for (i in 0..6) {
        val x = ((i*61 + tick/17) % 345)-40
        val y = h*5/9 + i*13 % 17 - 9
        val c = mix(mid,low,.42f)
        box(x,y,43,2,c)
        box(x+6,y-2,24,3,c)
        box(x+10,y-4,10,2,c)
        box(x-9,y+4,26,1,c)
    }
    for (layer in 0..2) {
        var x = -5
        var i = 0
        while (x < WIDTH) {
            val seed = 7*i*i+31*i+7*layer+level*11
            val w = 6+seed%9
            val high = if (x < 32 || x > 246) 15 else 0
            val y = h-3-(seed*3 % 19)-high+layer*3
            val c = when(layer) { 0 -> mix(mid,INK,.33f); 1 -> 0x302556; else -> 0x181832 }
            box(x,y,w,h-y,c)
            if (seed % 3 == 0) {
                box(x+2,y-3,w/2,4,c)
                box(x+4,y-9,1,7,c)
                dot(x+4,y-9,if ((tick/11+i)%2 == 0) CORAL else 0xbe4c81)
            }
            if (layer > 0) for (j in y+2 until h step 4) for (k in x+2 until x+w-2 step 4) {
                if ((k+j*3+seed) % 7 < 3) box(k,j,2,2,when ((k+j+layer)%4) {
                    1 -> 0xffb96e
                    2 -> 0xdf6b9e
                    else -> 0x7464a2
                })
            }
            x += w+1
            i++
        }
    }
    box(0,h-2,WIDTH,2,0x181832)
    logo(h/2 - 20)
    twinkle(12,h/2-10,0xffefa5)
    twinkle(274,h/2+1,0xffefa5)
}
