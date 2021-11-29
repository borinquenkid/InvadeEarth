/*
 * LazyAgent.java
 *
 * Created on August 4, 2005, 1:13 PM
 *
 */
package org2.invade.agents

import org2.invade.model.Board

import org2.invade.model.SpecialMove
import org2.invade.model.TurnMode

/* LazyAgent plays an END_MOVE or ACKNOWLEDGE whenever possible and declares or 
 * moves the default Force in an invasion or free move.  Turn modes that 
 * LazyAgent ignores (and should be handled in subclasses) are:
 * CLAIM_TERRITORIES, REINFORCEMENTS, EVEN_REINFORCEMENTS, BID, CHOOSE_ORDER,
 * DRAW_CARD, CHOOSE_COMMANDER, FORCE_PLAY_CARD, DESTROY_A_MOD, CHOOSE_TERRITORY
 */
abstract class LazyAgent : Agent() {
    override fun getMove(board: Board): Any? {
        if (board!!.turnMode == TurnMode.ACKNOWLEDGE_GAME_OVER || board.turnMode == TurnMode.ACKNOWLEDGE_EACH_PLAYER || board.turnMode == TurnMode.ACKNOWLEDGE_INVASION || board.turnMode == TurnMode.BATTLE_RESULTS) {
            return SpecialMove.ACKNOWLEDGE
        } else if (board.turnMode == TurnMode.BUY_UNITS || board.turnMode == TurnMode.BUY_CARDS || board.turnMode == TurnMode.DECLARE_INVASIONS || board.turnMode == TurnMode.DECLARE_FREE_MOVES) {
            return SpecialMove.END_MOVE
        } else if (board.turnMode == TurnMode.DECLARE_ATTACK_FORCE) {
            return board.attackingTerritory!!.force.getDefaultAttack(board.rules)
        } else if (board.turnMode == TurnMode.DECLARE_DEFENSE_FORCE) {
            return board.defendingTerritory!!.force.getDefaultDefense(board.rules)
        } else if (board.turnMode == TurnMode.CHOOSE_DESTROYED) {
            return board.damagedTerritory!!.force.getDefaultDestroyed(
                board.damagedTerritory!!.numberToDestroy
            )
        } else if (board.turnMode == TurnMode.COMPLETE_FREE_MOVE) {
            return board.attackingTerritory!!.force.defaultFreeMove
        }
        return super.getMove(board)
    }
}