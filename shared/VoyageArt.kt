package kaiju.pocket

private val iron = listOf(
    ".....##.......##.....",
    ".....#g#######g#.....",
    "...###swwwwwwws###...",
    "..#bs#swbbbbbbs#sb#..",
    ".#ww#b#########b#ww#.",
    ".#bb#s#prrrrpp#s#bb#.",
    "..###s#########s###..",
    ".#ww##bwwwwwwwb##ww#.",
    "#gggb##sbbbbbbs#bggg#",
    "#bbbs#ww#####ww#sbbb#",
    "#ssbs#bb#ryr#bb#sbss#",
    "#wwwb#ss#rrr#ss#bwww#",
    "#b#bb####bbb####bb#b#",
    "#b#bs##ww###ww##sb#b#",
    ".###.#bbb#.#bbb#.###.",
    ".....#sss#.#sss#.....",
    "....#wwwb#.#bwww#....",
    "...#bbbbbs#sbbbbb#...",
    "...#######.#######..."
)
private val chopper = listOf(
    "..........##..............",
    ".#########yy#########.....",
    "..........##...........#..",
    ".......###gg##........#r#.",
    ".....##wwwwwbb#.......#s#.",
    "....#cc#bbbbbbb##....#gb#.",
    "...#wwc#b######bb####bbb#.",
    "..#ccc#bb#rr#r#bbbbbsss#..",
    ".#bbbbbbbs#####ss#######..",
    ".#ggbssssssssss##.........",
    "..####b#####b##...........",
    "......#b#..#b#............",
    "....###########..........."
)
private val steel = mapOf('#' to INK,'w' to 0xfaf2ec,'b' to 0xa4b0db,'s' to 0x555480,
    'g' to 0xfca34f,'p' to 0xffbacc,'r' to 0xff2752,'y' to GOLD,'c' to 0x5eeaff)

fun Pixels.enemy(kind: Enemy,x: Int,y: Int,tick: Int) {
    oval(x,y+9,12,3,INK)
    when(kind) {
        Enemy.MECH -> {
            art(iron,steel,x-10,y-10)
            if (tick%16<6) box(x-1,y,3,1,GOLD)
        }
        Enemy.GUNSHIP -> {
            val dy = tick/5%2
            art(chopper,steel,x-13,y-7-dy)
            if (tick%2==0) box(x-14,y-6-dy,23,1,0xa0b5d6)
        }
        Enemy.RIVAL -> rival(x,y)
    }
}

fun Pixels.outfit(style: Style,x: Int,y: Int,flip: Boolean,scale: Int=1) {
    val dx = if (flip) -3 else 3
    fun r(u: Int,v: Int,w: Int,h: Int,c: Int) {
        box(x+(u+dx)*scale,y+v*scale,w*scale,h*scale,c)
    }
    when(style) {
        Style.PLAIN -> Unit
        Style.BAND -> {
            r(-10,3,16,4,INK)
            r(-9,3,14,3,0xf34259)
            r(-8,3,12,1,0xffa372)
            r(if (flip) 4 else -14,5,10,2,0xf34259)
            r(if (flip) 10 else -16,4,5,2,0xff774f)
        }
        Style.ROYAL -> {
            r(-7,-14,14,5,INK)
            r(-6,-13,12,3,GOLD)
            for (i in -1..1) {
                r(i*5-2,-17,4,4,INK)
                r(i*5-1,-16,2,4,GOLD)
            }
            r(-1,-13,2,2,CORAL)
        }
    }
}

private val marks = listOf(
    listOf(".#######.","###...###","##.....##","##..#..##",".##.#.##.",".##.#.##.","..#####..","...###...","....#...."),
    listOf(".......##","......##.",".....###.","....###..","....###..","##.###...","######...",".####....","..##....."),
    listOf("....#....","...###...","..#####..",".#######.",".#######.","..#####..",".........","##..##..#","..##..##."),
    listOf(".....#...","..#...#..","...#...#.","#...#..#.","##..#..#.","#...#..#.","...#...#.","..#...#..",".....#..."),
    listOf("##...##..",".##...##.","..##...##","...##..##","...##..##","..##...##",".##...##.","##...##..","........."),
    listOf(".##...##.","####.####","#########","#########",".#######.","..#####..","...###...","....#....","........."),
    listOf("...###...","...###...","...###...","#########","#########","#########","...###...","...###...","...###...")
)

fun Pixels.badge(perk: Upgrade,x: Int,y: Int,locked: Boolean=false) {
    val c = if (locked) 0x555479 else perk.tint
    panel(x-14,y-14,29,29,INK,4)
    panel(x-13,y-13,27,27,mix(INK,c,.22f),3)
    art(marks[perk.ordinal],mapOf('#' to c),x-9,y-9,2)
}

fun Pixels.expeditionTile(b: Button,s: Session) {
    val y = b.y+if (s.pressed==Action.EXPEDITION) 3 else 0
    val x = b.x
    panel(x-1,b.y-1,b.w+2,b.h+2,INK,4)
    panel(x,b.y+3,b.w,b.h-3,0xb75533,3)
    panel(x,y,b.w,b.h-4,0xfff1a2,3)
    panel(x+1,y+2,b.w-2,b.h-7,GOLD,2)
    oval(x+17,y+17,10,10,INK)
    oval(x+17,y+17,8,8,0xfffcde)
    for (i in -5..5) {
        val half = (6-kotlin.math.abs(i))/2
        box(x+17+i/2-half,y+17-i,1+half*2,1,if (i>=0) 0xf04448 else 0x334068)
    }
    label("Expedition",x+35,y+12,INK)
    if (s.underway) twinkle(x+25,y+9,GREEN)
}

private fun Pixels.archipelago(s: Session,ui: Layout,tick: Int) {
    val top = ui.chartY
    val h = ui.chartH
    val current = if (s.underway) s.journey!!.stage else 1
    panel(12,top,264,h,0x515780,4)
    panel(14,top+2,260,h-4,0x163360,3)
    for (i in 0..85) {
        val x = 19+(i*37+i*i*13+tick/12)%246
        val y = top+7+(i*23+i*i*17)%(h-17)
        val c = if ((i+tick/10)%4==0) 0x3279a5 else 0x205084
        box(x,y,5,1,c)
        box(x+5,y-1,3,1,c)
    }
    val points = (0..9).map {
        val row = it/5
        val col = if (row==0) it else 9-it
        Pos(44+50*col,top+if (row==0) 33+it%2*7 else h-35-(it+1)%2*7)
    }
    for (i in 1..9) {
        val p = points[i-1]
        val q = points[i]
        for (j in 1..11) {
            val x = p.x+(q.x-p.x)*j/12
            val y = p.y+(q.y-p.y)*j/12
            box(x-1,y-1,3,3,if(i<current) GREEN else 0x91aed2)
        }
    }
    for ((i,p) in points.withIndex()) {
        val x = p.x
        val y = p.y
        val boss = i==4 || i==9
        val done = i+1 < current
        val here = i+1 == current
        oval(x,y+4,19,11,0x346b93)
        oval(x,y+2,16,11,INK)
        oval(x,y+1,15,10,0xaf8256)
        oval(x,y-2,15,10,if (here) GOLD else if (done) GREEN else 0x629e87)
        oval(x,y-3,13,8,if (boss) 0x943d52 else if (done) 0x167663 else 0x245773)
        if (done) {
            for (j in 0..3) box(x-6+j,y-4+j,3,3,PAPER)
            for (j in 0..7) box(x-2+j,y-1-j,3,3,PAPER)
        } else if (i==9 && !s.underway) {
            text("?",x,y-10,GOLD,2,true,INK)
        } else if (boss) {
            enemy(if (i==4) Enemy.MECH else s.journey!!.finalEnemy,x,y-6,tick)
        } else {
            val t = if (here) GREEN else PAPER
            box(x-4,y-14,8,12,0x526998)
            box(x-4,y-15,8,3,0xa0c4dd)
            box(x-2,y-10,4,2,t)
            box(x-2,y-6,4,2,t)
            box(x-10,y-6,6,6,0x98c0e3)
            box(x+6,y-9,4,8,0x758ab1)
            box(x+7,y-8,2,3,GOLD)
        }
        if (here) {
            brackets(x,y-3,17,GOLD)
            arrow(x,y-25+tick/8%2,Dir.DOWN,GOLD)
        }
        text((i+1).toString().padStart(2,'0'),x,y+17,if(here) GOLD else if(done) GREEN else PAPER,center=true)
    }
}

fun Pixels.chart(s: Session,ui: Layout,tick: Int) {
    sky(ui.header,tick,1)
    val y = ui.chartY-24
    text("Expedition",14,y,GOLD,2,shadow=INK)
    text("Best ${s.recordStage}/10",272-measure("Best ${s.recordStage}/10"),y+4,GREEN)
    archipelago(s,ui,tick)
    val top = ui.heroY
    val hero = s.routeHero
    panel(13,top,262,64,0x343255,4)
    val bob = tick/11%2
    val partner = s.island.partner(hero)
    monster(47,top+5-bob,false,false,kind=hero,pet=partner)
    outfit(s.style,62,top+20-bob,false)
    text(partner?.name ?: hero.title,91,top+7,partner?.hue?.main ?: hero.color,2,shadow=INK)
    val run = s.journey
    val info = when {
        s.underway && run!=null -> "Stop ${run.stage} / ${ports[run.stage-1]}"
        hero == Kaiju.STATIC -> "2 HP / free roar"
        hero == Kaiju.EMBER -> "3 HP / fire breath"
        hero == Kaiju.BUBBLES -> "3 HP / swim canals"
        else -> "3 HP / wide tail"
    }
    text(info,91,top+27,PAPER)
    text(if (s.underway) "Keep damage and gear. No undo." else "Ten cities. One life. No undo.",
        144,top+47,0xd6caeb,center=true)
    val note = when {
        s.recordStage<3 -> "City 3 unlocks the Sun Scarf."
        s.recordStage<5 -> "Beat city 5 to recruit Static."
        s.recordStage<10 -> "Finish city 10 for the Crown."
        else -> "All expedition rewards unlocked!"
    }
    text(note,144,top+109,GOLD,center=true)
    val bottom = ui.launchY+78
    if (ui.height-bottom>20) text("Boss encounters / 05 and 10",144,(bottom+ui.height)/2-4,0x9996ba,center=true)
}

fun Pixels.wardrobe(b: Button,s: Session) {
    val y = b.y+if (s.pressed==b.action) 2 else 0
    panel(13,y,262,31,0x504c73,3)
    panel(14,y+1,260,29,0x222343,3)
    text("Outfit",25,y+12,GREY)
    text(s.style.title,145,y+12,if (s.recordStage>=3) GREEN else PAPER,center=true)
    if (s.recordStage>=3) arrow(252,y+16,Dir.RIGHT,GREEN)
    else text("1/3",233,y+12,GREY)
}
