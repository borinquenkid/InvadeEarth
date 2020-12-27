/*
 * EnemiesConvert.java
 *
 * Created on March 22, 2006, 9:37 AM
 *
 */

package org.invade.miraclecards;

import org.invade.common.AutomaticCard;
import org.invade.model.Board;
import org.invade.model.CommonBoardEvents;
import org.invade.model.CommonBoardMethods;
import org.invade.common.EndGameException;
import org.invade.common.GameThread;
import org.invade.model.SpecialUnit;
import org.invade.model.TerritoryType;
import org.invade.rules.GodstormRules;

public class AnEmpireIsBorn extends WarCard implements AutomaticCard {
    private static final SpecialUnit temple = GodstormRules.TEMPLE;
    
    public AnEmpireIsBorn(int powerUpCost) {
        super(powerUpCost, "An Empire is Born");
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        if( GodstormRules.checkForBlock(board, gameThread) ) {
            return;
        }
        board.getCurrentPlayer().getReinforcements().getSpecialUnits().add(temple);
        CommonBoardEvents.placeReinforcements(board, gameThread);
    }
    
    public String getDescriptionString() {
        return "Place a temple in any territory you control.";
    }
    
    public boolean canPlay(Board board) {
        return super.canPlay(board)
        && (board.getUnitCount(board.getCurrentPlayer(), GodstormRules.TEMPLE)
        < GodstormRules.TEMPLE.getMaxOwnable()
        || GodstormRules.TEMPLE.getMaxOwnable() < 0)
        && CommonBoardMethods.hasRoomFor(board, GodstormRules.TEMPLE,
                board.getTerritoriesOwned(board.getCurrentPlayer(), TerritoryType.LAND), 1 );
    }
    
}
