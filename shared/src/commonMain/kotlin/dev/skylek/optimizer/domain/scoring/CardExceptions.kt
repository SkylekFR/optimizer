package dev.skylek.optimizer.domain.scoring

/** Replaces some lever defaults for one card. Null fields keep the lever default. */
data class LeverOverride(
    val savingShare: Double? = null,
    val effort: Int? = null,
    val cost: CostKind? = null,
)

/** Per-card exceptions from the scoring rules page, keyed by task id then lever. All are assumptions. */
object CardExceptions {
    const val PAY_BILLS = "task_pay_bills"
    const val VACUUM_MOP = "task_vacuum_mop"
    const val BIRTHDAYS = "task_birthdays"
    const val INSURANCE = "task_manage_insurance"
    const val CONTRACTS = "task_manage_energy_phone_internet"
    const val WASH_DRY_CLOTHES = "task_wash_dry_clothes"

    val all: Map<String, Map<Lever, LeverOverride>> = mapOf(
        PAY_BILLS to mapOf(Lever.AUTOMATE to LeverOverride(effort = 1, cost = CostKind.FREE)),
        VACUUM_MOP to mapOf(Lever.AUTOMATE to LeverOverride(cost = CostKind.PAID)),
        BIRTHDAYS to mapOf(Lever.AUTOMATE to LeverOverride(savingShare = 0.30, effort = 1, cost = CostKind.FREE)),
        INSURANCE to mapOf(Lever.GROUP to LeverOverride(effort = 3)),
        CONTRACTS to mapOf(Lever.GROUP to LeverOverride(effort = 3)),
        WASH_DRY_CLOTHES to mapOf(Lever.EQUIP to LeverOverride(savingShare = 0.30)),
    )
}
