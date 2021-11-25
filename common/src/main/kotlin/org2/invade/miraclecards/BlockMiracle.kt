/*
 * BlockMiracle.java
 *
 * Created on March 22, 2007, 10:14 PM
 *
 */
package org2.invade.miraclecards

import org2.invade.model.Board
import org2.invade.EndGameException
import org2.invade.GameThread

/**
 *
 * @author Jonathan Crosmer
 */
interface BlockMiracle {
    @Throws(EndGameException::class)
    fun checkForBlock(board: Board, gameThread: GameThread): Boolean
}