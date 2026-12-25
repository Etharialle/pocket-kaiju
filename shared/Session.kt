package kaiju.pocket

import kotlin.math.abs
import kotlin.random.Random

enum class Page { HOME, GAME, GUIDE, DISTRICTS, RESTART, CODE, ROUTE, GEAR, ABANDON, ISLAND }
enum class Action {
    UNDO, RESTART, GUIDE, MAP, CLOSE, CONFIRM, NEXT, LEVEL1, LEVEL2, LEVEL3,
    MOCHI, EMBER, BUBBLES, PREV, GOAL, NEXT_GOAL, DIFFICULTY, CODE, ROLL, PLAY, DAILY,
    CLASSIC, RESUME, FIRE, RETRY, DIGIT0, DIGIT1, DIGIT2, DIGIT3, DIGIT4, DIGIT5,
    DIGIT6, DIGIT7, DIGIT8, DIGIT9, ERASE, APPLY,
    EXPEDITION, LAUNCH, PREV_HERO, NEXT_HERO, OUTFIT, ABANDON, RETIRE, GEAR,
    LONG_TAIL, CHARGE, ROAR, PICK1, PICK2, PICK3,
    ISLAND, FAMILY, ALBUM, BUILD, AWARDS, BACKWARD, FORWARD, PET, GROW, TEAM, PLACE, INSPECT
}

data class Record(val stars: Int, val moves: Int)

class Session(saved: String = "", var today: String = "19700101") {
    val island: Sanctuary
    private var islandOrigin = Page.HOME
    private var pickedIndex = -1
    private val rescueKey get() = when {
        aboard -> "E${journey!!.seed}-${journey!!.stage}"
        day.isNotEmpty() -> "D$day"
        contract!=null -> "G${contract!!.code}"
        else -> "C$level"
    }
    val arrival get() = if (won) island.resident(island.earnedFor(rescueKey)) else null
    // This slot survives starting a Classic, free play or daily puzzle.
    var journey: Journey? = null
        private set
    private var aboard = false
    val expedition get() = if (aboard) journey else null
    val ended get() = aboard && finished && (!rescued || journey?.stage == FINAL_CITY)
    val underway get() = journey != null && !ended
    var recruit = Kaiju.MOCHI
        private set
    var style = Style.PLAIN
        private set
    var recordStage = 0
        private set
    var skill = Skill.NONE
        private set
    val selecting get() = aboard && rescued && !ended
    val routeHero get() = if (underway) journey!!.kaiju else recruit
    var level = 0
        private set
    var district = districts[0]
        private set
    var city = district.start()
        private set
    var opening = city
        private set
    var contract: Contract? = null
        private set
    var day = ""
        private set
    var selection = Contract(Random.nextInt(10000),Kaiju.MOCHI,Goal.GENTLE,Difficulty.CALM)
        private set
    var typed = ""
        private set
    var fire = false
        private set
    val daily get() = Contract.daily(today)
    val records = mutableMapOf<String,Record>()
    val personal = IntArray(Goal.entries.size)
    val best = IntArray(districts.size)
    val goal get() = contract?.goal
    val highScore get() = when {
        day.isNotEmpty() -> records[day]?.stars ?: 0
        contract != null -> personal[contract!!.goal.ordinal]
        else -> best[level]
    }
    var page = Page.HOME
        private set
    private var guideOrigin = Page.GAME
    val menuGuide get() = page==Page.GUIDE && guideOrigin==Page.HOME
    var hasRun = false
        private set
    val finished get() = city.result != Outcome.PLAYING
    val rescued get() = city.result == Outcome.RESCUED
    fun objectiveMet(state: City = city) = goal?.met(opening,state,district.par) ?: true
    val won get() = rescued && objectiveMet()
    var clock = 0
    val history = mutableListOf<Turn>()
    var preview: Turn? = null
        private set
    var animation: Turn? = null
        private set
    var playedAt = -10000
        private set
    var pressed: Action? = null
        private set
    val elapsed get() = clock - playedAt
    val canMove get() = !finished && page == Page.GAME
    var revision = 0
        private set

    private var downAt: Pos? = null
    private var dragged = false
    val pointing get() = downAt != null

    init {
        val parts = saved.split('|')
        val savedIsland = Sanctuary.decode(parts.getOrNull(13).orEmpty())
        // The same legacy save must show the same residents before the first v0.4 write.
        island = savedIsland ?: if (saved.isEmpty()) Sanctuary() else Sanctuary((saved.hashCode() ushr 1)%1000000)
        fun loadStars(part: Int, output: IntArray) {
            parts.getOrNull(part)?.split(',')?.take(output.size)?.forEachIndexed { i, v ->
                output[i] = v.toIntOrNull()?.coerceIn(0,3) ?: 0
            }
        }
        // The original three fields still describe a complete v0.1 save.
        if (parts.size >= 3) {
            loadStars(0,best)
            loadStars(6,personal)
            for (item in parts.getOrNull(7).orEmpty().split(',')) {
                val fields = item.split(':')
                if (fields.size != 3 || fields[0].length != 8) continue
                val stars = fields[1].toIntOrNull() ?: continue
                val moves = fields[2].toIntOrNull() ?: continue
                records[fields[0]] = Record(stars,moves)
            }
            recordStage = parts.getOrNull(8)?.toIntOrNull()?.coerceIn(0,10) ?: 0
            style = Style.entries.getOrNull(parts.getOrNull(9)?.toIntOrNull() ?: 0)
                ?.takeIf { it.required <= recordStage } ?: Style.PLAIN
            journey = Journey.decode(parts.getOrNull(10).orEmpty())
            val code = Contract.parse(parts.getOrNull(3).orEmpty())
            val date = parts.getOrNull(4).orEmpty().takeIf { it.length == 8 && it.toIntOrNull() != null }.orEmpty()
            val monster = Kaiju.entries.getOrNull(parts.getOrNull(5)?.toIntOrNull() ?: 0)
                ?.takeIf { it != Kaiju.STATIC } ?: Kaiju.MOCHI
            if (parts.getOrNull(12) == "0") {
                page = Page.HOME
            } else if (parts.getOrNull(11) == "1" && journey != null) {
                embark(journey!!)
            } else {
                if (code == null) start(parts[1].toIntOrNull()?.takeIf { it in districts.indices } ?: 0,monster)
                else play(code,date)
                for (ch in parts[2]) {
                    val n = ch - '0'
                    if (n !in 0..7 || !move(Dir.entries[n%4],n>=4)) break
                }
            }
            clearEffect()
            if (savedIsland==null) importWins()
            if (parts.getOrNull(14) in listOf("1","2")) {
                islandOrigin = if (parts[14]=="2" && won && hasRun) Page.GAME else Page.HOME
                page = Page.ISLAND
            }
        }
    }

    // Older saves retain best scores, not a history of every generated city.
    private fun importWins() {
        for (i in best.indices) if (best[i]>0) island.welcome("C$i")
        for (i in personal.indices) if (personal[i]>0 && !(won && day.isEmpty() && goal?.ordinal==i))
            island.welcome("Gpast$i")
        for ((date,score) in records) if (score.stars>0) {
            island.welcome("D$date")
            island.award(Trophy.DAILY)
        }
        for (stage in 1..recordStage) {
            val run = journey
            val known = run!=null && (stage<run.stage || stage==run.stage && aboard && rescued)
            island.welcome(if (known) "E${run.seed}-$stage" else "Epast-$stage")
        }
        if (recordStage==10) island.award(Trophy.VOYAGE)
        if (3 in best || 3 in personal || records.values.any { it.stars==3 }) island.award(Trophy.PERFECT)
    }

    fun save(): String {
        val steps = if (aboard) "" else history.joinToString("") {
            (it.dir.ordinal + if (it.flame.isEmpty()) 0 else 4).toString()
        }
        val scores = records.keys.sorted().takeLast(32).joinToString(",") {
            val score = records.getValue(it)
            "$it:${score.stars}:${score.moves}"
        }
        return listOf(best.joinToString(","),level,steps,contract?.code.orEmpty(),day,
            city.kaiju.ordinal,personal.joinToString(","),scores,recordStage,style.ordinal,
            journey?.encode().orEmpty(),if (aboard) 1 else 0,if (hasRun) 1 else 0,island.encode(),
            if (page!=Page.ISLAND) 0 else if (islandOrigin==Page.GAME) 2 else 1).joinToString("|")
    }

    fun embark(run: Journey) {
        val next = run.district()
        journey = run.copy(inputs="")
        aboard = true
        recruit = run.kaiju
        contract = null
        day = ""
        level = (run.stage-1)%3
        opening = next.start
        val tiles = opening.tiles.replaceRange(opening.hero.index,opening.hero.index+1,"@")
        district = District(ports[run.stage-1],next.route.size,tiles.chunked(8))
        reset()
        for (c in run.inputs) {
            val n = c.digitToIntOrNull(20) ?: break
            skill = Skill.entries[maxOf(0,n/4-1)]
            if (!move(Dir.entries[n%4],n/4==1)) break
        }
        clearEffect()
    }

    private fun disembark() {
        if (ended) journey = null
        aboard = false
    }

    private fun useSkill(power: Skill) {
        if (!aboard || finished || !city.kit.available(power)) return
        fire = false
        skill = if (skill == power) Skill.NONE else power
        page = Page.GAME
    }

    private fun choose(index: Int) {
        val run = expedition ?: return
        if (!selecting) return
        embark(run.advance(city,run.choices()[index]))
    }

    fun stars() = if (!won) 0 else 1 + (if (city.hp == 3) 1 else 0) + (if (city.moves <= district.par) 1 else 0)

    private fun clearEffect() {
        animation = null
        playedAt = -10000
        fire = false
        skill = Skill.NONE
        cancel()
    }

    fun start(index: Int, monster: Kaiju = Kaiju.MOCHI) {
        disembark()
        level = index
        contract = null
        day = ""
        selection = selection.copy(kaiju=monster)
        district = districts[index]
        opening = district.start(monster)
        reset()
    }

    fun play(contract: Contract, date: String = "") {
        disembark()
        this.contract = contract
        day = date
        if (date.isEmpty()) selection = contract
        level = contract.number%3
        district = contract.deal().district
        opening = district.start(contract.kaiju)
        reset()
    }

    private fun reset() {
        history.clear()
        hasRun = true
        city = opening
        page = Page.GAME
        clearEffect()
        revision++
    }

    private fun record() {
        val score = stars()
        val objective = goal
        if (day.isNotEmpty()) {
            val prev = records[day]
            if (prev == null || score > prev.stars || (score == prev.stars && city.moves < prev.moves))
                records[day] = Record(score,city.moves)
        } else if (objective != null) {
            personal[objective.ordinal] = maxOf(personal[objective.ordinal],score)
        } else best[level] = maxOf(best[level],score)
    }

    fun move(d: Dir, blast: Boolean = fire): Boolean {
        if (!canMove) return false
        cancel()
        val t = city.step(d,blast,skill)
        playedAt = clock
        animation = t
        if (!t.valid) return false
        fire = false
        history.add(t)
        city = t.after
        if (aboard) {
            val run = journey!!
            val mode = if (blast) 1 else if (skill==Skill.NONE) 0 else 1+skill.ordinal
            journey = run.copy(inputs=run.inputs+(mode*4+d.ordinal).digitToChar(20))
            if (rescued) recordStage = maxOf(recordStage,run.stage)
        } else if (won) record()
        if (won) {
            island.welcome(rescueKey)
            if (city.wrecked==0) island.award(Trophy.CLEAN)
            if (day.isNotEmpty()) island.award(Trophy.DAILY)
            if (!aboard && stars()==3) island.award(Trophy.PERFECT)
            if (aboard && ended) island.award(Trophy.VOYAGE)
        }
        skill = Skill.NONE
        revision++
        return true
    }

    fun undo() {
        if (aboard || history.isEmpty()) return
        city = history.removeAt(history.lastIndex).before
        clearEffect()
        revision++
    }

    private fun roll() {
        selection = selection.copy(number=(selection.number + Random.nextInt(1,10000)) % 10000)
    }

    fun act(action: Action) {
        cancel()
        if (page==Page.ISLAND) {
            islandAction(action)
            return
        }
        when (action) {
            Action.ISLAND -> {
                islandOrigin = page
                island.tab = IslandTab.FAMILY
                if (page==Page.GAME && won) island.select(island.earnedFor(rescueKey))
                page = Page.ISLAND
                revision++
            }
            Action.EXPEDITION -> {
                if (!underway) recruit = selection.kaiju
                page = Page.ROUTE
                skill = Skill.NONE
                fire = false
            }
            Action.PREV_HERO, Action.NEXT_HERO -> if (!underway) {
                val count = if (recordStage >= 5) 4 else 3
                recruit = Kaiju.entries[(recruit.ordinal+(if (action==Action.PREV_HERO) count-1 else 1))%count]
            }
            Action.OUTFIT -> {
                val available = Style.entries.filter { it.required<=recordStage }
                style = available[(style.ordinal+1)%available.size]
                revision++
            }
            Action.LAUNCH -> if (page == Page.ROUTE) {
                if (underway) embark(journey!!) else embark(Journey(Random.nextInt(1000000),recruit))
            }
            Action.ABANDON -> if (underway) page = Page.ABANDON
            Action.RETIRE -> if (page == Page.ABANDON) {
                journey = null
                if (aboard) {
                    aboard = false
                    hasRun = false
                    history.clear()
                    city = districts[0].start()
                    level = 0
                    clearEffect()
                }
                revision++
                page = Page.ROUTE
            }
            Action.GEAR -> if (aboard && !finished) page = Page.GEAR
            Action.LONG_TAIL -> useSkill(Skill.TAIL)
            Action.CHARGE -> useSkill(Skill.CHARGE)
            Action.ROAR -> useSkill(Skill.ROAR)
            Action.PICK1, Action.PICK2, Action.PICK3 -> choose(action.ordinal-Action.PICK1.ordinal)
            Action.UNDO -> undo()
            Action.GUIDE -> { guideOrigin = page; page = Page.GUIDE }
            Action.MAP -> { page = Page.HOME; fire = false; skill = Skill.NONE }
            Action.CLOSE -> page = when (page) {
                Page.GUIDE -> guideOrigin
                Page.HOME -> if (hasRun && !ended) Page.GAME else Page.HOME
                Page.DISTRICTS, Page.CODE, Page.ROUTE -> Page.HOME
                Page.ABANDON -> Page.ROUTE
                else -> Page.GAME
            }
            Action.RESTART -> if (!aboard && history.isNotEmpty()) page = Page.RESTART
            Action.CONFIRM, Action.RETRY -> if (!aboard) reset()
            Action.NEXT -> when {
                aboard -> page = Page.ROUTE
                day.isNotEmpty() -> page = Page.HOME
                contract != null -> { selection = contract!!; roll(); play(selection) }
                level == districts.lastIndex -> page = Page.HOME
                else -> start(level+1,city.kaiju)
            }
            Action.LEVEL1, Action.LEVEL2, Action.LEVEL3 -> start(action.ordinal - Action.LEVEL1.ordinal,selection.kaiju)
            Action.MOCHI, Action.EMBER, Action.BUBBLES ->
                selection = selection.copy(kaiju=Kaiju.entries[action.ordinal-Action.MOCHI.ordinal])
            Action.PREV, Action.GOAL, Action.NEXT_GOAL -> {
                val count = Goal.entries.size
                val step = if (action == Action.PREV) count-1 else 1
                selection = selection.copy(goal=Goal.entries[(selection.goal.ordinal+step)%count])
            }
            Action.DIFFICULTY -> selection = selection.copy(difficulty=Difficulty.entries[(selection.difficulty.ordinal+1)%3])
            Action.CODE -> { typed = ""; page = Page.CODE }
            in Action.DIGIT0..Action.DIGIT9 -> if (typed.length < 6) typed += (action.ordinal-Action.DIGIT0.ordinal).toString()
            Action.ERASE -> typed = typed.dropLast(1)
            Action.APPLY -> Contract.parse(typed)?.let { selection = it; page = Page.HOME }
            Action.ROLL -> roll()
            Action.PLAY -> play(selection)
            Action.DAILY -> play(daily,today)
            Action.CLASSIC -> page = Page.DISTRICTS
            Action.RESUME -> if (hasRun && !ended) page = Page.GAME
            Action.FIRE -> if (canMove && city.kaiju == Kaiju.EMBER && city.cooldown == 0) {
                skill = Skill.NONE
                fire = !fire
                if (animation?.problem != null) animation = null
            }
            else -> Unit
        }
    }

    private fun islandAction(action: Action) {
        when (action) {
            Action.CLOSE -> page=islandOrigin
            Action.MAP -> page=Page.HOME
            Action.FAMILY -> island.tab=IslandTab.FAMILY
            Action.ALBUM -> island.tab=IslandTab.ALBUM
            Action.BUILD -> island.tab=IslandTab.BUILD
            Action.AWARDS -> island.tab=IslandTab.AWARDS
            Action.BACKWARD,Action.FORWARD -> island.cycle(if (action==Action.BACKWARD) -1 else 1)
            Action.PET -> island.play(clock)
            Action.GROW -> island.grow(clock)
            Action.PLACE -> island.decorate()
            Action.TEAM -> if (island.grown(island.focus)) {
                island.teamUp()
                if (island.lead>=0) {
                    selection = selection.copy(kaiju=island.current!!.kind)
                    page = Page.HOME
                }
            }
            else -> return
        }
        revision++
    }

    fun key(key: String) {
        if (page==Page.ISLAND) {
            val action = when (key) {
                "1" -> Action.FAMILY
                "2" -> Action.ALBUM
                "3" -> Action.BUILD
                "4" -> Action.AWARDS
                "m" -> Action.MAP
                "Escape","Backspace","i" -> Action.CLOSE
                "ArrowLeft","a" -> Action.BACKWARD
                "ArrowRight","d" -> Action.FORWARD
                "p" -> if (island.tab==IslandTab.FAMILY) Action.PET else return
                "Enter" -> when (island.tab) {
                    IslandTab.FAMILY -> when {
                        island.size==0 -> Action.MAP
                        island.grown(island.focus) -> Action.TEAM
                        else -> Action.GROW
                    }
                    IslandTab.ALBUM -> Action.FAMILY
                    IslandTab.BUILD -> Action.PLACE
                    IslandTab.AWARDS -> Action.FORWARD
                }
                else -> return
            }
            act(action)
            return
        }
        if (key=="i" && (page==Page.HOME || page==Page.GAME && won)) {
            act(Action.ISLAND)
            return
        }
        if (page == Page.ROUTE) {
            when (key) {
                "ArrowLeft" -> act(Action.PREV_HERO)
                "ArrowRight" -> act(Action.NEXT_HERO)
                "Enter" -> act(Action.LAUNCH)
                "x" -> act(Action.ABANDON)
                "c" -> act(Action.OUTFIT)
                "m", "Escape", "Backspace" -> act(Action.CLOSE)
            }
            return
        }
        if (page == Page.GEAR || (aboard && page == Page.GAME)) {
            when (key) {
                "m" -> act(Action.MAP)
                "e" -> act(Action.EXPEDITION)
                "Escape", "Backspace" -> when {
                    page == Page.GEAR -> act(Action.CLOSE)
                    fire -> act(Action.FIRE)
                    skill != Skill.NONE -> useSkill(Skill.NONE)
                    else -> act(Action.EXPEDITION)
                }
                "g" -> act(if (page==Page.GEAR) Action.CLOSE else Action.GEAR)
                "q" -> act(Action.ROAR)
                "t" -> act(Action.LONG_TAIL)
                "x" -> act(Action.CHARGE)
                "1","2","3" -> if (selecting) choose(key.toInt()-1)
                "Enter" -> if (ended) act(Action.EXPEDITION)
                else -> if (page == Page.GAME && !finished && key !in listOf("r","z","u")) {
                    moveKey(key)
                }
            }
            return
        }
        if (page == Page.CODE) {
            when (key) {
                "Escape" -> act(Action.CLOSE)
                "Backspace" -> act(Action.ERASE)
                "Enter" -> act(Action.APPLY)
                else -> if (key.length == 1 && key[0] in '0'..'9')
                    act(Action.entries[Action.DIGIT0.ordinal+key.toInt()])
            }
            return
        }
        if (page == Page.HOME) {
            when(key) {
                "1","2","3" -> act(Action.entries[Action.MOCHI.ordinal+key.toInt()-1])
                "ArrowLeft" -> act(Action.PREV)
                "ArrowRight" -> act(Action.NEXT_GOAL)
                "ArrowUp","ArrowDown" -> act(Action.DIFFICULTY)
                "Enter" -> act(Action.PLAY)
                "r" -> act(Action.ROLL)
                "d" -> act(Action.DAILY)
                "e" -> act(Action.EXPEDITION)
                "c" -> act(Action.CODE)
                "m" -> act(Action.CLASSIC)
                "Escape","Backspace" -> act(Action.RESUME)
                "h","?" -> act(Action.GUIDE)
            }
            return
        }
        if (page != Page.GAME) {
            if (key in listOf("Escape", "h", "?", "Backspace")) act(Action.CLOSE)
            else if (key == "Enter" && page == Page.RESTART) act(Action.CONFIRM)
            else if (key == "Enter" && page == Page.ABANDON) act(Action.RETIRE)
            else if (key == "Enter" && page == Page.GUIDE) act(Action.CLOSE)
            else if (page == Page.DISTRICTS && key in listOf("1","2","3"))
                start(key.toInt()-1,selection.kaiju)
            return
        }
        moveKey(key)
    }

    private fun moveKey(key: String) {
        when (key) {
            "w","ArrowUp" -> move(Dir.UP)
            "s","ArrowDown" -> move(Dir.DOWN)
            "a","ArrowLeft" -> move(Dir.LEFT)
            "d","ArrowRight" -> move(Dir.RIGHT)
            "z","u","Backspace" -> undo()
            "r" -> act(if (finished) Action.CONFIRM else Action.RESTART)
            "h","?" -> act(Action.GUIDE)
            "m" -> act(Action.MAP)
            "f" -> act(Action.FIRE)
            "Escape" -> if (fire) act(Action.FIRE) else act(Action.MAP)
            "Enter" -> if (finished) act(if (won) Action.NEXT else Action.CONFIRM)
        }
    }

    fun down(x: Int, y: Int, ui: Layout) {
        cancel()
        val button = ui.buttons(this).firstOrNull { it.contains(x,y) }
        pressed = button?.action
        pickedIndex = button?.index ?: -1
        if (!canMove || pressed != null || x !in 0 until WIDTH || y !in ui.boardY-6..ui.boardY+262) return
        downAt = Pos(x,y)
        val dx = (x-BOARD_X) / TILE - city.hero.x
        val dy = (y-ui.boardY) / TILE - city.hero.y
        if (abs(dx) + abs(dy) == 1 && x in 16..271 && y in ui.boardY until ui.boardY+256) {
            preview = city.step(direction(dx,dy),fire,skill)
        }
    }

    fun drag(x: Int, y: Int) {
        val start = downAt ?: return
        val dx = x-start.x
        val dy = y-start.y
        val distance = maxOf(abs(dx), abs(dy))
        if (distance >= 12) dragged = true
        if (dragged) {
            val d = if (distance < 10) null else direction(dx,dy)
            if (d != preview?.dir) preview = d?.let { city.step(it,fire,skill) }
        }
    }

    fun up(x: Int, y: Int, ui: Layout) {
        val target = pressed
        if (target==Action.INSPECT && page==Page.ISLAND) {
            val b = ui.buttons(this).firstOrNull { it.action==target && it.index==pickedIndex && it.contains(x,y) }
            if (b!=null) {
                when {
                    y<ui.trayY || island.tab==IslandTab.ALBUM -> island.select(b.index)
                    island.tab==IslandTab.BUILD -> island.itemIndex=b.index
                    island.tab==IslandTab.AWARDS -> island.trophyIndex=b.index
                }
                revision++
            }
        } else if (target != null) {
            if (ui.buttons(this).any { it.action == target && it.contains(x,y) }) act(target)
        } else if (downAt != null) {
            drag(x,y)
            preview?.dir?.let { move(it) }
        }
        cancel()
    }

    fun cancel() {
        pressed = null
        downAt = null
        preview = null
        dragged = false
    }
}
