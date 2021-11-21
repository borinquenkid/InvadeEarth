/*
 * AliensCatchACold.java
 *
 * Created on March 14, 2006, 11:43 AM
 *
 */

package org2.invade.amoeba;

import org2.invade.Board;
import org2.invade.EndGameException;
import org2.invade.GameThread;
import org2.invade.Territory;
import org2.invade.rules.AmoebaRules;

public class AliensCatchACold extends AbstractAmoebaCard {
    
    public AliensCatchACold() {
        super("Aliens Catch a Cold");
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        board.sendMessage("All amoebae are destroyed");
        for( Territory territory : board.getTerritoriesOwned(AmoebaRules.ALIENS) ) {
            territory.getForce().clear();
            territory.update();
        }
    }
}
