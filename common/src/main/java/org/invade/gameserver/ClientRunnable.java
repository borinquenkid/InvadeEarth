package org.invade.gameserver;

import org.invade.swing.ConnectPanel;

import javax.swing.*;

public class ClientRunnable implements Runnable {


    private ConnectPanel connectPanel;
    int portNumber;
    String host;
    private Client client;

    public ClientRunnable(ConnectPanel connectPanel, int portNumber, String host) {
        this.connectPanel = connectPanel;
        this.portNumber = portNumber;
        this.host = host;
    }

    @Override
    public void run() {
        connectPanel.connectButton.setEnabled(false);
        client = new Client(host, portNumber);
        try {
            client.connect();
            client.setName(connectPanel.nameField.getText());
            connectPanel.clientHolder.setClient( client );
            if( connectPanel.connectionListener != null ) {
                if(connectPanel.serverListDialog != null) {
                    connectPanel.serverListDialog.setVisible(false);
                }
                connectPanel.connectionListener.connectionMade();
            }
        } catch(Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(connectPanel, "Failed to connect\n" + ex.toString(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        connectPanel.connectButton.setEnabled(true);
    }
}
