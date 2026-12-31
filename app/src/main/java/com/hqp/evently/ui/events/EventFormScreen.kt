package com.hqp.evently.ui.events

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.ui.components.BackTopBar
import com.hqp.evently.ui.components.EmptyState
import com.hqp.evently.ui.components.EventPoster
import com.hqp.evently.ui.components.EventlyTextField
import com.hqp.evently.ui.components.LoadingBox
import com.hqp.evently.ui.components.PickerField
import com.hqp.evently.ui.components.PrimaryButton
import com.hqp.evently.ui.components.ScreenPadding
import com.hqp.evently.ui.components.StatusBarIcons
import com.hqp.evently.util.DateFormats
import com.hqp.evently.util.Validators

@Composable
fun EventFormScreen(viewModel: EventFormViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val loadState by viewModel.loadState.collectAsState()
    StatusBarIcons(onDarkArtwork = false)

    Column(Modifier.fillMaxSize().imePadding()) {
        BackTopBar(if (viewModel.isEditing) "Modifier l'événement" else "Nouvel événement", onBack)
        when (loadState) {
            EventFormViewModel.LoadState.LOADING -> LoadingBox()
            EventFormViewModel.LoadState.NOT_FOUND -> EmptyState(
                Icons.Default.EventBusy,
                "Événement introuvable",
                "Il a peut-être été supprimé.",
                actionText = "Retour",
                onAction = onBack
            )
            EventFormViewModel.LoadState.READY -> EventForm(viewModel, onSaved)
        }
    }
}

@Composable
private fun EventForm(viewModel: EventFormViewModel, onSaved: () -> Unit) {
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val category by viewModel.category.collectAsState()
    val location by viewModel.location.collectAsState()
    val capacity by viewModel.capacity.collectAsState()
    val price by viewModel.price.collectAsState()
    val status by viewModel.status.collectAsState()
    val errors by viewModel.errors.collectAsState()
    val loading by viewModel.isLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ScreenPadding)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EventPoster(
            category, viewModel.posterSeed,
            Modifier.fillMaxWidth().height(96.dp).clip(MaterialTheme.shapes.large)
        )
        CategoryPicker(viewModel.categories, category, viewModel::setCategory)
        EventlyTextField(
            title, viewModel::setTitle, "Titre",
            error = errors[Validators.FIELD_TITLE], capitalization = KeyboardCapitalization.Sentences
        )
        EventlyTextField(
            description, viewModel::setDescription, "Description",
            error = errors[Validators.FIELD_DESCRIPTION],
            capitalization = KeyboardCapitalization.Sentences, minLines = 3
        )
        EventlyTextField(
            location, viewModel::setLocation, "Lieu",
            error = errors[Validators.FIELD_LOCATION], capitalization = KeyboardCapitalization.Sentences
        )
        DateAndTime(viewModel, errors[Validators.FIELD_DATE])
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            EventlyTextField(
                capacity, viewModel::setCapacity, "Places",
                error = errors[Validators.FIELD_CAPACITY],
                keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f)
            )
            EventlyTextField(
                price, viewModel::setPrice, "Prix",
                error = errors[Validators.FIELD_PRICE], keyboardType = KeyboardType.Decimal,
                suffix = "MAD", imeAction = ImeAction.Done, modifier = Modifier.weight(1f)
            )
        }
        StatusPicker(status, viewModel::setStatus)
        Spacer(Modifier.height(8.dp))
        PrimaryButton(
            if (viewModel.isEditing) "Enregistrer les modifications" else "Créer l'événement",
            onClick = { viewModel.save(onSaved) },
            loading = loading
        )
        Spacer(Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryPicker(categories: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(Modifier.padding(top = 8.dp)) {
        Text("Catégorie", style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { option -> CategoryChip(option, option == selected) { onSelect(option) } }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatusPicker(selected: EventStatus, onSelect: (EventStatus) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Statut", style = MaterialTheme.typography.titleSmall)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            EventStatus.entries.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    shape = SegmentedButtonDefaults.itemShape(index, EventStatus.entries.size),
                    icon = {}
                ) { Text(option.label, maxLines = 1) }
            }
        }
    }
}

private enum class OpenPicker { DATE, TIME }

@Composable
private fun DateAndTime(viewModel: EventFormViewModel, error: String?) {
    val dateMillis by viewModel.dateMillis.collectAsState()
    var openPicker by rememberSaveable { mutableStateOf<OpenPicker?>(null) }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PickerField(
            value = DateFormats.toShortDate(dateMillis),
            label = "Date",
            icon = Icons.Default.CalendarMonth,
            onClick = { openPicker = OpenPicker.DATE },
            errorMessage = error,
            modifier = Modifier.weight(1.4f)
        )
        PickerField(
            value = DateFormats.toTime(dateMillis),
            label = "Heure",
            icon = Icons.Default.Schedule,
            onClick = { openPicker = OpenPicker.TIME },
            modifier = Modifier.weight(1f)
        )
    }
    when (openPicker) {
        OpenPicker.DATE -> EventDateDialog(dateMillis, viewModel::setDateMillis) { openPicker = null }
        OpenPicker.TIME -> EventTimeDialog(dateMillis, viewModel::setDateMillis) { openPicker = null }
        null -> Unit
    }
}
