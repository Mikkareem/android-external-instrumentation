package com.example.demo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.vector.ImageVector

enum class Page(val label: String, val icon: ImageVector, val tag: String) {
    HOME("Home", Icons.Filled.Home, "tab_home"),
    FORM("Form", Icons.Filled.Edit, "tab_form"),
    TODO("Todo", Icons.AutoMirrored.Filled.List, "tab_todo")
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DemoApp() {
    var page by rememberSaveable { mutableStateOf(Page.HOME) }
    // Todo list lives here so it survives switching tabs.
    val todos = remember { mutableStateListOf<String>() }

    Scaffold(
        // Exposes Modifier.testTag(...) values as resource-ids so UIAutomator can find them.
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        bottomBar = {
            NavigationBar {
                Page.entries.forEach { p ->
                    NavigationBarItem(
                        selected = page == p,
                        onClick = { page = p },
                        icon = { Icon(p.icon, contentDescription = p.label) },
                        label = { Text(p.label) },
                        modifier = Modifier.testTag(p.tag)
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (page) {
                Page.HOME -> HomeScreen()
                Page.FORM -> FormScreen()
                Page.TODO -> TodoScreen(todos)
            }
        }
    }
}
