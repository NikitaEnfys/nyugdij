package com.nikitaenfys.nyugdij.ui.tours

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nikitaenfys.nyugdij.map.PlaceSearchClient
import com.nikitaenfys.nyugdij.map.PlaceSuggestion
import kotlinx.coroutines.delay

@Composable
fun PlaceAutocompleteField(
    label: String,
    text: String,
    selected: PlaceSuggestion?,
    onTextChange: (String) -> Unit,
    onSelected: (PlaceSuggestion?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var suggestions by remember { mutableStateOf<List<PlaceSuggestion>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(text, selected) {
        if (text.isBlank() || selected?.label == text) {
            suggestions = emptyList()
            searchError = null
            loading = false
            return@LaunchedEffect
        }

        if (text.trim().length < 2) {
            suggestions = emptyList()
            searchError = null
            loading = false
            return@LaunchedEffect
        }

        delay(300)
        loading = true
        searchError = null

        val result = PlaceSearchClient.search(text)
        suggestions = result.suggestions
        searchError = result.error
        loading = false
    }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = text,
            onValueChange = { value ->
                onTextChange(value)
                if (selected?.label != value) {
                    onSelected(null)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(label) },
            trailingIcon = {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                    )
                }
            },
            supportingText = {
                when {
                    text.isBlank() -> Text("Opcionális")
                    selected != null -> Text("✓ Kiválasztott, létező hely")
                    loading -> Text("Keresés…")
                    searchError != null -> Text(
                        searchError!!,
                        color = MaterialTheme.colorScheme.error,
                    )
                    text.trim().length >= 2 && suggestions.isEmpty() ->
                        Text("Nincs találat — próbálj pontosabb nevet vagy címet")
                    else -> Text("Írj legalább 2 karaktert")
                }
            },
            isError = searchError != null,
            singleLine = true,
        )

        DropdownMenu(
            expanded = suggestions.isNotEmpty() && selected == null,
            onDismissRequest = { suggestions = emptyList() },
            modifier = Modifier.fillMaxWidth(),
        ) {
            suggestions.forEach { suggestion ->
                DropdownMenuItem(
                    text = {
                        Text(
                            suggestion.label,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    onClick = {
                        onTextChange(suggestion.label)
                        onSelected(suggestion)
                        suggestions = emptyList()
                        searchError = null
                    },
                )
            }
        }
    }
}
