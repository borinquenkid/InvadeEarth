/*
 * Continent.java
 *
 * Created on June 28, 2005, 2:55 PM
 *
 */
package org2.invade.model

import java.awt.Color

class Continent {
    var name = ""
    var bonus = 0
    var color = Color.GRAY
    override fun toString(): String {
        return "$name ($bonus)"
    }
}