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
import io.github.sceneview.SceneView
import io.github.sceneview.rememberModelInstance

private val Bg = Color(0xFF101316)
private val Panel = Color(0xFF1B2228)
private val Accent = Color(0xFFC65B35)
private val Muted = Color(0xFF9AA5AE)

private data class Entry(
    val name: String,
    val subtitle: String,
    val category: String,
    val description: String,
    val imageUrl: String? = null,
    val modelUrl: String? = null
)

private data class Ability(
    val name: String,
    val kind: String,
    val description: String,
    val image: String
)

private fun wikiImage(fileName: String) =
    "https://dota2.fandom.com/wiki/Special:FilePath/$fileName"

private val bloodseekerAbilities = listOf(
    Ability("Sanguivore", "Врождённая способность", "Восстанавливает здоровье, когда Bloodseeker добивает существо. Если рядом погибает вражеский герой, убитый союзником, восстановление происходит в уменьшенном объёме.", wikiImage("Sanguivore_icon.png")),
    Ability("Bloodrage", "Обычная способность", "Увеличивает скорость атаки и урон от заклинаний Bloodseeker, но каждую секунду отнимает часть его максимального здоровья. Длительность — 8 секунд.", wikiImage("Bloodrage_icon.png")),
    Ability("Blood Rite", "Обычная способность", "Отмечает область. Через 2,9 секунды враги внутри получают чистый урон и безмолвие.", wikiImage("Blood_Rite_icon.png")),
    Ability("Thirst", "Пассивная способность", "Даёт Bloodseeker дополнительную скорость передвижения, когда здоровье вражеских героев снижается. Эффекты от разных врагов складываются.", wikiImage("Thirst_icon.png")),
    Ability("Rupture", "Ультимейт", "Наносит начальный урон в зависимости от текущего здоровья цели. Перемещение цели вызывает дополнительный урон, зависящий от пройденного расстояния.", wikiImage("Rupture_icon.png"))
)

private val heroes = listOf(
    Entry("Anti-Mage", "Carry", "Герои", "Мобильный керри, который эффективно сражается против героев, зависящих от маны.", wikiImage("Anti-Mage_icon.png"), "https://huggingface.co/datasets/Sqls1/dota2-models/resolve/main/models/heroes/antimage/antimage.glb"),
    Entry("Axe", "Initiator", "Герои", "Инициатор ближнего боя с мощными способностями контроля.", wikiImage("Axe_icon.png"), "https://huggingface.co/datasets/Sqls1/dota2-models/resolve/main/models/heroes/axe/axe.glb"),
    Entry("Bloodseeker", "Carry / Ganker", "Герои", "Ловкий охотник, который чувствует раненых врагов и наказывает противников за передвижение под Rupture.", "https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/heroes/bloodseeker.png", "https://huggingface.co/datasets/Sqls1/dota2-models/resolve/main/models/heroes/bloodseeker/bloodseeker.glb"),
    Entry("Crystal Maiden", "Support", "Герои", "Поддержка с замедлением, обездвиживанием и восстановлением маны.", wikiImage("Crystal_Maiden_icon.png"), "https://huggingface.co/datasets/Sqls1/dota2-models/resolve/main/models/heroes/crystal_maiden/crystal_maiden.glb"),
    Entry("Juggernaut", "Carry", "Герои", "Керри с лечением, неуязвимостью во время Blade Fury и сильным ультимейтом.", wikiImage("Juggernaut_icon.png"), "https://huggingface.co/datasets/Sqls1/dota2-models/resolve/main/models/heroes/juggernaut/juggernaut.glb"),
    Entry("Pudge", "Roamer", "Герои", "Герой с Meat Hook, способный начинать сражения и ловить противников.", wikiImage("Pudge_icon.png"), "https://huggingface.co/datasets/Sqls1/dota2-models/resolve/main/models/heroes/pudge/pudge.glb"),
    Entry("Invoker", "Mid", "Герои", "Сложный маг, комбинирующий способности Quas, Wex и Exort.", wikiImage("Invoker_icon.png"), "https://huggingface.co/datasets/Sqls1/dota2-models/resolve/main/models/heroes/invoker/invoker.glb")
)
private val gameItems = listOf(
    Entry("Blink Dagger", "Active · Mobility", "Предметы", "Позволяет мгновенно переместиться на короткое расстояние."),
    Entry("Black King Bar", "Active · Defense", "Предметы", "Даёт временную защиту от большинства эффектов контроля и магии."),
    Entry("Aghanim's Scepter", "Upgrade", "Предметы", "Улучшает способности многих героев."),
    Entry("Force Staff", "Active · Utility", "Предметы", "Перемещает выбранного героя вперёд.")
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
        Box(modifier.background(Color(0xFF303A41), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            Text(entry.name.take(1), color = Accent, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HeroModelViewer(entry: Entry, modifier: Modifier = Modifier) {
    val modelUrl = entry.modelUrl
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(10.dp)) {
            Text("3D-МОДЕЛЬ · " + entry.name, color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            if (modelUrl == null) {
                Text("3D-модель пока не подключена.", color = Muted, modifier = Modifier.padding(12.dp))
            } else {
                Box(Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
                    SceneView(modifier = Modifier.fillMaxSize()) {
                        rememberModelInstance(modelLoader, modelUrl)?.let { instance ->
                            ModelNode(modelInstance = instance, scaleToUnits = 1.0f, autoAnimate = true)
                        }
                    }
                    Text("Потяните, чтобы вращать · сведите пальцы, чтобы приблизить",
                        color = Color.White, fontSize = 10.sp,
                        modifier = Modifier.align(Alignment.BottomCenter).background(Color(0x99000000), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 5.dp))
                }
            }
        }
    }
}

@Composable
private fun InfoTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(label, color = Muted, fontSize = 11.sp)
            Text(value, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

@Composable
private fun DifficultyTile(level: Int, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text("Сложность", color = Muted, fontSize = 11.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(3) { index ->
                    Text(if (index < level) "◆" else "◇", color = if (index < level) Accent else Muted, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun BloodseekerDetail(entry: Entry) {
    var section by remember { mutableStateOf("Обзор") }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HeroModelViewer(entry, Modifier.fillMaxWidth())
        }
        item {
            AsyncImage(
                model = "https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/heroes/bloodseeker.png",
                contentDescription = "Bloodseeker",
                modifier = Modifier.fillMaxWidth().height(190.dp).background(Panel, RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.height(12.dp))
            Text("ГЕРОЙ · ЛОВКОСТЬ", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text("Bloodseeker", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
            Text("Carry · Ganker", color = Muted)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoTile("Атака", "Ближняя", Modifier.weight(1f))
                DifficultyTile(2, Modifier.weight(1f))
                InfoTile("Скорость", "290", Modifier.weight(1f))
            }
        }
        item {
            ScrollableTabRow(selectedTabIndex = listOf("Обзор", "Способности", "Таланты", "История").indexOf(section), containerColor = Bg, contentColor = Accent) {
                listOf("Обзор", "Способности", "Таланты", "История").forEach { label ->
                    Tab(selected = section == label, onClick = { section = label }, text = { Text(label) })
                }
            }
        }
        when (section) {
            "Обзор" -> {
                item {
                    Text("О герое", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text(entry.description, color = Color(0xFFE1E5E8), fontSize = 14.sp)
                }
                item {
                    Text("Основные характеристики", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoTile("Сила", "24 + 2,7", Modifier.weight(1f))
                        InfoTile("Ловкость", "24 + 3,1", Modifier.weight(1f))
                        InfoTile("Интеллект", "17 + 2,0", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoTile("Урон", "59–65", Modifier.weight(1f))
                        InfoTile("Броня", "6,0", Modifier.weight(1f))
                        InfoTile("Скорость", "290", Modifier.weight(1f))
                    }
                }
                item {
                    Text("Роль в команде", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("Основная роль — керри. Также может играть активного охотника, который ищет ослабленных противников и помогает команде начинать выгодные сражения.", color = Color(0xFFE1E5E8), fontSize = 14.sp)
                }
            }
            "Способности" -> {
                items(bloodseekerAbilities) { ability ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.Top) {
                            AsyncImage(model = ability.image, contentDescription = ability.name, modifier = Modifier.size(58.dp).background(Bg, RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(ability.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(ability.kind, color = Accent, fontSize = 11.sp)
                                Spacer(Modifier.height(5.dp))
                                Text(ability.description, color = Color(0xFFE1E5E8), fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
            "Таланты" -> {
                item {
                    Text("Древо талантов", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    listOf(
                        "25 уровень" to "+15% к максимальной скорости передвижения от Thirst  |  +3 сек. безмолвия от Blood Rite",
                        "20 уровень" to "+15 к ловкости  |  +400 к дальности применения Rupture",
                        "15 уровень" to "+100 к урону Blood Rite  |  −0,7% потери максимального здоровья от Bloodrage",
                        "10 уровень" to "+30 к скорости атаки от Bloodrage  |  +200 к здоровью"
                    ).forEach { (level, talent) ->
                        Card(Modifier.fillMaxWidth().padding(top = 8.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
                            Column(Modifier.padding(12.dp)) {
                                Text(level, color = Accent, fontWeight = FontWeight.Bold)
                                Text(talent, color = Color.White, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
            else -> item {
                Text("История Bloodseeker", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("Стригвир — охотник, служащий Близнецам Обескровленным. Он отправляется на поиски крови, чтобы утолить их неутолимую жажду. Его ритуалы связывают охотника с теми, кому он приносит добычу.", color = Color(0xFFE1E5E8), fontSize = 14.sp)
                Text("Полный текст истории и актуальные данные доступны в официальной энциклопедии Dota 2.", color = Muted, fontSize = 12.sp)
            }
        }
        item {
            Text("Данные способностей и талантов могут меняться с обновлениями Dota 2.", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun GenericDetail(entry: Entry) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            if (entry.category == "Герои") HeroModelViewer(entry, Modifier.fillMaxWidth())
            EntryArtwork(entry, Modifier.fillMaxWidth().height(190.dp))
            Text(entry.category.uppercase(), color = Muted, fontSize = 12.sp)
            Text(entry.name, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(entry.subtitle, color = Accent)
            Text(entry.description, color = Color(0xFFE1E5E8), fontSize = 16.sp)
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
    MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Panel, primary = Accent, onBackground = Color.White, onSurface = Color.White)) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            Column {
                Column(Modifier.fillMaxWidth().background(Color(0xFF171D22)).padding(18.dp)) {
                    Text("DOTA 2", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("WIKI HELPER", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Герои, предметы и косметика", color = Muted, fontSize = 12.sp)
                }
                if (selected != null) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Text("← Назад к списку", color = Accent, modifier = Modifier.clickable { selected = null })
                    }
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        if (selected!!.name == "Bloodseeker") BloodseekerDetail(selected!!)
                        else GenericDetail(selected!!)
                    }
                } else if (tab == "Главная") {
                    Column(Modifier.weight(1f).fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Добро пожаловать", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("Справочник Dota 2 без цен и отслеживания рынка.", color = Muted)
                        listOf("Герои", "Предметы", "Нейтральные предметы", "Косметика").forEach { label ->
                            Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth().clickable { tab = if (label == "Нейтральные предметы") "Предметы" else label }) {
                                Text(label, Modifier.padding(18.dp), color = Color.White, fontSize = 18.sp)
                            }
                        }
                    }
                } else {
                    OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth().padding(14.dp), placeholder = { Text("Поиск...") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true)
                    val filtered = current.filter { it.name.contains(query, true) || it.subtitle.contains(query, true) }
                    LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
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
                NavigationBar(containerColor = Panel) {
                    listOf("Главная", "Герои", "Предметы", "Косметика", "Избранное").forEach { label ->
                        NavigationBarItem(selected = tab == label, onClick = { tab = label; selected = null; query = "" }, icon = {
                            Text(when (label) { "Главная" -> "⌂"; "Герои" -> "♟"; "Предметы" -> "◇"; "Косметика" -> "✦"; else -> "♥" })
                        }, label = { Text(label, fontSize = 9.sp) })
                    }
                }
            }
        }
    }
}