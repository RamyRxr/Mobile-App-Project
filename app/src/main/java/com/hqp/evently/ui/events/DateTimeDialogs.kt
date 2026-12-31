package com.hqp.evently.ui.events

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import com.hqp.evently.util.EventDates

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDateDialog(currentMillis: Long, onSelected: (Long) -> Unit, onDismiss: () -> Unit) {
    val today = EventDates.toPickerMillis(System.currentTimeMillis())
    val state = rememberDatePickerState(
        initialSelectedDateMillis = EventDates.toPickerMillis(currentMillis),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis >= today
        }
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { onSelected(EventDates.withPickedDate(currentMillis, it)) }
                onDismiss()
            }) { Text("Valider") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    ) {
        DatePicker(state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventTimeDialog(currentMillis: Long, onSelected: (Long) -> Unit, onDismiss: () -> Unit) {
    val time = EventDates.timeOf(currentMillis)
    val state = rememberTimePickerState(initialHour = time.hour, initialMinute = time.minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Heure de début") },
        text = { TimePicker(state) },
        confirmButton = {
            TextButton(onClick = {
                onSelected(EventDates.withTime(currentMillis, state.hour, state.minute))
                onDismiss()
            }) { Text("Valider") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}
