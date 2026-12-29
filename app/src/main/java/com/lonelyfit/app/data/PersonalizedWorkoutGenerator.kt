package com.lonelyfit.app.data

import java.util.Locale

object FitnessGoals {
    const val FAT_LOSS = "Emagrecimento e perda de gordura"
    const val HYPERTROPHY = "Ganho de massa muscular (hipertrofia)"
    const val DEFINITION = "Definição muscular"
    const val STRENGTH = "Ganho de força"
    const val CONDITIONING = "Condicionamento físico e resistência"
    const val WELLNESS = "Saúde, mobilidade e bem-estar"

    val all = listOf(FAT_LOSS, HYPERTROPHY, DEFINITION, STRENGTH, CONDITIONING, WELLNESS)
}

object PersonalizedWorkoutGenerator {
    private data class DayTemplate(
        val name: String,
        val split: String,
        val exercises: List<String>,
        val focusGroup: String = ""
    )

    // Pareamento por sinergia e recuperação:
    // PULL = costas + bíceps; PUSH = peito + ombros + tríceps;
    // LEGS = quadríceps + posteriores + glúteos + panturrilhas.
    // A sequência alterna as famílias para que nenhum grupo principal apareça
    // em sessões consecutivas, inclusive na virada entre ciclos semanais.
    // A divisão (PPL ou corpo inteiro) não é tratada como universalmente superior:
    // a frequência e o volume semanal são ajustados ao número de dias disponível.
    private val pullA = DayTemplate(
        "Costas e bíceps", "Divisão muscular",
        listOf("Puxada frontal", "Rosca direta", "Remada baixa", "Rosca martelo", "Remada curvada", "Barra fixa"), "PULL"
    )
    private val pushA = DayTemplate(
        "Peito, ombros e tríceps", "Divisão muscular",
        listOf("Supino reto", "Desenvolvimento", "Tríceps pulley", "Supino inclinado", "Elevação lateral", "Tríceps francês"), "PUSH"
    )
    private val legsA = DayTemplate(
        "Pernas", "Divisão muscular",
        listOf("Agachamento livre", "Mesa flexora", "Panturrilha em pé", "Leg press 45°", "Stiff", "Elevação pélvica"), "LEGS"
    )
    private val pullB = DayTemplate(
        "Costas e bíceps", "Divisão muscular",
        listOf("Barra fixa", "Rosca martelo", "Remada unilateral", "Puxada frontal", "Rosca direta", "Remada baixa"), "PULL"
    )
    private val pushB = DayTemplate(
        "Peito, ombros e tríceps", "Divisão muscular",
        listOf("Supino inclinado", "Elevação lateral", "Tríceps francês", "Crossover", "Desenvolvimento", "Mergulho no banco"), "PUSH"
    )
    private val legsB = DayTemplate(
        "Pernas", "Divisão muscular",
        listOf("Leg press 45°", "Elevação pélvica", "Mesa flexora", "Afundo", "Cadeira extensora", "Panturrilha em pé"), "LEGS"
    )

    // Duas sessões semanais: combina puxada + pernas em uma sessão e empurrada
    // na outra. Assim, mesmo quando os dois dias de treino caem próximos, não há
    // sobreposição dos grupos principais entre sessões consecutivas.
    private val twoDaySplit = listOf(
        DayTemplate(
            "Costas, bíceps e pernas", "Divisão muscular 2 dias",
            listOf("Puxada frontal", "Agachamento livre", "Rosca direta", "Remada baixa", "Stiff", "Panturrilha em pé"), "PULL_LEGS"
        ),
        DayTemplate(
            "Peito, ombros e tríceps", "Divisão muscular 2 dias",
            pushA.exercises, "PUSH"
        )
    )

    // Historical 1.0.24 order is kept only to reconstruct previously issued FIT codes.
    private val legacyThreeDaySplit = listOf(pullA, pushA, legsA)
    private val legacyFourDaySplit = listOf(pullA, pushA, legsA, pullB)
    private val legacyFiveDaySplit = listOf(pullA, pushA, legsA, pullB, pushB)
    private val legacySixDaySplit = listOf(pullA, pushA, legsA, pullB, pushB, legsB)

    private val threeDaySplit = listOf(pullA, legsA, pushA)
    // A ordem de cada ciclo começa e termina em famílias musculares diferentes.
    // Nas rotinas de 4/5 dias, o foco extra gira a cada semana para equilibrar o total em 3 semanas.
    private val fourDayCycles = listOf(
        listOf(pullA, legsA, pullB, pushA),
        listOf(legsA, pushA, legsB, pullA),
        listOf(pushA, pullA, pushB, legsA)
    )
    private val fiveDayCycles = listOf(
        listOf(pullA, legsA, pushA, pullB, legsB),
        listOf(pullA, pushA, pullB, legsA, pushB),
        listOf(legsA, pushA, legsB, pullA, pushB)
    )
    private val sixDaySplit = listOf(pullA, legsA, pushA, pullB, legsB, pushB)

    fun generate(profile: FitnessProfile, cycleId: Long = System.currentTimeMillis()): List<WorkoutPlan> =
        generateWithTemplates(profile, cycleId, templatesFor(profile))

    /** Generates a fresh day while preserving its position and muscle split. */
    fun generateAlternativeDay(
        profile: FitnessProfile,
        dayIndex: Int,
        cycleId: Long = System.currentTimeMillis()
    ): WorkoutPlan? {
        if (dayIndex !in 0 until profile.daysPerWeek.coerceIn(2, 6)) return null
        val nextExerciseRevision = profile.copy(planRevision = profile.planRevision + 1)
        return generate(nextExerciseRevision, cycleId).getOrNull(dayIndex)
    }

    /** Recreates the pre-1.0.25 weekly order so saved routines can be migrated safely. */
    fun generateLegacyRoutineForMigration(profile: FitnessProfile, cycleId: Long = 1L): List<WorkoutPlan> =
        generateWithTemplates(profile, cycleId, legacyTemplatesFor(profile))

    private fun generateWithTemplates(
        profile: FitnessProfile,
        cycleId: Long,
        templates: List<DayTemplate>
    ): List<WorkoutPlan> {
        // Full workout sheets start at 45 minutes. Older profiles that stored
        // shorter values are normalized here as well as in onboarding.
        val sessionProfile = profile.copy(maxDurationMinutes = profile.maxDurationMinutes.coerceAtLeast(45))
        val count = sessionProfile.daysPerWeek.coerceIn(2, 6)
        val slots = when (sessionProfile.goal) {
            FitnessGoals.STRENGTH -> when { sessionProfile.maxDurationMinutes <= 45 -> 4; sessionProfile.maxDurationMinutes <= 60 -> 5; else -> 5 }
            FitnessGoals.CONDITIONING -> when { sessionProfile.maxDurationMinutes <= 45 -> 6; sessionProfile.maxDurationMinutes <= 60 -> 7; else -> 7 }
            FitnessGoals.WELLNESS -> when { sessionProfile.maxDurationMinutes <= 45 -> 4; sessionProfile.maxDurationMinutes <= 60 -> 5; else -> 6 }
            else -> when { sessionProfile.maxDurationMinutes <= 45 -> 5; sessionProfile.maxDurationMinutes <= 60 -> 6; else -> 7 }
        }
        val ageAdjusted = sessionProfile.age < 18 || sessionProfile.age >= 65
        return (0 until count).map { dayIndex ->
            val baseTemplate = templates[dayIndex]
            val template = if (sessionProfile.trainingProfile.equals("Feminino", ignoreCase = true) && baseTemplate.focusGroup in setOf("LEGS", "PULL_LEGS")) {
                baseTemplate.copy(
                    name = if (baseTemplate.focusGroup == "LEGS") "Pernas e glúteos" else "Costas, bíceps e pernas",
                    split = "Prioridade inferior",
                    exercises = if (baseTemplate.focusGroup == "LEGS") {
                        listOf("Agachamento livre", "Elevação pélvica", "Abdução de quadril", "Mesa flexora", "Leg press 45°", "Stiff", "Panturrilha em pé")
                    } else {
                        listOf("Puxada frontal", "Agachamento livre", "Elevação pélvica", "Abdução de quadril", "Rosca direta", "Remada baixa", "Stiff")
                    }
                )
            } else baseTemplate
            val namesForCycle = if (sessionProfile.planRevision % 2 == 1) {
                template.exercises.map(::alternateExerciseForNextCycle)
            } else template.exercises
            val localCandidates = namesForCycle
                .map { resolveForPlace(it, sessionProfile.trainingPlace) }
                .distinctBy { it.name }
                .filter { allowedByRestrictions(it, sessionProfile.restrictions) }
            // The bundled local catalogue is the single source of exercise metadata.
            val resolvedCandidates = localCandidates.sortedWith(
                compareBy<ExerciseSpec> { goalExercisePenalty(it, sessionProfile.goal) }
                    .thenBy { it.name }
            )

            // Cardio and core are planned accessories across the week, not random extras.
            // For 2-3 training days they appear on every session; for 4-6 days they
            // alternate to provide recovery while keeping both modalities in the week.
            // Cardio and core follow one predictable weekly cadence for every objective.
            // The selected goal changes the dose (time/reps/rest), not whether the
            // athlete receives the basic accessory blocks on those planned days.
            val includeWeeklyAccessories = dayIndex in accessoryTrainingDays(
                sessionProfile.daysPerWeek,
                sessionProfile.trainingProfile
            )
            val cardioName = if (sessionProfile.trainingPlace == "Academia") "Bicicleta ergométrica" else "Marcha estacionária"
            val cardio = if (includeWeeklyAccessories) {
                WorkoutCatalog.exerciseBank.firstOrNull { it.name == cardioName }
                    ?.takeIf { allowedByRestrictions(it, sessionProfile.restrictions) }
            } else null
            val existingCore = resolvedCandidates.firstOrNull { isDirectAbdominalExercise(it) }
            val includeCore = includeWeeklyAccessories
            val core = if (includeCore) {
                existingCore ?: listOf("Abdominal crunch", "Bird dog", "Superman")
                    .asSequence()
                    .mapNotNull { name -> WorkoutCatalog.exerciseBank.firstOrNull { it.name == name } }
                    .firstOrNull { allowedByRestrictions(it, sessionProfile.restrictions) }
            } else null

            val mainExercises = resolvedCandidates
                .filterNot { isCoreExercise(it) || isCardioExercise(it) }
            val accessoryCount = listOfNotNull(core, cardio).size
            // Keep at least three resistance movements so the defining groups of a split are not
            // accidentally removed when cardio and core are appended to a short session.
            val mainSlots = (slots - accessoryCount).coerceAtLeast(if (sessionProfile.goal == FitnessGoals.STRENGTH) 2 else 3)
            val compoundRatio = when (sessionProfile.goal) {
                FitnessGoals.FAT_LOSS, FitnessGoals.CONDITIONING -> 0.65
                FitnessGoals.HYPERTROPHY -> 0.55
                FitnessGoals.DEFINITION, FitnessGoals.WELLNESS -> 0.50
                else -> 0.80
            }
            val compounds = mainExercises.filter(::isCompoundExercise)
            val isolations = mainExercises.filterNot(::isCompoundExercise)
            val targetCompounds = kotlin.math.ceil(mainSlots * compoundRatio).toInt().coerceAtMost(mainSlots)
            val femaleLowerBodyPriority = if (
                sessionProfile.trainingProfile.equals("Feminino", ignoreCase = true) &&
                template.focusGroup in setOf("LEGS", "PULL_LEGS")
            ) {
                val abduction = mainExercises.firstOrNull { it.name.contains("abdução de quadril", ignoreCase = true) }
                val directGlute = mainExercises.firstOrNull {
                    it.name in setOf("Elevação pélvica", "Ponte de glúteos") && it !== abduction
                }
                listOfNotNull(directGlute, abduction)
            } else emptyList()
            val chosenMain = (femaleLowerBodyPriority + compounds.take(targetCompounds) +
                isolations.take(mainSlots - targetCompounds) + mainExercises)
                .distinctBy { it.name }.take(mainSlots)
            val chosen = chosenMain + listOfNotNull(core, cardio)
            val configured = chosen.distinctBy { it.name }
                .map { exercise -> configureExercise(exercise, sessionProfile, ageAdjusted) }
            val level = if (ageAdjusted && sessionProfile.experience == "Avançado") "Intermediário · volume adaptado" else sessionProfile.experience
            WorkoutPlan(
                id = "personalized-$cycleId-${dayIndex + 1}",
                name = template.name,
                split = template.split,
                goal = sessionProfile.goal,
                level = level,
                durationMinutes = sessionProfile.maxDurationMinutes,
                days = "${sessionProfile.daysPerWeek}x por semana",
                description = if (mainExercises.isEmpty()) {
                    "Revise as restrições do perfil para encontrar exercícios adequados."
                } else descriptionFor(sessionProfile, ageAdjusted, template.name),
                exercises = configured,
                isCustom = true,
                isPersonalized = true
            )
        }
    }

    /**
     * Distributes repeatable low-impact cardio and core work across the week.
     * The Feminino training preference gets at least three accessory sessions
     * in 4-6 day routines, while 2-3 day routines include them every session.
     */
    fun accessoryTrainingDays(daysPerWeek: Int, trainingProfile: String = "Masculino"): Set<Int> {
        val count = daysPerWeek.coerceIn(2, 6)
        if (count <= 3) return (0 until count).toSet()
        if (!trainingProfile.equals("Feminino", ignoreCase = true)) {
            return (0 until count step 2).toSet()
        }
        return when (count) {
            4 -> setOf(0, 2, 3)
            5 -> setOf(0, 2, 4)
            else -> setOf(0, 2, 4)
        }
    }

    private fun includesWeeklyAccessories(profile: FitnessProfile, dayIndex: Int): Boolean =
        dayIndex in accessoryTrainingDays(profile.daysPerWeek, profile.trainingProfile)

    /**
     * One-time upgrade for saved, untouched generated routines from older broad splits.
     * Any routine with a recorded user edit is left intact so personal changes are never lost.
     */
    fun migrateUnmodifiedPersonalizedPlansToMuscleSplit(
        plans: List<WorkoutPlan>,
        profile: FitnessProfile
    ): List<WorkoutPlan> {
        val savedRoutine = WorkoutSequence.ordered(plans)
        val expectedCount = profile.daysPerWeek.coerceIn(2, 6)
        if (savedRoutine.size != expectedCount || savedRoutine.any { it.isModified }) return plans

        val cycleId = profile.planCreatedAt.takeIf { it > 0L } ?: 1L
        val replacement = generate(profile, cycleId)
        if (replacement.size != savedRoutine.size) return plans

        val alreadyCurrent = savedRoutine.zip(replacement).all { (saved, current) ->
            saved.name == current.name &&
                saved.split == current.split &&
                saved.exercises == current.exercises
        }
        if (alreadyCurrent) return plans

        val migratedRoutine = replacement.mapIndexed { index, current ->
            current.copy(
                id = savedRoutine[index].id,
                isCustom = true,
                isPersonalized = true,
                isModified = false,
            )
        }
        return plans.filterNot { it.isPersonalized } + migratedRoutine
    }

    private fun isCardioExercise(exercise: ExerciseSpec): Boolean =
        exercise.name in setOf("Bicicleta ergométrica", "Marcha estacionária", "Polichinelo", "Burpee") ||
            exercise.muscle.contains("Cardiorrespiratório", ignoreCase = true) ||
            exercise.muscle.equals("Cardio", ignoreCase = true)

    private fun isDirectAbdominalExercise(exercise: ExerciseSpec): Boolean =
        exercise.muscle.contains("abdômen", ignoreCase = true) ||
            exercise.name in setOf("Abdominal crunch", "Bird dog")

    private fun isCoreExercise(exercise: ExerciseSpec): Boolean =
        exercise.muscle.contains("abdômen", ignoreCase = true) ||
            exercise.muscle.contains("core", ignoreCase = true) ||
            exercise.name in setOf("Abdominal crunch", "Bird dog", "Superman")

    /**
     * One-time migration for personalized routines saved by app versions before 1.0.15.
     * Existing user edits are preserved; only missing weekly cardio/abdominal blocks are appended.
     */
    fun addMissingWeeklyAccessoriesToSavedPlans(
        plans: List<WorkoutPlan>,
        profile: FitnessProfile
    ): List<WorkoutPlan> {
        val personalizedCount = plans.count { it.isPersonalized }.coerceAtMost(profile.daysPerWeek.coerceIn(2, 6))
        if (personalizedCount == 0) return plans
        var routineIndex = 0
        return plans.map { plan ->
            if (!plan.isPersonalized) return@map plan
            val dayIndex = routineIndex++
            if (dayIndex >= personalizedCount) return@map plan
            val includeAccessories = dayIndex in accessoryTrainingDays(personalizedCount, profile.trainingProfile)
            if (!includeAccessories) return@map plan

            val additions = mutableListOf<ExerciseSpec>()
            if (plan.exercises.none(::isCardioExercise)) {
                val cardioName = if (profile.trainingPlace == "Academia") "Bicicleta ergométrica" else "Marcha estacionária"
                WorkoutCatalog.exerciseBank.firstOrNull { it.name == cardioName }
                    ?.takeIf { allowedByRestrictions(it, profile.restrictions) }
                    ?.let { additions += configureExercise(it, profile, profile.age < 18 || profile.age >= 65) }
            }
            if (plan.exercises.none(::isCoreExercise)) {
                listOf("Abdominal crunch", "Bird dog", "Superman")
                    .asSequence()
                    .mapNotNull { name -> WorkoutCatalog.exerciseBank.firstOrNull { it.name == name } }
                    .firstOrNull { allowedByRestrictions(it, profile.restrictions) }
                    ?.let { additions += configureExercise(it, profile, profile.age < 18 || profile.age >= 65) }
            }
            if (additions.isEmpty()) plan else plan.copy(exercises = plan.exercises + additions)
        }
    }

    private fun legacyTemplatesFor(profile: FitnessProfile): List<DayTemplate> = when (profile.daysPerWeek.coerceIn(2, 6)) {
        2 -> twoDaySplit
        3 -> legacyThreeDaySplit
        4 -> legacyFourDaySplit
        5 -> legacyFiveDaySplit
        else -> legacySixDaySplit
    }

    fun weeklyFocusOrder(daysPerWeek: Int, rotationWeek: Int = 0): List<String> =
        templatesForDays(daysPerWeek, rotationWeek).map { it.focusGroup }

    private fun templatesFor(profile: FitnessProfile): List<DayTemplate> =
        templatesForDays(profile.daysPerWeek, profile.rotationWeek)

    private fun templatesForDays(daysPerWeek: Int, rotationWeek: Int): List<DayTemplate> = when (daysPerWeek.coerceIn(2, 6)) {
        2 -> twoDaySplit
        3 -> threeDaySplit
        4 -> fourDayCycles[Math.floorMod(rotationWeek, fourDayCycles.size)]
        5 -> fiveDayCycles[Math.floorMod(rotationWeek, fiveDayCycles.size)]
        else -> sixDaySplit
    }

    private fun alternateExerciseForNextCycle(name: String): String = when (name) {
        "Agachamento livre" -> "Leg press 45°"
        "Leg press 45°" -> "Agachamento livre"
        "Agachamento com peso corporal" -> "Afundo"
        "Afundo" -> "Agachamento com peso corporal"
        "Supino reto" -> "Supino inclinado"
        "Supino inclinado" -> "Supino reto"
        // Use a different variant set, rather than swapping two names already
        // present together in the same template (which left the final set unchanged).
        "Puxada frontal" -> "Puxada neutra"
        "Remada baixa" -> "Remada articulada com apoio"
        "Remada curvada" -> "Remada unilateral"
        "Remada unilateral" -> "Remada curvada"
        "Stiff" -> "Mesa flexora"
        "Mesa flexora" -> "Stiff"
        "Elevação lateral" -> "Face pull"
        "Face pull" -> "Elevação lateral"
        "Abdominal crunch" -> "Bird dog"
        "Bird dog" -> "Superman"
        "Superman" -> "Abdominal crunch"
        "Flexão inclinada" -> "Flexão de braço"
        "Flexão de braço" -> "Flexão inclinada"
        "Ponte de glúteos" -> "Elevação pélvica"
        "Elevação pélvica" -> "Ponte de glúteos"
        "Mobilidade torácica" -> "Mobilidade de quadril"
        "Mobilidade de quadril" -> "Mobilidade torácica"
        "Rosca direta" -> "Rosca concentrada"
        else -> name
    }

    internal fun resolveForPlace(name: String, place: String): ExerciseSpec {
        val bank = WorkoutCatalog.exerciseBank.associateBy { it.name }
        val targetName = if (place == "Academia") name else when (name) {
            "Agachamento livre", "Leg press 45°" -> "Agachamento com peso corporal"
            "Cadeira extensora", "Afundo" -> "Afundo"
            "Supino reto" -> "Flexão de braço"
            "Supino inclinado", "Crossover" -> "Flexão inclinada"
            "Desenvolvimento" -> "Desenvolvimento com garrafas"
            "Elevação lateral" -> "Elevação lateral com garrafas"
            "Face pull" -> "Crucifixo inverso com garrafas"
            "Puxada frontal", "Puxada neutra", "Barra fixa" -> "Remada com mochila"
            "Remada baixa", "Remada unilateral", "Remada articulada com apoio" -> "Remada unilateral com mochila"
            "Remada curvada" -> "Pullover com mochila"
            "Rosca concentrada" -> "Rosca concentrada com mochila"
            "Stiff", "Good morning", "Mesa flexora", "Elevação pélvica" -> "Ponte de glúteos"
            "Abdução de quadril" -> "Abdução de quadril com miniband"
            "Rosca direta" -> "Rosca com mochila"
            "Rosca martelo" -> "Rosca alternada com garrafas"
            "Tríceps pulley", "Tríceps francês", "Tríceps francês em pé" -> "Mergulho no banco"
            "Panturrilha em pé" -> "Elevação de panturrilha"
            else -> name
        }
        return bank[targetName] ?: bank[name] ?: WorkoutCatalog.exerciseBank.first()
    }

    internal fun allowedByRestrictions(exercise: ExerciseSpec, restrictions: List<String>): Boolean {
        val name = exercise.name.lowercase(Locale.forLanguageTag("pt-BR"))
        if ("Joelhos" in restrictions && listOf("agachamento", "leg press", "extensora", "flexora", "afundo", "avanço", "panturrilha", "burpee", "polichinelo", "bicicleta", "marcha estacionária").any(name::contains)) return false
        if ("Lombar" in restrictions && listOf("stiff", "terra", "good morning", "remada curvada", "superman", "agachamento", "ponte", "elevação pélvica", "crunch").any(name::contains)) return false
        if ("Ombros" in restrictions && listOf("supino", "desenvolvimento", "elevação lateral", "flexão", "mergulho", "face pull", "puxada", "remada", "barra fixa", "rosca", "tríceps", "crossover", "crucifixo", "bird dog", "pullover").any(name::contains)) return false
        if ("Punhos" in restrictions && listOf("flexão", "supino", "rosca", "tríceps", "remada", "puxada", "barra fixa", "face pull", "bird dog", "mergulho", "desenvolvimento").any(name::contains)) return false
        if ("Sem impacto" in restrictions && listOf("burpee", "polichinelo").any(name::contains)) return false
        return true
    }

    private fun isCompoundExercise(exercise: ExerciseSpec): Boolean {
        val name = exercise.name.lowercase(java.util.Locale.ROOT)
        return listOf("agachamento", "supino", "terra", "stiff", "remada", "puxada", "desenvolvimento", "leg press", "flexão", "afundo", "avanço", "barra fixa", "burpee").any(name::contains)
    }

    private fun goalExercisePenalty(exercise: ExerciseSpec, goal: String): Int {
        val name = exercise.name.lowercase(java.util.Locale.ROOT)
        val isolation = listOf("rosca", "tríceps", "elevação lateral", "extensora", "flexora", "panturrilha", "crucifixo").any(name::contains)
        val compound = listOf("agachamento", "supino", "terra", "stiff", "remada", "puxada", "desenvolvimento", "leg press", "flexão").any(name::contains)
        val unilateral = listOf("afundo", "avanço", "unilateral", "alternado").any(name::contains)
        val machine = listOf("polia", "máquina", "crossover", "leg press", "extensora", "flexora").any(name::contains)
        val complex = listOf("terra", "barra fixa", "agachamento livre", "good morning").any(name::contains)
        return when (goal) {
            FitnessGoals.STRENGTH -> (if (compound) -5 else 0) + (if (isolation) 5 else 0)
            FitnessGoals.HYPERTROPHY -> (if (compound) -2 else 0) + (if (isolation) -1 else 0)
            FitnessGoals.FAT_LOSS, FitnessGoals.CONDITIONING -> (if (compound) -3 else 0) + (if (unilateral) -1 else 0)
            FitnessGoals.DEFINITION -> (if (isolation) -3 else 0) + (if (machine) -1 else 0)
            else -> if (complex) 5 else 0
        }
    }

    internal fun configureExercise(exercise: ExerciseSpec, profile: FitnessProfile, ageAdjusted: Boolean): ExerciseSpec {
        if (isCardioExercise(exercise)) {
            val goalAdjustedMinutes = when (profile.goal) {
                FitnessGoals.FAT_LOSS -> when { profile.maxDurationMinutes <= 45 -> 12; profile.maxDurationMinutes <= 60 -> 16; else -> 20 }
                FitnessGoals.CONDITIONING -> when { profile.maxDurationMinutes <= 45 -> 10; profile.maxDurationMinutes <= 60 -> 12; else -> 15 }
                FitnessGoals.DEFINITION -> when { profile.maxDurationMinutes <= 45 -> 8; else -> 12 }
                FitnessGoals.WELLNESS -> when { profile.maxDurationMinutes <= 45 -> 8; else -> 10 }
                FitnessGoals.STRENGTH -> when { profile.maxDurationMinutes <= 45 -> 5; profile.maxDurationMinutes <= 60 -> 8; else -> 10 }
                FitnessGoals.HYPERTROPHY -> 8
                else -> 0
            }
            return exercise.copy(sets = 1, reps = "$goalAdjustedMinutes min", restSeconds = 0)
        }
        val beginner = profile.experience == "Iniciante"
        val lowDuration = profile.maxDurationMinutes <= 30
        val baseSets = when (profile.goal) {
            FitnessGoals.STRENGTH -> when {
                beginner -> 3
                profile.experience == "Intermediário" -> 4
                else -> 5
            }
            FitnessGoals.HYPERTROPHY -> when {
                beginner || ageAdjusted -> 2
                profile.experience == "Intermediário" -> 3
                else -> 4
            }
            FitnessGoals.WELLNESS -> 2
            else -> 3
        }.let { if (lowDuration && profile.goal != FitnessGoals.STRENGTH) minOf(it, 2) else it }

        val repsAndRest = when (profile.goal) {
            FitnessGoals.STRENGTH -> if (ageAdjusted || beginner) "6–8" to 165 else "3–6" to 165
            FitnessGoals.HYPERTROPHY -> "6–10" to 105
            FitnessGoals.DEFINITION -> "10–15" to 60
            FitnessGoals.FAT_LOSS -> "10–15" to 55
            FitnessGoals.CONDITIONING -> "12–20" to 40
            else -> "10–12" to 60
        }
        val mobility = exercise.name.contains("Mobilidade") || exercise.name == "Bird dog"
        val core = isCoreExercise(exercise)
        val gluteFocused = profile.trainingProfile.equals("Feminino", ignoreCase = true) &&
            exercise.muscle.contains("glúteos", ignoreCase = true)
        val finalSets = when {
            mobility || ageAdjusted || core -> minOf(baseSets, 2)
            profile.goal == FitnessGoals.STRENGTH && isolationExercise(exercise) -> minOf(baseSets, 3)
            gluteFocused -> (baseSets + 1).coerceAtMost(4)
            else -> baseSets
        }
        val finalReps = when {
            exercise.name == "Bird dog" -> "8–10 cada lado"
            mobility -> "8–10 cada lado"
            core -> if (profile.goal == FitnessGoals.STRENGTH) "6–8" else if (profile.goal == FitnessGoals.CONDITIONING) "12–20" else "12–15"
            profile.goal == FitnessGoals.HYPERTROPHY && !isolationExercise(exercise) -> "6–10"
            profile.goal == FitnessGoals.HYPERTROPHY && isolationExercise(exercise) -> "10–15"
            else -> repsAndRest.first
        }
        val finalRest = if (mobility || core) 30 else if (profile.goal == FitnessGoals.HYPERTROPHY && isolationExercise(exercise)) 60 else if (ageAdjusted) maxOf(repsAndRest.second, 75) else repsAndRest.second
        return exercise.copy(sets = finalSets, reps = finalReps, restSeconds = finalRest)
    }

    private fun isolationExercise(exercise: ExerciseSpec): Boolean =
        listOf("rosca", "tríceps", "elevação lateral", "extensora", "flexora", "panturrilha", "crucifixo", "crossover", "abdução").any { exercise.name.contains(it, ignoreCase = true) }

    private fun descriptionFor(profile: FitnessProfile, ageAdjusted: Boolean, sessionName: String): String {
        val base = when (profile.goal) {
            FitnessGoals.FAT_LOSS -> "Força e cardio com foco em $sessionName."
            FitnessGoals.HYPERTROPHY -> "Hipertrofia com foco em $sessionName."
            FitnessGoals.DEFINITION -> "Força e resistência para $sessionName."
            FitnessGoals.STRENGTH -> "Foco em força e técnica: $sessionName."
            FitnessGoals.CONDITIONING -> "Resistência e condicionamento para $sessionName."
            else -> "Movimentos controlados para $sessionName, com foco em força e mobilidade."
        }
        val notes = buildList {
            if (ageAdjusted) add("Volume ajustado à faixa etária.")
            if (profile.restrictions.isNotEmpty()) add("Exercícios filtrados pelas restrições do perfil.")
        }
        return (listOf(base) + notes).take(2).joinToString(" ")
    }
}
