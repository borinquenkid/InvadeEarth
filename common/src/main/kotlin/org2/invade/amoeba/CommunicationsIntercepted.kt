/*
 * CommunicationsIntercepted.java
 *
 * Created on March 13, 2006, 4:45 PM
 *
 */
package org2.invade.amoeba

import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.thread.GameThread
import org2.invade.model.Territory
import java.util.*

class CommunicationsIntercepted : AbstractAmoebaCard("Communications Intercepted") {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        for (type in board.territoryDecks.keys) {
            val deck = board.getTerritoryDeck(type)
            if (!deck.cards.isEmpty()) {
                val show: List<Territory?> = ArrayList(
                    deck.cards.subList(
                        deck.cards.size
                                - Math.min(deck.cards.size, 5), deck.cards.size
                    )
                )
                Collections.reverse(show)
                board.sendMessage("The $deck deck shows $show")
            }
        }
    }
}