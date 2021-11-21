/*
 * RemoteAgent.java
 *
 * Created on July 24, 2005, 4:15 PM
 *
 */
package org2.invade.agents


/**
 *
 * @author Jonathan Crosmer
 */
class RemoteAgent : Agent() {
    override val isLocal: Boolean
        get() = false
    override val isAI: Boolean
        get() = false
}