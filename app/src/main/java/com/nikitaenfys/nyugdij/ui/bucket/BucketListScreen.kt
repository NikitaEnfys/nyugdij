package com.nikitaenfys.nyugdij.ui.bucket

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Checklist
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nikitaenfys.nyugdij.data.bucket.BucketListDao
import com.nikitaenfys.nyugdij.data.bucket.BucketListEntity
import com.nikitaenfys.nyugdij.ui.components.MechanicalCard
import kotlinx.coroutines.launch

private val categories = listOf(
    "Utazás",
    "Élmény",
    "Motorozás",
    "Család",
    "Otthon",
    "Tanulás",
    "Egyéb",
)

@Composable
fun BucketListScreen(dao: BucketListDao) {
    val items by dao.observeItems().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<BucketListEntity?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<BucketListEntity?>(null) }

    if (creating || editing != null) {
        BucketItemDialog(
            initial = editing,
            onDismiss = {
                creating = false
                editing = null
            },
            onSave = { item ->
                scope.launch {
                    if (item.id == 0L) dao.insert(item) else dao.update(item)
                    creating = false
                    editing = null
                }
            },
        )
    }

    deleting?.let { item ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Cél törlése?") },
            text = { Text("Ez a bakancslistás cél végleg törlődik.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            dao.delete(item)
                            deleting = null
                        }
                    },
                ) { Text("Törlés") }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text("Mégse") }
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
                        "Bakancslista",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        if (items.isEmpty()) "Minden, amit egyszer jó lenne átélni."
                        else "${items.count { it.completed }} / ${items.size} teljesítve",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(onClick = { creating = true }) {
                    Text("+ Új")
                }
            }
        }

        if (items.isEmpty()) {
            item {
                MechanicalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Checklist,
                            contentDescription = null,
                            modifier = Modifier.size(54.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Még üres a bakancslista",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Adj hozzá helyeket, élményeket vagy célokat, amiket egyszer szeretnél kipipálni.",
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(18.dp))
                        FilledTonalButton(onClick = { creating = true }) {
                            Text("Első cél hozzáadása")
                        }
                    }
                }
            }
        } else {
            items(items, key = { it.id }) { item ->
                MechanicalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = item.completed,
                                onCheckedChange = { checked ->
                                    scope.launch {
                                        dao.update(
                                            item.copy(
                                                completed = checked,
                                                updatedAt = System.currentTimeMillis(),
                                            ),
                                        )
                                    }
                                },
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = if (item.completed) {
                                        TextDecoration.LineThrough
                                    } else {
                                        TextDecoration.None
                                    },
                                )
                                Text(
                                    item.category,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }

                        if (item.description.isNotBlank()) {
                            Text(
                                item.description,
                                modifier = Modifier.padding(start = 48.dp, top = 4.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 36.dp, top = 6.dp),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(onClick = { editing = item }) {
                                Text("Szerkesztés")
                            }
                            TextButton(onClick = { deleting = item }) {
                                Text("Törlés")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BucketItemDialog(
    initial: BucketListEntity?,
    onDismiss: () -> Unit,
    onSave: (BucketListEntity) -> Unit,
) {
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var description by remember(initial) { mutableStateOf(initial?.description.orEmpty()) }
    var category by remember(initial) { mutableStateOf(initial?.category ?: "Egyéb") }
    var categoryMenuOpen by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Új bakancslistás cél" else "Cél szerkesztése") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Cél") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Leírás (opcionális)") },
                    minLines = 2,
                    maxLines = 4,
                )
                Column {
                    OutlinedButton(
                        onClick = { categoryMenuOpen = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Kategória: $category")
                    }
                    DropdownMenu(
                        expanded = categoryMenuOpen,
                        onDismissRequest = { categoryMenuOpen = false },
                    ) {
                        categories.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    category = option
                                    categoryMenuOpen = false
                                },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        (initial ?: BucketListEntity(title = title.trim())).copy(
                            title = title.trim(),
                            description = description.trim(),
                            category = category,
                            updatedAt = System.currentTimeMillis(),
                        ),
                    )
                },
            ) { Text("Mentés") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Mégse") }
        },
    )
}
