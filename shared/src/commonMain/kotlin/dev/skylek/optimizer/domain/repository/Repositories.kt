package dev.skylek.optimizer.domain.repository

import dev.skylek.optimizer.core.Result
import dev.skylek.optimizer.domain.model.DomainError
import dev.skylek.optimizer.domain.model.Round1Answer
import dev.skylek.optimizer.domain.model.TaskCard

/** Read-only source of cards. Real implementation: bundled data, later SQLDelight. */
interface TaskCatalogue {
    suspend fun allCards(): Result<List<TaskCard>, DomainError>
}

/** Where answers live. Real implementation: SQLDelight, on the phone only. */
interface AnswerStore {
    suspend fun save(answer: Round1Answer): Result<Unit, DomainError>
    suspend fun removeLast(): Result<Round1Answer, DomainError>
    suspend fun all(): Result<List<Round1Answer>, DomainError>
}
