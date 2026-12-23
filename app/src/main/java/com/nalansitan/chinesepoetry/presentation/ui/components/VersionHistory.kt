package com.nalansitan.chinesepoetry.presentation.ui.components

import android.app.Application
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import com.nalansitan.chinesepoetry.BuildConfig
import com.nalansitan.chinesepoetry.data.manager.DatabaseDownloadManager
import com.nalansitan.chinesepoetry.presentation.ui.theme.PoetryColors
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal data class VersionEntry(val version: String, val title: String, val body: String)
internal data class VersionHistory(val current: String, val app: List<VersionEntry>, val data: List<VersionEntry>)

@HiltViewModel
class VersionsViewModel @Inject constructor(
    private val context: Application,
    private val manager: DatabaseDownloadManager
) : ViewModel() {
    internal suspend fun read(): VersionHistory = withContext(Dispatchers.IO) {
        val current = manager.installedDataVersion().takeIf { it > 0 }?.toString() ?: "未知"
        val json = JSONObject(context.assets.open("releases.json").bufferedReader().use { it.readText() })
        fun entries(group: String): List<VersionEntry> {
            val items = json.getJSONArray(group)
            return List(items.length()) { index ->
                val item = items.getJSONObject(index)
                val body = item.getString("body").replace(Regex("""\[([^]]+)]\([^)]+\)"""), "$1")
                    .replace("**", "").replace("`", "").replace("### ", "")
                VersionEntry(item.getString("version"), item.getString("title"), body)
            }
        }
        val data = entries("data").associateBy { it.version }.toMutableMap()
        context.getSharedPreferences("database_install_info", Context.MODE_PRIVATE).all.forEach { (key, notes) ->
            if (key.startsWith("notes_") && notes is String) {
                val version = key.removePrefix("notes_")
                data[version] = VersionEntry(version, data[version]?.title ?: "诗文数据更新", notes)
            }
        }
        if (current !in data) data[current] = VersionEntry(current, "本地数据库", "该版本未附更新说明。")
        VersionHistory(current, entries("app"), data.values.sortedByDescending { it.version.toLongOrNull() })
    }
}

@Composable
internal fun VersionHistoryDialog(history: VersionHistory, onClose: () -> Unit) {
    var dataTab by rememberSaveable { mutableStateOf(false) }
    val current = if (dataTab) history.current else BuildConfig.VERSION_NAME
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = PoetryColors.PaperWhite,
        title = { Text("更新历史", color = PoetryColors.InkBlack) },
        text = {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("应用版本", "数据版本").forEachIndexed { index, label ->
                        FilterChip(
                            selected = dataTab == (index == 1),
                            onClick = { dataTab = index == 1 },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                labelColor = PoetryColors.DarkBrown,
                                selectedLabelColor = PoetryColors.CinnabarRed,
                                selectedContainerColor = PoetryColors.CinnabarRed.copy(alpha = .09f)
                            )
                        )
                    }
                }
                key(dataTab) {
                    Column(Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                        for (entry in if (dataTab) history.data else history.app) {
                            var expanded by rememberSaveable(entry.version) { mutableStateOf(entry.version == current) }
                            val tag = if (dataTab) entry.version else "v${entry.version}"
                            val suffix = if (entry.version == current) " · 当前" else ""
                            TextButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.weight(1f)) {
                                    Text(tag + suffix, color = PoetryColors.CinnabarRed)
                                    Text(entry.title, color = PoetryColors.InkBlack)
                                }
                                Text(if (expanded) "收起" else "展开", color = PoetryColors.MediumGray)
                            }
                            if (expanded) Text(entry.body, Modifier.padding(8.dp), color = PoetryColors.DarkBrown)
                            HorizontalDivider(color = PoetryColors.DividerColor)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("返回", color = PoetryColors.CinnabarRed) } }
    )
}
