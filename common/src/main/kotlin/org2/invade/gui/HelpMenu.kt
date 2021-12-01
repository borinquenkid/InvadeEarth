/*
 * HelpMenu.java
 *
 * Created on August 2, 2005, 1:16 PM
 *
 */
package org2.invade.gui

import org2.invade.external.BrowserLauncher
import java.awt.Frame
import java.awt.event.ActionEvent
import javax.swing.JMenu
import java.awt.event.ActionListener
import javax.swing.JMenuItem
import java.io.IOException
import javax.swing.KeyStroke

class HelpMenu(window: Frame) : JMenu(), ActionListener {
    private val window: Frame
    private val helpItem: JMenuItem
    private val supportItem: JMenuItem
    private val aboutItem: JMenuItem
    override fun actionPerformed(actionEvent: ActionEvent) {
        if (actionEvent.source === helpItem) {
            try {
                BrowserLauncher.openURL("http://www.smileygames.net/invadeearth/manual")
            } catch (e: IOException) {
                System.err.println("Error opening help:")
                e.printStackTrace()
            }
        } else if (actionEvent.source === supportItem) {
            try {
                BrowserLauncher.openURL("http://forum.smileygames.net/list.php?10")
            } catch (e: IOException) {
                System.err.println("Error opening support page:")
                e.printStackTrace()
            }
        } else if (actionEvent.source === aboutItem) {
            About(window).isVisible = true
        }
    }

    init {
        text = "Help"
        this.window = window
        helpItem = JMenuItem("Help")
        helpItem.addActionListener(this)
        helpItem.accelerator = KeyStroke.getKeyStroke("F1")
        add(helpItem)
        supportItem = JMenuItem("Support")
        supportItem.addActionListener(this)
        add(supportItem)
        addSeparator()
        aboutItem = JMenuItem("About")
        aboutItem.addActionListener(this)
        add(aboutItem)
    }
}