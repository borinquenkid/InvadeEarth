/*
 * EnemiesConvert.java
 *
 * Created on March 22, 2006, 9:37 AM
 *
 */

package org2.invade.miraclecards;

import org2.invade.AbstractMoveVerifier;
import org2.invade.Board;
import org2.invade.EndGameException;
import org2.invade.GameThread;
import org2.invade.IllegalMoveException;
import org2.invade.Territory;
import org2.invade.TerritoryType;
import org2.invade.TurnMode;
import org2.invade.rules.DefaultMoveVerifier;
import org2.invade.rules.GodstormRules;

public class HeroesAreBorn extends WarCard {
    
    protected int strength;
    
    public HeroesAreBorn(int powerUpCost, int strength) {
        this(powerUpCost, strength, "Heroes are Born");
    }
    
    public HeroesAreBorn(int powerUpCost, int strength, String name) {
        super(powerUpCost, name);
        this.strength = strength;
    }
    
    public boolean canPlay(Board board) {
        return super.canPlay(board)
        && ! board.getTerritoriesOwned(board.getCurrentPlayer(), TerritoryType.LAND).isEmpty();
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        board.setTurnMode(TurnMode.CHOOSE_TERRITORY);
        board.setMoveVerifier(new AbstractMoveVerifier(){
            public void verifyWithAssumptions(Board board, Object move)
            throws IllegalMoveException {
                Territory territory = (Territory)move;
                DefaultMoveVerifier.verifyNotDevastated(territory);
                DefaultMoveVerifier.verifyIsFriendly(territory, board.getCurrentPlayer());
                DefaultMoveVerifier.verifyType(territory, TerritoryType.LAND);
            }
        });
        Territory territory = (Territory)gameThread.take();
        board.setMoveVerifier(board.getRules().getMoveVerifier());
        board.sendMessage(territory.getName() + " received reinforcements");
        
        if( GodstormRules.checkForBlock(board, gameThread) ) {
            return;
        }
        territory.getForce().addRegularUnits(strength);
    }
    
    public String getDescriptionString() {
        return "Gain " + strength + " armies in any one territory of your choice.";
    }
    
}
