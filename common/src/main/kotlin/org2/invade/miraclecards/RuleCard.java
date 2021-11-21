/*
 * RuleCard.java
 *
 * Created on June 1, 2006, 1:11 PM
 *
 */

package org2.invade.miraclecards;

import java.awt.Frame;
import org2.invade.Board;
import org2.invade.Card;
import org2.invade.EndGameException;
import org2.invade.GameThread;
import org2.invade.MapCanvas;
import org2.invade.PlayableDeck;
import org2.invade.Player;

public abstract class RuleCard implements Card {
    
    public boolean canDisplayWhenActive(Board board) { return false; }

    
    public boolean canPlay(Board board) { return true; }

    
    public void displayCard(Frame parent, MapCanvas mapCanvas) {}

    
    public PlayableDeck getDeck() { return null; }

    
    public Player getPlayer() {
        return Player.NEUTRAL;
    }

    
    public void play(Board board, GameThread gameThread) throws EndGameException {
        board.getCardsInPlay().add(this);
    }

    
    public void setDeck(PlayableDeck deck) {}
    
}
