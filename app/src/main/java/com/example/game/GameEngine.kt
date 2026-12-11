package com.example.game

import com.example.audio.TacticalAudioEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class GameEngine(
    private val audioEngine: TacticalAudioEngine,
) {
    @PublishedApi internal val lock = Any()

    inline fun <T> withLock(block: () -> T): T = synchronized(lock) { block() }

    lateinit var mission: MissionConfig
        private set

    // Player physical state with momentum & inertia
    var playerX = 0f
    var playerY = 0f
    var playerZ = 0f
    var playerVx = 0f
    var playerVy = 0f
    var playerVz = 0f
    var playerYawDeg = 0f
    var playerPitchDeg = 0f
    var eyeHeight = 1.65f
    var cameraBobY = 0f
    var landingDip = 0f
    var recoilPitchOffset = 0f
    var weaponSwayX = 0f
    var weaponSwayY = 0f
    var isCrouching = false
    var isGrounded = true
    var isScoped = false
    var binocularsActive = false
    var zoomLevel = 1
    var hp = 100f
    val maxHp = 100f
    var armor = 100f
    val maxArmor = 100f
    var medkits = 2

    // Weapons & ammo
    private val unlockedWeapons = mutableListOf<WeaponType>()
    private val magAmmo = HashMap<WeaponType, Int>()
    private val reserveAmmo = HashMap<WeaponType, Int>()
    var currentWeapon: WeaponType = WeaponType.MP5SD
    var fireCooldownTimer = 0f
    var isReloading = false
    var reloadTimer = 0f
    var recoilKick = 0f
    var weaponBobPhase = 0f
    var muzzleFlashTimer = 0f
    var knifeSwingTimer = 0f

    // Dynamic world point light (muzzle flash / alarm)
    var muzzleLightTimer = 0f

    // Input controls
    @Volatile var moveInputX = 0f
    @Volatile var moveInputY = 0f
    @Volatile var isFiringHeld = false
    @Volatile var aimSensitivity = 1.0f
    @Volatile var aimAssistEnabled = true
    @Volatile var isPaused = false

    // World entities & particle pool
    val enemies = mutableListOf<EnemyEntity>()
    val cameras = mutableListOf<SecurityCameraEntity>()
    val nodes = mutableListOf<InteractiveNodeEntity>()
    val tracers = mutableListOf<BulletTracer>()
    val particles = mutableListOf<Particle>()

    // Tactical state
    var alarmActive = false
    var alarmTimer = 0f
    var alarmBeepCooldown = 0f
    var anyaMessage = ""
    var anyaMessageTimer = 0f
    var hitMarkerTimer = 0f
    var headshotMarker = false
    var damageFlashAlpha = 0f
    var footstepTimer = 0f

    // Stats & FPS telemetry
    var elapsedSeconds = 0f
    var kills = 0
    var headshots = 0
    var alarmsTriggered = 0
    var shotsFired = 0
    var shotsHit = 0
    var currentFps = 60
    var missionResult = MissionResult.PLAYING

    private var physicsAccum = 0f
    private var hudEmitAccum = 0f
    private var snowSpawnAccum = 0f
    private var fpsFrameCount = 0
    private var fpsTimeAccum = 0f
    private val rng = Random(1337)

    private val _hudState = MutableStateFlow(HudSnapshot())
    val hudState: StateFlow<HudSnapshot> = _hudState.asStateFlow()

    private data class WorldRayHit(
        val dist: Float,
        val nx: Float,
        val ny: Float,
        val nz: Float,
        val hitBox: Boolean,
    )

    fun loadMission(config: MissionConfig) {
        synchronized(lock) {
            mission = config
            playerX = config.playerStartX
            playerY = 0f
            playerZ = config.playerStartZ
            playerVx = 0f
            playerVy = 0f
            playerVz = 0f
            playerYawDeg = config.playerStartYawDeg
            playerPitchDeg = 0f
            eyeHeight = 1.65f
            cameraBobY = 0f
            landingDip = 0f
            recoilPitchOffset = 0f
            weaponSwayX = 0f
            weaponSwayY = 0f
            isCrouching = false
            isGrounded = true
            isScoped = false
            binocularsActive = false
            zoomLevel = 1
            hp = maxHp
            armor = maxArmor
            medkits = 2

            unlockedWeapons.clear()
            unlockedWeapons.addAll(config.startingWeapons)
            magAmmo.clear()
            reserveAmmo.clear()
            for (w in WeaponType.entries) {
                magAmmo[w] = w.magSize
                reserveAmmo[w] = w.defaultReserve
            }
            currentWeapon = unlockedWeapons.firstOrNull { it != WeaponType.KNIFE } ?: WeaponType.KNIFE
            fireCooldownTimer = 0f
            isReloading = false
            reloadTimer = 0f
            recoilKick = 0f
            weaponBobPhase = 0f
            muzzleFlashTimer = 0f
            muzzleLightTimer = 0f
            knifeSwingTimer = 0f

            moveInputX = 0f
            moveInputY = 0f
            isFiringHeld = false
            isPaused = false

            enemies.clear()
            for (spec in config.enemies) {
                val start = spec.patrolPoints.firstOrNull() ?: Vec2(0f, 0f)
                enemies.add(
                    EnemyEntity(
                        id = spec.id,
                        role = spec.role,
                        patrolPoints = spec.patrolPoints,
                        x = start.x,
                        y = spec.spawnY,
                        z = start.z,
                        yawDeg = spec.initialYawDeg,
                    ),
                )
            }

            cameras.clear()
            for (cam in config.cameras) {
                cameras.add(SecurityCameraEntity(cam))
            }

            nodes.clear()
            for (node in config.nodes) {
                nodes.add(InteractiveNodeEntity(node))
            }

            tracers.clear()
            particles.clear()
            alarmActive = false
            alarmTimer = 0f
            alarmBeepCooldown = 0f
            anyaMessage = config.initialAnyaComms
            anyaMessageTimer = 7.5f
            hitMarkerTimer = 0f
            headshotMarker = false
            damageFlashAlpha = 0f
            footstepTimer = 0f

            elapsedSeconds = 0f
            kills = 0
            headshots = 0
            alarmsTriggered = 0
            shotsFired = 0
            shotsHit = 0
            physicsAccum = 0f
            missionResult = MissionResult.PLAYING

            emitHudSnapshot()
        }
    }

    fun applyLookDelta(dxPx: Float, dyPx: Float) {
        synchronized(lock) {
            if (isPaused || missionResult != MissionResult.PLAYING) return
            val zoomFactor = when {
                binocularsActive -> 1f / zoomLevel.coerceAtLeast(2)
                isScoped -> 0.35f
                else -> 1f
            }
            val scale = 0.17f * aimSensitivity * zoomFactor
            val dYaw = dxPx * scale
            val dPitch = -dyPx * scale
            playerYawDeg = normalizeDeg(playerYawDeg + dYaw)
            playerPitchDeg = (playerPitchDeg + dPitch).coerceIn(-75f, 75f)
            // Inertial weapon sway when rotating view
            weaponSwayX = (weaponSwayX - dYaw * 0.0028f).coerceIn(-0.045f, 0.045f)
            weaponSwayY = (weaponSwayY - dPitch * 0.0022f).coerceIn(-0.035f, 0.035f)
        }
    }

    fun toggleCrouch() {
        synchronized(lock) {
            if (missionResult != MissionResult.PLAYING) return
            if (isCrouching && !canStandUp()) return
            isCrouching = !isCrouching
            emitHudSnapshot()
        }
    }

    private fun canStandUp(): Boolean {
        val standTop = playerY + 1.80f
        val r = 0.40f
        for (b in mission.boxes) {
            if (!b.blocksMovement) continue
            if (b.maxY <= playerY + 0.55f) continue
            if (playerX + r > b.minX && playerX - r < b.maxX && playerZ + r > b.minZ && playerZ - r < b.maxZ) {
                if (b.minY < standTop && b.maxY > playerY + 1.15f) return false
            }
        }
        return true
    }

    fun jump() {
        synchronized(lock) {
            if (missionResult != MissionResult.PLAYING || isPaused) return
            if (isGrounded) {
                if (isCrouching && !canStandUp()) return
                isCrouching = false
                playerVy = 6.1f
                isGrounded = false
            }
        }
    }

    fun selectWeapon(weapon: WeaponType) {
        synchronized(lock) {
            if (!unlockedWeapons.contains(weapon) || currentWeapon == weapon) return
            currentWeapon = weapon
            isReloading = false
            reloadTimer = 0f
            isScoped = false
            binocularsActive = false
            zoomLevel = 1
            emitHudSnapshot()
        }
    }

    fun toggleScopeOrZoom() {
        synchronized(lock) {
            if (missionResult != MissionResult.PLAYING) return
            if (binocularsActive) {
                zoomLevel = when (zoomLevel) {
                    2 -> 4
                    4 -> 8
                    else -> 2
                }
            } else if (currentWeapon.hasScope) {
                isScoped = !isScoped
                zoomLevel = if (isScoped) 4 else 1
            } else {
                isScoped = !isScoped
                zoomLevel = if (isScoped) 2 else 1
            }
            emitHudSnapshot()
        }
    }

    fun toggleBinoculars() {
        synchronized(lock) {
            if (missionResult != MissionResult.PLAYING) return
            binocularsActive = !binocularsActive
            if (binocularsActive) {
                isScoped = false
                zoomLevel = 4
            } else {
                zoomLevel = 1
            }
            emitHudSnapshot()
        }
    }

    fun startReload() {
        synchronized(lock) {
            if (isReloading || currentWeapon.isMelee) return
            val curMag = magAmmo[currentWeapon] ?: 0
            val res = reserveAmmo[currentWeapon] ?: 0
            if (curMag >= currentWeapon.magSize || res <= 0) return
            isReloading = true
            reloadTimer = currentWeapon.reloadDuration
            isScoped = false
            audioEngine.playReload()
            emitHudSnapshot()
        }
    }

    fun useMedkit() {
        synchronized(lock) {
            if (missionResult != MissionResult.PLAYING || medkits <= 0 || hp >= maxHp) return
            medkits--
            hp = (hp + 55f).coerceAtMost(maxHp)
            audioEngine.playMedkit()
            setAnyaComms("Medkit applied. Vitals stabilizing, Jones.", 3.5f)
            emitHudSnapshot()
        }
    }

    fun interact() {
        synchronized(lock) {
            if (missionResult != MissionResult.PLAYING || isPaused) return
            val target = findNearestInteractable() ?: return
            when (target.spec.type) {
                NodeType.ALARM_BOX -> {
                    target.isCompleted = true
                    alarmActive = false
                    alarmTimer = 0f
                    for (cam in cameras) {
                        val d = dist2D(cam.spec.x, cam.spec.z, target.spec.x, target.spec.z)
                        if (d < 28f) {
                            cam.isDisabledByHack = true
                            cam.detectProgress = 0f
                        }
                    }
                    audioEngine.playTerminalHack()
                    setAnyaComms(
                        target.spec.anyaOnComplete
                            ?: "Alarm circuit bypassed. Nearby surveillance cameras offline.",
                        5.5f,
                    )
                }
                NodeType.OBJECTIVE_TERMINAL -> {
                    if (!canActivateObjective(target)) {
                        setAnyaComms("Complete the prior mission objective first, Jones.", 3.5f)
                        return
                    }
                    target.isCompleted = true
                    audioEngine.playTerminalHack()
                    setAnyaComms(
                        target.spec.anyaOnComplete ?: "Objective data secured. Good work, Jones.",
                        6.0f,
                    )
                }
                NodeType.MEDKIT_CRATE -> {
                    if (medkits < 4) {
                        medkits = (medkits + 1).coerceAtMost(4)
                        target.isCompleted = true
                        audioEngine.playMedkit()
                        setAnyaComms("Field medkit acquired.", 2.5f)
                    } else {
                        setAnyaComms("Medkit pouch full.", 2f)
                    }
                }
                NodeType.AMMO_CRATE -> {
                    target.isCompleted = true
                    for (w in unlockedWeapons) {
                        if (!w.isMelee) {
                            reserveAmmo[w] = (reserveAmmo[w] ?: 0) + w.magSize * 2
                        }
                    }
                    audioEngine.playReload()
                    setAnyaComms("Ammunition resupply collected.", 3f)
                }
                NodeType.ARMOR_VEST -> {
                    target.isCompleted = true
                    armor = maxArmor
                    audioEngine.playReload()
                    setAnyaComms("Kevlar body armor replenished.", 3f)
                }
                NodeType.EXTRACTION_ZONE -> {
                    if (areAllPrimaryObjectivesComplete()) {
                        target.isCompleted = true
                        missionResult = MissionResult.VICTORY
                        audioEngine.playTerminalHack()
                        setAnyaComms("Extraction confirmed. Returning to HQ!", 5f)
                    } else {
                        setAnyaComms("Primary objectives incomplete — cannot extract yet!", 4f)
                    }
                }
            }
            emitHudSnapshot()
        }
    }

    fun triggerSingleFire() {
        synchronized(lock) {
            if (isPaused || missionResult != MissionResult.PLAYING) return
            if (binocularsActive) {
                binocularsActive = false
                zoomLevel = 1
            }
            attemptFire()
        }
    }

    fun step(rawDt: Float) {
        synchronized(lock) {
            if (!::mission.isInitialized) return
            val dt = rawDt.coerceIn(0.001f, 0.05f)

            // FPS measurement
            fpsFrameCount++
            fpsTimeAccum += dt
            if (fpsTimeAccum >= 0.5f) {
                currentFps = (fpsFrameCount / fpsTimeAccum).toInt().coerceIn(1, 120)
                fpsFrameCount = 0
                fpsTimeAccum = 0f
            }

            if (isPaused || missionResult != MissionResult.PLAYING) return
            elapsedSeconds += dt

            // Decay visual timers smoothly at render rate
            if (hitMarkerTimer > 0f) hitMarkerTimer = max(0f, hitMarkerTimer - dt)
            if (damageFlashAlpha > 0f) damageFlashAlpha = max(0f, damageFlashAlpha - dt * 1.9f)
            if (muzzleFlashTimer > 0f) muzzleFlashTimer = max(0f, muzzleFlashTimer - dt)
            if (muzzleLightTimer > 0f) muzzleLightTimer = max(0f, muzzleLightTimer - dt)
            if (knifeSwingTimer > 0f) knifeSwingTimer = max(0f, knifeSwingTimer - dt)
            if (recoilKick > 0f) recoilKick = max(0f, recoilKick - dt * 6.0f)
            if (recoilPitchOffset > 0f) {
                recoilPitchOffset = max(0f, recoilPitchOffset - dt * 7.5f)
            }
            weaponSwayX *= max(0f, 1f - dt * 10f)
            weaponSwayY *= max(0f, 1f - dt * 10f)
            landingDip *= max(0f, 1f - dt * 12f)

            if (anyaMessageTimer > 0f) {
                anyaMessageTimer -= dt
                if (anyaMessageTimer <= 0f) anyaMessage = ""
            }

            if (fireCooldownTimer > 0f) fireCooldownTimer = max(0f, fireCooldownTimer - dt)
            if (isReloading) {
                reloadTimer -= dt
                if (reloadTimer <= 0f) finishReload()
            } else if (isFiringHeld && currentWeapon.isAutomatic && !binocularsActive) {
                attemptFire()
            }

            // Fixed-timestep physics substeps (120Hz) for rock-solid collisions and momentum
            val fixedDt = 1f / 120f
            physicsAccum = (physicsAccum + dt).coerceAtMost(0.05f)
            while (physicsAccum >= fixedDt) {
                updatePlayerMovement(fixedDt)
                physicsAccum -= fixedDt
            }

            updateCameras(dt)
            updateEnemies(dt)
            updateTracers(dt)
            updateParticles(dt)
            updateAmbientWeather(dt)
            updateAlarm(dt)
            checkAutoExtraction()

            hudEmitAccum += dt
            if (hudEmitAccum >= 0.05f) {
                hudEmitAccum = 0f
                emitHudSnapshot()
            }
        }
    }

    private fun finishReload() {
        isReloading = false
        reloadTimer = 0f
        val cur = magAmmo[currentWeapon] ?: 0
        val res = reserveAmmo[currentWeapon] ?: 0
        val needed = (currentWeapon.magSize - cur).coerceAtMost(res)
        magAmmo[currentWeapon] = cur + needed
        reserveAmmo[currentWeapon] = res - needed
    }

    private fun attemptFire() {
        if (isReloading || fireCooldownTimer > 0f) return
        if (!currentWeapon.isMelee) {
            val ammo = magAmmo[currentWeapon] ?: 0
            if (ammo <= 0) {
                startReload()
                return
            }
            magAmmo[currentWeapon] = ammo - 1
            shotsFired++
            muzzleFlashTimer = 0.055f
            muzzleLightTimer = 0.085f
            spawnBrassCasing()
        } else {
            knifeSwingTimer = 0.24f
        }

        fireCooldownTimer = currentWeapon.fireCooldown
        recoilKick = (recoilKick + if (currentWeapon == WeaponType.DRAGUNOV) 1.0f else 0.36f).coerceAtMost(1.25f)
        audioEngine.playWeaponFire(currentWeapon)

        val pitchKick = when (currentWeapon) {
            WeaponType.AK47 -> 1.15f
            WeaponType.DRAGUNOV -> 2.5f
            WeaponType.GLOCK -> 0.85f
            WeaponType.MP5SD -> 0.45f
            WeaponType.KNIFE -> 0f
        }
        recoilPitchOffset = (recoilPitchOffset + pitchKick).coerceAtMost(5.5f)
        // Slight horizontal weapon jitter
        if (!currentWeapon.isMelee) {
            playerYawDeg = normalizeDeg(playerYawDeg + (rng.nextFloat() * 2f - 1f) * pitchKick * 0.22f)
        }

        propagateGunshotNoise(currentWeapon.noiseRadius)
        performPlayerShotRaycast()
        emitHudSnapshot()
    }

    private fun spawnBrassCasing() {
        if (particles.size > 110) return
        val yawRad = Math.toRadians(playerYawDeg.toDouble())
        val rx = cos(yawRad).toFloat()
        val rz = sin(yawRad).toFloat()
        val fx = sin(yawRad).toFloat()
        val fz = -cos(yawRad).toFloat()
        particles.add(
            Particle(
                x = playerX + rx * 0.22f + fx * 0.35f,
                y = playerY + eyeHeight - 0.16f,
                z = playerZ + rz * 0.22f + fz * 0.35f,
                vx = playerVx + rx * (1.8f + rng.nextFloat() * 0.8f),
                vy = 1.6f + rng.nextFloat() * 0.8f,
                vz = playerVz + rz * (1.8f + rng.nextFloat() * 0.8f),
                life = 0.65f,
                maxLife = 0.65f,
                size = 0.045f,
                r = 0.92f, g = 0.76f, b = 0.24f,
                gravity = 11f,
                unlit = false,
            ),
        )
    }

    private fun spawnImpactParticles(
        hx: Float, hy: Float, hz: Float,
        nx: Float, ny: Float, nz: Float,
        isBlood: Boolean,
    ) {
        val count = if (isBlood) 7 else 6
        for (i in 0 until count) {
            if (particles.size >= 120) break
            val spread = if (isBlood) 2.6f else 3.4f
            val vx = nx * 2.2f + (rng.nextFloat() * 2f - 1f) * spread
            val vy = ny * 2.2f + rng.nextFloat() * 2.6f
            val vz = nz * 2.2f + (rng.nextFloat() * 2f - 1f) * spread
            if (isBlood) {
                particles.add(
                    Particle(
                        hx, hy, hz, vx, vy, vz,
                        life = 0.34f, maxLife = 0.34f, size = 0.08f,
                        r = 0.85f, g = 0.12f, b = 0.14f, gravity = 9.5f, unlit = false,
                    ),
                )
            } else {
                val isSpark = i < 3
                particles.add(
                    Particle(
                        hx + nx * 0.04f, hy + ny * 0.04f, hz + nz * 0.04f, vx, vy, vz,
                        life = if (isSpark) 0.24f else 0.42f,
                        maxLife = if (isSpark) 0.24f else 0.42f,
                        size = if (isSpark) 0.055f else 0.11f,
                        r = if (isSpark) 1f else 0.72f,
                        g = if (isSpark) 0.78f else 0.72f,
                        b = if (isSpark) 0.28f else 0.70f,
                        gravity = if (isSpark) 8f else 2.5f,
                        unlit = isSpark,
                    ),
                )
            }
        }
    }

    private fun performPlayerShotRaycast() {
        val eyeX = playerX
        val eyeY = playerY + eyeHeight + cameraBobY + landingDip
        val eyeZ = playerZ

        val spreadDeg = currentWeapon.baseSpreadDeg *
            (if (isCrouching) 0.55f else 1f) *
            (if (isScoped) 0.25f else 1f)
        val spreadX = (rng.nextFloat() * 2f - 1f) * spreadDeg
        val spreadY = (rng.nextFloat() * 2f - 1f) * spreadDeg

        val yawRad = Math.toRadians((playerYawDeg + spreadX).toDouble())
        val pitchRad = Math.toRadians((playerPitchDeg + recoilPitchOffset + spreadY).toDouble())

        var dirX = (sin(yawRad) * cos(pitchRad)).toFloat()
        var dirY = sin(pitchRad).toFloat()
        var dirZ = (-cos(yawRad) * cos(pitchRad)).toFloat()

        if (aimAssistEnabled && !currentWeapon.isMelee) {
            var bestDot = 0.9965f
            var assistDirX = dirX
            var assistDirY = dirY
            var assistDirZ = dirZ
            for (e in enemies) {
                if (e.state == EnemyAiState.DEAD) continue
                val tx = e.x - eyeX
                val ty = (e.y + 1.25f) - eyeY
                val tz = e.z - eyeZ
                val d = sqrt(tx * tx + ty * ty + tz * tz)
                if (d > currentWeapon.range || d < 0.5f) continue
                val nx = tx / d
                val ny = ty / d
                val nz = tz / d
                val dot = nx * dirX + ny * dirY + nz * dirZ
                if (dot > bestDot && hasLineOfSight(eyeX, eyeY, eyeZ, e.x, e.y + 1.25f, e.z)) {
                    bestDot = dot
                    assistDirX = nx
                    assistDirY = ny
                    assistDirZ = nz
                }
            }
            dirX = assistDirX
            dirY = assistDirY
            dirZ = assistDirZ
        }

        val maxRange = currentWeapon.range
        val worldHit = raycastWorldBoxesWithNormal(eyeX, eyeY, eyeZ, dirX, dirY, dirZ, maxRange)
        var closestDist = worldHit.dist
        var hitNx = worldHit.nx
        var hitNy = worldHit.ny
        var hitNz = worldHit.nz
        var hitStaticSurface = worldHit.hitBox

        var hitEnemy: EnemyEntity? = null
        var isHeadshot = false
        for (e in enemies) {
            if (e.state == EnemyAiState.DEAD) continue
            val headT = rayIntersectsAabb(
                eyeX, eyeY, eyeZ, dirX, dirY, dirZ,
                e.x - 0.22f, e.y + 1.42f, e.z - 0.22f,
                e.x + 0.22f, e.y + 1.84f, e.z + 0.22f,
                closestDist,
            )
            if (headT != null && headT < closestDist) {
                closestDist = headT
                hitEnemy = e
                isHeadshot = true
                hitStaticSurface = false
            }
            val bodyT = rayIntersectsAabb(
                eyeX, eyeY, eyeZ, dirX, dirY, dirZ,
                e.x - 0.34f, e.y + 0.05f, e.z - 0.34f,
                e.x + 0.34f, e.y + 1.44f, e.z + 0.34f,
                closestDist,
            )
            if (bodyT != null && bodyT < closestDist) {
                closestDist = bodyT
                hitEnemy = e
                isHeadshot = false
                hitStaticSurface = false
            }
        }

        var hitCamera: SecurityCameraEntity? = null
        if (!currentWeapon.isMelee) {
            for (cam in cameras) {
                if (cam.isDestroyed) continue
                val camT = rayIntersectsAabb(
                    eyeX, eyeY, eyeZ, dirX, dirY, dirZ,
                    cam.spec.x - 0.36f, cam.spec.y - 0.36f, cam.spec.z - 0.36f,
                    cam.spec.x + 0.36f, cam.spec.y + 0.36f, cam.spec.z + 0.36f,
                    closestDist,
                )
                if (camT != null && camT < closestDist) {
                    closestDist = camT
                    hitCamera = cam
                    hitEnemy = null
                    hitStaticSurface = false
                }
            }
        }

        val endX = eyeX + dirX * closestDist
        val endY = eyeY + dirY * closestDist
        val endZ = eyeZ + dirZ * closestDist

        if (!currentWeapon.isMelee) {
            val muzzleStartX = eyeX + dirX * 0.45f + cos(yawRad).toFloat() * 0.14f
            val muzzleStartY = eyeY - 0.14f + dirY * 0.45f
            val muzzleStartZ = eyeZ + dirZ * 0.45f + sin(yawRad).toFloat() * 0.14f
            tracers.add(BulletTracer(muzzleStartX, muzzleStartY, muzzleStartZ, endX, endY, endZ, 0.09f, 0.09f, false))
        }

        if (hitCamera != null) {
            hitCamera.isDestroyed = true
            hitCamera.detectProgress = 0f
            shotsHit++
            hitMarkerTimer = 0.18f
            headshotMarker = false
            spawnImpactParticles(endX, endY, endZ, -dirX, 0.5f, -dirZ, isBlood = false)
            audioEngine.playCameraDestroy()
            setAnyaComms("Security camera disabled. Good shot, Jones.", 3.5f)
        } else if (hitEnemy != null) {
            shotsHit++
            val dmg = currentWeapon.damage * (if (isHeadshot) currentWeapon.headshotMultiplier else 1f)
            hitEnemy.hp -= dmg
            hitEnemy.hitFlashTimer = 0.16f
            hitMarkerTimer = 0.22f
            headshotMarker = isHeadshot
            spawnImpactParticles(endX, endY, endZ, -dirX, 0.35f, -dirZ, isBlood = true)
            audioEngine.playHitMarker(isHeadshot)
            if (hitEnemy.hp <= 0f) {
                hitEnemy.hp = 0f
                hitEnemy.state = EnemyAiState.DEAD
                val knockStrength = if (currentWeapon == WeaponType.DRAGUNOV) 4.2f else 2.2f
                hitEnemy.deathVelX = dirX * knockStrength
                hitEnemy.deathVelZ = dirZ * knockStrength
                hitEnemy.deathFallDirDeg = playerYawDeg
                kills++
                if (isHeadshot) headshots++
            } else {
                hitEnemy.state = EnemyAiState.COMBAT
                hitEnemy.lastSeenPlayerX = playerX
                hitEnemy.lastSeenPlayerZ = playerZ
                hitEnemy.alertCooldown = 14f
            }
        } else if (hitStaticSurface && !currentWeapon.isMelee) {
            spawnImpactParticles(endX, endY, endZ, hitNx, hitNy, hitNz, isBlood = false)
        }
    }

    private fun propagateGunshotNoise(radius: Float) {
        if (radius <= 2.5f) return
        for (e in enemies) {
            if (e.state == EnemyAiState.DEAD) continue
            val d = dist2D(e.x, e.z, playerX, playerZ)
            if (d <= radius) {
                e.lastSeenPlayerX = playerX
                e.lastSeenPlayerZ = playerZ
                if (e.state == EnemyAiState.PATROL) {
                    e.state = EnemyAiState.SUSPICIOUS
                    e.suspicion = max(e.suspicion, 0.65f)
                    e.alertCooldown = 10f
                } else if (e.state == EnemyAiState.SUSPICIOUS && d <= radius * 0.6f) {
                    e.state = EnemyAiState.COMBAT
                    e.alertCooldown = 14f
                }
            }
        }
    }

    private fun updatePlayerMovement(dt: Float) {
        val targetEye = if (isCrouching) 1.02f else 1.65f
        eyeHeight += (targetEye - eyeHeight) * min(1f, dt * 11f)

        val yawRad = Math.toRadians(playerYawDeg.toDouble())
        val forwardX = sin(yawRad).toFloat()
        val forwardZ = -cos(yawRad).toFloat()
        val rightX = cos(yawRad).toFloat()
        val rightZ = sin(yawRad).toFloat()

        val mag = sqrt(moveInputX * moveInputX + moveInputY * moveInputY)
        val clampedMag = mag.coerceAtMost(1f)
        val normX = if (mag > 0.001f) moveInputX / mag else 0f
        val normY = if (mag > 0.001f) moveInputY / mag else 0f

        val maxSpeed = when {
            isCrouching -> 2.85f
            isScoped -> 3.0f
            clampedMag > 0.82f -> 7.3f
            else -> 5.0f
        } * clampedMag

        val wishVx = (forwardX * normY + rightX * normX) * maxSpeed
        val wishVz = (forwardZ * normY + rightZ * normX) * maxSpeed

        // Momentum-based acceleration & snappy friction
        val rate = if (isGrounded) {
            if (clampedMag > 0.05f) 28f else 20f
        } else {
            7f
        }
        val blend = min(1f, dt * rate)
        playerVx += (wishVx - playerVx) * blend
        playerVz += (wishVz - playerVz) * blend

        val radius = 0.42f
        val nextX = playerX + playerVx * dt
        if (!collidesWithWorld(nextX, playerY, playerZ, radius)) {
            playerX = nextX
        } else {
            playerVx = 0f
        }
        val nextZ = playerZ + playerVz * dt
        if (!collidesWithWorld(playerX, playerY, nextZ, radius)) {
            playerZ = nextZ
        } else {
            playerVz = 0f
        }

        val bound = mission.mapHalfExtent - 1.0f
        playerX = playerX.coerceIn(-bound, bound)
        playerZ = playerZ.coerceIn(-bound, bound)

        val floorY = getSupportHeight(playerX, playerY, playerZ, radius)
        val prevGrounded = isGrounded
        val prevVy = playerVy
        playerVy -= 16.2f * dt
        playerY += playerVy * dt
        if (playerY <= floorY) {
            if (!prevGrounded && prevVy < -3.5f) {
                landingDip = (-prevVy * 0.025f).coerceIn(0.05f, 0.22f) * -1f
                audioEngine.playFootstep()
            }
            // Smooth step-up when climbing platforms
            playerY = if (floorY > playerY && floorY - playerY < 0.45f) {
                playerY + (floorY - playerY) * min(1f, dt * 18f)
            } else {
                floorY
            }
            playerVy = 0f
            isGrounded = true
        } else {
            isGrounded = false
        }

        // Speed-driven camera head-bob & footsteps
        val horizSpeed = sqrt(playerVx * playerVx + playerVz * playerVz)
        if (horizSpeed > 0.35f && isGrounded) {
            val bobSpeed = if (horizSpeed > 5.6f) 13f else 8.8f
            weaponBobPhase += dt * bobSpeed
            val bobAmp = if (isCrouching) 0.018f else if (horizSpeed > 5.6f) 0.042f else 0.026f
            cameraBobY = sin(weaponBobPhase * 2f) * bobAmp
            if (!isCrouching) {
                footstepTimer -= dt
                if (footstepTimer <= 0f) {
                    footstepTimer = if (horizSpeed > 5.6f) 0.32f else 0.46f
                    audioEngine.playFootstep()
                }
            }
        } else {
            cameraBobY *= max(0f, 1f - dt * 10f)
        }
    }

    private fun getSupportHeight(x: Float, curY: Float, z: Float, r: Float): Float {
        var maxFloor = 0f
        for (b in mission.boxes) {
            if (!b.blocksMovement) continue
            if (x + r > b.minX && x - r < b.maxX && z + r > b.minZ && z - r < b.maxZ) {
                if (b.maxY <= curY + 0.55f && b.maxY > maxFloor) {
                    maxFloor = b.maxY
                }
            }
        }
        return maxFloor
    }

    private fun collidesWithWorld(x: Float, y: Float, z: Float, r: Float): Boolean {
        val playerTop = y + (if (isCrouching) 1.15f else 1.78f)
        for (b in mission.boxes) {
            if (!b.blocksMovement) continue
            if (b.maxY <= y + 0.55f) continue
            if (playerTop <= b.minY) continue
            if (x + r > b.minX && x - r < b.maxX && z + r > b.minZ && z - r < b.maxZ) {
                return true
            }
        }
        return false
    }

    private fun updateCameras(dt: Float) {
        for (cam in cameras) {
            if (!cam.isActive) continue
            cam.currentYawDeg = cam.spec.baseYawDeg +
                sin(elapsedSeconds * cam.spec.sweepSpeed) * cam.spec.sweepAmplitudeDeg

            val dx = playerX - cam.spec.x
            val dz = playerZ - cam.spec.z
            val dist = sqrt(dx * dx + dz * dz)
            if (dist <= cam.spec.range) {
                val toPlayerYaw = Math.toDegrees(atan2(dx.toDouble(), (-dz).toDouble())).toFloat()
                val angleDiff = abs(angleDeltaDeg(cam.currentYawDeg, toPlayerYaw))
                if (angleDiff <= cam.spec.fovDeg * 0.5f &&
                    hasLineOfSight(cam.spec.x, cam.spec.y - 0.1f, cam.spec.z, playerX, playerY + eyeHeight * 0.8f, playerZ)
                ) {
                    cam.detectProgress = (cam.detectProgress + dt * 1.15f).coerceAtMost(1f)
                    if (cam.detectProgress >= 1f) {
                        triggerBaseAlarm("Security camera spotted you! Disable the alarm box!")
                        cam.detectProgress = 0.4f
                    }
                } else {
                    cam.detectProgress = max(0f, cam.detectProgress - dt * 0.6f)
                }
            } else {
                cam.detectProgress = max(0f, cam.detectProgress - dt * 0.6f)
            }
        }
    }

    private fun updateEnemies(dt: Float) {
        for (e in enemies) {
            if (e.hitFlashTimer > 0f) e.hitFlashTimer = max(0f, e.hitFlashTimer - dt)
            if (e.state == EnemyAiState.DEAD) {
                if (e.deathProgress < 1f) {
                    e.deathProgress = min(1f, e.deathProgress + dt * 3.4f)
                    val nx = e.x + e.deathVelX * dt
                    val nz = e.z + e.deathVelZ * dt
                    if (!collidesEnemyWithWorld(nx, e.y, e.z)) e.x = nx
                    if (!collidesEnemyWithWorld(e.x, e.y, nz)) e.z = nz
                    e.deathVelX *= max(0f, 1f - dt * 6f)
                    e.deathVelZ *= max(0f, 1f - dt * 6f)
                }
                continue
            }

            val dx = playerX - e.x
            val dz = playerZ - e.z
            val dist = sqrt(dx * dx + dz * dz)
            val sightRange = when (e.role) {
                EnemyRole.SNIPER -> if (isCrouching) 28f else 42f
                EnemyRole.OFFICER -> if (isCrouching) 18f else 28f
                EnemyRole.GUARD -> if (isCrouching) 15f else 25f
            }

            val toPlayerYaw = Math.toDegrees(atan2(dx.toDouble(), (-dz).toDouble())).toFloat()
            val fovHalf = if (e.state == EnemyAiState.COMBAT) 115f else 52f
            val inFov = abs(angleDeltaDeg(e.yawDeg, toPlayerYaw)) <= fovHalf
            val canSeePlayer = dist <= sightRange && (inFov || dist < 3.2f) &&
                hasLineOfSight(e.x, e.y + 1.55f, e.z, playerX, playerY + eyeHeight * 0.85f, playerZ)

            if (canSeePlayer) {
                e.lastSeenPlayerX = playerX
                e.lastSeenPlayerZ = playerZ
                val detectRate = (1.6f - (dist / sightRange) * 0.9f).coerceAtLeast(0.55f) *
                    (if (isCrouching) 0.72f else 1.1f)
                e.suspicion = min(1f, e.suspicion + dt * detectRate)
                if (e.suspicion >= 1f) {
                    e.state = EnemyAiState.COMBAT
                    e.alertCooldown = 14f
                } else if (e.state == EnemyAiState.PATROL && e.suspicion > 0.3f) {
                    e.state = EnemyAiState.SUSPICIOUS
                    e.alertCooldown = 8f
                }
            } else {
                e.suspicion = max(0f, e.suspicion - dt * 0.25f)
                if (e.state != EnemyAiState.PATROL) {
                    e.alertCooldown -= dt
                    if (e.alertCooldown <= 0f) {
                        e.state = EnemyAiState.PATROL
                    }
                }
            }

            if (alarmActive && dist < 38f && e.state == EnemyAiState.PATROL) {
                e.state = EnemyAiState.SUSPICIOUS
                e.lastSeenPlayerX = playerX
                e.lastSeenPlayerZ = playerZ
                e.alertCooldown = 12f
            }

            when (e.state) {
                EnemyAiState.PATROL -> {
                    if (e.patrolPoints.size > 1) {
                        val target = e.patrolPoints[e.patrolIndex]
                        val moved = moveEnemyToward(e, target.x, target.z, 1.85f, dt)
                        if (!moved) {
                            e.patrolWaitTimer -= dt
                            if (e.patrolWaitTimer <= 0f) {
                                e.patrolIndex = (e.patrolIndex + 1) % e.patrolPoints.size
                                e.patrolWaitTimer = 1.4f
                            }
                        }
                    }
                }
                EnemyAiState.SUSPICIOUS -> {
                    turnEnemyToward(e, e.lastSeenPlayerX, e.lastSeenPlayerZ, 180f, dt)
                    if (dist2D(e.x, e.z, e.lastSeenPlayerX, e.lastSeenPlayerZ) > 3.0f && e.role != EnemyRole.SNIPER) {
                        moveEnemyToward(e, e.lastSeenPlayerX, e.lastSeenPlayerZ, 2.5f, dt)
                    }
                }
                EnemyAiState.COMBAT -> {
                    turnEnemyToward(e, playerX, playerZ, 260f, dt)
                    val desiredRange = if (e.role == EnemyRole.SNIPER) 24f else 10f
                    if (e.role != EnemyRole.SNIPER && (!canSeePlayer || dist > desiredRange)) {
                        moveEnemyToward(e, e.lastSeenPlayerX, e.lastSeenPlayerZ, 3.3f, dt)
                    }
                    if (canSeePlayer) {
                        e.fireCooldown -= dt
                        if (e.fireCooldown <= 0f) {
                            fireEnemyWeapon(e, dist)
                            e.fireCooldown = when (e.role) {
                                EnemyRole.OFFICER -> 0.52f + rng.nextFloat() * 0.28f
                                EnemyRole.SNIPER -> 1.6f + rng.nextFloat() * 0.4f
                                EnemyRole.GUARD -> 0.72f + rng.nextFloat() * 0.45f
                            }
                        }
                    }
                }
                EnemyAiState.DEAD -> Unit
            }
        }
    }

    private fun fireEnemyWeapon(e: EnemyEntity, dist: Float) {
        audioEngine.playEnemyShot(dist)
        val baseHitChance = when (e.role) {
            EnemyRole.SNIPER -> 0.65f
            EnemyRole.OFFICER -> 0.52f
            EnemyRole.GUARD -> 0.40f
        }
        val distPenalty = (dist / 42f).coerceIn(0f, 0.45f)
        val crouchBonus = if (isCrouching) 0.14f else 0f
        val hitChance = (baseHitChance - distPenalty - crouchBonus).coerceIn(0.14f, 0.72f)
        val didHit = rng.nextFloat() < hitChance

        val startX = e.x
        val startY = e.y + 1.38f
        val startZ = e.z

        val endX: Float
        val endY: Float
        val endZ: Float
        if (didHit) {
            endX = playerX
            endY = playerY + eyeHeight * 0.72f
            endZ = playerZ
            val rawDamage = when (e.role) {
                EnemyRole.SNIPER -> 22f
                EnemyRole.OFFICER -> 12f
                EnemyRole.GUARD -> 9f
            }
            applyDamageToPlayer(rawDamage)
        } else {
            val missAngle = (rng.nextFloat() * 2f - 1f) * 1.4f
            endX = playerX + missAngle
            endY = playerY + eyeHeight * (0.4f + rng.nextFloat() * 0.8f)
            endZ = playerZ + (rng.nextFloat() * 2f - 1f) * 1.4f
        }
        tracers.add(BulletTracer(startX, startY, startZ, endX, endY, endZ, 0.11f, 0.11f, true))
    }

    private fun applyDamageToPlayer(rawDmg: Float) {
        if (armor > 0f) {
            val absorbed = min(armor, rawDmg * 0.6f)
            armor -= absorbed
            hp -= (rawDmg - absorbed)
        } else {
            hp -= rawDmg
        }
        damageFlashAlpha = 0.65f
        audioEngine.playPlayerHurt()
        if (hp <= 0f) {
            hp = 0f
            missionResult = MissionResult.KIA
            setAnyaComms("David! Do you copy?! We've lost his vitals...", 6f)
        }
        emitHudSnapshot()
    }

    private fun turnEnemyToward(e: EnemyEntity, tx: Float, tz: Float, degPerSec: Float, dt: Float) {
        val targetYaw = Math.toDegrees(atan2((tx - e.x).toDouble(), (-(tz - e.z)).toDouble())).toFloat()
        val delta = angleDeltaDeg(e.yawDeg, targetYaw)
        val step = (degPerSec * dt).coerceAtMost(abs(delta))
        e.yawDeg = normalizeDeg(e.yawDeg + if (delta >= 0f) step else -step)
    }

    private fun moveEnemyToward(e: EnemyEntity, tx: Float, tz: Float, speed: Float, dt: Float): Boolean {
        val dx = tx - e.x
        val dz = tz - e.z
        val dist = sqrt(dx * dx + dz * dz)
        if (dist < 0.35f) return false
        turnEnemyToward(e, tx, tz, 240f, dt)
        val nx = dx / dist
        val nz = dz / dist
        val nextX = e.x + nx * speed * dt
        val nextZ = e.z + nz * speed * dt
        if (!collidesEnemyWithWorld(nextX, e.y, e.z)) {
            e.x = nextX
        }
        if (!collidesEnemyWithWorld(e.x, e.y, nextZ)) {
            e.z = nextZ
        }
        e.walkPhase += dt * speed * 3.1f
        return true
    }

    private fun collidesEnemyWithWorld(x: Float, y: Float, z: Float): Boolean {
        val r = 0.38f
        for (b in mission.boxes) {
            if (!b.blocksMovement) continue
            if (b.maxY <= y + 0.4f || b.minY >= y + 1.75f) continue
            if (x + r > b.minX && x - r < b.maxX && z + r > b.minZ && z - r < b.maxZ) {
                return true
            }
        }
        return false
    }

    private fun updateTracers(dt: Float) {
        val iter = tracers.iterator()
        while (iter.hasNext()) {
            val t = iter.next()
            t.life -= dt
            if (t.life <= 0f) iter.remove()
        }
    }

    private fun updateParticles(dt: Float) {
        val iter = particles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.life -= dt
            if (p.life <= 0f) {
                iter.remove()
                continue
            }
            p.vy -= p.gravity * dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.z += p.vz * dt
            if (p.y < 0.03f) {
                p.y = 0.03f
                p.vy = abs(p.vy) * 0.35f
                p.vx *= 0.6f
                p.vz *= 0.6f
            }
        }
    }

    private fun updateAmbientWeather(dt: Float) {
        if (mission.environment != MissionEnvironment.SNOWY_TRAINYARD) return
        snowSpawnAccum += dt
        if (snowSpawnAccum >= 0.07f && particles.size < 95) {
            snowSpawnAccum = 0f
            val rx = playerX + (rng.nextFloat() * 2f - 1f) * 18f
            val rz = playerZ + (rng.nextFloat() * 2f - 1f) * 18f
            particles.add(
                Particle(
                    x = rx,
                    y = 6.5f + rng.nextFloat() * 3f,
                    z = rz,
                    vx = (rng.nextFloat() * 2f - 1f) * 0.5f,
                    vy = -1.6f - rng.nextFloat() * 0.6f,
                    vz = (rng.nextFloat() * 2f - 1f) * 0.5f,
                    life = 4.2f,
                    maxLife = 4.2f,
                    size = 0.055f,
                    r = 0.92f, g = 0.96f, b = 1.0f,
                    gravity = 0f,
                    unlit = true,
                ),
            )
        }
    }

    private fun updateAlarm(dt: Float) {
        if (!alarmActive) return
        alarmTimer -= dt
        alarmBeepCooldown -= dt
        if (alarmBeepCooldown <= 0f) {
            alarmBeepCooldown = 0.85f
            audioEngine.playAlarmPulse()
        }
        if (alarmTimer <= 0f) {
            alarmActive = false
            alarmTimer = 0f
        }
    }

    private fun triggerBaseAlarm(reason: String) {
        if (!alarmActive) {
            alarmsTriggered++
            setAnyaComms(reason, 5.5f)
        }
        alarmActive = true
        alarmTimer = 24f
    }

    private fun checkAutoExtraction() {
        if (!areAllPrimaryObjectivesComplete()) return
        val ex = nodes.firstOrNull { it.spec.type == NodeType.EXTRACTION_ZONE } ?: return
        if (dist2D(playerX, playerZ, ex.spec.x, ex.spec.z) < 2.6f) {
            ex.isCompleted = true
            missionResult = MissionResult.VICTORY
            audioEngine.playTerminalHack()
            setAnyaComms("Extraction complete. Mission accomplished, Jones!", 5f)
            emitHudSnapshot()
        }
    }

    private fun setAnyaComms(msg: String, duration: Float) {
        anyaMessage = msg
        anyaMessageTimer = duration
    }

    private fun findNearestInteractable(): InteractiveNodeEntity? {
        var best: InteractiveNodeEntity? = null
        var bestDist = 2.9f
        for (node in nodes) {
            if (node.isCompleted && node.spec.type != NodeType.EXTRACTION_ZONE) continue
            val d = dist2D(playerX, playerZ, node.spec.x, node.spec.z)
            val dy = abs(playerY - node.spec.y)
            if (d < bestDist && dy < 2.2f) {
                bestDist = d
                best = node
            }
        }
        return best
    }

    private fun canActivateObjective(node: InteractiveNodeEntity): Boolean {
        val order = node.spec.objectiveOrder
        if (order <= 1) return true
        return nodes.none {
            it.spec.type == NodeType.OBJECTIVE_TERMINAL &&
                it.spec.objectiveOrder in 1 until order &&
                !it.isCompleted
        }
    }

    private fun areAllPrimaryObjectivesComplete(): Boolean {
        return nodes.none { it.spec.type == NodeType.OBJECTIVE_TERMINAL && !it.isCompleted }
    }

    private fun hasLineOfSight(x1: Float, y1: Float, z1: Float, x2: Float, y2: Float, z2: Float): Boolean {
        val dx = x2 - x1
        val dy = y2 - y1
        val dz = z2 - z1
        val len = sqrt(dx * dx + dy * dy + dz * dz)
        if (len < 0.01f) return true
        val hitDist = raycastWorldBoxes(x1, y1, z1, dx / len, dy / len, dz / len, len, sightOnly = true)
        return hitDist >= len - 0.05f
    }

    private fun raycastWorldBoxes(
        ox: Float, oy: Float, oz: Float,
        dx: Float, dy: Float, dz: Float,
        maxDist: Float,
        sightOnly: Boolean = false,
    ): Float {
        var closest = maxDist
        if (dy < -0.0001f && oy > 0f) {
            val groundT = -oy / dy
            if (groundT > 0f && groundT < closest) closest = groundT
        }
        for (b in mission.boxes) {
            if (sightOnly && !b.blocksSight) continue
            if (!sightOnly && !b.blocksBullets) continue
            val t = rayIntersectsAabb(ox, oy, oz, dx, dy, dz, b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, closest)
            if (t != null && t < closest) {
                closest = t
            }
        }
        return closest
    }

    private fun raycastWorldBoxesWithNormal(
        ox: Float, oy: Float, oz: Float,
        dx: Float, dy: Float, dz: Float,
        maxDist: Float,
    ): WorldRayHit {
        var closest = maxDist
        var nx = 0f
        var ny = 1f
        var nz = 0f
        var hit = false
        if (dy < -0.0001f && oy > 0f) {
            val groundT = -oy / dy
            if (groundT > 0f && groundT < closest) {
                closest = groundT
                nx = 0f; ny = 1f; nz = 0f
                hit = true
            }
        }
        for (b in mission.boxes) {
            if (!b.blocksBullets) continue
            val t = rayIntersectsAabb(ox, oy, oz, dx, dy, dz, b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, closest)
            if (t != null && t < closest) {
                closest = t
                hit = true
                val hx = ox + dx * t
                val hy = oy + dy * t
                val hz = oz + dz * t
                val eps = 0.02f
                when {
                    abs(hx - b.minX) < eps -> { nx = -1f; ny = 0f; nz = 0f }
                    abs(hx - b.maxX) < eps -> { nx = 1f; ny = 0f; nz = 0f }
                    abs(hy - b.minY) < eps -> { nx = 0f; ny = -1f; nz = 0f }
                    abs(hy - b.maxY) < eps -> { nx = 0f; ny = 1f; nz = 0f }
                    abs(hz - b.minZ) < eps -> { nx = 0f; ny = 0f; nz = -1f }
                    else -> { nx = 0f; ny = 0f; nz = 1f }
                }
            }
        }
        return WorldRayHit(closest, nx, ny, nz, hit)
    }

    private fun rayIntersectsAabb(
        ox: Float, oy: Float, oz: Float,
        dx: Float, dy: Float, dz: Float,
        minX: Float, minY: Float, minZ: Float,
        maxX: Float, maxY: Float, maxZ: Float,
        maxT: Float,
    ): Float? {
        var tMin = 0f
        var tMax = maxT

        if (abs(dx) < 1e-6f) {
            if (ox < minX || ox > maxX) return null
        } else {
            val invD = 1f / dx
            var t1 = (minX - ox) * invD
            var t2 = (maxX - ox) * invD
            if (t1 > t2) { val tmp = t1; t1 = t2; t2 = tmp }
            tMin = max(tMin, t1)
            tMax = min(tMax, t2)
            if (tMin > tMax) return null
        }
        if (abs(dy) < 1e-6f) {
            if (oy < minY || oy > maxY) return null
        } else {
            val invD = 1f / dy
            var t1 = (minY - oy) * invD
            var t2 = (maxY - oy) * invD
            if (t1 > t2) { val tmp = t1; t1 = t2; t2 = tmp }
            tMin = max(tMin, t1)
            tMax = min(tMax, t2)
            if (tMin > tMax) return null
        }
        if (abs(dz) < 1e-6f) {
            if (oz < minZ || oz > maxZ) return null
        } else {
            val invD = 1f / dz
            var t1 = (minZ - oz) * invD
            var t2 = (maxZ - oz) * invD
            if (t1 > t2) { val tmp = t1; t1 = t2; t2 = tmp }
            tMin = max(tMin, t1)
            tMax = min(tMax, t2)
            if (tMin > tMax) return null
        }
        return tMin
    }

    private fun computeBinocularsTarget(): Pair<Float?, String?> {
        if (!binocularsActive) return null to null
        val yawRad = Math.toRadians(playerYawDeg.toDouble())
        val pitchRad = Math.toRadians((playerPitchDeg + recoilPitchOffset).toDouble())
        val dirX = (sin(yawRad) * cos(pitchRad)).toFloat()
        val dirY = sin(pitchRad).toFloat()
        val dirZ = (-cos(yawRad) * cos(pitchRad)).toFloat()
        val eyeX = playerX
        val eyeY = playerY + eyeHeight
        val eyeZ = playerZ

        val worldHit = raycastWorldBoxes(eyeX, eyeY, eyeZ, dirX, dirY, dirZ, 140f)
        var bestDist = worldHit
        var label: String? = null
        for (e in enemies) {
            if (e.state == EnemyAiState.DEAD) continue
            val t = rayIntersectsAabb(
                eyeX, eyeY, eyeZ, dirX, dirY, dirZ,
                e.x - 0.55f, e.y, e.z - 0.55f,
                e.x + 0.55f, e.y + 1.9f, e.z + 0.55f,
                bestDist,
            )
            if (t != null) {
                bestDist = t
                label = "${e.role.name} (${e.state.name})"
            }
        }
        for (cam in cameras) {
            if (cam.isDestroyed) continue
            val t = rayIntersectsAabb(
                eyeX, eyeY, eyeZ, dirX, dirY, dirZ,
                cam.spec.x - 0.5f, cam.spec.y - 0.5f, cam.spec.z - 0.5f,
                cam.spec.x + 0.5f, cam.spec.y + 0.5f, cam.spec.z + 0.5f,
                bestDist,
            )
            if (t != null) {
                bestDist = t
                label = if (cam.isActive) "CCTV CAMERA (ACTIVE)" else "CCTV CAMERA (OFFLINE)"
            }
        }
        return bestDist to label
    }

    fun emitHudSnapshot() {
        if (!::mission.isInitialized) return
        val near = findNearestInteractable()
        val highestAlert = when {
            enemies.any { it.state == EnemyAiState.COMBAT } -> AlertLevel.COMBAT
            enemies.any { it.state == EnemyAiState.SUSPICIOUS } -> AlertLevel.SUSPICIOUS
            else -> AlertLevel.CLEAR
        }
        val allObjDone = areAllPrimaryObjectivesComplete()
        var foundCurrent = false
        val objectiveUiList = nodes
            .filter { it.spec.type == NodeType.OBJECTIVE_TERMINAL || it.spec.type == NodeType.EXTRACTION_ZONE }
            .sortedBy { if (it.spec.type == NodeType.EXTRACTION_ZONE) 999 else it.spec.objectiveOrder }
            .map { node ->
                val isExtraction = node.spec.type == NodeType.EXTRACTION_ZONE
                val isCurrent = if (!node.isCompleted && !foundCurrent && (!isExtraction || allObjDone)) {
                    foundCurrent = true
                    true
                } else false
                ObjectiveUi(
                    id = node.spec.id,
                    title = node.spec.objectiveTitle ?: node.spec.label,
                    completed = node.isCompleted,
                    isCurrent = isCurrent,
                    isExtraction = isExtraction,
                )
            }

        val (binoDist, binoLabel) = computeBinocularsTarget()
        val slots = unlockedWeapons.map { w ->
            WeaponSlotUi(
                weapon = w,
                ammoInMag = magAmmo[w] ?: 0,
                reserveAmmo = reserveAmmo[w] ?: 0,
                selected = w == currentWeapon,
            )
        }

        _hudState.value = HudSnapshot(
            missionId = mission.id,
            missionTitle = mission.title,
            missionCodeName = mission.codeName,
            mapHalfExtent = mission.mapHalfExtent,
            hp = hp,
            maxHp = maxHp,
            armor = armor,
            maxArmor = maxArmor,
            medkits = medkits,
            isCrouching = isCrouching,
            isScoped = isScoped,
            binocularsActive = binocularsActive,
            zoomLevel = zoomLevel,
            binocularsTargetDistance = binoDist,
            binocularsTargetLabel = binoLabel,
            playerX = playerX,
            playerZ = playerZ,
            playerYawDeg = playerYawDeg,
            currentWeapon = currentWeapon,
            ammoInMag = magAmmo[currentWeapon] ?: 0,
            reserveAmmo = reserveAmmo[currentWeapon] ?: 0,
            isReloading = isReloading,
            reloadProgress = if (isReloading && currentWeapon.reloadDuration > 0f) {
                1f - (reloadTimer / currentWeapon.reloadDuration).coerceIn(0f, 1f)
            } else 0f,
            weaponSlots = slots,
            alarmActive = alarmActive,
            alarmRemainingSec = alarmTimer.toInt(),
            alertLevel = highestAlert,
            objectives = objectiveUiList,
            nearbyPrompt = near?.spec?.label,
            nearbyNodeId = near?.spec?.id,
            anyaMessage = anyaMessage,
            hitMarkerActive = hitMarkerTimer > 0f,
            headshotMarker = headshotMarker,
            damageFlashAlpha = damageFlashAlpha,
            elapsedSeconds = elapsedSeconds,
            kills = kills,
            headshots = headshots,
            alarmsTriggered = alarmsTriggered,
            shotsFired = shotsFired,
            shotsHit = shotsHit,
            fps = currentFps,
            missionResult = missionResult,
            radarEnemies = enemies.filter { it.state != EnemyAiState.DEAD }.map {
                RadarBlip(it.x, it.z, it.yawDeg, it.state)
            },
            radarCameras = cameras.filter { !it.isDestroyed }.map {
                RadarBlip(it.spec.x, it.spec.z, it.currentYawDeg, isActive = it.isActive)
            },
            radarNodes = nodes.map {
                RadarNodeBlip(it.spec.x, it.spec.z, it.spec.type, it.isCompleted, it.spec.label)
            },
        )
    }

    private fun dist2D(x1: Float, z1: Float, x2: Float, z2: Float): Float {
        val dx = x1 - x2
        val dz = z1 - z2
        return sqrt(dx * dx + dz * dz)
    }

    private fun normalizeDeg(deg: Float): Float {
        var d = deg % 360f
        if (d < 0f) d += 360f
        return d
    }

    private fun angleDeltaDeg(from: Float, to: Float): Float {
        var d = (to - from) % 360f
        if (d > 180f) d -= 360f
        if (d < -180f) d += 360f
        return d
    }
}
