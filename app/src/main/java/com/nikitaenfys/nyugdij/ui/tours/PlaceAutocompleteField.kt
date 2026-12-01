package com.nikitaenfys.nyugdij.ui.tours

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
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

    LaunchedEffect(text, selected) {
        if (text.isBlank() || selected?.label == text) {
            suggestions = emptyList()
            loading = false
            return@LaunchedEffect
        }

        delay(350)
        loading = true
        suggestions = PlaceSearchClient.search(text)
        loading = false
    }

    Column(modifier = modifier) {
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
            supportingText = {
                when {
                    text.isBlank() -> Text("Opcionális")
                    selected != null -> Text("✓ Kiválasztott, létező hely")
                    loading -> Text("Keresés…")
                    else -> Text("Válassz egy találatot a listából")
                }
            },
            isError = text.isNotBlank() && selected == null && !loading,
            singleLine = true,
        )

        if (suggestions.isNotEmpty() && selected == null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            ) {
                Column {
                    suggestions.forEach { suggestion ->
                        Text(
                            text = suggestion.label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onTextChange(suggestion.label)
                                    onSelected(suggestion)
                                    suggestions = emptyList()
                                }
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }
}
