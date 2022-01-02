/*
 * ConnectDialog.java
 *
 * Created on July 25, 2005, 2:42 PM
 */
package org2.invade.gui

import org.invade.ConnectionListener
import javax.swing.JDialog
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.awt.Dimension
import org.invade.WindowCenteringUtility
import org.jdesktop.layout.GroupLayout
import org2.invade.gameserver.HasClient
import java.awt.Frame

/**
 *
 * @author  jcrosm
 */
class ConnectDialog(parent: Frame, clientHolder: HasClient, connectionListener: ConnectionListener) : JDialog(parent),
    ConnectionListener {
    private val connectionListener: ConnectionListener

    private fun formWindowClosing(evt: WindowEvent) { //GEN-FIRST:event_formWindowClosing
        close()
    } //GEN-LAST:event_formWindowClosing

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private var connectPanel: ConnectPanel? = null

    /** Creates new form ConnectDialog  */
    init {
        connectPanel = ConnectPanel(clientHolder)
        connectPanel!!.setClientHolder(clientHolder)
        defaultCloseOperation = DO_NOTHING_ON_CLOSE
        title = "Connect"
        addWindowListener(object : WindowAdapter() {
            override fun windowClosing(evt: WindowEvent) {
                formWindowClosing(evt)
            }
        })
        connectPanel!!.minimumSize = Dimension(1, 1)
        val layout = GroupLayout(contentPane)
        contentPane.layout = layout
        layout.horizontalGroup = layout.createParallelGroup(GroupLayout.LEADING)
            .add(connectPanel, GroupLayout.DEFAULT_SIZE, 312, Short.MAX_VALUE.toInt())
        layout.verticalGroup = layout.createParallelGroup(GroupLayout.LEADING)
            .add(connectPanel, GroupLayout.DEFAULT_SIZE, 94, Short.MAX_VALUE.toInt())
        pack()
        connectPanel!!.connectionListener = this
        this.connectionListener = connectionListener
        WindowCenteringUtility.center(this)
    }

    // End of variables declaration//GEN-END:variables
    override fun connectionMade() {
        connectionListener.connectionMade()
        close()
    }

    fun close() {
        connectPanel!!.disposeServerListDialog()
        dispose()
    }
}