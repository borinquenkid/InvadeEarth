/*
 * AssassinBomb.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */

package org.invade.commandcards;
import org.invade.rules.AbstractMoveVerifier;
import org.invade.model.Board;
import org.invade.model.CommonBoardMethods;
import org.invade.rules.DefaultMoveVerifier;
import org.invade.common.EndGameException;
import org.invade.model.Force;
import org.invade.common.GameThread;
import org.invade.common.IllegalMoveException;
import org.invade.common.SoundDriver;
import org.invade.model.Territory;
import org.invade.model.TurnMode;
import org.invade.model.SpecialUnit;

/**
 *
 * @author Jonathan Crosmer
 */
public class AssassinBomb extends NuclearCard {
    
    public AssassinBomb(SpecialUnit requiredCommander, int powerUpCost) {
        super(requiredCommander, powerUpCost, "Assassin Bomb");
    }
    
    public boolean canPlay(Board board) {
        return super.canPlay(board)
        && CommonBoardMethods.areEnemyCommanders(board, board.getCurrentPlayer());
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        board.setTurnMode(TurnMode.CHOOSE_TERRITORY);
        board.setMoveVerifier(new AbstractMoveVerifier(){
            public void verifyWithAssumptions(Board board, Object move)
            throws IllegalMoveException {
                Territory territory = (Territory)move;
                DefaultMoveVerifier.verifyIsEnemy(territory, board.getCurrentPlayer());
                DefaultMoveVerifier.verifyHasCommander(territory);
                DefaultMoveVerifier.verifyNotDevastated(territory);
            }
        });
        Territory territory = (Territory)gameThread.take();
        board.setMoveVerifier(board.getRules().getMoveVerifier());
        
        board.setDefendingTerritory(territory);
        board.setTurnMode(TurnMode.CHOOSE_COMMANDER);
        Force force = (Force)gameThread.take();
        SpecialUnit unit = force.getSpecialUnits().get(0);
        if( board.getRandom().nextInt(4) != 0 ) {
            territory.getForce().subtract(force);
            territory.update();
            territory.setTerritoryStatus(Territory.Status.DAMAGED);
            board.sendMessage(unit.toString() + " was assassinated in " + territory.getName());
            
            SoundDriver.play("bombtiqdan.ogg");
        } else {
            board.sendMessage("An assassination attempt against "
                    + unit.toString() + " in " + territory.getName() + " failed");
        }
    }
    
    public String getDescriptionString() {
        return "Choose an opponent's commander.  Roll an 8-sided die.  If " +
                "you roll a 3 or higher destroy the chosen commander.";
    }
    
}
