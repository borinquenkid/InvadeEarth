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
public class GungnirSpearOfOdin extends MagicCard {
    public GungnirSpearOfOdin() {
        super("Gungnir, Spear of Odin");
    }
    
    public String getDescriptionString() {
        return "Reroll all 1's when you fight godswar battles.";
    }
}
