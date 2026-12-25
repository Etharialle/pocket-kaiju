package kaiju.pocket

import kotlin.math.*

fun Pixels.brackets(cx: Int, cy: Int, r: Int, c: Int) {
    for (i in listOf(-1,1)) for (j in listOf(-1,1)) {
        val x = cx + if (i==1) r-1 else -r
        val y = cy + if (j==1) r-1 else -r
        box(x-(if (i==1) 5 else 0),y,7,2,c)
        box(x,y-(if (j==1) 5 else 0),2,7,c)
    }
}

fun Pixels.arrow(x: Int, y: Int, d: Dir, color: Int, large: Boolean = false) {
    val size = if (large) 5 else 3
    for (layer in 1 downTo 0) {
        val c = if (layer == 0) color else INK
        for (i in -size..size) {
            val a = size/2 - abs(i)
            box(x + a*d.dx + i*d.dy - layer - 1,y + a*d.dy + i*d.dx - layer - 1,3+layer*2,3+layer*2,c)
        }
    }
}

private fun Pixels.swing(event: Turn, x: Int, y: Int, age: Int) {
    val from = event.before.facing.back
    val toward = event.dir.back
    val sign = if (from.right == toward) 1 else -1
    val reversal = from == event.dir
    val t = age / 245.0
    val length = 32 + 8 * sin(PI*t)
    val angle = atan2(from.dy.toDouble(),from.dx.toDouble()) +
        t * (if (reversal) PI else PI/2) * sign
    for (outline in 1 downTo 0) for (i in 0..17) {
        val r = i/17.0
        val bend = angle - sign * (r-.4) * .56
        val cx = x + (r * length * cos(bend)).roundToInt()
        val cy = y + (r * length * sin(bend)).roundToInt()
        val size = 5-i/4+outline
        val color = event.after.kaiju.color
        oval(cx,cy,size,size,if (outline==1) INK else mix(color,INK,0.32f))
        if (outline==0) box(cx-1,cy-size+1,3,2,if (i%5==2) GOLD else color)
    }
}

fun Pixels.board(s: Session, ui: Layout, tick: Int) {
    val current = s.city
    val event = s.animation
    val age = s.elapsed
    val aim = s.preview
    val moving = event != null && event.valid && event.before.hero != event.after.hero && age in 0..209
    val city = if (moving && age < 75) event.before else current
    val shake = if (event != null && (event.smashed.isNotEmpty() || event.shot) && age in 70..204)
        (age/25 % 3)-1 else 0
    val l = BOARD_X + shake
    val top = ui.boardY-shake
    fun px(p: Pos) = l+p.x*TILE+16
    fun py(p: Pos) = top+p.y*TILE+16

    panel(l-6,top-6,268,271,0x090b20,4)
    panel(l-5,top-5,266,267,0x5b5c8a,3)
    panel(l-4,top-3,264,265,0x30304e,2)
    panel(l-2,top-2,260,260,INK,1)
    for (i in 0..63) {
        val p = Pos(i%8,i/8)
        val t = city[p]
        val x = px(p)-16
        val y = py(p)-16
        if (t in "~=") water(x,y,p,city,tick,t == '=')
        else {
            road(x,y,i*17+p.y*13,t)
            if (t == '+') park(x+16,y+16,i)
        }
    }

    // Dotted lines show live fire, with buildings providing cover.
    for (i in 0..63) {
        val gun = city.tiles[i]
        if (!gun.tank() || city.kit.silenced(tilePos(i),next=true)) continue
        val p = Pos(i%8,i/8)
        for (d in if (gun == 'H') listOf(Dir.LEFT,Dir.RIGHT) else listOf(Dir.UP,Dir.DOWN)) {
            var q = p + d
            while (q.inside && !city[q].building() && !city[q].tank()) {
                val firing = event?.shot == true && age in 175..305 && city.hero == q
                for (j in -15..15 step 8) {
                    val c = if (firing) 0xffefa2 else if ((tick/5+q.index)%3 == 1) CORAL else 0xef5b70
                    box(px(q)+j*d.dx-1,py(q)+j*d.dy-1,2+abs(d.dx)*2,2+abs(d.dy)*2,c)
                }
                if (firing) {
                    val a = min(px(p),px(q))
                    val b = min(py(p),py(q))
                    box(a,b,abs(px(p)-px(q))+2,abs(py(p)-py(q))+2,0xffeb8b)
                }
                q += d
            }
        }
    }

    for (i in 0..63) {
        val p = Pos(i%8,i/8)
        val t = city[p]
        val x = px(p)
        val y = py(p)
        when(t) {
            '#','G' -> {
                tower(x,y+13,i*7+p.y,t == 'G')
                if (t == 'G') {
                    val water = Dir.entries.firstOrNull { city[p+it] == '~' }
                    if (water != null && city.kaiju != Kaiju.BUBBLES) {
                        val n = 17 + tick/6%3
                        arrow(x+n*water.dx,y+n*water.dy,water,GOLD)
                    }
                    if ((tick/10)%2 == 0) twinkle(x-9,y-11,PAPER)
                }
            }
            'H','V' -> {
                if (event == null || age !in 75..270 || event.shoves.none { it.dest==p })
                    tank(x,y,t == 'V')
                if (city.kit.silenced(p,next=true)) {
                    brackets(x,y,12,0xce9aff)
                    text("Z",x+7,y-12,PAPER,shadow=INK)
                }
            }
            '*' -> if (!s.won) {
                oval(x,y+9,11,3,0x292340)
                brackets(x,y,14,GOLD)
                val bob = if (tick%18<9) 1 else 0
                monster(x-10,y-7-bob,true,true)
                heart(x-6,y-20-bob)
            }
        }
    }

    city.boss?.let { boss ->
        for (i in 0..63) {
            val p = tilePos(i)
            if (!boss.threatens(p,city.moves)) continue
            val a = px(p)
            val b = py(p)
            val color = if (tick%12<6) 0xff5fb9 else 0xff9cd8
            brackets(a,b,13,color)
            box(a-3,b-13,7,8,INK)
            text("!",a,b-13,color)
        }
        val bx = px(boss.pos)
        val by = py(boss.pos)
        enemy(boss.kind,bx,by,tick)
        brackets(bx,by,15,if (boss.guard) 0x85ddff else CORAL)
        val left = bx-boss.kind.armor*4
        box(left-1,by+10,boss.kind.armor*8+1,5,INK)
        for (i in 0 until boss.kind.armor) box(left+8*i,by+11,7,3,if (i<boss.hp) CORAL else 0x51465e)
        if (boss.guard) text("Hold",bx,by-16,0x82e4ff,center=true,shadow=INK)
    }
    val x = px(current.hero)
    val y = py(current.hero)
    if (event != null && event.valid) {
        if (age in 0..375 && event.bossHit) {
            val mark = event.before.boss!!.pos
            val bx = px(mark)
            val by = py(mark)
            for (i in 0..7) {
                val a = i*PI/4
                twinkle(bx+(cos(a)*age/14).roundToInt(),by+(sin(a)*age/14).roundToInt(),GOLD)
            }
        }
        if (age in 0..370 && event.skill == Skill.ROAR) {
            for (i in 0..47) {
                val a = i*PI/24
                val dx = px(event.before.hero)+(cos(a)*age/4).roundToInt()
                val dy = py(event.before.hero)+(sin(a)*age/4).roundToInt()
                if (dx in l..l+252 && dy in top..top+252) box(dx,dy,3,3,0xe9baff)
            }
        }
        if (age in 0..245 && event.sweep.isNotEmpty() && current.kaiju == Kaiju.MOCHI) {
            swing(event,px(event.before.hero),py(event.before.hero),age)
        }
        for ((i,p) in event.flame.withIndex()) {
            val t = age-52*i
            if (t in 0..250) flameIcon(px(p)-12,py(p)-10-t/28,2)
        }
        if (age in 75..500) for (shove in event.shoves) {
            if (age <= 270) {
                val u = (age-75)/195f
                val dx = (px(shove.dest)-px(shove.from))*u
                val dy = (py(shove.dest)-py(shove.from))*u
                tank(px(shove.from)+dx.roundToInt(),py(shove.from)+dy.roundToInt()-
                    (sin(u*PI)*7).toInt(),shove.vertical)
            } else if (shove.sunk) {
                val u = (age-270)/230f
                for (i in -5..5) {
                    val lift = (u*(1-u)*(90-abs(i)*8)).roundToInt()
                    box(px(shove.dest)+(i*u*3).toInt(),py(shove.dest)-lift,2,4,
                        if (i%2==0) 0x88fdfc else PAPER)
                }
            }
        }
    }
    if (moving) {
        val delta = 1f-(age/210f)
        val path = delta*delta
        val heroX = x - ((x-px(event.before.hero))*path).roundToInt()
        val heroY = y - ((y-py(event.before.hero))*path).roundToInt()
        val lift = (sin(delta*PI)*6).toInt()
        oval(heroX,heroY+12,14,4,0x22243d)
        monster(heroX-15,heroY-15-lift,false,current.facing == Dir.LEFT,kind=current.kaiju,pet=s.island.partner(current.kaiju))
        if (s.expedition != null) outfit(s.style,heroX,heroY-lift,current.facing==Dir.LEFT)
    } else {
        oval(x,y+12,14,4,0x22243d)
        val tint = if (s.fire) GOLD else current.kaiju.color
        brackets(x,y,15,if (event?.shot == true && age < 480) CORAL else tint)
        if (!(event?.shot == true && age in 210..409 && (age/55)%2 == 0)) {
            monster(x-15,y-15-(tick/14%2),false,current.facing == Dir.LEFT,kind=current.kaiju,pet=s.island.partner(current.kaiju))
            if (s.expedition != null) outfit(s.style,x,y-(tick/14%2),current.facing==Dir.LEFT)
        }
        if (current[current.hero] == '~') {
            box(x-12,y+9,24,5,0x1466a1)
            box(x-12,y+9,12,1,0x92edff)
            box(x+2,y+11,11,1,0x92edff)
        }
        if (aim == null && !s.finished) {
            val f = current.facing
            arrow(x+f.dx*16,y+f.dy*16,f,tint)
        }
    }

    if (event != null && event.valid && age in 0..390) {
        if (age < 200) for ((i,p) in event.sweep.withIndex()) {
            val n = (age/32-i).coerceIn(0,4)
            if (n in 1..3) brackets(px(p),py(p),8+n*2,GOLD)
        }
        if (age > 70) for (p in event.smashed) {
            val t = (age-70)/320f
            for (j in 0..9) {
                val dx = (cos(j*2.4)*t*19).roundToInt()
                val dy = (sin(j*2.4)*t*14+30*t*(t-1)).roundToInt()
                val size = if (t < .6f) 4 else 2
                box(px(p)+dx,py(p)+dy,size,size,when(j%3) { 0 -> GOLD; 1 -> PAPER; else -> CORAL })
            }
        }
    }

    if (aim != null) {
        if (aim.flame.isNotEmpty()) {
            for (p in aim.flame) {
                brackets(px(p),py(p),14,0xff9354)
                flameIcon(px(p)-6,py(p)-6)
            }
            return
        }
        for (p in aim.sweep) {
            val c = if (city[p] == '*') CORAL else GOLD
            brackets(px(p),py(p),14,c)
            for (i in -3..3) for (j in listOf(-1,1)) box(px(p)+i,py(p)+j*i,2,2,c)
        }
        if (aim.skill == Skill.CHARGE) {
            val second = aim.after.hero
            brackets(px(second),py(second),14,GOLD)
        }
        val p = current.hero + aim.dir
        val c = if (!aim.valid || aim.shot || aim.after.result == Outcome.TAIL) CORAL else GREEN
        if (p.inside) {
            brackets(px(p),py(p),14,c)
            arrow(px(p),py(p),aim.dir,c,true)
        } else arrow(x+aim.dir.dx*15,y+aim.dir.dy*15,aim.dir,c,true)
        aim.bridge?.let { brackets(px(it),py(it),13,GREEN) }
    }
}
