package com.netops.terminal

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Offline inventory store. Credentials are intentionally excluded from persistence. */
class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("netops_local_v1", Context.MODE_PRIVATE)
    fun loadDevices(): List<DeviceProfile> = runCatching {
        val array = JSONArray(prefs.getString("devices", "[]"))
        (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            DeviceProfile(
                id = o.optString("id"), name = o.optString("name"), host = o.optString("host"),
                port = o.optInt("port", 22), username = o.optString("username"),
                group = o.optString("group", "Default"),
                type = runCatching { DeviceType.valueOf(o.optString("type", "ROUTER")) }.getOrDefault(DeviceType.ROUTER),
                protocol = runCatching { Protocol.valueOf(o.optString("protocol", "SSH")) }.getOrDefault(Protocol.SSH)
            )
        }
    }.getOrDefault(emptyList())

    fun saveDevices(devices: List<DeviceProfile>) {
        val array = JSONArray()
        devices.forEach { d -> array.put(JSONObject().apply {
            put("id", d.id); put("name", d.name); put("host", d.host); put("port", d.port)
            put("username", d.username); put("group", d.group); put("type", d.type.name); put("protocol", d.protocol.name)
        }) }
        prefs.edit().putString("devices", array.toString()).apply()
    }

    fun loadCommands(): List<String> = prefs.getStringSet("commands", null)?.toList()?.sorted() ?: listOf("/system/resource/print", "/interface/print", "show interface status", "display ont info summary", "uptime")
    fun saveCommands(commands: List<String>) { prefs.edit().putStringSet("commands", commands.toSet()).apply() }
}
