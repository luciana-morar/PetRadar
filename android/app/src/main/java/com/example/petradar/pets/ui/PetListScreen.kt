package com.example.petradar.pets.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.petradar.pets.data.local.PetEntity
import com.example.petradar.pets.data.local.SyncState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetListScreen(
    onPetClick: (Long) -> Unit,
    onAdd: () -> Unit,
    onLogout: () -> Unit,
    vm: PetListViewModel = viewModel()
) {
    // collectAsState: transforma un Flow in stare Compose (ecranul se redeseneaza la fiecare valoare noua)
    val pets by vm.pets.collectAsState()
    val pending by vm.pendingCount.collectAsState()
    val online by vm.isOnline.collectAsState()

    // daca token-ul a expirat, ViewModel-ul ridica steagul si noi navigam la login
    LaunchedEffect(vm.sessionExpired) {
        if (vm.sessionExpired) onLogout()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alerte") },
                actions = {
                    TextButton(onClick = { vm.refresh() }) { Text("Refresh") }
                    TextButton(onClick = { vm.logout(onLogout) }) { Text("Logout") }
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

            StatusBar(online = online, pending = pending)

            if (vm.syncing) LinearProgressIndicator(Modifier.fillMaxWidth())

            vm.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
            }

            if (pets.isEmpty()) {
                Text("Nu ai nicio alerta", modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(pets, key = { it.id }) { pet ->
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

// Banda de sus: Online/Offline + cate modificari nu au ajuns pe server
@Composable
private fun StatusBar(online: Boolean, pending: Int) {
    Surface(color = if (online) Color(0xFF2E7D32) else Color(0xFFC62828)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(if (online) "Online" else "Offline", color = Color.White)
            if (pending > 0) Text("$pending nesincronizate", color = Color.White)
        }
    }
}

@Composable
private fun PetCard(pet: PetEntity, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(pet.name, style = MaterialTheme.typography.titleMedium)
                Text("${pet.species} • ${pet.status}")
                Text(pet.location, style = MaterialTheme.typography.bodySmall)
                if (pet.syncState != SyncState.SYNCED) {
                    Text(
                        "nesincronizat",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Sterge")
            }
        }
    }
}