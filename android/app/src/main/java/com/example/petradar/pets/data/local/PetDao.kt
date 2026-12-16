package com.example.petradar.pets.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
abstract class `PetDao` {

    // Flow = lista se re-emite singura la orice schimbare in tabel.
    // Ascundem cele sterse (3). ABS(id): ids temporare sunt negative, dar tot "noi".
    @Query("SELECT * FROM pets WHERE userId = :userId AND syncState != 3 ORDER BY ABS(id) DESC")
    abstract fun observePets(userId: Int): Flow<List<PetEntity>>

    // cate modificari nu au ajuns inca pe server
    @Query("SELECT COUNT(*) FROM pets WHERE userId = :userId AND syncState != 0")
    abstract fun observePendingCount(userId: Int): Flow<Int>

    @Query("SELECT * FROM pets WHERE userId = :userId AND syncState != 0")
    abstract suspend fun getPending(userId: Int): List<PetEntity>

    @Query("SELECT * FROM pets WHERE id = :id")
    abstract suspend fun getById(id: Long): PetEntity?

    // Upsert = insert daca nu exista, update daca exista
    @Upsert
    abstract suspend fun upsert(pet: PetEntity)

    @Upsert
    abstract suspend fun upsertAll(pets: List<PetEntity>)

    @Query("DELETE FROM pets WHERE id = :id")
    abstract suspend fun deleteById(id: Long)

    @Query("UPDATE pets SET syncState = 3 WHERE id = :id")
    abstract suspend fun markDeleted(id: Long)

    @Query("DELETE FROM pets WHERE userId = :userId AND syncState = 0")
    abstract suspend fun deleteSynced(userId: Int)

    // @Transaction = ambele operatii se fac impreuna sau deloc (fara "clipiri" in lista)
    @Transaction
    open suspend fun replaceSynced(userId: Int, items: List<PetEntity>) {
        deleteSynced(userId)
        upsertAll(items)
    }

    @Transaction
    open suspend fun replaceId(oldId: Long, entity: PetEntity) {
        deleteById(oldId)
        upsert(entity)
    }
}