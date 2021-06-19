package org.invade.textfield;

import org.invade.button.SendMessageButton;

import javax.swing.*;

public class MessageTextField extends JTextField {

    private SendMessageButton sendMessageButton;

    public MessageTextField(SendMessageButton sendMessageButton) {
        this.sendMessageButton = sendMessageButton;
        this.addActionListener(evt -> {
            sendMessageButton.doClick();
        });
    }

}
