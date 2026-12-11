package com.netops.terminal

import com.jcraft.jsch.ChannelShell
import com.jcraft.jsch.JSch
import com.jcraft.jsch.Session
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.commons.net.telnet.TelnetClient
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

class TerminalSession(val profile: DeviceProfile) {
    val id: String = UUID.randomUUID().toString()
    @Volatile var connected: Boolean = false
        private set
    @Volatile private var input: InputStream? = null
    @Volatile private var output: OutputStream? = null
    private var sshSession: Session? = null
    private var sshChannel: ChannelShell? = null
    private var telnetClient: TelnetClient? = null
    private val closed = AtomicBoolean(false)

    suspend fun connect(onText: (String) -> Unit) = withContext(Dispatchers.IO) {
        require(profile.host.isNotBlank()) { "Host is required" }
        when (profile.protocol) {
            Protocol.SSH -> {
                val jsch = JSch()
                val session = jsch.getSession(profile.username, profile.host, profile.port)
                session.setPassword(profile.password)
                // Strict host-key checking: do not silently trust unknown hosts.
                session.setConfig("StrictHostKeyChecking", "yes")
                session.connect(12_000)
                val channel = session.openChannel("shell") as ChannelShell
                channel.setPtyType("xterm")
                channel.connect(8_000)
                sshSession = session
                sshChannel = channel
                input = channel.inputStream
                output = channel.outputStream
            }
            Protocol.TELNET -> {
                val client = TelnetClient("VT100")
                client.connect(profile.host, profile.port)
                telnetClient = client
                input = client.inputStream
                output = client.outputStream
                // Telnet login prompts vary by vendor; user authenticates interactively.
            }
        }
        connected = true
        val stream = input ?: error("No terminal input stream")
        val buffer = ByteArray(4096)
        try {
            while (!closed.get() && connected) {
                val count = stream.read(buffer)
                if (count < 0) break
                if (count > 0) onText(String(buffer, 0, count, Charsets.UTF_8))
            }
        } finally {
            connected = false
        }
    }

    suspend fun send(text: String) = withContext(Dispatchers.IO) {
        val stream = output ?: error("Session is not connected")
        stream.write(text.toByteArray(Charsets.UTF_8))
        stream.flush()
    }

    suspend fun disconnect() = withContext(Dispatchers.IO) {
        closed.set(true)
        connected = false
        runCatching { output?.flush() }
        runCatching { sshChannel?.disconnect() }
        runCatching { sshSession?.disconnect() }
        runCatching { telnetClient?.disconnect() }
        input = null
        output = null
    }
}
