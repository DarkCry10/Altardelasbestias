package com.example.game.data

data class ArchetypeLore(
    val id: String,
    val setLabel: String, // "M" or "B"
    val code: String,
    val name: String,
    val subtitle: String,
    val temperature: String,
    val songs: String,
    val description: String,
)

data class AlgebraicPair(
    val operator: String, // "X", "VS", "≠"
    val left: String,
    val right: String,
    val status: String,
    val summary: String,
)

data class ProbMetric(
    val metric: String,
    val deck: String,
    val base: String,
    val exact: String,
)

data class CanonicalRule(
    val number: Int,
    val title: String,
    val detail: String,
)

object LoreCodex {

    val canonicalRules: List<CanonicalRule> = listOf(
        CanonicalRule(
            1,
            "Etiqueta #06 Unificada (°Wolf / Young Wolf)",
            "Antonio («Toño», 20 años) opera exclusivamente como °Wolf / Young Wolf. Los términos Otter y Ciervo de otoño quedan descartados y relegados solo al apéndice histórico.",
        ),
        CanonicalRule(
            2,
            "Jerarquía Eros / Erosindo (°Bear y °Nemean Skin)",
            "Eros engloba ambos registros. Su etiqueta formal adulta principal es °Bear (Taste like bear, Post-Z / Deshielo), mientras °Nemean Skin designa su registro mítico temprano en Un cuento carmesí de Grecia (Libro 2, Pista 6).",
        ),
        CanonicalRule(
            3,
            "Chasis Base Kitsune y Exclusión Mutua (≠)",
            "Kitsune es el único chasis base activo y máscara principal. Dos máscaras nunca coexisten activas a la par sobre el mismo cuerpo o escena (solo una máscara por vez).",
        ),
        CanonicalRule(
            4,
            "Regla Etaria Panthera leo X* [VS] °Nemean Skin (+22)",
            "La forma depredadora Panthera leo (Dolly/DCX) es obligatoriamente adulta (+22 años); antes solo existe en versión Cub. En todo cruce meta-temporal con °Nemean Skin, I.B. es estrictamente mayor de 20 años.",
        ),
        CanonicalRule(
            5,
            "Escala Óptica de °Wolf / Young Wolf",
            "En Era 1.9 el narrador adolescente agranda subjetivamente a Toño; en Libros 1 y 2, junto a Erosindo (38 años), la escala se corrige objetivamente mostrando su contextura esbelta y barba incipiente.",
        ),
        CanonicalRule(
            6,
            "Cierres de Catálogo y Desambiguación Savage",
            "Las Eras 2.0–3.9 no abren moldes propios (solo asoman vía °Hunter / Captivity). Grrr grrr 2.0 (Savage) en J1 es Panthera leo (Feral); en 01. °Bull (J2) encarna estrictamente al marido externo «toro». Broken Doll 2.0 queda descartado.",
        ),
    )

    val archetypes: List<ArchetypeLore> = listOf(
        // Conjunto M (4)
        ArchetypeLore(
            "M1", "Conjunto M · Máscara", "CH", "Kitsune", "Chasis base y máscara principal de DCX",
            "Hielo operativo FireIce", "Mas/AG · Noche de Máscaras · Child's wish",
            "Nace como un pin metálico escolar en I.B. y crece hasta porcelana blanca con líneas rojas. Es el cortafuegos ejecutivo que borra el rostro humano: «si no hay rostro, no hay pasado que herir». Con LuckyCharm aborta su tallado.",
        ),
        ArchetypeLore(
            "M2", "Conjunto M · Máscara", "P1", "Doggy / «Wao»", "Adolescencia · Obediencia corrompida",
            "Fricción FireIce", "Waos Daddy · Daddy's btch · WOW",
            "Primera escala conductual. Convierte la lealtad herida (Little Puppy) en provocación descarada frente a autoridad adulta (Daddy), conservando un eco de hambre afectiva residual.",
        ),
        ArchetypeLore(
            "M3", "Conjunto M · Máscara", "P2", "Kittens / «Miau»", "Juventud · Caza doméstica dark-cute",
            "Pulso lúdico 130–155 BPM", "Miau Miau · KITTY KITTY",
            "Segunda escala. Desaparece la jerarquía patriarcal y el protagonista se convierte en depredador entre iguales frente al roommate con novia (°Little Mouse). Frontera easter egg: Cow / «gatita mala».",
        ),
        ArchetypeLore(
            "M4", "Conjunto M · Máscara", "P3", "Panthera leo / «Grrr»", "Adultez (+22) · Cumbre depredadora",
            "Ebullición Blood Cherry", "Grrr grrr 2.0 (Savage)",
            "Resurrección invertida del cachorro enjaulado en Captivity. Profana la cama conyugal ajena como revancha preventiva contra la Era Z. Sub-variante autorizada: Panthera tigris (sin abrir 5.ª máscara).",
        ),
        // Conjunto B (7)
        ArchetypeLore(
            "B0", "Conjunto B · Espejo Humano", "00", "°Hunter", "El Cazador · Violencia carcelaria",
            "Intemperie y encierro metálico", "A Plea for Shelter · Captivity · Locked Door · shaking GLASS",
            "Único molde no animalizado. Encierra bajo llave al young lion (disociación 1, 2, 3…). En shaking GLASS comparte timbre barítono idéntico con DCX (Espejo Acústico X*).",
        ),
        ArchetypeLore(
            "B1", "Conjunto B · Molde", "01", "°Bull", "El Toro · Fuerza bruta y exceso",
            "Combustión carnal sin hogar", "Mas/AG · «Bull» · Grrr grrr 2.0 (rol del marido)",
            "Envergadura hiperbólica («larger than the rule»), cero ternura y «sombra doble». Enciende adrenalina con Dolly/DCX pero no ofrece refugio ni mañana.",
        ),
        ArchetypeLore(
            "B2", "Conjunto B · Molde", "02", "°Bear", "El Oso Real · Etiqueta formal principal de Eros",
            "Calor estructural de fragua", "Taste like bear · Your Eromenos · Taste like beer",
            "Único cuerpo adulto que une intensidad física ruda y permanencia doméstica (camioneta, sofá, cama compartida). Produce El Deshielo frente a Violet y Dolly.",
        ),
        ArchetypeLore(
            "B3", "Conjunto B · Molde", "03", "°Teddy Bear", "El Osito / Chub · Cristopher (Era Z)",
            "Temperatura ambiente / felpa asfixiante", "Teddy Bear · Lover sober · Chubby, I'm Fuzzy · The Knife",
            "Oxitocina sin fricción ni fuego. Encarna el regalo de peluche que no sustituye al león favorito (Leo). Detona la guerra civil entre Violet y Dolly.",
        ),
        ArchetypeLore(
            "B4", "Conjunto B · Molde", "04", "°Nemean Skin", "El León Mítico · Registro temprano de Erosindo",
            "Calor dorado e impenetrable", "Nemean skin (Libro 2, Pista 6)",
            "Escudo sagrado que hace rebotar lanzas del mundo exterior («Lock the latch upon the door»). Opuesto ético exacto de °Hunter. Retorno Perpetuo (máx. 2 veces).",
        ),
        ArchetypeLore(
            "B5", "Conjunto B · Molde", "05", "°Little Mouse", "El Ratón · Presa atractiva entre iguales",
            "Juego predatorio territorial", "Miau Miau · KITTY KITTY",
            "Par generacional (roommate tímido con novia). Único molde diseñado explícitamente como presa acorralada por la gatita Dolly.",
        ),
        ArchetypeLore(
            "B6", "Conjunto B · Molde", "06", "°Wolf / Young Wolf", "Antonio («Toño», 20 años)",
            "Tibieza crepuscular", "Before Six · In the Ocaso · Tie in the mirror · Call waiting · Burn the heaven",
            "Elegancia formal de oficina, barba incipiente y reloj desacelerado (slow the clock). En Era 1.9 su capitulación ante la cruz detona la pira y la Therian Collection; en Grecia sostiene el Polo Carmesí.",
        ),
    )

    val openingProbabilities: List<ProbMetric> = listOf(
        ProbMetric("Al menos 1 Doggy (azar puro)", "J1 (26)", "4 de 26", "60,0 % (84 % mulligan · 100 % garantizado)"),
        ProbMetric("Al menos 1 Soporte táctico", "J1 (4/25)", "10 de 25", "89,2 %"),
        ProbMetric("Al menos 1 Kittens / Leo / Kitsune", "J1 (4/25)", "4 de 25", "52,7 % c/u"),
        ProbMetric("Atmósfera o Módulo DCX", "J1 (4/25)", "3 de 25", "42,2 % c/u"),
        ProbMetric("Peluche Leo en mano inicial", "J1 (4/25)", "1 de 25", "16,0 %"),
        ProbMetric("Respuesta anti-DCX total", "J2 (30)", "7 de 30", "76,4 % (53,8 % directa vs Cara B)"),
        ProbMetric("Al menos 1 °Hunter", "J2 (30)", "6 de 30", "70,2 %"),
        ProbMetric("Al menos 1 Élite o Legendaria", "J2 (30)", "10 de 30", "89,1 %"),
        ProbMetric("°Teddy Bear o °Young Wolf", "J2 (30)", "5 de 30", "62,7 % c/u"),
        ProbMetric("°Bear o °Bull", "J2 (30)", "4 de 30", "53,8 % c/u"),
        ProbMetric("°Little Mouse", "J2 (30)", "3 de 30", "43,3 %"),
        ProbMetric("Modificador ([Daddy]/[Silver Fox])", "J2 (30)", "2 de 30", "31,0 %"),
        ProbMetric("°Nemean Skin inicial", "J2 (30)", "1 de 30", "16,7 %"),
    )

    /** 55 closed algebraic pairs: 28 X + 21 VS + 6 ≠ = 55 exact. */
    val allFiftyFivePairs: List<AlgebraicPair> = buildList {
        // 28 X (4 × 7)
        val xPairs = listOf(
            AlgebraicPair("X", "Kitsune", "°Bull", "Activa (Mas/AG)", "Despersonalización quirúrgica frente a la «sombra doble» bajo filtro FireIce."),
            AlgebraicPair("X", "Kitsune", "°Bear", "Anomalía X*", "Cortocircuito térmico: el cobijo real del oso vuelve obsoleta la lápida facial."),
            AlgebraicPair("X", "Kitsune", "°Teddy Bear", "Implícita (Era Z)", "Anhedonia glacial: porcelana opaca frente a devoción doméstica sin chispa."),
            AlgebraicPair("X", "Kitsune", "°Nemean Skin", "Anomalía X*", "Anulación temprana: Kitsune se comprime en el amuleto LuckyCharm."),
            AlgebraicPair("X", "Kitsune", "°Little Mouse", "Hipotética", "Distancia forense: observación inmóvil desde el espejo sin persecución."),
            AlgebraicPair("X", "Kitsune", "°Young Wolf", "Bisagra (Era 1.9)", "El fantasma mirando a su creador: la huida de Toño talló la máscara."),
            AlgebraicPair("X", "Kitsune", "°Hunter", "Anomalía X*", "Espejo Acústico: timbre barítono idéntico entre DCX y el captor VHS."),
            AlgebraicPair("X", "Doggy", "°Bull", "Canónica", "Sumisión provocadora ante exceso físico y cero ternura."),
            AlgebraicPair("X", "Doggy", "°Bear", "Hipotética", "Apego físico que halla dueño constante y refugio tras soltar la correa."),
            AlgebraicPair("X", "Doggy", "°Teddy Bear", "Hipotética", "Parálisis por falta de jerarquía frente a un peluche incapaz de mandar."),
            AlgebraicPair("X", "Doggy", "°Nemean Skin", "Anomalía X*", "Fricción filial: el hambre paterna se desinfla ante el santuario protector."),
            AlgebraicPair("X", "Doggy", "°Little Mouse", "Hipotética", "Asimetría fallida: ladrido vertical frente a una presa tímida."),
            AlgebraicPair("X", "Doggy", "°Young Wolf", "Bisagra (Era 1.9)", "Tríada cánida: promesa tibia que abandona fabrica la mordida de Doggy."),
            AlgebraicPair("X", "Doggy", "°Hunter", "Anomalía X*", "Falsa agencia del cautivo: pedir la cadena para negar el encierro."),
            AlgebraicPair("X", "Kittens", "°Bull", "Canónica («Bull»)", "Combustión dark-cute: la gatita pequeña provoca a una bestia doble."),
            AlgebraicPair("X", "Kittens", "°Bear", "Hipotética", "Caza que deriva en ronroneo doméstico y paso suave al Deshielo."),
            AlgebraicPair("X", "Kittens", "°Teddy Bear", "Implícita (Era Z)", "Juega por conveniencia, se aburre de la felpa y salta por la ventana."),
            AlgebraicPair("X", "Kittens", "°Nemean Skin", "Hipotética", "Asimetría lúdica felina sin competir por el trono del monarca."),
            AlgebraicPair("X", "Kittens", "°Little Mouse", "Canónica (Miau)", "Encaje perfecto predador–presa entre iguales en casa compartida."),
            AlgebraicPair("X", "Kittens", "°Young Wolf", "Hipotética", "Desarma al contador antes de las seis invirtiendo la asimetría."),
            AlgebraicPair("X", "Kittens", "°Hunter", "Anomalía X*", "Trampa letal: la seducción choca contra una cerradura real."),
            AlgebraicPair("X", "Panthera leo", "°Bull", "Canónica (Savage)", "Choque de titanes bajo Blood Cherry en la cama conyugal ajena."),
            AlgebraicPair("X", "Panthera leo", "°Bear", "Anomalía X*", "Tensión de umbral Post-Z: neón artificial vs. fuego orgánico estable."),
            AlgebraicPair("X", "Panthera leo", "°Teddy Bear", "Implícita (Era Z)", "Gran felino enjaulado en salón burgués que dinamita el idilio."),
            AlgebraicPair("X", "Panthera leo", "°Nemean Skin", "Paradoja X* (+22)", "Dos leones incompatibles: el calor mítico disuelve la máscara craquelada."),
            AlgebraicPair("X", "Panthera leo", "°Little Mouse", "Hipotética", "Exceso desproporcionado: la fiera aplasta sin reto a una presa mínima."),
            AlgebraicPair("X", "Panthera leo", "°Young Wolf", "Hipotética", "Ajuste de cuentas post-pira del león adulto (+22) ante el lobo."),
            AlgebraicPair("X", "Panthera leo", "°Hunter", "Anomalía X*", "Paradoja Inversa: el cachorro regresa adulto y revienta la jaula."),
        )
        addAll(xPairs)

        // 21 VS (C(7,2))
        val molds = listOf("°Bull", "°Bear", "°Teddy Bear", "°Nemean Skin", "°Little Mouse", "°Young Wolf", "°Hunter")
        val vsSummaries = mapOf(
            "°Bull vs °Bear" to "Vértigo contra permanencia: en 10 min igualan; en el «después» gana °Bear.",
            "°Bull vs °Teddy Bear" to "Demolición erótica de la Era Z: fuerza bruta contra calma asexuada.",
            "°Bull vs °Nemean Skin" to "Semental sin hogar contra santuario mítico impenetrable.",
            "°Bull vs °Little Mouse" to "Abismo de escala: ser desbordada vs. cazar una presa.",
            "°Bull vs °Young Wolf" to "Exceso sin reloj contra galantería de oficina antes de las seis.",
            "°Bull vs °Hunter" to "Animalidad consentida contra violencia carcelaria humana.",
            "°Bear vs °Teddy Bear" to "El duelo lingüístico central: oso real vivo anula al muñeco de felpa.",
            "°Bear vs °Nemean Skin" to "Dos caras del mismo Erosindo: adulta cotidiana vs. mítica temprana.",
            "°Bear vs °Little Mouse" to "Gravedad protectora contra capricho breve de pasillo.",
            "°Bear vs °Young Wolf" to "El oso territorial corrige la escala del lobo joven en el parque.",
            "°Bear vs °Hunter" to "Antítesis adulta: puerta abierta con calor vs. cerradura fría.",
            "°Teddy Bear vs °Nemean Skin" to "Triángulo del Peluche: el osito nunca sustituye al león Leo.",
            "°Teddy Bear vs °Little Mouse" to "Dos bajas amenazas: lo prohibido vence en libido a la monotonía.",
            "°Teddy Bear vs °Young Wolf" to "Comparación fantasma de la Era Z: Cristopher vs. Antonio.",
            "°Teddy Bear vs °Hunter" to "Dos cárceles: jaula de felpa (asfixia lenta) vs. jaula de acero (horror).",
            "°Nemean Skin vs °Little Mouse" to "Leyenda de piedra y oro contra coqueteo doméstico efímero.",
            "°Nemean Skin vs °Young Wolf" to "Polo de Grecia vs. Polo Carmesí: la bisagra del Espacio Intermedio.",
            "°Nemean Skin vs °Hunter" to "Antítesis ética pura: ambos cierran el pestillo con fines opuestos.",
            "°Little Mouse vs °Young Wolf" to "Dos figuras juveniles: presa acorralada vs. iniciador elegante.",
            "°Little Mouse vs °Hunter" to "Presa lúdica devorada por un carcelero humano real.",
            "°Young Wolf vs °Hunter" to "La fuga del lobo entrega a I.B. directamente en manos de °Hunter.",
        )
        for (i in molds.indices) {
            for (j in i + 1 until molds.size) {
                val key = "${molds[i]} vs ${molds[j]}"
                add(AlgebraicPair("VS", molds[i], molds[j], "Duelo Externo", vsSummaries[key] ?: ""))
            }
        }

        // 6 ≠ (C(4,2))
        val masks = listOf("Kitsune", "Doggy", "Kittens", "Panthera leo")
        val neqSummaries = mapOf(
            "Kitsune ≠ Doggy" to "Anonimato clínico puro vs. ladrido adolescente que aún pide validación.",
            "Kitsune ≠ Kittens" to "Congelamiento espectral frente al espejo vs. coqueteo dark-cute expresivo.",
            "Kitsune ≠ Panthera leo" to "Control FireIce vs. ebullición Blood Cherry que agrieta la porcelana.",
            "Doggy ≠ Kittens" to "Sumisión vertical (Daddy) vs. astucia horizontal (Little Mouse).",
            "Doggy ≠ Panthera leo" to "Resto de dependencia afectiva vs. extinción total y soberanía feral.",
            "Kittens ≠ Panthera leo" to "Ironía doméstica lúdica (Miau) vs. rugido adulto sin humor (Grrr).",
        )
        for (i in masks.indices) {
            for (j in i + 1 until masks.size) {
                val key = "${masks[i]} ≠ ${masks[j]}"
                add(AlgebraicPair("≠", masks[i], masks[j], "Exclusión Mutua", neqSummaries[key] ?: ""))
            }
        }
    }
}
