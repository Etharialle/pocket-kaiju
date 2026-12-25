package kaiju.pocket

data class Button(val action: Action, val x: Int, val y: Int, val w: Int, val h: Int, val label: String = "", val index: Int = -1) {
    fun contains(px: Int, py: Int) = px in x until x+w && py in y until y+h
}

class Layout(val height: Int) {
    val boardY = 109 + (height - 466) * 2 / 5
    val header = boardY - 40
    val messageY = boardY + 267 + (height - 466) / 10
    val buttonsY = messageY + 46 + (height - 466) / 8
    val mid = height / 2
    val trayY = height-220
    private val space = (height - 466) / 10
    val rosterY = header+30+space
    val selectY = rosterY+106+space
    val playY = selectY+91+space
    val dailyY = playY+44+space
    val footerY = dailyY+63+space
    val chartY = header+32+space
    val chartH = 131+space*2
    val heroY = chartY+chartH+11+space
    val launchY = heroY+128+space*2

    fun buttons(s: Session): List<Button> = when (s.page) {
        Page.ISLAND -> islandButtons(s)
        Page.HOME -> listOf(
            Button(Action.MOCHI,13,rosterY,84,79),
            Button(Action.EMBER,102,rosterY,84,79),
            Button(Action.BUBBLES,191,rosterY,84,79),
            Button(Action.PREV,13,selectY,38,45),
            Button(Action.GOAL,51,selectY,186,45),
            Button(Action.NEXT_GOAL,237,selectY,38,45),
            Button(Action.DIFFICULTY,13,selectY+52,88,32),
            Button(Action.CODE,108,selectY+52,121,32),
            Button(Action.ROLL,236,selectY+52,39,32),
            Button(Action.PLAY,13,playY,117,37,"Play city"),
            Button(Action.EXPEDITION,137,playY,138,37,"Expedition"),
            Button(Action.DAILY,13,dailyY,151,54),
            Button(Action.ISLAND,171,dailyY,104,54),
            Button(Action.CLASSIC,13,footerY,127,34,"Classic"),
            if (s.hasRun && !s.ended) Button(Action.RESUME,148,footerY,127,34,"Resume")
            else Button(Action.GUIDE,148,footerY,127,34,"Guide")
        )
        Page.ROUTE -> buildList {
            if (!s.underway) {
                add(Button(Action.PREV_HERO,13,heroY,38,64))
                add(Button(Action.NEXT_HERO,237,heroY,38,64))
            }
            add(Button(Action.OUTFIT,13,heroY+70,262,31))
            add(Button(Action.LAUNCH,13,launchY,262,38,if (s.underway) "Continue run" else "Start expedition"))
            if (s.underway) {
                add(Button(Action.CLOSE,13,launchY+46,127,32,"Home"))
                add(Button(Action.ABANDON,148,launchY+46,127,32,"Retire"))
            } else add(Button(Action.CLOSE,13,launchY+46,262,32,"Home"))
        }
        Page.GEAR -> listOf(
            Button(Action.LONG_TAIL,34,mid-108,220,45),
            Button(Action.CHARGE,34,mid-57,220,45),
            Button(Action.ROAR,34,mid-6,220,45),
            Button(Action.CLOSE,34,mid+132,220,34,"Back")
        )
        Page.ABANDON -> listOf(
            Button(Action.CLOSE,38,mid+23,102,34,"Cancel"),
            Button(Action.RETIRE,148,mid+23,102,34,"Retire")
        )
        Page.CODE -> buildList {
            for (i in 1..9) add(Button(Action.entries[Action.DIGIT0.ordinal+i],
                41+(i-1)%3*71,mid-79+(i-1)/3*43,64,36,i.toString()))
            add(Button(Action.ERASE,41,mid+50,64,36,"Del"))
            add(Button(Action.DIGIT0,112,mid+50,64,36,"0"))
            add(Button(Action.APPLY,183,mid+50,64,36,"Set"))
            add(Button(Action.CLOSE,41,mid+99,206,33,"Back"))
        }
        Page.GUIDE -> listOf(Button(Action.CLOSE, 40, mid+144, 208, 33, "Got it"))
        Page.DISTRICTS -> listOf(
            Button(Action.LEVEL1, 40, mid-63, 208, 35, "01  Dockside"),
            Button(Action.LEVEL2, 40, mid-19, 208, 35, "02  Neon Mile"),
            Button(Action.LEVEL3, 40, mid+25, 208, 35, "03  High Tide"),
            Button(Action.CLOSE, 40, mid+75, 208, 31, "Back")
        )
        Page.RESTART -> listOf(
            Button(Action.CLOSE, 40, mid+15, 99, 33, "Cancel"),
            Button(Action.CONFIRM, 149, mid+15, 99, 33, "Restart")
        )
        Page.GAME -> when {
            s.finished && s.elapsed <= 420 -> emptyList()
            s.selecting -> listOf(
                Button(Action.PICK1,34,mid-83,220,61),
                Button(Action.PICK2,34,mid-15,220,61),
                Button(Action.PICK3,34,mid+53,220,61),
                Button(Action.EXPEDITION,34,mid+127,102,32,"Save run"),
                Button(Action.ISLAND,143,mid+127,111,32,"Sanctuary")
            )
            s.ended -> listOf(
                Button(Action.EXPEDITION,36,mid+48,216,36,"New expedition"),
                Button(Action.MAP,36,mid+92,98,33,"Home"),
                Button(Action.ISLAND,141,mid+92,111,33,"Sanctuary")
            )
            s.finished -> listOf(
                Button(Action.UNDO, 37, mid+57, 87, 35, "Undo"),
                Button(if (s.won) Action.NEXT else Action.CONFIRM, 132, mid+57, 119, 35,
                    when {
                        !s.won -> "Try again"
                        s.day.isNotEmpty() -> "Home"
                        s.contract != null -> "New city"
                        s.level == districts.lastIndex -> "Home"
                        else -> "Next city"
                    }),
            ) + when {
                !s.won -> listOf(Button(Action.MAP,37,mid+101,214,30,"Menu"))
                s.day.isNotEmpty() || (s.contract == null && s.level == districts.lastIndex) ->
                    listOf(Button(Action.RETRY,37,mid+101,214,30,"Replay"))
                else -> listOf(Button(Action.MAP,37,mid+101,87,30,"Menu"),
                    Button(Action.RETRY,132,mid+101,119,30,"Replay"))
            } + if (s.won) listOf(Button(Action.ISLAND,37,mid+139,214,30,"Sanctuary")) else emptyList()
            else -> buildList {
                add(Button(Action.MAP, 12, header+1, 146, 34))
                if (s.expedition != null) {
                    add(Button(Action.GEAR, 13, buttonsY, 79, 34, "Gear"))
                    add(Button(Action.EXPEDITION, 99, buttonsY, 90, 34, "Route"))
                } else {
                    add(Button(Action.UNDO, 13, buttonsY, 79, 34, "Undo"))
                    add(Button(Action.RESTART, 99, buttonsY, 90, 34, "Restart"))
                }
                add(Button(Action.GUIDE, 196, buttonsY, 79, 34, "Guide"))
                if (s.city.kaiju == Kaiju.EMBER) add(Button(Action.FIRE,13,messageY,47,41))
            }
        }
    }
}
