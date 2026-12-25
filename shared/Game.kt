package kaiju.pocket

import kotlin.math.abs

const val N = 8

data class Pos(val x: Int, val y: Int) {
    val inside get() = x in 0 until N && y in 0 until N
    val index get() = y * N + x
    operator fun plus(d: Dir) = Pos(x + d.dx, y + d.dy)
}

enum class Dir(val dx: Int, val dy: Int) {
    UP(0,-1), RIGHT(1,0), DOWN(0,1), LEFT(-1,0);
    val back get() = entries[(ordinal + 2) % 4]
    val left get() = entries[(ordinal + 3) % 4]
    val right get() = entries[(ordinal + 1) % 4]
}

data class District(val name: String, val par: Int, val rows: List<String>) {
    init {
        require(rows.size == N && rows.all { it.length == N })
        require(rows.joinToString("").count { it == '@' } == 1)
        require(rows.joinToString("").count { it == '*' } == 1)
    }
    fun start(kaiju: Kaiju = Kaiju.MOCHI): City {
        val tiles = rows.joinToString("")
        val i = tiles.indexOf('@')
        return City(tiles.replace('@','.'), Pos(i % N, i / N), kaiju = kaiju)
    }
}

// # apartments, + park, G gold tower, ~ canal, = bridge, H/V tanks by firing axis.
val districts = listOf(
    District("Dockside", 10, listOf(
        "#.+.~.##",
        "..#.~.*.",
        "+...~.#.",
        ".#.G~..+",
        "...+~#H.",
        "#H..~..#",
        ".@.#~.+.",
        "+..#~.#."
    )),
    District("Neon Mile", 14, listOf(
        ".#~..~.*",
        "+.~.V~.#",
        "..~##~..",
        "#.~.G~.+",
        ".G~..~#.",
        "..~#H~..",
        ".H~.#~V.",
        "@.~+.~.#"
    )),
    District("High Tide", 14, listOf(
        "#...V.#*",
        ".V#.#.H.",
        "+...#..+",
        "~~~~~~~~",
        ".#~.G#..",
        "..~#.#H#",
        ".G~.V..+",
        "@.~...#."
    ))
)

fun Char.tank() = this == 'H' || this == 'V'
fun Char.building() = this == '#' || this == 'G'
enum class Outcome { PLAYING, RESCUED, HURT, TAIL }
enum class Kaiju(val title: String, val power: String, val color: Int) {
    MOCHI("Mochi", "Wide tail sweeps smash whole corners.", GREEN),
    EMBER("Ember", "Breathe fire up to three tiles away.", 0xff9268),
    BUBBLES("Bubbles", "Swim canals. Gold towers stay put.", 0x7bdfff),
    STATIC("Static", "Two hearts. Free roar every city.", 0xe8a7ff)
}

data class City(
    val tiles: String, val hero: Pos, val facing: Dir = Dir.UP,
    val hp: Int = 3, val moves: Int = 0, val wrecked: Int = 0,
    val result: Outcome = Outcome.PLAYING, val kaiju: Kaiju = Kaiju.MOCHI,
    val cooldown: Int = 0,
    val kit: Kit = Kit(), val boss: Boss? = null
) {
    operator fun get(p: Pos) = if (p.inside) tiles[p.index] else ' '
    fun aimedAt(p: Pos): List<Dir> = Dir.entries.filter { d ->
        var q = p + d
        while (q.inside && !get(q).building() && !get(q).tank()) q += d
        get(q) == (if (d.dx == 0) 'V' else 'H') && !kit.silenced(q)
    }
}

data class Shove(val from: Pos, val dest: Pos, val vertical: Boolean, val sunk: Boolean)

data class Turn(
    val before: City, val dir: Dir, val after: City,
    val sweep: List<Pos> = emptyList(), val smashed: List<Pos> = emptyList(),
    val bridge: Pos? = null, val tanks: Int = 0, val shoves: List<Shove> = emptyList(),
    val problem: String? = null, val flame: List<Pos> = emptyList(),
    val skill: Skill = Skill.NONE, val bossHit: Boolean = false,
    val bossShot: Boolean = false, val guarded: Boolean = false
) {
    val shot get() = after.hp < before.hp
    val valid get() = problem == null
}

// The same pure function drives aim previews, animations, replays and undo.
fun City.step(d: Dir, fire: Boolean = false, skill: Skill = Skill.NONE): Turn {
    val front = hero + d
    val slam = !fire && boss != null && front == boss.pos
    val charge = skill == Skill.CHARGE
    val to = when {
        fire || slam -> hero
        charge -> front + d
        else -> front
    }
    fun blocked(msg: String) = Turn(this, d, this, problem = msg)
    if (result != Outcome.PLAYING) return blocked("Round over")
    if (skill != Skill.NONE && (fire || !kit.available(skill))) return blocked("Not ready")
    if (slam && boss.guard) return blocked("Dodge first")
    if (charge && (slam || !get(front).building() || !get(to).building() ||
            (kaiju == Kaiju.BUBBLES && get(front) == 'G'))) return blocked("Need two towers")
    if (skill == Skill.ROAR && !nearTanks()) return blocked("No tanks nearby")
    if (!fire && get(to) == '*' && boss != null) return blocked("Boss still up")
    if (!to.inside) return blocked("City limits")
    if (fire && (kaiju != Kaiju.EMBER || cooldown > 0)) return blocked("Fire not ready")
    val swim = !fire && !slam && get(to) == '~' && kaiju != Kaiju.BUBBLES
    if (swim && kit.swims == 0) return blocked("Deep water")
    if (!fire && get(to) == 'G' && kaiju == Kaiju.BUBBLES) return blocked("Solid tower")
    val flame = mutableListOf<Pos>()
    if (fire) {
        var p = hero + d
        while (p.inside && flame.size < 3) {
            if (get(p) == '*') return blocked("Baby in range")
            flame.add(p)
            p += d
        }
        if (flame.isEmpty()) return blocked("City limits")
    }
    val oldTail = facing.back
    val newTail = d.back
    val sweep = when {
        fire || slam || d == facing -> emptyList()
        kaiju != Kaiju.MOCHI -> if (d == facing.back) emptyList() else listOf(hero + newTail)
        d == facing.back -> listOf(hero + d.left, hero + d.right, hero + d + d.left, hero + d + d.right)
        else -> listOf(hero + oldTail, hero + oldTail + newTail, hero + newTail)
    }.filter { it.inside }.toMutableList()
    if (skill == Skill.TAIL) {
        if (sweep.isEmpty()) return blocked("Turn to sweep")
        val far = sweep.map { p -> Pos(p.x*2-hero.x,p.y*2-hero.y) }
        sweep.addAll(far.filter { it.inside })
    }
    val bossHit = boss != null && !boss.guard && (slam || boss.pos in sweep || boss.pos in flame)
    val nextBoss = boss?.afterHit(bossHit)
    val map = tiles.toCharArray()
    val smashed = mutableListOf<Pos>()
    val shoves = mutableListOf<Shove>()
    var madeBridge: Pos? = null
    var tanks = 0
    var hitBaby = false
    var damage = 0
    // Gold towers beside a canal always fall across it. A sideways tail hit works too.
    fun strike(p: Pos, push: Dir) {
        val tile = map[p.index]
        when (tile) {
            '*' -> hitBaby = true
            '#', 'G' -> {
                if (tile == 'G' && kaiju == Kaiju.BUBBLES) return
                damage++
                if (tile == 'G') {
                    val water = listOf(push, push.left, push.right, push.back)
                        .map { p + it }.firstOrNull { it.inside && map[it.index] == '~' }
                    if (water != null) {
                        map[water.index] = '='
                        madeBridge = water
                    }
                }
            }
            'H', 'V' -> {
                val dest = p + push
                if (fire) {
                    tanks++
                } else if (dest.inside && map[dest.index] in ".+:=" && dest != to && dest != hero && dest != boss?.pos) {
                    map[dest.index] = tile
                    shoves.add(Shove(p,dest,tile == 'V',false))
                } else {
                    tanks++
                    if (dest.inside && map[dest.index] == '~') shoves.add(Shove(p,dest,tile == 'V',true))
                    if (dest.inside && map[dest.index].tank()) {
                        map[dest.index] = ':'
                        smashed.add(dest)
                        tanks++
                    }
                }
            }
            else -> return
        }
        map[p.index] = ':'
        smashed.add(p)
    }
    for (p in sweep) {
        val away = if (p.x == hero.x) {
            if (p.y < hero.y) Dir.UP else Dir.DOWN
        } else if (p.x < hero.x) Dir.LEFT else Dir.RIGHT
        strike(p, away)
    }
    val rescue = !fire && get(to) == '*'
    if (fire) flame.forEach { strike(it,d) }
    else if (!rescue && !slam) {
        if (charge) strike(front,d)
        strike(to,d)
    }
    val moved = copy(tiles = map.concatToString(), hero = to, facing = if (fire || slam) facing else d,
        moves = moves + 1, wrecked = wrecked + damage,
        kit = kit.spend(skill,swim,hero), boss = nextBoss,
        cooldown = if (fire) 2 else (cooldown - 1).coerceAtLeast(0))
    // Reaching the baby ends the turn before the volley. Each exposed lane costs one heart.
    val bossShot = boss != null && !bossHit && boss.threatens(to,moves)
    val incoming = moved.aimedAt(to).size + if (bossShot) 1 else 0
    val guarded = incoming > 0 && kit.armor > 0 && to.distance(tilePos(tiles.indexOf('*'))) <= 1 + kit.armor
    val health = if (rescue || hitBaby) hp else (hp - incoming + if (guarded) 1 else 0).coerceAtLeast(0)
    val outcome = when {
        hitBaby -> Outcome.TAIL
        rescue -> Outcome.RESCUED
        health == 0 -> Outcome.HURT
        else -> Outcome.PLAYING
    }
    return Turn(this, d, moved.copy(hp = health, result = outcome), sweep, smashed, madeBridge, tanks, shoves,
        flame = flame, skill = skill, bossHit = bossHit, bossShot = bossShot, guarded = guarded)
}

fun direction(dx: Int, dy: Int) =
    if (abs(dx) > abs(dy)) (if (dx < 0) Dir.LEFT else Dir.RIGHT)
    else if (dy < 0) Dir.UP else Dir.DOWN
