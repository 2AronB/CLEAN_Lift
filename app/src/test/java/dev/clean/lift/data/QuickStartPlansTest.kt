package dev.clean.lift.data

import org.junit.Assert.*
import org.junit.Test

class QuickStartPlansTest {
    private fun plan(id: Long, name: String, exercises: Int = 1) = TemplateWithExercises(
        WorkoutTemplate(id, name, name.lowercase()),
        (0 until exercises).map { TemplateExercise(templateId = id, exerciseId = 1, position = it, plannedSets = 3) }
    )
    private val alphabetical = listOf(plan(1, "Arms"), plan(2, "Legs"), plan(3, "Pull"), plan(4, "Push"))

    @Test fun noHistoryKeepsAlphabeticalOrderAndLimit() {
        assertEquals(listOf(1L, 2L, 3L), QuickStartPlans.pick(alphabetical, emptyList()).map { it.template.id })
    }

    @Test fun recentlyUsedPlansComeFirstMostRecentFirst() {
        val picked = QuickStartPlans.pick(alphabetical, listOf("Push", "pull ", "Push", "Arms"))
        assertEquals(listOf(4L, 3L, 1L), picked.map { it.template.id })
    }

    @Test fun deletedOrRenamedHistoryNamesAreIgnored() {
        val picked = QuickStartPlans.pick(alphabetical, listOf("Old full body", "Legs"))
        assertEquals(listOf(2L, 1L, 3L), picked.map { it.template.id })
    }

    @Test fun emptyPlansCannotStartAndAreSkipped() {
        val plans = listOf(plan(1, "Empty", exercises = 0), plan(2, "Legs"))
        assertEquals(listOf(2L), QuickStartPlans.pick(plans, listOf("Empty")).map { it.template.id })
    }

    @Test fun noPlansGivesNothing() {
        assertTrue(QuickStartPlans.pick(emptyList(), listOf("Push")).isEmpty())
    }
}
