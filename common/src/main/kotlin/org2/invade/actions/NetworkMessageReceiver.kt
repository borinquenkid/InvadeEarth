package org2.invade.actions

import org.invade.InvalidXMLException
import org.invade.XMLHandler
import org.jdom.Document
import org2.invade.gui.InvadeEarth
import java.awt.EventQueue
import java.lang.reflect.InvocationTargetException
import javax.swing.JOptionPane

class NetworkMessageReceiver(private val invadeEarth: InvadeEarth) {

    fun receiveNetworkMessage(message: String) {
        val document = XMLHandler.parseDocument(message)
        if (XMLHandler.isMessage(document)) {
            invadeEarth.receiveBoardMessage(XMLHandler.parseMessage(document))
        } else {

            // Wait for network event thread to finish
            invadeEarth.networkMessageThread.invokeLater { // Then give control to Event Dispatching Thread
                // to update the board state and display
                try {
                    EventQueue.invokeAndWait(object : Runnable {
                        override fun run() {
                            try {
                                if (XMLHandler.isGame(document)) {
                                    invadeEarth.resetGame()
                                    invadeEarth.originalBoardState = document.clone() as Document
                                    XMLHandler.parseGameDocument(
                                        document, invadeEarth.board, invadeEarth,
                                        invadeEarth.getClientHandler().connectionID
                                    )
                                    invadeEarth.isAgentMovePlaced = false
                                    invadeEarth.isNetworkMovePlaced = false
                                    invadeEarth.mapCanvas.updateImage()
                                    invadeEarth.beginGame()
                                } else if (XMLHandler.isMoveList(document)) {
                                    if (invadeEarth.gameThread != null) {
                                        XMLHandler.parseMoveList(
                                            document.rootElement,
                                            invadeEarth.board,
                                            invadeEarth.gameThread
                                        )
                                        invadeEarth.isAgentMovePlaced = false
                                        invadeEarth.isNetworkMovePlaced = false
                                        invadeEarth.updateDisplay()
                                    }
                                } else if (XMLHandler.isNetworkDirective(document)) {
                                    println("Obsolete: Network directives no longer needed/n$document")
                                }
                            } catch (e: InvalidXMLException) {
                                e.printStackTrace()
                                println("Bad Message:  $message")
                                JOptionPane.showMessageDialog(
                                    invadeEarth, "Received invalid game " +
                                            "data over network", "Error", JOptionPane.ERROR_MESSAGE,
                                    null
                                )
                                invadeEarth.clearGame()
                                return
                            }
                        }
                    })
                } catch (_: InterruptedException) {
                } catch (e: InvocationTargetException) {
                    e.printStackTrace()
                }
            }
        }
    }
}