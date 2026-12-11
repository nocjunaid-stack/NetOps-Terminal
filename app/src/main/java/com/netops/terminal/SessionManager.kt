package com.netops.terminal

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class SessionManager {
    data class Entry(val session: TerminalSession, val job: Job)
    private val sessions = ConcurrentHashMap<String, Entry>()
    private val scope = CoroutineScope(Dispatchers.IO)

    fun open(
        profile: DeviceProfile,
        onText: (sessionId: String, text: String) -> Unit,
        onError: (sessionId: String, error: String) -> Unit
    ): TerminalSession {
        require(sessions.size < 24) { "Soft limit of 24 sessions reached. Close an unused session first." }
        val session = TerminalSession(profile)
        val job = scope.launch {
            try { session.connect { chunk -> onText(session.id, chunk) } }
            catch (t: Throwable) { onError(session.id, t.message ?: "Connection failed") }
        }
        sessions[session.id] = Entry(session, job)
        return session
    }

    fun getAll(): List<TerminalSession> = sessions.values.map { it.session }

    suspend fun close(id: String) {
        val entry = sessions.remove(id) ?: return
        entry.job.cancel()
        entry.session.disconnect()
    }

    suspend fun closeAll() {
        sessions.keys.toList().forEach { close(it) }
    }
}
