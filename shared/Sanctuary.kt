package kaiju.pocket

import kotlin.random.Random

const val FAMILY_SIZE = 24
const val BEACH_SIZE = 6

enum class Mood(val title: String, val pace: Int, val greeting: String) {
    BOUNCY("Bouncy", 4, "One more jump!"),
    DREAMY("Dreamy", 1, "Five more minutes..."),
    CURIOUS("Curious", 3, "What's in the sand?"),
    SWEET("Sweet", 2, "A hug for you!")
}

enum class Hue(val title: String, val light: Int, val main: Int, val dark: Int, val spikes: Int) {
    MELON("Melon",0xffddb7,0xff8b60,0xdd4059,0xffea78),
    LAGOON("Lagoon",0xaffeef,0x4ae1ff,0x3382d0,0x9e73f0),
    PLUM("Plum",0xffccff,0xd48cff,0x9553e1,0x6affcb),
    LIME("Lime",0xfaffba,0xacf461,0x47b665,0xff9260),
    ROSE("Rose",0xffe7e4,0xff84ae,0xde468b,0xffed92),
    LEMON("Lemon",0xfff8ce,0xffd55e,0xe97e45,0xff7269)
}

enum class Mutation(val title: String) { NORMAL(""), WINGS("Star wings"), HORN("Ice horn"), BLOOM("Bloom") }

private val names = listOf("Peach","Finn","Fig","Sprig","Poppy","Sunny",
    "Bean","Dew","Plum","Fern","Petal","Luma",
    "Chai","Rio","Mika","Ivy","Ruby","Pico",
    "Suki","Tide","Nova","Kiwi","Rosie","Yuzu")

// A resident keeps the same appearance, temperament and move set at every age.
class Resident(val id: Int) {
    val name = names[id]
    val hue = Hue.entries[id%6]
    val mood = Mood.entries[id/6]
    val mutation = when(id) {
        4 -> Mutation.WINGS
        13 -> Mutation.HORN
        21 -> Mutation.BLOOM
        else -> Mutation.NORMAL
    }
    val kind = Kaiju.entries[(id+id/6)%3]
    val ability = when(kind) {
        Kaiju.MOCHI -> "Wide tail"
        Kaiju.EMBER -> "Fire breath"
        else -> "Swimmer"
    }
    val palette = mapOf('#' to INK, 'h' to hue.light, 'g' to hue.main, 'G' to hue.dark,
        's' to mix(hue.dark,INK,.4f), 'p' to hue.spikes, 'b' to 0xffefbd, 'r' to 0xff8081, 'w' to PAPER)
}

enum class Site(val title: String) { HOME("Habitat"), GARDEN("Decoration"), PLAY("Toy") }

enum class Item(val title: String, val site: Site, val needed: Int) {
    HUT("Shell hut", Site.HOME,1), BALL("Beach ball",Site.PLAY,2), FLAG("Bunting",Site.GARDEN,3),
    POND("Lily pond",Site.HOME,4), PINWHEEL("Pinwheel",Site.PLAY,5), FLOWERS("Sunflowers",Site.GARDEN,6),
    HOUSE("Tree house",Site.HOME,8), KITE("Koi kite",Site.PLAY,10), LIGHT("Beacon",Site.GARDEN,12)
}

enum class Trophy(val title: String, val goal: String, val color: Int) {
    FIRST("Welcome home","Bring home a hatchling.",GOLD),
    CLEAN("That Was Already Like That","Win without smashing a building.",GREEN),
    PERFECT("Star chaser","Earn three stars in one city.",0xffaa76),
    DAILY("Day tripper","Win a daily rescue.",0x7cdfff),
    RARE("One of a kind","Find a rare mutation.",0xec9bff),
    GROWN("All grown up","Raise a hatchling to adulthood.",0xff98a7),
    BUILDER("Island architect","Unlock all nine island items.",0xffbc81),
    VOYAGE("Safe passage","Finish a ten-city Expedition.",0xb9a8ff),
    FAMILY("Full house","Collect all 24 residents.",GOLD)
}

enum class IslandTab { FAMILY, ALBUM, BUILD, AWARDS }

class Sanctuary(private val seed: Int = Random.nextInt(1_000_000)) {
    // Shuffle once per save. Each eight arrivals include a different rare mutation.
    private val roster: List<Resident> = run {
        val rng = Dice(seed+91)
        val all = (0 until FAMILY_SIZE).map { Resident(it) }
        val rare = all.filter { it.mutation!=Mutation.NORMAL }.map { it.id }.toMutableList()
        val common = all.filter { it.mutation==Mutation.NORMAL }.map { it.id }.toMutableList()
        rng.shuffle(rare)
        rng.shuffle(common)
        for ((group,id) in rare.withIndex()) common.add(group*8+rng.pick(8),id)
        common.map { all[it] }
    }

    // Only the first 26 distinct wins affect growth. Never append an unbounded history.
    private val rescues = mutableListOf<String>()
    val size get() = minOf(rescues.size,FAMILY_SIZE)
    private var played = 0
    private var adults = 0
    private var prizes = 0
    private val placed = arrayOfNulls<Item>(Site.entries.size)
    var lead = -1
        private set
    var focus = 0
        private set
    var tab = IslandTab.FAMILY
    var itemIndex = 0
    var trophyIndex = 0
    var playTime = -10000
        private set
    var growTime = -10000
        private set
    val item get() = Item.entries[itemIndex]
    val trophy get() = Trophy.entries[trophyIndex]
    val current get() = resident(focus)
    val earned get() = Trophy.entries.count { has(it) }
    val unlocked get() = Item.entries.count { size >= it.needed }

    fun resident(i: Int): Resident? = if (i in 0 until size) roster[i] else null
    fun partner(kind: Kaiju) = resident(lead)?.takeIf { it.kind==kind }
    fun grown(i: Int) = i in 0 until size && adults and (1 shl i) != 0
    fun petted(i: Int) = i in 0 until size && played and (1 shl i) != 0
    fun hearts(i: Int) = if (i !in 0 until size) 0 else minOf(3,rescues.size-i+if (petted(i)) 1 else 0)
    fun has(t: Trophy) = prizes and (1 shl t.ordinal) != 0
    fun on(site: Site) = placed[site.ordinal]
    fun earnedFor(key: String) = rescues.indexOf(key)
    fun award(t: Trophy) { prizes = prizes or (1 shl t.ordinal) }

    fun welcome(key: String) {
        if (key in rescues || rescues.size >= FAMILY_SIZE+2) return
        rescues.add(key)
        if (rescues.size>FAMILY_SIZE) return
        select(size-1)
        award(Trophy.FIRST)
        if (current!!.mutation!=Mutation.NORMAL) award(Trophy.RARE)
        if (size==FAMILY_SIZE) award(Trophy.FAMILY)
        for (piece in Item.entries) {
            if (size==piece.needed && Item.entries.first { it.site==piece.site }==piece)
                placed[piece.site.ordinal]=piece
        }
        if (unlocked==Item.entries.size) award(Trophy.BUILDER)
    }

    fun select(index: Int) {
        if (index !in 0 until size) return
        focus = index
        tab = IslandTab.FAMILY
        playTime = -10000
        growTime = -10000
    }

    fun cycle(step: Int) {
        fun next(i: Int, n: Int) = (i+step+n)%n
        when(tab) {
            IslandTab.FAMILY -> if (size>0) select(next(focus,size))
            IslandTab.BUILD -> itemIndex=next(itemIndex,Item.entries.size)
            IslandTab.AWARDS -> trophyIndex=next(trophyIndex,Trophy.entries.size)
            IslandTab.ALBUM -> if (size>0) focus=next(focus,size)
        }
    }

    fun play(now: Int) {
        if (current==null) return
        played = played or (1 shl focus)
        playTime = now
    }

    fun grow(now: Int) {
        if (hearts(focus)<3 || grown(focus)) return
        adults = adults or (1 shl focus)
        award(Trophy.GROWN)
        growTime = now
    }

    fun teamUp() {
        if (grown(focus)) lead = if (lead==focus) -1 else focus
    }

    fun decorate() {
        if (item.needed>size) return
        placed[item.site.ordinal] = if (on(item.site)==item) null else item
    }

    fun encode() = listOf(seed,rescues.joinToString(","),played,adults,prizes,lead,focus,
        placed.joinToString(",") { (it?.ordinal ?: -1).toString() }).joinToString(":")

    companion object {
        fun decode(data: String): Sanctuary? {
            val f = data.split(':')
            if (f.size!=8) return null
            val seed = f[0].toIntOrNull()?.takeIf { it in 0..999999 } ?: return null
            val a = Sanctuary(seed)
            for (key in f[1].split(',').take(FAMILY_SIZE+2))
                if (key.length in 1..24 && key.all { it.isLetterOrDigit() || it=='-' }) a.welcome(key)
            val slots = (1 shl a.size)-1
            a.played = (f[2].toIntOrNull() ?: 0) and slots
            val grown = f[3].toIntOrNull() ?: 0
            for (i in 0 until a.size) if ((grown and (1 shl i))!=0 && a.hearts(i)==3) {
                a.adults = a.adults or (1 shl i)
                a.award(Trophy.GROWN)
            }
            a.prizes = a.prizes or ((f[4].toIntOrNull() ?: 0) and ((1 shl Trophy.entries.size)-1))
            a.lead = f[5].toIntOrNull()?.takeIf { a.grown(it) } ?: -1
            a.select(f[6].toIntOrNull() ?: 0)
            f[7].split(',').take(a.placed.size).forEachIndexed { i, id ->
                a.placed[i]=Item.entries.getOrNull(id.toIntOrNull() ?: -1)
                    ?.takeIf { it.site.ordinal==i && it.needed<=a.size }
            }
            return a
        }
    }
}
