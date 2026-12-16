package ru.dotawikihelper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private val Bg = Color(0xFF101316)
private val Panel = Color(0xFF1B2228)
private val Accent = Color(0xFFC65B35)
private val Muted = Color(0xFF9AA5AE)

private data class Entry(
    val name: String,
    val subtitle: String,
    val category: String,
    val description: String,
    val imageUrl: String? = null
)

private fun wikiImage(fileName: String) =
    "https://dota2.fandom.com/wiki/Special:FilePath/$fileName"

private val heroes = listOf(
    Entry("Anti-Mage", "Антимаг · Carry", "Герои", "Мобильный керри, который эффективно сражается против героев, зависящих от маны.", wikiImage("Anti-Mage_icon.png")),
    Entry("Axe", "Акс · Initiator", "Герои", "Инициатор ближнего боя с мощными способностями контроля.", wikiImage("Axe_icon.png")),
    Entry("Crystal Maiden", "Хрустальная дева · Support", "Герои", "Поддержка с замедлением, обездвиживанием и восстановлением маны.", wikiImage("Crystal_Maiden_icon.png")),
    Entry("Juggernaut", "Юрнеро · Carry", "Герои", "Керри с лечением, неуязвимостью во время Blade Fury и сильным ультимейтом.", wikiImage("Juggernaut_icon.png")),
    Entry("Pudge", "Пудж · Roamer", "Герои", "Герой с Meat Hook, способный начинать сражения и ловить противников.", wikiImage("Pudge_icon.png")),
    Entry("Invoker", "Инвокер · Mid", "Герои", "Сложный маг, комбинирующий способности Quas, Wex и Exort.", wikiImage("Invoker_icon.png"))
)
private val gameItems = listOf(
    Entry("Blink Dagger", "Кинжал · Активный предмет", "Предметы", "Позволяет мгновенно переместиться на короткое расстояние."),
    Entry("Black King Bar", "БКБ · Активный предмет", "Предметы", "Даёт временную защиту от большинства эффектов контроля и магии."),
    Entry("Aghanim's Scepter", "Аганим · Улучшение", "Предметы", "Улучшает способности многих героев."),
    Entry("Force Staff", "Посох · Активный предмет", "Предметы", "Перемещает выбранного героя вперёд.")
)
private val cosmetics = listOf(
    Entry("Manifold Paradox", "Arcana · Phantom Assassin", "Косметика", "Аркана Phantom Assassin. Косметический предмет, изменяющий внешний вид героя."),
    Entry("Bladeform Legacy", "Arcana · Juggernaut", "Косметика", "Аркана Juggernaut с отдельными визуальными эффектами."),
    Entry("The Magus Cypher", "Arcana · Rubick", "Косметика", "Аркана Rubick с изменёнными эффектами способностей."),
    Entry("Feast of Abscession", "Arcana · Pudge", "Косметика", "Аркана Pudge с уникальными визуальными эффектами."),
    Entry("Frost Avalanche", "Набор · Crystal Maiden", "Косметика", "Косметический набор для Crystal Maiden.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DotaApp() }
    }
}

@Composable
private fun EntryArtwork(entry: Entry, modifier: Modifier = Modifier) {
    if (entry.imageUrl != null) {
        AsyncImage(
            model = entry.imageUrl,
            contentDescription = entry.name,
            modifier = modifier.background(Color(0xFF303A41), RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = modifier.background(Color(0xFF303A41), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(entry.name.take(1), color = Accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DotaApp() {
    var tab by remember { mutableStateOf("Главная") }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Entry?>(null) }
    var favorites by remember { mutableStateOf(setOf<String>()) }
    val all = heroes + gameItems + cosmetics
    val current = when (tab) {
        "Герои" -> heroes
        "Предметы" -> gameItems
        "Косметика" -> cosmetics
        "Избранное" -> all.filter { it.name in favorites }
        else -> emptyList()
    }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Accent, onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            Column {
                Column(Modifier.fillMaxWidth().background(Color(0xFF171D22)).padding(18.dp)) {
                    Text("DOTA 2", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("WIKI HELPER", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Герои, предметы и косметика", color = Muted, fontSize = 12.sp)
                }
                if (selected != null) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("← Назад", color = Accent, modifier = Modifier.clickable { selected = null })
                    }
                    Column(Modifier.padding(20.dp)) {
                        EntryArtwork(selected!!, Modifier.fillMaxWidth().height(190.dp))
                        Spacer(Modifier.height(18.dp))
                        Text(selected!!.category.uppercase(), color = Muted, fontSize = 12.sp)
                        Text(selected!!.name, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Text(selected!!.subtitle, color = Accent)
                        Spacer(Modifier.height(18.dp))
                        Text(selected!!.description, color = Color(0xFFE1E5E8), fontSize = 16.sp)
                        Spacer(Modifier.height(18.dp))
                        Text("Изображения героев загружаются с Dota 2 Wiki. Права на изображения принадлежат их авторам.", color = Muted, fontSize = 11.sp)
                    }
                } else {
                    if (tab == "Главная") {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Добро пожаловать", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                            Text("Справочник Dota 2 без цен и отслеживания рынка.", color = Muted)
                            listOf("Герои", "Предметы", "Косметика").forEach { label ->
                                Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth().clickable { tab = label }) {
                                    Text(label, Modifier.padding(18.dp), color = Color.White, fontSize = 18.sp)
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth().padding(14.dp),
                            placeholder = { Text("Поиск...") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true
                        )
                        val filtered = current.filter { it.name.contains(query, true) || it.subtitle.contains(query, true) }
                        LazyColumn(contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            items(filtered) { entry ->
                                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        EntryArtwork(entry, Modifier.size(58.dp))
                                        Column(Modifier.weight(1f).padding(start = 12.dp).clickable { selected = entry }) {
                                            Text(entry.name, color = Color.White, fontWeight = FontWeight.Bold)
                                            Text(entry.subtitle, color = Muted, fontSize = 12.sp)
                                        }
                                        IconButton(onClick = { favorites = if (entry.name in favorites) favorites - entry.name else favorites + entry.name }) {
                                            Icon(Icons.Default.Favorite, null, tint = if (entry.name in favorites) Accent else Muted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                NavigationBar(containerColor = Panel) {
                    listOf("Главная", "Герои", "Предметы", "Косметика", "Избранное").forEach { label ->
                        NavigationBarItem(selected = tab == label, onClick = { tab = label; selected = null; query = "" }, icon = {
                            Text(when(label) { "Главная" -> "⌂"; "Герои" -> "♟"; "Предметы" -> "◇"; "Косметика" -> "✦"; else -> "♥" })
                        }, label = { Text(label, fontSize = 9.sp) })
                    }
                }
            }
        }
    }
}