package com.example.eampleside


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat

import java.util.*

data class Task(
    val id: Int,
    var title: String,
    var category: String,
    var deadline: String,
    var completed: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppUI()
        }
    }
}

@Composable
fun AppUI() {

    var view by remember { mutableStateOf("login") }
    var username by remember { mutableStateOf("") }

    val tasks = remember { mutableStateListOf<Task>() }

    when (view) {

        "login" -> LoginScreen {
            username = it
            view = "dashboard"
        }

        "dashboard" -> DashboardScreen(username, tasks) {
            view = it
        }

        "tasks" -> TaskScreen(tasks) {
            view = it
        }

        "bot" -> BotScreen {
            view = it
        }
    }
}

@Composable
fun LoginScreen(onLogin: (String) -> Unit) {

    var name by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Student Task Bot", style = MaterialTheme.typography.headlineLarge)

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Enter Username") }
        )

        Spacer(Modifier.height(20.dp))

        Button(onClick = {
            if (name.isNotEmpty()) onLogin(name)
        }) {
            Text("Login")
        }
    }
}

@Composable
fun DashboardScreen(username: String, tasks: List<Task>, onNavigate: (String) -> Unit) {

    val pending = tasks.count { !it.completed }

    Column(modifier = Modifier.padding(20.dp)) {

        Text("Hi, $username!", style = MaterialTheme.typography.headlineLarge)

        Text("Pending tasks: $pending")

        Spacer(Modifier.height(20.dp))

        Button(onClick = { onNavigate("tasks") }) {
            Icon(Icons.AutoMirrored.Filled.List, null)
            Spacer(Modifier.width(10.dp))
            Text("View Tasks")
        }

        Spacer(Modifier.height(10.dp))

        Button(onClick = { onNavigate("bot") }) {
            Icon(Icons.AutoMirrored.FillMessage, null), null)
            Spacer(Modifier.width(10.dp))
            Text("Open Bot")
        }
    }
}

@Composable
fun TaskScreen(tasks: MutableList<Task>, onNavigate: (String) -> Unit) {

    var showDialog by remember { mutableStateOf(false) }

    Column {

        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text("Tasks", style = MaterialTheme.typography.headlineMedium)

            Icon(Icons.Default.Add, null,
                modifier = Modifier.clickable { showDialog = true })
        }

        LazyColumn {

            items(tasks) { task ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {

                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            if (task.completed)
                                Icons.Default.CheckCircle
                            else
                                Icons.Default.RadioButtonUnchecked,
                            null,
                            modifier = Modifier.clickable {
                                task.completed = !task.completed
                            }
                        )

                        Spacer(Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {

                            Text(task.title)
                            Text(task.deadline, style = MaterialTheme.typography.bodySmall)
                        }

                        Icon(Icons.Default.Delete, null,
                            modifier = Modifier.clickable {
                                tasks.remove(task)
                            })
                    }
                }
            }
        }

        if (showDialog) {
            AddTaskDialog {
                tasks.add(it)
                showDialog = false
            }
        }
    }
}

@Composable
fun AddTaskDialog(onAdd: (Task) -> Unit) {

    var title by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = {},
        confirmButton = {
            Button(onClick = {
                val date = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date())
                onAdd(Task(Random().nextInt(), title, "General", date))
            }) {
                Text("Add")
            }
        },
        title = { Text("New Task") },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task Title") }
            )
        }
    )
}

@Composable
fun BotScreen(onNavigate: (String) -> Unit) {

    var input by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf("Hello! I am your Study Buddy.") }

    Column {

        LazyColumn(
            modifier = Modifier.weight(1f).padding(10.dp)
        ) {

            items(messages) {
                Text(it, modifier = Modifier.padding(6.dp))
            }
        }

        Row {

            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f)
            )

            Button(onClick = {
                messages.add("You: $input")
                messages.add("Bot: Task noted!")
                input = ""
            }) {
                Text("Send")
            }
        }
    }
}