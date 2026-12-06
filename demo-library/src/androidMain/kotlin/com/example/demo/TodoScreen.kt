package com.example.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable
fun TodoScreen(todos: SnapshotStateList<String>) {
    var input by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Todo", style = MaterialTheme.typography.headlineMedium)

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("New task") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("todo_input")
            )
            Button(
                onClick = {
                    if (input.isNotBlank()) {
                        todos.add(input.trim())
                        input = ""
                    }
                },
                modifier = Modifier.testTag("add_todo")
            ) {
                Text("Add")
            }
        }

        if (todos.isEmpty()) {
            Text("No tasks yet", modifier = Modifier.testTag("empty_text"))
        }

        LazyColumn(modifier = Modifier.fillMaxWidth().testTag("todo_list")) {
            itemsIndexed(todos) { index, todo ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(todo)
                    TextButton(
                        onClick = { todos.removeAt(index) },
                        modifier = Modifier.testTag("delete_$index")
                    ) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}
