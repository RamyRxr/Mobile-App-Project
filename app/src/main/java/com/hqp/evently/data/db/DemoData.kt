package com.hqp.evently.data.db

import com.hqp.evently.data.db.DatabaseContract.DemoAccounts

/**
 * Sample content inserted when the database is created, so the app never opens empty.
 * Days are relative to that moment: the calendar always has something ahead and something behind.
 * People and addresses are fictional. Keep database/schema.sql in step with this file.
 */
internal object DemoData {
    data class DemoUser(
        val id: Long, val name: String, val email: String,
        val hash: String, val salt: String, val role: String, val joinedDaysAgo: Int
    )

    data class DemoEvent(
        val id: Long, val title: String, val description: String, val category: String, val location: String,
        val day: Int, val hour: Int, val minute: Int, val capacity: Int, val price: Double,
        val status: String, val organizerId: Long
    )

    data class DemoBooking(val eventId: Long, val userId: Long, val daysAgo: Int, val status: String = "CONFIRMED")

    /** Every event was published before the first booking was made. */
    const val EVENTS_CREATED_DAYS_AGO = 50

    private const val CLIENT_ID = 3L
    private const val BOOKING_SPREAD_DAYS = 10

    /** Extra organizers sign in with Organizer123! and extra clients with Client123!. */
    val USERS = listOf(
        DemoUser(1, "Rey", DemoAccounts.ADMIN_EMAIL, DemoAccounts.ADMIN_HASH, DemoAccounts.ADMIN_SALT, "ADMIN", 210),
        DemoUser(2, "Ramy", DemoAccounts.ORGANIZER_EMAIL, DemoAccounts.ORGANIZER_HASH, DemoAccounts.ORGANIZER_SALT, "ORGANIZER", 190),
        DemoUser(3, "Abdou", DemoAccounts.CLIENT_EMAIL, DemoAccounts.CLIENT_HASH, DemoAccounts.CLIENT_SALT, "CLIENT", 120),
        DemoUser(
            4, "Sofia Marchetti", "sofia.marchetti@example.com",
            "NmMeUnQ9VongAoXDz8stxzFQ2ckFcfsixfGN27mZJdY=", "c2FsdC1zb2ZpYS5tYXJjaGV0dGktZXZlbnRseQ==", "ORGANIZER", 180
        ),
        DemoUser(
            5, "Lucas Moreau", "lucas.moreau@example.com",
            "ofCRrKNvo1obHud+DwAgZ8V+t/XvKe7P0OC5HHrydeE=", "c2FsdC1sdWNhcy5tb3JlYXUtZXZlbnRseQ==", "ORGANIZER", 176
        ),
        DemoUser(
            6, "Amara Diallo", "amara.diallo@example.com",
            "HtRHN0eR/f68+ROnwWFPRbSgXauf0nUwrUi8OLH+VMM=", "c2FsdC1hbWFyYS5kaWFsbG8tZXZlbnRseQ==", "ORGANIZER", 172
        ),
        DemoUser(
            7, "Elena Petrova", "elena.petrova@example.com",
            "M1KbfepufeXftj+z1ad/GAHTaJVE/RMHR1QUuOK4VSY=", "c2FsdC1lbGVuYS5wZXRyb3ZhLWV2ZW50bHk=", "ORGANIZER", 168
        ),
        DemoUser(
            8, "Emma Laurent", "emma.laurent@example.com",
            "OetU0De8dSEwtPA1UMBazuufaDpBnWeSpj4rtTz2It8=", "c2FsdC1lbW1hLmxhdXJlbnQtZXZlbnRseQ==", "CLIENT", 164
        ),
        DemoUser(
            9, "Noah Fischer", "noah.fischer@example.com",
            "vm7UnzDQ3tbP3VwwIWPQh1nGtMG7SA4ek3egyskQCRk=", "c2FsdC1ub2FoLmZpc2NoZXItZXZlbnRseQ==", "CLIENT", 160
        ),
        DemoUser(
            10, "Olivia Bennett", "olivia.bennett@example.com",
            "03YfGR3lOXHbdGcYQimJbXoSPhLfctHP5ES0MDeKYAk=", "c2FsdC1vbGl2aWEuYmVubmV0dC1ldmVudGx5", "CLIENT", 156
        ),
        DemoUser(
            11, "Mateo García", "mateo.garcia@example.com",
            "qm6D5fyfMaW15poYoZOu9viuCPnxiXQGXMlel9dK6qI=", "c2FsdC1tYXRlby5nYXJjaWEtZXZlbnRseQ==", "CLIENT", 152
        ),
        DemoUser(
            12, "Yuki Tanaka", "yuki.tanaka@example.com",
            "9T8HnHF2dhxLafUXx+aoOeuChT+KRaXW2nzzYfJgHhI=", "c2FsdC15dWtpLnRhbmFrYS1ldmVudGx5", "CLIENT", 148
        ),
        DemoUser(
            13, "Chloé Dubois", "chloe.dubois@example.com",
            "zekTAac7bD0d9Mxs5InqCbQu+hbA92T0jQJHUTJPxrs=", "c2FsdC1jaGxvZS5kdWJvaXMtZXZlbnRseQ==", "CLIENT", 144
        ),
        DemoUser(
            14, "Liam O'Connor", "liam.oconnor@example.com",
            "bgkPtCtWAa3q4AkxmQOyp1bXhY7NGw5iL2IQ5LYgN1k=", "c2FsdC1saWFtLm9jb25ub3ItZXZlbnRseQ==", "CLIENT", 140
        ),
        DemoUser(
            15, "Fatou Ndiaye", "fatou.ndiaye@example.com",
            "bkoSAWzZ5rYoYuyvJkATEmMzVY0Tct9ou6dBh2EZv/k=", "c2FsdC1mYXRvdS5uZGlheWUtZXZlbnRseQ==", "CLIENT", 136
        ),
        DemoUser(
            16, "Hugo Lefèvre", "hugo.lefevre@example.com",
            "7Lbfwdn+8acxwZMM+1XciSwb8rYtzIpYh0/S85Shs3U=", "c2FsdC1odWdvLmxlZmV2cmUtZXZlbnRseQ==", "CLIENT", 132
        ),
        DemoUser(
            17, "Isabella Rossi", "isabella.rossi@example.com",
            "ARp2dB1jqYCgP7VEBopERgJBZGd2IlGC4qMWtvrexFY=", "c2FsdC1pc2FiZWxsYS5yb3NzaS1ldmVudGx5", "CLIENT", 128
        ),
        DemoUser(
            18, "Omar Haddad", "omar.haddad@example.com",
            "2d26ANQ6LpfOkrErbox427ppRX+VUD/EMHoSrD/EFks=", "c2FsdC1vbWFyLmhhZGRhZC1ldmVudGx5", "CLIENT", 124
        ),
        DemoUser(
            19, "Freja Nielsen", "freja.nielsen@example.com",
            "tWcGuLtWiSVObXUaoXmUhM2o9PSJgF6vREsUk+nn7xc=", "c2FsdC1mcmVqYS5uaWVsc2VuLWV2ZW50bHk=", "CLIENT", 120
        ),
        DemoUser(
            20, "Daniel Kim", "daniel.kim@example.com",
            "TvgDmjGj+vTGEZXJoy+WOL3WUr45h+1Yw3AhBjAkYYk=", "c2FsdC1kYW5pZWwua2ltLWV2ZW50bHk=", "CLIENT", 116
        ),
        DemoUser(
            21, "Camille Rousseau", "camille.rousseau@example.com",
            "VTi6xrH9qAG/WDNr8ZOAMKb6Rf4LohY22QQKoq9HjI0=", "c2FsdC1jYW1pbGxlLnJvdXNzZWF1LWV2ZW50bHk=", "CLIENT", 112
        ),
        DemoUser(
            22, "Aisha Rahman", "aisha.rahman@example.com",
            "7g4Ne25TdonSmKQGlbv2PxN3y80s99PydqfYpWwiP40=", "c2FsdC1haXNoYS5yYWhtYW4tZXZlbnRseQ==", "CLIENT", 108
        ),
        DemoUser(
            23, "Thomas Weber", "thomas.weber@example.com",
            "HwYqUZBlThMnNJ5Y07cJBYpJRPM7FFxSJVnu3G+R0Do=", "c2FsdC10aG9tYXMud2ViZXItZXZlbnRseQ==", "CLIENT", 104
        ),
        DemoUser(
            24, "Priya Sharma", "priya.sharma@example.com",
            "9nGSN1D2BiXyoOOPn0Zz4JVXjdkcdPm4V58pdnkVhAA=", "c2FsdC1wcml5YS5zaGFybWEtZXZlbnRseQ==", "CLIENT", 100
        ),
        DemoUser(
            25, "Gabriel Costa", "gabriel.costa@example.com",
            "SW9/j4BUm2jlUwhMwZQkTX7yxKkZs7kGmzbW2fPJy3o=", "c2FsdC1nYWJyaWVsLmNvc3RhLWV2ZW50bHk=", "CLIENT", 96
        ),
        DemoUser(
            26, "Nora Lindqvist", "nora.lindqvist@example.com",
            "S1vBfg5+3vz7+PPjFdlXEjVWpzi+a9D4eL0s0F3QQFg=", "c2FsdC1ub3JhLmxpbmRxdmlzdC1ldmVudGx5", "CLIENT", 92
        ),
        DemoUser(
            27, "Samuel Okafor", "samuel.okafor@example.com",
            "pIl1e44uj2YZljDWFVIvxPHxNl0c+8dMJmT1xZoW2GA=", "c2FsdC1zYW11ZWwub2thZm9yLWV2ZW50bHk=", "CLIENT", 88
        ),
        DemoUser(
            28, "Léa Martin", "lea.martin@example.com",
            "wI5SNoVBek4H1cVq2crYH2xlglSZqDxTi8kcFdOWLuI=", "c2FsdC1sZWEubWFydGluLWV2ZW50bHk=", "CLIENT", 84
        ),
        DemoUser(
            29, "Ivan Novak", "ivan.novak@example.com",
            "3Z0pDRQ8tzo91bo77KYDJHswU2hxyFo96xPSMZyLIfM=", "c2FsdC1pdmFuLm5vdmFrLWV2ZW50bHk=", "CLIENT", 80
        ),
        DemoUser(
            30, "Maya Cohen", "maya.cohen@example.com",
            "964N9T8tsPP76sT1gd4pPpY0SSqbyuojwXlPXmaiVxc=", "c2FsdC1tYXlhLmNvaGVuLWV2ZW50bHk=", "CLIENT", 76
        ),
        DemoUser(
            31, "Antoine Girard", "antoine.girard@example.com",
            "zuL3YpakCtvY/zoqHW3vVEtT3LrOJBbF2VgBBt6nGjc=", "c2FsdC1hbnRvaW5lLmdpcmFyZC1ldmVudGx5", "CLIENT", 72
        )
    )

    val EVENTS = listOf(
        DemoEvent(
            1, "Sommet Innovation & IA",
            "Conférence sur l'intelligence artificielle appliquée aux entreprises, avec des intervenants internationaux.",
            "Conférence", "Rabat — Palais des Congrès", 3, 9, 0, 120, 0.0, "PUBLISHED", 2
        ),
        DemoEvent(
            2, "Atelier Design d'Interfaces",
            "Session pratique sur les principes de design mobile, la typographie et les micro-interactions.",
            "Atelier", "Casablanca — Tech Hub", 7, 14, 0, 30, 150.0, "PUBLISHED", 2
        ),
        DemoEvent(
            3, "Nuit Jazz au Théâtre",
            "Concert acoustique avec le quartet Atlas et des invités surprises.",
            "Concert", "Marrakech — Théâtre Municipal", 12, 20, 0, 200, 220.0, "PUBLISHED", 2
        ),
        DemoEvent(
            4, "Marathon Urbain 10 km",
            "Course ouverte à tous les niveaux avec parcours dans le centre-ville et retrait de dossard.",
            "Sport", "Tanger — Corniche", 18, 8, 30, 300, 50.0, "PUBLISHED", 1
        ),
        DemoEvent(
            5, "Exposition Art Contemporain",
            "Découverte d'œuvres d'artistes marocains et internationaux, avec visites guidées.",
            "Exposition", "Fès — Galerie Al Andalus", 25, 11, 0, 80, 40.0, "DRAFT", 2
        ),
        DemoEvent(
            6, "Dégustation Cuisine Méditerranéenne",
            "Soirée gastronomique animée par trois chefs et accords mets-vins.",
            "Gastronomie", "Agadir — Marina", 35, 19, 0, 60, 320.0, "CANCELLED", 1
        ),
        DemoEvent(
            7, "Yoga au Lever du Soleil",
            "Séance douce d'une heure face à la mer, accessible aux débutants. Tapis fournis sur place.",
            "Sport", "Agadir — Grande Plage", 1, 7, 0, 25, 0.0, "PUBLISHED", 4
        ),
        DemoEvent(
            8, "Masterclass Pâtisserie Française",
            "Apprenez à réussir éclairs, tartes et macarons avec un chef pâtissier. Chacun repart avec sa boîte.",
            "Gastronomie", "Casablanca — Atelier Sucré", 4, 15, 0, 12, 280.0, "PUBLISHED", 2
        ),
        DemoEvent(
            9, "Scène Ouverte Rock & Folk",
            "Cinq groupes amateurs se partagent la scène. Inscription des musiciens sur place dès 19 h.",
            "Concert", "Rabat — Café des Arts", 5, 20, 30, 90, 60.0, "PUBLISHED", 5
        ),
        DemoEvent(
            10, "Cybersécurité pour Tous",
            "Mots de passe, hameçonnage, vie privée : les bons réflexes expliqués simplement, avec démonstrations.",
            "Conférence", "Tanger — Médiathèque", 9, 18, 0, 70, 0.0, "PUBLISHED", 6
        ),
        DemoEvent(
            11, "Atelier Photo de Rue",
            "Balade photographique de trois heures dans la médina, suivie d'une sélection commentée des images.",
            "Atelier", "Marrakech — Place des Épices", 10, 9, 30, 15, 120.0, "PUBLISHED", 2
        ),
        DemoEvent(
            12, "Lumières du Désert",
            "Soixante tirages grand format consacrés aux paysages sahariens, en présence de la photographe.",
            "Exposition", "Ouarzazate — Musée du Cinéma", 14, 10, 0, 100, 30.0, "PUBLISHED", 7
        ),
        DemoEvent(
            13, "Tournoi de Padel en Double",
            "Phase de poules le matin, finales l'après-midi. Raquettes disponibles à la location.",
            "Sport", "Casablanca — Padel Club Anfa", 16, 9, 0, 32, 100.0, "PUBLISHED", 5
        ),
        DemoEvent(
            14, "Festival Électro sur la Plage",
            "Huit DJ, deux scènes et des food trucks jusqu'au bout de la nuit.",
            "Concert", "Essaouira — Plage de la Kasbah", 21, 18, 0, 500, 350.0, "PUBLISHED", 4
        ),
        DemoEvent(
            15, "Marché des Saveurs du Monde",
            "Trente stands, des démonstrations de cuisine et un coin enfants. Entrée libre sur inscription.",
            "Gastronomie", "Rabat — Jardin d'Essais", 23, 11, 0, 250, 0.0, "PUBLISHED", 6
        ),
        DemoEvent(
            16, "Initiation à la Poterie",
            "Façonnez votre premier bol au tour. L'émaillage et la cuisson sont compris dans le tarif.",
            "Atelier", "Safi — Colline des Potiers", 28, 14, 30, 10, 190.0, "PUBLISHED", 7
        ),
        DemoEvent(
            17, "Forum Emploi & Startups",
            "Rencontrez quarante entreprises qui recrutent, avec relecture de CV et entretiens express.",
            "Conférence", "Casablanca — Parc des Expositions", 30, 9, 0, 400, 0.0, "PUBLISHED", 2
        ),
        DemoEvent(
            18, "Ciné-Concert Symphonique",
            "Un orchestre de soixante musiciens rejoue en direct les grandes musiques de films.",
            "Concert", "Rabat — Théâtre Mohammed V", 40, 20, 0, 350, 260.0, "PUBLISHED", 5
        ),
        DemoEvent(
            19, "Jeux Vidéo Rétro",
            "Quarante ans de consoles à voir et à essayer, avec un tournoi de bornes d'arcade.",
            "Exposition", "Fès — Espace Batha", 44, 10, 30, 150, 45.0, "PUBLISHED", 4
        ),
        DemoEvent(
            20, "Hackathon Mobile 24 h",
            "Par équipes de quatre, imaginez et présentez une application utile en vingt-quatre heures.",
            "Conférence", "Casablanca — Tech Hub", -6, 9, 0, 60, 0.0, "PUBLISHED", 2
        ),
        DemoEvent(
            21, "Fusion Gnawa Live",
            "Une rencontre entre maîtres gnawas et musiciens de jazz pour une soirée unique.",
            "Concert", "Essaouira — Scène Moulay Hassan", -15, 21, 0, 180, 130.0, "PUBLISHED", 4
        ),
        DemoEvent(
            22, "Brunch Solidaire",
            "Un brunch à partager dont tous les bénéfices sont reversés à une association locale.",
            "Gastronomie", "Rabat — Villa des Oudayas", -30, 11, 0, 40, 90.0, "PUBLISHED", 6
        ),
        DemoEvent(
            23, "Créer son Premier Podcast",
            "Écriture, prise de son et montage : enregistrez votre épisode pilote dans la journée.",
            "Atelier", "Rabat — Studio Onde", 33, 10, 0, 12, 170.0, "DRAFT", 2
        ),
        DemoEvent(
            24, "Course de Nuit 5 km",
            "Parcours éclairé à la lampe frontale à travers la palmeraie, annulé pour cause de travaux.",
            "Sport", "Marrakech — Palmeraie", 11, 20, 0, 150, 70.0, "CANCELLED", 5
        )
    )

    /** The demo client has one booking of each kind: upcoming, past, called off and cancelled. */
    private val CLIENT_BOOKINGS = listOf(
        DemoBooking(1, CLIENT_ID, 12),
        DemoBooking(2, CLIENT_ID, 9),
        DemoBooking(14, CLIENT_ID, 4),
        DemoBooking(20, CLIENT_ID, 14),
        DemoBooking(24, CLIENT_ID, 8),
        DemoBooking(12, CLIENT_ID, 6, "CANCELLED")
    )

    /** Event id to the ids of the other clients coming. Event 8 is full on purpose. */
    private val ATTENDEES = linkedMapOf(
        1L to longArrayOf(8, 9, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 30, 31),
        2L to longArrayOf(8, 9, 10, 13, 14, 15, 18, 19, 20, 22, 23, 24, 25, 27, 28, 29, 30),
        3L to longArrayOf(8, 10, 11, 12, 13, 15, 16, 17, 18, 20, 21, 22, 23, 25, 26, 27, 29, 30, 31),
        4L to longArrayOf(8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 22, 23, 24, 25, 27, 28, 29, 30),
        6L to longArrayOf(8, 12, 17, 22, 26, 27, 31),
        7L to longArrayOf(9, 10, 11, 12, 14, 15, 16, 19, 20, 21, 24, 25, 26, 29, 30, 31),
        8L to longArrayOf(8, 12, 13, 16, 17, 18, 21, 22, 23, 26, 27, 31),
        9L to longArrayOf(9, 10, 11, 12, 14, 15, 16, 19, 20, 21, 23, 24, 25, 26, 28, 29, 30, 31),
        10L to longArrayOf(8, 11, 12, 13, 16, 17, 18, 21, 22, 26, 27, 30, 31),
        11L to longArrayOf(9, 10, 13, 14, 15, 18, 19, 20, 23, 24, 25, 28, 29),
        12L to longArrayOf(11, 12, 16, 20, 21, 25, 26, 30, 31),
        13L to longArrayOf(8, 9, 10, 11, 13, 14, 15, 16, 18, 19, 20, 21, 23, 24, 25, 26, 27, 28, 29, 30),
        14L to longArrayOf(8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 30, 31),
        15L to longArrayOf(8, 9, 10, 13, 14, 15, 17, 18, 19, 22, 23, 24, 27, 28, 29),
        16L to longArrayOf(10, 15, 20, 24, 25, 29),
        17L to longArrayOf(8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31),
        18L to longArrayOf(10, 11, 14, 15, 16, 19, 20, 24, 25, 29, 30),
        19L to longArrayOf(12, 17, 21, 26, 31),
        20L to longArrayOf(8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 19, 20, 21, 22, 24, 25, 26, 27, 28, 29, 30, 31),
        21L to longArrayOf(8, 9, 11, 12, 13, 14, 16, 17, 18, 19, 21, 22, 23, 24, 26, 27, 28, 29, 31),
        22L to longArrayOf(9, 10, 11, 14, 15, 16, 18, 19, 20, 21, 23, 24, 25, 26, 28, 29, 30),
        24L to longArrayOf(8, 9, 13, 14, 18, 19, 23, 24, 28)
    )

    val BOOKINGS: List<DemoBooking> = CLIENT_BOOKINGS + ATTENDEES.flatMap { (eventId, userIds) ->
        val daysSinceEvent = -EVENTS.first { it.id == eventId }.day.coerceAtMost(0)
        userIds.mapIndexed { index, userId ->
            DemoBooking(eventId, userId, daysSinceEvent + 1 + index % BOOKING_SPREAD_DAYS)
        }
    }
}
