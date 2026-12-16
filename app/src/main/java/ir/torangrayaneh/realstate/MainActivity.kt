package ir.torangrayaneh.realstate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private val android.content.Context.store by preferencesDataStore(name = "realstate")
private val Gold = Color(0xFFD6AE62)
private val Dark = Color(0xFF101114)
private val Panel = Color(0xFF1D2026)
private val Gray = Color(0xFF9A9DA6)

data class Estate(val id: Long, val title: String, val deal: String, val owner: String,
                  val phone: String, val area: String, val price: String,
                  val deposit: String, val rent: String, val address: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RealstateHome() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RealstateHome() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val dataKey = stringPreferencesKey("estate_list")
    var estates by remember { mutableStateOf(listOf<Estate>()) }
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("همه") }
    var adding by remember { mutableStateOf(false) }
    var detail by remember { mutableStateOf<Estate?>(null) }

    LaunchedEffect(Unit) {
        context.store.data.collect { prefs ->
            val json = JSONArray(prefs[dataKey] ?: "[]")
            estates = (0 until json.length()).map { i ->
                val o = json.getJSONObject(i)
                Estate(o.getLong("id"), o.getString("title"), o.getString("deal"),
                    o.getString("owner"), o.getString("phone"), o.getString("area"),
                    o.getString("price"), o.getString("deposit"), o.getString("rent"),
                    o.getString("address"))
            }
        }
    }

    fun save(list: List<Estate>) {
        scope.launch {
            val arr = JSONArray()
            list.forEach { e ->
                arr.put(JSONObject().apply {
                    put("id", e.id); put("title", e.title); put("deal", e.deal)
                    put("owner", e.owner); put("phone", e.phone); put("area", e.area)
                    put("price", e.price); put("deposit", e.deposit); put("rent", e.rent)
                    put("address", e.address)
                })
            }
            context.store.edit { it[dataKey] = arr.toString() }
        }
    }

    val shown = estates.filter { e ->
        (filter == "همه" || e.deal == filter) &&
        (e.title + e.owner + e.phone + e.address).contains(search, ignoreCase = true)
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, secondary = Gold,
        background = Dark, surface = Panel, onPrimary = Color.Black)) {
        Scaffold(containerColor = Dark, floatingActionButton = {
            FloatingActionButton(onClick = { adding = true }, containerColor = Gold, contentColor = Color.Black) {
                Icon(Icons.Default.Add, contentDescription = "افزودن")
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
                Row(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 18.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("REALSTATE", color = Gold, fontSize = 12.sp, letterSpacing = 3.sp)
                        Text("مدیریت هوشمند املاک", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        Text("مرکز ثبت و پیگیری فایل‌های ملکی", color = Gray, fontSize = 12.sp)
                    }
                    Icon(Icons.Default.HomeWork, null, tint = Gold, modifier = Modifier.size(38.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Summary("کل فایل‌ها", estates.size.toString(), Modifier.weight(1f))
                    Summary("خرید و فروش", estates.count { it.deal == "خرید و فروش" }.toString(), Modifier.weight(1f))
                    Summary("رهن و اجاره", estates.count { it.deal == "رهن و اجاره" }.toString(), Modifier.weight(1f))
                }
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(value = search, onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    placeholder = { Text("جستجو نام مالک، تلفن یا آدرس") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Gold) },
                    shape = RoundedCornerShape(15.dp))
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("همه", "خرید و فروش", "رهن و اجاره").forEach { item ->
                        FilterChip(selected = filter == item, onClick = { filter = item },
                            label = { Text(item, fontSize = 11.sp) })
                    }
                }
                Text("فایل‌های ملکی", color = Color.White, fontSize = 17.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 12.dp))
                if (shown.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.HomeWork, null, tint = Gray, modifier = Modifier.size(44.dp))
                            Text(if (estates.isEmpty()) "هنوز فایلی ثبت نشده" else "نتیجه‌ای پیدا نشد", color = Gray)
                            Text("برای ثبت اولین ملک، دکمه + را بزنید", color = Gray, fontSize = 12.sp)
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 90.dp)) {
                        items(shown, key = { it.id }) { estate ->
                            Card(Modifier.fillMaxWidth().clickable { detail = estate },
                                colors = CardDefaults.cardColors(containerColor = Panel),
                                shape = RoundedCornerShape(15.dp)) {
                                Column(Modifier.padding(15.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(estate.title, Modifier.weight(1f), color = Color.White,
                                            fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text(estate.deal, color = Gold, fontSize = 11.sp)
                                    }
                                    Text(estate.area + " متر  •  " + estate.address, color = Gray, fontSize = 12.sp)
                                    Text(if (estate.deal == "رهن و اجاره")
                                        "ودیعه: " + estate.deposit + "  |  اجاره: " + estate.rent
                                        else "قیمت: " + estate.price, color = Gold, fontWeight = FontWeight.SemiBold)
                                    Text("مالک: " + estate.owner + "  •  " + estate.phone, color = Gray, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        if (adding) NewEstateDialog(onClose = { adding = false }, onSave = {
            val updated = listOf(it) + estates
            estates = updated
            save(updated)
            adding = false
        })
        detail?.let { estate ->
            AlertDialog(onDismissRequest = { detail = null }, containerColor = Panel,
                title = { Text(estate.title, color = Gold) },
                text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("نوع معامله: " + estate.deal)
                    Text("مالک: " + estate.owner)
                    Text("تلفن: " + estate.phone)
                    Text("متراژ: " + estate.area)
                    Text("نشانی: " + estate.address)
                    if (estate.price.isNotBlank()) Text("قیمت: " + estate.price)
                    if (estate.deposit.isNotBlank()) Text("ودیعه: " + estate.deposit)
                    if (estate.rent.isNotBlank()) Text("اجاره: " + estate.rent)
                } },
                confirmButton = { TextButton(onClick = { detail = null }) { Text("بستن") } },
                dismissButton = { TextButton(onClick = {
                    val updated = estates.filterNot { it.id == estate.id }
                    estates = updated; save(updated); detail = null
                }) { Text("حذف فایل", color = Color.Red) } })
        }
    }
}

@Composable
fun Summary(label: String, value: String, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(13.dp)) {
        Column(Modifier.padding(11.dp)) {
            Text(value, color = Gold, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Gray, fontSize = 10.sp)
        }
    }
}

@Composable
fun NewEstateDialog(onClose: () -> Unit, onSave: (Estate) -> Unit) {
    var deal by remember { mutableStateOf("خرید و فروش") }
    var title by remember { mutableStateOf("") }
    var owner by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var deposit by remember { mutableStateOf("") }
    var rent by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onClose, containerColor = Panel,
        title = { Text("ثبت فایل جدید", color = Gold, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.heightIn(max = 510.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("خرید و فروش", "رهن و اجاره").forEach {
                        FilterChip(selected = deal == it, onClick = { deal = it },
                            label = { Text(it, fontSize = 10.sp) })
                    }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item { Entry("عنوان ملک", title) { title = it } }
                    item { Entry("نام مالک", owner) { owner = it } }
                    item { Entry("شماره تماس", phone) { phone = it } }
                    item { Entry("متراژ (متر)", area) { area = it } }
                    item {
                        if (deal == "خرید و فروش") Entry("قیمت کل (تومان)", price) { price = it }
                        else {
                            Column {
                                Entry("ودیعه (تومان)", deposit) { deposit = it }
                                Entry("اجاره ماهانه (تومان)", rent) { rent = it }
                            }
                        }
                    }
                    item { Entry("نشانی ملک", address) { address = it } }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = title.isNotBlank() && owner.isNotBlank(), onClick = {
                onSave(Estate(System.currentTimeMillis(), title, deal, owner, phone,
                    area, price, deposit, rent, address))
            }) { Text("ذخیره", color = Gold) }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("انصراف") } })
}

@Composable
fun Entry(label: String, value: String, change: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = change, label = { Text(label, fontSize = 11.sp) },
        modifier = Modifier.fillMaxWidth(), singleLine = true)
}
