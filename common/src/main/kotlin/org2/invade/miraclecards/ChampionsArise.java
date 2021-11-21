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
import org2.invade.SoundDriver;
import org2.invade.Territory;
import org2.invade.TerritoryType;
import org2.invade.TurnMode;
import org2.invade.rules.DefaultMoveVerifier;

public class ChampionsArise extends HeroesAreBorn {
    
    public ChampionsArise(int powerUpCost) {
        super(powerUpCost, 0, "Champions Arise");
    }
    
    public void doAction(Board board, GameThread gameThread) throws EndGameException {
        strength = board.getCurrentPlayer().getEnergy() / 2;
        super.doAction(board, gameThread);
    }
    
    public String getDescriptionString() {
        return "Gain 1 army for every 2 faith tokens you have.  (You don't "
                + "have to sacrifice the tokens.)  Place the armies in any "
                + "one territory you control.";
    }
    
}
