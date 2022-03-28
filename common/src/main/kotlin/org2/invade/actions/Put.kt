package org2.invade.actions

import com.retrogui.dualrpc.common.CallException
import org.invade.Agent
import org.invade.IllegalMoveException
import org.invade.XMLHandler
import org.invade.agents.LocalHumanAgent
import org.invade.agents.RandomAgent
import org2.invade.gui.InvadeEarth
import javax.swing.JOptionPane

class Put(private val invadeEarth: InvadeEarth) {

    fun put(response: Any?) {
        val gameThread1 = invadeEarth.gameThread
        val connected = invadeEarth.isConnected
        val networkMovePlaced = invadeEarth.isNetworkMovePlaced
        val networkMessageThread1 = invadeEarth.networkMessageThread
        val clientHandler1 = invadeEarth.getClientHandler()
        val mapCanvas1 = invadeEarth.mapCanvas
        invadeEarth.board?.let{  board ->
            if (gameThread1?.isAlive == true) {

                try {
                    board.moveVerifier.verify(board, response)

                    if (connected && clientHandler1 != null) {

                        synchronized(this) {
                            if (!networkMovePlaced) {
                                invadeEarth.isNetworkMovePlaced = true

                                networkMessageThread1.invokeLater {
                                    val move = XMLHandler.toString(
                                        XMLHandler.createMoveListDocument(board, listOf(response))
                                    )
                                    try {

                                        clientHandler1.sendMove(move)
                                    } catch (ex: CallException) {
                                        ex.printStackTrace()
                                    }
                                }
                            }
                        }
                    } else {
                        gameThread1.put(response)
                        invadeEarth.isAgentMovePlaced = false
                        invadeEarth.updateDisplay()
                    }
                } catch (e: IllegalMoveException) {
                    e.printStackTrace()
                    if (invadeEarth.allowGUI()) {
                        JOptionPane.showMessageDialog(
                            invadeEarth, e.message, "Illegal Move",
                            JOptionPane.ERROR_MESSAGE
                        )

                        mapCanvas1.repaint()
                    } else {
                        board.sendMessage(
                            """
    An agent attempted to make an illegal move:  ${e.message}
    Please save the game and report this bug
    """.trimIndent()
                        )
                        // Do not use instanceof, since some agents extend RandomAgent
                        if (board.currentPlayer.agent.javaClass.name == RandomAgent::class.java.name) {
                            board.sendMessage("Returning player to human control")
                            board.currentPlayer.agent = LocalHumanAgent()
                        } else {
                            board.sendMessage("Using a random agent for this move")
                            val agent = board.currentPlayer.agent
                            val random: Agent = RandomAgent()
                            board.currentPlayer.agent = random
                            put(random.getMove(board))
                            board.currentPlayer.agent = agent
                        }
                    }
                }
            }
        }
       
    }
}