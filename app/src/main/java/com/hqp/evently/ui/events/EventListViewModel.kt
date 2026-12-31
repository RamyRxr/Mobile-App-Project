package com.hqp.evently.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hqp.evently.AppContainer
import com.hqp.evently.data.model.DateRange
import com.hqp.evently.data.model.Event
import com.hqp.evently.data.model.EventFilter
import com.hqp.evently.data.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EventListViewModel(
    private val container: AppContainer,
    private val user: User,
    private val initialCategory: String? = null
) : ViewModel() {

    private val _filter = MutableStateFlow(DEFAULT_FILTER.copy(category = initialCategory))
    val filter: StateFlow<EventFilter> = _filter.asStateFlow()
    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events.asStateFlow()
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun setQuery(query: String) = updateFilter(_filter.value.copy(query = query))

    fun setCategory(category: String?) = updateFilter(_filter.value.copy(category = category))

    fun clearFilters() = updateFilter(DEFAULT_FILTER)

    fun updateFilter(filter: EventFilter) {
        _filter.value = filter
        reload()
    }

    /** How many choices made in the filter sheet differ from the default view. */
    fun sheetFilterCount(filter: EventFilter): Int = listOf(
        filter.dateRange != DEFAULT_FILTER.dateRange,
        filter.status != null,
        filter.organizerId != null,
        filter.sortBy != DEFAULT_FILTER.sortBy || filter.ascending != DEFAULT_FILTER.ascending
    ).count { it }

    private var reloadJob: Job? = null

    fun reload() {
        reloadJob?.cancel()
        reloadJob = viewModelScope.launch(Dispatchers.IO) {
            val filterSnapshot = _filter.value
            val result = container.eventRepository.getVisibleEvents(filterSnapshot, user)
            withContext(Dispatchers.Main) {
                _events.value = result
                _isLoading.value = false
            }
        }
    }

    private companion object {
        /** Past events stay reachable through the period filter but do not clutter the first view. */
        val DEFAULT_FILTER = EventFilter(dateRange = DateRange.UPCOMING)
    }
}
