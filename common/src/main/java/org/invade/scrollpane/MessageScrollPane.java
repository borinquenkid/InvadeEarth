package org.invade.scrollpane;

import org.invade.textarea.MessageTextArea;

import javax.swing.*;

public class MessageScrollPane extends JScrollPane {

    private MessageTextArea messageTextArea;

    public MessageScrollPane(MessageTextArea messageTextArea) {
        this.messageTextArea = messageTextArea;
    }

    public MessageScrollPane() {
        this.setViewportView(messageTextArea);
    }
}
