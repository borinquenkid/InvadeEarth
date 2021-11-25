package org2.invade.gui

import java.awt.Color
import java.awt.Component
import java.awt.Graphics
import javax.swing.Icon

abstract class ColorIcon : Icon {
    abstract val color: Color?
    override fun getIconHeight(): Int {
        return SIZE
    }

    override fun getIconWidth(): Int {
        return SIZE * 3 / 2
    }

    override fun paintIcon(component: Component, page: Graphics, x: Int, y: Int) {
        page.color = color
        page.fillRect(x, y, SIZE, SIZE)
        page.color = Color.BLACK
        page.drawRect(x, y, SIZE, SIZE)
    }

    companion object {
        const val SIZE = 12
    }
}