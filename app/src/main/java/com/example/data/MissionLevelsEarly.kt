package com.example.data

import com.example.game.BoxMaterial
import com.example.game.CameraSpec
import com.example.game.EnemyRole
import com.example.game.EnemySpec
import com.example.game.InteractiveNodeSpec
import com.example.game.MissionConfig
import com.example.game.MissionEnvironment
import com.example.game.NodeType
import com.example.game.Vec2
import com.example.game.WeaponType
import com.example.game.WorldBox

internal fun buildTrainyardMission(): MissionConfig {
    val boxes = mutableListOf<WorldBox>()
    val half = 54f
    addPerimeterWalls(boxes, half, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "guardhouse", -12f, 22f, 8f, 7f, 3.4f, DoorSide.EAST, BoxMaterial.CONCRETE_WALL, BoxMaterial.SNOW_ROOF)
    addBuildingWithDoor(boxes, "warehouse_nw", -18f, -16f, 16f, 14f, 5.2f, DoorSide.SOUTH, BoxMaterial.WAREHOUSE_METAL, BoxMaterial.SNOW_ROOF)
    addBuildingWithDoor(boxes, "comms_east", 22f, -12f, 12f, 10f, 4.0f, DoorSide.WEST, BoxMaterial.BUNKER_DARK, BoxMaterial.SNOW_ROOF)
    boxes += WorldBox("train_1", -3f, 0f, -6f, 3f, 3.2f, 10f, BoxMaterial.TRAIN_CAR)
    boxes += WorldBox("train_2", -3f, 0f, -24f, 3f, 3.2f, -10f, BoxMaterial.TRAIN_CAR)
    addWatchtower(boxes, "wt_1", 15f, 14f)
    addCrate(boxes, "c1", -6f, 28f, 1.5f)
    addCrate(boxes, "c2", 8f, 22f, 1.4f)
    addCrate(boxes, "c3", -11f, 4f, 1.6f)
    addCrate(boxes, "c4", 10f, -2f, 1.5f)
    boxes += WorldBox("sand_1", 6f, 0f, 30f, 13f, 1.15f, 31.2f, BoxMaterial.SAND_BARRIER)
    boxes += WorldBox("sand_2", -14f, 0f, 12f, -7f, 1.15f, 13.2f, BoxMaterial.SAND_BARRIER)
    boxes += WorldBox("helipad", 26f, 0f, -38f, 34f, 0.25f, -30f, BoxMaterial.HELIPAD_PAD)

    return MissionConfig(
        id = 1, codeName = "MISSION 01", title = "Trainyard",
        location = "Northern Border Freight Depot",
        environment = MissionEnvironment.SNOWY_TRAINYARD,
        briefingText = "Infiltrate the Soviet-era border freight yard. Neutralize or bypass the guardhouse alarm, download the stolen avionics manifest in the NW warehouse, upload Anya's tracer at the eastern bunker, and reach the extraction helipad.",
        initialAnyaComms = "Jones, you're inside the trainyard perimeter. Stay quiet with your MP5SD3 and check the guardhouse alarm box.",
        mapHalfExtent = half, playerStartX = 0f, playerStartZ = 42f, playerStartYawDeg = 0f,
        startingWeapons = listOf(WeaponType.KNIFE, WeaponType.MP5SD, WeaponType.GLOCK, WeaponType.AK47),
        boxes = boxes,
        enemies = listOf(
            EnemySpec("e1", EnemyRole.GUARD, listOf(Vec2(-6f, 24f), Vec2(-6f, 14f)), 0f),
            EnemySpec("e2", EnemyRole.GUARD, listOf(Vec2(8f, 18f), Vec2(18f, 18f)), 270f),
            EnemySpec("e3", EnemyRole.SNIPER, listOf(Vec2(15f, 14f)), 215f, spawnY = 4.0f),
            EnemySpec("e4", EnemyRole.GUARD, listOf(Vec2(-15f, -4f), Vec2(-6f, -4f)), 180f),
            EnemySpec("e5", EnemyRole.OFFICER, listOf(Vec2(-18f, -18f), Vec2(-14f, -14f)), 180f),
            EnemySpec("e6", EnemyRole.GUARD, listOf(Vec2(8f, -10f), Vec2(8f, -24f)), 270f),
            EnemySpec("e7", EnemyRole.OFFICER, listOf(Vec2(22f, -14f), Vec2(19f, -10f)), 270f),
            EnemySpec("e8", EnemyRole.GUARD, listOf(Vec2(16f, -32f), Vec2(28f, -28f)), 180f),
        ),
        cameras = listOf(
            CameraSpec("cam1", -11f, 3.2f, 18.2f, 135f, 40f),
            CameraSpec("cam2", -11f, 3.6f, -8.6f, 180f, 45f),
            CameraSpec("cam3", 15.6f, 3.5f, -12f, 270f, 42f),
        ),
        nodes = listOf(
            InteractiveNodeSpec("alarm_1", NodeType.ALARM_BOX, "HACK ALARM JUNCTION", x = -7.6f, y = 0f, z = 22f, anyaOnComplete = "Guardhouse alarm loop disabled."),
            InteractiveNodeSpec("obj_1", NodeType.OBJECTIVE_TERMINAL, "ACCESS RAIL MANIFEST", "Download freight manifest in NW Warehouse", 1, -19f, 0f, -19f, "Manifest downloaded. Head to the East Comms Bunker."),
            InteractiveNodeSpec("obj_2", NodeType.OBJECTIVE_TERMINAL, "UPLOAD SATELLITE VIRUS", "Hack Command Bunker terminal (East)", 2, 24f, 0f, -12f, "Uplink complete! Extract at the NE helipad."),
            InteractiveNodeSpec("extract_1", NodeType.EXTRACTION_ZONE, "EXTRACT AT HELIPAD", "Reach NE Extraction Helipad", 3, 30f, 0.25f, -34f),
            InteractiveNodeSpec("med_1", NodeType.MEDKIT_CRATE, "PICK UP MEDKIT", x = -10f, y = 0f, z = 23f),
            InteractiveNodeSpec("ammo_1", NodeType.AMMO_CRATE, "RESUPPLY AMMO", x = -14f, y = 0f, z = -13f),
            InteractiveNodeSpec("armor_1", NodeType.ARMOR_VEST, "EQUIP KEVLAR VEST", x = 14f, y = 0f, z = 12f),
        ),
    )
}

internal fun buildSamBaseMission(): MissionConfig {
    val boxes = mutableListOf<WorldBox>()
    val half = 60f
    addPerimeterWalls(boxes, half, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "sam_ctrl", -24f, 0f, 14f, 12f, 4.2f, DoorSide.EAST, BoxMaterial.BUNKER_DARK, BoxMaterial.CONCRETE_WALL)
    boxes += WorldBox("sam_pad_a", -28f, 0f, -34f, -18f, 0.4f, -24f, BoxMaterial.HELIPAD_PAD)
    boxes += WorldBox("sam_launcher_a", -25f, 0.4f, -31f, -21f, 2.8f, -27f, BoxMaterial.RADAR_METAL)
    boxes += WorldBox("sam_pad_b", 18f, 0f, -34f, 28f, 0.4f, -24f, BoxMaterial.HELIPAD_PAD)
    boxes += WorldBox("sam_launcher_b", 21f, 0.4f, -31f, 25f, 2.8f, -27f, BoxMaterial.RADAR_METAL)
    addBuildingWithDoor(boxes, "barracks", 24f, 8f, 12f, 12f, 4.0f, DoorSide.WEST, BoxMaterial.WAREHOUSE_METAL, BoxMaterial.CONCRETE_WALL)
    boxes += WorldBox("radar_base", -3f, 0f, -14f, 3f, 4.5f, -8f, BoxMaterial.RADAR_METAL)
    boxes += WorldBox("radar_dish", -4.5f, 4.5f, -12.5f, 4.5f, 7.0f, -9.5f, BoxMaterial.RADAR_METAL)
    addWatchtower(boxes, "wt_sam1", -10f, 20f)
    addWatchtower(boxes, "wt_sam2", 14f, -14f)
    addCrate(boxes, "sc1", -8f, 30f, 1.5f)
    addCrate(boxes, "sc2", 8f, 26f, 1.6f)
    addCrate(boxes, "sc3", 0f, 6f, 1.7f)
    boxes += WorldBox("sand_sam1", -14f, 0f, 14f, -4f, 1.2f, 15.2f, BoxMaterial.SAND_BARRIER)
    boxes += WorldBox("sand_sam2", 6f, 0f, 0f, 15f, 1.2f, 1.2f, BoxMaterial.SAND_BARRIER)

    return MissionConfig(
        id = 2, codeName = "MISSION 02", title = "SAM Base",
        location = "Highland Air Defense Sector",
        environment = MissionEnvironment.HIGHLAND_SAM_BASE,
        briefingText = "Two SAM missile batteries are blocking NATO extraction aircraft. Use your Dragunov SVD against tower snipers, disable the West Radar Control computer, sabotage both SAM launchers, and escape via the north gate.",
        initialAnyaComms = "Watch those towers, Jones — enemy snipers have elevation. Take them out with your Dragunov.",
        mapHalfExtent = half, playerStartX = 0f, playerStartZ = 48f, playerStartYawDeg = 0f,
        startingWeapons = listOf(WeaponType.KNIFE, WeaponType.MP5SD, WeaponType.AK47, WeaponType.DRAGUNOV),
        boxes = boxes,
        enemies = listOf(
            EnemySpec("s1", EnemyRole.GUARD, listOf(Vec2(-6f, 28f), Vec2(6f, 28f)), 180f),
            EnemySpec("s2", EnemyRole.SNIPER, listOf(Vec2(-10f, 20f)), 170f, spawnY = 4.0f),
            EnemySpec("s3", EnemyRole.GUARD, listOf(Vec2(-14f, 6f), Vec2(-14f, -8f)), 90f),
            EnemySpec("s4", EnemyRole.OFFICER, listOf(Vec2(-25f, 1f), Vec2(-22f, -2f)), 90f),
            EnemySpec("s5", EnemyRole.GUARD, listOf(Vec2(14f, 14f), Vec2(14f, 2f)), 270f),
            EnemySpec("s6", EnemyRole.SNIPER, listOf(Vec2(14f, -14f)), 195f, spawnY = 4.0f),
            EnemySpec("s7", EnemyRole.GUARD, listOf(Vec2(-20f, -22f), Vec2(-12f, -26f)), 180f),
            EnemySpec("s8", EnemyRole.OFFICER, listOf(Vec2(20f, -20f), Vec2(14f, -28f)), 180f),
            EnemySpec("s9", EnemyRole.GUARD, listOf(Vec2(0f, -38f), Vec2(8f, -38f)), 180f),
        ),
        cameras = listOf(
            CameraSpec("cam_s1", -16.6f, 3.6f, 0f, 90f, 45f),
            CameraSpec("cam_s2", 17.6f, 3.5f, 8f, 270f, 42f),
            CameraSpec("cam_s3", 0f, 4.2f, -7.6f, 180f, 55f),
        ),
        nodes = listOf(
            InteractiveNodeSpec("sam_alarm", NodeType.ALARM_BOX, "DISABLE SAM ALARM GRID", x = 17.5f, y = 0f, z = 12f, anyaOnComplete = "Barracks alarm disabled."),
            InteractiveNodeSpec("sam_obj1", NodeType.OBJECTIVE_TERMINAL, "SABOTAGE RADAR MAINFRAME", "Disable West Radar Control Computer", 1, -26f, 0f, 0f, "Radar scrambled! Sabotage both SAM batteries."),
            InteractiveNodeSpec("sam_obj2", NodeType.OBJECTIVE_TERMINAL, "SABOTAGE SAM BATTERY A", "Override NW SAM Launcher", 2, -20.5f, 0.4f, -29f, "Battery Alpha offline."),
            InteractiveNodeSpec("sam_obj3", NodeType.OBJECTIVE_TERMINAL, "SABOTAGE SAM BATTERY B", "Override NE SAM Launcher", 3, 20.5f, 0.4f, -29f, "All SAMs offline! Escape through the north gate."),
            InteractiveNodeSpec("sam_extract", NodeType.EXTRACTION_ZONE, "ESCAPE NORTH GATE", "Reach Northern Extraction Point", 4, 0f, 0f, -49f),
            InteractiveNodeSpec("sam_med1", NodeType.MEDKIT_CRATE, "PICK UP MEDKIT", x = 23f, y = 0f, z = 6f),
            InteractiveNodeSpec("sam_ammo1", NodeType.AMMO_CRATE, "RESUPPLY AMMO", x = -22f, y = 0f, z = 4f),
            InteractiveNodeSpec("sam_armor", NodeType.ARMOR_VEST, "EQUIP KEVLAR VEST", x = 25f, y = 0f, z = 11f),
        ),
    )
}

internal fun buildAirbaseMission(): MissionConfig {
    val boxes = mutableListOf<WorldBox>()
    val half = 62f
    addPerimeterWalls(boxes, half, BoxMaterial.CONCRETE_WALL)
    boxes += WorldBox("runway", -8f, 0f, -48f, 8f, 0.08f, 48f, BoxMaterial.RUNWAY_ASPHALT, blocksMovement = false, blocksSight = false, blocksBullets = false)
    addBuildingWithDoor(boxes, "hangar_w", -26f, -8f, 18f, 16f, 6.0f, DoorSide.EAST, BoxMaterial.WAREHOUSE_METAL, BoxMaterial.WAREHOUSE_METAL)
    addBuildingWithDoor(boxes, "hangar_e", 26f, 8f, 18f, 16f, 6.0f, DoorSide.WEST, BoxMaterial.WAREHOUSE_METAL, BoxMaterial.WAREHOUSE_METAL)
    addBuildingWithDoor(boxes, "atc_tower", 24f, -28f, 10f, 10f, 7.0f, DoorSide.SOUTH, BoxMaterial.CONCRETE_WALL, BoxMaterial.BUNKER_DARK)
    addWatchtower(boxes, "wt_air1", -14f, 22f)
    addWatchtower(boxes, "wt_air2", 14f, -14f)
    addCrate(boxes, "ac1", -12f, 34f, 1.5f)
    addCrate(boxes, "ac2", 12f, 28f, 1.5f)
    addCrate(boxes, "ac3", -12f, -2f, 1.6f)
    addCrate(boxes, "ac4", 12f, 6f, 1.6f)
    boxes += WorldBox("fuel_tank_1", -34f, 0f, 20f, -26f, 2.8f, 28f, BoxMaterial.TRAIN_CAR)
    boxes += WorldBox("helipad_air", -34f, 0f, -44f, -24f, 0.25f, -34f, BoxMaterial.HELIPAD_PAD)

    return MissionConfig(
        id = 3, codeName = "MISSION 03", title = "Military Airbase",
        location = "Krasnaya Fogged Airfield",
        environment = MissionEnvironment.FOGGY_AIRBASE,
        briefingText = "Cross the fog-shrouded runway, sweep both hangars for the stolen guidance crate, hack the ATC control tower for flight codes, and exfiltrate via the northwest helipad.",
        initialAnyaComms = "Visibility is low on the tarmac, Jones. Use your Binoculars to spot guard patrols before crossing.",
        mapHalfExtent = half, playerStartX = 0f, playerStartZ = 50f, playerStartYawDeg = 0f,
        startingWeapons = listOf(WeaponType.KNIFE, WeaponType.MP5SD, WeaponType.GLOCK, WeaponType.AK47, WeaponType.DRAGUNOV),
        boxes = boxes,
        enemies = listOf(
            EnemySpec("a1", EnemyRole.GUARD, listOf(Vec2(-6f, 32f), Vec2(6f, 32f)), 180f),
            EnemySpec("a2", EnemyRole.SNIPER, listOf(Vec2(-14f, 22f)), 150f, spawnY = 4.0f),
            EnemySpec("a3", EnemyRole.GUARD, listOf(Vec2(14f, 12f), Vec2(14f, -2f)), 270f),
            EnemySpec("a4", EnemyRole.OFFICER, listOf(Vec2(26f, 8f), Vec2(21f, 8f)), 270f),
            EnemySpec("a5", EnemyRole.GUARD, listOf(Vec2(-14f, -6f), Vec2(-14f, -18f)), 90f),
            EnemySpec("a6", EnemyRole.OFFICER, listOf(Vec2(-28f, -8f), Vec2(-23f, -8f)), 90f),
            EnemySpec("a7", EnemyRole.SNIPER, listOf(Vec2(14f, -14f)), 210f, spawnY = 4.0f),
            EnemySpec("a8", EnemyRole.OFFICER, listOf(Vec2(24f, -28f), Vec2(22f, -25f)), 180f),
            EnemySpec("a9", EnemyRole.GUARD, listOf(Vec2(-12f, -36f), Vec2(4f, -36f)), 180f),
        ),
        cameras = listOf(
            CameraSpec("cam_a1", 16.5f, 4.2f, 8f, 270f, 45f),
            CameraSpec("cam_a2", -16.5f, 4.2f, -8f, 90f, 45f),
            CameraSpec("cam_a3", 24f, 4.5f, -22.6f, 180f, 48f),
        ),
        nodes = listOf(
            InteractiveNodeSpec("air_alarm", NodeType.ALARM_BOX, "CUT RUNWAY ALARM CIRCUIT", x = -25.5f, y = 0f, z = 24f, anyaOnComplete = "Runway perimeter sensors muted."),
            InteractiveNodeSpec("air_obj1", NodeType.OBJECTIVE_TERMINAL, "SEARCH HANGAR 2 LOGS", "Check East Hangar Flight Logs", 1, 29f, 0f, 8f, "Not here — check Hangar 1 across the runway!"),
            InteractiveNodeSpec("air_obj2", NodeType.OBJECTIVE_TERMINAL, "SECURE AVIONICS CRATE", "Tag Stolen Avionics in West Hangar", 2, -29f, 0f, -8f, "Hardware tagged! Hack the NE Control Tower next."),
            InteractiveNodeSpec("air_obj3", NodeType.OBJECTIVE_TERMINAL, "DOWNLOAD ATC CODES", "Hack North-East Control Tower", 3, 24f, 0f, -30f, "Transponder acquired! Move to the NW helipad."),
            InteractiveNodeSpec("air_extract", NodeType.EXTRACTION_ZONE, "BOARD EXTRACTION CHOPPER", "Reach NW Extraction Helipad", 4, -29f, 0.25f, -39f),
            InteractiveNodeSpec("air_med", NodeType.MEDKIT_CRATE, "PICK UP MEDKIT", x = 22f, y = 0f, z = 12f),
            InteractiveNodeSpec("air_ammo", NodeType.AMMO_CRATE, "RESUPPLY AMMO", x = -24f, y = 0f, z = -12f),
            InteractiveNodeSpec("air_armor", NodeType.ARMOR_VEST, "EQUIP KEVLAR VEST", x = 22f, y = 0f, z = -25f),
        ),
    )
}

internal fun buildGodMission(): MissionConfig {
    val boxes = mutableListOf<WorldBox>()
    val half = 58f
    addPerimeterWalls(boxes, half, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "god_checkpoint", -14f, 18f, 10f, 8f, 3.6f, DoorSide.EAST, BoxMaterial.BUNKER_DARK, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "god_comms", 16f, -6f, 12f, 10f, 4.2f, DoorSide.WEST, BoxMaterial.CONCRETE_WALL, BoxMaterial.SNOW_ROOF)
    addBuildingWithDoor(boxes, "god_depot", -16f, -24f, 14f, 12f, 4.4f, DoorSide.SOUTH, BoxMaterial.WAREHOUSE_METAL, BoxMaterial.CONCRETE_WALL)
    boxes += WorldBox("god_truck1", 2f, 0f, 10f, 6f, 2.5f, 18f, BoxMaterial.TRAIN_CAR)
    boxes += WorldBox("god_truck2", -2f, 0f, -14f, 2f, 2.5f, -6f, BoxMaterial.TRAIN_CAR)
    addWatchtower(boxes, "wt_god1", 12f, 22f)
    addWatchtower(boxes, "wt_god2", -6f, -10f)
    addCrate(boxes, "gc1", -8f, 30f, 1.5f)
    addCrate(boxes, "gc2", 8f, 26f, 1.5f)
    addCrate(boxes, "gc3", 6f, -20f, 1.6f)
    boxes += WorldBox("god_sand1", -6f, 0f, 26f, 4f, 1.2f, 27.2f, BoxMaterial.SAND_BARRIER)
    boxes += WorldBox("god_helipad", 22f, 0f, -42f, 30f, 0.25f, -34f, BoxMaterial.HELIPAD_PAD)

    return MissionConfig(
        id = 4, codeName = "MISSION 04", title = "GOD",
        location = "Mountain Supply Convoy Route",
        environment = MissionEnvironment.HIGHLAND_SAM_BASE,
        briefingText = "Operation GOD: Intercept Priboi's mountain supply column. Infiltrate the valley checkpoint, decrypt convoy radio logs at the eastern comms shack, destroy the weapons cache in the north depot, and extract from the ridge pad.",
        initialAnyaComms = "You're above the mountain pass, Jones. Stay clear of the watchtower sightlines.",
        mapHalfExtent = half, playerStartX = 0f, playerStartZ = 46f, playerStartYawDeg = 0f,
        startingWeapons = listOf(WeaponType.KNIFE, WeaponType.MP5SD, WeaponType.GLOCK, WeaponType.AK47, WeaponType.DRAGUNOV),
        boxes = boxes,
        enemies = listOf(
            EnemySpec("g1", EnemyRole.GUARD, listOf(Vec2(-8f, 28f), Vec2(4f, 28f)), 180f),
            EnemySpec("g2", EnemyRole.SNIPER, listOf(Vec2(12f, 22f)), 200f, spawnY = 4.0f),
            EnemySpec("g3", EnemyRole.OFFICER, listOf(Vec2(-14f, 18f), Vec2(-11f, 16f)), 90f),
            EnemySpec("g4", EnemyRole.GUARD, listOf(Vec2(8f, 4f), Vec2(8f, -12f)), 270f),
            EnemySpec("g5", EnemyRole.SNIPER, listOf(Vec2(-6f, -10f)), 160f, spawnY = 4.0f),
            EnemySpec("g6", EnemyRole.OFFICER, listOf(Vec2(16f, -6f), Vec2(13f, -6f)), 270f),
            EnemySpec("g7", EnemyRole.GUARD, listOf(Vec2(-16f, -14f), Vec2(-8f, -16f)), 180f),
            EnemySpec("g8", EnemyRole.OFFICER, listOf(Vec2(-16f, -24f), Vec2(-14f, -22f)), 180f),
            EnemySpec("g9", EnemyRole.GUARD, listOf(Vec2(14f, -34f), Vec2(24f, -30f)), 180f),
        ),
        cameras = listOf(
            CameraSpec("cam_g1", -8.6f, 3.2f, 18f, 90f, 45f),
            CameraSpec("cam_g2", 9.6f, 3.6f, -6f, 270f, 45f),
        ),
        nodes = listOf(
            InteractiveNodeSpec("god_alarm", NodeType.ALARM_BOX, "DISABLE PASS ALARM", x = -10f, y = 0f, z = 20f, anyaOnComplete = "Valley alarm box offline."),
            InteractiveNodeSpec("god_obj1", NodeType.OBJECTIVE_TERMINAL, "DECRYPT CONVOY LOGS", "Hack East Comms Bunker", 1, 18f, 0f, -6f, "Convoy route traced to the northern depot."),
            InteractiveNodeSpec("god_obj2", NodeType.OBJECTIVE_TERMINAL, "SABOTAGE WEAPONS CACHE", "Destroy NW Depot Terminal", 2, -16f, 0f, -26f, "Arms shipment neutralized! Reach the NE extraction pad."),
            InteractiveNodeSpec("god_extract", NodeType.EXTRACTION_ZONE, "EXTRACT AT RIDGE PAD", "Reach NE Extraction Helipad", 3, 26f, 0.25f, -38f),
            InteractiveNodeSpec("god_med", NodeType.MEDKIT_CRATE, "PICK UP MEDKIT", x = -15f, y = 0f, z = 16f),
            InteractiveNodeSpec("god_ammo", NodeType.AMMO_CRATE, "RESUPPLY AMMO", x = 14f, y = 0f, z = -3f),
        ),
    )
}

internal fun buildRadarBaseMission(): MissionConfig {
    val boxes = mutableListOf<WorldBox>()
    val half = 60f
    addPerimeterWalls(boxes, half, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "rad_gate", 0f, 24f, 10f, 8f, 3.6f, DoorSide.SOUTH, BoxMaterial.CONCRETE_WALL, BoxMaterial.SNOW_ROOF)
    addBuildingWithDoor(boxes, "rad_power", -26f, -4f, 12f, 12f, 4.2f, DoorSide.EAST, BoxMaterial.BUNKER_DARK, BoxMaterial.SNOW_ROOF)
    addBuildingWithDoor(boxes, "rad_main", 0f, -22f, 18f, 14f, 5.2f, DoorSide.SOUTH, BoxMaterial.RADAR_METAL, BoxMaterial.SNOW_ROOF)
    boxes += WorldBox("rad_tower_base", 22f, 0f, -12f, 28f, 5.5f, -6f, BoxMaterial.RADAR_METAL)
    boxes += WorldBox("rad_tower_dish", 20.5f, 5.5f, -11f, 29.5f, 8.2f, -7f, BoxMaterial.RADAR_METAL)
    addWatchtower(boxes, "wt_rad1", -18f, 18f)
    addWatchtower(boxes, "wt_rad2", 18f, 16f)
    addCrate(boxes, "rc1", -8f, 34f, 1.5f)
    addCrate(boxes, "rc2", 8f, 34f, 1.5f)
    addCrate(boxes, "rc3", -12f, 2f, 1.6f)
    addCrate(boxes, "rc4", 12f, 2f, 1.6f)
    boxes += WorldBox("rad_helipad", -32f, 0f, -44f, -22f, 0.25f, -34f, BoxMaterial.HELIPAD_PAD)

    return MissionConfig(
        id = 5, codeName = "MISSION 05", title = "Radar Base",
        location = "Arctic Early Warning Array",
        environment = MissionEnvironment.SNOWY_TRAINYARD,
        briefingText = "Infiltrate the snowbound Radar Base. Cut power at the western generator building, upload Anya's jamming virus to the main northern radar mainframe, and extract via the northwest pad.",
        initialAnyaComms = "Disable the western power substation first — it will blind their security grid.",
        mapHalfExtent = half, playerStartX = 0f, playerStartZ = 48f, playerStartYawDeg = 0f,
        startingWeapons = listOf(WeaponType.KNIFE, WeaponType.MP5SD, WeaponType.GLOCK, WeaponType.AK47, WeaponType.DRAGUNOV),
        boxes = boxes,
        enemies = listOf(
            EnemySpec("r1", EnemyRole.GUARD, listOf(Vec2(-6f, 30f), Vec2(6f, 30f)), 180f),
            EnemySpec("r2", EnemyRole.SNIPER, listOf(Vec2(-18f, 18f)), 155f, spawnY = 4.0f),
            EnemySpec("r3", EnemyRole.SNIPER, listOf(Vec2(18f, 16f)), 205f, spawnY = 4.0f),
            EnemySpec("r4", EnemyRole.OFFICER, listOf(Vec2(-26f, -4f), Vec2(-23f, -4f)), 90f),
            EnemySpec("r5", EnemyRole.GUARD, listOf(Vec2(-12f, -6f), Vec2(12f, -6f)), 180f),
            EnemySpec("r6", EnemyRole.OFFICER, listOf(Vec2(0f, -22f), Vec2(4f, -20f)), 180f),
            EnemySpec("r7", EnemyRole.GUARD, listOf(Vec2(16f, -24f), Vec2(24f, -16f)), 270f),
            EnemySpec("r8", EnemyRole.GUARD, listOf(Vec2(-18f, -34f), Vec2(-26f, -30f)), 180f),
        ),
        cameras = listOf(
            CameraSpec("cam_r1", 0f, 3.2f, 19.6f, 180f, 45f),
            CameraSpec("cam_r2", -19.6f, 3.6f, -4f, 90f, 45f),
            CameraSpec("cam_r3", 0f, 4.2f, -14.6f, 180f, 50f),
        ),
        nodes = listOf(
            InteractiveNodeSpec("rad_alarm", NodeType.ALARM_BOX, "BYPASS GATE ALARM", x = 4f, y = 0f, z = 24f, anyaOnComplete = "Gate alarm neutralized."),
            InteractiveNodeSpec("rad_obj1", NodeType.OBJECTIVE_TERMINAL, "CUT RADAR POWER GRID", "Disable West Generator Substation", 1, -28f, 0f, -4f, "Power cut! Now breach the main radar mainframe."),
            InteractiveNodeSpec("rad_obj2", NodeType.OBJECTIVE_TERMINAL, "UPLOAD JAMMING VIRUS", "Hack Main Northern Radar Array", 2, 0f, 0f, -25f, "Radar array jammed! Head to the NW helipad."),
            InteractiveNodeSpec("rad_extract", NodeType.EXTRACTION_ZONE, "EXTRACT AT NW HELIPAD", "Reach NW Extraction Helipad", 3, -27f, 0.25f, -39f),
            InteractiveNodeSpec("rad_med", NodeType.MEDKIT_CRATE, "PICK UP MEDKIT", x = -3f, y = 0f, z = 24f),
            InteractiveNodeSpec("rad_armor", NodeType.ARMOR_VEST, "EQUIP KEVLAR VEST", x = -24f, y = 0f, z = -1f),
        ),
    )
}

internal fun buildGetPriboiMission(): MissionConfig {
    val boxes = mutableListOf<WorldBox>()
    val half = 60f
    addPerimeterWalls(boxes, half, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "pri_barracks", -22f, 14f, 12f, 10f, 4.0f, DoorSide.EAST, BoxMaterial.WAREHOUSE_METAL, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "pri_security", 22f, 10f, 10f, 10f, 3.8f, DoorSide.WEST, BoxMaterial.BUNKER_DARK, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "pri_villa", 0f, -20f, 20f, 16f, 4.8f, DoorSide.SOUTH, BoxMaterial.CONCRETE_WALL, BoxMaterial.SNOW_ROOF)
    addWatchtower(boxes, "wt_pri1", -14f, -4f)
    addWatchtower(boxes, "wt_pri2", 14f, -4f)
    addCrate(boxes, "pc1", -6f, 28f, 1.5f)
    addCrate(boxes, "pc2", 8f, 26f, 1.5f)
    addCrate(boxes, "pc3", 0f, 4f, 1.6f)
    boxes += WorldBox("pri_sand", -10f, 0f, 18f, 10f, 1.2f, 19.2f, BoxMaterial.SAND_BARRIER)
    boxes += WorldBox("pri_helipad", 24f, 0f, -44f, 34f, 0.25f, -34f, BoxMaterial.HELIPAD_PAD)

    return MissionConfig(
        id = 6, codeName = "MISSION 06", title = "Get Priboi",
        location = "Priboi's Fortified Estate",
        environment = MissionEnvironment.HIGHLAND_SAM_BASE,
        briefingText = "Arms dealer Josef Priboi is held inside his northern compound. Unlock security lockdown from the east guardhouse, rescue Priboi inside the main villa, and escort him to the northeast extraction pad.",
        initialAnyaComms = "Priboi is inside the main villa, David. Unlock the security wing first so we can extract him.",
        mapHalfExtent = half, playerStartX = 0f, playerStartZ = 48f, playerStartYawDeg = 0f,
        startingWeapons = listOf(WeaponType.KNIFE, WeaponType.MP5SD, WeaponType.GLOCK, WeaponType.AK47, WeaponType.DRAGUNOV),
        boxes = boxes,
        enemies = listOf(
            EnemySpec("p1", EnemyRole.GUARD, listOf(Vec2(-8f, 26f), Vec2(8f, 26f)), 180f),
            EnemySpec("p2", EnemyRole.GUARD, listOf(Vec2(-18f, 14f), Vec2(-14f, 8f)), 90f),
            EnemySpec("p3", EnemyRole.SNIPER, listOf(Vec2(-14f, -4f)), 165f, spawnY = 4.0f),
            EnemySpec("p4", EnemyRole.SNIPER, listOf(Vec2(14f, -4f)), 195f, spawnY = 4.0f),
            EnemySpec("p5", EnemyRole.OFFICER, listOf(Vec2(22f, 10f), Vec2(19f, 10f)), 270f),
            EnemySpec("p6", EnemyRole.GUARD, listOf(Vec2(-6f, -10f), Vec2(6f, -10f)), 180f),
            EnemySpec("p7", EnemyRole.OFFICER, listOf(Vec2(0f, -20f), Vec2(4f, -22f)), 180f),
            EnemySpec("p8", EnemyRole.GUARD, listOf(Vec2(18f, -28f), Vec2(28f, -28f)), 180f),
        ),
        cameras = listOf(
            CameraSpec("cam_p1", 16.6f, 3.4f, 10f, 270f, 45f),
            CameraSpec("cam_p2", 0f, 4.2f, -11.6f, 180f, 52f),
        ),
        nodes = listOf(
            InteractiveNodeSpec("pri_alarm", NodeType.ALARM_BOX, "DISABLE ESTATE ALARM", x = -15.6f, y = 0f, z = 14f, anyaOnComplete = "Compound alarm disabled."),
            InteractiveNodeSpec("pri_obj1", NodeType.OBJECTIVE_TERMINAL, "UNLOCK VILLA SECURITY", "Hack East Security Wing Console", 1, 24f, 0f, 10f, "Villa locks released! Go get Priboi."),
            InteractiveNodeSpec("pri_obj2", NodeType.OBJECTIVE_TERMINAL, "SECURE JOSEF PRIBOI", "Extract Priboi from North Villa", 2, 0f, 0f, -24f, "Priboi secured! Move to the NE extraction chopper."),
            InteractiveNodeSpec("pri_extract", NodeType.EXTRACTION_ZONE, "EXTRACT WITH PRIBOI", "Reach NE Extraction Helipad", 3, 29f, 0.25f, -39f),
            InteractiveNodeSpec("pri_med", NodeType.MEDKIT_CRATE, "PICK UP MEDKIT", x = -22f, y = 0f, z = 12f),
            InteractiveNodeSpec("pri_ammo", NodeType.AMMO_CRATE, "RESUPPLY AMMO", x = 20f, y = 0f, z = 7f),
        ),
    )
}

internal fun buildBorderCrossingMission(): MissionConfig {
    val boxes = mutableListOf<WorldBox>()
    val half = 62f
    addPerimeterWalls(boxes, half, BoxMaterial.CONCRETE_WALL)
    // Border Road & Bridge Walls creating a tense canyon/crossing corridor
    boxes += WorldBox("road", -7f, 0f, -52f, 7f, 0.08f, 52f, BoxMaterial.RUNWAY_ASPHALT, blocksMovement = false, blocksSight = false, blocksBullets = false)
    addBuildingWithDoor(boxes, "bc_south_bunker", -16f, 20f, 10f, 10f, 4.0f, DoorSide.EAST, BoxMaterial.BUNKER_DARK, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "bc_customs", 16f, -4f, 12f, 12f, 4.2f, DoorSide.WEST, BoxMaterial.CONCRETE_WALL, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "bc_north_post", -14f, -28f, 10f, 8f, 3.8f, DoorSide.EAST, BoxMaterial.BUNKER_DARK, BoxMaterial.CONCRETE_WALL)
    addWatchtower(boxes, "wt_bc1", 12f, 24f)
    addWatchtower(boxes, "wt_bc2", -12f, -10f)
    addWatchtower(boxes, "wt_bc3", 14f, -28f)
    boxes += WorldBox("bc_bar1", -7f, 0f, 8f, -1f, 1.3f, 9.5f, BoxMaterial.SAND_BARRIER)
    boxes += WorldBox("bc_bar2", 1f, 0f, -16f, 7f, 1.3f, -14.5f, BoxMaterial.SAND_BARRIER)
    addCrate(boxes, "bcc1", -5f, 34f, 1.5f)
    addCrate(boxes, "bcc2", 5f, -2f, 1.5f)

    return MissionConfig(
        id = 7, codeName = "MISSION 07", title = "Border Crossing",
        location = "Russian-European Frontier Bridge",
        environment = MissionEnvironment.FOGGY_AIRBASE,
        briefingText = "Your chopper was shot down near the frontier! Fight through the heavily fortified border checkpoints, open the northern customs gate override, and cross into friendly territory to the north.",
        initialAnyaComms = "We lost the chopper, David! Fight north across the border checkpoints — I'll mark the customs gate override.",
        mapHalfExtent = half, playerStartX = 0f, playerStartZ = 52f, playerStartYawDeg = 0f,
        startingWeapons = listOf(WeaponType.KNIFE, WeaponType.MP5SD, WeaponType.GLOCK, WeaponType.AK47, WeaponType.DRAGUNOV),
        boxes = boxes,
        enemies = listOf(
            EnemySpec("b1", EnemyRole.GUARD, listOf(Vec2(-4f, 30f), Vec2(4f, 30f)), 180f),
            EnemySpec("b2", EnemyRole.SNIPER, listOf(Vec2(12f, 24f)), 200f, spawnY = 4.0f),
            EnemySpec("b3", EnemyRole.OFFICER, listOf(Vec2(-16f, 20f), Vec2(-13f, 18f)), 90f),
            EnemySpec("b4", EnemyRole.GUARD, listOf(Vec2(-4f, 4f), Vec2(4f, 4f)), 180f),
            EnemySpec("b5", EnemyRole.SNIPER, listOf(Vec2(-12f, -10f)), 155f, spawnY = 4.0f),
            EnemySpec("b6", EnemyRole.OFFICER, listOf(Vec2(16f, -4f), Vec2(13f, -4f)), 270f),
            EnemySpec("b7", EnemyRole.SNIPER, listOf(Vec2(14f, -28f)), 215f, spawnY = 4.0f),
            EnemySpec("b8", EnemyRole.GUARD, listOf(Vec2(-6f, -34f), Vec2(6f, -34f)), 180f),
            EnemySpec("b9", EnemyRole.OFFICER, listOf(Vec2(0f, -44f), Vec2(4f, -44f)), 180f),
        ),
        cameras = listOf(
            CameraSpec("cam_b1", -10.6f, 3.4f, 20f, 90f, 45f),
            CameraSpec("cam_b2", 9.6f, 3.6f, -4f, 270f, 45f),
            CameraSpec("cam_b3", -8.6f, 3.4f, -28f, 90f, 45f),
        ),
        nodes = listOf(
            InteractiveNodeSpec("bc_alarm", NodeType.ALARM_BOX, "DISABLE CHECKPOINT ALARM", x = -13f, y = 0f, z = 23f, anyaOnComplete = "South checkpoint alarm neutralized."),
            InteractiveNodeSpec("bc_obj1", NodeType.OBJECTIVE_TERMINAL, "UNLOCK BORDER BARRIER", "Hack East Customs Control", 1, 19f, 0f, -4f, "Border gate unlocked! Push to the northern frontier post."),
            InteractiveNodeSpec("bc_obj2", NodeType.OBJECTIVE_TERMINAL, "CLEAR FRONTIER LOGS", "Erase Crossing Logs (North Post)", 2, -16f, 0f, -28f, "Logs wiped! Cross the northern border line to escape."),
            InteractiveNodeSpec("bc_extract", NodeType.EXTRACTION_ZONE, "CROSS BORDER LINE", "Reach Friendly Side (North)", 3, 0f, 0f, -52f),
            InteractiveNodeSpec("bc_med", NodeType.MEDKIT_CRATE, "PICK UP MEDKIT", x = -18f, y = 0f, z = 18f),
            InteractiveNodeSpec("bc_armor", NodeType.ARMOR_VEST, "EQUIP KEVLAR VEST", x = 15f, y = 0f, z = -1f),
        ),
    )
}
