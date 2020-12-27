/*
 * GameAlgorithm.java
 *
 * Created on July 29, 2005, 1:07 PM
 *
 */

package org.invade.rules;

import org.invade.common.EndGameException;
import org.invade.common.GameThread;
import org.invade.model.Board;

public interface GameAlgorithm {
    public void startGame(Board board, GameThread gameThread) throws EndGameException;
}
