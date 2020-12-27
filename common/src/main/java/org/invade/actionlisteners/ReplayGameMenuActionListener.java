package org.invade.actionlisteners;

import org.invade.swing.InvadeEarth;
import org.invade.swing.MapCanvas;

import javax.swing.*;
import java.awt.event.ActionListener;

public class ReplayGameMenuActionListener implements ActionListener  {


    private final MapCanvas mapCanvas;
    private final InvadeEarth invadeEarth;

    public ReplayGameMenuActionListener(MapCanvas mapCanvas, InvadeEarth invadeEarth) {
        this.mapCanvas = mapCanvas;
        this.invadeEarth = invadeEarth;
    }

    public void actionPerformed(java.awt.event.ActionEvent evt) {
        replayGameActionPerformed(evt);
    }

    private void replayGameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_replayGameActionPerformed
        if( invadeEarth.isConnected() ) {
            JOptionPane.showMessageDialog(invadeEarth, "Replay over "
                            + "network not supported; please disconnect", "Sorry!",
                    JOptionPane.ERROR_MESSAGE);
        } else if( mapCanvas.getBoard() == null
                || JOptionPane.showConfirmDialog(invadeEarth, "Clear game?",
                "Confirm", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE ) == JOptionPane.YES_OPTION ) {
            invadeEarth.openFile(false, false, true, null);
        }
    }//GEN-LAST:event_replayGameActionPerformed


}
