package com.hqp.evently.ui.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hqp.evently.AppContainer
import com.hqp.evently.data.db.DatabaseContract
import com.hqp.evently.data.model.EventInput
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.data.model.User
import com.hqp.evently.data.model.canOrganize
import com.hqp.evently.ui.MessageBus
import com.hqp.evently.util.DateFormats
import com.hqp.evently.util.Validators
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class EventFormViewModel(
    private val container: AppContainer,
    private val user: User,
    private val messageBus: MessageBus,
    private val eventId: Long?
) : ViewModel() {

    val categories: List<String> = DatabaseContract.CATEGORIES

    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()
    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()
    private val _category = MutableStateFlow(categories.first())
    val category: StateFlow<String> = _category.asStateFlow()
    private val _location = MutableStateFlow("")
    val location: StateFlow<String> = _location.asStateFlow()
    private val _dateMillis = MutableStateFlow(defaultDateMillis())
    val dateMillis: StateFlow<Long> = _dateMillis.asStateFlow()

    /** Date stored in the database, so a past event can be corrected without moving it. */
    private var savedDateMillis: Long? = null
    private val _capacity = MutableStateFlow("50")
    val capacity: StateFlow<String> = _capacity.asStateFlow()
    private val _price = MutableStateFlow("0")
    val price: StateFlow<String> = _price.asStateFlow()
    private val _status = MutableStateFlow(EventStatus.PUBLISHED)
    val status: StateFlow<EventStatus> = _status.asStateFlow()
    private val _errors = MutableStateFlow(emptyMap<String, String>())
    val errors: StateFlow<Map<String, String>> = _errors.asStateFlow()
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    private val _loadState = MutableStateFlow(if (eventId == null) LoadState.READY else LoadState.LOADING)
    val loadState: StateFlow<LoadState> = _loadState.asStateFlow()

    val isEditing: Boolean get() = eventId != null
    val posterSeed: Long get() = eventId ?: 0L

    init {
        if (eventId != null) load(eventId)
    }

    private fun load(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val event = container.eventRepository.getById(id, user)
            withContext(Dispatchers.Main) {
                if (event == null) {
                    _loadState.value = LoadState.NOT_FOUND
                } else {
                    _title.value = event.title
                    _description.value = event.description
                    _category.value = event.category
                    _location.value = event.location
                    _dateMillis.value = event.eventDateMillis
                    savedDateMillis = event.eventDateMillis
                    _capacity.value = event.capacity.toString()
                    _price.value = event.price.toString().removeSuffix(".0")
                    _status.value = event.status
                    _loadState.value = LoadState.READY
                }
            }
        }
    }

    fun setTitle(v: String) { _title.value = v; clearError(Validators.FIELD_TITLE) }
    fun setDescription(v: String) { _description.value = v; clearError(Validators.FIELD_DESCRIPTION) }
    fun setCategory(v: String) { _category.value = v; clearError(Validators.FIELD_CATEGORY) }
    fun setLocation(v: String) { _location.value = v; clearError(Validators.FIELD_LOCATION) }
    fun setCapacity(v: String) { _capacity.value = v; clearError(Validators.FIELD_CAPACITY) }
    fun setPrice(v: String) { _price.value = v; clearError(Validators.FIELD_PRICE) }
    fun setStatus(v: EventStatus) { _status.value = v }
    fun setDateMillis(millis: Long) {
        _dateMillis.value = millis
        clearError(Validators.FIELD_DATE)
    }

    private fun clearError(key: String) {
        _errors.value = _errors.value - key
    }

    fun save(onSaved: () -> Unit) {
        if (!user.role.canOrganize) {
            messageBus.send("Action réservée aux organisateurs")
            return
        }
        val validation = Validators.validateEvent(
            title = _title.value,
            description = _description.value,
            category = _category.value,
            location = _location.value,
            dateText = DateFormats.toInputText(_dateMillis.value),
            capacityText = _capacity.value,
            priceText = _price.value,
            nowMillis = if (_dateMillis.value == savedDateMillis) 0L else System.currentTimeMillis()
        )
        val date = validation.dateMillis
        val places = validation.capacity
        val amount = validation.price
        if (!validation.isValid || date == null || places == null || amount == null) {
            _errors.value = validation.errors
            messageBus.send("Veuillez corriger les champs invalides")
            return
        }
        val input = EventInput(
            title = _title.value,
            description = _description.value,
            category = _category.value,
            location = _location.value,
            eventDateMillis = date,
            capacity = places,
            price = amount,
            status = _status.value
        )
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val result = if (eventId == null) {
                container.eventRepository.create(input, user)
            } else {
                container.eventRepository.update(eventId, input, user)
            }
            withContext(Dispatchers.Main) {
                _isLoading.value = false
                result.fold(
                    onSuccess = {
                        messageBus.send(if (eventId == null) "Événement créé avec succès" else "Événement mis à jour")
                        onSaved()
                    },
                    onFailure = { messageBus.send(it.message ?: "Enregistrement impossible") }
                )
            }
        }
    }

    private fun defaultDateMillis(): Long = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, 7)
        set(Calendar.HOUR_OF_DAY, 18)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    enum class LoadState { LOADING, READY, NOT_FOUND }
}
