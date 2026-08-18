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

    suspend fun add(command: VoiceCommand) {
        dao.insert(command.copy(id = 0))
    }

    suspend fun update(command: VoiceCommand) {
        dao.update(command)
    }

    suspend fun delete(command: VoiceCommand) {
        dao.delete(command)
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
            context.resources.getStringArray(arrayRes).forEach { raw ->
                val parts = raw.split("|")
                seeded += VoiceCommand(
                    category = title,
                    chinese = parts.getOrElse(0) { "" },
                    pinyin = parts.getOrElse(1) { "" },
                    khmer = parts.getOrElse(2) { "" },
                    english = parts.getOrElse(3) { "" }
                )
            }
        }
        return seeded
    }
}
