package com.nalansitan.chinesepoetry.presentation.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nalansitan.chinesepoetry.domain.model.Library
import com.nalansitan.chinesepoetry.presentation.ui.theme.PoetryColors

private val sections = linkedMapOf(
    "古文经典" to linkedMapOf("guwen" to "古文观止", "selected" to "古文名篇", "you_meng_ying" to "幽梦影"),
    "四书" to Library.books,
    "诗词曲赋" to linkedMapOf(
        "tang_shi" to "唐诗", "song_shi" to "宋诗", "song_ci" to "宋词",
        "shi_jing" to "诗经", "chu_ci" to "楚辞", "yuan_qu" to "元曲"
    ),
    "名家与词集" to linkedMapOf(
        "cao_cao" to "曹操诗集", "hua_jian_ji" to "花间集", "nan_tang" to "南唐二主词", "nalan_ci" to "纳兰词"
    ),
    "古文专题" to Library.themes.mapValues { it.value.name }
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(onBack: () -> Unit, onOpen: (String) -> Unit) {
    Scaffold(
        containerColor = PoetryColors.PaperWhite,
        topBar = {
            TopAppBar(
                title = { Text("全部典籍", color = PoetryColors.InkBlack) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回", tint = PoetryColors.InkBlack)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PoetryColors.PaperWhite)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            sections.forEach { (heading, entries) ->
                item(key = heading) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(heading, color = PoetryColors.CinnabarRed, style = MaterialTheme.typography.titleMedium)
                        val columns = if (entries.size == 4) 2 else 3
                        entries.entries.chunked(columns).forEach { line ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(IntrinsicSize.Min)) {
                                line.forEach { (key, name) ->
                                    Surface(
                                        color = PoetryColors.DarkBrown.copy(alpha = .055f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f).fillMaxHeight()
                                    ) {
                                        Box(
                                            Modifier.clickable { onOpen(key) }.heightIn(min = 52.dp).padding(6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(name, color = PoetryColors.InkBlack, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
