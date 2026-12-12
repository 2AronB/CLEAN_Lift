package dev.clean.lift.data

import org.junit.Assert.assertEquals
import org.junit.Test

class QuickStartPlansTest {
    private fun plan(id: Long, name: String, exercises: Int = 2) = TemplateWithExercises(
        WorkoutTemplate(id = id, name = name, normalizedName = ExerciseNames.key(name)),
        (0 until exercises).map { TemplateExercise(id = id * 100 + it, templateId = id, exerciseId = 1, position = it, plannedSets = 3) }
    )
    // Catalog order as the DAO returns it: normalized name, then ID.
    private val catalog = listOf(plan(4, "Arms"), plan(2, "Legs"), plan(1, "Pull"), plan(3, "Push"))

    private fun ids(list: List<TemplateWithExercises>) = list.map { it.template.id }

    @Test fun withoutHistoryTheFirstPlansInCatalogOrderAreOffered() {
        assertEquals(listOf(4L, 2L, 1L), ids(QuickStartPlans.pick(catalog, emptyList())))
    }

    @Test fun recentlyFinishedPlansComeFirstMostRecentFirst() {
        // Newest first; repeats keep their newest position; case and spacing differences still match.
        val recent = listOf("push", "Legs", "PUSH", "  pull ")
        assertEquals(listOf(3L, 2L, 1L), ids(QuickStartPlans.pick(catalog, recent)))
    }

    @Test fun unmatchedOrRenamedHistoryNamesFallBackToCatalogOrder() {
        assertEquals(listOf(1L, 4L, 2L), ids(QuickStartPlans.pick(catalog, listOf("Old name", "Pull"))))
    }

    @Test fun emptyPlansAreSkippedAndLimitApplies() {
        val withEmpty = listOf(plan(5, "Abs", exercises = 0)) + catalog
        assertEquals(listOf(4L, 2L), ids(QuickStartPlans.pick(withEmpty, listOf("Abs"), limit = 2)))
        assertEquals(emptyList<Long>(), ids(QuickStartPlans.pick(listOf(plan(5, "Abs", exercises = 0)), emptyList())))
    }
}
