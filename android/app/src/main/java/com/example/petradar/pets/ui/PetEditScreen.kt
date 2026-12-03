package com.example.petradar.pets.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetEditScreen(petId: Long, onBack: () -> Unit, vm: PetEditViewModel = viewModel()) {
    LaunchedEffect(petId) { vm.load(petId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (petId == 0L) "Alerta noua" else "Editeaza alerta") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Inapoi")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = vm.name, onValueChange = { vm.name = it },
                label = { Text("Nume") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vm.species, onValueChange = { vm.species = it },
                label = { Text("Specie") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vm.location, onValueChange = { vm.location = it },
                label = { Text("Locatie") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vm.description, onValueChange = { vm.description = it },
                label = { Text("Descriere") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = vm.status == "pierdut",
                    onClick = { vm.status = "pierdut" },
                    label = { Text("Pierdut") }
                )
                FilterChip(
                    selected = vm.status == "gasit",
                    onClick = { vm.status = "gasit" },
                    label = { Text("Gasit") }
                )
            }

            vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = { vm.save(onDone = onBack) },
                enabled = !vm.loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (vm.loading) "Se salveaza..." else "Salveaza")
            }
        }
    }
}