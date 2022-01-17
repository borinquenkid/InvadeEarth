/*
 * HasClient.java
 *
 * Created on July 25, 2005, 2:31 PM
 *
 */
package org2.invade.gui

import org2.invade.gameserver.ClientHandler

interface HasClient {
    fun confirmDisconnect(): Boolean
    fun getClientHandler(): ClientHandler
    fun setName(name:String)
}