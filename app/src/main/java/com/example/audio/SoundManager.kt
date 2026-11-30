package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.R
import com.example.game.GunType

/**
 * Real Audio Engine for Gun War / Weapon Battle.
 * Plays high-fidelity game sounds extracted from guns_sound.zip via low-latency Android SoundPool.
 */
object SoundManager {

    var isSfxEnabled: Boolean = true
    private var soundPool: SoundPool? = null

    // Preloaded SoundPool Sound IDs
    private var soundPistolId = 0
    private var soundPistol2Id = 0
    private var soundMagnumId = 0
    private var soundAr15Id = 0
    private var soundShootId = 0
    private var soundSnakegunId = 0
    private var soundGrenadeId = 0
    private var soundFireballId = 0
    private var soundCockingId = 0
    private var soundWhooshId = 0
    private var soundRicochetId = 0
    private var soundImpactId = 0
    private var soundGunTutneId = 0
    private var soundGunsClashId = 0
    private var soundUziShotGreenId = 0
    private var soundUziShotDarkredId = 0
    private var soundUziShotOrangeId = 0
    private var soundUziReloadGreenId = 0
    private var soundUziReloadDarkredId = 0
    private var soundUziReloadOrangeId = 0
    private var soundAk47Shot1Id = 0
    private var soundAk47Shot2Id = 0
    private var soundAk47Shot3Id = 0
    private var soundAk47ReloadId = 0
    private var soundScarShot1Id = 0
    private var soundScarShot2Id = 0
    private var soundScarShot3Id = 0
    private var soundScarReloadId = 0
    private var soundHeliShotId = 0
    private var soundHeliBurstShotId = 0
    private var soundHeliReloadId = 0
    private var soundBulletHitBoxId = 0
    private var soundWoodBreakId = 0
    private var soundCreeperHissId = 0
    private var soundTntFuseId = 0
    private var soundExplosionTntId = 0
    private var soundExplosionCreeperId = 0

    fun init(context: Context) {
        if (soundPool != null) return
        runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            soundPool = SoundPool.Builder()
                .setMaxStreams(32)
                .setAudioAttributes(attrs)
                .build().apply {
                    soundPistolId = load(context, R.raw.sound_pistol, 1)
                    soundPistol2Id = load(context, R.raw.sound_pistol2, 1)
                    soundMagnumId = load(context, R.raw.sound_magnum, 1)
                    soundAr15Id = load(context, R.raw.sound_ar15, 1)
                    soundShootId = load(context, R.raw.sound_shoot, 1)
                    soundSnakegunId = load(context, R.raw.sound_snakegun, 1)
                    soundGrenadeId = load(context, R.raw.sound_grenade, 1)
                    soundFireballId = load(context, R.raw.sound_fireball, 1)
                    soundCockingId = load(context, R.raw.sound_cocking, 1)
                    soundWhooshId = load(context, R.raw.sound_whoosh, 1)
                    soundRicochetId = load(context, R.raw.sound_ricochet, 1)
                    soundImpactId = load(context, R.raw.sound_impact, 1)
                    soundGunTutneId = load(context, R.raw.sound_gun_tutne, 1)
                    soundGunsClashId = load(context, R.raw.sound_guns_clash, 1)
                    soundUziShotGreenId = load(context, R.raw.sound_uzi_shot_green, 1)
                    soundUziShotDarkredId = load(context, R.raw.sound_uzi_shot_darkred, 1)
                    soundUziShotOrangeId = load(context, R.raw.sound_uzi_shot_orange, 1)
                    soundUziReloadGreenId = load(context, R.raw.sound_uzi_reload_green, 1)
                    soundUziReloadDarkredId = load(context, R.raw.sound_uzi_reload_darkred, 1)
                    soundUziReloadOrangeId = load(context, R.raw.sound_uzi_reload_orange, 1)
                    soundAk47Shot1Id = load(context, R.raw.ak47_shot_1, 1)
                    soundAk47Shot2Id = load(context, R.raw.ak47_shot_2, 1)
                    soundAk47Shot3Id = load(context, R.raw.ak47_shot_3, 1)
                    soundAk47ReloadId = load(context, R.raw.ak47_reload, 1)
                    soundScarShot1Id = load(context, R.raw.scar_shot_1, 1)
                    soundScarShot2Id = load(context, R.raw.scar_shot_2, 1)
                    soundScarShot3Id = load(context, R.raw.scar_shot_3, 1)
                    soundScarReloadId = load(context, R.raw.scar_reload, 1)
                    soundHeliShotId = load(context, R.raw.heli_shot, 1)
                    soundHeliBurstShotId = load(context, R.raw.heli_burst_shot, 1)
                    soundHeliReloadId = load(context, R.raw.heli_reload, 1)
                    soundBulletHitBoxId = load(context, R.raw.bullet_hit_box, 1)
                    soundWoodBreakId = load(context, R.raw.wood_break, 1)
                    soundCreeperHissId = load(context, R.raw.creeper_hiss, 1)
                    soundTntFuseId = load(context, R.raw.tnt_fuse, 1)
                    soundExplosionTntId = load(context, R.raw.explosion_tnt, 1)
                    soundExplosionCreeperId = load(context, R.raw.explosion_creeper, 1)
                }
        }
    }

    fun playHelicopterExplosion() {
        if (!isSfxEnabled) return
        val id = if (soundExplosionTntId != 0) soundExplosionTntId else if (soundGrenadeId != 0) soundGrenadeId else soundImpactId
        playSound(id, volume = 1.0f)
        if (soundFireballId != 0) {
            playSound(soundFireballId, volume = 0.9f)
        }
    }

    fun playBulletHitBox() {
        if (!isSfxEnabled) return
        val id = if (soundBulletHitBoxId != 0) soundBulletHitBoxId else soundImpactId
        playSound(id, volume = 0.95f)
    }

    fun playWoodBreak() {
        if (!isSfxEnabled) return
        val id = if (soundWoodBreakId != 0) soundWoodBreakId else soundImpactId
        playSound(id, volume = 1.0f)
    }

    fun playCreeperHiss() {
        if (!isSfxEnabled) return
        val id = if (soundCreeperHissId != 0) soundCreeperHissId else soundWhooshId
        playSound(id, volume = 1.0f)
    }

    fun playTntFuse() {
        if (!isSfxEnabled) return
        val id = if (soundTntFuseId != 0) soundTntFuseId else soundWhooshId
        playSound(id, volume = 0.9f)
    }

    fun playExplosionTnt() {
        if (!isSfxEnabled) return
        val id = if (soundExplosionTntId != 0) soundExplosionTntId else soundGrenadeId
        playSound(id, volume = 1.0f)
    }

    fun playExplosionCreeper() {
        if (!isSfxEnabled) return
        val id = if (soundExplosionCreeperId != 0) soundExplosionCreeperId else soundGrenadeId
        playSound(id, volume = 1.0f)
    }

    fun playSlowMotionVictory() {
        if (!isSfxEnabled) return
        if (soundImpactId != 0) playSound(soundImpactId, volume = 1.0f)
        if (soundWhooshId != 0) playSound(soundWhooshId, volume = 0.8f)
    }

    fun playGun(gunType: GunType) {
        if (!isSfxEnabled) return
        var id = when {
            gunType.isHelicopter -> if (soundHeliShotId != 0) soundHeliShotId else if (soundHeliBurstShotId != 0) soundHeliBurstShotId else soundAr15Id
            gunType == GunType.PISTOL_BLUE -> if (soundPistolId != 0) soundPistolId else soundShootId
            gunType == GunType.PISTOL_DESERT -> if (soundMagnumId != 0) soundMagnumId else soundPistol2Id
            gunType == GunType.PISTOL_CHROME -> if (soundPistol2Id != 0) soundPistol2Id else soundPistolId
            gunType == GunType.PISTOL_RED -> if (soundShootId != 0) soundShootId else soundPistolId
            gunType == GunType.UZI_GREEN -> if (soundUziShotGreenId != 0) soundUziShotGreenId else soundPistolId
            gunType == GunType.UZI_DARKRED -> if (soundUziShotDarkredId != 0) soundUziShotDarkredId else soundMagnumId
            gunType == GunType.UZI_ORANGE -> if (soundUziShotOrangeId != 0) soundUziShotOrangeId else soundShootId
            gunType.isAk47 -> if (soundAk47Shot1Id != 0) soundAk47Shot1Id else soundAr15Id
            gunType.isScar -> if (soundScarShot1Id != 0) soundScarShot1Id else soundAr15Id
            gunType == GunType.SNAKEGUN -> soundSnakegunId
            gunType == GunType.SHOTGUN -> soundAr15Id
            gunType == GunType.REVOLVER -> soundMagnumId
            gunType.isMelee -> soundWhooshId
            else -> soundShootId
        }
        if (id == 0) {
            id = if (soundShootId != 0) soundShootId else soundPistolId
        }
        playSound(id, volume = 1.0f)
    }

    fun playAxeSlash() {
        playSound(soundWhooshId, volume = 1.0f)
    }

    fun playBladeClash() {
        playSound(soundGunsClashId, volume = 1.0f)
    }

    fun playBladeChop() {
        playSound(soundImpactId, volume = 1.0f)
    }

    fun playBoxExplosion() {
        playExplosionTnt()
    }

    fun playReload(gunType: GunType = GunType.PISTOL_BLUE) {
        val id = when {
            gunType.isHelicopter -> if (soundHeliReloadId != 0) soundHeliReloadId else soundCockingId
            gunType.isScar -> if (soundScarReloadId != 0) soundScarReloadId else soundCockingId
            gunType.isAk47 -> if (soundAk47ReloadId != 0) soundAk47ReloadId else soundCockingId
            gunType == GunType.UZI_GREEN -> soundUziReloadGreenId
            gunType == GunType.UZI_DARKRED -> soundUziReloadDarkredId
            gunType == GunType.UZI_ORANGE -> soundUziReloadOrangeId
            else -> soundCockingId
        }
        playSound(if (id != 0) id else soundCockingId, volume = 1.0f)
    }

    fun playDash() {
        playSound(soundWhooshId, volume = 0.85f)
    }

    fun playRicochet() {
        // Disabled per user instruction: "दीवार पे टकराने पे फालतू की आवाज आती है"
    }

    fun playHit() {
        playSound(soundImpactId, volume = 0.9f)
    }

    fun playGunDefeat() {
        playSound(soundGunTutneId, volume = 1.0f)
    }

    fun playGunClash() {
        playSound(soundGunsClashId, volume = 0.85f)
    }

    fun onActivityPause() {
        runCatching {
            soundPool?.autoPause()
        }
    }

    fun onActivityResume() {
        runCatching {
            soundPool?.autoResume()
        }
    }

    private fun playSound(soundId: Int, volume: Float = 0.95f) {
        if (!isSfxEnabled || soundId == 0) return
        runCatching {
            soundPool?.play(soundId, volume, volume, 1, 0, 1.0f)
        }
    }
}
