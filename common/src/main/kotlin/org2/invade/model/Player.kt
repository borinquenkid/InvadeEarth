/*
 * Player.java
 *
 * Created on June 20, 2005, 12:40 PM
 *
 */
package org2.invade.model

import org2.invade.agents.Agent
import org2.invade.agents.LocalHumanAgent
import org2.invade.gui.MapIcon
import org2.invade.resources.ResourceAnchor
import java.awt.Color
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import java.io.IOException
import java.awt.Image
import java.awt.image.ByteLookupTable
import java.awt.image.LookupOp
import java.util.ArrayList

open class Player(name: String, color: Color) {
    var reinforcements: Force? = null
    var color: Color
    var name: String
    var energy: Int
    var agent: Agent
    val cards: MutableList<Card>
    var bonusPoints: Int
    var freeMoves: Int
    var sessionID: Long
    var isAlive: Boolean
    private var playerImage: BufferedImage? = null
    override fun toString(): String {
        return name
    }

    fun addEnergy(energy: Int) {
        this.energy += energy
    }

    open fun getPlayerImage(): BufferedImage? {
        if (playerImage == null) {
            createPlayerImage()
        }
        return playerImage
    }

    fun createPlayerImage() {
        val url = ResourceAnchor::class.java.getResource("icons/darkgray.png")
        var darkgray: Image? = null
        if (url != null) {
            try {
                darkgray = ImageIO.read(url)
            } catch (ex: IOException) {
                ex.printStackTrace()
            }
        }

        //now, load the image into a buffered image, and then perform a filter on it to "tint" the image into the players color
        val iw = MapIcon.DARK_GRAY.iconWidth
        val ih = MapIcon.DARK_GRAY.iconHeight
        val bi = BufferedImage(iw, ih, BufferedImage.TYPE_INT_ARGB)
        playerImage = BufferedImage(iw, ih, BufferedImage.TYPE_INT_ARGB)
        val big = bi.createGraphics()
        big.drawImage(darkgray, 0, 0, null)
        val identity = ByteArray(256)
        val red_lookup = ByteArray(256)
        val green_lookup = ByteArray(256)
        val blue_lookup = ByteArray(256)

        //first, set everything to the identity
        for (i in 0..255) {
            identity[i] = i.toByte()
            red_lookup[i] = i.toByte()
            blue_lookup[i] = i.toByte()
            green_lookup[i] = i.toByte()
        }

        //now, change the lookups to be the players color, but dont change black and white
        for (j in 100..149) {
            red_lookup[j] = color.red.toByte()
            green_lookup[j] = color.green.toByte()
            blue_lookup[j] = color.blue.toByte()
        }
        for (j in 151..255) {
            red_lookup[j] = 255.toByte()
            green_lookup[j] = 255.toByte()
            blue_lookup[j] = 255.toByte()
        }
        val color_threshold = arrayOf(red_lookup, green_lookup, blue_lookup, identity)
        val blut = ByteLookupTable(0, color_threshold)
        val lop = LookupOp(blut, null)
        lop.filter(bi, playerImage)

        //playerImage should now be a created and filtered BufferedImage
    }

    companion object {
        @JvmField
        val NEUTRAL = Player("Neutral", Color.DARK_GRAY)
        private val colors = arrayOf(
            Color.RED.darker(), Color.BLUE.darker(), Color.BLACK, Color.MAGENTA.darker(),
            Color.ORANGE.darker(), Color.GREEN.darker(), Color.CYAN.darker(), Color.YELLOW.darker(), Color.PINK.darker()
        )

        @JvmStatic
        fun getDefaultColor(index: Int): Color {
            return colors[index % colors.size]
        }
    }

    init {
        reinforcements = Force()
        this.name = name
        this.color = color
        energy = 0
        agent = LocalHumanAgent()
        cards = ArrayList()
        bonusPoints = 0
        freeMoves = 0
        sessionID = 0
        isAlive = true
    }
}