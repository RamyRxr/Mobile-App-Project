package com.hqp.evently.ui.events

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.ui.components.ClickableField
import com.hqp.evently.ui.components.EventlyTextField
import com.hqp.evently.ui.components.LoadingBox
import com.hqp.evently.ui.components.PrimaryButton
import com.hqp.evently.util.Validators
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventFormScreen(viewModel: EventFormViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val category by viewModel.category.collectAsState()
    val location by viewModel.location.collectAsState()
    val dateText by viewModel.dateText.collectAsState()
    val capacity by viewModel.capacity.collectAsState()
    val price by viewModel.price.collectAsState()
    val status by viewModel.status.collectAsState()
    val errors by viewModel.errors.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    val isLoaded by viewModel.isLoaded.collectAsState()

    var categoryExpanded by remember { mutableStateOf(false) }
    var statusExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column {
        TopAppBar(
            title = { Text(if (viewModel.isEditing) "Modifier l'événement" else "Nouvel événement") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour") } }
        )
        if (!isLoaded) {
            LoadingBox()
        } else {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EventlyTextField(title, viewModel::setTitle, "Titre de l'événement", error = errors[Validators.FIELD_TITLE])
                EventlyTextField(
                    description, viewModel::setDescription, "Description",
                    error = errors[Validators.FIELD_DESCRIPTION], singleLine = false, maxLines = 4
                )

                Box {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        label = { Text("Catégorie") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().clickable { categoryExpanded = true },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
                        isError = errors.containsKey(Validators.FIELD_CATEGORY)
                    )
                    DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                        viewModel.categories.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = { viewModel.setCategory(option); categoryExpanded = false }
                            )
                        }
                    }
                }

                EventlyTextField(location, viewModel::setLocation, "Lieu", error = errors[Validators.FIELD_LOCATION])

                ClickableField(
                    value = dateText,
                    label = "Date et heure",
                    error = errors[Validators.FIELD_DATE],
                    onClick = { showDateAndTimePicker(context, dateText, viewModel::setDateMillis) }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    EventlyTextField(
                        capacity, viewModel::setCapacity, "Capacité",
                        error = errors[Validators.FIELD_CAPACITY],
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    EventlyTextField(
                        price, viewModel::setPrice, "Prix (MAD)",
                        error = errors[Validators.FIELD_PRICE],
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.weight(1f)
                    )
                }

                Box {
                    OutlinedTextField(
                        value = status.label,
                        onValueChange = {},
                        label = { Text("Statut") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().clickable { statusExpanded = true },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) }
                    )
                    DropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                        EventStatus.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = { viewModel.setStatus(option); statusExpanded = false }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                PrimaryButton(
                    if (viewModel.isEditing) "Enregistrer les modifications" else "Créer l'événement",
                    onClick = { viewModel.save(onSaved) },
                    loading = loading
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

private fun showDateAndTimePicker(
    context: android.content.Context,
    currentText: String,
    onSelected: (Long) -> Unit
) {
    val parsed = Validators.parseEventDateTime(currentText)
    val calendar = Calendar.getInstance().apply {
        if (parsed != null) {
            timeInMillis = parsed
        } else {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 18)
            set(Calendar.MINUTE, 0)
        }
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    DatePickerDialog(
        context,
        { _, year, month, day ->
            val chosen = Calendar.getInstance().apply {
                set(year, month, day)
                set(Calendar.HOUR_OF_DAY, calendar.get(Calendar.HOUR_OF_DAY))
                set(Calendar.MINUTE, calendar.get(Calendar.MINUTE))
            }
            TimePickerDialog(
                context,
                { _, hour, minute ->
                    chosen.set(Calendar.HOUR_OF_DAY, hour)
                    chosen.set(Calendar.MINUTE, minute)
                    onSelected(chosen.timeInMillis)
                },
                chosen.get(Calendar.HOUR_OF_DAY),
                chosen.get(Calendar.MINUTE),
                false
            ).show()
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).show()
}
