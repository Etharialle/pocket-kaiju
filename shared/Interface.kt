package kaiju.pocket

const val LAVENDER = 0xc9bdff
private const val NIGHT = 0x161631
private const val PLATE = 0x292849

private val icons = mapOf(
    Action.UNDO to listOf(
        "...X........","..XX........",".XXX........","XXXXXXXXX...",".XXXXXXXXX..","..XX....XXX.",
        "...X.....XX.",".........XX.","........XXX.","......XXXX..",".....XXXX...","............"),
    Action.RESTART to listOf(
        "....XXXX..X.","..XXXXXXXXX.",".XXX....XXX.",".XX....XXXX.","XX..........","XX..........",
        "XX........XX","XX........XX",".XX......XX.",".XXX....XXX.","..XXXXXXXX..","....XXXX...."),
    Action.GUIDE to listOf(
        ".XXXXXXXXXX.","XX........XX","XX..XXXX..XX","XX..X..X..XX","XX.....X..XX","XX....XX..XX",
        "XX...XX...XX","XX........XX","XX...XX...XX","XX........XX",".XXXXXXXXXX.","............")
)
private val starMask = listOf(
    ".....X.....","....XXX....","....XXX....","XXXXXXXXXXX",".XXXXXXXXX.",
    "..XXXXXXX..","..XXXXXXX..","..XXXXXXX..",".XXX...XXX.",".X.......X."
)
fun Pixels.star(x: Int,y: Int,lit: Boolean,size: Int = 1) {
    art(starMask,mapOf('X' to if (lit) GOLD else 0x545277),x,y,size)
}

private fun Pixels.button(b: Button, s: Session) {
    val a = b.action
    if (menuControl(b,s)) return
    val disabled = ((a == Action.UNDO || a == Action.RESTART) && s.history.isEmpty()) ||
        (a==Action.GROW && s.island.hearts(s.island.focus)<3) ||
        (a==Action.PLACE && s.island.item.needed>s.island.size) ||
        (a == Action.APPLY && Contract.parse(s.typed) == null)
    val primary = a == Action.NEXT || a == Action.CONFIRM || a == Action.PLAY || a == Action.LAUNCH ||
        (a==Action.GROW && s.island.hearts(s.island.focus)==3) || a==Action.TEAM ||
        (a==Action.PET && s.island.hearts(s.island.focus)<3) ||
        (a==Action.PLACE && s.island.item.needed<=s.island.size) ||
        (a == Action.EXPEDITION && s.ended) ||
        (a == Action.APPLY && !disabled) || (a == Action.CLOSE && s.page == Page.GUIDE)
    val down = s.pressed == a && !disabled
    val top = b.y + if (down) 3 else 0
    val x = b.x
    val h = b.h - 4
    val fill = if (primary) 0x5cebac else if (disabled) 0x2a294a else if (down) 0x39385a else 0x43436e
    val rim = if (primary) 0xbeffc6 else if (disabled) 0x403e63 else 0x7979ac
    val fg = if (primary) INK else if (disabled) 0x8c8bac else PAPER
    panel(x-1,b.y-1,b.w+2,b.h+3,INK,4)
    panel(x,b.y+2,b.w,b.h-1,if (primary) 0x168267 else 0x20203e,3)
    panel(x,top,b.w,h,rim,3)
    panel(x+1,top+2,b.w-2,h-3,fill,2)
    val icon = icons[a]
    val center = b.x+b.w/2
    val cy = top+h/2
    if (a == Action.ROLL) {
        panel(center-8,cy-7,16,16,PAPER,2)
        for (i in -1..1) box(center+i*5-1,cy+i*5,3,3,PLATE)
        box(center-6,cy+5,3,3,PLATE)
        box(center+4,cy-5,3,3,PLATE)
    } else if (a == Action.DIFFICULTY) {
        val tier = s.selection.difficulty
        text(tier.title,x+11,cy-3,PAPER)
        for (i in 0..2) box(x+49+7*i,cy+2-4*i,5,4+4*i,
            if (i>tier.ordinal) 0x24213f else listOf(GREEN,GOLD,CORAL)[tier.ordinal])
        for (i in 0..2) box(x+72+i,cy+i,7-i*2,1,LAVENDER)
    } else if (a == Action.CODE) {
        text("Code",x+11,cy-3,LAVENDER)
        label(s.selection.code,x+47,cy-5,GREEN)
    } else if (a in Action.LEVEL1..Action.LEVEL3) {
        val id = a.ordinal - Action.LEVEL1.ordinal
        text(b.label,x+13,cy-3,if (s.contract == null && s.level == id) GREEN else fg)
        for (i in 0..2) star(x+151+i*15,cy-5,i < s.best[id])
    } else if (icon != null) {
        val left = center - (b.label.length*9 + 16)/2
        art(icon,mapOf('X' to if (a == Action.GUIDE) GREEN else fg),left,cy-5)
        label(b.label,left+18,cy-3,INK)
        label(b.label,left+18,cy-5,fg)
    } else {
        val scale = if (measure(b.label,2) <= b.w-12) 2 else 1
        if (scale == 1) label(b.label,center-b.label.length*9/2,cy-5,fg)
        else text(b.label,center,cy-6,fg,2,true)
    }
}

fun Int.units(noun: String) = if (this==1) "1 $noun" else "$this ${noun}s"

private fun Pixels.hud(s: Session, ui: Layout) {
    val top = ui.header
    val hearts = s.preview?.after?.hp ?: s.city.hp
    val y = top+16
    panel(13,y-8,23,17,if (s.pressed == Action.MAP) PAPER else GREEN,2)
    val trip = s.expedition
    if (trip != null) {
        for (i in -1..1) box(19,y+i*4-1,11,2,INK)
        text("City ${trip.stage}/10",43,y-10,GOLD)
        text(s.district.name,43,y+2,PAPER)
        text("Moves",134,y-10,GREY,center=true)
        text(s.city.moves.toString(),134,y+2,PAPER,center=true)
        for (i in 0 until trip.capacity) heart(261-(trip.capacity-1-i)*16,y-6,i<hearts)
        val space = ui.height-ui.buttonsY-34
        if (space >= 32) {
            val row = ui.buttonsY+34+space/2
            val boss = s.city.boss
            val progress = "${trip.perks.size.units("upgrade")} / ${(trip.pastMoves+s.city.moves).units("move")}"
            text(boss?.kind?.pattern ?: "${trip.tier.title} / $progress",
                144,row-4,LAVENDER,center=true)
        }
        return
    }
    val code = s.contract?.code
    val title = if (code==null) s.district.name else if (s.day.isEmpty()) "City" else "Daily"
    if (code==null) text("0${s.level+1}",24,y-3,INK,center=true)
    else for (i in -1..1) box(19,y+i*4-1,11,2,INK)
    if (code == null) text(title,43,y-6,PAPER,2,shadow=INK)
    else {
        val pet = s.island.partner(s.city.kaiju)
        text("$title / ${pet?.name ?: s.city.kaiju.title}",43,y-9,pet?.hue?.main ?: s.city.kaiju.color)
        text(if (s.day.isEmpty()) "Code $code" else s.day.prettyDate(),43,y+3,PAPER)
    }
    val end = if (code==null) 49+measure(title,2) else 140
    for (i in 0..2) box(end+i,y-1+i,7-i*2,1,LAVENDER)
    text("Moves",181,y-9,GREY,center=true)
    text(s.city.moves.toString().padStart(2,'0') + "/" + s.district.par,181,y+2,PAPER,center=true)
    for (i in 0..2) heart(222+i*19,y-5,i<hearts)

    val space = ui.height-ui.buttonsY-34
    if (space >= 38) {
        val row = ui.buttonsY + 34 + space/2
        val start = 47
        text("Best",start,row-3,LAVENDER)
        for (i in 0..2) star(start+30+i*13,row-5,i<s.highScore)
        box(135,row-4,1,9,0x49476a)
        text("${s.city.wrecked.toString().padStart(2,'0')} smashed",155,row-3,LAVENDER)
        box(14,row,22,1,0x393856)
        box(232,row,42,1,0x393856)
    }
}

private data class Hint(val head: String, val sub: String, val color: Int = GREEN)

private fun message(s: Session): Hint {
    val a = s.preview
    val t = s.animation
    val bridge = "Hit a gold tower to make a bridge."
    val trip = s.expedition
    val undo = if (trip!=null) "Hold your next swipe to preview." else "Undo to try a different route."
    fun blocked(t: Turn) = Hint(t.problem!!,when (t.problem) {
        "Deep water" -> bridge
        "Solid tower" -> "Swim around gold towers."
        "Baby in range" -> "Aim away from the baby."
        "Need two towers" -> "Aim at two buildings in a line."
        "No tanks nearby" -> "Move within 3 tiles. Gear cancels."
        "Turn to sweep" -> "Turn sideways. Gear cancels."
        "Dodge first" -> "Step away while the shield is up."
        "Boss still up" -> "Ram the boss before rescuing."
        else -> "Stay inside the city grid."
    },CORAL)
    if (a != null) return when {
        !a.valid -> blocked(a)
        a.after.result == Outcome.TAIL -> Hint("Watch the baby!", "Your tail will hit the hatchling.",CORAL)
        a.after.result == Outcome.RESCUED && !s.objectiveMet(a.after) ->
            Hint("Goal missed!", "Drag back to cancel this rescue.",CORAL)
        a.after.result == Outcome.RESCUED -> Hint("Almost home!", "Release to rescue your hatchling.")
        a.shot -> Hint(if(a.bossShot) "Boss attack!" else "Tank fire!", "Lose ${s.city.hp-a.after.hp} HP. Drag back to cancel.", CORAL)
        a.bossHit -> Hint("Direct hit!", "Boss HP left / ${a.after.boss?.hp ?: 0}",GOLD)
        a.guarded -> Hint("Armor holds", "Protective Instinct blocks a hit.")
        a.skill == Skill.ROAR -> Hint("Terrifying Roar", "Mute tanks within three tiles.",GOLD)
        a.skill == Skill.CHARGE -> Hint("Thick Skull", "Rush through both buildings.",GOLD)
        a.after.kit.swims<s.city.kit.swims -> Hint("Swim across", "Steps left / ${a.after.kit.swims}")
        s.goal in listOf(Goal.GENTLE,Goal.PEACE,Goal.SPEED) && !s.objectiveMet(a.after) ->
            Hint("Goal at risk!", "Drag back to cancel.",CORAL)
        a.flame.isNotEmpty() -> Hint("Fire breath", "Release to burn. Costs one move.",GOLD)
        a.bridge != null -> Hint("Bridge ahead!", "The gold tower will span the water.", GOLD)
        a.tanks > 0 -> Hint("Tank smash!", "Release to knock out the tank.")
        a.sweep.isNotEmpty() -> Hint("Tail sweep", "Yellow X marks the sweep zone.",GOLD)
        else -> Hint("Step forward", "Release to move. Drag back to stop.")
    }
    if (t?.problem != null && s.elapsed < 1400) return blocked(t)
    if (s.fire) return Hint("Fire ready", "Aim a swipe. Tap flame to cancel.",GOLD)
    if (s.skill!=Skill.NONE) return when (s.skill) {
        Skill.ROAR -> Hint("Roar ready", "Move to mute tanks within 3 tiles.",GOLD)
        Skill.TAIL -> Hint("Long tail", "Swipe to turn. Gear cancels.",GOLD)
        else -> Hint("Charge ready", "Aim at two buildings in a line.",GOLD)
    }
    if (s.pointing) return Hint("Swipe to aim", "Release to move. Drag back to stop.")
    val goal = s.goal
    if (t != null && s.elapsed < 1700) when {
        !t.valid -> return blocked(t)
        t.shot -> return Hint(if (t.bossShot) "Boss hit!" else "Tank hit! -${t.before.hp-t.after.hp} HP",undo,CORAL)
        t.guarded -> return Hint("Armor held", "Protective Instinct saved a heart.")
        t.bossHit && t.after.boss==null -> return Hint("Boss down!", "Time to rescue the hatchling.")
        t.after.boss?.guard == true -> return Hint("Dodge now!", "Leave the pink zone. Then attack.",CORAL)
        t.bridge != null -> return Hint("Bridge built!", "Walk across the fallen tower.",GOLD)
        t.tanks > 0 -> return Hint("Tank down!", "Shove tanks into water or walls.")
        t.shoves.isNotEmpty() -> return Hint("Tank shoved!", "Push it into water or a wall.")
        t.sweep.any { it in t.smashed } -> return Hint("Tail smash!", "Watch your tail near the baby.",GOLD)
    }
    if (trip != null) {
        val boss = s.city.boss
        if (boss != null) return when {
            boss.guard -> Hint("Dodge now!", "Leave the pink zone. Then attack.",CORAL)
            else -> Hint("${boss.kind.title} / ${boss.hp} HP","Ram boss. Dodge pink strike zones.",GOLD)
        }
        val detail = when {
            s.city.kit.quiet>1 -> "Tanks muted / ${(s.city.kit.quiet-1).units("turn")} left"
            s.city.kaiju==Kaiju.BUBBLES -> "Swim across. Avoid gold towers."
            'G' in s.city.tiles -> bridge
            else -> "Avoid tank fire. HP carries over."
        }
        return Hint("Rescue the baby!",detail,PAPER)
    }
    if (goal != null) {
        val spoiled = goal != Goal.ANGRY && goal != Goal.URBAN && !s.objectiveMet()
        val detail = if (spoiled) "Goal missed. Undo to recover." else
            goal.status(s.opening,s.city,s.district.par)
        return Hint(goal.title,detail,if (spoiled) CORAL else PAPER)
    }
    if (s.city.kaiju == Kaiju.BUBBLES) return Hint("Swim to baby!", "Go around gold towers.",PAPER)
    if (s.city.moves == 0) return Hint("Rescue your baby!", "Swipe or tap a neighboring tile.",PAPER)
    if ('G' in s.city.tiles) return Hint("Cross the canal",bridge,GOLD)
    return Hint("Rescue your baby!", "Red lanes cost hearts. Avoid them.",PAPER)
}

private fun Pixels.hint(s: Session,ui: Layout) {
    val info = message(s)
    val y = ui.messageY
    panel(13,y,262,41,0x48476c,3)
    panel(14,y+1,260,39,PLATE,3)
    if (s.city.kaiju == Kaiju.EMBER) {
        val cool = s.city.cooldown
        panel(16,y+3,38,35,if (s.fire) GOLD else if (cool>0) NIGHT else 0x953b44,3)
        flameIcon(23,y+3,2)
        text(if (cool>0) "Wait $cool" else if (s.fire) "Stop" else "Fire",35,y+28,
            if (s.fire) INK else PAPER,center=true)
    } else {
        panel(19,y+5,32,31,0x181933,3)
        monster(25,y+13,true,false)
        twinkle(45,y+11,GOLD)
    }
    val scale = if (measure(info.head,2) <= 210) 2 else 1
    text(info.head,58,y+7,info.color,scale,shadow=INK)
    text(info.sub,58,y+26,GREY)
}

fun Pixels.window(mid: Int, height: Int) {
    shade()
    val top = mid - height/2
    panel(22,top-3,244,height+9,INK,5)
    panel(24,top,240,height,0x8582b6,4)
    panel(26,top+2,236,height-4,PLATE,3)
    box(31,top+5,226,1,0x494770)
}

private fun Pixels.guide(s: Session, mid: Int) {
    window(mid,392)
    val hero = if (s.menuGuide) s.selection.kaiju else s.city.kaiju
    text("Field guide",144,mid-178,GREEN,2,true,INK)
    fun entry(i: Int,title: String,a: String,b: String) {
        val y = mid-150+i*42
        when(i) {
            0 -> monster(35,y+3,false,false,kind=hero,pet=s.island.partner(hero))
            1 -> { brackets(50,y+17,13,GOLD); arrow(50,y+17,Dir.RIGHT,GOLD) }
            2 -> tower(50,y+32,1,true)
            3 -> tank(50,y+17,false)
            4 -> star(39,y+7,true,2)
        }
        text(title,73,y+2,if (i==3) CORAL else GOLD)
        text(a,73,y+14,PAPER)
        text(b,73,y+25,PAPER)
    }
    entry(0,"Reach the yellow baby","Swipe or tap an adjacent tile.","Hold to aim. Drag back to stop.")
    entry(1,"Turning swings your tail","Yellow X tiles get smashed.","Keep the baby out of the arc!")
    when (hero) {
        Kaiju.STATIC -> entry(2,"Roar before moving","Use Gear to mute nearby tanks.","Gold towers make bridges.")
        Kaiju.MOCHI -> entry(2,"Gold towers make bridges","Step on one or hit it with","your tail to cross water.")
        Kaiju.EMBER -> entry(2,"Tap Fire, then swipe","Burn up to 3 tiles. Gold makes","bridges. Walk twice to reload.")
        Kaiju.BUBBLES -> entry(2,"Swim through water","Go around gold towers.","Your short tail hits one tile.")
    }
    entry(3,"Dodge the red firing lanes","Push tanks into water or walls.","Buildings block their shots.")
    if (s.menuGuide) {
        entry(4,"Choose a mode","Play City for stars or start","a ten-city Expedition.")
        text(s.selection.goal.title,144,mid+68,GOLD,center=true)
        text(s.selection.goal.rule,144,mid+81,PAPER,center=true)
        text("Expedition has one life and no undo.",144,mid+100,GREEN,center=true)
        text("Pick gear between rescues.",144,mid+118,LAVENDER,center=true)
        return
    }
    if (s.expedition != null) {
        entry(4,"One life / ten cities","Gear arms a skill for one move.","No undo. Damage carries over.")
        val boss = s.city.boss
        text(boss?.kind?.title ?: "Rescue the baby",144,mid+68,GOLD,center=true)
        text(boss?.kind?.pattern ?: "Choose an upgrade after each city.",144,mid+81,PAPER,center=true)
        text(if (boss==null) "Route saves automatically." else "Ram to hit. Pink tiles fire next.",
            144,mid+100,GREEN,center=true)
        text(if (boss==null) "Boss cities / 5 and 10" else "After a hit, dodge for one turn.",144,mid+118,LAVENDER,center=true)
        return
    }
    entry(4,"Earn three stars","Meet your goal, keep full HP","and hit the move target.")
    val goal = s.goal
    text(goal?.title ?: "Rescue the baby",144,mid+68,GOLD,center=true)
    text(goal?.rule ?: "Step onto the yellow hatchling.",144,mid+81,PAPER,center=true)
    text(if (s.contract == null) "Classic" else "Code ${s.contract!!.code} / ${s.contract!!.difficulty.title}",
        144,mid+100,GREEN,center=true)
    text("Tap the city name for the menu.",144,mid+118,LAVENDER,center=true)
}

private fun Pixels.result(s: Session,mid: Int,tick: Int) {
    if (s.won) window(mid+16,320) else window(mid,286)
    if (s.won) {
        for (i in 0..17) {
            val x = 33+(i*79)%217
            val y = mid-135+(tick*2+i*23)%175
            if (x !in 57..230) box(x,y,2,3,listOf(GOLD,CORAL,GREEN)[i%3])
        }
        monster(109,mid-128,false,false,kind=s.city.kaiju,pet=s.island.partner(s.city.kaiju))
        monster(146,mid-116,true,true,pet=s.arrival)
        heart(137,mid-129)
        text(s.arrival?.let { "${it.name} rescued!" } ?: "Baby rescued!",144,mid-88,GREEN,2,true,INK)
        val subtitle = if (s.day.isNotEmpty()) "Daily / " + s.day.prettyDate() else s.goal?.title ?: s.district.name
        text(subtitle,144,mid-63,GOLD,center=true)
        for (i in 0..2) star(99+i*34,mid-43,i<s.stars(),2)
        text("${s.city.moves}/${s.district.par} moves   ${s.city.hp}/3 HP",144,mid-9,PAPER,center=true)
        text("${s.city.wrecked.units("building")} smashed",144,mid+5,LAVENDER,center=true)
        val note = when {
            s.day.isNotEmpty() -> "Daily best / ${s.records[s.day]?.moves} moves"
            s.goal == null && s.best.all { it == 3 } -> "Nine stars! City legend!"
            s.stars()==3 -> "Perfect rescue!"
            s.city.hp<3 -> "Keep all hearts for a star."
            else -> "Meet the move target for a star."
        }
        text(note,144,mid+21,GOLD,center=true)
        s.contract?.let { text("City code ${it.code}",144,mid+36,LAVENDER,center=true) }
    } else {
        val tail = s.city.result == Outcome.TAIL
        if (tail || s.rescued) monster(124,mid-110,true,true,2) else tank(144,mid-88,false)
        val title = if (s.rescued) "Goal missed" else if (tail) "Oops, the baby!" else "Out of hearts!"
        text(title,144,mid-56,CORAL,2,true,INK)
        val reason = if (s.rescued) "Baby safe! ${s.goal!!.title} failed." else
            if (tail) "Your tail swept the hatchling." else "A tank caught you in its sights."
        text(reason,144,mid-24,PAPER,center=true)
        val tip = if (s.rescued) s.goal!!.rule else
            if (tail) "Check the yellow X tiles." else "Stay out of red firing lanes."
        text(tip,144,mid-8,PAPER,center=true)
        text("Undo to take back that step.",144,mid+15,LAVENDER,center=true)
    }
}

fun Pixels.render(s: Session,ui: Layout) {
    val tick = (s.clock / 50) % 100000
    box(0,0,WIDTH,height,NIGHT)
    if (s.page==Page.ISLAND) {
        sanctuary(s,ui,tick)
    } else if (s.page == Page.ROUTE || s.page == Page.ABANDON) {
        chart(s,ui,tick)
    } else if (s.page in listOf(Page.HOME,Page.DISTRICTS,Page.CODE) || !s.hasRun || s.menuGuide) {
        home(s,ui,tick)
    } else {
        sky(ui.header,tick,s.level)
        hud(s,ui)
        board(s,ui,tick)
        hint(s,ui)
    }
    when (s.page) {
        Page.HOME, Page.ROUTE, Page.ISLAND -> Unit
        Page.GEAR -> gear(s,ui.mid)
        Page.ABANDON -> {
            window(ui.mid,148)
            text("Retire run?",144,ui.mid-51,CORAL,2,true)
            text("This ends the expedition.",144,ui.mid-17,PAPER,center=true)
            text("Keep your permanent unlocks.",144,ui.mid-2,GREY,center=true)
        }
        Page.CODE -> codePad(s,ui.mid)
        Page.GUIDE -> guide(s,ui.mid)
        Page.DISTRICTS -> {
            window(ui.mid,249)
            text("Classic",144,ui.mid-103,GREEN,2,true,INK)
            val hero = s.selection.kaiju
            text("Pick a city for ${s.island.partner(hero)?.name ?: hero.title}.",144,ui.mid-80,GREY,center=true)
        }
        Page.RESTART -> {
            window(ui.mid,130)
            text("Restart city?",144,ui.mid-44,GOLD,2,true,INK)
            text("Your best stars will stay.",144,ui.mid-13,PAPER,center=true)
        }
        Page.GAME -> if (s.finished && s.elapsed > 420) {
            if (s.expedition != null) expeditionResult(s,ui.mid,tick) else result(s,ui.mid,tick)
        }
    }
    for (b in ui.buttons(s)) button(b,s)
}
