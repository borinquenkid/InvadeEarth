/*
 * ClientHandler.java
 *
 * Created on April 3, 2007, 12:53 PM
 */
package org2.invade.gameserver

import com.retrogui.dualrpc.client.DualRpcClient
import com.retrogui.dualrpc.client.AbstractClientRpcHandler
import kotlin.jvm.Synchronized
import com.retrogui.dualrpc.common.CallException
import org2.invade.NetworkMessageListener

/**
 *
 * @author Jonathan Crosmer
 */
class ClientHandler(private val client: DualRpcClient) : AbstractClientRpcHandler() {
    var listener: NetworkMessageListener? = null

    // Keep track of our last processed timestamp in a synchronized variable.
    @get:Synchronized
    var lastTimestamp = 0
        private set

    @Synchronized
    private fun incrementLastTimestamp() {
        lastTimestamp++
    }

    @Synchronized
    private fun setLastTimeStamp(lastTimestamp: Int) {
        this.lastTimestamp = lastTimestamp
    }

    /* Called from the server to indicate that a game message (move or
     * new game) with timestamp has been sent.  A timestamp of 0 means
     * that message order is unimportant (for example, chat messages) while
     * a positive timestamp means we should check to make sure
     * we have all the previous messages before applying this one.  If we don't,
     * we can call getDataSince(our last timestamp) on the server.
     * If the message list timestamp is <= our last timestamp, we can
     * ignore the message.
     */
    @Synchronized
    fun receiveMessage(string: String, ts: Int) {
        when {
            ts //unbox
                    == 0 -> {
                process(string)
            }
            ts //unbox
                    == lastTimestamp + 1 -> {
                incrementLastTimestamp()
                process(string)
            }
            ts //unbox
                    > lastTimestamp + 1 -> {
                update()
            }
            else -> {
                // else ignore, we've already processed it
            }
        }
    }

    /* Called from the server to update this client with a list of old messages.
     * The timestamp argument is the timestamp associated with string[0] from
     * the server.
     * If the timestamp is > our last
     * one, we should process all of the messages and update our timestamp---
     * this may include a new game message.
     */
    @Synchronized
    fun receiveMessageList(strings: List<String>, ts: Int) {
        if (ts //unbox
            > lastTimestamp
        ) {
            setLastTimeStamp(
                ts //unbox
                        - 1
            )
        }
        for (i in strings.indices) {
            val string = strings[i]
            receiveMessage(
                string, ts //unbox
                        + i
            )
        }
    }

    @Synchronized
    fun update() {
        try {
            client.callAsync(Common.SERVER_HANDLER_CLASS_NAME, "getDataSince", lastTimestamp)
        } catch (ex: CallException) {
            ex.printStackTrace()
        }
    }

    private fun process(string: String) {
        if (listener != null) {
            listener!!.receiveNetworkMessage(string)
        }
    }
}