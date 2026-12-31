package com.hqp.evently.ui.events

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hqp.evently.data.model.Booking
import com.hqp.evently.ui.components.Avatar

/** Names with their ticket reference, so the organizer can check people in at the door. */
@Composable
fun AttendeeList(attendees: List<Booking>) {
    Column(Modifier.background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)) {
        attendees.forEachIndexed { index, booking ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Avatar(booking.userName, size = 36.dp)
                Column {
                    Text(booking.userName, style = MaterialTheme.typography.titleSmall)
                    Text(
                        booking.reference,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
