package com.lonelyfit.app.data

import java.text.Normalizer
import java.util.Locale

/**
 * Adaptive routine builder used for new and regenerated personal plans.
 * It chooses a split from the athlete's profile, then chooses individual
 * movements from the local catalogue using equipment, restrictions, goal,
 * experience, age, duration, rotation and recent workout history.
 */
object SmartWorkoutGenerator {
    private enum class Focus(val id: String, val displayName: String, val units: Set<String>) {
        UPPER("UPPER", "Membros superiores", setOf(
            "BACK", "BICEPS", "REAR_DELTS", "FOREARMS",
            "CHEST", "FRONT_DELTS", "SIDE_DELTS", "TRICEPS", "UPPER_BACK"
        )),
        CHEST_BACK("CHEST_BACK", "Peito e costas", setOf(
            "BACK", "BICEPS", "REAR_DELTS", "FOREARMS",
            "CHEST", "FRONT_DELTS", "SIDE_DELTS", "TRICEPS", "UPPER_BACK"
        )),
        CHEST_BICEPS("CHEST_BICEPS", "Peito e bíceps", setOf(
            "CHEST", "FRONT_DELTS", "SIDE_DELTS", "TRICEPS", "BICEPS", "FOREARMS"
        )),
        BACK_TRICEPS("BACK_TRICEPS", "Costas e tríceps", setOf(
            "BACK", "BICEPS", "REAR_DELTS", "UPPER_BACK", "FOREARMS", "TRICEPS"
        )),
        ARMS("ARMS", "Bíceps e tríceps", setOf("BICEPS", "TRICEPS", "FOREARMS")),
        PULL("PULL", "Costas e bíceps", setOf("BACK", "BICEPS", "REAR_DELTS", "FOREARMS", "UPPER_BACK")),
        PULL_NO_FACE("PULL_NO_FACE", "Costas e bíceps", setOf("BACK", "BICEPS", "REAR_DELTS", "FOREARMS", "UPPER_BACK")),
        PULL_LEGS("PULL_LEGS", "Costas, bíceps e pernas", setOf(
            "BACK", "BICEPS", "REAR_DELTS", "FOREARMS", "UPPER_BACK",
            "QUADRICEPS", "HAMSTRINGS", "GLUTES", "CALVES", "LOWER_BACK", "CORE"
        )),
        CHEST_TRICEPS("CHEST_TRICEPS", "Peito e tríceps", setOf("CHEST", "FRONT_DELTS", "TRICEPS")),
        SHOULDERS("SHOULDERS", "Ombros", setOf("FRONT_DELTS", "SIDE_DELTS", "TRICEPS")),
        SHOULDERS_REAR("SHOULDERS_REAR", "Ombros · deltoide posterior", setOf("REAR_DELTS", "UPPER_BACK")),
        SHOULDERS_CHEST_ISO("SHOULDERS_CHEST_ISO", "Ombros e peito", setOf("CHEST", "FRONT_DELTS", "SIDE_DELTS", "TRICEPS")),
        PUSH("PUSH", "Peito, ombros e tríceps", setOf("CHEST", "FRONT_DELTS", "SIDE_DELTS", "TRICEPS")),
        LOWER("LOWER", "Pernas e glúteos", setOf("QUADRICEPS", "HAMSTRINGS", "GLUTES", "CALVES", "CORE", "LOWER_BACK"))
    }

    private val pullGym = listOf(
        "Puxada frontal", "Puxada neutra", "Remada baixa", "Remada unilateral",
        "Remada articulada com apoio", "Barra fixa", "Rosca direta", "Rosca martelo", "Face pull"
    )
    private val pullHome = listOf(
        "Remada com mochila", "Remada com mochila apoiada", "Remada unilateral com mochila",
        "Pullover com mochila", "Pullover com garrafa", "Rosca com mochila", "Rosca alternada com garrafas"
    )
    private val chestTricepsGym = listOf(
        "Supino reto", "Supino inclinado", "Crucifixo", "Crossover",
        "Tríceps pulley", "Tríceps francês", "Tríceps francês em pé", "Tríceps coice"
    )
    private val chestTricepsHome = listOf(
        "Flexão de braço", "Flexão inclinada", "Flexão fechada", "Crucifixo com garrafas",
        "Tríceps testa com mochila", "Tríceps coice com garrafas"
    )
    private val shouldersGym = listOf(
        "Desenvolvimento", "Elevação lateral", "Flexão pike",
        "Tríceps pulley", "Tríceps francês", "Tríceps francês em pé", "Tríceps coice"
    )
    private val shouldersHome = listOf(
        "Desenvolvimento com garrafas", "Elevação lateral com garrafas", "Flexão pike",
        "Tríceps testa com mochila", "Tríceps coice com garrafas"
    )
    private val shouldersRearGym = listOf(
        "Face pull", "Crucifixo inverso na polia", "Crucifixo inverso com halteres",
        "Elevação em Y na polia", "Elevação posterior no banco inclinado"
    )
    private val shouldersRearHome = listOf(
        "Crucifixo inverso com garrafas", "Elevação posterior inclinada com garrafas",
        "Elevação em Y com miniband", "Abertura escapular com miniband",
        "Crucifixo inverso com miniband"
    )
    private val shouldersChestIsoGym = listOf(
        "Crossover", "Desenvolvimento", "Elevação lateral", "Flexão pike",
        "Tríceps pulley", "Tríceps francês", "Tríceps francês em pé", "Tríceps coice"
    )
    private val shouldersChestIsoHome = listOf(
        "Crucifixo com garrafas", "Desenvolvimento com garrafas", "Elevação lateral com garrafas",
        "Flexão pike", "Tríceps testa com mochila", "Tríceps coice com garrafas"
    )
    private val pushGym = listOf(
        "Supino reto", "Supino inclinado", "Crucifixo", "Crossover", "Desenvolvimento",
        "Elevação lateral", "Tríceps pulley", "Tríceps francês", "Mergulho no banco"
    )
    private val pushHome = listOf(
        "Flexão de braço", "Flexão inclinada", "Flexão pike", "Flexão fechada",
        "Mergulho no banco", "Tríceps testa com mochila"
    )
    private val lowerGym = listOf(
        "Agachamento livre", "Leg press 45°", "Cadeira extensora", "Mesa flexora",
        "Stiff", "Elevação pélvica", "Abdução de quadril", "Panturrilha em pé", "Afundo", "Good morning"
    )
    private val lowerHome = listOf(
        "Agachamento com peso corporal", "Afundo", "Avanço alternado", "Ponte de glúteos",
        "Abdução de quadril com miniband", "Elevação de panturrilha", "Stiff com mochila"
    )
    private val armsGym = listOf(
        "Rosca direta", "Rosca martelo", "Rosca concentrada", "Tríceps pulley", "Tríceps francês", "Tríceps francês em pé", "Tríceps coice"
    )
    private val armsHome = listOf(
        "Rosca com mochila", "Rosca alternada com garrafas", "Rosca concentrada com mochila",
        "Tríceps testa com mochila", "Tríceps coice com garrafas"
    )
    private val chestBicepsGym = listOf(
        "Supino reto", "Supino inclinado", "Crucifixo", "Crossover",
        "Rosca direta", "Rosca martelo", "Rosca concentrada"
    )
    private val chestBicepsHome = listOf(
        "Flexão de braço", "Flexão inclinada", "Flexão fechada",
        "Rosca com mochila", "Rosca alternada com garrafas", "Rosca concentrada com mochila"
    )
    private val backTricepsGym = listOf(
        "Puxada frontal", "Remada baixa", "Remada unilateral", "Barra fixa", "Face pull",
        "Tríceps pulley", "Tríceps francês", "Tríceps francês em pé", "Tríceps coice"
    )
    private val backTricepsHome = listOf(
        "Remada com mochila", "Remada unilateral com mochila", "Pullover com mochila",
        "Tríceps testa com mochila", "Tríceps coice com garrafas"
    )

    private data class ExercisePerformance(
        val completionRatio: Double,
        val averageWeightKg: Double,
        val averageReps: Double,
        val completedSetCount: Int
    )

    private data class HistoryStats(
        val countsByExercise: Map<String, Int>,
        val latestByExercise: Map<String, Long>,
        val completedSetsByExercise: Map<String, Int>,
        val latestPerformanceByExercise: Map<String, ExercisePerformance>,
        val referenceAt: Long
    )

    /**
     * Cyclic sequences are designed so the last session and the first session
     * of the next cycle are also different, with no shared trained muscles.
     */
    private fun focusSequence(profile: FitnessProfile): List<Focus> {
        val days = profile.daysPerWeek.coerceIn(2, 6)
        val isFemale = profile.trainingProfile.equals("Feminino", ignoreCase = true)
        // Goal acts as a deterministic blueprint tie-breaker, while only rotating
        // already recovery-validated circular sequences.
        val goalBlueprintOffset = when (profile.goal) {
            FitnessGoals.STRENGTH -> 0
            FitnessGoals.HYPERTROPHY -> 0
            FitnessGoals.FAT_LOSS -> 2
            FitnessGoals.DEFINITION -> 0
            FitnessGoals.CONDITIONING -> 1
            else -> 2
        }
        val blueprintRotation = profile.rotationWeek + goalBlueprintOffset

        if (!isFemale) {
            // Male profiles balance chest, back, shoulders and legs. The 5-day
            // variants use exercise-level complements where a literal duplicate
            // split would make the strict recovery cycle mathematically impossible.
            return when (days) {
                2 -> {
                    val base = listOf(Focus.PULL_LEGS, Focus.PUSH)
                    val offset = Math.floorMod(blueprintRotation, base.size)
                    base.drop(offset) + base.take(offset)
                }
                3 -> {
                    val base = listOf(Focus.PULL_NO_FACE, Focus.LOWER, Focus.PUSH)
                    val offset = Math.floorMod(blueprintRotation, base.size)
                    base.drop(offset) + base.take(offset)
                }
                4 -> {
                    val base = listOf(Focus.CHEST_TRICEPS, Focus.PULL_NO_FACE, Focus.SHOULDERS, Focus.LOWER)
                    val offset = Math.floorMod(goalBlueprintOffset, base.size)
                    base.drop(offset) + base.take(offset)
                }
                5 -> {
                    val blueprint = when (Math.floorMod(blueprintRotation, 3)) {
                        // Extra pull exposure.
                        0 -> listOf(Focus.CHEST_TRICEPS, Focus.PULL_NO_FACE, Focus.SHOULDERS, Focus.LOWER, Focus.PULL_NO_FACE)
                        // Extra chest/triceps exposure. Keep the four-day base, but use a
                        // posterior-delt-only shoulder session: Development would recruit
                        // triceps and cannot sit next to either chest/triceps session in a
                        // five-session strict recovery cycle.
                        1 -> listOf(Focus.CHEST_TRICEPS, Focus.PULL_NO_FACE, Focus.CHEST_TRICEPS, Focus.LOWER, Focus.SHOULDERS_REAR)
                        // Extra shoulder exposure: use a posterior-delt isolation day, keeping
                        // it separate from the development/triceps shoulder session.
                        else -> listOf(Focus.CHEST_TRICEPS, Focus.PULL_NO_FACE, Focus.SHOULDERS, Focus.LOWER, Focus.SHOULDERS_REAR)
                    }
                    arrangeFiveDayBlueprintByBacktracking(blueprint)
                }
                else -> {
                    val base = listOf(
                        Focus.PULL_NO_FACE, Focus.LOWER, Focus.CHEST_TRICEPS,
                        Focus.PULL_NO_FACE, Focus.LOWER, Focus.SHOULDERS
                    )
                    val offset = Math.floorMod(goalBlueprintOffset, base.size)
                    base.drop(offset) + base.take(offset)
                }
            }
        }

        // Female profiles retain the existing lower-body emphasis. The six-day
        // cycle is normalized to two lower-body exposures, never three.
        val base = when (days) {
            2 -> listOf(Focus.PULL_LEGS, Focus.PUSH)
            3 -> listOf(Focus.PULL, Focus.LOWER, Focus.PUSH)
            4 -> when (Math.floorMod(profile.rotationWeek, 3)) {
                0 -> listOf(Focus.PULL, Focus.LOWER, Focus.PUSH, Focus.LOWER)
                1 -> listOf(Focus.CHEST_BICEPS, Focus.LOWER, Focus.ARMS, Focus.LOWER)
                else -> listOf(Focus.CHEST_BICEPS, Focus.LOWER, Focus.BACK_TRICEPS, Focus.LOWER)
            }
            5 -> listOf(Focus.PUSH, Focus.LOWER, Focus.ARMS, Focus.LOWER, Focus.PULL)
            else -> listOf(Focus.PULL_NO_FACE, Focus.LOWER, Focus.PUSH, Focus.PULL_NO_FACE, Focus.LOWER, Focus.PUSH)
        }
        val offset = Math.floorMod(blueprintRotation, base.size)
        return base.drop(offset) + base.take(offset)
    }

    /**
     * Places the five sessions deterministically using the same cyclic recovery rule
     * used by the final exercise-level validator. The input order is the tie-breaker,
     * so the result is stable for a given rotationWeek.
     */
    private fun arrangeFiveDayBlueprintByBacktracking(blueprint: List<Focus>): List<Focus> {
        if (blueprint.size != 5) return blueprint
        val used = BooleanArray(blueprint.size)
        val arranged = mutableListOf<Focus>()
        var answer: List<Focus>? = null

        fun canFollow(previous: Focus, next: Focus): Boolean =
            previous.units.intersect(next.units).isEmpty()

        fun search() {
            if (answer != null) return
            if (arranged.size == blueprint.size) {
                if (canFollow(arranged.last(), arranged.first())) answer = arranged.toList()
                return
            }
            blueprint.indices.forEach { originalIndex ->
                if (answer != null || used[originalIndex]) return@forEach
                val candidate = blueprint[originalIndex]
                val previous = arranged.lastOrNull()
                if (previous != null && !canFollow(previous, candidate)) return@forEach

                used[originalIndex] = true
                arranged += candidate
                search()
                arranged.removeAt(arranged.lastIndex)
                used[originalIndex] = false
            }
        }

        search()
        return answer ?: blueprint
    }

    fun generate(
        profile: FitnessProfile,
        cycleId: Long = System.currentTimeMillis(),
        history: List<WorkoutLog> = emptyList()
    ): List<WorkoutPlan> {
        val sessionProfile = profile.copy(
            maxDurationMinutes = profile.maxDurationMinutes.coerceAtLeast(45),
            daysPerWeek = profile.daysPerWeek.coerceIn(2, 6)
        )
        val historyStats = historyStats(history)
        val chosenSplit = TrainingSplits.resolve(sessionProfile.split, sessionProfile.daysPerWeek)
        if (chosenSplit != TrainingSplits.AUTO) {
            return generateChosenSplit(sessionProfile, chosenSplit, cycleId, historyStats)
        }
        val sequence = focusSequence(sessionProfile)
        val usedInRoutine = mutableMapOf<Focus, MutableSet<String>>()
        val ageAdjusted = sessionProfile.age < 18 || sessionProfile.age >= 65
        // Time budget is goal-aware: long strength rests deliberately reduce exercise count.
        val exerciseSlots = slotsFor(sessionProfile.goal, sessionProfile.maxDurationMinutes)
        return sequence.mapIndexed { dayIndex, focus ->
            val nextFocus = sequence[(dayIndex + 1) % sequence.size]
            val usedForFocus = usedInRoutine.getOrPut(focus) { linkedSetOf() }
            val candidates = candidatesFor(focus, sessionProfile)
            // The smart generator uses only the bundled local catalogue for all exercise data.
            val ordered = candidates
            val isFemale = sessionProfile.trainingProfile.equals("Feminino", true)
            val femaleAccessoryDay = isFemale && dayIndex in PersonalizedWorkoutGenerator.accessoryTrainingDays(
                sessionProfile.daysPerWeek, sessionProfile.trainingProfile
            )
            val accessoryCore = femaleAccessoryDay || when (sessionProfile.goal) {
                FitnessGoals.CONDITIONING -> true
                FitnessGoals.WELLNESS -> false
                FitnessGoals.FAT_LOSS -> sessionProfile.daysPerWeek >= 3 && dayIndex in setOf(0, 1, 2, 4)
                FitnessGoals.HYPERTROPHY -> focus == Focus.LOWER && nextFocus == Focus.PUSH && sequence.size >= 3
                else -> false
            }
            val accessoryCardio = femaleAccessoryDay || sessionProfile.goal in setOf(
                FitnessGoals.FAT_LOSS, FitnessGoals.DEFINITION, FitnessGoals.CONDITIONING, FitnessGoals.WELLNESS
            )

            val chestComplementPullIndex = sequence.indices.firstOrNull { index ->
                sequence[index] == Focus.PULL_NO_FACE && sequence[(index - 1 + sequence.size) % sequence.size] == Focus.SHOULDERS
            } ?: sequence.indexOf(Focus.PULL_NO_FACE)
            val addFirstPullChestIsolation = !sessionProfile.trainingProfile.equals("Feminino", true) &&
                sessionProfile.daysPerWeek == 6 && dayIndex == chestComplementPullIndex && focus == Focus.PULL_NO_FACE
            val targetSequence = targetSequence(focus, exerciseSlots, sessionProfile)
            val accessoryMobility = sessionProfile.goal == FitnessGoals.WELLNESS
            val accessoryCount = (if (accessoryCore) 1 else 0) + (if (accessoryCardio) 1 else 0) +
                (if (accessoryMobility) 1 else 0) + (if (addFirstPullChestIsolation) 1 else 0)
            val mainCount = (exerciseSlots - accessoryCount).coerceAtLeast(if (sessionProfile.goal == FitnessGoals.STRENGTH) 2 else 1)
            val initiallyChosen = chooseBalancedExercises(
                ordered = ordered,
                focus = focus,
                targetSequence = targetSequence.take(mainCount),
                profile = sessionProfile,
                stats = historyStats,
                alreadyUsedInRoutine = usedForFocus,
                cycleId = cycleId,
                dayIndex = dayIndex
            )
            val chosen = balanceComposition(initiallyChosen, ordered, mainCount, sessionProfile.goal).toMutableList()
            if (focus == Focus.PUSH && "Peito" !in WorkoutMuscleGroups.labels(chosen)) {
                val chestName = if (sessionProfile.trainingPlace == "Academia") "Supino reto" else "Flexão de braço"
                val chestAnchor = ordered.firstOrNull { normalize(it.name).contains("supino") || normalize(it.name) == "flexao de braco" }
                    ?: WorkoutCatalog.exerciseBank.firstOrNull { it.name == chestName }
                        ?.takeIf { PersonalizedWorkoutGenerator.allowedByRestrictions(it, sessionProfile.restrictions) }
                if (chestAnchor != null) {
                    if (chosen.size >= mainCount) chosen.removeAt(chosen.lastIndex)
                    chosen += chestAnchor
                }
            }
            if (focus == Focus.PUSH && "Ombros" !in WorkoutMuscleGroups.labels(chosen)) {
                val shoulderName = if (sessionProfile.trainingPlace == "Academia") "Elevação lateral" else "Elevação lateral com garrafas"
                val shoulderAnchor = ordered.firstOrNull { normalize(it.name).contains("elevacao lateral") }
                    ?: WorkoutCatalog.exerciseBank.firstOrNull { it.name == shoulderName }
                        ?.takeIf { PersonalizedWorkoutGenerator.allowedByRestrictions(it, sessionProfile.restrictions) }
                if (shoulderAnchor != null) {
                    if (chosen.size >= mainCount) chosen.removeAt(chosen.lastIndex)
                    chosen += shoulderAnchor
                }
            }

            if (isFemale && (focus == Focus.LOWER || focus == Focus.PULL_LEGS)) {
                val hipName = if (sessionProfile.trainingPlace == "Academia") "Elevação pélvica" else "Ponte de glúteos"
                val hip = WorkoutCatalog.exerciseBank.firstOrNull { it.name == hipName }
                    ?.takeIf { PersonalizedWorkoutGenerator.allowedByRestrictions(it, sessionProfile.restrictions) }
                if (hip != null && chosen.none { it.name == hip.name }) {
                    if (chosen.size >= mainCount && chosen.isNotEmpty()) chosen.removeAt(chosen.lastIndex)
                    chosen.add(0, hip)
                }
            }

            if (addFirstPullChestIsolation) {
                val chestIsolationName = if (sessionProfile.trainingPlace == "Academia") "Crossover" else "Crucifixo com garrafas"
                WorkoutCatalog.exerciseBank.firstOrNull { it.name == chestIsolationName }
                    ?.takeIf { PersonalizedWorkoutGenerator.allowedByRestrictions(it, sessionProfile.restrictions) }
                    ?.let { chosen += it }
            }

            val hasCore = chosen.any {
                if (femaleAccessoryDay) it.name in setOf("Abdominal crunch", "Bird dog", "Superman")
                else WorkoutMuscleGroups.fatigueUnits(it).contains("CORE")
            }
            if (accessoryCore && !hasCore) {
                val coreCandidate = listOf("Abdominal crunch", "Bird dog", "Superman")
                    .mapNotNull { name -> WorkoutCatalog.exerciseBank.firstOrNull { it.name == name } }
                    .firstOrNull { PersonalizedWorkoutGenerator.allowedByRestrictions(it, sessionProfile.restrictions) }
                if (coreCandidate != null) chosen += coreCandidate
            }
            if (accessoryCardio) {
                val cardioName = if (sessionProfile.trainingPlace == "Academia") "Bicicleta ergométrica" else "Marcha estacionária"
                WorkoutCatalog.exerciseBank.firstOrNull { it.name == cardioName }
                    ?.takeIf { PersonalizedWorkoutGenerator.allowedByRestrictions(it, sessionProfile.restrictions) }
                    ?.let { chosen += it }
            }
            if (accessoryMobility) {
                WorkoutCatalog.exerciseBank.firstOrNull { it.name == "Mobilidade de quadril" || it.name == "Mobilidade torácica" }
                    ?.let { chosen += it }
            }

            // Restrictions can remove every strength movement of a split. Never deliver an empty
            // day: fill it with core and mobility that respect the same restrictions.
            val strengthCount = chosen.count { !isAccessory(it) }
            if (strengthCount < 2) {
                listOf("Abdominal crunch", "Mobilidade torácica", "Mobilidade de quadril")
                    .mapNotNull { name -> WorkoutCatalog.exerciseBank.firstOrNull { it.name == name } }
                    .filter { PersonalizedWorkoutGenerator.allowedByRestrictions(it, sessionProfile.restrictions) }
                    .forEach { chosen += it }
            }
            val lightSession = strengthCount == 0

            var primaryStrengthCompounds = 0
            val configured = adaptToExperience(chosen.distinctBy { it.name }, sessionProfile)
                .map { exercise ->
                    var base = PersonalizedWorkoutGenerator.configureExercise(exercise, sessionProfile, ageAdjusted)
                    if (sessionProfile.goal == FitnessGoals.STRENGTH) {
                        val primaryCompound = isCompound(exercise) && !ageAdjusted && sessionProfile.experience != "Iniciante" && primaryStrengthCompounds < 2
                        if (isCompound(exercise)) primaryStrengthCompounds++
                        base = base.copy(reps = if (primaryCompound) "3–6" else "6–8")
                    }
                    if (sessionProfile.goal == FitnessGoals.WELLNESS) {
                        base = base.copy(tip = "Mantenha esforço confortável, preserve a técnica e encerre cada série antes da falha.")
                    }
                    applyPerformanceGuidance(base, historyStats.latestPerformanceByExercise[normalize(exercise.name)])
                }
            val trimmed = fitToDuration(configured, sessionProfile, ageAdjusted)
            val fitted = if (lightSession) trimmed else fillTime(trimmed, ordered, sessionProfile, ageAdjusted, historyStats)
            val focusName = when (focus) {
                Focus.UPPER -> "Membros superiores"
                Focus.CHEST_BACK -> "Peito e costas"
                Focus.CHEST_BICEPS -> "Peito e bíceps"
                Focus.BACK_TRICEPS -> "Costas e tríceps"
                Focus.ARMS -> "Bíceps e tríceps"
                Focus.PULL -> "Costas e bíceps"
                Focus.PULL_NO_FACE -> "Costas e bíceps"
                Focus.PULL_LEGS -> "Costas, bíceps e pernas"
                Focus.CHEST_TRICEPS -> "Peito e tríceps"
                Focus.SHOULDERS -> "Ombros"
                Focus.SHOULDERS_REAR -> "Ombros · deltoide posterior"
                Focus.SHOULDERS_CHEST_ISO -> "Ombros e peito"
                Focus.PUSH -> "Peito, ombros e tríceps"
                Focus.LOWER -> if (sessionProfile.trainingProfile.equals("Feminino", true)) "Pernas e glúteos" else "Pernas"
            }
            val displayName = if (lightSession) "Core e mobilidade" else focusName
            val level = if (ageAdjusted && sessionProfile.experience == "Avançado") {
                "Intermediário · volume adaptado"
            } else sessionProfile.experience
            WorkoutPlan(
                id = "personalized-$cycleId-${dayIndex + 1}",
                name = displayName,
                split = if (sessionProfile.daysPerWeek == 2) "Superior / inferior" else "Divisão adaptativa · ${focus.id}",
                goal = sessionProfile.goal,
                level = level,
                durationMinutes = sessionProfile.maxDurationMinutes,
                days = "${sessionProfile.daysPerWeek}x por semana",
                description = if (lightSession) {
                    "Sessão leve: nenhum exercício de $focusName é compatível com suas restrições."
                } else buildDescription(sessionProfile, displayName, ageAdjusted, historyStats),
                exercises = fitted,
                isCustom = true,
                isPersonalized = true
            )
        }.also { plans ->
            requireRecoverySafe(plans)
            requireWeeklyExposureRules(sessionProfile, plans)
        }
    }

    /** A movement pattern of a session: the first candidates are the gym ones, then home ones. */
    private enum class Slot(val gym: List<String>, val home: List<String>) {
        SQUAT(listOf("Agachamento livre", "Leg press 45°"), listOf("Agachamento com peso corporal", "Afundo")),
        HINGE(listOf("Stiff", "Good morning"), listOf("Stiff com mochila", "Ponte de glúteos")),
        LUNGE(listOf("Leg press 45°", "Afundo", "Avanço alternado"), listOf("Afundo", "Avanço alternado")),
        QUAD(listOf("Cadeira extensora", "Leg press 45°"), listOf("Avanço alternado", "Afundo")),
        HAMSTRING(listOf("Mesa flexora", "Stiff"), listOf("Stiff com mochila", "Ponte de glúteos")),
        GLUTE(listOf("Elevação pélvica", "Abdução de quadril"), listOf("Ponte de glúteos", "Abdução de quadril com miniband")),
        CALF(listOf("Panturrilha em pé"), listOf("Elevação de panturrilha")),
        CHEST(listOf("Supino reto", "Supino inclinado"), listOf("Flexão de braço", "Flexão inclinada")),
        CHEST_UPPER(listOf("Supino inclinado", "Supino reto"), listOf("Flexão inclinada", "Flexão de braço")),
        FLY(listOf("Crucifixo", "Crossover"), listOf("Crucifixo com garrafas", "Flexão fechada")),
        PULLDOWN(listOf("Puxada frontal", "Puxada neutra", "Barra fixa"), listOf("Pullover com mochila", "Pullover com garrafa")),
        ROW(listOf("Remada baixa", "Remada curvada", "Remada unilateral", "Remada articulada com apoio"),
            listOf("Remada com mochila", "Remada unilateral com mochila", "Remada com mochila apoiada")),
        REAR(listOf("Face pull", "Crucifixo inverso na polia", "Crucifixo inverso com halteres"),
            listOf("Crucifixo inverso com garrafas", "Crucifixo inverso com miniband")),
        PRESS(listOf("Desenvolvimento", "Flexão pike"), listOf("Desenvolvimento com garrafas", "Flexão pike")),
        LATERAL(listOf("Elevação lateral"), listOf("Elevação lateral com garrafas")),
        BICEPS(listOf("Rosca direta", "Rosca martelo", "Rosca concentrada"),
            listOf("Rosca com mochila", "Rosca alternada com garrafas", "Rosca concentrada com mochila")),
        TRICEPS(listOf("Tríceps pulley", "Tríceps francês", "Tríceps coice", "Tríceps francês em pé"),
            listOf("Tríceps testa com mochila", "Tríceps coice com garrafas", "Flexão fechada", "Mergulho no banco")),
        CORE(listOf("Abdominal crunch", "Bird dog", "Superman"), listOf("Abdominal crunch", "Bird dog", "Superman"))
    }

    private data class Session(val name: String, val slots: List<Slot>)

    private fun sessionsFor(split: String, days: Int, rotation: Int): List<Session> {
        fun session(name: String, vararg slots: Slot) = Session(name, slots.toList())
        val push = session("Empurrar · peito, ombros e tríceps",
            Slot.CHEST, Slot.PRESS, Slot.TRICEPS, Slot.CHEST_UPPER, Slot.LATERAL, Slot.FLY, Slot.TRICEPS)
        val pull = session("Puxar · costas e bíceps",
            Slot.PULLDOWN, Slot.ROW, Slot.BICEPS, Slot.REAR, Slot.ROW, Slot.BICEPS, Slot.CORE)
        val legs = session("Pernas e glúteos",
            Slot.SQUAT, Slot.HINGE, Slot.QUAD, Slot.HAMSTRING, Slot.CALF, Slot.GLUTE, Slot.CORE)
        val upper = session("Superiores",
            Slot.CHEST, Slot.ROW, Slot.PRESS, Slot.PULLDOWN, Slot.BICEPS, Slot.TRICEPS, Slot.LATERAL)
        val lower = session("Inferiores e abdômen",
            Slot.SQUAT, Slot.HINGE, Slot.CALF, Slot.CORE, Slot.LUNGE, Slot.HAMSTRING, Slot.GLUTE)

        fun cycle(base: List<Session>): List<Session> {
            val offset = Math.floorMod(rotation * days, base.size)
            return List(days) { base[(it + offset) % base.size] }
        }

        return when (split) {
            TrainingSplits.FULL_BODY -> cycle(listOf(
                session("Corpo inteiro A", Slot.SQUAT, Slot.CHEST, Slot.ROW, Slot.PRESS, Slot.HINGE, Slot.BICEPS, Slot.TRICEPS, Slot.CORE),
                session("Corpo inteiro B", Slot.HINGE, Slot.CHEST_UPPER, Slot.PULLDOWN, Slot.LATERAL, Slot.LUNGE, Slot.TRICEPS, Slot.BICEPS, Slot.CORE),
                session("Corpo inteiro C", Slot.LUNGE, Slot.CHEST, Slot.ROW, Slot.PRESS, Slot.HAMSTRING, Slot.BICEPS, Slot.TRICEPS, Slot.CORE)
            ))
            TrainingSplits.UPPER_LOWER -> cycle(listOf(upper, lower))
            TrainingSplits.ABC -> cycle(listOf(push, pull, legs))
            TrainingSplits.HYBRID -> cycle(listOf(push, pull, legs, upper, lower))
            TrainingSplits.ABCD -> cycle(listOf(
                session("Peito e tríceps", Slot.CHEST, Slot.CHEST_UPPER, Slot.TRICEPS, Slot.FLY, Slot.TRICEPS),
                pull.copy(name = "Costas e bíceps"),
                session("Ombros e abdômen", Slot.PRESS, Slot.LATERAL, Slot.CORE, Slot.REAR, Slot.LATERAL, Slot.CORE),
                legs
            ))
            TrainingSplits.ABCD_ARMS -> cycle(listOf(
                session("Peito e ombros", Slot.CHEST, Slot.PRESS, Slot.CHEST_UPPER, Slot.LATERAL, Slot.FLY),
                session("Costas", Slot.PULLDOWN, Slot.ROW, Slot.REAR, Slot.ROW, Slot.PULLDOWN, Slot.CORE),
                legs,
                session("Braços e panturrilha", Slot.BICEPS, Slot.TRICEPS, Slot.CALF, Slot.BICEPS, Slot.TRICEPS, Slot.BICEPS, Slot.TRICEPS)
            ))
            else -> cycle(listOf(
                session("Peito", Slot.CHEST, Slot.CHEST_UPPER, Slot.FLY, Slot.CHEST, Slot.FLY),
                session("Costas", Slot.PULLDOWN, Slot.ROW, Slot.ROW, Slot.PULLDOWN, Slot.ROW),
                legs,
                session("Ombros", Slot.PRESS, Slot.LATERAL, Slot.REAR, Slot.LATERAL, Slot.REAR),
                session("Braços e abdômen", Slot.BICEPS, Slot.TRICEPS, Slot.CORE, Slot.BICEPS, Slot.TRICEPS, Slot.BICEPS, Slot.TRICEPS)
            ))
        }
    }

    /**
     * Builds the split the user picked. The muscle order is theirs, so the automatic
     * recovery and weekly-exposure rules do not apply here.
     */
    private fun generateChosenSplit(
        profile: FitnessProfile,
        split: String,
        cycleId: Long,
        stats: HistoryStats
    ): List<WorkoutPlan> {
        val bank = WorkoutCatalog.exerciseBank.associateBy { it.name }
        val ageAdjusted = profile.age < 18 || profile.age >= 65
        val female = profile.trainingProfile.equals("Feminino", true)
        val home = profile.trainingPlace != "Academia"
        val cardio = female || profile.goal in setOf(
            FitnessGoals.FAT_LOSS, FitnessGoals.DEFINITION, FitnessGoals.CONDITIONING, FitnessGoals.WELLNESS
        )
        val variation = profile.rotationWeek + profile.planRevision
        val limit = if (split == TrainingSplits.FULL_BODY) 8
            else slotsFor(profile.goal, profile.maxDurationMinutes).coerceAtLeast(5)

        return sessionsFor(split, profile.daysPerWeek, profile.rotationWeek).mapIndexed { dayIndex, session ->
            val slots = session.slots.toMutableList()
            if (female && Slot.SQUAT in slots) {
                slots.remove(Slot.GLUTE)
                slots.add(1, Slot.GLUTE)
            }
            val chosen = mutableListOf<ExerciseSpec>()
            val used = mutableMapOf<Slot, Int>()
            slots.forEach { slot ->
                if (chosen.size >= limit) return@forEach
                val names = if (home) slot.home else slot.gym
                // A repeated slot takes the next movement, so one session never repeats an exercise.
                val turn = used.getOrDefault(slot, 0)
                used[slot] = turn + 1
                val start = variation + dayIndex / 3 + turn
                names.indices.map { names[Math.floorMod(start + it, names.size)] }
                    .mapNotNull(bank::get)
                    .firstOrNull { candidate ->
                        chosen.none { it.name == candidate.name } &&
                            PersonalizedWorkoutGenerator.allowedByRestrictions(candidate, profile.restrictions)
                    }?.let { chosen += it }
            }
            if (cardio) {
                bank[if (home) "Marcha estacionária" else "Bicicleta ergométrica"]
                    ?.takeIf { PersonalizedWorkoutGenerator.allowedByRestrictions(it, profile.restrictions) }
                    ?.let { chosen += it }
            }
            val light = chosen.count { !isAccessory(it) } < 2
            if (light) {
                listOf("Abdominal crunch", "Mobilidade torácica", "Mobilidade de quadril")
                    .mapNotNull(bank::get)
                    .filter { PersonalizedWorkoutGenerator.allowedByRestrictions(it, profile.restrictions) }
                    .filter { extra -> chosen.none { it.name == extra.name } }
                    .forEach { chosen += it }
            }

            var compounds = 0
            val configured = adaptToExperience(chosen, profile).map { exercise ->
                var base = PersonalizedWorkoutGenerator.configureExercise(exercise, profile, ageAdjusted)
                if (profile.goal == FitnessGoals.STRENGTH) {
                    val primary = isCompound(exercise) && !ageAdjusted && profile.experience != "Iniciante" && compounds < 2
                    if (isCompound(exercise)) compounds++
                    base = base.copy(reps = if (primary) "3–6" else "6–8")
                }
                applyPerformanceGuidance(base, stats.latestPerformanceByExercise[normalize(exercise.name)])
            }
            val letter = 'A' + dayIndex
            WorkoutPlan(
                id = "personalized-$cycleId-${dayIndex + 1}",
                name = "$letter · ${session.name}",
                split = split,
                goal = profile.goal,
                level = if (ageAdjusted && profile.experience == "Avançado") "Intermediário · volume adaptado" else profile.experience,
                durationMinutes = profile.maxDurationMinutes,
                days = "${profile.daysPerWeek}x por semana",
                description = if (light) "Sessão leve: suas restrições deixam poucos exercícios disponíveis para este dia."
                    else "Divisão $split escolhida na ficha.",
                exercises = fitToDuration(configured, profile, ageAdjusted).let { trimmed ->
                    // The other place's movements come last; fillTime keeps only what this place allows.
                    val pool = (session.slots.flatMap { if (home) it.home else it.gym } +
                        session.slots.flatMap { if (home) it.gym else it.home }).distinct().mapNotNull(bank::get)
                    if (light) trimmed else fillTime(trimmed, pool, profile, ageAdjusted, stats)
                },
                isCustom = true,
                isPersonalized = true
            )
        }
    }

    /** Technically demanding movements and the simpler ones a beginner gets instead. */
    private val beginnerSwaps = mapOf(
        "Agachamento livre" to listOf("Leg press 45°", "Cadeira extensora", "Afundo", "Avanço alternado"),
        "Barra fixa" to listOf("Puxada frontal", "Puxada neutra"),
        "Remada curvada" to listOf("Remada baixa", "Remada articulada com apoio"),
        "Good morning" to listOf("Mesa flexora", "Elevação pélvica"),
        "Levantamento terra" to listOf("Mesa flexora", "Elevação pélvica"),
        "Stiff" to listOf("Mesa flexora", "Elevação pélvica"),
        "Flexão pike" to listOf("Desenvolvimento", "Desenvolvimento com garrafas", "Elevação lateral", "Elevação lateral com garrafas")
    )

    private fun adaptToExperience(chosen: List<ExerciseSpec>, profile: FitnessProfile): List<ExerciseSpec> {
        if (profile.experience != "Iniciante") return chosen
        val home = profile.trainingPlace != "Academia"
        val result = chosen.toMutableList()
        chosen.forEach { hard ->
            val options = beginnerSwaps[hard.name] ?: return@forEach
            val easy = options.mapNotNull { name -> WorkoutCatalog.exerciseBank.firstOrNull { it.name == name } }
                .filter { fitsPlace(it, home) && PersonalizedWorkoutGenerator.allowedByRestrictions(it, profile.restrictions) }
                // Never trains a muscle the original movement did not, so recovery is preserved.
                .firstOrNull { candidate ->
                    result.none { it.name == candidate.name } &&
                        WorkoutMuscleGroups.fatigueUnits(hard).containsAll(WorkoutMuscleGroups.fatigueUnits(candidate))
                } ?: return@forEach
            result[result.indexOfFirst { it.name == hard.name }] = easy
        }
        return result
    }

    private fun fitsPlace(exercise: ExerciseSpec, home: Boolean): Boolean {
        if (!home) return true
        val equipment = exercise.equipment.lowercase(Locale.ROOT)
        return listOf("peso corporal", "garrafa", "mochila", "miniband", "colchonete", "banco").any(equipment::contains)
    }

    private fun maxExercises(profile: FitnessProfile, ageAdjusted: Boolean): Int = when {
        ageAdjusted || profile.experience == "Iniciante" -> 9
        profile.goal == FitnessGoals.STRENGTH -> 9
        else -> 12
    }

    /**
     * Uses the time the user informed: adds movements for muscles the session already trains
     * until it gets close to the limit, without ever passing it.
     */
    private fun fillTime(
        session: List<ExerciseSpec>,
        pool: List<ExerciseSpec>,
        profile: FitnessProfile,
        ageAdjusted: Boolean,
        stats: HistoryStats
    ): List<ExerciseSpec> {
        val result = session.toMutableList()
        val trained = session.filterNot(::isAccessory)
            .flatMap { WorkoutMuscleGroups.fatigueUnits(it) }.toSet()
        val limit = profile.maxDurationMinutes.toDouble()
        val home = profile.trainingPlace != "Academia"
        for (candidate in pool) {
            if (result.size >= maxExercises(profile, ageAdjusted) || estimatedMinutes(result) >= limit * 0.9) break
            if (result.any { it.name == candidate.name } || isAccessory(candidate)) continue
            if (profile.experience == "Iniciante" && candidate.name in beginnerSwaps) continue
            if (!fitsPlace(candidate, home)) continue
            if (!PersonalizedWorkoutGenerator.allowedByRestrictions(candidate, profile.restrictions)) continue
            val units = WorkoutMuscleGroups.fatigueUnits(candidate)
            if (units.isEmpty() || !trained.containsAll(units)) continue
            val extra = PersonalizedWorkoutGenerator.configureExercise(candidate, profile, ageAdjusted)
                .let { if (profile.goal == FitnessGoals.STRENGTH) it.copy(reps = "6–8") else it }
                .let { applyPerformanceGuidance(it, stats.latestPerformanceByExercise[normalize(candidate.name)]) }
            val position = result.indexOfFirst(::isCardio).takeIf { it >= 0 } ?: result.size
            result.add(position, extra)
            if (estimatedMinutes(result) > limit) result.removeAt(position)
        }
        return result
    }

    private const val WARMUP_MINUTES = 5.0
    private const val SECONDS_PER_SET = 40

    private fun slotsFor(goal: String, minutes: Int): Int {
        val step = when {
            minutes <= 45 -> 0
            minutes <= 60 -> 1
            minutes <= 75 -> 2
            else -> 3
        }
        return when (goal) {
            FitnessGoals.STRENGTH -> intArrayOf(4, 5, 6, 7)
            FitnessGoals.CONDITIONING -> intArrayOf(6, 7, 8, 9)
            FitnessGoals.WELLNESS -> intArrayOf(4, 5, 7, 8)
            else -> intArrayOf(5, 6, 8, 9)
        }[step]
    }

    private fun isCardio(exercise: ExerciseSpec): Boolean = exercise.reps.endsWith("min")

    private fun isAccessory(exercise: ExerciseSpec): Boolean =
        exercise.name in setOf("Bicicleta ergométrica", "Marcha estacionária", "Abdominal crunch",
            "Bird dog", "Superman", "Mobilidade torácica", "Mobilidade de quadril")

    /** Warm-up, work, rest and one minute of setup per exercise. */
    fun estimatedMinutes(exercises: List<ExerciseSpec>): Double = WARMUP_MINUTES + exercises.sumOf { e ->
        if (isCardio(e)) e.reps.substringBefore(" ").toDouble()
        else e.sets * (SECONDS_PER_SET + e.restSeconds) / 60.0 + 1.0
    }

    /** Adjusts sets and, when needed, exercises so the session fits the time the user informed. */
    private fun fitToDuration(
        exercises: List<ExerciseSpec>,
        profile: FitnessProfile,
        ageAdjusted: Boolean
    ): List<ExerciseSpec> {
        val result = exercises.toMutableList()
        val limit = profile.maxDurationMinutes.toDouble()

        fun reduceSets(floor: Int) {
            while (estimatedMinutes(result) > limit) {
                val index = result.indices.filter { !isCardio(result[it]) && result[it].sets > floor }
                    .maxByOrNull { result[it].sets * 1000 + it } ?: return
                result[index] = result[index].copy(sets = result[index].sets - 1)
            }
        }

        reduceSets(3)
        // Drop from the end, never removing a muscle group or the planned cardio.
        while (estimatedMinutes(result) > limit && result.count { !isAccessory(it) } > 3) {
            val groups = WorkoutMuscleGroups.primaryLabels(result)
            val index = result.indices.reversed().firstOrNull { i ->
                !isCardio(result[i]) && !isAccessory(result[i]) &&
                    WorkoutMuscleGroups.primaryLabels(result.filterIndexed { j, _ -> j != i }) == groups
            } ?: break
            result.removeAt(index)
        }
        reduceSets(2)

        if (!ageAdjusted) {
            val cap = when {
                profile.experience == "Iniciante" -> 3
                profile.goal == FitnessGoals.STRENGTH && profile.experience == "Avançado" -> 5
                else -> 4
            }
            while (estimatedMinutes(result) < limit * 0.75) {
                val index = result.indices.filter { !isAccessory(result[it]) && result[it].sets < cap }
                    .minByOrNull { result[it].sets * 1000 + it } ?: break
                val more = result[index].copy(sets = result[index].sets + 1)
                if (estimatedMinutes(result) + (SECONDS_PER_SET + more.restSeconds) / 60.0 > limit) break
                result[index] = more
            }
        }
        return result
    }

    fun generateAlternativeDay(
        profile: FitnessProfile,
        dayIndex: Int,
        cycleId: Long = System.currentTimeMillis(),
        history: List<WorkoutLog> = emptyList()
    ): WorkoutPlan? {
        if (dayIndex !in 0 until profile.daysPerWeek.coerceIn(2, 6)) return null
        return generate(profile.copy(planRevision = profile.planRevision + 1), cycleId, history).getOrNull(dayIndex)
    }

    /**
     * The weekly sequence is circular, so it can start at any session. When a new week replaces the
     * old one, start at the session that least overlaps the workout the athlete has just finished.
     */
    fun alignAfter(previous: WorkoutPlan, next: List<WorkoutPlan>): List<WorkoutPlan> {
        if (next.size < 2) return next
        val start = next.indices.minByOrNull {
            WorkoutMuscleGroups.recoveryOverlap(previous.exercises, next[it].exercises).size
        } ?: 0
        val ids = next.map { it.id }
        return (next.drop(start) + next.take(start)).mapIndexed { index, plan -> plan.copy(id = ids[index]) }
    }

    /** Exposed to regression tests and diagnostics. */
    fun hasSafeRecoveryBetween(plans: List<WorkoutPlan>): Boolean {
        if (plans.size < 2) return true
        val pairs = plans.zipWithNext() + listOf(plans.last() to plans.first())
        return pairs.all { (previous, current) ->
            WorkoutMuscleGroups.recoveryOverlap(previous.exercises, current.exercises).isEmpty()
        }
    }

    /** Counts weekly exposure from the real exercise labels, not from the planned focus name. */
    fun weeklyPrimaryExposure(plans: List<WorkoutPlan>): Map<String, Int> {
        val groups = listOf("Peito", "Costas", "Ombros", "Pernas")
        return groups.associateWith { group ->
            plans.count { group in WorkoutMuscleGroups.labels(it.exercises) }
        }
    }

    /** Public pure validator used by regression tests and diagnostics. */
    fun hasValidWeeklyExposure(profile: FitnessProfile, plans: List<WorkoutPlan>): Boolean {
        if (plans.size != profile.daysPerWeek.coerceIn(2, 6)) return false
        if (plans.any { WorkoutMuscleGroups.primaryLabels(it.exercises).size > 3 }) return false
        val counts = weeklyPrimaryExposure(plans)
        if (counts.values.any { it > 2 }) return false

        if (profile.trainingProfile.equals("Feminino", true)) {
            return profile.daysPerWeek < 4 || counts.getValue("Pernas") >= 2
        }

        val chest = counts.getValue("Peito")
        val back = counts.getValue("Costas")
        val shoulders = counts.getValue("Ombros")
        val legs = counts.getValue("Pernas")
        if (profile.daysPerWeek >= 3 && listOf(chest, back, shoulders, legs).any { it < 1 }) return false
        if (legs > chest || legs > back) return false
        if (profile.daysPerWeek in 4..5 && legs > 1) return false
        if (profile.daysPerWeek == 6 && legs == 2 && (chest != 2 || back != 2)) return false
        return true
    }

    private fun requireWeeklyExposureRules(profile: FitnessProfile, plans: List<WorkoutPlan>) {
        // Explicit restrictions can make one of the four groups unavailable. In that
        // case preserve the restriction and still enforce the per-session and 2x caps.
        val atMostTwoExposures = weeklyPrimaryExposure(plans).values.all { it <= 2 }
        val atMostThreeGroupsPerDay = plans.all { WorkoutMuscleGroups.primaryLabels(it.exercises).size <= 3 }
        if (profile.restrictions.isNotEmpty()) {
            check(atMostTwoExposures && atMostThreeGroupsPerDay) {
                "A distribuição ultrapassou o limite de exposição muscular permitido."
            }
        } else {
            check(hasValidWeeklyExposure(profile, plans)) {
                "A distribuição semanal não atende ao equilíbrio muscular definido para o perfil. Exposições: ${weeklyPrimaryExposure(plans)}"
            }
        }
    }

    private fun requireRecoverySafe(plans: List<WorkoutPlan>) {
        check(hasSafeRecoveryBetween(plans)) {
            "O gerador selecionou exercícios com músculos compartilhados entre sessões consecutivas."
        }
    }

    private fun candidatesFor(focus: Focus, profile: FitnessProfile): List<ExerciseSpec> {
        val home = profile.trainingPlace != "Academia"
        val names = when (focus) {
            Focus.UPPER, Focus.CHEST_BACK -> (if (home) pullHome + pushHome else pullGym + pushGym)
            Focus.CHEST_BICEPS -> if (home) chestBicepsHome else chestBicepsGym
            Focus.BACK_TRICEPS -> if (home) backTricepsHome else backTricepsGym
            Focus.ARMS -> if (home) armsHome else armsGym
            Focus.PULL -> if (home) pullHome else pullGym
            Focus.PULL_NO_FACE -> if (home) pullHome else pullGym.filterNot { it == "Face pull" }
            Focus.PULL_LEGS -> (if (home) pullHome else pullGym.filterNot { it == "Face pull" }) + (if (home) lowerHome else lowerGym)
            Focus.CHEST_TRICEPS -> if (home) chestTricepsHome else chestTricepsGym
            Focus.SHOULDERS -> if (home) shouldersHome else shouldersGym
            Focus.SHOULDERS_REAR -> if (home) shouldersRearHome else shouldersRearGym
            Focus.SHOULDERS_CHEST_ISO -> if (home) shouldersChestIsoHome else shouldersChestIsoGym
            Focus.PUSH -> if (home) pushHome else pushGym
            Focus.LOWER -> if (home) lowerHome else lowerGym
        }
        val bank = WorkoutCatalog.exerciseBank.associateBy { it.name }
        val requiredUnits = focus.units
        return names.distinct().mapNotNull(bank::get)
            .filter { PersonalizedWorkoutGenerator.allowedByRestrictions(it, profile.restrictions) }
            .filter { exercise ->
                val units = WorkoutMuscleGroups.fatigueUnits(exercise)
                units.isNotEmpty() && units.all { it in requiredUnits }
            }
            .filterNot { profile.experience == "Iniciante" && it.name in setOf("Barra fixa", "Good morning") }
            .filterNot {
                profile.goal == FitnessGoals.STRENGTH && profile.experience != "Avançado" &&
                    normalize(it.name) in setOf("levantamento terra", "good morning", "agachamento livre", "barra fixa", "remada curvada")
            }
    }

    private fun targetSequence(focus: Focus, count: Int, profile: FitnessProfile): List<String> {
        val desired = when (focus) {
            Focus.UPPER, Focus.CHEST_BACK -> listOf("BACK", "CHEST", "BICEPS", "CHEST", "TRICEPS", "SHOULDERS", "REAR_DELTS")
            Focus.CHEST_BICEPS -> listOf("CHEST", "BICEPS", "CHEST", "BICEPS", "CHEST", "BICEPS", "BICEPS")
            Focus.BACK_TRICEPS -> listOf("BACK", "TRICEPS", "BACK", "TRICEPS", "BACK", "TRICEPS", "TRICEPS")
            Focus.ARMS -> listOf("BICEPS", "TRICEPS", "BICEPS", "TRICEPS", "BICEPS", "TRICEPS", "FOREARMS")
            Focus.PULL -> listOf("BACK", "BACK", "BICEPS", "BACK", "BICEPS", "REAR_DELTS", "BACK")
            Focus.PULL_NO_FACE -> listOf("BACK", "BICEPS", "BACK", "BICEPS", "BACK", "BICEPS", "BACK")
            Focus.PULL_LEGS -> if (profile.trainingProfile.equals("Feminino", true)) {
                listOf("GLUTES", "BACK", "QUADRICEPS", "BICEPS", "HAMSTRINGS", "BACK", "GLUTES")
            } else listOf("BACK", "BICEPS", "QUADRICEPS", "HAMSTRINGS", "GLUTES", "CALVES", "BACK")
            Focus.CHEST_TRICEPS -> listOf("CHEST", "CHEST", "TRICEPS", "CHEST", "TRICEPS", "CHEST", "TRICEPS")
            Focus.SHOULDERS -> listOf("SHOULDERS", "SHOULDERS", "TRICEPS", "SHOULDERS", "TRICEPS", "SHOULDERS", "TRICEPS")
            Focus.SHOULDERS_REAR -> listOf("REAR_DELTS", "REAR_DELTS", "REAR_DELTS", "REAR_DELTS", "REAR_DELTS", "REAR_DELTS", "REAR_DELTS")
            Focus.SHOULDERS_CHEST_ISO -> listOf("CHEST", "SHOULDERS", "TRICEPS", "SHOULDERS", "CHEST", "TRICEPS", "SHOULDERS")
            Focus.PUSH -> listOf("CHEST", "CHEST", "SHOULDERS", "TRICEPS", "CHEST", "SHOULDERS", "TRICEPS")
            Focus.LOWER -> if (profile.trainingProfile.equals("Feminino", true)) {
                listOf("GLUTES", "QUADRICEPS", "HAMSTRINGS", "GLUTES", "CALVES", "QUADRICEPS", "HAMSTRINGS")
            } else {
                listOf("QUADRICEPS", "HAMSTRINGS", "QUADRICEPS", "GLUTES", "CALVES", "HAMSTRINGS", "GLUTES")
            }
        }
        return List(count) { desired[it % desired.size] }
    }

    private fun chooseBalancedExercises(
        ordered: List<ExerciseSpec>,
        focus: Focus,
        targetSequence: List<String>,
        profile: FitnessProfile,
        stats: HistoryStats,
        alreadyUsedInRoutine: MutableSet<String>,
        cycleId: Long,
        dayIndex: Int
    ): List<ExerciseSpec> {
        val selected = mutableListOf<ExerciseSpec>()
        val selectedNames = mutableSetOf<String>()
        val normalizedName: (String) -> String = ::normalize

        fun score(exercise: ExerciseSpec, target: String): Int {
            val key = normalizedName(exercise.name)
            val recentCount = stats.countsByExercise[key] ?: 0
            val lastUsedAt = stats.latestByExercise[key] ?: 0L
            val referenceAt = stats.referenceAt
            val daysSinceUse = if (lastUsedAt > 0L && referenceAt > 0L) {
                ((referenceAt - lastUsedAt).coerceAtLeast(0L) / (24L * 60L * 60L * 1000L)).toInt()
            } else Int.MAX_VALUE
            val recencyPenalty = when {
                daysSinceUse <= 3 -> 42
                daysSinceUse <= 7 -> 30
                daysSinceUse <= 14 -> 16
                daysSinceUse <= 28 -> 7
                else -> 0
            }
            val completedDosePenalty = ((stats.completedSetsByExercise[key] ?: 0) / 6).coerceAtMost(3) * 3
            val performance = stats.latestPerformanceByExercise[key]
            val performanceScore = when {
                performance == null -> 0
                performance.completionRatio < 0.5 -> -24
                performance.completionRatio < 0.8 -> -10
                performance.completionRatio >= 0.9 && performance.averageReps >= 10.0 -> 5
                performance.completionRatio >= 0.9 -> 2
                else -> 0
            }
            val usedPreviouslyInRoutine = if (key in alreadyUsedInRoutine) 1 else 0
            val targetMatch = if (targetBucket(exercise, focus) == target) 100 else 0
            val goalPreference = goalPreference(exercise, profile.goal)
            val experiencePreference = experiencePreference(exercise, profile.experience)
            val revisionRotation = Math.floorMod(
                exercise.name.hashCode() xor cycleId.toInt() xor profile.planRevision * 31 xor dayIndex * 97,
                17
            )
            // Prefer fresh movements, while retaining a target match and deterministic ordering.
            return targetMatch + goalPreference + experiencePreference + performanceScore - recentCount * 12 - recencyPenalty - completedDosePenalty - usedPreviouslyInRoutine * 90 + revisionRotation
        }

        targetSequence.forEach { target ->
            if (selected.size >= targetSequence.size) return@forEach
            val candidates = ordered.asSequence()
                .filter { it.name !in selectedNames }
                .sortedByDescending { score(it, target) }
                .toList()
            val best = candidates.firstOrNull { targetBucket(it, focus) == target }
                ?: candidates.firstOrNull()
            if (best != null) {
                selected += best
                selectedNames += best.name
                alreadyUsedInRoutine += best.name
            }
        }

        // If equipment restrictions leave a smaller pool, do not fabricate exercises.
        // Keep the available safe choices and let the UI explain the user's restrictions.
        return selected
    }

    private fun targetBucket(exercise: ExerciseSpec, focus: Focus): String {
        val name = normalize(exercise.name)
        val muscle = normalize(exercise.muscle)
        fun pullBucket(): String = when {
            "rosca" in name || "biceps" in muscle -> "BICEPS"
            "face pull" in name || "crucifixo inverso" in name || "deltoide posterior" in muscle -> "REAR_DELTS"
            else -> "BACK"
        }
        fun lowerBucket(): String = when {
            "panturrilha" in name || "panturrilha" in muscle -> "CALVES"
            "posterior" in muscle || "mesa flexora" in name || "stiff" in name || "good morning" in name -> "HAMSTRINGS"
            "glute" in muscle || "abducao" in name || "ponte" in name || "elevacao pelvica" in name -> "GLUTES"
            else -> "QUADRICEPS"
        }
        fun shoulderBucket(): String = when {
            "triceps" in name || "triceps" in muscle -> "TRICEPS"
            "ombro" in muscle || "deltoide" in muscle || "flexao pike" in name || "desenvolvimento" in name || "elevacao lateral" in name -> "SHOULDERS"
            "crucifixo" in name || "crossover" in name || "peitoral" in muscle -> "CHEST"
            else -> "SHOULDERS"
        }
        return when (focus) {
            Focus.UPPER, Focus.CHEST_BACK -> when {
                "rosca" in name || "biceps" in muscle -> "BICEPS"
                "face pull" in name || "deltoide posterior" in muscle -> "REAR_DELTS"
                "triceps" in name || "mergulho" in name || "triceps" in muscle -> "TRICEPS"
                "ombro" in muscle || "deltoide" in muscle || "flexao pike" in name || "elevacao lateral" in name -> "SHOULDERS"
                "supino" in name || "crucifixo" in name || "crossover" in name || "flexao" in name -> "CHEST"
                else -> "BACK"
            }
            Focus.CHEST_BICEPS -> if ("rosca" in name || "biceps" in muscle) "BICEPS" else "CHEST"
            Focus.BACK_TRICEPS -> when {
                "triceps" in name || "triceps" in muscle -> "TRICEPS"
                "face pull" in name || "deltoide posterior" in muscle -> "REAR_DELTS"
                else -> "BACK"
            }
            Focus.ARMS -> if ("rosca" in name || "biceps" in muscle) "BICEPS" else "TRICEPS"
            Focus.PULL, Focus.PULL_NO_FACE -> pullBucket()
            Focus.PULL_LEGS -> when {
                "rosca" in name || "biceps" in muscle -> "BICEPS"
                WorkoutMuscleGroups.fatigueUnits(exercise).any { it in setOf("QUADRICEPS", "HAMSTRINGS", "GLUTES", "CALVES") } -> lowerBucket()
                else -> "BACK"
            }
            Focus.CHEST_TRICEPS -> if ("triceps" in name || "triceps" in muscle) "TRICEPS" else "CHEST"
            Focus.SHOULDERS -> shoulderBucket()
            Focus.SHOULDERS_REAR -> "REAR_DELTS"
            Focus.SHOULDERS_CHEST_ISO -> shoulderBucket()
            Focus.PUSH -> when {
                "triceps" in name || "mergulho" in name || "triceps" in muscle -> "TRICEPS"
                "ombro" in muscle || "deltoide" in muscle || "flexao pike" in name || "elevacao lateral" in name -> "SHOULDERS"
                else -> "CHEST"
            }
            Focus.LOWER -> lowerBucket()
        }
    }

    private fun historyStats(history: List<WorkoutLog>): HistoryStats {
        // Anchor recency to the newest supplied log, not the wall clock, so identical
        // (profile, cycleId, history) inputs always produce the same routine.
        val referenceAt = history.maxOfOrNull { it.startedAt } ?: 0L
        val cutoff = referenceAt - 42L * 24L * 60L * 60L * 1000L
        val recentLogs = history.filter { it.startedAt >= cutoff }.sortedByDescending { it.startedAt }
        val counts = mutableMapOf<String, Int>()
        val latest = mutableMapOf<String, Long>()
        val sets = mutableMapOf<String, Int>()
        val latestPerformance = mutableMapOf<String, ExercisePerformance>()
        recentLogs.forEach { log ->
            log.exercises.forEach { exercise ->
                val key = normalize(exercise.name)
                counts[key] = (counts[key] ?: 0) + 1
                latest[key] = maxOf(latest[key] ?: 0L, log.startedAt)
                val completed = exercise.sets.filter { it.completed }
                sets[key] = (sets[key] ?: 0) + completed.size
                if (key !in latestPerformance && exercise.sets.isNotEmpty()) {
                    latestPerformance[key] = ExercisePerformance(
                        completionRatio = completed.size.toDouble() / exercise.sets.size.toDouble(),
                        averageWeightKg = completed.map { it.weightKg }.filter { it.isFinite() && it > 0.0 }.average().let { if (it.isNaN()) 0.0 else it },
                        averageReps = completed.map { it.reps }.filter { it > 0 }.average().let { if (it.isNaN()) 0.0 else it },
                        completedSetCount = completed.size
                    )
                }
            }
        }
        return HistoryStats(counts, latest, sets, latestPerformance, referenceAt)
    }

    private fun applyPerformanceGuidance(
        exercise: ExerciseSpec,
        performance: ExercisePerformance?
    ): ExerciseSpec {
        performance ?: return exercise
        if (performance.completedSetCount == 0) return exercise
        val guidance = when {
            performance.completionRatio < 0.6 -> "Na última sessão algumas séries ficaram pendentes. Priorize a técnica e ajuste a carga para concluir a faixa proposta."
            performance.completionRatio >= 0.9 && performance.averageReps >= 10.0 -> "Você concluiu as séries anteriores. Use a última carga registrada como referência e só progrida gradualmente se mantiver a técnica."
            performance.averageWeightKg > 0.0 -> "Use sua última carga registrada como referência e ajuste conforme a execução de hoje."
            else -> exercise.tip
        }
        return exercise.copy(tip = guidance)
    }

    private fun isCompound(exercise: ExerciseSpec): Boolean {
        val name = normalize(exercise.name)
        return listOf("agachamento", "leg press", "supino", "puxada", "remada", "barra fixa", "afundo", "avanco", "stiff", "levantamento terra", "desenvolvimento", "flexao").any(name::contains)
    }

    private fun balanceComposition(
        selected: List<ExerciseSpec>,
        candidates: List<ExerciseSpec>,
        count: Int,
        goal: String
    ): List<ExerciseSpec> {
        val ratio = when (goal) {
            FitnessGoals.STRENGTH -> 0.80
            FitnessGoals.HYPERTROPHY -> 0.55
            FitnessGoals.FAT_LOSS, FitnessGoals.CONDITIONING -> 0.65
            else -> 0.50
        }
        val targetCompounds = kotlin.math.ceil(count * ratio).toInt().coerceAtMost(count)
        val pool = (selected + candidates).distinctBy { it.name }
        val compounds = pool.filter(::isCompound)
        val isolations = pool.filterNot(::isCompound)
        return (compounds.take(targetCompounds) + isolations.take(count - targetCompounds) + pool)
            .distinctBy { it.name }.take(count)
    }

    private fun goalPreference(exercise: ExerciseSpec, goal: String): Int {
        val name = normalize(exercise.name)
        val compound = listOf("agachamento", "leg press", "supino", "puxada", "remada", "barra fixa", "afundo", "stiff")
            .any(name::contains)
        val isolation = listOf("rosca", "triceps", "elevacao lateral", "extensora", "flexora", "abducao", "crucifixo", "crossover")
            .any(name::contains)
        val unilateralOrBodyweight = listOf("peso corporal", "flexao", "afundo", "avanco", "unilateral", "mochila").any(name::contains) ||
            exercise.equipment.lowercase(Locale.ROOT).contains("peso corporal")
        val machineOrCable = listOf("polia", "maquina", "crossover", "leg press", "extensora", "flexora").any(name::contains)
        val highComplexity = listOf("levantamento terra", "good morning", "agachamento livre", "barra fixa", "remada curvada").any(name::contains)
        return when (goal) {
            FitnessGoals.STRENGTH -> if (compound) 18 else -3
            FitnessGoals.HYPERTROPHY -> if (compound || isolation) 8 else 0
            FitnessGoals.DEFINITION -> (if (isolation) 8 else 2) + if (machineOrCable) 4 else 0
            FitnessGoals.FAT_LOSS -> (if (compound) 8 else 2) + if (unilateralOrBodyweight) 4 else 0
            FitnessGoals.CONDITIONING -> (if (compound) 7 else 3) + if (unilateralOrBodyweight) 5 else 0
            else -> (if (name.contains("mobilidade")) 10 else 1) + (if (highComplexity) -15 else 0) + (if (machineOrCable || unilateralOrBodyweight) 3 else 0)
        }
    }

    private fun experiencePreference(exercise: ExerciseSpec, experience: String): Int {
        val name = normalize(exercise.name)
        val technical = listOf("barra fixa", "levantamento terra", "good morning", "remada curvada")
            .any(name::contains)
        return when (experience) {
            "Iniciante" -> if (technical) -30 else 8
            "Avançado" -> if (technical) 8 else 2
            else -> if (technical) 2 else 5
        }
    }

    private fun buildDescription(
        profile: FitnessProfile,
        name: String,
        ageAdjusted: Boolean,
        stats: HistoryStats
    ): String {
        val base = when (profile.goal) {
            FitnessGoals.FAT_LOSS -> "Sessão com foco em $name e condicionamento, selecionada para seu tempo e estrutura disponível."
            FitnessGoals.HYPERTROPHY -> "Sessão de hipertrofia para $name, equilibrando movimentos compostos e isoladores."
            FitnessGoals.DEFINITION -> "Sessão para $name com ênfase em controle, consistência e resistência muscular."
            FitnessGoals.STRENGTH -> "Sessão para $name priorizando movimentos multiarticulares e descanso maior."
            FitnessGoals.CONDITIONING -> "Sessão para $name com volume adaptado e estímulo de condicionamento."
            else -> "Sessão para $name com movimentos controlados e foco em mobilidade e capacidade funcional."
        }
        val notes = buildList {
            if (profile.trainingPlace == "Em casa") add("Exercícios adaptados para casa e equipamentos informados.")
            if (profile.restrictions.isNotEmpty()) add("Movimentos filtrados pelas restrições do perfil.")
            if (ageAdjusted) add("Volume adaptado à faixa etária.")
            if (stats.countsByExercise.isNotEmpty()) add("A seleção considera frequência, recuperação e desempenho recente para variar os movimentos.")
        }
        return (listOf(base) + notes).take(2).joinToString(" ")
    }

    private fun normalize(value: String): String = Normalizer
        .normalize(value.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .replace(Regex("\\s+"), " ")
}
