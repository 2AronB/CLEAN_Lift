package dev.clean.lift.data

/**
 * Chooses the few plans offered for one-tap start on the idle Workout tab.
 * Ordering only: recently finished plan workouts first (by the name snapshotted
 * into history, compared case-insensitively), then the remaining plans in the
 * existing alphabetical order. Plans with no exercises cannot start and are skipped.
 * Nothing is written; history snapshots are not reinterpreted.
 */
object QuickStartPlans {
    const val LIMIT = 3

    fun pick(plans: List<TemplateWithExercises>, recentNames: List<String>, limit: Int = LIMIT): List<TemplateWithExercises> {
        val startable = plans.filter { it.exercises.isNotEmpty() }
        val rank = HashMap<String, Int>()
        recentNames.forEachIndexed { index, name -> rank.putIfAbsent(name.trim().lowercase(), index) }
        return startable.withIndex()
            .sortedWith(compareBy({ rank[it.value.template.name.trim().lowercase()] ?: Int.MAX_VALUE }, { it.index }))
            .take(limit.coerceAtLeast(0))
            .map { it.value }
    }
}
