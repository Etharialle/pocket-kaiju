package kaiju.pocket

fun main() {
    val browser: dynamic = js("window")
    val game = Session(browser.readGame() as String, browser.utcDate() as String)
    var lastDateCheck = 0
    var ui = Layout(512)
    var surface = Pixels(WIDTH,ui.height)
    var saved = game.revision
    browser.resizeGame = { h: Int ->
        ui = Layout(h)
        surface = Pixels(WIDTH,h)
        game.cancel()
    }
    browser.gameInput = { type: String, x: Int, y: Int, key: String, clock: Int ->
        game.clock = clock
        if (game.page == Page.HOME) game.today = browser.utcDate() as String
        when (type) {
            "down" -> game.down(x,y,ui)
            "drag" -> game.drag(x,y)
            "up" -> game.up(x,y,ui)
            "key" -> game.key(key)
            else -> game.cancel()
        }
        if (saved != game.revision) {
            browser.writeGame(game.save())
            saved = game.revision
        }
    }
    browser.drawGame = { time: Int ->
        game.clock = time
        if (time - lastDateCheck >= 1000) {
            game.today = browser.utcDate() as String
            lastDateCheck = time
        }
        surface.render(game,ui)
        surface.data
    }
    browser.startGame()
}
