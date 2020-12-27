/*
 * TerritorialStation.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */

package org.invade.commandcards;
import org.invade.common.AutomaticCard;
import org.invade.model.Board;
import org.invade.model.CommonBoardEvents;
import org.invade.model.CommonBoardMethods;
import org.invade.common.EndGameException;
import org.invade.common.GameThread;
import org.invade.model.SpecialUnit;
import org.invade.model.TerritoryType;
import org.invade.rules.DefaultRules;


/**
 *
 * @author Jonathan Crosmer
 */
public class TerritorialStation extends AbstractCommandCard implements AutomaticCard {
        
    public TerritorialStation(SpecialUnit requiredCommander, int powerUpCost) {
        super(requiredCommander, powerUpCost, "Territorial Station");
    }
    
    public boolean canPlay(Board board) {
        return super.canPlay(board)
        && board.isBeforeFirstInvasion()
        && (board.getUnitCount(board.getCurrentPlayer(), DefaultRules.SPACE_STATION)
        < DefaultRules.SPACE_STATION.getMaxOwnable()
        || DefaultRules.SPACE_STATION.getMaxOwnable() < 0)
        && CommonBoardMethods.hasRoomFor(board, DefaultRules.SPACE_STATION, 
                board.getTerritoriesOwned(board.getCurrentPlayer(), TerritoryType.LAND), 1 );
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        board.getCurrentPlayer().getReinforcements().getSpecialUnits().add(DefaultRules.SPACE_STATION);
        CommonBoardEvents.placeReinforcements(board, gameThread);
    }

    public String getDescriptionString() {
        return "Place a space station on any land territory you occupy.";
    }
    
}
