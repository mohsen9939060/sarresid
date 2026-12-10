package ir.sarresid.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DueDao {

    @Query("SELECT * FROM dues WHERE status = 'ACTIVE' ORDER BY dueEpochDay ASC, id ASC")
    fun observeActive(): Flow<List<DueEntity>>

    @Query("SELECT * FROM dues WHERE status = 'ACTIVE' ORDER BY dueEpochDay ASC, id ASC")
    suspend fun getActive(): List<DueEntity>

    @Query("SELECT * FROM dues ORDER BY dueEpochDay ASC, id ASC")
    fun observeAll(): Flow<List<DueEntity>>

    @Query("SELECT * FROM dues WHERE id = :id")
    suspend fun getById(id: Long): DueEntity?

    @Query("SELECT COUNT(*) FROM dues WHERE status = 'ACTIVE'")
    suspend fun countActive(): Int

    @Insert
    suspend fun insert(due: DueEntity): Long

    @Update
    suspend fun update(due: DueEntity)

    @Delete
    suspend fun delete(due: DueEntity)

    @Query("DELETE FROM dues")
    suspend fun deleteAll()
}
