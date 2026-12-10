package ir.sarresid.app.data

import kotlinx.coroutines.flow.Flow

class DueRepository(private val dao: DueDao) {
    fun observeActive(): Flow<List<DueEntity>> = dao.observeActive()
    fun observeAll(): Flow<List<DueEntity>> = dao.observeAll()
    suspend fun getById(id: Long): DueEntity? = dao.getById(id)
    suspend fun getActive(): List<DueEntity> = dao.getActive()
    suspend fun countActive(): Int = dao.countActive()
    suspend fun add(due: DueEntity): Long = dao.insert(due)
    suspend fun update(due: DueEntity) = dao.update(due)
    suspend fun delete(due: DueEntity) = dao.delete(due)
    suspend fun deleteAll() = dao.deleteAll()
}
