package dev.skylek.optimizer.domain.model

enum class Category { CLEANING, MEALS, LAUNDRY, SHOPPING, ADMIN, INVISIBLE, HEALTH, CUSTOM }

/** A card in the catalogue. [nameKey] points to a French string kept outside the code (D-020). */
data class TaskCard(
    val id: String,
    val category: Category,
    val nameKey: String,
    val defaultMinutesPerOccurrence: Int,
    val occurrencesPerMonth: Double,
)

/** Round 1: "Is this yours?" */
data class Round1Answer(val taskId: String, val isMine: Boolean)

sealed interface DomainError {
    data class UnknownTask(val taskId: String) : DomainError
    data object NothingToUndo : DomainError
    data class Storage(val message: String) : DomainError
    /** Minutes or yearly frequency of a card is zero or negative. */
    data class InvalidEstimate(val taskId: String) : DomainError
    data class DuplicateTask(val taskId: String) : DomainError
}
