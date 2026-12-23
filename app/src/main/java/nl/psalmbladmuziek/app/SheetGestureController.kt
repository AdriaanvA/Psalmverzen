package nl.psalmbladmuziek.app

import android.annotation.SuppressLint
import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.webkit.WebView

class SheetGestureController(
    context: Context,
    private val onPreviousVerse: () -> Unit,
    private val onNextVerse: () -> Unit,
    private val onTextDoubleTap: () -> Unit,
    private val onPinch: (Double) -> Unit,
    private val onPinchEnd: () -> Unit
) {
    private val swipeDetector = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onFling(e1: MotionEvent?, e2: MotionEvent, vx: Float, vy: Float): Boolean {
            if (e1 == null) return false
            val dx = e2.x - e1.x
            val dy = e2.y - e1.y
            if (Math.abs(dx) > Math.abs(dy) * 1.5f && Math.abs(dx) > 150f && Math.abs(vx) > 250f) {
                if (dx > 0) onPreviousVerse() else onNextVerse()
                return true
            }
            return false
        }
    })

    private val pinchDetector = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            onPinch(detector.scaleFactor.toDouble())
            return true
        }

        override fun onScaleEnd(detector: ScaleGestureDetector) {
            onPinchEnd()
        }
    })

    @SuppressLint("ClickableViewAccessibility")
    fun attach(webView: WebView, lyricsScrollView: View, lyricsTextView: View) {
        fun doubleTapDetector(onDoubleTap: (MotionEvent, MotionEvent) -> Boolean): GestureDetector {
            return GestureDetector(webView.context, object : GestureDetector.SimpleOnGestureListener() {
                private var firstX = 0f
                private var firstY = 0f

                override fun onDoubleTap(e: MotionEvent): Boolean {
                    firstX = e.x
                    firstY = e.y
                    return true
                }

                override fun onDoubleTapEvent(e: MotionEvent): Boolean {
                    if (e.actionMasked != MotionEvent.ACTION_DOWN) return false
                    val first = MotionEvent.obtain(e)
                    first.setLocation(firstX, firstY)
                    val consumed = onDoubleTap(first, e)
                    first.recycle()
                    return consumed
                }
            })
        }

        var previousWebScrollY = 0
        var firstWebScrollY = 0
        var secondWebScrollY = 0
        val webDoubleTap = doubleTapDetector { first, second ->
            val density = webView.resources.displayMetrics.density
            webView.evaluateJavascript(
                "isFullscreenTapArea(${first.x / density}, ${(first.y + firstWebScrollY) / density}) && " +
                    "isFullscreenTapArea(${second.x / density}, ${(second.y + secondWebScrollY) / density})"
            ) { result ->
                if (result == "true") onTextDoubleTap()
            }
            false
        }
        var consumeLyricsTap = false
        val lyricsDoubleTap = doubleTapDetector { first, second ->
            val scrollLocation = IntArray(2)
            val textLocation = IntArray(2)
            lyricsScrollView.getLocationOnScreen(scrollLocation)
            lyricsTextView.getLocationOnScreen(textLocation)
            fun inside(event: MotionEvent): Boolean {
                val x = scrollLocation[0] + event.x - textLocation[0]
                val y = scrollLocation[1] + event.y - textLocation[1]
                return x >= 0 && x < lyricsTextView.width && y >= 0 && y < lyricsTextView.height
            }
            consumeLyricsTap = inside(first) && inside(second)
            if (consumeLyricsTap) onTextDoubleTap()
            consumeLyricsTap
        }
        val touch = View.OnTouchListener { view, event ->
            pinchDetector.onTouchEvent(event)
            var consumed = false
            if (!pinchDetector.isInProgress) {
                swipeDetector.onTouchEvent(event)
                val detector = if (view === webView) webDoubleTap else lyricsDoubleTap
                consumeLyricsTap = false
                if (view === webView && event.actionMasked == MotionEvent.ACTION_DOWN) {
                    firstWebScrollY = previousWebScrollY
                    secondWebScrollY = webView.scrollY
                    previousWebScrollY = secondWebScrollY
                }
                detector.onTouchEvent(event)
                consumed = view !== webView && consumeLyricsTap && event.actionMasked == MotionEvent.ACTION_DOWN
            }
            consumed
        }
        webView.setOnTouchListener(touch)
        lyricsScrollView.setOnTouchListener(touch)
    }
}
