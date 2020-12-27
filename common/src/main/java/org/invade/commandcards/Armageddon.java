/*
 * Armageddon.java
 *
 * Created on July 10, 2005, 5:27 PM
 *
 */

package org.invade.commandcards;
import org.invade.common.AutomaticCard;
import org.invade.model.Board;
import org.invade.common.Card;
import org.invade.common.EndGameException;
import org.invade.common.GameThread;
import org.invade.model.Player;
import org.invade.common.SoundDriver;
import org.invade.model.SpecialMove;
import org.invade.model.SpecialUnit;
import org.invade.model.TurnMode;

/**
 *
 * @author Jonathan Crosmer
 */
public class Armageddon extends NuclearCard implements AutomaticCard {
    
    public Armageddon(SpecialUnit requiredCommander, int powerUpCost) {
        super(requiredCommander, powerUpCost, "Armageddon");
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        SoundDriver.play("nukedan.ogg");
        
        board.sendMessage("Play nuclear cards for free before clicking 'Acknowledge'");
        board.getCardsInPlay().add(this);
        for( Player player : board.getLivingPlayers() ) {
            Object acknowledge = null;
            while( acknowledge != SpecialMove.ACKNOWLEDGE ) {
                board.setTurnMode(TurnMode.ACKNOWLEDGE_EACH_PLAYER);
                board.setCurrentPlayer(player);
                acknowledge = gameThread.take();
                if( acknowledge instanceof Card ) {
                    ((Card)acknowledge).play(board, gameThread);
                }
            }
        }
        board.getCardsInPlay().remove(this);
    }
    
    public String getDescriptionString() {
        return "All players, in turn order, may play any number of nuclear " +
                "command cards without paying the energy cost.";
    }
    
}
