/*
 * HasClient.java
 *
 * Created on July 25, 2005, 2:31 PM
 *
 */
package org2.invade.gameserver

interface HasClient {
    fun confirmDisconnect(): Boolean
    fun getClient(): ClientHandler
    fun setClient(client: ClientHandler)
}