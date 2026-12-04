package dev.skylek.optimizer.scoring

import dev.skylek.optimizer.core.Result
import dev.skylek.optimizer.domain.model.Category
import dev.skylek.optimizer.domain.model.DomainError
import dev.skylek.optimizer.domain.scoring.BuildSuggestions
import dev.skylek.optimizer.domain.scoring.CardExceptions
import dev.skylek.optimizer.domain.scoring.CardStatus
import dev.skylek.optimizer.domain.scoring.CostKind
import dev.skylek.optimizer.domain.scoring.Lever
import dev.skylek.optimizer.domain.scoring.MentalLoad
import dev.skylek.optimizer.domain.scoring.ScoringInput
import dev.skylek.optimizer.domain.scoring.Suggestion
import dev.skylek.optimizer.domain.scoring.UserContext
import kotlin.math.round
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class BuildSuggestionsTest {
    private val rich = UserContext(canSpendMoney = true, sharedHome = true)
    private val poorAlone = UserContext(canSpendMoney = false, sharedHome = false)

    private fun input(
        id: String,
        category: Category = Category.CLEANING,
        status: CardStatus = CardStatus.KEPT,
        minutes: Int = 60,
        perYear: Int = 12,
        load: MentalLoad = MentalLoad.MEDIUM,
        levers: Set<Lever> = Lever.entries.toSet(),
    ) = ScoringInput(id, category, status, minutes, perYear, load, levers)

    private fun run(
        cards: List<ScoringInput>,
        ctx: UserContext = rich,
        useCase: BuildSuggestions = BuildSuggestions(emptyMap()),
    ): List<Suggestion> = (useCase(cards, ctx) as Result.Success).value

    private fun round1(x: Double) = round(x * 10.0) / 10.0

    // Inputs below are back-solved so the one-decimal figures match the page.
    @Test
    fun dishwasherExample() {
        val s = run(listOf(input("dishes", minutes = 10, perYear = 365, levers = setOf(Lever.EQUIP)))).single()
        assertEquals(5.1, round1(10.0 * 365 / 12 / 60))
        assertEquals(3.0, round1(s.hoursSavedPerMonth))
        assertEquals(1.5, round1(s.score))
        assertEquals(Lever.EQUIP, s.lever)
    }

    @Test
    fun batchCookingExample() {
        val s = run(listOf(input("batch", minutes = 64, perYear = 122, levers = setOf(Lever.GROUP)))).single()
        assertEquals(10.8, round1(64.0 * 122 / 12 / 60))
        assertEquals(3.3, round1(s.hoursSavedPerMonth))
        assertEquals(1.6, round1(s.score))
    }

    @Test
    fun billsExampleWithLeverDefaults() {
        val s = run(listOf(input("bills", minutes = 15, perYear = 12, levers = setOf(Lever.AUTOMATE)))).single()
        assertEquals(0.2, round1(s.hoursSavedPerMonth))
        assertEquals(2, s.effort)
        assertEquals(0.1, round1(s.score))
    }

    @Test
    fun billsExceptionMakesAutomateEffortOneAndFree() {
        val card = input(CardExceptions.PAY_BILLS, minutes = 15, perYear = 12, levers = setOf(Lever.AUTOMATE))
        val s = run(listOf(card), poorAlone, BuildSuggestions()).single()
        assertEquals(1, s.effort)
        assertEquals(CostKind.FREE, s.cost)
        assertEquals(0.2, round1(s.score))
    }

    @Test
    fun vacuumAutomateBecomesPaidAndIsHiddenWithoutMoney() {
        val card = input(CardExceptions.VACUUM_MOP, levers = setOf(Lever.AUTOMATE))
        assertEquals(CostKind.PAID, run(listOf(card), rich, BuildSuggestions()).single().cost)
        assertTrue(run(listOf(card), poorAlone, BuildSuggestions()).isEmpty())
    }

    @Test
    fun birthdaysAutomateShareIsThirtyPercentEffortOne() {
        val card = input(CardExceptions.BIRTHDAYS, minutes = 60, perYear = 12, levers = setOf(Lever.AUTOMATE))
        val s = run(listOf(card), rich, BuildSuggestions()).single()
        assertEquals(0.3, round1(s.hoursSavedPerMonth))
        assertEquals(1, s.effort)
    }

    @Test
    fun insuranceGroupHasEffortThreeAndWashDryEquipSavesThirtyPercent() {
        val ins = input(CardExceptions.INSURANCE, levers = setOf(Lever.GROUP))
        assertEquals(3, run(listOf(ins), rich, BuildSuggestions()).single().effort)
        val wash = input(CardExceptions.WASH_DRY_CLOTHES, minutes = 60, perYear = 12, levers = setOf(Lever.EQUIP))
        assertEquals(0.3, round1(run(listOf(wash), rich, BuildSuggestions()).single().hoursSavedPerMonth))
    }

    @Test
    fun stopIsNeverOfferedForHealth() {
        val health = input("health", category = Category.HEALTH, levers = setOf(Lever.STOP, Lever.REDUCE))
        assertEquals(Lever.REDUCE, run(listOf(health)).single().lever)
        val onlyStop = input("health2", category = Category.HEALTH, levers = setOf(Lever.STOP))
        assertTrue(run(listOf(onlyStop)).isEmpty())
    }

    @Test
    fun stopOnlyWhereCardListsIt() {
        val card = input("c", levers = setOf(Lever.GROUP))
        assertEquals(Lever.GROUP, run(listOf(card)).single().lever)
    }

    @Test
    fun shareAtHomeOnlyInSharedHome() {
        val card = input("c", levers = setOf(Lever.SHARE_AT_HOME))
        assertEquals(1, run(listOf(card), UserContext(canSpendMoney = true, sharedHome = true)).size)
        assertTrue(run(listOf(card), UserContext(canSpendMoney = true, sharedHome = false)).isEmpty())
    }

    @Test
    fun paidLeversHiddenWithoutMoney() {
        val card = input("c", levers = setOf(Lever.EQUIP, Lever.DELEGATE_TO_PAID_HELP, Lever.GROUP))
        assertEquals(Lever.GROUP, run(listOf(card), poorAlone).single().lever)
    }

    @Test
    fun oneLeverPerCardTheBestScoring() {
        val card = input("c", levers = setOf(Lever.REDUCE, Lever.AUTOMATE, Lever.GROUP))
        val result = run(listOf(card))
        assertEquals(1, result.size)
        assertEquals(Lever.REDUCE, result.single().lever) // 0.5/1 beats 0.8/2 and 0.3/2
    }

    @Test
    fun droppedCardsComeFirstEvenWithLowerScore() {
        val kept = input("kept", minutes = 600, perYear = 120, levers = setOf(Lever.STOP))
        val dropped = input("dropped", status = CardStatus.DROPPED, minutes = 1, perYear = 12, levers = setOf(Lever.STOP))
        assertEquals(listOf("dropped", "kept"), run(listOf(kept, dropped)).map { it.taskId })
    }

    @Test
    fun thenHighestScore() {
        val low = input("low", minutes = 10, levers = setOf(Lever.STOP))
        val high = input("high", minutes = 100, levers = setOf(Lever.STOP))
        assertEquals(listOf("high", "low"), run(listOf(low, high)).map { it.taskId })
    }

    @Test
    fun tiesBrokenByHeaviestMentalLoad() {
        val light = input("light", load = MentalLoad.LIGHT, levers = setOf(Lever.STOP))
        val heavy = input("heavy", load = MentalLoad.HEAVY, levers = setOf(Lever.STOP))
        val medium = input("medium", load = MentalLoad.MEDIUM, levers = setOf(Lever.STOP))
        assertEquals(listOf("heavy", "medium", "light"), run(listOf(light, medium, heavy)).map { it.taskId })
    }

    @Test
    fun invalidEstimateAndDuplicateAreRejected() {
        val bad = BuildSuggestions()(listOf(input("x", minutes = 0)), rich)
        assertEquals(DomainError.InvalidEstimate("x"), assertIs<Result.Failure<DomainError>>(bad).error)
        val dup = BuildSuggestions()(listOf(input("y"), input("y")), rich)
        assertEquals(DomainError.DuplicateTask("y"), assertIs<Result.Failure<DomainError>>(dup).error)
    }
}
