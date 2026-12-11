package com.example.game

import androidx.compose.runtime.Immutable

enum class WeaponType(
    val displayName: String,
    val shortName: String,
    val damage: Float,
    val headshotMultiplier: Float,
    val fireCooldown: Float,
    val magSize: Int,
    val defaultReserve: Int,
    val reloadDuration: Float,
    val noiseRadius: Float,
    val baseSpreadDeg: Float,
    val range: Float,
    val isAutomatic: Boolean,
    val isSuppressed: Boolean,
    val hasScope: Boolean,
    val isMelee: Boolean,
) {
    KNIFE(
        displayName = "Combat Knife",
        shortName = "KNIFE",
        damage = 85f,
        headshotMultiplier = 1.5f,
        fireCooldown = 0.45f,
        magSize = 0,
        defaultReserve = 0,
        reloadDuration = 0f,
        noiseRadius = 1.8f,
        baseSpreadDeg = 0f,
        range = 2.7f,
        isAutomatic = false,
        isSuppressed = true,
        hasScope = false,
        isMelee = true,
    ),
    MP5SD(
        displayName = "MP5SD3 Suppressed",
        shortName = "MP5SD",
        damage = 25f,
        headshotMultiplier = 2.1f,
        fireCooldown = 0.105f,
        magSize = 30,
        defaultReserve = 120,
        reloadDuration = 1.45f,
        noiseRadius = 3.0f,
        baseSpreadDeg = 1.4f,
        range = 55f,
        isAutomatic = true,
        isSuppressed = true,
        hasScope = false,
        isMelee = false,
    ),
    GLOCK(
        displayName = "Glock 17 9mm",
        shortName = "GLOCK",
        damage = 30f,
        headshotMultiplier = 2.2f,
        fireCooldown = 0.24f,
        magSize = 17,
        defaultReserve = 68,
        reloadDuration = 1.15f,
        noiseRadius = 15f,
        baseSpreadDeg = 1.6f,
        range = 48f,
        isAutomatic = false,
        isSuppressed = false,
        hasScope = false,
        isMelee = false,
    ),
    AK47(
        displayName = "AK-47 Assault",
        shortName = "AK-47",
        damage = 38f,
        headshotMultiplier = 2.3f,
        fireCooldown = 0.13f,
        magSize = 30,
        defaultReserve = 120,
        reloadDuration = 1.75f,
        noiseRadius = 25f,
        baseSpreadDeg = 2.1f,
        range = 75f,
        isAutomatic = true,
        isSuppressed = false,
        hasScope = false,
        isMelee = false,
    ),
    DRAGUNOV(
        displayName = "Dragunov SVD",
        shortName = "SVD",
        damage = 96f,
        headshotMultiplier = 2.5f,
        fireCooldown = 0.78f,
        magSize = 10,
        defaultReserve = 30,
        reloadDuration = 2.0f,
        noiseRadius = 32f,
        baseSpreadDeg = 0.2f,
        range = 135f,
        isAutomatic = false,
        isSuppressed = false,
        hasScope = true,
        isMelee = false,
    ),
}

enum class BoxMaterial {
    CONCRETE_WALL,
    WAREHOUSE_METAL,
    WOOD_CRATE,
    TRAIN_CAR,
    BUNKER_DARK,
    SAND_BARRIER,
    RADAR_METAL,
    FENCE_POST,
    SNOW_ROOF,
    WATCHTOWER_PILLAR,
    HELIPAD_PAD,
    RUNWAY_ASPHALT,
}

data class Vec2(val x: Float, val z: Float)

data class WorldBox(
    val id: String,
    val minX: Float,
    val minY: Float,
    val minZ: Float,
    val maxX: Float,
    val maxY: Float,
    val maxZ: Float,
    val material: BoxMaterial,
    val blocksSight: Boolean = true,
    val blocksMovement: Boolean = true,
    val blocksBullets: Boolean = true,
) {
    val centerX: Float get() = (minX + maxX) * 0.5f
    val centerY: Float get() = (minY + maxY) * 0.5f
    val centerZ: Float get() = (minZ + maxZ) * 0.5f
    val sizeX: Float get() = maxX - minX
    val sizeY: Float get() = maxY - minY
    val sizeZ: Float get() = maxZ - minZ
}

enum class EnemyRole {
    GUARD,
    OFFICER,
    SNIPER,
}

enum class EnemyAiState {
    PATROL,
    SUSPICIOUS,
    COMBAT,
    DEAD,
}

data class EnemySpec(
    val id: String,
    val role: EnemyRole,
    val patrolPoints: List<Vec2>,
    val initialYawDeg: Float = 0f,
    val spawnY: Float = 0f,
)

class EnemyEntity(
    val id: String,
    val role: EnemyRole,
    val patrolPoints: List<Vec2>,
    var x: Float,
    var y: Float,
    var z: Float,
    var yawDeg: Float,
) {
    val maxHp: Float = when (role) {
        EnemyRole.GUARD -> 85f
        EnemyRole.OFFICER -> 115f
        EnemyRole.SNIPER -> 75f
    }
    var hp: Float = maxHp
    var state: EnemyAiState = EnemyAiState.PATROL
    var patrolIndex: Int = 0
    var patrolWaitTimer: Float = 0f
    var suspicion: Float = 0f
    var alertCooldown: Float = 0f
    var fireCooldown: Float = 0.6f
    var lastSeenPlayerX: Float = x
    var lastSeenPlayerZ: Float = z
    var hitFlashTimer: Float = 0f
    var walkPhase: Float = 0f
    var deathProgress: Float = 0f
    var deathVelX: Float = 0f
    var deathVelZ: Float = 0f
    var deathFallDirDeg: Float = 0f
}

data class CameraSpec(
    val id: String,
    val x: Float,
    val y: Float,
    val z: Float,
    val baseYawDeg: Float,
    val sweepAmplitudeDeg: Float = 45f,
    val sweepSpeed: Float = 0.8f,
    val range: Float = 17f,
    val fovDeg: Float = 48f,
)

class SecurityCameraEntity(
    val spec: CameraSpec,
) {
    var currentYawDeg: Float = spec.baseYawDeg
    var isDestroyed: Boolean = false
    var isDisabledByHack: Boolean = false
    var detectProgress: Float = 0f
    val isActive: Boolean get() = !isDestroyed && !isDisabledByHack
}

enum class NodeType {
    ALARM_BOX,
    OBJECTIVE_TERMINAL,
    MEDKIT_CRATE,
    AMMO_CRATE,
    ARMOR_VEST,
    EXTRACTION_ZONE,
}

data class InteractiveNodeSpec(
    val id: String,
    val type: NodeType,
    val label: String,
    val objectiveTitle: String? = null,
    val objectiveOrder: Int = 0,
    val x: Float,
    val y: Float,
    val z: Float,
    val anyaOnComplete: String? = null,
)

class InteractiveNodeEntity(
    val spec: InteractiveNodeSpec,
) {
    var isCompleted: Boolean = false
}

data class BulletTracer(
    val startX: Float,
    val startY: Float,
    val startZ: Float,
    val endX: Float,
    val endY: Float,
    val endZ: Float,
    var life: Float,
    val maxLife: Float,
    val isEnemy: Boolean,
)

class Particle(
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    var life: Float,
    val maxLife: Float,
    var size: Float,
    val r: Float,
    val g: Float,
    val b: Float,
    val gravity: Float,
    val unlit: Boolean = true,
)

enum class MissionEnvironment {
    SNOWY_TRAINYARD,
    HIGHLAND_SAM_BASE,
    FOGGY_AIRBASE,
    NIGHT_MISSILE_SILO,
}

data class MissionConfig(
    val id: Int,
    val codeName: String,
    val title: String,
    val location: String,
    val environment: MissionEnvironment,
    val briefingText: String,
    val initialAnyaComms: String,
    val mapHalfExtent: Float,
    val playerStartX: Float,
    val playerStartZ: Float,
    val playerStartYawDeg: Float,
    val startingWeapons: List<WeaponType>,
    val boxes: List<WorldBox>,
    val enemies: List<EnemySpec>,
    val cameras: List<CameraSpec>,
    val nodes: List<InteractiveNodeSpec>,
)

enum class AlertLevel {
    CLEAR,
    SUSPICIOUS,
    COMBAT,
}

enum class MissionResult {
    PLAYING,
    VICTORY,
    KIA,
}

@Immutable
data class ObjectiveUi(
    val id: String,
    val title: String,
    val completed: Boolean,
    val isCurrent: Boolean,
    val isExtraction: Boolean,
)

@Immutable
data class WeaponSlotUi(
    val weapon: WeaponType,
    val ammoInMag: Int,
    val reserveAmmo: Int,
    val selected: Boolean,
)

@Immutable
data class RadarBlip(
    val x: Float,
    val z: Float,
    val yawDeg: Float,
    val state: EnemyAiState = EnemyAiState.PATROL,
    val isActive: Boolean = true,
)

@Immutable
data class RadarNodeBlip(
    val x: Float,
    val z: Float,
    val type: NodeType,
    val completed: Boolean,
    val label: String,
)

@Immutable
data class HudSnapshot(
    val missionId: Int = 1,
    val missionTitle: String = "",
    val missionCodeName: String = "",
    val mapHalfExtent: Float = 60f,
    val hp: Float = 100f,
    val maxHp: Float = 100f,
    val armor: Float = 100f,
    val maxArmor: Float = 100f,
    val medkits: Int = 2,
    val isCrouching: Boolean = false,
    val isScoped: Boolean = false,
    val binocularsActive: Boolean = false,
    val zoomLevel: Int = 1,
    val binocularsTargetDistance: Float? = null,
    val binocularsTargetLabel: String? = null,
    val playerX: Float = 0f,
    val playerZ: Float = 0f,
    val playerYawDeg: Float = 0f,
    val currentWeapon: WeaponType = WeaponType.MP5SD,
    val ammoInMag: Int = 30,
    val reserveAmmo: Int = 120,
    val isReloading: Boolean = false,
    val reloadProgress: Float = 0f,
    val weaponSlots: List<WeaponSlotUi> = emptyList(),
    val alarmActive: Boolean = false,
    val alarmRemainingSec: Int = 0,
    val alertLevel: AlertLevel = AlertLevel.CLEAR,
    val objectives: List<ObjectiveUi> = emptyList(),
    val nearbyPrompt: String? = null,
    val nearbyNodeId: String? = null,
    val anyaMessage: String = "",
    val hitMarkerActive: Boolean = false,
    val headshotMarker: Boolean = false,
    val damageFlashAlpha: Float = 0f,
    val elapsedSeconds: Float = 0f,
    val kills: Int = 0,
    val headshots: Int = 0,
    val alarmsTriggered: Int = 0,
    val shotsFired: Int = 0,
    val shotsHit: Int = 0,
    val fps: Int = 60,
    val missionResult: MissionResult = MissionResult.PLAYING,
    val radarEnemies: List<RadarBlip> = emptyList(),
    val radarCameras: List<RadarBlip> = emptyList(),
    val radarNodes: List<RadarNodeBlip> = emptyList(),
)
