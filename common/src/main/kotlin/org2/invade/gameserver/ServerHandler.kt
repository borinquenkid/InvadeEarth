/*
 * ServerHandler.java
 *
 * Created on April 3, 2007, 11:11 AM
 */
package org2.invade.gameserver

import com.retrogui.dualrpc.server.DualRpcServerDispatcher
import com.retrogui.dualrpc.server.AbstractServerRpcHandler
import org.invade.gameserver.SimultaneousMessageException
import com.retrogui.dualrpc.common.CallException
import java.util.Hashtable
import org.invade.gameserver.MessageSynchronizer
import java.util.ArrayList

/**
 *
 * @author Jonathan Crosmer
 */
@Suppress("UNCHECKED_CAST")
class ServerHandler(dispatcher: DualRpcServerDispatcher?) : AbstractServerRpcHandler(dispatcher) {
    var name = "???"

    ////////////////////////////////////
    /* Methods called from the client */
    fun sendAsynchronizedMessage(message: String) {
        sendEveryone(message)
    }

    // The clientLastTimestamp argument indicates what the client's last processed
    // timestamp was.... then if it differs from the server's, we ignore it
    // and send back the correct move.
    fun sendMove(move: String, clientLastTimestamp: Int) {
        try {
            sendEveryone(move, messageSynchronizer.addMove(move, clientLastTimestamp))
        } catch (ex: SimultaneousMessageException) {
            getDataSince(clientLastTimestamp)
        }
    }

    fun sendNewGame(gameData: String, clientLastTimestamp: Int) {
        if (isBlockNewGameRequests) {
//            getDataSince(clientLastTimestamp);
            // send client a "reset" message so they reload the current game?
        } else {
            try {
                sendEveryone(gameData, messageSynchronizer.newGame(gameData, clientLastTimestamp))
            } catch (ex: SimultaneousMessageException) {
                getDataSince(clientLastTimestamp)
            }
        }
    }

    /* Request all messages since timestamp, exclusive (client already
      has message with the timestamp argument).  Will call
      receiveMessageList() on client with a messageArray and the
      timestamp of the first message in the array if there are any messages
      to send. */
    fun getDataSince(timestamp: Int) {
        var timestamp = timestamp
        val dispatcher = dispatcher
        val messages: MutableList<String> = ArrayList()
        synchronized(messageSynchronizer) {
            var moveIndex = 0
            if (timestamp < messageSynchronizer.gameStartTimestamp) {
                messages.add(messageSynchronizer.initialGameState)
                timestamp = messageSynchronizer.gameStartTimestamp
            } else {
                moveIndex = timestamp - messageSynchronizer.gameStartTimestamp
                timestamp++
            }
            messages.addAll(messageSynchronizer.getMoves(moveIndex))
        }
        if (!messages.isEmpty()) {
            try {
                dispatcher.callAsync(
                    Common.CLIENT_HANDLER_CLASS_NAME,
                    "receiveMessageList", messages, timestamp
                )
            } catch (ex: CallException) {
                ex.printStackTrace()
            }
        }
    }

    val allConnected: Map<Long, String>
        get() {
            return dualRpcServerDispatchers().associate { dispatcher ->
                val handler = dispatcher.getHandler(Common.SERVER_HANDLER_CLASS_NAME) as ServerHandler
                handler.connectionID to handler.name
            }
        }
    val connectionID: Long
        get() = dispatcher.session.sessionId

    /* *End* Methods called from the client */ //////////////////////////////////////////
    private fun sendEveryone(string: String, timestamp: Int = 0) {
        dualRpcServerDispatchers().forEach { dispatcher ->
            try {
                dispatcher.callAsync(Common.CLIENT_HANDLER_CLASS_NAME, "receiveMessage", string, timestamp)
            } catch (ex: CallException) {
                ex.printStackTrace()
            }
        }

    }

    private fun dualRpcServerDispatchers() =
        (dispatcher.dualRpcServer.messageServer.applications as Hashtable<String, DualRpcServerDispatcher>).values.filterNotNull()


    companion object {
        private val messageSynchronizer = MessageSynchronizer.getInstance()

        @get:Synchronized
        @set:Synchronized
        var isBlockNewGameRequests = false
    }
}