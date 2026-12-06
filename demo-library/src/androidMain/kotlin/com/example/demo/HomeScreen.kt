package com.example.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen() {
    var count by rememberSaveable { mutableIntStateOf(0) }
    var showHint by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Counter", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Count: $count",
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier.testTag("counter_text")
        )
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { count-- }, modifier = Modifier.testTag("btn_decrement")) { Text("-") }
            Button(onClick = { count++ }, modifier = Modifier.testTag("btn_increment")) { Text("+") }
            OutlinedButton(onClick = { count = 0 }, modifier = Modifier.testTag("btn_reset")) { Text("Reset") }
        }
        Spacer(Modifier.height(32.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Show tip")
            Switch(
                checked = showHint,
                onCheckedChange = { showHint = it },
                modifier = Modifier.testTag("hint_switch")
            )
        }
        if (showHint) {
            Spacer(Modifier.height(12.dp))
            Text("Tip: every tap adds up!", modifier = Modifier.testTag("hint_text"))
        }
    }
}
