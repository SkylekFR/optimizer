package dev.skylek.optimizer.domain.usecase

import dev.skylek.optimizer.core.Result
import dev.skylek.optimizer.core.flatMap
import dev.skylek.optimizer.core.map
import dev.skylek.optimizer.domain.model.DomainError
import dev.skylek.optimizer.domain.model.Round1Answer
import dev.skylek.optimizer.domain.model.TaskCard
import dev.skylek.optimizer.domain.repository.AnswerStore
import dev.skylek.optimizer.domain.repository.TaskCatalogue

const val ROUND1_MAX_CARDS = 30 // D-010: starting guess

/** Cards still to answer in round 1, in catalogue order, capped. */
class GetRound1Cards(
    private val catalogue: TaskCatalogue,
    private val answers: AnswerStore,
    private val maxCards: Int = ROUND1_MAX_CARDS,
) {
    suspend operator fun invoke(): Result<List<TaskCard>, DomainError> =
        catalogue.allCards().flatMap { cards ->
            answers.all().map { done ->
                val answered = done.map { it.taskId }.toSet()
                cards.take(maxCards).filterNot { it.id in answered }
            }
        }
}

/** Records one swipe. Rejects ids that are not in the catalogue. */
class AnswerRound1Card(
    private val catalogue: TaskCatalogue,
    private val answers: AnswerStore,
) {
    suspend operator fun invoke(taskId: String, isMine: Boolean): Result<Unit, DomainError> =
        catalogue.allCards().flatMap { cards ->
            if (cards.none { it.id == taskId }) Result.Failure(DomainError.UnknownTask(taskId))
            else answers.save(Round1Answer(taskId, isMine))
        }
}

/** Undo the last swipe and return it, so the card can come back on screen. */
class UndoLastRound1Answer(private val answers: AnswerStore) {
    suspend operator fun invoke(): Result<Round1Answer, DomainError> = answers.removeLast()
}
