/*
 * AlienWarning.java
 *
 * Created on March 14, 2006, 10:27 AM
 *
 */

package org2.invade.amoeba;

import org2.invade.Board;
import org2.invade.CommonBoardEvents;
import org2.invade.EndGameException;
import org2.invade.GameThread;
import org2.invade.Player;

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
