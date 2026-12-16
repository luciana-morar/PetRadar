package com.example.petradar.pets.data

import com.example.petradar.core.ApiClient
import com.example.petradar.core.TokenStore
import com.example.petradar.pets.data.local.AppDatabase
import com.example.petradar.pets.data.local.PetEntity
import com.example.petradar.pets.data.local.SyncState
import com.example.petradar.pets.data.local.toEntity
import com.example.petradar.pets.data.local.toPet
import com.example.petradar.pets.data.sync.SyncScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

// Ecranele vorbesc DOAR cu baza locala. Serverul e atins doar in sync().
object PetRepository {
    private val api = ApiClient.retrofit.create(PetApi::class.java)
    private val dao get() = AppDatabase.get().petDao()

    // un singur sync la un moment dat (ecranul si WorkManager pot porni simultan)
    private val syncMutex = Mutex()

    // ---------- citire (din Room) ----------
    fun observePets(): Flow<List<PetEntity>> = dao.observePets(TokenStore.userId)

    fun observePendingCount(): Flow<Int> = dao.observePendingCount(TokenStore.userId)

    suspend fun getPet(id: Long): Pet? = dao.getById(id)?.toPet()

    // ---------- scriere (in Room, instant, merge si offline) ----------
    suspend fun save(pet: Pet) {
        val userId = TokenStore.userId
        if (pet.id == 0L) {
            // animal nou: id temporar NEGATIV, sa nu se loveasca de id-urile serverului
            dao.upsert(pet.toEntity(userId, SyncState.CREATED, id = -System.currentTimeMillis()))
        } else {
            val old = dao.getById(pet.id)
            // daca inca nu a ajuns pe server, ramane "creata"; altfel devine "editata"
            val state = if (old?.syncState == SyncState.CREATED) SyncState.CREATED else SyncState.UPDATED
            dao.upsert(pet.toEntity(userId, state))
        }
        SyncScheduler.schedule()      // programeaza trimiterea la server
    }

    suspend fun delete(id: Long) {
        if (id < 0) dao.deleteById(id)     // nu a ajuns niciodata pe server, o stergem direct
        else dao.markDeleted(id)           // o marcam, serverul o sterge la sync
        SyncScheduler.schedule()
    }

    // ---------- sincronizare ----------
    // Trimite modificarile locale, apoi aduce lista de pe server.
    // Intoarce cate modificari a trimis. Arunca exceptie daca serverul/reteaua nu merge.
    suspend fun sync(): Int = syncMutex.withLock {
        val userId = TokenStore.userId
        var sent = 0

        for (e in dao.getPending(userId)) {
            when (e.syncState) {
                SyncState.CREATED -> {
                    val created = api.addPet(e.toPet().copy(id = 0))
                    dao.replaceId(e.id, created.toEntity(userId, SyncState.SYNCED))  // id temporar -> id real
                }
                SyncState.UPDATED -> {
                    try {
                        api.updatePet(e.id, e.toPet())
                        dao.upsert(e.copy(syncState = SyncState.SYNCED))
                    } catch (ex: HttpException) {
                        if (ex.code() == 404) dao.deleteById(e.id) else throw ex   // stearsa intre timp pe server
                    }
                }
                SyncState.DELETED -> {
                    try {
                        api.deletePet(e.id)
                    } catch (ex: HttpException) {
                        if (ex.code() != 404) throw ex
                    }
                    dao.deleteById(e.id)
                }
            }
            sent++
        }

        refresh(userId)
        sent
    }

    // Aduce lista de pe server, fara sa strice modificarile locale netrimise
    private suspend fun refresh(userId: Int) {
        val fromServer = api.getPets().items
        val pendingIds = dao.getPending(userId).map { it.id }.toSet()
        dao.replaceSynced(
            userId,
            fromServer.filter { it.id !in pendingIds }.map { it.toEntity(userId, SyncState.SYNCED) }
        )
    }
}