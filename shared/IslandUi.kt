package kaiju.pocket

private val tabs = listOf(Action.FAMILY,Action.ALBUM,Action.BUILD,Action.AWARDS)

fun Layout.islandButtons(s: Session): List<Button> = buildList {
    val a = s.island
    val y = trayY
    add(Button(Action.CLOSE,10,8,58,30,"Back"))
    for ((i,t) in tabs.withIndex()) add(Button(t,7+i*69,y+5,67,31,t.name))
    for (p in beach(a,y,s.clock)) {
        add(Button(Action.INSPECT,p.x-15,p.feet-26,30,31,index=p.index))
    }
    when(a.tab) {
        IslandTab.FAMILY -> {
            if (a.size==0) add(Button(Action.MAP,29,y+165,230,40,"Choose a city"))
            else {
                if (a.size>1) {
                    add(Button(Action.BACKWARD,5,y+45,32,79))
                    add(Button(Action.FORWARD,251,y+45,32,79))
                }
                add(Button(Action.PET,14,y+165,117,40,"Play"))
                val adult = a.grown(a.focus)
                val label = when {
                    a.focus==a.lead -> "Rest"
                    adult -> "Team up"
                    else -> "Grow up"
                }
                add(Button(if (adult) Action.TEAM else Action.GROW,138,y+165,136,40,label))
            }
        }
        IslandTab.ALBUM -> for (i in 0 until FAMILY_SIZE) {
            add(Button(Action.INSPECT,13+(i%6)*44,y+42+(i/6)*38,41,35,index=i))
        }
        IslandTab.BUILD,IslandTab.AWARDS -> {
            for (i in 0..8) {
                val left = if (i<5) 26 else 50
                add(Button(Action.INSPECT,left+(if (i<5) i else i-5)*48,y+42+(i/5)*40,44,37,index=i))
            }
            add(Button(Action.BACKWARD,6,y+122,31,77))
            add(Button(Action.FORWARD,251,y+122,31,77))
            if (a.tab==IslandTab.BUILD) {
                val label = when {
                    a.size<a.item.needed -> "Locked"
                    a.on(a.item.site)==a.item -> "Pack away"
                    else -> "Place"
                }
                add(Button(Action.PLACE,55,y+169,178,36,label))
            }
        }
    }
}

fun Pixels.islandTab(b: Button,s: Session) {
    val active = s.island.tab.name==b.action.name
    val color = if (active) GREEN else if (s.pressed==b.action) PAPER else 0xb4b6de
    if (active) {
        panel(b.x+1,b.y,65,30,0x24435a,3)
        box(b.x+5,b.y+28,57,2,GREEN)
    }
    label(b.label,b.x+(b.w-b.label.length*9)/2+1,b.y+10,color)
}

fun Pixels.islandTile(b: Button,s: Session) {
    val x = b.x
    val y = b.y+if (s.pressed==b.action) 2 else 0
    panel(x,y,b.w,54,0x51d7c1,4)
    panel(x+1,y+1,b.w-2,52,0x17536a,3)
    panel(x+3,y+3,b.w-6,30,0x227c96,3)
    for (i in 0..9) box(x+6+(i*27+s.clock/350)%84,y+10+i*7%20,6,1,0x52c9ce)
    oval(x+51,y+24,29,7,0x91e8ec)
    oval(x+51,y+22,26,7,0xffd087)
    oval(x+51,y+20,21,5,0x8fda66)
    palm(x+38,y+21,1,s.clock/60)
    monster(x+46,y+6,true,false,pet=s.island.current)
    twinkle(x+81,y+11,GOLD)
    label("Sanctuary",x+12,y+37,PAPER)
}

fun Pixels.sanctuary(s: Session,ui: Layout,tick: Int) {
    val a = s.island
    val top = ui.trayY
    seascape(a,top,s.clock)
    text("Sanctuary",144,16,PAPER,2,true,0x203968)
    panel(222,9,56,26,0x194065,4)
    text("${a.size}/24",250,19,GOLD,center=true)
    box(0,top-2,WIDTH,3,INK)
    box(0,top,WIDTH,1,0x696498)
    box(0,top+1,WIDTH,38,0x242445)
    when(a.tab) {
        IslandTab.FAMILY -> family(s,top,tick)
        IslandTab.ALBUM -> {
            for (i in 0 until FAMILY_SIZE) {
                val x=13+i%6*44
                val y=top+42+i/6*38
                slot(x,y,41,35,i==a.focus && a.size>0)
                val r=a.resident(i)
                if (r==null) text((i+1).toString().padStart(2,'0'),x+21,y+14,0x706e98,center=true)
                else {
                    val adult=a.grown(i)
                    monster(x+if (adult) 5 else 10,y+if (adult) 4 else 10,!adult,false,1,r.kind,r)
                    if (i==a.lead) star(x+2,y+3,true)
                    else if (!adult && a.hearts(i)==3) twinkle(x+34,y+7,GREEN)
                    if (r.mutation!=Mutation.NORMAL) twinkle(x+6,y+7,GOLD)
                }
            }
            text("Tap a portrait / ${a.size} of 24 found",144,top+201,LAVENDER,center=true)
        }
        IslandTab.BUILD,IslandTab.AWARDS -> prizes(a,top,tick)
    }
}

private fun Pixels.slot(x: Int,y: Int,w: Int,h: Int,active: Boolean) {
    panel(x,y,w,h,if (active) GREEN else 0x4e4d78,3)
    panel(x+1,y+1,w-2,h-2,if (active) 0x235062 else 0x28284b,2)
}

private fun Pixels.family(s: Session,y: Int,tick: Int) {
    val a=s.island
    val r=a.current
    if (r==null) {
        monster(124,y+51,true,false,2)
        text("A new home",144,y+97,GOLD,2,true,INK)
        text("Win a rescue to welcome your first",144,y+125,PAPER,center=true)
        text("hatchling. Any mode counts!",144,y+139,PAPER,center=true)
        return
    }
    val i=a.focus
    val adult=a.grown(i)
    val age=s.clock-a.growTime
    val playing=s.clock-a.playTime in 0..1600
    val color=r.hue.main
    panel(38,y+46,212,78,0x303054,4)
    panel(43,y+51,66,68,mix(INK,color,.20f),3)
    val lift=tick/9%2
    oval(76,y+107,24,5,0x191d3a)
    if (adult) monster(45,y+54-lift,false,false,2,r.kind,r)
    else monster(46,y+62-lift,true,false,3,r.kind,r)
    if (r.mutation!=Mutation.NORMAL || age in 0..1300) {
        twinkle(51,y+61+lift,GOLD)
        twinkle(100,y+99-lift,GOLD)
    }
    text(r.name,117,y+55,color,2,shadow=INK)
    text("${i+1}/${a.size}",225,y+57,GREY,center=true)
    text("${r.hue.title} / ${r.mood.title}",117,y+77,PAPER)
    text(if (r.mutation==Mutation.NORMAL) r.ability else "Rare / ${r.mutation.title}",
        117,y+89,if (r.mutation==Mutation.NORMAL) LAVENDER else GOLD)
    for (j in 0..2) heart(117+16*j,y+101,j<a.hearts(i))
    text(if (i==a.lead) "On team" else if (adult) "Adult" else "Baby",176,y+104,GREEN)
    val line = when {
        age in 0..1300 -> "${r.name} grew up!"
        playing -> r.mood.greeting
        i==a.lead -> "${r.name} is on your team!"
        adult -> "${r.name} can lead a rescue."
        a.hearts(i)==3 -> "${r.name} is ready to grow!"
        !a.petted(i) -> "Play to earn a heart."
        else -> "Win another city for a heart."
    }
    text(line,144,y+133,GOLD,center=true)
    val tip = when {
        adult -> "${r.kind.title} slot / ${r.ability}"
        a.hearts(i)==3 -> "Adult skill / ${r.ability}"
        else -> "New rescues help every baby grow."
    }
    text(tip,144,y+146,LAVENDER,center=true)
}

private fun Pixels.prizes(a: Sanctuary,y: Int,tick: Int) {
    val decor = a.tab==IslandTab.BUILD
    val index = if (decor) a.itemIndex else a.trophyIndex
    for (i in 0..8) {
        val x=if (i<5) 26+i*48 else 50+(i-5)*48
        val top=y+42+i/5*40
        slot(x,top,44,37,i==index)
        if (decor) {
            val item=Item.entries[i]
            furnishing(item,x+22,top+32,tick,small=true)
            if (a.on(item.site)==item) twinkle(x+36,top+7,GREEN)
            if (a.size<item.needed) {
                panel(x+1,top+22,20,14,INK)
                text(item.needed.toString(),x+11,top+25,GOLD,center=true)
            }
        } else {
            val prize=Trophy.entries[i]
            val owns=a.has(prize)
            val col=if (owns) prize.color else 0x56577e
            val cx=x+22
            for (side in listOf(-1,1)) {
                oval(cx+side*9,top+13,6,7,col)
                oval(cx+side*9,top+13,4,5,0x28284b)
            }
            box(cx-2,top+18,5,10,col)
            oval(cx,top+15,9,8,col)
            box(cx-9,top+7,19,8,col)
            box(cx-10,top+6,21,3,if (owns) PAPER else 0x7779a5)
            box(cx-7,top+27,15,3,col)
            box(cx-9,top+30,19,2,INK)
            if (owns) {
                diskEmblem(cx,top+15)
            } else text("?",cx,top+11,INK,center=true)
            if (owns && tick/9%3==i%3) twinkle(cx+11,top+6,PAPER)
        }
    }
    if (decor) {
        text(a.item.title,144,y+128,GOLD,2,true,INK)
        val info = if (a.item.needed>a.size) "Rescue ${a.item.needed} / ${a.size} found"
            else "${a.item.site.title} / ${a.unlocked} of 9 unlocked"
        text(info,144,y+150,LAVENDER,center=true)
    } else {
        val t=a.trophy
        val scale=if (measure(t.title,2)>210) 1 else 2
        text(t.title,144,y+131,t.color,scale,true,INK)
        text(t.goal,144,y+157,PAPER,center=true)
        text(if (a.has(t)) "Earned!" else "Locked",144,y+173,if (a.has(t)) GREEN else GREY,center=true)
        text("${a.earned} of 9 trophies",144,y+196,LAVENDER,center=true)
    }
}

private fun Pixels.diskEmblem(x: Int,y: Int) {
    oval(x,y,7,7,0x824752)
    star(x-5,y-5,true)
}
