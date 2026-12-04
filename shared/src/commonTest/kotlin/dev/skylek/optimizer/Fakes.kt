package dev.skylek.optimizer

import dev.skylek.optimizer.core.Result
import dev.skylek.optimizer.domain.model.Category
import dev.skylek.optimizer.domain.model.DomainError
import dev.skylek.optimizer.domain.model.MentalLoad
import dev.skylek.optimizer.domain.model.Round1Answer
import dev.skylek.optimizer.domain.model.TaskCard
import dev.skylek.optimizer.domain.repository.AnswerStore
import dev.skylek.optimizer.domain.repository.TaskCatalogue

fun card(id: String) = TaskCard(id, Category.CLEANING, "task_$id", 20, 4.0, MentalLoad.MEDIUM)

class FakeCatalogue(private val cards: List<TaskCard>) : TaskCatalogue {
    override suspend fun allCards(): Result<List<TaskCard>, DomainError> = Result.Success(cards)
}

class FakeAnswerStore(var failOnSave: Boolean = false) : AnswerStore {
    private val items = mutableListOf<Round1Answer>()

    override suspend fun save(answer: Round1Answer): Result<Unit, DomainError> =
        if (failOnSave) Result.Failure(DomainError.Storage("disk full"))
        else { items += answer; Result.Success(Unit) }

    override suspend fun removeLast(): Result<Round1Answer, DomainError> =
        if (items.isEmpty()) Result.Failure(DomainError.NothingToUndo)
        else Result.Success(items.removeAt(items.lastIndex))

    override suspend fun all(): Result<List<Round1Answer>, DomainError> = Result.Success(items.toList())
}
