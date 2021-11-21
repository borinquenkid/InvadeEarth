/*
 * GameAlgorithm.java
 *
 * Created on July 29, 2005, 1:07 PM
 *
 */
package org2.invade

import kotlin.Throws

interface GameAlgorithm {
    @Throws(EndGameException::class)
    fun startGame(board: Board?, gameThread: GameThread?)
}