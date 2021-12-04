/*
 * HasClient.java
 *
 * Created on July 25, 2005, 2:31 PM
 *
 */
package org2.invade.model

import org2.invade.gameserver.Client

interface HasClient {
    fun confirmDisconnect(): Boolean
    fun getClient(): Client?
    fun setClient(client: Client)
}