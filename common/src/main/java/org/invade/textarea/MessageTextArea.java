package org.invade.textarea;

import javax.swing.*;

public class MessageTextArea extends JTextArea {

    public MessageTextArea() {
        this.setEditable(false);
        this.setFont(new java.awt.Font("Arial", 0, 14));
        this.setLineWrap(true);
        this.setRows(5);
        this.setWrapStyleWord(true);
    }
}
