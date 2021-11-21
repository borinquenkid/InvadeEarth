/*
 * AlienSpawning.java
 *
 * Created on March 14, 2006, 11:41 AM
 *
 */

package org2.invade.amoeba;

import org2.invade.Board;
import org2.invade.EndGameException;
import org2.invade.GameThread;
import org2.invade.Territory;
import org2.invade.rules.AmoebaRules;

public class AlienSpawning extends AbstractAmoebaCard {
    
    public AlienSpawning() {
        super("Alien Spawning");
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        board.sendMessage("Amoebae undergo mitosis");
        for( Territory territory : board.getTerritoriesOwned(AmoebaRules.ALIENS) ) {
            territory.getForce().setRegularUnits(territory.getForce().getRegularUnits() * 2);
        }
    }
    
}
