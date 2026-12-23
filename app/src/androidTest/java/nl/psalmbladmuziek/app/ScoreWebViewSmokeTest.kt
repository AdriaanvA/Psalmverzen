package nl.psalmbladmuziek.app

import android.content.Intent
import android.os.SystemClock
import android.view.MotionEvent
import android.view.Choreographer
import android.view.InputDevice
import android.view.View
import android.webkit.WebView
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

@RunWith(AndroidJUnit4::class)
class ScoreWebViewSmokeTest {
    @Test
    fun representativePsalmRendersNonEmptySvg() {
        assertScoreRenders("Psalm001_v1.json")
    }

    @Test
    fun gezang26RendersNonEmptySvg() {
        assertScoreRenders("Gezang026_v1.json")
    }

    @Test
    fun fullscreenTapAreaExcludesControlsAndNavigation() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val intent = Intent(context, SheetMusicActivity::class.java)
            .putExtra(SheetMusicActivity.EXTRA_FILE_NAME, "Psalm001_v1.json")
        val result = AtomicBoolean(false)
        val completed = CountDownLatch(1)
        ActivityScenario.launch<SheetMusicActivity>(intent).use { scenario ->
            scenario.onActivity { activity ->
                val webView = activity.findViewById<WebView>(R.id.webView)
                webView.postDelayed({
                    webView.evaluateJavascript(
                        """(function() {
                            var top = document.getElementById('controls-top').getBoundingClientRect();
                            var bottom = document.getElementById('controls-bottom').getBoundingClientRect();
                            var scroll = window.scrollY;
                            return top.bottom < bottom.top &&
                                !isFullscreenTapArea(10, scroll + top.bottom - 1) &&
                                isFullscreenTapArea(10, scroll + top.bottom) &&
                                isFullscreenTapArea(10, scroll + bottom.top - 1) &&
                                !isFullscreenTapArea(10, scroll + bottom.top) &&
                                !isFullscreenTapArea(10, scroll + bottom.bottom + 1);
                        })()"""
                    ) {
                        result.set(it == "true")
                        completed.countDown()
                    }
                }, 1_000)
            }
            assertTrue("WebView tap-area callback timed out", completed.await(10, TimeUnit.SECONDS))
            assertTrue("Fullscreen tap area includes controls or excludes the score", result.get())
        }
    }

    @Test
    fun doubleTapOnlyTogglesFullscreenBetweenControls() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val intent = Intent(context, SheetMusicActivity::class.java)
            .putExtra(SheetMusicActivity.EXTRA_FILE_NAME, "Psalm001_v1.json")
        ActivityScenario.launch<SheetMusicActivity>(intent).use { scenario ->
            Thread.sleep(1_000)
            fun tapAt(expression: String) {
                val coordinates = JSONArray(evaluate(scenario, expression))
                val density = context.resources.displayMetrics.density
                val x = coordinates.getDouble(0).toFloat() * density
                val y = coordinates.getDouble(1).toFloat() * density
                repeat(2) {
                    val downTime = SystemClock.uptimeMillis()
                    scenario.onActivity { activity ->
                        val webView = activity.findViewById<WebView>(R.id.webView)
                        val down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, y, 0)
                        val up = MotionEvent.obtain(downTime, downTime + 40, MotionEvent.ACTION_UP, x, y, 0)
                        webView.dispatchTouchEvent(down)
                        webView.dispatchTouchEvent(up)
                        down.recycle()
                        up.recycle()
                    }
                    SystemClock.sleep(80)
                }
                InstrumentationRegistry.getInstrumentation().waitForIdleSync()
                SystemClock.sleep(300)
            }
            fun assertTopBarVisible(visible: Boolean, location: String) {
                scenario.onActivity { activity ->
                    assertEquals(location, visible, activity.findViewById<View>(R.id.topChrome).visibility == View.VISIBLE)
                }
            }

            tapAt("[2, document.getElementById('controls-top').getBoundingClientRect().bottom - 10]")
            assertTopBarVisible(true, "top controls")
            tapAt("[2, document.getElementById('controls-top').getBoundingClientRect().bottom + 10]")
            assertTopBarVisible(false, "score enters fullscreen")
            tapAt("[2, document.getElementById('controls-top').getBoundingClientRect().bottom + 10]")
            assertTopBarVisible(true, "score exits fullscreen")
            SystemClock.sleep(1_000)
            scenario.onActivity { it.findViewById<WebView>(R.id.webView).scrollTo(0, 100_000) }
            SystemClock.sleep(300)
            tapAt("[2, document.getElementById('controls-bottom').getBoundingClientRect().top + 10]")
            assertTopBarVisible(true, "navigation")
            tapAt("[2, document.getElementById('verse-section').getBoundingClientRect().top + 10]")
            assertTopBarVisible(true, "verse matrix")
        }
    }

    @Test
    fun fullscreenTogglesInOneStepAndKeepsStaffBelowCamera() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val intent = Intent(context, SheetMusicActivity::class.java)
            .putExtra(SheetMusicActivity.EXTRA_FILE_NAME, "Psalm001_v1.json")
        ActivityScenario.launch<SheetMusicActivity>(intent).use { scenario ->
            SystemClock.sleep(1_000)
            val normalStaffY = staffScreenY(scenario)
            assertSingleStepToggle(scenario, enterFullscreen = true)
            assertStaffBelowCamera(scenario, "volledig scherm")
            swipe(scenario, previous = false)
            assertTrue(evaluate(scenario, "JSON.parse(Android.getScoreModel()).title").contains("vers 2"))
            assertStaffBelowCamera(scenario, "volgend vers")
            swipe(scenario, previous = true)
            assertTrue(evaluate(scenario, "JSON.parse(Android.getScoreModel()).title").contains("vers 1"))
            assertStaffBelowCamera(scenario, "vorig vers")
            assertSingleStepToggle(scenario, enterFullscreen = false)
            assertEquals("Terug naar dezelfde plek", normalStaffY, staffScreenY(scenario), 2f)
        }
    }

    @Test
    fun fullscreenKeepsTextControlsBelowCamera() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = context.getSharedPreferences("psalmenapp_settings", android.content.Context.MODE_PRIVATE)
        val hadDisplayMode = prefs.contains("display_mode")
        val displayMode = prefs.getInt("display_mode", AppSettings.DISPLAY_BOTH)
        try {
            AppSettings.setDisplayMode(context, AppSettings.DISPLAY_TEXT)
            val intent = Intent(context, SheetMusicActivity::class.java)
                .putExtra(SheetMusicActivity.EXTRA_FILE_NAME, "Psalm001_v1.json")
            ActivityScenario.launch<SheetMusicActivity>(intent).use { scenario ->
                SystemClock.sleep(1_000)
                evaluate(scenario, "Android.toggleFullscreen(); true")
                SystemClock.sleep(1_000)
                scenario.onActivity { activity ->
                    val controls = activity.findViewById<View>(R.id.controlsPanel)
                    val location = IntArray(2)
                    controls.getLocationOnScreen(location)
                    assertEquals(View.VISIBLE, controls.visibility)
                    assertTrue(location[1] >= cameraTop(activity))
                }
            }
        } finally {
            val edit = prefs.edit()
            if (hadDisplayMode) edit.putInt("display_mode", displayMode) else edit.remove("display_mode")
            edit.commit()
        }
    }

    /** Eén frame: bovenbalk weg en scroll verschoven; geen herrendering, geen tussenposities. */
    private fun assertSingleStepToggle(scenario: ActivityScenario<SheetMusicActivity>, enterFullscreen: Boolean) {
        evaluate(scenario, "document.getElementById('score').firstChild.__unchanged = true; true")
        val frames = ArrayList<List<Int>>()
        var recording = true
        scenario.onActivity { activity ->
            val web = activity.findViewById<WebView>(R.id.webView)
            val chrome = activity.findViewById<View>(R.id.topChrome)
            val location = IntArray(2)
            Choreographer.getInstance().postFrameCallback(object : Choreographer.FrameCallback {
                override fun doFrame(frameTimeNanos: Long) {
                    web.getLocationOnScreen(location)
                    frames += listOf(location[1], web.height, web.scrollY, chrome.visibility)
                    if (recording) Choreographer.getInstance().postFrameCallback(this)
                }
            })
        }
        SystemClock.sleep(200)
        evaluate(scenario, "Android.toggleFullscreen(); true")
        SystemClock.sleep(800)
        scenario.onActivity { recording = false }
        val label = if (enterFullscreen) "openen" else "sluiten"
        assertEquals("$label: herrenderd", "true", evaluate(scenario, "document.getElementById('score').firstChild.__unchanged === true"))
        assertEquals("$label: WebView verplaatst of vergroot: $frames", 1, frames.map { it.take(2) }.distinct().size)
        val states = frames.map { it[2] to it[3] }.distinct()
        assertEquals("$label: tussenstappen $states", 2, states.size)
        assertEquals(if (enterFullscreen) View.GONE else View.VISIBLE, states.last().second)
        assertTrue("$label: geen verschuiving", states.first().first != states.last().first)
    }

    private fun staffScreenY(scenario: ActivityScenario<SheetMusicActivity>): Float {
        val cssY = evaluate(
            scenario,
            "document.getElementById('score').getBoundingClientRect().top + (window.__firstStaffTop || 0)"
        ).toFloat()
        var y = 0f
        scenario.onActivity { activity ->
            val location = IntArray(2)
            activity.findViewById<WebView>(R.id.webView).getLocationOnScreen(location)
            y = location[1] + cssY * activity.resources.displayMetrics.density
        }
        return y
    }

    private fun assertStaffBelowCamera(scenario: ActivityScenario<SheetMusicActivity>, label: String) {
        val staffY = staffScreenY(scenario)
        val scoreTop = evaluate(scenario, "document.getElementById('score').getBoundingClientRect().top").toFloat()
        scenario.onActivity { activity ->
            val camera = cameraTop(activity)
            val density = activity.resources.displayMetrics.density
            val insets = WindowInsetsCompat.toWindowInsetsCompat(activity.window.decorView.rootWindowInsets)
            assertTrue("$label: statusbalk zichtbaar", !insets.isVisible(WindowInsetsCompat.Type.statusBars()))
            assertEquals(View.GONE, activity.findViewById<View>(R.id.topChrome).visibility)
            val justBelow = staffY >= camera && staffY <= camera + 4 * density
            assertTrue("$label: notenbalk op $staffY px, camera tot $camera px", justBelow || scoreTop * density in -1f..1f)
        }
    }

    private fun cameraTop(activity: SheetMusicActivity): Int =
        WindowInsetsCompat.toWindowInsetsCompat(activity.window.decorView.rootWindowInsets)
            .getInsets(WindowInsetsCompat.Type.displayCutout()).top

    private fun swipe(scenario: ActivityScenario<SheetMusicActivity>, previous: Boolean) {
        var from = 0f
        var to = 0f
        var y = 0f
        scenario.onActivity { activity ->
            val webView = activity.findViewById<WebView>(R.id.webView)
            from = webView.width * if (previous) 0.2f else 0.8f
            to = webView.width * if (previous) 0.8f else 0.2f
            y = webView.height * 0.5f
        }
        val time = SystemClock.uptimeMillis()
        val steps = listOf(MotionEvent.ACTION_DOWN to from) +
            (1..5).map { MotionEvent.ACTION_MOVE to (from + (to - from) * it / 6f) } +
            listOf(MotionEvent.ACTION_UP to to)
        steps.forEach { (action, x) ->
            val event = MotionEvent.obtain(time, SystemClock.uptimeMillis(), action, x, y, 0)
            event.source = InputDevice.SOURCE_TOUCHSCREEN
            InstrumentationRegistry.getInstrumentation().sendPointerSync(event)
            event.recycle()
            SystemClock.sleep(20)
        }
        SystemClock.sleep(1_000)
    }
    private fun evaluate(scenario: ActivityScenario<SheetMusicActivity>, script: String): String {
        val completed = CountDownLatch(1)
        var result = ""
        scenario.onActivity { activity ->
            activity.findViewById<WebView>(R.id.webView).evaluateJavascript(script) {
                result = it
                completed.countDown()
            }
        }
        assertTrue("WebView JavaScript callback timed out", completed.await(10, TimeUnit.SECONDS))
        return result
    }

    private fun assertScoreRenders(fileName: String) {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val intent = Intent(context, SheetMusicActivity::class.java)
            .putExtra(SheetMusicActivity.EXTRA_FILE_NAME, fileName)
        val rendered = AtomicBoolean(false)
        val completed = CountDownLatch(1)

        ActivityScenario.launch<SheetMusicActivity>(intent).use { scenario ->
            scenario.onActivity { activity ->
                val webView = activity.findViewById<WebView>(R.id.webView)
                webView.postDelayed({
                    webView.evaluateJavascript(
                        "Boolean(document.querySelector('svg') && document.querySelector('svg').childElementCount > 0)"
                    ) { result ->
                        rendered.set(result == "true")
                        completed.countDown()
                    }
                }, 1_000)
            }

            assertTrue("WebView render callback timed out for $fileName", completed.await(10, TimeUnit.SECONDS))
            assertTrue("Rendered score SVG is empty for $fileName", rendered.get())
        }
    }
}
