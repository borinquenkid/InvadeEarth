/*
 * Common.java
 *
 * Created on April 3, 2007, 11:05 AM
 */
package org2.invade.gameserver

/**
 *
 * @author Jonathan Crosmer
 */
object Common {
    @JvmField
    val SERVER_HANDLER_CLASS_NAME = packageName + ".ServerHandler"
    @JvmField
    val CLIENT_HANDLER_CLASS_NAME = packageName + ".ClientHandler"
    val packageName: String
        get() = Common::class.java.getPackage().name
}