package com.nexus.ai.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ChatMessageEntity(
    val id: Long = 0,
    val sessionId: String,
    val role: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class MemoryEntryEntity(
    val key: String,
    val value: String,
    val updatedAt: Long = System.currentTimeMillis()
)

class NexusDatabase private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "nexus_ai_v2.db", null, 1) {

    private val messagesFlow = MutableStateFlow<List<ChatMessageEntity>>(emptyList())
    private val memoriesFlow = MutableStateFlow<List<MemoryEntryEntity>>(emptyList())

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS messages (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                sessionId TEXT NOT NULL,
                role TEXT NOT NULL,
                content TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS memories (
                key TEXT PRIMARY KEY,
                value TEXT NOT NULL,
                updatedAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS messages")
        db.execSQL("DROP TABLE IF EXISTS memories")
        onCreate(db)
    }

    fun messageDao() = MessageDao(this)
    fun memoryDao() = MemoryDao(this)

    internal fun refreshMessages(sessionId: String = "main") {
        messagesFlow.value = messageDao().getMessagesSync(sessionId)
    }

    internal fun refreshMemories() {
        memoriesFlow.value = memoryDao().getAllSync()
    }

    inner class MessageDao(private val helper: NexusDatabase) {
        fun observeMessages(sessionId: String): StateFlow<List<ChatMessageEntity>> {
            refreshMessages(sessionId)
            return messagesFlow.asStateFlow()
        }

        fun getMessagesSync(sessionId: String): List<ChatMessageEntity> {
            val list = mutableListOf<ChatMessageEntity>()
            helper.readableDatabase.rawQuery(
                "SELECT id, sessionId, role, content, createdAt FROM messages WHERE sessionId = ? ORDER BY createdAt ASC",
                arrayOf(sessionId)
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    list.add(
                        ChatMessageEntity(
                            id = cursor.getLong(0),
                            sessionId = cursor.getString(1),
                            role = cursor.getString(2),
                            content = cursor.getString(3),
                            createdAt = cursor.getLong(4)
                        )
                    )
                }
            }
            return list
        }

        fun insert(message: ChatMessageEntity) {
            val values = ContentValues().apply {
                put("sessionId", message.sessionId)
                put("role", message.role)
                put("content", message.content)
                put("createdAt", message.createdAt)
            }
            helper.writableDatabase.insert("messages", null, values)
            refreshMessages(message.sessionId)
        }

        fun clearSession(sessionId: String) {
            helper.writableDatabase.delete("messages", "sessionId = ?", arrayOf(sessionId))
            refreshMessages(sessionId)
        }
    }

    inner class MemoryDao(private val helper: NexusDatabase) {
        fun observeMemories(): StateFlow<List<MemoryEntryEntity>> {
            refreshMemories()
            return memoriesFlow.asStateFlow()
        }

        fun getAllSync(): List<MemoryEntryEntity> {
            val list = mutableListOf<MemoryEntryEntity>()
            helper.readableDatabase.rawQuery(
                "SELECT key, value, updatedAt FROM memories ORDER BY updatedAt DESC",
                null
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    list.add(
                        MemoryEntryEntity(
                            key = cursor.getString(0),
                            value = cursor.getString(1),
                            updatedAt = cursor.getLong(2)
                        )
                    )
                }
            }
            return list
        }

        fun upsert(entry: MemoryEntryEntity) {
            val values = ContentValues().apply {
                put("key", entry.key)
                put("value", entry.value)
                put("updatedAt", entry.updatedAt)
            }
            helper.writableDatabase.insertWithOnConflict(
                "memories",
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
            )
            refreshMemories()
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: NexusDatabase? = null

        fun get(context: Context): NexusDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: NexusDatabase(context).also { INSTANCE = it }
            }
        }
    }
}
