package com.nalansitan.chinesepoetry

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.platform.app.InstrumentationRegistry
import com.nalansitan.chinesepoetry.presentation.MainActivity
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Requires a seeded, isolated edition test installation. */
class EditionSearchTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext

    private fun find(label: String, match: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo {
        fun visit(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
            if (match(node)) return node
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { child -> visit(child)?.let { return it } }
            }
            return null
        }
        val deadline = SystemClock.uptimeMillis() + 15000
        while (SystemClock.uptimeMillis() < deadline) {
            if (android.os.Build.VERSION.SDK_INT >= 33) instrumentation.uiAutomation.clearCache()
            val root = instrumentation.uiAutomation.rootInActiveWindow
            if (root?.packageName == context.packageName) visit(root)?.let { return it }
            SystemClock.sleep(200)
        }
        error("未找到 $label")
    }

    @Test fun searchByPassageAndOpenArticle() {
        assumeTrue(context.packageName.endsWith(".editiontest"))
        val activity = instrumentation.startActivitySync(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        try {
            val search = find("搜索") { it.contentDescription?.toString() == "搜索" }
            assertTrue(generateSequence(search) { it.parent }.first { it.isClickable }.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            val field = find("输入框") { it.isEditable }
            val args = Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, "初，郑武公娶于申")
            }
            assertTrue(field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args))
            val result = find("郑伯克段于鄢") { it.text?.contains("郑伯克段于鄢") == true }
            val card = generateSequence(result) { it.parent }.first { it.isClickable }
            assertTrue(card.performAction(AccessibilityNodeInfo.ACTION_CLICK))
            find("古文卷名") { it.text?.contains("古文观止 · 卷一・周文") == true }
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
    }
}
