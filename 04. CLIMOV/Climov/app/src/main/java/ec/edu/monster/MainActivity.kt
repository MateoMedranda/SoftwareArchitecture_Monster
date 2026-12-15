package ec.edu.monster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ec.edu.monster.controladores.TicketViewModel
import ec.edu.monster.modelos.Partido
import ec.edu.monster.ui.theme.ClimovilTheme

private val navy = Color(0xFF08172A)
private val panel = Color(0xFF142B46)
private val gold = Color(0xFFD5B04A)
private const val PREFS = "payara_connection"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 23, 42)
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        val origin = prefs.getString("origin", BuildConfig.PAYARA_ORIGIN)!!
        val fedPath = prefs.getString("fedPath", BuildConfig.FED_CONTEXT)!!
        val ticketPath = prefs.getString("ticketPath", BuildConfig.TICKET_CONTEXT)!!
        val vm = TicketViewModel("${origin.trimEnd('/')}${cleanPath(fedPath)}/api", "${origin.trimEnd('/')}${cleanPath(ticketPath)}/api")
        if (prefs.getBoolean("adminSession", false)) vm.login("MONSTER", "MONSTER9")
        setContent {
            ClimovilTheme {
                TicketApp(vm, origin, fedPath, ticketPath, { newOrigin, newFedPath, newTicketPath ->
                    prefs.edit().putString("origin", newOrigin).putString("fedPath", newFedPath)
                        .putString("ticketPath", newTicketPath).apply()
                    vm.configureEndpoints("${newOrigin.trimEnd('/')}${cleanPath(newFedPath)}/api", "${newOrigin.trimEnd('/')}${cleanPath(newTicketPath)}/api")
                }, { loggedIn -> prefs.edit().putBoolean("adminSession", loggedIn).apply() })
        }
        }
    }
}

private fun cleanPath(path: String) = "/" + path.trim().trim('/').removeSuffix("/api")

@Composable
private fun TicketApp(
    vm: TicketViewModel,
    initialOrigin: String,
    initialFedPath: String,
    initialTicketPath: String,
    saveConnection: (String, String, String) -> Unit,
    saveAdminSession: (Boolean) -> Unit
) {
    var screen by remember { mutableStateOf("Inicio") }
    var login by remember { mutableStateOf(false) }
    var connectionDialog by remember { mutableStateOf(false) }
    var origin by remember { mutableStateOf(initialOrigin) }
    var fedPath by remember { mutableStateOf(initialFedPath) }
    var ticketPath by remember { mutableStateOf(initialTicketPath) }
    var name by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var cedula by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("EFECTIVO") }
    var term by remember { mutableStateOf("6") }
    var code by remember { mutableStateOf("") }
    var home by remember { mutableStateOf("") }
    var away by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var stadium by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(navy).padding(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("🏆 TICKET PREMIUM MONSTER", color = gold, style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = { connectionDialog = true }, contentPadding = PaddingValues(horizontal = 3.dp, vertical = 0.dp), modifier = Modifier.sizeIn(minWidth = 30.dp, minHeight = 30.dp)) {
                Text("⚙", color = gold, fontSize = 15.sp)
            }
        }
        Spacer(Modifier.height(5.dp))
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            listOf("Inicio", "Partidos", "Asientos", "Mis compras").plus(if (vm.admin.value) listOf("Administración") else emptyList()).forEach { item ->
                TextButton(onClick = {
                    screen = item
                    if (item == "Partidos") vm.loadMatches()
                    if (item == "Administración") vm.loadMatches(true)
                    if (item == "Mis compras" && vm.user.value.isNotBlank()) vm.loadPurchases(vm.user.value)
                }) { Text(item, color = gold) }
            }
            if (vm.admin.value) TextButton(onClick = { vm.login("", ""); saveAdminSession(false); screen = "Inicio" }) { Text("Cerrar sesión", color = gold) }
            else TextButton(onClick = { login = true }) { Text("Iniciar sesión", color = gold) }
        }
        Text(vm.notice.value, color = Color.LightGray, modifier = Modifier.padding(vertical = 4.dp))
        if (vm.busy.value) LinearProgressIndicator(color = gold, modifier = Modifier.fillMaxWidth())

        when (screen) {
            "Inicio" -> Card(colors = CardDefaults.cardColors(containerColor = panel)) {
                Column(Modifier.padding(20.dp)) {
                    Text("MUNDIAL DE FÚTBOL · 2026", color = gold)
                    Text("Vive la emoción del torneo", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                    Text("Elige tu partido y tus asientos", color = Color.LightGray)
                    Button(onClick = { screen = "Partidos"; vm.loadMatches() }, colors = ButtonDefaults.buttonColors(containerColor = gold)) { Text("VER PARTIDOS", color = navy) }
                }
            }
            "Partidos" -> {
                Text("CATÁLOGO DE PARTIDOS", color = gold, style = MaterialTheme.typography.titleLarge)
                LazyColumn { items(vm.matches) { m -> MatchCard(m) { vm.open(m); screen = "Asientos" } } }
            }
            "Asientos" -> {
                val m = vm.match.value
                Text(m?.let { "${it.local} vs ${it.visitante} · ${it.fecha}" } ?: "ASIENTOS", color = gold, style = MaterialTheme.typography.titleLarge)
                Text("Verde: libre · Gris: ocupado · Amarillo: seleccionado", color = Color.LightGray)
                LazyColumn(Modifier.weight(1f)) {
                    items(vm.seats) { seat ->
                        val selected = vm.chosen.any { it.codigo == seat.codigo }
                        val free = seat.estado.equals("LIBRE", true)
                        Button(onClick = {
                            if (selected) vm.chosen.removeAll { it.codigo == seat.codigo } else vm.chosen.add(seat)
                        }, enabled = free, modifier = Modifier.fillMaxWidth().padding(2.dp), colors = ButtonDefaults.buttonColors(containerColor = if (selected) gold else if (free) Color(0xFF27894B) else Color.DarkGray)) {
                            Text("${seat.codigo} · ${seat.estado} · $${seat.precio}", color = Color.White)
                        }
                    }
                }
                Button(onClick = { if (vm.user.value.isBlank()) login = true else screen = "Facturación" }, colors = ButtonDefaults.buttonColors(containerColor = gold)) {
                    Text("Continuar · ${vm.chosen.size} asientos", color = navy)
                }
            }
            "Facturación" -> {
                Text("FACTURACIÓN", color = gold, style = MaterialTheme.typography.titleLarge)
                Field("Cédula del cliente", cedula) { cedula = it }
                Row {
                    FilterChip(method == "EFECTIVO", { method = "EFECTIVO" }, label = { Text("Efectivo") })
                    Spacer(Modifier.width(8.dp))
                    FilterChip(method == "CREDITO", { method = "CREDITO" }, label = { Text("Crédito") })
                }
                if (method == "CREDITO") Field("Plazo 3–18 meses", term) { term = it }
                Text("Resumen · ${vm.chosen.size} entradas", color = Color.White)
                vm.chosen.forEach { Text("${it.codigo}  $${it.precio}", color = Color.LightGray) }
                Button(onClick = { if (cedula.isBlank()) vm.notice.value = "Ingresa la cédula" else vm.buy(cedula, method, term.toIntOrNull() ?: 6) }, colors = ButtonDefaults.buttonColors(containerColor = gold)) {
                    Text("PAGAR AHORA", color = navy)
                }
            }
            "Mis compras" -> {
                Text("MIS COMPRAS", color = gold, style = MaterialTheme.typography.titleLarge)
                LazyColumn { items(vm.purchases) { Text(it, color = Color.White, modifier = Modifier.padding(8.dp)) } }
            }
            "Administración" -> {
                Text("ADMINISTRACIÓN DE PARTIDOS", color = gold, style = MaterialTheme.typography.titleLarge)
                Row {
                    Button(onClick = { editing = false; code = ""; home = ""; away = ""; date = ""; stadium = "" }, colors = ButtonDefaults.buttonColors(containerColor = gold)) { Text("Registrar partido", color = navy) }
                    TextButton(onClick = { vm.loadMatches(true) }) { Text("Actualizar lista", color = gold) }
                }
                if (!editing && code.isBlank()) {
                    Field("Código", code) { code = it }; Field("Equipo local", home) { home = it }; Field("Equipo visitante", away) { away = it }
                    Field("Fecha/hora ISO", date) { date = it }; Field("Estadio", stadium) { stadium = it }
                    Button(onClick = { vm.save(code, home, away, date, stadium, false) }, colors = ButtonDefaults.buttonColors(containerColor = gold)) { Text("Guardar", color = navy) }
                }
                LazyColumn {
                    items(vm.matches) { match ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${match.codigo} ${match.local} vs ${match.visitante}", color = Color.White, modifier = Modifier.weight(1f))
                            TextButton(onClick = { code = match.codigo; home = match.local; away = match.visitante; date = match.fecha; stadium = match.estadio; editing = true }) { Text("Editar", color = gold) }
                            TextButton(onClick = { vm.delete(match.codigo) }) { Text("Eliminar", color = Color.Red) }
                        }
                        if (editing && code == match.codigo) {
                            Field("Local", home) { home = it }; Field("Visitante", away) { away = it }; Field("Fecha/hora ISO", date) { date = it }; Field("Estadio", stadium) { stadium = it }
                            Button(onClick = { vm.save(code, home, away, date, stadium, true) }) { Text("Guardar cambios") }
                        }
                    }
                }
            }
        }
    }

    if (connectionDialog) AlertDialog(
        onDismissRequest = { connectionDialog = false },
        title = { Text("Conexión Payara") },
        text = {
            Column {
                Field("Servidor (IP o dominio)", origin) { origin = it }
                Field("Ruta FedFutbol", fedPath) { fedPath = it }
                Field("Ruta TicketPrem", ticketPath) { ticketPath = it }
                Text("Ejemplo de servidor: https://192.168.1.20:8181", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cleanOrigin = origin.trim().trimEnd('/')
                val cleanFed = cleanPath(fedPath)
                val cleanTicket = cleanPath(ticketPath)
                if (!cleanOrigin.startsWith("https://", true)) vm.notice.value = "Usa una dirección HTTPS para Payara."
                else {
                    origin = cleanOrigin; fedPath = cleanFed; ticketPath = cleanTicket
                    saveConnection(cleanOrigin, cleanFed, cleanTicket)
                    vm.notice.value = "Servidor guardado: $cleanOrigin"
                    connectionDialog = false
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = { connectionDialog = false }) { Text("Cancelar") } }
    )

    if (login) AlertDialog(
        onDismissRequest = { login = false }, title = { Text("Iniciar sesión") },
        text = { Column { Image(painterResource(R.drawable.login_photo), "Ticket Premium Monster", modifier = Modifier.fillMaxWidth().height(150.dp), contentScale = ContentScale.Crop); Field("Usuario administrador", name) { name = it }; Field("Contraseña", pass) { pass = it }; Text("Acceso local: MONSTER / MONSTER9", color = Color.Gray) } },
        confirmButton = { TextButton(onClick = { vm.login(name, pass); if (vm.admin.value) { saveAdminSession(true); login = false; screen = "Administración" } }) { Text("Ingresar") } },
        dismissButton = { TextButton(onClick = { login = false }) { Text("Cancelar") } }
    )
}

@Composable
private fun MatchCard(m: Partido, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), colors = CardDefaults.cardColors(containerColor = panel)) {
        Column(Modifier.padding(14.dp)) {
            Text("${m.local}   VS   ${m.visitante}", color = Color.White, style = MaterialTheme.typography.titleMedium)
            Text("${m.fecha} · ${m.estadio}", color = Color.LightGray)
            Text("VER ASIENTOS →", color = gold)
        }
    }
}

@Composable
private fun Field(label: String, value: String, onValue: (String) -> Unit) {
    OutlinedTextField(value, onValue, label = { Text(label) }, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), singleLine = true)
}
