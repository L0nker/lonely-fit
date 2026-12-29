package com.lonelyfit.app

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lonelyfit.app.data.FitnessGoals
import com.lonelyfit.app.data.FitnessProfile
import com.lonelyfit.app.data.TrainingSplits
import com.lonelyfit.app.data.WorkoutSequence


@Composable
fun OnboardingScreen(
    initialProfile: FitnessProfile?,
    onComplete: (FitnessProfile) -> Unit,
    onCancel: (() -> Unit)? = null,
    initialStep: Int = 0,
    requireTrainingProfileChoice: Boolean = false
) {
    var step by remember(initialProfile, initialStep) { mutableStateOf(initialStep.coerceIn(0, 4)) }
    var goal by remember(initialProfile) { mutableStateOf(initialProfile?.goal ?: FitnessGoals.HYPERTROPHY) }
    var trainingProfile by remember(initialProfile, requireTrainingProfileChoice) {
        mutableStateOf(if (requireTrainingProfileChoice) "" else initialProfile?.trainingProfile ?: "Masculino")
    }
    var rotationWeek by remember(initialProfile) { mutableStateOf(initialProfile?.rotationWeek ?: 0) }
    var age by remember(initialProfile) { mutableStateOf(initialProfile?.age?.toString() ?: "") }
    var duration by remember(initialProfile) { mutableStateOf(maxOf(45, initialProfile?.maxDurationMinutes ?: 45)) }
    var days by remember(initialProfile) { mutableStateOf(initialProfile?.daysPerWeek ?: 3) }
    var preferredRestDay by remember(initialProfile) { mutableStateOf(initialProfile?.preferredRestDay ?: "Domingo") }
    // Rest days are never filled in by the app: only what the user already chose is shown.
    var fixedRestDays by remember(initialProfile) {
        mutableStateOf(initialProfile?.fixedRestDays.orEmpty().filter { it in WorkoutSequence.weekdays }.toSet())
    }
    var split by remember(initialProfile) { mutableStateOf(initialProfile?.split ?: TrainingSplits.AUTO) }
    var experience by remember(initialProfile) { mutableStateOf(initialProfile?.experience ?: "Iniciante") }
    var place by remember(initialProfile) { mutableStateOf(initialProfile?.trainingPlace ?: "Academia") }
    var restrictions by remember(initialProfile) { mutableStateOf(initialProfile?.restrictions?.toSet() ?: emptySet()) }
    var ageError by remember { mutableStateOf(false) }

    val stepsTotal = 5
    val pageTitle = when (step) {
        0 -> "Qual é seu objetivo principal?"
        1 -> "O treino será masculino ou feminino?"
        2 -> "Vamos ajustar o seu tempo"
        3 -> "Como é sua rotina?"
        else -> "Onde você vai treinar?"
    }

    Column(Modifier.fillMaxSize().background(fitPalette().background)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (step > 0 || onCancel != null) {
                IconButton(onClick = {
                    if (step > 0) step-- else onCancel?.invoke()
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = fitPalette().text)
                }
            }
            Column(Modifier.weight(1f)) {
                Text("LONELY FIT", color = fitPalette().accent, fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text(if (initialProfile == null) "Seu plano começa aqui" else "Atualize suas preferências", color = fitPalette().muted, fontSize = 11.sp)
            }
            Text("${step + 1}/$stepsTotal", color = fitPalette().muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(stepsTotal) { index ->
                Box(
                    Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(10.dp))
                        .background(if (index <= step) fitPalette().accent else fitPalette().line)
                )
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            Text(pageTitle, color = fitPalette().text, fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 24.dp))
            Text(
                when (step) {
                    0 -> "Escolha a prioridade que melhor representa o que você quer alcançar."
                    1 -> "Essa preferência ajuda a distribuir o volume entre os grupos musculares. Você poderá alterar isso depois."
                    2 -> "A idade e o tempo disponível ajudam a ajustar o volume da sessão."
                    3 -> "A frequência semanal e sua experiência definem a divisão dos treinos."
                    else -> "Escolha o ambiente e sinalize movimentos ou regiões que precisa evitar."
                },
                color = fitPalette().muted, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 8.dp, bottom = 18.dp)
            )

            when (step) {
                0 -> {
                    val goals = listOf(
                        FitnessGoals.FAT_LOSS to "Reduzir o percentual de gordura combinando musculação e exercícios aeróbicos com hábitos alimentares adequados.",
                        FitnessGoals.HYPERTROPHY to "Aumentar o volume muscular com sobrecarga progressiva, boa recuperação e alimentação adequada.",
                        FitnessGoals.DEFINITION to "Deixar os músculos mais aparentes, mantendo ou desenvolvendo massa magra enquanto reduz gordura corporal.",
                        FitnessGoals.STRENGTH to "Aumentar a capacidade de mover cargas maiores, com foco em técnica, menos repetições e descansos maiores.",
                        FitnessGoals.CONDITIONING to "Melhorar o fôlego, a capacidade cardiorrespiratória e a resistência muscular.",
                        FitnessGoals.WELLNESS to "Melhorar postura, mobilidade, sono e qualidade de vida, sem foco estético específico."
                    )
                    goals.forEach { (title, description) ->
                        GoalChoiceCard(title = title, description = description, selected = goal == title, onClick = { goal = title })
                        Spacer(Modifier.height(9.dp))
                    }
                }
                1 -> {
                    Text("PERFIL DE TREINO", color = fitPalette().accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text(
                        "Escolha a distribuição que combina melhor com sua preferência. Isso orienta o foco do plano, sem limitar os grupos que serão treinados.",
                        color = fitPalette().muted, fontSize = 12.sp, lineHeight = 18.sp,
                        modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
                    )
                    listOf(
                        "Masculino" to "Distribuição equilibrada entre membros superiores, inferiores e região central.",
                        "Feminino" to "Ênfase adicional em pernas, glúteos, cardio de baixo impacto e abdômen, mantendo o treinamento da parte superior."
                    ).forEach { (option, description) ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp).clickable { trainingProfile = option },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = if (trainingProfile == option) fitPalette().panelRaised else fitPalette().panel),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (trainingProfile == option) fitPalette().accent else fitPalette().line)
                        ) {
                            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(option, color = fitPalette().text, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text(description, color = fitPalette().muted, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 5.dp))
                                }
                                if (trainingProfile == option) Icon(Icons.Default.CheckCircle, contentDescription = "Selecionado", tint = fitPalette().accent, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    InfoNotice("O perfil é uma preferência de programação. Objetivo, experiência, tempo, recuperação e restrições continuam sendo considerados na montagem da ficha.")
                }
                2 -> {
                    Text("SUA IDADE", color = fitPalette().accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it.filter(Char::isDigit).take(3); ageError = false },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        singleLine = true,
                        placeholder = { Text("Ex.: 24", color = fitPalette().muted) },
                        suffix = { Text("anos", color = fitPalette().muted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        isError = ageError
                    )
                    if (ageError) Text("Informe uma idade entre 14 e 100 anos.", color = fitPalette().red, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                    Spacer(Modifier.height(22.dp))
                    Text("TEMPO MÁXIMO POR TREINO", color = fitPalette().accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text("Quanto tempo você tem disponível, incluindo pausas?", color = fitPalette().muted, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp, bottom = 10.dp))
                    ChoiceChips(options = listOf(45, 60, 75, 90).map { "$it min" }, selected = "$duration min", onSelect = { duration = it.substringBefore(" ").toInt() })
                    Text("As fichas completas começam em 45 minutos. O número de exercícios, séries e pausas aumenta conforme o tempo escolhido.", color = fitPalette().muted, fontSize = 10.sp, lineHeight = 14.sp, modifier = Modifier.padding(top = 7.dp))
                    if (age.toIntOrNull()?.let { it in 14..17 } == true) {
                        InfoNotice("Como você tem menos de 18 anos, os treinos devem ser feitos com acompanhamento de um responsável e orientação de profissional qualificado. O app não recomenda testes de carga máxima.")
                    }
                    if (age.toIntOrNull() != null && age.toInt() >= 65) {
                        InfoNotice("Para maiores de 65 anos, a ficha usa volume inicial conservador. Ajustes individuais devem ser feitos com orientação profissional.")
                    }
                }
                3 -> {
                    Text("QUANTOS DIAS POR SEMANA?", color = fitPalette().accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    ChoiceChips(
                        options = (2..6).map { "$it dias" },
                        selected = "$days dias",
                        onSelect = { option ->
                            val updatedDays = option.substringBefore(" ").toInt()
                            days = updatedDays
                            split = TrainingSplits.resolve(split, updatedDays)
                            // Only drop the excess; choosing the days is up to the user.
                            fixedRestDays = WorkoutSequence.weekdays.filter { it in fixedRestDays }
                                .take(7 - updatedDays).toSet()
                        }
                    )
                    Spacer(Modifier.height(18.dp))
                    Text("COMO DIVIDIR O TREINO?", color = fitPalette().accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.0.sp)
                    Text("Opções disponíveis para $days dias.", color = fitPalette().muted, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp, bottom = 9.dp))
                    TrainingSplits.availableFor(days).forEach { option ->
                        GoalChoiceCard(title = option.name, description = option.description, selected = split == option.name, onClick = { split = option.name })
                        Spacer(Modifier.height(7.dp))
                    }
                    val warnings = remember(split, days, fixedRestDays, goal, age, duration, experience, place, restrictions, trainingProfile) {
                        runCatching {
                            TrainingSplits.backToBackWarnings(
                                FitnessProfile(
                                    goal = goal, age = age.toIntOrNull() ?: 30, maxDurationMinutes = duration,
                                    daysPerWeek = days, experience = experience, trainingPlace = place,
                                    restrictions = restrictions.toList(), trainingProfile = trainingProfile,
                                    fixedRestDays = fixedRestDays.toList(), rotationWeek = rotationWeek, split = split
                                )
                            )
                        }.getOrDefault(emptyList())
                    }
                    if (warnings.isNotEmpty()) {
                        InfoNotice(
                            "Atenção: estes dias seguidos repetem músculos, com pouco tempo de recuperação.\n" +
                                warnings.joinToString("\n") +
                                "\nMude os dias de descanso ou a divisão. Você também pode continuar assim."
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Text("ESCOLHA SEUS DIAS FIXOS DE DESCANSO", color = fitPalette().accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.0.sp)
                    val requiredRestDays = 7 - days
                    Text(
                        "Para treinar $days dias na semana, selecione exatamente $requiredRestDays ${if (requiredRestDays == 1) "dia" else "dias"} de descanso.",
                        color = fitPalette().muted, fontSize = 12.sp, lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 5.dp, bottom = 9.dp)
                    )
                    WorkoutSequence.weekdays.chunked(4).forEach { weekdayRow ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            weekdayRow.forEach { weekday ->
                                val selected = weekday in fixedRestDays
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        val updated = if (selected) fixedRestDays - weekday else fixedRestDays + weekday
                                        fixedRestDays = updated
                                        if (preferredRestDay !in updated) {
                                            preferredRestDay = WorkoutSequence.weekdays.firstOrNull { it in updated } ?: preferredRestDay
                                        }
                                    },
                                    enabled = selected || fixedRestDays.size < requiredRestDays,
                                    label = { Text(weekday, fontSize = 9.sp, maxLines = 1) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = fitPalette().accent,
                                        selectedLabelColor = fitPalette().accentContent,
                                        containerColor = fitPalette().panel,
                                        labelColor = fitPalette().muted
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = selected || fixedRestDays.size < requiredRestDays,
                                        selected = selected,
                                        borderColor = fitPalette().line,
                                        selectedBorderColor = fitPalette().accent
                                    )
                                )
                            }
                        }
                    }
                    Text(
                        "${fixedRestDays.size} de $requiredRestDays dias selecionados",
                        color = if (fixedRestDays.size == requiredRestDays) fitPalette().accent else fitPalette().red,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                    Text(
                        "Exemplo: 6 dias de treino = 1 descanso; 4 dias de treino = 3 descansos. Todos os dias restantes terão uma sessão de treino programada.",
                        color = fitPalette().muted, fontSize = 10.sp, lineHeight = 15.sp,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                    Spacer(Modifier.height(22.dp))
                    Text("QUAL É SEU NÍVEL?", color = fitPalette().accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text("Considere sua experiência recente com musculação.", color = fitPalette().muted, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp, bottom = 10.dp))
                    ChoiceChips(options = listOf("Iniciante", "Intermediário", "Avançado"), selected = experience, onSelect = { experience = it })
                    InfoNotice("A divisão semanal será montada com os dias informados. Reserve dias de recuperação entre sessões que trabalhem intensamente os mesmos grupos musculares.")
                }
                else -> {
                    Text("LOCAL DE TREINO", color = fitPalette().accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.padding(top = 10.dp)) {
                        ChoiceTile("Academia", place == "Academia", Modifier.weight(1f)) { place = "Academia" }
                        ChoiceTile("Em casa", place != "Academia", Modifier.weight(1f)) { place = "Em casa" }
                    }
                    Spacer(Modifier.height(22.dp))
                    Text("ALGO QUE PRECISA EVITAR?", color = fitPalette().accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text("Opcional. Isso filtra alguns movimentos por nome, mas não substitui avaliação de lesões ou orientação médica.", color = fitPalette().muted, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 5.dp, bottom = 10.dp))
                    val restrictionOptions = listOf("Joelhos", "Lombar", "Ombros", "Punhos", "Sem impacto")
                    restrictionOptions.forEach { option ->
                        val selected = option in restrictions
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 7.dp).clickable {
                                restrictions = if (selected) restrictions - option else restrictions + option
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = if (selected) fitPalette().panelRaised else fitPalette().panel),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) fitPalette().accent else fitPalette().line)
                        ) {
                            Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(option, color = fitPalette().text, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.weight(1f))
                                if (selected) Icon(Icons.Default.CheckCircle, contentDescription = "Selecionado", tint = fitPalette().accent, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    InfoNotice("As demonstrações visuais são ilustrações de referência. Confira as instruções e, em caso de dor, lesão ou restrição clínica, valide a ficha com um profissional antes de treinar.")
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        Surface(color = fitPalette().background, shadowElevation = 10.dp) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (step > 0) {
                    Button(
                        onClick = { step-- }, modifier = Modifier.weight(0.85f).height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = fitPalette().panel, contentColor = fitPalette().text),
                        shape = RoundedCornerShape(13.dp)
                    ) { Text("Voltar") }
                }
                Button(
                    onClick = {
                        if (step < stepsTotal - 1) {
                            val numericAge = age.toIntOrNull()
                            if (step == 2 && (numericAge == null || numericAge !in 14..100)) {
                                ageError = true
                            } else {
                                step++
                            }
                        } else {
                            val parsedAge = age.toIntOrNull()
                            if (parsedAge == null || parsedAge !in 14..100) {
                                ageError = true
                                step = 2
                            } else {
                                onComplete(
                                    FitnessProfile(
                                        goal = goal,
                                        age = parsedAge,
                                        maxDurationMinutes = duration,
                                        daysPerWeek = days,
                                        experience = experience,
                                        trainingPlace = place,
                                        restrictions = restrictions.toList().sorted(),
                                        preferredRestDay = if (preferredRestDay in fixedRestDays) preferredRestDay else fixedRestDays.firstOrNull() ?: preferredRestDay,
                                        fixedRestDays = WorkoutSequence.weekdays.filter { it in fixedRestDays },
                                        trainingProfile = trainingProfile,
                                        rotationWeek = rotationWeek,
                                        planCreatedAt = System.currentTimeMillis(),
                                        split = split
                                    )
                                )
                            }
                        }
                    },
                    modifier = Modifier.weight(1.35f).height(52.dp),
                    enabled = (step != 3 || fixedRestDays.size == 7 - days) &&
                        (step != 1 || trainingProfile in setOf("Masculino", "Feminino")),
                    colors = ButtonDefaults.buttonColors(containerColor = fitPalette().accent, contentColor = fitPalette().accentContent),
                    shape = RoundedCornerShape(13.dp)
                ) {
                    if (step == stepsTotal - 1) {
                        Icon(Icons.Default.FitnessCenter, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("Gerar meu treino", fontWeight = FontWeight.Bold)
                    } else Text("Continuar", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun GoalChoiceCard(title: String, description: String, selected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = if (selected) fitPalette().panelRaised else fitPalette().panel),
        shape = RoundedCornerShape(15.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) fitPalette().accent else fitPalette().line)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(title, color = fitPalette().text, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 18.sp)
                Text(description, color = fitPalette().muted, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 5.dp))
            }
            if (selected) Icon(Icons.Default.CheckCircle, contentDescription = "Selecionado", tint = fitPalette().accent, modifier = Modifier.padding(start = 8.dp).size(19.dp))
        }
    }
}

@Composable
private fun ChoiceChips(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        options.forEach { option ->
            FilterChip(
                selected = selected == option,
                onClick = { onSelect(option) },
                label = { Text(option, fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = fitPalette().accent,
                    selectedLabelColor = fitPalette().accentContent,
                    containerColor = fitPalette().panel,
                    labelColor = fitPalette().muted
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected == option,
                    borderColor = fitPalette().line,
                    selectedBorderColor = fitPalette().accent
                )
            )
        }
    }
}

@Composable
private fun ChoiceTile(title: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = if (selected) fitPalette().panelRaised else fitPalette().panel),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) fitPalette().accent else fitPalette().line),
        shape = RoundedCornerShape(13.dp)
    ) {
        Text(title, color = if (selected) fitPalette().accent else fitPalette().text, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth().padding(15.dp))
    }
}

@Composable
private fun InfoNotice(message: String) {
    Card(colors = CardDefaults.cardColors(containerColor = fitPalette().panel), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
        Text(message, color = fitPalette().muted, fontSize = 11.sp, lineHeight = 17.sp, modifier = Modifier.padding(13.dp))
    }
}
