package dev.skylek.optimizer.data

import dev.skylek.optimizer.core.Result
import dev.skylek.optimizer.domain.model.Category
import dev.skylek.optimizer.domain.model.DomainError
import dev.skylek.optimizer.domain.model.MentalLoad
import dev.skylek.optimizer.domain.model.TaskCard
import dev.skylek.optimizer.domain.repository.TaskCatalogue

private const val WEEKS_PER_MONTH = 52.0 / 12.0
private const val DAYS_PER_MONTH = 365.0 / 12.0
private const val MONTHS_PER_YEAR = 12.0

private fun perDay(): Double = DAYS_PER_MONTH
private fun perWeek(times: Double): Double = times * WEEKS_PER_MONTH
private fun perYear(times: Double): Double = times / MONTHS_PER_YEAR

/**
 * The 28 round 1 cards, in catalogue order. Names are resource keys (the key equals the id).
 * Minutes, frequency and mental load are product-owner assumptions, not validated data.
 */
class BundledTaskCatalogue : TaskCatalogue {
    override suspend fun allCards(): Result<List<TaskCard>, DomainError> = Result.Success(CARDS)

    private companion object {
        val CARDS: List<TaskCard> = listOf(
            TaskCard("task_vacuum", Category.CLEANING, "task_vacuum", 45, perWeek(1.0), MentalLoad.MEDIUM),
            TaskCard("task_bathroom", Category.CLEANING, "task_bathroom", 25, perWeek(1.0), MentalLoad.MEDIUM),
            TaskCard("task_kitchen", Category.CLEANING, "task_kitchen", 15, perWeek(3.0), MentalLoad.LIGHT),
            TaskCard("task_tidy_up", Category.CLEANING, "task_tidy_up", 15, perDay(), MentalLoad.MEDIUM),
            TaskCard("task_windows", Category.CLEANING, "task_windows", 60, perYear(4.0), MentalLoad.LIGHT),
            TaskCard("task_rubbish", Category.CLEANING, "task_rubbish", 5, perWeek(3.0), MentalLoad.LIGHT),
            TaskCard("task_decide_meals", Category.MEALS, "task_decide_meals", 10, perWeek(5.0), MentalLoad.HEAVY),
            TaskCard("task_cook_weekday", Category.MEALS, "task_cook_weekday", 30, perWeek(5.0), MentalLoad.MEDIUM),
            TaskCard("task_prepare_lunches", Category.MEALS, "task_prepare_lunches", 15, perWeek(3.0), MentalLoad.MEDIUM),
            TaskCard("task_dishes", Category.MEALS, "task_dishes", 10, perDay(), MentalLoad.LIGHT),
            TaskCard("task_wash_dry", Category.LAUNDRY, "task_wash_dry", 15, perWeek(2.0), MentalLoad.LIGHT),
            TaskCard("task_fold_put_away", Category.LAUNDRY, "task_fold_put_away", 20, perWeek(2.0), MentalLoad.LIGHT),
            TaskCard("task_iron", Category.LAUNDRY, "task_iron", 30, perWeek(0.5), MentalLoad.MEDIUM),
            TaskCard("task_bed_sheets", Category.LAUNDRY, "task_bed_sheets", 15, perWeek(0.5), MentalLoad.LIGHT),
            TaskCard("task_food_shopping", Category.SHOPPING, "task_food_shopping", 60, perWeek(1.0), MentalLoad.MEDIUM),
            TaskCard("task_topup_shopping", Category.SHOPPING, "task_topup_shopping", 15, perWeek(3.0), MentalLoad.MEDIUM),
            TaskCard("task_restock_supplies", Category.SHOPPING, "task_restock_supplies", 30, perYear(12.0), MentalLoad.LIGHT),
            TaskCard("task_gift", Category.SHOPPING, "task_gift", 45, perYear(12.0), MentalLoad.MEDIUM),
            TaskCard("task_pay_bills", Category.ADMIN, "task_pay_bills", 15, perYear(12.0), MentalLoad.LIGHT),
            TaskCard("task_insurance", Category.ADMIN, "task_insurance", 60, perYear(2.0), MentalLoad.HEAVY),
            TaskCard("task_energy_phone_internet", Category.ADMIN, "task_energy_phone_internet", 60, perYear(2.0), MentalLoad.HEAVY),
            TaskCard("task_mail_paperwork", Category.ADMIN, "task_mail_paperwork", 20, perWeek(1.0), MentalLoad.MEDIUM),
            TaskCard("task_taxes", Category.ADMIN, "task_taxes", 120, perYear(1.0), MentalLoad.HEAVY),
            TaskCard("task_appointments", Category.ADMIN, "task_appointments", 15, perYear(12.0), MentalLoad.MEDIUM),
            TaskCard("task_birthdays", Category.INVISIBLE, "task_birthdays", 15, perYear(12.0), MentalLoad.MEDIUM),
            TaskCard("task_christmas", Category.INVISIBLE, "task_christmas", 600, perYear(1.0), MentalLoad.HEAVY),
            TaskCard("task_holidays", Category.INVISIBLE, "task_holidays", 480, perYear(2.0), MentalLoad.HEAVY),
            TaskCard("task_health_appointments", Category.HEALTH, "task_health_appointments", 20, perYear(12.0), MentalLoad.HEAVY),
        )
    }
}
