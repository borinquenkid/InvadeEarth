package org.invade.actionlisteners;

import org.invade.swing.InvadeEarth;

import javax.swing.*;
import java.awt.event.ActionListener;

public class AcceptBidButtonActionListener implements ActionListener {

    private final javax.swing.JPasswordField bidField;
    private final javax.swing.JButton acceptBidButton;
    private final InvadeEarth invadeEarth;

    public AcceptBidButtonActionListener(JPasswordField bidField, JButton acceptBidButton, InvadeEarth invadeEarth) {
        this.bidField = bidField;
        this.acceptBidButton = acceptBidButton;
        this.invadeEarth = invadeEarth;
    }

    public void actionPerformed(java.awt.event.ActionEvent evt) {

        //GEN-FIRST:event_acceptBidButtonActionPerformed
        try {
            int bid = Integer.parseInt(new String(bidField.getPassword()));
            bidField.setText("");
            invadeEarth.put(bid);
            return;
        } catch(NumberFormatException e) {

        }
        JOptionPane.showMessageDialog(invadeEarth, "Invalid bid", "Error", JOptionPane.ERROR_MESSAGE);
        bidField.setEnabled(true);
        acceptBidButton.setEnabled(true);
    }

    //GEN-LAST:event_acceptBidButtonActionPerformed
}
