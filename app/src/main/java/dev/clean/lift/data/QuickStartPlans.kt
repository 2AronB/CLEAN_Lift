package dev.clean.lift.data

/**
 * Picks the few plans offered as one-tap starts on the idle Workout tab.
 * Display ordering only: nothing is written, and history snapshots are not linked to plans.
 * Plans whose current name matches a recently finished workout's plan snapshot come first
 * (most recent first); the rest keep the catalog order (name, then ID). Empty plans cannot start.
 */
object QuickStartPlans {
    const val LIMIT = 3

    fun pick(templates: List<TemplateWithExercises>, recentPlanNames: List<String>, limit: Int = LIMIT): List<TemplateWithExercises> {
        val rank = HashMap<String, Int>()
        recentPlanNames.forEachIndexed { index, name -> rank.putIfAbsent(ExerciseNames.key(name), index) }
        return templates.withIndex()
            .filter { it.value.exercises.isNotEmpty() }
            .sortedWith(compareBy({ rank[it.value.template.normalizedName] ?: Int.MAX_VALUE }, { it.index }))
            .take(limit)
            .map { it.value }
    }
}
