/*
 * SecretMissionRules.java
 *
 * Created on August 1, 2005, 4:43 PM
 *
 */
package org2.invade.rules

import org2.invade.classic.AbstractMissionCard
import org2.invade.model.*
import org2.invade.thread.GameThread
import java.util.*
import kotlin.Throws

class SecretMissionRules : ClassicRules() {
    override fun toString(): String {
        return "Secret Mission"
    }

    var territoriesWithTwoMission = 18
    var territoriesMission = 24
    var continentsMissions = arrayOf(
        intArrayOf(4, 1),
        intArrayOf(4, 3),
        intArrayOf(0, 3),
        intArrayOf(0, 5),
        intArrayOf(2, 1, -1),
        intArrayOf(2, 5, -1)
    )
    var territoriesWithTwoMissionCount = 1
    var territoriesMissionCount = 1
    var isPlayerEliminationMissions = true
    var missionPoints = 10000
    override fun createGameAlgorithm(): GameAlgorithm {
        return SecretMissionGameAlgorithm()
    }

    fun getMissions(board: Board): MutableList<Card?> {
        val result: MutableList<Card?> = ArrayList()
        for (i in continentsMissions.indices) {
            result.add(ContinentsMission(i))
        }
        for (i in 0 until territoriesMissionCount) {
            result.add(TerritoriesMission())
        }
        for (i in 0 until territoriesWithTwoMissionCount) {
            result.add(TerritoriesWithTwoMission())
        }
        if (isPlayerEliminationMissions || result.size < board.players.size) {
            for (player in board.players) {
                result.add(KillPlayerMission(player))
            }
        }
        return result
    }

    internal inner class SecretMissionGameAlgorithm : ClassicGameAlgorithm() {
        @Throws(EndGameException::class)
        override fun claimTerritories() {
            assignMissions()
            super.claimTerritories()
        }

        @Throws(EndGameException::class)
        fun assignMissions() {
            val missions = getMissions(board!!)
            Collections.shuffle(missions, board!!.random)
            for (player in board!!.players) {
                val mission: Card? = missions.removeAt(missions.size - 1)
                board!!.currentPlayer = player
                mission!!.play(board!!, gameThread!!)
            }
        }
    }

    internal inner class TerritoriesWithTwoMission :
        AbstractMissionCard("Occupy $territoriesMission, two armies each", missionPoints = missionPoints) {
        override fun isComplete(board: Board): Boolean {
            return board!!.getTerritoriesOwned(getPlayer()!!).size >= territoriesMission
        }

        override val descriptionString: String
            get() = "Occupy " + territoriesMission + " territories with " +
                    "at least two armies in each territory."
    }

    internal inner class TerritoriesMission : AbstractMissionCard("Occupy $territoriesMission", missionPoints) {
        override fun isComplete(board: Board): Boolean {
            return board!!.getTerritoriesOwned(getPlayer()!!).size >= territoriesMission
        }

        override val descriptionString: String
            get() = "Occupy $territoriesMission territories."
    }

    internal inner class KillPlayerMission(var target: Player) :
        AbstractMissionCard("Eliminate " + target.name, missionPoints) {
        override fun isComplete(board: Board): Boolean {
            return if (getPlayer() === target) {
                board!!.getTerritoriesOwned(getPlayer()!!).size >= territoriesMission
            } else !target.isAlive
        }

        override val descriptionString: String
            get() = "Destroy all armies belonging to " + target.name + ".  " +
                    "If you are " + target.name + ", occupy " +
                    territoriesMission + " territories instead."
    }

    internal inner class ContinentsMission(private val missionIndex: Int) :
        AbstractMissionCard("Conquer Continents", missionPoints) {
        override var descriptionString: String = super.descriptionString
            private set

        @Throws(EndGameException::class)
        override fun play(board: Board, gameThread: GameThread) {
            super.play(board, gameThread)
            descriptionString = "Conquer the following:\n"
            for (i in 0 until continentsMissions[missionIndex].size) {
                val continentIndex = continentsMissions[missionIndex][i]
                descriptionString += if (continentIndex >= 0 && continentIndex < board!!.continents.size) {
                    val continent = board.continents[continentsMissions[missionIndex][i]]
                    """
     ${continent.name}
     
     """.trimIndent()
                } else {
                    "Any continent\n"
                }
            }
        }

        override fun isComplete(board: Board): Boolean {
            for (i in 0 until continentsMissions[missionIndex].size) {
                val continentIndex = continentsMissions[missionIndex][i]
                if (continentIndex >= 0 && continentIndex < board!!.continents.size) {
                    val continent = board.continents[continentIndex]
                    for (territory in board.territories) {
                        if (territory.continent == continent
                            && territory.owner !== getPlayer()
                        ) {
                            return false
                        }
                    }
                }
            }
            return getContinentsOwnedCount(board) >=
                    continentsMissions[missionIndex].size
        }

        fun getContinentsOwnedCount(board: Board): Int {
            var result = 0
            for (continent in board!!.continents) {
                var own = true
                for (territory in board.getContinent(continent)) {
                    if (territory.owner !== getPlayer()) {
                        own = false
                    }
                }
                if (own) {
                    result++
                }
            }
            return result
        }
    }
}