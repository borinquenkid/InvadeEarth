package org.invade.panel;

import org.invade.actionlisteners.SendMessageButtonActionListener;
import org.invade.button.ClearTextAreaButton;
import org.invade.button.SendMessageButton;
import org.invade.gamelisteners.HasClient;
import org.invade.scrollpane.MessageScrollPane;
import org.invade.textarea.MessageTextArea;
import org.invade.textfield.MessagePrefixField;
import org.invade.textfield.MessageTextField;

import javax.swing.*;
import java.awt.*;

public class MessagePanel extends JPanel {


    public MessageScrollPane messageScrollPane;
    public MessagePrefixField messagePrefixField;
    public MessageTextField messageTextField;
    public SendMessageButton sendMessageButton;
    public ClearTextAreaButton clearTextAreaButton;
    public MessageTextArea messageTextArea;

    public MessagePanel(HasClient clientHolder) {
        messageTextArea = new MessageTextArea();
        messageScrollPane = new MessageScrollPane(messageTextArea);
        sendMessageButton = new SendMessageButton();
        messageTextField = new MessageTextField(sendMessageButton);
        messagePrefixField = new MessagePrefixField(messageTextField);
        clearTextAreaButton = new ClearTextAreaButton(messageTextArea);

        this.setLayout(new java.awt.GridBagLayout());
        this.setMaximumSize(new java.awt.Dimension(2147483647, 151));
        this.setPreferredSize(new java.awt.Dimension(132, 151));
        GridBagConstraints gridBagConstraints = null;

        gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.gridheight = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        this.add(messageScrollPane, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        this.add(messagePrefixField, gridBagConstraints);


        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        this.add(messageTextField, gridBagConstraints);


        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        this.add(sendMessageButton, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 2;
        this.add(clearTextAreaButton, gridBagConstraints);

        sendMessageButton.addActionListener(new SendMessageButtonActionListener
                (clientHolder,messagePrefixField, messageTextField)
        );
    }


    public void receiveBoardMessage(String message) {
        messageTextArea.append(message + "\n");
        messageTextArea.setCaretPosition(messageTextArea.getText().length());
    }

    public void setClientName(String name) {
        messagePrefixField.setText(name);
    }



}
