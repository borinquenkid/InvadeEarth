package org.invade.actionlisteners;

import org.invade.common.ForcePlacement;
import org.invade.common.SoundDriver;
import org.invade.model.*;
import org.invade.swing.ForcePanel;
import org.invade.swing.InvadeEarth;
import org.invade.swing.MapCanvas;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MapCanvasClickListener extends MouseAdapter {

    private MapCanvas mapCanvas;
    private ForcePanel forcePanel;
    private javax.swing.JTabbedPane tabbedPane;
    private InvadeEarth invadeEarth;
    private javax.swing.JPanel gamePanel;
    private ForcePanel reinforcementsPanel;

    public MapCanvasClickListener(MapCanvas mapCanvas,
                                  ForcePanel forcePanel,
                                  JTabbedPane tabbedPane,
                                  InvadeEarth invadeEarth,
                                  JPanel gamePanel,
                                  ForcePanel reinforcementsPanel) {
        this.mapCanvas = mapCanvas;
        this.forcePanel = forcePanel;
        this.tabbedPane = tabbedPane;
        this.invadeEarth = invadeEarth;
        this.gamePanel = gamePanel;
        this.reinforcementsPanel = reinforcementsPanel;
    }


    public Board getBoard() {
        return mapCanvas.getBoard();
    }

    public void mousePressed(MouseEvent e) {
        //uncomment this if you want to be able to click when the the cards panel is displayed
        if( (e.getButton() == MouseEvent.BUTTON1)
        //if( (tabbedPane.getSelectedComponent() == gamePanel)
        //  && (e.getButton() == MouseEvent.BUTTON1)
        && mapCanvas.contains(e.getPoint() )
        && invadeEarth.allowGUI() ) {
            if( tabbedPane.getSelectedComponent() != gamePanel ) {
                tabbedPane.setSelectedComponent(gamePanel);
            }
            if( getBoard().getTurnMode().equals(TurnMode.BATTLE_RESULTS) ) {
                invadeEarth.put(SpecialMove.ACKNOWLEDGE);
                return;
            } else if( getBoard().getTurnMode().equals(TurnMode.CHOOSE_DESTROYED)
            || getBoard().getTurnMode().equals(TurnMode.DECLARE_ATTACK_FORCE)
            || getBoard().getTurnMode().equals(TurnMode.DECLARE_DEFENSE_FORCE) ) {
                invadeEarth.put(forcePanel.getSelected());
                return;
            }
            Point point = e.getPoint();
            point = mapCanvas.resolveZoom(point);
            Territory clicked = mapCanvas.getTerritoryAt(point);
            if( clicked == null ) {
                invadeEarth.clearSelection();
                mapCanvas.repaint();
                return;
            }
            if( getBoard().getTurnMode().equals(TurnMode.REINFORCEMENTS)
            || getBoard().getTurnMode().equals(TurnMode.EVEN_REINFORCEMENTS) ) {
                invadeEarth.setSelectedTerritory(clicked);
                mapCanvas.repaint();
                invadeEarth.put(new ForcePlacement(clicked, reinforcementsPanel.getSelected()));
            } else if( getBoard().getTurnMode().equals(TurnMode.COMPLETE_FREE_MOVE) ) {
                if( clicked == getBoard().getAttackingTerritory() ) {
                    invadeEarth.put(new Force());
                } else if( clicked == getBoard().getDefendingTerritory() ) {
                    invadeEarth.put(forcePanel.getSelected());
                }
            } else if( getBoard().getTurnMode().equals(TurnMode.DECLARE_INVASIONS) ) {
                if( clicked.getOwner() == getBoard().getCurrentPlayer() ) {
                    invadeEarth.setSelectedTerritory(clicked);
                    mapCanvas.repaint();
                } else {
                    invadeEarth.setSelectedTerritory2(clicked);
                    mapCanvas.repaint();
                }
                if( invadeEarth.getSelectedTerritory() != null && invadeEarth.getSelectedTerritory2() != null ) {
                    invadeEarth.put(new TerritoryDuple(invadeEarth.getSelectedTerritory(), invadeEarth.getSelectedTerritory2()));
                }
            } else if( getBoard().getTurnMode().equals(TurnMode.DECLARE_FREE_MOVES) ) {
                if( clicked.getOwner() == getBoard().getCurrentPlayer() ) {
                    if( invadeEarth.getSelectedTerritory() == null ) {
                        invadeEarth.setSelectedTerritory(clicked);
                        mapCanvas.repaint();
                    } else {
                        invadeEarth.setSelectedTerritory2(clicked);
                        mapCanvas.repaint();
                    }
                    if( invadeEarth.getSelectedTerritory() != null && invadeEarth.getSelectedTerritory2() != null
                            && invadeEarth.getSelectedTerritory() != invadeEarth.getSelectedTerritory2() ) {
                        invadeEarth.put(new TerritoryDuple(invadeEarth.getSelectedTerritory(), invadeEarth.getSelectedTerritory2()));
                    }
                }
            } else if( getBoard().getTurnMode().equals(TurnMode.CHOOSE_TERRITORY)
            || getBoard().getTurnMode().equals(TurnMode.CLAIM_TERRITORIES)
            || getBoard().getTurnMode().equals(TurnMode.DESTROY_A_REGULAR_UNIT ) ) {
                if( clicked != null ) {
                    invadeEarth.setSelectedTerritory(clicked);
                    mapCanvas.repaint();
                    invadeEarth.put(clicked);

                    if( clicked.getOwner() == getBoard().getCurrentPlayer() && getBoard().getTurnMode().equals(TurnMode.CLAIM_TERRITORIES)) {
                        SoundDriver.play("tsshh.wav");
                    } else if( getBoard().getTurnMode().equals(TurnMode.CLAIM_TERRITORIES) ) {
                        SoundDriver.play("tss.wav");
                    }
                }
            } else if( getBoard().getTurnMode().equals(TurnMode.CHOOSE_PLAYER) ) {
                if( clicked.getOwner() != null && clicked.getOwner() != Player.NEUTRAL) {
                    invadeEarth.put(clicked.getOwner());
                }
            }
        }
    }
}
