/*
 * GodstormMoveVerifier.java
 *
 * Created on August 26, 2005, 11:44 AM
 *
 */
package org2.invade.rules

import org2.invade.*
import org2.invade.model.Board
import org2.invade.model.Card
import kotlin.Throws

open class GodstormMoveVerifier : DefaultMoveVerifier() {
    @Throws(IllegalMoveException::class)
    override fun verifyWithAssumptions(board: Board, move: Any?) {
        if (board!!.turnMode == TurnMode.EVEN_REINFORCEMENTS || board.turnMode == TurnMode.REINFORCEMENTS) {
            val duple = move as ForcePlacement?
            val territory = duple!!.territory
            val force = duple.force
            verify(
                !force.specialUnits.contains(GodstormRules.TEMPLE)
                        || territory.type == TerritoryType.LAND, TEMPLE_PLACEMENT
            )
            verify(
                territory.type !== TerritoryType.HEAVEN
                        && territory.type !== TerritoryType.UNDERWORLD,
                NO_UNDERWORLD_REINFORCEMENTS
            )
        } else if (board.turnMode == TurnMode.DECLARE_INVASIONS) {
            if (!checkForSentinel(SpecialMove.END_MOVE, move!!)) {
                val duple = move as TerritoryDuple?
                val from = duple!!.first
                val to = duple.second
                verify(to.type !== TerritoryType.UNDERWORLD, NO_UNDERWORLD_INVASION)
            }
        }
        super.verifyWithAssumptions(board, move)
    }

    companion object {
        const val TEMPLE_PLACEMENT = "Temples must be placed in land territories"
        const val NO_UNDERWORLD_REINFORCEMENTS = "Place reinforcements in the land of the living"
        const val NO_CARDS = "You may not play cards during this phase"
        const val NO_UNDERWORLD_INVASION = "You may not invade the Underworld during this phase"
    }
}

internal class ResurrectionMoveVerifier : GodstormMoveVerifier() {
    @Throws(IllegalMoveException::class)
    override fun verifyWithAssumptions(board: Board, move: Any?) {
        verify(move !is Card, NO_CARDS)
        if (board!!.turnMode == TurnMode.EVEN_REINFORCEMENTS || board.turnMode == TurnMode.REINFORCEMENTS) {
            val duple = move as ForcePlacement?
            val territory = duple!!.territory
            verify(territory.force.specialUnits.contains(GodstormRules.TEMPLE), RESURRECT_TO_TEMPLES)
        }
        super.verifyWithAssumptions(board, move)
    }

    companion object {
        const val RESURRECT_TO_TEMPLES = "Resurrection must occur in temples"
    }
}

internal class EmbarkFromHeavenMoveVerifier : DefaultMoveVerifier() {
    @Throws(IllegalMoveException::class)
    override fun verifyWithAssumptions(board: Board, move: Any?) {
        verify(move !is Card, GodstormMoveVerifier.NO_CARDS)
        if (board!!.turnMode == TurnMode.EVEN_REINFORCEMENTS || board.turnMode == TurnMode.REINFORCEMENTS) {
            val duple = move as ForcePlacement?
            val territory = duple!!.territory
            verify(
                territory.type === TerritoryType.HEAVEN
                        || territory.type === TerritoryType.UNDERWORLD, EMBARK_INCORRECT
            )
        }
        super.verifyWithAssumptions(board, move)
    }

    companion object {
        const val EMBARK_INCORRECT = "Place units in underworld or heaven"
    }
}

internal class InvadeTheUnderworldMoveVerifier : DefaultMoveVerifier() {
    @Throws(IllegalMoveException::class)
    override fun verifyWithAssumptions(board: Board, move: Any?) {
        verify(move !is Card, GodstormMoveVerifier.NO_CARDS)
        if (board!!.turnMode == TurnMode.DECLARE_INVASIONS) {
            if (!checkForSentinel(SpecialMove.END_MOVE, move!!)) {
                val duple = move as TerritoryDuple?
                val from = duple!!.first
                val to = duple.second
                verify(
                    from.type === TerritoryType.HEAVEN
                            || from.type === TerritoryType.UNDERWORLD, INVADE_FROM
                )
                verify(
                    from.type === TerritoryType.UNDERWORLD
                            || to.force.specialUnits.contains(GodstormRules.GATE),
                    INVADE_THROUGH_GATE
                )
                verify(to.type === TerritoryType.UNDERWORLD, INVADE_TO)
            }
        }
        super.verifyWithAssumptions(board, move)
    }

    companion object {
        const val INVADE_FROM = "Invade from heaven or the underworld"
        const val INVADE_THROUGH_GATE = "Invade from heaven through a gate"
        const val INVADE_TO = "Invade the underworld"
    }
}