package dev.skylek.optimizer.domain.scoring

enum class CostKind { FREE, PAID, DEPENDS }

/** A way to win time back. Values come from the scoring rules page (all are assumptions to adjust). */
enum class Lever(val savingShare: Double, val effort: Int, val cost: CostKind) {
    STOP(1.00, 1, CostKind.FREE),
    REDUCE(0.50, 1, CostKind.FREE),
    SHORTER_BUT_MORE_OFTEN(0.15, 2, CostKind.FREE),
    DO_DIFFERENTLY(0.25, 2, CostKind.FREE),
    GROUP(0.30, 2, CostKind.FREE),
    AUTOMATE(0.80, 2, CostKind.DEPENDS),
    EQUIP(0.60, 2, CostKind.PAID),
    SHARE_AT_HOME(0.50, 3, CostKind.FREE),
    DELEGATE_TO_PAID_HELP(0.90, 3, CostKind.PAID),
}

/** Local to scoring: how heavy a task weighs on the mind. Used only to break ties. */
enum class MentalLoad { LIGHT, MEDIUM, HEAVY }
