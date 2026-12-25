package kaiju.pocket

import kotlin.math.*

// Locations relative to the waterline. The island stretches vertically on taller phones.
private class Shore(height: Int) {
    val horizon = 71+(height-246)*2/5
    val center = (height+horizon)/2-1
    val radius = (height-horizon)/2-24
    val back = center-radius*48/100
}

data class Walker(val index: Int, val x: Int, val feet: Int, val left: Boolean,
                  val hop: Int, val sleeping: Boolean, val greeting: Boolean)

// Residents meet in pairs, then return to their own patch. Drawing and touch
// picking both sample the same motion. Time never changes the saved collection.
fun beach(a: Sanctuary,height: Int,clock: Int): List<Walker> {
    val coast=Shore(height)
    val first=a.focus/BEACH_SIZE*BEACH_SIZE
    val count=min(BEACH_SIZE,a.size-first)
    val time=clock/1000.0
    return List(count) { n ->
        val i=first+n
        val pet=a.resident(i)!!
        val row=n/3
        val col=n%3
        val wide=min(count-row*3,3)
        val phase=(time+row*6)%22.0
        val pair=if (wide==3 && phase>=11) 1 else 0
        val visit=if (wide>=2 && col in pair..pair+1)
            ((3.8-abs(phase%11.0-5.5))/2.4).coerceIn(0.0,1.0) else 0.0
        val direction=if (col==pair) 1 else -1
        val pace=pet.mood.pace
        val beat=time*pace*.54+i*3.8
        val playing=clock-a.playTime in 0..1700 && i==a.focus
        val asleep=!playing && visit==0.0 && pet.mood==Mood.DREAMY && cos(beat)<-.70
        val wander=sin(beat)*if (wide==1) 49 else 17
        val base=144+(col*2-wide+1)*36
        val x=base+(wander*(1-visit)+direction*22*visit).roundToInt()
        val lane=if (row==0) 9 else coast.radius*53/100+7
        val feet=coast.center+lane+(sin(beat*.67)*6*(1-visit)).roundToInt()
        val hop=when {
            playing -> abs(sin(time*9))*11
            asleep -> 0.0
            pet.mood==Mood.BOUNCY -> abs(sin(time*6))*5
            else -> abs(sin(time*pace*2.3))*2
        }
        Walker(i,x,feet,if (visit>0) direction<0 else cos(beat)<0,hop.toInt(),asleep,visit>.96)
    }
}

fun Pixels.seascape(a: Sanctuary,height: Int,clock: Int) {
    val tick=clock/50
    val c=Shore(height)
    val horizon=c.horizon
    val y=c.center
    val r=c.radius
    for (j in 0 until horizon step 2) {
        val t=j.toFloat()/horizon
        box(0,j,WIDTH,2,if (t<.6f) mix(0x384db1,0xee92bc,t/.6f) else mix(0xee92bc,0xffdc86,(t-.6f)/.4f))
    }
    val sun=horizon-13
    oval(198,sun,23,23,0xffb57a)
    oval(198,sun,19,19,0xfff7b2)
    for (i in 0..3) box(176,sun+4+i*4,45,1,0xffbc88)
    for (n in 0..6) {
        val x=((n*103+tick/8)%368)-40
        val row=horizon-6-(n*19)%(horizon-54)
        for (i in 0..3) {
            val u=x+i*8
            val h=3+(i*8+n*5)%9
            oval(u,row,h+4,h,0xffcdbd)
            oval(u,row+2,h+3,h-1,0xf3a9c1)
        }
        box(x-20,row+3,49,2,0xffdcc0)
    }
    for (i in 0..2) {
        val x=87+i*20
        val v=horizon-17-(i%2)*9
        for (d in -4..4) dot(x+d,v+abs(abs(d)-2)/2+if (tick/10%2==i%2) 0 else abs(d)/3,0x724d86)
    }
    for (k in 0..1) for (x in 0 until WIDTH step 2) {
        val h=2+(10+7*sin(x*.12+k)+4*cos(x*.28))*(1+cos(x*.052+k))/2
        val rise=(h*(if (k==0) 1.25 else .77)).toInt()
        box(x,horizon-rise,2,rise,if (k==0) 0x9a72aa else 0x54518b)
    }
    for (v in horizon until height step 2) {
        val t=(v-horizon).toFloat()/(height-horizon)
        box(0,v,WIDTH,2,if (t<.6f) mix(0x3cbdd3,0x147fb0,t/.6f) else mix(0x147fb0,0x10497e,(t-.6f)/.4f))
    }
    box(0,horizon,WIDTH,2,0xffdfaf)
    for (n in 0..145) {
        val v=horizon+3+(n*107+n*n*5)%(height-horizon-4)
        val x=(n*89+tick/4%310)%310-10
        val color=when {
            abs(x-195)<24 -> 0xffdc9e
            (n+tick/7)%5==0 -> 0x8df2f1
            else -> 0x34b4cc
        }
        box(x,v,n*7%13+2,1,color)
        if (n%6==1) box(x-3,v+1,5,1,color)
    }
    // Scalloped shoreline, foam, tidal sand and grass terraces.
    fun land(rx: Int, ry: Int, dy: Int, color: Int) {
        for (v in -ry..ry) {
            val p=v.toDouble()/ry
            val width=(rx*sqrt(1-p*p)).roundToInt()
            val ripple=sin(v*.18)*3+sin(v*.41)*1.7
            val l=144-width+ripple.toInt()
            box(l,y+dy+v,2*width+(cos(v*.21)*4).toInt(),1,color)
        }
    }
    land(134,r+12,6,0x1dbccd)
    land(130,r+8+tick/14%2,6,0xa1f8da)
    land(127,r+5,5,0xfff2b6)
    land(124,r+4,4,0xe09960)
    land(124,r+2,1,0xffc26c)
    land(122,r,0,0xffdf91)
    land(111,r-7,0,0xecad66)
    land(111,r-7,-3,0x449464)
    land(110,r-7,-6,0xaeee72)
    land(106,r-10,-6,0x80d477)
    for (n in 0..118) {
        val dx=n*83%201-100
        val dy=(n*41+n*n*11)%(2*r)-r
        if (dx*dx/10000.0+dy*dy/(r-12.0).pow(2)>1) continue
        val x=144+dx
        val top=y-6+dy
        if (n%5==1) {
            box(x,top,1,4,0x48a86a)
            box(x-2,top+1,5,1,0x48a86a)
            box(x-1,top-2,3,3,if (n%3==0) 0xff7b83 else 0xfff7aa)
        } else {
            box(x,top,4,2,if (n%2==0) 0x65c674 else 0xabeb72)
            dot(x+4,top-1,0x5bbc74)
        }
    }
    for (i in 0..14) {
        val angle=i*2.4
        val x=144+(116*cos(angle)).toInt()
        val v=y+((r-3)*sin(angle)).toInt()
        box(x,v,3,2,0xffb368)
        box(x+4,v-2,2,1,PAPER)
    }
    palm(49,c.back+13,2,tick)
    palm(232,c.back+11,2,tick+15)
    palm(253,c.back+23,1,tick)
    for (side in listOf(-1,1)) {
        val base=144+side*91
        val ground=y+r/4
        for (i in -2..2) {
            val x=base+i*5
            val v=ground-abs(i)*2+(i+2)%2*6
            oval(x,v,5,3,0x298663)
            oval(x,v-2,4,3,0x48b362)
            box(x-3,v-4,4,2,0xc4f674)
            if (i%2==0) {
                box(x-2,v-6,5,3,0xff687b)
                box(x-1,v-7,3,5,0xff687b)
                dot(x,v-5,0xfff586)
            }
        }
    }
    if (a.on(Site.HOME) in listOf(Item.HUT,Item.HOUSE)) {
        for (i in 0..5) {
            val x=89+i*6
            val v=c.back+6+(sin(i*.45)*7).toInt()+i
            oval(x,v+1,3,2,0x67af61)
            oval(x,v,3,1,0xffdf8e)
        }
    }
    val crowd=beach(a,height,clock)
    val playing=clock-a.playTime in 0..1700
    a.on(Site.HOME)?.let { furnishing(it,88,c.back,tick) }
    a.on(Site.GARDEN)?.let { furnishing(it,198,c.back,tick) }
    val toy=a.on(Site.PLAY)
    if (toy!=null && !playing) furnishing(toy,144,c.back-5,tick)
    for (p in crowd) {
        val kid=a.resident(p.index)!!
        val adult=a.grown(p.index)
        val x=p.x
        val feet=p.feet-p.hop
        val top=feet-if (adult) 28 else 17
        oval(x,p.feet,if (adult) 14 else 10,3,0x439969)
        monster(x-if (adult) 15 else 10,top,!adult,p.left,1,kid.kind,kid)
        if (p.index==a.focus && a.tab==IslandTab.FAMILY) {
            arrow(x,top-7-tick/8%2,Dir.DOWN,GOLD)
            if (clock-a.growTime in 0..1500) {
                for (n in 0..6) twinkle(x+(cos(n*5.0)*19).toInt(),top+8+(sin(n*5.0+tick*.1)*19).toInt(),PAPER)
            }
        }
        val bubble=x+if (p.left) -16 else 10
        when {
            p.greeting || (p.index==a.focus && playing) ||
                (kid.mood==Mood.SWEET && tick/24%6==p.index%6) -> heart(bubble-3,top-8)
            p.sleeping -> text("Z",bubble,top-6,PAPER,shadow=INK)
            kid.mood==Mood.CURIOUS && tick/28%5==p.index%5 -> text("?",bubble,top-6,PAPER,shadow=INK)
        }
    }
    if (toy!=null && playing) {
        val p=crowd.first { it.index==a.focus }
        val t=(clock-a.playTime)/1700.0
        val f=sin(PI*t)
        val x=144+((p.x+(if (p.left) -21 else 21)-144)*f).roundToInt()
        val v=c.back-5+((p.feet-c.back)*f-abs(sin(PI*2*t))*27).roundToInt()
        furnishing(toy,x,v,tick*3,small=true)
    }
    if (crowd.isEmpty()) {
        oval(144,y+10,16,4,0x42996d)
        box(141,y-9,6,19,0x985540)
        panel(121,y-20,46,23,0x723755,3)
        panel(123,y-18,42,18,0xffbd73,2)
        heart(138,y-15)
    }
    // A tiny beach crab and two tide pools.
    val crab=116+(sin(tick*.04)*20).toInt()
    val v=y+r-2
    box(crab-5,v,11,4,0xff594f)
    for (d in listOf(-1,1)) {
        box(crab+d*7-1,v-tick/7%2-2,3,4,0xfb6245)
        box(crab+d*3-1,v-2,2,2,INK)
        box(crab+d*4,v+4,2,2,0xbe5950)
        oval(144+d*93,y+r*3/5,6,3,0x57c9c3)
    }
}
