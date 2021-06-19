package org.invade.actionlisteners;

import com.retrogui.dualrpc.common.CallException;
import org.invade.gamelisteners.HasClient;
import org.invade.gameserver.XMLHandler;
import org.invade.textfield.MessagePrefixField;

import javax.swing.*;
import java.awt.event.ActionListener;

public class SendMessageButtonActionListener implements ActionListener {

    private HasClient clientHolder;
    private final MessagePrefixField messagePrefixField;
    private final JTextField messageTextField;

    public SendMessageButtonActionListener(HasClient clientHolder,
                                           MessagePrefixField messagePrefixField,
                                           JTextField messageTextField) {
        this.clientHolder = clientHolder;
        this.messagePrefixField = messagePrefixField;
        this.messageTextField = messageTextField;
    }

    public void actionPerformed(java.awt.event.ActionEvent evt) {
        //GEN-FIRST:event_sendMessageButtonActionPerformed
        if( clientHolder.isConnected()) {
            String message = messagePrefixField.getText() + "> "
                    + messageTextField.getText();
            messageTextField.setText("");
            try {
                clientHolder.getClient().setName(messagePrefixField.getText());
                clientHolder.getClient().sendAsynchronizedMessage(XMLHandler.toString(XMLHandler.createMessageDocument(message)));
            } catch (CallException ex) {
                ex.printStackTrace();
            }
        }
    }

    //GEN-LAST:event_sendMessageButtonActionPerformed

}
