package org2.invade.gui

import org2.invade.agents.Agent

internal class NetworkPlayerItem(val sessionID: Long, val name: String): Agent() {
    override fun toString(): String {
        return name
    }
}