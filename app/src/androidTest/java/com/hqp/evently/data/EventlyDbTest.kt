package com.hqp.evently.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hqp.evently.AppContainer
import com.hqp.evently.data.db.DatabaseContract
import com.hqp.evently.data.db.DatabaseContract.DemoAccounts
import com.hqp.evently.data.model.BookingStatus
import com.hqp.evently.data.model.DateRange
import com.hqp.evently.data.model.EventFilter
import com.hqp.evently.data.model.EventInput
import com.hqp.evently.data.model.EventSortBy
import com.hqp.evently.data.model.EventStatus
import com.hqp.evently.data.model.Role
import com.hqp.evently.util.DateFormats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar

@RunWith(AndroidJUnit4::class)
class EventlyDbTest {
    private lateinit var container: AppContainer

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        context.deleteDatabase("evently.db")
        container = AppContainer(context)
    }

    private fun login(email: String, password: String) =
        container.userRepository.login(email, password).getOrThrow()

    private fun futureDateText(daysAhead: Int = 10): String =
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, daysAhead)
            set(Calendar.HOUR_OF_DAY, 18)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.let { DateFormats.toInputText(it.timeInMillis) }

    private fun sampleInput(
        title: String = "Atelier Test",
        category: String = "Atelier",
        capacity: Int = 10,
        price: Double = 25.0,
        status: EventStatus = EventStatus.PUBLISHED
    ): EventInput {
        val dateMillis = com.hqp.evently.util.Validators.parseEventDateTime(futureDateText())!!
        return EventInput(title, "Une description suffisamment longue pour être valide.", category,
            "Rabat", dateMillis, capacity, price, status)
    }

    @Test
    fun seeds_demo_accounts_and_authenticates() {
        val admin = login(DemoAccounts.ADMIN_EMAIL, DemoAccounts.ADMIN_PASSWORD)
        assertEquals(Role.ADMIN, admin.role)
        assertEquals(admin.id, container.userRepository.currentUser()?.id)
        assertTrue(container.userRepository.login(DemoAccounts.ADMIN_EMAIL, "WrongPass1!").isFailure)
        container.userRepository.logout()
        assertNull(container.userRepository.currentUser())
    }

    @Test
    fun seeds_a_lively_and_consistent_catalogue() {
        val client = login(DemoAccounts.CLIENT_EMAIL, DemoAccounts.CLIENT_PASSWORD)
        fun events(range: DateRange) = container.eventRepository.getVisibleEvents(EventFilter(dateRange = range), client)
        val upcoming = events(DateRange.UPCOMING)

        assertEquals(DatabaseContract.CATEGORIES.toSet(), upcoming.map { it.category }.toSet())
        assertTrue(events(DateRange.PAST).isNotEmpty())
        assertTrue(events(DateRange.ALL).all { it.confirmedBookings <= it.capacity })
        val full = upcoming.first { it.confirmedBookings == it.capacity }
        assertTrue(container.bookingRepository.book(full.id, client).isFailure)
        login("emma.laurent@example.com", DemoAccounts.CLIENT_PASSWORD)
        login("sofia.marchetti@example.com", DemoAccounts.ORGANIZER_PASSWORD)
    }

    @Test
    fun lists_upcoming_bookings_before_past_ones() {
        val client = login(DemoAccounts.CLIENT_EMAIL, DemoAccounts.CLIENT_PASSWORD)

        val isPast = container.bookingRepository.getBookingsForUser(client.id).map { it.isPast() }

        assertTrue(true in isPast && false in isPast)
        assertEquals(isPast.sorted(), isPast)
    }

    @Test
    fun registers_updates_profile_and_changes_password() {
        val registered = container.userRepository.register(
            "Karim Bennani", "karim@example.com", "+212 600 111 222", "Karim123!", Role.CLIENT
        ).getOrThrow()
        assertEquals(Role.CLIENT, registered.role)
        assertTrue(container.userRepository.register(
            "Karim 2", "KARIM@example.com", "", "Karim123!", Role.CLIENT
        ).isFailure)
        assertTrue(container.userRepository.register(
            "Fake Admin", "admin2@example.com", "", "Admin123!", Role.ADMIN
        ).isFailure)

        login("karim@example.com", "Karim123!")
        val updated = container.userRepository.updateProfile(
            registered.id, "Karim Bennani", "karim@example.com", "+212 600 999 888"
        ).getOrThrow()
        assertEquals("+212 600 999 888", updated.phone)

        assertTrue(container.userRepository.changePassword(registered.id, "WrongPass1!", "NewPass123!").isFailure)
        assertTrue(container.userRepository.changePassword(registered.id, "Karim123!", "NewPass123!").isSuccess)
        container.userRepository.logout()
        assertTrue(container.userRepository.login("karim@example.com", "Karim123!").isFailure)
        login("karim@example.com", "NewPass123!")

        assertTrue(container.userRepository.deleteAccount(registered.id).isSuccess)
        assertNull(container.userRepository.currentUser())
    }

    @Test
    fun performs_event_crud_search_filter_and_sort() {
        val organizer = login(DemoAccounts.ORGANIZER_EMAIL, DemoAccounts.ORGANIZER_PASSWORD)
        val created = container.eventRepository.create(sampleInput("Workshop Kotlin", "Atelier", 15, 999.0), organizer)
            .getOrThrow()

        val byKeyword = container.eventRepository.getVisibleEvents(EventFilter(query = "Kotlin"), organizer)
        assertEquals(listOf(created.id), byKeyword.map { it.id })
        val byCategory = container.eventRepository.getVisibleEvents(EventFilter(category = "Atelier"), organizer)
        assertTrue(byCategory.any { it.id == created.id })
        val sorted = container.eventRepository.getVisibleEvents(
            EventFilter(sortBy = EventSortBy.PRICE, ascending = false), organizer
        )
        assertEquals(sorted.first().id, created.id)
        assertTrue(sorted.zipWithNext().all { (a, b) -> a.price >= b.price })

        val updated = container.eventRepository.update(
            created.id, sampleInput("Workshop Kotlin Avancé", "Atelier", 20, 120.0), organizer
        ).getOrThrow()
        assertEquals("Workshop Kotlin Avancé", updated.title)
        assertEquals(20, updated.capacity)

        assertTrue(container.eventRepository.delete(created.id, organizer).isSuccess)
        assertNull(container.eventRepository.getById(created.id, organizer))
    }

    @Test
    fun books_cancels_and_rebooks_with_capacity_control() {
        val client = login(DemoAccounts.CLIENT_EMAIL, DemoAccounts.CLIENT_PASSWORD)
        val organizer = login(DemoAccounts.ORGANIZER_EMAIL, DemoAccounts.ORGANIZER_PASSWORD)
        val event = container.eventRepository.create(sampleInput("Petit Atelier", "Atelier", capacity = 1), organizer)
            .getOrThrow()

        val booking = container.bookingRepository.book(event.id, client).getOrThrow()
        assertEquals(BookingStatus.CONFIRMED, booking.status)
        assertTrue(container.bookingRepository.book(event.id, client).isFailure)

        val secondUser = container.userRepository.register(
            "Omar Said", "omar@example.com", "", "Omar1234!", Role.CLIENT
        ).getOrThrow()
        assertTrue(container.bookingRepository.book(event.id, secondUser).isFailure)
        assertEquals(1, container.eventRepository.getById(event.id, client)!!.confirmedBookings)

        assertTrue(container.bookingRepository.cancel(booking.id, client).isSuccess)
        assertEquals(0, container.eventRepository.getById(event.id, client)!!.confirmedBookings)
        assertTrue(container.bookingRepository.cancel(booking.id, client).isFailure)
        assertTrue(container.bookingRepository.book(event.id, secondUser).isSuccess)
    }

    @Test
    fun protects_booking_capacity_and_hides_unpublished_events_from_clients() {
        val client = login(DemoAccounts.CLIENT_EMAIL, DemoAccounts.CLIENT_PASSWORD)
        val organizer = login(DemoAccounts.ORGANIZER_EMAIL, DemoAccounts.ORGANIZER_PASSWORD)
        val event = container.eventRepository.create(sampleInput("Atelier Capacité", capacity = 3), organizer)
            .getOrThrow()
        val secondUser = container.userRepository.register(
            "Omar Said", "omar@example.com", "", "Omar1234!", Role.CLIENT
        ).getOrThrow()
        container.bookingRepository.book(event.id, client).getOrThrow()
        container.bookingRepository.book(event.id, secondUser).getOrThrow()

        assertTrue(container.eventRepository.update(event.id, sampleInput("Atelier Capacité", capacity = 1), organizer).isFailure)
        val cancelled = container.eventRepository.update(
            event.id, sampleInput("Atelier Capacité", capacity = 3, status = EventStatus.CANCELLED), organizer
        ).getOrThrow()
        assertEquals(EventStatus.CANCELLED, cancelled.status)
        assertNull(container.eventRepository.getById(event.id, client))
        assertNotNull(container.eventRepository.getById(event.id, organizer))
    }

    @Test
    fun allows_status_update_on_past_events_without_changing_date() {
        val organizer = login(DemoAccounts.ORGANIZER_EMAIL, DemoAccounts.ORGANIZER_PASSWORD)
        val pastDate = System.currentTimeMillis() - 86_400_000L
        val now = System.currentTimeMillis()
        container.dbHelper.writableDatabase.execSQL(
            "INSERT INTO events (title, description, category, location, event_date, capacity, price, status, " +
                "organizer_id, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            arrayOf("Événement passé", "Un événement déjà terminé pour le test.", "Atelier", "Rabat",
                pastDate, 10, 0.0, "PUBLISHED", organizer.id, now, now)
        )
        val id = container.dbHelper.writableDatabase.rawQuery("SELECT MAX(id) FROM events", null).use {
            it.moveToFirst(); it.getLong(0)
        }
        val existing = container.eventRepository.getById(id, organizer)!!
        val updated = container.eventRepository.update(
            id,
            existing.let {
                EventInput(it.title, it.description, it.category, it.location, it.eventDateMillis,
                    it.capacity, it.price, EventStatus.CANCELLED)
            },
            organizer
        ).getOrThrow()
        assertEquals(EventStatus.CANCELLED, updated.status)
    }

    @Test
    fun enforces_role_based_access() {
        val client = login(DemoAccounts.CLIENT_EMAIL, DemoAccounts.CLIENT_PASSWORD)
        val organizer = login(DemoAccounts.ORGANIZER_EMAIL, DemoAccounts.ORGANIZER_PASSWORD)
        val admin = login(DemoAccounts.ADMIN_EMAIL, DemoAccounts.ADMIN_PASSWORD)

        assertTrue(container.eventRepository.create(sampleInput(), client).isFailure)
        val event = container.eventRepository.create(sampleInput(), organizer).getOrThrow()
        assertTrue(container.eventRepository.update(event.id, sampleInput("Hijack"), client).isFailure)
        assertTrue(container.eventRepository.delete(event.id, client).isFailure)
        assertTrue(container.userRepository.updateUserRole(client.id, organizer.id, Role.ADMIN).isFailure)
        assertTrue(container.userRepository.updateUserRole(admin.id, client.id, Role.ORGANIZER).isSuccess)
        assertEquals(Role.ORGANIZER, container.userRepository.getById(client.id)?.role)
    }

    @Test
    fun filters_by_period_and_by_organizer() {
        val organizer = login(DemoAccounts.ORGANIZER_EMAIL, DemoAccounts.ORGANIZER_PASSWORD)
        val inTenDays = container.eventRepository.create(sampleInput("Dans dix jours"), organizer).getOrThrow()
        fun ids(filter: EventFilter) = container.eventRepository.getVisibleEvents(filter, organizer).map { it.id }

        assertTrue(inTenDays.id in ids(EventFilter(dateRange = DateRange.UPCOMING)))
        assertFalse(inTenDays.id in ids(EventFilter(dateRange = DateRange.NEXT_SEVEN_DAYS)))
        assertFalse(inTenDays.id in ids(EventFilter(dateRange = DateRange.PAST)))
        val mine = container.eventRepository.getVisibleEvents(EventFilter(organizerId = organizer.id), organizer)
        assertTrue(mine.isNotEmpty() && mine.all { it.organizerId == organizer.id })
    }

    @Test
    fun treats_like_wildcards_in_search_as_plain_text() {
        val organizer = login(DemoAccounts.ORGANIZER_EMAIL, DemoAccounts.ORGANIZER_PASSWORD)
        val discount = container.eventRepository.create(sampleInput("Offre 100% kotlin"), organizer).getOrThrow()

        val found = container.eventRepository.getVisibleEvents(EventFilter(query = "%"), organizer)
        assertEquals(listOf(discount.id), found.map { it.id })
        assertTrue(container.eventRepository.getVisibleEvents(EventFilter(query = "_"), organizer).isEmpty())
    }

    @Test
    fun opens_a_ticket_only_for_its_owner() {
        val organizer = login(DemoAccounts.ORGANIZER_EMAIL, DemoAccounts.ORGANIZER_PASSWORD)
        val client = login(DemoAccounts.CLIENT_EMAIL, DemoAccounts.CLIENT_PASSWORD)
        val event = container.eventRepository.create(sampleInput(price = 99.5), organizer).getOrThrow()
        val booking = container.bookingRepository.book(event.id, client).getOrThrow()

        val ticket = container.bookingRepository.getOwnBooking(booking.id, client.id)
        assertEquals(99.5, ticket!!.eventPrice, 0.0)
        assertTrue(ticket.hasValidTicket())
        assertNull(container.bookingRepository.getOwnBooking(booking.id, organizer.id))
    }
}
