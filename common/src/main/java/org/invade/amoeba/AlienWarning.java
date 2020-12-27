/*
 * AlienWarning.java
 *
 * Created on March 14, 2006, 10:27 AM
 *
 */

package org.invade.amoeba;

import org.invade.model.Board;
import org.invade.model.CommonBoardEvents;
import org.invade.common.EndGameException;
import org.invade.common.GameThread;
import org.invade.model.Player;

public class AlienWarning extends AbstractAmoebaCard {
    
    private int units;
    
    public AlienWarning(int units) {
        super("Alien Warning");
        this.units = units;
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        board.sendMessage("All players lose " + units + " units");
        for( Player player : board.getLivingPlayers() ) {            
            CommonBoardEvents.removeMODs(board, gameThread, player, units);
        }
    }
    
}
