package org.invade.list;

import org.invade.actionlisteners.ConnectedPlayerListBoxKeyPressedListener;
import org.invade.actionlisteners.ConnectedPlayerListBoxMouseListener;
import org.invade.gameserver.Client;
import org.invade.swing.InvadeEarth;

import javax.swing.*;
import java.awt.*;
import java.util.Vector;
import java.util.concurrent.CompletableFuture;

public class ConnectedPlayerListBox extends JList {
    private Client client;

    public ConnectedPlayerListBox(Client client, InvadeEarth invadeEarth) {
        this.client = client;
        this.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        this.addKeyListener( new ConnectedPlayerListBoxKeyPressedListener(invadeEarth,
                this)
        );

        this.addMouseListener( new ConnectedPlayerListBoxMouseListener(this,invadeEarth));
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public void updateConnectedPlayerListBox() {

        if (this.client.isConnected()) {
            CompletableFuture.
                    supplyAsync(() -> this.client.getAllConnected().values())
                    .thenAcceptAsync(result -> {
                        this.setListData(new Vector(result));
                    }, EventQueue::invokeLater)
                    .exceptionally(e -> null);
        }
    }

}
