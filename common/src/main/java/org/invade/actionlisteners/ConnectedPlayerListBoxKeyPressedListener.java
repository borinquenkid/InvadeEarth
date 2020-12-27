package org.invade.actionlisteners;

import org.invade.swing.InvadeEarth;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class ConnectedPlayerListBoxKeyPressedListener extends KeyAdapter {
    private InvadeEarth invadeEarth;
    private javax.swing.JList connectedPlayerListBox;

    public ConnectedPlayerListBoxKeyPressedListener(InvadeEarth invadeEarth, JList connectedPlayerListBox) {
        this.invadeEarth = invadeEarth;
        this.connectedPlayerListBox = connectedPlayerListBox;
    }

    @Override
    public void keyPressed(KeyEvent evt) {
        //GEN-FIRST:event_connectedPlayerListBoxKeyPressed
        if(evt.getKeyCode()== evt.VK_ENTER) {
            if(invadeEarth.isConnected() && connectedPlayerListBox.getSelectedValue() != null) {
                String listvalue = connectedPlayerListBox.getSelectedValue().toString().trim();
                invadeEarth.handleNewPrivateChatDialog(listvalue);
            }
            evt.consume();
        }
    }

    //GEN-LAST:event_connectedPlayerListBoxKeyPressed

}
