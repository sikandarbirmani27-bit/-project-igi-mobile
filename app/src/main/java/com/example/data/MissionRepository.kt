package com.example.data

import com.example.game.MissionConfig

object MissionRepository {
    val missions: List<MissionConfig> by lazy {
        listOf(
            buildTrainyardMission(),
            buildSamBaseMission(),
            buildAirbaseMission(),
            buildGodMission(),
            buildRadarBaseMission(),
            buildGetPriboiMission(),
            buildBorderCrossingMission(),
            buildResupplyMission(),
            buildMissileTrainyardMission(),
            buildDefendPriboiMission(),
            buildEaglesNest1Mission(),
            buildEaglesNest2Mission(),
            buildNuclearInfiltrationMission(),
            buildFindingTheBombMission(),
        )
    }

    fun getMission(id: Int): MissionConfig =
        missions.firstOrNull { it.id == id } ?: missions.first()
}
