/*
 * TheWineOfEternalLife.java
 *
 * Created on May 26, 2006, 1:32 PM
 *
 */

package org2.invade.miraclecards;

import org2.invade.Board;
import org2.invade.EndGameException;
import org2.invade.GameThread;

public class TheWineOfEternalLife extends MagicCard {
    
    private int strength;
    
    public TheWineOfEternalLife(int strength) {
        super("The Wine of Eternal Life");
        this.strength = strength;
    }
    
    public void doAtTurnStart(Board board, GameThread gameThread) throws EndGameException {
        board.getCurrentPlayer().getReinforcements().addRegularUnits(strength);
    }
    
    public String getDescriptionString() {
        return "Gain " + strength + " additional army at"
                + " the start of each of your turns.";
    }
    
}
