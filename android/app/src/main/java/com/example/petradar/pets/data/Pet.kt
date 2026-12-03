package com.example.petradar.pets.data

// numele campurilor = numele din JSON-ul serverului
data class Pet(
    val id: Long = 0,                  // serverul foloseste Date.now() -> Long; 0 = inca nesalvat
    val name: String = "",
    val species: String = "",
    val description: String = "",
    val location: String = "",
    val status: String = "pierdut",    // "pierdut" sau "gasit"
    val photo: String? = null          // ? = poate fi null
)

// raspunsul lui GET /api/pets
data class PetsPage(
    val items: List<Pet>,
    val total: Int,
    val page: Int,
    val hasMore: Boolean
)