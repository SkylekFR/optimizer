package dev.skylek.optimizer.domain.scoring

import dev.skylek.optimizer.domain.model.Category
import dev.skylek.optimizer.domain.model.MentalLoad

data class UserContext(val canSpendMoney: Boolean, val sharedHome: Boolean)

enum class CardStatus { DROPPED, KEPT }

/**
 * One card of the user with their estimate.
 * [offeredLevers] are the levers the catalogue lists on this card (default: all of them).
 */
data class ScoringInput(
    val taskId: String,
    val category: Category,
    val status: CardStatus,
    val minutesPerOccurrence: Int,
    val timesPerYear: Int,
    val mentalLoad: MentalLoad,
    val offeredLevers: Set<Lever> = Lever.entries.toSet(),
)

data class Suggestion(
    val taskId: String,
    val lever: Lever,
    val hoursSavedPerMonth: Double,
    val effort: Int,
    val score: Double,
    val cost: CostKind,
    val getOffPlate: Boolean,
    val mentalLoad: MentalLoad,
)
