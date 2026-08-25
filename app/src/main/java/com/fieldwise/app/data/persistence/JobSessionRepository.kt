package com.fieldwise.app.data.persistence

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Persists and loads [JobSession] records as a JSON array in the app's internal files directory.
 *
 * Uses Gson for serialization. The file is `sessions.json` in [context.filesDir].
 * All I/O runs on [Dispatchers.IO] — never blocks the main thread.
 *
 * Exposes [sessions] as a [Flow<List<JobSession>>] so the Home screen's ViewModel
 * can observe changes reactively without polling.
 */
class JobSessionRepository(private val context: Context) {

    private val gson = Gson()
    private val file: File get() = File(context.filesDir, "sessions.json")

    private val _sessions = MutableStateFlow<List<JobSession>>(emptyList())

    /** Observable list of all saved sessions, ordered newest-first. */
    val sessions: Flow<List<JobSession>> = _sessions.asStateFlow()

    /** Load sessions from disk. Call this once from the Application or ViewModel init. */
    suspend fun initialize() {
        _sessions.value = loadFromDisk()
    }

    /**
     * Saves a new [JobSession] to disk and updates the [sessions] flow.
     * Prepends the new session so the list is newest-first.
     */
    suspend fun saveSession(session: JobSession) {
        val updated = listOf(session) + _sessions.value
        saveToDisk(updated)
        _sessions.value = updated
    }

    private suspend fun loadFromDisk(): List<JobSession> = withContext(Dispatchers.IO) {
        try {
            if (!file.exists()) return@withContext emptyList()
            val json = file.readText()
            val type = object : TypeToken<List<JobSession>>() {}.type
            gson.fromJson<List<JobSession>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private suspend fun saveToDisk(sessions: List<JobSession>) = withContext(Dispatchers.IO) {
        try {
            val json = gson.toJson(sessions)
            file.writeText(json)
        } catch (e: Exception) {
            // Fail silently — persistence is best-effort; mock data is the fallback
        }
    }
}
