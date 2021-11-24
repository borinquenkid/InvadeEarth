/*
 * Stonehenge.java
 *
 * Created on May 26, 2006, 1:28 PM
 *
 */

package org2.invade.miraclecards;

import org2.invade.Board;
import org2.invade.EconomicCard;

/* Hack warning:
 * Card effects are implemented directly in GodstormRules.
 */
public class TheScalesOfOsiris extends MagicCard {
    public TheScalesOfOsiris() {
        super("The Scales of Osiris");
    }
    
    public String getDescriptionString() {
        return "Revive twice as many armies from crypts.";
    }
}
