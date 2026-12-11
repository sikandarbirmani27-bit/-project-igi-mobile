package com.example.renderer

import android.graphics.Bitmap
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.opengl.Matrix
import com.example.game.BoxMaterial
import com.example.game.EnemyAiState
import com.example.game.EnemyRole
import com.example.game.GameEngine
import com.example.game.MissionEnvironment
import com.example.game.NodeType
import com.example.game.WeaponType
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class IgiGlRenderer(
    private val engine: GameEngine,
) : GLSurfaceView.Renderer {

    // Main PBR-inspired Blinn-Phong + dynamic point light shader
    private var program = 0
    private var aPosLoc = 0
    private var aNormLoc = 0
    private var aTexLoc = 0
    private var uMvpLoc = 0
    private var uModelLoc = 0
    private var uCameraPosLoc = 0
    private var uSunDirLoc = 0
    private var uSunColorLoc = 0
    private var uSkyAmbientLoc = 0
    private var uGroundAmbientLoc = 0
    private var uPointLightPosLoc = 0
    private var uPointLightColorLoc = 0
    private var uColorTintLoc = 0
    private var uFogColorLoc = 0
    private var uFogDensityLoc = 0
    private var uTexLoc = 0
    private var uUnlitLoc = 0
    private var uSpecularLoc = 0
    private var uShininessLoc = 0

    // Atmospheric sky dome shader
    private var skyProgram = 0
    private var skyPosLoc = 0
    private var skyMvpLoc = 0
    private var skyZenithLoc = 0
    private var skyHorizonLoc = 0
    private var skySunDirLoc = 0
    private var skySunColorLoc = 0
    private var skyIsNightLoc = 0

    // GPU Vertex Buffer Objects (eliminates per-draw client memory copies for 60 FPS)
    private var cubeVboId = 0
    private var groundVboId = 0
    private var skyVboId = 0
    private var skyVertexCount = 0
    private var mountainVboId = 0
    private var mountainVertexCount = 0
    private var lineVboId = 0
    private var boundVboId = 0

    // Pre-allocated scratch buffers/arrays (zero per-frame heap allocations)
    private lateinit var lineBuffer: FloatBuffer
    private val lineFloats = FloatArray(16)

    private val textures = HashMap<BoxMaterial, Int>()
    private var groundTexId = 0
    private var whiteTexId = 0
    private var shadowTexId = 0
    private var lastEnv: MissionEnvironment? = null

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val worldVpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var surfaceWidth = 1
    private var surfaceHeight = 1
    private var lastFrameNs = 0L

    // Environment palette state
    private var fogR = 0.30f
    private var fogG = 0.37f
    private var fogB = 0.42f
    private var fogDensity = 0.015f
    private var zenithR = 0.18f
    private var zenithG = 0.30f
    private var zenithB = 0.44f
    private var sunDirX = 0.48f
    private var sunDirY = 0.62f
    private var sunDirZ = 0.42f
    private var sunR = 1.0f
    private var sunG = 0.96f
    private var sunB = 0.88f
    private var skyAmbR = 0.44f
    private var skyAmbG = 0.48f
    private var skyAmbB = 0.54f
    private var gndAmbR = 0.24f
    private var gndAmbG = 0.26f
    private var gndAmbB = 0.26f
    private var isNightEnv = 0f

    // Reusable tint outputs (avoids Triple allocation per box)
    private var tintR = 1f
    private var tintG = 1f
    private var tintB = 1f
    private var matSpec = 0.15f
    private var matShininess = 16f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        program = createShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        aPosLoc = GLES20.glGetAttribLocation(program, "aPosition")
        aNormLoc = GLES20.glGetAttribLocation(program, "aNormal")
        aTexLoc = GLES20.glGetAttribLocation(program, "aTexCoord")
        uMvpLoc = GLES20.glGetUniformLocation(program, "uMvpMatrix")
        uModelLoc = GLES20.glGetUniformLocation(program, "uModelMatrix")
        uCameraPosLoc = GLES20.glGetUniformLocation(program, "uCameraPos")
        uSunDirLoc = GLES20.glGetUniformLocation(program, "uSunDir")
        uSunColorLoc = GLES20.glGetUniformLocation(program, "uSunColor")
        uSkyAmbientLoc = GLES20.glGetUniformLocation(program, "uSkyAmbient")
        uGroundAmbientLoc = GLES20.glGetUniformLocation(program, "uGroundAmbient")
        uPointLightPosLoc = GLES20.glGetUniformLocation(program, "uPointLightPos")
        uPointLightColorLoc = GLES20.glGetUniformLocation(program, "uPointLightColor")
        uColorTintLoc = GLES20.glGetUniformLocation(program, "uColorTint")
        uFogColorLoc = GLES20.glGetUniformLocation(program, "uFogColor")
        uFogDensityLoc = GLES20.glGetUniformLocation(program, "uFogDensity")
        uTexLoc = GLES20.glGetUniformLocation(program, "uTexture")
        uUnlitLoc = GLES20.glGetUniformLocation(program, "uUnlit")
        uSpecularLoc = GLES20.glGetUniformLocation(program, "uSpecular")
        uShininessLoc = GLES20.glGetUniformLocation(program, "uShininess")

        skyProgram = createShaderProgram(SKY_VERTEX_SHADER, SKY_FRAGMENT_SHADER)
        skyPosLoc = GLES20.glGetAttribLocation(skyProgram, "aPosition")
        skyMvpLoc = GLES20.glGetUniformLocation(skyProgram, "uMvpMatrix")
        skyZenithLoc = GLES20.glGetUniformLocation(skyProgram, "uZenithColor")
        skyHorizonLoc = GLES20.glGetUniformLocation(skyProgram, "uHorizonColor")
        skySunDirLoc = GLES20.glGetUniformLocation(skyProgram, "uSunDir")
        skySunColorLoc = GLES20.glGetUniformLocation(skyProgram, "uSunColor")
        skyIsNightLoc = GLES20.glGetUniformLocation(skyProgram, "uIsNight")

        lineBuffer = ByteBuffer.allocateDirect(16 * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()

        initVbos()
        buildProceduralTextures()
        lastFrameNs = System.nanoTime()
    }

    private fun initVbos() {
        val vboIds = IntArray(5)
        GLES20.glGenBuffers(5, vboIds, 0)
        cubeVboId = vboIds[0]
        groundVboId = vboIds[1]
        skyVboId = vboIds[2]
        mountainVboId = vboIds[3]
        lineVboId = vboIds[4]

        uploadStaticVbo(cubeVboId, UNIT_CUBE_VERTICES)
        uploadStaticVbo(groundVboId, createGroundQuadVertices(115f, 44f))

        val skyVerts = createSkyDomeVertices(radius = 155f)
        skyVertexCount = skyVerts.size / 3
        uploadStaticVbo(skyVboId, skyVerts)

        val mountainVerts = createMountainRingVertices(radius = 132f)
        mountainVertexCount = mountainVerts.size / 8
        uploadStaticVbo(mountainVboId, mountainVerts)

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, lineVboId)
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, 16 * 4, null, GLES20.GL_DYNAMIC_DRAW)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
    }

    private fun uploadStaticVbo(vboId: Int, data: FloatArray) {
        val buf = createFloatBuffer(data)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vboId)
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, data.size * 4, buf, GLES20.GL_STATIC_DRAW)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        surfaceWidth = width.coerceAtLeast(1)
        surfaceHeight = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, surfaceWidth, surfaceHeight)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastFrameNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        lastFrameNs = now

        engine.step(dt)

        engine.withLock {
            val env = engine.mission.environment
            if (env != lastEnv) {
                applyEnvironmentPalette(env)
                lastEnv = env
            }

            GLES20.glClearColor(fogR, fogG, fogB, 1f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

            val fov = when {
                engine.binocularsActive -> when (engine.zoomLevel) {
                    8 -> 12f
                    4 -> 22f
                    else -> 36f
                }
                engine.isScoped && engine.currentWeapon.hasScope -> 16f
                engine.isScoped -> 42f
                else -> 68f
            }
            val aspect = surfaceWidth.toFloat() / surfaceHeight.toFloat()
            Matrix.perspectiveM(projMatrix, 0, fov, aspect, 0.08f, 220f)

            val eyeX = engine.playerX
            val eyeY = engine.playerY + engine.eyeHeight + engine.cameraBobY + engine.landingDip
            val eyeZ = engine.playerZ
            val yawRad = Math.toRadians(engine.playerYawDeg.toDouble())
            val pitchRad = Math.toRadians((engine.playerPitchDeg + engine.recoilPitchOffset).toDouble())
            val lookX = eyeX + (sin(yawRad) * cos(pitchRad)).toFloat()
            val lookY = eyeY + sin(pitchRad).toFloat()
            val lookZ = eyeZ - (cos(yawRad) * cos(pitchRad)).toFloat()

            Matrix.setLookAtM(viewMatrix, 0, eyeX, eyeY, eyeZ, lookX, lookY, lookZ, 0f, 1f, 0f)
            Matrix.multiplyMM(worldVpMatrix, 0, projMatrix, 0, viewMatrix, 0)
            System.arraycopy(worldVpMatrix, 0, vpMatrix, 0, 16)

            // 0. Atmospheric Sky Dome (no depth write)
            drawSkyDome(eyeX, eyeY, eyeZ)

            // Switch to main world shader
            GLES20.glUseProgram(program)
            boundVboId = 0
            GLES20.glUniform3f(uCameraPosLoc, eyeX, eyeY, eyeZ)
            GLES20.glUniform3f(uSunDirLoc, sunDirX, sunDirY, sunDirZ)
            GLES20.glUniform3f(uSunColorLoc, sunR, sunG, sunB)
            GLES20.glUniform3f(uSkyAmbientLoc, skyAmbR, skyAmbG, skyAmbB)
            GLES20.glUniform3f(uGroundAmbientLoc, gndAmbR, gndAmbG, gndAmbB)
            GLES20.glUniform3f(uFogColorLoc, fogR, fogG, fogB)
            GLES20.glUniform1f(uFogDensityLoc, fogDensity)
            GLES20.glUniform1i(uTexLoc, 0)

            // Dynamic point light: player muzzle flash takes priority, else base alarm klaxon pulse
            if (engine.muzzleLightTimer > 0f) {
                val intensity = (engine.muzzleLightTimer / 0.085f).coerceIn(0f, 1f) * 2.2f
                val lx = eyeX + sin(yawRad).toFloat() * 0.8f
                val lz = eyeZ - cos(yawRad).toFloat() * 0.8f
                GLES20.glUniform3f(uPointLightPosLoc, lx, eyeY - 0.1f, lz)
                GLES20.glUniform3f(uPointLightColorLoc, 1.0f * intensity, 0.72f * intensity, 0.25f * intensity)
            } else if (engine.alarmActive) {
                val klaxon = 0.55f + 0.45f * sin(engine.elapsedSeconds * 7.5f)
                GLES20.glUniform3f(uPointLightPosLoc, eyeX, eyeY + 6f, eyeZ)
                GLES20.glUniform3f(uPointLightColorLoc, 1.15f * klaxon, 0.14f * klaxon, 0.14f * klaxon)
            } else {
                GLES20.glUniform3f(uPointLightPosLoc, 0f, -100f, 0f)
                GLES20.glUniform3f(uPointLightColorLoc, 0f, 0f, 0f)
            }

            // 1. Distant horizon mountain silhouettes
            drawMountains(eyeX * 0.45f, eyeZ * 0.45f)

            // 2. Ground terrain
            drawGround()

            // 3. Ground contact shadows for props & enemies
            drawContactShadows()

            // 4. World structures (buildings, crates, towers, train cars, walls)
            val boxes = engine.mission.boxes
            for (i in 0 until boxes.size) {
                val box = boxes[i]
                val texId = textures[box.material] ?: whiteTexId
                applyMaterialProps(box.material)
                drawBox(
                    cx = box.centerX,
                    cy = box.centerY,
                    cz = box.centerZ,
                    sx = box.sizeX,
                    sy = box.sizeY,
                    sz = box.sizeZ,
                    yawDeg = 0f,
                    texId = texId,
                    r = tintR, g = tintG, b = tintB, a = 1f,
                    unlit = false,
                    specular = matSpec,
                    shininess = matShininess,
                )
            }

            // 5. Interactive nodes
            drawInteractiveNodes()

            // 6. Security cameras & sweeping laser cones
            drawSecurityCameras()

            // 7. Enemies (multi-part + ragdoll fall)
            drawEnemies()

            // 8. 3D Particles (sparks, dust, blood, brass casings, snow)
            drawParticles()

            // 9. Bullet tracers
            drawTracers()

            // 10. First-person weapon viewmodel
            if (!engine.binocularsActive && !(engine.isScoped && engine.currentWeapon.hasScope)) {
                drawFirstPersonWeapon()
            }
        }
    }

    private fun applyEnvironmentPalette(env: MissionEnvironment) {
        when (env) {
            MissionEnvironment.SNOWY_TRAINYARD -> {
                fogR = 0.44f; fogG = 0.52f; fogB = 0.59f; fogDensity = 0.0115f
                zenithR = 0.18f; zenithG = 0.34f; zenithB = 0.52f
                sunDirX = 0.45f; sunDirY = 0.52f; sunDirZ = 0.40f
                sunR = 0.98f; sunG = 0.95f; sunB = 0.90f
                skyAmbR = 0.48f; skyAmbG = 0.54f; skyAmbB = 0.62f
                gndAmbR = 0.34f; gndAmbG = 0.37f; gndAmbB = 0.40f
                isNightEnv = 0f
            }
            MissionEnvironment.HIGHLAND_SAM_BASE -> {
                fogR = 0.34f; fogG = 0.45f; fogB = 0.48f; fogDensity = 0.0095f
                zenithR = 0.15f; zenithG = 0.38f; zenithB = 0.62f
                sunDirX = 0.55f; sunDirY = 0.68f; sunDirZ = 0.32f
                sunR = 1.0f; sunG = 0.96f; sunB = 0.84f
                skyAmbR = 0.45f; skyAmbG = 0.52f; skyAmbB = 0.58f
                gndAmbR = 0.25f; gndAmbG = 0.29f; gndAmbB = 0.23f
                isNightEnv = 0f
            }
            MissionEnvironment.FOGGY_AIRBASE -> {
                fogR = 0.36f; fogG = 0.41f; fogB = 0.45f; fogDensity = 0.0145f
                zenithR = 0.24f; zenithG = 0.30f; zenithB = 0.36f
                sunDirX = 0.35f; sunDirY = 0.45f; sunDirZ = 0.55f
                sunR = 0.85f; sunG = 0.86f; sunB = 0.82f
                skyAmbR = 0.44f; skyAmbG = 0.47f; skyAmbB = 0.50f
                gndAmbR = 0.24f; gndAmbG = 0.25f; gndAmbB = 0.26f
                isNightEnv = 0f
            }
            MissionEnvironment.NIGHT_MISSILE_SILO -> {
                fogR = 0.04f; fogG = 0.07f; fogB = 0.12f; fogDensity = 0.0175f
                zenithR = 0.02f; zenithG = 0.04f; zenithB = 0.09f
                sunDirX = -0.38f; sunDirY = 0.60f; sunDirZ = 0.48f
                sunR = 0.42f; sunG = 0.52f; sunB = 0.72f
                skyAmbR = 0.16f; skyAmbG = 0.22f; skyAmbB = 0.34f
                gndAmbR = 0.08f; gndAmbG = 0.10f; gndAmbB = 0.13f
                isNightEnv = 1f
            }
        }
        groundTexId = createTerrainTexture(env)
    }

    private fun drawSkyDome(camX: Float, camY: Float, camZ: Float) {
        GLES20.glUseProgram(skyProgram)
        GLES20.glDepthMask(false)
        GLES20.glDisable(GLES20.GL_CULL_FACE)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, camX, camY, camZ)
        Matrix.multiplyMM(mvpMatrix, 0, worldVpMatrix, 0, modelMatrix, 0)

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, skyVboId)
        GLES20.glEnableVertexAttribArray(skyPosLoc)
        GLES20.glVertexAttribPointer(skyPosLoc, 3, GLES20.GL_FLOAT, false, 12, 0)
        GLES20.glDisableVertexAttribArray(aNormLoc)
        GLES20.glDisableVertexAttribArray(aTexLoc)

        GLES20.glUniformMatrix4fv(skyMvpLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniform3f(skyZenithLoc, zenithR, zenithG, zenithB)
        GLES20.glUniform3f(skyHorizonLoc, fogR, fogG, fogB)
        GLES20.glUniform3f(skySunDirLoc, sunDirX, sunDirY, sunDirZ)
        GLES20.glUniform3f(skySunColorLoc, sunR, sunG, sunB)
        GLES20.glUniform1f(skyIsNightLoc, isNightEnv)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, skyVertexCount)

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glDepthMask(true)
    }

    private fun drawMountains(offsetX: Float, offsetZ: Float) {
        GLES20.glDisable(GLES20.GL_CULL_FACE)
        bindVboVertexLayout(mountainVboId)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, offsetX, 0f, offsetZ)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, whiteTexId)
        GLES20.glUniformMatrix4fv(uMvpLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelLoc, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(uColorTintLoc, fogR * 0.72f, fogG * 0.74f, fogB * 0.80f, 1f)
        GLES20.glUniform1f(uUnlitLoc, 0.35f)
        GLES20.glUniform1f(uSpecularLoc, 0f)
        GLES20.glUniform1f(uShininessLoc, 8f)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mountainVertexCount)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
    }

    private fun drawGround() {
        bindVboVertexLayout(groundVboId)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, groundTexId)
        GLES20.glUniformMatrix4fv(uMvpLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelLoc, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(uColorTintLoc, 1f, 1f, 1f, 1f)
        GLES20.glUniform1f(uUnlitLoc, 0f)
        val groundSpec = if (engine.mission.environment == MissionEnvironment.SNOWY_TRAINYARD) 0.14f else 0.05f
        GLES20.glUniform1f(uSpecularLoc, groundSpec)
        GLES20.glUniform1f(uShininessLoc, 12f)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 6)
    }

    private fun drawContactShadows() {
        GLES20.glDepthMask(false)
        val enemies = engine.enemies
        for (i in 0 until enemies.size) {
            val e = enemies[i]
            val sx = if (e.state == EnemyAiState.DEAD) 1.35f else 0.92f
            val sz = if (e.state == EnemyAiState.DEAD) 1.35f else 0.92f
            drawBox(e.x, e.y + 0.015f, e.z, sx, 0.02f, sz, e.yawDeg, shadowTexId, 0f, 0f, 0f, 0.45f, true, 0f, 8f)
        }
        val nodes = engine.nodes
        for (i in 0 until nodes.size) {
            val node = nodes[i]
            if (node.isCompleted) continue
            val s = node.spec
            if (s.type == NodeType.EXTRACTION_ZONE || s.type == NodeType.ALARM_BOX) continue
            drawBox(s.x, s.y + 0.015f, s.z, 1.05f, 0.02f, 1.05f, 0f, shadowTexId, 0f, 0f, 0f, 0.38f, true, 0f, 8f)
        }
        GLES20.glDepthMask(true)
    }

    private fun drawInteractiveNodes() {
        val t = engine.elapsedSeconds
        val pulse = 0.72f + 0.28f * sin(t * 4.5f)
        val nodes = engine.nodes
        for (i in 0 until nodes.size) {
            val node = nodes[i]
            val s = node.spec
            if (node.isCompleted && s.type != NodeType.EXTRACTION_ZONE) continue
            when (s.type) {
                NodeType.OBJECTIVE_TERMINAL -> {
                    drawBox(s.x, s.y + 0.48f, s.z, 0.90f, 0.96f, 0.68f, 0f, textures[BoxMaterial.BUNKER_DARK] ?: whiteTexId, 0.6f, 0.65f, 0.68f, 1f, false, 0.35f, 24f)
                    drawBox(s.x, s.y + 1.18f, s.z, 0.66f, 0.44f, 0.16f, 0f, whiteTexId, 0.14f, 0.16f, 0.18f, 1f, false, 0.4f, 32f)
                    drawBox(s.x, s.y + 1.18f, s.z, 0.58f, 0.36f, 0.18f, 0f, whiteTexId, 0.2f * pulse, 1f * pulse, 0.45f * pulse, 1f, true)
                }
                NodeType.ALARM_BOX -> {
                    val c = if (engine.alarmActive) 1f else 0.75f
                    drawBox(s.x, s.y + 1.25f, s.z, 0.42f, 0.52f, 0.22f, 0f, whiteTexId, 0.9f * c, 0.22f, 0.18f, 1f, false, 0.4f, 28f)
                    drawBox(s.x, s.y + 1.56f, s.z, 0.14f, 0.14f, 0.14f, 0f, whiteTexId, 1f * pulse, 0.2f, 0.2f, 1f, true)
                }
                NodeType.MEDKIT_CRATE -> {
                    drawBox(s.x, s.y + 0.18f, s.z, 0.55f, 0.34f, 0.40f, 15f, whiteTexId, 0.92f, 0.95f, 0.92f, 1f, false, 0.25f, 20f)
                    drawBox(s.x, s.y + 0.37f, s.z, 0.24f, 0.04f, 0.08f, 15f, whiteTexId, 0.9f, 0.15f, 0.2f, 1f, true)
                    drawBox(s.x, s.y + 0.37f, s.z, 0.08f, 0.04f, 0.24f, 15f, whiteTexId, 0.9f, 0.15f, 0.2f, 1f, true)
                }
                NodeType.AMMO_CRATE -> {
                    drawBox(s.x, s.y + 0.22f, s.z, 0.65f, 0.42f, 0.42f, -10f, textures[BoxMaterial.WOOD_CRATE] ?: whiteTexId, 0.68f, 0.72f, 0.45f, 1f, false, 0.15f, 16f)
                    drawBox(s.x, s.y + 0.45f, s.z, 0.48f, 0.05f, 0.14f, -10f, whiteTexId, 0.92f, 0.72f, 0.22f, 1f, false, 0.45f, 32f)
                }
                NodeType.ARMOR_VEST -> {
                    drawBox(s.x, s.y + 0.24f, s.z, 0.50f, 0.44f, 0.36f, 0f, whiteTexId, 0.22f, 0.66f, 0.88f, 1f, false, 0.2f, 18f)
                }
                NodeType.EXTRACTION_ZONE -> {
                    val ready = engine.nodes.none { it.spec.type == NodeType.OBJECTIVE_TERMINAL && !it.isCompleted }
                    if (ready) {
                        drawBox(s.x, s.y + 2.2f, s.z, 0.24f, 4.4f, 0.24f, t * 55f, whiteTexId, 0.2f, 0.95f * pulse, 0.48f, 0.50f, true)
                    }
                    drawBox(s.x, s.y + 0.04f, s.z, 3.8f, 0.06f, 3.8f, 0f, whiteTexId, if (ready) 0.22f else 0.45f, if (ready) 0.85f else 0.52f, 0.32f, 0.55f, true)
                }
            }
        }
    }

    private fun drawSecurityCameras() {
        val cameras = engine.cameras
        for (i in 0 until cameras.size) {
            val cam = cameras[i]
            if (cam.isDestroyed) continue
            val s = cam.spec
            drawBox(s.x, s.y + 0.14f, s.z, 0.18f, 0.22f, 0.18f, 0f, whiteTexId, 0.35f, 0.38f, 0.4f, 1f, false, 0.45f, 32f)
            drawBox(s.x, s.y, s.z, 0.24f, 0.20f, 0.48f, cam.currentYawDeg, whiteTexId, 0.75f, 0.78f, 0.80f, 1f, false, 0.55f, 40f)
            if (cam.isActive) {
                val ledR = if (cam.detectProgress > 0.15f) 1f else 0.2f
                val ledG = if (cam.detectProgress > 0.15f) 0.2f else 0.95f
                drawBox(s.x, s.y + 0.12f, s.z, 0.10f, 0.10f, 0.10f, cam.currentYawDeg, whiteTexId, ledR, ledG, 0.2f, 1f, true)

                val yawRad = Math.toRadians(cam.currentYawDeg.toDouble())
                val fx = sin(yawRad).toFloat()
                val fz = -cos(yawRad).toFloat()
                val beamLen = min(s.range * 0.55f, 9.5f)
                drawBox(
                    cx = s.x + fx * (beamLen * 0.5f),
                    cy = s.y - 0.85f,
                    cz = s.z + fz * (beamLen * 0.5f),
                    sx = 1.6f,
                    sy = 0.08f,
                    sz = beamLen,
                    yawDeg = cam.currentYawDeg,
                    texId = whiteTexId,
                    r = if (cam.detectProgress > 0.1f) 1f else 0.25f,
                    g = if (cam.detectProgress > 0.1f) 0.25f else 0.9f,
                    b = 0.35f,
                    a = 0.20f,
                    unlit = true,
                )
            }
        }
    }

    private fun drawEnemies() {
        val enemies = engine.enemies
        for (i in 0 until enemies.size) {
            val e = enemies[i]
            val hitFlash = e.hitFlashTimer > 0f
            val uniformR: Float
            val uniformG: Float
            val uniformB: Float
            when (e.role) {
                EnemyRole.GUARD -> { uniformR = 0.35f; uniformG = 0.41f; uniformB = 0.30f }
                EnemyRole.OFFICER -> { uniformR = 0.24f; uniformG = 0.31f; uniformB = 0.38f }
                EnemyRole.SNIPER -> { uniformR = 0.58f; uniformG = 0.61f; uniformB = 0.59f }
            }
            val r = if (hitFlash) 1f else uniformR
            val g = if (hitFlash) 0.35f else uniformG
            val b = if (hitFlash) 0.35f else uniformB

            // Ragdoll death tilt & collapse
            if (e.state == EnemyAiState.DEAD) {
                val p = e.deathProgress.coerceIn(0f, 1f)
                val fallAngle = p * 86f
                val fallY = e.y + 0.16f + (1f - p) * 0.75f
                drawOrientedBox(e.x, fallY, e.z, 0.52f, 0.64f, 0.30f, e.deathFallDirDeg, fallAngle, 0f, whiteTexId, r * 0.82f, g * 0.82f, b * 0.82f, 1f, false, 0.12f, 12f)
                drawOrientedBox(e.x, fallY + (1f - p) * 0.46f, e.z, 0.28f, 0.30f, 0.28f, e.deathFallDirDeg, fallAngle, 0f, whiteTexId, 0.70f, 0.60f, 0.52f, 1f, false, 0.1f, 12f)
                continue
            }

            val legSwing = if (e.state == EnemyAiState.PATROL || e.state == EnemyAiState.COMBAT) {
                sin(e.walkPhase) * 0.20f
            } else 0f

            val yawRad = Math.toRadians(e.yawDeg.toDouble())
            val rightX = cos(yawRad).toFloat()
            val rightZ = sin(yawRad).toFloat()
            val fwdX = sin(yawRad).toFloat()
            val fwdZ = -cos(yawRad).toFloat()

            // Boots & legs
            drawBox(e.x - rightX * 0.14f + fwdX * legSwing, e.y + 0.42f, e.z - rightZ * 0.14f + fwdZ * legSwing, 0.20f, 0.84f, 0.22f, e.yawDeg, whiteTexId, r * 0.72f, g * 0.72f, b * 0.72f, 1f, false, 0.1f, 10f)
            drawBox(e.x + rightX * 0.14f - fwdX * legSwing, e.y + 0.42f, e.z + rightZ * 0.14f - fwdZ * legSwing, 0.20f, 0.84f, 0.22f, e.yawDeg, whiteTexId, r * 0.72f, g * 0.72f, b * 0.72f, 1f, false, 0.1f, 10f)

            // Torso + tactical chest rig/vest
            drawBox(e.x, e.y + 1.12f, e.z, 0.50f, 0.62f, 0.28f, e.yawDeg, whiteTexId, r, g, b, 1f, false, 0.12f, 12f)
            drawBox(e.x, e.y + 1.15f, e.z, 0.46f, 0.38f, 0.33f, e.yawDeg, whiteTexId, r * 0.58f, g * 0.58f, b * 0.58f, 1f, false, 0.18f, 16f)

            // Radio backpack on officers/snipers
            if (e.role != EnemyRole.GUARD) {
                drawBox(e.x - fwdX * 0.20f, e.y + 1.18f, e.z - fwdZ * 0.20f, 0.28f, 0.38f, 0.14f, e.yawDeg, whiteTexId, 0.22f, 0.24f, 0.26f, 1f, false, 0.25f, 20f)
            }

            // Head & helmet/visor
            drawBox(e.x, e.y + 1.60f, e.z, 0.28f, 0.30f, 0.28f, e.yawDeg, whiteTexId, if (hitFlash) 1f else 0.78f, if (hitFlash) 0.4f else 0.66f, if (hitFlash) 0.4f else 0.56f, 1f, false, 0.15f, 12f)
            drawBox(e.x, e.y + 1.72f, e.z, 0.32f, 0.17f, 0.32f, e.yawDeg, whiteTexId, r * 0.85f, g * 0.85f, b * 0.85f, 1f, false, 0.30f, 24f)

            // Weapon held forward (metallic receiver + barrel)
            val weaponLen = if (e.role == EnemyRole.SNIPER) 0.95f else 0.68f
            drawBox(e.x + fwdX * 0.30f + rightX * 0.19f, e.y + 1.18f, e.z + fwdZ * 0.30f + rightZ * 0.19f, 0.08f, 0.10f, weaponLen, e.yawDeg, whiteTexId, 0.16f, 0.17f, 0.19f, 1f, false, 0.65f, 44f)

            // Alert indicator
            if (e.state == EnemyAiState.SUSPICIOUS) {
                drawBox(e.x, e.y + 2.15f, e.z, 0.12f, 0.24f, 0.12f, e.yawDeg, whiteTexId, 0.95f, 0.75f, 0.18f, 1f, true)
            } else if (e.state == EnemyAiState.COMBAT) {
                drawBox(e.x, e.y + 2.15f, e.z, 0.14f, 0.26f, 0.14f, e.yawDeg, whiteTexId, 1f, 0.22f, 0.28f, 1f, true)
            }
        }
    }

    private fun drawParticles() {
        val particles = engine.particles
        for (i in 0 until particles.size) {
            val p = particles[i]
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            drawBox(
                cx = p.x,
                cy = p.y,
                cz = p.z,
                sx = p.size,
                sy = p.size,
                sz = p.size,
                yawDeg = p.life * 220f,
                texId = whiteTexId,
                r = p.r,
                g = p.g,
                b = p.b,
                a = alpha,
                unlit = p.unlit,
                specular = if (p.unlit) 0f else 0.5f,
                shininess = 32f,
            )
        }
    }

    private fun drawTracers() {
        val tracers = engine.tracers
        if (tracers.isEmpty()) return
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, whiteTexId)
        GLES20.glUniform1f(uUnlitLoc, 1f)
        GLES20.glUniform1f(uSpecularLoc, 0f)
        Matrix.setIdentityM(modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uMvpLoc, 1, false, vpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelLoc, 1, false, modelMatrix, 0)
        GLES20.glLineWidth(4.5f)

        bindVboVertexLayout(lineVboId)
        for (i in 0 until tracers.size) {
            val tr = tracers[i]
            val alpha = (tr.life / tr.maxLife).coerceIn(0f, 1f)
            if (tr.isEnemy) {
                GLES20.glUniform4f(uColorTintLoc, 1f, 0.38f, 0.22f, alpha)
            } else {
                GLES20.glUniform4f(uColorTintLoc, 1f, 0.90f, 0.45f, alpha)
            }
            lineFloats[0] = tr.startX; lineFloats[1] = tr.startY; lineFloats[2] = tr.startZ
            lineFloats[3] = 0f; lineFloats[4] = 1f; lineFloats[5] = 0f; lineFloats[6] = 0f; lineFloats[7] = 0f
            lineFloats[8] = tr.endX; lineFloats[9] = tr.endY; lineFloats[10] = tr.endZ
            lineFloats[11] = 0f; lineFloats[12] = 1f; lineFloats[13] = 0f; lineFloats[14] = 1f; lineFloats[15] = 1f
            lineBuffer.clear()
            lineBuffer.put(lineFloats)
            lineBuffer.position(0)
            GLES20.glBufferSubData(GLES20.GL_ARRAY_BUFFER, 0, 16 * 4, lineBuffer)
            GLES20.glDrawArrays(GLES20.GL_LINES, 0, 2)
        }
    }

    private fun drawFirstPersonWeapon() {
        GLES20.glClear(GLES20.GL_DEPTH_BUFFER_BIT)
        val aspect = surfaceWidth.toFloat() / surfaceHeight.toFloat()
        Matrix.perspectiveM(projMatrix, 0, 56f, aspect, 0.05f, 15f)
        Matrix.setIdentityM(viewMatrix, 0)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        // Viewmodel lighting uses local camera space
        GLES20.glUniform3f(uCameraPosLoc, 0f, 0f, 0f)
        GLES20.glUniform3f(uSunDirLoc, 0.3f, 0.85f, 0.45f)

        val bobX = sin(engine.weaponBobPhase) * 0.011f
        val bobY = cos(engine.weaponBobPhase * 2f) * 0.008f
        val recoilZ = engine.recoilKick * 0.068f
        val recoilPitch = engine.recoilKick * 7.5f
        val reloadDip = if (engine.isReloading) 0.15f else 0f
        val adsX = if (engine.isScoped) 0.14f else 0f

        val baseX = 0.22f - adsX + bobX + engine.weaponSwayX
        val baseY = -0.20f + bobY - reloadDip + engine.weaponSwayY
        val baseZ = -0.45f + recoilZ

        // Gloved tactical right hand / wrist
        drawViewModelPart(baseX + 0.01f, baseY - 0.07f, baseZ + 0.14f, 0.062f, 0.065f, 0.22f, 0f, recoilPitch, 0.14f, 0.16f, 0.15f, spec = 0.12f)

        when (engine.currentWeapon) {
            WeaponType.KNIFE -> {
                val slash = if (engine.knifeSwingTimer > 0f) sin((engine.knifeSwingTimer / 0.24f) * PI).toFloat() * 0.28f else 0f
                drawViewModelPart(baseX - slash * 0.9f, baseY + 0.02f, baseZ - slash * 0.4f, 0.03f, 0.03f, 0.14f, -20f + slash * 180f, 0f, 0.15f, 0.15f, 0.16f, spec = 0.2f)
                drawViewModelPart(baseX - slash * 0.9f, baseY + 0.03f, baseZ - 0.16f - slash * 0.4f, 0.015f, 0.045f, 0.22f, -20f + slash * 180f, 0f, 0.78f, 0.82f, 0.86f, spec = 0.85f)
            }
            WeaponType.MP5SD -> {
                drawViewModelPart(baseX, baseY, baseZ, 0.056f, 0.086f, 0.34f, 0f, recoilPitch, 0.14f, 0.16f, 0.18f, spec = 0.55f)
                drawViewModelPart(baseX, baseY + 0.052f, baseZ - 0.02f, 0.022f, 0.022f, 0.18f, 0f, recoilPitch, 0.22f, 0.24f, 0.26f, spec = 0.65f)
                drawViewModelPart(baseX, baseY + 0.015f, baseZ - 0.26f, 0.044f, 0.044f, 0.24f, 0f, recoilPitch, 0.10f, 0.11f, 0.12f, spec = 0.40f)
                drawViewModelPart(baseX, baseY - 0.09f, baseZ - 0.05f, 0.032f, 0.14f, 0.045f, 0f, recoilPitch, 0.12f, 0.13f, 0.14f, spec = 0.45f)
            }
            WeaponType.GLOCK -> {
                drawViewModelPart(baseX, baseY + 0.015f, baseZ - 0.04f, 0.042f, 0.052f, 0.24f, 0f, recoilPitch * 1.4f, 0.18f, 0.20f, 0.22f, spec = 0.68f)
                drawViewModelPart(baseX, baseY - 0.055f, baseZ + 0.03f, 0.038f, 0.11f, 0.055f, 0f, recoilPitch * 0.7f, 0.11f, 0.12f, 0.13f, spec = 0.20f)
            }
            WeaponType.AK47 -> {
                drawViewModelPart(baseX, baseY, baseZ, 0.058f, 0.088f, 0.38f, 0f, recoilPitch, 0.17f, 0.18f, 0.20f, spec = 0.60f)
                drawViewModelPart(baseX, baseY - 0.005f, baseZ - 0.24f, 0.048f, 0.055f, 0.20f, 0f, recoilPitch, 0.54f, 0.31f, 0.16f, spec = 0.25f)
                drawViewModelPart(baseX, baseY + 0.02f, baseZ - 0.38f, 0.024f, 0.024f, 0.24f, 0f, recoilPitch, 0.22f, 0.24f, 0.26f, spec = 0.75f)
                drawViewModelPart(baseX, baseY - 0.10f, baseZ - 0.07f, 0.034f, 0.16f, 0.055f, 0f, recoilPitch, 0.32f, 0.24f, 0.18f, spec = 0.45f)
            }
            WeaponType.DRAGUNOV -> {
                drawViewModelPart(baseX, baseY, baseZ - 0.06f, 0.052f, 0.078f, 0.44f, 0f, recoilPitch, 0.46f, 0.29f, 0.15f, spec = 0.25f)
                drawViewModelPart(baseX, baseY + 0.015f, baseZ - 0.40f, 0.022f, 0.022f, 0.36f, 0f, recoilPitch, 0.18f, 0.19f, 0.21f, spec = 0.75f)
                drawViewModelPart(baseX, baseY + 0.068f, baseZ - 0.06f, 0.040f, 0.040f, 0.23f, 0f, recoilPitch, 0.14f, 0.15f, 0.17f, spec = 0.70f)
            }
        }

        if (engine.muzzleFlashTimer > 0f) {
            drawViewModelPart(baseX, baseY + 0.02f, baseZ - 0.50f, 0.11f, 0.03f, 0.08f, 25f, 0f, 1f, 0.88f, 0.35f, unlit = true)
            drawViewModelPart(baseX, baseY + 0.02f, baseZ - 0.50f, 0.03f, 0.11f, 0.08f, 65f, 0f, 1f, 0.72f, 0.22f, unlit = true)
        }
    }

    private fun drawViewModelPart(
        cx: Float, cy: Float, cz: Float,
        sx: Float, sy: Float, sz: Float,
        rotY: Float,
        rotX: Float,
        r: Float, g: Float, b: Float,
        unlit: Boolean = false,
        spec: Float = 0.5f,
    ) {
        drawOrientedBox(cx, cy, cz, sx, sy, sz, rotY, rotX, 0f, whiteTexId, r, g, b, 1f, unlit, spec, 48f)
    }

    private fun drawBox(
        cx: Float, cy: Float, cz: Float,
        sx: Float, sy: Float, sz: Float,
        yawDeg: Float,
        texId: Int,
        r: Float, g: Float, b: Float, a: Float,
        unlit: Boolean,
        specular: Float = 0.18f,
        shininess: Float = 18f,
    ) {
        bindVboVertexLayout(cubeVboId)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx, cy, cz)
        if (yawDeg != 0f) {
            Matrix.rotateM(modelMatrix, 0, -yawDeg, 0f, 1f, 0f)
        }
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
        GLES20.glUniformMatrix4fv(uMvpLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelLoc, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(uColorTintLoc, r, g, b, a)
        GLES20.glUniform1f(uUnlitLoc, if (unlit) 1f else 0f)
        GLES20.glUniform1f(uSpecularLoc, if (unlit) 0f else specular)
        GLES20.glUniform1f(uShininessLoc, shininess)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 36)
    }

    private fun drawOrientedBox(
        cx: Float, cy: Float, cz: Float,
        sx: Float, sy: Float, sz: Float,
        yawDeg: Float,
        pitchDeg: Float,
        rollDeg: Float,
        texId: Int,
        r: Float, g: Float, b: Float, a: Float,
        unlit: Boolean,
        specular: Float = 0.25f,
        shininess: Float = 24f,
    ) {
        bindVboVertexLayout(cubeVboId)
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx, cy, cz)
        if (yawDeg != 0f) Matrix.rotateM(modelMatrix, 0, -yawDeg, 0f, 1f, 0f)
        if (pitchDeg != 0f) Matrix.rotateM(modelMatrix, 0, pitchDeg, 1f, 0f, 0f)
        if (rollDeg != 0f) Matrix.rotateM(modelMatrix, 0, rollDeg, 0f, 0f, 1f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId)
        GLES20.glUniformMatrix4fv(uMvpLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelLoc, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(uColorTintLoc, r, g, b, a)
        GLES20.glUniform1f(uUnlitLoc, if (unlit) 1f else 0f)
        GLES20.glUniform1f(uSpecularLoc, if (unlit) 0f else specular)
        GLES20.glUniform1f(uShininessLoc, shininess)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 36)
    }

    private fun bindVboVertexLayout(vboId: Int) {
        if (boundVboId == vboId) return
        boundVboId = vboId
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vboId)
        val stride = 8 * 4
        GLES20.glEnableVertexAttribArray(aPosLoc)
        GLES20.glVertexAttribPointer(aPosLoc, 3, GLES20.GL_FLOAT, false, stride, 0)
        GLES20.glEnableVertexAttribArray(aNormLoc)
        GLES20.glVertexAttribPointer(aNormLoc, 3, GLES20.GL_FLOAT, false, stride, 3 * 4)
        GLES20.glEnableVertexAttribArray(aTexLoc)
        GLES20.glVertexAttribPointer(aTexLoc, 2, GLES20.GL_FLOAT, false, stride, 6 * 4)
    }

    private fun applyMaterialProps(mat: BoxMaterial) {
        when (mat) {
            BoxMaterial.CONCRETE_WALL -> {
                tintR = 0.85f; tintG = 0.86f; tintB = 0.87f; matSpec = 0.08f; matShininess = 10f
            }
            BoxMaterial.WAREHOUSE_METAL -> {
                tintR = 0.70f; tintG = 0.77f; tintB = 0.81f; matSpec = 0.48f; matShininess = 36f
            }
            BoxMaterial.WOOD_CRATE -> {
                tintR = 0.86f; tintG = 0.73f; tintB = 0.53f; matSpec = 0.08f; matShininess = 12f
            }
            BoxMaterial.TRAIN_CAR -> {
                tintR = 0.46f; tintG = 0.58f; tintB = 0.45f; matSpec = 0.42f; matShininess = 32f
            }
            BoxMaterial.BUNKER_DARK -> {
                tintR = 0.56f; tintG = 0.59f; tintB = 0.62f; matSpec = 0.25f; matShininess = 20f
            }
            BoxMaterial.SAND_BARRIER -> {
                tintR = 0.78f; tintG = 0.71f; tintB = 0.56f; matSpec = 0.04f; matShininess = 8f
            }
            BoxMaterial.RADAR_METAL -> {
                tintR = 0.75f; tintG = 0.82f; tintB = 0.86f; matSpec = 0.62f; matShininess = 48f
            }
            BoxMaterial.FENCE_POST -> {
                tintR = 0.44f; tintG = 0.48f; tintB = 0.50f; matSpec = 0.45f; matShininess = 32f
            }
            BoxMaterial.SNOW_ROOF -> {
                tintR = 0.90f; tintG = 0.94f; tintB = 0.97f; matSpec = 0.22f; matShininess = 18f
            }
            BoxMaterial.WATCHTOWER_PILLAR -> {
                tintR = 0.64f; tintG = 0.64f; tintB = 0.62f; matSpec = 0.14f; matShininess = 14f
            }
            BoxMaterial.HELIPAD_PAD -> {
                tintR = 0.36f; tintG = 0.40f; tintB = 0.43f; matSpec = 0.15f; matShininess = 14f
            }
            BoxMaterial.RUNWAY_ASPHALT -> {
                tintR = 0.28f; tintG = 0.30f; tintB = 0.34f; matSpec = 0.18f; matShininess = 16f
            }
        }
    }

    private fun buildProceduralTextures() {
        whiteTexId = createSolidTexture(0xFFFFFFFF.toInt())
        shadowTexId = createSoftShadowTexture()
        textures[BoxMaterial.CONCRETE_WALL] = createPatternTexture(0xFF90969A.toInt(), 0xFF71777B.toInt(), 32)
        textures[BoxMaterial.WAREHOUSE_METAL] = createCorrugatedTexture(0xFF63747F.toInt(), 0xFF44535D.toInt())
        textures[BoxMaterial.WOOD_CRATE] = createCrateTexture(0xFFA07B50.toInt(), 0xFF654A2B.toInt())
        textures[BoxMaterial.TRAIN_CAR] = createCorrugatedTexture(0xFF4F674B.toInt(), 0xFF32432F.toInt())
        textures[BoxMaterial.BUNKER_DARK] = createPatternTexture(0xFF484E53.toInt(), 0xFF2B3034.toInt(), 24)
        textures[BoxMaterial.SAND_BARRIER] = createPatternTexture(0xFFA39271.toInt(), 0xFF817153.toInt(), 16)
        textures[BoxMaterial.RADAR_METAL] = createPatternTexture(0xFF7D8B94.toInt(), 0xFF5D6A74.toInt(), 32)
        textures[BoxMaterial.FENCE_POST] = createSolidTexture(0xFF4D5459.toInt())
        textures[BoxMaterial.SNOW_ROOF] = createPatternTexture(0xFFDCE4EA.toInt(), 0xFFC2CED7.toInt(), 32)
        textures[BoxMaterial.WATCHTOWER_PILLAR] = createPatternTexture(0xFF787975.toInt(), 0xFF5A5B57.toInt(), 24)
        textures[BoxMaterial.HELIPAD_PAD] = createPatternTexture(0xFF3B4248.toInt(), 0xFF2B3136.toInt(), 64)
        textures[BoxMaterial.RUNWAY_ASPHALT] = createPatternTexture(0xFF32363B.toInt(), 0xFF25292C.toInt(), 16)
        groundTexId = createTerrainTexture(MissionEnvironment.SNOWY_TRAINYARD)
    }

    private fun createSoftShadowTexture(): Int {
        val size = 64
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val half = size * 0.5f
        for (y in 0 until size) {
            for (x in 0 until size) {
                val dx = (x + 0.5f - half) / half
                val dy = (y + 0.5f - half) / half
                val dist = sqrt(dx * dx + dy * dy).coerceIn(0f, 1f)
                val alpha = ((1f - dist) * (1f - dist) * 255f).toInt().coerceIn(0, 255)
                bmp.setPixel(x, y, alpha shl 24)
            }
        }
        return uploadBitmapTexture(bmp, repeat = false)
    }

    private fun createTerrainTexture(env: MissionEnvironment): Int {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val rng = Random(env.ordinal + 10)
        val (baseR, baseG, baseB) = when (env) {
            MissionEnvironment.SNOWY_TRAINYARD -> Triple(176, 186, 194)
            MissionEnvironment.HIGHLAND_SAM_BASE -> Triple(92, 108, 78)
            MissionEnvironment.FOGGY_AIRBASE -> Triple(86, 93, 89)
            MissionEnvironment.NIGHT_MISSILE_SILO -> Triple(54, 64, 76)
        }
        for (y in 0 until size) {
            for (x in 0 until size) {
                val noise = rng.nextInt(-11, 12)
                val grid = if (x % 64 == 0 || y % 64 == 0) -14 else 0
                val r = (baseR + noise + grid).coerceIn(0, 255)
                val g = (baseG + noise + grid).coerceIn(0, 255)
                val b = (baseB + noise + grid).coerceIn(0, 255)
                bmp.setPixel(x, y, (0xFF shl 24) or (r shl 16) or (g shl 8) or b)
            }
        }
        return uploadBitmapTexture(bmp, repeat = true)
    }

    private fun createSolidTexture(argb: Int): Int {
        val bmp = Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(argb)
        return uploadBitmapTexture(bmp, repeat = true)
    }

    private fun createPatternTexture(primary: Int, secondary: Int, step: Int): Int {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val rng = Random(primary)
        for (y in 0 until size) {
            for (x in 0 until size) {
                val isSeam = (x % step <= 1 || y % step <= 1)
                val base = if (isSeam) secondary else primary
                val jitter = rng.nextInt(-7, 8)
                bmp.setPixel(x, y, adjustColor(base, jitter))
            }
        }
        return uploadBitmapTexture(bmp, repeat = true)
    }

    private fun createCorrugatedTexture(light: Int, dark: Int): Int {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        for (y in 0 until size) {
            for (x in 0 until size) {
                val stripe = ((x / 6) % 2 == 0)
                val base = if (stripe) light else dark
                val border = if (y < 5 || y > size - 6 || (y % 64 < 2)) -20 else 0
                bmp.setPixel(x, y, adjustColor(base, border))
            }
        }
        return uploadBitmapTexture(bmp, repeat = true)
    }

    private fun createCrateTexture(wood: Int, frame: Int): Int {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val rng = Random(wood)
        for (y in 0 until size) {
            for (x in 0 until size) {
                val isBorder = x < 12 || x >= size - 12 || y < 12 || y >= size - 12
                val isBrace = abs(x - y) < 7
                val plankSeam = (y % 24 == 0)
                val base = if (isBorder || isBrace || plankSeam) frame else wood
                bmp.setPixel(x, y, adjustColor(base, rng.nextInt(-5, 6)))
            }
        }
        return uploadBitmapTexture(bmp, repeat = true)
    }

    private fun adjustColor(argb: Int, delta: Int): Int {
        val r = (((argb shr 16) and 0xFF) + delta).coerceIn(0, 255)
        val g = (((argb shr 8) and 0xFF) + delta).coerceIn(0, 255)
        val b = ((argb and 0xFF) + delta).coerceIn(0, 255)
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    private fun uploadBitmapTexture(bmp: Bitmap, repeat: Boolean): Int {
        val ids = IntArray(1)
        GLES20.glGenTextures(1, ids, 0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, ids[0])
        val wrap = if (repeat) GLES20.GL_REPEAT else GLES20.GL_CLAMP_TO_EDGE
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, wrap)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, wrap)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
        GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D)
        bmp.recycle()
        return ids[0]
    }

    private fun createFloatBuffer(data: FloatArray): FloatBuffer =
        ByteBuffer.allocateDirect(data.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(data)
                position(0)
            }

    private fun createGroundQuadVertices(halfSize: Float, uvTile: Float): FloatArray = floatArrayOf(
        -halfSize, 0f, -halfSize, 0f, 1f, 0f, 0f, 0f,
        -halfSize, 0f, halfSize, 0f, 1f, 0f, 0f, uvTile,
        halfSize, 0f, halfSize, 0f, 1f, 0f, uvTile, uvTile,
        -halfSize, 0f, -halfSize, 0f, 1f, 0f, 0f, 0f,
        halfSize, 0f, halfSize, 0f, 1f, 0f, uvTile, uvTile,
        halfSize, 0f, -halfSize, 0f, 1f, 0f, uvTile, 0f,
    )

    private fun createSkyDomeVertices(radius: Float): FloatArray {
        val segs = 24
        val rings = 8
        val out = ArrayList<Float>(segs * rings * 18)
        for (r in 0 until rings) {
            val phi0 = (-0.15f + (r.toFloat() / rings) * (PI.toFloat() * 0.5f + 0.15f))
            val phi1 = (-0.15f + ((r + 1).toFloat() / rings) * (PI.toFloat() * 0.5f + 0.15f))
            val y0 = sin(phi0) * radius
            val y1 = sin(phi1) * radius
            val rad0 = cos(phi0) * radius
            val rad1 = cos(phi1) * radius
            for (s in 0 until segs) {
                val th0 = (s.toFloat() / segs) * 2f * PI.toFloat()
                val th1 = ((s + 1).toFloat() / segs) * 2f * PI.toFloat()
                val x00 = cos(th0) * rad0; val z00 = sin(th0) * rad0
                val x10 = cos(th1) * rad0; val z10 = sin(th1) * rad0
                val x01 = cos(th0) * rad1; val z01 = sin(th0) * rad1
                val x11 = cos(th1) * rad1; val z11 = sin(th1) * rad1

                out.add(x00); out.add(y0); out.add(z00)
                out.add(x10); out.add(y0); out.add(z10)
                out.add(x11); out.add(y1); out.add(z11)

                out.add(x00); out.add(y0); out.add(z00)
                out.add(x11); out.add(y1); out.add(z11)
                out.add(x01); out.add(y1); out.add(z01)
            }
        }
        return out.toFloatArray()
    }

    private fun createMountainRingVertices(radius: Float): FloatArray {
        val segs = 40
        val out = ArrayList<Float>(segs * 2 * 3 * 8)
        val rng = Random(4242)
        val heights = FloatArray(segs) { i ->
            11f + sin(i * 0.55f) * 6f + cos(i * 1.15f) * 4.5f + rng.nextFloat() * 4f
        }
        for (i in 0 until segs) {
            val next = (i + 1) % segs
            val a0 = (i.toFloat() / segs) * 2f * PI.toFloat()
            val a1 = (next.toFloat() / segs) * 2f * PI.toFloat()
            val x0 = cos(a0) * radius; val z0 = sin(a0) * radius
            val x1 = cos(a1) * radius; val z1 = sin(a1) * radius
            val h0 = heights[i]
            val h1 = heights[next]
            val nx = -(x0 + x1) * 0.5f / radius
            val nz = -(z0 + z1) * 0.5f / radius

            fun push(x: Float, y: Float, z: Float) {
                out.add(x); out.add(y); out.add(z)
                out.add(nx); out.add(0.25f); out.add(nz)
                out.add(0f); out.add(0f)
            }
            push(x0, -2f, z0); push(x1, -2f, z1); push(x1, h1, z1)
            push(x0, -2f, z0); push(x1, h1, z1); push(x0, h0, z0)
        }
        return out.toFloatArray()
    }

    private fun createShaderProgram(vSrc: String, fSrc: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vSrc)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fSrc)
        val prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, vs)
        GLES20.glAttachShader(prog, fs)
        GLES20.glLinkProgram(prog)
        return prog
    }

    private fun compileShader(type: Int, src: String): Int {
        val s = GLES20.glCreateShader(type)
        GLES20.glShaderSource(s, src)
        GLES20.glCompileShader(s)
        return s
    }

    companion object {
        private const val SKY_VERTEX_SHADER = """
            uniform mat4 uMvpMatrix;
            attribute vec3 aPosition;
            varying vec3 vLocalDir;
            void main() {
                gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
                vLocalDir = aPosition;
            }
        """

        private const val SKY_FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec3 uZenithColor;
            uniform vec3 uHorizonColor;
            uniform vec3 uSunDir;
            uniform vec3 uSunColor;
            uniform float uIsNight;
            varying vec3 vLocalDir;
            void main() {
                vec3 dir = normalize(vLocalDir);
                float h = clamp(dir.y * 1.4, 0.0, 1.0);
                vec3 sky = mix(uHorizonColor, uZenithColor, pow(h, 0.65));
                float sunDot = max(dot(dir, normalize(uSunDir)), 0.0);
                float sunGlow = pow(sunDot, 22.0) * 0.42 + smoothstep(0.9968, 0.9993, sunDot) * 1.35;
                sky += uSunColor * sunGlow;
                if (uIsNight > 0.5 && dir.y > 0.08) {
                    vec3 cell = floor(dir * 140.0);
                    float rnd = fract(sin(dot(cell, vec3(12.9898, 78.233, 37.719))) * 43758.5453);
                    float star = step(0.992, rnd) * smoothstep(0.08, 0.45, dir.y);
                    sky += vec3(0.75, 0.85, 1.0) * star;
                }
                gl_FragColor = vec4(sky, 1.0);
            }
        """

        private const val VERTEX_SHADER = """
            uniform mat4 uMvpMatrix;
            uniform mat4 uModelMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            attribute vec2 aTexCoord;
            varying vec3 vWorldPos;
            varying vec3 vNormal;
            varying vec2 vTexCoord;
            varying float vViewDist;
            void main() {
                vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
                vec4 clipPos = uMvpMatrix * vec4(aPosition, 1.0);
                gl_Position = clipPos;
                vWorldPos = worldPos.xyz;
                vNormal = normalize(mat3(uModelMatrix) * aNormal);
                vTexCoord = aTexCoord;
                vViewDist = clipPos.w;
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform sampler2D uTexture;
            uniform vec3 uCameraPos;
            uniform vec3 uSunDir;
            uniform vec3 uSunColor;
            uniform vec3 uSkyAmbient;
            uniform vec3 uGroundAmbient;
            uniform vec3 uPointLightPos;
            uniform vec3 uPointLightColor;
            uniform vec4 uColorTint;
            uniform vec3 uFogColor;
            uniform float uFogDensity;
            uniform float uUnlit;
            uniform float uSpecular;
            uniform float uShininess;
            varying vec3 vWorldPos;
            varying vec3 vNormal;
            varying vec2 vTexCoord;
            varying float vViewDist;
            void main() {
                vec4 tex = texture2D(uTexture, vTexCoord);
                vec3 N = normalize(vNormal);
                vec3 L = normalize(uSunDir);
                vec3 V = normalize(uCameraPos - vWorldPos);

                float hemi = N.y * 0.5 + 0.5;
                vec3 ambient = mix(uGroundAmbient, uSkyAmbient, hemi);
                float diff = max(dot(N, L), 0.0);

                vec3 H = normalize(L + V);
                float spec = pow(max(dot(N, H), 0.0), max(uShininess, 2.0)) * uSpecular * step(0.01, diff);

                vec3 toPoint = uPointLightPos - vWorldPos;
                float distSq = dot(toPoint, toPoint);
                float atten = 1.0 / (1.0 + 0.08 * distSq);
                float pDiff = max(dot(N, normalize(toPoint)), 0.0);
                vec3 pointContrib = uPointLightColor * (pDiff * atten);

                vec3 albedo = tex.rgb * uColorTint.rgb;
                vec3 litColor = albedo * (ambient + uSunColor * (diff * 0.85) + pointContrib) + uSunColor * spec;
                vec3 baseColor = mix(litColor, albedo, uUnlit);

                float fogFactor = clamp(exp(-pow(vViewDist * uFogDensity, 1.55)), 0.0, 1.0);
                vec3 finalRgb = mix(uFogColor, baseColor, fogFactor);
                gl_FragColor = vec4(finalRgb, tex.a * uColorTint.a);
            }
        """

        private val UNIT_CUBE_VERTICES = floatArrayOf(
            // Front (+Z)
            -0.5f, -0.5f, 0.5f, 0f, 0f, 1f, 0f, 1f,
            0.5f, -0.5f, 0.5f, 0f, 0f, 1f, 1f, 1f,
            0.5f, 0.5f, 0.5f, 0f, 0f, 1f, 1f, 0f,
            -0.5f, -0.5f, 0.5f, 0f, 0f, 1f, 0f, 1f,
            0.5f, 0.5f, 0.5f, 0f, 0f, 1f, 1f, 0f,
            -0.5f, 0.5f, 0.5f, 0f, 0f, 1f, 0f, 0f,
            // Back (-Z)
            0.5f, -0.5f, -0.5f, 0f, 0f, -1f, 0f, 1f,
            -0.5f, -0.5f, -0.5f, 0f, 0f, -1f, 1f, 1f,
            -0.5f, 0.5f, -0.5f, 0f, 0f, -1f, 1f, 0f,
            0.5f, -0.5f, -0.5f, 0f, 0f, -1f, 0f, 1f,
            -0.5f, 0.5f, -0.5f, 0f, 0f, -1f, 1f, 0f,
            0.5f, 0.5f, -0.5f, 0f, 0f, -1f, 0f, 0f,
            // Left (-X)
            -0.5f, -0.5f, -0.5f, -1f, 0f, 0f, 0f, 1f,
            -0.5f, -0.5f, 0.5f, -1f, 0f, 0f, 1f, 1f,
            -0.5f, 0.5f, 0.5f, -1f, 0f, 0f, 1f, 0f,
            -0.5f, -0.5f, -0.5f, -1f, 0f, 0f, 0f, 1f,
            -0.5f, 0.5f, 0.5f, -1f, 0f, 0f, 1f, 0f,
            -0.5f, 0.5f, -0.5f, -1f, 0f, 0f, 0f, 0f,
            // Right (+X)
            0.5f, -0.5f, 0.5f, 1f, 0f, 0f, 0f, 1f,
            0.5f, -0.5f, -0.5f, 1f, 0f, 0f, 1f, 1f,
            0.5f, 0.5f, -0.5f, 1f, 0f, 0f, 1f, 0f,
            0.5f, -0.5f, 0.5f, 1f, 0f, 0f, 0f, 1f,
            0.5f, 0.5f, -0.5f, 1f, 0f, 0f, 1f, 0f,
            0.5f, 0.5f, 0.5f, 1f, 0f, 0f, 0f, 0f,
            // Top (+Y)
            -0.5f, 0.5f, 0.5f, 0f, 1f, 0f, 0f, 1f,
            0.5f, 0.5f, 0.5f, 0f, 1f, 0f, 1f, 1f,
            0.5f, 0.5f, -0.5f, 0f, 1f, 0f, 1f, 0f,
            -0.5f, 0.5f, 0.5f, 0f, 1f, 0f, 0f, 1f,
            0.5f, 0.5f, -0.5f, 0f, 1f, 0f, 1f, 0f,
            -0.5f, 0.5f, -0.5f, 0f, 1f, 0f, 0f, 0f,
            // Bottom (-Y)
            -0.5f, -0.5f, -0.5f, 0f, -1f, 0f, 0f, 1f,
            0.5f, -0.5f, -0.5f, 0f, -1f, 0f, 1f, 1f,
            0.5f, -0.5f, 0.5f, 0f, -1f, 0f, 1f, 0f,
            -0.5f, -0.5f, -0.5f, 0f, -1f, 0f, 0f, 1f,
            0.5f, -0.5f, 0.5f, 0f, -1f, 0f, 1f, 0f,
            -0.5f, -0.5f, 0.5f, 0f, -1f, 0f, 0f, 0f,
        )
    }
}
