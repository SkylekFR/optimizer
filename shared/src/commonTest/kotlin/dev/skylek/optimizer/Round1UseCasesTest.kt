package dev.skylek.optimizer

import dev.skylek.optimizer.core.Result
import dev.skylek.optimizer.domain.model.DomainError
import dev.skylek.optimizer.domain.model.Round1Answer
import dev.skylek.optimizer.domain.usecase.AnswerRound1Card
import dev.skylek.optimizer.domain.usecase.GetRound1Cards
import dev.skylek.optimizer.domain.usecase.UndoLastRound1Answer
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class Round1UseCasesTest {
    private val catalogue = FakeCatalogue(listOf(card("a"), card("b"), card("c")))

    @Test
    fun cardsAreCappedAtMax() = runTest {
        val get = GetRound1Cards(catalogue, FakeAnswerStore(), maxCards = 2)
        val result = get() as Result.Success
        assertEquals(listOf("a", "b"), result.value.map { it.id })
    }

    @Test
    fun answeredCardsDisappear() = runTest {
        val store = FakeAnswerStore()
        AnswerRound1Card(catalogue, store)("a", isMine = true)
        val result = GetRound1Cards(catalogue, store)() as Result.Success
        assertEquals(listOf("b", "c"), result.value.map { it.id })
    }

    @Test
    fun unknownTaskIsRejected() = runTest {
        val result = AnswerRound1Card(catalogue, FakeAnswerStore())("zzz", isMine = false)
        assertEquals(Result.Failure(DomainError.UnknownTask("zzz")), result)
    }

    @Test
    fun storageFailureIsReturnedNotThrown() = runTest {
        val result = AnswerRound1Card(catalogue, FakeAnswerStore(failOnSave = true))("a", true)
        assertIs<Result.Failure<DomainError>>(result)
    }

    @Test
    fun undoReturnsLastAnswerAndBringsCardBack() = runTest {
        val store = FakeAnswerStore()
        AnswerRound1Card(catalogue, store)("a", true)
        AnswerRound1Card(catalogue, store)("b", false)
        val undone = UndoLastRound1Answer(store)()
        assertEquals(Result.Success(Round1Answer("b", false)), undone)
        val remaining = GetRound1Cards(catalogue, store)() as Result.Success
        assertEquals(listOf("b", "c"), remaining.value.map { it.id })
    }

    @Test
    fun undoWithNothingFails() = runTest {
        assertEquals(Result.Failure(DomainError.NothingToUndo), UndoLastRound1Answer(FakeAnswerStore())())
    }
}
