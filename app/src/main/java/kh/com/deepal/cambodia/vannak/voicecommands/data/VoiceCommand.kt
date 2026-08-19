package kh.com.deepal.cambodia.vannak.voicecommands.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A single voice command, persisted in Room. This used to be an in-memory
 * model backed entirely by string-arrays in strings.xml; it's now a Room
 * entity so commands can be created, edited, and deleted at runtime.
 *
 * sortOrder is the user's custom ordering within a category (lower = earlier
 * in the grid), set by drag-and-drop reordering in the UI.
 */
@Entity(tableName = "voice_commands")
data class VoiceCommand(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val chinese: String,
    val pinyin: String,
    val khmer: String,
    val english: String,
    val sortOrder: Int = 0
)
