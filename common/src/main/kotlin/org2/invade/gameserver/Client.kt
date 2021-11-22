/*
 * Client.java
 *
 * Created on April 3, 2007, 5:25 PM
 */
package org2.invade.gameserver


import com.retrogui.dualrpc.client.DualRpcClient
import kotlin.Throws
import java.security.GeneralSecurityException
import java.io.IOException
import com.retrogui.dualrpc.common.CallException
import org.apache.log4j.PropertyConfigurator
import com.retrogui.dualrpc.client.NotConnectedException
import org2.invade.NetworkMessageListener
import java.lang.Exception
import java.net.UnknownHostException
import java.util.*
import kotlin.jvm.JvmStatic

/**
 *
 * @author Jonathan Crosmer
 */
class Client(val host: String, val port: Int) {
    private var client: DualRpcClient? = null
    private var clientHandler: ClientHandler? = null

    @set:Throws(CallException::class)
    var name = "???"
        set(name) {
            field = name
            client!!.callAsync(
                Common.SERVER_HANDLER_CLASS_NAME,
                "setName", name
            )
        }
    var connectionID = 0L
        private set

    @Throws(UnknownHostException::class, GeneralSecurityException::class, IOException::class, CallException::class)
    fun connect() {
        configureLog4j()

        // Create a DualRpcClient client object
        client = DualRpcClient(host, port)
        clientHandler = ClientHandler(client!!)
        client!!.registerClientSideHandler(clientHandler)
        client!!.connect()
        connectionID = client!!.call(
            Common.SERVER_HANDLER_CLASS_NAME,
            "getConnectionID"
        ) as Long
        clientHandler!!.update()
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
        client!!.disconnect()
    }

    @Throws(CallException::class)
    fun sendAsynchronizedMessage(message: String?) {
        client!!.callAsync(
            Common.SERVER_HANDLER_CLASS_NAME,
            "sendAsynchronizedMessage", message
        )
    }

    @Throws(CallException::class)
    fun sendMove(message: String?) {
        client!!.callAsync(
            Common.SERVER_HANDLER_CLASS_NAME,
            "sendMove", message, clientHandler!!.lastTimestamp
        )
    }

    @Throws(CallException::class)
    fun sendNewGame(message: String?) {
        client!!.callAsync(
            Common.SERVER_HANDLER_CLASS_NAME,
            "sendNewGame", message, clientHandler!!.lastTimestamp
        )
    }

    @get:Throws(CallException::class)
    val allConnected: Map<Long, String>
        get() {
            val getAllConnected = client!!.call(
                Common.SERVER_HANDLER_CLASS_NAME,
                "getAllConnected"
            ) as Map<Long, String>
            return Collections.checkedMap<Long, String>(getAllConnected, Long::class.java, String::class.java)
        }

    fun setMessageListener(listener: NetworkMessageListener?) {
        clientHandler!!.listener = listener
    }

    val isConnected: Boolean
        get() = client != null

    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            val c = Client("localhost", 2210)
            try {
                c.connect()
                c.name = "Harvy"

                // update us on stuff that happened before we joined
                c.client!!.call(Common.SERVER_HANDLER_CLASS_NAME, "getDataSince", Integer.valueOf(0))
                Thread.sleep(1000)
                c.client!!.callAsync(
                    Common.SERVER_HANDLER_CLASS_NAME,
                    "sendNewGame", "*NEW GAME*", c.clientHandler!!.lastTimestamp
                )
                Thread.sleep(1000)
                c.client!!.callAsync(
                    Common.SERVER_HANDLER_CLASS_NAME,
                    "sendMove", "*A*", c.clientHandler!!.lastTimestamp
                )
                c.client!!.callAsync(
                    Common.SERVER_HANDLER_CLASS_NAME,
                    "sendMove", "*B*", c.clientHandler!!.lastTimestamp
                )
                c.client!!.callAsync(
                    Common.SERVER_HANDLER_CLASS_NAME,
                    "sendMove", "*C*", c.clientHandler!!.lastTimestamp
                )
                Thread.sleep(5000)
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }
}