package com.lonelyfit.app.data

object WorkoutCatalog {
    val exerciseBank = listOf(
        ExerciseSpec("Agachamento livre", "Quadríceps e glúteos", "Barra", 4, "8–10", 120, "Mantenha o tronco firme e desça até a amplitude que consegue controlar."),
        ExerciseSpec("Leg press 45°", "Quadríceps", "Máquina", 3, "10–12", 90),
        ExerciseSpec("Cadeira extensora", "Quadríceps", "Máquina", 3, "12–15", 60),
        ExerciseSpec("Mesa flexora", "Posterior de coxa", "Máquina", 3, "10–12", 60),
        ExerciseSpec("Stiff", "Posterior e glúteos", "Halteres ou barra", 3, "10–12", 90),
        ExerciseSpec("Elevação pélvica", "Glúteos", "Barra ou máquina", 4, "10–12", 90),
        ExerciseSpec("Abdução de quadril", "Glúteos", "Máquina abdutora", 3, "12–15", 60),
        ExerciseSpec("Abdução de quadril com miniband", "Glúteos", "Miniband", 2, "12–15 cada lado", 45),
        ExerciseSpec("Panturrilha em pé", "Panturrilhas", "Máquina", 3, "12–15", 45),
        ExerciseSpec("Supino reto", "Peitoral", "Barra", 4, "8–10", 120, "Mantenha os pés firmes e controle a descida."),
        ExerciseSpec("Supino inclinado", "Peitoral superior", "Halteres", 3, "10–12", 90),
        ExerciseSpec("Crucifixo", "Peitoral", "Halteres", 3, "12–15", 60),
        ExerciseSpec("Crossover", "Peitoral", "Polia", 3, "12–15", 60),
        ExerciseSpec("Desenvolvimento", "Ombros", "Halteres", 3, "8–10", 90),
        ExerciseSpec("Elevação lateral", "Deltoide lateral", "Halteres", 3, "12–15", 60),
        ExerciseSpec("Face pull", "Deltoide posterior", "Polia", 3, "12–15", 60),
        ExerciseSpec("Puxada frontal", "Costas", "Polia", 3, "10–12", 75),
        ExerciseSpec("Remada curvada", "Costas", "Barra", 3, "8–10", 90),
        ExerciseSpec("Remada baixa", "Costas", "Polia", 3, "10–12", 75),
        ExerciseSpec("Remada unilateral", "Costas", "Halter", 3, "10–12", 75),
        ExerciseSpec("Rosca direta", "Bíceps", "Barra", 3, "10–12", 60),
        ExerciseSpec("Rosca martelo", "Bíceps e antebraço", "Halteres", 3, "10–12", 60),
        ExerciseSpec("Tríceps pulley", "Tríceps", "Polia", 3, "10–12", 60),
        ExerciseSpec("Tríceps francês", "Tríceps", "Halter", 3, "10–12", 60),
        ExerciseSpec("Abdominal crunch", "Abdômen", "Colchonete", 3, "15–20", 45),
        ExerciseSpec("Prancha", "Core", "Peso corporal", 3, "30–45 s", 45),
        ExerciseSpec("Flexão de braço", "Peitoral e tríceps", "Peso corporal", 3, "8–15", 60),
        ExerciseSpec("Afundo", "Quadríceps e glúteos", "Peso corporal ou halteres", 3, "10 cada perna", 75),
        ExerciseSpec("Levantamento terra", "Posterior e costas", "Barra", 3, "5–8", 150),
        ExerciseSpec("Barra fixa", "Costas e bíceps", "Barra fixa", 3, "6–10", 120),
        ExerciseSpec("Burpee", "Cardio", "Peso corporal", 3, "8–12", 75),
        ExerciseSpec("Polichinelo", "Cardio", "Peso corporal", 3, "40 s", 30),
        ExerciseSpec("Avanço alternado", "Pernas e glúteos", "Peso corporal", 3, "12 cada perna", 60),
        ExerciseSpec("Mergulho no banco", "Tríceps", "Banco", 3, "10–12", 60),
        ExerciseSpec("Good morning", "Posterior de coxa", "Barra leve", 3, "12", 75),
        ExerciseSpec("Agachamento com peso corporal", "Quadríceps e glúteos", "Peso corporal", 3, "12–15", 45),
        ExerciseSpec("Ponte de glúteos", "Glúteos", "Peso corporal", 3, "12–15", 45),
        ExerciseSpec("Stiff com mochila", "Posterior e glúteos", "Mochila", 3, "10–12", 60,
            "Segure a mochila junto ao corpo, leve o quadril para trás e mantenha a coluna neutra durante todo o movimento.",
            "romanian-deadlift", steps = listOf("Segure a mochila à frente das coxas e mantenha os joelhos levemente flexionados.", "Leve o quadril para trás enquanto a mochila desce próxima às pernas.", "Contraia os glúteos e retorne à posição inicial sem arredondar a lombar.")),
        ExerciseSpec("Bird dog", "Core e estabilidade", "Peso corporal", 2, "8 cada lado", 45),
        ExerciseSpec("Superman", "Costas e core", "Peso corporal", 2, "10–12", 45),
        ExerciseSpec("Remada com mochila", "Costas e bíceps", "Mochila", 3, "10–12", 60),
        ExerciseSpec("Flexão inclinada", "Peitoral e tríceps", "Peso corporal", 3, "8–12", 60),
        ExerciseSpec("Rosca com mochila", "Bíceps", "Mochila", 2, "12–15", 45),
        ExerciseSpec("Remada unilateral com mochila", "Costas e bíceps", "Mochila", 3, "10–12 cada lado", 60,
            "Apoie uma mão em uma superfície firme e reme a mochila em direção ao quadril, sem girar o tronco."),
        ExerciseSpec("Pullover com mochila", "Costas e dorsais", "Mochila", 3, "10–12", 60,
            "Deite em uma superfície estável, segure a mochila com as duas mãos e mova-a atrás da cabeça apenas até onde mantenha o controle."),
        ExerciseSpec("Rosca alternada com garrafas", "Bíceps", "Garrafas com água", 3, "10–12 cada braço", 45,
            "Segure uma garrafa em cada mão e flexione um cotovelo por vez, mantendo os braços próximos ao tronco."),
        ExerciseSpec("Mobilidade torácica", "Mobilidade da coluna torácica", "Peso corporal", 2, "8 cada lado", 30),
        ExerciseSpec("Mobilidade de quadril", "Mobilidade do quadril", "Peso corporal", 2, "8 cada lado", 30),
        ExerciseSpec("Bicicleta ergométrica", "Cardiorrespiratório", "Bicicleta ergométrica", 1, "8–12 min", 0, "Pedale em ritmo confortável e aumente gradualmente apenas se conseguir manter a respiração controlada."),
        ExerciseSpec("Marcha estacionária", "Cardiorrespiratório", "Peso corporal", 1, "8–12 min", 0, "Marche no mesmo lugar em ritmo confortável, alternando os braços e mantendo apoio estável." ),
        ExerciseSpec("Flexão pike", "Ombros e tríceps", "Peso corporal", 2, "8–12", 60, "Mantenha o quadril elevado e controle a descida da cabeça entre as mãos."),
        ExerciseSpec("Flexão fechada", "Peitoral e tríceps", "Peso corporal", 3, "8–12", 60,
            "Aproxime as mãos sob o peito e mantenha os cotovelos próximos ao tronco durante a descida.",
            "push-up", steps = listOf("Apoie as mãos um pouco mais próximas que a largura dos ombros.", "Desça o peito em direção ao chão mantendo o corpo alinhado.", "Empurre o chão e estenda os braços sem perder o alinhamento.")),
        ExerciseSpec("Tríceps testa com mochila", "Tríceps", "Mochila", 3, "10–12", 60,
            "Segure a mochila com as duas mãos, flexione os cotovelos com controle e evite abrir os braços.",
            "overhead-triceps-extension", steps = listOf("Segure a mochila acima da cabeça com os cotovelos apontados para cima.", "Flexione os cotovelos e leve a mochila atrás da cabeça sem arquear a lombar.", "Estenda os cotovelos lentamente até retornar à posição inicial.")),
        ExerciseSpec("Rosca concentrada", "Bíceps", "Halter", 3, "10–12", 60,
            "Apoie o braço na parte interna da coxa e evite movimentar o ombro durante a flexão.",
            "biceps-curl", steps = listOf("Sente-se e apoie o cotovelo na parte interna da coxa.", "Flexione o cotovelo levando a mão em direção ao ombro sem girar o tronco.", "Desça lentamente até quase estender o braço.")),
        ExerciseSpec("Rosca concentrada com mochila", "Bíceps", "Mochila", 3, "10–12", 60,
            "Segure a alça da mochila e estabilize o cotovelo contra a parte interna da coxa.",
            "backpack-biceps-curl", steps = listOf("Sente-se e segure a alça da mochila com uma mão.", "Apoie o cotovelo na parte interna da coxa e flexione o braço sem balançar o tronco.", "Retorne lentamente e troque o lado após concluir as repetições.")),
        ExerciseSpec("Tríceps coice", "Tríceps", "Halteres", 3, "12–15", 60,
            "Incline o tronco com apoio estável e mantenha o braço junto ao corpo ao estender o cotovelo.",
            "overhead-triceps-extension", steps = listOf("Incline o tronco com a coluna neutra e mantenha o braço junto ao corpo.", "Estenda o cotovelo para trás sem mover o braço superior.", "Flexione lentamente o cotovelo e repita.")),
        ExerciseSpec("Tríceps coice com garrafas", "Tríceps", "Garrafas com água", 3, "12–15", 45,
            "Incline levemente o tronco, mantenha os cotovelos junto ao corpo e estenda os braços com controle.",
            "overhead-triceps-extension", steps = listOf("Segure uma garrafa em cada mão e incline o tronco com a coluna neutra.", "Mantenha os cotovelos próximos ao tronco e estenda os braços para trás.", "Volte devagar à posição inicial sem balançar os ombros.")),
        ExerciseSpec("Desenvolvimento com garrafas", "Ombros", "Garrafas com água", 3, "10–12", 60,
            "Use duas garrafas leves, mantenha o abdômen firme e não force a amplitude acima da cabeça.",
            "overhead-press", steps = listOf("Segure uma garrafa em cada mão na altura dos ombros.", "Empurre as garrafas para cima sem arquear a lombar.", "Desça devagar até a posição inicial, mantendo os punhos alinhados.")),
        ExerciseSpec("Elevação lateral com garrafas", "Deltoide lateral", "Garrafas com água", 3, "12–15", 45,
            "Mantenha os cotovelos levemente flexionados e use garrafas leves, sem embalo.",
            "lateral-raises", steps = listOf("Fique em pé com uma garrafa em cada mão ao lado do corpo.", "Eleve os braços lateralmente até uma altura confortável.", "Abaixe lentamente sem inclinar o tronco.")),
        ExerciseSpec("Crucifixo com garrafas", "Peitoral", "Garrafas com água", 3, "12–15", 60,
            "Deite em superfície estável e use garrafas leves, mantendo os cotovelos levemente flexionados.",
            "incline-dumbbell-fly", steps = listOf("Deite de costas e mantenha as garrafas acima do peito.", "Abra os braços em arco com os cotovelos levemente flexionados.", "Aproxime as mãos novamente sem bater as garrafas.")),
        ExerciseSpec("Crucifixo inverso com garrafas", "Deltoide posterior", "Garrafas com água", 3, "12–15", 45,
            "Incline o tronco com a coluna neutra e use garrafas leves para controlar o movimento.",
            "face-pulls", steps = listOf("Incline o tronco com a coluna neutra e deixe as garrafas abaixo dos ombros.", "Abra os braços para os lados, mantendo os cotovelos levemente flexionados.", "Retorne devagar sem balançar o tronco.")),
        ExerciseSpec("Puxada neutra", "Costas", "Polia", 3, "10–12", 75,
            "Mantenha o tronco estável e conduza os cotovelos para baixo sem balançar o corpo.",
            demoId = "lat-pulldown", steps = listOf("Sente-se com as coxas estabilizadas e segure o puxador com pegada neutra.", "Puxe em direção à parte superior do peito mantendo os cotovelos próximos ao tronco.", "Retorne devagar até estender os braços sem perder a postura.")),
        ExerciseSpec("Remada articulada com apoio", "Costas", "Máquina", 3, "10–12", 75,
            "Mantenha o peito apoiado e evite impulsionar a carga com o tronco.",
            demoId = "chest-supported-dumbbell-row", steps = listOf("Ajuste o apoio para manter o peito encostado e segure as alças.", "Puxe as alças em direção ao tronco, aproximando as escápulas.", "Estenda os braços lentamente sem perder o apoio do peito.")),
        ExerciseSpec("Remada com mochila apoiada", "Costas e bíceps", "Mochila", 3, "10–12", 60,
            "Apoie uma mão em uma superfície firme para reduzir o esforço de estabilização lombar.",
            demoId = "backpack-row", steps = listOf("Apoie uma mão em um banco ou cadeira estável e segure a mochila com a outra.", "Puxe a mochila em direção ao quadril mantendo o tronco apoiado.", "Desça devagar e troque o lado após concluir as repetições.")),
        ExerciseSpec("Pullover com garrafa", "Costas e dorsais", "Garrafas com água", 3, "10–12", 60,
            "Use uma garrafa leve e mantenha o abdômen firme durante o arco dos braços.",
            demoId = "barbell-pullover", steps = listOf("Deite em uma superfície firme e segure a garrafa com as duas mãos.", "Leve os braços para trás da cabeça dentro de uma amplitude confortável.", "Retorne trazendo a garrafa sobre o peito sem arquear a lombar.")),
        ExerciseSpec("Crucifixo inverso na polia", "Deltoide posterior", "Polia", 3, "12–15", 60,
            "Mantenha o tronco estável e conduza os braços para trás sem elevar os ombros.",
            demoId = "face-pulls", steps = listOf("Fique de frente para a polia e segure os puxadores na altura dos ombros.", "Abra os braços para trás, mantendo os cotovelos levemente flexionados.", "Retorne devagar sem deixar a carga puxar os ombros.")),
        ExerciseSpec("Crucifixo inverso com halteres", "Deltoide posterior", "Halteres", 3, "12–15", 60,
            "Incline o tronco com a coluna neutra e abra os braços sem usar impulso.",
            demoId = "band-pull-apart", steps = listOf("Incline o tronco e mantenha os halteres abaixo dos ombros.", "Abra os braços lateralmente, com cotovelos levemente flexionados.", "Retorne lentamente sem arredondar as costas.")),
        ExerciseSpec("Elevação em Y na polia", "Deltoide posterior", "Polia", 3, "12–15", 60,
            "Use carga leve e mantenha o movimento controlado, sem compensar com a lombar.",
            demoId = "cable-y-raise", steps = listOf("Segure os cabos baixos com os braços cruzados à frente do corpo.", "Eleve os braços em diagonal formando um Y, sem encolher os ombros.", "Desça lentamente até a posição inicial.")),
        ExerciseSpec("Elevação posterior no banco inclinado", "Deltoide posterior", "Halteres e banco", 3, "12–15", 60,
            "Apoie o peito no banco inclinado para reduzir o balanço do tronco.",
            demoId = "band-pull-apart", steps = listOf("Apoie o peito no banco inclinado e deixe os braços abaixo dos ombros.", "Abra os braços para os lados, contraindo a região posterior dos ombros.", "Desça lentamente mantendo o tronco apoiado.")),
        ExerciseSpec("Retração escapular na polia", "Deltoide posterior", "Polia", 3, "12–15", 60,
            "Faça um movimento curto e controlado, sem transformar a repetição em uma remada.",
            demoId = "shoulder-blade-squeezes", steps = listOf("Segure os cabos à frente do corpo com os braços quase estendidos.", "Aproxime suavemente as escápulas sem dobrar muito os cotovelos.", "Retorne lentamente mantendo o tronco imóvel.")),
        ExerciseSpec("Elevação posterior inclinada com garrafas", "Deltoide posterior", "Garrafas com água", 3, "12–15", 45,
            "Use garrafas leves e mantenha o pescoço relaxado durante o movimento.",
            demoId = "band-pull-apart", steps = listOf("Incline o tronco com a coluna neutra e segure uma garrafa em cada mão.", "Abra os braços para os lados sem encolher os ombros.", "Retorne devagar mantendo o controle.")),
        ExerciseSpec("Elevação em Y com miniband", "Deltoide posterior", "Miniband", 3, "12–15", 45,
            "Mantenha a tensão da miniband e evite arquear a lombar.",
            demoId = "cable-y-raise", steps = listOf("Segure a miniband à frente do corpo com as mãos afastadas.", "Eleve os braços em diagonal formando um Y, mantendo a tensão.", "Desça lentamente sem relaxar completamente a faixa.")),
        ExerciseSpec("Abertura escapular com miniband", "Deltoide posterior", "Miniband", 3, "12–15", 45,
            "Mantenha os braços na altura do peito e evite elevar os ombros.",
            demoId = "band-pull-apart", steps = listOf("Segure a miniband à frente do peito com os braços estendidos.", "Afaste as mãos abrindo a faixa e aproximando as escápulas.", "Volte lentamente à posição inicial.")),
        ExerciseSpec("Crucifixo inverso com miniband", "Deltoide posterior", "Miniband", 3, "12–15", 45,
            "Mantenha a tensão constante na faixa e use uma amplitude confortável.",
            demoId = "shoulder-blade-squeezes", steps = listOf("Prenda a miniband em um apoio estável na altura do peito.", "Puxe as mãos para fora e para trás, abrindo os braços.", "Retorne devagar mantendo o tronco estável.")),
        ExerciseSpec("Elevação de panturrilha", "Panturrilhas", "Peso corporal", 2, "12–20", 45, "Suba na ponta dos pés e desça lentamente, usando apoio se necessário.")
    ).map { exercise ->
        val demoId = when (exercise.name) {
            "Agachamento com peso corporal" -> "bodyweight-squat"
            "Leg press 45°" -> "leg-press"
            "Cadeira extensora" -> "leg-extension"
            "Mesa flexora" -> "leg-curl"
            "Stiff" -> "romanian-deadlift"
            "Elevação pélvica" -> "hip-thrust-machine"
            "Ponte de glúteos" -> "glute-bridge"
            "Abdução de quadril" -> "hip-abduction-machine"
            "Abdução de quadril com miniband" -> null
            "Panturrilha em pé" -> "standing-calf-raise-machine"
            "Supino reto" -> "bench-press"
            "Supino inclinado" -> "incline-dumbbell-press"
            "Crucifixo" -> "dumbbell-fly"
            "Crossover" -> "cable-fly-high-to-low"
            "Desenvolvimento" -> "overhead-press"
            "Elevação lateral" -> "lateral-raises"
            "Puxada frontal" -> "lat-pulldown"
            "Remada baixa" -> "seated-cable-row"
            "Remada articulada com apoio" -> "machine-row"
            "Remada curvada" -> "bent-over-row"
            "Rosca martelo" -> "hammer-curls"
            "Abdominal crunch" -> "crunches"
            "Prancha" -> "plank"
            "Flexão de braço" -> "push-up"
            "Flexão inclinada" -> "incline-push-up"
            "Barra fixa" -> "pull-up"
            "Burpee" -> "burpees"
            "Polichinelo" -> "jumping-jacks"
            "Mergulho no banco" -> "bench-dip"
            "Good morning" -> "good-morning"
            "Bird dog" -> "bird-dog"
            "Face pull" -> "face-pulls"
            "Tríceps pulley" -> "tricep-pushdowns"
            "Tríceps francês" -> "overhead-triceps-extension"
            "Remada com mochila" -> "backpack-row"
            "Rosca com mochila" -> "backpack-biceps-curl"
            "Rosca alternada com garrafas" -> "alternating-dumbbell-curl"
            "Superman" -> "superman"
            "Bicicleta ergométrica" -> "stationary-bike"
            "Marcha estacionária" -> "marching-in-place"
            "Flexão pike" -> "pike-push-up"
            "Elevação de panturrilha" -> "calf-raises"
            "Mobilidade torácica" -> "thoracic-rotations"
            "Mobilidade de quadril" -> null
            else -> null
        }
        val steps = when (exercise.name) {
            "Agachamento livre" -> listOf("Posicione os pés aproximadamente na largura dos ombros e firme o tronco.", "Flexione quadris e joelhos de forma controlada, mantendo os pés apoiados.", "Empurre o chão e retorne sem perder o alinhamento do corpo.")
            "Leg press 45°" -> listOf("Apoie as costas no encosto e posicione os pés na plataforma.", "Desça a plataforma até onde mantenha quadris e lombar apoiados.", "Empurre sem travar os joelhos no final do movimento.")
            "Supino reto" -> listOf("Deite no banco com os pés firmes no chão e escápulas estáveis.", "Desça a barra de forma controlada até a região média do peito.", "Empurre a barra para cima sem perder o controle dos ombros.")
            "Supino inclinado" -> listOf("Ajuste o banco em inclinação confortável e firme os pés no chão.", "Desça os halteres ao lado da parte superior do peito.", "Empurre para cima mantendo punhos alinhados aos antebraços.")
            "Puxada frontal" -> listOf("Sente-se com as coxas estabilizadas e segure a barra um pouco além dos ombros.", "Puxe a barra em direção à parte superior do peito, sem balançar o tronco.", "Retorne devagar até estender os braços sem perder a postura.")
            "Remada baixa" -> listOf("Sente-se com o tronco estável e segure o puxador.", "Puxe em direção ao abdômen, aproximando as escápulas.", "Estenda os braços novamente sem arredondar as costas.")
            "Elevação lateral" -> listOf("Fique em pé com halteres ao lado do corpo e cotovelos levemente flexionados.", "Eleve os braços lateralmente até uma altura confortável.", "Abaixe lentamente sem usar impulso.")
            "Elevação pélvica", "Ponte de glúteos" -> listOf("Deite de costas, flexione os joelhos e mantenha os pés apoiados.", "Eleve o quadril contraindo os glúteos, sem arquear excessivamente a lombar.", "Desça devagar até perto do chão e repita.")
            "Abdução de quadril" -> listOf("Ajuste a máquina abdutora e mantenha as costas apoiadas.", "Afaste os joelhos contra a resistência sem usar impulso.", "Retorne devagar, mantendo a tensão controlada.")
            "Abdução de quadril com miniband" -> listOf("Posicione a miniband acima dos joelhos e mantenha os pés paralelos.", "Afaste uma perna lateralmente sem inclinar o tronco.", "Retorne devagar e alterne os lados.")
            "Stiff", "Levantamento terra", "Good morning" -> listOf("Inicie com coluna neutra, abdômen firme e carga próxima ao corpo.", "Leve o quadril para trás mantendo a carga próxima às pernas.", "Retorne estendendo o quadril, sem hiperestender a lombar.")
            "Cadeira extensora" -> listOf("Ajuste o encosto e alinhe o eixo da máquina à articulação do joelho.", "Estenda os joelhos sem dar impulso.", "Retorne lentamente à posição inicial.")
            "Mesa flexora" -> listOf("Ajuste o rolo próximo à região inferior das pernas.", "Flexione os joelhos trazendo o rolo em direção aos glúteos.", "Retorne de forma controlada sem deixar a carga despencar.")
            "Prancha" -> listOf("Apoie antebraços e pontas dos pés no chão.", "Mantenha o corpo alinhado, abdômen e glúteos contraídos.", "Respire normalmente e encerre antes de perder a postura.")
            "Abdominal crunch" -> listOf("Deite com joelhos flexionados e pés apoiados.", "Eleve levemente os ombros em direção à pelve, sem puxar o pescoço.", "Retorne devagar mantendo o abdômen sob controle.")
            "Flexão de braço", "Flexão inclinada" -> listOf("Apoie as mãos um pouco além da largura dos ombros e alinhe o tronco.", "Flexione os cotovelos levando o peito em direção ao apoio.", "Empurre o apoio e retorne sem deixar o quadril cair.")
            "Afundo", "Avanço alternado" -> listOf("Fique em pé com os pés afastados na largura do quadril.", "Dê um passo para trás e flexione os joelhos dentro de uma amplitude confortável.", "Empurre o chão com o pé da frente e retorne; alterne os lados.")
            "Rosca direta", "Rosca martelo", "Rosca com mochila" -> listOf("Fique em pé com cotovelos próximos ao tronco.", "Flexione os cotovelos sem balançar o corpo.", "Desça lentamente até quase estender os braços.")
            "Bird dog" -> listOf("Comece em quatro apoios, com mãos abaixo dos ombros e joelhos abaixo do quadril.", "Estenda braço e perna opostos mantendo a pelve estável.", "Retorne devagar e alterne os lados.")
            "Superman" -> listOf("Deite de barriga para baixo com braços estendidos à frente.", "Eleve suavemente braços e pernas sem forçar a lombar.", "Retorne ao chão com controle.")
            "Mobilidade torácica" -> listOf("Assuma uma posição confortável no chão.", "Faça rotações suaves da região torácica acompanhando o movimento com o olhar.", "Volte ao centro e repita para o outro lado.")
            "Mobilidade de quadril" -> listOf("Adote uma base estável e confortável.", "Movimente o quadril lentamente dentro de uma amplitude sem dor.", "Repita de forma controlada, sem forçar o alongamento.")
            "Remada unilateral com mochila" -> listOf("Apoie uma mão em uma superfície firme e mantenha os pés estáveis.", "Puxe a mochila em direção ao quadril, mantendo o cotovelo próximo ao corpo.", "Desça devagar e troque o lado após concluir as repetições.")
            "Pullover com mochila" -> listOf("Deite em uma superfície firme e segure a mochila com as duas mãos.", "Leve os braços para trás da cabeça dentro de uma amplitude confortável.", "Retorne trazendo a mochila sobre o peito sem arquear a lombar.")
            "Rosca alternada com garrafas" -> listOf("Segure uma garrafa em cada mão com os braços ao lado do corpo.", "Flexione um cotovelo sem movimentar o tronco e alterne os lados.", "Desça lentamente antes de iniciar a repetição seguinte.")
            "Bicicleta ergométrica" -> listOf("Ajuste o banco para alcançar o pedal sem estender completamente o joelho.", "Comece pedalando devagar e aumente o ritmo aos poucos.", "Mantenha respiração controlada e reduza o ritmo antes de parar.")
            "Marcha estacionária" -> listOf("Fique em pé, próximo a um apoio estável se precisar.", "Eleve os pés alternadamente, como uma caminhada no lugar.", "Mantenha um ritmo confortável e reduza a velocidade para encerrar.")
            "Flexão pike" -> listOf("Apoie as mãos no chão e eleve o quadril, formando um V invertido.", "Flexione os cotovelos e leve a cabeça em direção ao chão entre as mãos.", "Empurre o chão e retorne à posição inicial sem perder o controle.")
            "Elevação de panturrilha" -> listOf("Fique em pé com os pés paralelos e use um apoio estável se necessário.", "Eleve os calcanhares até ficar na ponta dos pés.", "Desça lentamente até apoiar os calcanhares novamente.")
            else -> exercise.steps.ifEmpty { listOf("Ajuste a posição inicial e estabilize o tronco.", "Execute a fase principal do movimento de forma controlada.", "Retorne lentamente à posição inicial, sem usar impulso.") }
        }
        exercise.copy(demoId = demoId, steps = steps, videoUrl = null, videoCaption = null)
    }.let { mappedExercises ->
        // Keep a unique primary-source ID only when that exercise has an exact
        // catalogue mapping. Variants without one use the strict secondary resolver.
        val claimedMedia = mutableSetOf<String>()
        mappedExercises.map { exercise ->
            val uniqueId = exercise.demoId?.takeIf { claimedMedia.add(it) }
            exercise.copy(demoId = uniqueId)
        }
    }

    private fun e(name: String) = exerciseBank.first { it.name == name }

    /**
     * Returns alternatives that keep the same main training family and are usable
     * at the athlete's selected location. The current workout is used to avoid
     * suggesting an exercise that is already present in the same session.
     */
    /** Local replacement for remote catalogue search: deterministic and fully offline. */
    fun searchExercises(
        query: String = "",
        muscle: String? = null,
        equipment: String? = null,
        trainingPlace: String = "Academia",
        restrictions: List<String> = emptyList()
    ): List<ExerciseSpec> {
        val normalizedQuery = query.trim().lowercase(java.util.Locale.ROOT)
        return exerciseBank.asSequence()
            .filter { exercise -> normalizedQuery.isBlank() || exercise.name.lowercase(java.util.Locale.ROOT).contains(normalizedQuery) || exercise.muscle.lowercase(java.util.Locale.ROOT).contains(normalizedQuery) }
            .filter { exercise -> muscle.isNullOrBlank() || exercise.muscle.contains(muscle, ignoreCase = true) }
            .filter { exercise -> equipment.isNullOrBlank() || exercise.equipment.contains(equipment, ignoreCase = true) }
            .filter { isAvailableAtPlace(it, trainingPlace) }
            .filterNot { violatesRestriction(it, restrictions) }
            .sortedBy { it.name }
            .toList()
    }

    fun similarExercises(
        target: ExerciseSpec,
        trainingPlace: String,
        currentExercises: List<ExerciseSpec>,
        restrictions: List<String> = emptyList()
    ): List<ExerciseSpec> {
        val family = similarityFamily(target.name) ?: return emptyList()
        val alreadyUsed = currentExercises.map { it.name }.toSet() - target.name
        val localAlternatives = exerciseBank
            .asSequence()
            .filter { it.name != target.name && it.name !in alreadyUsed }
            .filter { similarityFamily(it.name) == family }
            .filter { isAvailableAtPlace(it, trainingPlace) }
            .filterNot { violatesRestriction(it, restrictions) }
            .sortedBy { it.name }
            .toList()
        val selectedAlternatives = localAlternatives.sortedWith(
            compareBy<ExerciseSpec> { candidate ->
                val sameMovementFamily = movementFamily(candidate.name) == movementFamily(target.name)
                if (sameMovementFamily) 0 else 1
            }.thenBy { candidate -> if (candidate.equipment == target.equipment) 0 else 1 }
                .thenBy { it.name }
        )
        return selectedAlternatives.distinctBy { it.name }.take(6)
    }

    private fun movementFamily(name: String): String {
        val value = name.lowercase(java.util.Locale.ROOT)
        return when {
            listOf("supino", "flexão", "crucifixo", "crossover").any(value::contains) -> "push_chest"
            listOf("remada", "puxada", "barra fixa", "pullover").any(value::contains) -> "pull_back"
            "rosca" in value -> "biceps"
            listOf("tríceps", "mergulho").any(value::contains) -> "triceps"
            listOf("agachamento", "leg press", "afundo", "avanço", "extensora").any(value::contains) -> "quadriceps"
            listOf("stiff", "flexora", "good morning").any(value::contains) -> "posterior"
            listOf("elevação lateral", "desenvolvimento", "face pull", "crucifixo inverso").any(value::contains) -> "shoulders"
            else -> value.substringBefore(' ').take(24)
        }
    }

    private fun similarityFamily(name: String): String? = when (name) {
        "Agachamento livre", "Leg press 45°", "Cadeira extensora", "Agachamento com peso corporal", "Afundo", "Avanço alternado" -> "quadriceps"
        "Mesa flexora", "Stiff", "Stiff com mochila", "Levantamento terra", "Good morning" -> "posterior"
        "Elevação pélvica", "Ponte de glúteos", "Abdução de quadril", "Abdução de quadril com miniband" -> "gluteos"
        "Panturrilha em pé", "Elevação de panturrilha" -> "panturrilhas"
        "Supino reto", "Supino inclinado", "Crucifixo", "Crucifixo com garrafas", "Crossover", "Flexão de braço", "Flexão inclinada", "Flexão fechada" -> "peitoral"
        "Desenvolvimento", "Desenvolvimento com garrafas", "Elevação lateral", "Elevação lateral com garrafas", "Face pull", "Crucifixo inverso com garrafas", "Flexão pike" -> "ombros"
        "Puxada frontal", "Puxada neutra", "Remada curvada", "Remada baixa", "Remada unilateral", "Remada articulada com apoio", "Barra fixa", "Remada com mochila", "Remada com mochila apoiada", "Remada unilateral com mochila", "Pullover com mochila", "Pullover com garrafa" -> "costas"
        "Rosca direta", "Rosca martelo", "Rosca com mochila", "Rosca alternada com garrafas", "Rosca concentrada", "Rosca concentrada com mochila" -> "biceps"
        "Tríceps pulley", "Tríceps francês", "Mergulho no banco", "Tríceps coice", "Tríceps coice com garrafas", "Tríceps testa com mochila" -> "triceps"
        "Abdominal crunch", "Prancha", "Bird dog", "Superman" -> "core"
        "Bicicleta ergométrica", "Marcha estacionária", "Polichinelo", "Burpee" -> "cardio"
        "Mobilidade torácica", "Mobilidade de quadril" -> "mobilidade"
        else -> null
    }

    private fun isAvailableAtPlace(exercise: ExerciseSpec, trainingPlace: String): Boolean {
        if (trainingPlace == "Academia") return true
        val equipment = exercise.equipment.lowercase()
        return listOf("peso corporal", "mochila", "garrafa", "colchonete", "banco", "degrau", "miniband")
            .any { equipment.contains(it) }
    }

    private fun violatesRestriction(exercise: ExerciseSpec, restrictions: List<String>): Boolean {
        val name = exercise.name.lowercase()
        if ("Joelhos" in restrictions && listOf("agachamento", "leg press", "extensora", "flexora", "afundo", "avanço", "panturrilha", "burpee", "polichinelo", "bicicleta", "marcha estacionária").any(name::contains)) return true
        if ("Lombar" in restrictions && listOf("stiff", "terra", "good morning", "remada curvada", "superman", "agachamento", "prancha", "ponte", "elevação pélvica", "crunch").any(name::contains)) return true
        if ("Ombros" in restrictions && listOf("supino", "desenvolvimento", "elevação lateral", "flexão", "mergulho", "face pull", "puxada", "remada", "barra fixa", "rosca", "tríceps", "crossover", "crucifixo", "bird dog").any(name::contains)) return true
        if ("Punhos" in restrictions && listOf("flexão", "prancha", "supino", "rosca", "tríceps", "remada", "puxada", "barra fixa", "face pull", "bird dog").any(name::contains)) return true
        if ("Sem impacto" in restrictions && listOf("burpee", "polichinelo").any(name::contains)) return true
        return false
    }

    val builtInPlans = listOf(
        WorkoutPlan(
            "full-a", "Costas e bíceps", "Divisão muscular", "Hipertrofia", "Iniciante", 45, "3x por semana",
            "Puxadas, remadas e roscas para costas e bíceps.",
            listOf(e("Puxada frontal"), e("Remada baixa"), e("Rosca direta"), e("Remada unilateral"), e("Rosca martelo"))
        ),
        WorkoutPlan(
            "full-b", "Peito, ombros e tríceps", "Divisão muscular", "Hipertrofia", "Iniciante", 45, "3x por semana",
            "Movimentos de empurrar para peitoral, ombros e tríceps.",
            listOf(e("Supino reto"), e("Desenvolvimento"), e("Tríceps pulley"), e("Supino inclinado"), e("Elevação lateral"))
        ),
        WorkoutPlan(
            "upper-a", "Costas e bíceps", "Divisão muscular", "Hipertrofia", "Intermediário", 55, "4x por semana",
            "Variação de puxadas, remadas e roscas para costas e bíceps.",
            listOf(e("Barra fixa"), e("Remada curvada"), e("Rosca martelo"), e("Puxada frontal"), e("Rosca direta"))
        ),
        WorkoutPlan(
            "lower-a", "Pernas", "Divisão muscular", "Hipertrofia", "Intermediário", 55, "4x por semana",
            "Ênfase em quadríceps, posteriores, glúteos e panturrilhas.",
            listOf(e("Agachamento livre"), e("Stiff"), e("Leg press 45°"), e("Mesa flexora"), e("Cadeira extensora"), e("Panturrilha em pé"))
        ),
        WorkoutPlan(
            "push", "Peito, ombros e tríceps", "Divisão muscular", "Hipertrofia", "Intermediário", 55, "3 a 6x por semana",
            "Peitoral, deltoides e tríceps, agrupados em uma sessão de movimentos de empurrar.",
            listOf(e("Supino reto"), e("Supino inclinado"), e("Desenvolvimento"), e("Elevação lateral"), e("Tríceps pulley"), e("Tríceps francês"))
        ),
        WorkoutPlan(
            "pull", "Costas e bíceps", "Divisão muscular", "Hipertrofia", "Intermediário", 55, "3 a 6x por semana",
            "Costas e bíceps, combinando puxadas, remadas e flexões de cotovelo.",
            listOf(e("Puxada frontal"), e("Remada curvada"), e("Remada baixa"), e("Face pull"), e("Rosca direta"), e("Rosca martelo"))
        ),
        WorkoutPlan(
            "legs", "Inferiores", "Divisão muscular", "Hipertrofia", "Intermediário", 60, "3 a 6x por semana",
            "Quadríceps, posteriores, glúteos e panturrilhas, com execução e amplitude controladas.",
            listOf(e("Agachamento livre"), e("Leg press 45°"), e("Stiff"), e("Mesa flexora"), e("Cadeira extensora"), e("Panturrilha em pé"))
        ),
        WorkoutPlan(
            "abc-chest", "Peito, ombros e tríceps", "ABC", "Hipertrofia", "Intermediário", 50, "3x por semana",
            "Peitoral, ombros e tríceps agrupados em uma sessão de empurrar.",
            listOf(e("Supino reto"), e("Supino inclinado"), e("Desenvolvimento"), e("Elevação lateral"), e("Tríceps pulley"), e("Tríceps francês"))
        ),
        WorkoutPlan(
            "abc-back", "Costas e bíceps", "ABC", "Hipertrofia", "Intermediário", 50, "3x por semana",
            "Desenvolva costas com puxadas e remadas e finalize com bíceps.",
            listOf(e("Puxada frontal"), e("Remada baixa"), e("Remada unilateral"), e("Face pull"), e("Rosca direta"), e("Rosca martelo"))
        ),
        WorkoutPlan(
            "abc-legs", "Inferiores", "ABC", "Hipertrofia", "Intermediário", 60, "3x por semana",
            "Combinação de exercícios para quadríceps, posteriores, glúteos e panturrilhas.",
            listOf(e("Agachamento livre"), e("Leg press 45°"), e("Cadeira extensora"), e("Mesa flexora"), e("Elevação pélvica"), e("Panturrilha em pé"))
        ),
        WorkoutPlan(
            "shoulders-core", "Ombros e abdômen", "Complementar", "Resistência", "Intermediário", 40, "1 a 2x por semana",
            "Sessão complementar para deltoides e estabilidade do core.",
            listOf(e("Desenvolvimento"), e("Elevação lateral"), e("Face pull"), e("Abdominal crunch"), e("Prancha"))
        ),
        WorkoutPlan(
            "strength", "Peito, ombros e tríceps (força)", "Força", "Força", "Avançado", 60, "3 a 4x por semana",
            "Movimentos de empurrar com mais descanso e foco em progressão técnica. Ajuste a carga com orientação profissional.",
            listOf(e("Supino reto"), e("Desenvolvimento"), e("Tríceps pulley"), e("Supino inclinado"))
        ),
        WorkoutPlan(
            "home", "Pernas, peito e tríceps em casa", "Sem equipamentos", "Condicionamento geral", "Iniciante", 30, "2 a 4x por semana",
            "Uma opção prática com até três grupos musculares principais, usando o peso do corpo.",
            listOf(e("Polichinelo"), e("Agachamento livre").copy(equipment = "Peso corporal"), e("Flexão de braço"), e("Afundo"), e("Prancha"), e("Burpee"))
        ),
        WorkoutPlan(
            "glutes", "Glúteos", "Inferiores", "Hipertrofia", "Intermediário", 45, "1 a 2x por semana",
            "Seleção de exercícios com ênfase em glúteos e cadeia posterior.",
            listOf(e("Elevação pélvica"), e("Stiff"), e("Afundo"), e("Mesa flexora"), e("Good morning"))
        )
    )
}
