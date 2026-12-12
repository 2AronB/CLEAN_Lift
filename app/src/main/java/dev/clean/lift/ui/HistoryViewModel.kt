package dev.clean.lift.ui

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.clean.lift.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PlanSave { Idle, Saving, Saved, Duplicate, Failed }

data class HistoryState(
    val loading: Boolean = true,
    val failed: Boolean = false,
    val workouts: List<WorkoutSummary> = emptyList(),
    val hasMore: Boolean = false
)

data class HistoryDetailState(
    val id: Long? = null,
    val loading: Boolean = false,
    val failed: Boolean = false,
    val workout: WorkoutWithExercises? = null
)

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = WorkoutDatabase.get(application).dao()
    private val repository = WorkoutRepository(WorkoutDatabase.get(application))
    private val templates = TemplateRepository(WorkoutDatabase.get(application))
    private val mutableState = MutableStateFlow(HistoryState())
    val state = mutableState.asStateFlow()
    private val mutableDetail = MutableStateFlow(HistoryDetailState())
    val detail = mutableDetail.asStateFlow()
    private val mutableOperation = MutableStateFlow(WorkoutOperation.Idle)
    val operation = mutableOperation.asStateFlow()
    private var listJob: Job? = null
    private var detailJob: Job? = null
    private var limit = 50
    var query: String = ""
        private set

    init { load() }

    fun load() {
        listJob?.cancel()
        listJob = viewModelScope.launch {
            // Keep search input and keyboard mounted during query changes.
            mutableState.value = mutableState.value.copy(failed = false)
            try {
                // Summary rows avoid loading every historical set just to draw the list.
                dao.observeCompleted(limit + 1, query).collect {
                    mutableState.value = HistoryState(loading = false, workouts = it.take(limit), hasMore = it.size > limit)
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { mutableState.value = mutableState.value.copy(loading = false, failed = true) }
        }
    }

    fun more() { limit += 50; load() }
    fun search(value: String) { if (value != query) { query = value; limit = 50; load() } }

    fun select(id: Long?) {
        detailJob?.cancel()
        mutableDetail.value = HistoryDetailState(id = id, loading = id != null)
        if (id == null) return
        detailJob = viewModelScope.launch {
            try {
                dao.observeWorkout(id).collect {
                    mutableDetail.value = HistoryDetailState(id = id, workout = it?.takeIf { record -> record.workout.finishedAt != null }?.ordered())
                }
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { mutableDetail.value = HistoryDetailState(id = id, failed = true) }
        }
    }

    // Repeat is offered only while no workout is active; the repository enforces the same rule.
    val hasActive = dao.observeActive().map { it != null }.catch { emit(false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val mutablePlanSave = MutableStateFlow(PlanSave.Idle)
    val planSave = mutablePlanSave.asStateFlow()
    fun resetPlanSave() { if (mutablePlanSave.value != PlanSave.Saving) mutablePlanSave.value = PlanSave.Idle }

    fun saveAsPlan(workoutId: Long, name: String) {
        if (mutablePlanSave.value == PlanSave.Saving) return
        mutablePlanSave.value = PlanSave.Saving
        viewModelScope.launch {
            mutablePlanSave.value = try {
                templates.saveFromHistory(workoutId, name)
                PlanSave.Saved
            } catch (e: CancellationException) { throw e }
            catch (_: SQLiteConstraintException) { PlanSave.Duplicate }
            catch (_: Exception) { PlanSave.Failed }
        }
    }

    fun resetOperation() { if (mutableOperation.value != WorkoutOperation.Saving) mutableOperation.value = WorkoutOperation.Idle }

    fun correct(workoutId: Long, setId: Long, values: SetValues, unit: WeightUnit) {
        if (mutableOperation.value == WorkoutOperation.Saving || mutableOperation.value == WorkoutOperation.Saved) return
        mutableOperation.value = WorkoutOperation.Saving
        viewModelScope.launch {
            try {
                repository.correctFinishedSet(workoutId, setId, values, unit)
                mutableOperation.value = WorkoutOperation.Saved
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { mutableOperation.value = WorkoutOperation.Failed }
        }
    }
}
