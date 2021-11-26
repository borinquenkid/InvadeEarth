/*
 * Agent.java
 *
 * Created on June 25, 2005, 1:28 PM
 *
 */
package org2.invade.agents

import org2.invade.model.Board
import org2.invade.model.SuppressedProperty

/**
 *
 * @author Jonathan Crosmer
 */
abstract class Agent {
    open fun allowGUI(): Boolean {
        return false
    }

    @get:SuppressedProperty
    open val isLocal: Boolean
        get() = true

    /* This method should return true only if isLocal() is also true.
     * We do not care if a remote agent is human or AI. */
    @get:SuppressedProperty
    open val isAI: Boolean
        get() = true

    /* This method will only be invoked if isAI() is true. */
    open fun getMove(board: Board): Any? {
        return null
    }
}