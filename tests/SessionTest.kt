package kaiju.pocket

import org.junit.Assert.*
import org.junit.Test

class SessionTest {
    private val date = "20261225"
    private fun solve(s: Session) {
        val route = s.contract!!.deal().route
        for (dir in route) assertTrue(s.move(dir))
        assertTrue(s.won)
        assertEquals(3,s.stars())
        println("${s.contract!!.code} " + route.joinToString("") { "URDL"[it.ordinal].toString() })
    }

    @Test fun allSixGoalsHaveFailureCases() {
        val start = districts[0].start()
        val late = start.copy(moves=11)
        val flattened = start.copy(tiles=start.tiles.replace('#',':'))
        val disarmed = start.copy(tiles=start.tiles.replace('H',':'))
        assertFalse(Goal.GENTLE.met(start,flattened,10))
        assertTrue(Goal.GENTLE.met(start,start.copy(tiles=start.tiles.replace('G',':')),10))
        assertFalse(Goal.ANGRY.met(start,start,10))
        assertTrue(Goal.ANGRY.met(start,disarmed,10))
        assertFalse(Goal.SPEED.met(start,late,10))
        assertFalse(Goal.UNTOUCHED.met(start,start.copy(hp=2),10))
        assertFalse(Goal.URBAN.met(start,flattened,10))
        assertTrue(Goal.URBAN.met(start,flattened.copy(tiles=flattened.tiles.replace('G',':')),10))
        assertFalse(Goal.PEACE.met(start,disarmed,10))
    }

    @Test fun dailySurvivesMidnightAndDoesNotMixWithFreePlay() {
        val s = Session(today=date)
        s.act(Action.DAILY)
        val original = s.contract!!
        assertEquals("159039",original.code)
        s.today = "20261226"
        assertNotEquals(original,s.daily)
        solve(s)
        val save = s.save()
        val restored = Session(save,s.today)
        assertEquals(save,restored.save())
        assertEquals(3,restored.records.getValue(date).stars)
        assertTrue(restored.personal.all { it==0 })
        restored.act(Action.RETRY)
        assertEquals(original,restored.contract)
        restored.act(Action.MAP)
        restored.act(Action.DAILY)
        assertEquals(restored.daily,restored.contract)
        assertEquals(0,restored.highScore)
        restored.play(original)
        solve(restored)
        assertEquals(3,restored.personal[original.goal.ordinal])
        assertEquals(1,restored.records.size)
    }

    @Test fun codeEntryAndReplay() {
        for ((i,goal) in Goal.entries.withIndex()) {
            val contract = Contract(1250+i,Kaiju.entries[i%3],goal,Difficulty.entries[(i+1)%3])
            val s = Session()
            s.key("c")
            for (digit in contract.code) s.key(digit.toString())
            s.key("Enter")
            assertEquals(contract,s.selection)
            s.key("Enter")
            solve(s)
            val restored = Session(s.save())
            assertEquals(s.city,restored.city)
            assertEquals(3,restored.highScore)
            restored.undo()
            assertFalse(restored.finished)
            restored.act(Action.RETRY)
            assertEquals(s.opening,restored.city)
            restored.act(Action.MAP)
            restored.act(Action.RESUME)
            assertTrue(restored.canMove)
        }
    }

    @Test fun oldSaveAndFlameReplay() {
        val legacy = Session("2,3,0|0|0001")
        assertEquals(4,legacy.city.moves)
        assertEquals(2,legacy.best[0])
        assertEquals(Kaiju.MOCHI,legacy.city.kaiju)
        legacy.start(0,Kaiju.EMBER)
        legacy.act(Action.FIRE)
        val ui = Layout(466)
        legacy.down(128,300,ui)
        legacy.drag(128,230)
        val expected = legacy.preview!!.after
        assertEquals(3,legacy.preview!!.flame.size)
        legacy.up(128,230,ui)
        assertEquals(expected,legacy.city)
        val restored = Session(legacy.save())
        assertEquals(expected,restored.city)
        assertEquals(2,restored.city.cooldown)
        restored.undo()
        assertEquals(legacy.opening,restored.city)
    }

    @Test fun menuControlsFitShortAndTallDisplays() {
        for (height in listOf(466,512,590,650)) {
            val ui = Layout(height)
            val s = Session()
            for (action in listOf(Action.MAP,Action.CODE,Action.CLOSE,Action.GUIDE,Action.CLOSE,
                    Action.CLASSIC,Action.LEVEL1,Action.MAP,Action.EMBER,Action.PLAY,Action.GUIDE,
                    Action.CLOSE,Action.MAP,Action.EXPEDITION,Action.LAUNCH,Action.PICK1,Action.GEAR,Action.CLOSE,
                    Action.GUIDE,Action.CLOSE,Action.EXPEDITION,Action.ABANDON,Action.CLOSE,Action.LAUNCH)) {
                s.act(action)
                if (action==Action.LAUNCH && s.expedition!!.stage==1 && s.recordStage==0) {
                    for (dir in s.expedition!!.district().route) assertTrue(s.move(dir))
                    s.clock+=500
                }
                Pixels(WIDTH,height).render(s,ui)
                val controls = ui.buttons(s)
                for (b in controls) {
                    assertTrue(b.x>=0 && b.x+b.w<=WIDTH && b.y>=0 && b.y+b.h<=height)
                    for (other in controls) if (b!=other) {
                        assertTrue("Overlap ${b.action} ${other.action}",
                            b.x+b.w<=other.x || b.y+b.h<=other.y || b.x>=other.x+other.w || b.y>=other.y+other.h)
                    }
                }
            }
        }
    }
}
