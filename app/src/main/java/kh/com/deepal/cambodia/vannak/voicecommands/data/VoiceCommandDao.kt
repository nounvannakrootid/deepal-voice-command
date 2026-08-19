package kh.com.deepal.cambodia.vannak.voicecommands.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VoiceCommandDao {

    /** sortOrder is the user's custom drag-and-drop order within a category; id is just a stable tiebreaker. */
    @Query("SELECT * FROM voice_commands ORDER BY sortOrder ASC, id ASC")
    fun observeAll(): Flow<List<VoiceCommand>>

    @Query("SELECT COUNT(*) FROM voice_commands")
    suspend fun count(): Int

    @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM voice_commands WHERE category = :category")
    suspend fun maxSortOrderForCategory(category: String): Int

    @Insert
    suspend fun insertAll(commands: List<VoiceCommand>)

    @Insert
    suspend fun insert(command: VoiceCommand): Long

    @Update
    suspend fun update(command: VoiceCommand)

    /** Bulk update used after a drag-and-drop reorder: reassigns sortOrder for every item in one category at once. */
    @Update
    suspend fun updateAll(commands: List<VoiceCommand>)

    @Delete
    suspend fun delete(command: VoiceCommand)
}
