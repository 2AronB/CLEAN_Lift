# Template convenience and previous values

Ownership: ui/TemplatesScreen.kt (Duplicate workout), data/ProgressDao.kt + data/PreviousWorkoutValues.kt (prior-value projection), ui/WorkoutViewModel.kt + ui/WorkoutScreen.kt (reference loading and explicit copy). No schema change beyond the separate measurement migration.

Duplication creates an unsaved builder draft with a new name and no template ID. Saving inserts a new template; cancelling cannot change the original. Duplicate-name conflicts keep the draft open. Existing ordered exercise/fixed-count/Until done configuration is retained. The current draft is copied, including deliberate unsaved edits; it does not modify the source template.

Previous values come from the latest completed workout containing saved sets for the exercise by start time/ID. The compact reference uses its last occurrence/set by stored position. An expandable list below the save controls shows every set in exercise-position/set-position order, including repeated occurrences with original workout exercise/set positions. Compare stable exercise IDs, so catalog renames do not lose references. Never use another exercise or an active workout as the source. Show the original unit, exact thousandths, reps and date. Use previous workout values or Copy set copies into the new-set form; Save set is still required. If a changed draft would be overwritten, show discard protection. Copy is unavailable while editing an existing set. Current workout previous-set defaults continue to win automatically; cross-workout values require an explicit copy. A reference is not a prescribed starting load or automatic progression.

Tests: ProgressDataTest checks latest completed source, original unit/precision/date, stable IDs through renames, no-data behavior and active exclusion. Existing template repository tests cover distinct records, ordered plans, validation and snapshot isolation. Duplication and draft-copy/discard interactions remain manual.

Future additions should preserve these boundaries: generation previews may offer reference values with provenance; saving a template must not rewrite active/history snapshots. Consider create-template-from-history and named rep-range goals as separate small slices.

## Repeat a workout / save history as a plan — 2026-12-12

Ownership: data/HistoryPlans.kt (pure snapshot-to-plan rows), WorkoutRepository.repeat, TemplateRepository.saveFromHistory, ui/HistoryScreen.kt + HistoryViewModel (buttons, name dialog), WorkoutLoggerApp/MetricsHome (Repeat switches to Workout). No schema, dependency or permission change. Review "Friction" item 2.

Completed workout details (Progress > history) show **Repeat** and **Save as plan**. Both only read the completed workout; its sets, names, plan label, notes and timestamps never change.

- **Repeat** starts a new active workout with the same exercises in order, by stable catalog ID, with current catalog names (like starting a plan). It copies the snapshot's plan label and plan fields (planned sets, rep range, rest, ab-circuit round), so a plan workout stays guided with the plan as it was then; a free workout stays free. No sets are copied: previous values remain an explicit reference. Disabled, with a short note, while another workout is active; the repository enforces the same rule. The Workout tab opens on the first exercise.
- **Save as plan** asks for a name (suggested "<plan or Workout> <date>") and inserts a new plan in one transaction. A plan workout keeps its planned set counts, including Until done; a free workout uses the number of sets logged. Rep range/rest/round are kept only when valid plan values; nothing is invented. Duplicate names keep the dialog open with the usual message; failures keep the name. Editing or deleting the new plan never touches history.

Tests: HistoryPlansTest (JVM) covers order, stable IDs, logged versus planned counts, invalid-field dropping and name length. TemplateWorkoutTest.repeatAndSaveAsPlanReadHistoryWithoutChangingIt (database) covers active/unfinished rejection, current names after rename, copied plan fields, no copied sets, duplicate plan names and an unchanged source snapshot.

Manual (pending): open a completed plan workout > Repeat: Workout opens on its first exercise with the plan's set targets; finish it and confirm the original history entry is unchanged. With a workout active, Repeat is disabled with the note. Save as plan > accept the name > "Saved to Plans" appears and the plan is listed under Plans with the same order and set counts; saving the same name again shows the duplicate message. Check dark theme, large text and rotation with the dialog open.

## Source plan identity — 2026-12-12

`WorkoutRepository.startTemplate` saves the plan's stable ID with the workout in the existing start transaction. The name and guided exercise fields remain snapshots. Future plan recency can match direct starts by ID after a rename. The ID is historical and has no foreign key to the live plan, so deletion preserves it and a new plan with the same name has its own identity.

Room schema 9 adds nullable `workouts.templateId`. Pre-migration workouts and schema 8 backups keep their existing labels and have a null source ID, even if a current plan has the same name. Free workouts and Repeat also have a null ID. Repeat continues to use the historical guided fields. The quick-start list is a separate change.

Database tests cover the populated 8→9 migration and reopen, stable identity through plan rename and deletion, null IDs for free starts and repeats, and schema 8 and 9 restores.

## Complete previous-session reference — 2026-10-16

Status: automated verified 2026-10-16; manual emulator/phone acceptance pending. Build, 105 JVM tests, lint (0 errors/31 warnings) and all 51 isolated desktop-emulator data tests passed; verification in CONTINUE.md. Authorization: owner requested implementation under comprehensive offline product intent (D-011). Scope: the active exercise editor only; no schema, stored-history, formula, permission, dependency or timer change. A single Room statement selects one source session consistently; ViewModel owns loading/failure/list state. Loading/no-history/retry states remain explicit. The full list defaults collapsed and is a lazy list below input/save controls; expansion survives rotation per active exercise. Choosing a reference retains the unsaved baseline and existing discard protection; pending source set identity survives rotation. No bulk save or automatic copying.

Observable acceptance: varied sets remain ordered with exact units; repeated exercise rows remain distinguishable; active/empty sessions do not hide the latest completed performance; tied start times use workout ID. Renames retain references. History corrections appear on reopening the editor. Copy set 2 into a new draft, change reps, choose another reference, then Keep must preserve edits; confirm discard must copy only the chosen values. Saving still requires the ordinary action/plan override, never changes the prior session, and failed saves retain input.

Automated coverage: ProgressDataTest covers order with gaps, mixed-unit precision, repeated occurrences, timestamp ties, active/empty/other-exercise exclusion, rename identity and correction isolation. Existing regression tests cover last-value compatibility. Manual batch: open an exercise with varied prior sets, expand, copy a middle set, test Keep/discard and rotation; save and reopen history; inspect dark theme/large text/keyboard. Emulator and phone UI acceptance remain pending until owner report.

