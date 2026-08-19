package kh.com.deepal.cambodia.vannak.voicecommands.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [VoiceCommand::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun voiceCommandDao(): VoiceCommandDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "deepal_voice_commands.db"
                )
                    // version 1 -> 2 added sortOrder for drag-and-drop reordering.
                    // No real migration path is worth writing for a dev-stage app
                    // with no production installs yet - this just wipes and
                    // reseeds (seedIfEmpty() runs again automatically) rather
                    // than crashing on the schema change.
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
