package com.openclassrooms.eventorias.ui.createevent

import com.openclassrooms.eventorias.domain.model.EventCategory

/** Les champs du formulaire qui peuvent être signalés en erreur. */
enum class CreateEventField {
    TITLE,
    DESCRIPTION,
    CATEGORY,
    DATE,
    TIME,
    ADDRESS,
    PHOTO
}

/** Ce qui peut mal se passer quand on valide le formulaire. */
enum class CreateEventError {
    ADDRESS_NOT_FOUND,
    PHOTO_UNREADABLE,
    UPLOAD_FAILED,
    SAVE_FAILED
}

/**
 * État de l'écran de création d'un événement.
 * [dateMillis] est le jour choisi, [hour] et [minute] l'heure choisie.
 */
data class CreateEventUiState(
    val title: String = "",
    val description: String = "",
    val category: EventCategory? = null,
    val dateMillis: Long? = null,
    val hour: Int? = null,
    val minute: Int? = null,
    val address: String = "",
    val photoUri: String? = null,
    val showErrors: Boolean = false,
    val isSaving: Boolean = false,
    val error: CreateEventError? = null,
    val isCreated: Boolean = false
) {

    /** Champs vides ou incomplets. */
    val invalidFields: Set<CreateEventField>
        get() = buildSet {
            if (title.isBlank()) add(CreateEventField.TITLE)
            if (description.isBlank()) add(CreateEventField.DESCRIPTION)
            if (category == null) add(CreateEventField.CATEGORY)
            if (dateMillis == null) add(CreateEventField.DATE)
            if (hour == null || minute == null) add(CreateEventField.TIME)
            if (address.isBlank()) add(CreateEventField.ADDRESS)
            if (photoUri == null) add(CreateEventField.PHOTO)
        }

    /** Champs à signaler à l'utilisateur : aucun tant qu'il n'a pas cliqué sur « Validate ». */
    val visibleErrors: Set<CreateEventField>
        get() = if (showErrors) invalidFields else emptySet()
}
