/*
 * TerritoryType.java
 *
 * Created on June 20, 2005, 12:46 PM
 *
 */
package org2.invade.model

import java.awt.Color

enum class TerritoryType(
    val color: Color, private val territoryName: String, val singularGroupName: String,
    val pluralGroupName: String, val noun: String
) {
    LAND(Color(32, 196, 0), "Land", "Continent", "Continents", "Land"), WATER(
        Color.BLUE,
        "Water",
        "Water Colony",
        "Water Colonies",
        "Water"
    ),
    MOON(
        Color.MAGENTA, "Lunar", "Lunar Colony", "Lunar Colonies", "Moon"
    ),
    UNDERWORLD(
        Color(48, 48, 48), "Underworld", "Underworld Circle",
        "Underworld Circles", "Underworld"
    ),
    HEAVEN(
        Color(255, 255, 96), "Heaven", "Sphere of Heaven",
        "Spheres of Heaven", "Heaven"
    );

    override fun toString(): String {
        return territoryName
    }
}