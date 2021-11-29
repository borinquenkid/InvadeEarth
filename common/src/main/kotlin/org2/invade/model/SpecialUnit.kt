/*
 * SpecialUnit.java
 *
 * Created on June 20, 2005, 12:44 PM
 *
 */
package org2.invade.model

import org.springframework.core.io.ClassPathResource
import org2.invade.gui.ListCellRenderer
import java.awt.Color
import java.awt.Component
import java.awt.Graphics
import javax.swing.DefaultListCellRenderer
import javax.swing.Icon
import javax.swing.ImageIcon

class SpecialUnit(
    private val name: String, val price: Int, val color: Color, val isMobile: Boolean,
    val isIndependentUnit: Boolean, val isNeutral: Boolean,
    val maxOwnable: Int, val maxPerTerritory: Int, val maxTotal: Int, iconName: String
) {
    val icon: Icon
    val plainIcon: Icon
    val listCellRendererComponent = DefaultListCellRenderer()

    override fun toString(): String {
        return name
    }

    companion object {
        @JvmField
        val RENDERER: javax.swing.ListCellRenderer<SpecialUnit> = ListCellRenderer()
        private const val ICON_SIZE = 15
        @JvmField
        val UNKNOWN = SpecialUnit(
            "Unknown Unit", 0, Color.BLACK,
            false, false, true, -1, -1, -1, "spacestation.png"
        )
    }

    init {
        val classPathResource = ClassPathResource("")
        classPathResource.file
        val url = ClassPathResource("org/invade/resources/icons/$iconName").url

        icon = ImageIcon(url)

        // Icon would be distored badly if shrunk
        plainIcon = object : Icon {
            override fun getIconWidth(): Int {
                return ICON_SIZE
            }

            override fun getIconHeight(): Int {
                return ICON_SIZE
            }

            override fun paintIcon(c: Component, g: Graphics, x: Int, y: Int) {
                val old = g.color
                g.color = color
                g.fillRect(x, y, ICON_SIZE, ICON_SIZE)
                g.color = Color.WHITE
                g.drawRect(x, y, ICON_SIZE, ICON_SIZE)
                g.color = old
            }
        }

        listCellRendererComponent.text = toString()
        listCellRendererComponent.icon = icon
        listCellRendererComponent.isOpaque = true
    }
}