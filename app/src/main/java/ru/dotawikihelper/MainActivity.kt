package ru.dotawikihelper

import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage

private val Bg = Color(0xFF101316)
private val Panel = Color(0xFF1B2228)
private val Accent = Color(0xFFC65B35)
private val Muted = Color(0xFF9AA5AE)

private data class Entry(
    val name: String, val category: String, val subtitle: String, val description: String,
    val image: String = "", val model: String = "", val tags: List<String> = emptyList(),
    val details: List<Pair<String,String>> = emptyList()
)

private fun hero(name:String, role:String, attr:String, desc:String, file:String, model:String="", stats:List<Pair<String,String>> = emptyList()) =
    Entry(name,"Герои",role+" · "+attr,desc,
        "https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/heroes/$file.png",model,
        listOf(role,attr),stats)

private val heroes = listOf(
 hero("Anti-Mage","Carry","Ловкость","Мобильный керри, который особенно эффективен против противников, зависящих от маны.","antimage","https://huggingface.co/datasets/Sqls1/dota2-models/resolve/main/models/heroes/antimage/antimage.glb",listOf("Атака" to "Ближняя","Сложность" to "2/3")),
 hero("Axe","Initiator","Сила","Инициатор ближнего боя, провоцирующий противников и открывающий командные сражения.","axe","https://huggingface.co/datasets/Sqls1/dota2-models/resolve/main/models/heroes/axe/axe.glb"),
 hero("Bloodseeker","Carry / Ganker","Ловкость","Охотник, который чувствует раненых врагов и наказывает противников за передвижение под Rupture.","bloodseeker","https://huggingface.co/datasets/Sqls1/dota2-models/resolve/main/models/heroes/bloodseeker/bloodseeker.glb",listOf("Атака" to "Ближняя","Сложность" to "2/3","Скорость" to "290","Сила" to "24 + 2,7","Ловкость" to "24 + 3,1","Интеллект" to "17 + 2,0")),
 hero("Crystal Maiden","Support","Интеллект","Поддержка с замедлением, обездвиживанием и помощью союзникам с маной.","crystal_maiden","https://huggingface.co/datasets/Sqls1/dota2-models/resolve/main/models/heroes/crystal_maiden/crystal_maiden.glb"),
 hero("Juggernaut","Carry","Ловкость","Керри с лечением, защитой во время Blade Fury и сильным одиночным ультимейтом.","juggernaut","https://huggingface.co/datasets/Sqls1/dota2-models/resolve/main/models/heroes/juggernaut/juggernaut.glb"),
 hero("Pudge","Roamer / Initiator","Сила","Герой, который ловит противников Meat Hook и создаёт пространство для команды.","pudge","https://huggingface.co/datasets/Sqls1/dota2-models/resolve/main/models/heroes/pudge/pudge.glb"),
 hero("Invoker","Mid","Интеллект","Сложный маг, комбинирующий Quas, Wex и Exort для создания набора заклинаний.","invoker","https://huggingface.co/datasets/Sqls1/dota2-models/resolve/main/models/heroes/invoker/invoker.glb"),
 hero("Phantom Assassin","Carry","Ловкость","Мобильный керри, выбирающий уязвимые цели и наносящий мощные критические удары.","phantom_assassin"),
 hero("Rubick","Support","Интеллект","Поддержка, способная похищать и применять заклинания противников.","rubick"),
 hero("Wraith King","Carry","Сила","Выносливый герой с оглушением и возможностью вернуться в бой.","skeleton_king")
)

private val items = listOf(
 Entry("Blink Dagger","Предметы","Equipment","Позволяет мгновенно переместиться на короткое расстояние.",image="https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/items/blink.png",details=listOf("Категория" to "Equipment","Назначение" to "Инициация и перемещение")),
 Entry("Black King Bar","Предметы","Equipment","Даёт временную защиту от большинства эффектов контроля и магии.",image="https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/items/black_king_bar.png",details=listOf("Категория" to "Equipment","Назначение" to "Защита")),
 Entry("Aghanim's Scepter","Предметы","Equipment","Улучшает или изменяет способности многих героев.",image="https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/items/ultimate_scepter.png",details=listOf("Категория" to "Equipment")),
 Entry("Aghanim's Shard","Предметы","Miscellaneous","Открывает дополнительное улучшение способности героя.",image="https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/items/aghanims_shard.png",details=listOf("Категория" to "Miscellaneous")),
 Entry("Force Staff","Предметы","Equipment","Перемещает выбранного героя вперёд.",image="https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/items/force_staff.png",details=listOf("Категория" to "Equipment")),
 Entry("Observer Ward","Предметы","Consumables","Предоставляет обзор выбранной области карты.",image="https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/items/ward_observer.png",details=listOf("Категория" to "Consumables")),
 Entry("Sentry Ward","Предметы","Consumables","Помогает обнаруживать невидимых существ и вражеские варды.",image="https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/items/ward_sentry.png",details=listOf("Категория" to "Consumables")),
 Entry("Trusty Shovel","Нейтральные предметы","Neutral","Нейтральный предмет; состав и тиры могут меняться между патчами.",image="https://cdn.cloudflare.steamstatic.com/apps/dota2/images/dota_react/items/enchanted_quiver.png",details=listOf("Категория" to "Neutral items"))
)

private val cosmetics = listOf(
 Entry("Manifold Paradox","Косметика","Arcana · Phantom Assassin","Аркана Phantom Assassin с отдельной моделью и визуальными эффектами."),
 Entry("Bladeform Legacy","Косметика","Arcana · Juggernaut","Аркана Juggernaut с изменённым внешним видом и эффектами."),
 Entry("The Magus Cypher","Косметика","Arcana · Rubick","Аркана Rubick с изменёнными визуальными эффектами."),
 Entry("Feast of Abscession","Косметика","Arcana · Pudge","Аркана Pudge с уникальным оформлением."),
 Entry("Frost Avalanche","Косметика","Набор · Crystal Maiden","Косметический набор для Crystal Maiden.")
)

private val builds = listOf(
 Entry("Bloodseeker · Carry","Сборки","Carry · Safe Lane","Старт: Tango, набор веточек и предметы на линию. Ранний этап: Boots и предметы на фарм. Далее выбирайте защиту или урон по составу противника.",details=listOf("Старт" to "Tango · Iron Branch","Ранняя игра" to "Boots · предметы на фарм","Основные слоты" to "Выбор по ситуации","Важно" to "Сборка ориентировочная, не фиксированная")),
 Entry("Anti-Mage · Carry","Сборки","Carry · Safe Lane","План игры строится вокруг безопасного фарма, ускорения ключевых предметов и выбора момента для командных действий.",details=listOf("Роль" to "Carry","Линия" to "Safe Lane","План" to "Фарм → ключевые предметы → командные бои")),
 Entry("Crystal Maiden · Support","Сборки","Support · Lane","Приоритет — помощь на линии, обзор карты и сохранение позиции в командных сражениях.",details=listOf("Роль" to "Support","Задачи" to "Обзор · контроль · помощь команде"))
)

private val guides = listOf(
 Entry("Линии и роли","Гайды","Основы","Safe Lane обычно предназначена для керри и поддержки; Mid Lane — для героя, которому важен уровень; Off Lane — для инициатора или сложной линии. Роли зависят от состава и стратегии."),
 Entry("Контроль карты","Гайды","Обзор и перемещения","Используйте Observer Ward для обзора важных проходов и целей. Sentry Ward помогает обнаруживать вражеские варды и невидимых героев. Меняйте расположение обзора вместе с перемещением команды."),
 Entry("Командные сражения","Гайды","Тактика","Перед началом драки определите ключевые способности контроля, позиции поддержки и приоритетные цели. Не начинайте бой без информации о важных противниках."),
 Entry("Рошан и объекты","Гайды","Цели карты","Контролируйте подходы к Рошану и важным объектам, заранее расставляйте обзор и согласовывайте действия команды.")
)

private val patches = listOf(
 Entry("История обновлений","Патчи","Справка","Раздел для заметок по изменениям героев, предметов, карты и механик. Актуальные официальные заметки доступны на сайте Dota 2."),
 Entry("Проверка актуальности","Патчи","Важно","Числа характеристик, таланты, способности и нейтральные предметы могут меняться. В этой версии демонстрационные записи не следует считать подтверждёнными данными последнего патча.")
)

private val matchups = listOf(
 Entry("Bloodseeker · Matchups","Контрпики","Общие заметки","Эффективность зависит от стадии игры, союзников, предметов и исполнения. Проверяйте мобильность, способы снять Rupture и возможность пережить инициацию."),
 Entry("Anti-Mage · Matchups","Контрпики","Общие заметки","Оценивайте наличие контроля, раннего давления и героев, способных мешать безопасному фарму.")
)

private val mapGuides = listOf(
 Entry("Observer Ward","Карта и варды","Обзор","Ставьте обзор так, чтобы видеть входы в лес, подходы к объектам и маршруты перемещения соперников."),
 Entry("Sentry Ward","Карта и варды","Обнаружение","Используйте обнаружение для проверки подозрительных мест и защиты собственного обзора."),
 Entry("Ротации","Карта и варды","Перемещения","После продвижения линии согласуйте перемещение с союзниками и заранее контролируйте подходы.")
)

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { DotaApp() } }
}

@Composable
private fun ModelViewer(url:String, name:String) {
 AndroidView(
  modifier=Modifier.fillMaxWidth().height(270.dp).background(Color(0xFF090D10),RoundedCornerShape(14.dp)),
  factory={ context -> WebView(context).apply {
   settings.javaScriptEnabled=true
   settings.domStorageEnabled=true
   setBackgroundColor(android.graphics.Color.rgb(9,13,16))
   loadDataWithBaseURL("https://modelviewer.dev/",
    """<!doctype html><html><head><meta name="viewport" content="width=device-width, initial-scale=1"><script type="module" src="https://ajax.googleapis.com/ajax/libs/model-viewer/3.5.0/model-viewer.min.js"></script><style>html,body{margin:0;width:100%;height:100%;background:#090d10;color:#fff;font-family:Arial}model-viewer{width:100%;height:100%;background:#090d10}p{position:absolute;bottom:2px;left:8px;font-size:11px;color:#c5cbd0}</style></head><body><model-viewer src="$url" camera-controls auto-rotate autoplay shadow-intensity="1" exposure="1" alt="$name"></model-viewer><p>Вращайте модель пальцем · масштаб двумя пальцами</p></body></html>""",
    "text/html","UTF-8",null)
  } },
  update={ }
 )
}

@Composable
private fun EntryCard(entry:Entry, onClick:()->Unit, favorite:Boolean=false, onFavorite:(()->Unit)?=null) {
 Card(Modifier.fillMaxWidth().clickable(onClick=onClick),colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(13.dp)) {
  Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
   if(entry.image.isNotBlank()) AsyncImage(model=entry.image,contentDescription=entry.name,modifier=Modifier.size(62.dp),contentScale=androidx.compose.ui.layout.ContentScale.Crop)
   else Box(Modifier.size(62.dp).background(Color(0xFF303A41),RoundedCornerShape(9.dp)),contentAlignment=Alignment.Center){Text(entry.name.take(1),color=Accent,fontSize=24.sp,fontWeight=FontWeight.Bold)}
   Column(Modifier.weight(1f).padding(start=12.dp)) {
    Text(entry.name,color=Color.White,fontWeight=FontWeight.Bold,fontSize=16.sp)
    Text(entry.subtitle,color=Accent,fontSize=12.sp)
    Text(entry.description,maxLines=2,color=Muted,fontSize=11.sp)
   }
   if(onFavorite!=null) IconButton(onClick=onFavorite){Icon(Icons.Default.Favorite,null,tint=if(favorite) Accent else Muted)}
  }
 }
}

@Composable
private fun Detail(entry:Entry) {
 LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  item {
   if(entry.model.isNotBlank()) {
    Text("3D-МОДЕЛЬ · "+entry.name,color=Accent,fontWeight=FontWeight.Bold,fontSize=11.sp)
    ModelViewer(entry.model,entry.name)
   }
   if(entry.image.isNotBlank()) AsyncImage(model=entry.image,contentDescription=entry.name,modifier=Modifier.fillMaxWidth().height(190.dp),contentScale=androidx.compose.ui.layout.ContentScale.Fit)
   Text(entry.category.uppercase(),color=Muted,fontSize=11.sp)
   Text(entry.name,color=Color.White,fontSize=27.sp,fontWeight=FontWeight.ExtraBold)
   Text(entry.subtitle,color=Accent)
   Text(entry.description,color=Color(0xFFE1E5E8),fontSize=14.sp)
  }
  if(entry.details.isNotEmpty()) item {
   Text("Характеристики и заметки",color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold)
   entry.details.forEach { (k,v) -> Row(Modifier.fillMaxWidth().padding(vertical=5.dp),horizontalArrangement=Arrangement.SpaceBetween){Text(k,color=Muted);Text(v,color=Color.White,fontSize=13.sp)} }
  }
  if(entry.category=="Герои") {
   item { Text("Разделы героя",color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold) }
   val heroSections=listOf("Способности" to "Врождённая способность, активные и пассивные умения, ультимейт. Описание и числовые параметры необходимо сверять с текущим патчем.","Таланты" to "Древо талантов: выбор на 10, 15, 20 и 25 уровнях. Варианты зависят от героя и обновления.","Фасеты и улучшения" to "Фасеты, Aghanim's Scepter и Aghanim's Shard могут менять стиль игры и способности.","Роли и линии" to "Carry, Support, Mid, Offlane и Roamer — ориентиры, а не жёсткие ограничения.","История" to "История героя и его место в мире Dota 2.")
   item { heroSections.forEach { (t,d) -> Card(Modifier.fillMaxWidth().padding(vertical=4.dp),colors=CardDefaults.cardColors(containerColor=Panel)){Column(Modifier.padding(12.dp)){Text(t,color=Accent,fontWeight=FontWeight.Bold);Text(d,color=Color(0xFFE1E5E8),fontSize=13.sp)}} } }
  }
  if(entry.category=="Контрпики") item { Text("Сравнивайте способности, контроль, мобильность, дальность атаки и тайминги предметов. Универсального контрпика без учёта состава команды нет.",color=Muted) }
  item { Text("Справочные заметки могут быть неполными и не заменяют актуальные игровые данные.",color=Muted,fontSize=11.sp) }
 }
}

@Composable
private fun DotaApp() {
 val tabs=listOf("Главная","Герои","Предметы","Нейтральные","Сборки","Гайды","Контрпики","Карта","Косметика","Патчи","Профиль","Избранное")
 var tab by remember { mutableStateOf("Главная") }
 var query by remember { mutableStateOf("") }
 var itemCategory by remember { mutableStateOf("Все") }
 var selected by remember { mutableStateOf<Entry?>(null) }
 var favorites by remember { mutableStateOf(setOf<String>()) }
 var playerId by remember { mutableStateOf("") }
 var playerRegion by remember { mutableStateOf("Любой регион") }
 val all=heroes+items+cosmetics+builds+guides+patches+matchups+mapGuides
 val current=when(tab) {
  "Герои"->heroes
  "Предметы"->items.filter{it.category=="Предметы"}
  "Нейтральные"->items.filter{it.category=="Нейтральные предметы"}
  "Сборки"->builds
  "Гайды"->guides
  "Контрпики"->matchups
  "Карта"->mapGuides
  "Косметика"->cosmetics
  "Патчи"->patches
  "Избранное"->all.filter{it.name in favorites}
  else->emptyList()
 }
 MaterialTheme(colorScheme=darkColorScheme(background=Bg,surface=Panel,primary=Accent,onBackground=Color.White,onSurface=Color.White)) {
  Surface(Modifier.fillMaxSize(),color=Bg) {
   Column {
    Column(Modifier.fillMaxWidth().background(Color(0xFF171D22)).padding(horizontal=16.dp,vertical=12.dp)) {
     Text("DOTA 2",color=Accent,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=3.sp)
     Text("WIKI HELPER",color=Color.White,fontSize=23.sp,fontWeight=FontWeight.ExtraBold)
     Text("Энциклопедия · гайды · сборки",color=Muted,fontSize=11.sp)
    }
    if(selected!=null) {
     Text("← Назад",color=Accent,modifier=Modifier.clickable{selected=null}.padding(14.dp))
     Detail(selected!!)
    } else if(tab=="Главная") {
     LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(15.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
      item { Text("Добро пожаловать",color=Color.White,fontSize=23.sp,fontWeight=FontWeight.Bold);Text("Справочник по героям, предметам и тактике Dota 2.",color=Muted) }
      item { Text("БАЗА ЗНАНИЙ",color=Accent,fontWeight=FontWeight.Bold,fontSize=11.sp) }
      items(listOf("Герои","Предметы","Нейтральные","Сборки","Гайды","Контрпики","Карта","Косметика","Патчи")) { name ->
       Card(Modifier.fillMaxWidth().clickable{tab=name},colors=CardDefaults.cardColors(containerColor=Panel)){Row(Modifier.padding(15.dp),verticalAlignment=Alignment.CenterVertically){Text(name,color=Color.White,fontSize=16.sp,fontWeight=FontWeight.SemiBold);Spacer(Modifier.weight(1f));Text("›",color=Accent,fontSize=22.sp)}}
      }
      item { Text("Профиль игрока",color=Color.White,fontWeight=FontWeight.Bold);Text("Введите публичный SteamID64, чтобы перейти к поиску статистики (в этой версии отображается форма, подключение статистического сервиса ещё не реализовано).",color=Muted,fontSize=12.sp);OutlinedTextField(playerId,{playerId=it},modifier=Modifier.fillMaxWidth(),label={Text("SteamID64")},singleLine=true);Text("Регион: $playerRegion",color=Muted);Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("Любой регион","EU","NA","SEA").forEach{OutlinedButton(onClick={playerRegion=it}){Text(it)}}} }
      item { Text("Данные последнего патча и часть справочных описаний требуют проверки перед использованием в игре.",color=Muted,fontSize=11.sp) }
     }
    } else {
     if(tab=="Предметы" || tab=="Нейтральные") {
      val categories=if(tab=="Предметы") listOf("Все","Consumables","Attributes","Equipment","Miscellaneous","Secret Shop") else listOf("Все","Neutral")
      Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal=10.dp,vertical=5.dp),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
       categories.forEach { category ->
        FilterChip(selected=itemCategory==category,onClick={itemCategory=category},label={Text(category,fontSize=11.sp)})
       }
      }
     }
     OutlinedTextField(query,{query=it},modifier=Modifier.fillMaxWidth().padding(horizontal=14.dp,vertical=8.dp),placeholder={Text("Поиск по разделу")},leadingIcon={Icon(Icons.Default.Search,null)},singleLine=true)
     val categoryFiltered=if(tab=="Предметы" || tab=="Нейтральные") current.filter{itemCategory=="Все" || it.subtitle==itemCategory} else current
     val filtered=categoryFiltered.filter{it.name.contains(query,true)||it.subtitle.contains(query,true)||it.description.contains(query,true)}
     if(tab=="Герои" || tab=="Предметы" || tab=="Нейтральные") {
      LazyVerticalGrid(
       columns=GridCells.Fixed(4),
       modifier=Modifier.weight(1f).fillMaxWidth(),
       contentPadding=PaddingValues(horizontal=10.dp,vertical=10.dp),
       horizontalArrangement=Arrangement.spacedBy(9.dp),
       verticalArrangement=Arrangement.spacedBy(9.dp)
      ) {
       gridItems(filtered) { e ->
        Card(
         modifier=Modifier.fillMaxWidth().aspectRatio(1f).clickable{selected=e},
         colors=CardDefaults.cardColors(containerColor=Panel),
         shape=RoundedCornerShape(10.dp)
        ) {
         if(e.image.isNotBlank()) {
          AsyncImage(
           model=e.image,
           contentDescription=e.name,
           modifier=Modifier.fillMaxSize(),
           contentScale=androidx.compose.ui.layout.ContentScale.Crop
          )
         } else {
          Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) {
           Text(e.name.take(1),color=Accent,fontSize=28.sp,fontWeight=FontWeight.Bold)
          }
         }
        }
       }
       if(filtered.isEmpty()) item { Text("Ничего не найдено.",color=Muted,modifier=Modifier.padding(20.dp)) }
      }
     } else {
      LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(horizontal=14.dp,vertical=6.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
       items(filtered){e->EntryCard(e,{selected=e},e.name in favorites){favorites=if(e.name in favorites)favorites-e.name else favorites+e.name}}
       if(filtered.isEmpty()) item{Text("Ничего не найдено.",color=Muted,modifier=Modifier.padding(20.dp))}
      }
     }
    }
    Row(Modifier.fillMaxWidth().background(Panel).horizontalScroll(rememberScrollState()).padding(vertical=4.dp),horizontalArrangement=Arrangement.spacedBy(2.dp)) {
     tabs.forEach { name ->
      Text(name,color=if(tab==name)Accent else Muted,fontSize=11.sp,fontWeight=if(tab==name)FontWeight.Bold else FontWeight.Normal,
       modifier=Modifier.clickable{tab=name;selected=null;query="";itemCategory="Все"}.padding(horizontal=10.dp,vertical=12.dp))
     }
    }
   }
  }
 }
}
