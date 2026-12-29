package com.lonelyfit.app.data

data class SplitOption(val name: String, val days: Set<Int>, val description: String)

object TrainingSplits {
    const val AUTO = "Automática"
    const val FULL_BODY = "Full Body"
    const val UPPER_LOWER = "AB (Upper/Lower)"
    const val ABC = "ABC (Push/Pull/Legs)"
    const val HYBRID = "Híbrido PPL + Upper/Lower"
    const val ABCD = "ABCD"
    const val ABCD_ARMS = "ABCD com foco em braços"
    const val ABCDE = "ABCDE (Bro Split)"

    val all = listOf(
        SplitOption(AUTO, setOf(2, 3, 4, 5, 6), "O app escolhe a divisão pelo seu perfil, objetivo e recuperação."),
        SplitOption(FULL_BODY, setOf(2, 3), "Corpo inteiro em cada sessão. Bom para iniciantes; intercale com descanso."),
        SplitOption(UPPER_LOWER, setOf(3, 4), "Alterna superiores e inferiores."),
        SplitOption(ABC, setOf(3, 5, 6), "A: empurrar. B: puxar. C: pernas."),
        SplitOption(HYBRID, setOf(5), "Empurrar, puxar, pernas, superiores e inferiores."),
        SplitOption(ABCD, setOf(4, 5), "Peito e tríceps; costas e bíceps; ombros e abdômen; pernas."),
        SplitOption(ABCD_ARMS, setOf(4, 5), "Peito e ombros; costas; pernas; braços e panturrilha."),
        SplitOption(ABCDE, setOf(5), "Um grupo por dia, com mais volume. Cada músculo treina 1x por semana.")
    )

    fun availableFor(days: Int): List<SplitOption> = all.filter { days in it.days }

    /** Falls back to the automatic split when the choice does not fit the number of days. */
    fun resolve(split: String, days: Int): String =
        if (availableFor(days).any { it.name == split }) split else AUTO
}
