package com.example.data

import com.example.game.BoxMaterial
import com.example.game.WorldBox

enum class DoorSide { NORTH, SOUTH, EAST, WEST }

internal fun addPerimeterWalls(boxes: MutableList<WorldBox>, half: Float, mat: BoxMaterial) {
    val h = 3.2f
    val t = 1.0f
    boxes += WorldBox("wall_n", -half, 0f, -half, half, h, -half + t, mat)
    boxes += WorldBox("wall_s", -half, 0f, half - t, half, h, half, mat)
    boxes += WorldBox("wall_w", -half, 0f, -half, -half + t, h, half, mat)
    boxes += WorldBox("wall_e", half - t, 0f, -half, half, h, half, mat)
}

internal fun addBuildingWithDoor(
    boxes: MutableList<WorldBox>,
    id: String,
    cx: Float,
    cz: Float,
    w: Float,
    d: Float,
    h: Float,
    doorSide: DoorSide,
    wallMat: BoxMaterial,
    roofMat: BoxMaterial,
) {
    val t = 0.55f
    val doorHalf = 1.55f
    val x0 = cx - w * 0.5f
    val x1 = cx + w * 0.5f
    val z0 = cz - d * 0.5f
    val z1 = cz + d * 0.5f

    boxes += WorldBox("${id}_roof", x0, h, z0, x1, h + 0.4f, z1, roofMat)

    if (doorSide == DoorSide.NORTH) {
        boxes += WorldBox("${id}_n1", x0, 0f, z0, cx - doorHalf, h, z0 + t, wallMat)
        boxes += WorldBox("${id}_n2", cx + doorHalf, 0f, z0, x1, h, z0 + t, wallMat)
        boxes += WorldBox("${id}_nl", cx - doorHalf, 2.6f, z0, cx + doorHalf, h, z0 + t, wallMat)
    } else {
        boxes += WorldBox("${id}_n", x0, 0f, z0, x1, h, z0 + t, wallMat)
    }
    if (doorSide == DoorSide.SOUTH) {
        boxes += WorldBox("${id}_s1", x0, 0f, z1 - t, cx - doorHalf, h, z1, wallMat)
        boxes += WorldBox("${id}_s2", cx + doorHalf, 0f, z1 - t, x1, h, z1, wallMat)
        boxes += WorldBox("${id}_sl", cx - doorHalf, 2.6f, z1 - t, cx + doorHalf, h, z1, wallMat)
    } else {
        boxes += WorldBox("${id}_s", x0, 0f, z1 - t, x1, h, z1, wallMat)
    }
    if (doorSide == DoorSide.WEST) {
        boxes += WorldBox("${id}_w1", x0, 0f, z0, x0 + t, h, cz - doorHalf, wallMat)
        boxes += WorldBox("${id}_w2", x0, 0f, cz + doorHalf, x0 + t, h, z1, wallMat)
        boxes += WorldBox("${id}_wl", x0, 2.6f, cz - doorHalf, x0 + t, h, cz + doorHalf, wallMat)
    } else {
        boxes += WorldBox("${id}_w", x0, 0f, z0, x0 + t, h, z1, wallMat)
    }
    if (doorSide == DoorSide.EAST) {
        boxes += WorldBox("${id}_e1", x1 - t, 0f, z0, x1, h, cz - doorHalf, wallMat)
        boxes += WorldBox("${id}_e2", x1 - t, 0f, cz + doorHalf, x1, h, z1, wallMat)
        boxes += WorldBox("${id}_el", x1 - t, 2.6f, cz - doorHalf, x1, h, cz + doorHalf, wallMat)
    } else {
        boxes += WorldBox("${id}_e", x1 - t, 0f, z0, x1, h, z1, wallMat)
    }
}

internal fun addWatchtower(boxes: MutableList<WorldBox>, id: String, cx: Float, cz: Float) {
    val half = 1.6f
    val p = 0.35f
    val deckY = 4.0f
    boxes += WorldBox("${id}_p1", cx - half, 0f, cz - half, cx - half + p, deckY, cz - half + p, BoxMaterial.WATCHTOWER_PILLAR)
    boxes += WorldBox("${id}_p2", cx + half - p, 0f, cz - half, cx + half, deckY, cz - half + p, BoxMaterial.WATCHTOWER_PILLAR)
    boxes += WorldBox("${id}_p3", cx - half, 0f, cz + half - p, cx - half + p, deckY, cz + half, BoxMaterial.WATCHTOWER_PILLAR)
    boxes += WorldBox("${id}_p4", cx + half - p, 0f, cz + half - p, cx + half, deckY, cz + half, BoxMaterial.WATCHTOWER_PILLAR)
    boxes += WorldBox("${id}_deck", cx - half - 0.3f, deckY - 0.3f, cz - half - 0.3f, cx + half + 0.3f, deckY, cz + half + 0.3f, BoxMaterial.CONCRETE_WALL)
    boxes += WorldBox("${id}_roof", cx - half - 0.3f, deckY + 2.5f, cz - half - 0.3f, cx + half + 0.3f, deckY + 2.8f, cz + half + 0.3f, BoxMaterial.SNOW_ROOF)
}

internal fun addCrate(boxes: MutableList<WorldBox>, id: String, x: Float, z: Float, size: Float) {
    val h = size * 0.5f
    boxes += WorldBox(id, x - h, 0f, z - h, x + h, size, z + h, BoxMaterial.WOOD_CRATE)
}
