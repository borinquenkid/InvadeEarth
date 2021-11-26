/*
 * MoveVerifier.java
 *
 * Created on August 3, 2005, 1:04 PM
 *
 */
package org2.invade.model

import org2.invade.model.Board
import org2.invade.model.IllegalMoveException
import kotlin.Throws

interface MoveVerifier {
    /* This method does nothing if playing move would be legal; otherwise, an
     * IllegalMoveException is thrown.
     */
    @Throws(IllegalMoveException::class)
    fun verify(board: Board, move: Any?)

    /* Same as verify(...), except that true is returned if verify(...) 
     * would not throw an exception. */
    fun isLegal(board: Board, move: Any?): Boolean
}