/*
 * CommonBoardEvents.java
 *
 * Created on July 20, 2005, 11:01 AM
 *
 */
package org2.invade.model

import org2.invade.miraclecards.Heaven.Companion.getHeaven
import org2.invade.rules.GodstormRules
import org2.invade.thread.GameThread
import java.util.*

/* This class contains convenience methods to handle events that are common in
 * Risk games.  GameThread objects can use these methods to simplify their own
 * code.  The methods in this class should only be called from a thread that
 * is a GameThread; otherwise, they may block the thread that executes them.
 * Card objects may execute these methods in their "play" methods, since
 * the contract of "play" requires that a GameThread invoke it.
 */
object CommonBoardEvents {
    fun receiveStartingRegularUnits(board: Board, count: Int) {
        val starting = Force()
        starting.addRegularUnits(count)
        for (player in board.players) {
            player.reinforcements!!.add(starting)
        }
    }

    @Throws(EndGameException::class)
    fun checkForDestroyed(
        board: Board, gameThread: GameThread,
        territory: Territory
    ) {
        val available = territory.force.mobileIndependentSize
        if (territory.numberToDestroy > available) {
            territory.numberToDestroy = available
        }
        if (territory.numberToDestroy > 0) {
            board.currentPlayer = territory.owner
            board.turnMode = TurnMode.CHOOSE_DESTROYED
            board.damagedTerritory = territory
            val force = gameThread.take() as Force
            territory.destroyUnits(force)
            board.damagedTerritory = null
        }
    }

    @Throws(EndGameException::class)
    fun checkCardsInPlay(board: Board, gameThread: GameThread?) {
        /* Make copy so we do not get concurrent modification exceptions
         * when cards are "used up" */
        val cards: List<Card> = ArrayList(board.cardsInPlay)
        for (card in cards) {
            card.checkForAction(board, gameThread!!)
        }
    }

    /* The turnMode should be a mode that requires acknowledgements but can
     * be reset by cards; for example, TurnMode.ACKNOWLEDGE_INVASIONS.
     * Only players in the list "consider" will be asked.
     * If anyone plays a card, acknowledgement will be required
     * of each player again, starting over from the first in the list. */
    @Throws(EndGameException::class)
    fun getAcknowledgements(
        board: Board, gameThread: GameThread,
        turnMode: TurnMode, consider: List<Player>
    ) {
        val current = board.currentPlayer
        var haveAcknowledgements = false
        while (!haveAcknowledgements) {
            haveAcknowledgements = true
            for (player in consider) {
                board.currentPlayer = player
                board.turnMode = turnMode
                val acknowledge = gameThread.take()
                if (acknowledge !== SpecialMove.ACKNOWLEDGE) {
                    if (acknowledge is Card) {
                        acknowledge.play(board, gameThread)
                    }
                    haveAcknowledgements = false
                    break
                }
            }
        }
        board.currentPlayer = current
    }

    @Throws(EndGameException::class)
    fun getAcknowledgement(
        board: Board, gameThread: GameThread,
        turnMode: TurnMode
    ) {
        while (true) {
            board.turnMode = turnMode
            val acknowledge = gameThread.take()
            if (acknowledge !== SpecialMove.ACKNOWLEDGE) {
                if (acknowledge is Card) {
                    acknowledge.play(board, gameThread)
                }
            } else {
                break
            }
        }
    }

    @Throws(EndGameException::class)
    fun placeReinforcements(board: Board, gameThread: GameThread) {
        board.turnMode = TurnMode.REINFORCEMENTS
        while (!board.currentPlayer.reinforcements!!.isEmpty) {
            val duple = gameThread.take() as ForcePlacement
            val territory = duple.territory
            val force = duple.force
            board.currentPlayer.reinforcements!!.subtract(force!!)
            territory!!.force.add(force!!)
        }
    }

    @Throws(EndGameException::class)
    fun removeMODs(board: Board, gameThread: GameThread, player: Player, count: Int) {
        val current = board.currentPlayer
        var i = 0
        while (i < count && CommonBoardMethods.hasMOD(board, player)) {
            board.turnMode = TurnMode.DESTROY_A_REGULAR_UNIT
            board.currentPlayer = player
            val territory = gameThread.take() as Territory
            territory.force.addRegularUnits(-1)
            territory.update()
            ++i
        }
        board.currentPlayer = current
    }

    fun sufferPlague(board: Board?, territory: Territory) {
        if (territory.isPlague) {
            territory.force.specialUnits.remove(GodstormRules.WAR)
            territory.force.specialUnits.remove(GodstormRules.MAGIC)
            territory.force.specialUnits.remove(GodstormRules.DEATH)
            territory.force.specialUnits.remove(GodstormRules.SKY)
            val kill = territory.force.getRegularUnits() / 2
            territory.force.setRegularUnits(territory.force.getRegularUnits() - kill)
            val heaven = getHeaven(board!!, territory.owner)
            if (heaven != null) {
                heaven.addUnits(kill)
            }
        }
    }
}