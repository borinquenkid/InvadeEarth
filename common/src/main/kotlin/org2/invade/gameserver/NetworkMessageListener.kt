/*
 * NetworkMessageListener.java
 *
 * Created on July 24, 2005, 9:47 AM
 *
 */
package org2.invade.gameserver

/**
 *
 * @author Jonathan Crosmer
 */
interface NetworkMessageListener {
    fun receiveNetworkMessage(message: String?)
}