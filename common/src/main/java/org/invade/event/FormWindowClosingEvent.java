package org.invade.event;

import org.invade.swing.InvadeEarth;

public class FormWindowClosingEvent extends java.awt.event.WindowAdapter {

    private InvadeEarth invadeEarth;

    public FormWindowClosingEvent(InvadeEarth invadeEarth) {
        this.invadeEarth = invadeEarth;
    }

    public void windowClosing(java.awt.event.WindowEvent evt) {
        invadeEarth.formWindowClosing(evt);
    }
}
