/*
 * ReplayAgent.java
 *
 * Created on August 8, 2005, 4:00 PM
 *
 */
package org2.invade.agents

import org.jdom.Element
import org2.invade.model.Board
import org2.invade.model.InvalidXMLException
import org2.invade.model.XMLHandler
import java.util.ArrayList

class ReplayAgent : Agent {
    override fun toString(): String {
        return "Replay"
    }

    constructor() {}
    constructor(moves: List<*>) {
        this.moves = moves
    }

    private var index = 0
    private var moves: List<*> = ArrayList<Any?>()
    override fun getMove(board: Board): Any? {
        /* Must control all players or we refuse to move; otherwise our list 
         * would cease to be a "replay" and could produce illegal or (at best)
         * arbitrary moves. */
        for (player in board!!.players) {
            if (player.agent !== this) {
                return null
            }
        }
        if (index >= moves.size) {
            return null
        }
        val element = moves[index] as Element
        index++
        try {
            return XMLHandler.parseMove(element, board)
        } catch (e: InvalidXMLException) {
        }
        return null
    }
}