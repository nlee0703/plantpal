package ca.gbc.comp3074.nicholas.plantpal

import ca.gbc.comp3074.nicholas.plantpal.data.Plant
import ca.gbc.comp3074.nicholas.plantpal.reminders.ReminderPlan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Checks which due plants the daily reminder lists and which it skips for rain (FR6 + FR7). */
class ReminderPlanTest {

    private val basil = Plant(name = "Basil", isOutdoor = false)
    private val tomatoes = Plant(name = "Tomatoes", isOutdoor = true)
    private val due = listOf(basil, tomatoes)

    @Test
    fun enoughRain_skipsOutdoorPlants() {
        val plan = ReminderPlan.build(due, rainMm = 8.0, thresholdMm = 5.0, rainTipsEnabled = true)
        assertEquals(listOf(basil), plan.toWater)
        assertEquals(listOf(tomatoes), plan.skippedForRain)
    }

    @Test
    fun rainExactlyAtThreshold_counts() {
        val plan = ReminderPlan.build(due, rainMm = 5.0, thresholdMm = 5.0, rainTipsEnabled = true)
        assertEquals(listOf(tomatoes), plan.skippedForRain)
    }

    @Test
    fun lightRain_remindsAboutEverything() {
        val plan = ReminderPlan.build(due, rainMm = 1.2, thresholdMm = 5.0, rainTipsEnabled = true)
        assertEquals(due, plan.toWater)
        assertTrue(plan.skippedForRain.isEmpty())
    }

    @Test
    fun rainTipsOff_neverSkips() {
        val plan = ReminderPlan.build(due, rainMm = 20.0, thresholdMm = 5.0, rainTipsEnabled = false)
        assertEquals(due, plan.toWater)
    }

    @Test
    fun noForecast_neverSkips() {
        val plan = ReminderPlan.build(due, rainMm = null, thresholdMm = 5.0, rainTipsEnabled = true)
        assertEquals(due, plan.toWater)
    }
}
