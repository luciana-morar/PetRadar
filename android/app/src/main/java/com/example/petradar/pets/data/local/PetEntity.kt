package com.example.petradar.pets.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.petradar.pets.data.Pet

object SyncState {
    const val SYNCED = 0     // e si pe server
    const val CREATED = 1    // creata offline, de trimis cu POST
    const val UPDATED = 2    // editata, de trimis cu PUT
    const val DELETED = 3    // stearsa, de trimis cu DELETE
}

// Un rand din tabelul "pets" din baza de date locala
@Entity(tableName = "pets")
data class PetEntity(
    @PrimaryKey val id: Long,
    val userId: Int,                 // cache separat pentru fiecare utilizator
    val name: String,
    val species: String,
    val description: String,
    val location: String,
    val status: String,
    val photo: String?,
    val syncState: Int
)

// conversii intre modelul bazei de date si cel al serverului
fun PetEntity.toPet() = Pet(id, name, species, description, location, status, photo)

fun Pet.toEntity(userId: Int, syncState: Int, id: Long = this.id) =
    PetEntity(id, userId, name, species, description, location, status, photo, syncState)