package com.example.game

enum class GunType(
    val displayName: String,
    val ammoCapacity: Int,
    val damage: Int,
    val bulletSpeed: Float,
    val pelletCount: Int,
    val recoilForce: Float,
    val bulletColorHex: Long,
    val modelStyle: String, // "tactical_blue", "crimson_assault", "desert_two_tone", "chrome_enforcer", "snakegun", "shotgun", "revolver", "axe_red", "axe_purple", "axe_gold"
    val description: String,
    val isMelee: Boolean = false,
    val category: String = "COMMON"
) {
    PISTOL_BLUE(
        displayName = "Cobalt Tactical",
        ammoCapacity = 10,
        damage = 38,
        bulletSpeed = 0.055f,
        pelletCount = 1,
        recoilForce = 0.010f,
        bulletColorHex = 0xFF00E5FF,
        modelStyle = "tactical_blue",
        description = "Cobalt blue tactical slide with serrations & front compensator.",
        category = "COMMON"
    ),
    PISTOL_CHROME(
        displayName = "Arctic Frost",
        ammoCapacity = 10,
        damage = 40,
        bulletSpeed = 0.056f,
        pelletCount = 1,
        recoilForce = 0.009f,
        bulletColorHex = 0xFF80D8FF,
        modelStyle = "chrome_enforcer",
        description = "Titanium chrome finish with ice-blue tactical styling.",
        category = "COMMON"
    ),
    PISTOL_DESERT(
        displayName = "Solar Desert",
        ammoCapacity = 10,
        damage = 45,
        bulletSpeed = 0.058f,
        pelletCount = 1,
        recoilForce = 0.012f,
        bulletColorHex = 0xFFFFD600,
        modelStyle = "desert_two_tone",
        description = "Machined silver slide with diagonal chevron vents and desert tan ribbed grip.",
        category = "COMMON"
    ),
    AXE_RED(
        displayName = "Crimson Fury Axe",
        ammoCapacity = 999,
        damage = 95,
        bulletSpeed = 0.065f,
        pelletCount = 1,
        recoilForce = -0.006f,
        bulletColorHex = 0xFFFF1744,
        modelStyle = "axe_red",
        description = "Heavy tactical battle axe with energized crimson cutting edge. Slashes enemies and deflects bullets.",
        isMelee = true,
        category = "MELEE"
    ),
    AXE_PURPLE(
        displayName = "Void Shard Axe",
        ammoCapacity = 999,
        damage = 110,
        bulletSpeed = 0.068f,
        pelletCount = 1,
        recoilForce = -0.006f,
        bulletColorHex = 0xFFE040FB,
        modelStyle = "axe_purple",
        description = "Cosmic amethyst battle axe pulsating with void energy. Rapid cleaving attack.",
        isMelee = true,
        category = "MELEE"
    ),
    AXE_GOLD(
        displayName = "Golden Sovereign Axe",
        ammoCapacity = 999,
        damage = 130,
        bulletSpeed = 0.072f,
        pelletCount = 1,
        recoilForce = -0.008f,
        bulletColorHex = 0xFFFFD700,
        modelStyle = "axe_gold",
        description = "Imperial royal golden axe. Maximum cleave damage and wide deflection barrier.",
        isMelee = true,
        category = "MELEE"
    ),
    PISTOL_RED(
        displayName = "Crimson Assault",
        ammoCapacity = 10,
        damage = 42,
        bulletSpeed = 0.056f,
        pelletCount = 1,
        recoilForce = 0.011f,
        bulletColorHex = 0xFFFF1744,
        modelStyle = "crimson_assault",
        description = "Fierce crimson slide with combat frame and aggressive muzzle brake.",
        category = "PISTOL"
    ),
    SNAKEGUN(
        displayName = "Snakegun",
        ammoCapacity = 10,
        damage = 48,
        bulletSpeed = 0.058f,
        pelletCount = 1,
        recoilForce = 0.013f,
        bulletColorHex = 0xFF00FFA2,
        modelStyle = "snakegun",
        description = "Wavy electric filament barrel firing piercing plasma bolts.",
        category = "SPECIAL"
    ),
    SHOTGUN(
        displayName = "Shotgun",
        ammoCapacity = 6,
        damage = 28,
        bulletSpeed = 0.048f,
        pelletCount = 4,
        recoilForce = 0.022f,
        bulletColorHex = 0xFFFF9100,
        modelStyle = "shotgun",
        description = "Heavy spread pump shotgun with laser targeting guide.",
        category = "SHOTGUN"
    ),
    REVOLVER(
        displayName = "Revolver",
        ammoCapacity = 6,
        damage = 75,
        bulletSpeed = 0.062f,
        pelletCount = 1,
        recoilForce = 0.018f,
        bulletColorHex = 0xFFFF5252,
        modelStyle = "revolver",
        description = "High-caliber revolving cylinder with heavy ricochet impact.",
        category = "REVOLVER"
    ),
    UZI_GREEN(
        displayName = "Tactical Uzi",
        ammoCapacity = 27,
        damage = 24,
        bulletSpeed = 0.060f,
        pelletCount = 1,
        recoilForce = 0.007f,
        bulletColorHex = 0xFF00E676,
        modelStyle = "uzi_green",
        description = "High rate-of-fire tactical submachine gun with rapid 3-round burst.",
        category = "SMG"
    ),
    UZI_DARKRED(
        displayName = "Crimson Shadow Uzi",
        ammoCapacity = 27,
        damage = 26,
        bulletSpeed = 0.062f,
        pelletCount = 1,
        recoilForce = 0.008f,
        bulletColorHex = 0xFFFF1744,
        modelStyle = "uzi_darkred",
        description = "Dark crimson tactical Uzi with reinforced barrel and increased burst velocity.",
        category = "SMG"
    ),
    UZI_ORANGE(
        displayName = "Solar Flare Uzi",
        ammoCapacity = 30,
        damage = 28,
        bulletSpeed = 0.064f,
        pelletCount = 1,
        recoilForce = 0.008f,
        bulletColorHex = 0xFFFF9100,
        modelStyle = "uzi_orange",
        description = "Solar orange high-energy Uzi with extended burst magazine.",
        category = "SMG"
    ),
    AK47_DEFAULT(
        displayName = "Classic AK-47",
        ammoCapacity = 30,
        damage = 52,
        bulletSpeed = 0.064f,
        pelletCount = 1,
        recoilForce = 0.012f,
        bulletColorHex = 0xFFFFD700,
        modelStyle = "ak47_default",
        description = "Iconic 7.62mm assault rifle with heavy wooden stock and curved 30-round banana mag.",
        category = "ASSAULT"
    ),
    AK47_BURNT_ORANGE(
        displayName = "Burnt Orange AK-47",
        ammoCapacity = 30,
        damage = 55,
        bulletSpeed = 0.066f,
        pelletCount = 1,
        recoilForce = 0.012f,
        bulletColorHex = 0xFFFF6D00,
        modelStyle = "ak47_burnt_orange",
        description = "Heat-treated burnt orange AK-47 with custom grip and high-velocity chambering.",
        category = "ASSAULT"
    ),
    AK47_DARK_GREEN(
        displayName = "Tactical Green AK-47",
        ammoCapacity = 30,
        damage = 58,
        bulletSpeed = 0.068f,
        pelletCount = 1,
        recoilForce = 0.011f,
        bulletColorHex = 0xFF00E676,
        modelStyle = "ak47_dark_green",
        description = "Special-ops olive green camouflage AK-47 with precision muzzle compensator.",
        category = "ASSAULT"
    ),
    AK47_DARK_RED(
        displayName = "Crimson Shadow AK-47",
        ammoCapacity = 30,
        damage = 62,
        bulletSpeed = 0.070f,
        pelletCount = 1,
        recoilForce = 0.013f,
        bulletColorHex = 0xFFFF1744,
        modelStyle = "ak47_dark_red",
        description = "Crimson shadow assault rifle. Maximum penetration and brutal fire power.",
        category = "ASSAULT"
    ),
    SCAR_DARKGREEN(
        displayName = "Tactical Green SCAR-L",
        ammoCapacity = 30,
        damage = 58,
        bulletSpeed = 0.068f,
        pelletCount = 1,
        recoilForce = 0.010f,
        bulletColorHex = 0xFF00E676,
        modelStyle = "scar_darkgreen",
        description = "Special-ops tactical green SCAR-L with advanced optics rail & modular stock.",
        category = "ASSAULT"
    ),
    SCAR_DARKRED(
        displayName = "Crimson Shadow SCAR-L",
        ammoCapacity = 30,
        damage = 64,
        bulletSpeed = 0.070f,
        pelletCount = 1,
        recoilForce = 0.012f,
        bulletColorHex = 0xFFFF1744,
        modelStyle = "scar_darkred",
        description = "Crimson shadow SCAR-L. High rate of fire with armor-piercing caliber.",
        category = "ASSAULT"
    ),
    SCAR_ORANGE(
        displayName = "Solar Flare SCAR-L",
        ammoCapacity = 30,
        damage = 68,
        bulletSpeed = 0.072f,
        pelletCount = 1,
        recoilForce = 0.013f,
        bulletColorHex = 0xFFFF9100,
        modelStyle = "scar_orange",
        description = "Hyper-charged solar flare SCAR-L rifle. Extreme muzzle velocity and accuracy.",
        category = "ASSAULT"
    ),
    HELI_CYBER_PHANTOM(
        displayName = "Cyber Phantom Chopper",
        ammoCapacity = 36,
        damage = 45,
        bulletSpeed = 0.070f,
        pelletCount = 1,
        recoilForce = 0.008f,
        bulletColorHex = 0xFF00E5FF,
        modelStyle = "heli_cyber_phantom",
        description = "Attack Gunship Helicopter with 3-round heavy cannon burst & 500 HP armor.",
        category = "HELICOPTER 🚁"
    ),
    HELI_INFERNO_REAPER(
        displayName = "Inferno Reaper Chopper",
        ammoCapacity = 36,
        damage = 48,
        bulletSpeed = 0.072f,
        pelletCount = 1,
        recoilForce = 0.009f,
        bulletColorHex = 0xFFFF1744,
        modelStyle = "heli_inferno_reaper",
        description = "Crimson Inferno Reaper Gunship firing explosive incendiary rounds.",
        category = "HELICOPTER 🚁"
    ),
    HELI_TOXIC_MAMBA(
        displayName = "Toxic Mamba Chopper",
        ammoCapacity = 36,
        damage = 50,
        bulletSpeed = 0.072f,
        pelletCount = 1,
        recoilForce = 0.008f,
        bulletColorHex = 0xFF00E676,
        modelStyle = "heli_toxic_mamba",
        description = "Venomous Toxic Mamba Gunship with rapid rotary cannon.",
        category = "HELICOPTER 🚁"
    ),
    HELI_ROYAL_AURUM(
        displayName = "Royal Aurum Chopper",
        ammoCapacity = 36,
        damage = 55,
        bulletSpeed = 0.075f,
        pelletCount = 1,
        recoilForce = 0.008f,
        bulletColorHex = 0xFFFFD700,
        modelStyle = "heli_royal_aurum",
        description = "Imperial Gold Royal Aurum Gunship with supreme firepower.",
        category = "HELICOPTER 🚁"
    ),
    HELI_ARCTIC_FROST(
        displayName = "Arctic Frost Chopper",
        ammoCapacity = 36,
        damage = 46,
        bulletSpeed = 0.072f,
        pelletCount = 1,
        recoilForce = 0.008f,
        bulletColorHex = 0xFF80D8FF,
        modelStyle = "heli_arctic_frost",
        description = "Sub-zero Arctic Frost Gunship with high-velocity cryo shells.",
        category = "HELICOPTER 🚁"
    ),
    HELI_PLASMA_VIOLET(
        displayName = "Plasma Violet Chopper",
        ammoCapacity = 36,
        damage = 52,
        bulletSpeed = 0.075f,
        pelletCount = 1,
        recoilForce = 0.008f,
        bulletColorHex = 0xFFE040FB,
        modelStyle = "heli_plasma_violet",
        description = "Cosmic Plasma Violet Gunship unleashing high-energy plasma bursts.",
        category = "HELICOPTER 🚁"
    );

    val isUzi: Boolean
        get() = this == UZI_GREEN || this == UZI_DARKRED || this == UZI_ORANGE

    val isAk47: Boolean
        get() = this == AK47_DEFAULT || this == AK47_BURNT_ORANGE || this == AK47_DARK_GREEN || this == AK47_DARK_RED

    val isScar: Boolean
        get() = this == SCAR_DARKGREEN || this == SCAR_DARKRED || this == SCAR_ORANGE

    val isHelicopter: Boolean
        get() = this == HELI_CYBER_PHANTOM || this == HELI_INFERNO_REAPER || this == HELI_TOXIC_MAMBA ||
                this == HELI_ROYAL_AURUM || this == HELI_ARCTIC_FROST || this == HELI_PLASMA_VIOLET

    companion object {
        fun fromIndex(index: Int): GunType {
            val values = entries
            return values.getOrElse(index.coerceIn(0, values.lastIndex)) { PISTOL_DESERT }
        }
    }
}

data class GameEntity(
    val id: Int,
    val isPlayer: Boolean,
    var xRatio: Float,
    var yRatio: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var angleDegree: Float = 0f,
    var hp: Int = 200,
    val maxHp: Int = 200,
    val gunType: GunType = GunType.PISTOL_BLUE,
    var ammo: Int = 8,
    var maxAmmo: Int = 8,
    var isFiring: Boolean = false,
    var isReloading: Boolean = false,
    var reloadTicksLeft: Int = 0,
    var personalityType: Int = 0,
    val name: String = if (isPlayer) "PLAYER" else "ENEMY BOT",
    var fireCooldownTicks: Int = 0,
    var targetWaypointX: Float = 0.80f,
    var targetWaypointY: Float = 0.50f,
    var nextDecisionTick: Int = 0,
    var gunRecoilOffset: Float = 0f
)

data class GameBullet(
    val id: Long,
    var xRatio: Float,
    var yRatio: Float,
    var dx: Float,
    var dy: Float,
    val gunType: GunType,
    val isPlayerBullet: Boolean,
    val damage: Int,
    var bouncesLeft: Int = 2,
    val colorHex: Long = 0xFF00E5FF,
    val isSlashWave: Boolean = false
)

data class GameBox(
    val id: Int,
    val xRatio: Float,
    val yRatio: Float,
    val widthRatio: Float = 0.085f,
    val heightRatio: Float = 0.165f,
    var hp: Int = 3,
    val maxHp: Int = 3,
    val isExplosive: Boolean = false,
    val materialType: String = "normal_crate", // "normal_crate", "tnt_crate", "creeper_crate"
    var hitsTaken: Int = 0,
    val maxHits: Int = when (materialType) {
        "tnt_crate", "tnt", "creeper_crate", "creeper" -> 2
        else -> 3
    },
    var hitFlashTicks: Int = 0,       // 0.08s..0.12s hit_flash overlay & 0.94 scale bounce
    var isCreeperShaking: Boolean = false,
    var creeperShakeTicks: Int = 0,   // 0..88 ticks (1.4 seconds at 60 FPS)
    var chainReactionDelayTicks: Int = -1, // 0.12s (8 ticks) chain reaction delay
    var isBroken: Boolean = false
) {
    val normalizedBoxType: String
        get() = when (materialType) {
            "tnt_crate", "tnt" -> "tnt_crate"
            "creeper_crate", "creeper", "iron" -> "creeper_crate"
            else -> "normal_crate"
        }

    val isDestroyed: Boolean
        get() = isBroken || hp <= 0

    // Crack level: 0 = intact, 1 = crack_1.png, 2 = crack_2.png
    val crackStage: Int
        get() = when (normalizedBoxType) {
            "normal_crate" -> when {
                hitsTaken >= 2 || hp == 1 -> 2
                hitsTaken == 1 || hp == 2 -> 1
                else -> 0
            }
            "tnt_crate" -> when {
                hitsTaken >= 1 || hp == 1 -> 1
                else -> 0
            }
            "creeper_crate" -> when {
                isCreeperShaking && creeperShakeTicks > 44 -> 2
                isCreeperShaking || hitsTaken >= 1 -> 1
                else -> 0
            }
            else -> 0
        }
}

data class BoxEffectAnim(
    val id: Long,
    val boxType: String, // "normal_crate", "tnt_crate", "creeper_crate"
    val xRatio: Float,
    val yRatio: Float,
    val totalFrames: Int, // 8 for normal_crate dust, 12 for tnt_crate blast, 10 for creeper_crate blast
    val fps: Float,       // 20f for dust, 24f for blast
    val elapsedSeconds: Float = 0f,
    val sizeDp: Float = 155f
) {
    val currentFrame: Int
        get() = (elapsedSeconds * fps).toInt().coerceIn(0, totalFrames - 1)
    val isFinished: Boolean
        get() = (elapsedSeconds * fps).toInt() >= totalFrames
}

data class GameParticle(
    val id: Long,
    var xRatio: Float,
    var yRatio: Float,
    var vx: Float,
    var vy: Float,
    var sizeDp: Float,
    val colorHex: Long,
    var alpha: Float = 1.0f,
    var life: Float = 1.0f,
    val maxLife: Float = 1.0f,
    val isCube: Boolean = false,
    val isSmoke: Boolean = false,
    val isShellCasing: Boolean = false,
    val gunType: GunType = GunType.PISTOL_DESERT,
    val shardBoxType: String? = null, // "normal_crate", "tnt_crate", "creeper_crate"
    val shardIndex: Int = 0,          // 0..8 for shard_0.png .. shard_8.png
    var rotationDeg: Float = 0f,
    val angularVelocity: Float = 0f,
    val gravityPerTick: Float = 0f,
    val fadeStartRatio: Float = 0.55f
)

data class LevelConfig(
    val levelNumber: Int,
    val title: String,
    val subtitle: String,
    val boxes: List<GameBox>,
    val botConfigs: List<GameEntity>
)

