/*
 * MapIcons.java
 *
 * Created on February 22, 2006, 9:18 AM
 *
 */
package org2.invade.gui

import org2.invade.resources.ResourceAnchor
import javax.swing.Icon
import javax.swing.ImageIcon

/* The primary purpose of this class is to hold static fields with Icon objects. */
class MapIcon private constructor(iconName: String) : ImageIcon(
    ResourceAnchor::class.java.getResource(
        "icons/$iconName"
    )
) {
    companion object {
        val DEVASTATION_MARKER: Icon = MapIcon("nuked.png")
        val SUNK_MARKER: Icon = MapIcon("sunk.png")
        val DARK_GRAY: Icon = MapIcon("darkgray.png")
        val AMOEBA: Icon = MapIcon("amoeba.png")
        val ATTACK: Icon = MapIcon("attack.gif")
        val DEFENSE: Icon = MapIcon("defense.gif")
        val PLAGUE: Icon = MapIcon("plague.png")
        val FLAG: Icon = MapIcon("exclyellow.gif")
    }
}