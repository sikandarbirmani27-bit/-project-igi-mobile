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

internal fun buildResupplyMission(): MissionConfig {
    val boxes = mutableListOf<WorldBox>()
    val half = 58f
    addPerimeterWalls(boxes, half, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "res_drop_shed", -14f, 18f, 9f, 8f, 3.6f, DoorSide.EAST, BoxMaterial.WOOD_CRATE, BoxMaterial.SNOW_ROOF)
    addBuildingWithDoor(boxes, "res_warehouse", 18f, -4f, 14f, 14f, 5.0f, DoorSide.WEST, BoxMaterial.WAREHOUSE_METAL, BoxMaterial.SNOW_ROOF)
    addBuildingWithDoor(boxes, "res_hq", -18f, -24f, 12f, 10f, 4.0f, DoorSide.SOUTH, BoxMaterial.CONCRETE_WALL, BoxMaterial.SNOW_ROOF)
    addWatchtower(boxes, "wt_res1", 12f, 20f)
    addWatchtower(boxes, "wt_res2", -4f, -14f)
    addCrate(boxes, "rsc1", -6f, 28f, 1.5f)
    addCrate(boxes, "rsc2", 6f, 24f, 1.5f)
    addCrate(boxes, "rsc3", 2f, -2f, 1.6f)
    boxes += WorldBox("res_helipad", 22f, 0f, -44f, 32f, 0.25f, -34f, BoxMaterial.HELIPAD_PAD)

    return MissionConfig(
        id = 8, codeName = "MISSION 08", title = "Re-supply",
        location = "Snowy Border Supply Depot",
        environment = MissionEnvironment.SNOWY_TRAINYARD,
        briefingText = "Separated from your main gear after the border jump, start light with your Combat Knife, Glock 17, and MP5SD3. Recover the air-dropped gear beacon in the south shed, seize the depot manifest, and reach extraction.",
        initialAnyaComms = "Retrieve your supply drop in the south-west shed first, Jones. Watch the tower sniper.",
        mapHalfExtent = half, playerStartX = 0f, playerStartZ = 46f, playerStartYawDeg = 0f,
        startingWeapons = listOf(WeaponType.KNIFE, WeaponType.GLOCK, WeaponType.MP5SD),
        boxes = boxes,
        enemies = listOf(
            EnemySpec("rs1", EnemyRole.GUARD, listOf(Vec2(-6f, 24f), Vec2(4f, 24f)), 180f),
            EnemySpec("rs2", EnemyRole.SNIPER, listOf(Vec2(12f, 20f)), 210f, spawnY = 4.0f),
            EnemySpec("rs3", EnemyRole.GUARD, listOf(Vec2(6f, 2f), Vec2(6f, -12f)), 270f),
            EnemySpec("rs4", EnemyRole.OFFICER, listOf(Vec2(18f, -4f), Vec2(15f, -4f)), 270f),
            EnemySpec("rs5", EnemyRole.SNIPER, listOf(Vec2(-4f, -14f)), 165f, spawnY = 4.0f),
            EnemySpec("rs6", EnemyRole.OFFICER, listOf(Vec2(-18f, -24f), Vec2(-15f, -22f)), 180f),
            EnemySpec("rs7", EnemyRole.GUARD, listOf(Vec2(12f, -30f), Vec2(24f, -28f)), 180f),
        ),
        cameras = listOf(
            CameraSpec("cam_rs1", 10.6f, 3.8f, -4f, 270f, 45f),
            CameraSpec("cam_rs2", -18f, 3.6f, -18.6f, 180f, 45f),
        ),
        nodes = listOf(
            InteractiveNodeSpec("res_alarm", NodeType.ALARM_BOX, "DISABLE DEPOT ALARM", x = 11.5f, y = 0f, z = 4f, anyaOnComplete = "Warehouse alarm offline."),
            InteractiveNodeSpec("res_obj1", NodeType.OBJECTIVE_TERMINAL, "RECOVER AIRDROP BEACON", "Retrieve Air-Drop Crate (SW Shed)", 1, -16f, 0f, 18f, "Gear recovered! Now secure the East Warehouse terminal."),
            InteractiveNodeSpec("res_obj2", NodeType.OBJECTIVE_TERMINAL, "UPLOAD DEPOT TELEMETRY", "Hack NW Command Bunker", 2, -18f, 0f, -26f, "Telemetry uploaded! Extract at the NE pad."),
            InteractiveNodeSpec("res_extract", NodeType.EXTRACTION_ZONE, "EXTRACT AT NE HELIPAD", "Reach NE Extraction Helipad", 3, 27f, 0.25f, -39f),
            InteractiveNodeSpec("res_ammo", NodeType.AMMO_CRATE, "RESUPPLY AMMO", x = -14f, y = 0f, z = 16f),
            InteractiveNodeSpec("res_med", NodeType.MEDKIT_CRATE, "PICK UP MEDKIT", x = 20f, y = 0f, z = -2f),
            InteractiveNodeSpec("res_armor", NodeType.ARMOR_VEST, "EQUIP KEVLAR VEST", x = -16f, y = 0f, z = -21f),
        ),
    )
}

internal fun buildMissileTrainyardMission(): MissionConfig {
    val boxes = mutableListOf<WorldBox>()
    val half = 62f
    addPerimeterWalls(boxes, half, BoxMaterial.CONCRETE_WALL)
    boxes += WorldBox("mt_train1", -8f, 0f, -14f, -2f, 3.4f, 14f, BoxMaterial.TRAIN_CAR)
    boxes += WorldBox("mt_train2", 2f, 0f, -26f, 8f, 3.4f, 4f, BoxMaterial.TRAIN_CAR)
    addBuildingWithDoor(boxes, "mt_switch", -24f, 10f, 10f, 10f, 4.2f, DoorSide.EAST, BoxMaterial.BUNKER_DARK, BoxMaterial.SNOW_ROOF)
    addBuildingWithDoor(boxes, "mt_hangar", 24f, -10f, 14f, 14f, 5.2f, DoorSide.WEST, BoxMaterial.WAREHOUSE_METAL, BoxMaterial.SNOW_ROOF)
    addWatchtower(boxes, "wt_mt1", -16f, 24f)
    addWatchtower(boxes, "wt_mt2", 18f, 18f)
    addWatchtower(boxes, "wt_mt3", 0f, -34f)
    addCrate(boxes, "mtc1", -12f, 32f, 1.5f)
    addCrate(boxes, "mtc2", 12f, 30f, 1.5f)
    boxes += WorldBox("mt_helipad", -34f, 0f, -46f, -24f, 0.25f, -36f, BoxMaterial.HELIPAD_PAD)

    return MissionConfig(
        id = 9, codeName = "MISSION 09", title = "Missile Trainyard",
        location = "Ekk's Armored Rail Terminal",
        environment = MissionEnvironment.NIGHT_MISSILE_SILO,
        briefingText = "Ekk is moving nuclear warheads on an armored rail convoy. Throw the track switch in the western tower, sabotage the warhead carriage in the eastern rail shed, and escape via the northwest chopper.",
        initialAnyaComms = "That armored train can't leave the yard, David. Lock the rail switch first.",
        mapHalfExtent = half, playerStartX = 0f, playerStartZ = 50f, playerStartYawDeg = 0f,
        startingWeapons = listOf(WeaponType.KNIFE, WeaponType.MP5SD, WeaponType.GLOCK, WeaponType.AK47, WeaponType.DRAGUNOV),
        boxes = boxes,
        enemies = listOf(
            EnemySpec("mt1", EnemyRole.GUARD, listOf(Vec2(-10f, 28f), Vec2(10f, 28f)), 180f),
            EnemySpec("mt2", EnemyRole.SNIPER, listOf(Vec2(-16f, 24f)), 150f, spawnY = 4.0f),
            EnemySpec("mt3", EnemyRole.SNIPER, listOf(Vec2(18f, 18f)), 210f, spawnY = 4.0f),
            EnemySpec("mt4", EnemyRole.OFFICER, listOf(Vec2(-24f, 10f), Vec2(-20f, 10f)), 90f),
            EnemySpec("mt5", EnemyRole.GUARD, listOf(Vec2(-12f, -4f), Vec2(-12f, -20f)), 90f),
            EnemySpec("mt6", EnemyRole.GUARD, listOf(Vec2(12f, 6f), Vec2(12f, -14f)), 270f),
            EnemySpec("mt7", EnemyRole.OFFICER, listOf(Vec2(24f, -10f), Vec2(21f, -10f)), 270f),
            EnemySpec("mt8", EnemyRole.SNIPER, listOf(Vec2(0f, -34f)), 180f, spawnY = 4.0f),
            EnemySpec("mt9", EnemyRole.GUARD, listOf(Vec2(-22f, -34f), Vec2(-14f, -34f)), 180f),
        ),
        cameras = listOf(
            CameraSpec("cam_mt1", -18.6f, 3.6f, 10f, 90f, 45f),
            CameraSpec("cam_mt2", 16.6f, 4.2f, -10f, 270f, 45f),
            CameraSpec("cam_mt3", 0f, 4.0f, -26.5f, 180f, 50f),
        ),
        nodes = listOf(
            InteractiveNodeSpec("mt_alarm", NodeType.ALARM_BOX, "DISABLE RAILYARD ALARM", x = -21f, y = 0f, z = 14f, anyaOnComplete = "Railyard alarm loop offline."),
            InteractiveNodeSpec("mt_obj1", NodeType.OBJECTIVE_TERMINAL, "LOCK RAIL SWITCH", "Override West Switchyard Tower", 1, -26f, 0f, 10f, "Tracks locked! Now plant charges in the East Rail Shed."),
            InteractiveNodeSpec("mt_obj2", NodeType.OBJECTIVE_TERMINAL, "SABOTAGE MISSILE CAR", "Disable Warhead Railcar (East Shed)", 2, 26f, 0f, -10f, "Train immobilized! Extract at the NW helipad."),
            InteractiveNodeSpec("mt_extract", NodeType.EXTRACTION_ZONE, "EXTRACT AT NW HELIPAD", "Reach NW Extraction Helipad", 3, -29f, 0.25f, -41f),
            InteractiveNodeSpec("mt_med", NodeType.MEDKIT_CRATE, "PICK UP MEDKIT", x = -22f, y = 0f, z = 7f),
            InteractiveNodeSpec("mt_armor", NodeType.ARMOR_VEST, "EQUIP KEVLAR VEST", x = 22f, y = 0f, z = -6f),
        ),
    )
}

internal fun buildDefendPriboiMission(): MissionConfig {
    val boxes = mutableListOf<WorldBox>()
    val half = 58f
    addPerimeterWalls(boxes, half, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "dp_safehouse", 0f, 6f, 14f, 12f, 4.2f, DoorSide.SOUTH, BoxMaterial.CONCRETE_WALL, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "dp_radio", -22f, -16f, 10f, 10f, 4.0f, DoorSide.EAST, BoxMaterial.BUNKER_DARK, BoxMaterial.CONCRETE_WALL)
    addWatchtower(boxes, "wt_dp1", -16f, 18f)
    addWatchtower(boxes, "wt_dp2", 16f, 18f)
    boxes += WorldBox("dp_sand1", -10f, 0f, 22f, 10f, 1.25f, 23.2f, BoxMaterial.SAND_BARRIER)
    boxes += WorldBox("dp_sand2", -18f, 0f, -4f, -16.8f, 1.25f, 10f, BoxMaterial.SAND_BARRIER)
    boxes += WorldBox("dp_sand3", 16.8f, 0f, -4f, 18f, 1.25f, 10f, BoxMaterial.SAND_BARRIER)
    boxes += WorldBox("dp_helipad", 20f, 0f, -42f, 30f, 0.25f, -32f, BoxMaterial.HELIPAD_PAD)

    return MissionConfig(
        id = 10, codeName = "MISSION 10", title = "Defend Priboi",
        location = "Extraction Safehouse Outpost",
        environment = MissionEnvironment.HIGHLAND_SAM_BASE,
        briefingText = "Ekk's strike team has surrounded the safehouse where Priboi is waiting! Clear the perimeter snipers, trigger the emergency extraction beacon inside the bunker, activate the western relay dish, and reach the chopper.",
        initialAnyaComms = "Hostiles are closing in on the safehouse! Clear the towers and trigger our extraction beacon.",
        mapHalfExtent = half, playerStartX = 0f, playerStartZ = 42f, playerStartYawDeg = 0f,
        startingWeapons = listOf(WeaponType.KNIFE, WeaponType.MP5SD, WeaponType.GLOCK, WeaponType.AK47, WeaponType.DRAGUNOV),
        boxes = boxes,
        enemies = listOf(
            EnemySpec("dp1", EnemyRole.GUARD, listOf(Vec2(-8f, 26f), Vec2(8f, 26f)), 180f),
            EnemySpec("dp2", EnemyRole.SNIPER, listOf(Vec2(-16f, 18f)), 160f, spawnY = 4.0f),
            EnemySpec("dp3", EnemyRole.SNIPER, listOf(Vec2(16f, 18f)), 200f, spawnY = 4.0f),
            EnemySpec("dp4", EnemyRole.OFFICER, listOf(Vec2(-12f, 4f), Vec2(12f, 4f)), 180f),
            EnemySpec("dp5", EnemyRole.GUARD, listOf(Vec2(14f, -8f), Vec2(20f, -18f)), 270f),
            EnemySpec("dp6", EnemyRole.OFFICER, listOf(Vec2(-22f, -16f), Vec2(-18f, -16f)), 90f),
            EnemySpec("dp7", EnemyRole.GUARD, listOf(Vec2(8f, -28f), Vec2(22f, -28f)), 180f),
            EnemySpec("dp8", EnemyRole.OFFICER, listOf(Vec2(24f, -34f), Vec2(18f, -36f)), 180f),
        ),
        cameras = listOf(
            CameraSpec("cam_dp1", 0f, 3.6f, 12.6f, 180f, 50f),
            CameraSpec("cam_dp2", -16.6f, 3.6f, -16f, 90f, 45f),
        ),
        nodes = listOf(
            InteractiveNodeSpec("dp_alarm", NodeType.ALARM_BOX, "SILENCE OUTPOST SIREN", x = 5f, y = 0f, z = 6f, anyaOnComplete = "Outpost siren silenced."),
            InteractiveNodeSpec("dp_obj1", NodeType.OBJECTIVE_TERMINAL, "ACTIVATE DISTRESS BEACON", "Trigger Safehouse Beacon (Center)", 1, 0f, 0f, 4f, "Beacon active! Boost the signal at the NW Relay Bunker."),
            InteractiveNodeSpec("dp_obj2", NodeType.OBJECTIVE_TERMINAL, "BOOST RADIO RELAY", "Activate NW Radio Relay", 2, -24f, 0f, -16f, "Chopper inbound! Move to the NE extraction pad."),
            InteractiveNodeSpec("dp_extract", NodeType.EXTRACTION_ZONE, "EVACUATE WITH PRIBOI", "Reach NE Extraction Helipad", 3, 25f, 0.25f, -37f),
            InteractiveNodeSpec("dp_med", NodeType.MEDKIT_CRATE, "PICK UP MEDKIT", x = -3f, y = 0f, z = 6f),
            InteractiveNodeSpec("dp_ammo", NodeType.AMMO_CRATE, "RESUPPLY AMMO", x = 3f, y = 0f, z = 8f),
            InteractiveNodeSpec("dp_armor", NodeType.ARMOR_VEST, "EQUIP KEVLAR VEST", x = 0f, y = 0f, z = 9f),
        ),
    )
}

internal fun buildEaglesNest1Mission(): MissionConfig {
    val boxes = mutableListOf<WorldBox>()
    val half = 62f
    addPerimeterWalls(boxes, half, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "en1_gate", 0f, 22f, 12f, 8f, 3.8f, DoorSide.SOUTH, BoxMaterial.CONCRETE_WALL, BoxMaterial.SNOW_ROOF)
    addBuildingWithDoor(boxes, "en1_lodge", -24f, -4f, 14f, 12f, 4.4f, DoorSide.EAST, BoxMaterial.WOOD_CRATE, BoxMaterial.SNOW_ROOF)
    addBuildingWithDoor(boxes, "en1_cable", 0f, -32f, 16f, 14f, 5.4f, DoorSide.SOUTH, BoxMaterial.BUNKER_DARK, BoxMaterial.SNOW_ROOF)
    addWatchtower(boxes, "wt_en1_1", -18f, 20f)
    addWatchtower(boxes, "wt_en1_2", 18f, 18f)
    addWatchtower(boxes, "wt_en1_3", 20f, -18f)
    addCrate(boxes, "en1c1", -8f, 34f, 1.5f)
    addCrate(boxes, "en1c2", 8f, 34f, 1.5f)
    addCrate(boxes, "en1c3", 12f, -6f, 1.6f)
    boxes += WorldBox("en1_cable_pad", -4f, 0f, -46f, 4f, 0.25f, -39f, BoxMaterial.HELIPAD_PAD)

    return MissionConfig(
        id = 11, codeName = "MISSION 11", title = "Eagle's Nest I",
        location = "Alpine Cable Car Valley",
        environment = MissionEnvironment.SNOWY_TRAINYARD,
        briefingText = "You've tracked Ekk to her alpine fortress, Eagle's Nest. Cross the snow valley, grab the mountain pass keycard in the western lodge, unlock the upper cable car station, and board the gondola ascent.",
        initialAnyaComms = "Welcome to Eagle's Nest, Jones. Watch for mountain snipers in the snow towers.",
        mapHalfExtent = half, playerStartX = 0f, playerStartZ = 50f, playerStartYawDeg = 0f,
        startingWeapons = listOf(WeaponType.KNIFE, WeaponType.MP5SD, WeaponType.GLOCK, WeaponType.AK47, WeaponType.DRAGUNOV),
        boxes = boxes,
        enemies = listOf(
            EnemySpec("e11_1", EnemyRole.GUARD, listOf(Vec2(-8f, 28f), Vec2(8f, 28f)), 180f),
            EnemySpec("e11_2", EnemyRole.SNIPER, listOf(Vec2(-18f, 20f)), 150f, spawnY = 4.0f),
            EnemySpec("e11_3", EnemyRole.SNIPER, listOf(Vec2(18f, 18f)), 210f, spawnY = 4.0f),
            EnemySpec("e11_4", EnemyRole.OFFICER, listOf(Vec2(-24f, -4f), Vec2(-20f, -4f)), 90f),
            EnemySpec("e11_5", EnemyRole.GUARD, listOf(Vec2(-8f, -12f), Vec2(10f, -12f)), 180f),
            EnemySpec("e11_6", EnemyRole.SNIPER, listOf(Vec2(20f, -18f)), 230f, spawnY = 4.0f),
            EnemySpec("e11_7", EnemyRole.OFFICER, listOf(Vec2(0f, -32f), Vec2(4f, -30f)), 180f),
            EnemySpec("e11_8", EnemyRole.GUARD, listOf(Vec2(-10f, -38f), Vec2(10f, -38f)), 180f),
        ),
        cameras = listOf(
            CameraSpec("cam_e11_1", 0f, 3.4f, 17.6f, 180f, 45f),
            CameraSpec("cam_e11_2", -16.6f, 3.8f, -4f, 90f, 45f),
            CameraSpec("cam_e11_3", 0f, 4.4f, -24.6f, 180f, 50f),
        ),
        nodes = listOf(
            InteractiveNodeSpec("e11_alarm", NodeType.ALARM_BOX, "DISABLE VALLEY ALARM", x = 4f, y = 0f, z = 22f, anyaOnComplete = "Gatehouse alarm loop disabled."),
            InteractiveNodeSpec("e11_obj1", NodeType.OBJECTIVE_TERMINAL, "GET GONDOLA KEYCARD", "Retrieve Keycard in West Lodge", 1, -26f, 0f, -4f, "Keycard acquired! Head to the North Cable Car Station."),
            InteractiveNodeSpec("e11_obj2", NodeType.OBJECTIVE_TERMINAL, "POWER CABLE CAR", "Activate Cable Station Console", 2, 0f, 0f, -34f, "Gondola active! Board the cable car platform behind the station."),
            InteractiveNodeSpec("e11_extract", NodeType.EXTRACTION_ZONE, "ASCEND CABLE CAR", "Board Northern Cable Car Pad", 3, 0f, 0.25f, -42.5f),
            InteractiveNodeSpec("e11_med", NodeType.MEDKIT_CRATE, "PICK UP MEDKIT", x = -22f, y = 0f, z = -1f),
            InteractiveNodeSpec("e11_armor", NodeType.ARMOR_VEST, "EQUIP KEVLAR VEST", x = -3f, y = 0f, z = 22f),
        ),
    )
}

internal fun buildEaglesNest2Mission(): MissionConfig {
    val boxes = mutableListOf<WorldBox>()
    val half = 62f
    addPerimeterWalls(boxes, half, BoxMaterial.BUNKER_DARK)
    addBuildingWithDoor(boxes, "en2_wing_w", -24f, 6f, 14f, 12f, 4.4f, DoorSide.EAST, BoxMaterial.CONCRETE_WALL, BoxMaterial.SNOW_ROOF)
    addBuildingWithDoor(boxes, "en2_wing_e", 24f, 6f, 14f, 12f, 4.4f, DoorSide.WEST, BoxMaterial.CONCRETE_WALL, BoxMaterial.SNOW_ROOF)
    addBuildingWithDoor(boxes, "en2_citadel", 0f, -22f, 22f, 16f, 5.8f, DoorSide.SOUTH, BoxMaterial.BUNKER_DARK, BoxMaterial.SNOW_ROOF)
    addWatchtower(boxes, "wt_en2_1", -12f, 24f)
    addWatchtower(boxes, "wt_en2_2", 12f, 24f)
    boxes += WorldBox("en2_sand1", -8f, 0f, 14f, 8f, 1.25f, 15.2f, BoxMaterial.SAND_BARRIER)
    boxes += WorldBox("en2_helipad", 24f, 0f, -46f, 34f, 0.25f, -36f, BoxMaterial.HELIPAD_PAD)

    return MissionConfig(
        id = 12, codeName = "MISSION 12", title = "Eagle's Nest II",
        location = "Ekk's Upper Mountain Citadel",
        environment = MissionEnvironment.SNOWY_TRAINYARD,
        briefingText = "Inside the upper citadel, locate Ekk's intelligence mainframe. Hack the security servers in the west and east fortress wings to unseal the central citadel vault, download the nuclear coordinates, and escape.",
        initialAnyaComms = "Both fortress wings lock the inner citadel, Jones. Hack both terminals then breach Ekk's vault.",
        mapHalfExtent = half, playerStartX = 0f, playerStartZ = 50f, playerStartYawDeg = 0f,
        startingWeapons = listOf(WeaponType.KNIFE, WeaponType.MP5SD, WeaponType.GLOCK, WeaponType.AK47, WeaponType.DRAGUNOV),
        boxes = boxes,
        enemies = listOf(
            EnemySpec("e12_1", EnemyRole.SNIPER, listOf(Vec2(-12f, 24f)), 160f, spawnY = 4.0f),
            EnemySpec("e12_2", EnemyRole.SNIPER, listOf(Vec2(12f, 24f)), 200f, spawnY = 4.0f),
            EnemySpec("e12_3", EnemyRole.GUARD, listOf(Vec2(-14f, 12f), Vec2(14f, 12f)), 180f),
            EnemySpec("e12_4", EnemyRole.OFFICER, listOf(Vec2(-24f, 6f), Vec2(-20f, 6f)), 90f),
            EnemySpec("e12_5", EnemyRole.OFFICER, listOf(Vec2(24f, 6f), Vec2(20f, 6f)), 270f),
            EnemySpec("e12_6", EnemyRole.GUARD, listOf(Vec2(-8f, -10f), Vec2(8f, -10f)), 180f),
            EnemySpec("e12_7", EnemyRole.OFFICER, listOf(Vec2(-4f, -22f), Vec2(4f, -22f)), 180f),
            EnemySpec("e12_8", EnemyRole.OFFICER, listOf(Vec2(0f, -28f), Vec2(0f, -20f)), 180f),
            EnemySpec("e12_9", EnemyRole.GUARD, listOf(Vec2(18f, -34f), Vec2(28f, -34f)), 180f),
        ),
        cameras = listOf(
            CameraSpec("cam_e12_1", -16.6f, 3.8f, 6f, 90f, 45f),
            CameraSpec("cam_e12_2", 16.6f, 3.8f, 6f, 270f, 45f),
            CameraSpec("cam_e12_3", 0f, 4.6f, -13.6f, 180f, 52f),
        ),
        nodes = listOf(
            InteractiveNodeSpec("e12_alarm", NodeType.ALARM_BOX, "DISABLE CITADEL ALARM", x = -18f, y = 0f, z = 10f, anyaOnComplete = "Citadel alarm loop bypassed."),
            InteractiveNodeSpec("e12_obj1", NodeType.OBJECTIVE_TERMINAL, "UNLOCK WEST LOCK", "Hack West Fortress Wing", 1, -27f, 0f, 6f, "West seal open. Hack the East Wing next."),
            InteractiveNodeSpec("e12_obj2", NodeType.OBJECTIVE_TERMINAL, "UNLOCK EAST LOCK", "Hack East Fortress Wing", 2, 27f, 0f, 6f, "Vault unsealed! Download Ekk's nuclear coordinates inside the Citadel."),
            InteractiveNodeSpec("e12_obj3", NodeType.OBJECTIVE_TERMINAL, "DOWNLOAD BOMB LOCATION", "Hack Ekk's Citadel Mainframe", 3, 0f, 0f, -26f, "Coordinates locked! Escape via the NE helipad."),
            InteractiveNodeSpec("e12_extract", NodeType.EXTRACTION_ZONE, "EXTRACT AT NE PAD", "Reach NE Extraction Helipad", 4, 29f, 0.25f, -41f),
            InteractiveNodeSpec("e12_med", NodeType.MEDKIT_CRATE, "PICK UP MEDKIT", x = 22f, y = 0f, z = 9f),
            InteractiveNodeSpec("e12_ammo", NodeType.AMMO_CRATE, "RESUPPLY AMMO", x = -22f, y = 0f, z = 3f),
        ),
    )
}

internal fun buildNuclearInfiltrationMission(): MissionConfig {
    val boxes = mutableListOf<WorldBox>()
    val half = 62f
    addPerimeterWalls(boxes, half, BoxMaterial.BUNKER_DARK)
    addBuildingWithDoor(boxes, "ni_gate", 0f, 26f, 12f, 8f, 3.8f, DoorSide.SOUTH, BoxMaterial.BUNKER_DARK, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "ni_reactor", -24f, -4f, 14f, 14f, 4.8f, DoorSide.EAST, BoxMaterial.RADAR_METAL, BoxMaterial.BUNKER_DARK)
    addBuildingWithDoor(boxes, "ni_vault", 18f, -22f, 18f, 16f, 5.6f, DoorSide.WEST, BoxMaterial.BUNKER_DARK, BoxMaterial.RADAR_METAL)
    addWatchtower(boxes, "wt_ni1", -20f, 20f)
    addWatchtower(boxes, "wt_ni2", 20f, 18f)
    addWatchtower(boxes, "wt_ni3", -10f, -26f)
    addCrate(boxes, "nic1", -8f, 36f, 1.5f)
    addCrate(boxes, "nic2", 8f, 36f, 1.5f)
    addCrate(boxes, "nic3", 2f, 4f, 1.6f)
    boxes += WorldBox("ni_elevator", -32f, 0f, -46f, -22f, 0.25f, -36f, BoxMaterial.HELIPAD_PAD)

    return MissionConfig(
        id = 13, codeName = "MISSION 13", title = "Nuclear Infiltration",
        location = "Ekk's Plutonium Complex — Outer Ring",
        environment = MissionEnvironment.FOGGY_AIRBASE,
        briefingText = "Penetrate Ekk's hidden nuclear complex. Shut down the coolant safety interlock in the western reactor plant, pull the vault elevator authorization key from the northeast control hall, and descend via the northwest lift.",
        initialAnyaComms = "Radiation shielding is heavy here — disable the reactor interlock to open the lower vault elevator.",
        mapHalfExtent = half, playerStartX = 0f, playerStartZ = 50f, playerStartYawDeg = 0f,
        startingWeapons = listOf(WeaponType.KNIFE, WeaponType.MP5SD, WeaponType.GLOCK, WeaponType.AK47, WeaponType.DRAGUNOV),
        boxes = boxes,
        enemies = listOf(
            EnemySpec("n1", EnemyRole.GUARD, listOf(Vec2(-8f, 32f), Vec2(8f, 32f)), 180f),
            EnemySpec("n2", EnemyRole.SNIPER, listOf(Vec2(-20f, 20f)), 155f, spawnY = 4.0f),
            EnemySpec("n3", EnemyRole.SNIPER, listOf(Vec2(20f, 18f)), 205f, spawnY = 4.0f),
            EnemySpec("n4", EnemyRole.OFFICER, listOf(Vec2(-24f, -4f), Vec2(-20f, -4f)), 90f),
            EnemySpec("n5", EnemyRole.GUARD, listOf(Vec2(-6f, 6f), Vec2(8f, 6f)), 180f),
            EnemySpec("n6", EnemyRole.OFFICER, listOf(Vec2(18f, -22f), Vec2(14f, -22f)), 270f),
            EnemySpec("n7", EnemyRole.SNIPER, listOf(Vec2(-10f, -26f)), 180f, spawnY = 4.0f),
            EnemySpec("n8", EnemyRole.GUARD, listOf(Vec2(-22f, -32f), Vec2(-14f, -32f)), 180f),
        ),
        cameras = listOf(
            CameraSpec("cam_n1", 0f, 3.4f, 21.6f, 180f, 45f),
            CameraSpec("cam_n2", -16.6f, 4.0f, -4f, 90f, 45f),
            CameraSpec("cam_n3", 8.6f, 4.2f, -22f, 270f, 48f),
        ),
        nodes = listOf(
            InteractiveNodeSpec("ni_alarm", NodeType.ALARM_BOX, "DISABLE REACTOR ALARM", x = 4f, y = 0f, z = 26f, anyaOnComplete = "Perimeter sensors silenced."),
            InteractiveNodeSpec("ni_obj1", NodeType.OBJECTIVE_TERMINAL, "OVERRIDE REACTOR INTERLOCK", "Disable West Reactor Interlock", 1, -27f, 0f, -4f, "Interlock released! Grab the lift key from the NE Control Hall."),
            InteractiveNodeSpec("ni_obj2", NodeType.OBJECTIVE_TERMINAL, "UNLOCK LOWER ELEVATOR", "Hack NE Control Hall Terminal", 2, 22f, 0f, -22f, "Elevator unlocked! Move to the NW Vault Lift."),
            InteractiveNodeSpec("ni_extract", NodeType.EXTRACTION_ZONE, "ENTER LOWER VAULT LIFT", "Reach NW Vault Elevator", 3, -27f, 0.25f, -41f),
            InteractiveNodeSpec("ni_med", NodeType.MEDKIT_CRATE, "PICK UP MEDKIT", x = -4f, y = 0f, z = 25f),
            InteractiveNodeSpec("ni_armor", NodeType.ARMOR_VEST, "EQUIP KEVLAR VEST", x = -22f, y = 0f, z = 0f),
        ),
    )
}

internal fun buildFindingTheBombMission(): MissionConfig {
    val boxes = mutableListOf<WorldBox>()
    val half = 62f
    addPerimeterWalls(boxes, half, BoxMaterial.BUNKER_DARK)
    addBuildingWithDoor(boxes, "silo_gate", 0f, 24f, 12f, 8f, 3.8f, DoorSide.SOUTH, BoxMaterial.BUNKER_DARK, BoxMaterial.CONCRETE_WALL)
    addBuildingWithDoor(boxes, "silo_vault", 0f, -24f, 22f, 18f, 6.5f, DoorSide.SOUTH, BoxMaterial.BUNKER_DARK, BoxMaterial.RADAR_METAL)
    addBuildingWithDoor(boxes, "substation", -28f, -4f, 12f, 12f, 4.2f, DoorSide.EAST, BoxMaterial.RADAR_METAL, BoxMaterial.BUNKER_DARK)
    addWatchtower(boxes, "wt_silo1", -22f, 20f)
    addWatchtower(boxes, "wt_silo2", 22f, 20f)
    addWatchtower(boxes, "wt_silo3", 24f, -20f)
    addCrate(boxes, "nc1", -10f, 36f, 1.5f)
    addCrate(boxes, "nc2", 10f, 36f, 1.5f)
    addCrate(boxes, "nc3", -14f, 4f, 1.6f)
    addCrate(boxes, "nc4", 14f, 4f, 1.6f)
    boxes += WorldBox("sand_silo1", -18f, 0f, 10f, -8f, 1.25f, 11.4f, BoxMaterial.SAND_BARRIER)
    boxes += WorldBox("sand_silo2", 8f, 0f, 10f, 18f, 1.25f, 11.4f, BoxMaterial.SAND_BARRIER)
    boxes += WorldBox("helipad_silo", 26f, 0f, -46f, 36f, 0.25f, -36f, BoxMaterial.HELIPAD_PAD)

    return MissionConfig(
        id = 14, codeName = "MISSION 14", title = "Finding the Bomb",
        location = "Ekk's Underground Warhead Vault",
        environment = MissionEnvironment.NIGHT_MISSILE_SILO,
        briefingText = "Final Mission. Ekk has armed the plutonium bomb inside her deepest vault. Clear the floodlit perimeter, cut substation blast-door power in the west, disarm the nuclear bomb inside the north vault, and escape by chopper.",
        initialAnyaComms = "This is it, David. Cut the substation power lock first, then disarm that bomb before it's too late!",
        mapHalfExtent = half, playerStartX = 0f, playerStartZ = 50f, playerStartYawDeg = 0f,
        startingWeapons = listOf(WeaponType.KNIFE, WeaponType.MP5SD, WeaponType.GLOCK, WeaponType.AK47, WeaponType.DRAGUNOV),
        boxes = boxes,
        enemies = listOf(
            EnemySpec("m1", EnemyRole.GUARD, listOf(Vec2(-8f, 30f), Vec2(8f, 30f)), 180f),
            EnemySpec("m2", EnemyRole.OFFICER, listOf(Vec2(0f, 24f), Vec2(0f, 20f)), 180f),
            EnemySpec("m3", EnemyRole.SNIPER, listOf(Vec2(-22f, 20f)), 155f, spawnY = 4.0f),
            EnemySpec("m4", EnemyRole.SNIPER, listOf(Vec2(22f, 20f)), 205f, spawnY = 4.0f),
            EnemySpec("m5", EnemyRole.GUARD, listOf(Vec2(-18f, -4f), Vec2(-12f, -4f)), 90f),
            EnemySpec("m6", EnemyRole.OFFICER, listOf(Vec2(-28f, -4f), Vec2(-25f, -6f)), 90f),
            EnemySpec("m7", EnemyRole.GUARD, listOf(Vec2(14f, -8f), Vec2(-14f, -8f)), 180f),
            EnemySpec("m8", EnemyRole.SNIPER, listOf(Vec2(24f, -20f)), 230f, spawnY = 4.0f),
            EnemySpec("m9", EnemyRole.OFFICER, listOf(Vec2(-5f, -24f), Vec2(5f, -24f)), 180f),
            EnemySpec("m10", EnemyRole.OFFICER, listOf(Vec2(0f, -29f), Vec2(0f, -21f)), 180f),
        ),
        cameras = listOf(
            CameraSpec("cam_m1", 0f, 3.5f, 19.6f, 180f, 50f),
            CameraSpec("cam_m2", -21.6f, 3.8f, -4f, 90f, 42f),
            CameraSpec("cam_m3", 0f, 4.8f, -14.6f, 180f, 50f),
            CameraSpec("cam_m4", 11.4f, 4.2f, -24f, 90f, 45f),
        ),
        nodes = listOf(
            InteractiveNodeSpec("silo_alarm", NodeType.ALARM_BOX, "OVERRIDE SILO SECURITY", x = 4f, y = 0f, z = 24f, anyaOnComplete = "Gatehouse security grid neutralized."),
            InteractiveNodeSpec("silo_obj1", NodeType.OBJECTIVE_TERMINAL, "CUT VAULT BLAST LOCKS", "Disable Power Substation (West)", 1, -30f, 0f, -4f, "Blast door power cut! Enter the north vault and disarm the bomb."),
            InteractiveNodeSpec("silo_obj2", NodeType.OBJECTIVE_TERMINAL, "DISARM PLUTONIUM BOMB", "Disarm Ekk's Bomb (North Vault)", 2, 0f, 0f, -29f, "Bomb disarmed! Get to the NE extraction chopper immediately!"),
            InteractiveNodeSpec("silo_extract", NodeType.EXTRACTION_ZONE, "EXTRACT BY CHOPPER", "Reach NE Extraction Helipad", 3, 31f, 0.25f, -41f),
            InteractiveNodeSpec("silo_med1", NodeType.MEDKIT_CRATE, "PICK UP MEDKIT", x = -4f, y = 0f, z = 23f),
            InteractiveNodeSpec("silo_ammo1", NodeType.AMMO_CRATE, "RESUPPLY AMMO", x = -25f, y = 0f, z = -1f),
            InteractiveNodeSpec("silo_armor", NodeType.ARMOR_VEST, "EQUIP KEVLAR VEST", x = 6f, y = 0f, z = -20f),
        ),
    )
}
