package kaiju.pocket

import kotlin.math.abs

fun Pos.distance(p: Pos) = abs(x-p.x)+abs(y-p.y)
fun tilePos(index: Int) = Pos(index%8,index/8)

enum class Skill { NONE, TAIL, CHARGE, ROAR }
enum class Upgrade(val title: String, val detail: String, val tint: Int) {
    SCALES("Reinforced Scales", "Add a heart and fill it now.", CORAL),
    TAIL("Extra Vertebrae", "Reach two tiles on a turn.", GREEN),
    SWIM("Little Swimmer", "One more water step per city.", 0x6cddff),
    ROAR("Terrifying Roar", "Mute nearby tanks for 3 turns.", 0xe0a0ff),
    CHARGE("Thick Skull", "Rush through two buildings.", GOLD),
    ARMOR("Protective Instinct", "Block a hit near the baby.", 0xff9bbd),
    REGEN("Regeneration", "Heal a heart between cities.", 0xa4fb93)
}

// Costs are part of the simulated state, so inspecting a swipe never consumes a power.
data class Kit(
    val extended: Boolean = false, val charge: Boolean = false,
    val swims: Int = 0, val roars: Int = 0, val armor: Int = 0,
    val silenceAt: Pos? = null, val quiet: Int = 0
) {
    fun available(skill: Skill) = when (skill) {
        Skill.NONE -> true
        Skill.TAIL -> extended
        Skill.CHARGE -> charge
        Skill.ROAR -> roars > 0
    }

    fun spend(skill: Skill, swim: Boolean, at: Pos): Kit {
        if (skill == Skill.NONE && !swim && quiet == 0) return this
        return copy(
            swims = if (swim) swims-1 else swims,
            roars = if (skill == Skill.ROAR) roars-1 else roars,
            silenceAt = if (skill == Skill.ROAR) at else silenceAt,
            quiet = if (skill == Skill.ROAR) 3 else maxOf(0,quiet-1)
        )
    }

    fun silenced(p: Pos, next: Boolean = false) =
        quiet > (if (next) 1 else 0) && silenceAt != null && p.distance(silenceAt) <= 3
}

fun City.nearTanks() = tiles.indices.any { tiles[it].tank() && hero.distance(tilePos(it)) <= 3 }

enum class Enemy(val title: String, val armor: Int, val pattern: String) {
    MECH("Iron Guard",2,"Cannons alternate rows and columns."),
    GUNSHIP("Sky Lance",3,"Missiles strafe moving lanes."),
    RIVAL("Wild Fang",3,"Shock rings change their radius.")
}

data class Boss(val kind: Enemy, val pos: Pos, val hp: Int = kind.armor, val guard: Boolean = false) {
    // The marked area is the next volley. Striking cancels it and forces a recoil turn.
    fun threatens(target: Pos, moves: Int): Boolean {
        if (target == pos) return false
        val range = pos.distance(target)
        if (guard) return range == 1
        return when (kind) {
            Enemy.MECH -> if (moves%2==0) target.x == pos.x else target.y == pos.y
            Enemy.GUNSHIP -> (target.x + 2*moves + pos.y)%5 == 0
            Enemy.RIVAL -> range == 2 + moves%3
        }
    }
    fun afterHit(hit: Boolean): Boss? = when {
        hit && hp == 1 -> null
        hit -> copy(hp=hp-1,guard=true)
        guard -> copy(guard=false)
        else -> this
    }
}

const val FINAL_CITY = 10
val ports = listOf("Salt Pier","Low Bay","Old Locks","East Quay","Fort Zinc",
    "Rain Port","Blue Mile","Red Wharf","Star Dock","Cape Nova")
enum class Style(val title: String,val required: Int) {
    PLAIN("Original",0), BAND("Sun scarf",3), ROYAL("Crown",10)
}

data class Journey(
    val seed: Int, val kaiju: Kaiju,
    val hp: Int = if (kaiju == Kaiju.STATIC) 2 else 3,
    val perks: List<Upgrade> = emptyList(),
    val pastMoves: Int = 0, val ruins: Int = 0,
    val inputs: String = ""
) {
    val stage get() = 1 + perks.size
    fun count(perk: Upgrade) = perks.count { it == perk }
    val capacity get() = (if (kaiju==Kaiju.STATIC) 2 else 3) + count(Upgrade.SCALES)
    val kit get() = Kit(Upgrade.TAIL in perks, Upgrade.CHARGE in perks, count(Upgrade.SWIM),
        count(Upgrade.ROAR) + if (kaiju==Kaiju.STATIC) 1 else 0, count(Upgrade.ARMOR))
    val finalEnemy get() = if (seed%2 == 0) Enemy.GUNSHIP else Enemy.RIVAL
    val enemy get() = when(stage) {
        5 -> Enemy.MECH
        FINAL_CITY -> finalEnemy
        else -> null
    }
    val tier get() = when(stage) {
        in 1..3 -> Difficulty.CALM
        in 4..7 -> Difficulty.BOLD
        else -> Difficulty.WILD
    }

    fun availableUpgrades() = Upgrade.entries.filter {
        when (it) {
            Upgrade.TAIL, Upgrade.CHARGE -> it !in perks
            Upgrade.SWIM -> kaiju != Kaiju.BUBBLES && count(it)<2
            Upgrade.SCALES -> capacity < 6
            // Even an injured survivor has one heart. Further healing would be wasted.
            Upgrade.REGEN -> count(it) < capacity-1
            Upgrade.ROAR, Upgrade.ARMOR -> count(it)<5
        }
    }

    private val offers by lazy {
        val pool = availableUpgrades().map { it.ordinal }.toMutableList()
        Dice(seed*97 + stage*3141).shuffle(pool)
        pool.take(3).map { Upgrade.entries[it] }
    }
    fun choices(): List<Upgrade> = offers

    fun advance(end: City, perk: Upgrade): Journey {
        require(end.result == Outcome.RESCUED && stage<FINAL_CITY && perk in choices())
        val next = copy(perks=perks+perk,pastMoves=pastMoves+end.moves,
            ruins=ruins+end.wrecked,inputs="")
        val heal = next.count(Upgrade.REGEN) + if (perk==Upgrade.SCALES) 1 else 0
        return next.copy(hp=minOf(next.capacity,end.hp+heal))
    }

    fun encode(): String = listOf(seed,kaiju.ordinal,hp,perks.joinToString("") { it.ordinal.toString() },
        pastMoves,ruins,inputs).joinToString(":")

    companion object {
        fun decode(text: String): Journey? {
            val f = text.split(':')
            if (f.size != 7 || f[3].length >= FINAL_CITY) return null
            val seed = f[0].toIntOrNull()?.takeIf { it in 0..999999 } ?: return null
            val hero = Kaiju.entries.getOrNull(f[1].toIntOrNull() ?: return null) ?: return null
            val perks = f[3].map { Upgrade.entries.getOrNull(it-'0') ?: return null }
            val run = Journey(seed,hero,f[2].toIntOrNull() ?: return null,perks,
                f[4].toIntOrNull() ?: return null,f[5].toIntOrNull() ?: return null,f[6])
            return run.takeIf { it.hp in 1..it.capacity && it.pastMoves >= 0 && it.ruins >= 0 }
        }
    }

    // Expedition has no secondary failure condition. Use different generator profiles
    // for terrain variety, and verify the crossing again with a boss in place.
    fun district(): Stage {
        val kind = enemy
        val base = if (kaiju == Kaiju.STATIC) Kaiju.EMBER else kaiju
        val rng = Dice(seed*37 + stage*7247)
        repeat(if (kind==null) 1 else 24) {
            val profile = listOf(Goal.SPEED,Goal.UNTOUCHED,Goal.PEACE)[rng.pick(3)]
            val deal = Contract(rng.pick(10000),base,profile,tier).deal()
            val start = deal.district.start(kaiju).copy(hp=hp,kit=kit)
            if (kind == null) return Stage(start,deal.route)
            var p = start.hero
            val positions = deal.route.map { p += it; p.index }
                .filter { start.tiles[it] in ".+" }.toMutableList()
            rng.shuffle(positions)
            for (index in positions) {
                val armed = start.copy(boss=Boss(kind,tilePos(index)))
                fight(armed,deal.route)?.let { return Stage(armed,it) }
            }
        }
        return arena(requireNotNull(kind))
    }

    // If a generated ambush leaves no safe approach, use a short flanking route.
    private fun arena(kind: Enemy): Stage {
        val rows = listOf(".#..+.V.", ".#....#.", "....#.#.", "@......*", ".+....#.", "~~~=~~~~", ".#..H.#.", ".+....#.")
        val start = District("Arena",18,rows).start(kaiju).copy(hp=hp,kit=kit)
        for (x in 1..6) {
            val armed = start.copy(boss=Boss(kind,Pos(x,3)))
            fight(armed,List(7) { Dir.RIGHT })?.let { return Stage(armed,it) }
        }
        error("No safe arena route")
    }
}

data class Stage(val start: City, val route: List<Dir>)

// Insert a sequence of hits and evasive steps into a known route. Only return a
// witness after replaying it to the hatchling without spending a single heart.
private fun fight(start: City, path: List<Dir>): List<Dir>? {
    val route = mutableListOf<Dir>()
    var state = start
    fun move(d: Dir): Boolean {
        val t = state.step(d)
        if (!t.valid || t.shot || t.after.result == Outcome.TAIL) return false
        state = t.after
        route.add(d)
        return true
    }
    for (d in path) {
        while (state.boss?.pos == state.hero+d) {
            if (state.boss?.guard == true || !move(d)) return null
            if (state.boss == null) break
            val old = state
            val dodge = listOf(d.back,d.left,d.right).firstOrNull { side ->
                val t = old.step(side)
                if (!t.valid || t.shot || t.after.result != Outcome.PLAYING) false
                else {
                    val back = t.after.step(side.back)
                    back.valid && !back.shot && back.after.result == Outcome.PLAYING && back.after.hero == old.hero
                }
            } ?: return null
            if (!move(dodge) || !move(dodge.back)) return null
        }
        if (!move(d)) return null
    }
    return route.takeIf { state.result == Outcome.RESCUED && state.boss == null }
}
