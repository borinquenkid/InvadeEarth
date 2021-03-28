package org.invade.timer;

import org.invade.swing.InvadeEarth;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ConnectedPlayerTimer extends Timer {

    private final InvadeEarth invadeEarth;

    public ConnectedPlayerTimer(InvadeEarth invadeEarth) {
        this(15000,new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if( invadeEarth.isConnected() ) {
                    invadeEarth.updateConnectedPlayerListBox();
                }
            }
        }, invadeEarth);
    }
    public ConnectedPlayerTimer(int delay, ActionListener listener, InvadeEarth invadeEarth) {
        super(delay, listener);
        this.invadeEarth = invadeEarth;
    }
}
