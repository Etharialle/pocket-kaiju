package kaiju.pocket

private const val LILAC = 0xaea6db

fun Pixels.home(s: Session,ui: Layout,tick: Int) {
    sky(ui.header,tick,s.selection.kaiju.ordinal)
    val y = (ui.header+ui.rosterY)/2-4
    for (x in listOf(14,214)) box(x,y+3,60,1,0x514a7d)
    text("Choose your kaiju",144,y,PAPER,center=true)
    twinkle(82,y+3,GOLD)
    twinkle(206,y+3,GOLD)
    val power = s.selection.kaiju
    text(power.power,144,(ui.rosterY+79+ui.selectY)/2-4,power.color,center=true)
    val top = ui.selectY
    val goal = s.selection.goal
    panel(13,top,262,45,0x4e4d78,4)
    panel(14,top+1,260,43,0x252646,4)
    text(goal.title,144,top+7,GOLD,2,true,INK)
    text(goal.rule,144,top+29,PAPER,center=true)
    for (i in 0..2) {
        val x = 139+i*5
        box(x,top+40,3,2,if (s.personal[goal.ordinal]>i) GOLD else 0x504f75)
    }
    val foot = ui.footerY+34
    if (ui.height-foot > 17) {
        val y0 = foot+(ui.height-foot)/2-4
        text("Pocket Kaiju  /  0.4",144,y0,0x827ca8,center=true)
    }
}

private fun Pixels.portrait(b: Button, s: Session, k: Kaiju) {
    val chosen = s.selection.kaiju == k
    val x = b.x
    val y = b.y + if (s.pressed == b.action) 2 else 0
    val pet = s.island.partner(k)
    val tint = pet?.hue?.main ?: k.color
    panel(x-1,y+1,b.w+2,b.h+1,INK,5)
    panel(x,y,b.w,b.h,if (chosen) tint else 0x514f7b,4)
    panel(x+2,y+2,b.w-4,b.h-4,if (chosen) mix(INK,tint,.22f) else 0x28294b,3)
    val t = s.clock/260
    val dy = if (chosen) t%2 else 0
    oval(x+42,y+58,26,4,INK)
    if (chosen) {
        twinkle(x+11,y+14+dy,tint)
        twinkle(x+72,y+48-dy,GOLD)
    }
    monster(x+10,y+3-dy,false,false,2,k,pet)
    if (pet!=null) heart(x+63,y+6)
    text(pet?.name ?: k.title,x+42,y+65,if (chosen) tint else PAPER,center=true,shadow=INK)
}

private fun Pixels.dailyTile(b: Button,s: Session) {
    val y = b.y + if (s.pressed == Action.DAILY) 2 else 0
    val daily = s.daily
    val record = s.records[s.today]
    panel(b.x,y,b.w,b.h,0x9a7192,4)
    panel(b.x+1,y+1,b.w-2,b.h-2,0x3e3057,4)
    label("Daily rescue",21,y+7,GOLD)
    val name = s.island.partner(daily.kaiju)?.name ?: daily.kaiju.title
    text("$name / ${daily.goal.title}",24,y+24,PAPER)
    text(s.today.prettyDate()+" UTC",24,y+38,LILAC)
    if (record != null) text("${record.moves} moves",132,y+38,GREEN,center=true)
    for (i in 0..2) star(128+11*i,y+7,i < (record?.stars ?: 0))
}

// Return true for controls that include custom artwork instead of a shared label.
fun Pixels.menuControl(b: Button, s: Session): Boolean {
    val cy = b.y+b.h/2 + if (s.pressed == b.action) 2 else 0
    when (b.action) {
        Action.ISLAND -> if (s.page==Page.HOME) islandTile(b,s) else {
            panel(b.x,b.y,b.w,b.h,0x60e5ca,3)
            panel(b.x+1,b.y+1,b.w-2,b.h-2,if (s.pressed==b.action) 0x238b94 else 0x195870,2)
            val center=b.x+b.w/2
            if (b.w>160) heart(center-52,cy-6)
            label("Sanctuary",center-if (b.w>160) 32 else 40,cy-5,PAPER)
        }
        Action.INSPECT -> Unit
        Action.FAMILY,Action.ALBUM,Action.BUILD,Action.AWARDS -> islandTab(b,s)
        Action.BACKWARD,Action.FORWARD -> arrow(b.x+b.w/2,cy,
            if (b.action==Action.BACKWARD) Dir.LEFT else Dir.RIGHT,if (s.pressed==b.action) PAPER else GOLD,true)
        Action.EXPEDITION -> if (s.page == Page.HOME) expeditionTile(b,s) else return false
        Action.PREV_HERO, Action.NEXT_HERO -> arrow(b.x+b.w/2,cy,
            if (b.action==Action.PREV_HERO) Dir.LEFT else Dir.RIGHT,GOLD,true)
        Action.OUTFIT -> wardrobe(b,s)
        Action.PICK1, Action.PICK2, Action.PICK3 -> rewardCard(b,s)
        Action.LONG_TAIL, Action.CHARGE, Action.ROAR -> skillCard(b,s)
        Action.MOCHI,Action.EMBER,Action.BUBBLES ->
            portrait(b,s,Kaiju.entries[b.action.ordinal-Action.MOCHI.ordinal])
        Action.PREV,Action.NEXT_GOAL -> {
            val d = if (b.action == Action.PREV) Dir.LEFT else Dir.RIGHT
            arrow(b.x+b.w/2,cy-7,d,if (b.action==s.pressed) GREEN else PAPER,true)
        }
        Action.GOAL -> Unit
        Action.DAILY -> dailyTile(b,s)
        Action.MAP -> return b.label.isEmpty()
        Action.FIRE -> Unit
        else -> return false
    }
    return true
}

fun Pixels.codePad(s: Session,mid: Int) {
    window(mid,302)
    text("City code",144,mid-131,GREEN,2,true)
    for (i in 0..5) {
        val x = 80+i*22
        box(x,mid-97,18,2,if (s.typed.length == i) GREEN else LILAC)
        if (i<s.typed.length) text(s.typed[i].toString(),x+4,mid-115,PAPER,2)
    }
    if (s.typed.length == 6 && Contract.parse(s.typed)==null)
        text("Choose 000000 to 539999",144,mid-90,CORAL,center=true)
}
