/*
 * BlockMiracle.java
 *
 * Created on March 22, 2007, 10:14 PM
 *
 */

package org2.invade.miraclecards;

import org2.invade.Board;
import org2.invade.EndGameException;
import org2.invade.GameThread;

/**
 *
 * @author Jonathan Crosmer
 */
public interface BlockMiracle {
    public boolean checkForBlock(Board board, GameThread gameThread) 
    throws EndGameException;
}
