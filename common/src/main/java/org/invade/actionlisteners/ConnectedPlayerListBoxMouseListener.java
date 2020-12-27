package org.invade.actionlisteners;

import org.invade.swing.InvadeEarth;

import javax.swing.*;
import java.awt.event.MouseAdapter;

public class ConnectedPlayerListBoxMouseListener extends MouseAdapter {

    private final JList connectedPlayerListBox;
    private final InvadeEarth invadeEarth;

    public ConnectedPlayerListBoxMouseListener(JList connectedPlayerListBox, InvadeEarth invadeEarth) {
        this.connectedPlayerListBox = connectedPlayerListBox;
        this.invadeEarth = invadeEarth;
    }

    public void mouseClicked(java.awt.event.MouseEvent evt) {
        //GEN-FIRST:event_connectedPlayerListBoxMouseClicked
        if(evt.getButton()== evt.BUTTON1) {
            if(evt.getClickCount()==2) {
                String clickedOn = (String)connectedPlayerListBox.getModel().getElementAt(connectedPlayerListBox.locationToIndex(evt.getPoint()));
                clickedOn = clickedOn.trim();
                if( clickedOn.length() > 0 ) {
                    invadeEarth.handleNewPrivateChatDialog(clickedOn);
                    evt.consume();
                }
            }
        }
    }

    //GEN-LAST:event_connectedPlayerListBoxMouseClicked

}
