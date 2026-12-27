package com.example.game.model

enum class Side { J1_ALTAR, J2_EXTERNO }

enum class Avatar(
    val displayName: String,
    val shortCode: String,
    val roleSummary: String,
) {
    IB(
        displayName = "I.B.",
        shortCode = "I.B.",
        roleSummary = "Inmune al Deshielo · Sostener el Peluche (LuckyCharm) · Vulnerable a °Hunter",
    ),
    VIOLET(
        displayName = "Violet",
        shortCode = "VIO",
        roleSummary = "Afectiva · Roba 1 si cae ante no-Hunter · Anulada por El Deshielo",
    ),
    DOLLY(
        displayName = "Dolly",
        shortCode = "DOL",
        roleSummary = "Ofensiva · Rompe Captivity (Paradoja Inversa) · Anulada por El Deshielo",
    ),
    DCX(
        displayName = "DCX",
        shortCode = "DCX",
        roleSummary = "Cortafuegos Cara B (9100–9900) · Apoyo en mano vs °Hunter · Cae a Pira por X*",
    ),
}

enum class MaskSpecies(
    val displayName: String,
    val call: String,
    val v3Step: Int, // 1=Doggy, 2=Kittens, 3=Panthera leo, 4=Kitsune (Sello)
    val flatStep: Int, // 1=Doggy, 2=Kittens, 3=Kitsune, 4=Panthera leo
) {
    DOGGY("Doggy", "Wao", 1, 1),
    KITTENS("Kittens", "Miau", 2, 2),
    KITSUNE("Kitsune", "Sello", 4, 3),
    PANTHERA_LEO("Panthera leo", "Grrr", 3, 4),
}

enum class SupportCategory(val label: String) {
    ATMOSPHERE("Atmósfera Lumínica"),
    MODULE("Módulo DCX"),
    VARIANT("Sub-variante"),
    COUNTER("Contragolpe"),
    AMULET("Amuleto Cara A"),
    BORDERLINE("Fronterizo Era 4.0"),
}

enum class SupportId(
    val title: String,
    val category: SupportCategory,
    val ruleSummary: String,
    val loreNote: String,
) {
    FIRE_ICE(
        "FireIce",
        SupportCategory.ATMOSPHERE,
        "Atmósfera: +500 PWR a todas las máscaras Kitsune (y a shaking GLASS si se revela: 8500). Al bajarla, J1 mira 1 carta al azar de la mano de J2.",
        "Control azul frío frente al carmesí; equilibra el espejo acústico.",
    ),
    BLOOD_CHERRY(
        "Blood Cherry",
        SupportCategory.ATMOSPHERE,
        "Atmósfera: Apaga la Cold Law (anula frenos de Era Z y Call waiting). +500 PWR a Panthera leo, Dolly y °Bull — Savage.",
        "Ebullición neón carmesí de la Era 4.0/4.9.",
    ),
    GRASS_BASS(
        "Grass Bass",
        SupportCategory.ATMOSPHERE,
        "Atmósfera: Reduce en 1 el requisito de Pira para desbloquear a Dolly y busca 1 Módulo DCX o 1 Kittens en el mazo (baraja luego).",
        "Regulador de frecuencia subterránea para el tránsito hacia Dolly.",
    ),
    MOD_SXW(
        "Módulo SXW",
        SupportCategory.MODULE,
        "Módulo (Cara B o descarta 1 en Dolly): Anula secuestro, 2 cartas a Pira y bloqueo de 2 turnos de °Hunter Común. Evita bajar 1 nivel de avatar ante «Bull».",
        "Arnés ejecutivo de contención para el chasis DCX.",
    ),
    MOD_GLOOM_GRASS(
        "Módulo Gloom Grass",
        SupportCategory.MODULE,
        "Módulo (Cara B o descarta 1 en Dolly): Cada 2 turnos propios en mesa devuelve 1 máscara desde el Descarte reciclable a la mano de J1.",
        "Memoria controlada que recupera capas intactas sin abrir la herida.",
    ),
    MOD_ADONIS(
        "Módulo Adonis",
        SupportCategory.MODULE,
        "«Efecto Neblina» (Cara B o descarta 1 en Dolly): Permite bajar la siguiente máscara boca abajo hasta la Fase de Choque.",
        "Camuflaje óptico antes de declarar la colisión frente al molde.",
    ),
    PANTHERA_TIGRIS(
        "Panthera tigris",
        SupportCategory.VARIANT,
        "Reemplaza cualquier Panthera leo. En su despliegue no puede ser interceptada por °Hunter Común ni The Knife. Luego sufre −500 PWR ante °Bull y °Nemean Skin (Violet/Dolly).",
        "Sub-variante felina autorizada sin abrir una 5.ª máscara.",
    ),
    FALSO_CAZADOR(
        "Falso Cazador",
        SupportCategory.COUNTER,
        "Borrowed Warmth (no jugable con Golden Cage activo): Expulsa °Little Mouse o °Teddy Bear y libera 1 máscara bajo °Hunter Común. Si J2 revela Captivity/Locked Door: bloquea 1 turno y 1 carta a Pira.",
        "Inversión táctica que absorbe la trampa en el Descarte.",
    ),
    PELUCHE_LEO(
        "Peluche Leo",
        SupportCategory.AMULET,
        "Solo Cara A: Intercepta 1 secuestro o castigo de °Hunter contra I.B. (va a Pira sin clausurar LuckyCharm). Si Burn the heaven lo destruye, clausura LuckyCharm.",
        "El león de felpa de la infancia regalado antes de la Cold Law.",
    ),
    COW(
        "Cow / «Gatita Mala»",
        SupportCategory.BORDERLINE,
        "Se acopla sobre cualquier Kittens activa: +800 PWR ante °Bull y °Little Mouse, y anula la atadura Cow de «Bull».",
        "Easter egg fronterizo de Era 4.0 conectado a la cadena de la leche.",
    ),
}

enum class MoldFamily(
    val code: String,
    val displayName: String,
    val shortName: String,
) {
    HUNTER("00", "°Hunter", "Hunter"),
    BULL("01", "°Bull", "Bull"),
    BEAR("02", "°Bear", "Bear"),
    TEDDY("03", "°Teddy Bear", "Teddy"),
    NEMEAN("04", "°Nemean Skin", "Nemean"),
    MOUSE("05", "°Little Mouse", "Mouse"),
    WOLF("06", "°Young Wolf", "Wolf"),
}

enum class Rarity(val label: String) {
    COMUN("Común"),
    ESCASO("Escaso"),
    ELITE("Élite"),
    LEGENDARIA("Legendaria"),
    MODIFICADOR("Modificador"),
}

enum class MoldId(
    val family: MoldFamily,
    val variantName: String,
    val shortLabel: String,
    val rarity: Rarity,
    val copies: Int,
    val pwr: Int,
    val baseDuration: Int, // 0 = permanente hasta reemplazo/derrota
    val eraOrigin: String,
    val ruleSummary: String,
) {
    HUNTER_COMUN(
        MoldFamily.HUNTER,
        "Común (A Plea for Shelter)",
        "Hunt C",
        Rarity.COMUN,
        3,
        7900,
        1,
        "A Plea for Shelter / The Dark Room",
        "Ante I.B. (sin Peluche Leo ni DCX Cortafuegos): secuestra la máscara en Jaula, quema 2 cartas del mazo a Pira, bloquea 2 turnos y reinicia. Ante Violet: secuestra sin quemar 2. Contador «1, 2, 3…».",
    ),
    HUNTER_LOCKED_DOOR(
        MoldFamily.HUNTER,
        "Locked Door",
        "Locked",
        Rarity.ELITE,
        1,
        8200,
        2,
        "My LIVE \"HOME\" Side B",
        "Al revelarse (incluso si pierde PWR), bloquea 2 turnos la evolución y retiene 1 carta aleatoria de la mano de J1. Huida Física: J1 paga 1 a Pira para romperlo (J2 roba 1).",
    ),
    HUNTER_CAPTIVITY(
        MoldFamily.HUNTER,
        "Captivity",
        "Captiv",
        Rarity.ELITE,
        1,
        8400,
        0,
        "Captivity (La Jaula)",
        "Secuestra a I.B., Violet o Dolly P1–P3 (contador «1, 2, 3…»). Paradoja Inversa: Panthera leo (Dolly/DCX) destruye Captivity y deja «Hambre intacta» (1 molde extra antes de ganar).",
    ),
    HUNTER_SHAKING_GLASS(
        MoldFamily.HUNTER,
        "shaking GLASS",
        "GLASS",
        Rarity.ELITE,
        1,
        8000,
        1,
        "shaking GLASS (Espejo/VHS)",
        "Inofensiva ante I.B. · Kitsune (Rostro Visible: empate neutro). Espejo Acústico (X*): ante DCX · Kitsune ignora PWR, la envía a Pira, voltea Chasis a Cara A (+1 colapso) y reinicia Paso 1.",
    ),
    BULL_MAS_AG(
        MoldFamily.BULL,
        "Mas/AG",
        "Mas/AG",
        Rarity.COMUN,
        2,
        8800,
        1,
        "Mas/AG",
        "Dura 1 turno activo y se descarta. Combustión pura: vence a I.B., Violet y Dolly (máx. 8600). Cae ante todo DCX (9100+).",
    ),
    BULL_TITULAR(
        MoldFamily.BULL,
        "«Bull»",
        "«Bull»",
        Rarity.ELITE,
        1,
        8900,
        1,
        "Bull (Larger than the Rule)",
        "Dura 1 turno. Ignora °Teddy Bear. Atadura Cow: si Kittens carece de soporte Cow, bloquea 1 turno el avance a Paso 3 (o impide jugar Kittens si pierde). Si derrota a Dolly, expone a I.B.",
    ),
    BULL_SAVAGE(
        MoldFamily.BULL,
        "Grrr grrr 2.0 (Savage)",
        "Savage",
        Rarity.ELITE,
        1,
        9200,
        1,
        "Grrr grrr 2.0 (rol del marido «toro»)",
        "Dura 1 turno. +[Daddy] llega a 9600; bajo Blood Cherry a 9700. «Llamada rechazada»: apaga 1 turno el robo de Violet. Supera a DCX · Doggy (9100). Distinto de Panthera leo de J1.",
    ),
    BEAR_TASTE_LIKE_BEAR(
        MoldFamily.BEAR,
        "Taste like bear",
        "Desh.",
        Rarity.ESCASO,
        2,
        9000,
        0,
        "Era Z expandida / Post-Z (Deshielo)",
        "Permanente. El Deshielo: anula a Violet (+robo) y Dolly (sin robo). Ante I.B.: empate protector (retrocede 1, sin Pira). Ante DCX: no se descarta por PWR; suma +1 Deshielo/turno (al 2.º colapsa Cara B a Cara A).",
    ),
    BEAR_EROMENOS(
        MoldFamily.BEAR,
        "Your Eromenos",
        "Erom.",
        Rarity.ELITE,
        1,
        9000,
        0,
        "Un cuento carmesí de Grecia",
        "Permanente hasta ser expulsado. Freeze the clock: congela todos los contadores, secuestros, Reclusión y Deshielo. Frena a I.B. y Violet; inerte ante Dolly y DCX (se descarta si pierde PWR).",
    ),
    BEAR_TASTE_LIKE_BEER(
        MoldFamily.BEAR,
        "Taste like beer",
        "T.Beer",
        Rarity.ESCASO,
        1,
        8900,
        2,
        "Polo de Grecia",
        "Dura 2 turnos. Impide voltear Chasis a Cara B y protege a I.B. de secuestros de °Hunter Común. Dilema: empate protector ante I.B. · Panthera leo (abre ventana de 2t hacia Victoria B LuckyCharm).",
    ),
    TEDDY_ERA_Z(
        MoldFamily.TEDDY,
        "Era Z / Lover sober",
        "Era Z",
        Rarity.COMUN,
        2,
        3400,
        2,
        "Lover sober / Teddy Bear",
        "Dura 2 turnos. Anhedonia: frena limpiamente a I.B. · Doggy (3000) por PWR real (sin Pira). Anulada bajo Blood Cherry.",
    ),
    TEDDY_CHUBBY(
        MoldFamily.TEDDY,
        "Chubby, I'm Fuzzy",
        "Chubby",
        Rarity.ESCASO,
        1,
        3900,
        2,
        "Chubby, I'm Fuzzy",
        "Dura 2 turnos. Guerra civil interna: si choca contra Violet, J1 debe transmutar a Dolly el próximo turno o enviar 1 carta a Pira.",
    ),
    TEDDY_GOLDEN_CAGE(
        MoldFamily.TEDDY,
        "Golden Cage",
        "Cage",
        Rarity.ELITE,
        1,
        4200,
        3,
        "Black Silk / Refugio dorado",
        "Dura 3 turnos (o hasta que entre °Bull o °Bear). Supera a I.B. · Kittens (4100), impide jugar Falso Cazador y bloquea subir a Dolly (salvo profanación de KITTY KITTY).",
    ),
    TEDDY_THE_KNIFE(
        MoldFamily.TEDDY,
        "The Knife",
        "Knife",
        Rarity.ELITE,
        1,
        3600,
        2,
        "The Knife (Era Z)",
        "Trampa reactiva: si ya se jugó al menos 1 °Bull o °Little Mouse, ignora PWR y destruye Violet/Dolly o Peluche Leo (si no está en mesa, envía I.B. al Descarte reciclable).",
    ),
    NEMEAN_SKIN(
        MoldFamily.NEMEAN,
        "Lock the Latch",
        "Nemean",
        Rarity.LEGENDARIA,
        1,
        10000,
        1,
        "Un cuento carmesí de Grecia (L2 P6)",
        "Santuario Mítico Híbrido: (1) En mano reduce 1t bloqueos propios. (2) Expulsa °Hunter propios. (3) Reclusión del Santuario (1 carta aleatoria de J1 boca arriba 2t; vuelve barajada al mazo). (4) X* ante DCX · Leo (+22). (5) Ucronía LuckyCharm ante I.B. · Leo. (6) Retorno Perpetuo al mazo de J2 (máx. 2 retornos).",
    ),
    MOUSE_MIAU(
        MoldFamily.MOUSE,
        "Miau Miau",
        "Miau",
        Rarity.COMUN,
        2,
        2800,
        1,
        "Miau Miau (Roommate)",
        "Carnada: si sobrevive 1 turno sin enfrentamiento, J2 roba 1. Si enfrenta cualquier Kittens: capturado al instante y avance gratis (130–155 BPM con Dolly/DCX).",
    ),
    MOUSE_KITTY(
        MoldFamily.MOUSE,
        "KITTY KITTY",
        "KITTY",
        Rarity.ESCASO,
        1,
        3200,
        1,
        "KITTY KITTY",
        "Vence a I.B. · Doggy (3000). Si Kittens lo captura: avance gratis + «Profanación del hogar» (anula Golden Cage o °Teddy Bear protector).",
    ),
    WOLF_BEFORE_SIX(
        MoldFamily.WOLF,
        "Before Six / In the Ocaso",
        "Before6",
        Rarity.ESCASO,
        2,
        6000,
        1,
        "Before Six (Toño, 20 años)",
        "Empate exacto con Violet · Doggy (6000). Activa slow the clock (máx. 1 carta/turno; contadores +1t). Bloquea °Hunter Común en su 1.er turno. Huye a mano ante coloso o DCX (máx. 1 vez por copia).",
    ),
    WOLF_TIE(
        MoldFamily.WOLF,
        "Tie in the mirror",
        "Tie",
        Rarity.ESCASO,
        1,
        6100,
        2,
        "Tie in the mirror",
        "Dura 2 turnos. Impide voltear Chasis a Cara B y bloquea shaking GLASS. Si Cara B ya está activa o entra un coloso, huye a mano (máx. 1 vez por copia).",
    ),
    WOLF_CALL_WAITING(
        MoldFamily.WOLF,
        "Call waiting (03:15 AM)",
        "Call",
        Rarity.ESCASO,
        1,
        6300,
        1,
        "Call waiting (Era 1.9)",
        "Supera Violet · Kittens (6200). Espera 1t (anulada por Blood Cherry): si J1 no responde, envía 2 cartas de mano a Pira y frena 1t. Huye ante coloso o DCX (máx. 1 vez por copia).",
    ),
    WOLF_BURN_THE_HEAVEN(
        MoldFamily.WOLF,
        "Burn the heaven",
        "Burn",
        Rarity.ELITE,
        1,
        7100,
        1,
        "Burn the heaven (La Pira)",
        "Catalizadora Élite (NO huye). Destruye I.B. · Panthera leo y Peluche Leo (a Pira), clausura LuckyCharm definitivamente, busca 1 °Hunter del mazo y desbloquea Dolly y Cara B (DCX).",
    ),
}

enum class ModifierId(
    val displayName: String,
    val pwrBonus: Int,
    val ruleSummary: String,
) {
    DADDY(
        "[Daddy]",
        400,
        "+400 PWR al molde adulto acoplado. Anula rebeldía de Doggy. En Savage alcanza 9600 PWR (vence a DCX · Kittens sin Cow).",
    ),
    SILVER_FOX(
        "[Silver Fox]",
        400,
        "+400 PWR defensivo y añade +1 turno de permanencia al molde acoplado (ej. °Bull dura 2 turnos).",
    ),
}

enum class AltarCardType { MASK, SUPPORT }
enum class ExternalCardType { MOLD, MODIFIER }

data class AltarCard(
    val uid: String,
    val type: AltarCardType,
    val avatar: Avatar? = null,
    val species: MaskSpecies? = null,
    val supportId: SupportId? = null,
    val basePwr: Int = 0,
    val label: String,
    val shortLabel: String,
    val ruleSummary: String,
    val isFaceDown: Boolean = false,
) {
    val isMask: Boolean get() = type == AltarCardType.MASK
    val isSupport: Boolean get() = type == AltarCardType.SUPPORT
    fun requiredStep(flatLadder: Boolean): Int =
        if (flatLadder) (species?.flatStep ?: 0) else (species?.v3Step ?: 0)
}

data class ExternalCard(
    val uid: String,
    val type: ExternalCardType,
    val moldId: MoldId? = null,
    val modifierId: ModifierId? = null,
    val basePwr: Int = 0,
    val label: String,
    val shortLabel: String,
    val rarity: Rarity,
    val ruleSummary: String,
    val fleeUsed: Boolean = false,
) {
    val isMold: Boolean get() = type == ExternalCardType.MOLD
    val isModifier: Boolean get() = type == ExternalCardType.MODIFIER
}

data class JailedMask(
    val card: AltarCard,
    val captorMold: MoldId,
    val turnsHeld: Int = 0,
)

data class ReclusionState(
    val card: AltarCard,
    val turnsRemaining: Int = 2,
)

enum class LadderMode(val label: String, val desc: String) {
    V3_OFFICIAL("Escalera v3.0", "Doggy → Kittens → Panthera leo → Sello Kitsune"),
    V1_FLAT("Escalera Plana v1.0", "Doggy → Kittens → Kitsune → Panthera leo"),
}

enum class GameFormat(val label: String, val subtitle: String, val j1Size: Int, val j2Size: Int) {
    ASYMMETRIC_V3("Asimétrico v3.0", "26 vs. 30 · Formato Oficial", 26, 30),
    PROTOTYPE_V1("Prototipo Rápido", "26 vs. 22 · Sin variantes J2", 26, 22),
    SINGLE_AVATAR("Desafío Avatar", "18 vs. 30 · 2×4 máscaras + 10 soportes", 18, 30),
    BLITZ_PURE("Relámpago Puro", "12 vs. 30 · 3×4 escalones", 12, 30),
}

enum class PlayMode(val label: String, val subtitle: String) {
    VS_AI_J1("Jugar como El Altar", "Tú vs. IA Mundo Externo"),
    VS_AI_J2("Jugar como Mundo Externo", "Tú vs. IA El Altar"),
    PASS_AND_PLAY("Duelo Local (2J)", "Pasa y juega en el mismo dispositivo"),
}

data class GameConfig(
    val playMode: PlayMode = PlayMode.VS_AI_J1,
    val format: GameFormat = GameFormat.ASYMMETRIC_V3,
    val ladderMode: LadderMode = LadderMode.V3_OFFICIAL,
    val pyreLimit: Int = 8, // 8 estándar, 10 Sello de la Pira (auto-ajustado en Avatar Único/Relámpago)
    val guaranteedDoggy: Boolean = true,
    val singleAvatarChoice: Avatar = Avatar.IB,
) {
    val effectivePyreLimit: Int
        get() = when (format) {
            GameFormat.BLITZ_PURE -> 6
            GameFormat.SINGLE_AVATAR -> when (singleAvatarChoice) {
                Avatar.IB -> 5
                Avatar.VIOLET -> 6
                Avatar.DOLLY -> 6
                Avatar.DCX -> 4
            }
            else -> pyreLimit
        }
}

enum class TurnPhase(val label: String) {
    ALTAR_ACTION("Fase 2 · El Altar (J1)"),
    EXTERNAL_CLASH("Fase 3 · Choque (J2)"),
    FIREWALL_PROMPT("Cortafuegos DCX"),
    RECLAMATION_CHOICE("Salvaguarda LuckyCharm"),
    GAME_OVER("Fin de la Partida"),
}

enum class TimeRegime(val label: String) {
    NONE("Reloj Normal"),
    SLOW("slow the clock"),
    FREEZE("freeze the clock"),
    BPM_130_155("130–155 BPM"),
}

enum class WinnerReason(val winner: Side, val title: String, val detail: String) {
    J1_VICTORIA_A(Side.J1_ALTAR, "Victoria A · Altar Completo", "Sostuviste los 4 peldaños del Altar sin ser interrumpido."),
    J1_VICTORIA_B(Side.J1_ALTAR, "Victoria B · Ucronía LuckyCharm", "I.B. · Panthera leo sostuvo el peluche bajo Cara A sin Burn the heaven."),
    J1_VICTORIA_C(Side.J1_ALTAR, "Victoria C · Resistencia", "El Mundo Externo agotó sus cartas y moldes activos."),
    J1_ROUND_12(Side.J1_ALTAR, "Desempate Ronda 12 · Gana El Altar", "Sostienes al menos Paso 2 con Pira y reinicios bajo el límite."),
    J2_COLD_LAW(Side.J2_EXTERNO, "Victoria 1 · Cold Law", "El Altar alcanzó el límite de cartas en la Pira/Quemado."),
    J2_THREE_RESETS(Side.J2_EXTERNO, "Victoria 1 · Triple Reinicio", "El Altar sufrió 3 reinicios completos desde Paso 2 o superior."),
    J2_NO_DOGGY(Side.J2_EXTERNO, "Victoria 2 · Muerte Súbita", "Todas las copias de Doggy quedaron inaccesibles al necesitar Paso 1."),
    J2_TRIPLE_CAPTURE(Side.J2_EXTERNO, "Victoria 2 · Captura Triple", "El Mundo Externo retuvo 3 o más máscaras simultáneamente en Jaula."),
    J2_DOUBLE_COLLAPSE(Side.J2_EXTERNO, "Victoria 3 · Doble Colapso", "El Cortafuegos DCX (Cara B) fue derrumbado forzadamente 2 veces."),
    J2_ROUND_12(Side.J2_EXTERNO, "Desempate Ronda 12 · Gana Mundo Externo", "El Altar no logró sostener el umbral seguro tras 12 rondas."),
}

data class ClashReport(
    val maskCard: AltarCard,
    val moldCard: ExternalCard,
    val modifierCard: ModifierId?,
    val maskEffectivePwr: Int,
    val moldEffectivePwr: Int,
    val badge: String,
    val headline: String,
    val detail: String,
    val outcome: ClashOutcome,
)

enum class ClashOutcome {
    MASK_WINS,
    MOLD_WINS,
    DRAW,
    AUTO_ANNIHILATE_MASK, // X*
    DESHIELO_NULLIFY, // Bear vs Violet/Dolly
    DESHIELO_PROTECT, // Bear vs I.B.
    LUCKY_CHARM_WIN, // I.B. Leo vs Nemean Skin
    WOLF_FLEES, // Escaso Young Wolf flees
    ROSTRO_VISIBLE, // I.B. Kitsune vs shaking GLASS
    TASTE_BEER_LUCKY_2T, // I.B. Leo vs Taste like beer
}

data class GameLogEntry(
    val round: Int,
    val tag: String,
    val message: String,
    val accent: Side? = null,
)

data class PendingFirewallPrompt(
    val attackingMold: ExternalCard,
    val targetMask: AltarCard,
    val firewallCardsInHand: List<AltarCard>,
    val penaltyDescription: String,
)

data class GameState(
    val config: GameConfig = GameConfig(),
    val round: Int = 1,
    val phase: TurnPhase = TurnPhase.ALTAR_ACTION,
    val isCaraB: Boolean = false, // false = Cara A (Pin Escolar), true = Cara B (Cortafuegos DCX)
    val forcedCollapses: Int = 0,
    val luckySafeguardUsed: Boolean = false,
    val burnTheHeavenResolved: Boolean = false,
    val tigerVariantActive: Boolean = false,
    val tigerJustDeployed: Boolean = false,
    val activeAtmosphere: SupportId? = null,
    val equippedModule: SupportId? = null,
    val moduleGloomCounter: Int = 0,
    val nextMaskFaceDown: Boolean = false,
    val cowAttachedOnKittens: Boolean = false,
    val pelucheLeoInPlay: Boolean = false,
    val pelucheLeoDestroyed: Boolean = false,
    val bullOrMousePlayedEver: Boolean = false,
    val violetDrawBlockedTurns: Int = 0,
    val cowBindTurns: Int = 0,
    val evolutionLockTurns: Int = 0,
    val hunterBlockTurns: Int = 0,
    val caraBLockTurns: Int = 0,
    val chubbyCivilWarPending: Boolean = false,
    val callWaitingTurns: Int = 0,
    val tasteBeerLuckyTurns: Int = 0,
    val hambreIntacta: Boolean = false,
    val bpmChainAvailable: Boolean = false,
    val thawCounters: Int = 0, // Deshielo 0..2
    val nemeanReturnsUsed: Int = 0, // Max 2
    val ladderResetsFromP2Plus: Int = 0,
    val pendingResetOnNextTurn: Boolean = false,
    val activeMask: AltarCard? = null,
    val currentStep: Int = 0, // 0 = empty, 1..4 = step held
    val activeMold: ExternalCard? = null,
    val activeMoldModifier: ModifierId? = null,
    val activeMoldTurnsLeft: Int = 0,
    val activeMoldSurvivedUnchallenged: Boolean = false,
    val j1Deck: List<AltarCard> = emptyList(),
    val j1Hand: List<AltarCard> = emptyList(),
    val j1Discard: List<AltarCard> = emptyList(),
    val j1Pyre: List<AltarCard> = emptyList(),
    val j1Jail: List<JailedMask> = emptyList(),
    val lockedDoorHeldCard: AltarCard? = null,
    val reclusion: ReclusionState? = null,
    val j2Deck: List<ExternalCard> = emptyList(),
    val j2Hand: List<ExternalCard> = emptyList(),
    val j2Discard: List<ExternalCard> = emptyList(),
    val j2PlayedCardThisTurn: Boolean = false,
    val j1PlayedCardThisTurn: Boolean = false,
    val j2PeekedCard: ExternalCard? = null,
    val lastClash: ClashReport? = null,
    val pendingFirewall: PendingFirewallPrompt? = null,
    val logs: List<GameLogEntry> = emptyList(),
    val winner: WinnerReason? = null,
    val statusBanner: String? = null,
    val awaitingFinalSurvival: Boolean = false,
    val stepBeforeResetNeeded: Boolean = false,
    val extraFinalMoldRequired: Boolean = false,
    val everTouchedTeddyOrHunter: Boolean = false,
    val everTouchedBullOrKnife: Boolean = false,
) {
    val activeTimeRegime: TimeRegime
        get() = when {
            activeMold?.moldId == MoldId.BEAR_EROMENOS -> TimeRegime.FREEZE
            bpmChainAvailable -> TimeRegime.BPM_130_155
            activeMold?.moldId == MoldId.WOLF_BEFORE_SIX -> TimeRegime.SLOW
            else -> TimeRegime.NONE
        }

    val isFrozen: Boolean get() = activeMold?.moldId == MoldId.BEAR_EROMENOS
    val isSlowClock: Boolean get() = activeMold?.moldId == MoldId.WOLF_BEFORE_SIX
}
