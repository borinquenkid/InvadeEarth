package org.invade.button;

import org.invade.textarea.MessageTextArea;

import javax.swing.*;

public class ClearTextAreaButton extends JButton {

    private MessageTextArea messageTextArea;

    public ClearTextAreaButton(MessageTextArea messageTextArea) {
        this.messageTextArea = messageTextArea;
        this.setText("Clear All");
        this.addActionListener(evt -> {
            messageTextArea.setText("");
        });
    }

}
