package com.kazemieh.vajehban.feature.lessons.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.kazemieh.vajehban.designsystem.components.SceneImage
import com.kazemieh.vajehban.designsystem.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kazemieh.vajehban.common.toFa
import com.kazemieh.vajehban.designsystem.components.BidiText
import com.kazemieh.vajehban.designsystem.components.ExamProgressBar
import com.kazemieh.vajehban.designsystem.components.GenderBadge
import com.kazemieh.vajehban.designsystem.components.DetailHeading
import com.kazemieh.vajehban.designsystem.components.VajehbanCard
import com.kazemieh.vajehban.designsystem.components.VajehbanDarkButton
import com.kazemieh.vajehban.designsystem.components.VajehbanIcons
import com.kazemieh.vajehban.designsystem.components.VajehbanPrimaryButton
import com.kazemieh.vajehban.designsystem.components.VajehbanSecondaryButton
import com.kazemieh.vajehban.designsystem.theme.VajehbanTheme
import org.koin.compose.viewmodel.koinViewModel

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
                        labels.forEach { (goal, label) ->
                            VajehbanCard(Modifier.fillMaxWidth(), onClick = { send(LessonsIntent.PickGoal(goal)) },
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
                    } else state.studyGoal?.let { goal ->
                        Text(stringResource(labels.getValue(goal)), color = c.brand, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(stringResource(Res.string.study_proposal), color = c.muted)
                        val today = com.kazemieh.vajehban.domain.usecase.activityDate()
                        val active = activePlanDays(state.activity, today)
                        Row(Modifier.fillMaxWidth()) {
                            Text(stringResource(Res.string.s52_active), Modifier.weight(1f), color = c.ink)
                            Text(stringResource(Res.string.review_queue_position, active.size.toFa(), goal.drills.size.toFa()), color = c.brand)
                        }
                        ExamProgressBar(active.size.toFloat() / goal.drills.size)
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
                            VajehbanCard(Modifier.fillMaxWidth(), onClick = { send(LessonsIntent.StartDay(index)) }) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(days[index], color = c.brand)
                                    if (index == planDay(today)) Text(stringResource(Res.string.v44_today), color = c.success)
                                    Text(stringResource(label), Modifier.weight(1f), color = c.ink, fontWeight = FontWeight.Bold)
                                    Icon(VajehbanIcons.Play, stringResource(Res.string.study_go), tint = c.brand)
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
