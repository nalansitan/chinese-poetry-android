package com.nalansitan.chinesepoetry

import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.platform.app.InstrumentationRegistry
import com.nalansitan.chinesepoetry.data.local.prefs.DataStoreManager
import com.nalansitan.chinesepoetry.presentation.MainActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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

    private fun click(label: String) {
        val node = find(label) { it.text?.toString() == label }
        val button = generateSequence(node) { it.parent }.first { it.isClickable }
        assertTrue(button.performAction(AccessibilityNodeInfo.ACTION_CLICK))
    }

    @Test fun libraryAndOfflineHistory() {
        assumeTrue(context.packageName.endsWith(".editiontest"))
        val activity = instrumentation.startActivitySync(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        fun back() {
            instrumentation.uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
            SystemClock.sleep(600)
        }
        try {
            click("全部典籍")
            click("论语")
            find("学而") { it.text?.contains("第1篇 · 学而") == true }
            back()
            click("古文名篇")
            find("桃花源记") { it.text?.contains("桃花源记") == true }
            back()
            back()
            click("我的")
            click("关于")
            click("更新历史")
            find("当前版本") { it.text?.contains("v${BuildConfig.VERSION_NAME} · 当前") == true }
            click("数据版本")
            find("数据说明") { it.text?.contains("2026122302") == true }
        } finally {
            instrumentation.runOnMainSync { activity.finish() }
        }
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

    @Test fun longReleaseNotesKeepDownloadBesideTitle() = runBlocking {
        assumeTrue(context.packageName.endsWith(".editiontest"))
        val prefs = DataStoreManager(context)
        val lastCheck = prefs.appLastCheckTime.first()
        assumeTrue(prefs.availableAppVersionCode.first() == 0)

        fun bounds(label: String) = Rect().also { rect ->
            find(label) { it.text?.toString() == label }.getBoundsInScreen(rect)
        }

        try {
            prefs.updateAppLastCheckTime()
            prefs.setPendingAppUpdate(true, BuildConfig.VERSION_CODE)
            assertTrue(!prefs.hasPendingAppUpdate.first())
            prefs.setPendingAppUpdate(true, BuildConfig.VERSION_CODE + 1, "测试版", "更新说明内容。\n".repeat(120))
            assertTrue(prefs.hasPendingAppUpdate.first())
            val activity = instrumentation.startActivitySync(
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            try {
                click("我的")
                click("设置")
                val title = bounds("立即更新应用")
                val download = bounds("下载")
                assertTrue(download.left >= title.right && download.centerY() in title.top..title.bottom)
                click("查看更新说明")
                click("关闭")
                assertTrue(!bounds("下载").isEmpty)
            } finally {
                instrumentation.runOnMainSync { activity.finish() }
            }
        } finally {
            prefs.setPendingAppUpdate(false)
            prefs.updateAppLastCheckTime(lastCheck)
        }
    }
}
