/*
 * HasGameThread.java
 *
 * Created on July 29, 2005, 12:53 PM
 *
 */
package org2.invade.model

import org2.invade.thread.GameThread

interface HasGameThread {
    fun getGameThread():GameThread?
    fun setGameThread(gameThread: GameThread)
}