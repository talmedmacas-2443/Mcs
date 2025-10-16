@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.macas.raffle.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.macas.raffle.data.RaffleRepository
import com.macas.raffle.data.Classroom
import com.macas.raffle.data.Student
import kotlinx.coroutines.launch

sealed class Route(val route: String) {
    data object Home : Route("home")
    data object AddClass : Route("add")
    data class Raffle(val id: Long, val name: String) : Route("raffle/$id/$name")
}

@Composable
fun MacasApp() {
    MacasTheme {
        val nav = rememberNavController()
        NavHost(navController = nav, startDestination = Route.Home.route) {
            composable(Route.Home.route) { HomeScreen(nav) }
            composable(Route.AddClass.route) { AddClassScreen(nav) }
            composable("raffle/{id}/{name}") {
                val id = it.arguments?.getString("id")?.toLongOrNull() ?: 0L
                val name = it.arguments?.getString("name") ?: ""
                RaffleScreen(nav, id, name)
            }
        }
    }
}

@Composable
private fun HomeScreen(nav: NavHostController) {
    val context = LocalContext.current
    val repo = remember { RaffleRepository(context) }
    val scope = rememberCoroutineScope()
    var classes by remember { mutableStateOf(listOf<Classroom>()) }
    var loading by remember { mutableStateOf(true) }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        uri?.let {
            scope.launch {
                repo.importFromExcel(it)
                classes = repo.getClassrooms()
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")) { uri: Uri? ->
        uri?.let { scope.launch { repo.exportToExcel(it) } }
    }

    LaunchedEffect(Unit) {
        classes = repo.getClassrooms()
        loading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("MACAS Tirage", fontWeight = FontWeight.Bold) }, actions = {
                IconButton(onClick = { importLauncher.launch(arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.ms-excel")) }) {
                    Icon(Icons.Default.FileOpen, contentDescription = null)
                }
                IconButton(onClick = { exportLauncher.launch("macas_eleves.xlsx") }) {
                    Icon(Icons.Default.FileDownload, contentDescription = null)
                }
            })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { nav.navigate(Route.AddClass.route) }) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        }
    ) { padding ->
        if (loading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            if (classes.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text("Aucune classe. Ajoutez ou importez un fichier Excel.")
                }
            } else {
                LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                    items(classes) { c ->
                        ListItem(
                            headlineContent = { Text(c.name) },
                            modifier = Modifier.fillMaxWidth().clickable { nav.navigate("raffle/${c.id}/${c.name}") }
                        )
                        Divider()
                    }
                }
            }
        }
    }
}

@Composable
private fun AddClassScreen(nav: NavHostController) {
    val context = LocalContext.current
    val repo = remember { RaffleRepository(context) }
    val scope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var studentsText by remember { mutableStateOf("") }

    Scaffold(topBar = { TopAppBar(title = { Text("Nouvelle classe") }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp)) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom de la classe") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = studentsText,
                onValueChange = { studentsText = it },
                label = { Text("Liste des élèves (un par ligne)") },
                modifier = Modifier.fillMaxWidth().height(200.dp)
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = {
                scope.launch {
                    val names = studentsText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                    if (name.isNotBlank()) repo.createClassroom(name, names)
                    nav.popBackStack()
                }
            }, enabled = name.isNotBlank()) {
                Text("Enregistrer")
            }
        }
    }
}

@Composable
private fun RaffleScreen(nav: NavHostController, classroomId: Long, className: String) {
    val context = LocalContext.current
    val repo = remember { RaffleRepository(context) }
    val scope = rememberCoroutineScope()

    var winners by remember { mutableStateOf(listOf<Student>()) }
    var count by remember { mutableStateOf(2) }
    var finished by remember { mutableStateOf(false) }

    Scaffold(topBar = { TopAppBar(title = { Text(className) }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Nombre d'élèves: ")
                Spacer(Modifier.width(8.dp))
                SegmentedButtons(count) { count = it }
            }
            Spacer(Modifier.height(24.dp))
            Button(onClick = {
                scope.launch {
                    val (w, f) = repo.drawStudents(classroomId, count)
                    winners = w
                    finished = f
                }
            }, enabled = !finished) {
                Text(if (finished) "Terminé" else "Tirer")
            }
            Spacer(Modifier.height(24.dp))
            if (winners.isNotEmpty()) {
                Text("Gagnants:", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                winners.forEach { Text("• ${it.name}") }
            }
            Spacer(Modifier.weight(1f))
            OutlinedButton(onClick = { scope.launch { repo.resetSession(classroomId); winners = emptyList(); finished = false } }) {
                Text("Réinitialiser tirage")
            }
        }
    }
}

@Composable
private fun SegmentedButtons(selected: Int, onChange: (Int) -> Unit) {
    Row(Modifier.height(40.dp)) {
        FilterChip(selected == 2, "2") { onChange(2) }
        Spacer(Modifier.width(8.dp))
        FilterChip(selected == 3, "3") { onChange(3) }
    }
}

@Composable
private fun FilterChip(selected: Boolean, label: String, onClick: () -> Unit) {
    val colors = if (selected) ButtonDefaults.buttonColors(containerColor = Color(0xFF33D6FF), contentColor = Color.Black) else ButtonDefaults.outlinedButtonColors()
    Button(onClick = onClick, colors = colors) { Text(label) }
}
