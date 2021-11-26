/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.AutomaticCard
import org2.invade.model.Board
import org2.invade.model.EndGameException
import org2.invade.rules.GodstormRules.Companion.checkForBlock
import org2.invade.thread.GameThread
import java.util.ArrayList
import kotlin.Throws

class DiamondsTurnToRust(powerUpCost: Int) : DeathCard(powerUpCost, "Diamonds Turn To Rust"), AutomaticCard {
    @Throws(EndGameException::class)
    override fun doAction(board: Board, gameThread: GameThread) {
        if (checkForBlock(board!!, gameThread)) {
            return
        }
        for (card in ArrayList(board.cardsInPlay)) {
            if (card is MagicCard) {
                board.cardsInPlay.remove(card)
                for (player in board.players) {
                    player.cards.remove(card)
                }
            }
        }
    }

    override val descriptionString: String
        get() = "Destroy all relics in play."
}