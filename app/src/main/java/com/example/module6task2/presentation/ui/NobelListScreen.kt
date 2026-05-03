package com.example.module6task2.presentation.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.module6task2.domain.model.NobelPrize
import com.example.module6task2.presentation.viewmodel.NobelState
import com.example.module6task2.presentation.viewmodel.NobelViewModel

@Composable
fun NobelListScreen(
    viewModel: NobelViewModel,
    onDetailClick: (String, String, String) -> Unit
) {
    val prizes by viewModel.filteredPrizes.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Нобелевские премии", style = MaterialTheme.typography.headlineMedium)

        // Используем наш вынесенный компонент
        CategorySelector(
            categories = viewModel.categories,
            selectedCategory = selectedCategory,
            onCategorySelected = { viewModel.selectCategory(it) }
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            OutlinedTextField(
                value = viewModel.yearInput,
                onValueChange = { viewModel.yearInput = it },
                label = { Text("Год") },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { viewModel.loadData() }) {
                Text("Поиск")
            }
        }

        when (val s = viewModel.state) {
            is NobelState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is NobelState.Error -> {
                Text("Ошибка: ${s.message}", color = Color.Red)
            }
            is NobelState.Success -> {
                if (prizes.isEmpty()) {
                    Text("Ничего не найдено", modifier = Modifier.padding(top = 20.dp))
                } else {
                    LazyColumn {
                        items(prizes) { prize ->
                            NobelPrizeItem(prize, onDetailClick)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NobelPrizeItem(prize: NobelPrize, onDetailClick: (String, String, String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable {
                prize.laureates.firstOrNull()?.let {
                    onDetailClick(prize.year, prize.category, it.id)
                }
            }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("${prize.year} — ${prize.category.uppercase()}", fontWeight = FontWeight.Bold)
            prize.laureates.forEach { laureate ->
                Text(laureate.fullName, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}