/*
 * ServerHandler.java
 *
 * Created on April 3, 2007, 11:11 AM
 */
package org2.invade.gameserver

import org2.invade.gameserver.MessageSynchronizer.Companion.instance

import com.retrogui.dualrpc.server.DualRpcServerDispatcher
import com.retrogui.dualrpc.server.AbstractServerRpcHandler
import com.retrogui.dualrpc.common.CallException
import java.util.ArrayList
import java.util.HashMap
import kotlin.jvm.Synchronized

/**
 *
 * @author Jonathan Crosmer
 */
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
            if (timestamp < messageSynchronizer.gameStartTimestamp && messageSynchronizer.initialGameState!= null) {
                messageSynchronizer.initialGameState?.let{initialGameState ->
                    messages.add(initialGameState)
                    timestamp = messageSynchronizer.gameStartTimestamp
                }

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

    private fun getApplicationMap(): Map<String, DualRpcServerDispatcher> {
        return dispatcher
            .dualRpcServer
            .messageServer
            .applications.mapNotNull { entry ->
                entry.key?.let { key ->
                    entry.value?.let { value ->
                        key as String to value as DualRpcServerDispatcher
                    }
                }
            }.toMap()
    }

    val allConnected: Map<Long, String>
        get() {
            return getApplicationMap()
                .values
                .map { dualRpcServerDispatcher: DualRpcServerDispatcher ->
                    val handler =
                        dualRpcServerDispatcher.getHandler(Common.SERVER_HANDLER_CLASS_NAME) as ServerHandler
                    handler.connectionID to handler.name
                }.toMap()
        }
    val connectionID: Long
        get() = dispatcher.session.sessionId

    /* *End* Methods called from the client */ //////////////////////////////////////////
    private fun sendEveryone(string: String, timestamp: Int = 0) {
        getApplicationMap().values.forEach {
            try {
                dispatcher.callAsync(
                    Common.CLIENT_HANDLER_CLASS_NAME,
                    "receiveMessage", string, timestamp
                )
            } catch (ex: CallException) {
                ex.printStackTrace()
            }
        }
    }

    companion object {
        @JvmField
        var isBlockNewGameRequests: Boolean =false
        private val messageSynchronizer = MessageSynchronizer.instance
//
//        @get:Synchronized
//        @set:Synchronized
//        var isBlockNewGameRequests = false
    }
}