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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nikitaenfys.nyugdij.data.project.ProjectDao
import com.nikitaenfys.nyugdij.data.project.ProjectEntity
import com.nikitaenfys.nyugdij.data.project.ProjectTaskEntity
import com.nikitaenfys.nyugdij.data.project.ProjectWithCost
import com.nikitaenfys.nyugdij.ui.components.MechanicalCard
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

private val taskTypes = listOf(
    "Feladat",
    "Eszközbeszerzés",
    "Anyagbeszerzés",
    "Szolgáltatás",
    "Egyéb",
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
    val projects by dao.observeProjectsWithCost().collectAsState(initial = emptyList())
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
                        "Ötletek, tervek, beszerzések és teendők egy helyen.",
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
                MechanicalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Construction,
                            contentDescription = null,
                            modifier = Modifier.size(54.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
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
            items(projects, key = { it.project.id }) { row ->
                ProjectListMechanicalCard(
                    row = row,
                    onClick = { onOpenProject(row.project.id) },
                )
            }
        }
    }
}

@Composable
private fun ProjectListMechanicalCard(
    row: ProjectWithCost,
    onClick: () -> Unit,
) {
    val project = row.project
    MechanicalCard(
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                "Becsült összköltség: ${formatForint(row.calculatedCost)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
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
    var editingTask by remember { mutableStateOf<ProjectTaskEntity?>(null) }
    var creatingTask by remember { mutableStateOf(false) }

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
                ) { Text("Törlés") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Mégse")
                }
            },
        )
    }

    if (creatingTask || editingTask != null) {
        ProjectTaskDialog(
            initial = editingTask,
            onDismiss = {
                creatingTask = false
                editingTask = null
            },
            onSave = { task ->
                scope.launch {
                    if (task.id == 0L) {
                        dao.insertTask(
                            task.copy(
                                projectId = projectId,
                                orderIndex = tasks.size,
                            ),
                        )
                    } else {
                        dao.updateTask(task)
                    }
                    creatingTask = false
                    editingTask = null
                }
            },
        )
    }

    val totalCost = tasks.sumOf { it.estimatedCost ?: 0.0 }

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
            MechanicalCard(modifier = Modifier.fillMaxWidth()) {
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

                    Spacer(Modifier.height(14.dp))
                    Text(
                        "Becsült összköltség",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        formatForint(totalCost),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        "A teendők és beszerzések becsült áraiból automatikusan számolva.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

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
                        "Teendők és beszerzések",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    if (tasks.isNotEmpty()) {
                        Text(
                            "${tasks.count { it.completed }} / ${tasks.size} kész",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                FilledTonalButton(onClick = { creatingTask = true }) {
                    Text("+ Tétel")
                }
            }
        }

        if (tasks.isEmpty()) {
            item {
                MechanicalCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Még nincs tétel. Adj hozzá feladatot, eszközt, anyagot vagy más beszerzést.",
                        modifier = Modifier.padding(18.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(tasks, key = { it.id }) { task ->
                ProjectTaskMechanicalCard(
                    task = task,
                    onCheckedChange = { checked ->
                        scope.launch {
                            dao.updateTask(task.copy(completed = checked))
                        }
                    },
                    onEdit = { editingTask = task },
                    onDelete = {
                        scope.launch {
                            dao.deleteTask(task)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun ProjectTaskMechanicalCard(
    task: ProjectTaskEntity,
    onCheckedChange: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val displayTitle = task.title.ifBlank {
        task.taskType?.takeIf { it.isNotBlank() } ?: "Névtelen tétel"
    }

    MechanicalCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = task.completed,
                    onCheckedChange = onCheckedChange,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        displayTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    task.taskType?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                task.estimatedCost?.let {
                    Text(
                        formatForint(it),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            task.purchasePlace?.takeIf { it.isNotBlank() }?.let {
                Text(
                    "Beszerzés helye: $it",
                    modifier = Modifier.padding(start = 48.dp, top = 6.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            task.notes?.takeIf { it.isNotBlank() }?.let {
                Text(
                    it,
                    modifier = Modifier.padding(start = 48.dp, top = 6.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 36.dp, top = 6.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                task.purchaseUrl?.takeIf { it.isNotBlank() }?.let { url ->
                    TextButton(
                        onClick = {
                            val normalized = if (
                                url.startsWith("http://") || url.startsWith("https://")
                            ) url else "https://$url"
                            uriHandler.openUri(normalized)
                        },
                    ) {
                        Text("Link")
                    }
                }
                TextButton(onClick = onEdit) {
                    Text("Szerkesztés")
                }
                TextButton(onClick = onDelete) {
                    Text("Törlés")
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
    var notes by remember(initial) { mutableStateOf(initial?.notes.orEmpty()) }
    var statusMenuOpen by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    onSave(
                        (initial ?: ProjectEntity(title = projectTitle.trim())).copy(
                            title = projectTitle.trim(),
                            description = description.trim(),
                            status = status,
                            estimatedCost = null,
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
private fun ProjectTaskDialog(
    initial: ProjectTaskEntity?,
    onDismiss: () -> Unit,
    onSave: (ProjectTaskEntity) -> Unit,
) {
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var taskType by remember(initial) { mutableStateOf(initial?.taskType) }
    var estimatedCost by remember(initial) {
        mutableStateOf(
            initial?.estimatedCost
                ?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }
                .orEmpty(),
        )
    }
    var purchasePlace by remember(initial) {
        mutableStateOf(initial?.purchasePlace.orEmpty())
    }
    var purchaseUrl by remember(initial) {
        mutableStateOf(initial?.purchaseUrl.orEmpty())
    }
    var notes by remember(initial) {
        mutableStateOf(initial?.notes.orEmpty())
    }
    var typeMenuOpen by remember { mutableStateOf(false) }

    val parsedCost = estimatedCost.replace(',', '.').toDoubleOrNull()
    val hasAnyContent = title.isNotBlank() ||
        taskType != null ||
        estimatedCost.isNotBlank() ||
        purchasePlace.isNotBlank() ||
        purchaseUrl.isNotBlank() ||
        notes.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initial == null) "Új tétel" else "Tétel szerkesztése")
        },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Text(
                        "Minden mező opcionális.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Megnevezés") },
                        singleLine = true,
                    )
                }
                item {
                    Column {
                        OutlinedButton(
                            onClick = { typeMenuOpen = true },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Típus: ${taskType ?: "nincs megadva"}")
                        }
                        DropdownMenu(
                            expanded = typeMenuOpen,
                            onDismissRequest = { typeMenuOpen = false },
                        ) {
                            DropdownMenuItem(
                                text = { Text("Nincs megadva") },
                                onClick = {
                                    taskType = null
                                    typeMenuOpen = false
                                },
                            )
                            taskTypes.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        taskType = option
                                        typeMenuOpen = false
                                    },
                                )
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
                        label = { Text("Becsült ár (Ft)") },
                        singleLine = true,
                    )
                }
                item {
                    OutlinedTextField(
                        value = purchasePlace,
                        onValueChange = { purchasePlace = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Beszerzés helye") },
                        singleLine = true,
                    )
                }
                item {
                    OutlinedTextField(
                        value = purchaseUrl,
                        onValueChange = { purchaseUrl = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Weblink") },
                        singleLine = true,
                    )
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Megjegyzés") },
                        minLines = 2,
                        maxLines = 4,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = hasAnyContent && (estimatedCost.isBlank() || parsedCost != null),
                onClick = {
                    onSave(
                        (initial ?: ProjectTaskEntity(projectId = 0)).copy(
                            title = title.trim(),
                            taskType = taskType,
                            estimatedCost = parsedCost,
                            purchasePlace = purchasePlace.trim().ifBlank { null },
                            purchaseUrl = purchaseUrl.trim().ifBlank { null },
                            notes = notes.trim().ifBlank { null },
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

private fun formatForint(value: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("hu", "HU"))
    formatter.maximumFractionDigits = 0
    return formatter.format(value) + " Ft"
}
