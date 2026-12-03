package com.example.petradar.pets.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.petradar.pets.data.Pet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetListScreen(
    onPetClick: (Long) -> Unit,
    onAdd: () -> Unit,
    onLogout: () -> Unit,
    vm: PetListViewModel = viewModel()
) {
    // ruleaza cand ecranul apare (inclusiv la intoarcerea de la edit) -> lista se reincarca
    LaunchedEffect(Unit) { vm.load(onUnauthorized = onLogout) }

    // Scaffold = structura standard: bara de sus + buton plutitor + continut
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alerte") },
                actions = {
                    TextButton(onClick = { vm.logout(); onLogout() }) { Text("Logout") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Adauga")
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {

            vm.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
            }

            when {
                vm.loading && vm.pets.isEmpty() ->
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }

                vm.pets.isEmpty() && vm.error == null ->
                    Text("Nu ai nicio alerta", modifier = Modifier.padding(16.dp))

                else ->
                    // LazyColumn = lista care deseneaza doar ce se vede pe ecran
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(vm.pets, key = { it.id }) { pet ->
                            PetCard(
                                pet = pet,
                                onClick = { onPetClick(pet.id) },
                                onDelete = { vm.delete(pet) }
                            )
                        }
                    }
            }
        }
    }
}

@Composable
private fun PetCard(pet: Pet, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(pet.name, style = MaterialTheme.typography.titleMedium)
                Text("${pet.species} • ${pet.status}")
                Text(pet.location, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Sterge")
            }
        }
    }
}