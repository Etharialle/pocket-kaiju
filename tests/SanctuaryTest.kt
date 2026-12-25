package kaiju.pocket

import org.junit.Assert.*
import org.junit.Test

class SanctuaryTest {
    private fun solve(s: Session) {
        val path=s.contract!!.deal().route
        for (dir in path) assertTrue(s.move(dir))
        assertTrue(s.won)
    }

    @Test fun v03WinMigratesOnceAndSurvivesUndo() {
        val old="3,0,0|0|0000011111|||2|0,0,0,0,0,0||0|0||0|1"
        val game=Session(old)
        assertEquals(game.island.encode(),Session(old).island.encode())
        assertTrue(game.rescued)
        assertEquals(1,game.island.size)
        assertEquals(1,game.island.hearts(0))
        assertTrue(game.island.has(Trophy.PERFECT))
        val copy=Session(game.save())
        copy.undo()
        assertTrue(copy.move(Dir.RIGHT))
        assertEquals(game.save(),copy.save())
        copy.start(0,Kaiju.MOCHI)
        for (c in "UUURRRRUUR") copy.move(Dir.entries["URDL".indexOf(c)])
        assertTrue(copy.won)
        assertEquals(1,copy.island.size)
    }

    @Test fun v03RetainedScoresAndPartialExpedition() {
        val s=Session("3,1,0|0||||0|3,0,2,0,0,0|20261225:2:25|5|1|3047:0:3:25432:56:18:|1|1")
        assertEquals(10,s.island.size)
        assertEquals(6,s.journey!!.stage)
        assertTrue(s.island.has(Trophy.DAILY))
        val copy=Session(s.save())
        assertEquals(s.save(),copy.save())
        for (d in copy.journey!!.district().route) assertTrue(copy.move(d))
        assertEquals(11,copy.island.size)
        copy.key("i")
        copy.key("p")
        val restored=Session(copy.save())
        assertEquals(Page.ISLAND,restored.page)
        assertEquals(2,restored.island.hearts(10))
        restored.key("Escape")
        assertTrue(restored.selecting)
        restored.key("1")
        assertEquals(7,restored.journey!!.stage)
        assertEquals(11,restored.island.size)
        restored.key("e")
        restored.key("x")
        restored.key("Enter")
        assertEquals(11,Session(restored.save()).island.size)
    }

    @Test fun goalsAndDailyGrantOnlyDistinctWins() {
        val s=Session(today="20261225")
        // Swimming across avoids smashing the gold towers that Gentle Giant allows.
        val code=Contract.parse("021250")!!
        s.play(code)
        solve(s)
        assertTrue(s.island.has(Trophy.CLEAN))
        s.play(code)
        solve(s)
        assertEquals(1,s.island.size)
        val prev=s.save().split('|').take(13).joinToString("|")
        assertEquals(1,Session(prev).island.size)
        repeat(2) {
            s.play(s.daily,s.today)
            solve(s)
        }
        assertEquals(2,s.island.size)
        assertTrue(s.island.has(Trophy.DAILY))
        s.today="20261226"
        s.play(s.daily,s.today)
        solve(s)
        assertEquals(3,s.island.size)
        // Rescue the baby one turn too late for Speed Demon.
        val speed=Contract.parse("201252")!!
        s.play(speed)
        val start=s.city.hero
        val dir=Dir.entries.first { d ->
            val t=s.city.step(d)
            t.valid && t.after.step(d.back).after.hero==start
        }
        s.move(dir)
        s.move(dir.back)
        for (d in speed.deal().route) s.move(d)
        assertTrue(s.rescued)
        assertFalse(s.won)
        assertEquals(3,s.island.size)
    }

    @Test fun adultsKeepIdentityAndPlayWithCompatibleRules() {
        val s=Session()
        s.play(Contract.parse("031250")!!)
        solve(s)
        s.key("i")
        val pet=s.island.current!!
        repeat(5) { s.key("p") }
        s.key("Enter")
        assertEquals(2,s.island.hearts(0))
        assertFalse(s.island.grown(0))
        s.key("m")
        s.play(Contract.parse("161251")!!)
        solve(s)
        s.key("i")
        s.key("ArrowLeft")
        assertEquals(3,s.island.hearts(0))
        s.key("Enter")
        assertTrue(s.island.has(Trophy.GROWN))
        s.key("Enter")
        assertEquals(Page.HOME,s.page)
        assertEquals(pet,s.island.partner(s.selection.kaiju))
        val code=s.selection.code
        s.key("Enter")
        assertEquals(pet.kind,s.city.kaiju)
        assertEquals(code,s.contract!!.code)
        solve(s)
        val later=Session(s.save(),"20401225")
        assertEquals(pet.name,later.island.partner(later.city.kaiju)!!.name)
        assertEquals(s.island.encode(),later.island.encode())
        later.island.select(0)
        later.island.teamUp()
        assertEquals(-1,later.island.lead)
        assertTrue(later.island.grown(0))
    }

    @Test fun rosterIsCompleteDiverseAndBounded() {
        for (seed in 0..59) {
            val a=Sanctuary(seed)
            repeat(26) { a.welcome("G$it") }
            val pets=(0 until FAMILY_SIZE).map { a.resident(it)!! }
            assertEquals(24,pets.map { it.name }.distinct().size)
            assertEquals(Hue.entries.toSet(),pets.map { it.hue }.toSet())
            assertEquals(Mood.entries.toSet(),pets.map { it.mood }.toSet())
            for (group in pets.chunked(8)) assertEquals(1,group.count { it.mutation!=Mutation.NORMAL })
            assertEquals(Mutation.entries.toSet(),pets.map { it.mutation }.toSet())
            assertTrue(a.has(Trophy.FAMILY))
            assertTrue(a.has(Trophy.RARE))
            for (i in pets.indices) {
                a.select(i)
                a.grow(100)
                a.teamUp()
                assertEquals(i,a.lead)
                assertEquals(pets[i],a.partner(pets[i].kind))
            }
            val full=a.encode()
            repeat(100) { a.welcome("C$it") }
            assertEquals(full,a.encode())
            assertEquals(full,Sanctuary.decode(full)!!.encode())
        }
    }

    @Test fun furnitureAndTrophiesPersist() {
        val a=Sanctuary(438)
        a.itemIndex=Item.LIGHT.ordinal
        a.decorate()
        assertNull(a.on(Site.GARDEN))
        repeat(12) { a.welcome("E99-$it") }
        assertTrue(a.has(Trophy.BUILDER))
        assertEquals(Item.HUT,a.on(Site.HOME))
        assertEquals(Item.FLAG,a.on(Site.GARDEN))
        assertEquals(Item.BALL,a.on(Site.PLAY))
        a.decorate()
        assertEquals(Item.LIGHT,a.on(Site.GARDEN))
        a.itemIndex=Item.HUT.ordinal
        a.decorate()
        val copy=Sanctuary.decode(a.encode())!!
        assertNull(copy.on(Site.HOME))
        assertEquals(Item.LIGHT,copy.on(Site.GARDEN))
        assertEquals(Item.BALL,copy.on(Site.PLAY))
        assertTrue(copy.has(Trophy.BUILDER))
    }

    @Test fun everyTrophyCanBeEarnedInOneSave() {
        val s=Session(today="20261225")
        s.embark(Journey(3047,Kaiju.MOCHI))
        for (city in 1..10) {
            for (d in s.expedition!!.district().route) assertTrue(s.move(d))
            assertEquals(city,s.island.size)
            if (city<10) s.key("1")
        }
        s.play(s.daily,s.today)
        solve(s)
        for (i in 0..12) {
            s.play(Contract(i,Kaiju.BUBBLES,Goal.GENTLE,Difficulty.CALM))
            solve(s)
        }
        s.key("i")
        s.key("ArrowRight")
        s.key("Enter")
        val restored=Session(s.save())
        assertEquals(FAMILY_SIZE,restored.island.size)
        for (prize in Trophy.entries) assertTrue(prize.title,restored.island.has(prize))
        assertEquals(s.save(),restored.save())
    }

    @Test fun islandControlsAndAnimations() {
        for (height in listOf(466,524,650)) {
            val s=Session()
            val ui=Layout(height)
            val pixels=Pixels(WIDTH,height)
            s.key("i")
            pixels.render(s,ui)
            repeat(18) { s.island.welcome("G$it") }
            for (k in listOf("1","2","3","4")) {
                s.key(k)
                for (i in 0..8) {
                    s.clock+=755
                    s.key("ArrowRight")
                    if (k=="3") s.key("Enter")
                    pixels.render(s,ui)
                    for (b in ui.buttons(s)) assertTrue(b.toString(), b.x>=0 && b.x+b.w<=WIDTH &&
                        b.y>=0 && b.y+b.h<=height)
                }
            }
            s.key("2")
            val entry=ui.buttons(s).single { it.index==9 && it.y>ui.trayY }
            s.down(entry.x+10,entry.y+10,ui)
            s.up(entry.x+10,entry.y+10,ui)
            assertEquals(IslandTab.FAMILY,s.island.tab)
            assertEquals(9,s.island.focus)
            val moving=beach(s.island,ui.trayY,s.clock)
            assertNotEquals(moving,beach(s.island,ui.trayY,s.clock+1500))
            assertTrue(beach(s.island,ui.trayY,5500).any { it.greeting })
            s.down(moving[0].x,moving[0].feet-8,ui)
            s.up(moving[0].x,moving[0].feet-8,ui)
            assertEquals(moving[0].index,s.island.focus)
        }
    }
}
