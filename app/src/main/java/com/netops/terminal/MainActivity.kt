package com.netops.terminal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NetOpsApp(LocalStore(applicationContext)) }
    }
}

private data class UiTab(val session: TerminalSession, var output: String = "", var error: String? = null)
private data class Status(val online: Boolean? = null, val latency: Long? = null, val checkedAt: String = "Not checked", val detail: String = "")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetOpsApp(store: LocalStore) {
    val manager = remember { SessionManager() }
    val monitor = remember { DeviceMonitor() }
    val devices = remember { mutableStateListOf<DeviceProfile>().apply { addAll(store.loadDevices()) } }
    val statuses = remember { mutableStateMapOf<String, Status>() }
    val tabs = remember { mutableStateListOf<UiTab>() }
    val commands = remember { mutableStateListOf<String>().apply { addAll(store.loadCommands()) } }
    var activeId by remember { mutableStateOf<String?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var terminalMode by remember { mutableStateOf(false) }
    var selectedDevice by remember { mutableStateOf<DeviceProfile?>(null) }
    var sessionPassword by remember { mutableStateOf("") }
    var command by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Offline inventory ready. Add your network devices.") }
    val scope = rememberCoroutineScope()
    val active = tabs.firstOrNull { it.session.id == activeId }
    val onlineCount = statuses.values.count { it.online == true }
    val offlineCount = statuses.values.count { it.online == false }

    MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF38BDF8), background = Color(0xFF101318), surface = Color(0xFF191F27))) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Column { Text("NetOps Terminal"); Text(if (terminalMode) "SSH / Telnet console" else "Offline ISP NOC console", fontSize = 11.sp, color = Color.LightGray) } },
                    navigationIcon = { if (terminalMode) IconButton(onClick = { terminalMode = false }) { Icon(Icons.Default.Close, "Back") } },
                    actions = { if (!terminalMode) IconButton(onClick = { showAdd = true }) { Icon(Icons.Default.Add, "Add device") } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF191F27), titleContentColor = Color.White)
                )
            }, containerColor = Color(0xFF101318)
        ) { padding ->
            if (terminalMode && active != null) {
                Column(Modifier.fillMaxSize().padding(padding).padding(12.dp)) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                        tabs.forEach { tab ->
                            TextButton(onClick = { activeId = tab.session.id }) { Text(tab.session.profile.name, color = if (tab.session.id == activeId) Color.Cyan else Color.LightGray) }
                            IconButton(onClick = { scope.launch { manager.close(tab.session.id); tabs.removeAll { it.session.id == tab.session.id }; if (activeId == tab.session.id) activeId = tabs.lastOrNull()?.session?.id; if (tabs.isEmpty()) terminalMode = false } }) { Icon(Icons.Default.Close, "Close session", tint = Color.LightGray) }
                        }
                    }
                    Text("${active.session.profile.host}:${active.session.profile.port} • ${active.session.profile.protocol}", color = Color.Cyan)
                    Spacer(Modifier.height(8.dp))
                    Box(Modifier.weight(1f).fillMaxWidth().background(Color(0xFF05070A)).padding(10.dp)) {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                            Text(active.output.ifBlank { "Terminal output will appear here.\n" } + (active.error?.let { "\nERROR: $it" } ?: ""), color = Color(0xFFD1FAE5), fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(command, { command = it }, Modifier.weight(1f), label = { Text("Command / input") }, singleLine = true)
                        Spacer(Modifier.width(6.dp))
                        Button(onClick = { val text = command + "\r"; command = ""; scope.launch { runCatching { active.session.send(text) }.onFailure { message = it.message ?: "Send failed" } } }) { Text("Send") }
                    }
                    Text("Quick commands", color = Color.Cyan, fontSize = 12.sp)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) { commands.take(8).forEach { c -> AssistChip(onClick = { command = c }, label = { Text(c, fontSize = 10.sp) }, modifier = Modifier.padding(end = 4.dp)) } }
                    Text(message, color = Color.LightGray, fontSize = 11.sp)
                }
            } else {
                Column(Modifier.fillMaxSize().padding(padding).padding(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricCard("DEVICES", devices.size.toString(), Modifier.weight(1f))
                        MetricCard("ONLINE", onlineCount.toString(), Modifier.weight(1f), Color(0xFF34D399))
                        MetricCard("OFFLINE", offlineCount.toString(), Modifier.weight(1f), Color(0xFFF87171))
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("DEVICE INVENTORY", color = Color.Cyan, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        TextButton(onClick = { showAdd = true }) { Text("+ Add") }
                    }
                    if (devices.isEmpty()) {
                        Text("No devices saved yet. Add routers, switches, OLTs, servers or POPs.", color = Color.LightGray, modifier = Modifier.padding(12.dp))
                    }
                    LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(devices, key = { it.id }) { d ->
                            val st = statuses[d.id] ?: Status()
                            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF191F27))) {
                                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(d.name, color = Color.White, style = MaterialTheme.typography.titleMedium)
                                            Text("${d.host}:${d.port}  •  ${d.type}  •  ${d.group}", color = Color.LightGray, fontSize = 11.sp)
                                        }
                                        Text(when (st.online) { true -> "ONLINE"; false -> "OFFLINE"; null -> "UNKNOWN" }, color = when (st.online) { true -> Color(0xFF34D399); false -> Color(0xFFF87171); null -> Color.LightGray }, fontSize = 11.sp)
                                    }
                                    Text(if (st.online == true) "${st.latency} ms • ${st.detail}" else st.detail.ifBlank { "Last check: ${st.checkedAt}" }, color = Color.LightGray, fontSize = 11.sp)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(onClick = {
                                            scope.launch {
                                                statuses[d.id] = Status(null, null, "Checking…", "Checking TCP ${d.port}")
                                                val r = monitor.check(d)
                                                statuses[d.id] = Status(r.online, r.latencyMs, java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date()), r.detail)
                                            }
                                        }) { Text("Check", fontSize = 11.sp) }
                                        Button(onClick = { selectedDevice = d; sessionPassword = "" }) { Text("Connect", fontSize = 11.sp) }
                                        TextButton(onClick = { devices.removeAll { it.id == d.id }; store.saveDevices(devices) }) { Text("Delete", color = Color(0xFFF87171), fontSize = 11.sp) }
                                    }
                                }
                            }
                        }
                    }
                    Text("${devices.map { it.group }.distinct().size} groups • Local-only storage • No cloud account required", color = Color.Gray, fontSize = 10.sp)
                    Text(message, color = Color.LightGray, fontSize = 11.sp)
                }
            }
        }
    }

    if (showAdd) AddDeviceDialog(onDismiss = { showAdd = false }, onSave = { d ->
        val idx = devices.indexOfFirst { it.id == d.id }
        if (idx >= 0) devices[idx] = d else devices.add(d)
        store.saveDevices(devices); showAdd = false; message = "${d.name} saved locally. Password is not stored."
    })

    selectedDevice?.let { d ->
        AlertDialog(onDismissRequest = { selectedDevice = null }, title = { Text("Connect to ${d.name}") },
            text = { Column { Text("${d.protocol} • ${d.host}:${d.port}"); if (d.protocol == Protocol.SSH) OutlinedTextField(sessionPassword, { sessionPassword = it }, label = { Text("SSH password") }, visualTransformation = PasswordVisualTransformation()) else Text("Telnet credentials may be requested interactively by the device.") } },
            confirmButton = { TextButton(onClick = {
                val profile = d.copy(password = sessionPassword)
                val session = manager.open(profile, onText = { id, chunk -> scope.launch { val i = tabs.indexOfFirst { it.session.id == id }; if (i >= 0) tabs[i] = tabs[i].copy(output = (tabs[i].output + chunk).takeLast(60000)) } }, onError = { id, err -> scope.launch { val i = tabs.indexOfFirst { it.session.id == id }; if (i >= 0) tabs[i] = tabs[i].copy(error = err); message = err } })
                tabs.add(UiTab(session)); activeId = session.id; terminalMode = true; selectedDevice = null; message = "Connecting to ${d.host}…"
            }, enabled = d.protocol != Protocol.SSH || sessionPassword.isNotBlank()) { Text("Connect") } }, dismissButton = { TextButton(onClick = { selectedDevice = null }) { Text("Cancel") } })
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = Color.White) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color(0xFF202A35))) {
        Column(Modifier.fillMaxWidth().padding(10.dp)) { Text(label, color = Color.LightGray, fontSize = 9.sp); Text(value, color = valueColor, style = MaterialTheme.typography.headlineSmall) }
    }
}

@Composable
private fun AddDeviceDialog(onDismiss: () -> Unit, onSave: (DeviceProfile) -> Unit) {
    var name by remember { mutableStateOf("") }; var host by remember { mutableStateOf("") }; var port by remember { mutableStateOf("22") }
    var username by remember { mutableStateOf("admin") }; var group by remember { mutableStateOf("Default") }
    var type by remember { mutableStateOf(DeviceType.ROUTER) }; var protocol by remember { mutableStateOf(Protocol.SSH) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text("Add network device") },
        text = { Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState())) {
            OutlinedTextField(name, { name = it }, label = { Text("Device name") }, singleLine = true)
            OutlinedTextField(host, { host = it }, label = { Text("IP / hostname") }, singleLine = true)
            OutlinedTextField(port, { port = it }, label = { Text("Management port") }, singleLine = true)
            OutlinedTextField(username, { username = it }, label = { Text("Username (optional)") }, singleLine = true)
            OutlinedTextField(group, { group = it }, label = { Text("Group / POP") }, singleLine = true)
            Text("Device type", color = Color.Cyan); Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) { DeviceType.values().forEach { FilterChip(type == it, { type = it }, label = { Text(it.name) }, modifier = Modifier.padding(end = 4.dp)) } }
            Text("Protocol", color = Color.Cyan); Row { FilterChip(protocol == Protocol.SSH, { protocol = Protocol.SSH; port = "22" }, label = { Text("SSH") }); Spacer(Modifier.width(6.dp)); FilterChip(protocol == Protocol.TELNET, { protocol = Protocol.TELNET; port = "23" }, label = { Text("Telnet") }) }
            Text("Credentials are requested at connection time and are not saved in the inventory.", color = Color.Gray, fontSize = 11.sp)
        } }, confirmButton = { TextButton(onClick = { val p = port.toIntOrNull(); if (name.isNotBlank() && host.isNotBlank() && p != null && p in 1..65535) onSave(DeviceProfile(name = name.trim(), host = host.trim(), port = p, username = username.trim(), group = group.ifBlank { "Default" }, type = type, protocol = protocol)) }) { Text("Save") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}
