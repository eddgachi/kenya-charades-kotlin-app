package com.kenyancharades.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.kenyancharades.data.repository.WordRepository
import com.kenyancharades.domain.model.Difficulty
import com.kenyancharades.domain.model.Word
import com.kenyancharades.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomWordsViewModel @Inject constructor(
    private val wordRepository: WordRepository
) : ViewModel() {

    private val _words = MutableStateFlow<List<Word>>(emptyList())
    val words: StateFlow<List<Word>> = _words.asStateFlow()

    init {
        loadCustomWords()
    }

    fun loadCustomWords() {
        viewModelScope.launch {
            _words.value = wordRepository.getCustomWords()
        }
    }

    fun addCustomWord(text: String, category: String, difficulty: Difficulty, wordCount: Int) {
        viewModelScope.launch {
            wordRepository.addCustomWord(text, category, difficulty, wordCount)
            loadCustomWords()
        }
    }

    fun deleteCustomWord(wordId: Int) {
        viewModelScope.launch {
            wordRepository.deleteCustomWord(wordId)
            loadCustomWords()
        }
    }

    fun getWordCount(text: String): Int {
        return text.trim().split("\\s+".toRegex()).size
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomWordsScreen(
    navController: NavController,
    viewModel: CustomWordsViewModel = hiltViewModel()
) {
    val customWords by viewModel.words.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Custom Words", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MidnightBase,
                    titleContentColor = OffWhite
                ),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = OffWhite)
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Word", tint = KenyaRed)
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MidnightBase)
        ) {
            if (customWords.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("✏️", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "No custom words yet",
                            color = OffWhite.copy(alpha = 0.6f),
                            fontSize = 18.sp
                        )
                        Text(
                            "Tap + to add your own words",
                            color = OffWhite.copy(alpha = 0.4f),
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    items(customWords, key = { it.id }) { word ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        word.text,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            "Custom",
                                            color = ShillingGold,
                                            fontSize = 12.sp
                                        )
                                        Text(
                                            word.difficulty.name,
                                            color = OffWhite.copy(alpha = 0.4f),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                TextButton(onClick = {
                                    viewModel.deleteCustomWord(word.id)
                                }) {
                                    Text("Delete", color = HotRed, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddWordDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { word, category, difficulty ->
                viewModel.addCustomWord(word, category, difficulty, viewModel.getWordCount(word))
                showAddDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddWordDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Difficulty) -> Unit
) {
    var wordText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Random Mix") }
    var selectedDifficulty by remember { mutableStateOf(Difficulty.MEDIUM) }
    var expandedCategory by remember { mutableStateOf(false) }
    var expandedDifficulty by remember { mutableStateOf(false) }

    val categories = listOf("Random Mix", "Kenyan Celebrities", "Kenyan Foods", "Kenyan Slang & Sheng",
        "Kenyan Places", "Actions & Verbs", "Animals & Nature")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom Word", fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            Column {
                OutlinedTextField(
                    value = wordText,
                    onValueChange = { wordText = it },
                    label = { Text("Word or phrase") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = KenyaRed,
                        focusedBorderColor = KenyaRed,
                        focusedLabelColor = KenyaRed
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Category dropdown
                ExposedDropdownMenuBox(
                    expanded = expandedCategory,
                    onExpandedChange = { expandedCategory = it }
                ) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = KenyaRed
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCategory,
                        onDismissRequest = { expandedCategory = false }
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category) },
                                onClick = {
                                    selectedCategory = category
                                    expandedCategory = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Difficulty dropdown
                ExposedDropdownMenuBox(
                    expanded = expandedDifficulty,
                    onExpandedChange = { expandedDifficulty = it }
                ) {
                    OutlinedTextField(
                        value = selectedDifficulty.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Difficulty") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDifficulty) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = KenyaRed
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expandedDifficulty,
                        onDismissRequest = { expandedDifficulty = false }
                    ) {
                        Difficulty.entries.forEach { diff ->
                            DropdownMenuItem(
                                text = { Text(diff.name) },
                                onClick = {
                                    selectedDifficulty = diff
                                    expandedDifficulty = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (wordText.isNotBlank()) {
                        onAdd(wordText.trim(), selectedCategory, selectedDifficulty)
                    }
                },
                enabled = wordText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = KenyaRed)
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = OffWhite)
            }
        },
        containerColor = DarkSurface,
        titleContentColor = Color.White,
        textContentColor = Color.White
    )
}
