package dev.clean.lift.data

/*
 * Turns a completed workout's stored snapshot into plan rows. Reads only; the history record is never
 * changed. Rows keep stable catalog exercise IDs and the snapshot's order and plan fields. A plan-started
 * workout keeps its planned set count (including Until done); a free workout uses the number of sets logged.
 * Plan fields that would not pass plan validation are dropped rather than invented.
 */
object HistoryPlans {
    fun rows(workout: WorkoutWithExercises): List<PlannedExercise> {
        val planned = workout.workout.templateName != null
        return workout.exercises.sortedBy { it.exercise.position }.take(100).map { entry ->
            val e = entry.exercise
            val sets = if (planned) e.plannedSets else entry.sets.size.takeIf { it > 0 }
            val validRange = e.repMin != null && e.repMax != null && e.repMin in 1..SetInput.MAX_REPS && e.repMax in e.repMin..SetInput.MAX_REPS
            PlannedExercise(
                exerciseId = e.exerciseId,
                sets = sets?.takeIf { it in 1..GuidedPlan.MAX_SETS },
                repMin = if (validRange) e.repMin else null,
                repMax = if (validRange) e.repMax else null,
                restSeconds = e.restSeconds?.takeIf { it in 15..600 },
                circuitRound = e.circuitRound?.takeIf { it in 1..2 }
            )
        }
    }

    // Suggested plan name: "<plan> <date>" or "Workout <date>", so it rarely collides with the source plan.
    fun suggestedName(workout: Workout, date: String): String =
        ExerciseNames.clean("${workout.templateName ?: "Workout"} $date").take(ExerciseNames.MAX_LENGTH).trim()
}
