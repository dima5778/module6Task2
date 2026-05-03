package com.example.module6task2.presentation.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.module6task2.presentation.viewmodel.NobelState
import com.example.module6task2.presentation.viewmodel.NobelViewModel

@Composable
fun NobelDetailScreen(
    year: String,
    category: String,
    id: String,
    viewModel: NobelViewModel,
    onBack: () -> Unit
) {
    val prize = (viewModel.state as? NobelState.Success)?.prizes?.find {
        it.year == year && it.category == category
    }
    val laureate = prize?.laureates?.find { it.id == id }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Детали лауреата", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Премия: $category ($year)", style = MaterialTheme.typography.labelLarge)
                if (laureate != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(laureate.fullName, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    Text("Обоснование:", fontWeight = FontWeight.Bold)
                    Text(laureate.motivation)
                } else {
                    Text("Данные лауреата не найдены")
                }
            }
        }

        Button(onClick = onBack, modifier = Modifier.padding(top = 16.dp)) {
            Text("Назад к списку")
        }
    }
}