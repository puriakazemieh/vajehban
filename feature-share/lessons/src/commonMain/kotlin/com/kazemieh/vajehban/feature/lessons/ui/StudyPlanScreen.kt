package com.kazemieh.vajehban.feature.lessons.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.Checkbox
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.ExamProgressBar
import com.kazemieh.vajehban.designsystem.components.DetailHeading
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme

@Composable
internal fun StudyPlanScreen(state: LessonsState, send: (LessonsIntent) -> Unit) {
    val c = VajehbanTheme.colors
    val labels = mapOf(
        StudyGoal.Migration to Res.string.study_migrate, StudyGoal.Degree to Res.string.study_degree,
        StudyGoal.Work to Res.string.study_work, StudyGoal.Travel to Res.string.study_trip,
    )
    Box(Modifier.fillMaxSize().background(c.canvas)) {
        Column(Modifier.fillMaxSize()) {
            DetailHeading(stringResource(if (state.choosingGoal) Res.string.study_goal else Res.string.study_week),
                { send(LessonsIntent.ClosePlan) })
            androidx.compose.runtime.key(state.choosingGoal) {
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(if (state.choosingGoal) 12.dp else 10.dp)) {
                    SceneImage(if (state.choosingGoal) Res.drawable.vb_scene_01 else Res.drawable.vb_scene_10,
                        if (state.choosingGoal) 161.dp else 148.dp)
                    if (state.choosingGoal) {
                        Text(stringResource(Res.string.p70_guide), color = c.muted)
                        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            labels.forEach { (goal, label) ->
                                VajehbanCard(Modifier.fillMaxWidth().selectable(goal == state.goalDraft, role = Role.RadioButton) {
                                    send(LessonsIntent.PickGoal(goal))
                                },
                                    backgroundColor = if (goal == state.goalDraft) c.positive else c.surface) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        val icon = when (goal) {
                                            StudyGoal.Migration -> VajehbanIcons.FileText
                                            StudyGoal.Degree -> VajehbanIcons.TabCourses
                                            StudyGoal.Work -> VajehbanIcons.Bag
                                            StudyGoal.Travel -> VajehbanIcons.Compass
                                        }
                                        Icon(icon, null, tint = if (goal == state.goalDraft) c.success else c.brand)
                                        Column(Modifier.weight(1f)) {
                                            Text(stringResource(label), color = c.ink, fontWeight = FontWeight.Bold)
                                            Text(stringResource(when (goal) {
                                                StudyGoal.Migration -> Res.string.p70_migration
                                                StudyGoal.Degree -> Res.string.p70_degree
                                                StudyGoal.Work -> Res.string.p70_work
                                                StudyGoal.Travel -> Res.string.p70_trip
                                            }), color = c.muted, fontSize = 13.sp)
                                        }
                                        Icon(VajehbanIcons.ChevronBack, null, tint = c.muted)
                                    }
                                }
                            }
                        }
                    } else state.studyGoal?.let { goal ->
                        Text(stringResource(labels.getValue(goal)), color = c.brand, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(stringResource(Res.string.study_proposal), color = c.muted)
                        val today = com.kazemieh.vajehban.domain.usecase.activityDate()
                        val completed = goal.drills.indices.count { index ->
                            planDate(today, index) in state.planHistory[index].orEmpty()
                        }
                        Row(Modifier.fillMaxWidth()) {
                            Text(stringResource(Res.string.plan_tasks_completed), Modifier.weight(1f), color = c.ink)
                            Text(stringResource(Res.string.review_queue_position, completed.toFa(), goal.drills.size.toFa()), color = c.brand)
                        }
                        ExamProgressBar(completed.toFloat() / goal.drills.size)
                        val days = stringResource(Res.string.settings_week).split('،')
                        goal.drills.forEachIndexed { index, drill ->
                            val label = when (drill) {
                                "numbers" -> Res.string.study_time
                                "pronun" -> Res.string.study_speak
                                "memory" -> Res.string.drill_memory
                                "match" -> Res.string.drill_match
                                "listeningCard" -> Res.string.drill_listen
                                "dictation" -> Res.string.drill_dictation
                                "sentenceBuild" -> Res.string.drill_sentence
                                "listenArrange" -> Res.string.drill_arrange
                                "mistakes" -> Res.string.study_review_errors
                                "situations" -> Res.string.study_situations
                                "families" -> Res.string.study_families
                                "collocations" -> Res.string.study_pairs
                                else -> Res.string.study_grammar
                            }
                            val task = stringResource(label)
                            val planned = planDate(today, index)
                            val history = state.planHistory[index].orEmpty()
                            val completion = history[planned]
                            val toggleLabel = stringResource(Res.string.plan_mark_completed, task)
                            VajehbanCard(Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Column(Modifier.weight(1f).clickable(role = Role.Button) { send(LessonsIntent.StartDay(index)) }
                                        .padding(vertical = 8.dp)) {
                                        Text(days[index], color = c.brand)
                                        if (index == planDay(today)) Text(stringResource(Res.string.v44_today), color = c.success)
                                        Text(task, color = c.ink, fontWeight = FontWeight.Bold)
                                        if (completion != null) Text(stringResource(Res.string.plan_completed_on, completion.toFa()), color = c.success)
                                    }
                                    Checkbox(completion != null, { send(LessonsIntent.SetTaskCompleted(index, it)) },
                                        Modifier.semantics { contentDescription = toggleLabel })
                                }
                                val previous = history.filterKeys { it < planned }.entries.sortedByDescending { it.key }
                                if (previous.isNotEmpty()) {
                                    androidx.compose.material3.TextButton({ send(LessonsIntent.ToggleTaskHistory(index)) }) {
                                        Text(stringResource(if (index in state.expandedTaskHistories) Res.string.plan_hide_history else Res.string.plan_history))
                                    }
                                    if (index in state.expandedTaskHistories) previous.forEach { (_, completedOn) ->
                                        Text(stringResource(Res.string.plan_completed_on, completedOn.toFa()), color = c.muted)
                                    }
                                }
                            }
                        }
                        VajehbanSecondaryButton(stringResource(Res.string.study_change), { send(LessonsIntent.ChooseGoal) }, Modifier.fillMaxWidth())
                    }
                }
            }
            if (state.choosingGoal) {
                val goal = state.goalDraft ?: StudyGoal.Migration
                VajehbanPrimaryButton(stringResource(Res.string.p70_confirm, stringResource(labels.getValue(goal))),
                    { send(LessonsIntent.ConfirmGoal) }, Modifier.fillMaxWidth().padding(18.dp))
            } else {
                VajehbanPrimaryButton(stringResource(Res.string.p70_today),
                    { send(LessonsIntent.StartDay(planDay(com.kazemieh.vajehban.domain.usecase.activityDate()))) },
                    Modifier.fillMaxWidth().padding(18.dp))
            }
        }
    }
}
