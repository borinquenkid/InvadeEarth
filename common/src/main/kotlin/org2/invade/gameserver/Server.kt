/*
 * Server.java
 *
 * Created on April 3, 2007, 10:56 AM
 */
package org2.invade.gameserver

import com.retrogui.dualrpc.server.DualRpcServer
import kotlin.Throws
import java.lang.ClassNotFoundException
import java.io.IOException
import com.retrogui.dualrpc.server.ServerNotRunningException
import org.apache.log4j.Logger
import org.apache.log4j.PropertyConfigurator
import kotlin.jvm.JvmStatic
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.*

/**
 *
 * @author Jonathan Crosmer
 */
class Server {
    var host: String? = null
        private set
    var port = 0
        private set
    private var dualRpcServer: DualRpcServer? = null
    @Throws(ClassNotFoundException::class, IOException::class)
    fun startServer(host: String?, port: Int) {
        this.host = host
        this.port = port
        configureLog4j()
        dualRpcServer = DualRpcServer(host, port, Any())
        dualRpcServer!!.registerServerSideHandlerClassname(
            Common.SERVER_HANDLER_CLASS_NAME
        )
        dualRpcServer!!.listen()
    }

    @Throws(ServerNotRunningException::class)
    fun shutdown() {
        dualRpcServer!!.shutdown(SHUTDOWN_TIME)
    }

    private fun configureLog4j() {
        // configure log4j
        val properties = Properties()

        // define which level and appenders to use
        properties.setProperty("log4j.rootLogger", "DEBUG, stdout")

        // stdout appender, with ISO 8601 date format
        properties.setProperty(
            "log4j.appender.stdout",
            "org.apache.log4j.ConsoleAppender"
        )
        properties.setProperty(
            "log4j.appender.stdout.layout",
            "org.apache.log4j.PatternLayout"
        )
        properties.setProperty(
            "log4j.appender.stdout.layout.ConversionPattern",
            "%d [%t] %-5p %c - %m%n"
        )
        PropertyConfigurator.configure(properties)
    }

    val isRunning: Boolean
        get() = dualRpcServer != null && dualRpcServer!!.messageServer != null
    val currentConnectionCount: Int
        get() = if (isRunning) dualRpcServer!!.currentConnectionCount() else 0

    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            val server = Server()
            object : Thread("ServerThread") {
                override fun run() {
                    try {
                        server.startServer("localhost", 2210)
                    } catch (ex: ClassNotFoundException) {
                        ex.printStackTrace()
                    } catch (ex: IOException) {
                        ex.printStackTrace()
                    }
                }
            }.start()
            println("*** Service started ***")
            println("Commands:  exit")
            val input = BufferedReader(InputStreamReader(System.`in`))
            var command = ""
            while (true) {
                try {
                    command = input.readLine().toLowerCase()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
                if (command == "exit") {
                    try {
                        server.dualRpcServer!!.shutdown(2)
                    } catch (e: ServerNotRunningException) {
                        e.printStackTrace()
                    } finally {
                        System.exit(0)
                    }
                }
            }
        }

        protected val logger = Logger.getLogger(Server::class.java.name)
        const val SHUTDOWN_TIME = 0
    }
}