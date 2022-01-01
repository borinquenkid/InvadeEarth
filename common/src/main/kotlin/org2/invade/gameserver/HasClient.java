/*
 * HasClient.java
 *
 * Created on July 25, 2005, 2:31 PM
 *
 */

package org2.invade.gameserver;

import org.invade.gameserver.Client;

public interface HasClient {
    public boolean confirmDisconnect();
    public ClientHandler getClient();
    public void setClient(ClientHandler client);
}
