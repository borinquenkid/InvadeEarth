/*
 * AmoebaInvasion.java
 *
 * Created on March 14, 2006, 8:54 AM
 *
 */
package org2.invade.amoeba

import org2.invade.*
import org2.invade.model.*
import org2.invade.rules.AmoebaRules
import org2.invade.rules.DefaultMoveVerifier
import org2.invade.thread.GameThread
import java.util.*

class AmoebaInvasion(private val territoryType: TerritoryType, private val units: Int) : AbstractAmoebaCard(
    "$territoryType Invasion"
) {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        val mothership = Territory()
        mothership.name = "The Mothership"
        mothership.owner = AmoebaRules.ALIENS
        mothership.force.addRegularUnits(units)
        mothership.force.specialUnits.add(AmoebaRules.ALIEN_LEADER)
        val invaded = board.getTerritoryDeck(territoryType).draw()
        if (invaded != null) {
            board.attackingTerritory = mothership
            board.defendingTerritory = invaded
            board.sendMessage(units.toString() + " aliens invade " + invaded.name)
            if (board.players.contains(invaded.owner)
                && invaded.force.mobileForce.size > 0
            ) {
                val adjacent = board.getFreeMoveAdjacent(invaded)
                if (!adjacent.isEmpty()) {
                    board.sendMessage("Defend $invaded or retreat to an adjacent territory?")
                    board.currentPlayer = invaded.owner
                    board.turnMode = TurnMode.CHOOSE_TERRITORY
                    val value: AbstractMoveVerifier = object : AbstractMoveVerifier() {
                        @Throws(IllegalMoveException::class)
                        override fun verifyWithAssumptions(board: Board, move: Any?) {
                            val territory = move as Territory?
                            DefaultMoveVerifier.verify(
                                adjacent.contains(territory)
                                        || territory == invaded,
                                "You may not retreat there"
                            )
                        }
                    }
                    board.moveVerifier = value
                    val territory = gameThread.take() as Territory
                    board.moveVerifier = board.rules.getMoveVerifier()
                    if (territory != invaded) {
                        board.sendMessage("${territory.owner} retreats to ${territory.name}")
                        territory.force.add(invaded.force.mobileForce)
                        invaded.force.clear()
                    }
                }
            }
            if (invaded.owner === Player.NEUTRAL) {
                invaded.force.clear()
                invaded.force.add(mothership.force)
                invaded.owner = AmoebaRules.ALIENS
            } else if (invaded.owner === AmoebaRules.ALIENS) {
                invaded.force.add(mothership.force)
            }

            // Remaining force defends
            while (invaded.owner !== AmoebaRules.ALIENS
                && mothership.force.getRegularUnits() > 0
            ) {
                val attackForce = mothership.force
                val defenseForce = invaded.force
                board.attackerDice.clear()
                for (dieType in board.rules.getAttackDice(
                    attackForce,
                    board.attackingTerritory!!, board.defendingTerritory!!
                )) {
                    board.attackerDice.add(Die(board.random, DiceType.EIGHT_SIDED))
                }
                Collections.sort(board.attackerDice)
                Collections.reverse(board.attackerDice)
                board.defenderDice.clear()
                for (dieType in board.rules.getDefenseDice(
                    defenseForce,
                    board.attackingTerritory!!, board.defendingTerritory!!
                )) {
                    board.defenderDice.add(Die(board.random, dieType!!))
                }
                Collections.sort(board.defenderDice)
                Collections.reverse(board.defenderDice)
                for (i in 0 until Math.min(
                    board.attackerDice.size,
                    board.defenderDice.size
                )) {
                    if (board.attackerDice[i].value
                        > board.defenderDice[i].value
                    ) {
                        board.defendingTerritory!!.addNumberToDestroy(1)
                    } else {
                        board.attackingTerritory!!.addNumberToDestroy(1)
                    }
                }
                board.currentPlayer = board.defendingTerritory!!.owner
                board.turnMode = TurnMode.BATTLE_RESULTS
                gameThread.take()
                CommonBoardEvents.checkForDestroyed(board, gameThread, board.defendingTerritory!!)
                val destroyed = Force()
                destroyed.addRegularUnits(board.attackingTerritory!!.numberToDestroy)
                board.attackingTerritory!!.destroyUnits(destroyed)
                if (board.defendingTerritory!!.force.mobileIndependentSize <= 0) {
                    board.sendMessage(
                        board.defendingTerritory!!.name
                                + " falls"
                    )
                    board.defendingTerritory!!.owner = AmoebaRules.ALIENS
                    board.defendingTerritory!!.force.add(mothership.force)
                }
                board.getTerritoryDeck(territoryType).discard(invaded)
            }
            board.attackingTerritory = null
            board.defendingTerritory = null
        }
    }
}