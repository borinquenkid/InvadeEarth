/*
 * WindowCenteringUtility.java
 *
 * Created on July 22, 2005, 12:46 PM
 *
 */
package org2.invade.gui

import java.awt.Dimension
import java.awt.Toolkit
import java.awt.Window

object WindowCenteringUtility {
    @JvmStatic
    fun center(window: Window) {
        val screenSize = Toolkit.getDefaultToolkit().screenSize
        val frameSize = window.size
        if (frameSize.height > screenSize.height) frameSize.height = screenSize.height
        if (frameSize.width > screenSize.width) frameSize.width = screenSize.width
        window.setLocation(
            (screenSize.width - frameSize.width) / 2,
            (screenSize.height - frameSize.height) / 2
        )
    }
}