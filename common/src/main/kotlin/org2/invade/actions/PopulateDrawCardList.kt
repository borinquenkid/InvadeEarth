package org2.invade.actions

import org.invade.PlayableDeck
import org2.invade.gui.InvadeEarth
import org2.invade.model.TurnMode
import java.util.ArrayList

class PopulateDrawCardList(val invadeEarth: InvadeEarth) {

    fun populateDrawCardList() {

        invadeEarth.board?.let {  safeBoard ->
            val decksList1 = invadeEarth.decksList
            decksList1.removeAll()
            val decks: MutableList<PlayableDeck> = ArrayList()
            for (deck in safeBoard.decks) {
                if (safeBoard.equalsTurnMode(TurnMode.BUY_CARDS.name) && deck.canBuy(safeBoard)
                    || safeBoard.equalsTurnMode(TurnMode.DRAW_CARD.name) && deck.canDraw(safeBoard)
                ) {
                    deck.setDisabled(false)
                } else {
                    deck.setDisabled(true)
                }
                decks.add(deck)
            }
            if (decks.size > 0) {
                decksList1.setListData(decks.toTypedArray())
                if (safeBoard.currentPlayer.cards.isNotEmpty()) {
                    //select last type of card player bought, I think
                    decksList1.setSelectedValue(
                        safeBoard.currentPlayer.cards[safeBoard.currentPlayer.cards.size - 1].deck,
                        true
                    )
                }
            }
        }

    }
}