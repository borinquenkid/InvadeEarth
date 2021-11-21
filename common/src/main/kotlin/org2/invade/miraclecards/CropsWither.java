/*
 * RagnarokCometh.java
 *
 * Created on March 22, 2006, 3:08 PM
 *
 */

package org2.invade.miraclecards;

import java.util.ArrayList;
import org2.invade.Board;
import org2.invade.Card;
import org2.invade.EndGameException;
import org2.invade.GameThread;
import org2.invade.Player;
import org2.invade.TurnMode;
import org2.invade.rules.GodstormRules;

public class CropsWither extends DeathCard {
    
    public CropsWither(int powerUpCost) {
        super(powerUpCost, "Crops Wither");
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        board.setTurnMode(TurnMode.CHOOSE_PLAYER);
        Player player = (Player)gameThread.take();
        board.sendMessage(player.getName() + " experiences a famine");
        
        if( GodstormRules.checkForBlock(board, gameThread) ) {
            return;
        }
        for( Card card : new ArrayList<Card>(player.getCards()) ) {
            if( ! (card instanceof MagicCard) ) {
                player.getCards().remove(card);
                card.getDeck().discard(card);
            }
        }
    }
    
    public String getDescriptionString() {
        return "Choose a player.  That player discards all of his or her cards, "
                + "except for relics.";
    }
    
}
