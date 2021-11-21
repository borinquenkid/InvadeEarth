/*
 * MessageSynchronizer.java
 *
 * Created on April 3, 2007, 12:35 PM
 */
package org2.invade.gameserver

import java.util.ArrayList
import kotlin.jvm.Synchronized
import kotlin.Throws

/**
 *
 * @author Jonathan Crosmer
 */
class MessageSynchronizer private constructor() {
    @get:Synchronized
    var initialGameState: String? = null
        private set
    private val moveLog: MutableList<String> = ArrayList()

    @get:Synchronized
    var gameStartTimestamp = 0
        private set

    @get:Synchronized
    var lastTimestamp = 0
        private set

    @Synchronized
    @Throws(SimultaneousMessageException::class)
    fun addMove(move: String, clientLastTimestamp: Int): Int {
        if (lastTimestamp != clientLastTimestamp) {
            throw SimultaneousMessageException(
                "Bad timestamp (client: " + clientLastTimestamp
                        + ", server: " + lastTimestamp
            )
        }
        lastTimestamp++
        moveLog.add(move)
        return lastTimestamp
    }

    @Synchronized
    @Throws(SimultaneousMessageException::class)
    fun newGame(gameData: String?, clientLastTimestamp: Int): Int {
        if (lastTimestamp != clientLastTimestamp) {
            throw SimultaneousMessageException(
                "Bad timestamp (client: " + clientLastTimestamp
                        + ", server: " + lastTimestamp
            )
        }
        initialGameState = gameData
        moveLog.clear()
        lastTimestamp++
        gameStartTimestamp = lastTimestamp
        return lastTimestamp
    }

    @Synchronized
    fun getMoves(startIndex: Int): List<String> {
        var startIndex = startIndex
        val result: MutableList<String> = ArrayList()
        if (startIndex < 0) {
            startIndex = 0
        }
        for (i in startIndex until moveLog.size) {
            result.add(moveLog[i])
        }
        return result
    }

    companion object {
        // lastTimestamp increases when a new game is started or when a new move
        // is added.  So value 0 = no game has been started, 1 = the first game
        // has been started, 2 = first move has been applied (or another new game), etc.
        // Singleton
        @JvmStatic
        val instance = MessageSynchronizer()
    }
}