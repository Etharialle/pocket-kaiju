package kaiju.pocket

fun Pixels.rewardCard(b: Button,s: Session) {
    val i = b.action.ordinal - Action.PICK1.ordinal
    val run = s.expedition!!
    val perk = run.choices()[i]
    val next = run.advance(s.city,perk)
    val y = b.y+if (s.pressed==b.action) 2 else 0
    panel(b.x,y,b.w,b.h,mix(INK,perk.tint,.7f),4)
    panel(b.x+1,y+1,b.w-2,b.h-2,mix(INK,perk.tint,.12f),3)
    badge(perk,b.x+22,y+28)
    val x = b.x+42
    text(perk.title,x,y+9,perk.tint,shadow=INK)
    text(perk.detail,x,y+23,PAPER)
    val effect = when (perk) {
        Upgrade.REGEN -> "Heal ${next.count(perk)} each stop"
        Upgrade.SCALES -> "Max ${next.capacity} HP"
        Upgrade.ARMOR -> "Radius ${1+next.kit.armor}"
        Upgrade.SWIM -> next.kit.swims.units("swim step")
        Upgrade.ROAR -> "${next.kit.roars} per city"
        Upgrade.CHARGE,Upgrade.TAIL -> "Use in Gear"
    }
    text(effect,x,y+39,0xb3b4d6)
    text("${next.hp}/${next.capacity} HP",228,y+39,GREEN,center=true)
    text((i+1).toString(),b.x+19,y+46,perk.tint)
}

fun Pixels.skillCard(b: Button,s: Session) {
    val perk = when(b.action) {
        Action.LONG_TAIL -> Upgrade.TAIL
        Action.CHARGE -> Upgrade.CHARGE
        else -> Upgrade.ROAR
    }
    val skill = when(perk) {
        Upgrade.TAIL -> Skill.TAIL
        Upgrade.CHARGE -> Skill.CHARGE
        else -> Skill.ROAR
    }
    val selected = s.skill==skill
    val owned = s.city.kit.available(skill)
    val y = b.y+if (s.pressed==b.action) 2 else 0
    val note = when {
        selected -> "Armed / tap to cancel"
        !owned && skill==Skill.ROAR && s.expedition!!.kit.roars>0 -> "Used / refills next city"
        !owned -> "Not equipped"
        skill==Skill.ROAR -> "${s.city.kit.roars} left / radius 3"
        else -> perk.detail
    }
    panel(b.x,y,b.w,b.h,if (selected) GREEN else if (owned) perk.tint else 0x434165,3)
    panel(b.x+1,y+1,b.w-2,b.h-2,0x1a1a38,3)
    badge(perk,b.x+22,y+22,!owned)
    text(perk.title,b.x+43,y+11,if (owned) perk.tint else GREY)
    text(note,b.x+43,y+26,if (owned) PAPER else 0x8586ad)
}

fun Pixels.gear(s: Session,mid: Int) {
    val run = s.expedition!!
    window(mid,365)
    text("Run gear",144,mid-162,GREEN,2,true,INK)
    text("Tap a skill, then swipe on the map.",144,mid-133,PAPER,center=true)
    val items = listOf(
        "Scales" to "${run.capacity} max HP",
        "Swim" to if (s.city.kaiju==Kaiju.BUBBLES) "Unlimited" else "${s.city.kit.swims} left",
        "Armor" to if (run.kit.armor>0) "Radius ${1+run.kit.armor}" else "None",
        "Regen" to "+${run.count(Upgrade.REGEN)} per stop"
    )
    for ((i,entry) in items.withIndex()) {
        val y = mid+52+i*15
        text(entry.first,48,y,LAVENDER)
        text(entry.second,130,y,PAPER)
    }
    text("Swim and armor work automatically.",144,mid+117,GOLD,center=true)
}

fun Pixels.expeditionResult(s: Session,mid: Int,tick: Int) {
    val run = s.expedition!!
    val stage = run.stage
    if (s.selecting) {
        window(mid,365)
        text("City $stage clear!",144,mid-163,GREEN,2,true,INK)
        text("${s.city.hp}/${run.capacity} hearts  /  ${run.pastMoves+s.city.moves} moves",144,mid-138,PAPER,center=true)
        val milestone = when(stage) {
            3 -> "Sun scarf unlocked!"
            5 -> "Static joins the roster!"
            4,9 -> "Boss ahead / ${ports[stage]}"
            else -> "Next / ${ports[stage]}"
        }
        text(milestone,144,mid-120,GOLD,center=true)
        val name = s.arrival?.name?.let { "$it safe! " }.orEmpty()
        text("${name}Choose one upgrade",144,mid-100,LAVENDER,center=true)
        return
    }
    window(mid,290)
    val cleared = if (s.rescued) stage else stage-1
    if (s.rescued) {
        for (i in 0..15) {
            val x = 34+(i*83)%216
            val y = mid-130+(i*13+tick*2)%160
            if (x !in 59..227) box(x,y,2,3,listOf(GOLD,CORAL,GREEN)[i%3])
        }
    }
    monster(108,mid-125,false,false,kind=s.city.kaiju,pet=s.island.partner(s.city.kaiju))
    outfit(if (s.rescued) Style.ROYAL else s.style,123,mid-110,false)
    monster(151,mid-114,true,true,pet=s.arrival)
    if (s.rescued) heart(139,mid-126)
    text(if (s.rescued) "Home at last!" else "Run over",144,mid-81,
        if (s.rescued) GREEN else CORAL,2,true,INK)
    val reason = when {
        s.rescued -> "All ten rescued. Crown unlocked!"
        s.city.result==Outcome.TAIL -> "Your tail swept the hatchling."
        else -> "Out of hearts at ${ports[stage-1]}."
    }
    text(reason,144,mid-54,GOLD,center=true)
    text("$cleared of 10 rescued  /  Best ${s.recordStage}",144,mid-29,PAPER,center=true)
    text("${(run.pastMoves+s.city.moves).units("move")} / ${run.ruins+s.city.wrecked} smashed",144,mid-13,PAPER,center=true)
    text("Unlocks saved. Gear resets.",144,mid+15,LAVENDER,center=true)
}
