package ir.sarresid.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * پایگاه داده‌ی محلی. exportSchema در این مرحله خاموش است؛
 * وقتی اولین مایگریشن لازم شد (v0.3.0 به بعد) روشن می‌شود.
 */
@Database(entities = [DueEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dueDao(): DueDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sarresid.db"
                ).build().also { instance = it }
            }
    }
}
