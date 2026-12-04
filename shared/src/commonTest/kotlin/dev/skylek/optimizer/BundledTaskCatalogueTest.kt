package dev.skylek.optimizer

import dev.skylek.optimizer.core.Result
import dev.skylek.optimizer.data.BundledTaskCatalogue
import dev.skylek.optimizer.domain.model.Category
import dev.skylek.optimizer.domain.model.TaskCard
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BundledTaskCatalogueTest {
    private suspend fun cards(): List<TaskCard> =
        (BundledTaskCatalogue().allCards() as Result.Success).value

    @Test
    fun hasTwentyEightCards() = runTest {
        assertEquals(28, cards().size)
    }

    @Test
    fun countPerCategory() = runTest {
        val counts = cards().groupingBy { it.category }.eachCount()
        val expected = mapOf(
            Category.CLEANING to 6,
            Category.MEALS to 4,
            Category.LAUNDRY to 4,
            Category.SHOPPING to 4,
            Category.ADMIN to 6,
            Category.INVISIBLE to 3,
            Category.HEALTH to 1,
        )
        assertEquals(expected, counts)
    }

    @Test
    fun idsAreUnique() = runTest {
        val ids = cards().map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun minutesAndFrequencyArePositive() = runTest {
        cards().forEach {
            assertTrue(it.defaultMinutesPerOccurrence > 0, "minutes of ${it.id}")
            assertTrue(it.occurrencesPerMonth > 0.0, "frequency of ${it.id}")
        }
    }

    @Test
    fun nameKeysAreKeysNotSentences() = runTest {
        cards().forEach {
            assertTrue(it.nameKey.startsWith("task_") && !it.nameKey.contains(' '), it.nameKey)
        }
    }

    @Test
    fun orderIsPreserved() = runTest {
        val expected = listOf(
            "task_vacuum", "task_bathroom", "task_kitchen", "task_tidy_up", "task_windows", "task_rubbish",
            "task_decide_meals", "task_cook_weekday", "task_prepare_lunches", "task_dishes",
            "task_wash_dry", "task_fold_put_away", "task_iron", "task_bed_sheets",
            "task_food_shopping", "task_topup_shopping", "task_restock_supplies", "task_gift",
            "task_pay_bills", "task_insurance", "task_energy_phone_internet", "task_mail_paperwork",
            "task_taxes", "task_appointments",
            "task_birthdays", "task_christmas", "task_holidays",
            "task_health_appointments",
        )
        assertEquals(expected, cards().map { it.id })
    }
}
