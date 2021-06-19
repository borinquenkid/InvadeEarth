package org.invade.button;

import org.invade.list.ConnectedPlayerListBox;

import javax.swing.*;

public class RefreshConnectedButton extends JButton {

    private ConnectedPlayerListBox connectedPlayerListBox;

    public RefreshConnectedButton(ConnectedPlayerListBox connectedPlayerListBox) {
        this.connectedPlayerListBox  = connectedPlayerListBox;
        this.setText("Refresh");
        this.addActionListener(evt -> this.connectedPlayerListBox.updateConnectedPlayerListBox());
    }

}
