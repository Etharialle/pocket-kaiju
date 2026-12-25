package kaiju.pocket

import org.junit.Assert.*
import org.junit.Test

class GeneratorTest {
    @Test fun everyCombinationHasAThreeStarRoute() {
        val distinct = mutableSetOf<String>()
        var fallback = 0
        for (k in Kaiju.entries.take(3)) for (g in Goal.entries) for (d in Difficulty.entries) {
            for (i in 0..29) {
                val contract = Contract((i*353)%10000,k,g,d)
                val deal = contract.deal()
                val district = deal.district
                val start = district.start(k)
                if (deal.route.size == 7) fallback++
                distinct.add(start.tiles)
                assertEquals(contract, Contract.parse(contract.code))
                assertTrue(start.homes > 0 && start.tanks > 0)
                var p = start
                for (dir in deal.route) {
                    val turn = p.step(dir)
                    assertTrue("$contract illegal step",turn.valid)
                    p = turn.after
                }
                assertTrue("$contract missed objective",g.met(start,p,district.par))
                assertEquals(contract.toString(),Outcome.RESCUED,p.result)
                assertEquals(contract.toString(),3,p.hp)
                assertTrue(p.moves <= district.par)
            }
        }
        println("${distinct.size} distinct cities, $fallback fallbacks")
        assertTrue(distinct.size > 1550)
        assertTrue(fallback < 20)
    }

    @Test fun dailyUsesStableCodes() {
        for (day in 1..28) {
            val key = "202602" + day.toString().padStart(2,'0')
            val daily = Contract.daily(key)
            assertEquals(daily.deal(),Contract.parse(daily.code)!!.deal())
            assertEquals(daily.deal(),Contract.daily(key).deal())
        }
        assertNull(Contract.parse("540000"))
        assertNull(Contract.parse("-10001"))
    }

    @Test fun specialAbilities() {
        val city = District("Test",10,listOf(
            "....*...", "..#.....", "..V.....", "...~....",
            "..@G~...", "........", "........", "........"))
        val swimmer = city.start(Kaiju.BUBBLES)
        assertFalse(swimmer.step(Dir.RIGHT).valid)
        assertTrue(swimmer.copy(hero=Pos(2,3)).step(Dir.RIGHT).valid)
        assertFalse(swimmer.step(Dir.UP,true).valid)
        val ember = city.start(Kaiju.EMBER)
        val blast = ember.step(Dir.UP,true)
        assertEquals(3,blast.flame.size)
        assertEquals(1,blast.tanks)
        assertEquals(0,blast.after.homes)
        assertEquals(ember.hero,blast.after.hero)
        assertEquals(2,blast.after.cooldown)
        assertFalse(blast.after.step(Dir.UP,true).valid)
        val ready = blast.after.step(Dir.UP).after.step(Dir.UP).after
        assertTrue(ready.step(Dir.LEFT,true).valid)
        assertFalse(ready.copy(hero=Pos(4,1)).step(Dir.UP,true).valid)
    }
}
