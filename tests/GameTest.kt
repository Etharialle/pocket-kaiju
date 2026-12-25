package kaiju.pocket

import org.junit.Test
import org.junit.Assert.*

class GameTest {
    private fun room(vararg objects: Pair<Pos, Char>): City {
        val map = CharArray(64) { '.' }
        for ((p,c) in objects) map[p.index] = c
        return City(map.concatToString(), Pos(3,3))
    }

    @Test fun sweepAndBridge() {
        val c = room(Pos(2,4) to 'G', Pos(1,4) to '~', Pos(3,4) to '#')
        val t = c.step(Dir.RIGHT)
        assertEquals(listOf(Pos(3,4), Pos(2,4), Pos(2,3)), t.sweep)
        assertEquals(Pos(1,4), t.bridge)
        assertEquals('=',t.after[Pos(1,4)])
        assertEquals(2,t.after.wrecked)
        assertEquals('G',c[Pos(2,4)])
        assertTrue(c.step(Dir.UP).sweep.isEmpty())
        assertEquals(4,c.step(Dir.DOWN).sweep.size)
    }

    @Test fun dangerAndRescue() {
        val p = Pos(3,4)
        val c = room(p to '*')
        assertEquals(Outcome.TAIL, c.step(Dir.RIGHT).after.result)
        assertEquals(Outcome.RESCUED, c.step(Dir.DOWN).after.result)
        assertEquals(Outcome.HURT, room(Pos(0,2) to 'H').copy(hp=1).step(Dir.UP).after.result)
        assertEquals(3,room(Pos(0,2) to 'H',Pos(2,2) to '#').step(Dir.UP).after.hp)
        assertEquals(2,room(Pos(0,2) to 'H').step(Dir.UP).after.hp)
        val knock = room(Pos(3,2) to 'V', Pos(3,1) to '~').step(Dir.UP)
        assertEquals(1,knock.tanks)
        assertEquals(3,knock.after.hp)
        assertEquals('~',knock.after[Pos(3,1)])
        assertEquals('V',room(Pos(3,2) to 'V').step(Dir.UP).after[Pos(3,1)])
        val water = room(Pos(3,2) to '~')
        assertEquals(water,water.step(Dir.UP).after)
    }

    @Test fun gesturePreviewUndoAndPersistence() {
        val ui = Layout(512)
        val game = Session()
        game.start(0)
        val before = game.city
        game.down(44,ui.boardY+202,ui)
        game.drag(74,ui.boardY+202)
        assertEquals(Dir.RIGHT,game.preview!!.dir)
        game.drag(45,ui.boardY+202)
        game.up(45,ui.boardY+202,ui)
        assertEquals(before,game.city)
        game.down(94,ui.boardY+202,ui)
        val expected = game.preview!!.after
        game.up(94,ui.boardY+202,ui)
        assertEquals(expected,game.city)
        val copy = Session(game.save())
        assertEquals(game.city,copy.city)
        copy.undo()
        assertEquals(before,copy.city)
        copy.act(Action.GUIDE)
        assertFalse(copy.move(Dir.UP))
        assertEquals(before,copy.city)
    }

    // Enumerate monotone routes to verify a genuine three-star solution on every map.
    @Test fun allRescuesArePossible() {
        fun solve(c: City, left: Int): String? {
            if (c.result == Outcome.RESCUED) return ""
            if (c.hp < 3 || left <= 0 || c.result != Outcome.PLAYING) return null
            val goal = c.tiles.indexOf('*')
            if (kotlin.math.abs(goal%8 - c.hero.x) + kotlin.math.abs(goal/8 - c.hero.y) > left) return null
            for (d in Dir.entries) {
                val turn = c.step(d)
                if (turn.valid) solve(turn.after, left-1)?.let { return "URDL"[d.ordinal] + it }
            }
            return null
        }
        for ((i,level) in districts.withIndex()) for (kaiju in Kaiju.entries.take(3)) {
            val route = solve(level.start(kaiju),level.par)
            println("${level.name} $kaiju $route")
            assertNotNull("${level.name} $kaiju",route)
            val s = Session()
            s.start(i,kaiju)
            for (ch in route!!) s.move(Dir.entries["URDL".indexOf(ch)])
            assertEquals(3,s.stars())
            assertEquals(3,Session(s.save()).best[i])
            repeat(route.length) { s.undo() }
            assertEquals(level.start(kaiju),s.city)
        }
    }
}
