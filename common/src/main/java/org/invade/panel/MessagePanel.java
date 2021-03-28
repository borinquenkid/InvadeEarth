package org.invade.panel;

import org.invade.scrollpane.MessageScrollPane;
import org.invade.swing.MapCanvas;

import javax.swing.*;
import java.awt.*;

public class MessagePanel extends JPanel {

    private MapCanvas mapCanvas;
    private MessageScrollPane messageScrollPane;

    public MessagePanel(MapCanvas mapCanvas, MessageScrollPane messageScrollPane) {
        this.setLayout(new java.awt.GridBagLayout());
        this.mapCanvas = mapCanvas;
        this.messageScrollPane = messageScrollPane;
        this.setMaximumSize(new java.awt.Dimension(2147483647, 151));
        this.setPreferredSize(new java.awt.Dimension(132, 151));
        GridBagConstraints gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.gridheight = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        this.add(messageScrollPane, gridBagConstraints);
    }
}
