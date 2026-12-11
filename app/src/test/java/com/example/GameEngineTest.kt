package com.example

import com.example.audio.TacticalAudioEngine
import com.example.data.MissionRepository
import com.example.game.EnemyAiState
import com.example.game.GameEngine
import com.example.game.MissionResult
import com.example.game.WeaponType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {
    @Test
    fun mission1LoadsAndPlayerCanMoveAndCompleteObjectives() {
        val audio = TacticalAudioEngine().apply { isMuted = true }
        val engine = GameEngine(audio)
        val mission1 = MissionRepository.getMission(1)
        engine.loadMission(mission1)

        assertEquals(MissionResult.PLAYING, engine.missionResult)
        assertTrue(engine.enemies.isNotEmpty())
        assertTrue(engine.cameras.isNotEmpty())

        // Move forward smoothly
        val startZ = engine.playerZ
        engine.moveInputY = 1f
        repeat(20) { engine.step(0.03f) }
        assertTrue("Player should advance North (-Z)", engine.playerZ < startZ)

        // Suppressed MP5SD3 stays silent for distant guards
        engine.selectWeapon(WeaponType.MP5SD)
        engine.triggerSingleFire()
        engine.step(0.03f)
        val distantGuard = engine.enemies.last()
        assertEquals(EnemyAiState.PATROL, distantGuard.state)

        // Move near objective 1 and interact
        val obj1 = mission1.nodes.first { it.id == "obj_1" }
        engine.playerX = obj1.x
        engine.playerZ = obj1.z + 1.0f
        engine.step(0.06f)
        assertNotNull(engine.hudState.value.nearbyPrompt)
        engine.interact()
        assertTrue(engine.nodes.first { it.spec.id == "obj_1" }.isCompleted)

        // Move near objective 2 and interact
        val obj2 = mission1.nodes.first { it.id == "obj_2" }
        engine.playerX = obj2.x
        engine.playerZ = obj2.z + 1.0f
        engine.step(0.06f)
        engine.interact()
        assertTrue(engine.nodes.first { it.spec.id == "obj_2" }.isCompleted)

        // Move to extraction helipad -> Victory!
        val ex = mission1.nodes.first { it.id == "extract_1" }
        engine.playerX = ex.x
        engine.playerZ = ex.z
        engine.step(0.05f)
        assertEquals(MissionResult.VICTORY, engine.missionResult)
    }

    @Test
    fun allFourteenMissionsHaveValidSpawnAndObjectives() {
        val audio = TacticalAudioEngine().apply { isMuted = true }
        val engine = GameEngine(audio)
        assertEquals(14, MissionRepository.missions.size)
        for ((index, m) in MissionRepository.missions.withIndex()) {
            assertEquals(index + 1, m.id)
            engine.loadMission(m)
            assertFalse("Mission ${m.id} must have boxes", m.boxes.isEmpty())
            assertFalse("Mission ${m.id} must have enemies", m.enemies.isEmpty())
            assertTrue("Mission ${m.id} must have extraction", m.nodes.any { it.type == com.example.game.NodeType.EXTRACTION_ZONE })
            assertTrue("Mission ${m.id} must have objectives", m.nodes.any { it.type == com.example.game.NodeType.OBJECTIVE_TERMINAL })
        }
    }

    @Test
    fun momentumPhysicsParticlesRecoilAndFpsTelemetryWork() {
        val audio = TacticalAudioEngine().apply { isMuted = true }
        val engine = GameEngine(audio)
        engine.loadMission(MissionRepository.getMission(1))

        // 1. Momentum carries player briefly after releasing movement input
        engine.moveInputY = 1f
        repeat(15) { engine.step(0.016f) }
        val speedWhileHeld = kotlin.math.abs(engine.playerVz)
        assertTrue("Player should build forward velocity", speedWhileHeld > 1f)
        engine.moveInputY = 0f
        engine.step(0.016f)
        assertTrue("Momentum should decay smoothly rather than snapping to zero", kotlin.math.abs(engine.playerVz) > 0.1f)

        // 2. Firing spawns brass casing particle & triggers recoil/muzzle light
        engine.selectWeapon(WeaponType.AK47)
        engine.triggerSingleFire()
        assertTrue("Firing should spawn particles (casing/impact)", engine.particles.isNotEmpty())
        assertTrue("Firing should kick recoil pitch", engine.recoilPitchOffset > 0f)
        assertTrue("Firing should illuminate muzzle dynamic light", engine.muzzleLightTimer > 0f)

        // 3. Jump and land smoothly triggers landing dip
        engine.jump()
        assertFalse(engine.isGrounded)
        repeat(60) { engine.step(0.016f) }
        assertTrue("Player should land back on ground", engine.isGrounded)

        // 4. FPS telemetry updates smoothly around ~60 FPS
        repeat(35) { engine.step(1f / 60f) }
        assertTrue("FPS telemetry should report ~60 FPS", engine.currentFps in 55..65)
    }
}
