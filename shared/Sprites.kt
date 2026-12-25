package kaiju.pocket

import kotlin.math.abs

// Original sprite masks. Dots are transparent.
private val adult = listOf(
    "...............................",
    "............##.....##..........",
    "...........#pp#..##pp#.........",
    "........##.#pp####ppp#.........",
    ".......#pp###########..........",
    ".......#p##hhhhhhgggg##........",
    ".......##hhgggggggggggg#.......",
    "....####hggggggggggggggg#......",
    "....#p#hgggggggggggggggg#......",
    "....##hgggGggggggg###gggg###...",
    "....#GgggGggggggg#ww##gggggg#..",
    "..###Gggggggggggg#ww##ggggggg#.",
    "..#p#Gggggggggggg#####ggg#ggg#.",
    "..#p#Ggggggggggggg###gggggggg#.",
    "...##GGggggggrrrggggggggggggg#.",
    "....#GGggggggggggggggg#######..",
    "....#sGGgggggggggggggggwbbw#...",
    "...##sGGGgggggggggbbbbbbbb#....",
    "...#p#GGgggggggggbbbbbbb##.....",
    ".###p#Ggggggggggbbbb####.......",
    "#gg###GgggggGGgggbbbbggh#......",
    "#hgggggggggggGgggh#bbg##.......",
    "#GgggggggggggGGggg#bb#.........",
    ".#GGggggggggggG###bbb#.........",
    "..#sGGggGGgggggggbbb#..........",
    "...##sssGGgggggggbbG##.........",
    ".....####Ggggggg#ggggg#........",
    "........#sGGghhh#GGhhh#........",
    ".........#############........."
)

private val hatch = listOf(
    ".......##...##......",
    "......#pp###pp#.....",
    "....##########......",
    "....#phhhggggg#.....",
    "...##hggggggggg#....",
    "..#p#gggggg##gg###..",
    "...#Gggggg#w##gggg#.",
    "...#Gggggg####gg#g#.",
    "..##Gggrrgg##ggggg#.",
    "..#p#gggggggbbbbbb#.",
    ".##p#Ggggggbbbbb##..",
    "#gg##gggggggbb##....",
    "#GgggggGgg#bbb#.....",
    ".#GGgggg##gbb#......",
    "..###GggggggG#......",
    "....#Gghh#Gghh#.....",
    ".....#########......"
)
private val mint = mapOf('#' to INK,'h' to 0xc1ffb2,'g' to 0x57f39e,'G' to 0x1bbb83,
    's' to 0x128072,'p' to 0xff915d,'b' to 0xffe69a,'r' to 0xff937b,'w' to 0xffffff)
private val honey = mapOf('#' to INK,'h' to 0xfff7b7,'g' to 0xffcf4b,'G' to 0xef803a,
    'p' to 0xff7360,'b' to 0xfff5c2,'r' to 0xff8167,'w' to 0xffffff)

private val ember = mint + mapOf('h' to 0xffcf88,'g' to 0xff7544,'G' to 0xe83442,
    's' to 0x92224b,'p' to 0xffec57,'r' to 0xdf3440,'b' to 0xffc76e)
private val surf = mint + mapOf('h' to 0xb3ffff,'g' to 0x60dcff,'G' to 0x487aff,
    's' to 0x4150b3,'p' to 0xae95ff,'r' to 0xff9fbe,'b' to 0xb0fff8)
private val voltage = mint + mapOf('h' to 0xffe2ff,'g' to 0xd687ff,'G' to 0x9951d8,
    's' to 0x58308f,'p' to 0xffea62,'r' to 0xffa4bc,'b' to 0xfff4ae)
private val fang = mint + mapOf('h' to 0xffaba4,'g' to 0xe64763,'G' to 0x9c2d52,
    's' to 0x642342,'p' to 0x242445,'r' to 0x762550,'b' to 0x474567,'w' to GOLD)

fun Pixels.rival(x: Int,y: Int) {
    art(adult,fang,x-15,y-15,flip=true)
    // Heavy brow, ivory horns and a pair of tusks distinguish Wild Fang from the party.
    art(listOf("#......","###....","#ww##..",".#www#.","..#####"),mint,x-9,y-16)
    art(listOf("....#","..###","###.."),mint,x-6,y-8)
    art(listOf("##...##","ww#.#ww","w#...#w","#.....#"),mint,x-12,y+1)
}
private val flameCrown = listOf(
    ".....#.......#..", "..#.#g#...#.#g#.", "..##gp#..##gp##.",
    ".#ggpp###ggpp#..", ".#gpphpgpphp#...", "..#GGppppGG#....")
private val gills = listOf(
    ".###.......", "..#hgg##...", "...#hggg#..", "###Gggggg#.",
    "#hhggGGgg#.", ".##GGggg#..", "..#gggg#...", ".#hgg##....", ".####......")

private val wing = listOf("###......","#ww##....","#wwww##..",".#hwwwh#.","..##whhh#",".#whhh##.","..####...")
private val horn = listOf("...#.","..#w#","..#w#",".#wh#","#whh#","#####")
private val bloom = listOf("..###..",".#rrr#.","#rrprr#","#rpppr#","#rrprr#",".#rrr#.","..###..")
private val brooch = listOf(".##.##.","#ww#pr#","#wpppr#",".#prr#.","..#r#..","...#...")
private val gem = mapOf('#' to INK,'h' to 0x83f3ff,'w' to PAPER,'p' to GOLD,'r' to 0xff577c)

fun Pixels.monster(x: Int, y: Int, baby: Boolean, flip: Boolean, size: Int = 1,
                   kind: Kaiju = Kaiju.MOCHI, pet: Resident? = null) {
    val colors = pet?.palette ?: when (kind) {
        Kaiju.MOCHI -> mint
        Kaiju.EMBER -> ember
        Kaiju.BUBBLES -> surf
        Kaiju.STATIC -> voltage
    }
    if (baby) art(hatch,pet?.palette ?: honey,x,y,size,flip)
    else art(adult,colors,x,y,size,flip)
    if (pet!=null && pet.mutation!=Mutation.NORMAL) {
        val motif = when (pet.mutation) {
            Mutation.WINGS -> wing
            Mutation.HORN -> horn
            else -> bloom
        }
        val left = if (motif===wing) 0 else if (baby) 8 else 15
        val top = if (motif===wing) (if (baby) 5 else 11) else -2
        val dx = if (flip) (if (baby) 20 else 31)-left-motif.first().length else left
        art(motif,gem,x+dx*size,y+top*size,size,flip)
    }
    if (baby) return
    fun feature(lines: List<String>,left: Int,top: Int) {
        val dx = if (flip) 31-left-lines.first().length else left
        art(lines,colors,x+dx*size,y+top*size,size,flip)
    }
    when (kind) {
        Kaiju.STATIC -> {
            feature(listOf("...######","..#pppp#.",".#ppp##..","#pppppp#.","###ppp#..","..#pp#...","..#p#...."),5,0)
            feature(listOf("#ppp#..", ".#ppp#.", "..#ppp#"),6,12)
        }
        Kaiju.EMBER -> {
            feature(flameCrown,7,-1)
            feature(listOf("##...","..###"),15,8)
        }
        Kaiju.BUBBLES -> {
            feature(gills,0,8)
            feature(listOf("..##..",".#hh#.","#hggg#","#gggg#",".#GG#.","..##.."),22,0)
        }
        else -> Unit
    }
    if (pet!=null) art(brooch,gem,x+(if (flip) 15 else 9)*size,y+16*size,size,flip)
}

private val fireIcon = listOf(
    "......##....",".....#ww#...","....#woo#...",".#..#wooo#..",
    "#o##woooo#..","#oooooyoo##.","#roooyyooro#","#rooywwyoor#",
    ".#roywwyor#.",".#royyyyrr#.","..#rroorr#..","...######...")
fun Pixels.flameIcon(x: Int, y: Int, scale: Int = 1) {
    art(fireIcon,mapOf('#' to INK,'w' to PAPER,'o' to 0xff8534,'r' to 0xe74540,'y' to GOLD),x,y,scale)
}

private val heart = listOf(
    "..###...###..",
    ".#hhh#.#rrr#.",
    "#hwwrr#rrrrr#",
    "#hwrrrrrrrrr#",
    "#rrrrrrrrrrr#",
    "#rrrrrrrrrrs#",
    ".#rrrrrrrrs#.",
    "..#rrrrrrs#..",
    "...#rrrrs#...",
    "....#rrs#....",
    ".....#s#.....",
    "......#......"
)
private val full = mapOf('#' to INK,'h' to 0xffa5a3,'r' to 0xff5472,'s' to 0xcc315c,'w' to 0xfff2ed)
private val empty = mapOf('#' to INK,'h' to 0x555376,'r' to 0x3f3d62,'s' to 0x32304a,'w' to 0x555376)
fun Pixels.heart(x: Int, y: Int, lit: Boolean = true) = art(heart, if (lit) full else empty, x, y)

private val tank = listOf(
    ".......#########.......",
    "......#bbbbbbbbb#......",
    "......#s#s#s#s#s#......",
    ".....#############.....",
    "....#hrrrrrrrrrrrd#....",
    "....#rdd#######ddd#....",
    "....#rd#hrrrrrr#dr#....",
    "#####rd#rrdddrr#dr#####",
    "#www####rrd#drr####www#",
    "#sss####rrdddrr####sss#",
    "#####rd#rrrrrrr#dr#####",
    "....#rd#ddddddd#dr#....",
    "....#rdd#######ddr#....",
    "....#wwrrrrrrrrrww#....",
    ".....#############.....",
    "......#b#b#b#b#b#......",
    "......#sssssssss#......",
    ".......#########......."
)
private val armor = mapOf('#' to INK,'r' to 0xff495f,'d' to 0x981f51,'s' to 0x474060,
    'b' to 0x8984a4,'h' to 0xffae89,'w' to 0xffe4ad)
fun Pixels.tank(x: Int, y: Int, vertical: Boolean) {
    oval(x, y+6, 12, 6, 0x202043)
    for ((j,line) in tank.withIndex()) for ((i,ch) in line.withIndex()) {
        val c = armor[ch] ?: continue
        if (vertical) dot(x+j-9, y+i-11, c) else dot(x+i-11,y+j-9,c)
    }
}

fun Pixels.tower(x: Int, ground: Int, seed: Int, gold: Boolean) {
    val w = if (gold) 20 else 16 + seed % 3 * 2
    val h = if (gold) 28 else 19 + 3 * (seed % 4)
    val left = x - w / 2
    val y = ground - h
    val edge = if (gold) 0x9f5048 else 0x353464
    val wall = if (gold) 0xdb753c else when(seed % 3) {
        0 -> 0x5f70b1
        1 -> 0x7865a8
        else -> 0x476794
    }
    val top = if (gold) 0xffcf55 else mix(wall, 0xefe1ff, 0.38f)
    val light = if (gold) 0xfff9bc else if (seed % 2 == 0) 0x7cf3ff else 0xffcb82
    box(left-1, ground-4,w+5,6,0x292544)
    panel(left-1,y-1,w+2,h+2,INK,1)
    box(left,y+3,w,h-3,wall)
    box(left+1,y+5,1,h-5,top)
    box(left+w-5,y+2,5,h-2,edge)
    box(left,y+4,w,2,edge)
    box(left,y,w,4,top)
    box(left+1,y,w-2,1,if (gold) 0xfff39a else 0xc8c7f3)
    box(left+3,y-2,7,5,edge)
    box(left+3,y-2,7,3,top)
    box(left+4,y-2,5,1,light)
    for (row in 0 until (h-6)/4) {
        val yy = y+7+row*4
        for (col in 0 until (w-6)/4) {
            val lit = gold || (seed+row*7+col*11+col*row) % 5 < 2
            box(left+3+col*4, yy, 3, 2, if (lit) light else 0x30345c)
            if (lit) box(left+3+col*4, yy+2, 3, 1, if (gold) 0xe89348 else edge)
        }
        box(left+w-3,yy,2,2,if (gold) 0xffcb54 else 0x615583)
    }
    box(left+5,ground-3,5,3,edge)
    if (gold) {
        box(left-1,y+3,w+2,2,0xffa42b)
        box(left-1,ground-1,w+2,1,GOLD)
    }
}

fun Pixels.park(x: Int, y: Int, seed: Int) {
    panel(x-13,y-13,26,26,0x294853,3)
    panel(x-12,y-12,24,23,0x35746c,3)
    for (i in 0..7) box(x+(i*5+seed)%20-10,y+(i*7+seed)%18-9,2,1,0x56bd8d)
    fun tree(a: Int, b: Int) {
        oval(a,b,6,3,0x244055)
        box(a-1,b-6,3,6,0x563656)
        oval(a,b-8,6,7,0x13273e)
        oval(a,b-8,5,6,0x157364)
        oval(a-1,b-10,4,4,0x37bb81)
        box(a-2,b-13,3,2,0x81e39e)
        box(a-4,b-11,2,2,0x81e39e)
    }
    tree(x-5,y+1)
    tree(x+5,y+8)
    box(x-8,y+7,3,1,0xffbd81)
    dot(x-7,y+6,PAPER)
}

fun Pixels.road(x: Int, y: Int, seed: Int, type: Char) {
    val base = if (seed % 2 == 0) 0x444767 else 0x414461
    box(x,y,32,32,0x282941)
    box(x+1,y+1,31,31,base)
    box(x+2,y+1,29,1,0x515676)
    for (i in 0..3) {
        val a = (seed + 7 * i) % 24
        box(x+2+a,y+3+(a*7)%25,2,1,0x353856)
    }
    if (type == ':') {
        for (i in 0..8) {
            val a = (seed + 7 * i) % 19
            val b = (seed + 3 * i) % 14
            box(x+4+a,y+10+b,5,4,0x242744)
            box(x+4+a,y+9+b,4,2,0x827997)
        }
    } else if (type == '.') {
        if (seed % 5 == 1) {
            panel(x+21,y+21,6,6,0x30324c,1)
            for (i in 0..1) box(x+22,y+22+2*i,4,1,0x535475)
        }
        if (seed % 4 == 0) for (i in 0..4) box(x+7+i*4,y+3,2,4,0x81809a)
    }
}

fun Pixels.water(x: Int, y: Int, a: Pos, city: City, tick: Int, bridge: Boolean) {
    val seed = a.index * 13
    box(x,y,32,32,0x1466a1)
    for (i in 0..7) {
        val dx = (seed + i*7 + tick/4) % 26
        val dy = (i*13 + seed) % 32
        val c = when ((i+seed+tick/9) % 5) {
            0 -> 0x5ee8ed
            1 -> 0x104f8c
            else -> 0x238cc0
        }
        box(x+dx,y+dy,5,1,c)
        box(x+dx+2,y+dy+1,4,1,c)
    }
    for (d in Dir.entries) {
        val p = a + d
        if (!p.inside || city[p] in "~=") continue
        val horizontal = d.dy != 0
        val l = x + if (d == Dir.RIGHT) 29 else 0
        val t = y + if (d == Dir.DOWN) 29 else 0
        box(l,t,if (horizontal) 32 else 3,if (horizontal) 3 else 32,0x212745)
        box(l+abs(d.dx),t+abs(d.dy),if (horizontal) 32 else 1,if (horizontal) 1 else 32,0x8b8aad)
        box(l+d.dx*(-2),t+d.dy*(-2),if (horizontal) 32 else 2,if (horizontal) 2 else 32,0x24a5c8)
    }
    if (bridge) {
        val across = city[a + Dir.UP] in "~=" || city[a + Dir.DOWN] in "~="
        fun plank(i: Int, j: Int, w: Int, h: Int, c: Int) {
            if (across) box(x+i,y+j,w,h,c) else box(x+j,y+i,h,w,c)
        }
        plank(0,4,32,25,INK)
        for (i in 0..7) {
            plank(i*4,6,3,20,0xce8149)
            plank(i*4,6,1,18,0xffbe64)
        }
        for (j in listOf(5,24)) {
            plank(0,j,32,3,0x7f4441)
            plank(0,j,32,1,GOLD)
        }
    }
}
