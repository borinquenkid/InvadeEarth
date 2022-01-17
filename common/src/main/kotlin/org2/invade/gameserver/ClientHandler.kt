/*
 * ClientHandler.java
 *
 * Created on April 3, 2007, 12:53 PM
 */
package org2.invade.gameserver

import com.retrogui.dualrpc.client.AbstractClientRpcHandler
import org.invade.NetworkMessageListener
import com.retrogui.dualrpc.client.DualRpcClient
import com.retrogui.dualrpc.common.CallException
import java.security.GeneralSecurityException
import java.io.IOException
import org.apache.log4j.PropertyConfigurator
import com.retrogui.dualrpc.client.NotConnectedException
import org.invade.InvadeEarthServer
import org2.invade.gameserver.Common.SERVER_HANDLER_CLASS_NAME
import java.net.InetAddress
import java.lang.Exception
import java.net.UnknownHostException
import java.util.*

/**
 * @author Jonathan Crosmer
 */
class ClientHandler(private var listener: NetworkMessageListener) : AbstractClientRpcHandler() {

    // Keep track of our last processed timestamp in a synchronized variable.
    @get:Synchronized
    var lastTimestamp = 0
        private set
    private var rpcClient: DualRpcClient = DualRpcClient("localhost", 2210)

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
        if (ts == 0) {
            process(string)
        } else if (ts == lastTimestamp + 1) {
            incrementLastTimestamp()
            process(string)
        } else if (ts > lastTimestamp + 1) {
            update()
        } else {
            // else ignore, we've already processed it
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
        if (ts > lastTimestamp) {
            setLastTimeStamp(ts - 1)
        }
        for (i in strings.indices) {
            val string = strings[i]
            receiveMessage(string, ts + i)
        }
    }

    @Synchronized
    fun update() {
        if (isConnected) {
            try {
                rpcClient.callAsync(SERVER_HANDLER_CLASS_NAME, "getDataSince", lastTimestamp)
            } catch (ex: CallException) {
                ex.printStackTrace()
            }
        }
    }

    private fun process(string: String) {
        listener.receiveNetworkMessage(string)
    }

    private var host: String = ""


    var port = InvadeEarthServer.DEFAULT_PORT
        private set
    private var name = "Client"
    var connectionID = 0L
        private set

    @Throws(UnknownHostException::class, GeneralSecurityException::class, IOException::class, CallException::class)
    fun connect(host: String, port: Int, name: String) {
        configureLog4j()

        // Create a DualRpcClient client object
        rpcClient = DualRpcClient(host, port)
        rpcClient.registerClientSideHandler(this)
        rpcClient.connect()
        connectionID = rpcClient.call(
            Common.SERVER_HANDLER_CLASS_NAME,
            "getConnectionID"
        ) as Long
        setName(name)
        update()
        this.port = port
        this.host = host
        this.name = name
    }

    fun configureLog4j() {
        // configure log4j. In production you should use a configuration file
        val props = Properties()

        // define which level and appenders to use
        props.setProperty("log4j.rootLogger", "ERROR, stdout")

        // stdout appender, with ISO 8601 date format
        props.setProperty(
            "log4j.appender.stdout",
            "org.apache.log4j.ConsoleAppender"
        )
        props.setProperty(
            "log4j.appender.stdout.layout",
            "org.apache.log4j.PatternLayout"
        )
        props.setProperty(
            "log4j.appender.stdout.layout.ConversionPattern",
            "%d [%t] %-5p %c - %m%n"
        )
        PropertyConfigurator.configure(props)
    }

    @Throws(NotConnectedException::class)
    fun disconnect() {
        connectionID = 0
        rpcClient.disconnect()
    }

    fun getHost(): String {
        if (host.isBlank()) {
            host = try {
                InetAddress.getLocalHost().hostAddress
            } catch (e: Exception) {
                "localhost"
            }
        }
        return host
    }

    @Throws(CallException::class)
    fun setName(name: String) {
        if (isConnected) {
            this.name = name
            rpcClient.callAsync(SERVER_HANDLER_CLASS_NAME, "setName", name)
        }
    }

    fun getName(): String {
        return name
    }

    @Throws(CallException::class)
    fun sendAsynchronizedMessage(message: String?) {
        if (isConnected) {
            rpcClient.callAsync(SERVER_HANDLER_CLASS_NAME, "sendAsynchronizedMessage", message)
        }
    }

    @Throws(CallException::class)
    fun sendMove(message: String?) {
        if (isConnected) {
            rpcClient.callAsync(SERVER_HANDLER_CLASS_NAME, "sendMove", message, lastTimestamp)
        }
    }

    @Throws(CallException::class)
    fun sendNewGame(message: String?) {
        if (isConnected) {
            rpcClient.callAsync(SERVER_HANDLER_CLASS_NAME, "sendNewGame", message, lastTimestamp)
        }
    }

    fun getAllConnected(): Map<Long, String> {
        return if (isConnected) {
            rpcClient.call(
                Common.SERVER_HANDLER_CLASS_NAME,
                "getAllConnected"
            ) as Map<Long, String>
        } else {
            emptyMap()
        }
    }


    val isConnected: Boolean
        get() = connectionID > 0
}