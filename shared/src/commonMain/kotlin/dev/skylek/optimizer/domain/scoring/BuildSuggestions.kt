package dev.skylek.optimizer.domain.scoring

import dev.skylek.optimizer.core.Result
import dev.skylek.optimizer.domain.model.Category
import dev.skylek.optimizer.domain.model.DomainError
import kotlin.math.abs

/** Picks one lever per card and orders the result: dropped cards first, then score, then mental load. */
class BuildSuggestions(
    private val exceptions: Map<String, Map<Lever, LeverOverride>> = CardExceptions.all,
) {
    operator fun invoke(
        cards: List<ScoringInput>,
        context: UserContext,
    ): Result<List<Suggestion>, DomainError> {
        val seen = HashSet<String>()
        for (card in cards) {
            if (card.minutesPerOccurrence <= 0 || card.timesPerYear <= 0) {
                return Result.Failure(DomainError.InvalidEstimate(card.taskId))
            }
            if (!seen.add(card.taskId)) return Result.Failure(DomainError.DuplicateTask(card.taskId))
        }
        val suggestions = cards.mapNotNull { best(it, context) }
        val ordered = suggestions.sortedWith(
            Comparator { a, b ->
                when {
                    a.getOffPlate != b.getOffPlate -> if (a.getOffPlate) -1 else 1
                    abs(a.score - b.score) > EPSILON -> if (a.score > b.score) -1 else 1
                    else -> b.mentalLoad.ordinal.compareTo(a.mentalLoad.ordinal)
                }
            },
        )
        return Result.Success(ordered)
    }

    private fun best(card: ScoringInput, context: UserContext): Suggestion? {
        val hoursPerMonth = card.minutesPerOccurrence.toDouble() * card.timesPerYear / 12.0 / 60.0
        return card.offeredLevers
            .filter { allowed(it, card, context) }
            .map { build(card, it, hoursPerMonth) }
            // Highest score; on equal score prefer lower effort, then lever table order.
            .maxWithOrNull(
                Comparator { a, b ->
                    when {
                        abs(a.score - b.score) > EPSILON -> a.score.compareTo(b.score)
                        a.effort != b.effort -> b.effort.compareTo(a.effort)
                        else -> b.lever.ordinal.compareTo(a.lever.ordinal)
                    }
                },
            )
    }

    private fun resolved(card: ScoringInput, lever: Lever): Triple<Double, Int, CostKind> {
        val o = exceptions[card.taskId]?.get(lever)
        return Triple(o?.savingShare ?: lever.savingShare, o?.effort ?: lever.effort, o?.cost ?: lever.cost)
    }

    private fun allowed(lever: Lever, card: ScoringInput, context: UserContext): Boolean {
        if (lever == Lever.STOP && card.category == Category.HEALTH) return false
        if (lever == Lever.SHARE_AT_HOME && !context.sharedHome) return false
        val cost = resolved(card, lever).third
        if (cost == CostKind.PAID && !context.canSpendMoney) return false
        return true
    }

    private fun build(card: ScoringInput, lever: Lever, hoursPerMonth: Double): Suggestion {
        val (share, effort, cost) = resolved(card, lever)
        val saved = hoursPerMonth * share
        return Suggestion(
            taskId = card.taskId,
            lever = lever,
            hoursSavedPerMonth = saved,
            effort = effort,
            score = saved / effort,
            cost = cost,
            getOffPlate = card.status == CardStatus.DROPPED,
            mentalLoad = card.mentalLoad,
        )
    }

    private companion object {
        const val EPSILON = 1e-9
    }
}
