package com.netops.terminal

enum class Protocol { SSH, TELNET }
enum class DeviceType { ROUTER, SWITCH, OLT, SERVER, POP, OTHER }

data class DeviceProfile(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val host: String,
    val port: Int = 22,
    val username: String = "",
    val group: String = "Default",
    val type: DeviceType = DeviceType.ROUTER,
    val protocol: Protocol = Protocol.SSH,
    // Password is session-only and is deliberately never written to local inventory.
    val password: String = ""
)
