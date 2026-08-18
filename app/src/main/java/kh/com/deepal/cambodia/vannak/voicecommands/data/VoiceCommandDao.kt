package kh.com.deepal.cambodia.vannak.voicecommands.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VoiceCommandDao {

    /** Ordered by id so insertion order (and therefore category grouping order) is stable. */
    @Query("SELECT * FROM voice_commands ORDER BY id ASC")
    fun observeAll(): Flow<List<VoiceCommand>>

    @Query("SELECT COUNT(*) FROM voice_commands")
    suspend fun count(): Int

    @Insert
    suspend fun insertAll(commands: List<VoiceCommand>)

    @Insert
    suspend fun insert(command: VoiceCommand): Long

    @Update
    suspend fun update(command: VoiceCommand)

    @Delete
    suspend fun delete(command: VoiceCommand)
}
