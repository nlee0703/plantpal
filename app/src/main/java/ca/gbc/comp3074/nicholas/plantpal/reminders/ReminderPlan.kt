package ca.gbc.comp3074.nicholas.plantpal.reminders

import ca.gbc.comp3074.nicholas.plantpal.data.Plant

/**
 * Decides what the daily reminder does with the plants that are due (FR6 + FR7).
 * [toWater] go in the notification; [skippedForRain] are outdoor plants that today's rain
 * will water, so the reminder logs "Skipped (rain)" for them instead.
 */
data class ReminderPlan(val toWater: List<Plant>, val skippedForRain: List<Plant>) {
    companion object {
        fun build(due: List<Plant>, rainMm: Double?, thresholdMm: Double, rainTipsEnabled: Boolean): ReminderPlan {
            val enoughRain = rainTipsEnabled && rainMm != null && rainMm >= thresholdMm
            if (!enoughRain) return ReminderPlan(due, emptyList())
            val (outdoor, indoor) = due.partition { it.isOutdoor }
            return ReminderPlan(toWater = indoor, skippedForRain = outdoor)
        }
    }
}
