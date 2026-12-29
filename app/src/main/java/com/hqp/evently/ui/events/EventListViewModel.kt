package com.hqp.evently.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hqp.evently.AppContainer
import com.hqp.evently.data.model.Event
import com.hqp.evently.data.model.EventFilter
import com.hqp.evently.data.model.EventSortBy
import com.hqp.evently.data.model.EventStatus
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
    private val user: User
) : ViewModel() {

    private val _filter = MutableStateFlow(EventFilter())
    val filter: StateFlow<EventFilter> = _filter.asStateFlow()
    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events.asStateFlow()
    private val _categories = MutableStateFlow<List<String>>(emptyList())
    val categories: StateFlow<List<String>> = _categories.asStateFlow()
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init { reload() }

    fun setQuery(query: String) {
        _filter.value = _filter.value.copy(query = query)
        reload()
    }

    fun setCategory(category: String?) {
        _filter.value = _filter.value.copy(category = category)
        reload()
    }

    fun setStatus(status: EventStatus?) {
        _filter.value = _filter.value.copy(status = status)
        reload()
    }

    fun setNextSevenDaysOnly(enabled: Boolean) {
        _filter.value = _filter.value.copy(
            dateFromMillis = if (enabled) container.eventRepository.startOfNextSevenDays() else null
        )
        reload()
    }

    fun setSortBy(sortBy: EventSortBy) {
        _filter.value = _filter.value.copy(sortBy = sortBy)
        reload()
    }

    fun toggleSortDirection() {
        _filter.value = _filter.value.copy(ascending = !_filter.value.ascending)
        reload()
    }

    fun clearFilters() {
        _filter.value = EventFilter()
        reload()
    }

    private var reloadJob: Job? = null

    fun reload() {
        reloadJob?.cancel()
        _isLoading.value = true
        reloadJob = viewModelScope.launch(Dispatchers.IO) {
            val filterSnapshot = _filter.value
            val result = container.eventRepository.getVisibleEvents(filterSnapshot, user)
            val cats = container.eventRepository.getCategories()
            withContext(Dispatchers.Main) {
                _events.value = result
                _categories.value = cats
                _isLoading.value = false
            }
        }
    }
}
