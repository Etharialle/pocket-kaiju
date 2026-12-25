package kaiju.pocket

import kotlin.math.*

private val canopy = listOf(
    "......###..........",
    "....##llg##....##..",
    "...#llgggg#..##lg#.",
    "..#lg###ggg##llgg#.",
    ".###....#ggglggg##.",
    "...######lgllg##...",
    "..#llllgglgggg####.",
    ".#llgggggnnggllllg#",
    "#ggg##ggncnng#gggg#",
    "#g##.gg#ncnn#gg##g#",
    "##..#gg####..#gg.##",
    "....#g#.......#g#..",
    "....##.........##..")
private val leaves = mapOf('#' to 0x184963,'g' to 0x19b677,'l' to 0x8be954,'n' to 0x94483b,'c' to GOLD)

fun Pixels.palm(x: Int,y: Int,z: Int,tick: Int) {
    oval(x,y,7*z,z,0x4aa069)
    for (i in 0..11) {
        val u=x+(i*i/36-1)*z
        box(u-z,y-i*z-1,4*z,z+1,0x663d4a)
        box(u,y-i*z-1,2*z,z,if (i%3==1) 0xb16744 else 0xffb866)
    }
    art(canopy,leaves,x-6*z+tick/16%2,y-19*z,z)
}

fun Pixels.furnishing(piece: Item,x: Int,y: Int,tick: Int,small: Boolean=false) {
    val z=if (small || piece.site==Site.PLAY) 1 else 2
    fun rect(dx: Int,dy: Int,w: Int,h: Int,c: Int) = box(x+dx*z,y+dy*z,w*z,h*z,c)
    fun disk(dx: Int,dy: Int,rx: Int,ry: Int,c: Int) = oval(x+dx*z,y+dy*z,rx*z,ry*z,c)
    val wood=0x834352
    val leaf=0x207b65
    val blue=0x225281
    if (!small) disk(0,0,if (z==2) 12 else 8,2,0x46996b)
    when(piece) {
        Item.HUT, Item.HOUSE -> {
            val tree=piece==Item.HOUSE
            val h=if (tree) -6 else 0
            if (tree) {
                disk(0,-17,14,10,leaf)
                disk(-8,-16,10,7,0x39ba66)
                disk(9,-18,8,7,0x77dd58)
                rect(-3,-9,7,9,wood)
                rect(0,-9,2,9,0xb8704a)
                for (i in 0..2) rect(-6,-i*2-1,5,1,GOLD)
            }
            rect(-10,h-11,21,12,wood)
            rect(-9,h-10,19,10,0xffc773)
            for (i in -2..2) rect(i*4,h-9,1,9,0xea905e)
            rect(-13,h-10,27,2,wood)
            for (i in 0..10) {
                val w=13-i
                rect(-w,h-11-i,2*w+1,1,wood)
                rect(-w+2,h-11-i,2*w-3,1,if (tree) 0x5683e4 else 0xff664e)
                rect(-w+2,h-11-i,2,1,if (tree) 0x78edff else 0xffb35c)
            }
            rect(-2,h-17,5,5,PAPER)
            rect(-1,h-16,3,3,blue)
            rect(-3,h-6,7,6,wood)
            rect(-2,h-7,5,7,INK)
            for (side in listOf(-1,1)) {
                rect(side*6-1,h-7,3,4,PAPER)
                rect(side*6,h-6,1,2,blue)
            }
            rect(-4,h,9,1,0xffeb9b)
            if (!tree) rect(7,-19,3,4,wood)
        }
        Item.POND -> {
            disk(0,-4,15,6,blue)
            disk(0,-5,15,6,0x71efea)
            disk(0,-5,13,5,0x279ec2)
            for (j in -1..1) {
                disk(j*8,-5+j%2*2,4,2,0x56d66b)
                rect(j*8-1,-8+j*2,3,3,if (j==0) PAPER else 0xff7a9d)
            }
            rect(-6+tick/10%4,-3,3,1,PAPER)
        }
        Item.FLAG -> {
            for (u in listOf(-13,13)) {
                rect(u,-18,2,18,wood)
                rect(u,-18,1,17,GOLD)
            }
            for (i in -12..12) {
                val v=-13-abs(i)/3
                rect(i,v,1,1,wood)
                val idx=(i+12)/5
                val height=5-abs((i+12)%5-2)*2
                rect(i,v+1,1,height,when(idx%3) { 0 -> CORAL; 1 -> PAPER; else -> 0x58c8ff })
            }
        }
        Item.FLOWERS -> {
            for (i in -1..1) {
                val u=i*9
                val v=if (i==0) -17 else -11
                rect(u,v,2,-v,leaf)
                disk(u-2,-4,3,2,0x289b54)
                disk(u+3,-7,3,2,leaf)
                disk(u,v,5,5,0xff9443)
                for (j in 0..7) disk(u+(cos(j*.785)*4).roundToInt(),v+(sin(j*.785)*4).roundToInt(),2,2,0xffed5b)
                disk(u,v,3,3,wood)
            }
        }
        Item.LIGHT -> {
            for (j in 0..19) {
                val w=6-j/6
                rect(-w,-j,2*w+1,1,wood)
                rect(1-w,-j,2*w-1,1,if (j/5%2==0) PAPER else CORAL)
            }
            rect(-6,-22,13,7,blue)
            rect(-4,-21,9,4,if (tick/8%3==0) PAPER else GOLD)
            for (j in 0..4) rect(j-7,-23-j,15-j*2,1,0xe5465c)
            rect(-2,-4,4,5,blue)
        }
        Item.BALL -> {
            val v=-9-abs(sin(tick*.14)*4).toInt()
            disk(0,v,9,9,INK)
            disk(0,v,8,8,CORAL)
            disk(0,v,5,8,PAPER)
            disk(1,v,3,8,0x36b5fb)
            disk(-2,v-4,3,2,GOLD)
        }
        Item.PINWHEEL -> {
            rect(-1,-19,3,19,wood)
            for (i in 0..3) {
                val angle=i*PI/2+tick*.12
                for (j in 1..10) for (k in 0..minOf(j,10-j)) {
                    rect((cos(angle)*j-sin(angle)*k).toInt(),-16+(sin(angle)*j+cos(angle)*k).toInt(),
                        2,2,when(i) {0 -> GOLD; 1 -> CORAL; 2 -> PAPER; else -> 0x6f6fff})
                }
            }
            disk(0,-16,2,2,INK)
        }
        Item.KITE -> {
            rect(-9,-24,2,24,wood)
            rect(-10,-26,4,4,GOLD)
            for (i in 0..21) {
                val v=-19+(sin((i+tick)*.3)*2).roundToInt()
                val h=if (i<16) 5-i/6 else i-13
                rect(i-7,v-h,1,h*2,if (i%6==0) PAPER else CORAL)
            }
            disk(-3,-20+(sin((4+tick)*.3)*2).roundToInt(),2,2,INK)
        }
    }
}
