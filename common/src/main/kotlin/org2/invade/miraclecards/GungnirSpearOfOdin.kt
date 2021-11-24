/*
 * Stonehenge.java
 *
 * Created on May 26, 2006, 1:28 PM
 *
 */
package org2.invade.miraclecards


/* Hack warning:
 * Card effects are implemented directly in GodstormRules.
 */
class GungnirSpearOfOdin : MagicCard("Gungnir, Spear of Odin") {
    override val descriptionString: String
        get() = "Reroll all 1's when you fight godswar battles."
}