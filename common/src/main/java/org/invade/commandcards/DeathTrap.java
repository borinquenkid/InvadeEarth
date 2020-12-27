/*
 * DeathTrap.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */

package org.invade.commandcards;
import org.invade.common.AutomaticCard;
import org.invade.model.Board;
import org.invade.model.CommonBoardEvents;
import org.invade.common.EndGameException;
import org.invade.common.GameThread;
import org.invade.common.SoundDriver;
import org.invade.model.SpecialUnit;
import org.invade.model.TerritoryType;
import org.invade.model.TurnMode;
import org.invade.model.Territory;

/**
 *
 * @author Jonathan Crosmer
 */
public class DeathTrap extends AbstractCommandCard implements AutomaticCard {
    
    private TerritoryType territoryType;
    
    public DeathTrap(SpecialUnit requiredCommander, int powerUpCost, TerritoryType territoryType, String name) {
        super(requiredCommander, powerUpCost, name);
        this.territoryType = territoryType;
    }
    
    public boolean canPlay(Board board) {
        return super.canPlay(board)
        && board.getTurnMode().equals(TurnMode.ACKNOWLEDGE_INVASION)
        && board.getDefendingTerritory().getOwner().equals(board.getCurrentPlayer())
        && board.getDefendingTerritory().getType().equals(territoryType);
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        SoundDriver.play("deathtrap.ogg");
            
        board.getAttackingTerritory().setNumberToDestroy(
                (board.getAttackingTerritory().getForce().getMobileIndependentSize()+1) / 2 );
        board.getAttackingTerritory().setTerritoryStatus(Territory.Status.DAMAGED);
        CommonBoardEvents.checkForDestroyed(board, gameThread, board.getAttackingTerritory());
    }
    
    public String getWhenString() {
        return getOnInvadeYouString(territoryType);
    }
    
    public String getDescriptionString() {
        return "Your opponent must destroy half the units in the invading " +
                "territory.  Round up.";
    }
    
}
