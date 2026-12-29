package com.lonelyfit.app.data

import java.text.Normalizer
import java.util.Locale

/**
 * The only approved exercise-media catalogue for Lonely Fit.
 * Every entry points to one exact exercise folder in the user-provided Gifs.zip.
 * Runtime playback never resolves media from a URL, API, CDN or other catalogue.
 */
internal object OfficialExerciseMediaCatalog {
    internal data class Entry(
        val exerciseName: String,
        val sourceDirectory: String,
        val assetKey: String
    )

    val entries: List<Entry> = listOf(
        Entry("Agachamento livre", "Gifs/Agachamento livre barra", "agachamento-livre"),
        Entry("Leg press 45°", "Gifs/Leg press 45 graus", "leg-press-45"),
        Entry("Cadeira extensora", "Gifs/Cadeira extensora/cadeira-extensora", "cadeira-extensora"),
        Entry("Mesa flexora", "Gifs/Mesa flexora", "mesa-flexora"),
        Entry("Stiff", "Gifs/Stiff barra", "stiff"),
        Entry("Elevação pélvica", "Gifs/Elevacao pelvica maquina", "elevacao-pelvica"),
        Entry("Abdução de quadril", "Gifs/Abducao quadril maquina", "abducao-de-quadril"),
        Entry("Abdução de quadril com miniband", "Gifs/Abducao quadril miniband", "abducao-de-quadril-com-miniband"),
        Entry("Panturrilha em pé", "Gifs/Panturrilha maquina", "panturrilha-em-pe"),
        Entry("Supino reto", "Gifs/Supino reto barra", "supino-reto"),
        Entry("Supino inclinado", "Gifs/Supino inclinado", "supino-inclinado"),
        Entry("Crucifixo", "Gifs/Crucifixo reto halteres refeito", "crucifixo"),
        Entry("Crossover", "Gifs/Crossover polia", "crossover"),
        Entry("Desenvolvimento", "Gifs/Desenvolvimento halteres sentado", "desenvolvimento"),
        Entry("Elevação lateral", "Gifs/Elevacao lateral halteres/elevacao-lateral-halteres", "elevacao-lateral"),
        Entry("Face pull", "Gifs/Face pull polia", "face-pull"),
        Entry("Puxada frontal", "Gifs/Puxada frontal polia/puxada-frontal-polia", "puxada-frontal"),
        Entry("Remada curvada", "Gifs/Remada curvada barra", "remada-curvada"),
        Entry("Remada baixa", "Gifs/Remada baixa polia", "remada-baixa"),
        Entry("Remada unilateral", "Gifs/Remada unilateral halter banco", "remada-unilateral"),
        Entry("Rosca direta", "Gifs/Rosca direta barra", "rosca-direta"),
        Entry("Rosca martelo", "Gifs/Rosca martelo halteres/rosca-martelo-halteres", "rosca-martelo"),
        Entry("Tríceps pulley", "Gifs/Triceps pulley", "triceps-pulley"),
        Entry("Tríceps francês", "Gifs/Triceps frances sentado", "triceps-frances"),
        Entry("Abdominal crunch", "Gifs/Abdominal crunch solo", "abdominal-crunch"),
        Entry("Tríceps francês em pé", "Gifs/Triceps frances em pe", "triceps-frances-em-pe"),
        Entry("Flexão de braço", "Gifs/Flexao solo", "flexao-de-braco"),
        Entry("Afundo", "Gifs/Afundo passada tras", "afundo"),
        Entry("Levantamento terra", "Gifs/Levantamento de terra", "levantamento-terra"),
        Entry("Barra fixa", "Gifs/Barra fixa", "barra-fixa"),
        Entry("Burpee", "Gifs/Burpee", "burpee"),
        Entry("Polichinelo", "Gifs/Polichinelo", "polichinelo"),
        Entry("Avanço alternado", "Gifs/Avanço alternado · Peso corporal", "avanco-alternado"),
        Entry("Mergulho no banco", "Gifs/Mergulho no banco", "mergulho-no-banco"),
        Entry("Good morning", "Gifs/Good morning com barra", "good-morning"),
        Entry("Agachamento com peso corporal", "Gifs/Agachamento com peso corporal", "agachamento-com-peso-corporal"),
        Entry("Ponte de glúteos", "Gifs/Ponte de glúteos no solo", "ponte-de-gluteos"),
        Entry("Stiff com mochila", "Gifs/Stiff com mochila", "stiff-com-mochila"),
        Entry("Bird dog", "Gifs/Bird dog no solo", "bird-dog"),
        Entry("Superman", "Gifs/Superman no solo", "superman"),
        Entry("Remada com mochila", "Gifs/Remada com mochila", "remada-com-mochila"),
        Entry("Flexão inclinada", "Gifs/Flexão inclinada", "flexao-inclinada"),
        Entry("Rosca com mochila", "Gifs/Rosca com mochila", "rosca-com-mochila"),
        Entry("Remada unilateral com mochila", "Gifs/Remada unilateral com mochila apoiada na cadeira", "remada-unilateral-com-mochila"),
        Entry("Pullover com mochila", "Gifs/Pullover com mochila no banco reto", "pullover-com-mochila"),
        Entry("Rosca alternada com garrafas", "Gifs/Rosca alternada com garrafas", "rosca-alternada-com-garrafas"),
        Entry("Mobilidade torácica", "Gifs/Mobilidade torácica", "mobilidade-toracica"),
        Entry("Mobilidade de quadril", "Gifs/Mobilidade de quadril", "mobilidade-de-quadril"),
        Entry("Bicicleta ergométrica", "Gifs/Bicicleta ergométrica", "bicicleta-ergometrica"),
        Entry("Marcha estacionária", "Gifs/Marcha estacionária", "marcha-estacionaria"),
        Entry("Flexão pike", "Gifs/Flexão pike no solo", "flexao-pike"),
        Entry("Flexão fechada", "Gifs/Flexão fechada no solo", "flexao-fechada"),
        Entry("Tríceps testa com mochila", "Gifs/Tríceps testa com mochila", "triceps-testa-com-mochila"),
        Entry("Rosca concentrada", "Gifs/Rosca concentrada com halter", "rosca-concentrada"),
        Entry("Rosca concentrada com mochila", "Gifs/Rosca concentrada com mochila", "rosca-concentrada-com-mochila"),
        Entry("Tríceps coice", "Gifs/Tríceps coice com halter", "triceps-coice"),
        Entry("Tríceps coice com garrafas", "Gifs/Tríceps coice com garrafas", "triceps-coice-com-garrafas"),
        Entry("Desenvolvimento com garrafas", "Gifs/Desenvolvimento com garrafas sentado", "desenvolvimento-com-garrafas"),
        Entry("Elevação lateral com garrafas", "Gifs/Elevação lateral com garrafas", "elevacao-lateral-com-garrafas"),
        Entry("Crucifixo com garrafas", "Gifs/Crucifixo reto com garrafas", "crucifixo-com-garrafas"),
        Entry("Crucifixo inverso com garrafas", "Gifs/Crucifixo inverso com garrafas", "crucifixo-inverso-com-garrafas"),
        Entry("Puxada neutra", "Gifs/Puxada neutra na polia alta", "puxada-neutra"),
        Entry("Remada articulada com apoio", "Gifs/Remada articulada com apoio de peito", "remada-articulada-com-apoio"),
        Entry("Remada com mochila apoiada", "Gifs/Remada com mochila apoiada no banco inclinado", "remada-com-mochila-apoiada"),
        Entry("Pullover com garrafa", "Gifs/Pullover com garrafa", "pullover-com-garrafa"),
        Entry("Crucifixo inverso na polia", "Gifs/Crucifixo inverso na polia", "crucifixo-inverso-na-polia"),
        Entry("Crucifixo inverso com halteres", "Gifs/Crucifixo inverso com halteres no banco inclinado", "crucifixo-inverso-com-halteres"),
        Entry("Elevação em Y na polia", "Gifs/Elevação em Y na polia", "elevacao-em-y-na-polia"),
        Entry("Elevação posterior no banco inclinado", "Gifs/Elevação posterior no banco inclinado", "elevacao-posterior-no-banco-inclinado"),
        Entry("Retração escapular na polia", "Gifs/Retração escapular na polia", "retracao-escapular-na-polia"),
        Entry("Elevação posterior inclinada com garrafas", "Gifs/Elevação posterior inclinada com garrafas", "elevacao-posterior-inclinada-com-garrafas"),
        Entry("Elevação em Y com miniband", "Gifs/Elevação em Y com miniband", "elevacao-em-y-com-miniband"),
        Entry("Abertura escapular com miniband", "Gifs/Abertura escapular com miniband", "abertura-escapular-com-miniband"),
        Entry("Crucifixo inverso com miniband", "Gifs/Crucifixo inverso com miniband", "crucifixo-inverso-com-miniband"),
        Entry("Elevação de panturrilha", "Gifs/Elevação de panturrilha com peso corporal", "elevacao-de-panturrilha")
    )

    val byExerciseName: Map<String, Entry> = entries.associateBy { it.exerciseName }

    fun entryFor(exerciseName: String): Entry? = byExerciseName[exerciseName.trim()]

    fun slug(value: String): String {
        val normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase(Locale.ROOT)
        return normalized.replace(Regex("[^a-z0-9]+"), "-").trim('-')
    }
}
