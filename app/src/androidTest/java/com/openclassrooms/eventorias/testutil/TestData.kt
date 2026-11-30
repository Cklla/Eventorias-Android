package com.openclassrooms.eventorias.testutil

import com.openclassrooms.eventorias.domain.model.AuthUser
import com.openclassrooms.eventorias.domain.model.Event
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.domain.model.UserProfile

/** Données fixes utilisées par les tests d'interface. */
object TestData {

    val user = AuthUser(
        uid = "user-1",
        email = "stef@example.com",
        displayName = "Stef Test",
        photoUrl = null
    )

    val profile = UserProfile(
        firstName = "Stef",
        lastName = "Test",
        email = "stef@example.com",
        photoUrl = "",
        notificationsEnabled = false
    )

    val jazzNight = event(
        id = "1",
        title = "Jazz night",
        category = EventCategory.MUSIC,
        dateTimeMillis = 1_800_000_000_000,
        description = "Une soirée jazz en plein air.",
        address = "12 rue de la République, 69002 Lyon",
        participantIds = listOf("a", "b", "c")
    )

    val morningRun = event(
        id = "2",
        title = "Morning run",
        category = EventCategory.SPORT,
        dateTimeMillis = 1_801_000_000_000,
        description = "Course à pied au bord du fleuve.",
        address = "1 quai Saint-Antoine, 69002 Lyon"
    )

    val streetFood = event(
        id = "3",
        title = "Street food market",
        category = EventCategory.FOOD,
        dateTimeMillis = 1_802_000_000_000,
        description = "Marché de cuisine de rue.",
        address = "Place Bellecour, 69002 Lyon"
    )

    val allEvents = listOf(jazzNight, morningRun, streetFood)

    fun event(
        id: String,
        title: String,
        category: EventCategory,
        dateTimeMillis: Long,
        description: String,
        address: String,
        participantIds: List<String> = emptyList()
    ) = Event(
        id = id,
        title = title,
        description = description,
        category = category,
        dateTimeMillis = dateTimeMillis,
        address = address,
        latitude = 45.76,
        longitude = 4.83,
        imageUrl = "",
        authorId = "author-1",
        authorName = "Organizer",
        authorPhotoUrl = "",
        participantIds = participantIds
    )
}
