/*
 * GameLoader.java
 *
 * Created on February 13, 2006, 10:25 AM
 *
 */
package org2.invade.model

import org.jdom.Document

/* Used by PlayersDialog when the dialog is closed.  This is better
 * than passing the entire GUI to the PlayersDialog. */
interface GameLoader {
    fun loadFile(
        newGame: Boolean, replay: Boolean, customizeRules: Boolean,
        document: Document?
    )

    fun clearGame()
}