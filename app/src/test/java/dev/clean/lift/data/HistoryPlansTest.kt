package dev.clean.lift.data

import org.junit.Assert.*
import org.junit.Test

class HistoryPlansTest {
    private fun entry(id: Long, exerciseId: Long, position: Int, planned: Int?, count: Int, repMin: Int? = null, repMax: Int? = null,
                      rest: Int? = null, round: Int? = null) = ExerciseWithSets(
        WorkoutExercise(id, 1, exerciseId, "Lift $exerciseId", position, planned, repMin = repMin, repMax = repMax, restSeconds = rest, circuitRound = round),
        List(count) { WorkoutSet(id * 100 + it, id, it, 100000, WeightUnit.KG, 5) }
    )
    private fun workout(vararg entries: ExerciseWithSets, plan: String? = null) =
        WorkoutWithExercises(Workout(1, 1000, 2000, templateName = plan), entries.toList())

    @Test fun freeWorkoutUsesLoggedSetCountsInPositionOrderWithStableIds() {
        val rows = HistoryPlans.rows(workout(entry(2, 20, 1, null, 3), entry(1, 10, 0, null, 2), entry(3, 10, 2, null, 0)))
        assertEquals(listOf(10L, 20L, 10L), rows.map { it.exerciseId })
        assertEquals(listOf(2, 3, null), rows.map { it.sets })
    }

    @Test fun planWorkoutKeepsSnapshotPlanFieldsIncludingUntilDone() {
        val rows = HistoryPlans.rows(workout(entry(1, 10, 0, 3, 5, 6, 8, 90, 1), entry(2, 20, 1, null, 4), plan = "Push"))
        assertEquals(PlannedExercise(10, 3, 6, 8, 90, 1), rows[0])
        assertEquals(PlannedExercise(20, null), rows[1])
    }

    @Test fun invalidSnapshotFieldsAreDroppedNotInvented() {
        val rows = HistoryPlans.rows(workout(entry(1, 10, 0, 150, 1, 9, 4, 5, 3), plan = "Odd"))
        assertEquals(PlannedExercise(10, null), rows.single())
        assertNull(HistoryPlans.rows(workout(entry(1, 10, 0, null, 120))).single().sets)
    }

    @Test fun suggestedNameUsesPlanOrWorkoutAndFitsTheLimit() {
        assertEquals("Push Dec 1, 2026", HistoryPlans.suggestedName(Workout(1, 0, templateName = "Push"), "Dec 1, 2026"))
        assertEquals("Workout Dec 1, 2026", HistoryPlans.suggestedName(Workout(1, 0), "Dec 1, 2026"))
        val long = HistoryPlans.suggestedName(Workout(1, 0, templateName = "x".repeat(100)), "Dec 1")
        assertTrue(ExerciseNames.valid(long))
    }
}
