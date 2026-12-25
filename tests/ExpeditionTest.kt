package kaiju.pocket

import org.junit.Assert.*
import org.junit.Test

class ExpeditionTest {
    @Test fun saveAtEveryUpgradeAndPlayOtherModes() {
        var session = Session()
        session.embark(Journey(3047,Kaiju.MOCHI))
        for (stage in 1..10) {
            val run = session.expedition!!
            val path = run.district().route
            println("$stage " + path.joinToString("") { "URDL"[it.ordinal].toString() })
            for (d in path) assertTrue(session.move(d))
            assertTrue(session.rescued)
            assertEquals(stage,session.recordStage)
            val saved = session.save()
            session = Session(saved)
            assertEquals(saved,session.save())
            session.key("r")
            session.key("z")
            assertTrue(session.rescued)
            if (stage == 10) break
            val picks = session.expedition!!.choices()
            session.key("m")
            session.key("d")
            assertNull(session.expedition)
            session = Session(session.save())
            session.key("m")
            session.key("e")
            session.key("Enter")
            assertTrue(session.selecting)
            assertEquals(picks,session.expedition!!.choices())
            session.key("1")
            assertEquals(picks.first(),session.expedition!!.perks.last())
        }
        assertTrue(session.ended)
        session.key("e")
        session.key("ArrowLeft")
        assertEquals(Kaiju.STATIC,session.routeHero)
        session.key("c")
        session.key("c")
        assertEquals(Style.ROYAL,session.style)
        session.key("Enter")
        assertEquals(2,session.city.hp)
        assertEquals(1,session.city.kit.roars)
        assertTrue(session.expedition!!.perks.isEmpty())
        session.key("e")
        session.key("x")
        session.key("Escape")
        assertTrue(session.underway)
        session.key("x")
        session.key("Enter")
        val retired = Session(session.save())
        assertNull(retired.journey)
        assertEquals(10,retired.recordStage)
        assertEquals(Style.ROYAL,retired.style)
    }

    @Test fun defeatLocksRunAndKeepsUnlocks() {
        val s = Session()
        s.embark(Journey(42,Kaiju.MOCHI))
        repeat(5) {
            for (d in s.expedition!!.district().route) s.move(d)
            s.key("1")
        }
        assertEquals(5,s.recordStage)
        // Find a short, genuinely lethal path and play it through public input.
        fun lose(city: City, remaining: Int): List<Dir>? {
            if (city.result==Outcome.HURT || city.result==Outcome.TAIL) return emptyList()
            if (remaining==0 || city.result!=Outcome.PLAYING) return null
            for (d in Dir.entries) {
                val t = city.step(d)
                if (t.valid) lose(t.after,remaining-1)?.let { return listOf(d)+it }
            }
            return null
        }
        val path = requireNotNull(lose(s.city,11))
        path.forEach { s.move(it) }
        val lost = Session(s.save())
        assertTrue(lost.ended)
        assertFalse(lost.underway)
        lost.key("z")
        lost.key("r")
        assertTrue(lost.ended)
        lost.key("e")
        lost.key("ArrowLeft")
        lost.key("Enter")
        assertEquals(Kaiju.STATIC,lost.city.kaiju)
        assertEquals(5,lost.recordStage)
        assertEquals(1,lost.expedition!!.stage)
    }

    @Test fun skillInputsSurviveAProcessRestart() {
        val s = Session()
        val sample = (100..150).map { Journey(it,Kaiju.EMBER,perks=listOf(Upgrade.TAIL,Upgrade.ROAR)) }
            .first { it.district().start.step(Dir.RIGHT,skill=Skill.TAIL).valid }
        s.embark(sample)
        s.key("t")
        assertTrue(s.move(Dir.RIGHT))
        assertEquals(Skill.TAIL,s.history.last().skill)
        assertEquals(s.city,Session(s.save()).city)
        assertEquals(s.save(),Session(s.save()).save())
    }

    @Test fun damageAndEquipmentCarryBetweenCities() {
        val wounded = room().copy(result=Outcome.RESCUED,hp=1,moves=12,wrecked=3)
        val first = Journey(3047,Kaiju.MOCHI)
        val travel = first.advance(wounded,Upgrade.SWIM)
        assertEquals(1,travel.hp)
        assertEquals(12,travel.pastMoves)
        assertEquals(3,travel.ruins)
        assertEquals(1,travel.district().start.kit.swims)
        val next = travel.advance(wounded,travel.choices().first { it != Upgrade.SWIM })
        assertEquals(1,next.district().start.kit.swims)
        assertEquals(24,next.pastMoves)
        assertEquals(6,next.ruins)
    }

    @Test fun everyUpgradeCombinationLeavesThreeChoices() {
        // Visit each loadout once, even if several orders of picks lead to it.
        val seen = mutableSetOf<Pair<Kaiju,List<Int>>>()
        fun visit(run: Journey) {
            if (run.stage==FINAL_CITY || !seen.add(run.kaiju to Upgrade.entries.map { run.count(it) })) return
            val offers = run.choices()
            assertEquals(run.toString(),3,offers.distinct().size)
            assertFalse(run.kaiju==Kaiju.BUBBLES && Upgrade.SWIM in offers)
            if (run.count(Upgrade.REGEN)>=run.capacity-1) assertFalse(Upgrade.REGEN in offers)
            for (choice in run.availableUpgrades()) visit(run.copy(perks=run.perks+choice))
        }
        for (hero in Kaiju.entries) visit(Journey(3047,hero))
    }

    @Test fun fullJourneysWithOneHeart() {
        val bosses = mutableSetOf<Enemy>()
        var arenas = 0
        for (hero in Kaiju.entries) for (seed in 0..49) {
            var run = Journey(seed,hero,hp=1)
            for (stage in 1..10) {
                val level = run.district()
                if (level.start.tiles.startsWith(".#..+.V.")) arenas++
                assertEquals(stage,run.stage)
                assertEquals(run.enemy,level.start.boss?.kind)
                run.enemy?.let { bosses.add(it) }
                var city = level.start
                for (d in level.route) {
                    val t = city.step(d)
                    assertTrue(t.valid)
                    assertFalse(t.shot)
                    city = t.after
                }
                assertEquals(Outcome.RESCUED,city.result)
                assertEquals(1,city.hp)
                assertNull(city.boss)
                if (stage < 10) {
                    val options = run.choices()
                    assertEquals(3,options.distinct().size)
                    run = run.advance(city,options[(seed+stage)%3]).copy(hp=1)
                    assertEquals(run,Journey.decode(run.encode()))
                }
            }
        }
        assertEquals(Enemy.entries.toSet(),bosses)
        println("2000 rescues, $arenas fallback arenas")
    }

    private fun room(vararg props: Pair<Pos, Char>): City {
        val tiles = CharArray(64) { '.' }
        for ((p,c) in props) tiles[p.index]=c
        return City(tiles.concatToString(),Pos(3,3))
    }

    @Test fun kitEffects() {
        val water = room(Pos(3,2) to '~',Pos(3,1) to '~').copy(kit=Kit(swims=1))
        val once = water.step(Dir.UP).after
        assertEquals(0,once.kit.swims)
        assertFalse(once.step(Dir.UP).valid)
        val longTail = room(Pos(1,3) to '#').copy(kit=Kit(extended=true))
        assertEquals(0,longTail.step(Dir.RIGHT).after.wrecked)
        assertEquals(1,longTail.step(Dir.RIGHT,skill=Skill.TAIL).after.wrecked)
        val pair = room(Pos(3,2) to '#',Pos(3,1) to 'G',Pos(3,0) to '~').copy(kit=Kit(charge=true))
        val rush = pair.step(Dir.UP,skill=Skill.CHARGE)
        assertEquals(2,rush.after.wrecked)
        assertEquals(Pos(3,1),rush.after.hero)
        assertEquals(Pos(3,0),rush.bridge)
        val lane = room(Pos(1,2) to 'H',Pos(3,1) to '*')
        assertTrue(lane.step(Dir.UP).shot)
        val mute = lane.copy(kit=Kit(roars=1)).step(Dir.UP,skill=Skill.ROAR)
        assertFalse(mute.shot)
        assertEquals(0,mute.after.kit.roars)
        assertEquals(3,mute.after.kit.quiet)
        var awake = mute.after
        for (d in listOf(Dir.DOWN,Dir.UP,Dir.DOWN)) awake = awake.step(d).after
        assertTrue(awake.step(Dir.UP).shot)
        val guard = lane.copy(kit=Kit(armor=1)).step(Dir.UP)
        assertTrue(guard.guarded)
        assertFalse(guard.shot)
        val hurt = lane.copy(hp=1,result=Outcome.RESCUED)
        for (perk in listOf(Upgrade.SCALES, Upgrade.REGEN)) {
            val run = (0..200).map { Journey(it,Kaiju.MOCHI) }.first { perk in it.choices() }
            val next = run.advance(hurt,perk)
            assertEquals(2,next.hp)
            assertEquals(if (perk==Upgrade.SCALES) 4 else 3,next.capacity)
        }
    }

    @Test fun bossRules() {
        val c = room(Pos(3,4) to '*').copy(boss=Boss(Enemy.MECH,Pos(3,2)))
        assertFalse(c.step(Dir.DOWN).valid)
        val slam = c.step(Dir.UP)
        assertTrue(slam.bossHit)
        assertEquals(c.hero,slam.after.hero)
        assertEquals(1,slam.after.boss!!.hp)
        assertFalse(slam.after.step(Dir.UP).valid)
        val dodge = slam.after.step(Dir.RIGHT).after
        assertFalse(dodge.boss!!.guard)
        val hit = c.copy(kaiju=Kaiju.EMBER,hero=Pos(3,0)).step(Dir.DOWN,true)
        assertTrue(hit.bossHit)
    }
}
