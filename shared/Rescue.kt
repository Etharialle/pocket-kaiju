package kaiju.pocket

enum class Goal(val title: String, val rule: String) {
    GENTLE("Gentle Giant", "Spare all homes. Gold towers are OK."),
    ANGRY("Angry Mama", "Take out every tank before rescue."),
    SPEED("Speed Demon", "Reach the baby within the move goal."),
    UNTOUCHED("Untouchable", "Keep all three hearts."),
    URBAN("Urban Renewal", "Flatten all buildings, even gold."),
    PEACE("Pacifist", "Leave all tanks intact. Shoves OK.");

    fun met(start: City, city: City, par: Int): Boolean = when (this) {
        GENTLE -> city.homes == start.homes
        ANGRY -> city.tanks == 0
        SPEED -> city.moves <= par
        UNTOUCHED -> city.hp == 3
        URBAN -> city.tiles.none { it.building() }
        PEACE -> city.tanks == start.tanks
    }

    fun status(start: City, city: City, par: Int): String = when (this) {
        GENTLE -> "${start.homes-city.homes} homes hit / spare them all"
        ANGRY -> when (city.tanks) {
            0 -> "All clear! Rescue the baby."
            1 -> "Destroy the last tank."
            else -> "${city.tanks} tanks left / destroy them"
        }
        SPEED -> "Rescue in $par moves or less"
        UNTOUCHED -> "Keep all hearts / ${city.hp} of 3"
        URBAN -> when (val left = city.tiles.count { it.building() }) {
            0 -> "All clear! Rescue the baby."
            1 -> "Flatten the last building."
            else -> "$left buildings left / flatten all"
        }
        PEACE -> "Keep tanks safe / ${city.tanks} of ${start.tanks}"
    }
}
val City.homes get() = tiles.count { it == '#' }
val City.tanks get() = tiles.count { it.tank() }
enum class Difficulty(val title: String) { CALM("Calm"), BOLD("Bold"), WILD("Wild") }

// A six-digit city code carries the full ruleset. A date is only used to choose today's code.
data class Contract(val number: Int, val kaiju: Kaiju, val goal: Goal, val difficulty: Difficulty) {
    init { require(number in 0..9999 && kaiju != Kaiju.STATIC) }
    val code: String get() {
        val preset = goal.ordinal * 9 + difficulty.ordinal * 3 + kaiju.ordinal
        return (preset*10000 + number).toString().padStart(6,'0')
    }
    companion object {
        fun parse(code: String): Contract? {
            if (code.length != 6 || code.any { it !in '0'..'9' }) return null
            val preset = code.take(2).toInt()
            if (preset >= 54) return null
            return Contract(code.takeLast(4).toInt(), Kaiju.entries[preset%3],
                Goal.entries[preset/9], Difficulty.entries[preset/3%3])
        }
        fun daily(date: String): Contract {
            val rng = Dice(date.toInt() xor 0x65ea2a)
            return Contract(rng.pick(10000), Kaiju.entries[rng.pick(3)],
                Goal.entries[rng.pick(6)], Difficulty.entries[rng.pick(3)])
        }
    }
}

fun String.prettyDate() = take(4) + "-" + substring(4,6) + "-" + takeLast(2)

// Integer-only shuffle so Kotlin/JVM and Kotlin/JS deal the same map.
internal class Dice(seed: Int) {
    private var state = if (seed == 0) 1 else seed
    fun pick(n: Int): Int {
        var x = state
        x = x xor (x shl 13)
        x = x xor (x ushr 17)
        x = x xor (x shl 5)
        state = x
        return (x ushr 1) % n
    }

    fun shuffle(values: MutableList<Int>) {
        for (i in values.lastIndex downTo 1) {
            val j = pick(i+1)
            val tmp = values[i]
            values[i] = values[j]
            values[j] = tmp
        }
    }
}

data class Deal(val district: District, val route: List<Dir>)

// Construct a possible crossing, then play it with the real rules after adding obstacles.
// Keep the route as a test witness. It is never drawn or used to steer the player.
fun Contract.deal(): Deal {
    val dice = Dice(code.toInt() + 31843)
    val tier = difficulty.ordinal
    var reserve: Deal? = null
    repeat(8) {
        val transform = dice.pick(8)
        fun pos(x: Int,y: Int): Pos {
            val u = if (transform and 1 == 0) x else 7-x
            val v = if (transform and 2 == 0) y else 7-y
            return if (transform and 4 == 0) Pos(u,v) else Pos(v,u)
        }
        val map = CharArray(64) { '.' }
        val canals = when {
            tier == 2 || tier == 1 && dice.pick(2)==0 -> listOf(2,5)
            else -> listOf(3+dice.pick(2))
        }
        val startY = dice.pick(4)
        val endY = 5+dice.pick(3)
        val startX = dice.pick(2)
        val endX = 7-dice.pick(2)
        val spawn = pos(startX,startY)
        val baby = pos(endX,endY)
        val route = mutableListOf<Dir>()
        val trail = mutableSetOf<Int>()
        var here = spawn
        var x = startX
        var y = startY
        fun walk(targetX: Int, targetY: Int) {
            while (x != targetX || y != targetY) {
                if (x != targetX && (y == targetY || dice.pick(2)==0)) x++
                else y += if (targetY > y) 1 else -1
                val there = pos(x,y)
                route.add(direction(there.x-here.x,there.y-here.y))
                trail.add(there.index)
                here = there
            }
        }
        for (column in canals) {
            for (row in 0..7) map[pos(column,row).index] = '~'
            val gate = 1+dice.pick(6)
            walk(column-1,gate)
            if (here == spawn) return@repeat
            if (kaiju != Kaiju.BUBBLES) map[here.index] = 'G'
            else if (goal != Goal.URBAN) {
                val decorative = pos(column-1,(gate+4)%8)
                if (decorative != spawn && decorative.index !in trail) map[decorative.index] = 'G'
            }
            walk(column+1,gate)
        }
        walk(endX,endY)
        if (route.size < 8 || route.size > 19) return@repeat
        map[baby.index] = '*'
        val order = (0..63).filter { it != spawn.index && map[it] == '.' }.toMutableList()
        dice.shuffle(order)
        val par = route.size + if (goal == Goal.SPEED) 0 else 2-tier
        fun simulate(): City? {
            var city = City(map.concatToString(),spawn,kaiju=kaiju)
            val start = city
            for (d in route) {
                val turn = city.step(d)
                if (!turn.valid || turn.after.hp != 3) return null
                city = turn.after
            }
            return city.takeIf { it.result == Outcome.RESCUED && goal.met(start,it,par) }
        }
        if (simulate() == null) return@repeat
        val homesWanted = if (goal == Goal.URBAN) 4+tier else 8+dice.pick(5)
        for (i in order) {
            if (map.count { it == '#' } == homesWanted) break
            if (goal == Goal.URBAN && i !in trail) continue
            map[i] = '#'
            if (goal == Goal.GENTLE && simulate() == null) map[i] = '.'
        }
        val gunsWanted = if (goal == Goal.ANGRY) tier+1 else tier+2
        var guns = 0
        for (i in order) {
            if (guns >= gunsWanted) break
            if (map[i] != '.') continue
            val first = if (dice.pick(2)==0) 'V' else 'H'
            map[i] = first
            if (simulate() == null) {
                map[i] = if (first == 'H') 'V' else 'H'
                if (simulate() == null) {
                    map[i] = '.'
                    continue
                }
            }
            guns++
        }
        if (guns == 0) return@repeat
        dice.shuffle(order)
        for (i in order.filter { map[it]=='.' && it !in trail }.take(5+dice.pick(3))) map[i] = '+'
        if (simulate() == null) return@repeat
        map[spawn.index] = '@'
        val district = District("City " + number.toString().padStart(4,'0'),par,map.concatToString().chunked(8))
        val deal = Deal(district,route)
        if (guns == gunsWanted) return deal
        reserve = deal
    }
    return reserve ?: fallback()
}

// Bounded fallback with a guaranteed lane. A tank on the path gets shoved into water.
private fun Contract.fallback(): Deal {
    val tiles = CharArray(64) { '.' }
    val y = 1 + number%6
    for (i in 0..7) tiles[8*i+4] = '~'
    val start = 8*y
    tiles[start] = '@'
    tiles[start+7] = '*'
    if (kaiju != Kaiju.BUBBLES) tiles[start+3] = 'G'
    if (goal == Goal.ANGRY) tiles[start+2] = 'V' else tiles[0] = 'H'
    if (goal == Goal.URBAN) tiles[start+5] = '#' else tiles[63] = '#'
    return Deal(District("City " + number.toString().padStart(4,'0'),7,tiles.concatToString().chunked(8)),
        List(7) { Dir.RIGHT })
}
