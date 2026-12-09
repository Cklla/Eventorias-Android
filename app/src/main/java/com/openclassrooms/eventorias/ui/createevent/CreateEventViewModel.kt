package com.openclassrooms.eventorias.ui.createevent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openclassrooms.eventorias.domain.geocoding.AddressGeocoder
import com.openclassrooms.eventorias.domain.imageupload.ImageCompressor
import com.openclassrooms.eventorias.domain.imageupload.ImageUploader
import com.openclassrooms.eventorias.domain.model.EventCategory
import com.openclassrooms.eventorias.domain.model.NewEvent
import com.openclassrooms.eventorias.domain.repository.AuthRepository
import com.openclassrooms.eventorias.domain.repository.EventRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CreateEventViewModel @Inject constructor(
    private val eventRepository: EventRepository,
    private val authRepository: AuthRepository,
    private val addressGeocoder: AddressGeocoder,
    private val imageCompressor: ImageCompressor,
    private val imageUploader: ImageUploader
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateEventUiState())
    val uiState: StateFlow<CreateEventUiState> = _uiState.asStateFlow()

    // Dernière photo envoyée : on ne la renvoie pas si l'utilisateur réessaie
    private var uploadedPhoto: UploadedPhoto? = null

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title.take(MAX_TITLE_LENGTH)) }
    }

    fun onDescriptionChange(description: String) {
        _uiState.update { it.copy(description = description.take(MAX_DESCRIPTION_LENGTH)) }
    }

    fun onCategorySelected(category: EventCategory) {
        _uiState.update { it.copy(category = category) }
    }

    fun onDateSelected(dateMillis: Long) {
        _uiState.update { it.copy(dateMillis = dateMillis) }
    }

    fun onTimeSelected(hour: Int, minute: Int) {
        _uiState.update { it.copy(hour = hour, minute = minute) }
    }

    fun onAddressChange(address: String) {
        _uiState.update { it.copy(address = address.take(MAX_ADDRESS_LENGTH)) }
    }

    fun onPhotoSelected(photoUri: String) {
        _uiState.update { it.copy(photoUri = photoUri) }
    }

    fun onErrorDismissed() {
        _uiState.update { it.copy(error = null) }
    }

    fun onValidateClick() {
        val form = _uiState.value
        if (form.isSaving) return

        if (form.invalidFields.isNotEmpty()) {
            _uiState.update { it.copy(showErrors = true) }
            return
        }
        viewModelScope.launch { createEvent(form) }
    }

    private suspend fun createEvent(form: CreateEventUiState) {
        // Ces champs ont déjà été vérifiés, mais le compilateur ne le sait pas
        val category = form.category ?: return
        val dateMillis = form.dateMillis ?: return
        val hour = form.hour ?: return
        val minute = form.minute ?: return
        val photoUri = form.photoUri ?: return

        _uiState.update { it.copy(isSaving = true, error = null) }

        val user = authRepository.currentUser.first() ?: return showError(CreateEventError.SAVE_FAILED)

        val geocodedAddress = addressGeocoder.findAddress(form.address.trim())
            ?: return showError(CreateEventError.ADDRESS_NOT_FOUND)

        var imageUrl = uploadedPhoto?.takeIf { it.uri == photoUri }?.url
        if (imageUrl == null) {
            val imageBytes = imageCompressor.compress(photoUri)
                ?: return showError(CreateEventError.PHOTO_UNREADABLE)
            imageUrl = imageUploader.upload(imageBytes)
                ?: return showError(CreateEventError.UPLOAD_FAILED)
            uploadedPhoto = UploadedPhoto(uri = photoUri, url = imageUrl)
        }

        val newEvent = NewEvent(
            title = form.title.trim(),
            description = form.description.trim(),
            category = category,
            dateTimeMillis = combineDateAndTime(dateMillis, hour, minute),
            address = geocodedAddress.fullAddress.take(MAX_ADDRESS_LENGTH),
            latitude = geocodedAddress.latitude,
            longitude = geocodedAddress.longitude,
            imageUrl = imageUrl,
            authorId = user.uid,
            authorName = (user.displayName?.takeIf { it.isNotBlank() } ?: user.email.orEmpty())
                .take(MAX_AUTHOR_NAME_LENGTH),
            authorPhotoUrl = user.photoUrl.orEmpty()
        )

        if (eventRepository.createEvent(newEvent).isSuccess) {
            _uiState.update { it.copy(isSaving = false, isCreated = true) }
        } else {
            showError(CreateEventError.SAVE_FAILED)
        }
    }

    private fun showError(error: CreateEventError) {
        _uiState.update { it.copy(isSaving = false, error = error) }
    }

    private data class UploadedPhoto(val uri: String, val url: String)

    private companion object {
        // Mêmes limites que les règles de sécurité Firestore
        const val MAX_TITLE_LENGTH = 100
        const val MAX_DESCRIPTION_LENGTH = 2000
        const val MAX_ADDRESS_LENGTH = 300
        const val MAX_AUTHOR_NAME_LENGTH = 100
    }
}
