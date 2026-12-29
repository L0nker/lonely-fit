package com.lonelyfit.app

import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import com.lonelyfit.app.data.SessionDraft
import com.lonelyfit.app.data.SessionSetDraft
import android.os.Bundle
import android.net.Uri
import java.io.File
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.lonelyfit.app.data.ExerciseRecord
import com.lonelyfit.app.data.ExerciseSpec
import com.lonelyfit.app.data.FitRepository
import com.lonelyfit.app.data.LoadProgressionAdvisor
import com.lonelyfit.app.data.LoadProgressionRecommendation
import com.lonelyfit.app.data.FitnessProfile
import com.lonelyfit.app.data.PersonalizedWorkoutGenerator
import com.lonelyfit.app.data.SmartWorkoutGenerator
import com.lonelyfit.app.data.SetRecord
import com.lonelyfit.app.data.WorkoutCatalog
import com.lonelyfit.app.data.WorkoutLog
import com.lonelyfit.app.data.WorkoutMuscleGroups
import com.lonelyfit.app.data.WorkoutPlan
import com.lonelyfit.app.data.WorkoutSequence
import com.lonelyfit.app.data.WorkoutSkipPolicy
import com.lonelyfit.app.data.WeightEntry
import com.lonelyfit.app.data.WeightHistory
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.abs


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = FitRepository(applicationContext)
        repository.clearRetiredExerciseCatalogCache()
        val storedProfile = repository.loadFitnessProfile()
        val savedProfile = storedProfile?.copy(maxDurationMinutes = maxOf(45, storedProfile.maxDurationMinutes))
        if (savedProfile != null && savedProfile != storedProfile) repository.saveFitnessProfile(savedProfile)
        if (savedProfile != null && !repository.isMinimumWorkoutDurationMigrationApplied()) {
            val savedPlans = repository.loadCustomPlans()
            val orderedPlans = WorkoutSequence.ordered(savedPlans)
            val regenerated = SmartWorkoutGenerator.generate(
                savedProfile,
                cycleId = savedProfile.planCreatedAt.takeIf { it > 0L } ?: System.currentTimeMillis(),
                history = repository.loadLogs()
            )
            val migratedPlans = savedPlans.map { existing ->
                if (!existing.isPersonalized) {
                    if (existing.isCustom && existing.durationMinutes < 45) existing.copy(durationMinutes = 45) else existing
                } else {
                    val dayIndex = orderedPlans.indexOfFirst { it.id == existing.id }
                    val generated = regenerated.getOrNull(dayIndex)
                    if (existing.isModified || existing.durationMinutes >= 45 || generated == null) {
                        existing.copy(durationMinutes = maxOf(45, existing.durationMinutes))
                    } else {
                        generated.copy(id = existing.id, isPersonalized = true, isCustom = existing.isCustom, isModified = false)
                    }
                }
            }
            if (migratedPlans != savedPlans) repository.saveCustomPlans(migratedPlans)
            repository.markMinimumWorkoutDurationMigrationApplied()
        }
        setContent {
            var isDarkTheme by remember { mutableStateOf(repository.isDarkTheme()) }
            SideEffect {
                val systemBarColor = if (isDarkTheme) Color(0xFF151820) else Color(0xFFF4F6FA)
                window.statusBarColor = systemBarColor.toArgb()
                window.navigationBarColor = systemBarColor.toArgb()
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !isDarkTheme
                    isAppearanceLightNavigationBars = !isDarkTheme
                }
            }
            LonelyFitTheme(isDarkTheme = isDarkTheme) {
                LonelyFitApp(
                    repository = repository,
                    isDarkTheme = isDarkTheme,
                    onThemeChange = { enabled ->
                        isDarkTheme = enabled
                        repository.saveDarkTheme(enabled)
                    },
                    onDataRestored = { recreate() }
                )
            }
        }
    }
}

private enum class AppTab(val title: String) {
    HOME("Início"), WORKOUTS("Treinos"), PROGRESS("Evolução"), PROFILE("Perfil")
}

private data class SetInput(val weight: String, val reps: String, val done: Boolean = false)

@Composable
private fun LonelyFitApp(
    repository: FitRepository,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onDataRestored: () -> Unit
) {
    var tab by remember { mutableStateOf(AppTab.HOME) }
    var fitnessProfile by remember { mutableStateOf(repository.loadFitnessProfile()) }
    var needsTrainingProfileSelection by remember {
        mutableStateOf(fitnessProfile != null && !repository.hasTrainingProfileSelection())
    }
    var route by remember {
        mutableStateOf(if (fitnessProfile == null || needsTrainingProfileSelection) "onboarding" else "main")
    }
    var showPlanReview by remember { mutableStateOf(fitnessProfile != null && repository.isPlanReviewDue()) }
    var selectedPlan by remember { mutableStateOf<WorkoutPlan?>(null) }
    var planBeingRebuilt by remember { mutableStateOf<WorkoutPlan?>(null) }
    var createReturnRoute by remember { mutableStateOf("main") }
    var showGenerateRoutineConfirmation by remember { mutableStateOf(false) }
    var sessionStart by remember { mutableStateOf(0L) }
    var profileName by remember { mutableStateOf(repository.profileName()) }
    val appContext = LocalContext.current.applicationContext
    val appContentResolver = appContext.contentResolver

    var profilePhotoPath by remember { mutableStateOf(repository.profilePhotoPath()) }
    var profilePhotoRefreshToken by remember { mutableStateOf(System.currentTimeMillis()) }
    var customPlans by remember {
        val storedPlans = repository.loadCustomPlans()
        val hasSavedRoutine = storedPlans.any { it.isPersonalized }
        if (!hasSavedRoutine && fitnessProfile != null) {
            // Recover the personalized weekly distribution if an earlier app build
            // saved the profile but did not persist its generated day plans.
            val recovered = SmartWorkoutGenerator.generate(
                fitnessProfile!!,
                cycleId = fitnessProfile!!.planCreatedAt.takeIf { it > 0L } ?: 1L,
                history = repository.loadLogs()
            )
            val restored = storedPlans.filterNot { it.isPersonalized } + recovered
            repository.saveCustomPlans(restored)
            mutableStateOf(restored)
        } else {
            mutableStateOf(storedPlans)
        }
    }
    var logs by remember { mutableStateOf(repository.loadLogs()) }
    var weightEntries by remember { mutableStateOf(repository.loadWeightEntries()) }
    var nextRoutinePlanId by remember {
        mutableStateOf(repository.loadNextRoutinePlanId() ?: customPlans.firstOrNull { it.isPersonalized }?.id)
    }
    LaunchedEffect(nextRoutinePlanId) {
        if (repository.loadNextRoutinePlanId() == null && nextRoutinePlanId != null) {
            repository.saveNextRoutinePlanId(nextRoutinePlanId)
        }
    }
    var sequenceNotice by remember { mutableStateOf<String?>(null) }
    var sessionDraft by remember { mutableStateOf(repository.loadSessionDraft(customPlans + WorkoutCatalog.builtInPlans)) }
    // Exercise exclusions apply only to the selected session of the day. The
    // scheduled workout remains unchanged and the choice survives detail/session navigation.
    var skippedExercisesTodayByPlan by remember { mutableStateOf<Map<String, Set<String>>>(emptyMap()) }
    // Exercise alternatives are session-only substitutions (e.g. an occupied machine).
    // They never overwrite the weekly template unless the user explicitly edits the plan.
    var exerciseSubstitutionsTodayByPlan by remember { mutableStateOf<Map<String, Map<String, ExerciseSpec>>>(emptyMap()) }
    var showClearHistory by remember { mutableStateOf(false) }

    fun openPlan(plan: WorkoutPlan) {
        selectedPlan = plan
        sequenceNotice = null
        route = "detail"
    }

    LaunchedEffect(Unit) {
        // The app was closed in the middle of a workout: go back to it.
        val draft = sessionDraft
        if (draft != null && route == "main" &&
            draft.rows.any { row -> row.any { it.done } }
        ) {
            val base = (customPlans + WorkoutCatalog.builtInPlans).firstOrNull { it.id == draft.plan.id }
            val swapped = base?.exercises.orEmpty().zip(draft.plan.exercises)
                .filter { (original, used) -> original.name != used.name }
                .associate { (original, used) -> original.name to used }
            if (swapped.isNotEmpty()) {
                exerciseSubstitutionsTodayByPlan = exerciseSubstitutionsTodayByPlan + (draft.plan.id to swapped)
            }
            selectedPlan = draft.plan
            sessionStart = draft.startedAt
            route = "session"
        }
    }

    fun startPlan(plan: WorkoutPlan) {
        val alternatives = exerciseSubstitutionsTodayByPlan[plan.id].orEmpty()
        selectedPlan = if (alternatives.isEmpty()) plan else plan.copy(
            exercises = plan.exercises.map { original -> alternatives[original.name] ?: original }
        )
        sequenceNotice = null
        val draft = sessionDraft?.takeIf { saved ->
            saved.plan.id == plan.id &&
                saved.plan.exercises.map { it.name } == selectedPlan?.exercises?.map { it.name } &&
                System.currentTimeMillis() - saved.startedAt <= SessionDraft.MAX_AGE_MILLIS
        }
        if (draft == null) {
            repository.clearSessionDraft()
            sessionDraft = null
        }
        sessionStart = draft?.startedAt ?: System.currentTimeMillis()
        route = "session"
    }

    fun generateNewWorkoutForDay(plan: WorkoutPlan) {
        val profile = fitnessProfile ?: return
        val sequence = WorkoutSequence.ordered(customPlans)
        val dayIndex = sequence.indexOfFirst { it.id == plan.id }
        if (dayIndex < 0) return

        val now = System.currentTimeMillis()
        val nextProfile = profile.copy(planRevision = profile.planRevision + 1)
        val generated = SmartWorkoutGenerator.generateAlternativeDay(profile, dayIndex, now, logs) ?: return
        val replacement = generated.copy(
            id = plan.id,
            name = plan.name,
            split = plan.split,
            isPersonalized = plan.isPersonalized,
            isCustom = plan.isCustom,
            isModified = false,
        )
        customPlans = customPlans.map { if (it.id == plan.id) replacement else it }
        repository.saveCustomPlans(customPlans)
        repository.saveFitnessProfile(nextProfile)
        fitnessProfile = nextProfile
        selectedPlan = replacement
        skippedExercisesTodayByPlan = skippedExercisesTodayByPlan - plan.id
        exerciseSubstitutionsTodayByPlan = exerciseSubstitutionsTodayByPlan - plan.id
        sequenceNotice = "Nova ficha gerada para hoje, mantendo a mesma divisão muscular."
    }

    fun skipPlannedWorkout(plan: WorkoutPlan) {
        skippedExercisesTodayByPlan = skippedExercisesTodayByPlan - plan.id
        exerciseSubstitutionsTodayByPlan = exerciseSubstitutionsTodayByPlan - plan.id
        val pending = WorkoutSequence.ordered(customPlans).firstOrNull { it.id == nextRoutinePlanId }
            ?: WorkoutSequence.ordered(customPlans).firstOrNull()
        val next = pending?.let { WorkoutSequence.nextAfter(it, customPlans) }
        if (plan.isPersonalized && next != null) {
            repository.saveLastWorkoutResolvedDate()
            nextRoutinePlanId = next.id
            repository.saveNextRoutinePlanId(next.id)
            sequenceNotice = "${plan.name} foi pulado. O treino continua sem registrar uma sessão concluída. Próximo: ${next.name}."
        } else {
            sequenceNotice = "${plan.name} foi pulado. Nenhuma sessão foi registrada no histórico."
        }
        route = "main"
        tab = AppTab.HOME
    }

    fun generateWholePersonalizedRoutine() {
        val profile = fitnessProfile ?: return
        val now = System.currentTimeMillis()
        val nextProfile = profile.copy(
            planRevision = profile.planRevision + 1,
            planCreatedAt = now,
            rotationWeek = profile.rotationWeek + 1
        )
        val generatedPlans = SmartWorkoutGenerator.generate(nextProfile, now, logs)
        if (generatedPlans.size != nextProfile.daysPerWeek.coerceIn(2, 6)) return

        repository.saveFitnessProfile(nextProfile)
        fitnessProfile = nextProfile
        customPlans = customPlans.filterNot { it.isPersonalized } + generatedPlans
        repository.saveCustomPlans(customPlans)
        nextRoutinePlanId = generatedPlans.firstOrNull()?.id
        repository.saveNextRoutinePlanId(nextRoutinePlanId)
        skippedExercisesTodayByPlan = emptyMap()
        exerciseSubstitutionsTodayByPlan = emptyMap()
        selectedPlan = null
        sequenceNotice = "Sua distribuição semanal foi renovada. Todos os dias de treino receberam uma nova ficha, mantendo seus dias de descanso e preferências."
    }

    BackHandler(enabled = route != "main" && (route != "onboarding" || fitnessProfile != null)) {
        val leaving = route
        when (leaving) {
            "session" -> {
                sequenceNotice = "Seu progresso ficou guardado. Toque em Começar treino para continuar."
                selectedPlan = selectedPlan?.let { active -> customPlans.firstOrNull { it.id == active.id } ?: active }
                route = "detail"
            }
            "create" -> {
                val previous = planBeingRebuilt
                val target = createReturnRoute
                planBeingRebuilt = null
                if (target == "detail" && previous != null) selectedPlan = previous
                route = target
            }
            "routine-builder" -> {
                route = "main"
                tab = AppTab.WORKOUTS
            }
            "detail", "onboarding" -> route = "main"
            else -> route = "main"
        }
        if (leaving == "onboarding" && fitnessProfile != null) repository.snoozePlanReview(7)
    }

    Scaffold(
        containerColor = fitPalette().background,
        bottomBar = {
            if (route == "main") BottomNavigationBar(tab = tab, onSelect = { tab = it })
        }
    ) { innerPadding ->
        Box(
            Modifier.fillMaxSize().padding(innerPadding).background(fitPalette().background).then(
                if (route == "main") Modifier.pointerInput(tab) {
                    var accumulatedDrag = 0f
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            accumulatedDrag += dragAmount
                            val threshold = 88.dp.toPx()
                            if (abs(accumulatedDrag) >= threshold) {
                                val direction = if (accumulatedDrag < 0f) 1 else -1
                                val pages = AppTab.values()
                                val targetIndex = (tab.ordinal + direction).coerceIn(0, pages.lastIndex)
                                if (targetIndex != tab.ordinal) {
                                    tab = pages[targetIndex]
                                    change.consume()
                                }
                                accumulatedDrag = 0f
                            }
                        },
                        onDragEnd = { accumulatedDrag = 0f },
                        onDragCancel = { accumulatedDrag = 0f }
                    )
                } else Modifier
            )
        ) {
            when (route) {
                "onboarding" -> OnboardingScreen(
                    initialProfile = fitnessProfile,
                    initialStep = if (needsTrainingProfileSelection) 1 else 0,
                    requireTrainingProfileChoice = fitnessProfile == null || needsTrainingProfileSelection,
                    onCancel = if (fitnessProfile != null && !needsTrainingProfileSelection) {
                        {
                            repository.snoozePlanReview(7)
                            route = "main"
                        }
                    } else null,
                    onComplete = { submittedProfile ->
                        val now = System.currentTimeMillis()
                        val nextRevision = (fitnessProfile?.planRevision ?: -1) + 1
                        val savedProfile = submittedProfile.copy(
                            planCreatedAt = now,
                            planRevision = nextRevision.coerceAtLeast(0),
                            rotationWeek = if (fitnessProfile != null) fitnessProfile!!.rotationWeek + 1 else submittedProfile.rotationWeek
                        )
                        repository.saveFitnessProfile(savedProfile)
                        fitnessProfile = savedProfile
                        needsTrainingProfileSelection = false
                        val newPersonalizedPlans = SmartWorkoutGenerator.generate(savedProfile, now, logs)
                        customPlans = customPlans.filterNot { it.isPersonalized } + newPersonalizedPlans
                        repository.saveCustomPlans(customPlans)
                        skippedExercisesTodayByPlan = emptyMap()
                        exerciseSubstitutionsTodayByPlan = emptyMap()
                        nextRoutinePlanId = newPersonalizedPlans.firstOrNull()?.id
                        repository.saveNextRoutinePlanId(nextRoutinePlanId)
                        showPlanReview = false
                        route = "main"
                        tab = AppTab.HOME
                    }
                )
                "detail" -> selectedPlan?.let { plan ->
                    PlanDetailScreen(
                        plan = plan,
                        trainingPlace = fitnessProfile?.trainingPlace ?: "Academia",
                        restrictions = fitnessProfile?.restrictions.orEmpty(),
                        onBack = { sequenceNotice = null; route = "main" },
                        onDelete = if (plan.isCustom && !plan.isPersonalized && customPlans.any { it.id == plan.id }) {
                            {
                                customPlans = repository.deleteCustomPlan(customPlans, plan.id)
                                selectedPlan = null
                                route = "main"
                                tab = AppTab.WORKOUTS
                            }
                        } else null,
                        onStart = { startPlan(plan) },
                        skippedExerciseNamesToday = skippedExercisesTodayByPlan[plan.id].orEmpty(),
                        todayExerciseSubstitutions = exerciseSubstitutionsTodayByPlan[plan.id].orEmpty(),
                        onUseSimilarExerciseToday = { exerciseName, alternative ->
                            val currentSkips = skippedExercisesTodayByPlan[plan.id].orEmpty() - exerciseName
                            skippedExercisesTodayByPlan = if (currentSkips.isEmpty()) skippedExercisesTodayByPlan - plan.id else skippedExercisesTodayByPlan + (plan.id to currentSkips)
                            exerciseSubstitutionsTodayByPlan = exerciseSubstitutionsTodayByPlan + (plan.id to (exerciseSubstitutionsTodayByPlan[plan.id].orEmpty() + (exerciseName to alternative)))
                        },
                        onRestoreOriginalExerciseToday = { exerciseName ->
                            val updated = exerciseSubstitutionsTodayByPlan[plan.id].orEmpty() - exerciseName
                            exerciseSubstitutionsTodayByPlan = if (updated.isEmpty()) exerciseSubstitutionsTodayByPlan - plan.id else exerciseSubstitutionsTodayByPlan + (plan.id to updated)
                        },
                        onToggleSkipExerciseToday = { exerciseName ->
                            val current = skippedExercisesTodayByPlan[plan.id].orEmpty()
                            val updated = if (exerciseName in current) current - exerciseName else current + exerciseName
                            skippedExercisesTodayByPlan = if (updated.isEmpty()) skippedExercisesTodayByPlan - plan.id else skippedExercisesTodayByPlan + (plan.id to updated)
                            if (exerciseName !in current) {
                                val alternatives = exerciseSubstitutionsTodayByPlan[plan.id].orEmpty() - exerciseName
                                exerciseSubstitutionsTodayByPlan = if (alternatives.isEmpty()) exerciseSubstitutionsTodayByPlan - plan.id else exerciseSubstitutionsTodayByPlan + (plan.id to alternatives)
                            }
                        },
                        onGenerateNewForDay = { generateNewWorkoutForDay(plan) },
                        sequenceNotice = sequenceNotice
                    )
                }
                "session" -> selectedPlan?.let { plan ->
                    SessionScreen(
                        plan = plan,
                        startAt = sessionStart,
                        historyLogs = logs,
                        initiallySkippedExerciseNames = skippedExercisesTodayByPlan[plan.id].orEmpty(),
                        initialDraft = sessionDraft?.takeIf { it.plan.id == plan.id && it.startedAt == sessionStart },
                        onDraftChange = { draft ->
                            sessionDraft = draft
                            repository.saveSessionDraft(draft)
                        },
                        onDiscard = {
                            repository.clearSessionDraft()
                            sessionDraft = null
                            selectedPlan = customPlans.firstOrNull { it.id == plan.id } ?: plan
                            route = "detail"
                        },
                        loadSavedSetWeight = { exercise, setIndex -> repository.loadExerciseSetWeightInput(exercise, setIndex) },
                        onSaveSetWeight = { exercise, setIndex, value -> repository.saveExerciseSetWeightInput(exercise, setIndex, value) },
                        onBack = {
                            sequenceNotice = "Seu progresso ficou guardado. Toque em Começar treino para continuar."
                            selectedPlan = customPlans.firstOrNull { it.id == plan.id } ?: plan
                            route = "detail"
                        },
                        onFinish = { log ->
                            skippedExercisesTodayByPlan = skippedExercisesTodayByPlan - plan.id
                            exerciseSubstitutionsTodayByPlan = exerciseSubstitutionsTodayByPlan - plan.id
                            repository.saveLog(log)
                            repository.clearSessionDraft()
                            sessionDraft = null
                            logs = repository.loadLogs()
                            val routine = WorkoutSequence.ordered(customPlans)
                            val inRoutine = routine.any { it.id == plan.id }
                            val pendingPlan = routine.firstOrNull { it.id == plan.id }
                                ?: routine.firstOrNull { it.id == nextRoutinePlanId } ?: routine.firstOrNull()
                            val finishedPosition = pendingPlan?.let { routine.indexOfFirst { candidate -> candidate.id == it.id } } ?: -1
                            val finishedFullCycle = routine.isNotEmpty() && finishedPosition == routine.lastIndex
                            val canRotate = inRoutine && finishedFullCycle &&
                                fitnessProfile?.daysPerWeek in 2..6 &&
                                routine.none { it.isModified }

                            if (canRotate) {
                                val currentProfile = requireNotNull(fitnessProfile)
                                val nextProfile = currentProfile.copy(rotationWeek = currentProfile.rotationWeek + 1)
                                val nextPlans = SmartWorkoutGenerator.alignAfter(
                                    plan,
                                    SmartWorkoutGenerator.generate(nextProfile, System.currentTimeMillis(), logs)
                                )
                                if (nextPlans.size == nextProfile.daysPerWeek.coerceIn(2, 6)) {
                                    repository.saveFitnessProfile(nextProfile)
                                    fitnessProfile = nextProfile
                                    customPlans = customPlans.filterNot { it.isPersonalized } + nextPlans
                                    repository.saveCustomPlans(customPlans)
                                    skippedExercisesTodayByPlan = emptyMap()
                                    exerciseSubstitutionsTodayByPlan = emptyMap()
                                    selectedPlan = nextPlans.first()
                                    nextRoutinePlanId = nextPlans.first().id
                                    repository.saveNextRoutinePlanId(nextRoutinePlanId)
                                    sequenceNotice = "Semana concluída. A distribuição foi ajustada para equilibrar a frequência dos grupos musculares no próximo ciclo. Próximo: ${nextPlans.first().name}."
                                    route = "detail"
                                    tab = AppTab.WORKOUTS
                                } else {
                                    sequenceNotice = null
                                    route = "main"
                                    tab = AppTab.HOME
                                }
                            } else {
                                val nextPlan = pendingPlan?.takeIf { inRoutine }?.let { WorkoutSequence.nextAfter(it, customPlans) }
                                if (nextPlan != null) {
                                    nextRoutinePlanId = nextPlan.id
                                    repository.saveNextRoutinePlanId(nextPlan.id)
                                    selectedPlan = nextPlan
                                    sequenceNotice = if (finishedFullCycle) {
                                        "${plan.name} concluído. Suas fichas personalizadas foram preservadas e a sequência recomeça por ${nextPlan.name}."
                                    } else "${plan.name} concluído. Próximo: ${nextPlan.name}."
                                    route = "detail"
                                    tab = AppTab.WORKOUTS
                                } else {
                                    sequenceNotice = null
                                    route = "main"
                                    tab = AppTab.HOME
                                }
                            }
                        }
                    )
                }
                "routine-builder" -> WeeklyRoutineBuilderScreen(
                    plans = WorkoutSequence.ordered(customPlans),
                    daysPerWeek = fitnessProfile?.daysPerWeek ?: WorkoutSequence.ordered(customPlans).size,
                    preferredRestDay = fitnessProfile?.preferredRestDay ?: "Domingo",
                    fixedRestDays = fitnessProfile?.let {
                        WorkoutSequence.normalizeRestDays(it.daysPerWeek, it.fixedRestDays, it.preferredRestDay)
                    } ?: WorkoutSequence.defaultRestDays(WorkoutSequence.ordered(customPlans).size.coerceIn(2, 6)),
                    onBack = { route = "main"; tab = AppTab.WORKOUTS },
                    onEditDay = { dayPlan ->
                        planBeingRebuilt = dayPlan
                        createReturnRoute = "routine-builder"
                        route = "create"
                    },
                    onDone = { route = "main"; tab = AppTab.WORKOUTS }
                )
                "create" -> CreateWorkoutScreen(
                    initialPlan = planBeingRebuilt,
                    preselectExisting = createReturnRoute == "routine-builder",
                    onBack = {
                        val previous = planBeingRebuilt
                        val target = createReturnRoute
                        planBeingRebuilt = null
                        if (target == "detail" && previous != null) selectedPlan = previous
                        route = target
                        if (target == "main") tab = AppTab.WORKOUTS
                    },
                    onSave = { plan ->
                        val original = planBeingRebuilt
                        val savedPlan = if (original != null) {
                            plan.copy(
                                id = if (original.isPersonalized || original.isCustom) original.id else "edited-${original.id}",
                                isPersonalized = original.isPersonalized,
                                isCustom = true,
                                isModified = true,
                                                )
                        } else plan
                        customPlans = if (original != null) {
                            customPlans.filterNot { it.id == original.id || it.id == savedPlan.id } + savedPlan
                        } else {
                            customPlans + savedPlan
                        }
                        repository.saveCustomPlans(customPlans)
                        selectedPlan = savedPlan
                        val target = createReturnRoute
                        planBeingRebuilt = null
                        route = if (target == "routine-builder") "routine-builder" else "detail"
                        tab = AppTab.WORKOUTS
                    }
                )
                else -> when (tab) {
                    AppTab.HOME -> HomeScreen(
                        profileName = profileName,
                        fitnessProfile = fitnessProfile,
                        plans = customPlans.filter { it.isPersonalized } + WorkoutCatalog.builtInPlans + customPlans.filterNot { it.isPersonalized },
                        weeklyPlans = WorkoutSequence.ordered(customPlans),
                        logs = logs,
                        nextRoutinePlanId = nextRoutinePlanId,
                        onPlan = ::openPlan,
                        onSkipWorkout = ::skipPlannedWorkout,
                        onSeeWorkouts = { tab = AppTab.WORKOUTS }
                    )
                    AppTab.WORKOUTS -> WorkoutLibraryScreen(
                        plans = customPlans + WorkoutCatalog.builtInPlans,
                        weeklyPlans = WorkoutSequence.ordered(customPlans),
                        daysPerWeek = fitnessProfile?.daysPerWeek ?: WorkoutSequence.ordered(customPlans).size,
                        preferredRestDay = fitnessProfile?.preferredRestDay ?: "Domingo",
                        fixedRestDays = fitnessProfile?.let {
                            WorkoutSequence.normalizeRestDays(it.daysPerWeek, it.fixedRestDays, it.preferredRestDay)
                        } ?: WorkoutSequence.defaultRestDays(WorkoutSequence.ordered(customPlans).size.coerceIn(2, 6)),
                        logs = logs,
                        pointerId = nextRoutinePlanId,
                        lastResolvedDate = repository.loadLastWorkoutResolvedDate(),
                        onPlan = ::openPlan,
                        onCreate = {
                            planBeingRebuilt = null
                            createReturnRoute = "main"
                            route = "create"
                        },
                        onGenerateRoutine = { showGenerateRoutineConfirmation = true },
                        onBuildRoutine = { route = "routine-builder" }
                    )
                    AppTab.PROGRESS -> ProgressScreen(
                        logs = logs,
                        weightEntries = weightEntries,
                        onSaveWeight = { value ->
                            repository.saveMonthlyWeight(value)
                            weightEntries = repository.loadWeightEntries()
                        }
                    )
                    AppTab.PROFILE -> ProfileScreen(
                        name = profileName,
                        logsCount = logs.size,
                        customCount = customPlans.size,
                        profile = fitnessProfile,
                        photoPath = profilePhotoPath,
                        photoRefreshToken = profilePhotoRefreshToken,
                        onPhotoSelected = { uri ->
                            if (repository.saveProfilePhoto(appContentResolver, uri)) {
                                profilePhotoPath = repository.profilePhotoPath()
                                profilePhotoRefreshToken = System.currentTimeMillis()
                            }
                        },
                        onPhotoRemove = {
                            repository.deleteProfilePhoto()
                            profilePhotoPath = null
                            profilePhotoRefreshToken = System.currentTimeMillis()
                        },
                        isDarkTheme = isDarkTheme,
                        onThemeChange = onThemeChange,
                        onEditPlan = { route = "onboarding" },
                        onNameSave = {
                            profileName = it
                            repository.saveProfileName(it)
                        },
                        onClearHistory = { showClearHistory = true },
                        onExportBackup = { uri ->
                            val saved = runCatching {
                                appContentResolver.openOutputStream(uri, "wt")!!.use { it.write(repository.exportBackup().toByteArray()) }
                            }.isSuccess
                            Toast.makeText(appContext, if (saved) "Backup salvo." else "Não foi possível salvar o backup.", Toast.LENGTH_LONG).show()
                        },
                        onImportBackup = { uri ->
                            val restored = runCatching {
                                appContentResolver.openInputStream(uri)!!.use { repository.importBackup(it.readBytes().decodeToString()) }
                            }.getOrDefault(false)
                            Toast.makeText(appContext, if (restored) "Dados restaurados." else "Arquivo de backup inválido.", Toast.LENGTH_LONG).show()
                            if (restored) onDataRestored()
                        }
                    )
                }
            }
        }
    }

    if (showGenerateRoutineConfirmation) {
        AlertDialog(
            onDismissRequest = { showGenerateRoutineConfirmation = false },
            containerColor = fitPalette().panel,
            title = { Text("Gerar uma nova semana?", color = fitPalette().text, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "O aplicativo criará uma nova ficha para cada dia de treino, respeitando seu perfil, objetivo, frequência, local, restrições e dias de descanso. As fichas personalizadas atuais, inclusive as que você editou, serão substituídas. Os dias de descanso serão mantidos.",
                    color = fitPalette().muted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showGenerateRoutineConfirmation = false
                    generateWholePersonalizedRoutine()
                }) { Text("Gerar nova semana", color = fitPalette().accent, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showGenerateRoutineConfirmation = false }) {
                    Text("Cancelar", color = fitPalette().text)
                }
            }
        )
    }

    if (showClearHistory) {
        AlertDialog(
            onDismissRequest = { showClearHistory = false },
            containerColor = fitPalette().panel,
            title = { Text("Apagar histórico?", color = fitPalette().text, fontWeight = FontWeight.Bold) },
            text = { Text("Todos os treinos concluídos serão removidos deste aparelho. Suas fichas personalizadas serão mantidas.", color = fitPalette().muted) },
            confirmButton = {
                TextButton(onClick = {
                    repository.clearHistory()
                    logs = emptyList()
                    showClearHistory = false
                }) { Text("Apagar", color = fitPalette().red) }
            },
            dismissButton = { TextButton(onClick = { showClearHistory = false }) { Text("Cancelar", color = fitPalette().text) } }
        )
    }

    // Capture delegated Compose state in a stable local value so Kotlin can smart-cast it.
    val reviewProfile = fitnessProfile
    if (showPlanReview && reviewProfile != null && route == "main") {
        AlertDialog(
            onDismissRequest = {
                repository.snoozePlanReview(7)
                showPlanReview = false
            },
            containerColor = fitPalette().panel,
            title = { Text("Hora de revisar seu treino", color = fitPalette().text, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Já se passaram seis meses desde a criação da sua ficha. ${when (reviewProfile.goal) {
                        com.lonelyfit.app.data.FitnessGoals.STRENGTH -> "A revisão vai priorizar a evolução de carga nos movimentos compostos principais."
                        com.lonelyfit.app.data.FitnessGoals.HYPERTROPHY -> "A revisão vai avaliar volume semanal por grupo muscular e evolução de cargas e repetições."
                        com.lonelyfit.app.data.FitnessGoals.FAT_LOSS, com.lonelyfit.app.data.FitnessGoals.DEFINITION -> "A revisão vai considerar aderência, cardio realizado e a tendência mensal do peso apenas como contexto."
                        com.lonelyfit.app.data.FitnessGoals.CONDITIONING -> "A revisão vai observar a evolução da duração do cardio e das repetições."
                        else -> "A revisão vai priorizar constância, aderência, mobilidade e equilíbrio, sem pressionar a progressão de carga."
                    }} Quer revisar seus dados e gerar um novo treino?",
                    color = fitPalette().muted
                )
            },
            confirmButton = {
                TextButton(onClick = { showPlanReview = false; route = "onboarding" }) {
                    Text("Recomendar novo treino", color = fitPalette().accent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    repository.markPlanReviewKept()
                    fitnessProfile = repository.loadFitnessProfile()
                    showPlanReview = false
                }) { Text("Manter treino atual", color = fitPalette().text) }
            }
        )
    }
}

@Composable
private fun BottomNavigationBar(tab: AppTab, onSelect: (AppTab) -> Unit) {
    Surface(color = fitPalette().panel, tonalElevation = 0.dp, shadowElevation = 12.dp) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(AppTab.HOME, tab, Icons.Default.Home, onSelect)
            BottomNavItem(AppTab.WORKOUTS, tab, Icons.Default.FitnessCenter, onSelect)
            BottomNavItem(AppTab.PROGRESS, tab, Icons.Default.ShowChart, onSelect)
            BottomNavItem(AppTab.PROFILE, tab, Icons.Default.Person, onSelect)
        }
    }
}

@Composable
private fun BottomNavItem(
    item: AppTab,
    selected: AppTab,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onSelect: (AppTab) -> Unit
) {
    val active = item == selected
    Column(
        Modifier.clip(RoundedCornerShape(14.dp)).clickable { onSelect(item) }.padding(horizontal = 13.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, contentDescription = item.title, tint = if (active) fitPalette().accent else fitPalette().muted, modifier = Modifier.size(21.dp))
        Text(item.title, color = if (active) fitPalette().accent else fitPalette().muted, fontSize = 10.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
private fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.size(38.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = fitPalette().text)
            }
            Spacer(Modifier.width(8.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = fitPalette().text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            if (subtitle != null) Text(subtitle, color = fitPalette().muted, fontSize = 12.sp)
        }
        trailing?.invoke()
    }
}

@Composable
private fun BrandMark() {
    Box(
        Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(fitPalette().accent),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Default.FitnessCenter, contentDescription = "Lonely Fit", tint = fitPalette().accentContent, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun HomeScreen(
    profileName: String,
    fitnessProfile: FitnessProfile?,
    plans: List<WorkoutPlan>,
    weeklyPlans: List<WorkoutPlan>,
    logs: List<WorkoutLog>,
    nextRoutinePlanId: String?,
    onPlan: (WorkoutPlan) -> Unit,
    onSkipWorkout: (WorkoutPlan) -> Unit,
    onSeeWorkouts: () -> Unit
) {
    var skipHomePlanConfirmation by remember { mutableStateOf<WorkoutPlan?>(null) }
    val weeklyCount = logs.count { System.currentTimeMillis() - it.startedAt < 7L * 24 * 60 * 60 * 1000 }
    val totalMinutes = logs.sumOf { it.durationMinutes }
    val scheduledCount = fitnessProfile?.daysPerWeek?.coerceIn(2, 6) ?: weeklyPlans.size
    val scheduledUpcoming = WorkoutSequence.upcomingPlans(weeklyPlans, nextRoutinePlanId, limit = scheduledCount)
    val featured = scheduledUpcoming.firstOrNull()
        ?: plans.firstOrNull { it.id == nextRoutinePlanId && it.isPersonalized }
        ?: plans.firstOrNull { it.isPersonalized }
        ?: plans.firstOrNull()
        ?: WorkoutCatalog.builtInPlans.first()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 18.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            BrandMark()
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("LONELY FIT", color = fitPalette().accent, fontSize = 14.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text("Seu ritmo. Sua evolução.", color = fitPalette().muted, fontSize = 11.sp)
            }
            Box(Modifier.clip(CircleShape).background(fitPalette().panelRaised).padding(horizontal = 12.dp, vertical = 9.dp)) {
                Text("LF", color = fitPalette().accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            Text("Olá, $profileName 👋", color = fitPalette().text, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Pronto para dar mais um passo?", color = fitPalette().muted, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
            if (fitnessProfile != null) {
                Text("FOCO ATUAL · ${fitnessProfile.goal}", color = fitPalette().blue, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 7.dp))
            }
            Spacer(Modifier.height(18.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = fitPalette().panelRaised),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("PRÓXIMO TREINO DA SUA SEMANA", color = fitPalette().accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Spacer(Modifier.weight(1f))
                        Text("${featured.durationMinutes} MIN", color = fitPalette().muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(featured.name, color = fitPalette().text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(featured.description, color = fitPalette().muted, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 6.dp))
                    Text("VAI TREINAR", color = fitPalette().muted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp, modifier = Modifier.padding(top = 9.dp, bottom = 3.dp))
                    WorkoutMuscleGroupTags(featured.exercises, compact = true)
                    Spacer(Modifier.height(15.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallTag(featured.level)
                        SmallTag("${featured.exercises.size} exercícios")
                        SmallTag(featured.goal)
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onPlan(featured) },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = fitPalette().accent, contentColor = fitPalette().accentContent)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Ver treino", fontWeight = FontWeight.Bold)
                        }
                        if (featured.isPersonalized) {
                            OutlinedButton(
                                onClick = { skipHomePlanConfirmation = featured },
                                modifier = Modifier.height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Text("Pular", color = fitPalette().red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("TREINOS NA SEMANA", weeklyCount.toString(), "meta: ${fitnessProfile?.daysPerWeek ?: 3} por semana", Icons.Default.LocalFireDepartment, Modifier.weight(1f))
                MetricCard("TEMPO TREINADO", formatMinutes(totalMinutes), "tempo acumulado", Icons.Default.Timer, Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))
            SectionHeading("Na sequência da sua distribuição", "Ver semana", onSeeWorkouts)
            Spacer(Modifier.height(10.dp))
            val followingPlans = scheduledUpcoming.drop(1)
            if (followingPlans.isEmpty()) {
                EmptyState(
                    "Sua distribuição está pronta",
                    "O próximo treino programado aparece no destaque acima. Abra a semana para conferir os dias de treino e descanso."
                )
            } else {
                followingPlans.forEach { plan ->
                    WorkoutListCard(
                        plan = plan,
                        onClick = { onPlan(plan) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(9.dp))
                }
            }
            Spacer(Modifier.height(16.dp))
            SectionHeading("Atividade recente", null, null)
            Spacer(Modifier.height(10.dp))
            if (logs.isEmpty()) {
                EmptyState("Seu histórico começa aqui", "Conclua um treino para acompanhar seu ritmo e volume ao longo do tempo.")
            } else {
                logs.take(2).forEach { LogCard(it) }
            }
        }
    }
    val pendingHomeSkip = skipHomePlanConfirmation
    if (pendingHomeSkip != null) {
        AlertDialog(
            onDismissRequest = { skipHomePlanConfirmation = null },
            containerColor = fitPalette().panel,
            title = { Text("Pular treino de hoje?", color = fitPalette().text, fontWeight = FontWeight.Bold) },
            text = { Text("${pendingHomeSkip.name} será pulado sem entrar no histórico. A próxima ficha da distribuição será exibida.", color = fitPalette().muted) },
            confirmButton = {
                TextButton(onClick = {
                    skipHomePlanConfirmation = null
                    onSkipWorkout(pendingHomeSkip)
                }) { Text("Pular treino", color = fitPalette().red, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { skipHomePlanConfirmation = null }) { Text("Cancelar", color = fitPalette().text) } }
        )
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    note: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = fitPalette().panel), shape = RoundedCornerShape(17.dp)) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = fitPalette().accent, modifier = Modifier.size(19.dp))
            Spacer(Modifier.height(13.dp))
            Text(value, color = fitPalette().text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(label, color = fitPalette().muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
            Text(note, color = fitPalette().muted, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun SectionHeading(title: String, action: String?, onAction: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = fitPalette().text, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) {
            TextButton(onClick = onAction, contentPadding = PaddingValues(0.dp)) {
                Text(action, color = fitPalette().accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = fitPalette().accent, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun WorkoutLibraryScreen(
    plans: List<WorkoutPlan>,
    weeklyPlans: List<WorkoutPlan> = emptyList(),
    daysPerWeek: Int = weeklyPlans.size,
    preferredRestDay: String = "Domingo",
    fixedRestDays: List<String> = emptyList(),
    logs: List<WorkoutLog> = emptyList(),
    pointerId: String? = null,
    lastResolvedDate: String? = null,
    onPlan: (WorkoutPlan) -> Unit,
    onCreate: () -> Unit,
    onGenerateRoutine: () -> Unit,
    onBuildRoutine: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Todos") }
    val categories = listOf("Todos", "Iniciante", "Intermediário", "Avançado", "Sem equipamentos", "Personalizados")
    val filtered = plans.filter { plan ->
        val matchesSearch = plan.name.contains(search, true) || plan.goal.contains(search, true) || plan.split.contains(search, true)
        val matchesCategory = when (category) {
            "Todos" -> true
            "Sem equipamentos" -> plan.split == "Sem equipamentos"
            "Personalizados" -> plan.isPersonalized || plan.isCustom
            else -> plan.level == category
        }
        matchesSearch && matchesCategory
    }

    // One vertical scroll owns the entire library, including its weekly overview.
    // This avoids the cramped nested-scroll layout where only the workout cards moved.
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "library-header") {
            ScreenHeader("Biblioteca de treinos", "Treinos prontos e personalizados salvos neste aparelho")
        }
        if (weeklyPlans.isNotEmpty()) {
            item(key = "weekly-distribution") {
                WeeklyDistributionCard(
                    plans = weeklyPlans,
                    daysPerWeek = daysPerWeek,
                    preferredRestDay = preferredRestDay,
                    fixedRestDays = fixedRestDays,
                    logs = logs,
                    pointerId = pointerId,
                    lastResolvedDate = lastResolvedDate,
                    onPlan = onPlan,
                    onGenerateRoutine = onGenerateRoutine,
                    onBuildRoutine = onBuildRoutine
                )
            }
        }
        item(key = "library-search") {
            Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text("Buscar treino ou objetivo", color = fitPalette().muted, fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = fitPalette().muted) },
                    shape = RoundedCornerShape(13.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = onCreate, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = fitPalette().accent, contentColor = fitPalette().accentContent), contentPadding = PaddingValues(horizontal = 13.dp, vertical = 14.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Criar", modifier = Modifier.size(19.dp))
                }
            }
        }
        item(key = "library-filters") {
            Row(Modifier.fillMaxWidth().padding(start = 20.dp, top = 0.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                categories.forEach { item ->
                    FilterChip(
                        selected = category == item,
                        onClick = { category = item },
                        label = { Text(item, fontSize = 11.sp) },
                        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                            selectedContainerColor = fitPalette().accent,
                            selectedLabelColor = fitPalette().accentContent,
                            labelColor = fitPalette().muted,
                            containerColor = fitPalette().panel
                        ),
                        border = androidx.compose.material3.FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = category == item,
                            borderColor = fitPalette().line,
                            selectedBorderColor = fitPalette().accent
                        )
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item(key = "library-empty") {
                EmptyState("Nenhum treino encontrado", "Tente outra busca ou crie uma ficha personalizada.", Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            }
        } else {
            items(filtered, key = { it.id }) { plan ->
                WorkoutListCard(
                    plan = plan,
                    onClick = { onPlan(plan) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }


}


@Composable
private fun WeeklyDistributionCard(
    plans: List<WorkoutPlan>,
    daysPerWeek: Int,
    preferredRestDay: String,
    fixedRestDays: List<String>,
    logs: List<WorkoutLog>,
    pointerId: String?,
    lastResolvedDate: String?,
    onPlan: (WorkoutPlan) -> Unit,
    onGenerateRoutine: () -> Unit,
    onBuildRoutine: () -> Unit
) {
    if (plans.isEmpty()) return
    val orderedPlans = WorkoutSequence.ordered(plans)
    val normalizedRestDays = WorkoutSequence.normalizeRestDays(daysPerWeek, fixedRestDays, preferredRestDay)
    val slots = WorkoutSequence.projectWeek(
        today = java.time.LocalDate.now(), plans = plans, pointerId = pointerId,
        fixedRestDays = normalizedRestDays, lastResolvedDate = lastResolvedDate, logs = logs,
        daysPerWeek = daysPerWeek, preferredRestDay = preferredRestDay
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = fitPalette().panelRaised),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(13.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "CALENDÁRIO DA ROTINA",
                        color = fitPalette().accent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        "Sua programação semanal",
                        color = fitPalette().muted,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                }
                Surface(
                    color = fitPalette().accent.copy(alpha = 0.13f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        "${daysPerWeek.coerceIn(2, 6)} TREINOS/SEMANA",
                        color = fitPalette().accent,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                "VISÃO SEMANAL",
                color = fitPalette().muted,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(bottom = 7.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                slots.forEach { slot ->
                    val plan = slot.plan
                    val planNumber = if (plan == null) null else orderedPlans.indexOfFirst { it.id == plan.id } + 1
                    WeeklyCalendarDayTile(
                        slot = slot,
                        planNumber = planNumber,
                        modifier = Modifier.weight(1f),
                        onPlan = onPlan
                    )
                }
            }

            Spacer(Modifier.height(13.dp))
            Button(
                onClick = onGenerateRoutine,
                modifier = Modifier.fillMaxWidth().height(45.dp),
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = fitPalette().accent,
                    contentColor = fitPalette().accentContent
                )
            ) {
                Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
                Text("Gerar novo treino geral", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onBuildRoutine,
                modifier = Modifier.fillMaxWidth().padding(top = 7.dp).height(43.dp),
                shape = RoundedCornerShape(11.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = fitPalette().accent, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
                Text("Montar treino personalizado", color = fitPalette().accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WeeklyCalendarDayTile(
    slot: com.lonelyfit.app.data.WeeklyWorkoutSlot,
    planNumber: Int?,
    modifier: Modifier = Modifier,
    onPlan: (WorkoutPlan) -> Unit
) {
    val plan = slot.plan
    val isTrainingDay = plan != null
    val tileBackground = if (isTrainingDay) {
        fitPalette().accent.copy(alpha = 0.10f)
    } else {
        fitPalette().panel
    }
    val tileBorder = if (isTrainingDay) fitPalette().accent.copy(alpha = 0.55f) else fitPalette().line

    Column(
        modifier = modifier
            .height(91.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(tileBackground)
            .border(1.dp, tileBorder, RoundedCornerShape(10.dp))
            .then(if (plan != null) Modifier.clickable { onPlan(plan) } else Modifier)
            .padding(horizontal = 2.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            slot.weekday.take(3).uppercase(Locale.forLanguageTag("pt-BR")),
            color = if (isTrainingDay) fitPalette().accent else fitPalette().muted,
            fontSize = 7.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.1.sp,
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .size(23.dp)
                .clip(CircleShape)
                .background(if (isTrainingDay) fitPalette().accent else fitPalette().panelRaised),
            contentAlignment = Alignment.Center
        ) {
            Text(
                planNumber?.toString()?.padStart(2, '0') ?: "·",
                color = if (isTrainingDay) fitPalette().accentContent else fitPalette().muted,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = if (plan != null) weeklyCalendarFocusLabel(plan.name) else if (slot.isRestDay) "FOLGA" else slot.status,
            color = if (isTrainingDay) fitPalette().text else fitPalette().muted,
            fontSize = 6.2.sp,
            lineHeight = 7.5.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(slot.status, color = if (slot.status == "FEITO") fitPalette().accent else fitPalette().muted, fontSize = 5.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

private fun weeklyCalendarFocusLabel(planName: String): String {
    val normalized = planName.lowercase(Locale.forLanguageTag("pt-BR"))
    return when {
        "costas" in normalized && "tríceps" in normalized -> "COSTAS\nTRÍCEPS"
        "costas" in normalized && "ombro" in normalized -> "COSTAS\nOMBROS"
        "costas" in normalized -> "COSTAS\nBÍCEPS"
        "peito" in normalized && "bíceps" in normalized -> "PEITO\nBÍCEPS"
        "peito" in normalized && "tríceps" in normalized -> "PEITO\nTRÍCEPS"
        "peito" in normalized -> "PEITO\nOMBROS"
        "pernas" in normalized || "perna" in normalized -> "PERNAS"
        "ombro" in normalized && ("braço" in normalized || "braços" in normalized) -> "OMBROS\nBRAÇOS"
        "ombro" in normalized -> "OMBROS"
        "abdômen" in normalized || "abdomen" in normalized -> "ABDÔMEN"
        else -> planName.uppercase(Locale.forLanguageTag("pt-BR")).take(12)
    }
}

@Composable
private fun WeeklyRoutineBuilderScreen(
    plans: List<WorkoutPlan>,
    daysPerWeek: Int,
    preferredRestDay: String,
    fixedRestDays: List<String>,
    onBack: () -> Unit,
    onEditDay: (WorkoutPlan) -> Unit,
    onDone: () -> Unit
) {
    val slots = WorkoutSequence.weeklySlots(plans, daysPerWeek, preferredRestDay, fixedRestDays)
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            "Montar treino personalizado",
            "Escolha os exercícios que fará em cada dia",
            onBack
        )
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = fitPalette().panelRaised),
                shape = RoundedCornerShape(13.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(13.dp)) {
                    Text("SUA SEMANA", color = fitPalette().accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text(
                        "Personalize cada ficha separadamente. Os dias de descanso permanecem fixos e a ordem da semana será preservada.",
                        color = fitPalette().muted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }
            }
            slots.forEach { slot ->
                val plan = slot.plan
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (slot.isRestDay) fitPalette().panelRaised else fitPalette().panel),
                    shape = RoundedCornerShape(13.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                slot.weekday.uppercase(Locale.forLanguageTag("pt-BR")),
                                color = fitPalette().accent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                                modifier = Modifier.weight(1f)
                            )
                            if (slot.isRestDay) {
                                SmallTag("DESCANSO FIXO")
                            } else if (plan != null) {
                                SmallTag("${plan.exercises.size} exercícios")
                            }
                        }
                        if (plan != null) {
                            Text(plan.name, color = fitPalette().text, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 5.dp))
                            WorkoutMuscleGroupTags(plan.exercises, compact = true, modifier = Modifier.padding(top = 6.dp))
                            Text(
                                "${plan.durationMinutes} min · ${plan.goal}",
                                color = fitPalette().muted,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(top = 5.dp)
                            )
                            OutlinedButton(
                                onClick = { onEditDay(plan) },
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(40.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = fitPalette().accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Montar / editar ficha de ${slot.weekday}", color = fitPalette().accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text(
                                "Dia reservado para recuperação. Nenhuma ficha será criada aqui.",
                                color = fitPalette().muted,
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Surface(color = fitPalette().background) {
            Button(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp).height(49.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = fitPalette().accent, contentColor = fitPalette().accentContent)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(7.dp))
                Text("Concluir montagem da semana", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WorkoutListCard(plan: WorkoutPlan, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = fitPalette().panel),
        shape = RoundedCornerShape(17.dp)
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(43.dp).clip(RoundedCornerShape(13.dp)).background(fitPalette().panelRaised), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = fitPalette().accent, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(plan.name, color = fitPalette().text, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    "${plan.split}  •  ${plan.level}",
                    color = fitPalette().muted,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(top = 4.dp),
                    maxLines = 2
                )
                Text("VAI TREINAR", color = fitPalette().muted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp, modifier = Modifier.padding(top = 6.dp, bottom = 3.dp))
                WorkoutMuscleGroupTags(plan.exercises, compact = true)
                Text("${plan.exercises.size} exercícios  •  ${plan.durationMinutes} min  •  ${plan.goal}", color = fitPalette().muted, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = "Abrir treino", tint = fitPalette().muted)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkoutMuscleGroupTags(
    exercises: List<ExerciseSpec>,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val groups = WorkoutMuscleGroups.labels(exercises)
    if (groups.isEmpty()) return

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
    ) {
        groups.forEach { group ->
            Box(
                Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(fitPalette().panel)
                    .border(1.dp, fitPalette().line, RoundedCornerShape(7.dp))
                    .padding(horizontal = if (compact) 6.dp else 8.dp, vertical = if (compact) 3.dp else 5.dp)
            ) {
                Text(
                    group,
                    color = fitPalette().accent,
                    fontSize = if (compact) 8.sp else 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SmallTag(text: String) {
    Box(Modifier.clip(RoundedCornerShape(7.dp)).background(fitPalette().panel).padding(horizontal = 8.dp, vertical = 5.dp)) {
        Text(text, color = fitPalette().muted, fontSize = 9.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

@Composable
private fun PlanDetailScreen(
    plan: WorkoutPlan,
    trainingPlace: String,
    restrictions: List<String>,
    onBack: () -> Unit,
    onDelete: (() -> Unit)? = null,
    onStart: () -> Unit,
    skippedExerciseNamesToday: Set<String>,
    todayExerciseSubstitutions: Map<String, ExerciseSpec>,
    onUseSimilarExerciseToday: (String, ExerciseSpec) -> Unit,
    onRestoreOriginalExerciseToday: (String) -> Unit,
    onToggleSkipExerciseToday: (String) -> Unit,
    onGenerateNewForDay: () -> Unit,
    sequenceNotice: String? = null
) {
    var swapDialogIndex by remember(plan.id) { mutableStateOf<Int?>(null) }
    var showRegenerateDayConfirmation by remember(plan.id) { mutableStateOf(false) }
    var showDeleteConfirmation by remember(plan.id) { mutableStateOf(false) }
    val restrictedNames = plan.exercises
        .filterNot { PersonalizedWorkoutGenerator.allowedByRestrictions(it, restrictions) }
        .map { it.name }
    val remainingExercisesToday = plan.exercises.count { it.name !in skippedExerciseNamesToday }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(plan.name, "${plan.split}  •  ${plan.level}", onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            if (!sequenceNotice.isNullOrBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = fitPalette().panelRaised),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = fitPalette().accent, modifier = Modifier.size(19.dp))
                        Text(sequenceNotice, color = fitPalette().text, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(start = 9.dp))
                    }
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = fitPalette().panelRaised),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        plan.goal.uppercase(Locale.forLanguageTag("pt-BR")),
                        color = fitPalette().accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        plan.description,
                        color = fitPalette().text,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    if (WorkoutMuscleGroups.labels(plan.exercises).isNotEmpty()) {
                        Text(
                            "O QUE VAMOS TREINAR",
                            color = fitPalette().muted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(top = 13.dp, bottom = 2.dp)
                        )
                        WorkoutMuscleGroupTags(plan.exercises)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 14.dp).horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InfoPill("${plan.durationMinutes} min", Icons.Default.Timer)
                        InfoPill("${plan.exercises.size} exercícios", Icons.Default.FitnessCenter)
                        InfoPill(plan.days, Icons.Default.CalendarMonth)
                    }
                }
            }
            if (restrictedNames.isNotEmpty()) {
                Text(
                    "Atenção: ${restrictedNames.joinToString(", ")} não combina com as restrições do seu perfil. Use Exercício similar ou Pular.",
                    color = fitPalette().red, fontSize = 11.sp, lineHeight = 16.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
            if (onDelete != null) {
                TextButton(onClick = { showDeleteConfirmation = true }) {
                    Text("Excluir esta ficha", color = fitPalette().red, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            SectionHeading("Exercícios da sessão", "${plan.exercises.sumOf { it.sets }} séries", null)
            if (plan.isPersonalized) {
                OutlinedButton(
                    onClick = { showRegenerateDayConfirmation = true },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Shuffle, contentDescription = null, tint = fitPalette().accent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Gerar novo treino para este dia", color = fitPalette().accent, fontSize = 9.sp, maxLines = 2, lineHeight = 11.sp)
                }
            }
            Spacer(Modifier.height(10.dp))
            plan.exercises.forEachIndexed { index, exercise ->
                val todayAlternative = todayExerciseSubstitutions[exercise.name]
                ExerciseOverviewCard(
                    number = index + 1,
                    exercise = todayAlternative ?: exercise,
                    originalExerciseName = todayAlternative?.let { exercise.name },
                    onSimilar = { swapDialogIndex = index },
                    onRestoreOriginal = { onRestoreOriginalExerciseToday(exercise.name) },
                    isSkippedToday = exercise.name in skippedExerciseNamesToday,
                    onToggleSkipToday = { onToggleSkipExerciseToday(exercise.name) }
                )
                Spacer(Modifier.height(12.dp))
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = fitPalette().panel),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Dica: faça um aquecimento geral e séries leves de preparação antes das cargas de trabalho. Ajuste volume, carga e amplitude ao seu nível e às orientações do profissional que acompanha você.",
                    color = fitPalette().muted,
                    fontSize = 11.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
        }
        Surface(color = fitPalette().background) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
                Button(
                    onClick = onStart,
                    enabled = remainingExercisesToday > 0,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = fitPalette().accent, contentColor = fitPalette().accentContent)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(7.dp))
                    Text(
                        if (skippedExerciseNamesToday.isEmpty()) "Começar treino"
                        else "Começar treino · $remainingExercisesToday exercícios",
                        fontWeight = FontWeight.Bold
                    )
                }
                if (remainingExercisesToday == 0) {
                    Text(
                        "Todos os exercícios foram marcados para pular hoje. Marque pelo menos um para incluir nesta sessão.",
                        color = fitPalette().muted,
                        fontSize = 9.sp,
                        lineHeight = 13.sp,
                        modifier = Modifier.fillMaxWidth().padding(top = 5.dp)
                    )
                }
            }
        }
    }

    if (showDeleteConfirmation && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            containerColor = fitPalette().panel,
            title = { Text("Excluir ficha?", color = fitPalette().text, fontWeight = FontWeight.Bold) },
            text = { Text("${plan.name} será removida. O histórico de treinos é mantido.", color = fitPalette().muted) },
            confirmButton = {
                TextButton(onClick = { showDeleteConfirmation = false; onDelete() }) { Text("Excluir", color = fitPalette().red) }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirmation = false }) { Text("Cancelar", color = fitPalette().text) } }
        )
    }

    if (showRegenerateDayConfirmation) {
        AlertDialog(
            onDismissRequest = { showRegenerateDayConfirmation = false },
            containerColor = fitPalette().panel,
            title = { Text("Gerar outra ficha para este dia?", color = fitPalette().text, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Uma nova seleção de exercícios será criada mantendo o mesmo foco muscular, objetivo, local de treino e restrições. As alterações manuais desta ficha serão substituídas.",
                    color = fitPalette().muted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showRegenerateDayConfirmation = false
                    onGenerateNewForDay()
                }) { Text("Gerar novo treino", color = fitPalette().accent, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showRegenerateDayConfirmation = false }) { Text("Cancelar", color = fitPalette().muted) }
            }
        )
    }

    val swapIndex = swapDialogIndex
    val swapExercise = swapIndex?.let { plan.exercises.getOrNull(it) }
    if (swapIndex != null && swapExercise != null) {
        val alternatives = WorkoutCatalog.similarExercises(
            target = swapExercise,
            trainingPlace = trainingPlace,
            currentExercises = plan.exercises,
            restrictions = restrictions
        )
        AlertDialog(
            onDismissRequest = { swapDialogIndex = null },
            containerColor = fitPalette().panel,
            title = { Text("Exercício similar", color = fitPalette().text, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        "Alternativas para ${swapExercise.name}, que trabalham o mesmo grupo muscular e são compatíveis com ${trainingPlace.lowercase()}. A escolha vale somente para o treino de hoje.",
                        color = fitPalette().muted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    if (alternatives.isEmpty()) {
                        Text(
                            "Não encontrei outro exercício semelhante disponível para este local e as restrições selecionadas. Você pode manter o exercício atual ou fechar esta seleção.",
                            color = fitPalette().muted,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    } else {
                        alternatives.forEach { alternative ->
                            TextButton(
                                onClick = {
                                    onUseSimilarExerciseToday(
                                        swapExercise.name,
                                        alternative.copy(
                                            sets = swapExercise.sets,
                                            reps = swapExercise.reps,
                                            restSeconds = swapExercise.restSeconds
                                        )
                                    )
                                    swapDialogIndex = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.fillMaxWidth()) {
                                    Text(alternative.name, color = fitPalette().accent, fontWeight = FontWeight.Bold)
                                    Text("${alternative.muscle}  •  ${alternative.equipment}", color = fitPalette().muted, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { swapDialogIndex = null }) {
                    Text("Fechar", color = fitPalette().text)
                }
            }
        )
    }

}

@Composable
private fun InfoPill(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(Modifier.clip(RoundedCornerShape(9.dp)).background(fitPalette().panel).padding(horizontal = 8.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = fitPalette().accent, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(5.dp))
        Text(text, color = fitPalette().muted, fontSize = 9.sp, maxLines = 1)
    }
}

@Composable
private fun ExerciseOverviewCard(
    number: Int,
    exercise: ExerciseSpec,
    originalExerciseName: String? = null,
    onSimilar: () -> Unit,
    onRestoreOriginal: () -> Unit,
    isSkippedToday: Boolean,
    onToggleSkipToday: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = fitPalette().panel),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(32.dp).clip(RoundedCornerShape(9.dp)).background(fitPalette().panelRaised),
                    contentAlignment = Alignment.Center
                ) {
                    Text(number.toString().padStart(2, '0'), color = fitPalette().accent, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(exercise.name, color = fitPalette().text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("${exercise.muscle}  •  ${exercise.equipment}", color = fitPalette().muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                    if (originalExerciseName != null) {
                        Text("Alternativa de hoje para $originalExerciseName", color = fitPalette().accent, fontSize = 9.sp, modifier = Modifier.padding(top = 3.dp))
                    }
                }
            }
            Text(
                if (exercise.restSeconds == 0) "${exercise.reps} · atividade contínua" else "${exercise.sets} séries  •  ${exercise.reps} reps  •  ${exercise.restSeconds}s descanso",
                color = fitPalette().accent,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 9.dp)
            )
            Text(exercise.tip, color = fitPalette().muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 6.dp))
            ExerciseDemo(exercise, Modifier.padding(top = 12.dp))
            if (exercise.steps.isNotEmpty()) {
                Text("Como executar", color = fitPalette().text, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
                exercise.steps.forEachIndexed { index, instruction ->
                    Text("${index + 1}. $instruction", color = fitPalette().muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onSimilar,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 5.dp)
                ) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = fitPalette().accent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Exercício similar", color = fitPalette().accent, fontSize = 9.sp, maxLines = 1)
                }
                TextButton(
                    onClick = onToggleSkipToday,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 5.dp)
                ) {
                    Text(
                        if (isSkippedToday) "Incluir hoje" else "Pular",
                        color = if (isSkippedToday) fitPalette().accent else fitPalette().red,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
            if (originalExerciseName != null) {
                TextButton(
                    onClick = onRestoreOriginal,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text("Usar exercício original", color = fitPalette().muted, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
private fun LoadProgressionCard(
    recommendation: LoadProgressionRecommendation,
    modifier: Modifier = Modifier,
    onApplySuggestion: () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = fitPalette().panelRaised),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = fitPalette().accent, modifier = Modifier.size(17.dp))
                Text("SUGESTÃO DE PROGRESSÃO", color = fitPalette().accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 7.dp))
            }
            Text(
                "Nas duas últimas sessões, você fez ${recommendation.achievedFinalSetReps} repetições na última série com ${formatLoadInput(recommendation.currentLoadKg)} kg. Pode experimentar ${formatLoadInput(recommendation.suggestedLoadKg)} kg (+${String.format(Locale.forLanguageTag("pt-BR"), "%.1f", recommendation.increasePercent)}%).",
                color = fitPalette().text,
                fontSize = 10.sp,
                lineHeight = 15.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
            Text(
                "Sugestão opcional baseada no histórico. Aumente somente se mantiver a técnica, o controle e não sentir dor; caso contrário, mantenha a carga atual.",
                color = fitPalette().muted,
                fontSize = 9.sp,
                lineHeight = 14.sp,
                modifier = Modifier.padding(top = 5.dp)
            )
            Button(
                onClick = onApplySuggestion,
                modifier = Modifier.padding(top = 8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = fitPalette().accent, contentColor = fitPalette().accentContent)
            ) {
                Text("Aplicar ${formatLoadInput(recommendation.suggestedLoadKg)} kg nas séries", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun formatLoadInput(value: Double): String =
    String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')

@Composable
private fun SessionScreen(
    plan: WorkoutPlan,
    startAt: Long,
    historyLogs: List<WorkoutLog>,
    initiallySkippedExerciseNames: Set<String> = emptySet(),
    initialDraft: SessionDraft? = null,
    onDraftChange: (SessionDraft) -> Unit,
    onDiscard: () -> Unit,
    loadSavedSetWeight: (ExerciseSpec, Int) -> String?,
    onSaveSetWeight: (ExerciseSpec, Int, String) -> Unit,
    onBack: () -> Unit,
    onFinish: (WorkoutLog) -> Unit
) {
    val loadRecommendations = remember(plan.id, historyLogs) {
        plan.exercises.map { exercise -> LoadProgressionAdvisor.recommendationFor(exercise, historyLogs) }
    }
    var sets by remember(plan.id, startAt) {
        mutableStateOf(initialDraft?.rows?.map { row -> row.map { SetInput(it.weight, it.reps, it.done) } }
            ?: plan.exercises.map { exercise ->
            List(exercise.sets) { setIndex ->
                // Priority: the value typed for this exact exercise/set, then the
                // matching set from workout history (including unfinished sets).
                // The older single-load history remains a fallback for legacy logs.
                val savedInput = loadSavedSetWeight(exercise, setIndex)
                val historicalLoad = LoadProgressionAdvisor.latestWeightForSet(exercise.name, setIndex, historyLogs)
                    ?: LoadProgressionAdvisor.latestCompletedWeight(exercise.name, historyLogs)
                SetInput(
                    weight = savedInput ?: historicalLoad?.let(::formatLoadInput) ?: "0",
                    reps = exercise.reps.substringBefore("–").substringBefore(" ").toIntOrNull()?.toString() ?: "10"
                )
            }
        })
    }
    var remainingSeconds by remember { mutableIntStateOf(0) }
    // Wall-clock deadline, so the rest timer stays correct after the app goes to the background.
    var restEndsAt by remember { mutableStateOf(0L) }
    val sessionContext = LocalContext.current
    val sessionView = LocalView.current
    DisposableEffect(sessionView) {
        sessionView.keepScreenOn = true
        onDispose { sessionView.keepScreenOn = false }
    }
    fun startRest(seconds: Int) {
        remainingSeconds = seconds
        restEndsAt = if (seconds > 0) System.currentTimeMillis() + seconds * 1000L else 0L
    }
    var showFinishDialog by remember { mutableStateOf(false) }
    var skippedExerciseIndices by remember(plan.id, startAt) {
        mutableStateOf(
            initialDraft?.skipped.orEmpty() + WorkoutSkipPolicy.indicesForSkippedExerciseNames(
                exerciseNames = plan.exercises.map { it.name },
                skippedExerciseNames = initiallySkippedExerciseNames
            )
        )
    }
    var exerciseToSkip by remember(plan.id, startAt) { mutableStateOf<Int?>(null) }
    // Completed sets remain part of the session even when the athlete skips the
    // remaining sets of that exercise; only unfinished skipped sets leave the denominator.
    val completedPerExercise = sets.map { rows -> rows.count { it.done } }
    val completedCount = completedPerExercise.sum()
    val totalCount = WorkoutSkipPolicy.trackedSetCount(
        setCounts = sets.map { it.size },
        completedCounts = completedPerExercise,
        skippedExerciseIndices = skippedExerciseIndices
    )

    LaunchedEffect(restEndsAt) {
        if (restEndsAt == 0L) return@LaunchedEffect
        while (true) {
            val left = ((restEndsAt - System.currentTimeMillis() + 999L) / 1000L).toInt().coerceAtLeast(0)
            remainingSeconds = left
            if (left == 0) break
            delay(250)
        }
        restEndsAt = 0L
        sessionContext.getSystemService(Vibrator::class.java)
            ?.vibrate(VibrationEffect.createOneShot(500L, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    LaunchedEffect(sets, skippedExerciseIndices) {
        onDraftChange(
            SessionDraft(
                plan, startAt,
                sets.map { row -> row.map { SessionSetDraft(it.weight, it.reps, it.done) } },
                skippedExerciseIndices
            )
        )
    }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Treino em andamento", plan.name, onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Text("GRUPOS DA SESSÃO", color = fitPalette().muted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp, modifier = Modifier.padding(bottom = 4.dp))
            WorkoutMuscleGroupTags(
                plan.exercises.filterIndexed { index, _ -> index !in skippedExerciseIndices },
                modifier = Modifier.padding(bottom = 12.dp)
            )
            Card(colors = CardDefaults.cardColors(containerColor = fitPalette().panelRaised), shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("PROGRESSO DA SESSÃO", color = fitPalette().muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text("$completedCount de $totalCount séries", color = fitPalette().text, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                        }
                        Text("${if (totalCount == 0) 0 else (completedCount * 100 / totalCount)}%", color = fitPalette().accent, fontSize = 22.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.height(11.dp))
                    Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(fitPalette().line)) {
                        Box(Modifier.fillMaxWidth(if (totalCount == 0) 0f else completedCount.toFloat() / totalCount).height(7.dp).clip(CircleShape).background(fitPalette().accent))
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = fitPalette().accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("Descanso", color = fitPalette().text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text(formatTimer(remainingSeconds), color = fitPalette().accent, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 9.dp)) {
                        OutlinedButton(onClick = { startRest((remainingSeconds + 30).coerceAtMost(600)) }, contentPadding = PaddingValues(horizontal = 11.dp, vertical = 5.dp)) { Text("+30s", color = fitPalette().text, fontSize = 11.sp) }
                        OutlinedButton(onClick = { startRest(60) }, contentPadding = PaddingValues(horizontal = 11.dp, vertical = 5.dp)) { Text("1 min", color = fitPalette().text, fontSize = 11.sp) }
                        OutlinedButton(onClick = { startRest(0) }, contentPadding = PaddingValues(horizontal = 11.dp, vertical = 5.dp)) { Text("Zerar", color = fitPalette().text, fontSize = 11.sp) }
                    }
                }
            }
            Spacer(Modifier.height(15.dp))
            plan.exercises.forEachIndexed { exerciseIndex, exercise ->
                if (exerciseIndex !in skippedExerciseIndices) {
                Card(colors = CardDefaults.cardColors(containerColor = fitPalette().panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(exercise.name, color = fitPalette().text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(if (exercise.restSeconds == 0) "${exercise.muscle}  •  duração sugerida: ${exercise.reps}" else "${exercise.muscle}  •  descanso sugerido: ${exercise.restSeconds}s", color = fitPalette().muted, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                SmallTag(if (exercise.restSeconds == 0) "1 bloco" else "${exercise.sets} séries")
                                TextButton(onClick = { exerciseToSkip = exerciseIndex }, contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)) {
                                    Text("Pular exercício", color = fitPalette().red, fontSize = 9.sp)
                                }
                            }
                        }
                        ExerciseDemo(exercise, Modifier.padding(top = 10.dp))
                        loadRecommendations.getOrNull(exerciseIndex)?.let { recommendation ->
                            LoadProgressionCard(
                                recommendation = recommendation,
                                modifier = Modifier.padding(top = 10.dp),
                                onApplySuggestion = {
                                    val suggested = formatLoadInput(recommendation.suggestedLoadKg)
                                    sets = sets.mapIndexed { rowIndex, row ->
                                        if (rowIndex == exerciseIndex) row.mapIndexed { setIndex, input ->
                                            onSaveSetWeight(exercise, setIndex, suggested)
                                            input.copy(weight = suggested)
                                        } else row
                                    }
                                }
                            )
                        }
                        exercise.steps.take(3).forEachIndexed { index, instruction ->
                            Text("${index + 1}. $instruction", color = fitPalette().muted, fontSize = 10.sp, lineHeight = 14.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(if (exercise.restSeconds == 0) "BLOCO" else "SÉRIE", color = fitPalette().muted, fontSize = 9.sp, modifier = Modifier.width(48.dp))
                            if (exercise.restSeconds == 0) {
                                Text("DURAÇÃO (MIN)", color = fitPalette().muted, fontSize = 9.sp, modifier = Modifier.weight(1f))
                            } else {
                                Text("CARGA (KG)", color = fitPalette().muted, fontSize = 9.sp, modifier = Modifier.weight(1f))
                                Text("REPS", color = fitPalette().muted, fontSize = 9.sp, modifier = Modifier.weight(0.72f))
                            }
                            Text("FEITA", color = fitPalette().muted, fontSize = 8.sp, modifier = Modifier.width(44.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                        sets[exerciseIndex].forEachIndexed { setIndex, set ->
                            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text((setIndex + 1).toString().padStart(2, '0'), color = fitPalette().accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(48.dp))
                                if (exercise.restSeconds == 0) {
                                    OutlinedTextField(
                                        value = set.reps,
                                        onValueChange = { value ->
                                            sets = sets.mapIndexed { i, row -> if (i == exerciseIndex) row.mapIndexed { j, old -> if (j == setIndex) old.copy(reps = value.filter(Char::isDigit)) else old } else row }
                                        },
                                        modifier = Modifier.weight(1f).height(51.dp),
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodySmall.copy(color = fitPalette().text, fontSize = 12.sp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(9.dp)
                                    )
                                } else {
                                    OutlinedTextField(
                                        value = set.weight,
                                        onValueChange = { value ->
                                            val updatedWeight = value.filter { it.isDigit() || it == '.' || it == ',' }
                                            sets = sets.mapIndexed { i, row -> if (i == exerciseIndex) row.mapIndexed { j, old -> if (j == setIndex) old.copy(weight = updatedWeight) else old } else row }
                                            // Save on every edit, not only when the set is checked or
                                            // the session is completed. This also preserves partial input.
                                            onSaveSetWeight(exercise, setIndex, updatedWeight)
                                        },
                                        modifier = Modifier.weight(1f).height(51.dp),
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodySmall.copy(color = fitPalette().text, fontSize = 12.sp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(9.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    OutlinedTextField(
                                        value = set.reps,
                                        onValueChange = { value ->
                                            sets = sets.mapIndexed { i, row -> if (i == exerciseIndex) row.mapIndexed { j, old -> if (j == setIndex) old.copy(reps = value.filter(Char::isDigit)) else old } else row }
                                        },
                                        modifier = Modifier.weight(0.72f).height(51.dp),
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodySmall.copy(color = fitPalette().text, fontSize = 12.sp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(9.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(width = 44.dp, height = 50.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (set.done) fitPalette().accent else fitPalette().panelRaised)
                                        .border(1.dp, if (set.done) fitPalette().accent else fitPalette().line, RoundedCornerShape(10.dp))
                                        .clickable {
                                            val checked = !set.done
                                            sets = sets.mapIndexed { i, row -> if (i == exerciseIndex) row.mapIndexed { j, old -> if (j == setIndex) old.copy(done = checked) else old } else row }
                                            if (checked) {
                                                startRest(exercise.restSeconds)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (set.done) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Série ${setIndex + 1} concluída", tint = fitPalette().accentContent, modifier = Modifier.size(23.dp))
                                    } else {
                                        Icon(Icons.Default.RadioButtonUnchecked, contentDescription = "Marcar série ${setIndex + 1}", tint = fitPalette().muted, modifier = Modifier.size(23.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                }
            }
            Text("Use 'Pular exercício' para retirar um movimento desta sessão sem alterar a ficha programada. Séries já concluídas serão mantidas no histórico.", color = fitPalette().muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(vertical = 6.dp))
            Spacer(Modifier.height(10.dp))
        }
        Surface(color = fitPalette().background) {
            if (totalCount > 0) {
                Button(
                    onClick = { showFinishDialog = true },
                    enabled = completedCount > 0,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = fitPalette().accent, contentColor = fitPalette().accentContent)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(7.dp))
                    Text(if (completedCount > 0) "Concluir treino" else "Marque uma série para concluir", fontWeight = FontWeight.Bold)
                }
            } else {
                Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Todos os exercícios foram pulados. Esta sessão não será registrada como treino concluído.", color = fitPalette().muted, fontSize = 10.sp, lineHeight = 14.sp)
                    OutlinedButton(onClick = onDiscard, modifier = Modifier.fillMaxWidth().padding(top = 7.dp).height(46.dp)) {
                        Text("Sair sem registrar", color = fitPalette().text, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    val pendingSkipIndex = exerciseToSkip
    if (pendingSkipIndex != null) {
        val pendingExercise = plan.exercises.getOrNull(pendingSkipIndex)
        AlertDialog(
            onDismissRequest = { exerciseToSkip = null },
            containerColor = fitPalette().panel,
            title = { Text("Pular exercício?", color = fitPalette().text, fontWeight = FontWeight.Bold) },
            text = { Text("${pendingExercise?.name ?: "Este exercício"} será retirado apenas desta sessão. A ficha programada continuará igual.", color = fitPalette().muted) },
            confirmButton = {
                TextButton(onClick = {
                    skippedExerciseIndices = skippedExerciseIndices + pendingSkipIndex
                    exerciseToSkip = null
                    startRest(0)
                }) { Text("Pular exercício", color = fitPalette().red, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { exerciseToSkip = null }) { Text("Voltar", color = fitPalette().text) } }
        )
    }

    if (showFinishDialog) {
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            containerColor = fitPalette().panel,
            title = { Text("Finalizar sessão?", color = fitPalette().text, fontWeight = FontWeight.Bold) },
            text = { Text("Você concluiu $completedCount de $totalCount séries. O registro será salvo no seu histórico.", color = fitPalette().muted) },
            confirmButton = {
                TextButton(onClick = {
                    val records = plan.exercises.mapIndexedNotNull { i, exercise ->
                        val wasSkipped = i in skippedExerciseIndices
                        val recordedSets = if (wasSkipped) sets[i].filter { it.done } else sets[i]
                        if (!WorkoutSkipPolicy.shouldKeepExerciseRecord(wasSkipped, recordedSets.count { it.done })) null else ExerciseRecord(exercise.name, recordedSets.map { input ->
                            SetRecord(input.weight.replace(',', '.').toDoubleOrNull() ?: 0.0, input.reps.toIntOrNull() ?: 0, input.done)
                        })
                    }
                    onFinish(WorkoutLog(UUID.randomUUID().toString(), plan.name, startAt, ((System.currentTimeMillis() - startAt) / 60_000L).toInt().coerceAtLeast(1), records, plan.id, System.currentTimeMillis()))
                    showFinishDialog = false
                }) { Text("Salvar treino", color = fitPalette().accent, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showFinishDialog = false }) { Text("Continuar", color = fitPalette().text) } }
        )
    }
}

@Composable
private fun CreateWorkoutScreen(
    initialPlan: WorkoutPlan? = null,
    preselectExisting: Boolean = false,
    onBack: () -> Unit,
    onSave: (WorkoutPlan) -> Unit
) {
    var name by remember(initialPlan?.id) { mutableStateOf(initialPlan?.name.orEmpty()) }
    var goal by remember(initialPlan?.id) { mutableStateOf(initialPlan?.goal ?: "Hipertrofia") }
    var duration by remember(initialPlan?.id) { mutableStateOf(maxOf(45, initialPlan?.durationMinutes ?: 45).toString()) }
    var search by remember { mutableStateOf("") }
    var selected by remember(initialPlan?.id, preselectExisting) {
        mutableStateOf(if (preselectExisting) initialPlan?.exercises?.map { it.name }?.toSet().orEmpty() else emptySet())
    }
    val filtered = WorkoutCatalog.exerciseBank.filter { it.name.contains(search, true) || it.muscle.contains(search, true) }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(
            when {
                initialPlan == null -> "Criar minha ficha"
                preselectExisting -> "Personalizar ficha do dia"
                else -> "Montar ficha do zero"
            },
            when {
                initialPlan == null -> "Monte um treino com seus exercícios"
                preselectExisting -> "Ajuste os exercícios de ${initialPlan.name}; desmarque para remover e marque para adicionar"
                else -> "Nova seleção para ${initialPlan.name}; este dia da semana será preservado"
            },
            onBack
        )
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            FormLabel("Nome do treino")
            OutlinedTextField(value = name, onValueChange = { name = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Ex.: Meu treino de superiores", color = fitPalette().muted, fontSize = 12.sp) }, shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.height(13.dp))
            FormLabel("Objetivo")
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("Hipertrofia", "Força", "Resistência").forEach { item ->
                    FilterChip(selected = goal == item, onClick = { goal = item }, label = { Text(item, fontSize = 11.sp) }, colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(selectedContainerColor = fitPalette().accent, selectedLabelColor = fitPalette().accentContent, labelColor = fitPalette().muted, containerColor = fitPalette().panel))
                }
            }
            Spacer(Modifier.height(12.dp))
            FormLabel("Duração estimada (mínimo 45 minutos)")
            OutlinedTextField(value = duration, onValueChange = { duration = it.filter(Char::isDigit).take(3) }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Escolha os exercícios", color = fitPalette().text, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                if (preselectExisting && selected.isNotEmpty()) {
                    TextButton(onClick = { selected = emptySet() }, contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp)) {
                        Text("Limpar", color = fitPalette().accent, fontSize = 10.sp)
                    }
                }
                SmallTag("${selected.size} selecionados")
            }
            Spacer(Modifier.height(9.dp))
            OutlinedTextField(value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Buscar exercício ou músculo", color = fitPalette().muted, fontSize = 12.sp) }, leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = fitPalette().muted) }, shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.height(8.dp))
            filtered.forEach { exercise ->
                val isSelected = exercise.name in selected
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).background(if (isSelected) fitPalette().blue.copy(alpha = 0.18f) else fitPalette().panel).clickable {
                        selected = if (isSelected) selected - exercise.name else selected + exercise.name
                    }.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(exercise.name, color = fitPalette().text, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Text("${exercise.muscle} · ${exercise.equipment}", color = fitPalette().muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                    }
                    Checkbox(checked = isSelected, onCheckedChange = { checked -> selected = if (checked) selected + exercise.name else selected - exercise.name }, colors = CheckboxDefaults.colors(checkedColor = fitPalette().accent, uncheckedColor = fitPalette().muted, checkmarkColor = fitPalette().accentContent))
                }
                Spacer(Modifier.height(5.dp))
            }
            Spacer(Modifier.height(15.dp))
        }
        Surface(color = fitPalette().background) {
            Button(
                onClick = {
                    // Keep the prescription and order of exercises that were already in the sheet.
                    val kept = initialPlan?.exercises.orEmpty().filter { preselectExisting && it.name in selected }
                    val chosen = kept + WorkoutCatalog.exerciseBank.filter { exercise ->
                        exercise.name in selected && kept.none { it.name == exercise.name }
                    }
                    if (name.isNotBlank() && chosen.isNotEmpty()) {
                        val minutes = duration.toIntOrNull()?.coerceIn(45, 240) ?: 45
                        val saved = if (initialPlan != null) {
                            initialPlan.copy(
                                name = name.trim(),
                                split = "Personalizado",
                                goal = goal,
                                level = "Personalizado",
                                durationMinutes = minutes,
                                description = "Ficha personalizada do dia, montada do zero por você.",
                                exercises = chosen,
                                isCustom = true,
                                isModified = true,
                                                )
                        } else {
                            WorkoutPlan(UUID.randomUUID().toString(), name.trim(), "Personalizado", goal, "Personalizado", minutes, "Conforme sua rotina", "Ficha criada por você. Edite a seleção de exercícios quando quiser criar uma nova versão.", chosen, true, isModified = true)
                        }
                        onSave(saved)
                    }
                },
                enabled = name.isNotBlank() && selected.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).height(50.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(containerColor = fitPalette().accent, contentColor = fitPalette().accentContent, disabledContainerColor = fitPalette().panelRaised, disabledContentColor = fitPalette().muted)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Salvar ficha", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FormLabel(text: String) {
    Text(text, color = fitPalette().muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
}

@Composable
private fun ProgressScreen(
    logs: List<WorkoutLog>,
    weightEntries: List<WeightEntry>,
    onSaveWeight: (Double) -> Unit
) {
    val totalSets = logs.sumOf { it.completedSets }
    val volume = logs.sumOf { it.volumeKg }
    val weekLogs = logs.filter { System.currentTimeMillis() - it.startedAt < 7L * 24 * 60 * 60 * 1000 }
    val days = (0..6).map { offset ->
        val cal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, -offset) }
        val start = cal.apply { set(java.util.Calendar.HOUR_OF_DAY, 0); set(java.util.Calendar.MINUTE, 0); set(java.util.Calendar.SECOND, 0); set(java.util.Calendar.MILLISECOND, 0) }.timeInMillis
        val end = start + 24L * 60 * 60 * 1000
        logs.count { it.startedAt in start until end }
    }.reversed()
    val maxDay = (days.maxOrNull() ?: 0).coerceAtLeast(1)
    val dayLabels = (6 downTo 0).map { offset ->
        val calendar = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, -offset) }
        listOf("D", "S", "T", "Q", "Q", "S", "S")[calendar.get(java.util.Calendar.DAY_OF_WEEK) - 1]
    }
    val currentMonthEntry = weightEntries.firstOrNull { WeightHistory.monthKey(it.recordedAt) == WeightHistory.monthKey(System.currentTimeMillis()) }
    var showWeightDialog by remember { mutableStateOf(false) }
    var weightInput by remember(weightEntries, showWeightDialog) {
        mutableStateOf((currentMonthEntry?.weightKg ?: weightEntries.lastOrNull()?.weightKg)?.let(::formatWeightInput).orEmpty())
    }
    val orderedWeights = weightEntries.sortedBy { it.recordedAt }
    val firstWeight = orderedWeights.firstOrNull()
    val latestWeight = orderedWeights.lastOrNull()
    val totalWeightChange = WeightHistory.changeFromFirst(orderedWeights)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 20.dp)) {
        ScreenHeader("Sua evolução", "Acompanhe consistência, volume e peso corporal")
        Column(Modifier.padding(horizontal = 20.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("SESSÕES", logs.size.toString(), "treinos registrados", Icons.Default.FitnessCenter, Modifier.weight(1f).height(148.dp))
                MetricCard("SÉRIES", totalSets.toString(), "séries concluídas", Icons.Default.CheckCircle, Modifier.weight(1f).height(148.dp))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("VOLUME TOTAL", formatKg(volume), "carga × repetições", Icons.Default.TrendingUp, Modifier.weight(1f).height(148.dp))
                MetricCard("ESTA SEMANA", weekLogs.size.toString(), "sessões nos últimos 7 dias", Icons.Default.CalendarMonth, Modifier.weight(1f).height(148.dp))
            }

            Spacer(Modifier.height(24.dp))
            SectionHeading(
                "Peso corporal",
                if (currentMonthEntry == null) "Registrar peso" else "Atualizar mês",
                {
                    weightInput = (currentMonthEntry?.weightKg ?: weightEntries.lastOrNull()?.weightKg)?.let(::formatWeightInput).orEmpty()
                    showWeightDialog = true
                }
            )
            Spacer(Modifier.height(10.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = fitPalette().panel),
                shape = RoundedCornerShape(17.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("ÚLTIMO REGISTRO", color = fitPalette().muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                            Text(
                                latestWeight?.let { "${formatWeight(it.weightKg)} kg" } ?: "Ainda não registrado",
                                color = fitPalette().text, fontWeight = FontWeight.Bold, fontSize = 23.sp, modifier = Modifier.padding(top = 4.dp)
                            )
                            Text(
                                latestWeight?.let { formatMonthYear(it.recordedAt) } ?: "Registre seu peso uma vez por mês",
                                color = fitPalette().muted, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        if (totalWeightChange != null) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("DESDE O INÍCIO", color = fitPalette().muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    formatSignedKg(totalWeightChange),
                                    color = fitPalette().blue, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (orderedWeights.isEmpty()) {
                        Box(Modifier.fillMaxWidth().height(126.dp), contentAlignment = Alignment.Center) {
                            Text("Seu gráfico começa no primeiro registro mensal.", color = fitPalette().muted, fontSize = 11.sp)
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${formatWeight(orderedWeights.minOf { it.weightKg })} kg", color = fitPalette().muted, fontSize = 9.sp)
                            Text("${formatWeight(orderedWeights.maxOf { it.weightKg })} kg", color = fitPalette().muted, fontSize = 9.sp)
                        }
                        WeightHistoryChart(orderedWeights)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(firstWeight?.let { formatMonthYear(it.recordedAt) }.orEmpty(), color = fitPalette().muted, fontSize = 9.sp)
                            Text(latestWeight?.let { formatMonthYear(it.recordedAt) }.orEmpty(), color = fitPalette().muted, fontSize = 9.sp)
                        }
                        if (orderedWeights.size == 1) {
                            Text("Adicione os próximos registros mensais para acompanhar a linha de evolução.", color = fitPalette().muted, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                    Button(
                        onClick = {
                            weightInput = (currentMonthEntry?.weightKg ?: latestWeight?.weightKg)?.let(::formatWeightInput).orEmpty()
                            showWeightDialog = true
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(44.dp),
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = fitPalette().accent, contentColor = fitPalette().accentContent)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (currentMonthEntry == null) "Registrar peso deste mês" else "Atualizar peso deste mês", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("Um registro por mês. Se registrar novamente no mesmo mês, o valor anterior será atualizado.", color = fitPalette().muted, fontSize = 9.sp, lineHeight = 13.sp, modifier = Modifier.padding(top = 7.dp))
                }
            }

            if (orderedWeights.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Card(colors = CardDefaults.cardColors(containerColor = fitPalette().panel), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(13.dp)) {
                        SectionHeading("Registros mensais", "${orderedWeights.size} meses", null)
                        orderedWeights.asReversed().take(6).forEachIndexed { index, entry ->
                            if (index > 0) HorizontalDivider(color = fitPalette().line, modifier = Modifier.padding(vertical = 7.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(formatMonthYear(entry.recordedAt), color = fitPalette().muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                Text("${formatWeight(entry.weightKg)} kg", color = fitPalette().text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                if (index == 0) {
                                    Spacer(Modifier.width(8.dp))
                                    SmallTag("Mais recente")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("Frequência nos últimos 7 dias", color = fitPalette().text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Card(colors = CardDefaults.cardColors(containerColor = fitPalette().panel), shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                Row(Modifier.fillMaxWidth().height(150.dp).padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    days.forEachIndexed { index, count ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom, modifier = Modifier.weight(1f)) {
                            Text(count.toString(), color = if (count > 0) fitPalette().accent else fitPalette().muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Box(Modifier.width(18.dp).height((count.toFloat() / maxDay * 78f).coerceAtLeast(5f).dp).clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp)).background(if (count > 0) fitPalette().accent else fitPalette().panelRaised))
                            Spacer(Modifier.height(7.dp))
                            Text(dayLabels[index], color = fitPalette().muted, fontSize = 10.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
            SectionHeading("Histórico de treinos", "${logs.size} sessões", null)
            Spacer(Modifier.height(10.dp))
            if (logs.isEmpty()) EmptyState("Ainda sem registros", "Quando você concluir uma sessão, ela aparecerá aqui com duração, séries e volume.")
            else logs.forEach { LogCard(it) }
            Spacer(Modifier.height(12.dp))
            Text("O volume é calculado como carga × repetições das séries marcadas como concluídas. Exercícios com peso corporal e séries sem carga informada podem não representar todo o esforço realizado. Os registros de peso são independentes do histórico de treinos.", color = fitPalette().muted, fontSize = 10.sp, lineHeight = 15.sp)
        }
    }

    if (showWeightDialog) {
        val parsedWeight = weightInput.replace(',', '.').toDoubleOrNull()
        AlertDialog(
            onDismissRequest = { showWeightDialog = false },
            containerColor = fitPalette().panel,
            title = { Text("Peso de ${formatMonthYear(System.currentTimeMillis())}", color = fitPalette().text, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Informe seu peso atual em quilogramas. Um novo valor no mesmo mês substitui o registro daquele mês.", color = fitPalette().muted, fontSize = 12.sp, lineHeight = 17.sp)
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { input -> weightInput = input.filter { it.isDigit() || it == ',' || it == '.' }.take(7) },
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        singleLine = true,
                        label = { Text("Peso (kg)") },
                        placeholder = { Text("Ex.: 72,5") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Text("Os registros ficam salvos somente neste aparelho.", color = fitPalette().muted, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp))
                }
            },
            confirmButton = {
                TextButton(
                    enabled = parsedWeight != null && parsedWeight > 0.0 && parsedWeight < 1000.0,
                    onClick = {
                        parsedWeight?.takeIf { it > 0.0 && it < 1000.0 }?.let(onSaveWeight)
                        showWeightDialog = false
                    }
                ) { Text("Salvar", color = fitPalette().accent, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showWeightDialog = false }) { Text("Cancelar", color = fitPalette().muted) } }
        )
    }
}

@Composable
private fun WeightHistoryChart(entries: List<WeightEntry>) {
    val gridColor = fitPalette().line
    val lineColor = fitPalette().accent
    val pointColor = fitPalette().blue
    val pointBackground = fitPalette().background
    Canvas(Modifier.fillMaxWidth().height(148.dp).padding(horizontal = 4.dp, vertical = 9.dp)) {
        if (entries.isEmpty()) return@Canvas
        val left = 5.dp.toPx()
        val right = size.width - 5.dp.toPx()
        val top = 8.dp.toPx()
        val bottom = size.height - 8.dp.toPx()
        val minWeight = entries.minOf { it.weightKg }
        val maxWeight = entries.maxOf { it.weightKg }
        val rawRange = (maxWeight - minWeight).coerceAtLeast(0.5)
        val plotMin = minWeight - rawRange * 0.18 - 0.15
        val plotMax = maxWeight + rawRange * 0.18 + 0.15
        val plotRange = (plotMax - plotMin).coerceAtLeast(0.5)
        val firstTime = entries.first().recordedAt
        val lastTime = entries.last().recordedAt
        val timeRange = (lastTime - firstTime).coerceAtLeast(1L).toDouble()

        for (lineIndex in 0..3) {
            val y = top + (bottom - top) * (lineIndex / 3f)
            drawLine(gridColor, Offset(left, y), Offset(right, y), strokeWidth = 1.dp.toPx())
        }

        val points = entries.mapIndexed { index, entry ->
            val xRatio = if (entries.size == 1) 0.5f else ((entry.recordedAt - firstTime).toDouble() / timeRange).toFloat()
            val yRatio = ((entry.weightKg - plotMin) / plotRange).toFloat()
            Offset(
                x = left + (right - left) * xRatio,
                y = bottom - (bottom - top) * yRatio
            )
        }
        if (points.size >= 2) {
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(path, lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        }
        points.forEach { point ->
            drawCircle(color = pointBackground, radius = 5.5.dp.toPx(), center = point)
            drawCircle(color = pointColor, radius = 3.5.dp.toPx(), center = point)
        }
    }
}

private fun formatWeight(value: Double): String = String.format(Locale.forLanguageTag("pt-BR"), "%.1f", value)
private fun formatWeightInput(value: Double): String = String.format(Locale.forLanguageTag("pt-BR"), "%.1f", value)
private fun formatSignedKg(value: Double): String =
    (if (value > 0.0) "+" else if (value < 0.0) "−" else "") + formatWeight(kotlin.math.abs(value)) + " kg"
private fun formatMonthYear(timestamp: Long): String =
    SimpleDateFormat("MMM/yyyy", Locale.forLanguageTag("pt-BR")).format(Date(timestamp)).replaceFirstChar { it.titlecase(Locale.forLanguageTag("pt-BR")) }

@Composable
private fun LogCard(log: WorkoutLog) {
    Card(colors = CardDefaults.cardColors(containerColor = fitPalette().panel), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Column(Modifier.padding(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(log.planName, color = fitPalette().text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(formatDate(log.startedAt), color = fitPalette().muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                }
                SmallTag("${log.durationMinutes} min")
            }
            HorizontalDivider(color = fitPalette().line, modifier = Modifier.padding(vertical = 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                TinyStat("${log.completedSets}", "séries")
                TinyStat(formatKg(log.volumeKg), "volume")
                TinyStat(log.exercises.size.toString(), "exercícios")
            }
        }
    }
}

@Composable
private fun TinyStat(value: String, label: String) {
    Column {
        Text(value, color = fitPalette().accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(label, color = fitPalette().muted, fontSize = 9.sp)
    }
}

@Composable
private fun ProfileScreen(
    name: String,
    logsCount: Int,
    customCount: Int,
    profile: FitnessProfile?,
    photoPath: String?,
    photoRefreshToken: Long,
    onPhotoSelected: (Uri) -> Unit,
    onPhotoRemove: () -> Unit,
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    onEditPlan: () -> Unit,
    onNameSave: (String) -> Unit,
    onClearHistory: () -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit
) {
    val exportPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let(onExportBackup)
    }
    val importPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(onImportBackup)
    }
    var confirmImport by remember { mutableStateOf(false) }
    if (confirmImport) {
        AlertDialog(
            onDismissRequest = { confirmImport = false },
            containerColor = fitPalette().panel,
            title = { Text("Restaurar backup?", color = fitPalette().text, fontWeight = FontWeight.Bold) },
            text = { Text("Os dados atuais deste aparelho serão substituídos pelos do arquivo.", color = fitPalette().muted) },
            confirmButton = {
                TextButton(onClick = { confirmImport = false; importPicker.launch(arrayOf("*/*")) }) { Text("Escolher arquivo", color = fitPalette().accent) }
            },
            dismissButton = { TextButton(onClick = { confirmImport = false }) { Text("Cancelar", color = fitPalette().text) } }
        )
    }
    var editName by remember(name) { mutableStateOf(name) }
    var editing by remember { mutableStateOf(false) }
    var showPhotoOptions by remember { mutableStateOf(false) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let(onPhotoSelected)
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 10.dp)) {
        ScreenHeader("Meu perfil", "Seus dados ficam salvos neste aparelho")
        Card(colors = CardDefaults.cardColors(containerColor = fitPalette().panelRaised), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(88.dp)
                        .clip(CircleShape)
                        .background(fitPalette().accent)
                        .clickable { showPhotoOptions = true },
                    contentAlignment = Alignment.Center
                ) {
                    if (photoPath != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(File(photoPath))
                                .memoryCacheKey("profile-photo-$photoRefreshToken")
                                .diskCacheKey("profile-photo-$photoRefreshToken")
                                .build(),
                            contentDescription = "Foto de perfil. Toque para gerenciar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    } else {
                        Icon(Icons.Default.Person, contentDescription = "Adicionar foto de perfil", tint = fitPalette().accentContent, modifier = Modifier.size(42.dp))
                    }
                }
                Text(name, color = fitPalette().text, fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
                Text("ATLETA LONELY FIT", color = fitPalette().accent, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp, fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp))
                TextButton(onClick = { editName = name; editing = true }, modifier = Modifier.padding(top = 7.dp)) { Text("Editar nome", color = fitPalette().text, fontSize = 11.sp) }
            }
        }
        Spacer(Modifier.height(15.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("TREINOS SALVOS", logsCount.toString(), "no histórico", Icons.Default.CheckCircle, Modifier.weight(1f))
            MetricCard("FICHAS PRÓPRIAS", customCount.toString(), "criadas por você", Icons.Default.FitnessCenter, Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        Text("Preferências e dados", color = fitPalette().text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Card(colors = CardDefaults.cardColors(containerColor = fitPalette().panel), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Tema da interface", color = fitPalette().text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(if (isDarkTheme) "Tema escuro · identidade Lonely Wallet" else "Tema claro · identidade Lonely Wallet", color = fitPalette().muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                    }
                    Switch(checked = isDarkTheme, onCheckedChange = onThemeChange)
                }
                HorizontalDivider(color = fitPalette().line, modifier = Modifier.padding(vertical = 12.dp))
                Text("Meu plano personalizado", color = fitPalette().text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                if (profile != null) {
                    val restDays = WorkoutSequence.normalizeRestDays(profile.daysPerWeek, profile.fixedRestDays, profile.preferredRestDay)
                    val restSummary = restDays.joinToString(", ") { it.take(3) }
                    Text(
                        "${profile.goal} · ${profile.age} anos · ${profile.maxDurationMinutes} min · ${profile.daysPerWeek} dias de treino",
                        color = fitPalette().muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 5.dp)
                    )
                    Text(
                        "Perfil de treino: ${profile.trainingProfile}",
                        color = fitPalette().muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 2.dp)
                    )
                    Text(
                        "Descanso fixo: $restSummary",
                        color = fitPalette().muted, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 2.dp)
                    )
                    OutlinedButton(onClick = onEditPlan, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), shape = RoundedCornerShape(10.dp)) {
                        Text("Revisar respostas e gerar ficha", color = fitPalette().accent, fontSize = 11.sp)
                    }
                } else {
                    Text("Ainda não há uma ficha personalizada.", color = fitPalette().muted, fontSize = 10.sp)
                    TextButton(onClick = onEditPlan) { Text("Criar meu plano", color = fitPalette().accent) }
                }
                HorizontalDivider(color = fitPalette().line, modifier = Modifier.padding(vertical = 12.dp))
                Text("Privacidade", color = fitPalette().text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Nome, preferências, fichas e histórico ficam armazenados neste aparelho. As 75 demonstrações oficiais estão incluídas no aplicativo e funcionam offline, sem downloads ou consultas a catálogos externos.", color = fitPalette().muted, fontSize = 11.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 5.dp))
                HorizontalDivider(color = fitPalette().line, modifier = Modifier.padding(vertical = 12.dp))
                Text("Backup", color = fitPalette().text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Salve fichas, histórico, pesos e preferências em um arquivo. A foto de perfil não entra.", color = fitPalette().muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                OutlinedButton(onClick = { exportPicker.launch("lonelyfit-backup.json") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), shape = RoundedCornerShape(10.dp)) {
                    Text("Exportar dados", color = fitPalette().accent, fontSize = 12.sp)
                }
                OutlinedButton(onClick = { confirmImport = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp)) {
                    Text("Restaurar backup", color = fitPalette().accent, fontSize = 12.sp)
                }
                HorizontalDivider(color = fitPalette().line, modifier = Modifier.padding(vertical = 12.dp))
                Text("Apagar histórico", color = fitPalette().red, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Remove sessões concluídas, sem apagar suas fichas personalizadas.", color = fitPalette().muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                OutlinedButton(onClick = onClearHistory, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = fitPalette().red, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("Limpar histórico", color = fitPalette().red, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("LONELY FIT  ·  VERSÃO ${BuildConfig.VERSION_NAME}", color = fitPalette().muted, fontSize = 9.sp, letterSpacing = 1.2.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(20.dp))
    }
    if (showPhotoOptions) {
        AlertDialog(
            onDismissRequest = { showPhotoOptions = false },
            containerColor = fitPalette().panel,
            title = { Text("Foto de perfil", color = fitPalette().text, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Escolha uma ação para sua foto. A imagem fica salva somente neste aparelho.",
                    color = fitPalette().muted,
                    fontSize = 12.sp
                )
            },
            confirmButton = {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            showPhotoOptions = false
                            photoPicker.launch("image/*")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (photoPath == null) "Adicionar foto" else "Alterar foto", color = fitPalette().accent, fontSize = 11.sp)
                    }
                    TextButton(
                        onClick = {
                            if (photoPath != null) onPhotoRemove()
                            showPhotoOptions = false
                        },
                        enabled = photoPath != null,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Remover foto", color = if (photoPath != null) fitPalette().red else fitPalette().muted, fontSize = 11.sp)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showPhotoOptions = false }) {
                    Text("Fechar", color = fitPalette().text, fontSize = 11.sp)
                }
            }
        )
    }
    if (editing) {
        AlertDialog(
            onDismissRequest = { editing = false },
            containerColor = fitPalette().panel,
            title = { Text("Como devemos chamar você?", color = fitPalette().text, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(value = editName, onValueChange = { editName = it.take(30) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp))
            },
            confirmButton = { TextButton(onClick = { onNameSave(editName); editing = false }) { Text("Salvar", color = fitPalette().accent, fontWeight = FontWeight.Bold) } },
            dismissButton = { TextButton(onClick = { editing = false }) { Text("Cancelar", color = fitPalette().text) } }
        )
    }
}

@Composable
private fun EmptyState(title: String, description: String, modifier: Modifier = Modifier) {
    Card(colors = CardDefaults.cardColors(containerColor = fitPalette().panel), shape = RoundedCornerShape(15.dp), modifier = modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = fitPalette().accent, modifier = Modifier.size(25.dp))
            Text(title, color = fitPalette().text, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(top = 9.dp))
            Text(description, color = fitPalette().muted, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 5.dp))
        }
    }
}

private fun formatMinutes(minutes: Int): String = if (minutes < 60) "${minutes}m" else "${minutes / 60}h ${minutes % 60}m"
private fun formatKg(value: Double): String = if (value >= 1000) String.format(Locale.forLanguageTag("pt-BR"), "%.1f t", value / 1000.0) else String.format(Locale.forLanguageTag("pt-BR"), "%.0f kg", value)
private fun formatDate(timestamp: Long): String = SimpleDateFormat("dd/MM/yyyy · HH:mm", Locale.forLanguageTag("pt-BR")).format(Date(timestamp))
private fun formatTimer(seconds: Int): String = String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60)
