package org2.invade.actions

import com.retrogui.dualrpc.common.CallException
import org.invade.*
import org.jdom.Document
import org2.invade.gui.InvadeEarth
import java.util.*
import javax.swing.JOptionPane

class FileLoad(private val invadeEarth: InvadeEarth) {

    fun loadFile(
        newGame: Boolean, replay: Boolean,
        customizeRules: Boolean, document: Document
    ) {
        val board1 = invadeEarth.board!!
        val originalBoardState1 = invadeEarth.originalBoardState!!
        val gameThread1 = invadeEarth.gameThread!!
        val networkMessageThread1 = invadeEarth.networkMessageThread
        val loadedDefaultMapPath1 = invadeEarth.loadedDefaultMapPath
        val connected = invadeEarth.isConnected
        if (newGame) {
            if (customizeRules) {
                board1.rules = CustomizerDialog.showDialog(invadeEarth, board1.rules, IncludedResources.RULES) as Rules
            }
        }

        originalBoardState1.rootElement.removeChild(XMLHandler.PLAYER_LIST)
        originalBoardState1.rootElement.addContent(XMLHandler.createElement(board1.players, false))


        if (newGame) {
            // If we are connected, this will start a game and then
            // send the "load" command to all clients (including this one)
            // Disable board messages temporarily so the user doesn't
            // see "Game start" twice
            if (connected) {
                board1.removeBoardMessageListener(invadeEarth)
            }
            invadeEarth.setGameThread(GameThread().start(board1))
            val random = Random().nextLong()
            gameThread1.put(random)
        } else if (!replay && !XMLHandler.load(document, board1, invadeEarth)) {
            JOptionPane.showMessageDialog(
                invadeEarth, "Could not load game" +
                        " state",
                "Error", JOptionPane.ERROR_MESSAGE, null
            )
            invadeEarth.clearGame()
            return
        }
        if (connected) {

            val message = XMLHandler.toString(
                XMLHandler.createGameDocument(
                    originalBoardState1, board1,
                    gameThread1.log, true, loadedDefaultMapPath1
                )
            )
            invadeEarth.clearGame()

            networkMessageThread1.invokeLater {
                try {
                    invadeEarth.getClientHandler().sendNewGame(message)
                } catch (ex: CallException) {
                    ex.printStackTrace()
                }
            }
        } else {
            invadeEarth.beginGame()
        }
    }
}