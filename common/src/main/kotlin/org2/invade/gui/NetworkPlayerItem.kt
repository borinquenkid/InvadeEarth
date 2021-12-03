package org2.invade.gui

internal class NetworkPlayerItem(val sessionID: Long, val name: String) {
    override fun toString(): String {
        return name
    }
}