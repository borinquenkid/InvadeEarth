package org.invade.textfield;

import javax.swing.*;

public class MessagePrefixField extends JTextField {

    private MessageTextField messageTextField;

    public MessagePrefixField(MessageTextField messageTextField) {
        this.messageTextField = messageTextField;
        this.setMinimumSize(new java.awt.Dimension(96, 23));
        this.setPreferredSize(new java.awt.Dimension(96, 23));
        this.addActionListener(evt -> {
            messageTextField.requestFocusInWindow();
        });
    }
}
