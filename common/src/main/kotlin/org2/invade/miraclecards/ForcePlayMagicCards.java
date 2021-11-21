/*
 * ForcePlayMagicCards.java
 *
 * Created on March 28, 2006, 3:15 PM
 *
 */

package org2.invade.miraclecards;

import java.awt.Frame;
import java.util.ArrayList;
import org2.invade.Board;
import org2.invade.Card;
import org2.invade.EndGameException;
import org2.invade.GameThread;
import org2.invade.MapCanvas;
import org2.invade.PlayableDeck;
import org2.invade.Player;

public class ForcePlayMagicCards extends RuleCard {
    
    public void checkForAction(Board board, GameThread gameThread) throws EndGameException {
        for(Player player : board.getPlayers()) {
            for(Card card : new ArrayList<Card>(player.getCards())) {
                if(card instanceof MagicCard
                        && (!board.getCardsInPlay().contains(card))
                        && card.canPlay(board)) {
                    card.play(board, gameThread);
                }
            }
        }
    }

    public String getName(boolean hidden, boolean inPlay) {
        return "Play all Magic Cards";
    }
    
}
