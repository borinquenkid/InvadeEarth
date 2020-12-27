/*
 * DecoysRevealed.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */

package org.invade.commandcards;
import org.invade.common.AutomaticCard;
import org.invade.model.Board;
import org.invade.model.CommonBoardEvents;
import org.invade.common.EndGameException;
import org.invade.model.Force;
import org.invade.common.GameThread;
import org.invade.model.SpecialUnit;
import org.invade.model.Territory;



/**
 *
 * @author Jonathan Crosmer
 */
public class DecoysRevealed extends AbstractCommandCard implements AutomaticCard {
        
    public DecoysRevealed(SpecialUnit requiredCommander, int powerUpCost) {
        super(requiredCommander, powerUpCost, "Decoys Revealed");
    }
    
    public boolean canPlay(Board board) {
        return super.canPlay(board) && board.isBeforeFirstInvasion();
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        Force commanders = new Force();
        for( Territory territory : board.getTerritories() ) {
            if( territory.getOwner() == board.getCurrentPlayer() ) {
                commanders.getSpecialUnits().addAll( 
                        territory.getForce().getMobileForce().getSpecialUnits() );
                territory.getForce().subtract(commanders);
            }
        }
        board.getCurrentPlayer().getReinforcements().add(commanders);
        CommonBoardEvents.placeReinforcements(board, gameThread);
        /* If a player empties a territory that previously held only commanders
         * and does not replace them immediately, he loses control of that
         * territory. */
        for( Territory territory : board.getTerritories() ) {
            territory.update();
        }
    }
    
    public String getDescriptionString() {
        return "Move any number of your commanders to any number of " +
                "territories you occupy.";
    }
    
}
