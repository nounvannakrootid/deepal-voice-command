package kh.com.deepal.cambodia.vannak.voicecommands.data

import android.content.Context
import kh.com.deepal.cambodia.vannak.voicecommands.R
import kotlinx.coroutines.flow.Flow

/**
 * Single access point for voice-command data. Wraps the Room DAO and, on
 * first ever launch (empty table), seeds it once from the original
 * strings.xml reference set so existing content isn't lost by the move
 * to a database.
 */
class CommandRepository(private val context: Context) {

    private val dao = AppDatabase.getInstance(context).voiceCommandDao()

    val allCommands: Flow<List<VoiceCommand>> = dao.observeAll()

    suspend fun seedIfEmpty() {
        if (dao.count() == 0) {
            dao.insertAll(buildSeedCommands())
        }
    }

    /** New commands land at the end of their category rather than jumping to the front. */
    suspend fun add(command: VoiceCommand) {
        val nextOrder = dao.maxSortOrderForCategory(command.category) + 1
        dao.insert(command.copy(id = 0, sortOrder = nextOrder))
    }

    suspend fun update(command: VoiceCommand) {
        dao.update(command)
    }

    suspend fun delete(command: VoiceCommand) {
        dao.delete(command)
    }

    /**
     * Persists a drag-and-drop reorder: pass the full, already-reordered
     * list of commands for one category (in their new display order) and
     * this reassigns sortOrder = index for every one of them in one batch.
     */
    suspend fun reorder(categoryCommandsInNewOrder: List<VoiceCommand>) {
        val reindexed = categoryCommandsInNewOrder.mapIndexed { index, cmd -> cmd.copy(sortOrder = index) }
        dao.updateAll(reindexed)
    }

    /** Reads the original strings.xml "Chinese|Pinyin|Khmer|English" arrays for the initial seed only. */
    private fun buildSeedCommands(): List<VoiceCommand> {
        val groups = listOf(
            R.string.grp_wakeup to R.array.grid_wakeup,
            R.string.grp_climate to R.array.grid_climate,
            R.string.grp_windows_doors to R.array.grid_windows_doors,
            R.string.grp_navigation to R.array.grid_navigation,
            R.string.grp_driving_modes to R.array.grid_driving_modes,
            R.string.grp_media to R.array.grid_media,
            R.string.grp_shortcuts to R.array.grid_shortcuts
        )

        val seeded = mutableListOf<VoiceCommand>()
        groups.forEach { (titleRes, arrayRes) ->
            val title = context.getString(titleRes)
            context.resources.getStringArray(arrayRes).forEachIndexed { index, raw ->
                val parts = raw.split("|")
                seeded += VoiceCommand(
                    category = title,
                    chinese = parts.getOrElse(0) { "" },
                    pinyin = parts.getOrElse(1) { "" },
                    khmer = parts.getOrElse(2) { "" },
                    english = parts.getOrElse(3) { "" },
                    sortOrder = index
                )
            }
        }
        return seeded
    }
}
