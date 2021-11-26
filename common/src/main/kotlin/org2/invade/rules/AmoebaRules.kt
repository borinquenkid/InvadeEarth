/*
 * AmoebaRules.java
 *
 * Created on March 13, 2006, 3:40 PM
 *
 */
package org2.invade.rules

import org2.invade.amoeba.*
import org2.invade.gui.MapIcon
import org2.invade.model.*
import org2.invade.resources.ResourceAnchor
import java.awt.Color
import kotlin.Throws
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import java.io.IOException
import java.awt.Image
import java.util.*

class AmoebaRules : DefaultRules() {
    override fun toString(): String {
        return "Amoeba Invasion"
    }

    override fun createGameAlgorithm(): GameAlgorithm {
        return AmoebaGameAlgorithm()
    }

    private var amoebaDeck: PlayableDeck? = null
    var amoebaInvasionStrength = 3
    var amoebaWarningStrength = 5
    override fun getStartingDecks(board: Board): List<PlayableDeck> {
        amoebaDeck = PlayableDeck()
        amoebaDeck!!.name = "Amoeba Invasion"
        amoebaDeck!!.add(
            MothershipSyphon(),
            MothershipSyphon(),
            CommunicationsIntercepted(),
            CommunicationsIntercepted(),
            AlienDevastation(TerritoryType.LAND),
            AlienDevastation(TerritoryType.LAND),
            AlienDevastation(TerritoryType.WATER),
            AlienDevastation(TerritoryType.MOON),
            Terraforming(),
            Terraforming(),
            AlienWarning(amoebaWarningStrength),
            AmoebaInvasion(TerritoryType.LAND, amoebaInvasionStrength),
            AmoebaInvasion(TerritoryType.LAND, amoebaInvasionStrength),
            AmoebaInvasion(TerritoryType.LAND, amoebaInvasionStrength),
            AmoebaInvasion(TerritoryType.LAND, amoebaInvasionStrength),
            AmoebaInvasion(TerritoryType.LAND, amoebaInvasionStrength),
            AmoebaInvasion(TerritoryType.LAND, amoebaInvasionStrength),
            AmoebaInvasion(TerritoryType.WATER, amoebaInvasionStrength),
            AmoebaInvasion(TerritoryType.WATER, amoebaInvasionStrength),
            AmoebaInvasion(TerritoryType.WATER, amoebaInvasionStrength),
            AmoebaInvasion(TerritoryType.WATER, amoebaInvasionStrength),
            AmoebaInvasion(TerritoryType.MOON, amoebaInvasionStrength),
            AmoebaInvasion(TerritoryType.MOON, amoebaInvasionStrength),
            AmoebaInvasion(TerritoryType.MOON, amoebaInvasionStrength),
            AlienSpawning(),
            AlienSpawning(),
            AlienSpawning(),
            AliensCatchACold(),
            HeroicResistanceLeader(2),
            HeroicResistanceLeader(2)
        )
        Collections.shuffle(amoebaDeck!!.cards, board.random)
        val result = super.getStartingDecks(board)
        for (deck in result) {
            if (deck.requiredUnit == DIPLOMAT) {
                deck.add(
                    WartimeInflation(1),
                    WartimeInflation(1),
                    WartimeInflation(1)
                )
            }
        }
        return result
    }

    internal inner class AmoebaGameAlgorithm : DefaultGameAlgorithm() {
        @Throws(EndGameException::class)
        override fun receiveSupplies() {
            val card = amoebaDeck!!.draw()
            card!!.play(board!!, gameThread!!)
            amoebaDeck!!.discard(card)
            super.receiveSupplies()
        }
    }

    companion object {
        @JvmField
        var ALIENS: Player = object : Player("Giant Amoebae", Color(20, 195, 75)) {
            override fun getPlayerImage(): BufferedImage? {
                val url = ResourceAnchor::class.java.getResource("icons/amoeba.png")
                var amoeba: Image? = null
                if (url != null) {
                    try {
                        amoeba = ImageIO.read(url)
                    } catch (ex: IOException) {
                        ex.printStackTrace()
                    }
                }

                //now, load the image into a buffered image, and then perform a filter on it to "tint" the image into the players color
                val iw = MapIcon.AMOEBA.iconWidth
                val ih = MapIcon.AMOEBA.iconHeight
                val bi = BufferedImage(iw, ih, BufferedImage.TYPE_INT_ARGB)
                val big = bi.createGraphics()
                big.drawImage(amoeba, 0, 0, null)
                return bi
            }
        }
        @JvmField
        var ALIEN_LEADER = SpecialUnit(
            "Amoeba Leader", 0,
            Color(96, 196, 48), true, false, true, 0, -1, -1,
            "land.png"
        )
    }
}