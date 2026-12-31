package com.hqp.evently.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hqp.evently.EventlyApplication
import com.hqp.evently.MainActivity
import com.hqp.evently.data.db.DatabaseContract
import com.hqp.evently.data.db.DatabaseContract.DemoAccounts
import com.hqp.evently.data.model.BookingStatus
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Drives the real app on freshly seeded data, through the flows shown in the oral demo. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class EventlyFlowTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app = ApplicationProvider.getApplicationContext<EventlyApplication>()
    private val createButton = hasContentDescription("Nouvel événement")
    private var scenario: ActivityScenario<MainActivity>? = null

    @Before
    fun resetData() {
        app.container.dbHelper.close()
        app.deleteDatabase(DatabaseContract.DATABASE_NAME)
        app.container.userRepository.logout()
    }

    @After
    fun closeApp() {
        scenario?.close()
    }

    private fun launchAs(email: String, password: String) {
        app.container.userRepository.login(email, password).getOrThrow()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitFor(hasText("Bonjour", substring = true))
    }

    private fun launchAsClient() = launchAs(DemoAccounts.CLIENT_EMAIL, DemoAccounts.CLIENT_PASSWORD)
    private fun launchAsOrganizer() = launchAs(DemoAccounts.ORGANIZER_EMAIL, DemoAccounts.ORGANIZER_PASSWORD)

    private fun waitFor(matcher: SemanticsMatcher) = compose.waitUntilAtLeastOneExists(matcher, TIMEOUT_MS)

    private fun tap(text: String) {
        val matcher = hasText(text) and hasClickAction()
        waitFor(matcher)
        compose.onAllNodes(matcher).onFirst().performClick()
    }

    private fun confirmedBookingsOfClient(): Int {
        val client = checkNotNull(app.container.userRepository.currentUser())
        return app.container.bookingRepository.getBookingsForUser(client.id, BookingStatus.CONFIRMED).size
    }

    @Test
    fun demo_account_fills_the_form_and_signs_in() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
        tap("Client")
        tap("Se connecter")
        waitFor(hasText("Bonjour, Abdou"))
    }

    @Test
    fun wrong_password_is_reported_on_the_form() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
        waitFor(hasText("Se connecter"))
        tap("Se connecter")
        waitFor(hasText("Le mot de passe est obligatoire"))
    }

    @Test
    fun client_books_a_place_and_gets_a_ticket() {
        launchAsClient()
        tap("Explorer")
        waitFor(hasSetTextAction())
        compose.onNode(hasSetTextAction()).performTextInput("Jazz au")
        tap("Nuit Jazz au Théâtre")
        tap("Réserver")
        tap("Voir mon billet")
        waitFor(hasText("À présenter à l'entrée"))
        compose.onNode(hasContentDescription("Code QR", substring = true)).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun client_can_leave_an_event_moved_back_to_draft() {
        app.container.dbHelper.writableDatabase.execSQL("UPDATE events SET status = 'DRAFT'")
        launchAsClient()
        tap("Billets")
        waitFor(hasText("Événement suspendu"))
        tap("Annuler ma place")
        val before = confirmedBookingsOfClient()
        tap("Annuler la réservation")
        compose.waitUntil(TIMEOUT_MS) { confirmedBookingsOfClient() == before - 1 }
    }

    @Test
    fun client_cannot_create_events() {
        launchAsClient()
        tap("Explorer")
        waitFor(hasText("Trier et filtrer"))
        compose.onNode(createButton).assertDoesNotExist()
    }

    @Test
    fun organizer_reaches_the_form_and_picks_category_and_date() {
        launchAsOrganizer()
        tap("Explorer")
        waitFor(createButton)
        compose.onNode(createButton).assertIsDisplayed().performClick()
        tap("Concert")
        compose.onNode(hasText("Concert") and hasClickAction()).assertIsSelected()
        compose.onNode(hasContentDescription("Date, ", substring = true)).performScrollTo().performClick()
        waitFor(hasText("Valider"))
    }

    @Test
    fun messages_still_appear_after_the_activity_is_recreated() {
        launchAsClient()
        scenario?.recreate()
        waitFor(hasText("Bonjour, Abdou"))
        tap("Profil")
        waitFor(hasText("Se déconnecter"))
        compose.onNodeWithText("Se déconnecter").performScrollTo().performClick()
        waitFor(hasText("Vous êtes déconnecté"))
    }

    private companion object {
        const val TIMEOUT_MS = 8_000L
    }
}
