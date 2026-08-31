package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.FarmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalScreen(
    viewModel: FarmViewModel,
    modifier: Modifier = Modifier
) {
    val animals by viewModel.animals.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedTypeFilter by remember { mutableStateOf<AnimalType?>(null) }
    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingAnimal by remember { mutableStateOf<AnimalEntity?>(null) }
    var selectedDetailAnimal by remember { mutableStateOf<AnimalEntity?>(null) }

    val filteredAnimals = animals.filter { animal ->
        val matchesType = selectedTypeFilter == null || animal.type == selectedTypeFilter
        val matchesSearch = searchQuery.isBlank() ||
                animal.tagId.contains(searchQuery, ignoreCase = true) ||
                animal.name.contains(searchQuery, ignoreCase = true) ||
                animal.breed.contains(searchQuery, ignoreCase = true)
        matchesType && matchesSearch
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingAnimal = null
                    showAddEditDialog = true
                },
                containerColor = FarmGreenPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_animal_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Animal")
            }
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Header & Search
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "🐄 Livestock & Animal Records",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "${filteredAnimals.size} Animals Listed • Full Medical & Production Track",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by Tag ID, Name or Breed...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("animal_search_field")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Type Filter Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedTypeFilter == null,
                        onClick = { selectedTypeFilter = null },
                        label = { Text("All (${animals.size})") },
                        shape = RoundedCornerShape(16.dp)
                    )
                    AnimalType.values().forEach { type ->
                        val count = animals.count { it.type == type }
                        FilterChip(
                            selected = selectedTypeFilter == type,
                            onClick = { selectedTypeFilter = if (selectedTypeFilter == type) null else type },
                            label = { Text("${type.emoji} ${type.displayName} ($count)") },
                            shape = RoundedCornerShape(16.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FarmGreenPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            Divider(color = CardBorder)

            // Animals List
            if (filteredAnimals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🔍", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "No animals found matching your search.", color = TextSecondary, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredAnimals, key = { it.id }) { animal ->
                        AnimalItemCard(
                            animal = animal,
                            onClick = { selectedDetailAnimal = animal },
                            onEdit = {
                                editingAnimal = animal
                                showAddEditDialog = true
                            },
                            onDelete = { viewModel.deleteAnimal(animal) }
                        )
                    }
                }
            }
        }
    }

    // Detail Dialog
    if (selectedDetailAnimal != null) {
        AnimalDetailModal(
            animal = selectedDetailAnimal!!,
            onDismiss = { selectedDetailAnimal = null },
            onEdit = {
                editingAnimal = selectedDetailAnimal
                selectedDetailAnimal = null
                showAddEditDialog = true
            }
        )
    }

    // Add / Edit Dialog
    if (showAddEditDialog) {
        AnimalAddEditDialog(
            animalToEdit = editingAnimal,
            onSave = {
                viewModel.saveAnimal(it)
                showAddEditDialog = false
            },
            onDismiss = { showAddEditDialog = false }
        )
    }
}

@Composable
fun AnimalItemCard(
    animal: AnimalEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = FarmGreenLight,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = animal.type.emoji, fontSize = 20.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = animal.tagId,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = FarmGreenDark
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "(${animal.name})",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "${animal.breed} • ${animal.gender} • ${animal.ageYears} yrs",
                            fontSize = 11.5.sp,
                            color = TextSecondary
                        )
                    }
                }

                // Health Status Badge
                val (badgeColor, textColor) = when (animal.healthStatus) {
                    HealthStatus.HEALTHY -> FarmGreenLight to FarmGreenDark
                    HealthStatus.SICK -> FarmRedLight to FarmRed
                    HealthStatus.UNDER_OBSERVATION -> FarmAmberLight to FarmAmber
                    HealthStatus.QUARANTINED -> Color(0xFFEDE7F6) to Color(0xFF512DA8)
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor
                ) {
                    Text(
                        text = animal.healthStatus.displayName,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Milk Yield", fontSize = 10.sp, color = TextSecondary)
                    Text(
                        text = if (animal.dailyMilkLiters > 0) "${animal.dailyMilkLiters} L/day" else "N/A",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = FarmBlue
                    )
                }
                Column {
                    Text(text = "Daily Feed", fontSize = 10.sp, color = TextSecondary)
                    Text(
                        text = "${animal.feedRequirementKg} kg/day",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = TextPrimary
                    )
                }
                Column {
                    Text(text = "Pregnancy", fontSize = 10.sp, color = TextSecondary)
                    Text(
                        text = animal.pregnancyStatus.displayName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = if (animal.pregnancyStatus == PregnancyStatus.CONFIRMED_PREGNANT) FarmAmber else TextPrimary
                    )
                }
            }

            if (animal.pregnancyStatus == PregnancyStatus.CONFIRMED_PREGNANT && animal.expectedDeliveryDate.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = FarmAmberLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "🍼 Expected Delivery: ${animal.expectedDeliveryDate}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FarmAmber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AnimalDetailModal(
    animal: AnimalEntity,
    onDismiss: () -> Unit,
    onEdit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = animal.type.emoji, fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(text = "${animal.tagId} - ${animal.name}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(text = animal.type.displayName, fontSize = 12.sp, color = TextSecondary)
                    }
                }
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    DetailRow("Breed & Genetics", animal.breed)
                    DetailRow("Gender & Age", "${animal.gender}, ${animal.ageYears} Years ${animal.ageMonths} Months")
                    DetailRow("Purchase Date", animal.purchaseDate)
                    DetailRow("Purchase Cost", "Rs. ${animal.purchasePrice.toInt()}")
                    DetailRow("Health Status", animal.healthStatus.displayName)
                    DetailRow("Vaccination Record", animal.vaccinationRecord)
                    DetailRow("Medical History", animal.medicalHistory)
                    DetailRow("Pregnancy Status", animal.pregnancyStatus.displayName)
                    if (animal.expectedDeliveryDate.isNotEmpty()) {
                        DetailRow("Expected Calving", animal.expectedDeliveryDate)
                    }
                    DetailRow("Daily Milk Production", "${animal.dailyMilkLiters} Liters/day")
                    DetailRow("Feed Requirement", "${animal.feedRequirementKg} kg/day")
                    DetailRow("Animal Status", animal.status.displayName)
                    if (animal.notes.isNotEmpty()) {
                        DetailRow("Farm Notes", animal.notes)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onEdit,
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Edit Record")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.sp, color = TextSecondary, modifier = Modifier.weight(0.45f))
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary, modifier = Modifier.weight(0.55f))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalAddEditDialog(
    animalToEdit: AnimalEntity?,
    onSave: (AnimalEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var tagId by remember { mutableStateOf(animalToEdit?.tagId ?: "COW-${(100..999).random()}") }
    var name by remember { mutableStateOf(animalToEdit?.name ?: "") }
    var selectedType by remember { mutableStateOf(animalToEdit?.type ?: AnimalType.COW) }
    var breed by remember { mutableStateOf(animalToEdit?.breed ?: "Sahiwal Pure") }
    var gender by remember { mutableStateOf(animalToEdit?.gender ?: "Female") }
    var ageYears by remember { mutableStateOf(animalToEdit?.ageYears?.toString() ?: "3") }
    var purchasePrice by remember { mutableStateOf(animalToEdit?.purchasePrice?.toInt()?.toString() ?: "220000") }
    var healthStatus by remember { mutableStateOf(animalToEdit?.healthStatus ?: HealthStatus.HEALTHY) }
    var vaccinationRecord by remember { mutableStateOf(animalToEdit?.vaccinationRecord ?: "FMD (Done), Anthrax (Due)") }
    var medicalHistory by remember { mutableStateOf(animalToEdit?.medicalHistory ?: "") }
    var pregnancyStatus by remember { mutableStateOf(animalToEdit?.pregnancyStatus ?: PregnancyStatus.NOT_PREGNANT) }
    var expectedDeliveryDate by remember { mutableStateOf(animalToEdit?.expectedDeliveryDate ?: "") }
    var dailyMilk by remember { mutableStateOf(animalToEdit?.dailyMilkLiters?.toString() ?: "18.0") }
    var feedReq by remember { mutableStateOf(animalToEdit?.feedRequirementKg?.toString() ?: "28.0") }
    var status by remember { mutableStateOf(animalToEdit?.status ?: AnimalStatus.ACTIVE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (animalToEdit == null) "➕ Register New Animal" else "✏️ Edit Animal Record",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 450.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    // Type selector
                    Text(text = "Animal Type:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AnimalType.values().forEach { t ->
                            FilterChip(
                                selected = selectedType == t,
                                onClick = { selectedType = t },
                                label = { Text("${t.emoji} ${t.displayName}", fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = tagId,
                        onValueChange = { tagId = it },
                        label = { Text("Animal Tag ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Animal Name / Nickname") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = breed,
                        onValueChange = { breed = it },
                        label = { Text("Breed (e.g. Sahiwal, Friesian, Nili-Ravi)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = ageYears,
                            onValueChange = { ageYears = it },
                            label = { Text("Age (Yrs)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = purchasePrice,
                            onValueChange = { purchasePrice = it },
                            label = { Text("Price (Rs.)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = dailyMilk,
                            onValueChange = { dailyMilk = it },
                            label = { Text("Daily Milk (L)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = feedReq,
                            onValueChange = { feedReq = it },
                            label = { Text("Feed Req (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = vaccinationRecord,
                        onValueChange = { vaccinationRecord = it },
                        label = { Text("Vaccination Records & Reminders") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = medicalHistory,
                        onValueChange = { medicalHistory = it },
                        label = { Text("Medical & Treatment History") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Pregnancy
                    Text(text = "Pregnancy Status:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PregnancyStatus.values().forEach { ps ->
                            FilterChip(
                                selected = pregnancyStatus == ps,
                                onClick = { pregnancyStatus = ps },
                                label = { Text(ps.displayName, fontSize = 11.sp) }
                            )
                        }
                    }

                    if (pregnancyStatus == PregnancyStatus.CONFIRMED_PREGNANT) {
                        OutlinedTextField(
                            value = expectedDeliveryDate,
                            onValueChange = { expectedDeliveryDate = it },
                            label = { Text("Expected Calving Date (YYYY-MM-DD)") },
                            placeholder = { Text("2026-09-25") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val entity = (animalToEdit ?: AnimalEntity(
                        tagId = tagId,
                        name = name.ifEmpty { "Animal" },
                        type = selectedType,
                        breed = breed
                    )).copy(
                        tagId = tagId,
                        name = name.ifEmpty { "Animal" },
                        type = selectedType,
                        breed = breed,
                        gender = gender,
                        ageYears = ageYears.toIntOrNull() ?: 3,
                        purchasePrice = purchasePrice.toDoubleOrNull() ?: 200000.0,
                        healthStatus = healthStatus,
                        vaccinationRecord = vaccinationRecord,
                        medicalHistory = medicalHistory,
                        pregnancyStatus = pregnancyStatus,
                        expectedDeliveryDate = expectedDeliveryDate,
                        dailyMilkLiters = dailyMilk.toDoubleOrNull() ?: 0.0,
                        feedRequirementKg = feedReq.toDoubleOrNull() ?: 25.0,
                        status = status
                    )
                    onSave(entity)
                },
                colors = ButtonDefaults.buttonColors(containerColor = FarmGreenPrimary)
            ) {
                Text("Save Animal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
