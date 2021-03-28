package org.invade.panel;

import org.invade.swing.MapCanvas;

import javax.swing.*;
import java.awt.*;

public class MapCanvasPanel extends JPanel {

    private MapCanvas mapCanvas;

    public MapCanvasPanel(MapCanvas mapCanvas) {
        this.mapCanvas = mapCanvas;
        this.setLayout(new java.awt.GridBagLayout());
        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent evt) {
                //GEN-FIRST:event_mapCanvasPanelComponentResized
                mapCanvas.updateSize();
            }
        });
        GridBagConstraints gridBagConstraints = new GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        this.add(mapCanvas, gridBagConstraints);
    }
}
