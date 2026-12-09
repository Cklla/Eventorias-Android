package com.openclassrooms.eventorias.ui.createevent

import com.openclassrooms.eventorias.domain.model.AuthUser
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.domain.model.GeocodedAddress
import com.openclassrooms.eventorias.testutil.FakeAddressGeocoder
import com.openclassrooms.eventorias.testutil.FakeAuthRepository
import com.openclassrooms.eventorias.testutil.FakeEventRepository
import com.openclassrooms.eventorias.testutil.FakeImageCompressor
import com.openclassrooms.eventorias.testutil.FakeImageUploader
import com.openclassrooms.eventorias.testutil.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CreateEventViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val eventRepository = FakeEventRepository()
    private val authRepository = FakeAuthRepository(USER)
    private val geocoder = FakeAddressGeocoder()
    private val compressor = FakeImageCompressor()
    private val uploader = FakeImageUploader()

    // Créé seulement à la première utilisation, une fois la règle de test en place.
    private val viewModel by lazy {
        CreateEventViewModel(eventRepository, authRepository, geocoder, compressor, uploader)
    }

    // Remplit tout le formulaire avec des valeurs valides.
    private fun fillForm() {
        viewModel.onTitleChange("  Jazz night  ")
        viewModel.onDescriptionChange("Une soirée jazz.")
        viewModel.onCategorySelected(EventCategory.MUSIC)
        viewModel.onDateSelected(DATE_MILLIS)
        viewModel.onTimeSelected(20, 30)
        viewModel.onAddressChange("12 rue de la République, Lyon")
        viewModel.onPhotoSelected(PHOTO_URI)
    }

    @Test
    fun `shows no error before the user presses validate`() {
        assertTrue(viewModel.uiState.value.invalidFields.isNotEmpty())
        assertTrue(viewModel.uiState.value.visibleErrors.isEmpty())
    }

    @Test
    fun `validating an empty form shows every error and creates nothing`() {
        viewModel.onValidateClick()

        val state = viewModel.uiState.value
        assertEquals(CreateEventField.entries.toSet(), state.visibleErrors)
        assertFalse(state.isSaving)
        assertTrue(eventRepository.createdEvents.isEmpty())
    }

    @Test
    fun `a blank title is still invalid`() {
        fillForm()
        viewModel.onTitleChange("   ")

        viewModel.onValidateClick()

        assertEquals(setOf(CreateEventField.TITLE), viewModel.uiState.value.visibleErrors)
        assertTrue(eventRepository.createdEvents.isEmpty())
    }

    @Test
    fun `limits the text fields to the sizes allowed by the security rules`() {
        viewModel.onTitleChange("a".repeat(150))
        viewModel.onDescriptionChange("b".repeat(2500))
        viewModel.onAddressChange("c".repeat(400))

        val state = viewModel.uiState.value
        assertEquals(100, state.title.length)
        assertEquals(2000, state.description.length)
        assertEquals(300, state.address.length)
    }

    @Test
    fun `creates the event with the full geocoded address and the uploaded photo`() {
        fillForm()
        geocoder.result = GeocodedAddress(
            fullAddress = "12 Rue de la République, 69002 Lyon, France",
            latitude = 45.76,
            longitude = 4.83
        )
        uploader.result = "https://images.example.com/jazz.jpg"

        viewModel.onValidateClick()

        val state = viewModel.uiState.value
        assertTrue(state.isCreated)
        assertFalse(state.isSaving)
        assertNull(state.error)

        val event = eventRepository.createdEvents.single()
        assertEquals("Jazz night", event.title)
        assertEquals("Une soirée jazz.", event.description)
        assertEquals(EventCategory.MUSIC, event.category)
        assertEquals(combineDateAndTime(DATE_MILLIS, 20, 30), event.dateTimeMillis)
        assertEquals("12 rue de la République, Lyon", geocoder.lastAddress)
        assertEquals("12 Rue de la République, 69002 Lyon, France", event.address)
        assertEquals(45.76, event.latitude, 0.0)
        assertEquals(4.83, event.longitude, 0.0)
        assertEquals("https://images.example.com/jazz.jpg", event.imageUrl)
        assertEquals("u1", event.authorId)
        assertEquals("Stef", event.authorName)
        assertEquals("https://photos.example.com/stef.jpg", event.authorPhotoUrl)
    }

    @Test
    fun `uses the e-mail as author name when the account has no name`() {
        val noNameUser = AuthUser(uid = "u2", email = "stef@example.com", displayName = "  ", photoUrl = null)
        val model = CreateEventViewModel(
            eventRepository, FakeAuthRepository(noNameUser), geocoder, compressor, uploader
        )
        model.onTitleChange("Jazz night")
        model.onDescriptionChange("Une soirée jazz.")
        model.onCategorySelected(EventCategory.MUSIC)
        model.onDateSelected(DATE_MILLIS)
        model.onTimeSelected(20, 30)
        model.onAddressChange("Lyon")
        model.onPhotoSelected(PHOTO_URI)

        model.onValidateClick()

        val event = eventRepository.createdEvents.single()
        assertEquals("stef@example.com", event.authorName)
        assertEquals("", event.authorPhotoUrl)
    }

    @Test
    fun `stops with an error when the address is not found`() {
        fillForm()
        geocoder.result = null

        viewModel.onValidateClick()

        val state = viewModel.uiState.value
        assertEquals(CreateEventError.ADDRESS_NOT_FOUND, state.error)
        assertFalse(state.isSaving)
        assertEquals(0, compressor.callCount)
        assertEquals(0, uploader.callCount)
        assertTrue(eventRepository.createdEvents.isEmpty())
    }

    @Test
    fun `stops with an error when the photo cannot be read`() {
        fillForm()
        compressor.result = null

        viewModel.onValidateClick()

        assertEquals(CreateEventError.PHOTO_UNREADABLE, viewModel.uiState.value.error)
        assertEquals(0, uploader.callCount)
        assertTrue(eventRepository.createdEvents.isEmpty())
    }

    @Test
    fun `stops with an error when the photo upload fails`() {
        fillForm()
        uploader.result = null

        viewModel.onValidateClick()

        val state = viewModel.uiState.value
        assertEquals(CreateEventError.UPLOAD_FAILED, state.error)
        assertFalse(state.isSaving)
        assertTrue(eventRepository.createdEvents.isEmpty())
    }

    @Test
    fun `shows an error when the event cannot be saved`() {
        fillForm()
        eventRepository.createResult = Result.failure(IllegalStateException("boom"))

        viewModel.onValidateClick()

        val state = viewModel.uiState.value
        assertEquals(CreateEventError.SAVE_FAILED, state.error)
        assertFalse(state.isSaving)
        assertFalse(state.isCreated)
    }

    @Test
    fun `retrying after a save failure does not upload the photo again`() {
        fillForm()
        eventRepository.createResult = Result.failure(IllegalStateException("boom"))
        viewModel.onValidateClick()

        eventRepository.createResult = Result.success(Unit)
        viewModel.onValidateClick()

        assertTrue(viewModel.uiState.value.isCreated)
        assertEquals(1, compressor.callCount)
        assertEquals(1, uploader.callCount)
        assertEquals(2, eventRepository.createdEvents.size)
    }

    @Test
    fun `uploads again when the photo changed after a failure`() {
        fillForm()
        eventRepository.createResult = Result.failure(IllegalStateException("boom"))
        viewModel.onValidateClick()

        viewModel.onPhotoSelected("content://photos/2")
        eventRepository.createResult = Result.success(Unit)
        viewModel.onValidateClick()

        assertEquals(2, uploader.callCount)
        assertTrue(viewModel.uiState.value.isCreated)
    }

    @Test
    fun `dismissing the error clears it`() {
        fillForm()
        geocoder.result = null
        viewModel.onValidateClick()

        viewModel.onErrorDismissed()

        assertNull(viewModel.uiState.value.error)
    }

    private companion object {
        // 25 décembre 2026 à minuit UTC
        const val DATE_MILLIS = 1_798_156_800_000L
        const val PHOTO_URI = "content://photos/1"
        val USER = AuthUser(
            uid = "u1",
            email = "stef@example.com",
            displayName = "Stef",
            photoUrl = "https://photos.example.com/stef.jpg"
        )
    }
}
