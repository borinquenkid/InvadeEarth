/*
 * LocalHumanAgent.java
 *
 * Created on July 24, 2005, 4:10 PM
 *
 */
package org2.invade.agents



/**
 *
 * @author Jonathan Crosmer
 */
class LocalHumanAgent : Agent() {
    override fun toString(): String {
        return "Human"
    }

    override fun allowGUI(): Boolean {
        return true
    }

    override val isAI: Boolean
        get() = false
}