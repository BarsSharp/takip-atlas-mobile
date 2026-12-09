package com.takipatlas.mobile

import android.view.View
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.WebView
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.atomic.AtomicInteger

/**
 * Tests an actual tap inside the Android WebView, not only the Compose login button.
 * The HTML page is fully offline and never handles real account credentials.
 */
@RunWith(AndroidJUnit4::class)
class WebViewTouchUiTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun embeddedWebViewReceivesTouchEvents() {
        compose.onNodeWithContentDescription("Instagram tarayıcısını aç ve giriş yap").performClick()
        compose.onNodeWithText("INSTAGRAM TARAYICISI").assertIsDisplayed()

        lateinit var web: WebView
        val nativeTouchDowns = AtomicInteger(0)
        compose.activityRule.scenario.onActivity { activity ->
            fun findWebView(node: View): WebView? {
                if (node is WebView) return node
                if (node is ViewGroup) {
                    for (i in 0 until node.childCount) {
                        val found = findWebView(node.getChildAt(i))
                        if (found != null) return found
                    }
                }
                return null
            }
            web = findWebView(activity.window.decorView) ?: error("No attached WebView")
            web.stopLoading()
            web.setOnTouchListener { view, event ->
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    nativeTouchDowns.incrementAndGet()
                    view.requestFocus()
                }
                false
            }
            web.loadDataWithBaseURL(
                null,
                """<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1"></head>
                <body style="margin:0"><button id="touch" style="position:fixed;left:0;top:0;width:100%;height:100%;z-index:9999;font-size:30px"
                  onclick="window.tapCount=(window.tapCount||0)+1">Touch target</button>
                <script>window.tapCount=0;</script></body></html>""",
                "text/html", "UTF-8", null
            )
        }

        var ready = false
        for (i in 0 until 40) {
            if (evaluate(web, "document.getElementById('touch') !== null") == "true") {
                ready = true
                break
            }
            Thread.sleep(150)
        }
        assertTrue("Offline page did not load", ready)
        // WebView must request light page colors even though Atlas Compose UI stays navy.
        assertEquals(
            "WebView reports dark prefers-color-scheme; modal may be auto-darkened",
            "false",
            evaluate(web, "window.matchMedia('(prefers-color-scheme: dark)').matches")
        )
        assertTrue("WebView inherited Android Force Dark", !web.isForceDarkAllowed)
        val elementAtCenter = evaluate(
            web,
            "(document.elementFromPoint(window.innerWidth/2,window.innerHeight/2)||{}).id"
        )
        val sizeInfo = evaluate(
            web, "JSON.stringify({w:window.innerWidth,h:window.innerHeight,body:document.body.clientHeight})"
        )
        onView(isAssignableFrom(WebView::class.java)).perform(click())
        val jsClicks = evaluate(web, "window.tapCount")
        assertEquals(
            "WebView native ACTION_DOWN count=${nativeTouchDowns.get()}; centerNode=$elementAtCenter; size=$sizeInfo",
            "1", jsClicks
        )
    }

    private fun evaluate(web: WebView, script: String): String {
        val result = AtomicReference<String>()
        val done = CountDownLatch(1)
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            web.evaluateJavascript(script) {
                result.set(it)
                done.countDown()
            }
        }
        assertTrue("evaluateJavascript timed out", done.await(5, TimeUnit.SECONDS))
        return result.get()
    }
}
