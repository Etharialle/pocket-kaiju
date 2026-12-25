package kaiju.pocket

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.os.Bundle
import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.*

private fun utcDate(): String = LocalDate.now(ZoneOffset.UTC).format(DateTimeFormatter.BASIC_ISO_DATE)

class GameActivity : Activity() {
    private lateinit var game: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        game = GameView(this)
        setContentView(game)
        hideBars()
    }

    @Suppress("DEPRECATION")
    private fun hideBars() {
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            window.insetsController?.let {
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                it.hide(WindowInsets.Type.systemBars())
            }
        } else {
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideBars()
    }

    override fun onResume() {
        super.onResume()
        game.active = true
        game.invalidate()
    }

    override fun onPause() {
        game.active = false
        game.session.cancel()
        super.onPause()
    }

    @Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
    override fun onBackPressed() {
        val s = game.session
        when {
            s.page == Page.HOME -> super.onBackPressed()
            s.page == Page.GAME -> s.key("Escape")
            else -> s.act(Action.CLOSE)
        }
    }
}

private class GameView(activity: Activity) : View(activity) {
    private val prefs = activity.getSharedPreferences("pocket",0)
    val session = Session(prefs.getString("save","") ?: "",utcDate())
    private var revision = session.revision
    private var ui = Layout(512)
    private var pixels = Pixels(WIDTH,ui.height)
    private var bitmap = Bitmap.createBitmap(WIDTH,ui.height,Bitmap.Config.ARGB_8888)
    private val paint = Paint().apply { isFilterBitmap = false }
    private val bounds = Rect()
    private val start = SystemClock.uptimeMillis()
    private var lastDateCheck = -1000
    private fun time() = (SystemClock.uptimeMillis()-start).toInt()
    var active = false

    init {
        isFocusableInTouchMode = true
        requestFocus()
        contentDescription = "Pocket Kaiju. Swipe to move. Reach the yellow hatchling."
        setOnApplyWindowInsetsListener { _, insets ->
            if (android.os.Build.VERSION.SDK_INT >= 28) {
                val cutout = insets.displayCutout
                setPadding(cutout?.safeInsetLeft ?: 0,cutout?.safeInsetTop ?: 0,
                    cutout?.safeInsetRight ?: 0,cutout?.safeInsetBottom ?: 0)
                fit()
            }
            insets
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) = fit()

    private fun fit() {
        val w = width-paddingLeft-paddingRight
        val h = height-paddingTop-paddingBottom
        if (w<=0 || h<=0) return
        val rows = (h*WIDTH.toFloat()/w).roundToInt().coerceIn(466,650)
        if (rows != ui.height) {
            ui = Layout(rows)
            pixels = Pixels(WIDTH,rows)
            bitmap = Bitmap.createBitmap(WIDTH,rows,Bitmap.Config.ARGB_8888)
        }
        val scale = min(w.toFloat()/WIDTH,h.toFloat()/rows)
        val dw = (WIDTH*scale).roundToInt()
        val dh = (rows*scale).roundToInt()
        val l = (w-dw)/2 + paddingLeft
        val t = (h-dh)/2 + paddingTop
        bounds.set(l,t,l+dw,t+dh)
        session.cancel()
    }

    override fun onDraw(canvas: Canvas) {
        session.clock = time()
        if (session.clock - lastDateCheck >= 1000) {
            session.today = utcDate()
            lastDateCheck = session.clock
        }
        pixels.render(session,ui)
        bitmap.setPixels(pixels.data,0,WIDTH,0,0,WIDTH,ui.height)
        canvas.drawColor(0xff161631.toInt())
        canvas.drawBitmap(bitmap,null,bounds,paint)
        if (active) postInvalidateDelayed(if (session.elapsed < 450) 16 else 48)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (bounds.isEmpty) return false
        val x = floor((e.x-bounds.left)*WIDTH/bounds.width()).toInt()
        val y = floor((e.y-bounds.top)*ui.height/bounds.height()).toInt()
        session.clock = time()
        if (session.page == Page.HOME) session.today = utcDate()
        when(e.actionMasked) {
            MotionEvent.ACTION_DOWN -> session.down(x,y,ui)
            MotionEvent.ACTION_MOVE -> session.drag(x,y)
            MotionEvent.ACTION_UP -> { session.up(x,y,ui); performClick() }
            MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_DOWN -> session.cancel()
        }
        update()
        return true
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val key = when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP -> "ArrowUp"
            KeyEvent.KEYCODE_DPAD_RIGHT -> "ArrowRight"
            KeyEvent.KEYCODE_DPAD_DOWN -> "ArrowDown"
            KeyEvent.KEYCODE_DPAD_LEFT -> "ArrowLeft"
            KeyEvent.KEYCODE_ENTER -> "Enter"
            KeyEvent.KEYCODE_ESCAPE -> "Escape"
            else -> if (event.unicodeChar != 0) event.unicodeChar.toChar().lowercase()
                else return super.onKeyDown(keyCode,event)
        }
        if (event.repeatCount == 0) {
            session.clock = time()
            session.key(key)
            update()
        }
        return true
    }

    private fun update() {
        if (revision != session.revision) {
            prefs.edit().putString("save",session.save()).apply()
            revision = session.revision
        }
        invalidate()
    }
}
