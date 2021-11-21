/*
 * DrawEachTurn.java
 *
 * Created on March 28, 2006, 2:53 PM
 *
 */

package org2.invade.miraclecards;

import org2.invade.Board;
import org2.invade.EndGameException;
import org2.invade.GameThread;
import org2.invade.PlayableDeck;
import org2.invade.Player;

public class DrawEachTurn extends MagicCard {
    
    private PlayableDeck drawType;
    
    public DrawEachTurn(String name, PlayableDeck drawType) {
        super(name);
        this.drawType = drawType;
    }
    
    public void doAtTurnStart(Board board, GameThread gameThread) throws EndGameException {
        if( ! drawType.getCards().isEmpty() ) {
            getPlayer().getCards().add(drawType.draw());
        }
    }
    
    public String getDescriptionString() {
        return "Draw a " + drawType.getName()
        + " card at the start of each of your turns.";
    }
    
}
