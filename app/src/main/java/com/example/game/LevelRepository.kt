package com.example.game

object LevelRepository {

    /**
     * Complete 25-Level Progression following user's exact specification:
     * - Levels 1 to 5: Small guns (Pistols), 1-3 enemies, box covers; Level 5 has a defensive box wall between player & enemy.
     * - Levels 6 to 10: Pistols + Mini Uzi, 2-4 enemies; Level 10 has an iron/TNT wall between player & enemy.
     * - Levels 11 to 15: Pistols (random colors) + Uzi + AK-47 (Classic, Burnt Orange, Green, Crimson).
     * - Levels 16 to 20: 1 Helicopter 🚁 (500 HP patrol) + Mini Uzi + Pistols + AK-47.
     * - Levels 21 to 25: 2 Helicopters 🚁 (500 HP each) + AK-47 + Uzi + SCAR-L Assault Rifles.
     */
    private fun normalCrate(id: Int, x: Float, y: Float) = GameBox(
        id = id,
        xRatio = x,
        yRatio = y,
        widthRatio = 0.085f,
        heightRatio = 0.165f,
        hp = 3,
        maxHp = 3,
        isExplosive = false,
        materialType = "normal_crate",
        maxHits = 3
    )

    private fun tntCrate(id: Int, x: Float, y: Float) = GameBox(
        id = id,
        xRatio = x,
        yRatio = y,
        widthRatio = 0.085f,
        heightRatio = 0.165f,
        hp = 2,
        maxHp = 2,
        isExplosive = true,
        materialType = "tnt_crate",
        maxHits = 2
    )

    private fun creeperCrate(id: Int, x: Float, y: Float) = GameBox(
        id = id,
        xRatio = x,
        yRatio = y,
        widthRatio = 0.085f,
        heightRatio = 0.165f,
        hp = 2,
        maxHp = 2,
        isExplosive = true,
        materialType = "creeper_crate",
        maxHits = 2
    )

    fun getLevel(levelNumber: Int): LevelConfig {
        val lvl = levelNumber.coerceIn(1, 25)

        return when (lvl) {
            // =========================================================================
            // STAGE 1: LEVELS 1 TO 5 (PISTOLS & EARLY COMBAT)
            // =========================================================================
            1 -> LevelConfig(
                levelNumber = 1,
                title = "LEVEL 1: TARGET RANGE",
                subtitle = "Take out the scout! Shoot Normal Crates (3 hits), TNT (2 hits) & Creeper Crates!",
                boxes = listOf(
                    normalCrate(1, 0.46f, 0.36f),
                    tntCrate(2, 0.56f, 0.50f),
                    creeperCrate(3, 0.46f, 0.68f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 101, isPlayer = false, xRatio = 0.78f, yRatio = 0.50f, angleDegree = 180f, hp = 90, maxHp = 90, gunType = GunType.PISTOL_DESERT, name = "SCOUT PISTOL")
                )
            )

            2 -> LevelConfig(
                levelNumber = 2,
                title = "LEVEL 2: TWIN SENTRIES",
                subtitle = "Two enemies with Cobalt & Desert Pistols + TNT & Creeper Crates!",
                boxes = listOf(
                    normalCrate(1, 0.44f, 0.34f),
                    creeperCrate(2, 0.44f, 0.68f),
                    tntCrate(3, 0.58f, 0.52f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 102, isPlayer = false, xRatio = 0.78f, yRatio = 0.38f, angleDegree = 180f, hp = 100, maxHp = 100, gunType = GunType.PISTOL_BLUE, name = "COBALT SENTRY"),
                    GameEntity(id = 103, isPlayer = false, xRatio = 0.82f, yRatio = 0.68f, angleDegree = 180f, hp = 100, maxHp = 100, gunType = GunType.PISTOL_DESERT, name = "DESERT SENTRY")
                )
            )

            3 -> LevelConfig(
                levelNumber = 3,
                title = "LEVEL 3: CRIMSON FLANK",
                subtitle = "Crimson Tactical Pistol + Chrome Enforcer with Creeper & Normal Crates!",
                boxes = listOf(
                    creeperCrate(1, 0.42f, 0.30f),
                    normalCrate(2, 0.56f, 0.50f),
                    creeperCrate(3, 0.42f, 0.72f),
                    tntCrate(4, 0.64f, 0.36f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 104, isPlayer = false, xRatio = 0.76f, yRatio = 0.32f, angleDegree = 180f, hp = 110, maxHp = 110, gunType = GunType.PISTOL_RED, name = "CRIMSON PISTOL"),
                    GameEntity(id = 105, isPlayer = false, xRatio = 0.84f, yRatio = 0.70f, angleDegree = 180f, hp = 110, maxHp = 110, gunType = GunType.PISTOL_CHROME, name = "CHROME ENFORCER")
                )
            )

            4 -> LevelConfig(
                levelNumber = 4,
                title = "LEVEL 4: TRIAD GUARDS",
                subtitle = "Trio of Spec-Ops pistol guards guarding TNT chain-reaction storage!",
                boxes = listOf(
                    normalCrate(1, 0.38f, 0.38f),
                    normalCrate(2, 0.38f, 0.64f),
                    tntCrate(3, 0.56f, 0.44f),
                    tntCrate(4, 0.56f, 0.62f),
                    creeperCrate(5, 0.66f, 0.52f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 106, isPlayer = false, xRatio = 0.76f, yRatio = 0.32f, angleDegree = 180f, hp = 115, maxHp = 115, gunType = GunType.PISTOL_DESERT, name = "GUARD ALPHA"),
                    GameEntity(id = 107, isPlayer = false, xRatio = 0.84f, yRatio = 0.52f, angleDegree = 180f, hp = 120, maxHp = 120, gunType = GunType.PISTOL_RED, name = "GUARD BRAVO"),
                    GameEntity(id = 108, isPlayer = false, xRatio = 0.78f, yRatio = 0.74f, angleDegree = 180f, hp = 115, maxHp = 115, gunType = GunType.PISTOL_CHROME, name = "GUARD CHARLIE")
                )
            )

            5 -> LevelConfig(
                levelNumber = 5,
                title = "LEVEL 5: THE DEFENSIVE WALL",
                subtitle = "Complete barricade wall between you and the enemy pistol squad!",
                // Wall dividing player and enemies from top to bottom
                boxes = listOf(
                    normalCrate(1, 0.46f, 0.22f),
                    creeperCrate(2, 0.46f, 0.40f),
                    tntCrate(3, 0.46f, 0.58f),
                    normalCrate(4, 0.46f, 0.76f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 109, isPlayer = false, xRatio = 0.74f, yRatio = 0.30f, angleDegree = 180f, hp = 125, maxHp = 125, gunType = GunType.PISTOL_RED, name = "ELITE CRIMSON"),
                    GameEntity(id = 110, isPlayer = false, xRatio = 0.82f, yRatio = 0.52f, angleDegree = 180f, hp = 130, maxHp = 130, gunType = GunType.PISTOL_BLUE, name = "ELITE COBALT"),
                    GameEntity(id = 111, isPlayer = false, xRatio = 0.76f, yRatio = 0.72f, angleDegree = 180f, hp = 125, maxHp = 125, gunType = GunType.PISTOL_CHROME, name = "ELITE CHROME")
                )
            )

            // =========================================================================
            // STAGE 2: LEVELS 6 TO 10 (PISTOLS + MINI UZI)
            // =========================================================================
            6 -> LevelConfig(
                levelNumber = 6,
                title = "LEVEL 6: UZI AMBUSH",
                subtitle = "Rapid-fire Mini Uzi enters the battlefield alongside pistols!",
                boxes = listOf(
                    normalCrate(1, 0.40f, 0.34f),
                    normalCrate(2, 0.40f, 0.66f),
                    creeperCrate(3, 0.56f, 0.42f),
                    tntCrate(4, 0.56f, 0.60f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 112, isPlayer = false, xRatio = 0.76f, yRatio = 0.32f, angleDegree = 180f, hp = 120, maxHp = 120, gunType = GunType.PISTOL_DESERT, name = "PISTOL SCOUT"),
                    GameEntity(id = 113, isPlayer = false, xRatio = 0.84f, yRatio = 0.50f, angleDegree = 180f, hp = 145, maxHp = 145, gunType = GunType.UZI_GREEN, name = "TACTICAL MINI UZI"),
                    GameEntity(id = 114, isPlayer = false, xRatio = 0.78f, yRatio = 0.72f, angleDegree = 180f, hp = 120, maxHp = 120, gunType = GunType.PISTOL_BLUE, name = "PISTOL GUARD")
                )
            )

            7 -> LevelConfig(
                levelNumber = 7,
                title = "LEVEL 7: CROSSFIRE ALLEY",
                subtitle = "Crimson Mini Uzi + dual pistols with TNT & Creeper choke points!",
                boxes = listOf(
                    creeperCrate(1, 0.36f, 0.32f),
                    tntCrate(2, 0.52f, 0.40f),
                    tntCrate(3, 0.52f, 0.60f),
                    normalCrate(4, 0.36f, 0.70f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 115, isPlayer = false, xRatio = 0.78f, yRatio = 0.30f, angleDegree = 180f, hp = 130, maxHp = 130, gunType = GunType.PISTOL_RED, name = "CRIMSON PISTOL"),
                    GameEntity(id = 116, isPlayer = false, xRatio = 0.84f, yRatio = 0.52f, angleDegree = 180f, hp = 155, maxHp = 155, gunType = GunType.UZI_DARKRED, name = "CRIMSON MINI UZI"),
                    GameEntity(id = 117, isPlayer = false, xRatio = 0.78f, yRatio = 0.74f, angleDegree = 180f, hp = 130, maxHp = 130, gunType = GunType.PISTOL_CHROME, name = "CHROME PISTOL")
                )
            )

            8 -> LevelConfig(
                levelNumber = 8,
                title = "LEVEL 8: DUAL SMG SQUAD",
                subtitle = "Two rapid Mini Uzis + heavy pistol cover team!",
                boxes = listOf(
                    normalCrate(1, 0.44f, 0.28f),
                    creeperCrate(2, 0.44f, 0.50f),
                    normalCrate(3, 0.44f, 0.72f),
                    tntCrate(4, 0.62f, 0.40f),
                    tntCrate(5, 0.62f, 0.60f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 118, isPlayer = false, xRatio = 0.76f, yRatio = 0.28f, angleDegree = 180f, hp = 150, maxHp = 150, gunType = GunType.UZI_GREEN, name = "GREEN MINI UZI"),
                    GameEntity(id = 119, isPlayer = false, xRatio = 0.84f, yRatio = 0.50f, angleDegree = 180f, hp = 140, maxHp = 140, gunType = GunType.PISTOL_DESERT, name = "DESERT COMMANDER"),
                    GameEntity(id = 120, isPlayer = false, xRatio = 0.78f, yRatio = 0.72f, angleDegree = 180f, hp = 150, maxHp = 150, gunType = GunType.UZI_DARKRED, name = "CRIMSON MINI UZI")
                )
            )

            9 -> LevelConfig(
                levelNumber = 9,
                title = "LEVEL 9: SOLAR FLARE SQUADRON",
                subtitle = "High-velocity Solar Flare Uzi + Crimson SMG + Dual Pistols!",
                boxes = listOf(
                    normalCrate(1, 0.38f, 0.26f),
                    tntCrate(2, 0.54f, 0.36f),
                    creeperCrate(3, 0.38f, 0.60f),
                    tntCrate(4, 0.54f, 0.70f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 121, isPlayer = false, xRatio = 0.76f, yRatio = 0.26f, angleDegree = 180f, hp = 140, maxHp = 140, gunType = GunType.PISTOL_RED, name = "CRIMSON PISTOL"),
                    GameEntity(id = 122, isPlayer = false, xRatio = 0.84f, yRatio = 0.42f, angleDegree = 180f, hp = 160, maxHp = 160, gunType = GunType.UZI_ORANGE, name = "SOLAR FLARE UZI"),
                    GameEntity(id = 123, isPlayer = false, xRatio = 0.76f, yRatio = 0.58f, angleDegree = 180f, hp = 155, maxHp = 155, gunType = GunType.UZI_DARKRED, name = "SHADOW UZI"),
                    GameEntity(id = 124, isPlayer = false, xRatio = 0.84f, yRatio = 0.76f, angleDegree = 180f, hp = 140, maxHp = 140, gunType = GunType.PISTOL_CHROME, name = "CHROME PISTOL")
                )
            )

            10 -> LevelConfig(
                levelNumber = 10,
                title = "LEVEL 10: FORTRESS WALL OF CRATES",
                subtitle = "Solid wall of Normal, Creeper & TNT crates separating you from the SMG bunker!",
                boxes = listOf(
                    normalCrate(1, 0.46f, 0.20f),
                    tntCrate(2, 0.46f, 0.36f),
                    creeperCrate(3, 0.46f, 0.50f),
                    tntCrate(4, 0.46f, 0.66f),
                    normalCrate(5, 0.46f, 0.82f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 125, isPlayer = false, xRatio = 0.74f, yRatio = 0.28f, angleDegree = 180f, hp = 165, maxHp = 165, gunType = GunType.UZI_GREEN, name = "BUNKER UZI 1"),
                    GameEntity(id = 126, isPlayer = false, xRatio = 0.84f, yRatio = 0.44f, angleDegree = 180f, hp = 145, maxHp = 145, gunType = GunType.PISTOL_RED, name = "BUNKER PISTOL 1"),
                    GameEntity(id = 127, isPlayer = false, xRatio = 0.74f, yRatio = 0.60f, angleDegree = 180f, hp = 170, maxHp = 170, gunType = GunType.UZI_ORANGE, name = "BUNKER UZI 2"),
                    GameEntity(id = 128, isPlayer = false, xRatio = 0.84f, yRatio = 0.76f, angleDegree = 180f, hp = 145, maxHp = 145, gunType = GunType.PISTOL_DESERT, name = "BUNKER PISTOL 2")
                )
            )

            // =========================================================================
            // STAGE 3: LEVELS 11 TO 15 (PISTOLS + UZI + AK-47 RIFLE)
            // =========================================================================
            11 -> LevelConfig(
                levelNumber = 11,
                title = "LEVEL 11: AK-47 BREACH",
                subtitle = "The fearsome Dushman AK-47 enters battle alongside Uzi & Pistols!",
                boxes = listOf(
                    normalCrate(1, 0.42f, 0.34f),
                    creeperCrate(2, 0.58f, 0.50f),
                    tntCrate(3, 0.42f, 0.68f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 129, isPlayer = false, xRatio = 0.78f, yRatio = 0.32f, angleDegree = 180f, hp = 140, maxHp = 140, gunType = GunType.PISTOL_BLUE, name = "PISTOL SUPPORT"),
                    GameEntity(id = 130, isPlayer = false, xRatio = 0.84f, yRatio = 0.50f, angleDegree = 180f, hp = 180, maxHp = 180, gunType = GunType.AK47_DEFAULT, name = "DUSHMAN AK-47 WOOD"),
                    GameEntity(id = 131, isPlayer = false, xRatio = 0.76f, yRatio = 0.72f, angleDegree = 180f, hp = 150, maxHp = 150, gunType = GunType.UZI_GREEN, name = "TACTICAL UZI")
                )
            )

            12 -> LevelConfig(
                levelNumber = 12,
                title = "LEVEL 12: BURNT ORANGE OUTPOST",
                subtitle = "Heavy Burnt Orange AK-47 + Crimson Uzi + 2 Color Pistols!",
                boxes = listOf(
                    creeperCrate(1, 0.38f, 0.30f),
                    tntCrate(2, 0.52f, 0.42f),
                    normalCrate(3, 0.38f, 0.68f),
                    tntCrate(4, 0.52f, 0.58f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 132, isPlayer = false, xRatio = 0.76f, yRatio = 0.26f, angleDegree = 180f, hp = 140, maxHp = 140, gunType = GunType.PISTOL_DESERT, name = "DESERT PISTOL"),
                    GameEntity(id = 133, isPlayer = false, xRatio = 0.84f, yRatio = 0.42f, angleDegree = 180f, hp = 190, maxHp = 190, gunType = GunType.AK47_BURNT_ORANGE, name = "BURNT ORANGE AK-47"),
                    GameEntity(id = 134, isPlayer = false, xRatio = 0.76f, yRatio = 0.58f, angleDegree = 180f, hp = 160, maxHp = 160, gunType = GunType.UZI_DARKRED, name = "CRIMSON UZI"),
                    GameEntity(id = 135, isPlayer = false, xRatio = 0.84f, yRatio = 0.76f, angleDegree = 180f, hp = 140, maxHp = 140, gunType = GunType.PISTOL_RED, name = "CRIMSON PISTOL")
                )
            )

            13 -> LevelConfig(
                levelNumber = 13,
                title = "LEVEL 13: SPEC-OPS GARRISON",
                subtitle = "Tactical Green AK-47 + Dual Uzis + Spec-Ops Chrome Pistol!",
                boxes = listOf(
                    normalCrate(1, 0.44f, 0.26f),
                    creeperCrate(2, 0.44f, 0.48f),
                    normalCrate(3, 0.44f, 0.72f),
                    tntCrate(4, 0.60f, 0.36f),
                    tntCrate(5, 0.60f, 0.64f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 136, isPlayer = false, xRatio = 0.76f, yRatio = 0.28f, angleDegree = 180f, hp = 160, maxHp = 160, gunType = GunType.UZI_GREEN, name = "GREEN UZI"),
                    GameEntity(id = 137, isPlayer = false, xRatio = 0.84f, yRatio = 0.44f, angleDegree = 180f, hp = 205, maxHp = 205, gunType = GunType.AK47_DARK_GREEN, name = "TACTICAL GREEN AK"),
                    GameEntity(id = 138, isPlayer = false, xRatio = 0.76f, yRatio = 0.62f, angleDegree = 180f, hp = 165, maxHp = 165, gunType = GunType.UZI_ORANGE, name = "SOLAR FLARE UZI"),
                    GameEntity(id = 139, isPlayer = false, xRatio = 0.84f, yRatio = 0.78f, angleDegree = 180f, hp = 145, maxHp = 145, gunType = GunType.PISTOL_CHROME, name = "CHROME PISTOL")
                )
            )

            14 -> LevelConfig(
                levelNumber = 14,
                title = "LEVEL 14: CRIMSON SHADOW FORT",
                subtitle = "Dual AK-47 rifles (Crimson & Burnt Orange) + Uzi + Pistols!",
                boxes = listOf(
                    creeperCrate(1, 0.38f, 0.32f),
                    tntCrate(2, 0.54f, 0.32f),
                    creeperCrate(3, 0.38f, 0.68f),
                    tntCrate(4, 0.54f, 0.68f),
                    normalCrate(5, 0.46f, 0.50f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 140, isPlayer = false, xRatio = 0.76f, yRatio = 0.26f, angleDegree = 180f, hp = 210, maxHp = 210, gunType = GunType.AK47_DARK_RED, name = "CRIMSON AK-47"),
                    GameEntity(id = 141, isPlayer = false, xRatio = 0.84f, yRatio = 0.42f, angleDegree = 180f, hp = 165, maxHp = 165, gunType = GunType.UZI_DARKRED, name = "CRIMSON UZI"),
                    GameEntity(id = 142, isPlayer = false, xRatio = 0.76f, yRatio = 0.58f, angleDegree = 180f, hp = 200, maxHp = 200, gunType = GunType.AK47_BURNT_ORANGE, name = "BURNT ORANGE AK"),
                    GameEntity(id = 143, isPlayer = false, xRatio = 0.84f, yRatio = 0.74f, angleDegree = 180f, hp = 145, maxHp = 145, gunType = GunType.PISTOL_BLUE, name = "COBALT PISTOL")
                )
            )

            15 -> LevelConfig(
                levelNumber = 15,
                title = "LEVEL 15: THE GREAT TRENCH BARRICADE",
                subtitle = "Full cross-map barricade wall! Heavy AK-47s, Uzis & Pistols behind cover!",
                boxes = listOf(
                    normalCrate(1, 0.46f, 0.18f),
                    tntCrate(2, 0.46f, 0.34f),
                    creeperCrate(3, 0.46f, 0.50f),
                    tntCrate(4, 0.46f, 0.66f),
                    normalCrate(5, 0.46f, 0.82f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 144, isPlayer = false, xRatio = 0.74f, yRatio = 0.24f, angleDegree = 180f, hp = 220, maxHp = 220, gunType = GunType.AK47_DARK_RED, name = "ELITE CRIMSON AK"),
                    GameEntity(id = 145, isPlayer = false, xRatio = 0.84f, yRatio = 0.40f, angleDegree = 180f, hp = 175, maxHp = 175, gunType = GunType.UZI_ORANGE, name = "ELITE UZI 1"),
                    GameEntity(id = 146, isPlayer = false, xRatio = 0.74f, yRatio = 0.56f, angleDegree = 180f, hp = 215, maxHp = 215, gunType = GunType.AK47_DARK_GREEN, name = "ELITE GREEN AK"),
                    GameEntity(id = 147, isPlayer = false, xRatio = 0.84f, yRatio = 0.72f, angleDegree = 180f, hp = 170, maxHp = 170, gunType = GunType.UZI_DARKRED, name = "ELITE UZI 2"),
                    GameEntity(id = 148, isPlayer = false, xRatio = 0.78f, yRatio = 0.86f, angleDegree = 180f, hp = 150, maxHp = 150, gunType = GunType.PISTOL_RED, name = "ELITE PISTOL")
                )
            )

            // =========================================================================
            // STAGE 4: LEVELS 16 TO 20 (AIR THREAT: 1 HELICOPTER 🚁 + UZI + PISTOLS + AK)
            // =========================================================================
            16 -> LevelConfig(
                levelNumber = 16,
                title = "LEVEL 16: AIR SUPPORT INCOMING",
                subtitle = "500 HP Cyber Phantom Helicopter patrols above ground squad!",
                boxes = listOf(
                    normalCrate(1, 0.44f, 0.40f),
                    creeperCrate(2, 0.44f, 0.68f),
                    tntCrate(3, 0.60f, 0.54f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 901, isPlayer = false, xRatio = 0.85f, yRatio = 0.14f, angleDegree = 180f, hp = 500, maxHp = 500, gunType = GunType.HELI_CYBER_PHANTOM, name = "CYBER CHOPPER 🚁"),
                    GameEntity(id = 149, isPlayer = false, xRatio = 0.78f, yRatio = 0.42f, angleDegree = 180f, hp = 180, maxHp = 180, gunType = GunType.AK47_DEFAULT, name = "GROUND AK-47"),
                    GameEntity(id = 150, isPlayer = false, xRatio = 0.84f, yRatio = 0.62f, angleDegree = 180f, hp = 160, maxHp = 160, gunType = GunType.UZI_GREEN, name = "GROUND UZI"),
                    GameEntity(id = 151, isPlayer = false, xRatio = 0.76f, yRatio = 0.78f, angleDegree = 180f, hp = 140, maxHp = 140, gunType = GunType.PISTOL_DESERT, name = "GROUND PISTOL")
                )
            )

            17 -> LevelConfig(
                levelNumber = 17,
                title = "LEVEL 17: INFERNO CHOPPER SIEGE",
                subtitle = "500 HP Inferno Reaper Chopper raining fire with dual Uzis & AK-47!",
                boxes = listOf(
                    creeperCrate(1, 0.38f, 0.36f),
                    tntCrate(2, 0.54f, 0.44f),
                    normalCrate(3, 0.38f, 0.68f),
                    tntCrate(4, 0.54f, 0.64f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 902, isPlayer = false, xRatio = 0.85f, yRatio = 0.14f, angleDegree = 180f, hp = 500, maxHp = 500, gunType = GunType.HELI_INFERNO_REAPER, name = "INFERNO CHOPPER 🚁"),
                    GameEntity(id = 152, isPlayer = false, xRatio = 0.78f, yRatio = 0.38f, angleDegree = 180f, hp = 210, maxHp = 210, gunType = GunType.AK47_BURNT_ORANGE, name = "ORANGE AK-47"),
                    GameEntity(id = 153, isPlayer = false, xRatio = 0.84f, yRatio = 0.58f, angleDegree = 180f, hp = 170, maxHp = 170, gunType = GunType.UZI_DARKRED, name = "CRIMSON UZI"),
                    GameEntity(id = 154, isPlayer = false, xRatio = 0.76f, yRatio = 0.76f, angleDegree = 180f, hp = 165, maxHp = 165, gunType = GunType.UZI_GREEN, name = "TACTICAL UZI")
                )
            )

            18 -> LevelConfig(
                levelNumber = 18,
                title = "LEVEL 18: TOXIC MAMBA SKY PATROL",
                subtitle = "500 HP Toxic Mamba Chopper + Dual AK-47s + Uzi + Chrome Pistol!",
                boxes = listOf(
                    normalCrate(1, 0.44f, 0.34f),
                    creeperCrate(2, 0.44f, 0.56f),
                    tntCrate(3, 0.44f, 0.76f),
                    tntCrate(4, 0.60f, 0.46f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 903, isPlayer = false, xRatio = 0.85f, yRatio = 0.14f, angleDegree = 180f, hp = 500, maxHp = 500, gunType = GunType.HELI_TOXIC_MAMBA, name = "TOXIC CHOPPER 🚁"),
                    GameEntity(id = 155, isPlayer = false, xRatio = 0.78f, yRatio = 0.36f, angleDegree = 180f, hp = 215, maxHp = 215, gunType = GunType.AK47_DARK_GREEN, name = "GREEN AK-47"),
                    GameEntity(id = 156, isPlayer = false, xRatio = 0.84f, yRatio = 0.54f, angleDegree = 180f, hp = 220, maxHp = 220, gunType = GunType.AK47_DARK_RED, name = "CRIMSON AK-47"),
                    GameEntity(id = 157, isPlayer = false, xRatio = 0.76f, yRatio = 0.70f, angleDegree = 180f, hp = 175, maxHp = 175, gunType = GunType.UZI_ORANGE, name = "SOLAR UZI"),
                    GameEntity(id = 158, isPlayer = false, xRatio = 0.84f, yRatio = 0.84f, angleDegree = 180f, hp = 150, maxHp = 150, gunType = GunType.PISTOL_CHROME, name = "CHROME PISTOL")
                )
            )

            19 -> LevelConfig(
                levelNumber = 19,
                title = "LEVEL 19: ROYAL AURUM CITADEL",
                subtitle = "500 HP Royal Aurum Chopper + 2 AKs + Uzi + Dual Pistols!",
                boxes = listOf(
                    creeperCrate(1, 0.38f, 0.32f),
                    tntCrate(2, 0.54f, 0.40f),
                    normalCrate(3, 0.38f, 0.68f),
                    tntCrate(4, 0.54f, 0.60f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 904, isPlayer = false, xRatio = 0.85f, yRatio = 0.14f, angleDegree = 180f, hp = 500, maxHp = 500, gunType = GunType.HELI_ROYAL_AURUM, name = "ROYAL AURUM 🚁"),
                    GameEntity(id = 159, isPlayer = false, xRatio = 0.76f, yRatio = 0.34f, angleDegree = 180f, hp = 225, maxHp = 225, gunType = GunType.AK47_DARK_RED, name = "ROYAL GUARD AK"),
                    GameEntity(id = 160, isPlayer = false, xRatio = 0.84f, yRatio = 0.50f, angleDegree = 180f, hp = 180, maxHp = 180, gunType = GunType.UZI_ORANGE, name = "ROYAL UZI"),
                    GameEntity(id = 161, isPlayer = false, xRatio = 0.76f, yRatio = 0.66f, angleDegree = 180f, hp = 210, maxHp = 210, gunType = GunType.AK47_BURNT_ORANGE, name = "ORANGE AK"),
                    GameEntity(id = 162, isPlayer = false, xRatio = 0.84f, yRatio = 0.82f, angleDegree = 180f, hp = 155, maxHp = 155, gunType = GunType.PISTOL_RED, name = "CRIMSON PISTOL")
                )
            )

            20 -> LevelConfig(
                levelNumber = 20,
                title = "LEVEL 20: THE ARCTIC FORTRESS WALL",
                subtitle = "Complete barrier wall between player and base with 500 HP Arctic Chopper!",
                boxes = listOf(
                    normalCrate(1, 0.46f, 0.20f),
                    tntCrate(2, 0.46f, 0.36f),
                    creeperCrate(3, 0.46f, 0.50f),
                    tntCrate(4, 0.46f, 0.66f),
                    normalCrate(5, 0.46f, 0.82f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 905, isPlayer = false, xRatio = 0.85f, yRatio = 0.14f, angleDegree = 180f, hp = 500, maxHp = 500, gunType = GunType.HELI_ARCTIC_FROST, name = "ARCTIC FROST 🚁"),
                    GameEntity(id = 163, isPlayer = false, xRatio = 0.74f, yRatio = 0.28f, angleDegree = 180f, hp = 230, maxHp = 230, gunType = GunType.AK47_DARK_RED, name = "ARCTIC AK 1"),
                    GameEntity(id = 164, isPlayer = false, xRatio = 0.84f, yRatio = 0.46f, angleDegree = 180f, hp = 185, maxHp = 185, gunType = GunType.UZI_DARKRED, name = "ARCTIC UZI 1"),
                    GameEntity(id = 165, isPlayer = false, xRatio = 0.74f, yRatio = 0.64f, angleDegree = 180f, hp = 225, maxHp = 225, gunType = GunType.AK47_DARK_GREEN, name = "ARCTIC AK 2"),
                    GameEntity(id = 166, isPlayer = false, xRatio = 0.84f, yRatio = 0.80f, angleDegree = 180f, hp = 160, maxHp = 160, gunType = GunType.PISTOL_CHROME, name = "ARCTIC PISTOL")
                )
            )

            // =========================================================================
            // STAGE 5: LEVELS 21 TO 25 (APEX WAR: 2 HELICOPTERS 🚁 + SCAR + AK + UZI)
            // =========================================================================
            21 -> LevelConfig(
                levelNumber = 21,
                title = "LEVEL 21: DUAL CHOPPER AIR SUPERIORITY",
                subtitle = "TWO 500 HP Helicopters in sky! SCAR-L Rifle & AK-47 on ground!",
                boxes = listOf(
                    normalCrate(1, 0.40f, 0.38f),
                    tntCrate(2, 0.56f, 0.50f),
                    creeperCrate(3, 0.40f, 0.68f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 906, isPlayer = false, xRatio = 0.85f, yRatio = 0.12f, angleDegree = 180f, hp = 500, maxHp = 500, gunType = GunType.HELI_CYBER_PHANTOM, name = "CYBER CHOPPER 1 🚁"),
                    GameEntity(id = 907, isPlayer = false, xRatio = 0.20f, yRatio = 0.22f, angleDegree = 0f, hp = 500, maxHp = 500, gunType = GunType.HELI_INFERNO_REAPER, name = "INFERNO CHOPPER 2 🚁"),
                    GameEntity(id = 167, isPlayer = false, xRatio = 0.78f, yRatio = 0.42f, angleDegree = 180f, hp = 240, maxHp = 240, gunType = GunType.SCAR_DARKGREEN, name = "SCAR-L RIFLE"),
                    GameEntity(id = 168, isPlayer = false, xRatio = 0.84f, yRatio = 0.62f, angleDegree = 180f, hp = 220, maxHp = 220, gunType = GunType.AK47_DARK_RED, name = "CRIMSON AK-47"),
                    GameEntity(id = 169, isPlayer = false, xRatio = 0.76f, yRatio = 0.78f, angleDegree = 180f, hp = 180, maxHp = 180, gunType = GunType.UZI_ORANGE, name = "HEAVY UZI")
                )
            )

            22 -> LevelConfig(
                levelNumber = 22,
                title = "LEVEL 22: HELLFIRE CORRIDOR",
                subtitle = "2 Helicopters (Toxic + Royal 🚁) + SCAR-L + Dual AK-47s!",
                boxes = listOf(
                    creeperCrate(1, 0.38f, 0.32f),
                    tntCrate(2, 0.54f, 0.40f),
                    normalCrate(3, 0.38f, 0.68f),
                    tntCrate(4, 0.54f, 0.60f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 908, isPlayer = false, xRatio = 0.85f, yRatio = 0.12f, angleDegree = 180f, hp = 500, maxHp = 500, gunType = GunType.HELI_TOXIC_MAMBA, name = "TOXIC CHOPPER 1 🚁"),
                    GameEntity(id = 909, isPlayer = false, xRatio = 0.20f, yRatio = 0.22f, angleDegree = 0f, hp = 500, maxHp = 500, gunType = GunType.HELI_ROYAL_AURUM, name = "ROYAL CHOPPER 2 🚁"),
                    GameEntity(id = 170, isPlayer = false, xRatio = 0.78f, yRatio = 0.38f, angleDegree = 180f, hp = 250, maxHp = 250, gunType = GunType.SCAR_DARKRED, name = "CRIMSON SCAR-L"),
                    GameEntity(id = 171, isPlayer = false, xRatio = 0.84f, yRatio = 0.56f, angleDegree = 180f, hp = 230, maxHp = 230, gunType = GunType.AK47_DARK_RED, name = "ELITE RED AK"),
                    GameEntity(id = 172, isPlayer = false, xRatio = 0.76f, yRatio = 0.74f, angleDegree = 180f, hp = 190, maxHp = 190, gunType = GunType.UZI_DARKRED, name = "CRIMSON UZI")
                )
            )

            23 -> LevelConfig(
                levelNumber = 23,
                title = "LEVEL 23: PLASMA VOID SQUAD",
                subtitle = "2 Helicopters (Plasma + Arctic 🚁) + Dual SCAR-L + Dual AK-47s!",
                boxes = listOf(
                    normalCrate(1, 0.44f, 0.28f),
                    tntCrate(2, 0.44f, 0.50f),
                    creeperCrate(3, 0.44f, 0.72f),
                    tntCrate(4, 0.60f, 0.38f),
                    tntCrate(5, 0.60f, 0.64f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 910, isPlayer = false, xRatio = 0.85f, yRatio = 0.12f, angleDegree = 180f, hp = 500, maxHp = 500, gunType = GunType.HELI_PLASMA_VIOLET, name = "PLASMA CHOPPER 1 🚁"),
                    GameEntity(id = 911, isPlayer = false, xRatio = 0.20f, yRatio = 0.22f, angleDegree = 0f, hp = 500, maxHp = 500, gunType = GunType.HELI_ARCTIC_FROST, name = "ARCTIC CHOPPER 2 🚁"),
                    GameEntity(id = 173, isPlayer = false, xRatio = 0.76f, yRatio = 0.36f, angleDegree = 180f, hp = 260, maxHp = 260, gunType = GunType.SCAR_ORANGE, name = "SOLAR SCAR-L"),
                    GameEntity(id = 174, isPlayer = false, xRatio = 0.84f, yRatio = 0.52f, angleDegree = 180f, hp = 240, maxHp = 240, gunType = GunType.AK47_DARK_GREEN, name = "SPEC-OPS AK"),
                    GameEntity(id = 175, isPlayer = false, xRatio = 0.76f, yRatio = 0.70f, angleDegree = 180f, hp = 250, maxHp = 250, gunType = GunType.SCAR_DARKGREEN, name = "TACTICAL SCAR")
                )
            )

            24 -> LevelConfig(
                levelNumber = 24,
                title = "LEVEL 24: FORTIFIED COLOSSEUM",
                subtitle = "Full trench wall + 2 Helicopters + SCARs + AKs + Uzis!",
                boxes = listOf(
                    normalCrate(1, 0.46f, 0.20f),
                    tntCrate(2, 0.46f, 0.36f),
                    creeperCrate(3, 0.46f, 0.50f),
                    tntCrate(4, 0.46f, 0.66f),
                    normalCrate(5, 0.46f, 0.82f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 912, isPlayer = false, xRatio = 0.85f, yRatio = 0.12f, angleDegree = 180f, hp = 500, maxHp = 500, gunType = GunType.HELI_INFERNO_REAPER, name = "INFERNO CHOPPER 1 🚁"),
                    GameEntity(id = 913, isPlayer = false, xRatio = 0.20f, yRatio = 0.22f, angleDegree = 0f, hp = 500, maxHp = 500, gunType = GunType.HELI_ROYAL_AURUM, name = "AURUM CHOPPER 2 🚁"),
                    GameEntity(id = 176, isPlayer = false, xRatio = 0.74f, yRatio = 0.28f, angleDegree = 180f, hp = 270, maxHp = 270, gunType = GunType.SCAR_DARKRED, name = "CRIMSON SCAR-L"),
                    GameEntity(id = 177, isPlayer = false, xRatio = 0.84f, yRatio = 0.46f, angleDegree = 180f, hp = 245, maxHp = 245, gunType = GunType.AK47_DARK_RED, name = "ELITE RED AK"),
                    GameEntity(id = 178, isPlayer = false, xRatio = 0.74f, yRatio = 0.64f, angleDegree = 180f, hp = 265, maxHp = 265, gunType = GunType.SCAR_ORANGE, name = "SOLAR SCAR-L"),
                    GameEntity(id = 179, isPlayer = false, xRatio = 0.84f, yRatio = 0.82f, angleDegree = 180f, hp = 200, maxHp = 200, gunType = GunType.UZI_ORANGE, name = "APEX UZI")
                )
            )

            // LEVEL 25: THE ULTIMATE APEX SHOWDOWN
            else -> LevelConfig(
                levelNumber = 25,
                title = "LEVEL 25: APEX GUNSHIP WAR (FINAL)",
                subtitle = "The Final Battle! 2 Helicopters (500 HP each) + 3 Elite AKs + 2 SCAR Rifles!",
                boxes = listOf(
                    normalCrate(1, 0.44f, 0.18f),
                    tntCrate(2, 0.44f, 0.34f),
                    creeperCrate(3, 0.44f, 0.50f),
                    tntCrate(4, 0.44f, 0.66f),
                    normalCrate(5, 0.44f, 0.82f),
                    creeperCrate(6, 0.62f, 0.38f),
                    tntCrate(7, 0.62f, 0.62f)
                ),
                botConfigs = listOf(
                    GameEntity(id = 914, isPlayer = false, xRatio = 0.85f, yRatio = 0.12f, angleDegree = 180f, hp = 500, maxHp = 500, gunType = GunType.HELI_PLASMA_VIOLET, name = "APEX PLASMA CHOPPER 🚁"),
                    GameEntity(id = 915, isPlayer = false, xRatio = 0.20f, yRatio = 0.22f, angleDegree = 0f, hp = 500, maxHp = 500, gunType = GunType.HELI_CYBER_PHANTOM, name = "APEX CYBER CHOPPER 🚁"),
                    GameEntity(id = 180, isPlayer = false, xRatio = 0.74f, yRatio = 0.28f, angleDegree = 180f, hp = 280, maxHp = 280, gunType = GunType.SCAR_ORANGE, name = "COMMANDER SCAR-L"),
                    GameEntity(id = 181, isPlayer = false, xRatio = 0.84f, yRatio = 0.44f, angleDegree = 180f, hp = 260, maxHp = 260, gunType = GunType.AK47_DARK_RED, name = "WARLORD CRIMSON AK"),
                    GameEntity(id = 182, isPlayer = false, xRatio = 0.74f, yRatio = 0.58f, angleDegree = 180f, hp = 270, maxHp = 270, gunType = GunType.SCAR_DARKRED, name = "VANGUARD SCAR-L"),
                    GameEntity(id = 183, isPlayer = false, xRatio = 0.84f, yRatio = 0.74f, angleDegree = 180f, hp = 250, maxHp = 250, gunType = GunType.AK47_BURNT_ORANGE, name = "VETERAN ORANGE AK")
                )
            )
        }
    }

    /**
     * Infinite Survival Challenge Mode generator:
     * Spawns scaling waves with dynamic obstacles, mixed weaponry, and escalating chopper raids.
     */
    fun getChallengeWave(waveNumber: Int): LevelConfig {
        val wave = waveNumber.coerceAtLeast(1)
        val hasChopper = wave >= 3
        val hasDualChopper = wave >= 8
        val chopperGun = when ((wave / 2) % 6) {
            0 -> GunType.HELI_CYBER_PHANTOM
            1 -> GunType.HELI_INFERNO_REAPER
            2 -> GunType.HELI_TOXIC_MAMBA
            3 -> GunType.HELI_ROYAL_AURUM
            4 -> GunType.HELI_ARCTIC_FROST
            else -> GunType.HELI_PLASMA_VIOLET
        }

        val bots = mutableListOf<GameEntity>()
        if (hasChopper) {
            bots.add(
                GameEntity(
                    id = 8000 + wave,
                    isPlayer = false,
                    xRatio = 0.85f,
                    yRatio = 0.12f,
                    angleDegree = 180f,
                    hp = 500,
                    maxHp = 500,
                    gunType = chopperGun,
                    name = "WAVE $wave CHOPPER 🚁"
                )
            )
        }
        if (hasDualChopper) {
            bots.add(
                GameEntity(
                    id = 8100 + wave,
                    isPlayer = false,
                    xRatio = 0.20f,
                    yRatio = 0.22f,
                    angleDegree = 0f,
                    hp = 500,
                    maxHp = 500,
                    gunType = GunType.HELI_PLASMA_VIOLET,
                    name = "WAVE $wave RAIDER 🚁"
                )
            )
        }

        // Ground squads scaling with wave
        val groundCount = (2 + (wave / 2)).coerceIn(2, 5)
        for (i in 0 until groundCount) {
            val groundGun = when ((i + wave) % 8) {
                0 -> GunType.PISTOL_DESERT
                1 -> GunType.UZI_GREEN
                2 -> GunType.AK47_BURNT_ORANGE
                3 -> GunType.UZI_DARKRED
                4 -> GunType.AK47_DARK_RED
                5 -> GunType.SCAR_DARKGREEN
                6 -> GunType.UZI_ORANGE
                else -> GunType.SCAR_ORANGE
            }
            val hp = (120 + wave * 15).coerceAtMost(320)
            bots.add(
                GameEntity(
                    id = 5000 + wave * 10 + i,
                    isPlayer = false,
                    xRatio = 0.74f + (i % 2) * 0.10f,
                    yRatio = 0.26f + (i * 0.14f).coerceAtMost(0.55f),
                    angleDegree = 180f,
                    hp = hp,
                    maxHp = hp,
                    gunType = groundGun,
                    name = "WAVE $wave ENEMY ${i + 1}"
                )
            )
        }

        val boxes = listOf(
            normalCrate(1, 0.44f, 0.28f),
            tntCrate(2, 0.44f, 0.48f),
            creeperCrate(3, 0.44f, 0.68f),
            tntCrate(4, 0.60f, 0.50f)
        )

        return LevelConfig(
            levelNumber = wave,
            title = "CHALLENGE WAVE $wave",
            subtitle = "Survive the continuous enemy onslaught! Highscore: Earn +${wave * 250} Coins!",
            boxes = boxes,
            botConfigs = bots
        )
    }
}
