package org.invade.actionlisteners;

import org.invade.common.Card;
import org.invade.swing.InvadeEarth;
import org.invade.model.Player;

import javax.swing.*;
import java.awt.event.ActionListener;

public class PlayCardButtonActionPerformedListener implements ActionListener {
    private javax.swing.JComboBox playerCardsComboBox;
    private InvadeEarth invadeEarth;
    private javax.swing.JList cardsList;
    private javax.swing.JTabbedPane tabbedPane;
    private javax.swing.JPanel gamePanel;

    public void actionPerformed(java.awt.event.ActionEvent evt) {
        playCardButtonActionPerformed(evt);
    }

    public PlayCardButtonActionPerformedListener(JComboBox playerCardsComboBox,
                                                 InvadeEarth invadeEarth,
                                                 JList cardsList,
                                                 JTabbedPane tabbedPane, JPanel gamePanel) {
        this.playerCardsComboBox = playerCardsComboBox;
        this.invadeEarth = invadeEarth;
        this.cardsList = cardsList;
        this.tabbedPane = tabbedPane;
        this.gamePanel = gamePanel;
    }

    private void playCardButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_playCardButtonActionPerformed
        if( ((Player)playerCardsComboBox.getSelectedItem())
                == invadeEarth.getBoard().getCurrentPlayer() ) {
            Card card = (Card)cardsList.getSelectedValue();
            invadeEarth.put(card);
            if( tabbedPane.indexOfComponent(gamePanel) != -1 ) {
                tabbedPane.setSelectedComponent(gamePanel);
            }
            invadeEarth.updateDisplay();
        }
    }//GEN-LAST:event_playCardButtonActionPerformed
}
