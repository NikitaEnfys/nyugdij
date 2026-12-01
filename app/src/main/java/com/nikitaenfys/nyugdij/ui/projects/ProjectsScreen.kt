package com.nikitaenfys.nyugdij.ui.projects

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nikitaenfys.nyugdij.data.project.ProjectDao
import com.nikitaenfys.nyugdij.data.project.ProjectEntity
import com.nikitaenfys.nyugdij.data.project.ProjectTaskEntity
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

private val projectStatuses = listOf(
    "Ötlet",
    "Tervezés",
    "Folyamatban",
    "Szünetel",
    "Kész",
)

@Composable
fun ProjectsScreen(dao: ProjectDao) {
    var selectedProjectId by remember { mutableStateOf<Long?>(null) }

    if (selectedProjectId == null) {
        ProjectListScreen(
            dao = dao,
            onOpenProject = { selectedProjectId = it },
        )
    } else {
        ProjectDetailScreen(
            dao = dao,
            projectId = selectedProjectId!!,
            onBack = { selectedProjectId = null },
        )
    }
}

@Composable
private fun ProjectListScreen(
    dao: ProjectDao,
    onOpenProject: (Long) -> Unit,
) {
    val projects by dao.observeProjects().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showCreateDialog by remember { mutableStateOf(false) }

    if (showCreateDialog) {
        ProjectEditorDialog(
            title = "Új projekt",
            initial = null,
            onDismiss = { showCreateDialog = false },
            onSave = { project ->
                scope.launch {
                    dao.insertProject(project)
                    showCreateDialog = false
                }
            },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Nyugdíjas projektek",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "Ötletek, tervek és megvalósítások egy helyen.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(onClick = { showCreateDialog = true }) {
                    Text("+ Új")
                }
            }
        }

        if (projects.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("🛠️", style = MaterialTheme.typography.displaySmall)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Még nincs projekt",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Itt gyűjtheted össze mindazt, amit jó lenne megcsinálni a nyugdíjas években.",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(18.dp))
                        FilledTonalButton(onClick = { showCreateDialog = true }) {
                            Text("Első projekt létrehozása")
                        }
                    }
                }
            }
        } else {
            items(projects, key = { it.id }) { project ->
                ProjectListCard(
                    project = project,
                    onClick = { onOpenProject(project.id) },
                )
            }
        }
    }
}

@Composable
private fun ProjectListCard(
    project: ProjectEntity,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    project.title,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    project.status,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            if (project.description.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    project.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }

            project.estimatedCost?.let { cost ->
                Spacer(Modifier.height(10.dp))
                Text(
                    "Becsült költség: ${formatForint(cost)}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun ProjectDetailScreen(
    dao: ProjectDao,
    projectId: Long,
    onBack: () -> Unit,
) {
    val project by dao.observeProject(projectId).collectAsState(initial = null)
    val tasks by dao.observeTasks(projectId).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showTaskDialog by remember { mutableStateOf(false) }

    val currentProject = project
    if (currentProject == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text("Projekt betöltése…")
        }
        return
    }

    if (showEditDialog) {
        ProjectEditorDialog(
            title = "Projekt szerkesztése",
            initial = currentProject,
            onDismiss = { showEditDialog = false },
            onSave = { updated ->
                scope.launch {
                    dao.updateProject(updated)
                    showEditDialog = false
                }
            },
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Projekt törlése?") },
            text = {
                Text("A projekt és a hozzá tartozó feladatok végleg törlődnek erről a telefonról.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            dao.deleteProject(currentProject)
                            showDeleteDialog = false
                            onBack()
                        }
                    },
                ) {
                    Text("Törlés")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Mégse")
                }
            },
        )
    }

    if (showTaskDialog) {
        AddTaskDialog(
            onDismiss = { showTaskDialog = false },
            onAdd = { title ->
                scope.launch {
                    dao.insertTask(
                        ProjectTaskEntity(
                            projectId = projectId,
                            title = title,
                            orderIndex = tasks.size,
                        ),
                    )
                    showTaskDialog = false
                }
            },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TextButton(onClick = onBack) {
                Text("← Vissza a projektekhez")
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            currentProject.title,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            currentProject.status,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    if (currentProject.description.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(currentProject.description)
                    }

                    currentProject.estimatedCost?.let {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Becsült költség: ${formatForint(it)}",
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    if (currentProject.notes.isNotBlank()) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            "Jegyzet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            currentProject.notes,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { showEditDialog = true }) {
                            Text("Szerkesztés")
                        }
                        OutlinedButton(onClick = { showDeleteDialog = true }) {
                            Text("Törlés")
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        "Teendők",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    if (tasks.isNotEmpty()) {
                        Text(
                            "${tasks.count { it.completed }} / ${tasks.size} kész",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                FilledTonalButton(onClick = { showTaskDialog = true }) {
                    Text("+ Feladat")
                }
            }
        }

        if (tasks.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Még nincs teendő. Bontsd kisebb lépésekre a projektet.",
                        modifier = Modifier.padding(18.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(tasks, key = { it.id }) { task ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = task.completed,
                            onCheckedChange = { checked ->
                                scope.launch {
                                    dao.updateTask(task.copy(completed = checked))
                                }
                            },
                        )
                        Text(
                            task.title,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        TextButton(
                            onClick = {
                                scope.launch {
                                    dao.deleteTask(task)
                                }
                            },
                        ) {
                            Text("Törlés")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectEditorDialog(
    title: String,
    initial: ProjectEntity?,
    onDismiss: () -> Unit,
    onSave: (ProjectEntity) -> Unit,
) {
    var projectTitle by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var description by remember(initial) { mutableStateOf(initial?.description.orEmpty()) }
    var status by remember(initial) { mutableStateOf(initial?.status ?: projectStatuses.first()) }
    var estimatedCost by remember(initial) {
        mutableStateOf(
            initial?.estimatedCost
                ?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }
                .orEmpty(),
        )
    }
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }
    var statusMenuOpen by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    OutlinedTextField(
                        value = projectTitle,
                        onValueChange = { projectTitle = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Projekt neve") },
                        singleLine = true,
                    )
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Leírás") },
                        minLines = 2,
                        maxLines = 4,
                    )
                }
                item {
                    Column {
                        Text(
                            "Állapot",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Box {
                            OutlinedButton(
                                onClick = { statusMenuOpen = true },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(status)
                            }
                            DropdownMenu(
                                expanded = statusMenuOpen,
                                onDismissRequest = { statusMenuOpen = false },
                            ) {
                                projectStatuses.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            status = option
                                            statusMenuOpen = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = estimatedCost,
                        onValueChange = { value ->
                            estimatedCost = value.filter {
                                it.isDigit() || it == '.' || it == ','
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Becsült költség (Ft)") },
                        singleLine = true,
                    )
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Jegyzet") },
                        minLines = 2,
                        maxLines = 4,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = projectTitle.isNotBlank(),
                onClick = {
                    val parsedCost = estimatedCost
                        .replace(',', '.')
                        .toDoubleOrNull()

                    onSave(
                        (initial ?: ProjectEntity(title = projectTitle.trim())).copy(
                            title = projectTitle.trim(),
                            description = description.trim(),
                            status = status,
                            estimatedCost = parsedCost,
                            notes = notes.trim(),
                            updatedAt = System.currentTimeMillis(),
                        ),
                    )
                },
            ) {
                Text("Mentés")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Mégse")
            }
        },
    )
}

@Composable
private fun AddTaskDialog(
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit,
) {
    var title by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Új teendő") },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Feladat") },
                singleLine = true,
            )
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = { onAdd(title.trim()) },
            ) {
                Text("Hozzáadás")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Mégse")
            }
        },
    )
}

private fun formatForint(value: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("hu", "HU"))
    formatter.maximumFractionDigits = 0
    return formatter.format(value) + " Ft"
}
