package com.example.petradar.pets.data

data class Pet(
    val id: Long = 0,
    val name: String = "",
    val species: String = "",
    val description: String = "",
    val location: String = "",
    val status: String = "pierdut",
    val photo: String? = null
)

data class PetsPage(
    val items: List<Pet>,
    val total: Int,
    val page: Int,
    val hasMore: Boolean
)