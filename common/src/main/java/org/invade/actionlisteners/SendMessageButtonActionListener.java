package org.invade.actionlisteners;

import com.retrogui.dualrpc.common.CallException;
import org.invade.gameserver.XMLHandler;
import org.invade.gameserver.Client;

import javax.swing.*;
import java.awt.event.ActionListener;

public class SendMessageButtonActionListener implements ActionListener {

    private final Client client;
    private final JTextField messagePrefixField;
    private final JTextField messageTextField;

    public SendMessageButtonActionListener(Client client,
                                           JTextField messagePrefixField,
                                           JTextField messageTextField) {
        this.client = client;
        this.messagePrefixField = messagePrefixField;
        this.messageTextField = messageTextField;
    }

    public void actionPerformed(java.awt.event.ActionEvent evt) {
        //GEN-FIRST:event_sendMessageButtonActionPerformed
        if(client != null && client.isConnected()) {
            String message = messagePrefixField.getText() + "> "
                    + messageTextField.getText();
            messageTextField.setText("");
            try {
                client.setName(messagePrefixField.getText());
                client.sendAsynchronizedMessage(XMLHandler.toString(XMLHandler.createMessageDocument(message)));
            } catch (CallException ex) {
                ex.printStackTrace();
            }
        }
    }

    //GEN-LAST:event_sendMessageButtonActionPerformed

}
