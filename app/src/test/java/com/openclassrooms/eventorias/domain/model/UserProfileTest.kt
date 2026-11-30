package com.openclassrooms.eventorias.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class UserProfileTest {

    @Test
    fun `full name joins first and last name`() {
        assertEquals("Christopher Evans", profile("Christopher", "Evans").fullName)
    }

    @Test
    fun `full name has no trailing space when there is no last name`() {
        assertEquals("Madonna", profile("Madonna", "").fullName)
    }

    private fun profile(firstName: String, lastName: String) = UserProfile(
        firstName = firstName,
        lastName = lastName,
        email = "",
        photoUrl = "",
        notificationsEnabled = false
    )
}
